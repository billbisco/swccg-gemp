#!/usr/bin/env python3
"""Browser checks of the game page (swccg-guild/work#1458, #25). Needs Python Playwright with Chromium; no server.

    tools/table-browser-check.py game.xml.gz [more.xml.gz ...]

Opens this checkout's game.html with a replay file (one of the server's, or one written by the test tool SeatsReplayDump)
and plain stand-in pictures, asks nothing from any network, and checks in the new table, on a desktop and a phone:
  1. the whole replay: every card on the original page is drawn exactly once, no script error, no fallback;
  2. the hand: 8, 12 and 20 cards, at three widths, chat open and closed, never scroll and are never cut off;
  3. the enlarged card of a question, in both tables: inside the window, and the page gets no scroll bar.
"""
import gzip, mimetypes, os, re, sys, urllib.parse, zlib
from playwright.sync_api import sync_playwright

WEB = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../src/gemp-swccg-async/src/main/web")
PICTURE = "<svg xmlns='http://www.w3.org/2000/svg' width='350' height='490'><rect width='350' height='490' fill='#357'/></svg>"

WATCH = """() => {
  const seen = window.SEEN = {draws: 0, missing: {}, twice: 0, scrolls: 0, fallback: false, errors: []};
  const view = gameViews.view, draw = view.draw.bind(view), error = console.error;
  console.error = (...a) => { seen.errors.push(String(a.map((x) => x && x.stack || x)).slice(0, 300)); error.apply(console, a); };
  view.draw = (model) => {
    draw(model);
    const drawn = {};
    document.querySelectorAll('#newTable [data-card]').forEach((e) => { const id = e.getAttribute('data-card'); drawn[id] = (drawn[id] || 0) + 1; });
    document.querySelectorAll('.card').forEach((e) => {
      const card = $(e).data('card');
      if (card && TableModel.HIDDEN.indexOf(card.zone) < 0 && !drawn[card.cardId]) seen.missing[card.zone + ' ' + card.blueprintId] = 1;
    });
    if (Object.values(drawn).some((n) => n > 1)) seen.twice++;
    seen.draws++;
  };
  setInterval(() => { if (gameViews.current !== 'new') seen.fallback = true; }, 200);
  ui.animations.replaySpeed = 0.0005;
  document.querySelector('#replayButton').click();
}"""
HAND = """() => {
  const hand = document.querySelector('.nt-hand'), cards = [...hand.querySelectorAll('.nt-handcard')].map((e) => e.getBoundingClientRect()), page = document.scrollingElement;
  return cards.every((r) => r.left >= 0 && r.top >= 0 && r.right <= innerWidth && r.bottom <= innerHeight) && hand.scrollWidth <= hand.clientWidth && hand.scrollHeight <= hand.clientHeight
    && cards.every((r, i) => !cards[i + 1] || cards[i + 1].top !== r.top || cards[i + 1].left - r.left >= 14) && page.scrollWidth <= innerWidth && page.scrollHeight <= innerHeight ? cards.length : -1;
}"""
PREVIEW = """() => {
  const r = ui.autoZoom.cardDisplay.baseDiv[0].getBoundingClientRect(), page = document.scrollingElement;
  return r.width > 100 && r.left >= 0 && r.top >= 0 && r.right <= innerWidth && r.bottom <= innerHeight && page.scrollWidth <= innerWidth && page.scrollHeight <= innerHeight;
}"""
FEED = """(xml) => { Array.from(new DOMParser().parseFromString('<r>' + xml + '</r>', 'text/xml').getElementsByTagName('ge')).forEach((e) => ui.processGameEvent(e, false)); $('#main').queue((next) => { ui.layoutUI(false); next(); }); }"""


def read(path):
    data = open(path, "rb").read()
    for unpack in (gzip.decompress, zlib.decompress, lambda d: zlib.decompress(d, -15), lambda d: d):
        try:
            return unpack(data).decode()
        except Exception:
            pass
    raise SystemExit("not a replay: " + path)


