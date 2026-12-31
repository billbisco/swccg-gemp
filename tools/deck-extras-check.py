#!/usr/bin/env python3
"""Browser checks of what the deck builder keeps beside a deck: Maybe pile, notes, earlier versions and compare.
Needs Python Playwright; no server.

    tools/deck-extras-check.py [folder for pictures]

In every layout, on a desktop and on a phone, against a stand-in server that keeps versions as the real one does.
"""
import importlib.util, json, os, sys, tempfile
from collections import Counter
from playwright.sync_api import sync_playwright

spec = importlib.util.spec_from_file_location("undo_check", os.path.join(os.path.dirname(os.path.abspath(__file__)), "deck-undo-check.py"))
undo = importlib.util.module_from_spec(spec)
spec.loader.exec_module(undo)
hall, check, card = undo.hall, undo.check, undo.card
NOW = 1798000000000
MAYBE = "() => $('.cardInMaybe').get().map((c) => $(c).data('card').blueprintId).join()"
NOTES = "vs Hunt Down: <b>save</b> Luke & Obi-Wan"


class Server(undo.Server):
    available = True

    def __init__(self):
        super().__init__()
        self.beside = {"My dark deck": (["1_7"], "Old notes")}
        self.versions = {"My dark deck": [{"id": 1, "saved": None, "replaced": NOW - 9e7, "contents": "1_3,1_8|"}]}
        self.library = [hall.xml("darkDeck", {}, "Hunt <Down> sample".replace("<", "&lt;").replace(">", "&gt;"))]

    def xml(self, deck, outside, maybe=(), notes=""):
        return '<deck revision="1">' + "".join(card("card", c) for c in deck) + "".join(card("cardOutsideDeck", c) for c in outside) \
            + "".join(card("maybeCard", c) for c in maybe) + (f"<notes>{hall.escape(notes)}</notes>" if notes else "") + "</deck>"

    def answer(self, method, path, query, form):
        self.asked.append((method, path, query, form))
        if path == "/deck" and method == "GET":
            if query["deckName"] not in self.kept:
                return "text/xml", "<deck/>"
            deck, outside = self.kept[query["deckName"]]
            maybe, notes = self.beside.get(query["deckName"], ([], ""))
            if query.get("pretty"):
                return "text/plain", self.xml(deck, outside, maybe, "")
            return "text/xml", self.xml(deck, outside, *( (maybe, notes) if query.get("extras") else () ))
        if path == "/deck/library":
            return "text/xml", self.xml(["1_3", "1_5", "1_5"], ["200_1"])
        if path == "/deck" and method == "POST":
            self.sent.append(form)
            name, new = form["deckName"], [[c for c in part.split(",") if c] for part in form["deckContents"].split("|")]
            if name in self.kept and [Counter(p) for p in self.kept[name]] != [Counter(p) for p in new]:
                self.versions.setdefault(name, []).insert(0, {"id": 100 + len(self.sent), "saved": NOW, "replaced": NOW + 6e4, "contents": "|".join(",".join(p) for p in self.kept[name])})
            self.kept[name] = tuple(new)
            if ("maybe" in form or "notes" in form) and not self.available:
                return "text/xml", '<ok revision="2" extras="false"/>'
            maybe, notes = self.beside.get(name, ([], ""))
            self.beside[name] = ([c for c in form["maybe"].split(",") if c] if "maybe" in form else maybe, form.get("notes", notes))
            return "text/xml", '<ok revision="2"/>'
        if path == "/deck/versions":
            return "application/json", json.dumps({"available": self.available, "versions": self.versions.get(query["deckName"], []) if self.available else []})
        if path == "/deck/version":
            found = next(v for v in self.versions[query["deckName"]] if str(v["id"]) == query["id"])
            return "text/xml", self.xml(*[[c for c in p.split(",") if c] for p in found["contents"].split("|")])
        return super().answer(method, path, query, form)


