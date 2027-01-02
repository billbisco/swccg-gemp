#!/usr/bin/env python3
"""Browser checks of the searches inside one's own decks in the deck builder. Needs Python Playwright; no server.

    tools/deck-search-check.py [folder for pictures]

"Find in this deck" and "With this card" in "My decks", in every layout, on a desktop and on a phone. The stand-in server finds cards by the words of
their titles, as the real one does. A search must leave the deck, its order and what is saved of it as they are.
"""
import importlib.util, json, os, sys
from check_browser import launch, on_phones, sync_playwright

spec = importlib.util.spec_from_file_location("extras_check", os.path.join(os.path.dirname(os.path.abspath(__file__)), "deck-extras-check.py"))
extras = importlib.util.module_from_spec(spec)
spec.loader.exec_module(extras)
hall, undo, check = extras.hall, extras.undo, extras.check
TITLES = dict(undo.NAMES, **{"200_1": "Card 3 shield", "200_3": "Card 3"})
SMALL = "(w) => $(w).find('button, input[type=text], select').filter(':visible').get().filter((e) => e.getBoundingClientRect().height < 39.5).map((e) => (e.id || e.className) + ' ' + e.textContent.slice(0, 30))"
HITS = "() => $('#deckDiv .card.deckHit').get().map((c) => $(c).data('card').blueprintId).join()"


class Server(extras.Server):
    def __init__(self):
        super().__init__()
        self.kept.update({"My dark deck": (["1_3", "1_3", "1_4", "1_5"], ["200_1"]), "Another": (["1_8", "200_3"], []), "Third": (["1_3"], [])})
        self.mine = [{"name": "My dark deck", "side": "dark", "tags": "control"}, {"name": "Another", "side": "dark"}, {"name": "Third", "side": "light"}]
        self.found, self.cards_found = [], None

    def words(self, form):
        words = [w.split(":", 1)[1].replace("_", " ").lower() for w in form["filter"].split(" ")]
        return lambda c: all(w in TITLES.get(c, c).lower() for w in words)

    def answer(self, method, path, query, form):
        if path == "/deck/findInThis":
            self.found.append((method, query, form))
            return "application/json", json.dumps({"cards": [c for c in form["deckContents"].replace("|", ",").split(",") if c and self.words(form)(c)]})
        if path == "/deck/findInMine":
            self.found.append((method, query, form))
            hit, version, decks, titles, ids = self.words(form), form["version"], [], {}, {}
            if version.startswith("card:"):
                version = "title:" + TITLES[version[5:]]
            for name, (deck, outside) in self.kept.items():
                here = [c for c in deck + outside if hit(c)]
                for t in {TITLES[c] for c in here}:
                    titles[t] = titles.get(t, 0) + 1
                for c in set(here):
                    ids[c] = ids.get(c, 0) + 1
                here = [c for c in here if version in ("", "title:" + TITLES[c], "id:" + c)]
                if here:
                    decks.append({"name": name, "inDeck": len([c for c in deck if c in here]), "outside": len([c for c in outside if c in here]), "cards": sorted({TITLES[c] for c in here})})
            versions = [v for t in sorted(titles) for v in [{"value": "title:" + t, "label": t, "decks": titles[t]}] + [{"value": "id:" + c, "label": t + ", set " + c.split("_")[0], "decks": n} for c, n in sorted(ids.items()) if TITLES[c] == t]]
            return "application/json", json.dumps({"decks": decks, "version": version or None, "versions": versions})
        if path.startswith("/collection/") and self.cards_found == 0:
            return "text/xml", '<collection count="0"/>'
        return super().answer(method, path, query, form)


def builder(browser, layout, phone, more=""):
    kept, extras.Server = extras.Server, Server
    try:
        return extras.Builder(browser, layout, phone, more)
    finally:
        extras.Server = kept


def fits(b, what):
    wide = b.page.evaluate("() => [document.documentElement.scrollWidth, window.innerWidth]")
    check(f"{b.name}: {what} fits the page", wide[0] <= wide[1] + 1, wide)


def slow(page, path, seconds=0.6):
    """The next answers of this address take a while."""
    page.evaluate("""([path, ms]) => { const send = $.ajax; $.ajax = function (o) { if (!o.url.includes(path)) return send.apply(this, arguments);
        setTimeout(() => send.call($, o), ms); }; window.fast = () => { $.ajax = send; }; }""", [path, seconds * 1000])


