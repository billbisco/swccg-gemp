#!/usr/bin/env python3
"""Browser checks of replays (ticket 1424). Needs Python Playwright with Chromium; no server.

    tools/replay-check.py folder [folder for pictures]

The folder holds games written by the test tool ReplayBoardDump: a replay (name.xml.gz) and what the game says is on table
at its end (name.json). For each game, on both tables:
  1. played to the end, the page shows exactly the cards that the game says, and no script fails;
  2. at three moments, reached by jumping, by going back from the end, and by a turn button, the page shows what the events
     up to there say (worked out here, without the page), and the same as playing there;
  3. a step forward and a step back come to the same table again;
  4. the inspector tells about a card what was written down up to that moment, in an old replay what the table shows, and
     nothing about a card that lies face down; a link to a moment opens at that moment.
A replay without its .json, such as one a server kept, is only played to the end: the table there, and no script failed.
"""
import json, mimetypes, os, re, sys, time, urllib.parse, zlib
import xml.etree.ElementTree as ET
from playwright.sync_api import sync_playwright

WEB = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../src/gemp-swccg-async/src/main/web")
PICTURE = "<svg xmlns='http://www.w3.org/2000/svg' width='350' height='490'><rect width='350' height='490' fill='#357'/></svg>"
OUT = sys.argv[2] if len(sys.argv) > 2 else None
FAILED = []
# The cards on the page: id, zone, owner, which card, and for a card at a location or a location its place in the row
BOARD = """() => { const seen = {}; $('.card').each(function () { const c = $(this).data('card'); if (!c || ['EXTRA', 'ANIMATION', 'DESTINY_ANIMATION', 'SPECIAL'].includes(c.zone)) return;
  seen[c.cardId] = [String(c.cardId), c.zone, c.blueprintId, ['AT_LOCATION', 'LOCATIONS'].includes(c.zone) ? Number(c.locationIndex) : null]; });
  return Object.values(seen).sort((a, b) => a[0] - b[0]); }"""

# Whose turn it is, the phase, where the battle is, which statistics were the last, and whether the end is told
MOMENT = """() => [ui.currentPlayerId || null, $('.phase').first().text(), ui.battleLocationIndex === null ? null : String(ui.battleLocationIndex),
  Array.from(ui.replay.events).indexOf(ui.lastGameStats), ui.gameUiInitialized && window.gameViews.current === 'new' ? $('#newTable').text().includes('wins the game') : null]"""


def report(what, good, more=""):
    print(("ok    " if good else "WRONG ") + what + ("" if good else "   " + str(more)[:600]), flush=True)
    if not good:
        FAILED.append(what)


def expected(events, count):
    """What the first events put on the table: {id: [id, zone, card]}. A location's place is checked at the end only."""
    cards = {}
    for e in events[:count]:
        kind, number = e.get("type"), e.get("cardId")
        if kind == "P":
            cards = {}
        elif kind in ("PCIP", "PCIPAR", "RCIP", "MCIP", "FCIP", "TCO"):
            cards[number] = [number, e.get("zone"), e.get("blueprintId")]
        elif kind == "RCFP":
            for gone in e.get("otherCardIds").split(","):
                cards.pop(gone, None)
    return sorted(cards.values(), key=lambda c: int(c[0]))


def short(board):
    return [c[:3] for c in board]


def differ(a, b):
    a, b = [json.dumps(x) for x in a], [json.dumps(x) for x in b]
    return {"only here": [x for x in a if x not in b][:6], "only there": [x for x in b if x not in a][:6]}


