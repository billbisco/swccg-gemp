#!/usr/bin/env python3
"""Browser checks of the game page (swccg-guild/work#1458, #25). Needs Python Playwright with Chromium; no server.

    tools/table-browser-check.py game.xml.gz [more.xml.gz ...]

Opens this checkout's game.html with a replay file (one of the server's, or one written by the test tool SeatsReplayDump)
and plain stand-in pictures, asks nothing from any network, and checks in the new table, on a desktop and a phone:
  1. the whole replay: every card on the original page is drawn exactly once, no script error, no fallback;
  2. the hand: 8, 12 and 20 cards, at three widths, chat open and closed, never scroll and are never cut off;
  3. a click counts although the table is drawn again, or its element replaced, between pressing and letting go; the
     keyboard's place and the enlarged card stay; a redraw that changes nothing replaces nothing;
  4. the enlarged card of a question, in both tables: inside the window, and the page gets no scroll bar.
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


# Forgets everything drawn, so that every element is a new one: the worst that a drawing can do
REPLACE = """() => { const v = gameViews.view; v.board[0].innerHTML = ''; v.html = v.blocksHtml = v.fightFor = v.planFor = null; v.draw(TableModel.read(ui)); }"""
# What the running clock does every second
TICK = """() => { document.querySelector('#clock1').textContent = String(Math.random()); gameViews.view.draw(TableModel.read(ui)); }"""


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


def clicks(p, report):
    three = '<ge type="P" allParticipantIds="you,me,her" participantId="me"/>'
    put = '<ge type="PCIP" blueprintId="1_%d" cardId="%s" participantId="%s" zoneOwnerId="%s" zone="%s" locationIndex="0" horizontal="false" phase="Deploy"/>'
    cards = (put % (125, "1", "me", "me", "LOCATIONS")).replace('horizontal="false"', 'horizontal="true" systemName="Tatooine"') + put % (3, "2", "me", "me", "AT_LOCATION") + put % (4, "3", "me", "me", "HAND") \
        + put % (5, "4", "me", "me", "TOP_OF_FORCE_PILE") + put % (6, "5", "me", "me", "SIDE_OF_TABLE") + put % (7, "6", "you", "you", "AT_LOCATION")
    many = lambda name, values: "".join(f'<parameter name="{name}" value="{v}"/>' for v in values)
    ids = ["1", "2", "3", "4", "5"]
    actions = '<ge type="D" id="%d" participantId="me" decisionType="CARD_ACTION_CHOICE" text="Choose Deploy action or Pass">' + many("cardId", ids) + many("actionId", range(5)) + many("actionText", ["x"] * 5) \
        + many("blueprintId", ["inPlay"] * 5) + many("testingText", ["null"] * 5) + many("backSideTestingText", ["null"] * 5) + many("horizontal", ["false"] * 5) + many("noPass", ["false"]) + "</ge>"
    select = '<ge type="D" id="%d" participantId="me" decisionType="CARD_SELECTION" text="Choose a card">' + many("min", [1]) + many("max", [1]) + many("cardId", ids) + "</ge>"
    who = '<ge type="D" id="%d" participantId="me" decisionType="MULTIPLE_CHOICE" text="Choose an opponent: Initiate battle">' + many("results", ["you", "her"]) + many("defaultIndex", [-1]) + "</ge>"
    with Page(p, '<gameReplay>' + three + '</gameReplay>', (1440, 860), "new") as t:
        page = t.page
        t.feed(three + cards)
        page.evaluate("ui.replayMode = false; ui.settingsAutoAccept = true; window.ANSWERS = []; ui.decisionFunction = (id, result) => { ANSWERS.push(String(result)); }; 0")
        page.wait_for_timeout(300)
        number = 10

        def ask(question):
            nonlocal number
            number += 1
            page.evaluate("ui.cleanupDecision(); ANSWERS.length = 0")
            t.feed(question % number)

        def press(selector, between, hold=0):
            box = page.locator(selector).first.bounding_box()
            page.mouse.move(box["x"] + box["width"] / 2, box["y"] + box["height"] / 2)
            page.mouse.down()
            for script in between:
                page.evaluate(script)
                page.wait_for_timeout(hold)
            page.mouse.up()
            page.wait_for_timeout(250)

        for name, between in (("nothing", []), ("the clock", [TICK, TICK]), ("every element replaced", [REPLACE]), ("both", [TICK, REPLACE, TICK])):
            good = True
            for card in ids:
                ask(select)
                press(f"#newTable [data-card='{card}']", between, 30)
                good = page.evaluate("ANSWERS.join()") == card and good
            ask(actions)
            press("#newTable [data-card='2']", between, 30)
            good = page.locator(".contextMenu:visible").count() == 1 and good
            page.locator(".contextMenu:visible li a").first.click()
            page.wait_for_timeout(200)
            good = page.evaluate("ANSWERS.join()") == "1" and good
            ask(who)
            press("#newTable .nt-seat[data-pick='2']", between, 30)
            good = page.evaluate("ANSWERS.join()") == "1" and good
            for _ in range(2):  # opens, closes
                before = page.locator(".nt-menu").count()
                press("[data-tool=menu]", between, 30)
                good = page.locator(".nt-menu").count() == 1 - before and good
            page.mouse.move(700, 850)
            page.wait_for_timeout(150)
            press(".nt-who[data-seat='2']", between, 30)
            good = page.evaluate("gameViews.view.seatOpen") == "her" and good
            page.evaluate("gameViews.view.seatOpen = null; gameViews.changed()")
            report(f"one answer for one click, between pressing and letting go: {name}", good)

        ask(select)
        press("#newTable [data-card='2']", ["ui.pendingDecisionId = 'later'"], 30)
        report("a press never answers a question that came after it", page.evaluate("ANSWERS.length") == 0)
        ask(select)
        press("#newTable [data-card='2']", ["0"])  # and the plain click still works after it
        report("the next click answers", page.evaluate("ANSWERS.join()") == "2")

        ask(select)
        page.mouse.move(5, 5)
        page.evaluate("""() => { window.REPLACED = 0; new MutationObserver((l) => l.forEach((m) => { REPLACED += m.removedNodes.length + m.addedNodes.length; })).observe(document.querySelector('.nt-board'), {childList: true, subtree: true});
            window.CARDS = [...document.querySelectorAll('#newTable [data-card]')]; }""")
        for _ in range(5):
            page.evaluate(TICK)
        report("the clock replaces nothing", page.evaluate("REPLACED === 0 && CARDS.every((e) => e.isConnected)"))
        t.feed(put % (8, "7", "me", "me", "AT_LOCATION") + put % (9, "8", "me", "me", "HAND") + '<ge type="MCIP" cardId="5" participantId="me" zoneOwnerId="me" zone="AT_LOCATION" locationIndex="0"/>')
        page.wait_for_timeout(200)
        report("new and moved cards leave the others in place", page.evaluate("CARDS.filter((e) => e.getAttribute('data-card') !== '5').every((e) => e.isConnected) && document.querySelectorAll('#newTable [data-card]').length === CARDS.length + 2"))

        page.evaluate("document.querySelector(\"#newTable [data-card='3']\").focus()")
        page.evaluate(TICK)
        t.feed('<ge type="MCIP" cardId="3" participantId="me" zoneOwnerId="me" zone="AT_LOCATION" locationIndex="0"/>')
        report("the keyboard stays on its card, also when it goes from the hand to the table", page.evaluate("document.activeElement.getAttribute('data-card')") == "3")
        page.keyboard.press("Enter")
        page.wait_for_timeout(200)
        report("and Enter chooses it", page.evaluate("ANSWERS.join()") == "3")
        box = page.locator("#newTable [data-card='6']").bounding_box()
        page.mouse.move(box["x"] + 20, box["y"] + 20)
        page.wait_for_timeout(200)
        for script in (TICK, REPLACE):
            page.evaluate(script)
        shown = page.evaluate("document.querySelector('#newTableReader').classList.contains('nt-open')")
        t.feed('<ge type="RCFP" otherCardIds="6" participantId="you"/>')
        report("the enlarged card stays while its card does", shown and not page.evaluate("document.querySelector('#newTableReader').classList.contains('nt-open')"))
        report("no errors in all this", not t.errors, "" if not t.errors else str(t.errors[:3]))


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

        clicks(p, report)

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
