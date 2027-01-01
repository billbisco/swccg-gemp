#!/usr/bin/env python3
"""Browser checks of the deck builder's layout Art, on a computer, a tablet and a phone. Needs Python Playwright; no server.

    tools/deck-art-check.py [folder for pictures]
"""
import importlib.util, json, os, sys
from playwright.sync_api import sync_playwright

spec = importlib.util.spec_from_file_location("hall_check", os.path.join(os.path.dirname(os.path.abspath(__file__)), "hall-browser-check.py"))
hall = importlib.util.module_from_spec(spec)
spec.loader.exec_module(hall)
CARDS = {"104_5": ("Imperial Walker", "VEHICLE", 2), "9_137": ("We Must Accelerate Our Plans", "INTERRUPT", 5), "3_138": ("Walker Garrison", "INTERRUPT", 4), "1_19": ("Luke Skywalker", "CHARACTER", 1),
         "9_24": ("Luke Skywalker, Jedi Knight", "CHARACTER", 1), "3_147": ("Hoth: Echo Docking Bay", "LOCATION", 0), "13_66": ("Fanfare", "DEFENSIVE_SHIELD", 0), "1_168": ("4-LOM", "CHARACTER", 2)}
DECK = "UI.snapshotDeck().deck.length + '+' + UI.snapshotDeck().outside.length"
# the page keeps its deck builder to itself; the check needs a hand on it
HOLD = """Object.defineProperty(window, 'GempSwccgDeckBuildingUI', {configurable: true, set(real) {
    const held = function () { return window.UI = new real(...arguments); };
    held.prototype = real.prototype;
    Object.defineProperty(window, 'GempSwccgDeckBuildingUI', {value: held, writable: true}); }})"""


class Server(hall.Server):
    slow = 0

    def answer(self, method, path, query, form):
        if path.startswith("/collection/"):
            self.asked.append((method, path, query, form))
            words = [w[5:].lower().replace("_", " ") for w in query["filter"].split() if w.startswith("name:")]
            found = [k for k, c in CARDS.items() if all(w in c[0].lower() for w in words)]
            return "text/xml", "<collection count='%d'>%s</collection>" % (len(found), "".join(hall.xml("card", {"count": 99, "blueprintId": k, "side": "DARK", "title": CARDS[k][0], "horizontal": str(CARDS[k][1] == "LOCATION").lower()}) for k in found))
        if path == "/cardFacts":
            return "application/json", json.dumps({k: dict(zip(("title", "category", "destiny"), CARDS[k])) for k in query["ids"].split(",") if k in CARDS})
        return super().answer(method, path, query, form)


class Holding:
    def __init__(self, browser):
        self.browser = browser

    def new_page(self, **more):
        page = self.browser.new_page(**more)
        page.add_init_script(HOLD)
        return page


