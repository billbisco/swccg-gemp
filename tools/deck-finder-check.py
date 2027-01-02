#!/usr/bin/env python3
"""Browser checks of "Find a deck": the page decks.html and its window in the deck builder. Needs Python Playwright; no server.

    tools/deck-finder-check.py [folder for pictures]

The stand-in server searches a few made-up decks as the real one does. Desktop and phone.
"""
import importlib.util, json, os, sys, urllib.parse
from check_browser import launch, on_phones, sync_playwright

spec = importlib.util.spec_from_file_location("extras_check", os.path.join(os.path.dirname(os.path.abspath(__file__)), "deck-extras-check.py"))
extras = importlib.util.module_from_spec(spec)
spec.loader.exec_module(extras)
hall, undo, check = extras.hall, extras.undo, extras.check
DAY = 86400000


def deck(id, kind, name, player=None, event=None, year=None, cards=("1_3",), start=None, side="DARK", wins=None):
    return {"id": id, "link": None if kind == "mine" else id, "kind": kind, "name": name, "player": player, "event": event, "format": "Open" if event else None, "side": side, "start": start, "wins": wins, "cards": 60,
            "time": None if year is None else (year - 1970) * 365.25 * DAY, "year": year, "list": list(cards)}


DECKS = [deck("mine:My dark deck", "mine", "My dark deck", cards=("1_3", "1_3", "1_4", "1_5")),
         deck("t1", "tournament", "<img src=x onerror=alert(1)> Hunt", "Leia", "Winter Cup", 2026, ("1_3", "1_4", "1_7", "1_7"), "Hunt Down And Destroy The Jedi", wins=3),
         deck("t2", "tournament", "Scum", "Han", "Winter Cup", 2026, ("1_5",), wins=1),
         deck("g7d", "league", "Season deck", "Leia", "Season 1", 2025, ("1_3",), "Hunt Down And Destroy The Jedi"),
         deck("wiki:12345", "wiki", "Hunt <b>Down</b>", "Brian Hunter", "2001 World Championship", 2001, ("1_8", "1_5"), "Watch Your Step"),
         deck("sample:First steps", "sample", "First steps", cards=("1_8",), side="LIGHT")] + [deck("t%d" % n, "tournament", "Old %d" % n, "Luke", "Old Cup", 2019, ("1_6",)) for n in range(100, 175)]
DECKS[4].update(date="2001-07", stage="Day 2", finish="2", page="2001 Worlds & Co", file="deck-12345.txt", format="Premiere - Death Star II", whole=True)
for d in DECKS:
    d["type"] = {"tournament": "online", "league": "online", "wiki": "world"}.get(d["kind"])
PLAYERS = ["Player %d" % n for n in range(400)]


