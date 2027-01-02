"""Every page of the web client and the states in which device-sweep.py looks at it, with the stand-in servers of the other checks.

pages() finds the pages by itself. A page without an entry in STATES is still opened plain, signed in and signed out, so a new
page is looked at from its first day. How to add a state: docs/devices.md.
"""
import importlib.util, json, mimetypes, os, re, sys, urllib.parse

HERE = os.path.dirname(os.path.abspath(__file__))
MATERIAL = os.path.join(HERE, "device-material")


def tool(name):
    """Another check, as a module, without its command line."""
    argv, sys.argv = sys.argv, sys.argv[:1]
    try:
        spec = importlib.util.spec_from_file_location(name.replace("-", "_"), os.path.join(HERE, name + ".py"))
        module = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(module)
    finally:
        sys.argv = argv
    return module


phone, finder, host = tool("hall-phone-check"), tool("deck-finder-check"), tool("campaign-host-check")
perf, crowd, event, feedback = tool("table-perf-check"), tool("table-crowd-check"), tool("event-page-check"), tool("feedback-check")
hall, FEED = phone.h, crowd.checks.FEED
WEB = os.path.realpath(hall.WEB)
JAVA = os.path.realpath(os.path.join(WEB, "../java"))
LONG = "A_rather_long_player_name%d"


# ---------------------------------------------------------------- the servers

def looks():
    """The Merchant's looks (looks.json) for a player with 600 credits who has two of them."""
    items = []
    for item in json.load(open(os.path.join(HERE, "..", "src", "gemp-swccg-server", "src", "main", "resources", "looks.json"), encoding="utf-8")):
        if item.get("earned"):
            item.update(achievement="Return Of The Jedi", how="You win the game after being behind by 20 or more Life Force.")
        items.append(dict(item, owned=item["id"] in ("light-hoth", "title-nerf-herder"), worn=item["id"] == "light-hoth"))
    return {"player": LONG % 1, "credits": 600, "items": items, "gifts": {"left": 2, "perDay": 3, "taken": True}}


class Server(phone.Full):
    """The full stand-in of the phone check, with tables and decks, and more: {path: answer or function of (method, query, form)}."""
    def __init__(self, more=None, signed_in=True):
        super().__init__()
        full = phone.server()
        self.options, self.mine, self.library, self.tables, self.failing = full.options, full.mine, full.library, full.tables, {}
        self.more, self.signed_in = more or {}, signed_in

    def answer(self, method, path, query, form):
        """(kind, body), a status, or None for a question that stays open."""
        for start, reply in self.more.items():
            if path == start or start.endswith("*") and path.startswith(start[:-1]):
                reply = reply(method, path, query, form) if callable(reply) else reply
                if reply != "usual":
                    return reply if isinstance(reply, (tuple, int)) or reply is None else ("application/json", json.dumps(reply))
        if not self.signed_in:
            if path == "/guest/status":
                return "application/json", json.dumps({"enabled": True, "loggedIn": False, "games": []})
            if path == "/":
                return "text/html", "<p>There are 5 people in the Game Hall</p>"
            if not path.startswith(("/hall/formats", "/deck/cardDetails", "/eventHistory", "/lookChecks", "/deck/find")):
                return 401
        if method == "POST" and path.endswith("/update"):
            return None
        try:
            return super().answer(method, path, query, form)
        except (KeyError, ValueError, StopIteration):    # a question that the stand-in does not know in this form
            return "application/json", "{}"


class Admin(Server):
    def answer(self, method, path, query, form):
        if path == "/playerStats/playerInfo":
            return "application/json", json.dumps({"name": "me", "type": "alp"})
        return super().answer(method, path, query, form)


class Director(Server):
    director = True


class Drafter(Server):
    drafted = True


class Finder(finder.Server):
    """Decks to find, and the deck builder with cards."""
    more = {}

    def answer(self, method, path, query, form):
        if method == "POST" and path.endswith("/update"):
            return None
        return super().answer(method, path, query, form)


CHAT = "<chat roomName='g1'>" + "".join("<message from='%s' date='%d'>%s</message>" % (who, hall.NOW + n * 60000, text) for n, (who, text) in enumerate(
    [("System", "Welcome"), ("me", "Hello, good luck"), (LONG % 1, "Hi"), (LONG % 1, "A long line of words that needs more than one row. " * 3)])) + "<user>me</user><user>%s</user></chat>" % (LONG % 1)


def table_server(more):
    chat = lambda method, *_: ("text/xml", CHAT) if method == "GET" else None
    return lambda: Server({**more, "/chat/*": chat})


def material(name):
    return json.load(open(os.path.join(MATERIAL, name + ".json"), encoding="utf-8"))


def side_game(name):
    """Podrace, senate, lightsaber: one state of a real game, as the server tells it."""
    return table_server({"/%s/view/*" % name: material(name), "/game/*": lambda method, *_: None if method == "POST" else ("text/xml", '<gameState cn="1"/>')})


def sabacc(what):
    def view(*_):
        s = host.Server()
        v = s.view("prologue-%d" % next(i for i, x in enumerate(host.ITEMS) if "portrait" in x and "hands" in x) if what == "prologue" else "table-1")
        card = lambda id, n: {"blueprintId": id, "value": n, "title": "Card " + id, "cardId": n}
        if what == "play":
            v.update(hand=2, phase="draw", handInProgress=True, yourHand={"cards": [card("1_%d" % n, n) for n in (3, 4, 5, 6)], "total": 18}, dealerHand={"count": 2, "revealed": False},
                     decision={"id": 2, "type": "MULTIPLE_CHOICE", "text": "Do you want to draw another sabacc card?", "params": {"results": ["Yes", "No"]}})
        return v
    return table_server({"/sabacc/view/*": view, "/game/*": lambda method, *_: None if method == "POST" else ("text/xml", '<gameState cn="1"/>')})


