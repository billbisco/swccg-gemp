#!/usr/bin/env python3
"""Browser checks of the lists and pickers of the Game Hall and the deck builder. Needs Python Playwright; no server.

    tools/hall-browser-check.py [folder for pictures [part ...]]

Opens this checkout's hall.html and deckBuild.html with a stand-in server that has made-up tables, decks and formats
(the formats are those of swccgFormats.json) and one account whose saved settings every page shares.
"""
# run-checks: parts formats finding lists decks help first rules options definitions beside
import json, os, re, sys, urllib.parse
from xml.sax.saxutils import escape, quoteattr
from check_browser import failed, launch, send_file, sync_playwright

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../src/")
WEB = os.environ.get("HALL_WEB") or ROOT + "gemp-swccg-async/src/main/web"
FORMATS = json.load(open(ROOT + "gemp-swccg-server/src/main/resources/swccgFormats.json", encoding="utf-8"))
OUT, ONLY = sys.argv[1] if len(sys.argv) > 1 else None, sys.argv[2:]
SETS = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "set-catalog-sample.json"), encoding="utf-8"))
CATALOG = [{**{k: f[k] for k in ("code", "name", "family", "description", "wiki") if k in f}, "notes": ["%d cards are banned." % len(f["banned"])] if f.get("banned") else [],
            "formerCodes": sorted([*f.get("aliases", {}), *f.get("optionAliases", {})])} for f in FORMATS]
if os.environ.get("FORMAT_DATA"):
    CATALOG = json.load(open(os.path.join(os.environ["FORMAT_DATA"], "catalog.json"), encoding="utf-8"))


def definitions():
    """Made-up answers about the formats, or the server's own from the folder FORMAT_DATA (all.json, cards.json, catalog.json)."""
    if os.environ.get("FORMAT_DATA"):
        return [json.load(open(os.path.join(os.environ["FORMAT_DATA"], name), encoding="utf-8")) for name in ("all.json", "cards.json")]
    formats, cards = [], {}
    for f in FORMATS:
        banned = [i for i in f.get("banned", []) if "-" not in i]
        cards.update({i: {"name": "Card " + i, "side": "dark" if n % 2 else "light", "set": "Set " + i.split("_")[0], "testingText": "x"} for n, i in enumerate(banned)})
        formats.append({"wiki": None, **{k: f[k] for k in ("code", "name", "family", "description", "wiki") if k in f}, "tenets": f.get("tenetsLink"), "minDeckSize": 60, "maxDeckSize": 60, "gameTimer": 60,
                        "sets": ["Set %d" % n for n in f.get("set", [])], "bannedIcons": [], "bannedRarities": [], "banned": banned, "restricted": [], "alsoValid": [], "rules": [], "texts": [],
                        "formerCodes": sorted([*f.get("aliases", {}), *f.get("optionAliases", {})])})
    card = next(f["banned"][0] for f in formats if f["code"] == "ewok")
    answers = [{"code": f["code"], "status": "banned", "reason": "Deck contains a copy of banned card: Card " + card} if card in f["banned"] else {"code": f["code"], "status": "allowed"} for f in formats]
    return {"formats": formats, "cards": cards}, {"Card " + card: {"name": "Card " + card, "cards": {card: cards[card]}, "formats": answers}}


DEFINITIONS, CARDS = definitions()
NOW = 1798000000000


def xml(tag, attributes, text=""):
    return "<%s%s>%s</%s>" % (tag, "".join(" %s=%s" % (k, quoteattr(str(v))) for k, v in attributes.items()), text, tag)


class Server:
    """What the server would answer; self.saved is what the account has stored, self.asked every request."""

    def __init__(self):
        self.saved, self.asked, self.tables, self.library = {}, [], [], []
        self.mine = [{"name": "My dark deck", "side": "dark"}]

    no_catalog = False   # the format descriptions can't be had
    options = False      # the forms have game options
    history = 2          # how many games the player has played
    failing = {}         # path: HTTP status, for requests that go wrong
    rules = {"format": "Open", "options": {"Deck size": "80", "Timer": "Default (default)"}, "pool": ["Banned: <b>Card</b>"]}
    OPTIONS = (("deckSize", "INTEGER", "Deck size", "60", {"min": 40, "max": 100}, ()), ("noShields", "BOOLEAN", "Shields: none", "false", {}, ()),
               ("timer", "CHOICE", "Timer", "default", {}, (("default", "Default"), ("blitz", "Blitz"))))
    limits, scopes, presets = {}, {}, ""   # {format: {option: {"min": 60} or None where it is not available}}, {option: scopes}

    def hall(self):
        more, registry = {f["code"]: {} for f in FORMATS}, self.presets
        for id, type, label, default, limits, choices in self.OPTIONS if self.options else ():
            shown = {"false": "Off", "true": "On"}.get(default, dict(choices).get(default, default))
            for code in more:
                here = self.limits.get(code, {}).get(id, {})
                more[code].update({"opt-%s-%s" % (id, k): v for k, v in {"available": "false" if here is None else "true", "default": default, "defaultLabel": shown, **limits, **(here or {})}.items()})
            registry += xml("gameOption", {"id": id, "kind": "RULE", "type": type, "label": label, "help": "What %s does." % label, "scopes": self.scopes.get(id, "CASUAL,BOT,TOURNAMENT")},
                            "".join(xml("choice", {"value": v, "label": t, "shortLabel": label + ": " + t}) for v, t in choices))
        formats = "".join(xml("format", {"type": f["code"], "minDeckSize": 60, "maxDeckSize": 60, **more[f["code"]]}, escape(f["name"])) for f in FORMATS if f.get("hall", True))
        return xml("hall", {"channelNumber": 1, "privateGamesEnabledBoolean": "true", "aiTablesEnabledBoolean": "true", "serverTimeMs": NOW}, registry + formats + "".join(self.tables))

    def decks(self, query):
        """legal: the formats of a deck, None for all; the others are listed only with withIllegal, with the reason."""
        for side in ("dark", "light"):
            for deck in self.mine:
                legal = not query.get("format") or deck.get("legal") is None or query["format"] in deck["legal"]
                if deck["side"] == side and (legal or query.get("withIllegal") == "true"):
                    more = {k: deck[k] for k in ("tags", "modified") if deck.get(k)}
                    yield xml(side + "Deck", {**more, **({} if legal else {"reason": "Deck contains 59 cards, however 60 cards are required."})}, escape(deck["name"]))

    def answer(self, method, path, query, form):
        self.asked.append((method, path, query, form))
        if path == "/playerStats/gameSettings":
            if method == "POST":
                self.saved[form["form"] + "|" + form["format"]] = json.loads(form["options"])
                return "application/json", form["options"]
            return "application/json", json.dumps(self.saved)
        if path == "/hall/formats/cards":
            if "q" in query:
                return "application/json", json.dumps([n for n in CARDS if query["q"].lower() in n.lower()][:12])
            return "application/json", json.dumps(CARDS[query["name"]])
        if path == "/deck/cardDetails":
            version = {"id": query["blueprintId"], "kind": "current", "label": "Current text", "code": "", "title": "A card", "horizontal": False}
            return "application/json", json.dumps({"id": query["blueprintId"], "title": "A card", "version": version, "errata": "", "texts": [], "formats": [], "versions": [version]})
        if path == "/hall/formats/json" and query.get("details") == "true":
            return "application/json", json.dumps(DEFINITIONS)
        if path == "/hall/formats/json" and self.no_catalog:
            return "text/plain", "this is no JSON"
        if path == "/hall/formats/json":
            return "application/json", json.dumps(CATALOG)
        if path == "/hall/sets/json":  # as the server answered on 31 December 2026, for some formats
            i = SETS["formats"].index(query["format"]) if query["format"] in SETS["formats"] else 0
            return "application/json", json.dumps({"all": SETS["all"][i], "sets": [{**s, "count": s["count"][i]} for s in SETS["sets"]]})
        if path == "/playerStats/playerInfo":
            return "application/json", json.dumps({"name": "me", "type": "al"})
        if path == "/hall" and method == "GET":
            return "text/xml", self.hall()
        if path == "/deck/stats":
            return "text/html", "<div></div>"
        if path == "/collection/default" or path.startswith("/collection/"):
            return "text/xml", "<collection count='0'/>"
        if path in ("/deck/list", "/deck/libraryList"):
            return "text/xml", "<decks>" + "".join(self.decks(query) if path == "/deck/list" else self.library) + "</decks>"
        if path == "/deck/tags":
            deck = next(d for d in self.mine if d["name"] == form["deckName"])
            deck["tags"] = ",".join(t.strip() for t in form["tags"].split(",") if t.strip())
            return "application/json", json.dumps({"tags": deck["tags"]})
        if path == "/hall/rules":
            return "application/json", json.dumps(self.rules)
        if path.startswith("/replay/") and path.endswith("/rules"):
            return "application/json", json.dumps({} if "old" in path else self.rules)
        if path == "/gameHistory":
            return "text/xml", xml("gameHistory", {"playerId": "me", "count": 2, "total": self.history, "start": 0}, "".join(xml("historyEntry", {"winner": "me", "loser": "you", "opponent": "you", "result": "W",
                "formatName": "Open", "gameRecordingId": id, "startTime": NOW - 9e6, "endTime": NOW}) for id in ("new1", "old1")))
        if path == "/league/7":
            return "text/xml", self.league
        if path == "/league":
            return "text/xml", "<leagues/>"
        return "text/xml", "<ok/>"


def open_page(browser, server, url, width=1280, height=900, missing=None, phone=False, zoomed=False):
    """phone: a real phone or tablet, which draws a page 980 wide unless the page says that it fits the screen.
    zoomed: a computer whose page is made larger: a small window with a mouse, on a large screen."""
    more = {"is_mobile": True, "device_scale_factor": 2, "screen": {"width": width, "height": height}} if phone else {"screen": {"width": 1280, "height": 900}} if zoomed else {}
    page = browser.new_page(viewport={"width": width, "height": height}, has_touch=phone or width < 700 and not zoomed, **more)
    page.errors, page.held = [], []
    page.on("pageerror", lambda e: page.errors.append(str(e)[:300]))
    page.on("console", lambda m: page.errors.append(m.text[:300]) if m.type == "error" and not re.search("Failed to load resource|Permissions policy", m.text) else None)

    def answer(route):
        request = route.request
        u = urllib.parse.urlparse(request.url)
        path = urllib.parse.unquote(u.path)
        if "/gemp-swccg-server" in path:
            path = path.split("/gemp-swccg-server", 1)[1]
            if request.method == "POST" and path == "/hall/update" or path.startswith("/hall/draft/") and path.endswith("/update"):
                return page.held.append(route)   # the long poll: nothing new until the check says so
            form = dict(urllib.parse.parse_qsl(request.post_data or "", keep_blank_values=True)) if request.method == "POST" else {}
            if path in server.failing:
                return route.fulfill(status=server.failing[path], body="") if server.failing[path] else route.abort()
            kind, body = server.answer(request.method, path, dict(urllib.parse.parse_qsl(u.query)), form)
            return route.fulfill(body=body, content_type=kind)
        local = os.path.join(WEB, path[len("/gemp-swccg/"):]) if path.startswith("/gemp-swccg/") else ""
        if os.path.isfile(local) and not (missing and re.search(missing, local)):
            return send_file(route, local)
        if os.environ.get("CARD_PICTURES") and re.search(r"\.(gif|jpe?g|png|webp)$", path, re.I):
            return route.continue_()
        route.fulfill(status=404, body="")

    page.route("**/*", answer)
    page.goto("http://page.test/gemp-swccg/" + url)
    page.wait_for_function("() => window.hall ? hall.supportedFormatsInitialized : window.jQuery && ($('#formatSelect').length || /(guest|index|formats|game|raft|event|card|includes\\/.*).html/.test(location.pathname))", timeout=60000)
    page.wait_for_timeout(800)
    return page


