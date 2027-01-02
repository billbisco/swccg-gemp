#!/usr/bin/env python3
"""Measures the game table and compares it with its budget (docs/table-performance.md). Needs Python Playwright; no server.

    tools/table-perf-check.py [--json perf.json] [--only desktop-new,phone-original,...] [--no-times] [--profile]

Opens this checkout's game.html as a player who comes back to a late game: a made-up full board (board() below, always
the same) from a small server that sends files as GEMP does (gzip, ETag, no-cache). Both tables, on a desktop and on a phone:
a small window, a processor four times slower, 4G. For each it measures
  load     what the first and the second visit download, and how long until the cards are on the table;
  clock    the work of a second in which only the clocks run;
  move     the work of one move (a card is deployed, the numbers change, a line in the log);
  beats    twelve moves of the opponent with their animations: frames that came late;
  memory   the heap, the elements and the listeners after 500 events, and how much a second 500 add.
The work of a clock and of a move is told twice: in milliseconds, and as the number of script functions that ran and of
layouts the browser made. Those numbers, bytes, elements and listeners are about the same on every computer. Times are
not, so --no-times leaves them out of the verdict. The end is an error (1) when anything is over the budget.
"""
# run-checks: not here: it compares with a budget, in table-performance.yml
import argparse, base64, gzip, hashlib, http.server, json, mimetypes, os, queue, re, statistics, sys, threading, time, urllib.parse
from playwright.sync_api import sync_playwright

WEB = os.environ.get("TABLE_WEB") or os.path.join(os.path.dirname(os.path.abspath(__file__)), "../src/gemp-swccg-async/src/main/web")
BUDGET = os.path.join(os.path.dirname(os.path.abspath(__file__)), "table-perf-budget.json")
PICTURE = b"<svg xmlns='http://www.w3.org/2000/svg' width='350' height='490'><rect width='350' height='490' fill='#357'/></svg>"
SCREENS = {"desktop": {"size": (1440, 900), "slower": 1, "net": (0, 5_000_000)}, "phone": {"size": (390, 844), "slower": 4, "net": (85, 1_125_000)}}
SLOW = (150, 200_000)   # a slow phone connection, 1.6 Mbit/s
# The pictures come from here too, as stand-ins with the usual weight in KB (the average of this board's cards, December 2026)
WEIGHT = [("/thumb/", 15), ("cardback", 460), ("carbonite", 85), ("collapsed", 90), ("holo", 14), ("gray", 6), ("pixel", 0), ("", 158)]


def picture(path):
    """A picture of the right shape and weight for this address: a scan, or the 200 pixel one beside it."""
    width, height = (200, 280) if "/thumb/" in path else (350, 490)
    text = "<svg xmlns='http://www.w3.org/2000/svg' width='%d' height='%d'><rect width='100%%' height='100%%' fill='#357'/></svg>" % (width, height)
    return (text + "<!--" + "x" * (1024 * next(kb for part, kb in WEIGHT if part in path)) + "-->").encode()

put = '<ge type="PCIP" blueprintId="%s" cardId="%d" participantId="%s" zoneOwnerId="%s" zone="%s" locationIndex="%d" horizontal="%s" phase="Deploy"%s/>'


def card(id, owner, zone, location=0, blueprint=None, target=None, more=""):
    flat = zone == "LOCATIONS"
    if target:
        return '<ge type="PCIPAR" blueprintId="%s" cardId="%d" participantId="%s" zoneOwnerId="%s" zone="ATTACHED" targetCardId="%d" locationIndex="%d" horizontal="false" phase="Deploy"/>' % (blueprint or "1_%d" % (1 + id % 320), id, owner, owner, target, location)
    return put % (blueprint or "1_%d" % (1 + id % 320), id, owner, owner, zone, location, "true" if flat else "false", more + (' systemName="Tatooine"' if flat else ""))


def numbers(n):
    zones = "".join('<playerZones name="%s" HAND="%d" RESERVE_DECK="%d" FORCE_PILE="6" USED_PILE="4" LOST_PILE="12" OUT_OF_PLAY="0" SABACC_HAND="0" forceGeneration="9" raceTotal="-1" politicsTotal="-1"/>' % (p, 9, 20 - n % 7) for p in ("me", "you"))
    power = " ".join('locationIndex%d="%d"' % (i, 5 + (i + n) % 9) for i in range(9))
    return '<ge type="GS" cardStates="">' + zones + "<darkPowerAtLocations %s/><lightPowerAtLocations %s/></ge>" % (power, power)


