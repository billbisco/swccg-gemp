#!/usr/bin/env python3
"""Browser checks of undo and redo in the deck builder. Needs Python Playwright; no server.

    tools/deck-undo-check.py [folder for pictures]

In every layout, on a desktop and on a phone, the same changes are made by clicking, undone, redone and saved. The deck
that reaches the server must be the same everywhere.
"""
import importlib.util, json, os, sys
from check_browser import launch, on_phones, sync_playwright

spec = importlib.util.spec_from_file_location("hall_check", os.path.join(os.path.dirname(os.path.abspath(__file__)), "hall-browser-check.py"))
hall = importlib.util.module_from_spec(spec)
spec.loader.exec_module(hall)
check = hall.check
DECK = "() => $('#cards-in-deck .card').get().map((c) => $(c).data('card').blueprintId).join() + '|' + $('#cards-outside-deck .card').get().map((c) => $(c).data('card').blueprintId).join()"
FOUND = "() => $('#normal-collection .card').get().map((c) => $(c).data('card').blueprintId + ':' + $(c).data('card').tokens.count).join()"
NAMES = {"1_%d" % n: "Card %d" % n for n in range(3, 9)}


def card(tag, number, more=""):
    return f'<{tag} blueprintId="{number}" title="{NAMES.get(number, number)}" side="LIGHT" horizontal="false"{more}/>'


class Server(hall.Server):
    def __init__(self):
        super().__init__()
        self.kept = {"My dark deck": (["1_3", "1_3", "1_4", "1_5"], ["200_1"]), "Another": (["1_8"], [])}
        self.mine = [{"name": name, "side": "dark"} for name in self.kept]
        self.sent = []

    def answer(self, method, path, query, form):
        if path == "/deck" and method == "GET":
            deck, outside = self.kept[query["deckName"]]
            return "text/xml", '<deck revision="1">' + "".join(card("card", c) for c in deck) + "".join(card("cardOutsideDeck", c) for c in outside) + "</deck>"
        if path == "/deck" and method == "POST":
            self.sent.append(form)
            return "text/xml", '<ok revision="2"/>'
        if path.startswith("/collection/"):
            some = ["200_2", "200_3"] if "DEFENSIVE_SHIELD" in query.get("filter", "") else list(NAMES)
            return "text/xml", f'<collection count="{len(some)}">' + "".join(card("card", c, ' count="4"') for c in some) + "</collection>"
        if path == "/cardFacts":
            return "application/json", json.dumps({c: {"title": NAMES.get(c, c), "category": "CHARACTER", "destiny": 3, "side": "LIGHT", "darkIcons": 0, "lightIcons": 0} for c in query["ids"].split(",")})
        return super().answer(method, path, query, form)


class Builder:
    def __init__(self, browser, layout, phone=False, more=""):
        self.server, self.layout, self.name = Server(), layout, layout + (" on a phone" if phone else "")
        self.page = hall.open_page(browser, self.server, "deckBuild.html?layout=" + layout + more, 390 if phone else 1280, 844 if phone else 900)
        self.told = []
        self.page.on("dialog", lambda d: (self.told.append(d.message), d.accept("My copy") if d.type == "prompt" else d.accept()))
        self.tabs = phone and layout != "classic"

    def tab(self, name):
        if self.tabs:
            self.page.click(f"#deckTabs [data-tab={name}]")

    def button(self, title):
        return self.page.locator(f"#manageDecks > button[title^='{title}']")

    def press(self, title):
        self.tab("deck")
        self.button(title).click()
        self.page.wait_for_timeout(150)

    def open(self, name):
        self.press("Deck list")
        self.page.locator(".deckItem", has_text=name).locator("button[title='Open deck']").click()
        self.page.wait_for_timeout(400)
        self.page.evaluate("$('.ui-dialog-content').dialog('close')")
        self.page.wait_for_timeout(200)

    def click(self, selector):
        """The click that a card on the page gets; pictures may lie over each other."""
        self.page.evaluate(
            "(s) => { const e = document.querySelector(s), t = e.querySelector('.actionArea') || e, r = t.getBoundingClientRect(); for (const type of ['mousedown', 'mouseup', 'click']) t.dispatchEvent(new MouseEvent(type, {bubbles: true, cancelable: true, button: 0, clientX: r.x + 5, clientY: r.y + 5, view: window})); }", selector)
        self.page.wait_for_timeout(150)

    def mark(self, number, inside):
        """Gives the card a name to click it by."""
        self.page.evaluate("([n, s]) => { $('.wanted').removeClass('wanted'); $(s).filter(function () { return $(this).data('card').blueprintId === n; }).first().addClass('wanted'); }", [number, inside])

    def add(self, number):
        self.tab("cards")
        self.mark(number, "#normal-collection .card")
        self.click("#normal-collection .wanted")

    def remove(self, number):
        self.tab("deck")
        if self.layout == "list":
            self.page.locator(f".deckRow[data-id='{number}'][data-in=deck] [data-do=less]").click()
            self.page.wait_for_timeout(150)
        else:
            self.mark(number, "#cards-in-deck .cardInDeck")
            self.click("#cards-in-deck .wanted")

    def outside(self):
        self.tab("deck")
        if self.layout == "list":
            self.page.click("[data-zone=outside]")
        else:
            self.page.evaluate("$('#cards-outside-deck').click()")

    def deck(self):
        return self.page.evaluate(DECK)

    def unsaved(self):
        title = self.page.locator("#editingDeck").text_content()
        return "modified" in title, self.page.evaluate("() => { const e = new Event('beforeunload', {cancelable: true}); window.dispatchEvent(e); return e.defaultPrevented; }")

    def can(self):
        return [self.button(t).is_enabled() for t in ("Undo", "Redo")]