CAMPAIGN = {"started": True, "purse": 50, "chapter": "one", "activeGameId": None, "pendingStory": [], "storySoFar": [{"title": "The Dune Sea", "text": "The crawler stops at the foot of the dune, and nobody is in a hurry. " * 4}],
            "prologueAvailable": True, "chapters": [{"id": "one", "title": "Stranded", "location": "Dune Sea", "state": "open", "art": "images/sabacc/bg-dune-ls.png", "opponents": [
                {"dealerId": n.lower(), "name": n, "state": state, "portrait": "images/sabacc/iasa.png", "bank": 100, "bankLeft": 60, "minBet": 1, "maxBet": 20, "canSit": state == "open"} for n, state in (("Kitwik", "open"), ("Iasa", "locked"), ("Dannik", "beaten"))]}]}
LOOK = {"checks": [{"id": "look-%d" % n, "title": "Luke Skywalker, version %d" % n, "why": "His picture lies the other way round while he is a captive.", "cards": ["1_19"], "side": "LIGHT"} for n in range(4)], "admin": True, "name": "me"}
TRY = {"card": "1_168", "title": "Darth Vader", "side": "DARK", "starts": [{"id": "hand", "text": "In my hand"}, {"id": "table", "text": "On table"}]}
LOOKS = lambda: Server({"/lookChecks": LOOK, "/lookChecks/card": TRY, "/lookChecks/results": {"results": [{"check": "look-1", "user": LONG % 1, "looksRight": False, "note": "The card lies the wrong way round", "game": "g1", "time": hall.NOW}]}})


def details(id):
    versions = [{"id": i, "kind": k, "label": l, "code": "", "date": None, "source": None, "title": "Darth Vader", "horizontal": False, "testingText": None, "backSideTestingText": None} for i, k, l in ((id, "current", "Current text"), (id + "o", "older", "Original printing"))]
    text = "If alone at a battleground, adds one battle destiny. Opponent may not cancel or modify his game text. " * 3
    return {"id": id, "title": "Darth Vader, Dark Lord Of The Sith", "errata": "", "version": versions[0], "texts": [{"heading": "Game text", "text": text, "back": False}],
            "formats": [{"code": "open", "name": "Open", "playedText": None}, {"code": "premiere_ds2", "name": "Premiere - Death Star II", "playedText": None}], "versions": versions}


DETAILS = {"/deck/cardDetails": lambda m, p, query, f: details(query.get("blueprintId", "1_168"))}


# ---------------------------------------------------------------- the game table

many = lambda name, values: "".join('<parameter name="%s" value="%s"/>' % (name, v) for v in values)
ask = lambda kind, text, body, number=21, who="me": '<ge type="D" id="%d" participantId="%s" decisionType="%s" text="%s">%s</ge>' % (number, who, kind, text, body)
EMPTY = '<ge type="P" allParticipantIds="you,me" participantId="me"/><ge type="TC" participantId="me"/><ge type="GPC" phase="Activate (turn #1)"/>'


def choose_cards(count, who="me"):
    empty = ["null"] * count
    return ask("ARBITRARY_CARDS", "Choose a card to take into hand from your Reserve Deck", many("cardId", ["temp%d" % n for n in range(count)]) + many("blueprintId", ["1_%d" % (n + 1) for n in range(count)]) + many("testingText", empty)
               + many("backSideTestingText", empty) + many("horizontal", ["true" if n % 9 == 0 else "false" for n in range(count)]) + many("selectable", ["true"] * count) + many("cardText", [""] * count) + many("min", ["1"]) + many("max", ["1"]), 24, who)


def actions(ids, who="me"):
    n = len(ids)
    return ask("CARD_ACTION_CHOICE", "Choose Deploy action or Pass", many("cardId", ids) + many("actionId", range(n)) + many("actionText", ["Deploy"] * n) + many("blueprintId", ["inPlay"] * n)
               + many("testingText", ["null"] * n) + many("backSideTestingText", ["null"] * n) + many("horizontal", ["false"] * n) + many("noPass", ["false"]), 22, who)


def table_game(board):
    def answer(method, path, query, form):
        what = path.split("/", 3)[3] if path.count("/") > 2 else ""
        if what == "":
            return ("text/xml", '<gameState cn="1">' + board + "</gameState>") if method == "GET" else None
        if what == "cardInfo":
            return "text/html", "<b>Power</b>: 6 <b>Ability</b>: 6"
        return details("1_1") if what == "cardDetails" else "application/json", "{}"
    return lambda: Server({"/game/*": lambda m, p, q, f: details("1_1") if p.endswith("/cardDetails") else answer(m, p, q, f), "/chat/*": lambda method, *_: ("text/xml", CHAT) if method == "GET" else None, **DETAILS})


feed = lambda xml: lambda page: page.evaluate(FEED, xml)
DONE = "ui.cleanupDecision()"
tab = lambda box: "$('#bottomLeftTabs a[href=\"#%s\"]').click()" % box


