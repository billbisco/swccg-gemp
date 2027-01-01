#!/usr/bin/env python3
"""Browser checks of "Report a Player" in the Game Hall and in a game, and of the reports in Admin. Needs Python Playwright; no server.

    tools/report-player-check.py [folder for pictures]
"""
import importlib.util, json, os, sys
from playwright.sync_api import sync_playwright

spec = importlib.util.spec_from_file_location("hall_check", os.path.join(os.path.dirname(os.path.abspath(__file__)), "hall-browser-check.py"))
hall = importlib.util.module_from_spec(spec)
spec.loader.exec_module(hall)
WORDS = "He said <b>no</b> <script>window.hacked = 1</script>"


def report(id, sender, reasons, note, **more):
    return {"id": id, "time": hall.NOW - (100 - id) * 3600000, "reporter": sender, "reporterId": 12 if sender == "Luke" else 14, "reasons": reasons, "note": note, "games": [], "replays": [], **more}


GROUPS = [{"playerId": 13, "player": "Leia <i>O</i>", "ids": [40, 38, 35] + list(range(1, 23)), "all": True, "reasons": {"abuse": 24, "stalling": 1}, "senders": {"Luke": 24, "Han": 1},
           "reports": [report(40, "Luke", ["abuse", "stalling"], WORDS, games=["7"], replays=["12$abc", "13$def"]), report(38, "Han", ["abuse"], "Rude in the chat", games=["9"]), report(35, "Luke", ["abuse"], "Again")]},
          {"playerId": 15, "player": "Vader", "ids": [37], "all": True, "reasons": {"cheating": 1}, "senders": {"Luke": 1}, "reports": [report(37, "Luke", ["cheating"], "Knew my hand")]}]
KINDS = {"like": 1, "idea": 3, "broken": 1, "players": 2}
LIKED = {"id": 5, "time": hall.NOW, "open": True, "kind": "like", "mayQuote": True, "reporter": None, "reporterId": None, "gameId": "", "note": WORDS, "replays": [], "running": False, "decksHidden": False}
PROBLEM = {"id": 7, "time": hall.NOW, "open": True, "reporter": "Luke", "reporterId": 12, "gameId": "g1", "format": "Open", "note": "A card is wrong", "log": "a line", "cardId": "1_19", "card": "Luke <i>S</i>", "moment": {"turn": "Start of Luke's turn #2", "after": 3, "line": "Leia hits"}, "replays": ["12$abc", "14$def"], "running": False, "decksHidden": False, "decks": [{"player": "Luke", "replays": "12"}, {"player": "Leia", "replays": "14"}]}
EVENTS = "<ge type='P' participantId='%s' allParticipantIds='%s' sides='Dark,Light'/>"


class Server(hall.Server):
    me, seats = "me", "me,Leia Organa"
    blocked = [{"id": 12, "name": "Luke", "since": hall.NOW}]

    def answer(self, method, path, query, form):
        self.asked.append((method, path, query, form))
        if path == "/hall/players":
            return "application/json", '{"players":["Leia Organa"]}'
        if path == "/bugReports/players":
            return "application/json", json.dumps({"available": True, "kinds": KINDS, "open": len(GROUPS), "done": 0, "groups": [] if query.get("reason") == "name" else GROUPS})
        if path == "/bugReports" and method == "GET":
            return "application/json", json.dumps({"available": True, "kinds": KINDS, "open": 1, "done": 0, "reports": [{"broken": PROBLEM, "like": LIKED}[query["kind"]]]})
        if path == "/bugReports/from":
            return "application/json", json.dumps({"ids": list(range(1, 2001))})
        if path == "/bugReports/blocked":
            return "application/json", json.dumps({"blocked": self.blocked})
        if path == "/bugReports/change":
            return "application/json", json.dumps({"changed": len(form["ids"].split(",")), "told": 1})
        if path == "/metrics":
            row = {**{name: [4, 1, 3] for name in ("hall", "start", "started", "finished", "left")}, **{name: 0 for name in ("cancelled", "resumed", "turn3", "turn5", "turn10", "frontpage", "signups", "wiki", "site")}}
            return "application/json", json.dumps({"available": True, "days": [{**row, "from": "2026-12-25", "ran": [3, 1]}, {**row, "from": "2026-12-24", "ran": [0, 0]}], "weeks": [{**row, "from": "2026-12-21", "ran": [12, 3]}],
                                                   "ranByBot": {"yoda": [9, 1], "none": [3, 2]}, "ranByFormat": {"Open <b>": [12, 3]}})
        if path.startswith("/bugReports"):
            return "application/json", '{"saved":true}'
        if path.startswith("/game/g1") and method == "GET":
            return "text/xml", "<gameState cn='1'>" + EVENTS % (self.me, self.seats) + "</gameState>"
        if path.startswith("/chat"):
            return "text/xml", "<chat/>"
        return super().answer(method, path, query, form)

    def sent(self, path="/bugReports/player"):
        return [form for method, p, query, form in self.asked if p == path and method == "POST"]