class Page:
    def __init__(self, playwright, xml, size, view):
        self.browser = playwright.chromium.launch()
        self.page = self.browser.new_page(viewport={"width": size[0], "height": size[1]})
        self.errors = []
        self.page.on("pageerror", lambda e: self.errors.append(str(e)[:300]))

        def answer(route):
            path = urllib.parse.unquote(urllib.parse.urlparse(route.request.url).path)
            local = os.path.join(WEB, path[len("/gemp-swccg/"):]) if path.startswith("/gemp-swccg/") else ""
            if "/replay/" in path:
                route.fulfill(body=xml, content_type="text/xml")
            elif path.endswith("/cardFacts"):
                route.fulfill(body="{}", content_type="application/json")
            elif "/gemp-swccg-server" in path:
                route.fulfill(body="<x/>", content_type="text/xml")
            elif os.path.isfile(local):
                route.fulfill(path=local, content_type=mimetypes.guess_type(local)[0] or "text/plain")
            elif re.search(r"\.(gif|jpe?g|png|webp)$", path, re.I):
                route.fulfill(body=PICTURE, content_type="image/svg+xml")
            else:
                route.fulfill(status=404, body="")

        self.page.route("**/*", answer)
        self.page.goto("http://page.test/gemp-swccg/game.html?replayId=x$x&view=" + view)
        self.page.wait_for_timeout(700)

    def __enter__(self):
        return self

    def __exit__(self, *_):
        self.browser.close()

    def feed(self, xml):
        self.page.evaluate(FEED, xml)
        self.page.wait_for_timeout(300)


def main(files):
    failed = 0

    def report(what, good, more=""):
        nonlocal failed
        failed += not good
        print(("ok    " if good else "FAILED ") + what, more)

    with sync_playwright() as p:
        for path in files:
            xml = read(path)
            count = xml.count("<ge ")
            for size in ((1440, 860), (390, 844)):
                with Page(p, xml, size, "new") as t:
                    t.page.evaluate(WATCH)
                    at = -1
                    while True:
                        t.page.wait_for_timeout(5000)
                        now = t.page.evaluate("ui.replayGameEventNextIndex")
                        if now >= count or now == at:
                            break
                        at = now
                    t.page.wait_for_timeout(500)
                    seen = t.page.evaluate("SEEN")
                    good = now >= count and seen["draws"] > 0 and not (seen["missing"] or seen["twice"] or seen["fallback"] or seen["errors"] or t.errors)
                    report(f"{os.path.basename(path)} {size[0]}: {now} of {count} events, {seen['draws']} drawings", good, "" if good else str(seen) + str(t.errors[:3]))

        start = '<gameReplay><ge type="P" allParticipantIds="you,me" participantId="me"/></gameReplay>'
        card = '<ge type="PCIP" blueprintId="1_%d" cardId="%d" participantId="me" zoneOwnerId="me" zone="HAND" locationIndex="0" horizontal="false" phase="Deploy"/>'
        for size in ((1040, 992), (1280, 720), (390, 844)):
            for chat in (True, False):
                if chat and size[0] < 700:
                    continue  # on a phone the chat closes the hand
                with Page(p, start, size, "new") as t:
                    t.feed(re.search(r"<ge .*/>", start)[0])
                    t.page.evaluate("(chat) => { const s = gameViews.settings; if (s.get('log') !== chat) s.toggle('log'); gameViews.view.handOpen = true; gameViews.changed(); }", chat)
                    have = 0
                    for n in (8, 12, 20):
                        t.feed("".join(card % (i + 1, 100 + i) for i in range(have, n)))
                        have = n
                        shown = t.page.evaluate(HAND)
                        report(f"hand of {n} at {size[0]}, chat {'open' if chat else 'closed'}", shown == n)

        parameters = lambda name, values: "".join(f'<parameter name="{name}" value="{v}"/>' for v in values)
        for view in ("original", "new"):
            for size in ((1040, 992), (1280, 720), (800, 600)):
                with Page(p, start, size, view) as t:
                    t.page.evaluate("ui.replayMode = false")
                    t.feed(re.search(r"<ge .*/>", start)[0])
                    good = True
                    for n in (1, 3, 5, 9):
                        t.page.evaluate("ui.cleanupDecision()")
                        t.feed('<ge type="D" id="1" participantId="me" decisionType="ARBITRARY_CARDS" text="Choose starting location">' + parameters("cardId", [f"temp{i}" for i in range(n)])
                               + parameters("blueprintId", [f"1_{120 + i}" for i in range(n)]) + parameters("horizontal", ["true"] * n) + parameters("selectable", ["true"] * n)
                               + parameters("testingText", ["null"] * n) + parameters("backSideTestingText", ["null"] * n) + parameters("min", [1]) + parameters("max", [1]) + "</ge>")
                        for i in range(n):
                            x, y = t.page.evaluate("(i) => { const r = $('.card:cardId(temp' + i + ')')[0].getBoundingClientRect(); return [r.left + r.width / 2, r.top + r.height / 2]; }", i)
                            t.page.mouse.move(2, 2)
                            t.page.mouse.move(x, y)
                            t.page.wait_for_function("ui.autoZoom.cardDisplay.populated && ui.autoZoom.cardDisplay.baseDiv.is(':visible')", timeout=4000)
                            t.page.wait_for_timeout(50)
                            good = t.page.evaluate(PREVIEW) and good
                    report(f"enlarged card in the {view} table at {size[0]}", good)
    print("all good" if not failed else f"{failed} failed")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