def table_flows(view):
    """view: new or original (the Classic table)."""
    url = lambda who="me": "game.html?gameId=g1&participantId=%s&view=%s" % (who, view)
    ids = "ui.hand ? ui.hand.getCardElems().map((e) => $(e).data('card').cardId).slice(0, 5) : []"
    prompt = {"main": "#Pass"}
    table = {"area": ".nt-table" if view == "new" else ("the locations", "[0, ui.tableAreaTop, innerWidth, $('#bottomLeftTabs').offset().top - ui.tableAreaTop]")}
    deploy = lambda page: page.evaluate(FEED, actions(page.evaluate("$('.card').get().map((e) => $(e).data('card')).filter((c) => c && c.zone === 'HAND').map((c) => c.cardId).slice(0, 5)")))
    battle = ask("MULTIPLE_CHOICE", "Do you want to draw battle destiny, or use the weapon of &lt;div class='cardHint' value='1_19'&gt;Luke&lt;/div&gt;?", many("results", ["Yes, draw one", "No"]) + many("defaultIndex", ["-1"]), 23)
    flows = [
        Flow(view + "-table", url(), table_game(perf.board()), [
            ("full board", None, table), ("deploy or pass", deploy, prompt), ("yes or no", lambda page: (page.evaluate(DONE), page.evaluate(FEED, battle))),
            ("a number", lambda page: (page.evaluate(DONE), page.evaluate(FEED, ask("INTEGER", "How much Force do you want to activate?", many("min", [0]) + many("max", [12]) + many("defaultValue", [3]), 25)))),
            ("choice of 40 cards", lambda page: (page.evaluate(DONE), page.evaluate(FEED, choose_cards(40)))),
            ("a card, large", lambda page: (page.evaluate(DONE), page.evaluate("ui.displayCardInfo($('.card').get().map((e) => $(e).data('card')).filter((c) => c && c.zone === 'AT_LOCATION')[0])"))),
            ("settings", lambda page: (page.evaluate("$('.ui-dialog-content:visible').dialog('close')"), show_box(page, "settingsBox"))), ("options", lambda page: show_box(page, "gameOptionsBox")),
            ("concede?", "$('#concedeGame').click()"), ("feedback", "$('.ui-dialog-content:visible').dialog('close'); Feedback.open({ui: ui})"),
            ("chat", lambda page: (page.evaluate("$('.ui-dialog-content:visible').dialog('close')"), show_box(page, "chatBox"))),
            ("game over", feed('<ge type="M" message="me is the winner due to: Life Force depleted"/>')), ("connection lost", "ui.showErrorDialog('Server connection error', 'Unable to connect to server. Either server is down or there is a problem with your internet connection.', true, false, true)")]),
        Flow(view + "-start", url(), table_game(EMPTY), [("empty table", None), ("choice of 3 cards", feed(choose_cards(3)))]),
        Flow(view + "-crowd", url("p1"), table_game("".join(crowd.CROWD)), [("six players", None, table), ("six players, whom?", feed(ask("MULTIPLE_CHOICE", "Force drain: whom?", many("results", ["p2", "p3", "p5", "p6"]) + many("defaultIndex", ["-1"]), 23, "p1")))]),
        Flow(view + "-replay", "game.html?replayId=x$x&view=" + view, lambda: Server({"/replay/*": lambda m, p, q, f: {} if p.endswith("/rules") else ("text/xml", "<gameReplay>" + perf.board() + "".join(perf.move(n) for n in range(6)) + "</gameReplay>"), **DETAILS}), [("replay", None)])]
    return flows


def show_box(page, box):
    """Settings, options and chat: tabs beside the Classic table and on a computer, a drawer on a phone's New table."""
    page.evaluate("() => { if ($('body').hasClass('nt-phone') && !$('body').hasClass('nt-show-log')) { const b = $('[data-tool=chat], [data-choice=log], [data-tool=log]').filter(':visible')[0]; if (b) b.click(); else gameViews.view.settings.toggle('log'); } }")
    page.evaluate("() => { %s }" % tab(box))


# ---------------------------------------------------------------- pages and states

class Flow:
    """A page opened once, and the states it goes through: (name, what to do, {"main": the way on, "area": what the page is there for, "wait": ms}). What to do: a script, a
    function of the page, or None for the page as it opens."""
    def __init__(self, name, url, server, states, covers=()):
        self.name, self.url, self.server, self.covers = name, url, server, covers
        self.states = [(s + ({},))[:3] for s in states]


go = lambda place: "location.hash = '#%s'" % place
click = lambda selector, n=0: lambda page: page.locator(selector).nth(n).click(timeout=5000)
CLOSE = "$('.ui-dialog-content:visible').dialog('close')"