def board():
    """Late in a long game: 9 locations, 44 characters and ships there with 16 cards on them, 20 beside the table, 9 in hand."""
    out = ['<ge type="P" allParticipantIds="you,me" participantId="me"/>', '<ge type="TC" participantId="you"/>', '<ge type="GPC" phase="Deploy (turn #11)"/>']
    out += [card(10 + i, "me" if i % 2 else "you", "LOCATIONS", i, "1_%d" % (287 + i)) for i in range(9)]
    out += [card(100 + i, "me" if i % 2 else "you", "AT_LOCATION", i % 9) for i in range(44)]
    out += [card(200 + i, "me" if i % 2 else "you", "ATTACHED", i % 9, target=100 + i) for i in range(16)]
    out += [card(300 + i, "me" if i % 2 else "you", "SIDE_OF_TABLE") for i in range(20)]
    out += [card(400 + i, "me", "HAND") for i in range(9)]
    out += [card(500 + 10 * k + j, p, "TOP_OF_" + zone, blueprint=None if zone == "LOST_PILE" else "-1_%d" % (1 + k)) for k, p in enumerate(("me", "you")) for j, zone in enumerate(("RESERVE_DECK", "FORCE_PILE", "USED_PILE", "LOST_PILE"))]
    out += ['<ge type="M" message="you did the %dth thing of this game"/>' % i for i in range(300)] + [numbers(0)]
    return "".join(out)


def move(n):
    """A card comes, the one from three moves ago goes: the board stays as full as it is. Six events."""
    who = "you" if n % 2 else "me"
    gone = '<ge type="RCFP" otherCardIds="%d" participantId="%s"/>' % (1000 + n - 3, who) if n >= 3 else ""
    return card(1000 + n, who, "AT_LOCATION", n % 9) + '<ge type="M" message="%s deploys a card, number %d"/>' % (who, n) + gone + numbers(n) + '<ge type="GPC" phase="%s (turn #11)"/>' % ("Move" if n % 2 else "Deploy") + '<ge type="M" message="a second line about it"/>'


class Site:
    """The files as WebRequestHandler sends them, and one game whose moves the measurement decides."""

    def __init__(self):
        self.moves, self.packed, site = queue.Queue(), {}, self

        class Handler(http.server.BaseHTTPRequestHandler):
            protocol_version = "HTTP/1.1"

            def log_message(self, *_):
                pass

            def answer(self, status, body=b"", kind="text/xml", **headers):
                self.send_response(status)
                self.send_header("Content-Type", kind)
                self.send_header("Content-Length", str(len(body)))
                for name, value in headers.items():
                    self.send_header(name.replace("_", "-"), value)
                self.end_headers()
                self.wfile.write(body)

            def do_GET(self):
                path = urllib.parse.unquote(urllib.parse.urlparse(self.path).path)
                if path == "/gemp-swccg-server/game/1":
                    return self.answer(200, gzip.compress(('<gameState cn="1">' + board() + "</gameState>").encode()), Content_Encoding="gzip")
                if path.startswith(("/cards/", "/gemp/", "/packs/")):
                    return self.answer(200, picture(path), "image/svg+xml", Cache_Control="public, max-age=31536000, immutable")
                if "/chat/" in path:
                    return self.answer(200, b'<chat roomName="Game1"/>')
                if path.endswith(("/cardFacts", "/passing")):
                    return self.answer(200, b"{}", "application/json")
                local = os.path.realpath(os.path.join(WEB, path[len("/gemp-swccg/"):])) if path.startswith("/gemp-swccg/") else ""
                if not os.path.isfile(local) or not local.startswith(os.path.realpath(WEB)):
                    return self.answer(404)
                if local not in site.packed:
                    data = open(local, "rb").read()
                    site.packed[local] = (gzip.compress(data, 6), '"' + hashlib.sha256(data).hexdigest()[:24] + '"')
                body, etag = site.packed[local]
                kept = {"Expires": "Thu, 01 Jan 2099 00:00:00 GMT"} if re.search(r"\.(jpg|png|gif|svg|wav|mp3|woff)$", local) else {"Cache-Control": "no-cache"}
                if self.headers.get("If-None-Match") == etag:
                    return self.answer(304, ETag=etag, **kept)
                self.answer(200, body, mimetypes.guess_type(local)[0] or "application/octet-stream", ETag=etag, Content_Encoding="gzip", **kept)

            def do_POST(self):
                self.rfile.read(int(self.headers.get("Content-Length") or 0))
                if "/chat/" in self.path:
                    time.sleep(8)
                    return self.answer(200, b'<chat roomName="Game1"/>')
                if self.path.split("?")[0] != "/gemp-swccg-server/game/1":
                    return self.answer(200, b"{}" if "passing" in self.path else b"<ok/>", "application/json" if "passing" in self.path else "text/xml")
                try:
                    events = site.moves.get(timeout=8)
                except queue.Empty:
                    events = ""
                try:
                    self.answer(200, ('<update cn="1">' + events + "</update>").encode())
                except OSError:
                    site.moves.put(events)

        class Server(http.server.ThreadingHTTPServer):
            daemon_threads = True

            def handle_error(self, *_):
                pass   # a page that was closed

        self.server = Server(("127.0.0.1", 0), Handler)
        self.address = "http://127.0.0.1:%d/gemp-swccg/" % self.server.server_port
        threading.Thread(target=self.server.serve_forever, daemon=True).start()