class Server(extras.Server):
    signed_in = member = bots = typed = True

    def __init__(self):
        super().__init__()
        self.searches, self.similar, self.asked_to_play, self.played = [], [], [], []

    def answer(self, method, path, query, form):
        if path == "/deck/find":
            self.searches.append(query)
            title = undo.NAMES
            tests = {"year": lambda d: str(d["year"]) == query["year"], "event": lambda d: d["event"] == query["event"], "type": lambda d: d["type"] == query["type"], "player": lambda d: d["player"] == query["player"],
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
            if not self.typed:
                choices["type"] = []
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
            more = '<missingCard title="Rare &amp; Lost" count="2"/><newerText title="Card 5" listed="Card 5 [Printed]"/><standIn title="Card 3" played="Card 3 (Premiere)"/></deck>' if d["kind"] == "wiki" else "</deck>"
            return "text/xml", self.xml(d["list"], ["200_1"]).replace("</deck>", more).replace("<deck ", '<deck name="%s" ' % hall.escape(d["name"]).replace('"', "&quot;"), 1)
        if path == "/deck/about":
            one = next((d for d in DECKS if query["id"] in (d["id"], "c" + d["id"]) and d["kind"] != "mine"), None)
            if one:
                return "application/json", json.dumps({"member": self.member, "deck": one})
        if path == "/deck/similar":
            self.similar.append((method, query, form))
            if form.get("deckContents") == "|":
                return "application/json", json.dumps({"side": None, "cards": 0, "decks": []})
            more = [{"title": "Rare <b>one</b>", "count": 2}] + [{"title": "Card %d" % n, "count": 1} for n in range(20, 28)]
            return "application/json", json.dumps({"side": "DARK", "cards": 60, "decks": [{**d, "shared": 40 - n, "more": more[:9 - 8 * n]} for n, d in enumerate((DECKS[3], DECKS[2])) if d["id"] != query.get("id")]})
        if path == "/deck/play" and method == "GET":
            self.asked_to_play.append(query)
            if query["id"] == "t2":
                return "application/json", json.dumps({"problem": "GEMP doesn't have all cards of this deck yet, so it can't be played. Missing: Rare <b>one</b>.", "standIns": [], "bots": True, "others": []})
            others = [{**deck("t50", "tournament", "Rebels <i>first</i>", "Luke", "Winter Cup", 2026, side="LIGHT"), "same": "event", "standIns": []},
                      {**deck("t51", "tournament", "Operatives", "Wedge", "Spring Cup", 2026, side="LIGHT"), "same": "year", "standIns": ["Card 9", "Card 8"]}]
            others += [{**deck("t%d" % n, "tournament", "Older %d" % n, "Biggs", "Old Cup", 2019, side="LIGHT"), "same": None, "standIns": []} for n in range(52, 60)]
            return "application/json", json.dumps({"problem": None, "standIns": ["Card 3 (Premiere)"], "bots": self.bots, "others": [d for d in others if query.get("words", "").lower() in (d["name"] + d["player"]).lower()]})
        if path == "/deck/play":
            self.played.append(form)
            if form["friend"] == "Nobody":
                return "application/json", json.dumps({"problem": "There is no player named 'Nobody'"})
            return "application/json", json.dumps({"gameId": "g77", "format": "Open"} if form["against"] == "bot" else {"format": "Open"})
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
    check(f"{p.name}: the kinds of events in plain words, with their numbers", p.choices("type") == ["All kinds", "Online (78)", "Worlds (1)"] and page.get_by_label("Kind of event").count() >= 1, p.choices("type"))
    p.pick("type", "world")
    check(f"{p.name}: by kind of event", p.rows() == ["Hunt <b>Down</b>"] and page.evaluate("location.search") == "?type=world" and p.choices("year") == ["All years", "2001 (1)"], [p.rows(), page.url])
    if width < 600:
        check(f"{p.name}: large enough for a finger", page.locator("#df-type").bounding_box()["height"] >= 40, page.locator("#df-type").bounding_box())
    hall.picture(page, f"finder-kind-{width}")
    p.pick("type", "")
    server.typed = False
    p.type("words", "hunt") if page.locator("#df-words").is_visible() else p.pick("year", "2001")
    check(f"{p.name}: a server that doesn't know the kinds offers none", not page.locator("#df-type").is_visible())
    server.typed = True
    page.locator("button", has_text="Clear").click()
    page.wait_for_timeout(200)
    check(f"{p.name}: and later it does", page.locator("#df-type").is_visible())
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
    check(f"{p.name}: its page, and what GEMP lacks", page.locator(".df-wiki").get_attribute("href") == "https://wiki.swccg.com/2001_Worlds_%26_Co" and "2x Rare & Lost" in other[0] and "in force on the day of the deck: Card 5." in other[1] and "Card 3 (Premiere)" in other[2], other)
    p.fits("a decklist of the wiki")
    hall.picture(page, f"finder-wiki-{width}")
    check(f"{p.name}: the wiki's way to the deck builder", page.locator("a.df-go").get_attribute("href") == "deckBuild.html?wikideck=deck-12345.txt")
    # in the deck catalogue: a visitor has the pictures too, and the wiki's file is not asked for
    DECKS[4]["ready"], server.member, server.failing = True, False, {"/deck/wiki": 500}
    page.goto("http://page.test/gemp-swccg/decks.html?kind=wiki")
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
    check(f"{p.name}: opened, with the same said there", page.evaluate(undo.DECK).startswith("1_8,1_5|") and "Rare & Lost" in notice and "closest one" in notice and "in force on the day of the deck: Card 5." in notice, notice)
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


def small(page, where):
    """What can be pressed there and is lower than a finger needs."""
    return page.evaluate("(w) => $(w).find('button, a.df-go, select, input[type=text], label.df-pick').filter(':visible').get().filter((e) => e.getBoundingClientRect().height < 40).map((e) => e.className + ' ' + e.textContent.slice(0, 30))", where)


def to_a_game(browser, width):
    """Similar decks and "Play this deck" on the page of its own, with the keyboard too."""
    server = Server()
    page = hall.open_page(browser, server, "deckBuild.html", width, 844 if width < 600 else 900, phone=width < 600)
    page.goto("http://page.test/gemp-swccg/decks.html?event=Winter+Cup")
    page.wait_for_selector(".df-row")
    p = Page(page, f"play {width}")
    text = lambda what: page.locator(what).inner_text()
    active = lambda: page.evaluate("document.activeElement.textContent || document.activeElement.value")
    page.locator(".df-row").first.click()
    page.wait_for_selector(".df-grid")
    page.locator("button", has_text="Similar decks").focus()
    page.keyboard.press("Enter")
    page.wait_for_selector(".df-like")
    first = page.locator(".df-like").first.inner_text()
    check(f"{p.name}: similar decks: how many cards are shared, and what they have more", "Season deck" in first and "40 of its 60 cards are in this deck" in first and "It also has: 2x Rare <b>one</b>, Card 20" in first and "and 3 more" in first, first)
    check(f"{p.name}: a public deck is asked for by its id", server.similar == [("GET", {"id": "t1", "_": server.similar[0][1].get("_")}, {})], server.similar)
    check(f"{p.name}: the keyboard is at the answer", active() == "Similar decks", active())
    p.fits("similar decks")
    if width < 600:
        check(f"{p.name}: large enough for a finger", small(page, ".df-deck") == [], small(page, ".df-deck"))
    hall.picture(page, f"similar-{width}")
    page.locator(".df-all").first.click()
    check(f"{p.name}: all of them", "Card 27." in page.locator(".df-like p").first.inner_text(), page.locator(".df-like p").first.inner_text())
    page.locator(".df-like .df-row").nth(1).focus()
    page.keyboard.press("Enter")
    page.wait_for_selector(".df-grid")
    check(f"{p.name}: one of them opens", text(".df-deck h2") == "Scum", text(".df-deck h2"))
    # a deck that GEMP can't build
    page.locator("button", has_text="Play this deck").click()
    page.wait_for_timeout(200)
    check(f"{p.name}: a deck that can't be built says so and has no way to start", "Missing: Rare <b>one</b>." in text(".df-beside") and page.locator(".df-beside button").count() == 0, text(".df-beside"))
    hall.picture(page, f"play-refused-{width}")
    page.locator(".df-buttons button", has_text="Back").click()
    page.wait_for_selector(".df-like")
    check(f"{p.name}: back to the deck before, with its similar decks", "Hunt" in text(".df-deck h2") and page.locator(".df-like").count() == 2, text(".df-deck h2"))
    page.locator("button", has_text="Back to the decks").click()
    check(f"{p.name}: and then to the list", page.locator(".df-row").first.is_visible() and page.evaluate("document.activeElement.className") == "df-row")
    # a table for a friend
    page.locator(".df-row").first.click()
    page.wait_for_selector(".df-grid")
    page.locator("button", has_text="Play this deck").click()
    page.wait_for_selector(".df-others label")
    seen = text(".df-beside")
    check(f"{p.name}: the same event first, then the year", [page.locator(".df-from").nth(i).inner_text() for i in range(3)] == ["From the same event", "From the same year", "From other years"] and "Rebels <i>first</i>" in seen
          and "2 cards in another version" in seen and "One card is played in another version" in seen, seen)
    check(f"{p.name}: the first one and the computer are chosen", page.locator("input[name=df-other]:checked").get_attribute("value") == "t50" and page.locator("#df-skill").is_visible() and not page.locator("#df-friend").is_visible() and "Start the game" in seen, seen)
    p.fits("the choice before a game")
    if width < 600:
        check(f"{p.name}: the choice is large enough for a finger", small(page, ".df-deck") == [], small(page, ".df-deck"))
    page.locator(".df-beside").evaluate("(e) => e.scrollIntoView()")
    hall.picture(page, f"play-{width}")
    page.locator("input[name=df-against]").first.focus()
    page.keyboard.press("ArrowDown")
    check(f"{p.name}: a friend, by the keyboard", page.locator("#df-friend").is_visible() and not page.locator("#df-skill").is_visible() and page.locator("button", has_text="Open the table").count() == 1)
    page.fill("#df-other-words", "wedge")
    page.wait_for_timeout(600)
    check(f"{p.name}: another deck by its player", page.locator(".df-others label").count() == 1 and server.asked_to_play[-1]["words"] == "wedge", page.locator(".df-others").inner_text())
    page.fill("#df-friend", "Nobody")
    page.locator("button", has_text="Open the table").click()
    page.wait_for_timeout(200)
    check(f"{p.name}: a refusal is said and leaves the choice", "no player named 'Nobody'" in text(".df-beside .df-said") and page.locator("button", has_text="Open the table").is_enabled(), text(".df-beside .df-said"))
    page.fill("#df-friend", "Han Solo")
    page.keyboard.press("Tab")
    page.locator("button", has_text="Open the table").focus()
    page.keyboard.press("Enter")
    page.wait_for_timeout(200)
    form = {k: v for k, v in server.played[-1].items() if k != "participantId"}
    check(f"{p.name}: what the server is asked", form == {"id": "t1", "other": "t51", "against": "person", "aiSkill": "BEGINNER", "shields": "false", "friend": "Han Solo"}, form)
    check(f"{p.name}: where it goes on", "Han Solo can join it in the Game Hall" in text(".df-beside .df-said") and active() == "Go to the Game Hall", text(".df-beside .df-said"))
    hall.picture(page, f"play-table-{width}")
    # against the computer: the game opens here, and a hall in another tab leaves it alone
    page.goto("http://page.test/gemp-swccg/decks.html?event=Winter+Cup")
    page.wait_for_selector(".df-row")
    page.locator(".df-row").first.click()
    page.wait_for_selector(".df-grid")
    page.locator("button", has_text="Play this deck").click()
    page.wait_for_selector(".df-others label")
    page.select_option("#df-skill", "RANDO")
    page.route("**/game.html*", lambda route: route.fulfill(body="<title>the game</title>", content_type="text/html"))
    page.locator("button", has_text="Start the game").click()
    page.wait_for_url("**/game.html?gameId=g77")
    note = page.evaluate("JSON.parse(localStorage.getItem('gemp.rematch'))")
    check(f"{p.name}: against the computer, straight to the game", server.played[-1]["against"] == "bot" and server.played[-1]["aiSkill"] == "RANDO" and note["gameId"] == "g77", [server.played[-1], note])
    check(f"{p.name}: nothing was saved, no script error", server.sent == [] and not page.errors, page.errors)
    # a visitor; and a server without games against the computer
    server.member, server.bots = False, False
    page.goto("http://page.test/gemp-swccg/decks.html?event=Winter+Cup")
    page.wait_for_selector(".df-row")
    page.locator(".df-row").first.click()
    page.wait_for_selector(".df-grid")
    page.locator("button", has_text="Play this deck").click()
    link = page.locator(".df-beside a").get_attribute("href")
    check(f"{p.name}: a visitor signs in first and comes back", link == "index.html?return=" + urllib.parse.quote("/gemp-swccg/decks.html?deck=t1&play=1", safe=""), link)
    server.member = True
    page.goto("http://page.test/gemp-swccg/decks.html?event=Winter+Cup")
    page.wait_for_selector(".df-row")
    page.locator(".df-row").first.click()
    page.wait_for_selector(".df-grid")
    page.locator("button", has_text="Play this deck").click()
    page.wait_for_selector(".df-others label")
    check(f"{p.name}: only a friend when the computer doesn't play", page.locator("input[name=df-against]").count() == 1 and page.locator("#df-friend").is_visible())
    page.close()


def addresses(browser, width):
    """Every deck has an address: decks.html?deck=<id>."""
    server = Server()
    page = hall.open_page(browser, server, "deckBuild.html", width, 844 if width < 600 else 900, phone=width < 600)
    p, at = Page(page, f"address {width}"), lambda: page.evaluate("location.pathname.split('/').pop() + location.search")
    root = "http://page.test/gemp-swccg/"
    shown = lambda name: (page.wait_for_selector(".df-grid, .df-lines"), page.locator(".df-deck h2").inner_text() == name)[1]
    page.goto(root + "decks.html?year=2019")
    page.wait_for_selector(".df-row")
    page.locator(".df-next").click()
    page.wait_for_timeout(200)
    page.locator(".df-row").nth(70).click()
    check(f"{p.name}: a deck that is opened has its address and names the page", shown("Old 170") and at() == "decks.html?deck=t170" and page.title() == "Old 170 - Find a deck - Gemp-Swccg", [at(), page.title()])
    page.go_back()
    page.wait_for_timeout(200)
    check(f"{p.name}: the browser's Back leads to the search as it was", at() == "decks.html?year=2019" and len(p.rows()) == 75 and page.locator(".df-row").nth(70).is_visible() and page.evaluate("scrollY") > 500
          and page.evaluate("document.activeElement.textContent").startswith("Old 170") and page.title() == "Find a deck - Gemp-Swccg", [at(), len(p.rows()), page.evaluate("scrollY"), page.title()])
    page.go_forward()
    check(f"{p.name}: and Forward to the deck", shown("Old 170") and at() == "decks.html?deck=t170", at())
    page.locator("button", has_text="Similar decks").click()
    page.wait_for_selector(".df-like")
    page.locator(".df-like .df-row").first.click()
    check(f"{p.name}: a similar deck is one step more", shown("Season deck") and at() == "decks.html?deck=g7d", at())
    page.locator(".df-buttons button", has_text="Back").click()
    page.wait_for_selector(".df-like")
    check(f"{p.name}: Back in the page is the same step", shown("Old 170") and at() == "decks.html?deck=t170", at())
    page.locator("button", has_text="Back to the decks").click()
    page.wait_for_timeout(200)
    check(f"{p.name}: and then the search", at() == "decks.html?year=2019" and page.locator(".df-row").first.is_visible() and page.evaluate("history.state") is None, at())
    # a visitor opens the address, here with an older name of the deck
    server.member, before = False, len(server.searches)
    page.goto(root + "decks.html?deck=ct1")
    check(f"{p.name}: the address shows the deck at once, to a visitor too", shown("<img src=x onerror=alert(1)> Hunt") and at() == "decks.html?deck=t1" and len(server.searches) == before and not page.locator("img[src=x]").count(), at())
    p.fits("a deck by its address")
    if width < 600:
        check(f"{p.name}: large enough for a finger", small(page, ".df-deck") == [], small(page, ".df-deck"))
    page.evaluate("Object.defineProperty(navigator, 'clipboard', {configurable: true, value: {writeText: (t) => { window.copied = t; return Promise.resolve(); }}})")
    page.locator("button", has_text="Copy link").focus()
    page.keyboard.press("Enter")
    page.wait_for_timeout(100)
    check(f"{p.name}: Copy link", page.evaluate("window.copied") == root + "decks.html?deck=t1" and page.locator(".copy-link-said").inner_text() == "Link copied.", page.evaluate("window.copied"))
    hall.picture(page, f"address-{width}")
    page.evaluate("Object.defineProperty(navigator, 'clipboard', {configurable: true, value: undefined})")
    page.locator("button", has_text="Copy link").click()
    check(f"{p.name}: where a page may not copy, the link is there to be copied", page.locator(".copy-link-said input").input_value() == root + "decks.html?deck=t1" and page.evaluate("getSelection().toString() || document.activeElement.value") != "")
    p.fits("the link by hand")
    # signing in to play comes back to this deck
    page.locator("button", has_text="Play this deck").click()
    back = urllib.parse.unquote(page.locator(".df-beside a").get_attribute("href").split("return=")[1])
    server.member = True
    page.goto("http://page.test" + back)
    page.wait_for_selector(".df-others label")
    check(f"{p.name}: back from signing in, with Play this deck open", shown("<img src=x onerror=alert(1)> Hunt") and at() == "decks.html?deck=t1", at())
    page.locator("button", has_text="Search the decks").click()
    page.wait_for_selector(".df-row")
    check(f"{p.name}: from an address to the search", at() == "decks.html" and "80 decks" in p.said(), [at(), p.said()])
    # names with signs of an address, a deck that is gone, a server in trouble
    page.goto(root + "decks.html?deck=sample:First%20steps")
    check(f"{p.name}: a sample deck", shown("First steps") and at() == "decks.html?deck=sample:First%20steps", at())
    server.failing = {"/deck/about": 404}
    page.goto(root + "decks.html?deck=t99999")
    page.wait_for_function("() => /not here/.test($('.df-deck h2').text())")
    check(f"{p.name}: a deck that is gone says so", "taken away" in page.locator(".df-deck").inner_text() and page.title().startswith("Deck not found"), page.locator(".df-deck").inner_text())
    hall.picture(page, f"address-gone-{width}")
    page.locator("button", has_text="Search the decks").click()
    page.wait_for_selector(".df-row")
    check(f"{p.name}: and offers the search", at() == "decks.html" and page.title() == "Find a deck - Gemp-Swccg", [at(), page.title()])
    server.failing = {"/deck/about": 500}
    page.goto(root + "decks.html?deck=t1")
    page.wait_for_function("() => /could not be loaded/.test($('.df-deck h2').text())")
    check(f"{p.name}: a server in trouble is not a deck that is gone; no script error", not page.errors, page.errors)
    page.close()


def offered(browser, width):
    """The friend, in the hall: joins with the deck that the table has."""
    server = Server()
    joined = []
    kept = server.answer
    server.answer = lambda method, path, query, form: (joined.append(form), ("text/xml", "<ok/>"))[1] if path == "/hall/T1" else kept(method, path, query, form)
    server.tables = [hall.xml("table", {"action": "add", "id": "T1", "status": "WAITING", "statusDescription": "Waiting", "format": "Open", "formatCode": "open", "collectionCode": "default", "tournament": "Casual", "players": "Leia (DARK)",
                                        "playerIds": "", "playing": "false", "watchable": "false", "isInviteOnly": "true", "invitedYou": "true", "options": "", "offeredDeck": "Rebels <i>first</i>"})]
    page = hall.open_page(browser, server, "hall.html", width, 844 if width < 600 else 900, phone=width < 600)
    page.locator("button", has_text="Join table").first.click()
    page.wait_for_timeout(500)
    offer = page.locator(".join-offered-deck")
    check(f"offered {width}: the table's deck is offered", "This table has a deck for you: Rebels <i>first</i>." in offer.inner_text() and offer.locator("button").bounding_box()["height"] >= 40, offer.inner_text())
    hall.picture(page, f"offered-{width}")
    offer.locator("button").click()
    page.wait_for_timeout(300)
    check(f"offered {width}: joined with it", len(joined) == 1 and joined[0].get("offeredDeck") == "true" and not page.errors, [joined, page.errors])
    hall.close(page)


def in_builder(browser, layout, phone):
    kept, extras.Server = extras.Server, Server
    b = extras.Builder(browser, layout, phone)
    extras.Server = kept
    page, p = b.page, Page(b.page, "builder, " + b.name)
    b.open("My dark deck")
    b.add("1_8")
    b.press("Sample decks")
    page.wait_for_timeout(200)
    page.locator(".deckFindMore", has_text="Search public decks").locator("visible=true").click()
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
    page.locator(".deckFindMore", has_text="Search public decks").locator("visible=true").click()
    page.wait_for_timeout(200)
    page.locator("button", has_text="Open a copy").click()
    page.wait_for_timeout(300)
    check(f"{p.name}: a copy opens, after the question about unsaved changes", len(b.told) == before + 1 and b.deck() == "1_3,1_4,1_7,1_7|200_1" and page.locator("#deckFinderDialog").is_hidden(), [b.told, b.deck()])
    b.press("Deck list")
    page.locator(".deckFindMore", has_text="Decks like").locator("visible=true").click()
    page.wait_for_selector(".df-like")
    sent = b.server.similar[-1]
    check(f"{p.name}: decks like the one here, which is in no address", sent[0] == "POST" and sent[2]["deckContents"] == "1_3,1_4,1_7,1_7|200_1" and "1_3" not in str(sent[1]) and "are in your deck" in page.locator(".df-like").first.inner_text(), sent)
    p.fits("decks like the one here")
    b.picture("like-mine")
    page.locator(".df-like .df-row").first.click()
    page.wait_for_selector(".df-grid")
    page.locator("button", has_text="Play this deck").click()
    page.wait_for_selector(".df-others label")
    page.locator("button", has_text="Start the game").click()
    page.wait_for_timeout(200)
    go = page.locator(".df-beside a.df-go")
    check(f"{p.name}: a game leaves the deck builder as it is", go.get_attribute("target") == "_blank" and "gameId=g77" in go.get_attribute("href") and b.deck() == "1_3,1_4,1_7,1_7|200_1", go.get_attribute("href"))
    page.locator(".df-buttons button", has_text="Back").first.click()
    page.wait_for_selector(".df-like")
    page.locator("button", has_text="Back to the decks").click()
    page.wait_for_timeout(200)
    page.evaluate("$('#deckFinderDialog').dialog('close')")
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
        browser = launch(p)
        for width in (1280, 390):
            alone(browser, width)
        for width in (1280, 390):
            to_a_game(browser, width)
            addresses(browser, width)
            offered(browser, width)
        for width in (1280, 768, 390):
            in_hall(browser, width)
        for layout, phone in on_phones(("classic", False), ("pictures", False), ("list", True)):
            in_builder(browser, layout, phone)
        browser.close()
    sys.exit(1 if check.failed else 0)


if __name__ == "__main__":
    main()
