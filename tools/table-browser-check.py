#!/usr/bin/env python3
"""Browser checks of the game page (ticket 1458, #25). Needs Python Playwright with Chromium; no server.

    tools/table-browser-check.py game.xml.gz [more.xml.gz ...] [games|table|play|phones ...]

The words after the files are parts: games (1), table (2, 6 and what stands on the table), play (3 to 5, 7), phones (8); none: all of them.

Opens this checkout's game.html with a replay file (one of the server's, or one written by the test tool SeatsReplayDump)
and plain stand-in pictures, asks nothing from any network, and checks in the new table, on a desktop and a phone:
  1. the whole replay: every card on the original page is drawn exactly once, no script error, no fallback;
     and at up to 120 of its questions everything that can be chosen can be pressed (watchers' files have no questions);
  2. the hand: 8, 12 and 20 cards, at three widths, chat open and closed, never scroll and are never cut off;
  3. a click counts although the table is drawn again, or its element replaced, between pressing and letting go; the
     keyboard's place and the enlarged card stay; a redraw that changes nothing replaces nothing;
  4. a question that ends without its answer (conceding, out of time, the game is over) leaves the page, which goes on;
  5. what else the original offers: ordering the hand by dragging, a menu of actions that closes with a click elsewhere,
     the other side of a card, the auto-zoom switch, a used card that flashes, Frozen Assets, the clocks; with a finger:
     ordering the hand, details by holding, the other side, a face-down stack; background and foil; a large window;
     whom?: strips glow, the list of the players asked about, with their numbers; the marks explained; the keyboard;
     a battle with several players on a side, whom to battle and whether to help (made-up events, docs/multiplayer.md);
     the words on cards (Hit, Missing, ...), the end of a big game, being out of it early, a watcher who changes places;
  6. the enlarged card of a question, in both tables: inside the window, and the page gets no scroll bar;
  7. pictures: the small ones, the whole scan where a card is shown large or has no small one; simple graphics: by itself
     only when the browser asks for less movement, and the same cards in the same places, seen as long;
  8. real phones, whose page is as wide as it says: the New table unless the player chose Classic, upright and sideways; the
     hand makes room for a question about the table, opens for one about the hand, and leaves my piles in sight.
"""
# run-checks: arguments {games}/tables/1v1-wc96-1-p1.xml.gz {games}/tables/ffa3-wc96-1-p1.xml.gz {games}/tables/three-p1.xml.gz {part}
# run-checks: parts games table play phones
import gzip, os, re, sys, urllib.parse, zlib
import check_browser
from check_browser import launch, send_file, sync_playwright

WEB = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../src/gemp-swccg-async/src/main/web")
PICTURE = "<svg xmlns='http://www.w3.org/2000/svg' width='350' height='490'><rect width='350' height='490' fill='#357'/></svg>"

