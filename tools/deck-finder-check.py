#!/usr/bin/env python3
"""Browser checks of "Find a deck": the page decks.html and its window in the deck builder. Needs Python Playwright; no server.

    tools/deck-finder-check.py [folder for pictures]

The stand-in server searches a few made-up decks as the real one does. Desktop and phone.
"""
import importlib.util, json, os, sys, urllib.parse
from playwright.sync_api import sync_playwright

spec = importlib.util.spec_from_file_location("extras_check", os.path.join(os.path.dirname(os.path.abspath(__file__)), "deck-extras-check.py"))
extras = importlib.util.module_from_spec(spec)
spec.loader.exec_module(extras)
hall, undo, check = extras.hall, extras.undo, extras.check
DAY = 86400000


def deck(id, kind, name, player=None, event=None, year=None, cards=("1_3",), start=None, side="DARK", wins=None):
    return {"id": id, "kind": kind, "name": name, "player": player, "event": event, "format": "Open" if event else None, "side": side, "start": start, "wins": wins, "cards": 60,
            "time": None if year is None else (year - 1970) * 365.25 * DAY, "year": year, "list": list(cards)}


DECKS = [deck("mine:My dark deck", "mine", "My dark deck", cards=("1_3", "1_3", "1_4", "1_5")),
         deck("t1", "tournament", "<img src=x onerror=alert(1)> Hunt", "Leia", "Winter Cup", 2026, ("1_3", "1_4", "1_7", "1_7"), "Hunt Down And Destroy The Jedi", wins=3),
         deck("t2", "tournament", "Scum", "Han", "Winter Cup", 2026, ("1_5",), wins=1),
         deck("g7d", "league", "Season deck", "Leia", "Season 1", 2025, ("1_3",), "Hunt Down And Destroy The Jedi"),
         deck("wiki:12345", "wiki", "Hunt <b>Down</b>", "Brian Hunter", "2001 World Championship", 2001, ("1_8", "1_5"), "Watch Your Step"),
         deck("sample:First steps", "sample", "First steps", cards=("1_8",), side="LIGHT")] + [deck("t%d" % n, "tournament", "Old %d" % n, "Luke", "Old Cup", 2019, ("1_6",)) for n in range(100, 175)]
DECKS[4].update(date="2001-07", stage="Day 2", finish="2", page="2001 Worlds & Co", file="deck-12345.txt", format="Premiere - Death Star II", whole=True)
PLAYERS = ["Player %d" % n for n in range(400)]


