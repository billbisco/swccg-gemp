#!/usr/bin/env python3
"""Browser checks of Feedback in the Game Hall, on the Play now page and in a game, of the panel at the end of a game, and
of thanks. tools/report-player-check.py has the reports about players and the Admin page. Needs Python Playwright; no server.

    tools/feedback-check.py [folder for pictures]
"""
import importlib.util, json, os, sys, urllib.parse
from xml.sax.saxutils import quoteattr
from check_browser import launch, sync_playwright

spec = importlib.util.spec_from_file_location("hall_check", os.path.join(os.path.dirname(os.path.abspath(__file__)), "hall-browser-check.py"))
hall = importlib.util.module_from_spec(spec)
spec.loader.exec_module(hall)
GAMES = [{"game": "r1", "playerId": 13, "player": "Leia Organa", "format": "Open", "time": hall.NOW}, {"game": "r0", "playerId": 14, "player": "Han", "format": "Open", "time": hall.NOW - 86400000}]
NOTICES = [{"kind": "gift", "from": "Rey", "words": "suits", "gift": {"kind": "mat", "name": "Hoth"}, "time": hall.NOW, "new": True}, {"kind": "thanks", "from": "Leia <i>O</i>", "words": "sport", "time": hall.NOW, "new": True}, {"kind": "thanks", "from": "Troll", "words": "deck", "time": hall.NOW, "new": True},
           {"kind": "fixed", "from": None, "words": "Luke Skywalker: <b>too</b> strong", "time": hall.NOW, "new": False}, {"kind": "thanks", "from": "Han", "words": "learn", "time": hall.NOW - 86400000, "new": False}]
LOG = ["Start of me's turn #1", "me activates 3 Force", "Start of Leia Organa's turn #1", "<div class='cardHint' value='1_19'>Luke</div> is <b>hit</b>", "Start of me's turn #2", "me draws a card"]


class Server(hall.Server):
    me, seats, notices, known, rematch = "me", "me,Leia Organa", 0, True, {"gone": "no"}

    def hall(self):
        return super().hall().replace("<hall ", '<hall notices="%d" ' % self.notices, 1) if self.notices else super().hall()

    def answer(self, method, path, query, form):
        if path.startswith("/notices") or path.startswith("/bugReports") or path.startswith("/metrics"):
            self.asked.append((method, path, query, form))
        if path == "/bugReports/card":
            return "application/json", json.dumps({"known": self.known})
        if path == "/game/g1/cardDetails":
            return super().answer(method, "/deck/cardDetails", query, form)
        if path == "/hall/g1/rematch":
            self.asked.append((method, path, query, form))
            return "application/json", json.dumps(self.rematch)
        reply = {"/notices": {"notices": NOTICES}, "/notices/after": {"replay": "~game$mine"}, "/notices/games": {"games": GAMES[:1] if "gameId" in query else GAMES}}.get(path)
        if reply:
            return "application/json", json.dumps(reply)
        if path.startswith("/notices") or path.startswith("/bugReports") or path.startswith("/metrics"):
            return "application/json", '{"saved":true}'
        if path == "/guest/status":
            return "application/json", '{"enabled":true,"games":[],"loggedIn":false}'
        if path.startswith("/game/g1") and method == "GET":
            return "text/xml", "<gameState cn='1'><ge type='P' participantId='%s' allParticipantIds='%s' sides='Dark,Light'/></gameState>" % (self.me, self.seats)
        if path.startswith("/replay/"):
            seat = path.endswith("$other")   # another seat: other events, the same log
            events = "<ge type='P' participantId='me' allParticipantIds='me,Leia Organa' sides='Dark,Light'/>" + "".join(
                "<ge type='M' message=%s/>" % quoteattr(l) + ("<ge type='W' message='only here'/>" if seat else "") for l in LOG + LOG[2:])
            return "text/xml", "<gameReplay>" + events + "</gameReplay>"
        if path.startswith("/chat"):
            return "text/xml", "<chat/>"
        return super().answer(method, path, query, form)

    def sent(self, *paths):
        return [(path, form) for method, path, query, form in self.asked if method == "POST" and (not paths or path in paths) and path not in ("/metrics/visit", "/hall/g1/rematch")]