def hall_flows():
    picker = lambda row: lambda page: page.locator(row).first.evaluate("(e) => e.click()")
    shut = "SearchPicker.opened && SearchPicker.opened.close(); "
    place = lambda name: (name, go(name), {"wait": 700})
    return [
        Flow("hall", "hall.html", Server, [
            ("hall", None, {"main": ".hall-play-button-play", "area": "#hall"}), ("the filter", "$('.hall-filter-toggle:visible').click()"), ("the chat", "$('.hall-filter-toggle:visible').click(); $('#hall-chat-toggle:visible').click()"),
            ("play", "$('#hall-chat-toggle:visible').click(); hall.playButton.click()"), ("create a table", "hall.playCasualChoice.click()", {"wait": 600}), ("choose a format", picker("#create-table-popup .sp-button:visible")),
            ("choose a deck", lambda page: (page.evaluate(shut), picker("#create-table-popup .play-form-deck-row:visible .sp-button")(page))),
            ("game options", shut + "$('.play-options-trigger:visible').click()"), ("play a bot", "hall.showPlayForm('ai')"), ("create a tournament", "hall.showTournamentForm('constructed')"), ("create a draft", "hall.showTournamentForm('draft')"),
            ("league table", "hall.showLeaguePanel()"), ("join a table", "hall.closePlayOverlay(); $('tr.tablet1 button:contains(Join)').click()", {"wait": 500})]),
        Flow("windows", "hall.html", Server, [
            ("game rules", click("tr.tablet1 .game-option-chips")), ("feedback", lambda page: (page.keyboard.press("Escape"), page.evaluate("$('.ui-dialog-content:visible').dialog('close'); $('#feedback-button').click()")), {"wait": 600}),
            ("something is broken", click(".fb-choices button", 2)), ("player menu", CLOSE + "; $('tr.tablet1 .player-menu-target').first().click()"),
            ("sabacc", lambda page: (page.keyboard.press("Escape"), page.evaluate("hall.playButton.click(); hall.showSabaccPanel(); hall.sabaccInfo = {decks: ['One', 'Two'], dealers: [{id: 'o', name: 'OzzelBot', variant: 'x'}]}; hall.fillSabaccDealers()"))),
            ("podrace", "hall.showPodracePanel()", {"wait": 600}), ("senate", "hall.showSenatePanel()", {"wait": 600}), ("lightsaber", "hall.showLightsaberPanel()", {"wait": 600})]),
        Flow("places", "hall.html", Server, [place(name) for name in phone.PAGES + ("events/championship", "events/challenger")],
             covers=("events", "account", "info", "help", "gameHistory", "yourStats", "yourCollectionStats", "achievements", "help/manual", "help/formatRules", "help/leagueRules", "info/changeLog", "info/contribute")),
        Flow("event details", "hall.html", Server, [("calendar", go("events/calendar"), {"wait": 900}), ("a league in the calendar", "$('.calendar-bar.kind-league:visible, .calendar-item.kind-league:visible').first().click()", {"wait": 700}),
             ("a league", lambda page: (page.evaluate(go("events/leagues")), page.wait_for_timeout(600), page.evaluate("$('#eventLeagueList button').first().click()")), {"wait": 900})]),
        Flow("admin", "hall.html", Admin, [place("admin/" + name) for name in ("general", "league", "users", "reports", "statistics", "playtesting", "commentator")],
             covers=("admin", "admin/generalAdmin", "admin/leagueAdmin", "admin/userAdmin", "admin/bugReports", "admin/statistics", "admin/playtestingAdmin", "admin/commentatorAdmin")),
        Flow("ready", "hall.html", lambda: with_tables("STARTING"), [("my game waits", None)])]


def with_tables(status):
    s = Server()
    s.tables = [phone.table("t1", "PLAYING", "open", ["me", LONG % 1], 1, playing="true"), phone.table("t2", "WAITING", "open", ["me (DARK)"], 3, playing="true")]
    return s


def deck_flows():
    menu = lambda title: lambda page: page.locator("#manageDecks [title='%s']" % title).first.evaluate("(e) => e.click()")
    away = lambda then: lambda page: (page.evaluate(CLOSE), then(page) if callable(then) else page.evaluate(then))
    def steps():
        return [("new deck", None, {"area": ("the deck or the cards", "(() => { const r = ['#deckDiv', '#collectionDiv'].map((s) => document.querySelector(s).getBoundingClientRect()).sort((a, b) => b.width * b.height - a.width * a.height)[0]; return [r.left, r.top, r.width, r.height]; })()")}), ("my decks", menu("Deck list")), ("a deck", lambda page: page.locator("#myDecks .deckItem button, #myDecks button").first.evaluate("(e) => e.click()"), {"wait": 700}),
                ("sample decks", away(menu("Sample decks"))), ("rename", away(menu("Rename deck"))), ("check the deck", away(menu("Validate Deck"))), ("import", away(menu("Import Deck"))),
                ("notes and versions", lambda page: (page.evaluate("$('.ui-dialog-content:visible').dialog('close')"), page.locator("#deckExtrasButton, [title^=Notes]").first.evaluate("(e) => e.click()"))),
                ("a card", away("(() => { const c = $('#deckDiv .card .actionArea, #normal-collection .card .actionArea').first(); c.trigger($.Event('click', {which: 2})); })()")),
                ("the cards", lambda page: (page.evaluate(CLOSE), page.evaluate("$('#deckTabs button:visible').eq(1).click()")), {"area": "#collectionDiv"})]
    def server():
        s = Finder()
        return s
    return [Flow("deck " + layout, "deckBuild.html?layout=" + layout, server, steps()) for layout in ("pictures", "list")] + [Flow("deck classic", "deckBuild.html?layout=classic", server, steps()[:3])]


# ---------------------------------------------------------------- with friends

VISIT = {"loggedIn": True, "guest": False, "name": "me", "days": 15, "earned": []}
VISITOR = {"loggedIn": False, "guest": True, "name": "guest", "days": 15, "earned": ["Lucky"]}
SEAT = {"code": "ABC234", "game": "sabacc", "name": "Dune Sea Sabacc", "portrait": "images/sabacc/rkik.png", "table": "rkik", "choice": "rkik", "choices": ["rkik"], "host": LONG % 1, "hostThere": True, "mine": False, "me": "me", "taken": False, "over": False, "open": True}
ROW = {"code": "ABC234", "host": LONG % 1, "people": 5, "room": True, "name": "Dune Sea Sabacc", "portrait": "images/sabacc/rkik.png"}