class Page:
    def __init__(self, playwright, data, view, more="", size=(1280, 800), touch=False):
        self.browser = playwright.chromium.launch(args=["--font-render-hinting=none"])
        self.page = self.browser.new_context(viewport={"width": size[0], "height": size[1]}, has_touch=touch).new_page()
        self.errors, self.asked = [], []
        self.page.on("pageerror", lambda e: self.errors.append(str(e)[:300]))
        self.page.route("**/*", lambda route: self.answer(route, data))
        self.page.goto("http://page.test/gemp-swccg/game.html?replayId=17$abc&view=" + view + more)
        self.page.wait_for_function("window.ui && ui.replay && !ui.replay.seeking")

    def answer(self, route, data):
        address = urllib.parse.urlparse(route.request.url)
        path, query = urllib.parse.unquote(address.path), urllib.parse.parse_qs(address.query)
        local = os.path.join(WEB, path[len("/gemp-swccg/"):]) if path.startswith("/gemp-swccg/") else ""
        if path.endswith("/replay/cardDetails"):
            self.asked.append(query["blueprintId"][0])
            route.fulfill(content_type="application/json", body=json.dumps({"id": self.asked[-1], "title": "Card " + self.asked[-1], "errata": "", "formats": [], "versions": [],
                "version": {"kind": "current", "label": "Current text", "code": ""}, "texts": [{"text": "The text of " + self.asked[-1], "back": False}]}))
        elif "/replay/" in path:
            route.fulfill(body=data, content_type="text/xml")
        elif path.endswith("/cardFacts"):
            route.fulfill(content_type="application/json", body=json.dumps({i: {"title": "Card " + i, "category": "EFFECT", "virtual": False} for i in query["ids"][0].split(",")}))
        elif "/gemp-swccg-server/game/" in path:
            self.errors.append("a replay asked the server about a running game: " + path)
            route.fulfill(status=500, body="")
        elif "/gemp-swccg-server" in path:
            route.fulfill(body="<x/>", content_type="text/xml")
        elif os.path.isfile(local):
            route.fulfill(path=local, content_type=mimetypes.guess_type(local)[0] or "text/plain")
        elif re.search(r"\.(gif|jpe?g|png|webp)$", path, re.I):
            route.fulfill(body=PICTURE, content_type="image/svg+xml")
        else:
            route.fulfill(status=404, body="")

    def __enter__(self):
        return self

    def __exit__(self, *_):
        self.browser.close()

    def go(self, script):
        """Presses a button (or runs a script) and waits until the replay stands still."""
        self.page.evaluate("() => { " + script + " }")
        self.page.wait_for_function("!ui.replay.seeking && !ui.replay.playing && $('#main').queue().length === 0", timeout=300000)
        return self.board()

    def board(self):
        return self.page.evaluate(BOARD)

    def at(self):
        return self.page.evaluate("ui.replay.at")

    def picture(self, name):
        if OUT:
            os.makedirs(OUT, exist_ok=True)
            self.page.wait_for_timeout(400)
            self.page.screenshot(path=os.path.join(OUT, name + ".png"))


def details(t, number):
    """The inspector of a card, as text."""
    t.page.evaluate("(id) => ui.displayCardInfo($('.card:cardId(' + id + ')').data('card'))", number)
    t.page.wait_for_timeout(400)
    text = t.page.evaluate("$('.card-detail').text()")
    t.page.evaluate("ui.cardInfoDialog.close()")
    return text