class Builder(undo.Builder):
    def __init__(self, *more, **named):
        undo.Server, kept = Server, undo.Server
        try:
            super().__init__(*more, **named)
        finally:
            undo.Server = kept

    def maybe(self):
        return self.page.evaluate(MAYBE)

    def beside(self, tab="notes"):
        self.press("Notes")
        self.page.click(f"#deckExtrasTabs [data-tab={tab}]")
        self.page.wait_for_timeout(250)

    def close(self):
        self.page.evaluate("$('#deckExtras').dialog('close')")
        self.page.wait_for_timeout(100)

    def body(self):
        return self.page.locator("#deckExtrasBody").inner_text()

    def picture(self, name):
        hall.picture(self.page, self.name.replace(" ", "-") + "-" + name)

    def counted(self, number):
        return self.page.evaluate("(n) => { const c = $('#normal-collection .card').filter(function () { return $(this).data('card').blueprintId === n; }); return parseInt(c.data('card').tokens.count); }", number)

    def lists(self):
        """What a comparison shows: {heading: number of cards by its rows}, and the numbers in the headings."""
        boxes = self.page.evaluate("() => $('.deckCompare > div').get().map((b) => [$(b).children('h3').text(), $(b).find('.deckRow').get().map((r) => [$(r).attr('data-compare'), $(r).attr('data-in'), parseInt($(r).find('b').text())])])")
        for heading, rows in boxes:
            assert int(heading.rsplit(": ", 1)[1]) == sum(r[2] for r in rows), boxes
        return [rows for _, rows in boxes]


def fits(b, what):
    wide = b.page.evaluate("() => [document.documentElement.scrollWidth, window.innerWidth, ...$('#deckExtras:visible').get().flatMap((e) => [e.scrollWidth, e.clientWidth])]")
    check(f"{b.name}: {what} fits the page", all(wide[i] <= wide[i + 1] + 1 for i in range(0, len(wide), 2)), wide)