def full_table(phase, turn, people=8):
    """Sabacc for up to eight, as FullTable.view tells it; I sit at seat 0."""
    def answer(method, path, query, form):
        card = lambda n, kind="fixed": {"blueprintId": "1_%d" % (n + 1), "title": "A card with a name", "value": n, "kind": kind}
        seats = []
        for n in range(people):
            house = people < 8 and n > 2
            s = {"seat": n, "name": "me" if n == 0 else "Sergeant Doallyn" if house else LONG % n, "house": house, "portrait": "images/sabacc/%s.png" % ("iasa" if n % 2 else "rkik"), "points": 90 + n, "net": n - 10, "stake": 5 if phase == "draw" else 0,
                 "in": phase == "draw", "passed": n % 3 == 1, "leaving": False, "count": 2 + n % 4}
            if phase == "draw" and n == 0:
                s.update(cards=[card(3), card(4, "clone"), card(6, "wild"), card(2), card(1)], total=16, count=5)
            if phase == "bet":
                s.update(count=0, shown={"cards": [card(c % 7, ["fixed", "wild", "clone"][c % 3]) for c in range(2 + n % 4)], "total": 7 + n, "perfect": False, "won": n == 4, "change": 35 if n == 4 else -5})
            if n == 3:
                s["says"] = {"say": "Utinni! Ee-chee-wa!", "means": "Ha! Mine!", "mood": "happy"}
            seats.append(s)
        return {"code": "ABC234", "version": 7, "name": "Dune Sea Sabacc", "house": "rkik", "wild": "Wild cards count from 1 to 7", "clone": "Clone cards copy a card", "perk": "The dealer wins ties", "open": True, "host": "me", "me": 0, "phase": phase, "hand": 4, "bet": 5,
                "result": LONG % 4 + " wins the hand with 11." if phase == "bet" else None, "turn": turn, "seconds": 30, "most": 90, "seats": seats, "log": []}
    return table_server({"/guest/visit": VISIT, "/fullTable/*": answer})


def free_table(name):
    """The free table as FreeTable.view told it once (tools/free-table-views.json); nothing happens after that."""
    def answer(method, path, query, form):
        if method == "POST":
            return {}
        return None if "since" in query else json.load(open(os.path.join(HERE, "free-table-views.json"), encoding="utf-8"))[name]
    return table_server({"/guest/visit": VISIT, "/freeTable/*": answer})


def race_eight(state):
    """Podracing for up to eight as the server told it in a race (tools/minigame-views/podrace-eight.json)."""
    with open(os.path.join(HERE, "minigame-views", "podrace-eight.json"), encoding="utf-8") as f:
        view = json.load(f)[state]
    return table_server({"/guest/visit": VISIT, "/raceTable/*": view})


def views(name, path, prefix, wanted):
    """A minigame in the states that its phone check has recorded (tools/minigame-views), if it is there."""
    file = os.path.join(HERE, "minigame-views", name + ".json")
    if not os.path.isfile(file):
        return []
    known = json.load(open(file, encoding="utf-8"))
    return [Flow(path[:-5] + " " + key.split(" ")[0], path + "?gameId=g1&participantId=me", table_server({"/guest/visit": VISIT, "/%s/view/*" % name: known[key], "/game/*": lambda method, *_: None if method == "POST" else ("text/xml", '<gameState cn="1"/>')}), [(key.split(" ")[0], None, {"wait": 1500})])
            for want in wanted for key in sorted(known) if key.startswith(want + " ")][:len(wanted)]


def after(ms):
    return {"wait": ms}