def in_hall(browser, width, height):
    server = Server()
    page = hall.open_page(browser, server, "hall.html", width, height)
    button = page.locator("#feedback-button")
    button.click()
    for name in ("About a player", "Report a player"):
        page.locator(".fb-choices button", has_text=name).click()
    page.wait_for_timeout(400)
    box = page.locator(".bug-report")
    says = lambda: page.locator("#reportPlayer .br-message").inner_text()
    send = box.get_by_role("button", name="Send report")
    at = box.bounding_box()
    hall.check(f"{width}: the form fits the screen", at["x"] >= 0 and at["y"] >= 0 and at["x"] + at["width"] <= width and at["y"] + at["height"] <= height, at)
    hall.check(f"{width}: it says plainly who learns what", all(w in box.inner_text() for w in ("admins of this site see your name", "player does not learn of the report", "link of its replay")), box.inner_text())
    hall.picture(page, f"form-{width}")
    mute = box.get_by_role("button", name="Mute this player")
    mute.click()
    hall.check(f"{width}: Mute needs a name", "Name the player first" in box.locator(".br-mute").inner_text())
    send.click()
    hall.check(f"{width}: without a name nothing is sent", "name the player" in says() and not server.sent(), says())
    page.locator("#reportPlayerName").press_sequentially("Leia", delay=30)
    page.wait_for_timeout(700)
    page.locator(".ui-autocomplete:visible li", has_text="Leia Organa").first.click()
    mute.click()
    hall.check(f"{width}: Mute helps at once, without a report", page.evaluate("() => [!!isUserMuted('leia organa'), checkIfMessageShouldBeMuted('<b>Leia Organa:</b> hi')]") == [True, True] and "is muted" in box.locator(".br-mute").inner_text() and not server.sent())
    send.click()
    hall.check(f"{width}: without a reason or words nothing is sent", "choose a reason" in says() and not server.sent(), says())
    page.select_option("#reportPlayerReason", "abuse")
    page.fill("#reportPlayerNote", WORDS)
    for status, words in ((404, "no player"), (423, "can't send reports at the moment"), (429, "last day"), (503, "can't save")):
        page.route("**/bugReports/player", lambda route, request, s=status: route.fulfill(status=s, body=""))
        send.click()
        page.wait_for_timeout(200)
        hall.check(f"{width}: {status} is explained, and the words stay", words in says() and page.input_value("#reportPlayerNote") == WORDS and send.is_enabled(), says())
        page.unroute("**/bugReports/player")
    hall.picture(page, f"form-filled-{width}")
    send.click()
    page.wait_for_timeout(300)
    hall.check(f"{width}: it is sent once, without a game, and says so", server.sent() == [{"player": "Leia Organa", "reason": "abuse", "note": WORDS}] and "Report sent" in box.inner_text(), server.sent())
    box.get_by_role("button", name="Close", exact=True).last.click()
    page.evaluate("() => { addMutedUser({name: '<img src=x onerror=window.hacked=1>', reason: '<b>x</b>'}); showMutedUsersDialog(); }")
    page.wait_for_timeout(300)
    hall.check(f"{width}: the list of the muted shows names as text", page.locator("#muted-users-table-body img, #muted-users-table-body b").count() == 0 and not page.evaluate("() => window.hacked"))
    page.locator("#muted-users-table-body tr", has_text="Leia Organa").get_by_role("button").click()
    hall.check(f"{width}: and unmutes", page.evaluate("() => !isUserMuted('Leia Organa') && getMutedUsers().length === 1"))
    hall.check(f"{width}: no script errors in the hall", not page.errors, page.errors)
    hall.close(page)