def close(page):
    page.evaluate("() => { if (window.hall) hall.updateHall = () => {}; }")
    for route in page.held[:]:    # a page that is answered may ask again at once
        route.fulfill(body="<ok/>", content_type="text/xml")
    page.wait_for_timeout(200)
    page.close()


def picture(page, name):
    if OUT:
        os.makedirs(OUT, exist_ok=True)
        page.screenshot(path=os.path.join(OUT, name + ".png"))


def check(what, ok, seen=""):
    print(("ok    " if ok else "FAIL  ") + what + ("" if ok else "   saw: %r" % (seen,)))
    check.failed = check.failed or not ok
    if not ok:
        failed(what)


check.failed = False
LABELS = "() => [...document.querySelectorAll('.sp-popup .sp-label')].map((e) => e.textContent)"
HEADINGS = "() => [...document.querySelectorAll('.sp-popup .sp-heading')].map((e) => e.textContent)"
ACTIVE = "() => { const e = document.getElementById(document.activeElement.getAttribute('aria-activedescendant')); return e && e.querySelector('.sp-label').textContent; }"


def play_form(page, kind="playCasualChoice"):
    page.evaluate("(kind) => { hall.playButton.click(); hall[kind].click(); }", kind)
    page.wait_for_timeout(300)


def formats(browser):
    server = Server()
    page = open_page(browser, server, "hall.html")
    play_form(page)
    button = page.locator("#create-table-popup .sp-button:visible").first
    check("the format field says what it is", button.get_attribute("aria-label") == "Format: Anything Goes", button.get_attribute("aria-label"))
    button.focus()
    page.keyboard.press("ArrowDown")
    check("every card on top, then the kinds of formats, all closed and all seen", page.evaluate(LABELS) == ["Anything Goes", "Decipher", "Virtual Modern", "Virtual Legacy", "Virtual Original", "Novelty"] and page.evaluate("() => { const l = document.querySelector('.sp-list'); return l.scrollHeight <= l.clientHeight + 1; }"), page.evaluate(LABELS))
    picture(page, "formats-1280")
    for typed, first in (("ovs1", "Premiere - Original VS1"), ("original 1", "Premiere - Original VS1"), ("ds2", "Premiere - Death Star II"), ("jabbas pal", None)):
        page.locator(".sp-search").fill(typed)
        seen = page.evaluate(LABELS)
        check("typing %r finds %s" % (typed, first or "Jabba's Palace"), seen[0] == first if first else any("Jabba" in s for s in seen), seen[:4])
    page.locator(".sp-search").fill("ovs1")
    picture(page, "formats-search-1280")
    page.keyboard.press("ArrowDown")
    check("arrows move, screen readers follow", page.evaluate(ACTIVE) == "Premiere - Original VS10", page.evaluate(ACTIVE))
    page.keyboard.press("ArrowUp")
    page.keyboard.press("Tab")     # the list
    if page.evaluate("() => document.activeElement.className").startswith("sp-list"):
        page.keyboard.press("Tab")
    check("the keyboard finds the star and the page about the format below the list", page.evaluate("() => document.activeElement.className").startswith("sp-star") and page.locator(".sp-foot").bounding_box()["height"] > 10 and "Original VS1" in page.locator(".sp-foot a").text_content(), page.locator(".sp-foot").inner_html())
    page.keyboard.press("Enter")   # the star in the foot
    page.wait_for_timeout(300)
    check("the star is saved on the account", server.saved.get("picker|formats") == {"favorites": "premiere_ovs1"}, server.saved)
    page.locator(".sp-search").focus()
    page.keyboard.press("Escape")
    check("Escape closes the list and nothing else", page.locator(".sp-popup").count() == 0 and page.locator("#create-table-popup").is_visible())
    check("and leaves the keyboard on the field", page.evaluate("() => document.activeElement.className") == "sp-button")
    before = page.evaluate("() => hall.supportedFormatsSelect.val()")
    page.keyboard.press("j")
    page.keyboard.type("awa")
    page.keyboard.press("Enter")
    page.wait_for_timeout(300)
    check("Enter picks; the form has the same code as ever", (before, page.evaluate("() => hall.supportedFormatsSelect.val()")) == ("anything_goes", "jawa"))
    check("the field shows it", button.inner_text().startswith("Jawa"), button.inner_text())
    check("decks are asked for the picked format", any(p == "/deck/list" and q.get("format") == "jawa" for m, p, q, f in server.asked))
    page.evaluate("() => hall.supportedFormatsSelect.val('ewok')")
    page.wait_for_timeout(50)
    check("a value set by the page shows", button.inner_text().startswith("Ewok"), button.inner_text())
    page.evaluate("() => hall.supportedFormatsSelect.val('jawa')")
    page.locator(".play-submit-button:visible").first.click()
    page.wait_for_timeout(300)
    made = [f for m, p, q, f in server.asked if (m, p) == ("POST", "/hall")]
    check("the table is asked for with the format's own code", [f["format"] for f in made] == ["jawa"], made)
    check("no script errors in the hall", not page.errors, page.errors)
    close(page)

    for name, url, start in (("the table form", "hall.html", "playCasualChoice"), ("the tournament form", "hall.html", "playTournamentChoice"), ("the deck builder", "deckBuild.html", None)):
        page = open_page(browser, server, url)
        if start == "playTournamentChoice":
            page.evaluate("() => { hall.playButton.click(); hall.playTournamentChoice.click(); hall.playConstructedChoice.click(); }")
            page.wait_for_timeout(300)
            button = page.locator("#tournament-format + .sp-button")
        elif start:
            play_form(page)
            button = page.locator("#create-table-popup .sp-button:visible").first
        else:
            button = page.locator("#formatSelect + .sp-button")
        button.click()
        check("the favorite is on top in " + name + ", in a new browser", (page.evaluate(HEADINGS), [l for l in page.evaluate(LABELS) if l != "All current cards"][:3]) == (["Favorites"], ["Anything Goes", "Premiere - Original VS1", "Decipher"]),
              (page.evaluate(HEADINGS)[:2], page.evaluate(LABELS)[:2]))
        if url == "deckBuild.html":
            picture(page, "formats-deckbuilder-1280")
            page.locator(".sp-fold", has_text="Novelty").locator(".sp-option").click()
            page.locator(".sp-option", has_text="Jawa").first.click()
            page.wait_for_timeout(200)
            check("the deck builder asks for cards of the picked format", any("format:jawa" in q.get("filter", "") for m, p, q, f in server.asked), server.asked[-1])
        check("no script errors in " + name, not page.errors, page.errors)
        close(page)

    page = open_page(browser, server, "hall.html")
    page.evaluate("""() => { const s = $("<select></select>"), row = $("<div class='play-form-row'></div>").append(s).appendTo('body');
        for (const f of %s) s.append($('<option></option>').val(f.code).text(f.name)); FormatPicker.attach(s, hall.comm); row.find('button').click(); }""" % json.dumps(CATALOG))
    page.locator(".sp-search").fill("sealed")
    check("typing 'sealed' lists the 8 sealed formats", len(page.evaluate(LABELS)) == 8, page.evaluate(LABELS))
    close(page)

    page = open_page(browser, server, "hall.html")
    page.evaluate("() => $('<div>').appendTo('body').load('includes/admin/leagueAdmin.html')")
    page.wait_for_timeout(1000)
    page.evaluate("() => $('.type-btn[data-type=SEALED]').click()")
    button = page.locator("#oneoff-series .serie-format + .sp-button").first
    button.click()
    check("League Admin has the same picker", "Sealed and draft" in page.evaluate(LABELS), page.evaluate(LABELS))
    page.locator(".sp-search").fill("episode")
    page.keyboard.press("Enter")
    check("and gets the code of the picked format", page.evaluate("() => $('#oneoff-series .serie-format').val()") == "episode_i_sealed")
    check("no script errors in League Admin", not page.errors, page.errors)
    close(page)

    page = open_page(browser, server, "hall.html", missing="(searchPicker|formatPicker|pickerSettings).js")
    play_form(page)
    check("without the scripts the plain lists are there", page.evaluate("() => hall.supportedFormatsSelect.is(':visible') && hall.supportedFormatsSelect.find('option').length") == 84 and not page.errors, page.errors)
    close(page)

    page = open_page(browser, server, "hall.html", 390, 780)
    play_form(page)
    page.locator("#create-table-popup .sp-button:visible").first.click()
    picture(page, "formats-390")
    box = page.locator(".sp-popup").bounding_box()
    check("on a phone the list fills the screen", (box["x"], box["y"], box["width"], box["height"]) == (0, 0, 390, 780), box)
    page.locator(".sp-close").click()
    check("and its button closes it", page.locator(".sp-popup").count() == 0)
    picture(page, "formats-form-390")
    close(page)