STATES = {
    "hall.html": hall_flows(),
    "deckBuild.html": deck_flows(),
    "game.html": table_flows("new") + table_flows("original"),
    "guest.html": [Flow("guest", "guest.html", lambda: Server(signed_in=False), [("play as a guest", None, {"main": "#playNowButton"})]), Flow("games", "guest.html", Server, [("a saved game", None), ("feedback", click("#feedbackButton"))])],
    "index.html": [Flow("sign in", "index.html", lambda: Server({"/testAccounts": 404}, signed_in=False), [("sign in", None, {"main": "#signInButton"})]),
                   Flow("test server", "index.html", lambda: Server({"/testAccounts": ("text/html", "")}, signed_in=False), [("sign in on Test", None, {"main": "#signInButton"})])],
    "decks.html": [Flow("find", "decks.html", Finder, [("decks", None)]), Flow("deck", "decks.html?deck=t1", Finder, [("a deck", None)])],
    "merchant.html": [Flow("merchant", "merchant.html", Server, [("cards", None), ("the filters", "$('.filtersToggle:visible').click()"), ("buy?", "$('.filtersToggle[aria-expanded=true]').click(); $('.sellPrice').eq(1).click()"),
                                                                 ("a card", CLOSE + "; $('.card .actionArea').eq(2).trigger($.Event('click', {which: 2}))")]),
                      Flow("looks", "merchant.html#looks", lambda: Server({"/looks": looks()}), [("card backs", None), ("table mats", "document.querySelector('[data-item=mat-endor]').scrollIntoView()"), ("Podracer paint", "document.querySelector('[data-item=pod-hyperspace]').scrollIntoView()", after(900)), ("titles", "document.querySelector('[data-item=title-high-roller]').scrollIntoView()"), ("buy it?", "document.querySelector('[data-buy=title-moff]').click()"), ("give it?", "document.querySelector('.lk-ask').close(); document.querySelector('[data-give=pod-hyperspace]').click()")])],
    "draft.html": [Flow("draft", "draft.html?tournamentId=x", Drafter, [("choose", None), ("a card", click("#picksDiv .card .actionArea", 2))])],
    "soloDraft.html": [Flow("solo draft", "soloDraft.html?leagueType=x", Drafter, [("choose", None), ("a card", "$('#picksDiv .card .actionArea').eq(2).trigger($.Event('click', {which: 2}))")])],
    "campaign.html": [Flow("campaign", "campaign.html", lambda: Server({"/sabacc/campaign": CAMPAIGN}), [("chapter", None), ("the story", "$('.cp-story-again').click()", after(900))])],
    "sabacc.html": [Flow("sabacc " + what, "sabacc.html?gameId=g1&participantId=me", sabacc(what), [(what, None, after(900))]) for what in ("bet", "play", "prologue")],
    **{name + ".html": [Flow(name, name + ".html?gameId=g1&participantId=me", side_game(name), [("table", None, after(1200)), ("the chat", "document.querySelector('.%s-tool-chat').click()" % c), ("the menu", "document.querySelector('.%s-tool-chat').click(); document.querySelector('.%s-tool-menu').click()" % (c, c))])]
       for name, c in (("podrace", "pr"), ("senate", "se"), ("lightsaber", "ls"))},
    "friend.html": [Flow("friend " + game, "friend.html?game=" + game, table_server({"/guest/visit": VISIT, "/asteroids/setup": {}, "/odds/setup": {}}), [("choose", None, {"main": ".fr-big"})]) for game in ("sabacc", "podrace", "lightsaber", "senate", "asteroids", "odds")]
        + [Flow("friend " + who, "friend.html?code=ABC234", table_server({"/guest/visit": VISIT if more["me"] else VISITOR, "/friend/ABC234": {**SEAT, **more}}), [(who, None, after(900))]) for who, more in (("host", {"mine": True, "host": "me", "me": "me"}), ("guest", {"me": "me"}), ("visitor", {"me": None}))],
    "minigames.html": [Flow("minigames", "minigames.html", table_server({"/guest/visit": VISIT, "/fullTable": {"tables": [ROW]}, "/raceTable": {"tables": [{**ROW, "portrait": "images/podrace/pod-sebulba.webp"}]}, "/friend": {"seats": [SEAT]}, "/sabacc/campaign": CAMPAIGN}), [("minigames", None, after(900))])],
    "sabacc-full.html": [Flow("full " + name, "sabacc-full.html?code=ABC234", full_table(phase, turn, people), [(name, None, {"wait": 1800})] + more) for name, phase, turn, people, more in (
        ("bet", "bet", 0, 8, [("invite", "document.querySelector('.sf-tool-invite').click()"), ("the chat", "document.querySelector('.sf-sheet .sf-btn:last-child').click(); document.querySelector('.sf-tool-chat').click()"), ("the rules", "document.querySelector('.sf-tool-rules').click()")]), ("draw", "draw", 0, 8, []), ("five of us", "draw", 3, 5, []))]
        + [Flow("full door", "sabacc-full.html?code=ABC234", table_server({"/guest/visit": VISIT, "/fullTable/*": {**ROW, "viewer": "me"}}), [("the door", None, after(900))])],
    "freetable.html": [Flow("free " + name, "freetable.html?code=ABC234", free_table(view), [(state, None, {"wait": 2500, "main": main})] + more) for name, view, state, main, more in (
        ("two", "two", "two at a table", "[data-do=endTurn]", [("invite", "document.querySelector('[data-tool=invite]').click()"), ("help", "freeTable.sheet(null); freeTable.panel('help')"), ("the table's menu", "freeTable.panel('menu')"), ("the log", "freeTable.panel('log')"), ("a deck", "freeTable.panel(null); freeTable.chooseDeck()", after(900))]),
        ("looking", "looking", "looks through a pile", "[data-look=shuffle]", []), ("eight", "eight", "eight at a table", "[data-do=endTurn]", []))]
        + [Flow("free door", "freetable.html", table_server({"/guest/visit": VISIT, "/freeTable": {"mine": [{"code": "ABC234", "people": ["me", LONG % 2]}], "tables": [{"code": "ABC235", "host": LONG % 3, "people": [LONG % 3]}]}}), [("open a table", None, {"wait": 900, "main": ".fr-big"})]),
           Flow("free guest", "freetable.html?code=ABC234", table_server({"/guest/visit": VISIT, "/freeTable/*": {"code": "ABC234", "host": LONG % 3, "people": [LONG % 3, LONG % 4], "room": True, "watch": True, "viewer": "me"}}), [("sit down", None, {"wait": 900, "main": ".fr-big"})])],
    "podrace-eight.html": [Flow("eight " + name, "podrace-eight.html?code=ABC234", race_eight(name), [(name, None, {"wait": 2500})] + more) for name, more in (
        ("grid", [("invite", "document.querySelector('.pe-tool-invite').click()")]), ("pits", [("whom", "(() => { const p = podracePage; p.decide(p.view.decision.options.filter(o => o.targets && o.targets.length > 1)[0]); })()"), ("the chat", "podracePage.aim(null); document.querySelector('.pr-tool-chat').click()"), ("how to race", "podracePage.panel('', false); document.querySelector('.pr-show-help').click()")]),
        ("watching", []), ("podium", []))]
        + [Flow("eight door", "podrace-eight.html?code=ABC234", table_server({"/guest/visit": VISIT, "/raceTable/*": {**ROW, "viewer": "me", "name": "Podrace", "racing": True, "portrait": "images/podrace/pod-sebulba.webp"}}), [("the door", None, after(900))])],
    "asteroids.html": views("asteroids", "asteroids.html", "as", ("activate", "aim", "bet")), "odds.html": views("odds", "odds.html", "od", ("activate", "before", "lose", "bet")),
    "senate-battle.html": views("senatebattle", "senate-battle.html", "sb", ("battle", "bet")),
    "howtotest.html": [Flow("how to test", "howtotest.html", LOOKS, [("the cards", None)])],
    "lookchecks.html": [Flow("look checks", "lookchecks.html", LOOKS, [("the checks", None)])],
    "try.html": [Flow("try", "try.html?card=1_168", LOOKS, [("a card", None)]), Flow("try nothing", "try.html", LOOKS, [("no card", None)])],
    "card.html": [Flow("card", "card.html?card=1_168", lambda: Server(DETAILS), [("a card", None)]), Flow("no card", "card.html", Server, [("no card", None)])],
    "event.html": [Flow("event", "event.html?event=cup", event.Server, [("an event", None)]), Flow("player", "event.html?event=cup&player=Leia", event.Server, [("a player", None)]), Flow("game", "event.html?event=cup&game=m1", event.Server, [("a game", None)]), Flow("no event", "event.html", Server, [("no event", None)])],
    "formats.html": [Flow("formats", "formats.html", Server, [("formats", None), ("a format", lambda page: page.locator(".fd-index a").nth(1).evaluate("(e) => e.click()"))])],
    "includes/league.html": [Flow("league", "includes/league.html?event=1", Server, [("a league", None)])],
    "includes/league-game.html": [Flow("league game", "includes/league-game.html?pairing=3", Server, [("a game", None)])],
    "includes/league-director.html": [Flow("director", "includes/league-director.html?event=2", Director, [("the director's page", None), ("a seat", "$('.league-roster button:contains(\"Link account\")').first().click()", after(700))])],
    "includes/event-achievements.html": [Flow("achievements", "includes/event-achievements.html?event=x", Server, [("achievements", None)])],
}