BOX = ".bug-report"
choose = lambda page, name: (page.locator(".fb-choices button", has_text=name).click(), page.wait_for_timeout(200))
press = lambda page, name: (page.locator(BOX).get_by_role("button", name=name, exact=True).last.click(), page.wait_for_timeout(400))


def fits(page, width, height):
    at = page.locator(BOX).last.bounding_box()
    return at["x"] >= 0 and at["y"] >= 0 and at["x"] + at["width"] <= width and at["y"] + at["height"] <= height


def in_hall(browser, width, height):
    server = Server()
    page = hall.open_page(browser, server, "hall.html", width, height)
    text = lambda: page.locator("#feedback").inner_text()
    buttons = page.evaluate("() => [...document.querySelectorAll('#infoButtons > *')].map((e) => e.id).slice(0, 2)")
    hall.check(f"{width}: one Feedback button, and the wiki beside it", buttons == ["feedback-button", "wiki-button"], buttons)
    page.locator("#feedback-button").click()
    page.wait_for_timeout(500)
    hall.check(f"{width}: four choices", page.locator(".fb-choices b").all_inner_texts() == ["Something I like", "An idea", "Something is broken", "About a player"], text())
    hall.check(f"{width}: it fits the screen", fits(page, width, height))
    hall.picture(page, f"first-{width}")
    choose(page, "Something I like")
    hall.check(f"{width}: may we quote this: not unless ticked", not page.locator("#feedbackQuote").is_checked() and "We leave out your name" in text() and "They see your name" in text(), text())
    press(page, "Send")
    hall.check(f"{width}: nothing is sent without words", server.sent() == [] and "write a few words" in text(), text())
    page.fill("#feedbackNote", "The new table")
    hall.picture(page, f"like-{width}")
    page.locator("#feedbackQuote").check()
    press(page, "Send")
    hall.check(f"{width}: something liked is sent", server.sent() == [("/bugReports/feedback", {"kind": "like", "note": "The new table", "mayQuote": "true"})] and "good to hear" in text(), server.sent())
    press(page, "Close")
    for name, kind in (("An idea", "idea"), ("Something is broken", "broken")):
        page.locator("#feedback-button").click()
        choose(page, name)
        if kind == "broken":
            hall.check(f"{width}: GitHub is a small link in the form", page.locator("#feedback a").get_attribute("href") == "https://github.com/billbisco/swccg-gemp/issues")
            hall.picture(page, f"broken-{width}")
        page.fill("#feedbackNote", kind)
        press(page, "Send")
        hall.check(f"{width}: {name} is sent", server.sent()[-1] == ("/bugReports/feedback", {"kind": kind, "note": kind, "mayQuote": "false"}), server.sent()[-1])
        press(page, "Close")
    for status, words in ((423, "can't send feedback"), (429, "a lot in one hour"), (503, "can't save this yet")):
        page.route("**/bugReports/feedback", lambda route, request, s=status: route.fulfill(status=s, body=""))
        page.locator("#feedback-button").click()
        choose(page, "An idea")
        page.fill("#feedbackNote", "words")
        press(page, "Send")
        hall.check(f"{width}: {status} is explained, and the words stay", words in text() and page.input_value("#feedbackNote") == "words", text())
        page.unroute("**/bugReports/feedback")

    page.locator("#feedback-button").click()
    choose(page, "About a player")
    hall.picture(page, f"player-{width}")
    choose(page, "Thank a player")
    page.wait_for_timeout(300)
    hall.check(f"{width}: only those one played with, and the form says that they see the name", page.locator("#thankPlayer option").count() == 2 and "Leia Organa reads these words with your name" in text(), text())
    count = len(server.sent())
    press(page, "Send")
    hall.check(f"{width}: a word has to be chosen", "choose what for" in text() and len(server.sent()) == count)
    page.locator(".fb-words button", has_text="Helped me learn").click()
    page.select_option("#thankPlayer", "1")
    hall.picture(page, f"thank-{width}")
    press(page, "Send")
    hall.check(f"{width}: thanks are sent for that game", server.sent()[-1] == ("/notices/thanks", {"game": "r0", "player": "14", "words": "learn"}) and "Han will read it" in text(), server.sent()[-1])
    press(page, "Close")

    page.evaluate("() => addMutedUser({name: 'troll'})")
    server.notices = 3
    page.wait_for_function("() => window.hall")
    for route in page.held[:]:
        page.held.remove(route)
        route.fulfill(body=server.hall(), content_type="text/xml")
    page.wait_for_timeout(1500)
    hall.check(f"{width}: the hall says that there is a gift, without a pop-up", page.locator("#notices-button").inner_text() == "You got a gift" and page.locator(BOX).count() == 0)
    hall.picture(page, f"thanked-{width}")
    page.locator("#notices-button").click()
    page.wait_for_timeout(500)
    lines = page.locator(".fb-notices span").all_inner_texts()
    hall.check(f"{width}: who thanks and for what, as text, and nobody who is muted", lines == ['Rey gave you the table mat Hoth. "This one suits you."', "Leia iOi thanked you: Good sport.", 'You told us about this: "Luke Skywalker: <b>too</b> strong" It is fixed. Thank you.', "Han thanked you: Helped me learn."], lines)
    hall.check(f"{width}: read once, and the button is gone", server.sent()[-1][0] == "/notices/read" and page.locator("#notices-button").count() == 0)
    hall.picture(page, f"notices-{width}")
    hall.check(f"{width}: no script errors in the hall", not page.errors, page.errors)

    # the deck builder: a card's details
    page.evaluate("() => { hall.updateHall = () => {}; }")
    page.goto("http://page.test/gemp-swccg/deckBuild.html")
    page.wait_for_timeout(1500)
    page.evaluate("() => { new CardDetailsPanel(new CardInfoDialog(innerWidth, innerHeight), {load: (id, done) => done({id: id, title: 'Luke', version: {kind: 'current', label: 'x'}, errata: '', texts: [], formats: [], versions: []}), canAdd: () => false, feedback: () => ({signedIn: true})}).show(new Card('1_19', '', '', false, 'x', 'collection', 'me')); }")
    page.wait_for_timeout(500)
    server.known = False
    page.locator(".card-detail-report button").first.click()
    page.wait_for_timeout(700)
    page.fill("#feedbackNote", "Wrong text")
    hall.check(f"{width}: in the deck builder too", "They see your name" in text() and "already" not in text(), text())
    press(page, "Send")
    hall.check(f"{width}: without a game", server.sent()[-1] == ("/bugReports/feedback", {"kind": "broken", "note": "Wrong text", "mayQuote": "false", "cardId": "1_19"}), server.sent()[-1])

    # the Play now page, for guests
    page.goto("http://page.test/gemp-swccg/guest.html")
    page.wait_for_timeout(500)
    page.locator("#feedbackButton").click()
    page.wait_for_timeout(600)
    hall.check(f"{width}: a guest has three choices and nothing about players", page.locator(".fb-choices b").all_inner_texts() == ["Something I like", "An idea", "Something is broken"], text())
    choose(page, "An idea")
    page.fill("#feedbackNote", "Easier start")
    hall.picture(page, f"guest-{width}")
    press(page, "Send")
    hall.check(f"{width}: and can send it", server.sent()[-1] == ("/bugReports/feedback", {"kind": "idea", "note": "Easier start", "mayQuote": "false"}), server.sent()[-1])
    hall.check(f"{width}: no script errors on the Play now page", not page.errors, page.errors)
    page.close()