def finding(browser):
    """Every format can be found and browsed to; nothing is chosen by typing; what a format is stands beside the choice."""
    server = Server()
    server.saved["picker|formats"] = {"favorites": "gone_format,jawa", "recent": "ewok,gone_too"}
    server.tables = [table(1, "WAITING", "open", ["ann"], 5, options="Deck: 100 cards")]
    page = open_page(browser, server, "hall.html")
    play_form(page)
    page.locator("#create-table-popup .sp-button:visible").first.click()
    page.wait_for_timeout(300)
    check("a saved format that is gone is left out, the others stay", page.evaluate(LABELS)[:3] == ["Anything Goes", "Jawa", "Decipher"], page.evaluate(LABELS)[:4])
    offered = page.evaluate("() => [...hall.supportedFormatsSelect[0].options].map((o) => [o.value, o.textContent])")
    family = {f["code"]: f["family"] for f in CATALOG}
    lost = []
    for code, name in offered:
        for typed in (name, code.replace("_", " ")):
            page.locator(".sp-search").fill(typed)
            if name not in page.evaluate(LABELS):
                lost.append(typed)
    check("each of the %d formats is found by its name and by its code" % len(offered), len(offered) > 50 and not lost, lost)
    for typed, name in (("open40card", "Open"), ("open no shields", "Open"), ("jpsd", "Premiere - JPSD"), ("anh", "Premiere - A New Hope"), ("block 8.2", "Premiere - Virtual Block 8.2")):
        page.locator(".sp-search").fill(typed)
        check("typing %r finds %s" % (typed, name), name in page.evaluate(LABELS), page.evaluate(LABELS))
    page.locator(".sp-search").fill("")
    seen, twice = [], []
    for name in ("Decipher", "Virtual Modern", "Virtual Legacy", "Virtual Original", "Novelty"):
        page.locator(".sp-fold", has=page.locator(".sp-label", has_text=re.compile("^" + name + "$"))).locator(".sp-option").click()
        inside = page.evaluate("() => [...document.querySelectorAll('.sp-inside .sp-label')].map((e) => e.textContent)")
        if name == "Virtual Legacy":
            check("Legacy comes first, then the newest block", inside[:3] == ["Legacy", "Premiere - Virtual Block 9.1", "Premiere - Virtual Block 8.3"], inside)
            picture(page, "formats-legacy-1280")
        seen += inside
        twice += [name] if page.locator(".sp-turned").count() != 1 else []
    check("one kind is open at a time", not twice, twice)
    check("each format is in one of them, once", sorted(seen) == sorted(name for code, name in offered if code != "anything_goes"), set(seen) ^ {name for code, name in offered})
    picture(page, "formats-family-1280")
    page.locator(".sp-search").fill("zzz")
    check("nothing found says so", "Nothing found" in page.locator(".sp-nothing").inner_text())
    picture(page, "formats-nothing-1280")
    page.locator(".sp-all").click()
    check("and leads back to all of them", page.evaluate(LABELS)[:3] == ["Anything Goes", "Jawa", "Decipher"] and page.evaluate("() => document.activeElement.className") == "sp-search", len(page.evaluate(LABELS)))
    page.keyboard.press("Escape")
    check("searching and browsing chose nothing", page.evaluate("() => hall.supportedFormatsSelect.val()") == "anything_goes")

    about = page.locator("#create-table-popup .format-about").first
    known = {f["code"]: f for f in CATALOG}
    for code in ("ewok", "premiere", "anything_goes"):
        page.evaluate("(code) => hall.supportedFormatsSelect.val(code)", code)
        page.wait_for_timeout(100)
        text = about.inner_text()
        check("below the field stands what %s is" % code, known[code]["description"] in text and all(note in text for note in known[code]["notes"]) and ("Different here" in text) == bool(known[code]["notes"]), text)
        if code == "anything_goes":
            picture(page, "formats-about-1280")
    links = page.evaluate("() => [...document.querySelector('#create-table-popup .format-about').querySelectorAll('a')].map((a) => [a.getAttribute('href'), a.target])")
    check("with a link to the wiki that leaves the form as it is", links == [["https://wiki.swccg.com/Anything_Goes", "_blank"]], links)
    page.locator("#create-table-popup .play-close-button:visible").first.click()
    name = page.locator(".waitingTables a.format-name-text, .tables a.format-name-text, a.format-name-text").first
    name.hover()
    check("the format of a table is a link to what it is", name.get_attribute("href") == "https://wiki.swccg.com/Open", name.get_attribute("href"))
    page.locator("button", has_text="Join table").first.click()
    page.wait_for_timeout(500)
    text = page.locator("#join-table-popup .format-about").inner_text()
    check("before joining: what the format is and what the table chose", known["open"]["description"] in text and "Chosen for this table: Deck: 100 cards." in text, text)
    picture(page, "formats-join-1280")
    check("no script errors while finding formats", not page.errors, page.errors)
    close(page)

    server.no_catalog = True
    page = open_page(browser, server, "hall.html")
    play_form(page)
    page.locator("#create-table-popup .sp-button:visible").first.click()
    check("without the descriptions all names are there, and no empty box", len(page.evaluate(LABELS)) >= len(offered) and not page.locator("#create-table-popup .format-about").first.is_visible(), len(page.evaluate(LABELS)))
    close(page)
    server.no_catalog = False

    page = open_page(browser, server, "hall.html")
    page.evaluate("""() => { const s = $("<select></select>"), row = $("<div class='play-form-row' style='position:fixed;top:0;left:0;z-index:99999;background:#000'></div>").append(s).appendTo('body');
        for (let i = 0; i < 3; i++) for (const f of %s) s.append($('<option></option>').val(i ? f.code + i : f.code).text(f.name + (i ? ' copy ' + i + ' with a very long name that goes on and on and on' : ''))); FormatPicker.attach(s, hall.comm); }""" % json.dumps(CATALOG))
    times = page.evaluate("""() => { const picker = [...document.querySelectorAll('.sp-button')].pop(), measure = (fn) => { const t = performance.now(); fn(); document.body.offsetHeight; return Math.round(performance.now() - t); };
        const open = measure(() => picker.click()), input = document.querySelector('.sp-search'), all = document.querySelectorAll('.sp-popup .sp-label').length;
        const type = (text) => measure(() => { input.value = text; input.dispatchEvent(new Event('input')); });
        const list = document.querySelector('.sp-list'); return {all, open, 'v': type('v'), 'original vs1': type('original vs1'), clear: type(''), wide: list.scrollWidth <= list.clientWidth}; }""")
    check("three times as many formats: nothing cut off, quick", times["all"] > 3 and times["wide"] and max(times["open"], times["v"], times["original vs1"], times["clear"]) < 400, times)
    print("      ", times)
    close(page)

    page = open_page(browser, server, "hall.html", 390, 780)
    play_form(page)
    page.wait_for_timeout(300)
    picture(page, "formats-about-390")
    page.locator("#create-table-popup .sp-button:visible").first.click()
    page.wait_for_timeout(300)
    page.locator(".sp-fold", has_text="Decipher").locator(".sp-option").tap()
    picture(page, "formats-family-390")
    small = page.evaluate("() => [...document.querySelectorAll('.sp-option, .sp-star:not(.sp-foot *), .sp-more, .sp-close')].filter((e) => e.getBoundingClientRect().height < 36).map((e) => e.textContent)")
    check("on a phone the buttons are large enough and nothing is wider than it", not small and page.evaluate("() => document.scrollingElement.scrollWidth") <= 390, small)
    page.locator(".sp-close").tap()
    page.locator("#create-table-popup .play-close-button:visible").first.click()
    page.locator("button", has_text="Join table").first.click()
    page.wait_for_timeout(400)
    picture(page, "formats-join-390")
    check("no script errors on the phone while finding formats", not page.errors, page.errors)
    close(page)


def table(id, status, code, players, minutes, action="add", **more):
    name = next(f["name"] for f in FORMATS if f["code"] == code)
    more = {"playing": "false", "watchable": "false", "tournament": "Casual", **more}
    return xml("table", {"action": action, "id": id, "status": status, "format": name, "formatCode": code, "players": ",".join(players), "playerIds": "",
                         "gameId": "g%s" % id, "ageAt": NOW - minutes * 60000 if status != "FINISHED" else 0, "statusDescription": "", **more})


ROWS = "(section) => [...document.querySelectorAll('table.' + section + ' tr')].slice(1).filter((e) => e.offsetParent).map((e) => e.classList[0].replace('table', ''))"
COUNTS = "() => ['waiting', 'playing', 'finished'].map((s) => document.querySelector('#' + s + 'TablesHeader .count').textContent)"


