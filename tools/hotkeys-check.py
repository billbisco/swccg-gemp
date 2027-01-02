#!/usr/bin/env python3
"""Browser checks of the keyboard shortcuts. Needs Python Playwright with Chromium (and Firefox, if installed); no server.

    tools/hotkeys-check.py [folder for pictures]

Opens this checkout's hall.html, deckBuild.html and game.html with a stand-in server, presses real keys, and checks:
the settings (change, clear, switch off, reload, restore, one player's keys are not another's), conflicts, typing and
dialogs, and in a game on both tables that the keys of the answers (Space, P or Enter to pass, Enter for OK, Y and N, the arrows for a number)
act on the open question only, and once, and that the buttons show them.
"""
import mimetypes, os, re, sys, urllib.parse
from playwright.sync_api import sync_playwright

WEB = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../src/gemp-swccg-async/src/main/web")
OUT = sys.argv[1] if len(sys.argv) > 1 else None
PICTURE = "<svg xmlns='http://www.w3.org/2000/svg' width='350' height='490'><rect width='350' height='490' fill='#357'/></svg>"
FAILED = []


def report(what, good, more=""):
    print(("ok    " if good else "WRONG ") + what + ("" if good else "   " + str(more)), flush=True)
    if not good:
        FAILED.append(what)


def table(number, status, players, action="add"):
    return f'<table action="{action}" id="{number}" status="{status}" gameId="g{number}" statusDescription="{status.title()}" watchable="true" players="{players}" playerIds="" format="Open" tournament="Casual" playing="false" formatCode="open" collectionCode="default" options=""/>'


many = lambda name, values: "".join(f'<parameter name="{name}" value="{v}"/>' for v in values)
CARDS = ["11", "12", "13"]


def actions(number):
    n = len(CARDS)
    return f'<ge type="D" id="{number}" participantId="me" decisionType="CARD_ACTION_CHOICE" text="Choose Deploy action or Pass">' + many("cardId", CARDS) + many("actionId", range(n)) + many("actionText", ["Deploy"] * n) \
        + many("blueprintId", ["inPlay"] * n) + many("testingText", ["null"] * n) + many("backSideTestingText", ["null"] * n) + many("horizontal", ["false"] * n) + many("noPass", ["false"]) + "</ge>"


def select(number, least=1, most=2):
    return f'<ge type="D" id="{number}" participantId="me" decisionType="CARD_SELECTION" text="Choose cards">' + many("min", [least]) + many("max", [most]) + many("cardId", CARDS) + "</ge>"


def yes_no(number, default=-1, results=("Yes", "No")):
    return f'<ge type="D" id="{number}" participantId="me" decisionType="MULTIPLE_CHOICE" text="Draw destiny?">' + many("results", results) + many("defaultIndex", [default]) + "</ge>"


def integer(number, most=4):
    return f'<ge type="D" id="{number}" participantId="me" decisionType="INTEGER" text="How much Force to activate?">' + many("min", [0]) + many("max", [most]) + many("defaultValue", [2]) + "</ge>"


def reveal(number, least=0):
    """Cards in a window of their own, as when a pile is searched."""
    n = len(CARDS)
    return f'<ge type="D" id="{number}" participantId="me" decisionType="ARBITRARY_CARDS" text="Choose a card to take into hand">' + many("min", [least]) + many("max", [2]) + many("cardId", [f"temp{i}" for i in range(n)]) \
        + many("blueprintId", [f"1_{i}" for i in CARDS]) + many("selectable", ["true"] * n) + many("testingText", ["null"] * n) + many("backSideTestingText", ["null"] * n) + many("horizontal", ["false"] * n) + "</ge>"


def pass_to(number):
    return select(number, 0, 2).replace("</ge>", many("passTo", ["Han"]) + "</ge>")


