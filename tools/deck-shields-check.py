#!/usr/bin/env python3
"""Browser checks of the Defensive Shields of a day in the deck builder and in "Play this deck". Needs Python Playwright; no server.

    python3 tools/deck-shields-check.py [folder for pictures]
"""
import importlib.util, json, os, sys
from check_browser import launch, on_phones, sync_playwright

spec = importlib.util.spec_from_file_location("finder_check", os.path.join(os.path.dirname(os.path.abspath(__file__)), "deck-finder-check.py"))
finder = importlib.util.module_from_spec(spec)
spec.loader.exec_module(finder)
extras, hall, undo, check = finder.extras, finder.hall, finder.undo, finder.check
SHIELDS = [{"id": "13_1", "title": "A Close Race"}, {"id": "200_26o", "title": "Don't Do <b>That</b> Again (V)"}]


class Server(finder.Server):
    day = {"ofADay": "true", "date": "2018-07-04", "format": "open"}

    def __init__(self):
        super().__init__()
        self.shields = []

    def answer(self, method, path, query, form):
        if path == "/deck/shields":
            self.shields.append((method, query, form))
            there = form["deckContents"]
            return "application/json", json.dumps({"problem": None, "day": "4 July 2018", "format": "Open", "cards": [c for c in SHIELDS if c["id"] not in there], "unsure": ["Your Ship? (V)"]})
        if path == "/deck/found":
            kind, text = super().answer(method, path, query, form)
            return kind, text.replace("<deck ", "<deck " + " ".join('%s="%s"' % a for a in self.day.items()) + " ", 1)
        if path == "/deck/play" and method == "GET":
            kind, text = super().answer(method, path, query, form)
            answer = json.loads(text)
            if not answer.get("problem"):
                answer["shields"] = {"problem": None, "day": "4 July 2018", "cards": SHIELDS, "unsure": ["Your Ship? (V)"]} if self.day.get("date") else {"problem": "The day of this deck is not known.", "day": None, "cards": [], "unsure": []}
            return kind, json.dumps(answer)
        return super().answer(method, path, query, form)


def builder(browser, layout, phone, more):
    kept, extras.Server = extras.Server, Server
    try:
        b = extras.Builder(browser, layout, phone, more)
        b.page.wait_for_timeout(700)
        return b
    finally:
        extras.Server = kept


def in_builder(browser, layout, phone):
    b = builder(browser, layout, phone, "&finddeck=t1")
    page, name = b.page, b.name
    notice, notes = lambda: page.locator("#wikiDeckNotice").inner_text(), lambda: page.evaluate("$('#deckNotes').val()")
    recorded = "1_3,1_4,1_7,1_7|200_1"
    b.tab("deck")
    button = page.locator(".deckDayShields")
    check(f"{name}: the button says the day, and nothing is added by itself", button.inner_text() == "Add the shields legal on 4 July 2018" and b.deck() == recorded and b.server.shields == [], [button.inner_text(), b.deck()])
    if phone and layout != "classic":
        check(f"{name}: large enough for a finger", button.bounding_box()["height"] >= 40)
    b.picture("shields-button")
    button.scroll_into_view_if_needed()
    button.focus()
    page.keyboard.press("Enter")
    page.wait_for_timeout(300)
    method, query, form = b.server.shields[-1]
    check(f"{name}: what the server is asked", method == "POST" and "1_3" not in str(query) and (form["deckContents"], form["date"], form["format"]) == (recorded, "2018-07-04", "open"), form)
    check(f"{name}: they stand beside the recorded ones", b.deck() == recorded + ",13_1,200_26o" and button.count() == 0 and b.unsaved()[0], b.deck())
    check(f"{name}: which ones, and what nobody knows", "A Close Race, Don't Do <b>That</b> Again (V)." in notice() and "it is not known whether the player had them" in notice() and "Your Ship? (V)" in notice() and page.locator("#wikiDeckNotice b").count() == 0, notice())
    wide = page.evaluate("() => [document.documentElement.scrollWidth, window.innerWidth]")
    check(f"{name}: fits the page", wide[0] <= wide[1] + 1, wide)
    page.evaluate("$('#wikiDeckNotice').scrollTop(9999)")
    b.picture("shields-added")
    b.press("Undo")
    check(f"{name}: Undo takes them back in one step, with the line in the notes", b.deck() == recorded and page.evaluate("window.location.href") and b.unsaved()[0] is False, [b.deck(), b.unsaved()])
    b.press("Redo")
    b.beside()
    check(f"{name}: the notes say what was added", notes().startswith("Added by GEMP, not in the deck's list: 2 cards for outside the deck, legal in Open on 4 July 2018: A Close Race"), notes())
    b.close()
    b.press("Save deck")
    page.wait_for_timeout(200)
    sent = b.server.sent[-1]
    check(f"{name}: saved with them, and with the notes", sent["deckContents"] == recorded + ",13_1,200_26o" and "not in the deck's list" in sent["notes"], sent)
    check(f"{name}: no script error", not page.errors, page.errors)
    page.close()


