#!/usr/bin/env python3
"""Browser checks of the lists and pickers of the Game Hall and the deck builder. Needs Python Playwright; no server.

    tools/hall-browser-check.py [folder for pictures [part ...]]

Opens this checkout's hall.html and deckBuild.html with a stand-in server that has made-up tables, decks and formats
(the formats are those of swccgFormats.json) and one account whose saved settings every page shares.
"""
import json, mimetypes, os, re, sys, urllib.parse
from xml.sax.saxutils import escape, quoteattr
from playwright.sync_api import sync_playwright

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../src/")
WEB = ROOT + "gemp-swccg-async/src/main/web"
FORMATS = json.load(open(ROOT + "gemp-swccg-server/src/main/resources/swccgFormats.json", encoding="utf-8"))
OUT, ONLY = sys.argv[1] if len(sys.argv) > 1 else None, sys.argv[2:]
CATALOG = [{k: f[k] for k in ("code", "name", "family", "description", "wiki") if k in f} for f in FORMATS]


NOW = 1798000000000


def xml(tag, attributes, text=""):
    return "<%s%s>%s</%s>" % (tag, "".join(" %s=%s" % (k, quoteattr(str(v))) for k, v in attributes.items()), text, tag)


class Server:
    """What the server would answer; self.saved is what the account has stored, self.asked every request."""

    def __init__(self):
        self.saved, self.asked, self.tables = {}, [], []

    def hall(self):
        formats = "".join(xml("format", {"type": f["code"], "minDeckSize": 60, "maxDeckSize": 60}, escape(f["name"])) for f in FORMATS if f.get("hall", True))
        return xml("hall", {"channelNumber": 1, "privateGamesEnabledBoolean": "true", "aiTablesEnabledBoolean": "true", "serverTimeMs": NOW}, formats + "".join(self.tables))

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
    check("my table is first, then my invitation, then the longest wait", rows("waitingTables")[:4] == ["mine", "invited", "closed", "0"], rows("waitingTables"))
    check("without a filter the headers count everything", page.evaluate(COUNTS) == ["(13)", "(20)", "(45)"], page.evaluate(COUNTS))
    check("the last 20 finished tables, newest first", rows("finishedTables") == ["f%d" % i for i in range(44, 24, -1)], rows("finishedTables"))
    picture(page, "lists-1280")
    page.locator(".hall-finished-more").click()
    check("show more shows 20 more", len(rows("finishedTables")) == 40 and "5 older" in page.locator(".hall-finished-more").inner_text())
    asked = len(server.asked)

    page.locator("#hall-filter-format + .sp-button").click()
    page.locator(".sp-search").fill("vs1")
    page.keyboard.press("Enter")
    expected = [str(i) for i in range(30) if i % 3 == 2]
    check("a format shows only its tables, and mine", (rows("waitingTables"), rows("playingTables")) == (["mine", "invited"] + [i for i in expected if int(i) < 10], [i for i in expected if int(i) >= 10]), (rows("waitingTables"), rows("playingTables")))
    check("the headers and the bar say how many of how many", (page.evaluate(COUNTS), page.locator(".hall-filter-count").inner_text()) == (["(5 of 13)", "(7 of 20)", "(0 of 45)"], "12 of 78 tables shown; your tables and invitations always are"),
          (page.evaluate(COUNTS), page.locator(".hall-filter-count").inner_text()))
    page.locator("#hall-filter-player").fill("obi")
    check("format and player together", rows("playingTables") == ["20"], rows("playingTables"))
    picture(page, "lists-filtered-1280")
    page.locator(".hall-filter-clear").click()
    page.locator("#hall-filter-status").select_option("open")
    check("open seat: no closed table, nothing playing", rows("waitingTables") == ["mine", "invited"] + [str(i) for i in range(10)] and rows("playingTables") == [], rows("waitingTables"))
    page.locator("#hall-filter-status").select_option("watch")
    check("can be watched", rows("playingTables") == [str(i) for i in range(11, 30, 2)], rows("playingTables"))
    page.locator("#hall-filter-status").select_option("")
    page.locator("#hall-filter-text").fill("<b>x")
    check("the free text finds any words of a row", rows("waitingTables") == ["mine", "invited"] and page.evaluate(COUNTS)[2] == "(45 of 45)", page.evaluate(COUNTS))
    page.locator("#hall-filter-text").fill("")
    for sort, first in (("newest", "9"), ("format", "1"), ("players", "0")):
        page.locator("#hall-filter-sort").select_option(sort)
        check("sorted by " + sort, rows("waitingTables")[2] == first, rows("waitingTables"))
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
        + table("mine", "PLAYING", "ewok", ["me", "zz"], 0, "update", playing="true") + xml("table", {"action": "remove", "id": "4"})))
    page.wait_for_timeout(600)
    check("new, moved and removed tables", (rows("waitingTables"), rows("playingTables")[0]) == (["invited", "new2", "1", "7"], "mine"), (rows("waitingTables"), rows("playingTables")))
    check("the keyboard stays on its button", page.evaluate("() => !!document.activeElement.closest('tr.table1')"))
    check("no script errors in the lists", not page.errors, page.errors)
    close(page)

    page = open_page(browser, server, "hall.html", 390, 780)
    check("the filter is there in another browser", page.evaluate(ROWS, "waitingTables") == ["mine", "invited", "1", "4", "7"], page.evaluate(ROWS, "waitingTables"))
    check("a phone says that a filter is on", "(on)" in page.locator(".hall-filter-toggle").inner_text())
    picture(page, "lists-390")
    page.locator(".hall-filter-toggle").click()
    picture(page, "lists-open-390")
    check("nothing is wider than the phone", page.evaluate("() => document.scrollingElement.scrollWidth") <= 390)
    check("no script errors on the phone", not page.errors, page.errors)
    close(page)


if __name__ == "__main__":
    with sync_playwright() as playwright:
        chromium = playwright.chromium.launch()
        for name, part in (("formats", formats), ("lists", lists)):
            if not ONLY or name in ONLY:
                part(chromium)
        chromium.close()
    sys.exit(1 if check.failed else 0)