class Server:
    """questions: what is asked, one after the other: each answer brings the next."""

    def __init__(self, questions=(), player="Luke", seat="me"):
        self.questions, self.player, self.seat, self.answers, self.sent = list(questions), player, seat, [], []
        self.hall = "".join([table(1, "WAITING", "Leia"), table(2, "WAITING", "Han"), table(3, "PLAYING", "Lando,Chewie")])

    def next(self):
        return self.questions.pop(0) if self.questions else ""

    def answer(self, route):
        request = route.request
        path = urllib.parse.unquote(urllib.parse.urlparse(request.url).path)
        local = os.path.join(WEB, path[len("/gemp-swccg/"):]) if path.startswith("/gemp-swccg/") else ""
        form = urllib.parse.parse_qs(request.post_data or "")
        xml = lambda body: route.fulfill(body=body, content_type="text/xml")
        if "/gemp-swccg-server" not in path:
            if os.path.isfile(local):
                return route.fulfill(path=local, content_type=mimetypes.guess_type(local)[0] or "text/plain")
            if re.search(r"\.(gif|jpe?g|png|webp)$", path, re.I):
                return route.fulfill(body=PICTURE, content_type="image/svg+xml")
            return route.fulfill(body="", content_type="text/javascript" if path.endswith(".js") else "text/plain")
        path = path.split("/gemp-swccg-server")[1]
        if request.method == "POST":
            self.sent.append((path, form))
        if path == "/playerStats/playerInfo":
            return route.fulfill(body='{"name":"%s","type":"u"}' % self.player, content_type="application/json")
        if path.endswith("/gameSettings") or path.endswith("cardFacts"):
            return route.fulfill(body="{}", content_type="application/json")
        if path == "/hall":
            return xml(f'<hall currency="100" channelNumber="1" motd="" serverTime="12:00">{self.hall}</hall>')
        if path == "/hall/update":
            return None  # as the server does: no news, no answer
        if path.startswith("/chat/"):
            return xml(f'<chat roomName="x"><user name="{self.player}">{self.player}</user></chat>') if request.method == "GET" else None
        if path.startswith("/game/1"):
            what = path[len("/game/1"):]
            if not what and request.method == "GET":
                put = "".join(f'<ge type="PCIP" blueprintId="1_{i}" cardId="{i}" participantId="me" zoneOwnerId="me" zone="HAND" locationIndex="0" horizontal="false" phase="Deploy"/>' for i in CARDS) if self.seat == "me" else ""
                return xml(f'<gameState cn="1"><ge type="P" allParticipantIds="me,you" participantId="{self.seat}"/>{put}{self.next()}<clocks><clock participantId="me">900</clock><clock participantId="you">900</clock></clocks></gameState>')
            if "decisionId" in form:
                self.answers.append(form["decisionId"][0] + ":" + form.get("decisionValue", [""])[0])
                return xml(f'<update cn="1">{self.next()}</update>')
            return None if what == "" else xml("<x/>")
        if path.startswith("/collection/"):
            return xml('<collection count="4">' + "".join(f'<card blueprintId="1_{i}" count="4" side="LIGHT" title="Card {i}"/>' for i in range(3, 7)) + "</collection>")
        if path == "/collection":
            return xml("<collections/>")
        if path == "/deck/stats":
            return route.fulfill(body="Stats", content_type="text/html")
        if path == "/deck" and request.method == "GET":
            return xml('<deck revision="1"><card blueprintId="1_3"/><card blueprintId="1_4"/></deck>')
        return xml("<x/>")


class Page:
    def __init__(self, kind, address, server, size=(1280, 860), **more):
        # Chromium needs to be told to draw 3D where there is no graphics card
        chromium = kind.name == "chromium"
        self.browser = kind.launch(executable_path=os.environ.get("CHROME") if chromium else None, args=["--use-angle=swiftshader", "--enable-unsafe-swiftshader", "--ignore-gpu-blocklist"] if chromium and address.endswith("view=3d") else None)
        self.context = self.browser.new_context(viewport={"width": size[0], "height": size[1]}, **more)
        self.server, self.errors, self.address, self.dialogs = server, [], address, []
        self.context.route("**/*", lambda route: self.server.answer(route))
        self.page = self.context.new_page()
        self.page.set_default_timeout(8000)
        self.page.on("pageerror", lambda e: self.errors.append(str(e)[:300]))
        self.page.on("console", lambda m: self.errors.append(m.text[:300]) if m.type == "error" and "unload is not allowed" not in m.text else None)  # jQuery 1.6 on a new Chromium
        self.page.on("dialog", self.dialog)
        self.load()

    def dialog(self, d):
        self.dialogs.append(d.message)
        d.accept("My deck") if d.type == "prompt" else d.accept()

    def load(self):
        self.page.goto("http://page.test/gemp-swccg/" + self.address)
        self.page.wait_for_function("window.GempHotkeys && GempHotkeys.hotkeys && GempHotkeys.hotkeys.player !== null")
        self.page.wait_for_timeout(900)

    def __enter__(self):
        return self

    def __exit__(self, *_):
        self.browser.close()

    def key(self, *names):
        for name in names:
            self.page.keyboard.press(name)
            self.page.wait_for_timeout(60)

    def see(self, script):
        return self.page.evaluate(script)

    def visible(self, selector):
        return self.page.locator(selector + ":visible").count()

    def picture(self, name):
        if OUT:
            self.page.wait_for_timeout(250)
            self.page.screenshot(path=os.path.join(OUT, name + ".png"))

    def set(self, action, key):
        self.page.evaluate("GempHotkeys.open('edit')")
        self.page.click(f"[data-focus='key {action}']")
        self.page.keyboard.press(key)

    def close(self):
        self.page.evaluate("GempHotkeys.window.close()")

    def key_of(self, action):
        return self.see(f"GempHotkeys.hotkeys.keyOf(GempHotkeys.hotkeys.action('{action}'))")


FOCUS = "document.activeElement.id || document.activeElement.textContent.trim()"