CARDS = {"new": "document.querySelectorAll('#newTable [data-card]').length", "original": "[...document.querySelectorAll('#main .card')].filter((e) => e.style.position === 'absolute').length"}
FRAMES = """() => { const f = window.FRAMES = {gaps: [], long: [], on: true}; let last = performance.now();
  const step = (now) => { f.gaps.push(now - last); last = now; if (f.on) requestAnimationFrame(step); }; requestAnimationFrame(step);
  f.watch = new PerformanceObserver((list) => list.getEntries().forEach((e) => f.long.push(e.duration))); f.watch.observe({entryTypes: ['longtask']}); }"""
FEED = """(xml) => new Promise((done) => { Array.from(new DOMParser().parseFromString('<r>' + xml + '</r>', 'text/xml').getElementsByTagName('ge')).forEach((e) => ui.processGameEvent(e, false));
  $('#main').queue((next) => { ui.layoutUI(false); next(); setTimeout(done, 90); }); })"""


# Set before the page's own scripts run: where the pictures come from, and what moves on the page without a player's doing
START = """window.SWCCG_RES_ORIGIN = location.origin; window.SHIFTS = 0;
  new PerformanceObserver((list) => list.getEntries().forEach((e) => { if (!e.hadRecentInput) window.SHIFTS += e.value; })).observe({type: 'layout-shift', buffered: true});"""
# Every card's picture that is on the screen is there
SEEN = """() => [...document.querySelectorAll(document.body.classList.contains('new-table') ? '#newTable img' : '#main .card > img')].every((e) => {
  const r = e.getBoundingClientRect(); return !r.width || r.bottom < 0 || r.top > innerHeight || r.right < 0 || r.left > innerWidth || (e.complete && e.naturalWidth > 0); })"""