def in_game(browser, width, height):
    server = Server()
    page = hall.open_page(browser, server, "hall.html", width, height)
    page.evaluate("() => { hall.updateHall = () => {}; }")
    text = lambda: page.locator(BOX).last.inner_text()
    asked = lambda *paths: [form for path, form in server.sent(*paths)]

    def say(*lines):
        page.evaluate("(lines) => lines.forEach((l) => { const e = document.createElement('ge'); e.setAttribute('type', 'M'); e.setAttribute('message', l); ui.processGameEvent(e, false); })", list(lines))
        page.wait_for_timeout(200)

    def game(me, seats, more=""):
        server.me, server.seats = me, seats
        page.goto("http://page.test/gemp-swccg/game.html?gameId=g1" + more)
        page.wait_for_function("() => window.ui && ui.allPlayerIds && ui.allPlayerIds.length")
        page.wait_for_timeout(1000)
        say(*LOG)

    over = lambda: (say("me is the winner due to: Depleted opponent's Life Force"), page.wait_for_timeout(900))
    game("me", "me,Leia Organa")
    hall.check(f"{width}: the form is not loaded before it is opened", page.evaluate("() => typeof FeedbackForm") == "undefined")
    page.evaluate("() => $('#gameOptionsBox #feedbackButton').click()")
    page.wait_for_timeout(500)
    choose(page, "Something is broken")
    hall.check(f"{width}: in a running game this moment is noted", "so does this moment" in text() and page.locator("#feedbackTurn").count() == 0, text())
    page.fill("#feedbackNote", "Luke")
    press(page, "Send")
    hall.check(f"{width}: with its line of the log", asked("/bugReports")[-1] == {"gameId": "g1", "note": "Luke", "turn": "Start of me's turn #2", "after": "1", "line": "me draws a card"}, asked("/bugReports"))
    press(page, "Close")
    page.evaluate("() => { ui.cardInspector.show(new Card('1_19', '', '', false, 'x', 'collection', 'me')); }")
    page.wait_for_timeout(600)
    page.locator(".card-detail-report button").first.click()
    page.wait_for_timeout(500)
    hall.check(f"{width}: a card is reported from its details, and it says when it is known", "About a card" in page.locator(".bug-report .ui-dialog-title").last.inner_text() and "told us about this card already" in text(), text())
    hall.picture(page, f"card-{width}")
    page.fill("#feedbackNote", "Too strong")
    press(page, "Send")
    hall.check(f"{width}: with the card and the moment", {k: asked("/bugReports")[-1].get(k) for k in ("cardId", "note", "line")} == {"cardId": "1_19", "note": "Too strong", "line": "me draws a card"}, asked("/bugReports")[-1])
    press(page, "Close")
    page.evaluate("() => ui.cardInfoDialog.close()")
    count = len(server.sent())
    tap = lambda: (page.locator("#flagMoment, .nt-flag").locator("visible=true").first.click(), page.wait_for_timeout(200))
    tap()
    hall.check(f"{width}: one tap flags the moment and the game goes on", "Flagged. You will be asked" in page.locator("#flagSaid").inner_text() and page.locator(BOX).locator("visible=true").count() == 0 and len(server.sent()) == count)
    hall.picture(page, f"flag-{width}")
    tap()
    say("Leia Organa loses 2 Force")
    tap()
    page.reload()
    page.wait_for_function("() => window.ui && ui.allPlayerIds && ui.allPlayerIds.length")
    page.wait_for_timeout(800)
    say(*LOG)
    server.rematch = {"opponentAsks": False}
    over()
    flags = page.locator(".fb-flags button").all_inner_texts()
    hall.check(f"{width}: the panel asks about each flag, also after the page was loaded again", flags == ["Turn 2, me: me draws a card", "Turn 2, me: Leia Organa loses 2 Force"], flags)
    hall.picture(page, f"over-flags-{width}")
    page.locator(".fb-flags button").first.click()
    page.wait_for_timeout(400)
    hall.check(f"{width}: which also answers how the game ran", asked("/metrics/game")[-1]["answer"] == "off" and len(asked("/metrics/game")) == 1 and "How did the game run?" not in text(), asked("/metrics/game"))
    hall.check(f"{width}: and the form knows the moment", "You flagged: Turn 2, me: me draws a card" in text() and page.locator("#feedbackTurn").count() == 0, text())
    page.fill("#feedbackNote", "Drew twice")
    press(page, "Send")
    hall.check(f"{width}: a flag that is told about is gone", asked("/bugReports")[-1]["after"] == "1" and asked("/bugReports")[-1]["note"] == "Drew twice" and page.locator(".fb-flags button").count() == 1, asked("/bugReports")[-1])
    press(page, "Close")
    server.rematch = {"opponentAsks": True}
    page.wait_for_timeout(4300)
    hall.check(f"{width}: the panel says that the opponent would like a rematch", "Leia Organa would like a rematch." in text() and page.url.endswith("g1"), text())
    server.rematch = {"opponentAsks": False}
    page.locator("#afterGame button", has_text="Rematch").click()
    page.wait_for_timeout(400)
    wishes = [f["wants"] for m, p, q, f in server.asked if p == "/hall/g1/rematch"]
    hall.check(f"{width}: asking for one waits for the other", wishes[-1] == "true" and set(wishes[:-1]) == {"false"} and "Waiting for Leia Organa. Same decks, same format." in text() and "No rematch" in text(), (wishes, text()))
    hall.picture(page, f"rematch-{width}")
    note = lambda: page.evaluate("() => JSON.parse(localStorage.getItem('gemp.rematch'))")
    hall.check(f"{width}: the hall beside it can see that this page goes to the rematch itself", note()["gameId"] is None and note()["at"] > 0, note())
    server.rematch = {"opponentAsks": False, "opponentLeft": True}
    page.wait_for_timeout(4300)
    hall.check(f"{width}: it says when the opponent has left", "Leia Organa has closed this window. To play somebody else, open a table in the Game Hall." in text() and "Waiting for" not in text(), text())
    server.rematch = {"gameId": "g1", "opponentAsks": True}
    with page.expect_navigation(timeout=9000):
        pass
    hall.check(f"{width}: and leads into the new game", page.url.endswith("game.html?gameId=g1") and note()["gameId"] == "g1", [page.url, note()])
    server.rematch = {"gone": "There is no rematch for this game any more."}
    page.evaluate("() => sessionStorage.clear()")
    page.wait_for_function("() => window.ui && ui.allPlayerIds && ui.allPlayerIds.length")
    page.wait_for_timeout(1000)
    say(*LOG)
    over()
    hall.check(f"{width}: without a rematch there is no button", page.locator("#afterGame button", has_text="Rematch").locator("visible=true").count() == 0)
    hall.check(f"{width}: the panel at the end: the result, the question and what one can do", all(w in text() for w in ("You won: your opponent has no Life Force left.", "How did the game run?", "Fine", "Something was off", "Thank Leia Organa", "Watch the replay", "Go to Game Hall", "Stay here")) and "Play again" not in text(), text())
    hall.check(f"{width}: it fits the screen", fits(page, width, height))
    link = page.locator("#afterGame a").get_attribute("href")
    hall.check(f"{width}: the game's replay", link == "/gemp-swccg/game.html?replayId=~game%24mine", link)
    hall.picture(page, f"over-{width}")
    say("me is the winner due to: Life Force depleted")
    hall.check(f"{width}: only one panel", page.locator("#afterGame").count() == 1)
    before = len(asked("/metrics/game"))
    page.locator("#afterGame button", has_text="Something was off").click()
    page.wait_for_timeout(500)
    hall.check(f"{width}: one tap counts", asked("/metrics/game")[before:] == [{"gameId": "g1", "answer": "off"}], asked("/metrics/game"))
    turns = page.locator("#feedbackTurn option").all_inner_texts()
    hall.check(f"{width}: when: the turns of the game", turns == ["I don't remember", "Turn 1: me", "Turn 1: Leia Organa", "Turn 2: me"], turns)
    page.select_option("#feedbackTurn", "1")
    lines = page.locator("#feedbackLine option").all_inner_texts()
    hall.check(f"{width}: or a line of that turn, as text", lines == ["Somewhere in this turn", "Luke is hit"], lines)
    page.select_option("#feedbackLine", index=1)
    page.fill("#feedbackNote", "Luke has armor")
    hall.picture(page, f"off-{width}")
    press(page, "Send")
    hall.check(f"{width}: the report names that moment", asked("/bugReports")[-1] == {"gameId": "g1", "note": "Luke has armor", "turn": "Start of Leia Organa's turn #1", "after": "1", "line": "Luke is hit"}, asked("/bugReports")[-1])
    press(page, "Close")
    page.locator("#afterGame button", has_text="Thank Leia Organa").click()
    page.wait_for_timeout(600)
    page.locator(".fb-words button", has_text="Good sport").click()
    press(page, "Send")
    hall.check(f"{width}: the opponent is thanked for this game", asked("/notices/thanks") == [{"game": "r1", "player": "13", "words": "sport"}], asked("/notices/thanks"))
    press(page, "Close")

    page.route("**/gemp-swccg-server/bugReports", lambda route: route.fulfill(status=404, body=""))
    page.evaluate("() => { Feedback.open({ui: ui}); }")
    choose(page, "Something is broken")
    page.fill("#feedbackNote", "Too late")
    press(page, "Send")
    hall.check(f"{width}: when the game is closed the words are kept, with the player's replay", asked("/bugReports/feedback")[-1:] == [{"kind": "broken", "note": "Too late\n\nReplay: ~game$mine"}] and "helps us" in text(), asked("/bugReports/feedback"))
    page.unroute("**/gemp-swccg-server/bugReports")
    press(page, "Close")
    press(page, "Stay here")
    hall.check(f"{width}: the panel can be closed", page.locator(BOX).count() == 0)
    hall.check(f"{width}: no script errors in the game", not page.errors, page.errors)

    game("Light Side", "Light Side,~OzzelBot", "&participantId=Light%20Side&playNow=1&guest=1")
    over()
    hall.check(f"{width}: a guest gets it too, with the ways on from Play now", all(w in text() for w in ("Fine", "Play again", "Create an account", "Stay here", "Watch the replay")) and "Thank" not in text() and "Game Hall" not in text(), text())
    hall.picture(page, f"over-guest-{width}")
    page.locator("#afterGame button", has_text="Fine").click()
    page.wait_for_timeout(300)
    hall.check(f"{width}: Fine is a complete answer", asked("/metrics/game")[-1] == {"gameId": "g1", "answer": "fine"} and "Good. Thank you." in text() and page.locator(BOX).count() == 1, text())
    game("me", "me,Leia Organa,Han,~OzzelBot")
    over()
    hall.check(f"{width}: more than two players: Play again, and whom to thank is asked", "Play again" in text() and "Thank a player" in text(), text())
    game("spectator", "Leia Organa,Han")
    over()
    hall.check(f"{width}: a watcher gets no panel and no flag", page.locator(BOX).count() == 0 and page.locator("#flagMoment, .nt-flag").count() == 0)
    moment = urllib.parse.quote(json.dumps({"turn": LOG[2], "after": 1, "line": "Luke is hit"}))
    for replay, at in (("12$mine", 9), ("13$other", 16)):
        page.goto(f"http://page.test/gemp-swccg/game.html?replayId={replay}&moment={moment}")
        page.wait_for_timeout(1200)
        seen = page.evaluate("() => [ui.replay.at, ui.chatBox.chatMessagesDiv.children('.gameMessage').last().text()]")
        hall.check(f"{width}: the replay {replay} opens at the moment of a report, just after its line", seen == [at, "Luke is hit"], seen)
    hall.check(f"{width}: still no script errors", not page.errors, page.errors)
    page.close()