def one(browser, layout, phone):
    b = Builder(browser, layout, phone)
    page, name = b.page, b.name
    check(f"{name}: no Maybe pile until there is one", not page.locator("#maybe-pile").is_visible() and b.maybe() == "")
    b.open("My dark deck")
    check(f"{name}: a deck comes with its Maybe pile", b.maybe() == "1_7" and b.deck() == "1_3,1_3,1_4,1_5|200_1" and b.unsaved() == (False, False), [b.maybe(), b.deck()])
    check(f"{name}: a card in the pile is no copy in the deck", b.counted("1_7") == 4 and b.counted("1_3") == 2, b.counted("1_7"))
    fits(b, "a deck with a Maybe pile")
    b.picture("maybe")

    # into the pile from the search, out of it into the deck, each one step for Undo
    b.tab("deck")
    if layout == "list":
        page.click("[data-zone=maybe]")
    else:
        b.press("Maybe pile")
    b.add("1_6")
    check(f"{name}: new cards go to the pile", b.maybe() == "1_7,1_6" and b.deck() == "1_3,1_3,1_4,1_5|200_1" and b.counted("1_6") == 4 and b.unsaved() == (True, True), [b.maybe(), b.deck(), b.counted("1_6")])
    b.tab("deck")
    b.picture("maybe-chosen")
    if layout == "list":
        page.click("[data-zone=deck]")
        page.locator(".deckRow[data-id='1_7'][data-in=maybe] [data-do=use]").click()
    else:
        b.press("Maybe pile")
        b.mark("1_7", ".cardInMaybe")
        b.click("#maybe-pile .wanted")
    page.wait_for_timeout(150)
    check(f"{name}: a card goes from the pile into the deck", b.maybe() == "1_6" and b.deck() == "1_3,1_3,1_4,1_5,1_7|200_1" and b.counted("1_7") == 3, [b.maybe(), b.deck(), b.counted("1_7")])
    b.add("1_8")
    check(f"{name}: and new cards go to the deck again", b.deck() == "1_3,1_3,1_4,1_5,1_7,1_8|200_1", b.deck())
    b.press("Undo")
    b.press("Undo")
    check(f"{name}: Undo puts it back in one step", b.maybe() == "1_7,1_6" and b.deck() == "1_3,1_3,1_4,1_5|200_1" and b.counted("1_7") == 4, [b.maybe(), b.deck()])
    b.press("Undo")
    check(f"{name}: undone to the opened deck, nothing is unsaved", b.maybe() == "1_7" and b.unsaved() == (False, False), [b.maybe(), b.unsaved()])
    b.press("Redo")
    b.press("Redo")

    # notes
    b.beside()
    check(f"{name}: the notes of the deck", page.input_value("#deckNotes") == "Old notes")
    page.fill("#deckNotes", NOTES)
    fits(b, "the notes")
    b.picture("notes")
    b.close()
    before = len(b.server.sent)
    b.press("Save deck")
    page.wait_for_timeout(200)
    sent = b.server.sent[-1]
    check(f"{name}: the deck is saved with its own cards, and the rest beside it", len(b.server.sent) == before + 1 and sent["deckContents"] == "1_3,1_3,1_4,1_5,1_7|200_1" and sent["maybe"] == "1_6" and sent["notes"] == NOTES and b.unsaved() == (False, False), sent)
    b.beside()
    page.fill("#deckNotes", NOTES + "!")
    b.close()
    check(f"{name}: changed notes alone are unsaved", b.unsaved() == (True, True))
    b.press("Save deck")
    check(f"{name}: only what changed is sent", b.server.sent[-1].get("notes") == NOTES + "!" and "maybe" not in b.server.sent[-1], b.server.sent[-1])

    # earlier versions
    b.beside("versions")
    rows = page.locator(".deckVersion").all_inner_texts()
    check(f"{name}: the version before the save, and the one from before", len(rows) == 2 and "Since then: 1 added" in rows[0] and "Saved" in rows[0] and "5 added, 1 taken out" in rows[1] and "Replaced" in rows[1], rows)
    fits(b, "the list of versions")
    b.picture("versions")
    page.locator(".deckVersion button").first.click()
    page.wait_for_timeout(250)
    mine, theirs, both = b.lists()
    check(f"{name}: what is different", mine == [["1_7", "deck", 1]] and theirs == [] and sum(r[2] for r in both) == 5, [mine, theirs, both])
    page.locator("button", has_text="Back to the list").click()
    page.wait_for_timeout(250)
    page.locator(".deckVersion button").nth(1).click()
    page.wait_for_timeout(250)
    fits(b, "a version")
    b.picture("version")
    page.locator("button", has_text="Put this version back").click()
    page.wait_for_timeout(250)
    check(f"{name}: a version is back, the Maybe pile and the notes stay", b.deck() == "1_3,1_8|" and b.maybe() == "1_6" and b.unsaved() == (True, True) and "back on the page" in page.locator("#wikiDeckNotice").inner_text(), [b.deck(), b.maybe()])
    b.picture("put-back")
    b.press("Undo")
    check(f"{name}: and nothing says any more that it is back", page.locator("#wikiDeckNotice").count() == 0)
    check(f"{name}: Undo takes that back", b.deck() == "1_3,1_3,1_4,1_5,1_7|200_1" and b.unsaved() == (False, False), b.deck())
    b.press("Redo")
    b.press("Save deck")
    page.wait_for_timeout(200)
    check(f"{name}: after the save the one before it is a version too", b.server.versions["My dark deck"][0]["contents"] == "1_3,1_3,1_4,1_5,1_7|200_1" and page.locator("#wikiDeckNotice").count() == 0, b.server.versions)

    # compare with another deck and take a card from there
    b.beside("compare")
    page.select_option("#compareWith", "sample|Hunt <Down> sample", force=True)
    page.wait_for_timeout(300)
    mine, theirs, both = b.lists()
    check(f"{name}: three lists that add up to both decks", [mine, theirs, both] == [[["1_8", "deck", 1]], [["1_5", "deck", 2], ["200_1", "outside", 1]], [["1_3", "deck", 1]]], [mine, theirs, both])
    fits(b, "the comparison")
    b.picture("compare")
    page.locator("[data-compare='1_5'] [data-do=more]").click()
    page.locator("[data-compare='200_1'] [data-do=more]").click()
    page.locator("[data-compare='1_8'] [data-do=less]").click()
    page.wait_for_timeout(100)
    mine, theirs, both = b.lists()
    check(f"{name}: cards taken over and taken out", b.deck() == "1_3,1_5|200_1" and mine == [] and theirs == [["1_5", "deck", 1]] and sum(r[2] for r in both) == 3 and b.counted("1_5") == 3, [b.deck(), mine, theirs, both])
    check(f"{name}: the keyboard stays there", page.evaluate("document.activeElement.getAttribute('data-do')") == "more")
    b.close()
    for _ in range(3):
        b.press("Undo")
    check(f"{name}: each is a step for Undo", b.deck() == "1_3,1_8|" and b.unsaved() == (False, False), b.deck())

    # another deck, a new deck and a copy
    b.open("Another")
    b.beside()
    check(f"{name}: another deck has its own", b.maybe() == "" and page.input_value("#deckNotes") == "" and not page.locator("#maybe-pile").is_visible())
    b.close()
    b.open("My dark deck")
    b.press("Copy deck to new")
    b.press("Save deck")
    page.wait_for_timeout(200)
    check(f"{name}: a copy takes them along", b.server.beside.get("My copy") == (["1_6"], NOTES + "!"), b.server.beside)
    b.beside("versions")
    check(f"{name}: and starts without versions", "No earlier version yet" in b.body(), b.body())
    b.close()
    b.press("New deck")
    b.beside("versions")
    check(f"{name}: a new deck has to be saved first", "Save this deck first" in b.body() and b.maybe() == "", b.body())
    b.close()
    check(f"{name}: Export is on the builder while a deck is open", b.button("Export deck").is_visible())
    b.add("1_4")
    b.tab("deck")
    if layout == "list":
        page.click("[data-zone=maybe]")
    else:
        b.press("Maybe pile")
    b.add("1_8")
    with page.expect_download() as pending:
        b.press("Export deck")
    exported = pending.value.path().read_text(encoding="utf-8")
    check(f"{name}: builder Export writes the open deck and its Maybe pile", "blueprintId=\"1_4\"" in exported and "<maybeCard" in exported and "blueprintId=\"1_8\"" in exported and "<notes" not in exported, exported)
    check(f"{name}: a Committee-style read still gets the deck cards", "blueprintId=\"1_4\"" in exported.split("<maybeCard")[0] and "1_8" not in exported.split("<maybeCard")[0], exported)
    check(f"{name}: no script error", not page.errors, page.errors)
    page.close()