def this_deck(browser, layout, phone):
    b = builder(browser, layout, phone)
    page, name = b.page, b.name
    said = lambda: page.evaluate("() => { const s = $('#deckFindSaid').clone(); s.find('.onlySaid').remove(); return s.text(); }")
    touch = phone and layout != "classic"  # Classic is the page of a computer there
    b.open("My dark deck")
    b.tab("deck")
    if touch:
        check(f"{name}: the search waits behind its button", not page.locator("#deckFind").is_visible())
        page.click("#manageDecks button[title='Find in this deck']")
    check(f"{name}: a field with its name", page.get_by_label("Find in this deck", exact=True).locator("visible=true").count() >= 1 and (not touch or page.evaluate("document.activeElement.id") == "deckFindWords"))
    # everything about the deck: its cards in their order, what would be saved, whether it is unsaved, the places of the cards
    state = lambda: page.evaluate("""() => { const at = (e) => { const r = e.getBoundingClientRect(); return [r.x, r.y, r.width, r.height].map(Math.round).join(); };
        return [$('#deckDiv .card').get().map((c) => $(c).data('card').blueprintId + ' ' + c.style.display).join(), $('#editingDeck').text(), $('.deckRow').get().map((r) => r.getAttribute('data-id') + $(r).find('b').text() + r.style.display).join(),
        $('#manageDecks button').get().map((x) => x.disabled).join()]; }""")
    before, asked = state(), len(b.server.sent)
    contents = b.deck()
    slow(page, "/deck/findInThis")
    page.fill("#deckFindWords", "card 3")
    page.wait_for_timeout(450)
    check(f"{name}: still searching is said", said() == "Searching this deck…", said())
    page.wait_for_timeout(700)
    page.evaluate("window.fast()")
    check(f"{name}: how many copies, in the deck and outside", said() == "3 copies match: 2 in the deck, 1 outside the deck.", said())
    check(f"{name}: the names are said too", "2x Card 3, 1x " in page.locator("#deckFindSaid .onlySaid").text_content())
    check(f"{name}: these cards have a frame", page.evaluate(HITS) == "1_3,1_3,200_1", page.evaluate(HITS))
    if layout == "list":
        check(f"{name}: and their lines", page.evaluate("() => $('.deckRow.deckHit').get().map((r) => r.getAttribute('data-id')).join()") == "1_3,200_1" and page.locator(".deckHit .onlySaid").count() == 2)
        page.keyboard.press("Enter")
        check(f"{name}: Enter goes to the next one", page.evaluate("$('.deckHitNow').attr('data-id')") == "200_1")
    else:
        check(f"{name}: for a screen reader too", page.locator("#deckDiv .card[aria-describedby=deckFindHit]").count() == 3)
    check(f"{name}: the deck is as it was", state() == before and b.deck() == contents == "1_3,1_3,1_4,1_5|200_1" and b.unsaved() == (False, False) and len(b.server.sent) == asked, [before, state()])
    method, query, form = b.server.found[-1]
    check(f"{name}: the deck is in no address", method == "POST" and "1_3" not in str(query) and "card" not in str(query) and form["filter"] == "name:card name:3", [query, form])
    fits(b, "the search")
    if touch:
        check(f"{name}: large enough for a finger", page.evaluate(SMALL, "#deckFind") == [] and page.locator("#manageDecks button[title='Find in this deck']").bounding_box()["height"] >= 40, page.evaluate(SMALL, "#deckFind"))
    over = page.evaluate("() => { const f = $('#deckFind')[0].getBoundingClientRect(), d = $('#deckList:visible, #cards-in-deck:visible')[0].getBoundingClientRect(), t = $('#manageDecks')[0].getBoundingClientRect(); return [t.bottom, f.top, f.bottom, d.top]; }")
    check(f"{name}: it lies over nothing", over[0] <= over[1] + 8 and over[2] <= over[3] + 1, over)
    b.picture("find-in-deck")
    # a card more: the numbers follow, and undo
    b.add("1_3")
    b.tab("deck")
    page.wait_for_timeout(300)
    check(f"{name}: a card more is counted", said() == "4 copies match: 3 in the deck, 1 outside the deck.", said())
    b.add("1_8")
    b.tab("deck")
    page.wait_for_timeout(300)
    check(f"{name}: a new card is asked about", said().startswith("4 copies") and page.evaluate(HITS).count("1_8") == 0, said())
    b.press("Undo")
    b.press("Undo")
    check(f"{name}: undone, with the search still there", said().startswith("3 copies") and b.unsaved() == (False, False) and state() [0] == before[0], said())
    page.fill("#deckFindWords", '"nothing here"')
    page.wait_for_timeout(500)
    check(f"{name}: no match", said() == "No card in this deck matches." and page.locator(".deckHit, .deckFinding").count() == 0 and b.server.found[-1][2]["filter"] == "name:nothing_here", said())
    page.select_option("#deckFindWhere", "lore")
    page.wait_for_timeout(300)
    check(f"{name}: in another text of the card", b.server.found[-1][2]["filter"] == "lore:nothing_here")
    b.server.failing = {"/deck/findInThis": 500}
    page.fill("#deckFindWords", "card 4")
    page.wait_for_timeout(500)
    check(f"{name}: a server in trouble is not \"no match\"", "could not be searched" in said(), said())
    b.server.failing = {}
    page.select_option("#deckFindWhere", "name")
    page.wait_for_timeout(300)
    check(f"{name}: and later it works again", said().startswith("1 copy matches"), said())
    page.locator("#deckFind button", has_text="Clear").click()
    check(f"{name}: Clear takes the frames away", said() == "" and page.locator(".deckHit, .deckFinding").count() == 0 and page.evaluate("document.activeElement.id") == "deckFindWords")
    page.fill("#deckFindWords", "card")
    b.press("New deck")
    page.wait_for_timeout(400)
    check(f"{name}: an empty deck", said() == "This deck has no cards yet.", said())
    if touch:
        page.click("#deckTabs [data-tab=deck]")   # an empty deck begins with finding cards
        page.click("#manageDecks button[title='Find in this deck']")
        check(f"{name}: closed again", not page.locator("#deckFind").is_visible() and said() == "")
    check(f"{name}: nothing was saved, no script error", len(b.server.sent) == asked and not page.errors, page.errors)
    page.close()