def hall(kind, name):
    with Page(kind, "hall.html", Server()) as t:
        page = t.page
        t.key("?")
        report(f"{name} lobby: ? shows the keys of this screen", "Lobby" in page.inner_text("#hk-title") and page.locator(".hk-reference > div").count() == 7)
        t.picture(name + "-hall-reference-1280")
        t.key("Escape", "n")
        first = t.see(FOCUS)
        t.key("n", "n")
        third = t.see(FOCUS)
        t.key("Shift+N")
        report(f"{name} lobby: N goes from table to table, to their buttons", [first, third, t.see("document.activeElement.closest('tr').className.split(' ')[0]")] == ["Join table", "Watch game", "table2"], [first, third])
        t.picture(name + "-hall-table-1280")
        t.key("Enter")
        report(f"{name} lobby: Enter opens the usual join window; keys do nothing under it", t.visible("#join-table-popup .play-flow-panel") == 1)
        t.see("document.activeElement.blur()")
        t.key("t", "f")
        report(f"{name} lobby: no hotkey under a window", t.visible("#create-table-popup .play-flow-panel") == 0 and t.see("Number(document.activeElement.id === 'hall-filter-text')") == 0)
        t.load()
        t.key("f")
        page.keyboard.type("han dtn?")
        page.wait_for_timeout(80)
        report(f"{name} lobby: typing in the filter is only typing", t.see("document.activeElement.id + document.activeElement.value") == "hall-filter-texthan dtn?" and t.visible(".hk-overlay") == 0 and t.visible("#create-table-popup .play-flow-panel") == 0)
        page.keyboard.press("ControlOrMeta+a")
        page.keyboard.type("han")
        t.server.hall = ""
        rows = t.see("[...document.querySelectorAll('#tablesDiv tr')].filter((r) => r.offsetWidth && !r.querySelector('th')).map((r) => r.cells[3].textContent.trim())")
        report(f"{name} lobby: the filter shows the tables with these words", rows == ["Han"], rows)
        t.picture(name + "-hall-filter-1280")
        page.click(".hall-filter-clear")
        t.see("document.activeElement.blur()")
        t.key("c")
        page.keyboard.type("dfnt?")
        report(f"{name} lobby: C writes in the chat, and there keys are letters", t.see("document.activeElement.id + document.activeElement.value") == "chatTalkdfnt?", t.see(FOCUS))
        page.focus("#wiki-button")
        page.keyboard.press("Tab")
        report(f"{name} lobby: Tab goes on as usual", t.see("document.activeElement.id") == "merchant-button", t.see(FOCUS))
        t.see("document.activeElement.blur()")
        with t.context.expect_page() as opened:
            page.keyboard.press("d")
        report(f"{name} lobby: D opens the Deckbuilder", "deckBuild.html" in opened.value.url)
        opened.value.close()
        page.bring_to_front()
        t.key("t")
        report(f"{name} lobby: T opens Create Table, nothing is created", t.visible("#create-table-popup .play-flow-panel") == 1 and not [s for s in t.server.sent if s[0] == "/hall"], t.server.sent)
        report(f"{name} lobby: no script error", not t.errors, t.errors)


def settings(kind, name):
    with Page(kind, "hall.html", Server()) as t:
        page = t.page
        page.click("#infoButtons .hk-open")
        t.picture(name + "-settings-1280")
        page.click("[data-focus='key hall.play']")
        t.picture(name + "-settings-press-1280")
        t.key("Control+s")
        refused = page.inner_text(".hk-says")
        t.key("d")  # it still waits for a key
        says = page.inner_text(".hk-says")
        report(f"{name} settings: a browser key is refused, a used key is explained and not taken", "browser" in refused and "Open the Deckbuilder (Lobby)" in says and t.key_of("hall.play") == "T" and t.key_of("hall.deckbuilder") == "D", [refused, says])
        t.picture(name + "-settings-conflict-1280")
        page.click("[data-focus='replace hall.play']")
        report(f"{name} settings: replacing takes the key from the other", [t.key_of("hall.play"), t.key_of("hall.deckbuilder")] == ["D", ""])
        page.click("[data-focus='clear hall.filter']")
        page.click("[data-focus='key deck.save']")
        t.key("d")  # used in the lobby, free in the Deckbuilder
        report(f"{name} settings: a key serves again on another screen", t.key_of("deck.save") == "D" and t.visible(".hk-says") == 0)
        page.click("[data-focus='key game.pass']")
        t.key("q")
        page.click("[data-focus='key game.pass']")
        t.key("Space")
        page.wait_for_timeout(100)
        report(f"{name} settings: Space can be chosen and does not press the button", t.key_of("game.pass") == "Space" and t.visible(".hk-asking") == 0)
        page.click("[data-focus='clear game.confirm']")
        off = t.key_of("game.confirm")
        page.click("[data-focus='key game.confirm']")
        t.key("Enter")
        on = t.key_of("game.confirm")
        page.click("[data-focus='key game.next']")
        t.key("Enter")
        report(f"{name} settings: Enter can be taken from OK and given back, and goes to nothing else", [off, on, t.key_of("game.next")] == ["", "Enter", "N"] and "usual meaning" in page.inner_text(".hk-says"), [off, on])
        t.key("Escape")
        page.click("[data-focus='key game.pass']")
        t.key("q")
        t.load()
        kept = [t.key_of(k) for k in ("hall.play", "hall.deckbuilder", "hall.filter", "deck.save", "game.pass", "hall.chat")]
        t.key("f")
        nothing = t.see("Number(document.activeElement.id === 'hall-filter-text')") == 0
        t.key("d")
        report(f"{name} settings: kept after a reload, and used", kept == ["D", "", "", "D", "Q", "C"] and nothing and t.visible("#create-table-popup .play-flow-panel") == 1, kept)
        t.server.player = "Leia"
        t.load()
        report(f"{name} settings: another player in the same browser has their own", [t.key_of("hall.play"), t.key_of("hall.filter"), t.key_of("game.pass")] == ["T", "F", "Space"])
        t.server.player = "Luke"
        t.load()
        t.see("GempHotkeys.open('edit')")
        page.uncheck("#hk-on")
        t.load()
        t.key("d", "?", "c")
        report(f"{name} settings: all switched off, also after a reload", t.visible("#create-table-popup .play-flow-panel") + t.visible(".hk-overlay") == 0 and t.see("document.activeElement.id") != "chatTalk")
        page.click("#infoButtons .hk-open")
        page.click("[data-focus='restore']")
        t.close()
        t.key("t")
        report(f"{name} settings: restored to the defaults", [t.key_of(k) for k in ("hall.play", "hall.deckbuilder", "hall.filter", "deck.save", "game.pass")] == ["T", "D", "F", "", "Space"] and t.visible("#create-table-popup .play-flow-panel") == 1)
        page.reload()
        t.load()
        page.keyboard.press("?")
        page.keyboard.press("Tab")
        for _ in range(4):
            page.keyboard.press("Tab")
        report(f"{name} settings: the focus stays in the window", t.see("!!document.activeElement.closest('.hk-panel')"))
        t.key("Escape")
        page.click("#tab-account a")
        page.wait_for_selector("#account-hotkeys button")
        page.click("#account-hotkeys button")
        report(f"{name} settings: also from My Account", t.visible(".hk-list") == 1)
        page.hover("[data-focus='close']")
        t.close()
        page.click("#tab-game-hall a")
        page.hover("#deckbuilder-button")
        report(f"{name} hints: a button tells its key", "(Key: D)" in page.get_attribute("#deckbuilder-button", "title") and page.get_attribute("#deckbuilder-button", "aria-keyshortcuts") == "D")
        report(f"{name} settings: no script error", not t.errors, t.errors)