def the_rest(browser):
    b = Builder(browser, "classic")
    page = b.page
    b.open("My dark deck")
    b.press("Deck list")
    row = page.locator(".deckItem", has_text="My dark deck")
    check("list Export is still on the deck list", row.locator("button[title='Export deck']").count() == 1)
    href = row.locator("a[download]").get_attribute("href")
    listed = page.evaluate("async (href) => (await fetch(href)).text()", href)
    check("list Export includes the saved Maybe pile and not the notes", "pretty=true" in href and "<maybeCard" in listed and "blueprintId=\"1_7\"" in listed and "<notes" not in listed and "Old notes" not in listed, listed)
    page.evaluate("$('.ui-dialog-content').dialog('close')")
    page.wait_for_timeout(200)
    folder = tempfile.mkdtemp()
    exported_path = os.path.join(folder, "Maybe export.txt")
    open(exported_path, "w", encoding="utf-8").write(listed)
    with page.expect_file_chooser() as chooser:
        b.press("Import Deck")
    chooser.value.set_files(exported_path)
    page.wait_for_timeout(1500)
    check("import of that file restores the Maybe pile", b.maybe() == "1_7" and "1_3" in b.deck(), [b.maybe(), b.deck()])
    classic = os.path.join(folder, "Classic deck.txt")
    open(classic, "w", encoding="utf-8").write('<deck><card blueprintId="1_3" horizontal="false"/><cardOutsideDeck blueprintId="200_1" horizontal="false"/></deck>')
    with page.expect_file_chooser() as chooser:
        b.press("Import Deck")
    chooser.value.set_files(classic)
    page.wait_for_timeout(1500)
    check("a classic file imports with an empty Maybe pile", b.maybe() == "" and b.deck() == "1_3|200_1", [b.maybe(), b.deck()])
    b.open("My dark deck")
    # the button in the card's details
    def details(number, inside):
        b.mark(number, inside)
        page.evaluate("() => document.querySelector('.wanted').querySelector('.actionArea').dispatchEvent(new MouseEvent('contextmenu', {bubbles: true, cancelable: true, button: 2, which: 3, view: window}))")
        page.wait_for_timeout(300)
    details("1_4", "#cards-in-deck .card")
    move = page.locator(".card-detail button", has_text="Move to the Maybe pile")
    if not move.count():
        page.evaluate("() => { const t = document.querySelector('.wanted .actionArea'), r = t.getBoundingClientRect(); for (const y of ['mousedown', 'mouseup', 'click']) t.dispatchEvent(new MouseEvent(y, {bubbles: true, cancelable: true, shiftKey: true, clientX: r.x + 5, clientY: r.y + 5, view: window})); }")
        page.wait_for_timeout(300)
    b.picture("details")
    move.click()
    page.wait_for_timeout(100)
    check("details: a card moves from the deck to the pile, once", b.deck() == "1_3,1_3,1_5|200_1" and b.maybe() == "1_7,1_4" and move.is_disabled(), [b.deck(), b.maybe()])
    page.keyboard.press("Escape")
    page.wait_for_timeout(200)
    b.press("Undo")
    check("details: one step for Undo", b.deck() == "1_3,1_3,1_4,1_5|200_1" and b.maybe() == "1_7", [b.deck(), b.maybe()])

    # a server without a place for them
    b.server.available = False
    b.beside("versions")
    check("without the tables: no versions, and the page says so", "can't be kept here yet" in b.body(), b.body())
    page.click("#deckExtrasTabs [data-tab=notes]")
    page.fill("#deckNotes", "new")
    b.close()
    b.press("Save deck")
    check("without the tables: the deck is saved, the player is told, and the notes stay unsaved", "not its Maybe pile and notes" in b.told[-1] and b.unsaved() == (True, True), b.told)
    b.server.available = True
    b.press("Save deck")
    check("later they are saved", b.server.beside["My dark deck"] == (["1_7"], "new") and b.unsaved() == (False, False), b.server.beside)

    # the page loads again to sign in
    page.click("#manageDecks button[title^='Maybe pile']")
    b.add("1_8")
    page.evaluate("window.swccgDeckBuilderBeforeSessionRestore()")
    page.reload()
    page.wait_for_timeout(700)
    b.beside()
    check("after signing in again all of it is back, unsaved", b.maybe() == "1_7,1_8" and page.input_value("#deckNotes") == "new" and b.unsaved()[0], [b.maybe(), b.unsaved()])
    b.close()
    # a picker over a window, and a late answer
    b.beside("compare")
    page.locator("#compareWith + .sp-button").click()
    page.wait_for_timeout(200)
    b.picture("compare-picker")
    page.locator(".sp-popup .sp-label", has_text="Another").click()
    page.wait_for_timeout(300)
    check("the searchable list works in the window", len(b.lists()) == 3 and "Only in Another: 1" in b.body(), b.body())
    b.close()
    check("no script error", not page.errors, page.errors)
    page.close()

    b = Builder(browser, "classic", more="&joinFix=1&deckName=My+dark+deck&format=open")
    b.add("1_6")
    b.page.locator("#joinFixBar button", has_text="Save changes").click()
    b.page.wait_for_timeout(200)
    check("the join editor has none of it and leaves it alone", b.page.locator("#manageDecks button[title^=Maybe], #maybe-pile").count() == 0 and not {"maybe", "notes"} & set(b.server.sent[-1]) and b.server.beside["My dark deck"] == (["1_7"], "Old notes") and not b.page.errors, [b.server.sent, b.page.errors])
    b.page.close()