def main():
    with sync_playwright() as p:
        browser, server = p.chromium.launch(), Server()

        def visit(url="deckBuild.html?layout=art", **more):
            return hall.open_page(Holding(browser), server, url, **more)

        def add(page, text):
            page.click("#artAddName")
            page.keyboard.type(text)
            page.keyboard.press("Enter")
            page.wait_for_timeout(500)

        def ids(page):
            return page.evaluate("UI.snapshotDeck().deck.map((c) => c.blueprintId)")

        def phone_flow(page, server, name, add, sideways):
            filters = lambda: [q["filter"] for m, path, q, f in server.asked if path.startswith("/collection/")]
            hall.check(name + ": it opens on finding cards, with cards to pick from", page.locator("#artTitle").is_visible() and page.locator(".artFoundCard").count() == len(CARDS), page.locator(".artFoundCard").count())
            page.click(".artChips [data-type=CHARACTER]")
            page.wait_for_timeout(200)
            hall.check(name + ": one tap for a type of card", "cardType:CHARACTER" in filters()[-1] and page.locator(".artChips [data-type=CHARACTER]").get_attribute("aria-pressed") == "true", filters()[-1])
            page.click(".artChips [data-type=CHARACTER]")
            page.click(".artChips [data-side=DARK]")
            page.wait_for_timeout(200)
            hall.check(name + ": the second tap takes it back, and one for the side", "cardType:" not in filters()[-1] and "side:DARK" in filters()[-1], filters()[-1])
            page.click(".artClear")
            page.wait_for_timeout(200)
            hall.check(name + ": Clear takes back all but the format", "side:" not in filters()[-1] and "format:" in filters()[-1] and not page.locator(".artClear").is_visible(), filters()[-1])
            page.click("#artTitle")
            page.keyboard.type("walker")
            page.wait_for_timeout(600)
            hall.check(name + ": typing finds", page.locator(".artFoundCard").count() == 4, page.locator(".artFoundCard").count())
            for i in range(4):
                page.click(".artFoundCard[data-id='104_5'] .cardHint", position={"x": 60, "y": 50})
            page.wait_for_timeout(300)
            hall.check(name + ": a tap adds one, the card says how many, and the cursor stays in the title", page.evaluate(DECK) == "4+0" and page.locator(".artFoundCard[data-id='104_5'] b").text_content() == "4" and page.evaluate("document.activeElement.id") == "artTitle", page.evaluate(DECK))
            page.keyboard.type("fanf")
            page.wait_for_timeout(600)
            hall.check(name + ": the next title takes the place of the last", page.input_value("#artTitle") == "fanf" and page.locator(".artFoundCard").count() == 1, page.input_value("#artTitle"))
            page.click(".artFoundCard .cardHint", position={"x": 60, "y": 50})
            page.wait_for_timeout(300)
            page.fill("#artTitle", "walker")
            page.wait_for_timeout(600)
            page.click(".artFoundCard[data-id='104_5'] .artLess")
            page.wait_for_timeout(300)
            hall.check(name + ": the minus takes one back; a Defensive Shield is outside", page.evaluate(DECK) == "3+1", page.evaluate(DECK))
            full = page.viewport_size
            page.focus("#artTitle")
            page.set_viewport_size({"width": full["width"], "height": full["height"] - (190 if sideways else 420)})   # what a keyboard leaves
            page.wait_for_timeout(300)
            card = page.locator(".artFoundCard").first.bounding_box()
            hall.check(name + ": above the keyboard are the title and the cards, nothing else", not page.locator("#deckTabs").is_visible() and not page.locator(".artChips").is_visible() and card["y"] < 70 and (sideways or card["y"] + card["height"] < full["height"] - 420), card)
            hall.picture(page, "art-%s-typing" % name)
            page.set_viewport_size(full)
            page.evaluate("document.activeElement.blur()")
            page.wait_for_timeout(300)
            hall.picture(page, "art-%s-find" % name)
            page.click("#deckTabs >> text=Menu")
            hall.check(name + ": every button is in the menu", page.locator("#manageDecks > button:visible").count() >= 18, page.locator("#manageDecks > button:visible").count())
            page.click("#manageDecks > [title=Undo]")
            hall.check(name + ": Undo leaves the menu open, a press beside it closes it", page.evaluate(DECK) == "4+1" and page.locator("#manageDecks").is_visible(), page.evaluate(DECK))
            page.click("#deckTabs >> text=Menu")
            hall.check(name + ": the menu closes", not page.locator("#manageDecks").is_visible())
            page.click(".artMore")
            page.wait_for_timeout(200)
            hall.check(name + ": all filters on one screen", page.locator("#gametextInput").is_visible() and page.locator("#setSelect, .sp-button").first.is_visible())
            page.click(".artDone")
            hall.check(name + ": and back to the cards", page.locator("#artTitle").is_visible() and not page.locator("#gametextInput").is_visible())
            if not sideways:
                page.click(".artStrip")
            hall.check(name + ": the deck", page.locator(".artBar").is_visible() and page.locator("#artTitle").is_visible() == sideways)
            for mode in ("stacks", "pictures", "list"):
                page.click(".artBar [data-mode=%s]" % mode)
                page.wait_for_timeout(150)
                out = page.evaluate("[...document.querySelectorAll('.artBar, .artBar button, .artCard, .deckRow')].filter((e) => e.offsetParent && e.getBoundingClientRect().right > innerWidth + 1).length")
                hall.check(name + ": " + mode + ", nothing is cut off, nothing lies over the deck", out == 0 and not page.locator("#deckStats").is_visible(), out)
                hall.picture(page, "art-%s-%s" % (name, mode))
            page.click(".artNumbers")
            hall.check(name + ": numbers and test hand", page.locator("#deckNumbers").is_visible())
            page.click("#deckTabs [data-tab=deck]")
            hall.check(name + ": and back to the deck", page.locator(".artBar").is_visible() and not page.locator("#deckNumbers").is_visible())
            page.click("#deckTabs >> text=Menu")
            page.select_option("#deckLayout", "list")
            page.wait_for_timeout(400)
            hall.check(name + ": the other layouts have their own buttons and pages of cards", page.locator("#manageDecks").is_visible() and not page.locator(".artResults").is_visible() and page.evaluate("UI.cardFilter.count") == 12, page.evaluate("UI.cardFilter.count"))
            hall.check(name + ": no script error", not page.errors, page.errors)

        page = visit("deckBuild.html", width=1440)
        hall.check("Classic is still what opens, and nothing of Art shows there", page.evaluate("UI.workbench.view") == "classic" and page.locator(".artBar, .artOnly").evaluate_all("(all) => all.every((e) => !e.offsetParent)"))
        filters = page.locator("#filterTable :is(select, input, button):visible").count()
        page.close()

        page = visit(width=1440)
        hall.check("an empty deck offers the ways to begin", page.locator(".artStart button").all_text_contents() == ["Open a sample deck", "Find a tournament deck", "Open one of my decks"], page.locator(".artStart button").all_text_contents())
        add(page, "3 imperial wa")
        hall.check("a number and a name add that many, also when Enter comes before the answer", ids(page) == ["104_5"] * 3, ids(page))
        hall.check("the field is empty and keeps the cursor", page.evaluate("document.activeElement.id + document.activeElement.value") == "artAddName")
        add(page, "luke skywalker")
        hall.check("the whole name comes before longer names", ids(page)[-1] == "1_19", ids(page))
        add(page, "4-lom")
        hall.check("a number that belongs to the name is no count", ids(page).count("1_168") == 1, ids(page))
        add(page, "fanfare")
        hall.check("a Defensive Shield goes outside the deck", page.evaluate(DECK) == "5+1", page.evaluate(DECK))
        add(page, "nobody at all")
        hall.check("no card, nothing added, and it says so", page.evaluate(DECK) == "5+1" and "No card in" in page.locator("#artFound").text_content(), page.locator("#artFound").text_content())
        page.keyboard.press("Escape")
        page.keyboard.type("walker")
        page.wait_for_timeout(500)
        hall.check("names that begin with the word come first", page.locator("#artFound span").first.text_content() == "Walker Garrison", page.locator("#artFound span").all_text_contents())
        page.keyboard.press("Escape")
        hall.check("groups by type with their numbers", page.locator("#deckList h3").all_text_contents() == ["Characters 2", "Vehicles 3", "Outside the deck 1"], page.locator("#deckList h3").all_text_contents())
        hall.picture(page, "art-1440")
        page.locator(".artCard button[value='104_5']").click(position={"x": 40, "y": 10})
        page.wait_for_timeout(200)
        hall.check("a click takes one out", page.evaluate(DECK) == "4+1", page.evaluate(DECK))
        page.click("#manageDecks > [title='Undo']")
        page.wait_for_timeout(200)
        hall.check("Undo brings it back", page.evaluate(DECK) == "5+1", page.evaluate(DECK))
        page.locator(".artCard button[value='1_19']").click(position={"x": 40, "y": 10}, button="right")
        page.wait_for_timeout(500)
        hall.check("a right click shows the card, and the deck stays", page.locator(".ui-dialog:visible").count() == 1 and page.evaluate(DECK) == "5+1", page.evaluate(DECK))
        page.keyboard.press("Escape")
        page.wait_for_timeout(300)
        page.click(".artBar [data-mode=list]")
        page.click(".artList .deckRow[data-id='1_19'] [data-do=more]")
        page.wait_for_timeout(200)
        hall.check("the list adds with +", page.evaluate(DECK) == "6+1", page.evaluate(DECK))
        page.click(".artBar [data-zone=outside]")
        page.locator(".artFoundCard .cardHint").first.click()
        page.wait_for_timeout(200)
        hall.check("new cards go where the player says", page.evaluate(DECK) == "6+2", page.evaluate(DECK))
        hall.check("the numbers are hidden until asked for", not page.locator("#deckNumbers").is_visible())
        page.click(".artNumbers")
        hall.check("and then there", page.locator("#deckNumbers").is_visible())
        page.fill("#artTitle", "luke")
        page.wait_for_timeout(700)
        hall.check("a title is looked for while it is typed", "name:luke" in [q["filter"] for m, path, q, f in server.asked if path.startswith("/collection/")][-1])
        now = page.locator("#filterTable :is(select, input, button):visible").count()
        hall.check("every filter of Classic is there, the title on top", now == filters - 1 and page.locator("#artTitle").is_visible(), [now, filters])
        words = page.locator("#manageDecks > button:visible").evaluate_all("(all) => all.filter((b) => !b.dataset.word).map((b) => b.title)")
        hall.check("every button has its word", words == [], words)
        page.click("#manageDecks > [title^='Tournament decks']")
        page.wait_for_timeout(300)
        hall.check("the tournament decks are one press away", page.locator("#deckFinderDialog").is_visible())
        page.keyboard.press("Escape")
        before = page.evaluate("UI.collectionDiv.outerWidth()")
        box = page.locator(".ui-layout-resizer").bounding_box()
        page.mouse.move(box["x"] + 6, box["y"] + 200)
        page.mouse.down()
        page.mouse.move(box["x"] - 150, box["y"] + 200, steps=6)
        page.mouse.up()
        page.wait_for_timeout(400)
        wide = page.evaluate("UI.collectionDiv.outerWidth()")
        hall.check("the line between the halves can be moved", wide > before + 100, [before, wide])
        kept = page.evaluate("localStorage.getItem('gemp-deckbuilder-art-width')")
        hall.check("and its place is kept", kept and abs(float(kept) * 1440 - wide) < 4, [kept, wide])
        page.select_option("#deckLayout", "classic")
        page.wait_for_timeout(300)
        hall.check("back to Classic: the same deck, nothing of Art left", page.evaluate(DECK) == "6+2" and not page.locator(".artBar").is_visible() and page.locator("#deckFindWords").is_visible() and page.locator("#cards-in-deck").is_visible(), page.evaluate(DECK))
        hall.check("no script error", not page.errors, page.errors)
        page.close()

        for name, width, height, phone in (("1280", 1280, 720, False), ("tablet", 820, 1180, True), ("phone", 390, 844, True), ("phone-sideways", 844, 390, True)):
            page = visit(width=width, height=height, phone=phone)
            if phone and name != "tablet":
                phone_flow(page, server, name, add, width > height)
                page.close()
                continue
            for text in ("4 imperial walker", "2 walker garrison", "luke skywalker", "echo", "fanfare"):
                add(page, text)
            page.keyboard.press("Escape")
            hall.check(name + ": adding by name", page.evaluate(DECK) == "8+1", page.evaluate(DECK))
            for mode in ("stacks", "pictures", "list"):
                page.click(".artBar [data-mode=%s]" % mode)
                page.wait_for_timeout(150)
                out = page.evaluate("[...document.querySelectorAll('.artBar, .artBar button, #manageDecks > *, .artCard, .deckRow')].filter((e) => e.offsetParent && e.getBoundingClientRect().right > innerWidth + 1).length")
                hall.check(name + ": " + mode + ", nothing is cut off", out == 0, out)
                hall.picture(page, "art-%s-%s" % (name, mode))
            hall.check(name + ": no script error", not page.errors, page.errors)
            page.close()
        browser.close()
    sys.exit(1 if getattr(hall.check, "failed", False) else 0)


main()