def java_pages():
    """Whole pages that the server writes itself: {name: html}. A method `static String <name>Page(` made of string literals and names."""
    pages = {}
    for folder, _, files in os.walk(JAVA):
        for file in files:
            text = open(os.path.join(folder, file), encoding="utf-8").read() if file.endswith(".java") else ""
            for m in re.finditer(r'static String (\w+Page)\([^)]*\) \{.*?return ("<!DOCTYPE html>.*?);\n    \}', text, re.S):
                known = {"front": "/gemp-swccg/", "start": "/gemp-swccg-server/oidc/start"}
                parts = re.finditer(r'"((?:[^"\\]|\\.)*)"|\b([a-z]\w*)\b(?!\()', m[2])
                pages[file[:-5] + "." + m[1]] = "".join(json.loads('"' + p[1] + '"') if p[1] is not None else known.get(p[2], "") for p in parts)
    return pages


JAVA_PAGES = java_pages()


def pages():
    """{page: flows}, for every page there is."""
    found, parts = {}, []
    covered = {name for flows in STATES.values() for flow in flows for name in flow.covers}
    for folder, _, files in os.walk(WEB):
        for file in files:
            name = os.path.relpath(os.path.join(folder, file), WEB).replace(os.sep, "/")
            if not file.endswith(".html") or name.startswith("epic-duel/") or name == "searchPilot.html":    # an old experiment, and a page of the wiki's search
                continue
            whole = re.search(r"<html|<!doctype", open(os.path.join(folder, file), encoding="utf-8").read(600), re.I)
            if name.startswith("includes/") and not whole:
                parts.append(name)
            else:
                found[name] = list(STATES.get(name, [])) or [Flow("plain", name, Server, [("plain", None)])]
                found[name].append(Flow("signed out", STATES[name][0].url if STATES.get(name) else name, lambda: Server(signed_in=False), [("signed out", None)]))
    for name in parts:
        if name[len("includes/"):-5] not in covered:
            found[name] = [Flow("part of the hall", "part:" + name, Server, [("plain", None)])]
    for name in JAVA_PAGES:
        found[name] = [Flow("plain", "java:" + name, Server, [("plain", None)])]
    return dict(sorted(found.items()))


# ---------------------------------------------------------------- a page on a device

PICTURE = "<svg xmlns='http://www.w3.org/2000/svg' width='350' height='490'><rect width='350' height='490' rx='16' fill='#2b4a68'/></svg>"
PACK = PICTURE.replace("width='350' height='490'>", "width='50' height='97'>", 1)    # as swccg.com has them
SCRIPT = """(() => { let n = 7; Math.random = () => { n = (n * 16807) % 2147483647; return n / 2147483647; }; })()"""


def shape(device, sideways, cover):
    """(width, height, insets, tall) of the page. A page that says viewport-fit=cover has the notch's side of the screen too."""
    if not sideways:
        insets = device.get("insets", {}) if cover else {}
        height = device["screen"][1] if device.get("app") and cover else device["height"]
        return device["width"], height, insets, device.get("tall", 0)
    width, height = device.get("sideways") or (device["height"], device["width"])
    insets = device.get("insets_sideways", {}) if cover else {}
    return width + insets.get("left", 0) + insets.get("right", 0), height, insets, 0


