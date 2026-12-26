#!/usr/bin/env python3
"""Plays the whole Sabacc campaign (swccg-guild/work#1802) through the real web protocol, as a careful player would.

Usage: sabacc-campaign-driver.py BASE_URL ENV_FILE OUT_JSON [restart|resume] [play|skip|prologue-only|grind [dealerId [tables]]]
  The prologue is played by following the coach (default), or skipped. It resumes from the server's saved campaign,
  so a restart costs only the table that was being played: that one is conceded when the driver stops. PROGRESS_LOG=file appends a line per table.
  BASE_URL  the server root, e.g. http://127.0.0.1:17002/gemp-swccg-server
  ENV_FILE  holds CAMPAIGN_LOGIN=... and CAMPAIGN_PASSWORD=... (never printed)
  OUT_JSON  where the playthrough log goes (chapters, hands, purse curve, story pages, lines, problems)

Player policy: bet about a third of the purse within the table's limits, set wild cards to get closest to 11
without going over, clone the card that does the same, draw below 8, stand otherwise. No Best values.
"""
import atexit, json, os, re, signal, sys, time, urllib.parse, urllib.request
import xml.etree.ElementTree as ET

base, env_file, out_path = sys.argv[1:4]
restart = len(sys.argv) > 4 and sys.argv[4] == "restart"
env = dict(l.strip().split("=", 1) for l in open(env_file) if "=" in l)
login, password = env["CAMPAIGN_LOGIN"], env["CAMPAIGN_PASSWORD"]
cookies = {}
log = {"chapters": {}, "story": [], "says": [], "problems": [], "pity": [], "purse": [], "tables": []}


def req(path, data=None, timeout=60):
    body = urllib.parse.urlencode(data).encode() if data is not None else None
    r = urllib.request.Request(base + path, data=body)
    if cookies:
        r.add_header("Cookie", "; ".join(k + "=" + v for k, v in cookies.items()))
    resp = urllib.request.urlopen(r, timeout=timeout)
    for h in resp.headers.get_all("Set-Cookie") or []:
        n, _, rest = h.partition("=")
        cookies[n.strip()] = rest.split(";", 1)[0]
    return resp.read().decode("utf-8", "replace")


open_games = set()


def end_games():
    """No table stays open that nobody plays (docs/idle-tables.md): also after an error, Ctrl-C or a kill."""
    for gid in list(open_games):
        open_games.discard(gid)
        try:
            req("/game/" + gid + "/concede", {"participantId": "null"})
            print("conceded", gid, flush=True)
        except Exception as e:
            print("COULD NOT END GAME", gid, e, flush=True)


atexit.register(end_games)
signal.signal(signal.SIGTERM, lambda *a: sys.exit(1))


def jget(path, data=None):
    return json.loads(req(path, data))


def problem(text):
    print("PROBLEM", text, flush=True)
    log["problems"].append(text)


def save():
    json.dump(log, open(out_path, "w"), indent=1)


def campaign():
    c = jget("/sabacc/campaign")
    if "error" in c:
        problem("campaign GET error: " + c["error"])
    for page in c.get("pendingStory") or []:
        text = page.get("text") or ""
        if "\u00ab" in text or "\u00bb" in text:
            problem("story page %s has guillemets" % page.get("id"))
        if len(text) > 600:
            problem("story page %s is long (%d chars)" % (page.get("id"), len(text)))
        log["story"].append({"id": page.get("id"), "title": page.get("title"), "chars": len(text), "chapter": c.get("chapter")})
        if str(page.get("id", "")).startswith("pity"):
            log["pity"].append({"page": page.get("id"), "purse": c.get("purse")})
        r = jget("/sabacc/campaign/seen", {"pageId": page["id"]})
        if "error" in r:
            problem("seen %s: %s" % (page["id"], r["error"]))
    return jget("/sabacc/campaign") if c.get("pendingStory") else c


def hand_values(view):
    hand = (view.get("punterHand") or {}).get("cards") or []
    return [c.get("value") for c in hand], hand


def best_value(known_sum, options):
    """Value from options giving a total closest to 11 without going over, else the lowest."""
    under = [v for v in options if known_sum + v <= 11]
    return max(under) if under else min(options)