def lists(browser):
    server = Server()
    codes = ["open", "jawa", "premiere_ovs1"]
    for i in range(30):   # ten waiting, twenty playing
        players = ["player%d" % i] if i < 10 else ["player%d" % i, "Obi Wan" if i % 5 == 0 else "rival%d" % i]
        server.tables.append(table(i, "WAITING" if i < 10 else "PLAYING", codes[i % 3], players, 60 - i, watchable="true" if i % 2 else "false"))
    server.tables.append(table("mine", "WAITING", "ewok", ["me"], 1, playing="true"))
    server.tables.append(table("invited", "WAITING", "classic", ["friend"], 2, isInviteOnly="true", invitedYou="true"))
    server.tables.append(table("closed", "WAITING", "open", ["stranger"], 90, isInviteOnly="true"))
    server.tables += [table("f%d" % i, "FINISHED", "open", ["old%d" % i, "<b>x</b>"], 0, winner="old%d" % i) for i in range(45)]
    page = open_page(browser, server, "hall.html")
    rows = lambda section: page.evaluate(ROWS, section)
    page.evaluate("() => { const h = document.querySelector('#finishedTablesHeader'); if (h.getAttribute('aria-expanded') !== 'true') h.click(); }")
    page.wait_for_timeout(500)
    check("my table and my invitation are in a list of their own, on top", (rows("yourTables"), page.locator("#yourTablesHeader").inner_text()) == (["mine", "invited"], "Your tables (2)"), rows("yourTables"))
    check("the others by the longest wait", rows("waitingTables")[:3] == ["closed", "0", "1"], rows("waitingTables"))
    check("without a filter the headers count everything else", page.evaluate(COUNTS) == ["(11)", "(20)", "(45)"], page.evaluate(COUNTS))
    check("the last 20 finished tables, newest first", rows("finishedTables") == ["f%d" % i for i in range(44, 24, -1)], rows("finishedTables"))
    picture(page, "lists-1280")
    page.locator(".hall-finished-more").click()
    check("show more shows 20 more", len(rows("finishedTables")) == 40 and "5 older" in page.locator(".hall-finished-more").inner_text())
    asked = len(server.asked)

    page.locator("#hall-filter-format + .sp-button").click()
    page.locator(".sp-search").fill("ovs1")
    page.keyboard.press("Enter")
    expected = [str(i) for i in range(30) if i % 3 == 2]
    check("a format shows only its tables, and mine", (rows("yourTables"), rows("waitingTables"), rows("playingTables")) == (["mine", "invited"], [i for i in expected if int(i) < 10], [i for i in expected if int(i) >= 10]), (rows("waitingTables"), rows("playingTables")))
    check("the headers and the bar say how many of how many", (page.evaluate(COUNTS), page.locator(".hall-filter-count").inner_text()) == (["(3 of 11)", "(7 of 20)", "(0 of 45)"], "10 of 76 tables shown"),
          (page.evaluate(COUNTS), page.locator(".hall-filter-count").inner_text()))
    page.locator("#hall-filter-player").fill("obi")
    check("format and player together", rows("playingTables") == ["20"], rows("playingTables"))
    picture(page, "lists-filtered-1280")
    page.locator(".hall-filter-clear").click()
    page.locator("#hall-filter-status").select_option("open")
    check("open seat: no closed table, nothing playing", rows("waitingTables") == [str(i) for i in range(10)] and rows("playingTables") == [] and "No table here fits" in page.locator("#playingTablesContent .hall-none").inner_text(), rows("waitingTables"))
    page.locator("#hall-filter-status").select_option("watch")
    check("can be watched", rows("playingTables") == [str(i) for i in range(11, 30, 2)], rows("playingTables"))
    page.locator("#hall-filter-status").select_option("")
    page.locator("#hall-filter-text").fill("<b>x")
    check("the free text finds any words of a row", rows("waitingTables") == [] and page.evaluate(COUNTS)[2] == "(45 of 45)", page.evaluate(COUNTS))
    page.locator("#hall-filter-text").fill("")
    for sort, first in (("newest", "9"), ("format", "1"), ("players", "0")):
        page.locator("#hall-filter-sort").select_option(sort)
        check("sorted by " + sort, rows("waitingTables")[0] == first, rows("waitingTables"))
    page.locator("#hall-filter-format + .sp-button").click()
    page.locator(".sp-search").fill("jawa")
    page.keyboard.press("Enter")
    page.wait_for_timeout(1800)
    new = [r[:2] for r in server.asked[asked:]]
    check("filtering asks the server for nothing but the saved settings", {r[1] for r in new} == {"/playerStats/gameSettings"}, new)
    check("the filter is saved on the account", server.saved.get("picker|hall") == {"format": "jawa", "sort": "players"}, server.saved)

    # the hall goes on while the filter stands
    button = page.locator("tr.table1 button")
    button.focus()
    page.held.pop(0).fulfill(content_type="text/xml", body=xml("hall", {"channelNumber": 2, "serverTimeMs": NOW}, table("new1", "WAITING", "open", ["aa"], 0) + table("new2", "WAITING", "jawa", ["aa"], 0)
        + table("mine", "PLAYING", "ewok", ["me", "zz"], 0, "update", playing="true", leavingCosts="game") + xml("table", {"action": "remove", "id": "4"})))
    page.wait_for_timeout(600)
    check("new, moved and removed tables", (rows("yourTables"), rows("waitingTables")) == (["mine", "invited"], ["new2", "1", "7"]), (rows("yourTables"), rows("waitingTables")))
    check("the keyboard stays on its button", page.evaluate("() => !!document.activeElement.closest('tr.table1')"))
    page.locator("tr.tablemine .hall-leave-game").click()
    asked = page.locator(".ui-dialog:visible")
    check("leaving a game says first what it costs", "your opponent wins" in asked.inner_text(), asked.inner_text())
    picture(page, "lists-leave-1280")
    asked.locator("button", has_text="Keep playing").click()
    check("and nothing was sent", not [r for r in server.asked if r[1].endswith("/leaveGame")])
    page.locator("tr.tablemine .hall-leave-game").click()
    page.locator(".ui-dialog:visible button", has_text="Leave game").click()
    page.wait_for_timeout(300)
    check("the game is left", [r[:2] for r in server.asked if r[1].endswith("/leaveGame")] == [("POST", "/hall/mine/leaveGame")] and page.locator(".ui-dialog:visible").count() == 0)
    page.held.pop(0).fulfill(content_type="text/xml", body=xml("hall", {"channelNumber": 3, "serverTimeMs": NOW}, table("mine", "FINISHED", "ewok", ["me", "zz"], 0, "update", playing="true", winner="zz")
        + xml("table", {"action": "remove", "id": "invited"})))
    page.wait_for_timeout(600)
    check("with nothing of mine left the list is gone", not page.locator("#yourTables").is_visible() and "mine" not in rows("yourTables"))
    check("no script errors in the lists", not page.errors, page.errors)
    close(page)

    page = open_page(browser, server, "hall.html", 390, 780)
    check("the filter is there in another browser", page.evaluate(ROWS, "waitingTables") == ["1", "4", "7"] and page.evaluate(ROWS, "yourTables") == ["mine", "invited"], page.evaluate(ROWS, "waitingTables"))
    check("a phone says that a filter is on", "(on)" in page.locator(".hall-filter-toggle").inner_text())
    picture(page, "lists-390")
    page.locator(".hall-filter-toggle").click()
    picture(page, "lists-open-390")
    check("nothing is wider than the phone", page.evaluate("() => document.scrollingElement.scrollWidth") <= 390)
    check("no script errors on the phone", not page.errors, page.errors)
    close(page)


def decks(browser):
    server = Server()
    server.mine = [{"name": "%s %d" % (("Speeders", "Hunt Down", "Racing")[i % 3], i), "side": "dark" if i % 2 else "light", "legal": ["open"] if i % 4 == 0 else ["open", "jawa", "anything_goes"],
                    "modified": 1796000000000 + i * 86400000 if i > 5 else 0, "tags": "Worlds 2027,Control" if i == 7 else ""} for i in range(66)]
    server.mine.append({"name": "<img src=x onerror=alert(1)>", "side": "dark", "tags": "<b>odd</b>"})
    server.library = [xml("darkDeck", {}, "Starter Dark"), xml("lightDeck", {}, "Starter Light")]
    server.saved["picker|decks"] = {"jawa": "library:Starter Light"}
    page = open_page(browser, server, "hall.html")
    play_form(page)
    page.wait_for_timeout(500)
    row = page.locator("#create-table-popup .play-form-deck-row:visible")
    check("one field for my decks and the library", row.count() == 1, row.count())
    button = row.locator(".sp-button")
    button.click()
    seen = page.evaluate(HEADINGS)
    check("legal decks first, by tag, then the others, then the library", seen == ["Legal in Anything Goes: <b>odd</b>", "Legal in Anything Goes: Control", "Legal in Anything Goes: Worlds 2027",
          "Legal in Anything Goes: no tag", "Other decks, not legal in Anything Goes", "Library decks"], seen)
    picture(page, "decks-1280")
    page.locator(".sp-search").fill("hun")
    seen = page.evaluate(LABELS)
    check("three letters narrow the list, legal decks still first", len(seen) == 22 and page.evaluate(HEADINGS)[0] == "Legal in Anything Goes" and all("Hunt" in s for s in seen), seen)
    page.locator(".sp-list").evaluate("(e) => e.scrollTop = 1e6")
    picture(page, "decks-search-1280")
    before = page.evaluate("() => hall.playerDeckSelect.val()")
    refused = page.locator(".sp-option[aria-disabled=true]").first
    check("a deck that is not legal says why", "59 cards" in refused.inner_text(), refused.inner_text())
    refused.click(force=True)
    check("and can't be picked or sent", (page.locator(".sp-popup").count(), page.evaluate("() => hall.playerDeckSelect.val()"),
          page.evaluate("() => hall.selectHasValue(hall.playerDeckSelect, 'Speeders 0') || hall.selectHasValue(hall.playerDeckSelect, 'Hunt Down 4')")) == (1, before, False))
    page.locator(".sp-search").fill("worlds")
    check("a tag finds its deck", page.evaluate(LABELS) == ["Hunt Down 7"], page.evaluate(LABELS))
    page.keyboard.press("Enter")
    page.wait_for_timeout(400)
    check("the last deck of the format is remembered", server.saved["picker|decks"].get("anything_goes") == "mine:Hunt Down 7", server.saved)

    fmt = page.locator("#create-table-popup .sp-button:visible").first
    def choose(code):
        fmt.click()
        page.locator(".sp-search").fill(code)
        page.keyboard.press("Enter")
        page.wait_for_timeout(500)
    choose("jawa")
    check("another format brings back its last deck, here one of the library", button.inner_text().startswith("Library: [LIGHT] Starter Light"), button.inner_text())
    picture(page, "decks-form-1280")
    picked = page.evaluate("() => hall.selectedDeckFromPair(hall.playerDeckSelect, hall.libraryDeckSelect)")
    check("which is what the form sends", (picked["name"], picked["sample"]) == ("Starter Light", "true"), picked)
    choose("anything goes")
    check("and back again", "Hunt Down 7" in button.inner_text(), button.inner_text())
    page.locator(".play-submit-button:visible").first.click()
    page.wait_for_timeout(300)
    made = [f for m, p, q, f in server.asked if (m, p) == ("POST", "/hall")][-1]
    check("the table is asked for with that deck", (made["deckName"], made["sampleDeck"], made["format"]) == ("Hunt Down 7", "false", "anything_goes"), made)
    check("no script errors with the decks", not page.errors, page.errors)
    close(page)

    page = open_page(browser, server, "hall.html")
    play_form(page, "playAiChoice")
    page.wait_for_timeout(500)
    rows = page.locator("#create-table-popup .play-form-deck-row:visible")
    check("a bot table has one field for each deck", [t.split("\n")[0] for t in rows.all_inner_texts()] == ["Bot's Deck", "Your Deck"], rows.all_inner_texts())
    rows.nth(0).locator(".sp-button").click()
    sides = page.evaluate("() => [...document.querySelectorAll('.sp-popup .sp-option:not([aria-disabled]) .sp-note')].map((e) => e.textContent.split(' ')[0])")
    check("the bot's decks are of the other side", set(sides) == {"Light"}, set(sides))
    page.keyboard.press("Escape")
    page.evaluate("() => { hall.showTournamentForm('constructed'); }")
    page.wait_for_timeout(700)
    rows = page.locator("#create-table-popup .play-form-deck-row:visible")
    check("a tournament has one field for each side", rows.count() == 2, rows.all_inner_texts())
    page.evaluate("() => hall.showLeaguePanel()")
    page.wait_for_timeout(500)
    check("a league table has one deck field", page.locator("#create-table-popup .play-form-deck-row:visible .sp-button").count() == 1)
    page.evaluate("() => { hall.showSabaccPanel(); hall.sabaccInfo = {decks: ['One', 'Two'], dealers: [{id: 'o', name: 'OzzelBot', variant: 'x'}]}; hall.fillSabaccDealers(); }")
    page.wait_for_timeout(500)
    page.locator(".sabacc-deck-row .sp-button:visible").first.click()
    page.locator(".sp-search").fill("two")
    page.keyboard.press("Enter")
    check("sabacc: picking one of my decks chooses that row", page.evaluate("() => [hall.sabaccDeckChoice, hall.sabaccYourSelect.val()].join()") == "own,Two", page.evaluate("() => [hall.sabaccDeckChoice, hall.sabaccYourSelect.val()].join()"))
    picture(page, "decks-sabacc-1280")
    check("no script errors with bots and tournaments", not page.errors, page.errors)
    close(page)

    server.tables = [table("t1", "WAITING", "open", ["host (DARK)"], 5)]
    server.saved["picker|decks"]["open light"] = "mine:Racing 8"
    page = open_page(browser, server, "hall.html", 390, 780)
    page.locator("tr.tablet1 button").click()
    page.wait_for_timeout(700)
    button = page.locator("#join-table-popup .play-form-deck-row:visible .sp-button").first
    check("joining: the last deck for this format and side", "Racing 8" in button.inner_text(), button.inner_text())
    button.click()
    picture(page, "decks-390")
    check("only the side that is needed", page.evaluate(HEADINGS)[0] == "Legal in Open" and not any("Dark" in t for t in page.locator(".sp-popup .sp-note").all_inner_texts()), page.evaluate(HEADINGS))
    page.locator(".sp-close").click()
    picture(page, "decks-join-390")
    check("no script errors when joining", not page.errors, page.errors)
    close(page)

    page = open_page(browser, server, "deckBuild.html")
    page.locator("#manageDecks button[title='Deck list'], #manageDecks #deckListBut").first.click()
    page.wait_for_timeout(500)
    page.locator("#myDeckWords").fill("racing 11")
    item = page.locator(".deckItem:visible")
    check("the deck builder's list can be searched", item.count() == 1, item.count())
    item.locator("button[title='Tags']").click()
    item.locator(".deckTagEdit input").fill("Teams, <i>new</i>")
    picture(page, "decks-tags-1280")
    page.keyboard.press("Enter")
    page.wait_for_timeout(300)
    check("tags are set there", item.locator(".deckTag").all_inner_texts() == ["Teams", "<i>new</i>"], item.inner_text())
    check("no script errors in the deck builder's list", not page.errors, page.errors)
    close(page)
    page = open_page(browser, server, "hall.html")
    play_form(page)
    page.locator("#create-table-popup .play-form-deck-row:visible .sp-button").click()
    check("and are in the picker of the hall", "Legal in Anything Goes: Teams" in page.evaluate(HEADINGS), page.evaluate(HEADINGS))
    close(page)