WATCH = """() => {
  const seen = window.SEEN = {draws: 0, missing: {}, twice: 0, scrolls: 0, fallback: false, errors: []};
  const view = gameViews.view, draw = view.draw.bind(view), error = console.error;
  console.error = (...a) => { seen.errors.push(String(a.map((x) => x && x.stack || x)).slice(0, 300)); error.apply(console, a); };
  view.draw = (model) => {
    draw(model);
    view.fit(true); // a new plan of the table is otherwise drawn a moment later
    const drawn = {};
    document.querySelectorAll('#newTable [data-card]').forEach((e) => { const id = e.getAttribute('data-card'); drawn[id] = (drawn[id] || 0) + 1; });
    document.querySelectorAll('.card').forEach((e) => {
      const card = $(e).data('card');
      if (card && !TableModel.isHidden(card) && !drawn[card.cardId]) seen.missing[card.zone + ' ' + card.blueprintId] = 1;
    });
    if (Object.values(drawn).some((n) => n > 1)) seen.twice++;
    seen.draws++;
  };
  setInterval(() => { if (gameViews.current !== 'new') seen.fallback = true; }, 200);
  ui.animations.replaySpeed = 0.0005;
  document.querySelector('#replayButton').click();
}"""
HAND = """() => {
  // Held as a fan the cards lean and may reach out of their strip, but not out of the window
  const hand = document.querySelector('.nt-hand'), fan = !!hand.querySelector('.nt-face'), page = document.scrollingElement;
  const cards = [...hand.querySelectorAll(fan ? '.nt-face' : '.nt-handcard')].map((e) => e.getBoundingClientRect());
  return cards.every((r) => r.left >= 0 && r.top >= 0 && r.right <= innerWidth && r.bottom <= innerHeight) && (fan || hand.scrollWidth <= hand.clientWidth && hand.scrollHeight <= hand.clientHeight)
    && cards.every((r, i) => !cards[i + 1] || Math.abs(cards[i + 1].top - r.top) > r.height / 2 || cards[i + 1].left - r.left >= 14) && page.scrollWidth <= innerWidth && page.scrollHeight <= innerHeight ? cards.length : -1;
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
    def __init__(self, playwright, xml, size, view, server=None, touch=False, **more):
        """server: a game instead of a replay; it answers (what, parameters) with xml."""
        self.browser = launch(playwright)
        self.page = self.browser.new_page(viewport={"width": size[0], "height": size[1]}, has_touch=touch, **more)
        self.errors = []
        self.page.on("pageerror", lambda e: self.errors.append(str(e)[:300]))

        def answer(route):
            path = urllib.parse.unquote(urllib.parse.urlparse(route.request.url).path)
            local = os.path.join(WEB, path[len("/gemp-swccg/"):]) if path.startswith("/gemp-swccg/") else ""
            if server and "/gemp-swccg-server/game/1" in path:
                request = route.request
                what = path.split("/game/1")[1] or ("/start" if request.method == "GET" else "/poll")
                body = server(what, urllib.parse.parse_qs(request.post_data or "", keep_blank_values=True))
                route.fulfill(body=body, content_type="application/json" if body.startswith("{") else "text/xml")
            elif server and "/chat/" in path:
                route.fulfill(body='<chat roomName="Game1"/>', content_type="text/xml")
            elif "/replay/" in path:
                route.fulfill(body=xml, content_type="text/xml")
            elif path.endswith("/cardFacts"):
                route.fulfill(body="{}", content_type="application/json")
            elif "/gemp-swccg-server" in path:
                route.fulfill(body="<x/>", content_type="text/xml")
            elif os.path.isfile(local):
                send_file(route, local)
            elif re.search(r"\.(gif|jpe?g|png|webp)$", path, re.I):
                route.fulfill(body=PICTURE, content_type="image/svg+xml")
            else:
                route.fulfill(status=404, body="")

        self.page.route("**/*", answer)
        self.page.goto("http://page.test/gemp-swccg/game.html?" + ("gameId=1&participantId=me" if server else "replayId=x$x") + "&view=" + view)
        self.page.wait_for_timeout(700)

    def __enter__(self):
        return self

    def __exit__(self, *_):
        self.browser.close()

    def feed(self, xml):
        self.page.evaluate(FEED, xml)
        self.page.wait_for_timeout(300)


# What can be chosen and cannot be pressed anywhere, also after scrolling to it: [card id, what lies on it]
COVERED = """(hand) => [...document.querySelectorAll('#newTable .nt-can')].filter((e) => !!e.closest('.nt-hand') === hand || innerWidth > 700).map((e) => {
  e.scrollIntoView({block: 'nearest', inline: 'nearest'});
  if (e.closest('.nt-folded.nt-pick, .nt-place-folded.nt-pick')) return null; // its system is a tile that glows: a tap opens it
  const r = e.getBoundingClientRect(); let on = r.width ? '' : 'not shown';
  for (const x of [.5, .1, .9, .3, .7]) for (const y of [.5, .1, .9, .3, .7]) {
    const hit = document.elementFromPoint(r.left + x * r.width, r.top + y * r.height);
    if (hit && (hit === e || e.contains(hit) || hit.closest('.nt-can') === e)) return null;
    if (hit && !on) on = hit.className || hit.nodeName;
  }
  return [e.dataset.card || e.dataset.pick, String(on)];
}).filter(Boolean)"""


def reachable(page):
    """Everything that can be chosen now has a point where a press hits it; on a phone the hand is opened for its cards."""
    covered = page.evaluate(COVERED, False)
    if page.evaluate("innerWidth <= 700 && !!document.querySelector('#newTable .nt-hand .nt-can')"):
        page.evaluate("gameViews.view.handOpen = true; gameViews.view.draw(TableModel.read(ui))")
        page.wait_for_timeout(80)
        covered += page.evaluate(COVERED, True)
        page.evaluate("gameViews.view.handOpen = false; gameViews.view.draw(TableModel.read(ui))")
    return covered


def every_question(p, path, xml, size, report, most=120):
    """The questions of a recorded game, asked again: what can be chosen can be pressed."""
    events = re.findall(r"<ge\b[^>]*?/>|<ge\b[^>]*?>.*?</ge>", xml, re.S)
    asked = [i for i, e in enumerate(events) if 'type="D"' in e and 'decisionType="CARD' in e and 'name="cardId"' in e]
    asked = set(asked[::max(1, len(asked) // most)])
    with Page(p, xml, size, "new") as t:
        page, wrong, waiting, chosen = t.page, [], [], 0
        page.evaluate("$('.replay').hide(); ui.replayMode = false; ui.decisionFunction = () => {}; 0")
        for i, event in enumerate(events):
            if 'type="D"' not in event:
                waiting.append(event)
            elif i in asked:
                page.evaluate(FEED, "".join(waiting) + event)
                waiting = []
                page.wait_for_timeout(220)
                chosen += page.evaluate("document.querySelectorAll('#newTable .nt-can').length")
                covered = reachable(page)
                if covered:
                    wrong.append([i, re.search(r'text="([^"]*)"', event)[1][:50], covered[:3]])
                page.evaluate("ui.cleanupDecision()")
        report(f"{os.path.basename(path)} {size[0]}: everything to choose can be pressed, {len(asked)} questions, {chosen} choices", chosen > 0 and not wrong, "" if not wrong else str(wrong[:4]))


def sabacc_of_two(p, report):
    """Two of eight play sabacc; the player asked has a full hand and must choose from it."""
    ids = [f"p{i}" for i in range(1, 9)]
    put = '<ge type="PCIP" blueprintId="1_%d" cardId="%s" participantId="%s" zoneOwnerId="%s" zone="%s" locationIndex="0" horizontal="%s" phase="Control"%s/>'
    for total in ("0", "-1"):
        table = f'<ge type="P" allParticipantIds="{",".join(ids)}" participantId="p8" teams="0,1,0,1,0,1,0,1" sides="{",".join(["DARK", "LIGHT"] * 4)}"/>' + put % (290, "500", "p1", "p1", "LOCATIONS", "true", ' systemName="Tatooine"') \
            + "".join(put % (3 + i, f"{i}1", n, n, "AT_LOCATION", "false", "") for i, n in enumerate(ids, 1)) + '<ge type="SS"/>' + "".join(put % (20 + i, f"9{i}", "p8", "p8", "SABACC_HAND", "false", "") for i in range(6)) \
            + '<ge type="GS" cardStates="">' + "".join(f'<playerZones name="{n}" HAND="4" RESERVE_DECK="20" forceGeneration="5" SABACC_HAND="{3 if n == "p1" else 6 if n == "p8" else 0}" sabaccTotal="{"-2" if n == "p1" else 14 if n == "p8" else total}"/>' for n in ids) + "<darkPowerAtLocations/><lightPowerAtLocations/></ge>"
        ask = '<ge type="D" id="3" participantId="p8" decisionType="CARD_SELECTION" text="Choose card to place in Used Pile"><parameter name="min" value="1"/><parameter name="max" value="1"/>' + "".join(f'<parameter name="cardId" value="9{i}"/>' for i in range(6)) + "</ge>"
        for size in ((1280, 860), (1920, 1080), (390, 844), (360, 640)):
            with Page(p, '<gameReplay><ge type="P" allParticipantIds="p1,p2,p3" participantId="p1"/></gameReplay>', size, "new") as t:
                t.page.evaluate("$('.replay').hide(); ui.replayMode = false; ui.decisionFunction = () => {}; 0")
                t.feed(table + ask)
                t.page.wait_for_timeout(600)
                seen = t.page.evaluate("[document.querySelectorAll('.nt-fight-panel .nt-fside').length, document.querySelectorAll('.nt-fight-panel .nt-can').length]")
                covered = reachable(t.page)
                t.page.screenshot(path=f"/tmp/sabacc-{size[0]}.png")
                report(f"sabacc of two among eight, the hand can be chosen: {size[0]}", seen == [2, 6] and not covered and not t.errors, str([seen, covered, t.errors[:2]]))


def teams_and_races(p, report):
    """Three teams: their strips in frames with names, which team one chooses from; a Podrace of several in one line."""
    ids = [f"p{i}" for i in range(1, 7)]
    seats = f'<ge type="P" allParticipantIds="{",".join(ids)}" participantId="p1" teams="0,1,2,0,1,2" sides="DARK,LIGHT,DARK,LIGHT,DARK,LIGHT"/>'
    stats = lambda more, race: '<ge type="GS" cardStates="">' + "".join(f'<playerZones name="{n}" HAND="4" RESERVE_DECK="20" forceGeneration="5" raceTotal="{race[i]}"/>' for i, n in enumerate(ids)) + "<darkPowerAtLocations/><lightPowerAtLocations/>" + more + "</ge>"
    whom = '<ge type="D" id="4" participantId="p1" decisionType="MULTIPLE_CHOICE" text="Force drain: whom?">' + "".join(f'<parameter name="results" value="{n}"/>' for n in ("p2", "p3", "p5", "p6")) + '<parameter name="defaultIndex" value="-1"/></ge>'
    for size in ((1280, 860), (1920, 1080), (390, 844)):
        with Page(p, '<gameReplay><ge type="P" allParticipantIds="p1,p2,p3" participantId="p1"/></gameReplay>', size, "new") as t:
            page = t.page
            page.evaluate("$('.replay').hide(); ui.replayMode = false; ui.decisionFunction = () => {}; 0")
            t.feed(seats + stats("", [-1] * 6) + whom)
            page.wait_for_timeout(200)
            seen = page.evaluate("[$('.nt-teambox:not(.nt-yours)').map((i, e) => $(e).find('.nt-teamname').text() + $(e).find('.nt-num').text()).get(), $('.nt-teamname').last().text(), $('.nt-answer').map((i, e) => $(e).find('.nt-num').text() + $(e).find('.nt-teamtag').text()).get().join(), $('.nt-race').length]")
            report(f"three teams: {size[0]}", seen == [["Team 225", "Team 336"], "Your team", "2Team 2,5Team 2,3Team 3,6Team 3", 0] and not t.errors, str(seen) + str(t.errors[:2]))
            page.evaluate("ui.cleanupDecision(); ui.smallDialog.dialog('close')")
            line = "[$('.nt-racer').map((i, e) => $(e).find('.nt-num').text() + ':' + $(e).find('.nt-racetotal').text()).get().join(), $('.nt-racenote').text(), (() => { const r = document.querySelector('.nt-race').getBoundingClientRect(), m = document.querySelector('.nt-middle').getBoundingClientRect(); return r.left >= 0 && r.right <= innerWidth && r.bottom <= m.top + 1 && r.height < 90; })()]"
            seen = []
            for more, race in (("", [0, 12, 0, 7, 0, 0]), ('<podrace racers="p1,p2,p4" controlOf="p3"/>', [0, 12, 0, 17, 0, 0]), ('<podrace racers="p1,p2,p4" winner="p4" losers="p1"/>', [0, 12, 0, 27, 0, 0])):
                t.feed(stats(more, race))
                page.wait_for_timeout(200)
                seen.append(page.evaluate(line))
                page.screenshot(path=f"/tmp/race-{size[0]}.png")
            good = seen == [["2:12,4:7", "", True], ["4:17,2:12,1:0", "Next destiny: control phase of 3p3", True], ["4:27,2:12,1:0", "Winner: 4p4Loser: 1p1", True]]
            t.feed(stats("", [-1] * 6))
            report(f"a Podrace of several: {size[0]}", good and page.evaluate("$('.nt-race').length") == 0, str(seen))


def big_log_and_strips(p, report):
    """More than two players: a series of activated Force is one line that opens; the cards on a small strip are a count."""
    ids = [f"p{i}" for i in range(1, 9)]
    say = lambda who, n, more=" from Force generation": f'<ge type="M" message="{who} activated 1 Force ({n} total Force activated{more})"/>'
    put = '<ge type="PCIP" blueprintId="1_%d" cardId="%d" participantId="p2" zoneOwnerId="p2" zone="SIDE_OF_TABLE" locationIndex="0" horizontal="false" phase="Control"/>'
    log = "".join(say("p2", n) for n in range(1, 10)) + say("p2", 1, "") + say("p3", 1) + say("p3", 2) + '<ge type="M" message="p3 draws a card"/>' + say("p3", 3)
    for count in (8, 2):
        with Page(p, '<gameReplay><ge type="P" allParticipantIds="p1,p2,p3" participantId="p1"/></gameReplay>', (1280, 860), "new") as t:
            t.page.evaluate("$('.gameMessage').remove()")
            t.feed(f'<ge type="P" allParticipantIds="{",".join(ids[:count])}" participantId="p1"/>' + "".join(put % (30 + i, 700 + i) for i in range(5)) + log)
            t.page.wait_for_timeout(300)
            seen = t.page.evaluate("[$('.gameMessage').map((i, e) => $(e).find('summary').text() || $(e).text()).get(), $('.gameMessage details > div').length, $('.nt-last').attr('title')]")
            if count == 2:
                report("the log of a game for two is as before", len(seen[0]) == 14 and seen[1] == 0, str(seen))
                continue
            report("activated Force in a big game is one line, with its history", seen[0] == ["p2 activated 9 Force from Force generation", "p2 activated 1 Force (1 total Force activated)", "p3 activated 2 Force from Force generation", "p3 draws a card", "p3 activated 1 Force (3 total Force activated from Force generation)"] and seen[1] == 11 and seen[2] == seen[0][4], str(seen))
            strip = "[...document.querySelectorAll('.nt-slot .nt-side .nt-unit')].filter((e) => e.offsetWidth).map((e) => e.getBoundingClientRect().bottom <= e.closest('.nt-seat').getBoundingClientRect().bottom + 1)"
            closed = t.page.evaluate(f"[{strip}.length, $('.nt-sidecount:visible').text()]")
            t.page.locator(".nt-who[data-seat='1']").click()
            t.page.wait_for_timeout(200)
            opened = t.page.evaluate(strip)
            report("the cards on a small strip: a count, whole when opened", closed == [0, "5 cards"] and opened == [True] * 5, str([closed, opened]))
            t.page.evaluate("gameViews.view.seatOpen = null; $('.replay').hide(); ui.replayMode = false; ui.decisionFunction = () => {}; gameViews.changed()")
            t.page.mouse.move(640, 500)
            t.page.wait_for_timeout(200)
            strip = t.page.locator(".nt-who[data-seat='2']").bounding_box()
            t.page.mouse.move(strip["x"] + 40, strip["y"] + 8)
            t.page.wait_for_timeout(600)
            pointed = t.page.evaluate("$('.nt-open').length")
            t.feed('<ge type="D" id="3" participantId="p1" decisionType="CARD_SELECTION" text="Choose a card"><parameter name="min" value="1"/><parameter name="max" value="1"/><parameter name="cardId" value="700"/><parameter name="cardId" value="701"/></ge>')
            t.page.wait_for_timeout(500)
            t.page.mouse.move(strip["x"] + 60, strip["y"] + 12)
            t.page.wait_for_timeout(500)
            report("a strip under the mouse opens, but not over one with a card to choose", pointed == 1 and t.page.evaluate("$('.nt-open').length") == 0 and not reachable(t.page), str(pointed))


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
        page.evaluate("$('.replay').hide(); ui.replayMode = false; ui.settingsAutoAccept = true; window.ANSWERS = []; ui.decisionFunction = (id, result) => { ANSWERS.push(String(result)); }; 0")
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


def passing_in_advance(p, report):
    """docs/passing.md against a stand-in server: the control, its choices, marks, the quiet offer in a question, no countdown."""
    import json
    put = '<ge type="PCIP" blueprintId="1_%d" cardId="%d" participantId="%s" zoneOwnerId="%s" zone="%s" locationIndex="0" horizontal="%s" phase="Deploy"%s/>'
    many = lambda name, values: "".join(f'<parameter name="{name}" value="{v}"/>' for v in values)
    ask = lambda number, standing: f'<ge type="D" id="{number}" participantId="me" decisionType="CARD_ACTION_CHOICE" text="Optional responses">' + many("cardId", [1]) + many("blueprintId", ["inPlay"]) + many("actionId", [0]) + many("actionText", ["x"]) \
        + many("testingText", ["null"]) + many("backSideTestingText", ["null"]) + many("horizontal", ["false"]) + many("noPass", ["false"]) + many("yourTurn", ["false"]) + many("autoPassEligible", ["true"]) + many("standing", [standing]) + "</ge>"
    for players, view, size in (("you,me,her", "new", (1280, 860)), ("you,me,her", "new", (390, 844)), ("you,me", "original", (1280, 860))):
        state = {"preset": "CONCERNS_ME" if "her" in players else "EVERY_TIME", "until": "NONE", "next": False, "kept": True, "cards": [], "passedCount": 2, "passed": [{"what": "you plays <b>Sense", "could": [{"card": "1_3", "title": "Biggs <i>"}]}]}
        log = []

        def server(what, parameters):
            if what == "/passing":
                d = {k: v[0] for k, v in parameters.items()}
                if "do" in d:
                    log.append(" ".join(d[k] for k in ("do", "value", "card", "keep") if k in d))
                    if d["do"] in ("preset", "until"):
                        state[d["do"]] = d["value"]
                    elif d["do"] == "card":
                        state["cards"] = [{"card": d["card"], "title": "Biggs", "value": d["value"], "kept": d["keep"] == "true"}] if d["value"] != "NONE" else []
                return json.dumps(state)
            if what == "/start":
                return f'<gameState cn="1"><ge type="P" allParticipantIds="{players}" participantId="me"/><ge type="TC" participantId="you"/>' + put % (125, 9, "me", "me", "LOCATIONS", "true", ' systemName="Hoth"') + put % (3, 1, "me", "me", "AT_LOCATION", "false", "") + "</gameState>"
            if "decisionId" in parameters:
                log.append("answer " + parameters.get("decisionValue", [""])[0])
            return '<update cn="1"/>'

        with Page(p, "", size, view, server=server) as t:
            page = t.page
            page.wait_for_timeout(900)
            press = lambda selector: (page.locator(selector).first.click(), page.wait_for_timeout(300))
            if view == "original":
                seen = page.evaluate("[$('#passingPreset').val(), $('.passingSettings button').length, $('#main .passingSettings').length, ui.passing.countdownAllowed()]")
                page.evaluate("$('.passingSettings [data-until=TURN]').click()")
                page.wait_for_timeout(300)
                report("the original table: preset and two buttons in its settings", seen == ["EVERY_TIME", 2, 1, True] and log == ["until TURN"] and "Stop" in page.evaluate("$('.passingSettings [data-until=TURN]').text()"), str([seen, log]))
                continue
            report(f"passing: the hint, once: {size[0]}", page.locator(".nt-passhint").count() == 1)
            press("[data-tool=hintread]")
            press(".nt-passed")
            seen = page.evaluate("[$('.nt-passhint').length, $('.nt-passlist li > div').text(), $('.nt-presets [aria-pressed=true]').attr('data-preset')]")
            press("[data-mark='ALWAYS 1_3']")
            report(f"passing: what was passed, and always ask: {size[0]}", seen == [0, "you plays <b>Sense", "CONCERNS_ME"] and log == ["card ALWAYS 1_3 false"] and page.evaluate("document.querySelectorAll('.nt-table .nt-ask-always').length") == 1, str([seen, log]))
            press(".nt-askpanel [data-tool=asking]")
            page.evaluate("ui.mouseInAlertBox = true; ui.settingsAutoPassOpponentsTurnEnabled = true")
            t.feed(ask(5, "false"))
            plain = page.locator(".dontAskAgain").count()
            press(".nt-askstate")
            press("[data-tool=passturn]")
            page.wait_for_timeout(300)
            report(f"passing until my turn passes the open question, after the server knows: {size[0]}", plain == 0 and log[1:] == ["until TURN", "answer "] and page.evaluate("$('.nt-askstate span').text()") == "Passing until your turn", str(log))
            press(".nt-askstate")
            t.feed(ask(6, "true"))
            waits = page.evaluate("ui.decisionCountdownInProgress || ui.decisionCountdownReadyToRestart")
            press(".dontAskAgain")
            page.wait_for_timeout(300)
            report(f"a question of standing options only: never again, and no countdown: {size[0]}", not waits and log[3] == "until NONE" and sorted(log[4:]) == ["answer ", "card NEVER 1_3 false"] and not t.errors, str([waits, log, t.errors[:2]]))


def no_long_wait(p, report):
    """Many moves of others in one go: with more than two players the question after them comes soon, and nothing is lost."""
    ask = lambda number: f'<ge type="D" id="{number}" participantId="me" decisionType="CARD_ACTION_CHOICE" text="Optional responses"><parameter name="noPass" value="false"/><parameter name="cardId" value="1"/><parameter name="actionId" value="0"/><parameter name="actionText" value="x"/><parameter name="blueprintId" value="1_3"/>' \
        '<parameter name="testingText" value="null"/><parameter name="backSideTestingText" value="null"/><parameter name="horizontal" value="false"/></ge>'
    put = '<ge type="PCIP" blueprintId="1_%d" cardId="%d" participantId="%s" zoneOwnerId="%s" zone="%s" locationIndex="0" horizontal="%s" phase="Deploy"%s/>'
    moves = "".join(put % (3 + i, 10 + i, "you", "you", "AT_LOCATION", "false", "") + f'<ge type="M" message="you deploys card {i}"/>' + ('<ge type="CAC" participantId="you" cardId="10" otherCardIds="1"/>' if i % 3 == 0 else "") for i in range(24))
    for players in ("you,me,her", "you,me"):
        answered = []

        def server(what, parameters):
            if what == "/start":
                return f'<gameState cn="1"><ge type="P" allParticipantIds="{players}" participantId="me"/>' + put % (125, 9, "me", "me", "LOCATIONS", "true", ' systemName="Hoth"') + put % (3, 1, "me", "me", "AT_LOCATION", "false", "") + ask(5) + "</gameState>"
            if "decisionId" in parameters and not answered:
                answered.append(1)
                return f'<update cn="1">{moves}{ask(6)}</update>'
            return '<update cn="1"/>'

        with Page(p, "", (1280, 860), "new", server=server) as t:
            page = t.page
            page.wait_for_timeout(1200)
            page.evaluate("""() => { window.T = {}; ui.decisionFunction(5, ''); const from = Date.now(); const watch = setInterval(() => {
                if (!T.title && document.title === 'Waiting for your decision') T.title = Date.now() - from;
                if (ui.pendingDecisionId === '6') { T.asked = Date.now() - from; T.messages = $('.gameMessage').length; T.cards = document.querySelectorAll('#newTable .nt-table [data-card]').length; clearInterval(watch); } }, 20); }""")
            page.wait_for_timeout(600)
            page.evaluate("document.title = 'Game of Gemp-Swccg'")
            for _ in range(60):
                page.wait_for_timeout(500)
                if page.evaluate("T.asked"):
                    break
            page.wait_for_timeout(1500)
            seen = page.evaluate("[T.asked, T.messages, document.querySelectorAll('#newTable .nt-table [data-card]').length, document.title, T.title || 0]")
            if players == "you,me":
                report("two players: every move is played as before", seen[0] is not None and seen[0] > 8000 and seen[1] == 24 and seen[2] == 26, str(seen))
            else:
                report("more than two: the question comes soon after many moves, the log and the table are complete", seen[0] is not None and seen[0] < 4000 and seen[1:3] == [24, 26] and not t.errors, str(seen) + str(t.errors[:2]))
                report("the title waits for the question", seen[4] == 0 or seen[4] >= seen[0] - 700, str(seen))


def questions(p, report):
    """A stand-in server with one open question; the events after it are only sent when the page asks for them."""
    ids = ["1", "2"]
    ask = lambda number: f'<ge type="D" id="{number}" participantId="me" decisionType="CARD_SELECTION" text="Choose Force to lose"><parameter name="min" value="1"/><parameter name="max" value="1"/>' + "".join(f'<parameter name="cardId" value="{i}"/>' for i in ids) + "</ge>"
    dialog = '<ge type="D" id="7" participantId="me" decisionType="MULTIPLE_CHOICE" text="Choose"><parameter name="defaultIndex" value="-1"/><parameter name="results" value="Yes"/><parameter name="results" value="No"/></ge>'
    put = "".join(f'<ge type="PCIP" blueprintId="1_{i}" cardId="{i}" participantId="me" zoneOwnerId="me" zone="HAND" locationIndex="0" horizontal="false" phase="Deploy"/>' for i in ids)
    stuck = "[document.querySelectorAll('.selectableCard, .nt-can').length, [...document.querySelectorAll('.ui-dialog')].filter((d) => d.offsetHeight).length, ui.alertText.text(), ui.pendingDecisionId]"
    for players, view, question, how in (("you,me,her", "new", ask(7), "concede"), ("you,me,her", "new", dialog, "concede"), ("you,me", "original", ask(7), "concede"), ("you,me,her", "new", ask(7), "server"), ("you,me", "original", ask(7), "clock"), ("you,me", "new", ask(7), "server"), ("you,me", "new", ask(7), "open"), ("you,me,her", "new", ask(7), "open")):
        log, state = [], {"question": "7", "in": "true", "later": ""}
        many = players.count(",") > 1

        def server(what, parameters):
            log.append(what if "decisionId" not in parameters else "answer")
            if what == "/start":
                return f'<gameState cn="1"><ge type="P" allParticipantIds="{players}" participantId="me"/>{put}{question}<clocks><clock participantId="me">900</clock><clock participantId="you">900</clock></clocks></gameState>'
            if what == "/question":
                return f'<status question="{state["question"]}" in="{state["in"]}" again="true"/>'
            if what == "/concede":
                state["later"] = '<ge type="M" message="me lost due to: Conceded"/>' + (ask(8) + '<ge type="M" message="you is the winner"/>' if many else '<ge type="M" message="you is the winner"/>')
                return ""
            later, state["later"] = state["later"], ""
            return f'<update cn="1">{later}</update>'

        with Page(p, "", (1040, 860), view, server) as t:
            page = t.page
            page.wait_for_timeout(500)
            opened = page.evaluate(stuck)
            log.clear()
            if how == "concede":
                page.evaluate("document.querySelector('#concedeGame').click()")
                page.wait_for_timeout(200)
                asked = page.locator(".ui-dialog:visible", has_text="Concede this game?").count() == 1
                silent = "/concede" not in log
                page.locator(".ui-dialog-buttonpane:visible button", has_text="Concede").click()
                good = asked and silent
            else:
                good = True
                if how != "open":
                    state.update(question="", later='<ge type="M" message="you is the winner"/>', **{"in": "false" if how == "clock" else "true"})
                page.evaluate("ui.checkQuestion()")
            page.wait_for_timeout(900)
            now, chat = page.evaluate(stuck), page.evaluate("document.querySelector('#chatBox').textContent")
            if how == "open":
                good = now == opened and "/poll" not in log
            else:
                good = good and opened[3] == "7" and now == [0, 0, "", None] and "/poll" in log and "answer" not in log and "you is the winner" in chat
            report(f"a question that ended: {how}, {players.count(',') + 1} players, {'dialog' if question is dialog else 'cards'}, {view} table", good and not t.errors, "" if good else str([opened, now, log, t.errors[:2]]))


def original_offers(p, report):
    put = '<ge type="PCIP" blueprintId="%s" cardId="%s" participantId="me" zoneOwnerId="me" zone="%s" locationIndex="0" horizontal="false" phase="Deploy"/>'
    many = lambda name, values: "".join(f'<parameter name="{name}" value="{v}"/>' for v in values)
    start = '<ge type="P" allParticipantIds="you,me" participantId="me"/>'
    with Page(p, '<gameReplay>' + start + '</gameReplay>', (1280, 860), "new") as t:
        page = t.page
        opened = lambda: page.evaluate("document.querySelector('#newTableReader').classList.contains('nt-open')")
        t.feed(start + "".join(put % c for c in (("1_3", "1", "HAND"), ("1_4", "2", "HAND"), ("1_5", "3", "HAND"), ("7_300", "4", "SIDE_OF_TABLE"), ("5_23", "5", "TOP_OF_FROZEN_PILE"))))
        report("Frozen Assets is a pile", page.locator(".nt-p-frozen [data-card='5']").count() == 1)
        page.evaluate("$('.replay').hide(); ui.replayMode = false; ui.settingsAutoAccept = true; window.ANSWERS = []; ui.decisionFunction = (id, result) => { ANSWERS.push(String(result)); }; 0")
        t.feed('<ge type="D" id="5" participantId="me" decisionType="CARD_ACTION_CHOICE" text="Choose">' + many("cardId", "1" * 9) + many("actionId", range(9)) + many("actionText", [f"{word}: a long line of words that says what this action of the card does" for word in "abcdefghi"])
               + many("blueprintId", ["inPlay"] * 9) + many("testingText", ["null"] * 9) + many("backSideTestingText", ["null"] * 9) + many("horizontal", ["false"] * 9) + many("noPass", ["false"]) + "</ge>")
        order = "[...document.querySelectorAll('.nt-hand [data-card]')].map((e) => e.dataset.card).join()"
        before, first, last = page.evaluate(order), page.locator(".nt-hand [data-card]").first.bounding_box(), page.locator(".nt-hand [data-card]").last.bounding_box()
        page.mouse.move(first["x"] + 30, first["y"] + 50)
        page.mouse.down()
        page.mouse.move(last["x"] + last["width"] * .9, last["y"] + 50, steps=20)
        page.mouse.up()
        page.wait_for_timeout(200)
        after, menus = page.evaluate(order), page.locator(".contextMenu:visible").count()
        report("dragging orders the hand and answers nothing", after == before[2:] + "," + before[0] and menus == 0 and page.evaluate("ANSWERS.length") == 0, after)
        page.locator("#newTable [data-card='1']").click()
        opens = page.locator(".contextMenu:visible").count()
        report("all of a long menu on a card of the hand is inside the window", page.evaluate("[...document.querySelectorAll('.contextMenu a')].every((e) => { const r = e.getBoundingClientRect(); return r.top >= 0 && r.left >= 0 && r.right <= innerWidth && r.bottom <= innerHeight && e.scrollHeight <= e.clientHeight; })"))
        page.locator(".nt-blocks").click(position={"x": 3, "y": 3})
        page.wait_for_timeout(400)
        closes = page.locator(".contextMenu").count()
        page.locator("#newTable [data-card='1']").click()
        page.locator(".contextMenu:visible li a").nth(1).click()
        page.wait_for_timeout(200)
        report("a menu of actions opens, closes with a click elsewhere, and answers", [opens, closes, page.evaluate("ANSWERS.join()")] == [1, 0, "1"])
        page.locator("#newTable [data-card='4']").hover()
        sides = []
        for _ in range(3):
            sides.append(page.evaluate("document.querySelector('#newTableReader img').src"))
            page.keyboard.press("Shift")
        report("Shift shows a card's other side and turns it back", sides[0] != sides[1] and sides[0] == sides[2], str(sides))
        page.mouse.move(700, 600)
        page.evaluate("ui.autoZoom.showPreviewImage = false")
        page.locator("#newTable [data-card='4']").hover()
        off = not opened()
        page.mouse.move(700, 600)
        page.evaluate("ui.autoZoom.showPreviewImage = true")
        page.locator("#newTable [data-card='4']").hover()
        report("the auto-zoom switch counts", off and opened())
        page.evaluate("$('#clock-1').text('0:20').addClass('timer-danger'); gameViews.draw()")
        report("the question's clock shows, and that it is urgent", page.evaluate("document.querySelector('.nt-last .nt-danger').textContent") == "0:20")
        page.evaluate("window.LIT = 0; new MutationObserver(() => { LIT += document.querySelectorAll(\".nt-lit[data-card='4']\").length; }).observe(document.querySelector('.nt-board'), {subtree: true, attributes: true, childList: true}); ui.animations.replaySpeed = 1; ui.processGameEvent(new DOMParser().parseFromString('<ge type=\"CA\" cardId=\"4\" participantId=\"me\"/>', 'text/xml').documentElement, true)")
        page.wait_for_timeout(1500)
        report("a card whose text is used flashes", page.evaluate("LIT") > 0)
        report("no errors in all this either", not t.errors, "" if not t.errors else str(t.errors[:3]))


def fingers_and_sizes(p, report):
    put = '<ge type="PCIP" blueprintId="%s" cardId="%s" participantId="me" zoneOwnerId="me" zone="%s" locationIndex="0" horizontal="false" phase="Deploy"%s/>'
    start = '<ge type="P" allParticipantIds="you,me" participantId="me"/>'
    cards = "".join(put % c for c in (("1_3", "1", "HAND", ""), ("1_4*", "2", "HAND", ""), ("1_5", "3", "HAND", ""), ("7_300", "4", "SIDE_OF_TABLE", ""), ("5_30", "6", "SIDE_OF_TABLE", ""),
                                      ("1_50", "7", "STACKED_FACE_DOWN", ' targetCardId="6"'), ("-1_1", "8", "STACKED_FACE_DOWN", ' targetCardId="6"')))
    picture = "document.querySelector('#newTableReader img').src"
    order = "[...document.querySelectorAll('.nt-hand [data-card]')].map((e) => e.dataset.card).join()"
    with Page(p, '<gameReplay>' + start + '</gameReplay>', (390, 844), "new", touch=True) as t:
        page = t.page
        t.feed(start + cards)
        page.locator("[data-tool=hand]").tap()
        page.wait_for_timeout(200)
        if check_browser.ENGINE == "chromium":    # only there Playwright can hold a finger down and move it
            pointer = page.context.new_cdp_session(page)
            finger = lambda kind, *at: pointer.send("Input.dispatchTouchEvent", {"type": kind, "touchPoints": [{"x": at[0], "y": at[1]}] if at else []})
            first, last = page.locator(".nt-hand [data-card]").first.bounding_box(), page.locator(".nt-hand [data-card]").last.bounding_box()
            for wait, expected in ((20, "1,2,3"), (450, "2,3,1")):  # a quick swipe moves nothing
                finger("touchStart", first["x"] + 30, first["y"] + 50)
                page.wait_for_timeout(wait)
                for i in range(1, 16):
                    finger("touchMove", first["x"] + 30 + (last["x"] + last["width"] * .9 - first["x"] - 30) * i / 15, first["y"] + 50)
                finger("touchEnd")
                page.wait_for_timeout(200)
                report(f"a finger on the hand, held {wait} ms and moved", page.evaluate(order) == expected and page.locator(".ui-dialog:visible").count() == 0, page.evaluate(order))
            finger("touchStart", first["x"] + 30, first["y"] + 50)
            page.wait_for_timeout(500)
            finger("touchEnd")
            page.wait_for_timeout(300)
            report("held and let go: the details, whole on the screen", page.evaluate("(() => { const d = $('.ui-dialog:visible')[0], r = d && d.getBoundingClientRect(); return !!d && r.left >= 0 && r.right <= innerWidth && r.top >= 0 && r.bottom <= innerHeight && $('img', d).toArray().some((e) => e.offsetWidth > 150); })()"))
            page.evaluate("$('.ui-dialog-content:visible').dialog('close')")
        page.locator("[data-tool=hand]").tap()
        page.wait_for_timeout(200)
        for name, card, button in (("the other side", "4", "[data-turn]"), ("the next card of a face-down stack", "8", "[data-next]")):
            page.touchscreen.tap(12, 600)
            page.locator(f"#newTable [data-card='{card}']").tap(force=True)
            page.wait_for_timeout(150)
            seen = [page.evaluate(picture)]
            for _ in range(2):
                page.locator("#newTableReader " + button).tap()
                page.wait_for_timeout(100)
                seen.append(page.evaluate(picture))
            report("a button shows " + name + ", and the first again", seen[0] != seen[1] and seen[0] == seen[2], str(seen))
        report("no errors with fingers", not t.errors, "" if not t.errors else str(t.errors[:3]))
    with Page(p, '<gameReplay>' + start + '</gameReplay>', (1920, 1080), "new") as t:
        page = t.page
        t.feed(start + cards)
        size = page.evaluate("(() => { const w = (s) => document.querySelector(s).getBoundingClientRect(); return [w('.nt-hand .nt-handcard').width, w('.nt-mine .nt-pilecard').width, w('.nt-mine .nt-side .nt-card').width, w('.nt-middle').height, w('.nt-hand').bottom]; })()")
        report("a large window: larger hand, piles and side cards, and the table as high as before", size[0] > 85 and size[1] > 40 and size[2] > 80 and size[3] >= 765 and size[4] <= 1080, str(size))
        grounds = set()
        for ground in ("darkHive", "black", "lightGray", "systems"):
            page.evaluate("(v) => $('#gameBackgroundSetting').val(v).change()", ground)
            page.wait_for_timeout(150)
            grounds.add(page.evaluate("getComputedStyle(document.querySelector('#newTable')).background"))
        foils = []
        for foil in ("static", "none", "animated"):
            page.evaluate("(v) => $('#foilPresentation').val(v).change()", foil)
            page.wait_for_timeout(150)
            foils.append(page.evaluate("getComputedStyle(document.querySelector(\"#newTable [data-card='2']\"), '::after').backgroundImage"))
        report("background and foil follow the Settings", len(grounds) == 4 and foils[1] == "none" and len(set(foils)) == 3, str([grounds, foils]))


def words_and_ends(p, report):
    put = '<ge type="PCIP" blueprintId="1_%s" cardId="%s" participantId="%s" zoneOwnerId="%s" zone="%s" locationIndex="0" horizontal="%s" phase="Deploy"%s/>'
    stats = '<ge type="GS" cardStates="%s">' + "%s<darkPowerAtLocations/><lightPowerAtLocations/></ge>"
    zones = lambda out: "".join(f'<playerZones name="{n}" HAND="3" RESERVE_DECK="{0 if n in out else 20}" forceGeneration="5"{" outOfGame=" + chr(34) + "true" + chr(34) if n in out else ""}/>' for n in ("you", "me", "her"))
    news = "(document.querySelector('.nt-news') || {textContent: ''}).textContent"
    fits = "[...document.querySelectorAll('.nt-news button')].every((e) => { const r = e.getBoundingClientRect(); return r.left >= 0 && r.right <= innerWidth && e.contains(document.elementFromPoint(r.left + r.width / 2, r.top + r.height / 2)); }) && document.scrollingElement.scrollHeight <= innerHeight"
    say = lambda text: f'<ge type="M" message="{text}"/>'
    for size in ((1280, 860), (1920, 1080), (390, 844)):
        for receiver, team in (("me", "0,1,2"), ("me", "0,1,1"), ("me", "0,1,0"), ("nobody", "0,1,2")):
            start = f'<ge type="P" allParticipantIds="you,me,her" participantId="{receiver}" teams="{team}" sides="DARK,LIGHT,DARK"/>'
            with Page(p, '<gameReplay>' + start + '</gameReplay>', size, "new") as t:
                page = t.page
                page.evaluate("ui.replayMode = false")
                t.feed(start + put % (125, "1", "me", "me", "LOCATIONS", "true", ' systemName="Tatooine"') + put % (3, "2", "me", "me", "AT_LOCATION", "false", "") + put % (4, "3", "you", "you", "AT_LOCATION", "false", ' suspended="true"')
                       + put % (5, "4", "me", "me", "ATTACHED", "false", ' targetCardId="2"') + stats % ("2:Hit,Undercover 3:Missing 4:Captive", zones(())))
                page.wait_for_timeout(300)
                where = f"{size[0]}, {receiver}, teams {team}"
                if team == "0,1,2" and receiver == "me":
                    words = page.evaluate("[...document.querySelectorAll('.nt-note')].map((e) => [e.textContent, e.scrollWidth <= e.clientWidth, e.offsetWidth > 0])")
                    report(f"words on cards, whole: {size[0]}", sorted(w[0] for w in words) == ["Captive", "Hit", "Missing", "Undercover"] and all(w[1] and w[2] for w in words), str(words))
                if receiver == "nobody":
                    mine = "gameViews.view.model.players.filter((p) => p.mine).map((p) => p.id).join()"
                    seen = [page.evaluate(mine)]
                    for who in (2, 0):
                        page.locator(f"[data-watch='{who}'] button.nt-who, button[data-watch='{who}']").first.click()
                        page.wait_for_timeout(200)
                        seen.append(page.evaluate(mine))
                    report(f"a watcher changes places: {size[0]}", seen == ["me", "her", "you"] and page.evaluate("document.querySelectorAll('#newTable [data-card]').length") == 4, str(seen))
                    t.feed(say("you is out of the game due to: Life Force depleted") + stats % ("", zones(("you",))))
                    page.wait_for_timeout(200)
                    report(f"a watcher is never out: {size[0]}", page.evaluate(news) == "")
                else:
                    t.feed(stats % ("", zones(("me",))))
                    page.wait_for_timeout(200)
                    out = page.evaluate(news)
                    report(f"out while others play on: {where}", out.startswith("You are out of the game") and ("Your team" in out) == (team == "0,1,1") and page.evaluate(fits), out)
                    page.locator("[data-tool=watch]").click()
                    page.wait_for_timeout(200)
                    report(f"watching on: {where}", page.evaluate(news) == "")
                winners = {"0,1,2": "her is the winner", "0,1,1": "her and me are the winners", "0,1,0": "you and her are the winners"}[team]
                t.feed(say(winners + " due to: everybody else is out of the game") + "".join(say(f"line {i}") for i in range(3)))
                page.wait_for_timeout(200)
                end = page.evaluate(news)
                expected = {"0,1,2": "her wins the game", "0,1,1": "Your team won", "0,1,0": "you and her win the game"}[team]
                t.feed("".join(say(f"later {i}") for i in range(20)))
                report(f"the end: {where}", end.startswith(expected) and "Back to the hall" in end and page.evaluate(news) == end and page.evaluate(fits), end)
                report(f"no errors: {where}", not t.errors, "" if not t.errors else str(t.errors[:3]))


def whom_help_keys(p, report):
    start = '<ge type="P" allParticipantIds="you,me,her,him" participantId="me" teams="0,1,0,1" sides="DARK,LIGHT,DARK,LIGHT"/>'
    put = '<ge type="PCIP" blueprintId="%s" cardId="%s" participantId="me" zoneOwnerId="me" zone="%s" locationIndex="0" horizontal="false" phase="Deploy"/>'
    stats = '<ge type="GS" cardStates="">' + "".join(f'<playerZones name="{n}" HAND="{h}" RESERVE_DECK="{20 + h}" forceGeneration="5"/>' for n, h in (("you", 3), ("me", 4), ("her", 5), ("him", 6))) + "<darkPowerAtLocations/><lightPowerAtLocations/></ge>"
    piles = "".join(f'<ge type="PCIP" blueprintId="-1_1" cardId="{90 + i}" participantId="{n}" zoneOwnerId="{n}" zone="TOP_OF_RESERVE_DECK" horizontal="false" phase="Deploy"/>' for i, n in enumerate(("you", "me", "her", "him")))
    who = '<ge type="D" id="4" participantId="me" decisionType="MULTIPLE_CHOICE" text="&lt;div class=\'cardHint\' value=\'4_141\'&gt;Fear&lt;/div&gt; \u2013 Make opponent lose Force \u2013 whom?"><parameter name="results" value="you"/><parameter name="results" value="her"/><parameter name="defaultIndex" value="-1"/></ge>'
    for size in ((1280, 860), (1920, 1080), (390, 844)):
        with Page(p, '<gameReplay>' + start + '</gameReplay>', size, "new") as t:
            page = t.page
            page.evaluate("$('.replay').hide(); ui.replayMode = false; window.ANSWERS = []; ui.decisionFunction = (id, result) => { ANSWERS.push(String(result)); }; 0")
            t.feed(start + piles + "".join(put % c for c in (("1_3", "1", "HAND"), ("1_4", "2", "HAND"), ("1_5", "3", "SIDE_OF_TABLE"))) + stats)
            for choose in (".nt-answer >> nth=1", ".nt-seat[data-pick='2']"):
                page.evaluate("ui.cleanupDecision(); ANSWERS.length = 0")
                t.feed(who)
                asks = page.evaluate("""() => { const inside = (e) => { const r = e.getBoundingClientRect(); return r.left >= 0 && r.top >= 0 && r.right <= innerWidth && r.bottom <= innerHeight; };
                    return [document.querySelector('.nt-what').textContent, [...document.querySelectorAll('.nt-answer')].map((e) => e.textContent.replace(/\\s+/g, ' ')), [...document.querySelectorAll('.nt-seat[data-pick]')].map((e) => e.dataset.pick).join(), inside(document.querySelector('.nt-whom'))]; }""")
                page.locator(choose).click(position={"x": 12, "y": 12})
                page.wait_for_timeout(200)
                good = asks[0] == "Fear \u2013 Make opponent lose Force \u2013 whom?" and len(asks[1]) == 2 and "23 Life3 Hand23 Reserve" in asks[1][0] and asks[2] == "0,2" and asks[3]
                report(f"whom? {size[0]}, {choose[:8]}", good and page.evaluate("ANSWERS.join()") == "1" and page.locator(".nt-whom").count() == 0, str(asks))
            page.locator("[data-tool=menu]").click()
            page.wait_for_timeout(150)
            page.locator("[data-tool=help]").click()
            page.wait_for_timeout(150)
            report(f"the marks explained on one screen: {size[0]}", page.evaluate("(() => { const h = document.querySelector('.nt-help'), r = h.getBoundingClientRect(); return r.top >= 0 && r.bottom <= innerHeight && r.right <= innerWidth && h.scrollHeight <= h.clientHeight; })()"))
            page.keyboard.press("Escape")
            page.wait_for_timeout(150)
            report("Esc closes it", page.locator(".nt-menu").count() == 0)
            if size[0] == 1280:
                focus = "document.querySelector(\"#newTable [data-card='1']\").focus({focusVisible: true})"
                page.evaluate(focus)
                page.keyboard.press("Shift+ArrowRight")
                page.wait_for_timeout(200)
                report("the keyboard moves a card", page.evaluate("[...document.querySelectorAll('.nt-hand [data-card]')].map((e) => e.dataset.card).join()") == "2,1" and page.evaluate("document.activeElement.dataset.card") == "1")
                page.keyboard.press("Shift+Enter")
                page.wait_for_timeout(300)
                report("and shows its details", page.locator(".ui-dialog:visible").count() == 1)
            report("no errors", not t.errors, "" if not t.errors else str(t.errors[:3]))


def battles_of_several(p, report):
    """Events by docs/multiplayer.md, "Battles with several players"."""
    ids = [f"p{i}" for i in range(1, 9)]
    put = '<ge type="PCIP" blueprintId="1_%d" cardId="%s" participantId="%s" zoneOwnerId="%s" zone="%s" locationIndex="0" horizontal="%s" phase="Battle"%s/>'
    board = f'<ge type="P" allParticipantIds="{",".join(ids)}" participantId="p1" teams="0,1,2,3,4,5,6,7" sides="{",".join(["DARK", "LIGHT"] * 4)}"/>' + put % (290, "500", "p1", "p1", "LOCATIONS", "true", ' systemName="Tatooine"') \
        + "".join(put % (3 + 2 * i + j, f"{i}{j}", n, n, "AT_LOCATION", "false", "") for i, n in enumerate(ids, 1) for j in (1, 2))
    power = lambda each: "".join(f'<powerAtLocations name="{n}" locationIndex0="{each * i}"/>' for i, n in enumerate(ids, 1))
    stats = lambda more="", inside="": '<ge type="GS" cardStates="">' + "".join(f'<playerZones name="{n}" HAND="4" RESERVE_DECK="20" forceGeneration="5"{inside}/>' for n in ids) + "<darkPowerAtLocations/><lightPowerAtLocations/>" + power(2) + more + "</ge>"
    side = lambda name, players, total, more="": f'<battleSide side="{name}" players="{players}" power="{total}" numBattleDestiny="1" {more}/>'
    battle = '<ge type="SB" participantId="p1" locationIndex="0" otherCardIds="' + ",".join(f"{i}{j}" for i in range(1, 9) if i != 7 for j in (1, 2)) + '"/>' \
        + stats(side("attackers", "p1,p3,p5", 18, 'joined="p5" go="true" turn="p5" acted="p1" passed="p3" battleDamageRemaining="3" battleAttritionRemaining="2"') + side("defenders", "p2,p4,p6,p8", 40, 'joined="p8"'), ' battlePower="6" addedBattleDestiny="2"')
    parameters = lambda **all: "".join(f'<parameter name="{name}" value="{v}"/>' for name, values in all.items() for v in (values if isinstance(values, list) else [values]))
    options = ["p2", "p3", "p2,p3", ""]
    whom = '<ge type="D" id="%d" participantId="p1" decisionType="MULTIPLE_CHOICE" text="Battle at Cantina: whom?">' + parameters(results=[o.replace(",", " and ") or "Cancel" for o in options], choose="battle", locationIndex="0", players=options, defaultIndex="-1") + "</ge>"
    join = '<ge type="D" id="7" participantId="p1" decisionType="MULTIPLE_CHOICE" text="p2 attacks p3 at Cantina: join?">' + parameters(results=["Stay out", "Help p2", "Help p3"], choose="join", asButtons="true", locationIndex="0", attackers="p2", defenders="p3", side=["", "attackers", "defenders"]) + "</ge>"
    for size in ((1280, 860), (1920, 1080), (390, 844)):
        with Page(p, '<gameReplay><ge type="P" allParticipantIds="p1,p2,p3" participantId="p1"/></gameReplay>', size, "new") as t:
            page = t.page
            page.evaluate("$('.replay').hide(); ui.replayMode = false; window.ANSWERS = []; ui.decisionFunction = (id, result) => { ANSWERS.push(String(result)); }; 0")
            t.feed(board + stats())
            t.feed(whom % 5)
            closed = page.evaluate("document.querySelector('.nt-decide button').disabled && !document.querySelector('.nt-toggle[aria-pressed=true]')")
            page.locator(".nt-player[data-enemy='1'] .nt-chip").click()
            page.locator(".nt-toggle[data-enemy='2']").click()
            page.wait_for_timeout(150)
            sums = page.evaluate("[...document.querySelectorAll('.nt-sumline .nt-sums b')].map((e) => e.textContent).join()")
            page.locator(".nt-decide button").first.click()
            page.wait_for_timeout(200)
            report(f"whom to battle, two of them: {size[0]}", closed and sums == "2,10" and page.evaluate("ANSWERS.join()") == "2", str([closed, sums, page.evaluate("ANSWERS")]))
            page.evaluate("ui.cleanupDecision(); ANSWERS.length = 0")
            t.feed(whom % 6)
            empty = page.evaluate("!document.querySelector('.nt-toggle[aria-pressed=true]')")
            page.locator(".nt-decide button").nth(1).click()
            page.wait_for_timeout(200)
            report(f"a new question starts with nobody; Cancel: {size[0]}", empty and page.evaluate("ANSWERS.join()") == "3")
            page.evaluate("ui.cleanupDecision(); ANSWERS.length = 0")
            t.feed(join)
            sums = page.evaluate("[...document.querySelectorAll('.nt-answer .nt-sums b')].map((e) => e.textContent).join()")
            page.locator(".nt-answer").nth(1).click()
            page.wait_for_timeout(200)
            report(f"whether to help: {size[0]}", sums == "4,6,6,6,4,8" and page.evaluate("ANSWERS.join()") == "1", sums)
            page.evaluate("ui.cleanupDecision()")
            t.feed('<ge type="SB" participantId="p1" locationIndex="0" otherCardIds="11,21"/>' + stats(inside=' battlePower="6"').replace('name="p1" ', 'name="p1" battleRole="attacker" ').replace('name="p2" ', 'name="p2" battleRole="defender" ').replace('battlePower="6"', 'battlePower="-1"').replace('battleRole="attacker" HAND="4" RESERVE_DECK="20" forceGeneration="5" battlePower="-1"', 'battleRole="attacker" HAND="4" RESERVE_DECK="20" forceGeneration="5" battlePower="3"').replace('battleRole="defender" HAND="4" RESERVE_DECK="20" forceGeneration="5" battlePower="-1"', 'battleRole="defender" HAND="4" RESERVE_DECK="20" forceGeneration="5" battlePower="4"'))
            seen = page.evaluate("$('.nt-fight-panel .nt-fname').map((i, e) => $(e).find('.nt-num').text() + $(e).children('span').text()).get().join()")
            report(f"one against one says who attacked: {size[0]}", seen == "2Defender,1Attacker", seen)
            t.feed('<ge type="EB"/>' + stats())
            t.feed(battle)
            page.wait_for_timeout(400)
            seen = page.evaluate("""() => { const body = document.querySelector('.nt-fbody'), r = body.getBoundingClientRect();
                return [[...body.querySelectorAll('.nt-fside')].map((s) => [...s.querySelectorAll('.nt-party')].map((e) => e.querySelector('.nt-num').textContent + [...e.querySelectorAll('em')].map((m) => m.textContent[0]).join('') + e.querySelectorAll('[data-card]').length).join()),
                    [...body.querySelectorAll('.nt-fmain b')].map((e) => e.textContent).join(), document.querySelector('.nt-whosego').textContent, document.querySelectorAll('.nt-frest [data-card]').length,
                    [...body.querySelectorAll('.nt-party, .nt-fhead')].every((e) => { const b = e.getBoundingClientRect(); return b.left >= r.left - 1 && b.right <= r.right + 1 && b.top >= r.top - 1 && b.bottom <= r.bottom + 1; }), [...body.querySelectorAll('.nt-fbad b')].map((e) => e.textContent).join() + document.querySelector('.nt-added').textContent]; }""")
            report(f"three against four, everybody whole on the panel: {size[0]}", seen == [["22,42,62,8H2", "1A2,3P2,5HN2"], "40,18", "p5's move", 2, True, "3,2+2 battle destinies"], str(seen))
            for names, button, note in (({"min": "0", "choose": "pay", "passTo": "p5 <b>,p3"}, "Pass to p5 <b>", ""), ({"min": "1", "choose": "pay", "passTo": ""}, "", "You cannot pass: nobody after you can pay."), ({"min": "1", "choose": "pay", "passNote": "p5 has nothing <b>left</b> to forfeit"}, "", "p5 has nothing <b>left</b> to forfeit")):
                page.evaluate("ui.cleanupDecision(); ANSWERS.length = 0")
                t.feed('<ge type="D" id="8" participantId="p1" decisionType="CARD_SELECTION" text="Choose a card from battle to forfeit">' + parameters(cardId=["11", "12"], max="1", **{k: v.replace("<", "&lt;") for k, v in names.items()}) + "</ge>")
                seen = page.evaluate("[$('#Done').text(), $('.nt-question .passNote').text(), document.querySelectorAll('#newTable .nt-can').length]")
                if button:
                    page.evaluate("$('#Done').click()")  # the replay buttons of this page lie over it
                    page.wait_for_timeout(150)
                report(f"forfeiting, {'pass to the next one' if button else 'why not to pass'}: {size[0]}", seen[:2] == [button, note] and page.evaluate("ANSWERS.join('|') + ANSWERS.length") == ("1" if button else "0"), str([seen, page.evaluate("ANSWERS")]))
            page.evaluate("ui.cleanupDecision(); ANSWERS.length = 0")
            t.feed('<ge type="D" id="9" participantId="p1" decisionType="MULTIPLE_CHOICE" text="Do you want to draw 1 battle destiny?">' + parameters(results=["Yes", "No"], choose="destiny", passTo="p5,p3", defaultIndex="-1") + "</ge>")
            seen = page.evaluate("[$('.ui-dialog:visible .passNote').text(), $('.ui-dialog:visible button').text()]")
            report(f"battle destiny, who is asked next: {size[0]}", seen[0] == "If not, p5 is asked." and "YesNo" in seen[1], str(seen))
            page.wait_for_timeout(200)
            page.screenshot(path=f"/tmp/destiny-{size[0]}.png")
            box = page.evaluate("""() => { const b = document.querySelector('.ui-dialog.nt-box').getBoundingClientRect(), f = document.querySelector('.nt-middle').getBoundingClientRect(), me = document.querySelector('.nt-seat.nt-lv-full, .nt-mine').getBoundingClientRect();
                return [b.left >= 0 && b.right <= innerWidth && b.bottom <= innerHeight && b.height < 200, b.top >= f.bottom || b.left >= f.right, b.top >= me.bottom - 1 || b.left >= me.right - 1, getComputedStyle(document.querySelector('.nt-box .ui-dialog-titlebar')).display]; }""")
            report(f"a yes or no question stands in the small box: {size[0]}", box == [True, True, True, "none"], str(box))
            page.evaluate("ui.cleanupDecision(); ui.smallDialog.dialog('close'); ui.decisionLimit = 300; ui.ownDecisionPending = false")
            line = "[...document.querySelectorAll('.nt-waiting')].filter((e) => e.offsetWidth).map((e) => e.textContent).join('|')"
            waits = lambda who, seconds: t.feed(f'<ge type="WF" allParticipantIds="{who}" seconds="{seconds}"/>')
            seen = []
            for who, seconds in (("p4", "10"), ("p1,p2,p4", "0,1,2"), ("p2,p3,p4,p5,p6", "0,0,0,0,0"), ("", "")):
                waits(who, seconds)
                page.wait_for_timeout(200)
                seen.append([page.evaluate(line), page.evaluate("[...document.querySelectorAll('.nt-choosing-now')].map((e) => e.closest('.nt-seat').querySelector('.nt-num').textContent).join()"), page.evaluate("[...document.querySelectorAll('.nt-choosing-now')].every((e) => /^(Choosing )?(4:[45]\\d|5:00)$/.test(e.textContent) && e.getBoundingClientRect().right <= e.closest('.nt-seat').getBoundingClientRect().right + 1 && e.getBoundingClientRect().bottom <= e.closest('.nt-seat').getBoundingClientRect().bottom + 1 && e.closest('.nt-seat').querySelector('.nt-name b').offsetWidth >= 14)")])
                if "p6" in who:
                    page.screenshot(path=f"/tmp/waits-{size[0]}.png")
            page.evaluate("ui.processGameEvent($.parseXML('<ge type=\"P\" allParticipantIds=\"p1,p2,p3,p4,p5,p6,p7,p8\" participantId=\"p1\" teams=\"0,1,0,1,0,1,0,1\" sides=\"DARK,LIGHT,DARK,LIGHT,DARK,LIGHT,DARK,LIGHT\" tableRules=\"battlePayments:fixed,teamForceDrains:once,partnersJoinAttack:true,trueOutOfPlay:everyone,new:x\"/>').documentElement, false)")
            page.wait_for_timeout(300)
            for tool in ("menu", "help", "big"):
                page.locator(f"#newTable [data-tool={tool}]").first.evaluate("(e) => e.click()")
                page.wait_for_timeout(150)
            rules = page.evaluate("[$('#gameOptionsBox .tableRules > ul li').length, $('#gameOptionsBox .tableRules details li').length, $('.nt-help > ul').map((i, e) => e.children.length).get().join(), $('.nt-help h4').text(), (() => { const r = document.querySelector('.nt-help').getBoundingClientRect(); return r.top >= 0 && r.bottom <= innerHeight && r.left >= 0 && r.right <= innerWidth; })()]")
            page.screenshot(path=f"/tmp/big-{size[0]}.png")
            page.locator("#newTable [data-tool=menu]").first.evaluate("(e) => e.click()")
            report(f"the rules of the table and how big games work: {size[0]}", rules == [3, 4, "3,10", "BattlesForceCards", True], str(rules))
            report(f"whom the table waits for: {size[0]}", seen == [["Waiting for p4", "4", True], ["Waiting for p2 and p4", "2,4", True], ["Waiting for p2, p3, p4 and 2 more", "2,3,4,5,6", True], ["", "", True]], str(seen))
            report("no errors", not t.errors, "" if not t.errors else str(t.errors[:3]))


PUT = '<ge type="PCIP" blueprintId="%s" cardId="%d" participantId="%s" zoneOwnerId="%s" zone="%s" locationIndex="0" horizontal="false" phase="Deploy"/>'
SOURCES = {"new": "[...document.querySelectorAll('#newTable .nt-board img')].map((e) => e.getAttribute('src'))", "original": "[...document.querySelectorAll('#main .card > img')].map((e) => e.getAttribute('src'))"}
# Every place and look of the cards, without what the pictures' addresses are
PLACES = "[...document.querySelectorAll('#main .card')].map((e) => [$(e).data('card').cardId, e.className, e.style.cssText].join('|')).concat([...document.querySelectorAll('#newTable [data-card]')].map((e) => { const r = e.getBoundingClientRect(); return [e.dataset.card, e.className, r.left, r.top, r.width].join('|'); })).sort().join('\\n')"


def pictures_and_simple(p, report):
    start = '<gameReplay><ge type="P" allParticipantIds="you,me" participantId="me"/></gameReplay>'
    few = re.search(r"<ge .*/>", start)[0] + PUT % ("1_290", 1, "me", "me", "LOCATIONS") + PUT % ("1_19", 2, "me", "me", "AT_LOCATION") + PUT % ("1_5", 3, "me", "me", "HAND")
    many = few + "".join(PUT % ("1_%d" % (20 + i), 20 + i, "me" if i % 2 else "you", "me" if i % 2 else "you", "AT_LOCATION") for i in range(30))
    for view in ("new", "original"):
        def shown(xml, size, missing=False, **more):
            with Page(p, start, size, view, **more) as t:
                if missing:
                    t.page.route("**/thumb/**", lambda route: route.fulfill(status=404, body=""))
                t.feed(xml)
                t.page.wait_for_timeout(1500)
                return t.page.evaluate(SOURCES[view]), t.errors
        small, errors = shown(many, (1280, 800))
        report(f"pictures: a full {view} table takes the small ones", len(small) > 30 and all("/thumb/" in src for src in small) and not errors, str(small[:2] + errors))
        large, errors = shown(few + PUT % ("1_6~", 4, "me", "me", "HAND"), (1900, 1400), device_scale_factor=2)
        report(f"pictures: the scan for a card shown large on the {view} table", any("/thumb/" not in src for src in large) and not errors, str(large))
        without, errors = shown(few, (1280, 800), True)
        report(f"pictures: a card of the {view} table without a small one shows its scan", len(without) >= 3 and not any("/thumb/" in src for src in without) and not errors, str(without))

        found = {}
        for motion in ("no-preference", "reduce"):
            with Page(p, start, (1280, 800), view, reduced_motion=motion) as t:
                page = t.page
                t.feed(many)
                began = page.evaluate("performance.now()")
                page.evaluate("(xml) => ui.processGameEvent(new DOMParser().parseFromString(xml, 'text/xml').documentElement, true)", PUT % ("1_70", 70, "you", "you", "AT_LOCATION"))
                page.wait_for_timeout(150)
                page.wait_for_function("$('#main').queue().length === 0", timeout=20000)
                took = page.evaluate("performance.now()") - began
                page.wait_for_timeout(1500)
                found[motion] = {"on": page.evaluate("[$('body').hasClass('simple-graphics'), $('#simpleGraphics').prop('checked')]"), "places": page.evaluate(PLACES), "took": took, "errors": t.errors}
                if motion == "reduce":
                    page.evaluate("$('#simpleGraphics').prop('checked', false).change(); 0")
                    page.reload()
                    page.wait_for_timeout(700)
                    found["kept"] = page.evaluate("[$('body').hasClass('simple-graphics'), $('#simpleGraphics').prop('checked')]")
        usual, simple = found["no-preference"], found["reduce"]
        report(f"simple graphics on the {view} table: only when the browser asks, and the player's choice stays", usual["on"] == [False, False] and simple["on"] == [True, True] and found["kept"] == [False, False], str([usual["on"], simple["on"], found["kept"]]))
        report(f"simple graphics on the {view} table: the same cards in the same places, a played card is seen as long", usual["places"] == simple["places"] and abs(usual["took"] - simple["took"]) < 400 and not usual["errors"] + simple["errors"], str([usual["took"], simple["took"]] + simple["errors"]))


def game_rules(p, report):
    """The rules a game was made with, in both tables and in a replay; an old replay says that it has none."""
    rules = '{"format":"Open","options":{"Deck size":"80","Timer":"Default (default)"}}'.replace('"', "&quot;")
    for view in ("original", "new"):
        for size in ((1280, 720), (390, 844)):
            for has in (rules, ""):
                with Page(p, "<gameReplay" + (f' rules="{has}"' if has else "") + '><ge type="P" allParticipantIds="you,me" participantId="me"/></gameReplay>', size, view) as t:
                    if view == "new":
                        t.page.evaluate("() => { gameViews.view.menuOpen = true; gameViews.view.draw(TableModel.read(ui)); }")
                        t.page.locator("[data-tool=rules]").click()
                    else:
                        t.page.evaluate("document.querySelector('.gameRulesButton').click()")
                    t.page.wait_for_timeout(300)
                    text = t.page.locator(".game-rules").inner_text()
                    inside = t.page.evaluate("() => { const r = document.querySelector('.game-rules').getBoundingClientRect(), top = document.elementFromPoint(r.left + 20, r.top + 10); return r.left >= 0 && r.right <= innerWidth && !!top.closest('.game-rules-window'); }")
                    good = ("Chosen for this game" in text and "80" in text if has else "were not saved" in text) and inside and not t.errors
                    report(f"rules of the game, {'saved' if has else 'none in an old replay'}, {view} at {size[0]}", good, "" if good else text + str(inside) + str(t.errors[:2]))
                    t.page.evaluate("(xml) => ui.readGameRules(new DOMParser().parseFromString(xml, 'text/xml').documentElement)", "<update/>")
                    report(f"and later messages do not take them away, {view} at {size[0]}", t.page.evaluate("!!ui.gameRules") == bool(has))


def phones(p, report):
    start = '<gameReplay><ge type="P" allParticipantIds="you,me" participantId="me"/></gameReplay>'
    table = re.search(r"<ge .*/>", start)[0] + PUT % ("1_290", 1, "me", "me", "LOCATIONS") + "".join(PUT % ("1_%d" % (20 + i), 20 + i, "me", "me", "HAND") for i in range(18)) + PUT % ("1_60", 60, "you", "you", "AT_LOCATION") \
        + "".join(PUT % ("-1_1", 70 + i, "me", "me", zone) for i, zone in enumerate(("TOP_OF_RESERVE_DECK", "TOP_OF_FORCE_PILE")))
    ask = lambda n, *ids: f'<ge type="D" id="{n}" participantId="me" decisionType="CARD_SELECTION" text="Choose"><parameter name="min" value="1"/><parameter name="max" value="1"/>' + "".join(f'<parameter name="cardId" value="{i}"/>' for i in ids) + "</ge>"
    seen = "[$('body').hasClass('new-table') ? 'new' : 'original', innerWidth, document.querySelectorAll('meta[name=viewport]').length]"
    for size, expected in (((390, 734), ["new", 390, 1]), ((844, 330), ["new", 844, 1]), ((320, 460), ["new", 320, 1]), ((768, 950), ["original", 980, 0]), ((1440, 860), ["original", 1440, 0])):
        with Page(p, start, size, "", touch=size[0] < 1000, is_mobile=size[0] < 1000) as t:
            page, name = t.page, f"{size[0]}x{size[1]}"
            first = page.evaluate(seen)
            report(f"the table at first, {name}", first == expected and not t.errors, str(first + t.errors))
            if expected[0] != "new":
                continue
            page.evaluate("ui.replayMode = false; ui.decisionFunction = () => {}; gameViews.view.handOpen = true; $('.replay').remove(); 0")
            state = "[$('body').hasClass('nt-handopen'), innerWidth === document.scrollingElement.scrollWidth]"
            t.feed(table + ask(1, 1, 60))
            closed, missed = page.evaluate(state), page.evaluate(COVERED, False)
            page.evaluate("ui.cleanupDecision()")
            t.feed(ask(2, 20, 21, 70, 71))
            page.locator("#newTable [data-tool=hand]").tap()
            page.wait_for_timeout(300)
            both, missed2 = page.evaluate(state), page.evaluate(COVERED, False) + page.evaluate(COVERED, True)
            page.evaluate("ui.cleanupDecision(); gameViews.view.handOpen = false")
            t.feed(ask(3, *range(20, 38)))
            opened, missed3 = page.evaluate(state), page.evaluate(COVERED, True)
            page.screenshot(path=f"/tmp/phone-{name}.png")
            report(f"the hand on a phone gives way to the question, {name}", [closed, both, opened] == [[False, True], [True, True], [True, True]] and not missed + missed2 + missed3 and not t.errors, str([closed, both, opened, missed, missed2, missed3, t.errors]))
            page.evaluate("ui.cleanupDecision(); gameViews.view.handOpen = false")
            many = range(38)
            values = lambda what, of: "".join(f'<parameter name="{what}" value="{v}"/>' for v in of)
            t.feed('<ge type="D" id="4" participantId="me" decisionType="ARBITRARY_CARDS" text="Opponent\'s hand">' + values("cardId", [f"temp{i}" for i in many]) + values("blueprintId", [f"1_{20 + i}" for i in many]) + values("horizontal", ["false"] * 38)
                   + values("selectable", ["false"] * 38) + values("testingText", ["null"] * 38) + values("backSideTestingText", ["null"] * 38) + values("min", [0]) + values("max", [0]) + "</ge>")
            cut = "[$('.ui-dialog .card').filter(function () { const r = this.getBoundingClientRect(), c = $(this).closest('.ui-dialog-content')[0].getBoundingClientRect(); return r.right > c.right; }).length, $('.ui-dialog:visible button').last()[0].getBoundingClientRect().bottom <= innerHeight]"
            whole = [page.evaluate(cut)]
            page.set_viewport_size({"width": size[1], "height": size[0]})
            page.wait_for_timeout(500)
            whole.append(page.evaluate(cut))
            page.set_viewport_size({"width": size[0], "height": size[1]})
            page.wait_for_timeout(500)
            report(f"many cards in a window, and its button, also when the phone is turned: {name}", whole == [[0, True]] * 2, str(whole))
            page.evaluate("ui.cleanupDecision()")
            page.evaluate("gameViews.use('original')")
            page.wait_for_timeout(500)
            changed = page.evaluate(seen)
            page.reload()
            page.wait_for_timeout(700)
            kept = page.evaluate(seen)
            report(f"Classic when the player chooses it, as wide as before, also next time: {name}", changed == kept == ["original", 980, 1], str([changed, kept]))



def first_hour(p, report):
    """What a new player stumbled over (ticket 1885): a button that says what it does, and achievements beside the end, not over it."""
    start = '<ge type="P" allParticipantIds="you,me" participantId="me"/>' + PUT % ("1_290", 1, "me", "me", "LOCATIONS") + PUT % ("1_60", 60, "me", "me", "AT_LOCATION")
    values = lambda what, of: "".join(f'<parameter name="{what}" value="{v}"/>' for v in of)
    for size, view in (((390, 734), "new"), ((844, 390), "new"), ((1280, 860), "new"), ((1280, 860), "original")):
        with Page(p, None, size, view, server=lambda what, _: '<gameState cn="1">' + (start if what == "/start" else "") + "</gameState>", touch=size[0] < 1000, is_mobile=size[0] < 1000) as t:
            page, name = t.page, f"{size[0]}x{size[1]}, {view}"
            page.evaluate("ui.settingsAutoAccept = false; window.ANSWERS = []; ui.decisionFunction = (id, result) => { ANSWERS.push(String(result)); }; 0")
            for end, none in (("to cancel", "Cancel"), ("to stop", "Stop"), ("to leave it where it is", "Leave it")):
                t.feed(f'<ge type="D" id="1" participantId="me" decisionType="CARD_SELECTION" text="Choose where to deploy Luke, or click \'Done\' {end}">' + values("min", [0]) + values("max", [2]) + values("cardId", [1, 60]) + "</ge>")
                before = page.evaluate("$('.alertButtons #Done').text()"), page.evaluate("ui.alertText.text()")
                page.evaluate("ui.selectionFunction('60')")
                after = page.evaluate("$('.alertButtons #Done').text()")
                report(f"a choice left alone is called {none}: {name}", before[0] == none and "Done" not in before[1] and before[1].startswith("Choose where to deploy Luke") and after == "Done", str([before, after]))
                page.evaluate("ui.cleanupDecision()")
            t.feed('<ge type="D" id="2" participantId="me" decisionType="ARBITRARY_CARDS" text="Choose card, or click \'Done\' to cancel">' + values("min", [0]) + values("max", [1]) + values("cardId", ["temp0"]) + values("blueprintId", ["1_20"]) + values("horizontal", ["false"])
                   + values("selectable", ["true"]) + values("testingText", ["null"]) + values("backSideTestingText", ["null"]) + "</ge>")
            button = page.locator(".ui-dialog-buttonpane button:visible")
            report(f"also in a window of cards, and it cancels: {name}", button.inner_text() == "Cancel" and button.get_attribute("data-answer") == "done", button.inner_text())
            button.click()
            page.wait_for_timeout(200)
            report(f"the answer is nothing: {name}", page.evaluate("ANSWERS") == [""], str(page.evaluate("ANSWERS")))
            if view != "new":
                report(f"no errors: {name}", not t.errors, str(t.errors[:3]))
                continue
            t.feed('<ge type="M" message="me is the winner due to: Opponent conceded"/>')
            page.evaluate("for (let i = 0; i < 6; i++) ui.revealAchievementToast($(\"<div class='achievement-plaque'><div class='achievement-plaque-art'></div><div class='achievement-plaque-copy'><div class='achievement-plaque-name'>First victory of many \" + i + \"</div><div class='achievement-plaque-detail'>Win a game of Star Wars CCG</div></div></div>\")); 0")
            page.wait_for_timeout(500)
            page.screenshot(path=f"/tmp/end-{size[0]}.png")
            free = """() => { const n = [...document.querySelectorAll('.achievement-plaque')].map((e) => e.getBoundingClientRect()), taken = [...document.querySelectorAll('.nt-news, .ui-dialog')].map((e) => e.getBoundingClientRect()).filter((r) => r.width);
                return [n.length > 0, n.every((r) => r.top >= 0 && r.bottom <= innerHeight), innerWidth >= 1000 || n.every((r) => taken.every((t) => r.top >= t.bottom || r.bottom <= t.top || r.left >= t.right))]; }"""
            report(f"achievements leave the end and its window free: {name}", page.evaluate(free) == [True, True, True], str(page.evaluate(free)))
            page.evaluate("$('.ui-dialog-content').each(function () { if ($(this).dialog('isOpen')) $(this).dialog('close'); }); 0")
            page.wait_for_timeout(500)
            way = "(() => { const r = document.querySelector('.nt-news [data-tool=hall]').getBoundingClientRect(); return document.elementFromPoint(r.x + r.width / 2, r.y + r.height / 2).getAttribute('data-tool'); })()"
            report(f"and the way to the hall when the window is closed: {name}", page.evaluate(free) == [True, True, True] and page.evaluate(way) == "hall", str([page.evaluate(free), page.evaluate(way)]))
            report(f"no errors: {name}", not t.errors, str(t.errors[:3]))


# What the reveal shows over time: [card or line, its words, whether a question is open]
REVEAL = """() => { window.LOG = []; const box = document.querySelector('#newTableDestiny'); window.WATCHING = new MutationObserver(() => {
  const s = [box.querySelector('.nt-destiny') ? 'card' : box.querySelector('.nt-dline') ? 'line' : '', box.innerText.replace(/\\s+/g, ' ').trim(), ui.pendingDecisionId != null];
  if (!LOG.length || String(LOG[LOG.length - 1]) !== String(s)) LOG.push(s); });
  WATCHING.observe(document.body, {childList: true, subtree: true, characterData: true}); }"""


def destinies(p, report):
    """A destiny draw: the back, then the front, its value and what it makes; the numbers stay in the fight; no time lost (#1918)."""
    seats = lambda ids: f'<ge type="P" allParticipantIds="{",".join(ids)}" participantId="me"/>'
    put = '<ge type="PCIP" blueprintId="%s" cardId="%s" participantId="%s" zoneOwnerId="%s" zone="%s" locationIndex="0" horizontal="%s" phase="Battle"%s/>'
    board = put % ("1_290", "500", "me", "me", "LOCATIONS", "true", ' systemName="Tatooine"') + put % ("1_3", "11", "me", "me", "AT_LOCATION", "false", "") + put % ("1_5", "21", "you", "you", "AT_LOCATION", "false", "")
    draw = lambda who, kind, value, card="1_168", number="900": f'<ge type="DD" blueprintId="-1_1" cardId="{number}" participantId="{who}" destinyText="{kind}" horizontal="false"/>' + put % (card, number, who, who, "TOP_OF_UNRESOLVED_DESTINY_DRAW", "false", "") \
        + f"""<ge type="M" message="{who} draws &lt;div class='cardHint' value='{card}'&gt;Card&lt;/div&gt; as a {value} for {kind}"/>"""
    total = lambda who, kind, value: f"""<ge type="RCFP" otherCardIds="900"/><ge type="M" message="{who}'s total {kind} is {value}"/>"""
    power = lambda mine, yours, many: '<ge type="GS" cardStates="" darkBattlePower="%s" lightBattlePower="%s">' % (yours, mine) + "".join(f'<playerZones name="{n}" HAND="4" RESERVE_DECK="20" forceGeneration="5"' + (f' battlePower="{v}"' if v else "") + "/>" for n, v in (("me", mine), ("you", yours), ("her", ""))[:3 if many else 2]) \
        + "<darkPowerAtLocations/><lightPowerAtLocations/>" + (f'<battleSide side="attackers" players="me" power="{mine}" numBattleDestiny="1"/><battleSide side="defenders" players="you" power="{yours}" numBattleDestiny="1"/>' if many else "") + "</ge>"
    ask = '<ge type="D" id="77" participantId="me" decisionType="CARD_ACTION_CHOICE" text="Optional responses"><parameter name="noPass" value="false"/><parameter name="cardId" value="11"/><parameter name="actionId" value="0"/><parameter name="actionText" value="x"/><parameter name="blueprintId" value="inPlay"/>' \
        '<parameter name="testingText" value="null"/><parameter name="backSideTestingText" value="null"/><parameter name="horizontal" value="false"/></ge>'
    send = lambda t, xml: t.page.evaluate("(x) => ui.processXml(new DOMParser().parseFromString('<update cn=\"1\">' + x + '</update>', 'text/xml'), true)", xml)
    for ids in (["you", "me"], ["you", "her", "me"]):
        for size in ((1366, 768), (1915, 1008), (390, 844), (844, 390)):
            name, many = f"{len(ids)} players, {size[0]}", len(ids) > 2
            serve = lambda what, parameters: '<gameState cn="1">' + seats(ids) + board + "</gameState>" if what == "/start" else "{}" if what == "/passing" else '<update cn="1"/>'
            with Page(p, "", size, "new", server=serve, touch=size[0] < 1000) as t:
                page = t.page
                page.wait_for_timeout(700)
                send(t, '<ge type="SB" participantId="me" locationIndex="0" otherCardIds="11,21"/>' + power("9", "6", many))
                page.wait_for_timeout(500)
                page.evaluate(REVEAL)
                send(t, draw("me", "battle destiny", "4") + ask)
                page.wait_for_timeout(1000)
                half = page.evaluate("""() => { const c = document.querySelector('.nt-dcard').getBoundingClientRect(), s = document.querySelector('.nt-dsays').getBoundingClientRect(), f = document.querySelector('.nt-dface img');
                    return [f.getAttribute('src').indexOf('1_168') >= 0 || /[Vv]ader/.test(f.src), new DOMMatrix(getComputedStyle(document.querySelector('.nt-dcard')).transform).m11 < -.99, [c, s].every((r) => r.left >= 0 && r.top >= 0 && r.right <= innerWidth && r.bottom <= innerHeight), c.height > 140]; }""")
                report(f"the card turned over, in the window: {name}", half == [True] * 4, str(half))
                page.wait_for_function("ui.pendingDecisionId != null", timeout=3000)
                page.wait_for_timeout(1000)
                log = page.evaluate("LOG")
                report(f"its value and the new power, then it leaves: {name}", log[0][0] == "card" and log[0][1].endswith("Battle destiny 4 Power 9 + 4 = 13") and log[-1] == ["", "", True], str(log))
                page.evaluate("ui.cleanupDecision(); LOG.length = 0")
                send(t, draw("me", "battle destiny", "2.5", "1_171"))
                page.wait_for_timeout(1000)
                page.mouse.click(size[0] / 2, 3) if size[0] > 1000 else page.keyboard.press("Shift")
                page.wait_for_timeout(100)
                log = page.evaluate("LOG")
                report(f"a second one is added, and leaves with the first press: {name}", log[-2][1].endswith("2.5 Power 9 + 4 + 2.5 = 15.5") and log[-1][0] == "", str(log))
                idle = lambda: page.wait_for_function("$('#main').queue().length === 0 && !$('#main').is(':animated')", timeout=5000)
                in_fight = "$('.nt-fdrawn').map((i, e) => $(e).text()).get().join()"
                idle()
                page.wait_for_timeout(300)
                open_ = page.evaluate(in_fight)
                send(t, total("me", "battle destiny", "6.5") + power("15.5", "6", many))
                idle()
                page.wait_for_timeout(300)
                line = page.evaluate("document.querySelector('.nt-dline') && document.querySelector('.nt-dline').innerText.replace(/\\s+/g, ' ')")
                report(f"the total, what it did to the power, and it stays in the fight: {name}", open_.endswith("4 + 2.5Battle destiny drawn") and line is not None and line.endswith("Total battle destiny 6.5 Power 9 \u2192 15.5") and page.evaluate(in_fight).endswith("6.5Battle destiny drawn"), str([open_, line]))
                page.evaluate("LOG.length = 0")
                send(t, draw("you", "weapon destiny", "3"))
                idle()
                send(t, '<ge type="M" message="me cancels you\'s weapon destiny"/>' + draw("you", "weapon destiny", "5"))
                idle()
                log = [l[1] for l in page.evaluate("LOG") if l[0] == "card"]
                report(f"a weapon destiny counts by itself; after a cancelled one nothing is added up: {name}", log[0].endswith("Weapon destiny 3") and log[-1].endswith("Weapon destiny 5"), str(log))
                page.evaluate("LOG.length = 0; gameViews.settings.toggle('simple'); gameViews.lookChanged()")
                send(t, '<ge type="EB"/>' + draw("you", "destiny", "1"))
                page.wait_for_timeout(350)
                still = page.evaluate("[getComputedStyle(document.querySelector('.nt-dcard')).animationName, new DOMMatrix(getComputedStyle(document.querySelector('.nt-dcard')).transform).m11, $('.nt-fdrawn').length]")
                report(f"simple graphics: the front at once; a fight that is over keeps nothing: {name}", still[0] == "none" and still[1] == -1 and still[2] == 0 and not t.errors, str([still, t.errors[:2]]))
    with Page(p, "", (1366, 768), "original", server=serve) as t:
        t.page.wait_for_timeout(600)
        send(t, draw("you", "battle destiny", "4"))
        t.page.wait_for_timeout(500)
        report("the classic table has its own animation", t.page.evaluate("[$('.destinyTypeOverlay').length, $('.nt-destiny').length]") == [1, 0])


def question_line(p, report):
    """On a computer the question stands in its line above the hand: on nothing that can be chosen, and not under the enlarged card."""
    put = '<ge type="PCIP" blueprintId="1_%d" cardId="%s" participantId="me" zoneOwnerId="me" zone="%s" locationIndex="0" horizontal="false" phase="Deploy"/>'
    many = lambda name, values: "".join(f'<parameter name="{name}" value="{v}"/>' for v in values)
    select = lambda text: f'<ge type="D" id="5" participantId="me" decisionType="CARD_SELECTION" text="{text}">' + many("min", [1]) + many("max", [1]) + many("cardId", range(100, 109)) + "</ge>"
    number = '<ge type="D" id="6" participantId="me" decisionType="INTEGER" text="Choose amount of Force to use"><parameter name="min" value="0"/><parameter name="max" value="9"/></ge>'
    choose = '<ge type="D" id="7" participantId="me" decisionType="MULTIPLE_CHOICE" text="Choose what to do">' + many("results", ["Draw two and choose one", "Add one battle destiny", "Cancel"]) + many("defaultIndex", [-1]) + "</ge>"
    place = """() => { const box = (s) => { const e = [...document.querySelectorAll(s)].find((x) => x.offsetWidth && getComputedStyle(x).visibility === 'visible'); return e && e.getBoundingClientRect(); };
      const q = box('.nt-question') || box('.ui-dialog.nt-box'), hand = box('.nt-hand'), cards = [...document.querySelectorAll('.nt-hand .nt-handcard')].map((e) => e.getBoundingClientRect()), mine = box('.nt-mine'), large = document.body.classList.contains('nt-large');
      const words = [...document.querySelectorAll('.nt-last b')][0].getBoundingClientRect();
      return {above: cards.every((c) => c.top >= q.bottom - 1), middle: Math.abs(q.left + q.right - hand.left - hand.right) < 6, strip: large ? q.left >= mine.right : q.top >= mine.bottom - 1, inside: q.left >= 0 && q.right <= innerWidth && cards.every((c) => c.bottom <= innerHeight), phase: words.bottom <= innerHeight && words.height > 10, high: Math.round(q.height)}; }"""
    for ids in (["you", "me"], [f"p{i}" for i in range(1, 8)] + ["me"]):
        for size in ((1366, 768), (1280, 650), (1700, 950), (1915, 1008)):
            with Page(p, '<gameReplay><ge type="P" allParticipantIds="you,me" participantId="me"/></gameReplay>', size, "new") as t:
                t.page.evaluate("$('.replay').hide(); ui.replayMode = false; ui.decisionFunction = () => {}; 0")
                t.feed(f'<ge type="P" allParticipantIds="{",".join(ids)}" participantId="me"/><ge type="TC" participantId="me"/><ge type="GPC" phase="Deploy (turn #9)"/>' + "".join(put % (i, 97 + i, "HAND") for i in range(3, 12)) + put % (40, 300, "SIDE_OF_TABLE"))
                for chat in (True, False):
                    t.page.evaluate("(chat) => { const s = gameViews.settings; if (s.get('log') !== chat) s.toggle('log'); gameViews.changed(); }", chat)
                    for what, ask in (("cards", select("Choose a card")), ("a number", number), ("a list", choose), ("many words", select("Choose the character that leaves the site now, because the one who was there first may not stay when somebody else comes " * 2))):
                        t.page.evaluate("ui.cleanupDecision(); ui.smallDialog.dialog('close')")
                        t.feed(ask)
                        t.page.wait_for_timeout(250)
                        seen = t.page.evaluate(place)
                        good = all(seen[k] for k in ("above", "middle", "inside", "phase")) and (seen["strip"] or what == "many words") and (seen["high"] <= 52 or what == "many words")
                        report(f"the question above the hand, {what}: {len(ids)} players, {size[0]}x{size[1]}, chat {'open' if chat else 'closed'}", good and not t.errors, "" if good else str(seen) + str(t.errors[:2]))


def main(words):
    files, parts, failed = [w for w in words if w.endswith(".gz")], [w for w in words if not w.endswith(".gz")], 0
    unknown = set(parts) - {"games", "table", "play", "phones"}
    if unknown:
        sys.exit("no such part: " + ", ".join(sorted(unknown)))
    part = lambda name: not parts or name in parts

    def report(what, good, more=""):
        nonlocal failed
        failed += not good
        print(("ok    " if good else "FAILED ") + what, more)
        if not good:
            check_browser.failed(what)

    with sync_playwright() as p:
        for path in files if part("games") else []:
            xml = read(path)
            count = xml.count("<ge ")
            for size in ((1440, 860), (390, 844)):
                with Page(p, xml, size, "new") as t:
                    t.page.evaluate(WATCH)
                    at = -1
                    while True:
                        t.page.wait_for_timeout(5000)
                        now = t.page.evaluate("ui.replay.at")
                        if now >= count or now == at:
                            break
                        at = now
                    t.page.wait_for_timeout(500)
                    seen = t.page.evaluate("SEEN")
                    good = now >= count and seen["draws"] > 0 and not (seen["missing"] or seen["twice"] or seen["fallback"] or seen["errors"] or t.errors)
                    report(f"{os.path.basename(path)} {size[0]}: {now} of {count} events, {seen['draws']} drawings", good, "" if good else str(seen) + str(t.errors[:3]))
                every_question(p, path, xml, size, report)

        start = '<gameReplay><ge type="P" allParticipantIds="you,me" participantId="me"/></gameReplay>'
        card = '<ge type="PCIP" blueprintId="1_%d" cardId="%d" participantId="me" zoneOwnerId="me" zone="HAND" locationIndex="0" horizontal="false" phase="Deploy"/>'
        for size in ((1040, 992), (1280, 720), (390, 844)) if part("table") else []:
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

        if part("table"):
            for look in (destinies, question_line, first_hour, sabacc_of_two, big_log_and_strips, teams_and_races, whom_help_keys, battles_of_several, game_rules):
                look(p, report)
        if part("play"):
            for look in (clicks, passing_in_advance, no_long_wait, questions, original_offers, fingers_and_sizes, words_and_ends, pictures_and_simple):
                look(p, report)
        if part("phones") and check_browser.ENGINE != "firefox":    # it knows no phone screens
            phones(p, report)

        parameters = lambda name, values: "".join(f'<parameter name="{name}" value="{v}"/>' for v in values)
        for view in ("original", "new") if part("table") else []:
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