def coached(view, d):
    """At a scripted table (the prologue, the last stand), the coach's move: the server refuses any other."""
    pr = view.get("prologue") or {}
    step = pr.get("step") or {}
    kind = step.get("do")
    if not kind:
        return None
    want = step.get("answer")
    p = d.get("params") or {}
    results = p.get("results") or []
    def idx(word):
        for i, r in enumerate(results):
            if r.lower().startswith(word):
                return str(i)
        return "0"
    t = d["type"]
    if kind == "bet" and t == "INTEGER":
        return (p.get("max") or ["0"])[0] if str(want).lower() == "all" else str(want)
    if kind == "wild" and t == "INTEGER":
        return str(want) if want is not None else (p.get("defaultValue") or ["0"])[0]
    if kind == "stand" and t == "MULTIPLE_CHOICE":
        return idx("no")
    if kind == "draw" and t == "MULTIPLE_CHOICE":
        return idx("yes")
    if kind in ("useWild", "cloneValue") and t == "MULTIPLE_CHOICE":
        return idx((want or "yes").lower())
    if kind == "callCheat" and t == "MULTIPLE_CHOICE":
        return idx("call")
    if kind in ("pick", "cloneOf") and t in ("CARD_SELECTION", "ARBITRARY_CARDS"):
        for c in d.get("choices") or []:
            if want and str(c.get("blueprintId", "")).replace("*", "") == str(want).replace("*", ""):
                return str(c["cardId"])
        ids = p.get("cardId") or []
        return ids[0] if ids else ""
    return None