HELP = "() => [...document.querySelectorAll('.deck-help')].filter((e) => e.offsetParent && e.textContent).map((e) => [[...e.querySelectorAll('p')].map((p) => p.textContent).join(' '), [...e.querySelectorAll('button')].map((b) => b.textContent)])"


def deck_help(browser):
    """What a deck field says when it has no deck to offer, and the ways on from there."""
    server = Server()
    server.options, server.mine, server.failing = True, [], {}
    server.library = [xml("darkDeck", {}, "Classic Dark"), xml("darkDeck", {}, "Precon Dark Intro"), xml("lightDeck", {"deckSize": "40"}, "Open 40 card - Beginner"), xml("lightDeck", {}, "Classic Light")]
    page = open_page(browser, server, "hall.html")
    chosen = lambda: page.evaluate("() => { const d = hall.selectedDeckFromPair(hall.playerDeckSelect, hall.libraryDeckSelect); return d && [d.name, d.sample]; }")
    options = lambda: page.evaluate("() => [hall.supportedFormatsSelect.val(), hall.gameOptionsForm.values()]")
    set_option = lambda id, value: (page.evaluate("([id, value]) => hall.gameOptionsForm.rows[id].input.val(value).trigger('change')", [id, value]), page.wait_for_timeout(900))
    help = lambda: page.evaluate(HELP)
    press = lambda text: (page.locator(".deck-help button:visible", has_text=text).first.click(), page.wait_for_timeout(500))

    play_form(page)
    page.wait_for_timeout(500)
    check("no deck saved: says so, offers a starter deck of the library and the deck builder", help() == [["You have no saved decks yet.", ["Use “Precon Dark Intro” from the library", "Build or import a deck"]]], help())
    check("and chooses nothing by itself", chosen() is None, chosen())
    picture(page, "help-none-1280")
    set_option("timer", "blitz")
    press("Use “Precon")
    check("the starter deck is chosen, format and options stay", (chosen(), options()) == (["Precon Dark Intro", "true"], ["anything_goes", {"timer": "blitz"}]), (chosen(), options()))
    check("and the lines say which deck it is", "“Precon Dark Intro” from the library is chosen" in help()[0][0], help())

    press("Build or import")
    frame = page.frame_locator(".join-deck-editor iframe")
    frame.locator("#joinFixBar").wait_for()
    page.wait_for_timeout(1500)
    seen = frame.locator("#joinFixBar").inner_text()
    check("the deck builder opens over the form with an empty deck", "New deck for Anything Goes" in seen and "Import a deck file" in seen and "Save changes" not in [b.inner_text() for b in frame.locator("#joinFixBar button:visible").all()], seen)
    picture(page, "help-build-1280")
    frame.locator("#browseInputDeckInput").evaluate("(e) => { e.click = () => {}; }")
    frame.locator("button", has_text="Import a deck file").click()
    frame.locator("#browseInputDeckInput").set_input_files({"name": "My import.txt", "mimeType": "text/plain", "buffer": b"<deck><card blueprintId='1_168'/><card blueprintId='1_175'/></deck>"})
    page.wait_for_timeout(800)
    check("a file fills it without saving", frame.locator("#deckDiv .cardInDeck").count() == 2 and not any(p == "/deck" and m == "POST" for m, p, q, f in server.asked), frame.locator("#joinFixStatus").inner_text())
    names = []
    page.once("dialog", lambda d: (names.append(d.default_value), d.accept("My import")))
    server.mine = [{"name": "My import", "side": "dark"}]
    frame.locator("button", has_text="Save deck").click()
    page.wait_for_timeout(1200)
    saved = [f for m, p, q, f in server.asked if m == "POST" and p == "/deck"]
    check("Save deck asks for a name, starting with the file's", names == ["My import"] and len(saved) == 1 and saved[0].get("deckName") == "My import", (names, saved))
    check("back at the form the new deck is chosen, format and options as they were", (page.locator(".join-deck-editor:visible").count(), chosen(), options()) == (0, ["My import", "false"], ["anything_goes", {"timer": "blitz"}]), (chosen(), options()))
    check("and nothing more to say", help() == [], help())

    server.mine = [{"name": "Old " + s, "side": s, "legal": ["jawa"], "modified": 5} for s in ("dark", "light")]
    set_option("noShields", "true")
    check("an option that decides about decks asks for the lists again", json.loads([q for m, p, q, f in server.asked if p == "/deck/list"][-1]["gameOptions"]) == {"noShields": "true", "timer": "blitz"}, server.asked[-3:])
    seen = help()[0]
    check("decks that do not fit are not called missing", seen[0].startswith("None of your 2 decks is legal in Anything Goes with Shields: none. They are still saved") and "Edit “Old dark”" in seen[1], seen)
    check("nor in the field itself", page.evaluate("() => hall.playerDeckSelect.find('option').text()") == "None of your decks is legal here")
    picture(page, "help-illegal-1280")
    page.locator("#create-table-popup .play-form-deck-row:visible .sp-button").click()
    check("the list has them with the reason", "59 cards" in page.locator(".sp-option[aria-disabled=true]").first.inner_text())
    page.keyboard.press("Escape")

    asked = len(server.asked)
    set_option("deckSize", "101")
    check("a deck size out of range asks for no decks and says what is wrong", (len(server.asked), help()[0][0][:43], help()[0][1]) == (asked, "“Deck size” must be a whole number from 40 ", ["Open game options"]), (server.asked[asked:], help()))
    press("Open game options")
    check("and leads to the field", page.evaluate("() => document.activeElement.type") == "number")
    picture(page, "help-option-1280")
    set_option("deckSize", "80")
    check("a corrected one brings the lists back", [q for m, p, q, f in server.asked if p == "/deck/list"][-1]["format"] == "anything_goes@80" and "None of your" in help()[0][0], help())

    server.mine = [{"name": "Good", "side": "dark"}, {"name": "Better", "side": "dark"}]
    set_option("noShields", "false")
    page.evaluate("() => hall.playerDeckSelect.val('Better').trigger('change')")
    for status, words in ((0, "no connection to the server"), (500, "The server could not list the decks"), (400, "did not accept these settings")):
        server.failing = {"/deck/list": status}
        set_option("noShields", "true")
        check("a failed request (%s) says so and that the decks are safe" % status, words in help()[0][0] and "not affected" in help()[0][0] and help()[0][1] == ["Try again"], help())
        check("with none of the decks from before to choose (%s)" % status, chosen() is None, chosen())
        picture(page, "help-failed-1280")
        server.failing = {}
        press("Try again")
        check("Try again brings them back with the same choice (%s)" % status, (help(), chosen(), options()[1]["deckSize"]) == ([], ["Better", "false"], "80"), (help(), chosen(), options()))
        set_option("noShields", "false")
    server.failing = {"/deck/libraryList": 500}
    set_option("noShields", "true")
    check("without the library my own decks can be played", "library decks could not be loaded. Your own" in help()[0][0] and chosen() == ["Better", "false"], (help(), chosen()))
    server.failing, server.library, server.mine = {}, [], []
    press("Try again")
    check("a library with nothing for the format says so", "The library has no deck that is legal here." in help()[0][0] and help()[0][1] == ["Build or import a deck"], help())
    check("no script errors with the lines", not page.errors, page.errors)
    close(page)

    # a slow answer for settings that are not chosen any more, and the other kinds of tables
    server.library = [xml("darkDeck", {}, "Lib Dark")]
    server.mine = [{"name": "Good", "side": "dark"}]
    page = open_page(browser, server, "hall.html")
    play_form(page)
    page.wait_for_timeout(500)
    page.evaluate("""() => { const real = hall.comm.getDecks; window.late = []; hall.comm.getDecks = function (callback, ...more) { window.late.push(() => callback(new DOMParser().parseFromString('<decks><darkDeck>Late ' + more[1] + '</darkDeck></decks>', 'text/xml'))); };
        hall.supportedFormatsSelect.val('jawa').trigger('change'); hall.supportedFormatsSelect.val('open').trigger('change'); hall.comm.getDecks = real; late[1](); }""")
    page.wait_for_timeout(300)
    page.evaluate("() => late[0]()")
    page.wait_for_timeout(300)
    check("a late answer for another format changes nothing", chosen() == ["Late open", "false"] and help() == [], (chosen(), help()))
    page.evaluate("() => hall.showTournamentForm('constructed')")
    page.wait_for_timeout(700)
    check("a tournament says it for the side that is missing", [h[0] for h in help()] == ["You have no saved Light Side deck. The library has no Light Side deck that is legal here."], help())
    server.league = xml("league", {"name": "L", "code": "7"}, xml("serie", {"start": "20200101", "end": "20991231", "formatType": "jawa", "format": "Jawa", "options": "Deck: 80 cards", "collectionType": "default", "limited": "false"}))
    server.mine = [{"name": "Good", "side": "dark", "legal": ["open"]}]
    page.evaluate("() => { hall.showLeaguePanel(); }")
    page.wait_for_timeout(400)
    page.evaluate("() => { hall.leagueFormatSelect.append(new Option('My league', '7')); hall.leagueFormatSelect.val('7').trigger('change'); }")
    page.wait_for_timeout(600)
    check("a league table shows the league's rules", "Jawa" in page.locator(".league-table-rules").inner_text() and "80 cards" in page.locator(".league-table-rules").inner_text(), page.locator(".league-table-rules").inner_text())
    check("and which decks fit the league", "is not legal in My league. It is still saved" in help()[0][0] and "Use “Lib Dark” from the library" in help()[0][1], help())
    picture(page, "help-league-1280")
    server.failing = {"/league/7": 500}
    page.evaluate("() => hall.leagueFormatSelect.trigger('change')")
    page.wait_for_timeout(400)
    check("a league that can't be read lists no decks as if they fitted", "could not list the decks" in help()[0][0] and page.evaluate("() => hall.leagueDecksSelect.val() || ''") == "", help())
    server.failing = {}
    press("Try again")
    check("and can be tried again", "Use “Lib Dark” from the library" in help()[0][1], help())
    check("no script errors with other tables", not page.errors, page.errors)
    close(page)

    server.library = [xml("lightDeck", {}, "Starter Light")]
    server.tables = [table("t1", "WAITING", "open", ["host (DARK)"], 5)]
    server.mine = [{"name": "Only dark", "side": "dark"}]
    page = open_page(browser, server, "hall.html", 390, 780)
    help = lambda: page.evaluate(HELP)
    page.locator("tr.tablet1 button", has_text="Join").click()
    page.wait_for_timeout(700)
    check("joining: says which side is missing and which library deck stands in", "You have no saved Light Side deck. “Starter Light” from the library is chosen" in help()[0][0], help())
    check("nothing is wider than the phone", page.evaluate("() => document.querySelector('#join-table-popup .play-flow-panel').scrollWidth <= 390 && [...document.querySelectorAll('.deck-help button')].every((b) => b.getBoundingClientRect().right <= 390)"))
    picture(page, "help-join-390")
    server.failing = {"/deck/list": 404}
    page.evaluate("() => hall.reloadJoinDecks()")
    page.wait_for_timeout(400)
    check("a table that is gone can't be tried again", "not open any more" in help()[0][0] and help()[0][1] == [], help())
    server.failing = {}
    check("no script errors when joining without a deck", not page.errors, page.errors)
    close(page)