class Server(extras.Server):
    signed_in = member = True

    def __init__(self):
        super().__init__()
        self.searches = []

    def answer(self, method, path, query, form):
        if path == "/deck/find":
            self.searches.append(query)
            title = undo.NAMES
            tests = {"year": lambda d: str(d["year"]) == query["year"], "event": lambda d: d["event"] == query["event"], "player": lambda d: d["player"] == query["player"],
                     "side": lambda d: d["side"] == query["side"], "start": lambda d: d["start"] == query["start"], "kind": lambda d: d["kind"] == query["kind"]}
            found = [d for d in DECKS if d["kind"] != "mine" or query.get("mine")]
            cards = [t for t in title.values() if t.lower() == query.get("card", "").lower()] or [t for t in title.values() if query.get("card", "").lower() in t.lower()]
            if query.get("card"):
                found = [d for d in found if any(title[c] in cards for c in d["list"])]
            if query.get("words"):
                found = [d for d in found if query["words"].lower() in " ".join(str(d[k]) for k in ("name", "player", "event")).lower()]
            choices = {}
            for name in tests:
                left, counts = [d for d in found if all(t(d) for n, t in tests.items() if n != name and query.get(n))], {}
                for d in left:
                    if d[name]:
                        counts[str(d[name])] = counts.get(str(d[name]), 0) + 1
                choices[name] = [{"value": k, "label": k, "count": n} for k, n in counts.items()]
            found = [d for d in found if all(t(d) for n, t in tests.items() if query.get(n))]
            choices["card"] = [{"value": t, "label": t, "count": 1} for t in cards] if query.get("card") else []
            choices["format"] = [{"value": "open", "label": "Open", "count": 0}]
            if query.get("list"):
                return "application/json", json.dumps({"choices": choices["player"] + [{"value": n, "label": n, "count": 1} for n in PLAYERS]})
            start = int(query.get("from", 0))
            return "application/json", json.dumps({"member": self.member, "count": len(found), "decks": found[start:start + 60], "choices": choices, "more": {"player": 404} if not query.get("year") else {}})
        if path == "/deck/found" and query["id"].startswith("wiki") and not DECKS[4].get("ready"):
            return "text/xml", '<deck name="Hunt"><listed title="Card 8 (V)" count="2" page="Card 8 (V)"/><listed title="Vadr &lt;b&gt;" count="1"/><listedOutside title="A &amp; B" count="1" page="A &amp; B"/></deck>'
        if path in ("/deck/found", "/deck/wiki"):
            d = next(d for d in DECKS if d["id"] == query.get("id") or d.get("file", "-") == query.get("file"))
            more = '<missingCard title="Rare &amp; Lost" count="2"/><standIn title="Card 3" played="Card 3 (Premiere)"/></deck>' if d["kind"] == "wiki" else "</deck>"
            return "text/xml", self.xml(d["list"], ["200_1"]).replace("</deck>", more).replace("<deck ", '<deck name="%s" ' % hall.escape(d["name"]).replace('"', "&quot;"), 1)
        if path == "/deck/played":
            if query.get("year"):
                return "application/json", json.dumps({"decks": 2, "from": 2020, "to": 2021, "cards": [{"title": "Card 3", "id": "1_3", "decks": 1, "horizontal": False}]})
            return "application/json", json.dumps({"decks": 8, "from": 2019, "to": 2026, "cards": [{"title": "Card 3", "id": "1_3", "decks": 8, "horizontal": False}, {"title": "Card 8", "id": "1_8", "decks": 3, "horizontal": False}]}
                                                  if "Hunt" in query["start"] else {"decks": 0, "cards": []})
        if path == "/cardFacts":
            facts = {c: {"title": undo.NAMES.get(c, c), "category": "CHARACTER", "destiny": 3, "side": "LIGHT", "darkIcons": 0, "lightIcons": 0} for c in query["ids"].split(",")}
            if "1_4" in facts:
                facts["1_4"].update(category="OBJECTIVE", title="Hunt Down And Destroy The Jedi")
            return "application/json", json.dumps(facts)
        return super().answer(method, path, query, form)


class Page:
    def __init__(self, page, name):
        self.page, self.name = page, name

    def said(self):
        self.page.wait_for_timeout(120)
        return self.page.locator(".df-said").inner_text()

    def rows(self):
        return self.page.locator(".df-row b").all_inner_texts()

    def choices(self, name):
        return self.page.locator(f"#df-{name} option").all_text_contents()

    def pick(self, name, value):
        self.page.select_option(f"#df-{name}", value, force=True)
        self.page.wait_for_timeout(150)

    def type(self, name, text):
        self.page.fill(f"#df-{name}", text)
        self.page.wait_for_timeout(550)

    def fits(self, what):
        wide = self.page.evaluate("() => [document.documentElement.scrollWidth, window.innerWidth]")
        check(f"{self.name}: {what} fits the page", wide[0] <= wide[1] + 1, wide)