def game(p, name, data, end, view):
    label = f"{name}, {view}"
    root = ET.fromstring(data)
    events = root.findall("ge")
    total = len(events)
    with Page(p, data, view) as t:
        t.page.evaluate("ui.animations.replaySpeed = 0.00001")
        played, state = {}, {}
        turns = t.page.evaluate("ui.replay.turns")
        moments = [turns[1]["at"], turns[len(turns) // 2]["at"], total - 5]
        started = time.time()
        # Played as somebody watches it, stopping at the three moments
        for moment in moments + [total]:
            t.page.evaluate(f"ui.replay.until = null; ui.replay.playing = true; ui.replay.until = {moment}; ui.replay.playNext()")
            t.page.wait_for_function("!ui.replay.playing && $('#main').queue().length === 0", timeout=600000)
            t.page.wait_for_timeout(300)
            played[moment] = t.board()
            state[moment] = t.page.evaluate(MOMENT)
        want = sorted([[str(c[0]), c[1], c[3], c[4] if c[1] in ("AT_LOCATION", "LOCATIONS") else None] for c in end["cards"]], key=lambda c: int(c[0]))
        report(f"{label}: played to the end ({total} events, {time.time() - started:.0f} s), the table is the game's own", played[total] == want, differ(played[total], want))
        report(f"{label}: the turns", len(turns) >= 6 and all(x["number"] for x in turns) and [x["at"] for x in turns] == sorted(x["at"] for x in turns), turns)
        for moment in moments:
            started = time.time()
            back = t.go(f"ui.replay.seek({moment})")
            t.page.wait_for_timeout(300)
            now = t.page.evaluate(MOMENT)
            report(f"{label}: back from the end to {moment} ({time.time() - started:.1f} s)", back == played[moment] and now == state[moment] and short(back) == expected(events, moment), [differ(back, played[moment]), now, state[moment]])
            t.go(f"ui.replay.seek({total})")
        lines = [e.get("message") for e in events[:moments[1]] if e.get("type") == "M"]
        t.go(f"ui.replay.seek({moments[1]})")
        shown = t.page.evaluate("$('#chatBox .gameMessage').length")
        report(f"{label}: the log ends at that moment", shown == min(len(lines), 500), [shown, len(lines)])
        t.picture(f"{name}-{view}-middle")
        before = t.at()
        t.go("$('#replayStep').click()")
        after = t.at()
        report(f"{label}: one event forward", after > before and short(t.board()) == expected(events, after), [before, after])
        t.go("$('#replayStepBack').click()")
        report(f"{label}: one event back", t.at() == before and t.board() == played[moments[1]], [before, t.at()])
        here = t.page.evaluate("ui.replay.turnIndex()")
        t.go("$('#replayTurn').click()")
        report(f"{label}: the next turn", t.at() == turns[here + 1]["at"] and short(t.board()) == expected(events, t.at()), [t.at(), turns[here + 1]])
        t.go("$('#replayTurnBack').click()")
        report(f"{label}: the turn before", t.at() == turns[here]["at"] and short(t.board()) == expected(events, t.at()), t.at())
        t.go("$('#replayTurns').val('3').change()")
        report(f"{label}: a turn from the list", t.at() == turns[3]["at"] and short(t.board()) == expected(events, t.at()), t.at())

        # The inspector
        t.go(f"ui.replay.seek({total})")
        written = {}
        for e in events:
            if e.get("type") == "P":
                written = {}
            elif e.get("type") == "CI":
                written[e.get("cardId")] = t.page.evaluate("(info) => $('<div>').html(info).text()", e.get("info"))
        there = [c for c in t.board() if c[1] == "AT_LOCATION"]
        if there:
            told = details(t, there[0][0])
            card = there[0][2].replace("_BACK", "")
            good = "The text of " + card in told and "In this game" in told and (written[there[0][0]] in told if written else "At: Card" in told)
            report(f"{label}: the inspector tells about a card on table", good, told)
            if written:
                first = next(i for i, e in enumerate(events) if e.get("type") == "CI" and e.get("cardId") == there[0][0])
                t.go(f"ui.replay.seek({first})")
                if any(c[0] == there[0][0] and c[1] == "AT_LOCATION" for c in t.board()):
                    told = details(t, there[0][0])
                    report(f"{label}: and nothing of later before it was so", written[there[0][0]] not in told and "At: Card" in told, told)
                t.go(f"ui.replay.seek({moments[1]})")
        hidden = [c for c in t.board() if c[2].startswith("-1_")]
        t.asked.clear()
        told = [details(t, c[0]) for c in hidden]
        report(f"{label}: nothing about {len(hidden)} cards that lie face down", len(hidden) > 0 and not any(told) and not t.asked, [told, t.asked])
        report(f"{label}: no script failed", not t.errors, t.errors[:3])
        link = t.page.evaluate("ReplayControls.linkTo(window.location.href, ui.replay.at)")
    with Page(p, data, view, "&at=%d" % moments[0]) as t:
        report(f"{label}: a link opens at its moment", t.at() == moments[0] and t.board() == played[moments[0]] and "replayId=17$abc" in link and re.search(r"&at=\d+$", link) is not None, link)


def any_game(p, name, data, view):
    """A replay the server kept: the end, and the middle from there, are what the events say."""
    events = ET.fromstring(data).findall("ge")
    with Page(p, data, view) as t:
        for moment in (len(events), len(events) // 2):
            board = short(t.go(f"ui.replay.seek({moment})"))
            report(f"{name}, {view}: event {moment} of {len(events)}, {len(board)} cards", board == expected(events, moment), differ(board, expected(events, moment)))
        t.picture(f"{name}-{view}")
        report(f"{name}, {view}: no script failed", not t.errors, t.errors[:3])


def main():
    folder = sys.argv[1]
    with sync_playwright() as p:
        for file in sorted(f for f in os.listdir(folder) if f.endswith(".xml.gz")):
            name = file[:-len(".xml.gz")]
            data = zlib.decompress(open(os.path.join(folder, file), "rb").read()).decode()
            if not os.path.isfile(os.path.join(folder, name + ".json")):
                for view in ("original", "new"):
                    any_game(p, name, data, view)
                continue
            end = json.load(open(os.path.join(folder, name + ".json")))
            for view in ("original", "new"):
                game(p, name, data, end, view)
        if not any(f.endswith(".json") for f in os.listdir(folder)):
            print("all right" if not FAILED else f"{len(FAILED)} wrong")
            sys.exit(1 if FAILED else 0)
        with Page(p, data, "new", "&at=900", (390, 844), True) as t:
            t.picture("phone")
            t.page.locator("#replayMore").tap()
            t.page.wait_for_timeout(200)
            inside = t.page.evaluate("$('.replay button:visible, .replay select:visible, .replay img').get().every((e) => { const r = e.getBoundingClientRect(); return r.left >= 0 && r.top >= 0 && r.right <= innerWidth && r.bottom <= innerHeight && r.width > 15; })")
            t.picture("phone-open")
            report("a phone: every control is on the screen", inside and not t.errors, t.errors)
    print("all right" if not FAILED else f"{len(FAILED)} wrong")
    sys.exit(1 if FAILED else 0)


if __name__ == "__main__":
    main()