def the_rest(browser):
    # a day or a format that nobody knows
    for left, words in (("date", "The day of this deck is not known"), ("format", "The format of this deck is not known")):
        day, Server.day = Server.day, {k: v for k, v in Server.day.items() if k != left}
        b = builder(browser, "classic", False, "&finddeck=t1")
        text = b.page.locator("#wikiDeckNotice").inner_text()
        check(f"no {left}: it is said, and nothing offered", words in text and b.page.locator(".deckDayShields").count() == 0, text)
        b.page.close()
        Server.day = day
    # any deck: the player says the day
    for layout, phone in on_phones(("classic", False), ("list", True)):
        b = builder(browser, layout, phone, "")
        page = b.page
        b.open("My dark deck")
        b.press("Defensive Shields of a day")
        page.locator("#dayShields button").click()
        check(f"{b.name}: first the day", "Choose the day first" in page.locator("#dayShields .deckSaid").inner_text() and b.server.shields == [])
        page.fill("#shieldDay", "2018-07-04")
        page.locator("#dayShields button").click()
        page.wait_for_timeout(300)
        check(f"{b.name}: added to a deck of my own", b.deck() == "1_3,1_3,1_4,1_5|200_1,13_1,200_26o" and "A Close Race" in page.locator("#dayShields .deckSaid").inner_text() and b.server.shields[-1][2]["format"] != "", [b.deck(), b.server.shields])
        page.locator("#dayShields button").click()
        page.wait_for_timeout(300)
        check(f"{b.name}: never twice", b.deck().count("13_1") == 1 and "Nothing to add" in page.locator("#dayShields .deckSaid").inner_text(), b.deck())
        if phone:
            check(f"{b.name}: large enough for a finger", finder.small(page, "#dayShields") == [], finder.small(page, "#dayShields"))
        b.picture("shields-dialog")
        page.evaluate("$('#dayShields').dialog('close')")
        b.beside()
        text = page.input_value("#deckNotes")
        check(f"{b.name}: my notes stay above the line", text.startswith("Old notes\nAdded by GEMP"), text)
        b.close()
        b.press("New deck")
        b.beside()
        check(f"{b.name}: a new deck has no such line", page.input_value("#deckNotes") == "" and not page.errors, page.errors)
        b.close()
        page.close()
    b = builder(browser, "classic", False, "&joinFix=1&deckName=My+dark+deck&format=open")
    check("the join editor goes without", b.page.locator("#manageDecks button[title^='Defensive Shields of']").count() == 0 and not b.page.errors, b.page.errors)
    b.page.close()


def to_a_game(browser, width):
    server = Server()
    page = hall.open_page(browser, server, "deckBuild.html", width, 844 if width < 600 else 900, phone=width < 600)
    page.route("**/game.html*", lambda route: route.fulfill(body="<title>the game</title>", content_type="text/html"))
    for tick in (True, False):
        page.goto("http://page.test/gemp-swccg/decks.html?event=Winter+Cup")
        page.wait_for_selector(".df-row")
        page.locator(".df-row").first.click()
        page.wait_for_selector(".df-grid")
        page.locator("button", has_text="Play this deck").click()
        page.wait_for_selector(".df-others label")
        box = page.locator(".df-shields")
        check(f"play {width}: offered, not chosen", "legal on 4 July 2018 that the list doesn't have (2)" in box.inner_text() and not box.locator("input").is_checked(), box.inner_text())
        if tick:
            box.locator("summary").click()
            check(f"play {width}: which ones", "A Close Race" in box.inner_text() and "Your Ship? (V)" in box.inner_text(), box.inner_text())
            box.locator("input").check()
            box.scroll_into_view_if_needed()
            hall.picture(page, f"shields-play-{width}")
            if width < 600:
                check(f"play {width}: large enough for a finger", finder.small(page, ".df-deck") == [], finder.small(page, ".df-deck"))
        page.locator("button", has_text="Start the game").click()
        page.wait_for_url("**/game.html*")
        check(f"play {width}: {'with' if tick else 'without'} them", server.played[-1].get("shields") == ("true" if tick else "false"), server.played[-1])
    check(f"play {width}: no script error", not page.errors, page.errors)
    page.close()


def main():
    with sync_playwright() as p:
        browser = launch(p)
        for layout, phone in on_phones(("classic", False), ("list", False), ("list", True), ("pictures", True)):
            in_builder(browser, layout, phone)
        the_rest(browser)
        for width in (1280, 390):
            to_a_game(browser, width)
        browser.close()
    sys.exit(1 if check.failed else 0)


if __name__ == "__main__":
    main()