def deck(kind, name):
    count = "[document.querySelectorAll('.cardInDeck, .cardOutsideDeck').length, $('.cardInDeck').map((i, e) => 1 + $(e).data('card').attachedCards.length).get().join()]"
    with Page(kind, "deckBuild.html", Server()) as t:
        page = t.page
        t.key("a", "r")
        start = t.see(count)
        for action, key in (("deck.add", "a"), ("deck.remove", "r"), ("deck.save", "w")):
            t.set(action, key)
            t.close()
        t.key("n")
        t.picture(name + "-deck-1280")
        t.key("a", "n", "a", "a")
        added = t.see("$('#deckDiv .card').length")
        t.key("r")
        removed = t.see("$('#deckDiv .card').length")
        report(f"{name} deck: N goes to cards, add and remove work once they have keys", start[0] == 0 and added == 3 and removed == 2, [start, added, removed])
        t.key("i")
        info = t.visible(".ui-dialog")
        t.key("a", "f")
        same = t.see("$('#deckDiv .card').length")
        t.key("i")
        report(f"{name} deck: I shows the details and closes them; other keys wait", info == 1 and same == 2 and t.visible(".ui-dialog") == 0, [info, same, t.visible(".ui-dialog")])
        t.key("s", "r")
        report(f"{name} deck: S goes to the deck, a card there can be removed", t.see("$('#deckDiv .card').length") == 1)
        t.key("f")
        page.keyboard.type("arwni")
        report(f"{name} deck: F searches, and there keys are letters", t.see("document.activeElement.id + document.activeElement.value") == "nameInputarwni" and t.see("$('#deckDiv .card').length") == 1, t.see(FOCUS))
        t.see("document.activeElement.blur()")
        t.key("w")
        page.wait_for_timeout(300)
        saved = [s for s in t.server.sent if s[0] == "/deck"]
        t.key("w")
        page.wait_for_timeout(300)
        report(f"{name} deck: saving asks for the name as usual, and the key works again after that", len(saved) == 1 and saved[0][1]["deckName"] == ["My deck"] and "Enter the name of the deck" in t.dialogs and len([s for s in t.server.sent if s[0] == "/deck"]) == 2, [t.dialogs, saved])
        report(f"{name} deck: no script error", not t.errors, t.errors)
    with Page(kind, "deckBuild.html?joinFix=1&deckName=Mine&format=open", Server()) as t:
        for action, key in (("deck.undo", "u"), ("deck.redo", "y"), ("deck.add", "a")):
            t.set(action, key)
            t.close()
        t.key("n", "a")
        seen = [t.see("$('#deckDiv .card').length")]
        t.key("u")
        seen.append(t.see("$('#deckDiv .card').length"))
        t.key("u", "y")
        seen.append(t.see("$('#deckDiv .card').length"))
        report(f"{name} deck: undo and redo in the lobby's deck editor", seen == [3, 2, 3] and not t.errors, [seen, t.errors])