def answer(view, d):
    c = coached(view, d)
    if c is not None:
        log.setdefault("coached", []).append((d.get("text") or "")[:40])
        return c, None
    t, text, p = d["type"], (d.get("text") or ""), d.get("params") or {}
    if t == "MULTIPLE_CHOICE" and text.startswith("Call the cheat?"):
        log.setdefault("calls", 0)
        log["calls"] += 1
    values, cards = hand_values(view)
    known = sum(v for v in values if isinstance(v, (int, float)))
    if t == "INTEGER":
        lo = int((p.get("min") or ["0"])[0]); hi = int((p.get("max") or [str(lo)])[0])
        m = re.search(r"\((\d+) to (\d+)", text)
        if "choose your bet" in text.lower() and m:
            lo, hi = int(m.group(1)), int(m.group(2))
        if "choose your bet" in text.lower():
            purse = view.get("balance") or 0
            camp = (view.get("table") or {}).get("campaign") or {}
            want = max(lo, min(hi, purse // 3))
            return str(want), ("bet", want)
        if "wild" in text.lower():
            return str(best_value(known, range(lo, hi + 1))), None
        return (p.get("defaultValue") or [str(lo)])[0], None
    if t == "MULTIPLE_CHOICE":
        results = p.get("results") or []
        def idx(word):
            for i, r in enumerate(results):
                if r.lower().startswith(word):
                    return str(i)
            return "0"
        if "draw another sabacc card" in text:
            total = (view.get("punterHand") or {}).get("best")
            if total is None:
                total = known
            return (idx("yes") if total < 8 else idx("no")), None
        if text.startswith("Do you want use") or "want to use" in text.lower():
            return idx("yes"), None
        return "0", None
    if t in ("CARD_SELECTION", "ARBITRARY_CARDS"):
        ids = p.get("cardId") or []
        sel = p.get("selectable")
        mn = int((p.get("min") or ["0"])[0]); mx = int((p.get("max") or [str(len(ids))])[0])
        choices = [ids[i] for i in range(len(ids)) if sel is None or sel[i] == "true"]
        if "clone" in text.lower() and d.get("choices"):
            vals = {str(c["cardId"]): c.get("value") for c in d["choices"] if c.get("value") is not None}
            ok = [cid for cid in choices if cid in vals]
            if ok:
                pick = max(ok, key=lambda cid: (known + vals[cid] <= 11, vals[cid] if known + vals[cid] <= 11 else -vals[cid]))
                return pick, None
        n = max(mn, 1 if mx >= 1 and mn >= 1 else mn)
        return ",".join(choices[:n]), None
    if t == "ACTION_CHOICE":
        return (p.get("actionId") or [""])[0], None
    if t == "CARD_ACTION_CHOICE":
        return "", None
    return "", None


def play_table(dealer_id, chapter_id, resume=None):
    r = {"gameId": resume} if resume else jget("/sabacc/campaign/sit", {"dealerId": dealer_id})
    if "error" in r:
        problem("sit %s: %s" % (dealer_id, r["error"]))
        return None
    gid = str(r["gameId"]); print("SIT", dealer_id, gid, flush=True)
    open_games.add(gid)
    root = ET.fromstring(req("/game/" + gid))
    cn = root.get("cn")
    stats = {"dealer": dealer_id, "chapter": chapter_id, "game": gid, "hands": 0, "wins": 0, "losses": 0, "draws": 0,
             "start": None, "end": None, "closed": None, "oddsText": None}
    seen_says, last_hand, idle = set(), 0, 0
    called = set()
    started = time.time()
    while time.time() - started < 3600:
        try:
            view = jget("/sabacc/view/" + gid)
        except Exception as e:
            problem("view %s: %s" % (gid, e)); time.sleep(2); continue
        camp = view.get("campaign")
        if not isinstance(camp, dict):
            camp = (view.get("table") or {}).get("campaign")
        if not isinstance(camp, dict):
            camp = {}
            if not globals().get("_kk"):
                globals()["_kk"] = 1; print("  VIEWKEYS", sorted(view.keys()), sorted((view.get("table") or {}).keys()), flush=True)
        if stats["start"] is None:
            stats["start"] = camp.get("purse", view.get("balance"))
            stats["bank"] = camp.get("bank"); stats["role"] = camp.get("role")
            info = view.get("table") or {}
            stats["oddsText"] = info.get("housePays") or info.get("rules")
        for s in view.get("says") or []:
            if s.get("id") in seen_says:
                continue
            seen_says.add(s.get("id"))
            txt = s.get("text") or ""
            log["says"].append({"dealer": dealer_id, "text": txt, "translation": s.get("translation"), "mood": s.get("mood")})
            if "\u00ab" in txt or "\u00bb" in txt:
                problem("guillemets in %s line: %s" % (dealer_id, txt))
        lr = view.get("lastResult")
        if lr and lr.get("hand") in called and not lr.get("callPending"):
            # The hand's result once the call is settled: the punter's if the cheat was real, the dealer's if not
            called.discard(lr["hand"])
            outcome = "right" if lr.get("winner") == "punter" else "wrong"
            log.setdefault("callOutcomes", []).append({"dealer": dealer_id, "hand": lr["hand"], "outcome": outcome})
            print("  CALL", outcome, "hand", lr["hand"], flush=True)
        if lr and lr.get("hand") and lr["hand"] != last_hand:
            last_hand = lr["hand"]; stats["hands"] += 1
            stats[{"punter": "wins", "dealer": "losses"}.get(lr.get("winner"), "draws")] += 1
            log["purse"].append({"chapter": chapter_id, "dealer": dealer_id, "purse": camp.get("purse"), "bankLeft": camp.get("bankLeft")})
        if view.get("finished") or view.get("phase") == "closed":
            stats["end"] = camp.get("purse", view.get("balance"))
            open_games.discard(gid)
            stats["closed"] = view.get("closedReason"); stats["beaten"] = camp.get("beaten"); stats["bankLeft"] = camp.get("bankLeft")
            break
        d = view.get("decision")
        if not d:
            idle += 1
            if idle % 10 == 1: print("  idle", idle, view.get("phase"), flush=True)
            # keep the channel alive and let the server move on
            try:
                root = ET.fromstring(req("/game/" + gid, {"channelNumber": cn}, timeout=90))
                cn = root.get("cn") or cn
            except Exception as e:
                problem("poll %s: %s" % (gid, e))
            if idle > 400:
                problem("table %s idle with no decision (stuck?) phase=%s" % (gid, view.get("phase")))
                break
            continue
        idle = 0
        value, _ = answer(view, d)
        if (d.get("text") or "").startswith("Call the cheat?"):
            called.add((lr or {}).get("hand") or view.get("hand"))
        if d["type"]=="INTEGER" and not globals().get("_pp"): globals()["_pp"]=1; print("  PARAMS", p if False else d.get("params"), flush=True)
        print("  D %-18s %-55s -> %s" % (d["type"], (d.get("text") or "")[:55], value), flush=True)
        try:
            root = ET.fromstring(req("/game/" + gid, {"channelNumber": cn, "decisionId": d["id"], "decisionValue": value}, timeout=90))
            cn = root.get("cn") or cn
        except urllib.error.HTTPError as e:
            problem("decision %s on %s: HTTP %s" % (d.get("text"), gid, e.code))
            time.sleep(1)
    end_games()  # one that is stuck or took too long
    log["tables"].append(stats)
    print("TABLE", json.dumps(stats), flush=True)
    progress = os.environ.get("PROGRESS_LOG")
    if progress:
        with open(progress, "a") as f:
            f.write("%s %s %s hands=%s w/l/d=%s/%s/%s purse %s->%s bankLeft=%s beaten=%s closed=%s\n" % (
                time.strftime("%H:%M:%S"), chapter_id, dealer_id, stats["hands"], stats["wins"], stats["losses"], stats["draws"],
                stats["start"], stats["end"], stats.get("bankLeft"), stats.get("beaten"), (stats.get("closed") or "")[:60]))
    save()
    return stats


try:
    req("/register", {"login": login, "password": password})
except Exception:
    pass
req("/login", {"login": login, "password": password})
c = jget("/sabacc/campaign")
if (restart and not c.get("activeGameId")) or not c.get("started"):
    c = jget("/sabacc/campaign/start", {"restart": "true"} if c.get("started") else {})
    if "error" in c:
        problem("start: " + c["error"])
mode = sys.argv[5] if len(sys.argv) > 5 else "play"
pg = 0
while c.get("prologue") and pg < 200:
    pg += 1
    pr = c["prologue"]
    if mode == "skip":
        log["prologue"] = "skipped at step %s" % pr.get("step")
        c = jget("/sabacc/campaign/prologue/skip", {})
        break
    item = pr.get("item") or {}
    log.setdefault("prologueItems", []).append({"step": pr.get("step"), "type": item.get("type"), "id": item.get("id")})
    if pr.get("gameId"):
        play_table("prologue", "prologue", resume=pr["gameId"])
    elif item.get("type") == "table":
        r = jget("/sabacc/campaign/prologue/sit", {})
        if "error" in r:
            problem("prologue sit: " + r["error"]); break
        play_table("prologue", "prologue", resume=r["gameId"])
    else:
        r = jget("/sabacc/campaign/prologue/next", {"step": str(pr.get("step"))})
        if "error" in r:
            problem("prologue next: " + r["error"]); break
    c = jget("/sabacc/campaign")
    if c.get("prologue") and (c["prologue"].get("step") == pr.get("step")) and not c["prologue"].get("gameId") and item.get("type") != "table":
        problem("prologue stuck at step %s" % pr.get("step")); break
log["prologueCompleted"] = c.get("prologueCompleted")
print("PROLOGUE done; completed =", c.get("prologueCompleted"), flush=True)
save()
if mode == "prologue-only":
    sys.exit(0)
if mode == "grind":
    # Play Lando's ordinary tables again and again (after the campaign is finished) to see Call the cheat, right and wrong
    target = sys.argv[6] if len(sys.argv) > 6 else "lando-dark"
    for i in range(int(sys.argv[7]) if len(sys.argv) > 7 else 10):
        c = campaign()
        play_table("resume", "cloudcity", resume=c["activeGameId"]) if c.get("activeGameId") else play_table(target, "cloudcity")
    print("CALLS", json.dumps(log.get("callOutcomes")), flush=True)
    save()
    sys.exit(0)
lando = None
guard = 0
while guard < 400:
    guard += 1
    c = campaign()
    if c.get("finished"):
        print("FINISHED with purse", c.get("purse"), flush=True)
        log["finished"] = True; log["finalPurse"] = c.get("purse")
        break
    if c.get("activeGameId"):
        print("RESUME", c["activeGameId"], flush=True)
        play_table("resume", c.get("chapter") or "?", resume=c["activeGameId"])
        continue
    target = None
    for ch in c.get("chapters") or []:
        if ch.get("state") != "open":
            continue
        regulars = [o for o in ch["opponents"] if o["role"] != "boss" and o["state"] != "beaten"]
        boss = [o for o in ch["opponents"] if o["role"] == "boss"]
        sittable = [o for o in regulars if o.get("canSit")]
        if sittable:
            target = (ch["id"], sittable[0])
        elif not regulars and boss and boss[0]["state"] != "beaten":
            if boss[0].get("canSit"):
                target = (ch["id"], boss[0])
            else:
                # grind the richest beaten regular for money
                beaten = sorted([o for o in ch["opponents"] if o["role"] != "boss" and o.get("canSit")],
                                key=lambda o: -(o.get("maxBet") or 0))
                if beaten:
                    target = (ch["id"], beaten[0])
                else:
                    problem("chapter %s: boss locked (%s) and nothing to play" % (ch["id"], boss[0].get("why")))
        if "lando" in [o["dealerId"][:5] for o in boss]:
            lando = boss[0]["dealerId"]
        if target:
            break
    if not target:
        problem("no table to sit at; purse %s" % c.get("purse"))
        time.sleep(5)
        continue
    chap = log["chapters"].setdefault(target[0], {"hands": 0, "tables": 0, "beaten": [], "startPurse": c.get("purse")})
    s = play_table(target[1]["dealerId"], target[0])
    if s:
        chap["hands"] += s["hands"]; chap["tables"] += 1
        if s.get("beaten") and target[1]["dealerId"] not in chap["beaten"]:
            chap["beaten"].append(target[1]["dealerId"])
        chap["endPurse"] = s.get("end")
    log["lando"] = lando
    save()
log["storySoFar"] = len(jget("/sabacc/campaign").get("storySoFar") or [])
save()
print("DONE", json.dumps({k: v for k, v in log.items() if k in ("chapters", "pity", "lando", "problems", "finished", "finalPurse")}), flush=True)
