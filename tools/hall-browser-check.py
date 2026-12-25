#!/usr/bin/env python3
"""Browser checks of the lists and pickers of the Game Hall and the deck builder. Needs Python Playwright; no server.

    tools/hall-browser-check.py [folder for pictures]

Opens this checkout's hall.html and deckBuild.html with a stand-in server that has made-up tables, decks and formats
(the formats are those of swccgFormats.json) and one account whose saved settings every page shares.
"""
import json, mimetypes, os, re, sys, urllib.parse
from xml.sax.saxutils import escape, quoteattr
from playwright.sync_api import sync_playwright

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../src/")
WEB = ROOT + "gemp-swccg-async/src/main/web"
FORMATS = json.load(open(ROOT + "gemp-swccg-server/src/main/resources/swccgFormats.json", encoding="utf-8"))
OUT = sys.argv[1] if len(sys.argv) > 1 else None
CATALOG = [{k: f[k] for k in ("code", "name", "family", "description", "wiki") if k in f} for f in FORMATS]


def xml(tag, attributes, text=""):
    return "<%s%s>%s</%s>" % (tag, "".join(" %s=%s" % (k, quoteattr(str(v))) for k, v in attributes.items()), text, tag)


class Server:
    """What the server would answer; self.saved is what the account has stored, self.asked every request."""

    def __init__(self):
        self.saved, self.asked = {}, []

    def hall(self):
        formats = "".join(xml("format", {"type": f["code"], "minDeckSize": 60, "maxDeckSize": 60}, escape(f["name"])) for f in FORMATS if f.get("hall", True))
        return xml("hall", {"channelNumber": 1, "privateGamesEnabledBoolean": "true", "aiTablesEnabledBoolean": "true", "serverTimeMs": 1798000000000}, formats)

    def answer(self, method, path, query, form):
        self.asked.append((method, path, query, form))
        if path == "/playerStats/gameSettings":
            if method == "POST":
                self.saved[form["form"] + "|" + form["format"]] = json.loads(form["options"])
                return "application/json", form["options"]
            return "application/json", json.dumps(self.saved)
        if path == "/hall/formats/json":
            return "application/json", json.dumps(CATALOG)
        if path == "/playerStats/playerInfo":
            return "application/json", json.dumps({"name": "me", "type": "al"})
        if path == "/hall" and method == "GET":
            return "text/xml", self.hall()
        if path == "/deck/stats":
            return "text/html", "<div></div>"
        if path == "/collection/default" or path.startswith("/collection/"):
            return "text/xml", "<collection count='0'/>"
        if path in ("/deck/list", "/deck/libraryList"):
            return "text/xml", "<decks><darkDeck>My dark deck</darkDeck></decks>" if path == "/deck/list" else "<decks/>"
        if path == "/league":
            return "text/xml", "<leagues/>"
        return "text/xml", "<ok/>"


def open_page(browser, server, url, width=1280, height=900, missing=None):
    page = browser.new_page(viewport={"width": width, "height": height}, has_touch=width < 700)
    page.errors, page.held = [], []
    page.on("pageerror", lambda e: page.errors.append(str(e)[:300]))
    page.on("console", lambda m: page.errors.append(m.text[:300]) if m.type == "error" and not re.search("Failed to load resource|Permissions policy", m.text) else None)

    def answer(route):
        request = route.request
        u = urllib.parse.urlparse(request.url)
        path = urllib.parse.unquote(u.path)
        if "/gemp-swccg-server" in path:
            path = path.split("/gemp-swccg-server", 1)[1]
            if request.method == "POST" and path == "/hall/update":
                return page.held.append(route)   # the long poll: nothing new until the check says so
            form = dict(urllib.parse.parse_qsl(request.post_data or "", keep_blank_values=True)) if request.method == "POST" else {}
            kind, body = server.answer(request.method, path, dict(urllib.parse.parse_qsl(u.query)), form)
            return route.fulfill(body=body, content_type=kind)
        local = os.path.join(WEB, path[len("/gemp-swccg/"):]) if path.startswith("/gemp-swccg/") else ""
        if os.path.isfile(local) and not (missing and re.search(missing, local)):
            return route.fulfill(path=local, content_type=(mimetypes.guess_type(local)[0] or "text/plain") + ("; charset=utf-8" if re.search(r"\.(js|css|html)$", local) else ""))
        route.fulfill(status=404, body="")

    page.route("**/*", answer)
    page.goto("http://page.test/gemp-swccg/" + url)
    page.wait_for_function("() => window.hall ? hall.supportedFormatsInitialized : window.jQuery && $('#formatSelect').length", timeout=60000)
    page.wait_for_timeout(800)
    return page


def close(page):
    page.evaluate("() => { if (window.hall) hall.updateHall = () => {}; }")
    for route in page.held:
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
    check("families are the headings", page.evaluate(HEADINGS)[:2] == ["Current play", "Decipher-era"], page.evaluate(HEADINGS))
    picture(page, "formats-1280")
    for typed, first in (("vs1", "Premiere - Original VS1"), ("original 1", "Premiere - Original VS1"), ("ds2", "Premiere - Death Star II"), ("jabbas pal", None)):
        page.locator(".sp-search").fill(typed)
        seen = page.evaluate(LABELS)
        check("typing %r finds %s" % (typed, first or "Jabba's Palace"), seen[0] == first if first else any("Jabba" in s for s in seen), seen[:4])
    page.locator(".sp-search").fill("vs1")
    picture(page, "formats-search-1280")
    page.keyboard.press("ArrowDown")
    check("arrows move, screen readers follow", page.evaluate(ACTIVE) == "Premiere - Original VS10", page.evaluate(ACTIVE))
    page.keyboard.press("ArrowUp")
    page.keyboard.press("Tab")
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
    check("the last used format is remembered", server.saved["picker|formats"].get("recent") == "jawa", server.saved)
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
        check("the favorite and the last used are on top in " + name + ", in a new browser", (page.evaluate(HEADINGS)[:2], page.evaluate(LABELS)[:2]) == (["Favorites", "Last used"], ["Premiere - Original VS1", "Jawa"]),
              (page.evaluate(HEADINGS)[:2], page.evaluate(LABELS)[:2]))
        if url == "deckBuild.html":
            picture(page, "formats-deckbuilder-1280")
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
    check("League Admin has the same picker", "Sealed" in page.evaluate(HEADINGS), page.evaluate(HEADINGS))
    page.locator(".sp-search").fill("episode")
    page.keyboard.press("Enter")
    check("and gets the code of the picked format", page.evaluate("() => $('#oneoff-series .serie-format').val()") == "episode_i_sealed")
    check("no script errors in League Admin", not page.errors, page.errors)
    close(page)

    page = open_page(browser, server, "hall.html", missing="(searchPicker|formatPicker|pickerSettings).js")
    play_form(page)
    check("without the scripts the plain lists are there", page.evaluate("() => hall.supportedFormatsSelect.is(':visible') && hall.supportedFormatsSelect.find('option').length") == 56 and not page.errors, page.errors)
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


if __name__ == "__main__":
    with sync_playwright() as playwright:
        chromium = playwright.chromium.launch()
        formats(chromium)
        chromium.close()
    sys.exit(1 if check.failed else 0)