def game(kind, name, view):
    label = f"{name} game, {view} table"
    address = "game.html?gameId=1&participantId=me&view=" + view

    def ready(t):
        t.page.wait_for_timeout(700)

    with Page(kind, address, Server([yes_no(5, -1, ("OK",)), actions(6)])) as t: # "Select OK to start game"
        ready(t)
        t.key("Enter")
        report(f"{label}: Enter is the only answer a question has", t.server.answers == ["5:0"], t.server.answers)
    with Page(kind, address, Server([actions(5), actions(6), actions(7), select(8, 1, 3), actions(9), yes_no(10), actions(11), select(12, 0, 2), actions(13)])) as t:
        page, server = t.page, t.server
        ready(t)
        t.key("?")
        said = page.inner_text(".hk-reference")
        report(f"{label}: ? lists the keys of the answers", re.search(r"Pass\s+Space\s+or\s+P", said) and re.search(r"OK or Done\s+Enter", said) and page.locator(".hk-unset").count() == 1, said)
        t.picture(f"{name}-game-{view}-reference-1280")
        t.set("game.pass", "Space")
        t.set("game.confirm", "x")
        t.set("game.clear", "z")
        t.key("Space")
        report(f"{label}: nothing is passed under the window", server.answers == [])
        t.close()
        t.see("document.activeElement.blur()")
        t.picture(f"{name}-game-{view}-pass-1280")
        page.keyboard.down("Space")
        for _ in range(12):  # held: the next question comes meanwhile
            page.keyboard.down("Space")
            page.wait_for_timeout(80)
        report(f"{label}: a held key passes once, the next question stays open", server.answers == ["5:"] and t.see("ui.pendingDecisionId") == "6", server.answers)
        page.keyboard.up("Space")
        ready(t)
        t.see("['1', '2'].forEach(() => document.body.dispatchEvent(new KeyboardEvent('keydown', {key: ' ', code: 'Space', bubbles: true, cancelable: true})))")
        page.wait_for_timeout(120)
        t.see("document.body.dispatchEvent(new KeyboardEvent('keyup', {key: ' ', code: 'Space', bubbles: true}))")
        page.keyboard.press("Space")  # at once again, meant for the question before
        page.wait_for_timeout(150)
        report(f"{label}: a doubled or too quick press does not answer the next question", server.answers == ["5:", "6:"] and t.see("ui.pendingDecisionId") == "7", server.answers)
        ready(t)
        t.see("$('.chatTalk').first().focus()") if view == "original" else (t.see("document.querySelector('[data-tool=log][aria-pressed=false]') && document.querySelector('[data-tool=log]').click()"), page.wait_for_timeout(200), t.see("$('.chatTalk').first().focus()"))
        page.keyboard.type("x z l n")
        report(f"{label}: writing in the chat is only writing", t.see("$('.chatTalk').first().val()") == "x z l n" and len(server.answers) == 2, [t.see("$('.chatTalk').first().val()"), server.answers])
        t.see("$('.chatTalk').first().val('').blur()")
        t.key("Space")
        ready(t)
        t.key("Space", "x")
        report(f"{label}: Pass and Done do nothing where they are not offered", len(server.answers) == 3, server.answers)
        t.key("n")
        t.picture(f"{name}-game-{view}-choice-1280")
        t.key("Enter", "n", "x")
        chosen = t.see("$('.selectedCard').length")
        t.key("z")
        cleared = t.see("$('.selectedCard').length")
        t.see("document.activeElement.blur()")
        t.key("n", "x")
        ready(t)
        t.key("x")
        page.wait_for_timeout(200)
        report(f"{label}: going to cards, choosing, clearing and confirming", chosen == 2 and cleared == 0 and len(server.answers) == 4 and re.match(r"8:1[123]$", server.answers[3]) is not None, [chosen, cleared, server.answers])
        ready(t)
        t.see("document.activeElement.blur()")
        t.key("n", "x")
        page.wait_for_timeout(150)
        menu, before = t.see("document.activeElement.closest('.contextMenu') !== null"), len(server.answers)
        t.key("x")
        page.wait_for_timeout(200)
        if t.see("ui.pendingDecisionId") == "9":
            t.key("x")  # without "Auto-accept" the chosen action waits for Done
        page.wait_for_timeout(200)
        report(f"{label}: a card's menu of actions with keys", menu and before == 4 and len(server.answers) == 5 and re.match(r"9:[012]$", server.answers[4]) is not None, [menu, server.answers])
        ready(t)
        t.see("document.activeElement.blur()")
        t.key("x", "Space")
        silent = len(server.answers) == 5
        t.key("Shift+N", "x")
        page.wait_for_timeout(200)
        report(f"{label}: Yes or No: an own key only after going to one", silent and server.answers[5:] == ["10:1"], server.answers)
        ready(t)
        t.key("i") if view == "original" else None
        t.see("document.activeElement.blur()")
        page.mouse.move(0, 0)
        t.key("n", "i")
        page.wait_for_timeout(200)
        info = t.visible(".ui-dialog")
        t.key("Space", "x")
        same = len(server.answers) == 6
        t.key("i")
        report(f"{label}: I shows a card's details; under them nothing is answered", info == 1 and same and t.visible(".ui-dialog") == 0, [info, same, server.answers])
        back = t.see("document.activeElement.matches('[data-card], .card')")  # closing gives the keyboard back to the card
        report(f"{label}: the keyboard is on the card again after its details", back)
        t.see("document.activeElement.blur()")
        t.see("ui.pendingDecisionId = null")  # the question has ended, its buttons are still there
        t.key("Space")
        report(f"{label}: a question that has ended is not answered", len(server.answers) == 6, server.answers)
        t.see("ui.pendingDecisionId = '11'; ui.spectatorMode = true")
        t.key("Space")
        t.see("ui.spectatorMode = false")
        report(f"{label}: nor by a watcher", len(server.answers) == 6, server.answers)
        t.key("Space")
        ready(t)
        t.see("document.activeElement.blur()")
        t.key("x")
        page.wait_for_timeout(200)
        report(f"{label}: Done with nothing chosen, where that is allowed", server.answers[6:] == ["11:", "12:"], server.answers)
        before = t.see("[!!$('#settingsBox:visible').length, $('body').hasClass('nt-show-log'), $('.nt-menu').length]")
        t.key("s")
        page.wait_for_timeout(200)
        panel = t.see("[!!$('#settingsBox:visible').length, $('.nt-menu').length]")
        t.picture(f"{name}-game-{view}-settings-1280")
        t.key("s", "l")
        page.wait_for_timeout(200)
        after = t.see("[$('.nt-menu').length, !!$('#chatBox:visible').length, $('body').hasClass('nt-show-log')]")
        good = panel[0] and after[1] if view == "original" else panel[1] == 1 and after[0] == 0 and after[2] != before[1]
        report(f"{label}: S and L open the settings and the log", good, [before, panel, after])
        report(f"{label}: no script error", not t.errors, t.errors)

    for questions, seat, what in (([], "me", "while the other player is asked"), ([], "someone", "for a watcher")):
        server = Server(questions, seat=seat)
        with Page(kind, address, server) as t:
            t.set("game.pass", "Space")
            t.set("game.confirm", "x")
            t.close()
            t.see("document.activeElement.blur()")
            t.key("Space", "x", "n", "x", "Enter")
            report(f"{label}: nothing is sent {what}", server.answers == [] and not t.errors, [server.answers, t.errors])