def one(browser, layout, phone, saved):
    b = Builder(browser, layout, phone)
    page, name = b.page, b.name
    check(f"{name}: nothing to undo at first", b.can() == [False, False] and b.unsaved() == (False, False), [b.can(), b.unsaved()])
    b.open("My dark deck")
    check(f"{name}: opening a deck is no step", b.deck() == "1_3,1_3,1_4,1_5|200_1" and b.can() == [False, False], [b.deck(), b.can()])
    found = page.evaluate(FOUND)
    states, counts = [b.deck()], [found]
    for change in (lambda: b.add("1_6"), lambda: b.add("1_3"), lambda: b.remove("1_4"), lambda: b.outside() or b.add("1_7"), lambda: b.press("Add Dark Shields"), lambda: b.remove("1_3")):
        change()
        states.append(b.deck())
        counts.append(page.evaluate(FOUND))
    check(f"{name}: the changes", states[-1] == "1_3,1_5,1_6,1_3|200_2,200_3" and len(set(states)) == 7 and b.unsaved() == (True, True), states)
    hall.picture(page, name.replace(" ", "-") + "-changed")
    seen, tokens, marks = [b.deck()], [page.evaluate(FOUND)], []
    while b.can()[0] and len(seen) < 20:
        b.press("Undo")
        seen.append(b.deck())
        tokens.append(page.evaluate(FOUND))
        marks.append(b.unsaved())
    check(f"{name}: each undo is one change back", seen == states[::-1], seen)
    check(f"{name}: the search results count the copies left", tokens == counts[::-1], [tokens, counts])
    check(f"{name}: unsaved until the opened deck is back", marks == [(True, True)] * 5 + [(False, False)] and b.can() == [False, True], [marks, b.can()])
    hall.picture(page, name.replace(" ", "-") + "-undone")
    if not phone:
        page.keyboard.press("Control+y")
        page.keyboard.press("Control+Shift+Z")
        check(f"{name}: Ctrl+Y and Ctrl+Shift+Z redo", b.deck() == states[2], b.deck())
        page.keyboard.press("Control+z")
        check(f"{name}: Ctrl+Z undoes", b.deck() == states[1], b.deck())
        page.fill("#nameInput", "vader")
        page.keyboard.press("Control+z")
        check(f"{name}: in a field Ctrl+Z is the field's", b.deck() == states[1] and page.input_value("#nameInput") != "vader", [b.deck(), page.input_value("#nameInput")])
        page.evaluate("document.activeElement.blur()")
    while b.can()[1]:
        b.press("Redo")
    check(f"{name}: all redone", b.deck() == states[-1] and b.can() == [True, False], b.deck())
    if layout == "list":
        rows = page.locator(".deckRow .deckName").all_text_contents()
        check(f"{name}: the names are still there", sorted(rows) == ["200_2", "200_3", "Card 3", "Card 5", "Card 6"], rows)
    b.press("Save deck")
    page.wait_for_timeout(200)
    saved[name] = b.server.sent[-1]["deckContents"]
    check(f"{name}: saved; undo is still there", b.unsaved() == (False, False) and b.can() == [True, False], [b.unsaved(), b.can()])
    b.press("Undo")
    check(f"{name}: undone past the save is unsaved", b.unsaved() == (True, True))
    b.press("Redo")
    check(f"{name}: back at the saved deck is not", b.unsaved() == (False, False))
    b.press("Undo")
    b.add("1_8")
    check(f"{name}: a new change ends the redo", b.can() == [True, False], b.can())
    before = len(b.told)
    b.open("Another")
    check(f"{name}: another deck starts anew, after the usual question", len(b.told) == before + 1 and b.deck() == "1_8|" and b.can() == [False, False] and b.unsaved() == (False, False), [b.told, b.deck(), b.can()])
    b.remove("1_8")
    b.press("New deck")
    check(f"{name}: so does a new deck", b.deck() == "|" and b.can() == [False, False] and b.unsaved() == (False, False), [b.deck(), b.can()])
    check(f"{name}: no script error", not page.errors, page.errors)
    page.close()