def alone(browser, width):
    """The page of its own."""
    server = Server()
    page = browser.new_page(viewport={"width": width, "height": 900 if width > 600 else 844}, has_touch=width < 600)
    blank = hall.open_page(browser, server, "deckBuild.html", width)   # its routes are the ones to use
    page.close()
    page = blank
    page.goto("http://page.test/gemp-swccg/decks.html?player=Leia&nonsense=1")
    page.wait_for_selector(".df-row")
    p = Page(page, f"page {width}")
    check(f"{p.name}: the address says the search", p.rows() == ["<img src=x onerror=alert(1)> Hunt", "Season deck"] and page.locator("#df-player").input_value() == "Leia" and "2 decks" in p.said(), [p.rows(), p.said()])
    check(f"{p.name}: each list says what is left", p.choices("year") == ["All years", "2026 (1)", "2025 (1)"] and "Han (1)" in p.choices("player"), [p.choices("year"), p.choices("player")])
    page.locator("button", has_text="Clear").click()
    check(f"{p.name}: Clear shows all, without anybody's own decks", "80 decks" in p.said() and "My dark deck" not in p.rows() and page.evaluate("location.search") == "", [p.said(), page.url])
    check(f"{p.name}: more on demand", len(p.rows()) == 60, len(p.rows()))
    page.locator(".df-next").click()
    page.wait_for_timeout(200)
    check(f"{p.name}: and then all are there", len(p.rows()) == 80 and page.locator(".df-next").count() == 0, len(p.rows()))
    p.fits("the list")
    page.evaluate("scrollTo(0, 0)")
    hall.picture(page, f"finder-page-{width}")
    p.type("card", "card 3")
    check(f"{p.name}: by card", p.rows() == ["<img src=x onerror=alert(1)> Hunt", "Season deck"] and page.evaluate("location.search") == "?card=card+3", [p.rows(), page.url])
    p.pick("year", "2026")
    check(f"{p.name}: by card and year", len(p.rows()) == 1 and page.input_value("#df-card") == "card 3", p.rows())
    p.type("card", "nothing at all")
    check(f"{p.name}: nothing fits", "No deck fits" in p.said(), p.said())
    p.type("card", "card")
    check(f"{p.name}: which cards it found", "Found by: Card 3" in p.said() and page.locator("#df-cards option").count() == 6, p.said())
    page.locator(".df-row").first.click()
    page.wait_for_selector(".df-grid")
    faces = page.locator("figcaption").all_inner_texts()
    check(f"{p.name}: the deck with its pictures", faces == ["Card 3", "Card 4", "2x Card 7", "200_1"] and "In the deck: 4" in page.locator(".df-cards").inner_text() and not page.locator("img[src=x]").count(), faces)
    check(f"{p.name}: who and where", "Leia · Winter Cup" in page.locator(".df-deck p").first.inner_text() and "3 wins" in page.locator(".df-deck p").first.inner_text(), page.locator(".df-deck p").first.inner_text())
    p.fits("a deck")
    hall.picture(page, f"finder-deck-{width}")
    page.locator("figure img").first.click()
    check(f"{p.name}: a press makes the pictures large", page.locator(".df-large").count() == 1)
    p.fits("large pictures")
    check(f"{p.name}: the way to the deck builder", page.locator("a.df-go").get_attribute("href") == "deckBuild.html?finddeck=t1")
    page.locator("button", has_text="Back to the decks").click()
    check(f"{p.name}: back to the list, the keyboard too", page.locator(".df-row").first.is_visible() and page.evaluate("document.activeElement.className") == "df-row")
    check(f"{p.name}: no script error", not page.errors, page.errors)
    # a decklist of the wiki: its page, and what GEMP lacks
    page.goto("http://page.test/gemp-swccg/decks.html?kind=wiki")
    page.wait_for_selector(".df-row")
    check(f"{p.name}: a decklist of the wiki", page.locator(".df-row span").inner_text().startswith("Brian Hunter · 2001 World Championship, Day 2 · Jul 2001 · Premiere - Death Star II · 2nd place") and p.rows() == ["Hunt <b>Down</b>"], page.locator(".df-row").inner_text())
    page.locator(".df-row").click()
    page.wait_for_selector(".df-grid")
    other = page.locator(".df-other").all_inner_texts()
    check(f"{p.name}: its page, and what GEMP lacks", page.locator(".df-wiki").get_attribute("href") == "https://wiki.swccg.com/2001_Worlds_%26_Co" and "2x Rare & Lost" in other[0] and "Card 3 (Premiere)" in other[1], other)
    p.fits("a decklist of the wiki")
    hall.picture(page, f"finder-wiki-{width}")
    check(f"{p.name}: the wiki's way to the deck builder", page.locator("a.df-go").get_attribute("href") == "deckBuild.html?wikideck=deck-12345.txt")
    # in the deck catalogue: a visitor has the pictures too, and the wiki's file is not asked for
    DECKS[4]["ready"], server.member, server.failing = True, False, {"/deck/wiki": 500}
    page.reload()
    page.wait_for_selector(".df-row")
    page.locator(".df-row").click()
    page.wait_for_selector(".df-grid")
    check(f"{p.name}: from the catalogue", page.locator("figure").count() == 3 and page.locator(".df-lines").count() == 0 and "2x Rare & Lost" in page.locator(".df-other").first.inner_text()
          and page.locator("a.df-go").get_attribute("href") == "deckBuild.html?finddeck=wiki%3A12345" and page.locator(".df-wiki").count() == 1, page.locator(".df-cards").inner_text())
    del DECKS[4]["ready"]
    # without its file, or for a visitor: the names, each with its wiki page
    for why in ("no file", "visitor"):
        server.failing = {"/deck/wiki": 404} if why == "no file" else {}
        server.member = why == "no file"
        page.goto("http://page.test/gemp-swccg/decks.html?kind=wiki")
        page.wait_for_selector(".df-row")
        page.locator(".df-row").click()
        page.wait_for_selector(".df-lines")
        lines = page.locator(".df-lines li").all_inner_texts()
        check(f"{p.name}: {why}: the list of the page", lines == ["2x Card 8 (V)", "1x Vadr <b> (not known which card)", "1x A & B"] and page.locator(".df-lines a").last.get_attribute("href") == "https://wiki.swccg.com/A_%26_B"
              and "In the deck: 3" in page.locator(".df-cards").inner_text() and page.locator("a.df-go").count() == (why == "visitor") and page.locator(".df-wiki").count() == 1, lines)
    p.fits("the list of the page")
    hall.picture(page, f"finder-wiki-names-{width}")
    server.member = True
    page.goto("http://page.test/gemp-swccg/deckBuild.html?wikideck=deck-12345.txt&layout=classic")
    page.wait_for_timeout(1200)
    notice = page.locator("#wikiDeckNotice").inner_text()
    check(f"{p.name}: opened, with the same said there", page.evaluate(undo.DECK).startswith("1_8,1_5|") and "Rare & Lost" in notice and "closest one" in notice, notice)
    # a long list is asked for in full when it is opened
    page.goto("http://page.test/gemp-swccg/decks.html")
    page.wait_for_selector(".df-row")
    page.locator("#df-player + .sp-button").click()
    page.wait_for_timeout(500)
    check(f"{p.name}: a long list is complete once it is open", page.locator(".sp-popup .sp-label").count() == 404 and server.searches[-1].get("list") == "player", page.locator(".sp-popup .sp-label").count())
    page.keyboard.type("Player 399")
    page.wait_for_timeout(200)
    page.keyboard.press("Enter")
    page.wait_for_timeout(300)
    check(f"{p.name}: and any of them can be chosen", server.searches[-1].get("player") == "Player 399" and "No deck fits" in p.said(), server.searches[-1])
    # the link opens it as an unsaved deck
    page.goto("http://page.test/gemp-swccg/deckBuild.html?finddeck=t1&layout=classic")
    page.wait_for_timeout(1200)
    check(f"{p.name}: the link opens it, unsaved", page.evaluate(undo.DECK) == "1_3,1_4,1_7,1_7|200_1" and "(not saved)" in page.locator("#editingDeck").text_content() and "isn't saved yet" in page.locator("#wikiDeckNotice").inner_text(),
          [page.evaluate(undo.DECK), page.locator("#editingDeck").text_content()])
    check(f"{p.name}: nothing was saved, no script error", server.sent == [] and not page.errors, page.errors)
    server.failing = {"/deck/found": 401}
    page.goto("http://page.test/gemp-swccg/deckBuild.html?finddeck=t1&layout=classic")
    page.wait_for_timeout(1000)
    link = page.locator("#wikiDeckNotice a")
    check(f"{p.name}: signed out, the way to sign in comes back to the deck", link.get_attribute("href") == "index.html?return=" + urllib.parse.quote("/gemp-swccg/deckBuild.html?finddeck=t1&layout=classic", safe=""), page.locator("#wikiDeckNotice").inner_html())
    page.close()