def game_gone(browser, width, height):
    """A game that is not on the server any more, and somebody who was signed out by a restart: said in the middle of the page."""
    for status, words, button in ((404, "It is no longer on the server.", "Go to Game Hall"), (401, "Please sign in again.", "Sign in")):
        server = Server()
        server.failing = {"/game/g1": status, **({"/deck/list": 401} if status == 401 else {})}   # signed out: the sign-in page stays
        page = hall.open_page(browser, server, "game.html?gameId=g1", width, height)
        page.wait_for_timeout(1500)
        said = page.locator(".ui-dialog:visible")
        hall.check(f"{width}: {status} is explained once, with a way on", said.count() == 1 and words in said.inner_text() and button in said.inner_text(), said.all_inner_texts())
        if status == 401:
            been = []  # the sign-in page goes straight back when somebody is signed in, as here
            page.on("framenavigated", lambda frame: been.append(frame.url))
            said.locator("button", has_text=button).click()
            page.wait_for_timeout(2500)
            hall.check(f"{width}: signing in leads back to the game", any(url.endswith("index.html?return=%2Fgemp-swccg%2Fgame.html%3FgameId%3Dg1") for url in been), been)
        page.close()


if __name__ == "__main__":
    hall.OUT = sys.argv[1] if len(sys.argv) > 1 else None
    with sync_playwright() as p:
        browser = launch(p)
        for size in ((1280, 900), (390, 780)):
            in_hall(browser, *size)
            in_game(browser, *size)
            game_gone(browser, *size)
        browser.close()
    sys.exit(1 if hall.check.failed else 0)