def layouts_and_answers(browser):
    b = Builder(browser, "classic")
    page = b.page
    b.open("My dark deck")
    b.add("1_6")
    page.select_option("#deckLayout", "list")
    page.wait_for_timeout(300)
    b.layout = "list"
    b.outside()
    b.press("Undo")
    check("changing the layout keeps the history", b.deck() == "1_3,1_3,1_4,1_5|200_1" and b.can() == [False, True], b.deck())
    check("undo leaves the choice where new cards go", page.get_attribute("[data-zone=outside]", "aria-pressed") == "true")
    page.focus("#manageDecks button[title^=Redo]")
    page.keyboard.press("Enter")
    check("with the keyboard: Redo is done and the focus goes on to Undo", b.can() == [True, False] and page.evaluate("document.activeElement.title").startswith("Undo"), page.evaluate("document.activeElement.outerHTML")[:200])
    # A change while the save is on its way stays unsaved; an answer about a deck that was left says nothing of this one
    page.evaluate("() => { window.late = []; GempSwccgCommunication.prototype.saveDeck = (n, c, done) => late.push(done); }")
    b.press("Save deck")
    b.remove("1_4")
    page.evaluate("late.pop()()")
    check("changed while it was being saved: still unsaved", b.unsaved() == (True, True))
    b.press("Undo")
    check("undone to what was saved: saved", b.unsaved() == (False, False))
    b.press("Save deck")
    b.open("Another")
    b.add("1_3")
    page.evaluate("late.pop()()")
    check("the late answer of another deck changes nothing here", b.unsaved() == (True, True) and "Another" in page.locator("#editingDeck").text_content(), page.locator("#editingDeck").text_content())
    page.locator("#cards-in-deck .card, .deckRow .deckName").locator("visible=true").first.click()
    page.wait_for_timeout(300)
    was = b.deck()
    page.keyboard.press("Control+z")
    check("Ctrl+Z waits while a window is open", b.deck() == was)
    check("no script error", not page.errors, page.errors)
    page.close()

    b = Builder(browser, "classic", more="&joinFix=1&deckName=My+dark+deck&format=open")
    page = b.page
    check("the join editor has its own two buttons only", page.locator("#manageDecks button[title^=Undo]").count() == 0 and page.locator("#joinFixBar button", has_text="Undo").count() == 1)
    b.add("1_6")
    after = b.deck()
    page.locator("#joinFixBar button", has_text="Undo").click()
    undone = b.deck()
    page.locator("#joinFixBar button", has_text="Redo").click()
    check("they work as before", undone == "1_3,1_3,1_4,1_5|200_1" and b.deck() == after == "1_3,1_3,1_4,1_5,1_6|200_1" and not page.errors, [undone, after, b.deck(), page.errors])
    page.locator("#joinFixBar button", has_text="Save changes").click()
    page.wait_for_timeout(200)
    check("and it saves", b.server.sent[-1]["deckContents"] == after and "Saved" in page.locator("#joinFixStatus").text_content(), b.server.sent)
    page.close()


def main():
    saved = {}
    with sync_playwright() as p:
        browser = launch(p)
        rows = on_phones(("classic", False), ("pictures", False), ("list", False), ("list", True), ("pictures", True), ("classic", True))
        for layout, phone in rows:
            one(browser, layout, phone, saved)
        check("the same deck is saved in every layout", len(saved) == len(rows) and set(saved.values()) == {"1_3,1_5,1_6,1_3|200_2,200_3"}, saved)
        layouts_and_answers(browser)
        browser.close()
    sys.exit(1 if check.failed else 0)


if __name__ == "__main__":
    main()