class Table:
    def __init__(self, browser, site, screen, view, slow=False, simple=False):
        self.site, self.view, setting = site, view, SCREENS[screen]
        self.context = browser.new_context(viewport=dict(zip(("width", "height"), setting["size"])), has_touch=screen == "phone", is_mobile=screen == "phone", reduced_motion="reduce" if simple else "no-preference")
        self.context.add_init_script(START)
        self.net = SLOW if slow else setting["net"]
        self.setting, self.errors = setting, []

    def open(self):
        page = self.page = self.context.new_page()
        page.on("pageerror", lambda e: self.errors.append(str(e)[:200]))
        cdp = self.cdp = self.context.new_cdp_session(page)
        # Not page.route: that turns the browser's cache off. Pictures of other sites are stand-ins.
        cdp.on("Fetch.requestPaused", lambda e: cdp.send("Fetch.fulfillRequest", {"requestId": e["requestId"], "responseCode": 200, "body": base64.b64encode(PICTURE).decode(),
            "responseHeaders": [{"name": "Content-Type", "value": "image/svg+xml"}, {"name": "Cache-Control", "value": "max-age=9999"}]}))
        cdp.send("Fetch.enable", {"patterns": [{"urlPattern": "https://*"}]})
        sizes, kinds = {}, {}
        cdp.on("Network.responseReceived", lambda e: kinds.__setitem__(e["requestId"], (e["type"], e["response"]["url"])))
        cdp.on("Network.loadingFinished", lambda e: sizes.__setitem__(e["requestId"], e["encodedDataLength"]))
        cdp.send("Network.enable")
        cdp.send("Performance.enable", {"timeDomain": "threadTicks"})   # work, not waiting for a busy computer
        latency, speed = self.net
        cdp.send("Network.emulateNetworkConditions", {"offline": False, "latency": latency, "downloadThroughput": speed, "uploadThroughput": speed})
        cdp.send("Emulation.setCPUThrottlingRate", {"rate": self.setting["slower"]})
        start = time.time()
        page.goto(self.site.address + "game.html?gameId=1&participantId=me&view=" + self.view, wait_until="commit")
        page.wait_for_function("() => typeof ui !== 'undefined' && window.$ && " + CARDS[self.view] + " >= 90", timeout=90000, polling=50)
        ready = time.time() - start
        page.wait_for_function(SEEN, timeout=240000, polling=100)
        seen = time.time() - start
        page.wait_for_timeout(1500)
        page.wait_for_function(SEEN, timeout=240000, polling=100)
        pictures = [sizes.get(i, 0) for i, (k, url) in kinds.items() if re.match(r"http://[^/]+/(cards|gemp|packs)/", url)]
        own = [(k, url, sizes.get(i, 0)) for i, (k, url) in kinds.items() if url.startswith(self.site.address)]
        code = [x for x in own if x[0] in ("Script", "Stylesheet", "Document")]
        return {"readySeconds": round(ready, 2), "picturesSeconds": round(seen, 2), "pictures": len(pictures), "picturesKB": sum(pictures) // 1024, "shift": round(page.evaluate("SHIFTS"), 3), "codeKB": sum(s for *_, s in code) // 1024, "files": len(code), "otherKB": sum(s for k, _, s in own if k not in ("Script", "Stylesheet", "Document")) // 1024,
                "scriptSeconds": round(self.metrics()["ScriptDuration"], 2)}

    def metrics(self):
        return {m["name"]: m["value"] for m in self.cdp.send("Performance.getMetrics")["metrics"]}

    def work(self, run):
        """Milliseconds of main thread work while run() does its thing, with what this browser does anyway taken off."""
        before = self.metrics()
        run()
        after = self.metrics()
        return {k: 1000 * (after[k] - before[k]) for k in ("TaskDuration", "ScriptDuration", "LayoutDuration", "RecalcStyleDuration")}

    def tick(self):
        self.page.evaluate("() => new Promise((d) => { document.querySelector('#clock1').textContent = String(Math.random()).slice(2, 7); setTimeout(d, 150); })")

    def clock(self):
        return statistics.median(self.work(self.tick)["TaskDuration"] for _ in range(9))

    def move(self, first, count=12):
        self.page.evaluate("ui.animations.replaySpeed = 0.0005; ui.replayMode = true; 0")
        costs = [self.work(lambda: self.page.evaluate(FEED, move(first + i))) for i in range(count)]
        counts = self.counts(lambda i: self.page.evaluate(FEED, move(first + count + i)), 7)
        self.page.evaluate("ui.replayMode = false; ui.animations.replaySpeed = 1; 0")
        return {k: round(statistics.median(c[k] for c in costs), 1) for k in costs[0]}, counts

    def counts(self, run, times):
        """How many script functions ran and how many layouts were made, in the middle of several times."""
        self.cdp.send("Profiler.enable")
        self.cdp.send("Profiler.startPreciseCoverage", {"callCount": True, "detailed": False})
        found = []
        for i in range(times):
            self.cdp.send("Profiler.takePreciseCoverage")   # starts at 0 again
            before = self.metrics()["LayoutCount"]
            run(i)
            layouts = self.metrics()["LayoutCount"] - before
            scripts = self.cdp.send("Profiler.takePreciseCoverage")["result"]
            found.append((sum(f["ranges"][0]["count"] for s in scripts if s["url"].startswith(self.site.address) for f in s["functions"]), layouts))
        self.cdp.send("Profiler.stopPreciseCoverage")
        self.cdp.send("Profiler.disable")
        return {"functions": int(statistics.median(f for f, _ in found)), "layouts": int(statistics.median(n for _, n in found))}

    def beats(self, first):
        self.page.evaluate(FRAMES)
        for i in range(12):
            self.site.moves.put(move(first + i))
        self.page.wait_for_function("(text) => $('#chatBox').text().indexOf(text) >= 0 && $('#main').queue().length === 0", arg="number %d" % (first + 11), timeout=120000)
        frames = self.page.evaluate("() => { FRAMES.on = false; FRAMES.watch.disconnect(); return FRAMES; }")
        gaps = sorted(frames["gaps"][1:])
        return {"seconds": round(sum(gaps) / 1000, 1), "lateFramesPercent": round(100 * sum(g > 50 for g in gaps) / len(gaps), 1), "worstFrame": round(gaps[-1]), "slowFrame95": round(gaps[int(len(gaps) * .95)]),
                "blockedMs": round(sum(max(0, x - 50) for x in frames["long"]))}

    def memory(self):
        for _ in range(3):
            self.cdp.send("HeapProfiler.collectGarbage")
        m = self.metrics()
        return {"heapMB": round(m["JSHeapUsedSize"] / 1e6, 2), "elements": int(m["Nodes"]), "listeners": int(m["JSEventListeners"]), "onPage": self.page.evaluate("document.querySelectorAll('*').length")}

    def play(self, first, count):
        self.page.evaluate("ui.animations.replaySpeed = 0.0005; ui.replayMode = true; 0")
        for i in range(0, count, 6):
            self.page.evaluate(FEED, "".join(move(first + i + j) for j in range(min(6, count - i))))
        self.page.evaluate("ui.replayMode = false; ui.animations.replaySpeed = 1; 0")