def first_game(browser):
    """What a new player meets on the way to a game against a bot (ticket 1885)."""
    server = Server()
    server.options, server.mine = True, []
    server.OPTIONS = (("sameSide", "BOOLEAN", "Deck: same side allowed", "true", {}, ()),)
    server.library = [xml("darkDeck", {}, "Beginner Dark"), xml("darkDeck", {}, "Beginner Jabba"), xml("lightDeck", {}, "Beginner Light")]
    page = open_page(browser, server, "hall.html")
    check("who has games in the history gets no first steps", page.locator("#firstGame:visible").count() == 0)
    play_form(page, "playAiChoice")
    page.wait_for_timeout(700)
    offered = lambda: [b for b in (page.evaluate(HELP) or [["", [""]]])[0][1] if "library" in b]
    check("against a Dark Side bot a Light Side deck is offered", (page.evaluate("() => hall.botLibraryDeckSelect.val()"), offered()) == ("Beginner Dark", ["Use “Beginner Light” from the library"]), offered())
    page.evaluate("() => hall.botLibraryDeckSelect.val('Beginner Light').trigger('change')")
    page.wait_for_timeout(300)
    check("and the other way round, when the bot gets another deck", offered() == ["Use “Beginner Dark” from the library"], offered())
    page.evaluate("() => deliveryService($.parseXML(\"<delivery><collectionType name='My cards'><pack blueprintId='(S)x' count='1'/></collectionType></delivery>\"))")
    page.wait_for_timeout(1300)
    news = page.locator(".ui-dialog:visible", has_text="New items")
    check("new cards do not cover the form", news.count() == 0)
    page.evaluate("() => hall.playOverlay.hide()")
    page.wait_for_timeout(1300)
    check("they come when it is closed", news.count() == 1)
    check("no script errors on the way to the first game", not page.errors, page.errors)
    close(page)
    # Nothing in the history: the hall says where to begin, until the first game is played or it is closed
    server = Server()
    server.options, server.mine, server.history = True, [], 0
    page = open_page(browser, server, "hall.html")
    page.wait_for_selector("#firstGame:visible", timeout=5000)
    picture(page, "first-game")
    page.click("#first-game-button")
    page.wait_for_timeout(500)
    check("its button opens the form for a game against a bot", page.evaluate("() => hall.playMode") == "ai" and page.locator("#create-table-popup .play-flow-panel:visible").count() == 1)
    check("the window is called what its button is called", page.locator(".play-flow-title").inner_text() == "Play \u25b8 Bot", page.locator(".play-flow-title").inner_text())
    page.evaluate("() => hall.closePlayOverlay()")
    page.reload()
    page.wait_for_selector("#firstGame:visible", timeout=5000)
    server.history = 1
    page.reload()
    page.wait_for_timeout(1500)
    check("after the first game it is gone", page.locator("#firstGame:visible").count() == 0)
    check("no script errors with the first steps", not page.errors, page.errors)
    # Somebody who is not signed in is told what the hall is for, and gets back to it
    page.evaluate("() => { clearTimeout(hall.hallUpdateTimer); hall.hallErrorMap()['401'](); }")
    page.wait_for_timeout(300)
    window = page.locator(".ui-dialog:visible", has_text="Sign in to play")
    content = window.locator(".ui-dialog-content")
    check("without an account the hall offers to sign in", window.locator("button", has_text="Sign in").count() == 1 and "an account is free" in content.inner_text()
          and content.evaluate("(e) => e.scrollHeight <= e.clientHeight + 1"), window.all_inner_texts())
    picture(page, "sign-in")
    went = []
    page.on("framenavigated", lambda frame: went.append(frame.url))
    window.locator("button", has_text="Sign in").click()
    page.wait_for_timeout(1200)   # the stand-in server knows this player, so the sign-in page sends them on at once
    check("and signing in leads back to the hall", "index.html?return=" in went[0] and "/hall.html" in page.url, went)
    close(page)


def rules(browser):
    """The rules of a game: where each setting comes from, and the same view in the hall and the history."""
    server = Server()
    server.options, server.failing = True, {}
    server.saved["play|anything_goes"] = {"deckSize": "80"}
    server.tables = [table("t1", "WAITING", "open", ["host (DARK)"], 5, options="Deck: 80 cards")]
    page = open_page(browser, server, "hall.html")
    play_form(page)
    page.wait_for_timeout(600)
    status = lambda: page.locator(".play-options-status:visible").inner_text()
    origin = lambda id: page.evaluate("(id) => hall.gameOptionsForm.rows[id].from.text()", id)
    change = lambda id, value: (page.evaluate("([id, value]) => hall.gameOptionsForm.rows[id].input.val(value).trigger('change')", [id, value]), page.wait_for_timeout(700))
    check("saved settings are named as such before the table is made", status() == "1 custom option active, from your saved settings", status())
    change("timer", "blitz")
    check("and what is changed for this table", status() == "2 custom options active: 1 from your saved settings, 1 changed for this table", status())
    check("each option says where its value is from", (origin("deckSize"), origin("timer"), origin("noShields")) == ("From your saved settings (format default: 60)", "Changed for this table (format default: Default)", "Format default"), (origin("deckSize"), origin("timer")))
    page.locator(".play-options-trigger:visible").click()
    picture(page, "rules-options-1280")
    page.locator(".game-options-defaults-button:visible").click()
    check("format defaults for this table keep the saved settings", (status(), server.saved["play|anything_goes"]) == ("Using format defaults", {"deckSize": "80"}), (status(), server.saved))
    note = lambda: page.locator(".game-options-save-note:visible").inner_text()
    server.failing = {"/playerStats/gameSettings": 500}
    page.locator(".game-options-reset-button:visible").click()
    page.wait_for_timeout(400)
    check("saved settings that could not be cleared are not called cleared", "still there" in note(), note())
    change("noShields", "true")
    page.locator(".game-options-save-button:visible").click()
    page.wait_for_timeout(400)
    check("nor called saved on the account when they are not", "kept in this browser" in note(), note())
    server.failing = {}
    cookies = page.evaluate("() => document.cookie")
    check("the remembered timer is this player's own", "game-option-timer-me=" in cookies and "game-option-timer=" not in cookies, cookies)
    page.locator(".play-options-header button:visible").click()
    page.evaluate("() => hall.closePlayOverlay()")
    page.locator("tr.tablet1 .game-option-chips").click()
    page.wait_for_timeout(400)
    window = page.locator(".game-rules")
    text = window.inner_text()
    check("the chips of a table open all its rules, chosen ones first", text.index("Chosen for this game") < text.index("80") < text.index("Card pool") < text.index("As the format has it") and "<b>Card</b>" in text, text)
    picture(page, "rules-window-1280")
    page.keyboard.press("Escape")
    server.failing = {"/hall/rules": 404}
    page.locator("tr.tablet1 .game-option-chips").click()
    page.wait_for_timeout(300)
    check("a table that is gone says so", "not there any more" in page.locator(".game-rules-window").inner_text())
    server.failing = {}
    page.locator(".game-rules-window button").click()
    page.wait_for_timeout(300)
    check("and can be tried again", page.locator(".game-rules").count() == 1)
    page.keyboard.press("Escape")
    check("no script errors with the rules", not page.errors, page.errors)
    close(page)

    page = open_page(browser, server, "hall.html", 390, 780)
    page.locator("tr.tablet1 button", has_text="Join").click()
    page.wait_for_timeout(500)
    page.locator(".join-all-rules").click()
    page.wait_for_timeout(300)
    box = page.locator(".ui-dialog:visible").last.bounding_box()
    check("the join screen has them too, inside the phone's width", page.locator(".game-rules").count() == 1 and box["x"] >= 0 and box["x"] + box["width"] <= 390, box)
    check("in front of the join screen", page.evaluate("() => { const r = document.querySelector('.game-rules').getBoundingClientRect(); return !!document.elementFromPoint(r.left + 30, r.top + 10).closest('.game-rules-window'); }"))
    picture(page, "rules-join-390")
    close(page)

    page = open_page(browser, server, "hall.html")
    page.evaluate("() => { document.body.innerHTML = '<div id=h></div>'; window.h = new GameHistoryUI(hall.comm.url, {container: $('#h'), comm: hall.comm}); }")
    page.wait_for_timeout(600)
    page.locator(".gh-rules").first.click()
    page.wait_for_timeout(300)
    check("the history shows what a game was played with", "Deck size" in page.locator(".game-rules").inner_text())
    page.keyboard.press("Escape")
    page.locator(".gh-rules").nth(1).click()
    page.wait_for_timeout(300)
    check("and says when a recording has no rules", "were not saved" in page.locator(".game-rules").inner_text(), page.locator(".game-rules-window").inner_text())
    picture(page, "rules-history-1280")
    check("no script errors in the history", not page.errors, page.errors)
    close(page)