def answers(kind, name, view):
    """The keys as they are for everybody: nothing was changed in the settings."""
    label = f"{name} first keys, {view} table"
    address = "game.html?gameId=1&participantId=me&view=" + view
    asked = [actions(5), actions(6), select(7, 1, 3), select(8, 0, 2), pass_to(9), yes_no(10), yes_no(11), yes_no(12, 0), yes_no(13, 1, ("Leave", "Stay", "Wait")), integer(14), actions(15), reveal(16), actions(17).replace("</ge>", many("revertEligible", ["true"]) + "</ge>")]
    with Page(kind, address, Server(asked)) as t:
        page, server = t.page, t.server
        ready = lambda: page.wait_for_timeout(700)
        hint = lambda selector: t.see(f"(() => {{ const e = [...document.querySelectorAll(\"{selector}\")].find((b) => b.offsetWidth); return e ? getComputedStyle(e, '::after').content.replace(/\"/g, '') : 'no button'; }})()")
        last = lambda: server.answers[-1] if server.answers else None
        ready()
        report(f"{label}: Pass shows Space", hint("#Pass") == "Space", hint("#Pass"))
        t.picture(f"{name}-answers-{view}-pass")
        t.key("y")
        report(f"{label}: Y does not pass", server.answers == [], server.answers)
        # The mouse was on a card: Space still passes
        card = page.locator("#newTable [data-card].nt-can:visible" if view == "new" else ".card.actionableCard:visible, .card.actionableCardSilent:visible").first
        if view == "new":
            t.see("document.activeElement.blur()")
            box = card.bounding_box()
            page.mouse.click(box["x"] + box["width"] / 2, box["y"] + 8)
            page.wait_for_timeout(200)
            t.key("Escape")
            report(f"{label}: a click on a card does not leave the keyboard there", t.see("document.activeElement === document.body"), t.see("document.activeElement.outerHTML.slice(0, 90)"))
        if not server.answers:
            if hint("#Pass") == "no button":  # the click chose a card: back
                page.click("#ClearSelection")
            t.key("Space")
            page.wait_for_timeout(100)
        report(f"{label}: Space passes once", server.answers == ["5:"], server.answers)
        ready()
        wide = t.see("$('#Pass')[0].offsetWidth")
        t.key("n")
        page.wait_for_timeout(100)
        report(f"{label}: with a card in focus Pass shows P, on a button of the same size", hint("#Pass") == "P" and t.see("$('#Pass')[0].offsetWidth") == wide, [hint("#Pass"), wide, t.see("$('#Pass')[0].offsetWidth")])
        t.picture(f"{name}-answers-{view}-pass-card")
        t.key("p")
        page.wait_for_timeout(100)
        report(f"{label}: P passes then", server.answers == ["5:", "6:"], server.answers)
        ready()
        t.see("document.activeElement.blur()")
        t.key("Space", "Enter")
        none = len(server.answers) == 2
        t.key("n")
        page.keyboard.press("Enter")
        page.keyboard.press("Enter")  # doubled: neither taken back nor sent
        page.wait_for_timeout(500)
        picked = t.see("document.querySelectorAll('.selectedCard').length")
        shows = hint("#Done")
        t.picture(f"{name}-answers-{view}-done")
        still = len(server.answers) == 2
        page.keyboard.down("Enter")
        for _ in range(12):  # held until after the next question came
            page.keyboard.down("Enter")
            page.wait_for_timeout(80)
        page.keyboard.up("Enter")
        report(f"{label}: Enter chooses a card, then presses Done, once", none and picked == 1 and still and shows == "Enter" and len(server.answers) == 3 and re.match(r"7:1[123]$", last()) is not None, [none, picked, still, shows, server.answers])
        page.wait_for_timeout(300)  # the new table gives the focus back to the card first
        t.see("document.activeElement.blur()")
        t.key("Space")
        before = len(server.answers)
        t.key("Enter")
        page.wait_for_timeout(100)
        report(f"{label}: Done with nothing chosen is Enter, not Space", before == 3 and last() == "8:", server.answers)
        ready()
        t.picture(f"{name}-answers-{view}-pass-to")
        shows = hint("#Done")
        t.key("Enter")
        before = len(server.answers)
        t.key("Space")
        page.wait_for_timeout(100)
        report(f"{label}: Pass to the next one is Space, not Enter", before == 4 and shows == "Space" and last() == "9:", [before, shows, server.answers])
        ready()
        shows = [hint(".ui-dialog [data-hk=yes]"), hint(".ui-dialog [data-hk=no]")]
        t.picture(f"{name}-answers-{view}-yes-no")
        t.key("Enter", "Space")
        before = len(server.answers)
        t.key("y")
        t.key("n")  # at once: it was for the question before
        page.wait_for_timeout(100)
        report(f"{label}: Yes or No with Y, not with Enter or Space", before == 5 and shows == ["Y", "N"] and server.answers[5:] == ["10:0"], [before, shows, server.answers])
        ready()
        page.keyboard.press("n")
        page.wait_for_timeout(100)
        report(f"{label}: and No with N", server.answers[6:] == ["11:1"], server.answers)
        ready()
        at = t.see("document.activeElement.nodeName")
        t.picture(f"{name}-answers-{view}-yes-no-list")
        t.key("Enter")
        before = len(server.answers)
        t.key("n")
        page.wait_for_timeout(100)
        report(f"{label}: Yes or No as a list: N, not Enter", before == 7 and last() == "12:1", [at, before, server.answers])
        ready()
        t.picture(f"{name}-answers-{view}-list")
        shows = hint(".ui-dialog [data-hk=confirm]")
        t.key("y")
        before = len(server.answers)
        t.key("ArrowDown", "Enter")
        page.wait_for_timeout(100)
        report(f"{label}: a list of answers: Enter is OK", before == 8 and shows == "Enter" and last() == "13:2", [before, shows, server.answers])
        ready()
        t.key("ArrowUp", "ArrowDown", "ArrowDown", "ArrowDown")
        t.picture(f"{name}-answers-{view}-number")
        page.keyboard.down("ArrowUp")
        for _ in range(8):
            page.keyboard.down("ArrowUp")
        page.keyboard.up("ArrowUp")
        t.key("ArrowDown", "Enter")
        page.wait_for_timeout(100)
        report(f"{label}: a number with the arrows, a held one goes on to the end; Enter is OK", last() == "14:3", server.answers)
        ready()
        # A focused button is the browser's: once, and not in the first moment of a question
        t.see("$('#Pass').focus()")
        page.keyboard.press("Space")
        page.wait_for_timeout(100)
        t.see("$('#Pass').focus()")
        page.keyboard.press("Enter")
        page.keyboard.press("Space")
        page.wait_for_timeout(150)
        report(f"{label}: Space on the focused Pass button passes once, and the next question waits", server.answers[10:] == ["15:"], server.answers)
        ready()
        t.picture(f"{name}-answers-{view}-window")
        t.key("Space")
        before = len(server.answers)
        t.key("n")
        page.keyboard.press("Enter")
        page.wait_for_timeout(500)
        picked = t.see("$('.ui-dialog:visible .selectedCard').length")
        t.picture(f"{name}-answers-{view}-window-chosen")
        t.key("Enter")
        page.wait_for_timeout(100)
        report(f"{label}: cards in a window: Enter chooses one, then Done; Space does nothing", before == 11 and picked == 1 and server.answers[11:] == ["16:temp0"], [before, picked, server.answers])
        ready()
        t.picture(f"{name}-answers-{view}-revert")
        t.see("document.activeElement.blur()")
        t.see("ui.replayMode = true")
        t.key("Space", "p", "Enter")
        t.see("ui.replayMode = false")
        report(f"{label}: nothing in a replay", len(server.answers) == 12, server.answers)
        t.see("GempHotkeys.hotkeys.setOn(false)")
        t.see("document.activeElement.blur()")
        t.key("Space", "p", "Enter")
        report(f"{label}: switched off, nothing answers and no button shows a key", len(server.answers) == 12 and hint("#Pass") in ("none", "normal"), [server.answers, hint("#Pass")])
        t.picture(f"{name}-answers-{view}-off")
        note = page.locator(".hk-off-note")
        said = note.count()
        note.get_by_role("button", name="Switch them on").click() if said else None
        report(f"{label}: one note says that they are off, and switches them on", said == 1 and note.count() == 0 and len(server.answers) == 12 and hint("#Pass") == "Space", [said, note.count(), server.answers, hint("#Pass")])
        report(f"{label}: no script error", not t.errors, t.errors)
    for seat in ("someone",):
        server = Server([], seat=seat)
        with Page(kind, address, server) as t:
            t.key("Space", "p", "Enter", "y", "n", "ArrowUp")
            report(f"{label}: nothing is sent for a watcher", server.answers == [] and not [s for s in server.sent if "decisionId" in s[1]] and not t.errors, [server.answers, t.errors])