def in_admin(browser, width, height):
    server = Server()
    page = hall.open_page(browser, server, "hall.html", width, height)
    page.evaluate("() => $(\"<div style='position:absolute;top:0;left:0;right:0;min-height:100%;z-index:5000;background:#000;color:#fff'></div>\").appendTo('body').load('includes/admin/bugReports.html')")
    page.wait_for_timeout(1000)
    tabs = page.locator(".bug-report-buttons").first.inner_text()
    hall.check(f"{width}: the kinds with what is open", all(w in tabs for w in ("Liked (1)", "Ideas (3)", "Broken (1)", "Reported players (2)")), tabs)
    broken = page.locator(".bug-report-card").first
    links = broken.locator("a").evaluate_all("(all) => all.map((a) => decodeURIComponent(a.getAttribute('href')))")
    hall.check(f"{width}: a problem opens both replays at its moment", [l.split("&moment=")[0] for l in links] == ["game.html?replayId=12$abc", "game.html?replayId=14$def"]
               and all(json.loads(l.split("&moment=")[1]) == PROBLEM["moment"] for l in links) and "Start of Luke's turn #2, then: Leia hits" in broken.inner_text(), links)
    hall.check(f"{width}: and the card, as text", "Card: Luke <i>S</i> (1_19)" in broken.inner_text())
    hall.picture(page, f"admin-broken-{width}")
    page.get_by_role("button", name="Fixed, tell the sender").click()
    page.wait_for_timeout(400)
    sent = server.sent("/bugReports/change")[-1]
    hall.check(f"{width}: fixed: done, and the sender is told", sent == {"ids": "7", "action": "fixed"} and "1 report marked as fixed. One player is told in the hall." in page.locator("#bug-reports-message").inner_text(), (sent, page.locator("#bug-reports-message").inner_text()))
    server.asked.clear()
    link = page.locator("#bug-reports-export").get_attribute("href")
    hall.check(f"{width}: a spreadsheet of this kind", link.endswith("/bugReports/export?kind=broken"), link)
    page.locator("#bug-reports-like").click()
    page.wait_for_timeout(300)
    liked = page.locator(".bug-report-card").first.inner_text()
    hall.check(f"{width}: something liked says whether it may be quoted, as text", "May be quoted, without the name" in liked and WORDS in liked and "a guest" in liked and "Game" not in liked, liked)
    hall.picture(page, f"admin-liked-{width}")
    page.locator("#bug-reports-players").click()
    page.wait_for_timeout(300)
    asked = []
    page.on("dialog", lambda d: (asked.append(d.message), d.accept()))
    cards = page.locator(".bug-report-card")
    first = cards.first
    press = lambda name, where=page: (where.get_by_role("button", name=name, exact=True).first.click(), page.wait_for_timeout(300))
    changes = lambda: server.sent("/bugReports/change")
    ticked = lambda: page.locator("#bug-reports-ticked").inner_text()
    text = first.inner_text()
    hall.check(f"{width}: one item for each player, as text", cards.count() == 2 and all(w in text for w in ("Leia <i>O</i>: 25 reports", "Insults or harassment (24), Stalling, or leaving games", "Luke (24), Han", WORDS, "And 22 older ones", "Replay as Leia <i>O</i> saw it", "Replay as Luke saw it")) and not page.evaluate("() => window.hacked"), text)
    links = first.locator("a").evaluate_all("(all) => all.map((a) => a.getAttribute('href'))")
    hall.check(f"{width}: with the replays", links == ["game.html?replayId=12%24abc", "game.html?replayId=13%24def"], links)
    wide = page.evaluate("() => [...document.querySelectorAll('.bug-report-card, #bug-reports-filter, #bug-reports-bar')].every((e) => e.getBoundingClientRect().right <= innerWidth)")
    hall.check(f"{width}: it fits the width", wide)
    hall.picture(page, f"admin-{width}")
    first.locator(".bug-report-tick").nth(1).check()
    cards.nth(1).locator(".bug-report-tick").check()
    hall.check(f"{width}: ticked ones are counted", ticked() == "2 reports ticked.", ticked())
    press("Mark as done", page.locator("#bug-reports-bar"))
    hall.check(f"{width}: done at once, without a question", changes() == [{"ids": "38,37", "action": "done"}] and asked == [] and "2 reports marked as done" in page.locator("#bug-reports-message").inner_text(), changes())
    first.locator(".bug-report-tick-all").check()
    hall.check(f"{width}: a group counts whole", ticked() == "25 reports ticked.", ticked())
    hall.picture(page, f"admin-ticked-{width}")
    press("Delete", page.locator("#bug-reports-bar"))
    hall.check(f"{width}: deleting asks once and says how many", len(asked) == 1 and "Delete 25 reports?" in asked[0] and len(changes()[-1]["ids"].split(",")) == 25 and changes()[-1]["action"] == "delete", (asked, changes()[-1]))
    press("Delete all", first)
    hall.check(f"{width}: Delete all names the player", "Delete 25 reports about Leia <i>O</i>?" in asked[-1], asked[-1])
    sender = first.locator(".bug-report-sender").first
    sender.locator("summary").click()
    hall.picture(page, f"admin-sender-{width}")
    before = len(changes())
    press("Delete everything from Luke", sender)
    page.wait_for_timeout(300)
    parts = [len(c["ids"].split(",")) for c in changes()[before:]]
    hall.check(f"{width}: everything from a sender, in parts, asked once", "Delete 2000 reports from Luke" in asked[-1] and len(asked) == 3 and parts == [1500, 500] and "2000 reports deleted" in page.locator("#bug-reports-message").inner_text(), (asked, parts))
    sender = page.locator(".bug-report-sender").first
    sender.locator("summary").click()
    press("Stop feedback from Luke", sender)
    hall.check(f"{width}: a sender is stopped", server.sent("/bugReports/block") == [{"sender": "12", "blocked": "true"}] and "can't send feedback any more" in sender.inner_text(), server.sent("/bugReports/block"))
    page.fill("#bug-reports-player", "lei")
    page.fill("#bug-reports-sender", "luke")
    page.select_option("#bug-reports-reason", "name")
    page.wait_for_timeout(300)
    query = [q for m, p, q, f in server.asked if p == "/bugReports/players"][-1]
    hall.check(f"{width}: the filters go to the server", (query["player"], query["sender"], query["reason"]) == ("lei", "luke", "name") and "Nothing fits" in page.locator("#bug-reports-message").inner_text(), query)
    press("Broken (1)")
    problem = cards.first.inner_text()
    hall.check(f"{width}: broken things have a box to tick", "A card is wrong" in problem and "Game g1" in problem and cards.first.locator(".bug-report-tick").count() == 1 and not page.locator("#bug-reports-player").is_visible(), problem)
    hall.picture(page, f"admin-problems-{width}")
    press("Stopped senders")
    server.blocked = []
    press("Allow again")
    hall.check(f"{width}: and allowed again", server.sent("/bugReports/block")[-1] == {"sender": "12", "blocked": "false"} and "Everybody can send feedback" in page.locator("#bug-reports-message").inner_text(), server.sent("/bugReports/block"))
    page.evaluate("() => $('#bugReportsAdmin').parent().empty().load('includes/admin/statistics.html')")
    page.wait_for_timeout(800)
    page.locator("#statistics-weeks").click()
    ran = page.locator("#statistics-table").inner_text()
    hall.check(f"{width}: Statistics: how games ran, by week, opponent and format, as text", all(w in ran for w in ("12 of 15 fine (80%)", "YodaBot", "9 of 10 fine (90%)", "People only", "Open <b>")), ran)
    page.locator("#statistics-table h2").nth(1).scroll_into_view_if_needed()
    hall.picture(page, f"statistics-{width}")
    hall.check(f"{width}: no script errors in Admin", not page.errors, page.errors)
    hall.close(page)