def options(browser):
    """The game options in groups: what is changed can be seen and reached, and what something else changed is said."""
    server = Server()
    server.options, server.failing = True, {}
    server.OPTIONS = (("deckSize", "INTEGER", "Deck: size", "60", {"min": 40, "max": 100}, ()), ("sameSide", "BOOLEAN", "Deck: same side allowed", "false", {}, ()),
                      ("noShields", "BOOLEAN", "Shields: none", "false", {}, ()), ("shieldsNoPlayLimit", "BOOLEAN", "Shields: no play limit", "false", {}, ()),
                      ("objectivesFromHand", "BOOLEAN", "Objectives: deploy from hand", "false", {}, ()), ("operativeRule", "BOOLEAN", "Rules: operative rule", "true", {}, ()),
                      ("telepathy", "CHOICE", "Rules: Projective Telepathy", "default", {}, (("default", "Format default"), ("printed", "Printed text"))),
                      ("new1", "CHOICE", "Newly added: first", "a", {}, (("a", "A"), ("b", "<b>B</b>"))), ("new2", "INTEGER", "Newly added: second", "", {"min": 0, "max": 9}, ()), ("odd", "BOOLEAN", "No area", "false", {}, ()))
    server.limits = {"jawa": {"deckSize": {"min": 60, "max": 60}, "sameSide": None, "shieldsNoPlayLimit": None}}
    server.scopes = {"telepathy": "CASUAL", "new2": "TOURNAMENT"}
    server.presets = xml("rulePreset", {"id": "early", "label": "Early rules", "format": "open", "help": "Only two rules."}, xml("value", {"id": "operativeRule", "value": "false"}) + xml("value", {"id": "telepathy", "value": "printed"}))
    server.mine = [{"name": "My dark deck", "side": "dark"}, {"name": "Light one", "side": "light"}]
    page = open_page(browser, server, "hall.html")
    play_form(page)
    page.wait_for_timeout(500)
    form = "hall.gameOptionsForm"
    groups = lambda: page.evaluate("() => [...document.querySelectorAll('.game-option-group')].filter((e) => e.offsetParent).map((e) => [e.open, ...[...e.querySelector('summary').children].map((c) => c.textContent)])")
    change = lambda id, value: (page.evaluate("([id, value]) => %s.rows[id].input.val(value).trigger('change')" % form, [id, value]), page.wait_for_timeout(600))
    pick = lambda code: (page.evaluate("(code) => hall.supportedFormatsSelect.val(code).trigger('change')", code), page.wait_for_timeout(500))
    notice = lambda: page.locator(".game-options-notice").first.inner_text() if page.locator(".game-options-notice:visible").count() else ""
    values = lambda: page.evaluate("() => %s.values()" % form)
    pick("open")
    page.locator(".play-options-trigger:visible").click()
    check("options of one area are a closed group that names them, new ones too", groups() == [[False, "Deck", "size, same side allowed"], [False, "Shields", "none, no play limit"], [False, "Rules", "operative rule, Projective Telepathy"], [False, "Newly added", "first"]], groups())
    check("an area with one option, or none, is a plain row", page.evaluate("() => ['objectivesFromHand', 'odd'].every((id) => %s.rows[id].row.is(':visible'))" % form))
    check("each field is described by its help", page.evaluate("() => { const i = %s.rows.deckSize.input; return i.attr('aria-describedby').split(' ').map((id) => document.getElementById(id).textContent)[0]; }" % form).startswith("What Deck: size does."))
    page.locator(".game-option-group summary:visible").first.focus()
    page.keyboard.press("Enter")
    check("the keyboard opens a group", groups()[0][0] is True, groups())
    page.keyboard.press("Enter")
    change("deckSize", "80"), change("noShields", "true"), change("new1", "b")
    check("closed groups count what is changed", [g[2] for g in groups()] == ["1 changed", "1 changed", "operative rule, Projective Telepathy", "1 changed"], groups())
    picture(page, "options-1280")
    page.locator(".play-options-header button:visible").click()
    page.locator(".play-options-summary button", has_text="Shields: none").click()
    check("a chip of the form leads to its option", groups()[1][0] is True and page.evaluate("() => document.activeElement === %s.rows.noShields.input[0]" % form), groups())
    check("texts of the server are only text", page.locator(".play-options-summary", has_text="<b>B</b>").count() == 1)

    page.locator(".play-options-header button:visible").click()
    pick("jawa")
    check("another format starts with its own settings, and says so", values() == {} and notice().startswith("Your changes for Open are not used in Jawa: Shields: none, Newly added: first: <b>B</b>. Jawa can't have Deck: size: 80."), (values(), notice()))
    picture(page, "options-format-1280")
    page.locator(".game-options-notice button:visible").click()
    page.wait_for_timeout(500)
    check("one press brings back those that fit", values() == {"noShields": "true", "new1": "b"} and notice().startswith("These are used here too"), (values(), notice()))
    check("and the decks are asked for with them", json.loads([q for m, p, q, f in server.asked if p == "/deck/list"][-1]["gameOptions"]) == values(), server.asked[-2:])
    page.locator(".play-options-trigger:visible").click()
    check("what the format does not have is not there", groups()[0] == [False, "Deck", "size"] and groups()[1][-1] == "none", groups())
    page.evaluate("() => %s.applyPreset('early')" % form)
    page.wait_for_timeout(500)
    check("a preset says what it set, and which changes ended", notice().startswith("The preset Early rules chose the format Open in place of Jawa, and set Rules: operative rule: Off, Rules: Projective Telepathy: Printed text. Your other changes are not used now: Shields: none"), notice())
    check("with its limits beside it", "Only two rules." in page.locator(".game-rule-presets:visible").inner_text())
    page.locator(".game-options-defaults-button:visible").click()
    check("format defaults take the notice away", (values(), notice()) == ({}, ""), (values(), notice()))

    page.locator(".play-options-header button:visible").click()
    change("noShields", "true"), change("deckSize", "101")
    page.locator(".play-submit-button:visible").first.click()
    page.wait_for_timeout(300)
    check("a wrong value opens its group, has the keyboard and says what is wrong; the others stay", groups()[0][0] is True and page.evaluate("() => { const r = %s.rows; return document.activeElement === r.deckSize.input[0] && r.deckSize.input.attr('aria-invalid') === 'true' && /40 to 100/.test(r.deckSize.from.text()) && r.noShields.input.val() === 'true'; }" % form), groups())
    check("and no table is made", not any(m == "POST" and p == "/hall" for m, p, q, f in server.asked))
    picture(page, "options-wrong-1280")
    change("deckSize", "60")
    server.failing = {"/hall": 500}
    page.locator(".play-submit-button:visible").first.dblclick()
    page.wait_for_timeout(500)
    check("a refusal is said and keeps the choices", page.locator(".play-form-result.result-error:visible").count() == 1 and values() == {"noShields": "true"}, values())
    server.failing = {}
    page.wait_for_timeout(2200)
    page.locator(".play-submit-button:visible").first.dblclick()
    page.wait_for_timeout(500)
    made = [f for m, p, q, f in server.asked if m == "POST" and p == "/hall"]
    check("pressing twice makes one table, with exactly the changed options", len(made) == 1 and json.loads(made[0]["gameOptions"]) == {"noShields": "true"}, made)
    page.evaluate("() => { if (!hall.playOverlay.is(':visible')) { hall.playButton.click(); hall.playCasualChoice.click(); } }")
    page.wait_for_timeout(500)
    page.evaluate("() => { hall.playerDeckSelect.append($('<option value=Big data-side=dark data-deck-size=80>Big</option>')).val('Big').trigger('change'); }")
    page.wait_for_timeout(500)
    check("a deck of another size says that it changed the deck size", values().get("deckSize") == "80" and notice() == "“Big” has 80 cards, so every deck at this table must have 80 now, not 60.", (values(), notice()))
    check("no script errors with the options", not page.errors, page.errors)
    close(page)

    page = open_page(browser, server, "hall.html")
    play_form(page, "playAiChoice")
    page.wait_for_timeout(400)
    check("a bot table has only its options", page.evaluate("() => ['telepathy', 'new2'].map((id) => %s.rows[id].input.prop('disabled')).join()" % form) == "true,true")
    page.evaluate("() => hall.showTournamentForm('constructed')")
    page.wait_for_timeout(500)
    page.evaluate("() => { const r = hall.tournamentOptionsForm.rows; r.new2.input.val('12').trigger('change'); }")
    page.wait_for_timeout(600)
    page.evaluate("() => hall.submitCreateTournament()")
    page.wait_for_timeout(200)
    check("a tournament has the groups too and leads to a wrong value", page.evaluate("() => document.activeElement === hall.tournamentOptionsForm.rows.new2.input[0]"))
    picture(page, "options-tournament-1280")
    page.evaluate("() => { const f = hall.tournamentOptionsForm; f.refresh(f.formatOption, 'LEAGUE', true, 'Deck: 80 cards'); }")
    check("a locked form shows the league's options, no fields, and sends nothing", page.evaluate("() => { const f = hall.tournamentOptionsForm; return [JSON.stringify(f.values()), f.container.find('.game-option-group:visible, input:visible').length, f.lockedNote.text()]; }") == ["{}", 0, "Game options are set by the league: Deck: 80 cards"])
    check("no script errors with bots, tournaments and leagues", not page.errors, page.errors)
    close(page)

    page = open_page(browser, server, "hall.html", 390, 780)
    play_form(page)
    page.wait_for_timeout(500)
    page.locator(".play-options-trigger:visible").tap()
    page.locator(".game-option-group summary:visible").first.tap()
    page.wait_for_timeout(200)
    boxes = page.evaluate("() => [...document.querySelectorAll('.game-option-group:not([hidden]) summary, .game-option-group[open] select, .game-option-group[open] input')].filter((e) => e.offsetParent).map((e) => e.getBoundingClientRect()).map((r) => [r.left, r.right, r.height])")
    check("with a finger on a phone: groups open and nothing is cut off", groups()[0][0] is True and all(l >= 0 and r <= 390 for l, r, h in boxes) and all(h >= 40 for l, r, h in boxes[:1]), (groups(), boxes))
    picture(page, "options-390")
    check("no script errors on the phone with the options", not page.errors, page.errors)
    close(page)