def passing(kind, name, view):
    """A question to pass, on each table: with nothing in focus Space, P and Enter all pass, each press once."""
    label = f"{name} passing, {view} table"
    with Page(kind, "game.html?gameId=1&participantId=me&view=" + view, Server([actions(5), actions(6), actions(7), actions(8)])) as t:
        if view == "3d":
            t.page.wait_for_function("window.gameViews && (gameViews.broken || gameViews.current === '3d' && gameViews.solid && gameViews.solid.scene)", timeout=30000)
            report(f"{label}: it is the 3D table", t.see("gameViews.current") == "3d", t.see("gameViews.current"))
        for key, sent in (("Enter", "5:"), ("p", "6:"), ("Space", "7:")):
            t.page.wait_for_timeout(900)
            t.key(key)
            t.page.wait_for_timeout(200)
            report(f"{label}: {key} passes once", t.server.answers[-1:] == [sent] and len(t.server.answers) == int(sent[0]) - 4, t.server.answers)
        t.page.wait_for_timeout(900)
        t.key("n")
        on_card = t.see("!!document.activeElement.closest('.card, [data-card]')")
        t.key("Enter")
        t.page.wait_for_timeout(200)
        report(f"{label}: Enter on a card is for the card, not Pass", on_card and "8:" not in t.server.answers, [on_card, t.server.answers])
        report(f"{label}: no script error", not t.errors, t.errors)