def dress(text, insets, tall, html):
    """What a real phone does and a browser on a computer does not: 100vh is the page without the bars, and the notch has a size."""
    text = re.sub(r"env\(\s*safe-area-inset-(\w+)\s*(?:,[^()]*)?\)", r"var(--notch-\1, 0px)", text)
    if not html or "<style" in text:
        text = re.sub(r"(?<![\w.-])(\d*\.?\d+)vh\b", r"calc(var(--tall, 1vh) * \1)", text)
    if html:
        values = "".join("--notch-%s: %dpx;" % (k, v) for k, v in insets.items()) + ("--tall: %.3fpx;" % (tall / 100) if tall else "")
        text = re.sub(r"(?i)<head[^>]*>", lambda m: m[0] + '<meta charset="utf-8">' + "<style>:root { %s }</style>" % values, text, count=1)
    return text


def open_page(browser, engine, device, sideways, flow, width=None):
    """The page of the flow on the device, or in a window of a computer that is so wide."""
    server, url = flow.server(), flow.url
    if url.startswith("java:"):
        html = JAVA_PAGES[url[5:]]
    elif url.startswith("part:"):
        shell = open(os.path.join(WEB, "hall.html"), encoding="utf-8").read()
        links = "".join(re.findall(r"<link[^>]*stylesheet[^>]*>", shell)) + "".join(re.findall(r"<script[^>]*src=\"js/(?:jquery|gemp-016/(?:common|commonUi|playPaths|inheritance|communication))[^>]*></script>", shell))
        html = '<!DOCTYPE html><html lang="en"><head><meta name="viewport" content="width=device-width, initial-scale=1"><title>Part</title>' + links + "</head><body>" + open(os.path.join(WEB, url[5:]), encoding="utf-8").read() + "</body></html>"
    else:
        html = open(os.path.join(WEB, re.split("[?#]", url)[0]), encoding="utf-8").read()
    cover = "viewport-fit=cover" in html
    wide, high, insets, tall = shape(device, sideways, cover)
    screen = device["screen"][::-1] if sideways else device["screen"]
    more = {"viewport": {"width": width or wide, "height": high}, "screen": {"width": screen[0], "height": screen[1]}, "device_scale_factor": min(2, device["scale"]), "has_touch": device["touch"], "reduced_motion": "reduce"}
    if device["mobile"] and engine != "firefox":
        more["is_mobile"] = True
    page = browser.new_page(**more)
    page.held, page.errors, page.shape = [], [], (width or wide, high, insets, tall)
    page.on("pageerror", lambda e: page.errors.append(str(e)[:200]))
    page.on("console", lambda m: page.errors.append(m.text[:200]) if m.type == "error" and not re.search("Failed to load|Permissions|preload|AudioContext|WebSocket|unload|access control|status of|cookie|NS_BINDING|XML Parsing|syntax error|no element found|WebGL context", m.text) else None)
    page.on("dialog", lambda d: d.dismiss())

    def answer(route):
        request = route.request
        u = urllib.parse.urlparse(request.url)
        path = urllib.parse.unquote(u.path)
        if "/gemp-swccg-server" in path:
            path = path.split("/gemp-swccg-server", 1)[1]
            query = dict(urllib.parse.parse_qsl(u.query))
            form = dict(urllib.parse.parse_qsl(request.post_data or "", keep_blank_values=True)) if request.method == "POST" else {}
            reply = server.failing.get(path) or server.answer(request.method, path, query, form)
            if reply is None:
                return page.held.append(route)    # stays open, as the server's long answers do
            if isinstance(reply, int):
                return route.fulfill(status=reply, body="")
            return route.fulfill(body=reply[1], content_type=reply[0])
        if path == "/page.html":
            return route.fulfill(body=dress(html, insets, tall, True), content_type="text/html; charset=utf-8")
        local = os.path.join(WEB, path[len("/gemp-swccg/"):]) if path.startswith("/gemp-swccg/") else ""
        if os.path.isfile(local):
            kind = mimetypes.guess_type(local)[0] or "text/plain"
            if kind in ("text/html", "text/css"):
                return route.fulfill(body=dress(open(local, encoding="utf-8").read(), insets, tall, kind == "text/html"), content_type=kind + "; charset=utf-8")
            return route.fulfill(path=local, content_type=kind + ("; charset=utf-8" if "javascript" in kind else ""))
        if re.search(r"\.(gif|jpe?g|png|webp|svg)$", path, re.I):
            return route.fulfill(body=PACK if "/packs/" in path else PICTURE, content_type="image/svg+xml")
        route.fulfill(status=404 if not path.endswith(".js") else 200, body="", content_type="text/javascript" if path.endswith(".js") else "text/plain")

    page.add_init_script(SCRIPT)
    page.route("**/*", answer)
    if url.startswith(("java:", "part:")):
        page.goto("http://page.test/page.html")
    else:
        page.goto("http://page.test/gemp-swccg/" + url)
    if url.startswith("hall.html") and getattr(server, "signed_in", True):
        page.wait_for_function("() => window.hall && hall.supportedFormatsInitialized", timeout=30000)
    page.wait_for_timeout(700)
    return page


def close(page):
    for route in page.held:
        try:
            route.abort()
        except Exception:    # the page has gone on without it
            pass
    try:
        page.unroute_all(behavior="ignoreErrors")
        page.close()
    except Exception:
        pass