def measure(browser, screen, view, profile=False, slow=False, simple=False):
    site = Site()
    t = Table(browser, site, screen, view, slow, simple)
    result = {"first": t.open()}
    t.page.close()
    result["second"] = t.open()
    if slow:
        t.context.close()
        return result
    result["clockMs"] = round(t.clock(), 1)
    result["clockCounts"] = t.counts(lambda i: t.tick(), 5)
    result["moveMs"], result["moveCounts"] = t.move(0)
    result["beats"] = t.beats(100)
    if profile:
        t.cdp.send("Profiler.enable"); t.cdp.send("Profiler.setSamplingInterval", {"interval": 200}); t.cdp.send("Profiler.start")
        t.move(150, 12)
        for _ in range(9): t.clock()
        result["profile"] = hot(t.cdp.send("Profiler.stop")["profile"])
    start = t.memory()
    t.play(200, 84)
    middle = t.memory()
    t.play(300, 84)
    end = t.memory()
    result["memory"] = {"start": start, "after500": middle, "after1000": end}
    result["errors"] = t.errors
    t.context.close()
    return result


def hot(profile):
    nodes = {n["id"]: n for n in profile["nodes"]}
    parent = {c: n["id"] for n in profile["nodes"] for c in n.get("children", [])}
    own, total = {}, {}
    for id, dt in zip(profile["samples"], profile["timeDeltas"]):
        name = lambda n: "%s %s:%d" % (n["callFrame"]["functionName"] or "?", n["callFrame"]["url"].split("/")[-1], n["callFrame"]["lineNumber"] + 1)
        own[name(nodes[id])] = own.get(name(nodes[id]), 0) + dt / 1000
        seen, at = set(), id
        while at:
            seen.add(name(nodes[at])); at = parent.get(at)
        for n in seen: total[n] = total.get(n, 0) + dt / 1000
    top = lambda d, k: [(n, round(v)) for n, v in sorted(d.items(), key=lambda x: -x[1])[:k]]
    return {"own": top(own, 25), "total": top(total, 45)}