def layouts(kind, name):
    """The same characters on other keyboards: by what they write, not by where they are."""
    with Page(kind, "hall.html", Server()) as t:
        cdp = t.context.new_cdp_session(t.page)

        def key(char, code, number, modifiers=0):
            cdp.send("Input.dispatchKeyEvent", {"type": "keyDown", "key": char, "code": code, "text": char, "windowsVirtualKeyCode": number, "modifiers": modifiers})
            cdp.send("Input.dispatchKeyEvent", {"type": "keyUp", "key": char, "code": code, "windowsVirtualKeyCode": number, "modifiers": modifiers})
            t.page.wait_for_timeout(80)

        key("?", "Minus", 219, 8)
        german = t.visible(".hk-overlay") == 1
        t.key("Escape")
        key("а", "KeyF", 70)
        russian = t.see("Number(document.activeElement.id === 'hall-filter-text')") == 1
        report(f"{name}: ? on a German and F on a Russian keyboard", german and russian, [german, russian])


def phone(kind, name):
    fits = "document.querySelector('.hk-panel').scrollWidth <= innerWidth && [...document.querySelectorAll('.hk-panel *')].every((e) => e.getBoundingClientRect().right <= innerWidth + 1)"
    for address, entry in (("hall.html#account/overview", "#account-hotkeys button"), ("game.html?gameId=1&participantId=me&view=new", "#newTable [data-tool=hotkeys]")):
        what = address.split(".")[0]
        with Page(kind, address, Server([actions(5)]), (390, 844), has_touch=True) as t:
            if what == "game":
                t.page.click("#newTable [data-tool=menu]")
            t.page.wait_for_selector(entry)
            t.picture(f"{name}-{what}-entry-390")
            t.page.click(entry)
            t.picture(f"{name}-{what}-settings-390")
            good = t.see(fits)
            t.page.click("[data-focus='done']")
            t.see("GempHotkeys.open('reference')")
            t.picture(f"{name}-{what}-reference-390")
            report(f"{name} phone, {what}: the settings fit", good and t.see(fits) and not t.errors, t.errors)


def main():
    if OUT:
        os.makedirs(OUT, exist_ok=True)
    with sync_playwright() as p:
        for name in ("chromium", "firefox"):
            kind = getattr(p, name)
            if not os.path.exists(kind.executable_path) and not (name == "chromium" and os.environ.get("CHROME")):
                print("not installed: " + name)
                continue
            hall(kind, name)
            settings(kind, name)
            deck(kind, name)
            for view in ("original", "new"):
                game(kind, name, view)
                answers(kind, name, view)
                passing(kind, name, view)
            if name == "chromium":
                passing(kind, name, "3d")
                layouts(kind, name)
            phone(kind, name)
    print("%d wrong" % len(FAILED) if FAILED else "all right")
    sys.exit(1 if FAILED else 0)


if __name__ == "__main__":
    main()