def in_game(browser, width, height):
    server = Server()
    page = hall.open_page(browser, server, "hall.html", width, height)
    page.evaluate("() => { hall.updateHall = () => {}; }")

    def game(me, seats, more=""):
        server.me, server.seats = me, seats
        page.goto("http://page.test/gemp-swccg/game.html?gameId=g1" + more)
        page.wait_for_function("() => window.ui && ui.allPlayerIds && ui.allPlayerIds.length")
        page.wait_for_timeout(1200)

    button = "() => $('#reportThisPlayer').length ? $('#reportThisPlayer').text() : null"
    game("me", "me,Leia Organa")
    hall.check(f"{width}: in a game, under Options", page.evaluate(button) == "Report this player" and page.evaluate("() => $('#gameOptionsBox #reportThisPlayer').length") == 1, page.evaluate(button))
    page.evaluate("() => $('#reportThisPlayer').click()")
    page.wait_for_timeout(500)
    box = page.locator(".bug-report")
    hall.check(f"{width}: the player is filled in", page.input_value("#reportPlayerName") == "Leia Organa" and "replay are added for you" in box.inner_text(), box.inner_text())
    at = box.bounding_box()
    hall.check(f"{width}: the form fits the game's screen", at["x"] >= 0 and at["y"] >= 0 and at["x"] + at["width"] <= width and at["y"] + at["height"] <= height, at)
    page.select_option("#reportPlayerReason", "stalling")
    page.fill("#reportPlayerNote", "Slow")
    hall.picture(page, f"game-{width}")
    box.get_by_role("button", name="Send report").click()
    page.wait_for_timeout(300)
    hall.check(f"{width}: the game goes with it", server.sent() == [{"player": "Leia Organa", "reason": "stalling", "note": "Slow", "gameId": "g1"}], server.sent())
    hall.check(f"{width}: no script errors in the game", not page.errors, page.errors)
    game("me", "me,Leia Organa,Han,~OzzelBot")
    page.evaluate("() => $('#reportThisPlayer').click()")
    page.wait_for_timeout(500)
    names = page.locator("#reportPlayerName option").all_inner_texts()
    hall.check(f"{width}: with more people one is chosen; bots are not there", page.evaluate(button) == "Report a player" and names == ["Choose a player", "Leia Organa", "Han"], names)
    game("me", "me,~OzzelBot")
    hall.check(f"{width}: against a bot there is nobody to report", page.evaluate(button) is None)
    game("Light Side", "Light Side,Leia Organa", "&playNow=1&guest=1")
    hall.check(f"{width}: a guest has no button", page.evaluate(button) is None)
    page.close()


if __name__ == "__main__":
    hall.OUT = sys.argv[1] if len(sys.argv) > 1 else None
    with sync_playwright() as p:
        browser = p.chromium.launch()
        for size in ((1280, 900), (390, 780)):
            in_hall(browser, *size)
            in_admin(browser, *size)
            in_game(browser, *size)
        browser.close()
    sys.exit(1 if hall.check.failed else 0)