def verdict(name, found, budget, times):
    """[(what, measured, most)] of everything in the budget; budget: {"what": most} for all tables and for this one."""
    memory = found["memory"]
    rows = {"first visit: KB of pages, scripts and styles": found["first"]["codeKB"], "first visit: number of these files": found["first"]["files"],
            "second visit: KB of these": found["second"]["codeKB"], "first visit: KB of card pictures": found["first"]["picturesKB"],
            "first visit: thousandths of the page that jump": round(1000 * found["first"]["shift"]), "elements on a full board": memory["start"]["onPage"],
            "clock: script functions": found["clockCounts"]["functions"], "clock: layouts": found["clockCounts"]["layouts"],
            "move: script functions": found["moveCounts"]["functions"], "move: layouts": found["moveCounts"]["layouts"], "script errors": len(found["errors"])}
    for more, key in (("MB of memory", "heapMB"), ("elements in memory", "elements"), ("listeners", "listeners")):
        rows["500 more events: " + more] = round(memory["after1000"][key] - memory["after500"][key], 2)
    if times:
        rows.update({"seconds: first visit until the cards are there": found["first"]["readySeconds"], "seconds: first visit until the pictures are there": found["first"]["picturesSeconds"],
                     "seconds: second visit": found["second"]["readySeconds"],
                     "ms: clock": found["clockMs"], "ms: move": found["moveMs"]["TaskDuration"], "ms: p95 of a frame during beats": found["beats"]["slowFrame95"],
                     "ms: page blocked in twelve beats": found["beats"]["blockedMs"]})
    most = dict(budget["every table"], **budget[name])
    missing = [what for what in rows if what not in most]
    if missing:
        raise SystemExit(name + " " + json.dumps(found["first"]) + " not in the budget: " + ", ".join(missing))
    return [(what, value, most[what]) for what, value in rows.items()]


def main():
    parser = argparse.ArgumentParser(description="The game table's speed and size against its budget: docs/table-performance.md")
    parser.add_argument("--json", metavar="FILE", help="write everything that was measured, for each table")
    parser.add_argument("--only", metavar="NAMES", help="some of desktop-new, desktop-original, phone-new, phone-original")
    parser.add_argument("--no-times", action="store_true", help="for a computer of unknown speed: seconds and milliseconds do not count")
    parser.add_argument("--profile", action="store_true", help="also show which functions take the time")
    parser.add_argument("--slow", action="store_true", help="only the two visits, over a slow connection (1.6 Mbit/s); shown, not judged")
    parser.add_argument("--simple", action="store_true", help="with simple graphics, as when the browser asks for reduced motion")
    asked = parser.parse_args()
    names = [screen + "-" + view for screen in SCREENS for view in CARDS]
    chosen = asked.only.split(",") if asked.only else names
    if set(chosen) - set(names):
        parser.error("no such table: " + ", ".join(sorted(set(chosen) - set(names))))
    budget, results, over = json.load(open(BUDGET)), {}, 0
    with sync_playwright() as p:
        for name in chosen:
            browser = p.chromium.launch(args=["--enable-precise-memory-info", "--font-render-hinting=none"])
            found = results[name] = measure(browser, *name.split("-"), asked.profile, asked.slow, asked.simple)
            browser.close()
            hottest = found.pop("profile", {})
            print("\n" + name)
            if asked.slow:
                for visit in ("first", "second"):
                    print("  %-6s visit: cards after %s s, all their pictures after %s s; %s pictures, %s KB; %s of the page jumped" % ((visit,) + tuple(found[visit][k] for k in ("readySeconds", "picturesSeconds", "pictures", "picturesKB", "shift"))))
                continue
            found["over"] = []
            for what, value, most in verdict(name, found, budget, not asked.no_times):
                bad = value > most
                print("  %s %-50s %9s   budget %s" % ("OVER" if bad else "ok  ", what, value, most))
                if bad:
                    found["over"].append(what)
            over += len(found["over"])
            for error in found["errors"]:
                print("       " + error)
            for kind, rows in hottest.items():
                print("  ", kind, "time in ms:", ", ".join("%s %d" % tuple(row) for row in rows))
    if asked.json:
        with open(asked.json, "w") as out:
            json.dump(results, out, indent=1)
    if over:
        print("\n%d over the budget. Find out why (--profile helps); docs/table-performance.md says when the budget may change." % over)
        sys.exit(1)
    print("\neverything within the budget")


if __name__ == "__main__":
    main()