def my_decks(browser, layout, phone):
    b = builder(browser, layout, phone)
    page, name = b.page, b.name
    said, rows = lambda: page.locator(".deckSaid").inner_text(), lambda: [r.get_attribute("data-deck") for r in page.locator(".deckItem").all() if r.is_visible()]
    slow(page, "/deck/list")
    b.press("Deck list")
    check(f"{name}: my decks are still loading", said() == "Loading your decks…" and rows() == [], said())
    page.wait_for_timeout(900)
    page.evaluate("window.fast()")
    check(f"{name}: my decks", said() == "3 decks." and len(rows()) == 3 and "Search my decks" in page.locator("#myDecks h3").inner_text() and page.locator(".deckFindMore", has_text="Search public decks").count() == 1, [said(), rows()])
    page.fill("#myDeckWords", "dark control")
    check(f"{name}: by side and tag", rows() == ["My dark deck"] and said() == "1 of 3 decks.", [rows(), said()])
    page.fill("#myDeckWords", "zzz")
    check(f"{name}: no deck has the words", rows() == [] and said() == "None of your decks has these words.", said())
    page.fill("#myDeckWords", "")
    slow(page, "/deck/findInMine")
    page.fill("#myDeckCard", "card 3")
    page.wait_for_timeout(500)
    check(f"{name}: searching for a card is said", said() == "Searching your decks…", said())
    page.wait_for_timeout(800)
    page.evaluate("window.fast()")
    check(f"{name}: decks with this card, each with its copies", sorted(rows()) == ["Another", "My dark deck", "Third"] and "3 copies (1 outside the deck): Card 3, Card 3 shield" in page.locator(".deckHas").all_inner_texts(), page.locator(".deckHas").all_inner_texts())
    options = page.locator("#myDeckVersion option").all_text_contents()
    check(f"{name}: any version, or one", options == ["Every card found", "Any version (3 decks)", "Only Card 3, set 1 (2 decks)", "Only Card 3, set 200 (1 deck)", "Any version (1 deck)", "Only Card 3 shield, set 200 (1 deck)"], options)
    b.picture("my-decks-card")
    page.select_option("#myDeckVersion", "id:200_3")
    page.wait_for_timeout(250)
    check(f"{name}: exactly this version", rows() == ["Another"] and said() == "1 of 3 decks." and page.input_value("#myDeckVersion") == "id:200_3", [rows(), said()])
    page.select_option("#myDeckVersion", "title:Card 3")
    page.wait_for_timeout(250)
    page.fill("#myDeckWords", "light")
    check(f"{name}: with words too", rows() == ["Third"], rows())
    method, query, form = b.server.found[-1]
    check(f"{name}: in no address", method == "POST" and "ard" not in str(query), query)
    fits(b, "my decks")
    if phone:
        check(f"{name}: my decks are large enough for a finger", page.evaluate(SMALL, "#myDecks") == [], page.evaluate(SMALL, "#myDecks"))
    page.fill("#myDeckWords", "")
    page.fill("#myDeckCard", "yoda")
    page.wait_for_timeout(600)
    check(f"{name}: no deck has the card", rows() == [] and said() == "None of your decks fits. They were all searched." and not page.locator("#myDeckVersion").is_visible(), said())
    b.server.failing = {"/deck/findInMine": 500}
    page.fill("#myDeckCard", "card 8")
    page.wait_for_timeout(600)
    check(f"{name}: a server in trouble says something else", "could not be searched" in said(), said())
    b.server.failing = {}
    page.fill("#myDeckCard", "card 8 ")
    page.fill("#myDeckCard", "card 5")
    page.wait_for_timeout(600)
    page.locator(".deckItem", has_text="My dark deck").locator("button[title='Open deck']").click()
    page.wait_for_timeout(300)
    check(f"{name}: a deck that was found opens", b.deck() == "1_3,1_3,1_4,1_5|200_1", b.deck())
    page.evaluate("$('#myDecks').dialog('close')")
    # from a card's details
    page.evaluate("() => { const u = $('#deckDiv .cardInDeck').first().data('card'); window.seen = u; }")
    b.tab("cards")
    b.mark("1_3", "#normal-collection .card")
    page.evaluate("() => { const t = document.querySelector('.wanted .actionArea'); t.dispatchEvent(new MouseEvent('contextmenu', {bubbles: true, cancelable: true, button: 2, which: 3, view: window})); }")
    page.wait_for_timeout(300)
    more = page.locator(".card-detail button", has_text="My decks with this card")
    if not more.count():
        page.evaluate("() => { const t = document.querySelector('.wanted .actionArea'), r = t.getBoundingClientRect(); for (const y of ['mousedown', 'mouseup', 'click']) t.dispatchEvent(new MouseEvent(y, {bubbles: true, cancelable: true, shiftKey: true, clientX: r.x + 5, clientY: r.y + 5, view: window})); }")
        page.wait_for_timeout(400)
    more.click()
    page.wait_for_timeout(500)
    check(f"{name}: from a card's details to the decks with it", page.input_value("#myDeckCard") == "Card 3" and page.input_value("#myDeckVersion") == "title:Card 3" and len(rows()) == 3 and page.locator("#myDecks").is_visible(), [rows(), page.input_value("#myDeckVersion")])
    page.evaluate("$('#myDecks').dialog('close')")
    b.server.failing = {"/deck/list": 500}
    b.press("Deck list")
    check(f"{name}: a list that can't be loaded says so", "could not be loaded" in said() and rows() == [], said())
    check(f"{name}: no script error", not page.errors, page.errors)
    page.close()