def in_builder(browser, layout, phone):
    kept, extras.Server = extras.Server, Server
    b = extras.Builder(browser, layout, phone)
    extras.Server = kept
    page, p = b.page, Page(b.page, "builder, " + b.name)
    b.open("My dark deck")
    b.add("1_8")
    b.press("Sample decks")
    page.wait_for_timeout(200)
    page.locator(".deckFindMore").locator("visible=true").click()
    page.wait_for_selector(".df-row")
    check(f"{p.name}: opened from the list of decks, with my own", p.rows()[0] == "My dark deck" and "81 decks" in p.said() and page.locator(".ui-dialog:visible").count() == 1, [p.rows()[:2], p.said()])
    p.pick("event", "Winter Cup")
    p.fits("the window")
    b.picture("finder")
    if not phone:
        page.locator("#df-player + .sp-button").click()
        page.wait_for_timeout(200)
        check(f"{p.name}: the searchable list opens in front", page.locator(".sp-popup .sp-label", has_text="Han").is_visible())
        page.keyboard.press("Escape")
        page.wait_for_timeout(100)
        check(f"{p.name}: Escape closes that list only", page.locator("#deckFinderDialog").is_visible() and page.locator(".sp-popup").count() == 0)
    page.locator(".df-row").first.click()
    page.wait_for_selector(".df-grid")
    b.picture("finder-deck")
    page.locator("button", has_text="Compare with the deck here").click()
    page.wait_for_timeout(250)
    check(f"{p.name}: compared with the deck here", [sum(r[2] for r in rows) for rows in b.lists()] == [3, 2, 3], b.lists())
    b.close()
    before = len(b.told)
    b.press("Deck list")
    page.locator(".deckFindMore").locator("visible=true").click()
    page.wait_for_timeout(200)
    page.locator("button", has_text="Open a copy").click()
    page.wait_for_timeout(300)
    check(f"{p.name}: a copy opens, after the question about unsaved changes", len(b.told) == before + 1 and b.deck() == "1_3,1_4,1_7,1_7|200_1" and page.locator("#deckFinderDialog").is_hidden(), [b.told, b.deck()])
    b.press("Save deck")
    check(f"{p.name}: saved as a new deck only", b.server.sent[-1].get("createOnly") == "true", b.server.sent[-1])

    # what other decks with the same Objective played
    b.beside("compare")
    page.wait_for_timeout(250)
    page.select_option("#compareWith", "played|Hunt Down And Destroy The Jedi", force=True)
    page.wait_for_timeout(250)
    text = page.locator(".deckPlayed").inner_text()
    check(f"{p.name}: what the others played", "8 decks with Hunt Down" in text and "2019 to 2026" in text and "100%" in text and "38%" in text and page.locator(".deckHas").count() == 1, text)
    p.fits("what the others played")
    b.picture("played")
    page.select_option(".deckPlayed select", "2020")
    page.wait_for_timeout(200)
    check(f"{p.name}: only those around a year", "2 decks" in page.locator(".deckPlayed").inner_text() and "50%" in page.locator(".deckPlayed").inner_text(), page.locator(".deckPlayed").inner_text())
    page.select_option(".deckPlayed select", "")
    page.wait_for_timeout(200)
    page.locator("[data-compare='1_8'] [data-do=more]").click()
    page.wait_for_timeout(100)
    check(f"{p.name}: a card taken over is in the deck now", b.deck() == "1_3,1_4,1_7,1_7,1_8|200_1" and page.locator(".deckHas").count() == 2, b.deck())
    b.close()
    check(f"{p.name}: no script error", not page.errors, page.errors)
    page.close()


