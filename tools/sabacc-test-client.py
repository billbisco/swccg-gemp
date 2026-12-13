#!/usr/bin/env python3
"""Plays a sabacc table on a GEMP server through the real web protocol (swccg-guild/work#89 check).

Usage: sabacc_client.py BASE_URL LOGIN PASSWORD DEALER LIBRARY_DECK STAKES HANDS [private]
Registers LOGIN if needed (Test only), opens a table, plays HANDS hands (bets 5, draws below 8), then leaves.
"""
import http.cookiejar, random, re, sys, time, urllib.parse, urllib.request
import xml.etree.ElementTree as ET

base, login, password, dealer, library, stakes, hands = sys.argv[1:8]
private = len(sys.argv) > 8 and sys.argv[8] == "private"
hands = int(hands)
jar = http.cookiejar.CookieJar()
opener = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(jar))


def req(path, data=None):
    body = urllib.parse.urlencode(data).encode() if data is not None else None
    r = opener.open(urllib.request.Request(base + path, data=body), timeout=30)
    return r.read().decode("utf-8", "replace")


try:
    req("/register", {"login": login, "password": password})
except Exception as e:
    pass  # already registered
req("/login", {"login": login, "password": password})
import json
setup = json.loads(req("/sabacc/setup"))
print("setup: silver=%s dealers=%s decks=%d" % (setup["silver"], [d["id"] for d in setup["dealers"]], len(setup["decks"])))
opened = json.loads(req("/sabacc/table", {"dealer": dealer, "libraryDeck": library, "stakes": stakes,
                                          "fairDecks": "false", "isPrivate": "true" if private else "false"}))
print("table:", opened)
game_id = opened["gameId"]
root = ET.fromstring(req("/game/" + game_id))
print("sabacc attribute:", root.get("sabacc"))
cn = root.get("cn")
answered = set()
played = 0
messages = []
deadline = time.time() + 240


def events(root):
    for ge in root.iter("ge"):
        yield ge


def params(d):
    out = {}
    for p in d.findall("parameter"):
        out.setdefault(p.get("name"), []).append(p.get("value"))
    return out


def my_total(root_cards):
    return None


while time.time() < deadline:
    decision = None
    for ge in events(root):
        t = ge.get("type")
        if t == "M" and ge.get("message"):
            m = re.sub("<[^>]+>", "", ge.get("message"))
            messages.append(m)
            if any(k in m for k in ("Hand ", "wins", "draw", "Sabacc table", "plays", "closes", "lose")):
                print("  MSG", m[:160])
        if t == "D" and ge.get("id") not in answered:
            decision = ge
        if t == "EG":
            print("GAME ENDED")
    if root.find(".//*[@type='EG']") is not None or any("Sabacc table closes" in m for m in messages[-3:]):
        break
    if decision is None:
        time.sleep(0.5)
        root = ET.fromstring(req("/game/" + game_id, {"channelNumber": cn}))
        cn = root.get("cn") or cn
        continue
    did = decision.get("id")
    dtype = decision.get("decisionType")
    text = re.sub("<[^>]+>", "", decision.get("text") or "")
    p = params(decision)
    if dtype == "INTEGER":
        if "choose your bet" in text:
            played += 1
            value = "0" if played > hands else "5"
        else:
            value = (p.get("defaultValue") or p.get("min") or ["0"])[0]
    elif dtype == "MULTIPLE_CHOICE":
        if text.startswith("Do you want to draw another sabacc card"):
            value = "0" if random.random() < 0.5 else "1"
        else:
            value = "0"
    elif dtype in ("CARD_SELECTION", "ARBITRARY_CARDS"):
        ids = p.get("cardId", [])
        sel = p.get("selectable")
        mn = int((p.get("min") or ["0"])[0])
        choices = [ids[i] for i in range(len(ids)) if sel is None or sel[i] == "true"]
        value = ",".join(choices[:mn])
    elif dtype == "ACTION_CHOICE":
        value = (p.get("actionId") or [""])[0]
    else:
        value = ""
    print("  DECIDE %-15s %-60s -> %s" % (dtype, text[:60], value))
    answered.add(did)
    root = ET.fromstring(req("/game/" + game_id, {"channelNumber": cn, "decisionId": did, "decisionValue": value}))
    cn = root.get("cn") or cn

print("hands bet:", min(played, hands), "messages:", len(messages))
print("\n".join(messages[-6:]))