def beside_the_hall(browser):
    """Pages that are open beside the hall: a rematch opens once, and a help page or a game does not become a second hall."""
    server = Server()
    page = open_page(browser, server, "hall.html")
    page.evaluate("() => { window.opened = []; hall.openStartedGame = (id) => opened.push(id); }")
    note = lambda text: page.evaluate("(text) => text ? localStorage.setItem('gemp.rematch', JSON.stringify(text)) : localStorage.removeItem('gemp.rematch')", text)
    start = lambda game: page.evaluate("(game) => hall.openUnlessRematch(game)", game)
    opened = lambda: page.evaluate("() => opened")
    note(None)
    start("g1")
    check("a game that starts is opened by the hall", opened() == ["g1"], opened())
    note({"at": page.evaluate("() => Date.now()"), "gameId": None})
    start("g2")
    page.wait_for_timeout(700)
    check("while a rematch is asked for on the page of the last game, the hall waits for that page", opened() == ["g1"], opened())
    note({"at": page.evaluate("() => Date.now()"), "gameId": "g2"})
    page.wait_for_timeout(6500)
    check("which went there: it is not opened again", opened() == ["g1"], opened())
    note({"at": page.evaluate("() => Date.now()"), "gameId": None})
    start("g3")
    page.wait_for_timeout(7000)
    check("another game than the rematch is opened after a moment", opened() == ["g1", "g3"], opened())
    note({"at": page.evaluate("() => Date.now() - 60000"), "gameId": None})
    start("g4")
    check("an old wish holds nothing up", opened() == ["g1", "g3", "g4"], opened())
    side = page.evaluate("""() => { const select = $("<select><option></option><option value='Beginner Dark' data-side='dark'></option><option value='Beginner Light' data-side='light'></option></select>")[0];
        return [null, "dark", "light"].map((side) => DeckHelp.starter(select, side).value); }""")
    check("the starter deck to join with is of the other side where there is one", side == ["Beginner Dark", "Beginner Dark", "Beginner Light"], side)
    # back from a game: the hall that opened its window is still there
    page.context.route("**/game.html*", lambda route: route.fulfill(content_type="text/html", body="<html></html>"))
    with page.expect_popup() as popup:
        page.evaluate("() => { window.open('game.html?gameId=g1', '_blank'); }")
    game = popup.value
    game.wait_for_load_state()
    game.add_script_tag(path=os.path.join(WEB, "js/gemp-016/playPaths.js"))
    game.add_script_tag(path=os.path.join(WEB, "js/gemp-016/common.js"))
    with game.expect_event("close", timeout=5000):
        game.evaluate("() => { setTimeout(goToHall, 50); }")
    check("the way back from a game closes its window when the hall is still open", game.is_closed() and "/hall.html" in page.url, page.url)
    close(page)
    # what a format is, in a page of its own
    for width in (1280, 390):
        server = Server()
        page = open_page(browser, server, "formats.html?format=ewok", width, 780)
        page.wait_for_selector("#format-ewok .fd-body dl")
        wide = page.evaluate("() => [document.documentElement.scrollWidth, window.innerWidth]")
        check(f"{width}: a format in a page of its own, which is no second hall", wide[0] <= wide[1] + 1 and not [a for a in server.asked if a[1] in ("/hall", "/hall/update") or a[1].startswith("/chat")] and not page.errors, [wide, page.errors])
        page.evaluate("() => { location.hash = '#help/formats?compare=ewok&with=jawa'; }")
        page.wait_for_timeout(500)
        check(f"{width}: and two of them compared", "What differs" in page.locator(".fd-compare").inner_text(), page.locator(".fd-compare").inner_text()[:200])
        picture(page, f"formats-page-{width}")
        close(page)


def format_definitions(browser):
    server = Server()
    page = open_page(browser, server, "hall.html#help/formats")
    page.wait_for_selector(".fd-format")
    shown = "() => [...document.querySelectorAll('.fd-format')].map((e) => e.id.replace('format-', ''))"
    check("every format is there", sorted(page.evaluate(shown)) == sorted(f["code"] for f in DEFINITIONS["formats"]), len(page.evaluate(shown)))
    picture(page, "definitions-1280")
    page.locator("#fd-search").fill("ovs1")
    check("a format is found by name", page.evaluate(shown)[0] == "premiere_ovs1", page.evaluate(shown))
    ewok = next(f for f in DEFINITIONS["formats"] if f["code"] == "ewok")
    name = next(n for n in CARDS if any(a["code"] == "ewok" and a["status"] == "banned" for a in CARDS[n]["formats"]))
    page.locator("#fd-search").fill(name)
    page.wait_for_selector(".fd-card-name")
    page.locator(".fd-card-name", has_text=re.compile("^" + re.escape(name) + "$")).click()
    page.wait_for_selector(".fd-answers")
    page.locator(".fd-answer-banned").click()
    banned = [a["code"] for a in CARDS[name]["formats"] if a["status"] == "banned"]
    check("a card shows the formats that ban it, as the server said", sorted(page.evaluate(shown)) == sorted(banned), page.evaluate(shown))
    check("with the server's reason", "Banned" in page.locator("#format-ewok .fd-said").inner_text(), page.locator("#format-ewok").inner_text())
    page.locator("#format-ewok .fd-toggle").click()
    marked = page.locator("#format-ewok .fd-found")
    check("the card is marked in the list", not any(DEFINITIONS["cards"][i]["name"] == name for i in ewok["banned"]) or marked.count() > 0, marked.count())
    page.locator("#format-ewok").scroll_into_view_if_needed()
    picture(page, "definitions-card-1280")
    listed = page.locator("#format-ewok .fd-card").first
    title = listed.inner_text()
    listed.click()
    page.wait_for_selector(".card-detail h3")
    page.wait_for_timeout(1000)
    picture(page, "definitions-panel-1280")
    check("a card opens the card panel", any(p == "/deck/cardDetails" for m, p, q, f in server.asked) and page.locator(".card-info-detailed").is_visible(), title)
    page.keyboard.press("Escape")
    link = page.evaluate("() => location.hash")
    check("the address leads back here", link == "#format-ewok", link)
    check("no script errors in the definitions", not page.errors, page.errors)
    close(page)

    page = open_page(browser, server, "hall.html#format-ewok", 390, 780)
    page.wait_for_selector("#format-ewok .fd-body dl")
    page.wait_for_timeout(800)
    top = page.locator("#format-ewok").bounding_box()["y"]
    check("a link opens and scrolls to its format, on a phone", 0 <= top < 400, top)
    check("all its banned cards are listed", page.locator("#format-ewok .fd-card").count() == len(ewok["banned"]), page.locator("#format-ewok .fd-card").count())
    check("nothing is wider than the phone", page.evaluate("() => document.scrollingElement.scrollWidth") <= 390)
    picture(page, "definitions-390")
    wide = page.locator("#formats").bounding_box()["width"]
    check("the page has the width of the phone", wide > 330, wide)
    page.locator("#format-ewok .fd-facts button", has_text="Compare").click()
    page.wait_for_selector(".fd-difference:not(.fd-difference-head)")
    picture(page, "definitions-compare-390")
    check("the comparison fits the phone", page.evaluate("() => document.scrollingElement.scrollWidth") <= 390)
    page.evaluate("() => { location.hash = '#help/howtoplay'; }")
    page.wait_for_timeout(500)
    check("the other Help pages fit too", page.evaluate("() => document.scrollingElement.scrollWidth") <= 390 and page.locator("#help-howtoplay .article").bounding_box()["width"] < 390)
    page.evaluate("() => { location.hash = '#format-jawa'; }")
    page.wait_for_selector("#format-jawa .fd-body dl")
    page.locator(".fd-pictures input").check()
    page.wait_for_timeout(1500)
    page.locator("#format-jawa .fd-cards").scroll_into_view_if_needed()
    page.wait_for_timeout(1500)
    picture(page, "definitions-pictures-390")
    page.evaluate("(name) => { location.hash = '#help/formats?card=' + encodeURIComponent(name); }", name)
    page.wait_for_selector(".fd-answers")
    check("a link can ask about a card", page.locator(".fd-about h2").inner_text() == name)
    picture(page, "definitions-card-390")
    check("no script errors on the phone", not page.errors, page.errors)
    close(page)

    page = open_page(browser, server, "hall.html#help/formats?compare=ewok&with=jawa")
    page.wait_for_selector(".fd-difference:not(.fd-difference-head)")
    text = page.locator(".fd-compare").inner_text()
    of = {f["code"]: f for f in DEFINITIONS["formats"]}
    check("a link compares two formats", "Ewok" in text and "Jawa" in text and "Banned only here" in text and page.locator(".fd-difference").count() > 1, text[:300])
    wrong = page.evaluate("""(all) => { const byCode = {}, wrong = []; all.formats.forEach((f) => byCode[f.code] = f);
        for (const a of all.formats) for (const b of all.formats) { const rows = FormatDefinitionsPage.differences(a, b, (id) => all.cards[id].name), key = (f) => JSON.stringify([f.sets, f.banned, f.restricted, f.alsoValid, f.bannedIcons, f.bannedRarities, f.rules, f.texts, f.minDeckSize, f.maxDeckSize, f.gameTimer].map((x) => Array.isArray(x) ? [...x].sort() : x));
            if ((rows.length === 0) !== (key(a) === key(b))) wrong.push(a.code + ' ' + b.code); } return wrong; }""", DEFINITIONS)
    check("no two formats are said to be the same that are not, nor the other way", not wrong, wrong[:5])
    picture(page, "definitions-compare-1280")
    page.locator(".fd-compare .sp-button").last.click()
    page.locator(".sp-search").fill("classic")
    page.keyboard.press("Enter")
    page.wait_for_timeout(300)
    check("another one is chosen there, which is no use of the format", "with=classic" in page.evaluate("() => location.hash") and "recent" not in server.saved.get("picker|formats", {}), (page.evaluate("() => location.hash"), server.saved))
    page.evaluate("() => { location.hash = '#format-open40card'; }")
    page.wait_for_timeout(500)
    check("a link with an older code opens the format it means now, and says so", page.locator("#format-open .fd-body dl").count() == 1 and "is now Open" in page.locator(".fd-status").inner_text(), page.locator(".fd-status").inner_text())
    page.evaluate("() => { location.hash = '#format-nothing_like_this'; }")
    page.wait_for_timeout(300)
    check("an unknown one says so", "no format with this link" in page.locator(".fd-status").inner_text())
    check("no script errors while comparing", not page.errors, page.errors)
    close(page)

    page = open_page(browser, server, "hall.html")
    play_form(page)
    page.locator("#create-table-popup .sp-button:visible").first.click()
    check("the format picker links to the wiki", page.locator(".sp-foot a").first.get_attribute("href") == "https://wiki.swccg.com/Anything_Goes", page.locator(".sp-foot").inner_html())
    picture(page, "definitions-picker-1280")
    close(page)


if __name__ == "__main__":
    with sync_playwright() as playwright:
        chromium = launch(playwright)
        for name, part in (("formats", formats), ("finding", finding), ("lists", lists), ("decks", decks), ("help", deck_help), ("first", first_game), ("rules", rules), ("options", options), ("definitions", format_definitions), ("beside", beside_the_hall)):
            if not ONLY or name in ONLY:
                part(chromium)
        chromium.close()
    sys.exit(1 if check.failed else 0)