def in_hall(browser, width):
    server = Server()
    page = hall.open_page(browser, server, "hall.html", width, 844 if width < 600 else 900, phone=width == 768)
    shown = lambda: [page.locator("#find-decks-button").is_visible(), page.locator("#find-decks-more").is_visible()]
    if width < 600:
        check(f"hall {width}: not in the way at first", shown() == [False, False], shown())
        page.click("#hall-more-toggle")
        check(f"hall {width}: Find decks is among the links behind the button", shown() == [False, True], shown())
    else:
        check(f"hall {width}: Find decks is beside the Deckbuilder button, once", shown() == [True, False], shown())
    wide = page.evaluate("() => [document.documentElement.scrollWidth, window.innerWidth]")
    check(f"hall {width}: it fits, and there is no script error", wide[0] <= wide[1] + 1 and not page.errors, [wide, page.errors])
    hall.picture(page, f"hall-{width}")
    hall.close(page)


def main():
    with sync_playwright() as p:
        browser = p.chromium.launch()
        for width in (1280, 390):
            alone(browser, width)
        for width in (1280, 768, 390):
            in_hall(browser, width)
        for layout, phone in (("classic", False), ("pictures", False), ("list", True)):
            in_builder(browser, layout, phone)
        browser.close()
    sys.exit(1 if check.failed else 0)


if __name__ == "__main__":
    main()