def samples(browser, layout, phone):
    """An empty deck leads to the sample decks: beginners' first, a press on the name opens one, and nothing stays in front of it (swccg-guild/work#1885)."""
    b = Builder(browser, layout, phone)
    b.server.library = [hall.xml("darkDeck", {}, "Old champion"), hall.xml("lightDeck", {}, "Beginner Light")]
    page, name = b.page, b.name
    b.press("New deck")
    page.wait_for_timeout(300)
    if page.locator("#deckTabs").count():
        check(f"{name}: an empty deck begins with finding cards", page.locator("#nameInput").is_visible())
        page.click("#deckTabs [data-tab=deck]")
    start = page.locator(".deckStart button:visible")
    check(f"{name}: an empty deck offers a sample deck", start.count() == 1, start.count())
    start.first.click()
    page.wait_for_timeout(500)
    rows = lambda: page.locator(".deckOpen:visible, .deckKind:visible").all_inner_texts()
    check(f"{name}: those for a first game come first", rows() == ["For a first game", "[LIGHT] Beginner Light", "All other decks", "[DARK] Old champion"], rows())
    page.fill("#sampleDeckWords", "old")
    check(f"{name}: a search shows only what it finds", rows() == ["[DARK] Old champion"], rows())
    page.fill("#sampleDeckWords", "")
    page.locator(".deckOpen", has_text="Beginner Light").click()
    page.wait_for_timeout(500)
    check(f"{name}: a press on the name opens it, and the list is gone", b.deck() == "1_3,1_5,1_5|200_1" and page.locator(".ui-dialog:visible").count() == 0 and start.count() == 0, [b.deck(), page.locator(".ui-dialog:visible").count(), start.count()])
    page.evaluate("window.prompt = (text, name) => { window.offered = name; return null; }")
    b.press("Save deck")
    check(f"{name}: saving offers its name", page.evaluate("window.offered") == "Beginner Light", page.evaluate("window.offered"))
    check(f"{name}: no script error with sample decks", not page.errors, page.errors)
    page.close()


def main():
    with sync_playwright() as p:
        browser = p.chromium.launch()
        for layout, phone in (("classic", False), ("pictures", False), ("list", False), ("list", True), ("pictures", True), ("classic", True)):
            one(browser, layout, phone)
            samples(browser, layout, phone)
        the_rest(browser)
        browser.close()
    sys.exit(1 if check.failed else 0)


if __name__ == "__main__":
    main()