def all_cards(browser, layout, phone):
    b = builder(browser, layout, phone)
    page, name = b.page, b.name
    b.tab("cards")
    scope = lambda: page.locator("#cardsScope").inner_text().replace("\n", " ")
    check(f"{name}: what is searched on the side of the cards", "Search all cards" in scope() and "6 cards." in scope(), scope())
    page.select_option("#collectionSelect", "permanent", force=True) if page.locator("#collectionSelect").is_visible() else page.evaluate("$('#collectionSelect').val('permanent').change()")
    page.wait_for_timeout(300)
    check(f"{name}: my own cards", "Search my cards" in scope(), scope())
    b.server.cards_found = 0
    slow(page, "/collection/")
    page.fill("#nameInput", "zzz")
    page.keyboard.press("Tab")
    page.wait_for_timeout(100)
    check(f"{name}: the cards are still loading", "Loading the cards…" in scope(), scope())
    page.wait_for_timeout(900)
    page.evaluate("window.fast()")
    check(f"{name}: and then there are none", "No card fits these filters." in scope() and page.locator("#cardsNone").is_visible(), scope())
    fits(b, "the filters")
    b.picture("no-cards")
    check(f"{name}: no script error", not page.errors, page.errors)
    page.close()


def the_rest(browser):
    b = builder(browser, "classic", False, "&joinFix=1&deckName=My+dark+deck&format=open")
    check("the join editor goes without", b.page.locator("#deckFind").count() == 0 and not b.page.errors, b.page.errors)
    b.page.close()
    # by the keyboard alone
    b = builder(browser, "pictures", False)
    page = b.page
    b.open("My dark deck")
    page.focus("#deckFindWords")
    page.keyboard.type("card 4")
    page.wait_for_timeout(500)
    page.keyboard.press("Tab")
    check("keyboard: from the words to where they are looked for", page.evaluate("document.activeElement.id") == "deckFindWhere")
    page.focus("#deckFindWords")
    page.keyboard.press("Escape")
    check("keyboard: Escape empties the field", page.input_value("#deckFindWords") == "" and page.locator(".deckHit").count() == 0)
    page.close()


def main():
    with sync_playwright() as p:
        browser = launch(p)
        for layout, phone in on_phones(("classic", False), ("pictures", False), ("list", False), ("list", True), ("pictures", True), ("classic", True)):
            this_deck(browser, layout, phone)
        for layout, phone in on_phones(("classic", False), ("list", True)):
            my_decks(browser, layout, phone)
            all_cards(browser, layout, phone)
        the_rest(browser)
        browser.close()
    sys.exit(1 if check.failed else 0)


if __name__ == "__main__":
    main()
