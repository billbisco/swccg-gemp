#!/usr/bin/env python3
"""The Game Hall and the deck builder on phones and tablets. Needs Python Playwright; no server.

    tools/hall-phone-check.py [folder for pictures [phone|sideways|tablet|flow|desktop|deckbuilder ...]]

Opens the pages as a phone does (a page that does not say that it fits the screen is drawn 980 wide and shrunk), with the
stand-in server of hall-browser-check.py. In each place of the hall it looks for what makes a phone hard to use: a page
that moves sideways, something that sticks out, a button or field lower or narrower than 40 px, a field whose text is so small that
the phone zooms in. HALL_WEB: another folder of web files, for pictures of an older version. LOOK=1: only pictures.
"""
# desktop is not one of them: it only makes pictures
# run-checks: parts phone sideways tablet windows flow deckbuilder pages leagues director
import datetime, importlib.util, json, os, sys
from check_browser import launch, sync_playwright

argv, sys.argv = sys.argv, sys.argv[:1]
spec = importlib.util.spec_from_file_location("hall_browser_check", os.path.join(os.path.dirname(os.path.abspath(__file__)), "hall-browser-check.py"))
h = importlib.util.module_from_spec(spec)
spec.loader.exec_module(h)
h.OUT, ONLY = argv[1] if len(argv) > 1 else None, argv[2:]
LOOK = bool(os.environ.get("LOOK"))
xml, table = h.xml, h.table

# What a finger or an eye trips over, among what is in front now. A link in the middle of a text may be as low as its line.
TROUBLE = """() => {
  const out = [], page = document.scrollingElement, say = (what, e, more) => out.push(what + ': ' + (e.id ? '#' + e.id : e.className && e.className.baseVal === undefined ? e.nodeName.toLowerCase() + '.' + String(e.className).trim().split(/\\s+/).join('.') : e.nodeName) + ' "' + (e.textContent || e.value || '').trim().slice(0, 24) + '" ' + more);
  if (page.scrollWidth > innerWidth || innerWidth !== screen.width) out.push('the page is ' + page.scrollWidth + ' wide on a screen of ' + screen.width);
  const inText = (e) => e.nodeName === 'A' && getComputedStyle(e).display === 'inline' && [...e.parentNode.childNodes].some((n) => n.nodeType === 3 && n.textContent.trim().length > 3);
  document.querySelectorAll('a[href], button, select, input, textarea, summary, label:has(> input), [role=button], [role=option], [tabindex="0"]').forEach((e) => {
    if (e.closest('.visually-hidden, [aria-hidden=true]') || e.disabled) return;
    if (e.nodeName === 'INPUT' && /checkbox|radio/.test(e.type) && (e.closest('label') || e.id && document.querySelector('label[for="' + e.id + '"]'))) return;
    if (e.nodeName === 'A' && !e.textContent.trim() && e.querySelector('img') && !e.querySelector('img').naturalWidth) return;    // a picture the stand-in does not have
    if (e.matches('.calendar-bar')) return;    // 28px on a tablet, or a full month gets very long; a phone has a list
    if (e.matches('.info-toggle, .hall-chat-resizer, .ui-slider-handle, .ui-layout-toggler')) return;    // larger than they look, or no aim needed
    const r = e.getBoundingClientRect(), x = r.left + r.width / 2, y = r.top + r.height / 2;
    if (r.width < 2 || r.height < 2 || y < 0 || y > innerHeight) return;
    if (r.left < -1 || r.right > innerWidth + 1) { if (!e.closest('.sp-groups')) say('sticks out', e, Math.round(r.left) + '-' + Math.round(r.right)); return; }
    const hit = document.elementFromPoint(x, y);
    if (!hit || !(e.contains(hit) || hit.contains(e))) return;    // something is in front of it
    if ((r.height < 39.5 || r.width < (e.matches('.player-menu-target') ? 30 : 39.5)) && !inText(e))    // a name of two letters is narrow
      say('small', e, Math.round(r.width) + 'x' + Math.round(r.height));
    if (/INPUT|SELECT|TEXTAREA/.test(e.nodeName) && !/checkbox|radio|range/.test(e.type) && parseFloat(getComputedStyle(e).fontSize) < 16) say('zooms in', e, getComputedStyle(e).fontSize);
  });
  document.querySelectorAll('p, td, h1, h2, h3, .play-form-row, .ui-dialog').forEach((e) => { const r = e.getBoundingClientRect(); if (r.width > 1 && r.right > innerWidth + 1 && !e.closest('.sp-groups')) say('sticks out', e, Math.round(r.right)); });
  document.querySelectorAll('body *').forEach((e) => { const c = getComputedStyle(e); if (e.offsetParent && e.clientWidth > 60 && e.scrollWidth > e.clientWidth + 2 && (/auto|scroll/.test(c.overflowX) || e.matches('.ui-tabs-panel')) && !e.matches('.sp-groups, .hall-slides')) say('moves sideways', e, e.scrollWidth + ' in ' + e.clientWidth); });
  return [...new Set(out)];
}"""


def look(page, name):
    page.wait_for_timeout(250)
    h.picture(page, name)
    if not LOOK:
        trouble = page.evaluate(TROUBLE)
        h.check(name + ": fits, and fingers find everything", not trouble, "\n        " + "\n        ".join(trouble[:14]))


def in_frame(page, frame, name):
    h.picture(page, name)
    trouble = frame.evaluate(TROUBLE)
    h.check(name + ": fits, and fingers find everything", not trouble, "\n        " + "\n        ".join(trouble[:14]))


def server():
    s = h.Server()
    s.options, s.failing = True, {}
    s.mine = [{"name": "Hunt Down And Destroy The Jedi, tuned for Friday", "side": "dark"}, {"name": "Racing", "side": "light", "tags": "Teams"}]
    s.library = [xml("darkDeck", {}, "Precon Dark Intro"), xml("lightDeck", {}, "Precon Light Intro")]
    s.tables = [table("t1", "WAITING", "open", ["A_rather_long_player_name (DARK)"], 5, options="Deck: 80 cards \u00b7 Shields: none", tournament="Casual - come and learn the game with me, no hurry"),
                table("t2", "WAITING", "premiere_ovs1", ["host (LIGHT)"], 12, playing="true"),
                table("t3", "PLAYING", "jawa", ["Luke", "Vader"], 30, watchable="true"), table("t4", "PLAYING", "open", ["me", "Han"], 3, playing="true"),
                table("t5", "FINISHED", "open", ["Leia", "Jabba"], 99, winner="Leia")]
    return s


def places(page, name):
    """Every place on the way to a game, one after the other."""
    look(page, name + "-hall")
    filter = page.locator(".hall-filter-toggle:visible")
    if filter.count():
        filter.click()
        look(page, name + "-filter")
        filter.click()
    chat = page.locator("#hall-chat-toggle:visible")
    if chat.count():
        chat.click()
        look(page, name + "-chat")
        chat.click()
    page.evaluate("() => hall.playButton.click()")
    look(page, name + "-play")
    page.evaluate("() => hall.playCasualChoice.click()")
    page.wait_for_timeout(500)
    look(page, name + "-create")
    page.locator("#create-table-popup .sp-button:visible").first.evaluate("(e) => e.click()")
    look(page, name + "-formats")
    page.evaluate("() => SearchPicker.opened.close()")
    page.locator("#create-table-popup .play-form-deck-row:visible .sp-button").first.evaluate("(e) => e.click()")
    look(page, name + "-decks")
    page.evaluate("() => SearchPicker.opened.close()")
    page.evaluate("() => $('.play-options-trigger:visible').click()")
    page.evaluate("() => { const p = document.querySelector('.play-options-panel'); p.scrollIntoView(); }")
    look(page, name + "-options")
    for kind in ("ai", "tournament", "league"):
        page.evaluate("(kind) => kind === 'league' ? hall.showLeaguePanel() : kind === 'tournament' ? hall.showTournamentForm('constructed') : hall.showPlayForm('ai')", kind)
        page.wait_for_timeout(400)
        look(page, name + "-" + kind)
    page.evaluate("() => hall.closePlayOverlay()")
    page.evaluate("() => $('tr.tablet1 button:contains(Join)').click()")
    page.wait_for_timeout(400)
    look(page, name + "-join")
    page.evaluate("() => hall.closeJoinOverlay()")
    h.check(name + ": no script errors", not page.errors, page.errors)


def phone(browser):
    for width, height in ((360, 640), (390, 780), (430, 860)):
        page = h.open_page(browser, server(), "hall.html", width, height, phone=True)
        places(page, "phone-%d" % width)
        h.close(page)


def windows(browser):
    """The other windows of the hall: the rules, feedback, a report, sabacc, podracing, seats, the deck editor over a form."""
    for width, height in ((360, 640), (844, 390)):
        s = server()
        name = "windows-%d" % width
        page = h.open_page(browser, s, "hall.html", width, height, phone=True)
        page.locator("tr.tablet1 .game-option-chips").tap()
        look(page, name + "-rules")
        page.keyboard.press("Escape")
        page.locator("#feedback-button").tap()
        page.wait_for_timeout(500)
        look(page, name + "-feedback")
        page.evaluate("() => $('.ui-dialog-content:visible').dialog('close')")
        page.locator("tr.tablet1 .player-menu-target").tap()
        look(page, name + "-playermenu")
        page.keyboard.press("Escape")
        page.evaluate("() => { hall.playButton.click(); hall.showSabaccPanel(); hall.sabaccInfo = {decks: ['One', 'Two'], dealers: [{id: 'o', name: 'OzzelBot', variant: 'x'}]}; hall.fillSabaccDealers(); }")
        look(page, name + "-sabacc")
        page.evaluate("() => { hall.showPlayForm('casual'); hall.openDeckEditor({deck: null, format: 'open', formatName: 'Open', saved: () => {}}); }")
        frame = page.frames[-1]
        frame.wait_for_selector("#joinFixBar")
        page.wait_for_timeout(1200)
        in_frame(page, frame, name + "-editor")
        frame.locator("#deckTabs button", has_text="Cards").tap()
        page.wait_for_timeout(300)
        in_frame(page, frame, name + "-editor-cards")
        frame.locator("#deckTabs button").first.tap()
        frame.locator("#browseInputDeckInput").evaluate("(e) => { e.click = () => {}; }")
        frame.locator("button", has_text="Import a deck file").tap()
        frame.locator("#browseInputDeckInput").set_input_files({"name": "Mine.txt", "mimeType": "text/plain", "buffer": b"<deck><card blueprintId='1_168'/><card blueprintId='1_168'/><card blueprintId='1_175'/></deck>"})
        page.wait_for_timeout(900)
        rows = lambda: frame.evaluate("() => [...document.querySelectorAll('.deckRow')].map((e) => e.dataset.id + 'x' + e.querySelector('b').textContent)")
        h.check(name + ": the editor lists the cards of a file", rows() == ["1_168x2", "1_175x1"], rows())
        frame.locator(".deckRow [data-do=less]").first.tap()
        page.wait_for_timeout(300)
        h.check(name + ": a card is taken out with its button", rows() == ["1_168x1", "1_175x1"], rows())
        frame.locator("#joinFixBar button", has_text="Undo").tap()
        page.wait_for_timeout(300)
        h.check(name + ": Undo puts it back", rows() == ["1_168x2", "1_175x1"], rows())
        in_frame(page, frame, name + "-editor-list")
        over = frame.evaluate("() => document.getElementById('joinFixBar').getBoundingClientRect().bottom - $('.deckList:visible, .deckRow:visible').first()[0].getBoundingClientRect().top")
        h.check(name + ": the words of the editor do not lie over the list", over <= 0, over)
        page.once("dialog", lambda d: d.accept("Mine"))
        frame.locator("#joinFixBar button", has_text="Save deck").tap()
        page.wait_for_timeout(700)
        saved = [f for m, p, q, f in s.asked if m == "POST" and p == "/deck"]
        h.check(name + ": Save deck saves it and goes back to the form", [f.get("deckName") for f in saved] == ["Mine"] and page.locator(".join-deck-editor:visible").count() == 0, saved)
        h.check(name + ": no script errors", not page.errors, page.errors)
        h.close(page)


def sideways(browser):
    for width, height in ((640, 360), (844, 390)):
        page = h.open_page(browser, server(), "hall.html", width, height, phone=True)
        places(page, "sideways-%d" % width)
        h.close(page)


def tablet(browser):
    for width, height in ((768, 1024), (1024, 768)):
        page = h.open_page(browser, server(), "hall.html", width, height, phone=True)
        places(page, "tablet-%d" % width)
        h.close(page)


def flow(browser):
    """What a player does with a finger, from the lists to a table, the chat and signing out."""
    for width, height in ((360, 640), (844, 390)):
        s = server()
        name = "flow-%d" % width
        page = h.open_page(browser, s, "hall.html", width, height, phone=True)
        posted = lambda path: [f for m, p, q, f in s.asked if m == "POST" and p == path]
        page.locator(".hall-filter-toggle").tap()
        page.locator(".hall-filter-fields input:visible").last.fill("rather")
        page.wait_for_timeout(400)
        h.check(name + ": the lists can be searched", "3 of 5 tables shown" in page.locator(".hall-filter-count").inner_text(), page.locator(".hall-filter-count").inner_text())
        page.locator(".hall-filter-toggle").tap()
        page.locator("tr.tablet1 button", has_text="Join table").tap()
        page.wait_for_timeout(500)
        page.locator("#join-table-popup .play-submit-button").tap()
        page.wait_for_timeout(400)
        h.check(name + ": joining a table", [f.get("deckName") for f in posted("/hall/t1")] == ["Racing"], posted("/hall/t1"))
        page.locator("#open-table-button").tap()
        page.locator("#create-table-popup", has_text="Open Casual Table").get_by_text("Open Casual Table").first.tap()
        page.wait_for_timeout(500)
        page.locator("#create-table-popup .sp-button:visible").first.tap()
        page.locator(".sp-search").fill("jawa")
        page.locator(".sp-option", has_text="Jawa").first.tap()
        page.wait_for_timeout(500)
        page.locator("#create-table-popup .play-form-deck-row:visible .sp-button").first.tap()
        page.locator(".sp-option", has_text="Precon Light").tap()
        page.locator("#create-table-popup .play-submit-button:visible").first.tap()
        page.wait_for_timeout(500)
        made = posted("/hall")
        h.check(name + ": creating a table with a chosen format and deck", [(f["format"], f["deckName"]) for f in made] == [("jawa", "Precon Light Intro")], made)
        page.evaluate("() => { hall.closePlayOverlay(); window.hallPhone.started = 1; chat.appendMessage('<b>Luke:</b> hello'); }")
        page.wait_for_timeout(200)
        h.check(name + ": the chat button counts what is new", page.locator("#hall-chat-toggle").inner_text() == "Chat1", page.locator("#hall-chat-toggle").inner_text())
        page.locator("#hall-chat-toggle").tap()
        h.check(name + ": the chat opens with the message and no count", page.locator("#chatMessages").inner_text().strip().endswith("Luke: hello") and page.locator("#hall-chat-toggle").inner_text() == "Chat")
        page.locator("#chatTalk").fill("hi")
        page.locator("#chatTalk").press("Enter")
        page.wait_for_timeout(300)
        said = [f for m, p, q, f in s.asked if m == "POST" and p.startswith("/chat/") and f.get("message")]
        h.check(name + ": a message is sent", [f["message"] for f in said] == ["hi"], s.asked[-3:])
        page.locator("#hall-chat-toggle").tap()
        page.locator(".hall-connection-readout").tap()
        h.check(name + ": the dot opens the connection, with the server's clock", page.locator("#hall-connection-popup .hall-server-time-value:visible").count() == 1)
        look(page, name + "-connection")
        page.locator(".hall-connection-readout").tap()
        page.locator("#hall-more-toggle").tap()
        look(page, name + "-more")
        page.evaluate("() => document.getElementById('signout-form').addEventListener('submit', (e) => { e.preventDefault(); window.signedOut = true; })")
        page.locator("#signout-button").tap()
        h.check(name + ": sign out is there and works", page.evaluate("() => window.signedOut === true"))
        for tab in ("help", "events", "info", "account"):
            page.locator("#tab-%s a" % tab).tap()
            page.wait_for_timeout(900)
            look(page, name + "-" + tab)
        page.locator("#tab-game-hall a").tap()
        h.check(name + ": no script errors", not page.errors, page.errors)
        h.close(page)
    page = h.open_page(browser, server(), "hall.html", 390, 780, phone=True)
    page.set_viewport_size({"width": 780, "height": 390})
    page.wait_for_timeout(300)
    h.check("turning the phone: the lists still have the screen", page.evaluate("() => [getComputedStyle(document.getElementById('chat')).display, document.scrollingElement.scrollWidth <= innerWidth].join()") == "none,true")
    page.set_viewport_size({"width": 1280, "height": 900})
    page.wait_for_timeout(300)
    h.check("a wide window has the chat and the clock in their places", page.evaluate("() => [getComputedStyle(document.getElementById('chat')).display, document.querySelector('.hall-server-time').parentNode.id].join()") == "flex,", page.evaluate("() => document.querySelector('.hall-server-time').parentNode.className"))
    h.close(page)


def desktop(browser):
    """Pictures only: they are compared with those of the version before."""
    for width, height in ((1280, 900), (1920, 1080)):
        page = h.open_page(browser, server(), "hall.html", width, height)
        page.evaluate("() => { setInterval = () => 0; document.querySelectorAll('.hall-server-time-value, .table-age').forEach((e) => e.style.visibility = 'hidden'); }")
        h.picture(page, "desktop-%d-hall" % width)
        page.evaluate("() => { hall.playButton.click(); }")
        page.wait_for_timeout(300)
        h.picture(page, "desktop-%d-play" % width)
        page.evaluate("() => { hall.playCasualChoice.click(); }")
        page.wait_for_timeout(700)
        h.picture(page, "desktop-%d-create" % width)
        page.evaluate("() => hall.closePlayOverlay()")
        page.evaluate("() => $('tr.tablet1 button:contains(Join)').click()")
        page.wait_for_timeout(700)
        h.picture(page, "desktop-%d-join" % width)
        h.close(page)


def deckbuilder(browser):
    """Phones have a layout of their own there (deckWorkbench.js); a tablet has the deck beside the cards."""
    for width, height in ((360, 640), (430, 860), (844, 390)):
        page = h.open_page(browser, server(), "deckBuild.html", width, height, phone=True)
        name = "deckbuilder-%d" % width
        look(page, name)
        for tab in ("Cards", "Test hand"):
            page.locator("#deckTabs button", has_text=tab).tap()
            page.wait_for_timeout(300)
            look(page, name + "-" + tab.split()[0].lower())
            if tab == "Cards":
                filters = page.locator("button:visible, summary:visible", has_text="ilter")
                if filters.count():
                    filters.first.tap()
                    look(page, name + "-filters")
        page.locator("#deckTabs button").first.tap()
        page.locator("#manageDecks button[data-word='My decks']").tap()
        page.wait_for_timeout(500)
        look(page, name + "-mydecks")
        h.check(name + ": no script errors", not page.errors, page.errors)
        h.close(page)
    for width, height in ((744, 1133), (768, 1024), (1024, 768)):
        page = h.open_page(browser, server(), "deckBuild.html", width, height, phone=True)
        name = "deckbuilder-%d" % width
        for layout in ("classic", "pictures", "list"):
            page.evaluate("(layout) => $('#deckLayout').val(layout).change()", layout)
            page.wait_for_timeout(400)
            look(page, name + "-" + layout)
        halves = page.evaluate("() => ['deckDiv', 'collectionDiv'].map((id) => document.getElementById(id).getBoundingClientRect()).map((r) => [Math.round(r.left), Math.round(r.right)])")
        h.check(name + ": the deck and the cards are side by side, each with its room", halves[0][1] <= halves[1][0] and halves[1][1] <= width and all(b - a >= 330 for a, b in halves), halves)
        if width == 768:
            page.set_viewport_size({"width": 1024, "height": 768})
            page.wait_for_timeout(400)
            page.set_viewport_size({"width": 768, "height": 1024})
            page.wait_for_timeout(400)
            again = page.evaluate("() => ['deckDiv', 'collectionDiv'].map((id) => document.getElementById(id).getBoundingClientRect()).map((r) => [Math.round(r.left), Math.round(r.right)])")
            h.check(name + ": the halves are the same after turning it", again == halves, again)
        page.locator("#manageDecks button[data-word='My decks']").tap()
        page.wait_for_timeout(500)
        look(page, name + "-mydecks")
        h.check(name + ": no script errors", not page.errors, page.errors)
        h.close(page)


class Full(h.Server):
    """A server with a full month of events, a long history, statistics and a merchant with cards."""
    drafted = False
    director = False    # who asks is a director of the leagues

    def for_director(self, league):
        """What only a director gets with a league: what waits for them, the seats, the settings and the log."""
        long, game = "A_rather_long_player_name%d", "Premiere - Enhanced Jabba's Palace, " + "A_rather_long_player_name1 against A_rather_long_player_name2"
        more = {"game": game, "at": h.NOW, "deadline": h.NOW, "pairingId": 3, "playerA": long % 1, "playerB": long % 2, "state": "PLAYED", "aReplay": "a$1"}
        for g in league["games"]:
            g.update(tokens=[long % 1] if g["id"] == 22 else [], tableOpen=g["id"] == 23, ready=g["id"] != 24,
                     log=[{"at": h.NOW, "actor": long % 1, "action": "extend", "reason": "They both were away for the holidays.", "before": "2026-12-07", "after": "2026-12-14"}] if g["id"] in (3, 22) else [])
        league["games"][4]["state"] = "VOID"
        for n, f in enumerate(league["formats"]):
            f.update(gameMinutes=60, decisionMinutes=5, started=False, scheduled=n == 0)
        league.update(director=True, league="Challenger League", championshipId=1, directors=["me", long % 1, long % 2], playoffTies=[{"place": 8, "players": [long % 4, long % 5]}],
                      attention=[{**more, "kind": "overdue"}, {**more, "kind": "problem", "notes": [long % 1 + ": the game stopped after the third turn and I could not get back in."]}, {**more, "kind": "review", "winner": long % 1, "reason": "time ran out"},
                                 {**more, "kind": "concedes", "player": long % 3, "count": 4}, {**more, "kind": "freed", "reason": "nobody came"}],
                      roster=[{"seatId": n, "number": n, "name": long % n, "account": None if n == 3 else long % n, "placeholder": n == 3, "withdrawn": n in (4, 5), "held": n == 4, "wins": 12, "losses": n, "gamesLeft": 5,
                               "history": [{"at": h.NOW, "action": "change", "from": "somebody", "to": long % n, "actor": "me", "note": "Moved to another country"}]} for n in range(1, 9)],
                      audit=[{"at": h.NOW, "actor": long % 1, "action": "extend", "game": game, "before": "2026-12-07", "after": "2026-12-14", "reason": "They both were away for the holidays and asked for it."} for _ in range(6)])
        return league

    def answer(self, method, path, query, form):
        if path == "/calendar":
            first = datetime.date.fromisoformat(query["from"])
            on = lambda n: (first + datetime.timedelta(days=n)).isoformat()
            events = [{"kind": "league", "id": "7", "name": "Players Championship 2026 - Regular season", "start": on(1), "end": on(33), "joined": True,
                       "series": [{"name": "Week %d" % (w + 1), "format": "Open", "start": on(1 + 8 * w), "end": on(8 + 8 * w)} for w in range(4)]},
                      {"kind": "league", "id": "8", "name": "Challenger League", "start": on(4), "end": on(25), "series": []}]
            events += [{"kind": "tournament", "id": "t%d" % n, "name": "Casual - Friday night with a rather long name", "format": "Premiere - Death Star II", "start": on(n), "end": on(n),
                        "startTime": on(n) + "T19:30:00", "stage": "Finished", "rounds": 4} for n in range(0, 35) for _ in range(1 + n % 3)]
            return "application/json", json.dumps({"from": query["from"], "to": query["to"], "eventAdmin": False, "events": events})
        if path == "/league":
            return "text/xml", "<leagues>" + "".join(xml("league", {"type": t, "name": n, "start": "20261201", "end": "20261231", "member": "true"}) for t, n in (("7", "Players Championship 2026 - Regular season"), ("8", "Challenger League"))) + "</leagues>"
        if path.startswith("/league/"):
            people = "".join(xml(kind, {"player": "A_rather_long_player_name%d" % n, "standing": n, "points": 30 - n, "gamesPlayed": 12, "opponentWin": "54.2%"}) for kind in ("leagueStanding",) for n in range(1, 13))
            serie = xml("serie", {"type": "Week 1", "start": "20261201", "end": "20261207", "maxMatches": 4, "formatType": "constructed", "format": "Premiere - Death Star II", "collection": "Permanent collection", "limited": "false"},
                        "".join(xml("match", {"winner": "me", "loser": "A_rather_long_player_name%d" % n}) for n in range(3)) + people.replace("leagueStanding", "standing"))
            return "text/xml", xml("league", {"name": "Players Championship 2026 - Regular season", "type": "7", "cost": 0, "start": "20261201", "end": "20261231", "member": "true", "joinable": "false"}, serie + people)
        if path == "/tournament" or path == "/tournament/history":
            return "text/xml", "<tournaments>" + "".join(xml("tournament", {"id": "t%d" % n, "name": "Casual - come and learn the game with me", "start": "20261201", "format": "Premiere - Death Star II", "stage": "Playing games", "round": 2}) for n in range(4)) + "</tournaments>"
        if path.startswith("/tournament/"):
            return "text/xml", xml("tournament", {"id": "t1", "name": "Casual - come and learn the game with me", "format": "Premiere - Death Star II", "stage": "Finished", "round": 4, "collection": "default"},
                                   "".join(xml("tournamentStanding", {"player": "A_rather_long_player_name%d" % n, "standing": n, "points": 9, "gamesPlayed": 4, "opponentWin": "54.2%"}) for n in range(1, 9)))
        if path == "/eventHistory/months":
            return "application/json", json.dumps({"kind": query["kind"], "months": ["2026-11", "2026-10"]})
        if path == "/eventHistory":
            return "application/json", json.dumps({"month": query["month"], "kind": query["kind"], "isAdmin": False, "events": [
                {"id": "e%d" % n, "name": "An evening of Death Star II with a long name", "format": "Premiere - Death Star II", "startDate": "2026-11-02", "endDate": "2026-11-29", "playerCount": 23, "rounds": 5} for n in range(5)]})
        if path == "/gameHistory":
            return "text/xml", xml("gameHistory", {"playerId": "me", "count": 85, "total": 85, "start": query.get("start", 0)}, "".join(xml("historyEntry", {"winner": "me", "loser": "you", "opponent": "A_rather_long_player_name", "result": "WL"[n % 2],
                "winReason": "Opponent conceded the game", "loseReason": "Conceded", "mySide": ("Dark", "Light")[n % 2], "deckName": "Hunt Down And Destroy The Jedi, tuned for Friday", "tournament": "Players Championship 2026 - Regular season",
                "formatName": "Premiere - Death Star II", "gameRecordingId": "r%d" % n, "startTime": h.NOW - 9000000, "endTime": h.NOW}) for n in range(20)))
        if path == "/gameHistory/filters":
            return "application/json", json.dumps({"formats": ["Open", "Premiere - Death Star II"], "events": ["Players Championship 2026 - Regular season"]})
        if path == "/gameHistory/big":
            return "application/json", json.dumps({"playerId": "me", "total": 1, "games": [{"end": h.NOW, "start": h.NOW - 9000000, "place": 2, "places": 4, "mode": "Two against two", "format": "Open", "deckName": "Racing", "recordingId": "b1",
                "players": [{"name": "A_rather_long_player_name%d" % n, "place": n, "side": "dark"} for n in range(1, 5)]}]})
        if path == "/stats":
            return "text/xml", xml("stats", {"start": "2026-12-01", "end": "2026-12-31", "activePlayers": 210, "gamesCount": 1894}, "".join(xml("formatStat", {"format": f["name"], "count": 100, "perc": "5.3%"}) for f in h.FORMATS[:20]))
        if path == "/playerStats":
            return "text/xml", "<playerStats>" + "".join(xml(kind, {}, "".join(xml("entry", {"format": "Premiere - Death Star II", "deckName": "Hunt Down And Destroy The Jedi, tuned for Friday", "wins": 12, "losses": 11, "perc": "52.2%"}) for _ in range(6))) for kind in ("casual", "competitive")) + "</playerStats>"
        if path == "/playerCollectionStats":
            return "text/xml", "<stats>" + xml("all", {}, "".join(xml("entry", {"set": s, "available": 324, "collected": 311, "perc": "95.9%"}) for s in ("Premiere", "Enhanced Jabba's Palace", "Reflections II"))) + "</stats>"
        if path == "/merchant":
            return "text/xml", xml("merchant", {"currency": 12345, "count": 500}, "".join(xml("card", {"blueprintId": "1_%d" % n, "count": n % 5, "buyPrice": 100, "sellPrice": 250 if n % 4 else 99999, "tradeFoil": "true" if n % 5 == 4 else "false"}) for n in range(1, 1 + int(query["count"]))))
        long = "A_rather_long_player_name%d"
        if path == "/lr-event":
            return "application/json", json.dumps({"events": [{"id": 1, "name": "Players Championship 2026-2027", "league": "Players Championship"}, {"id": 2, "name": "Challenger League 2026-2027", "league": "Challenger League"}]})
        if path == "/lr-event/notices":
            return "application/json", json.dumps({"unseen": 1, "notices": [{"eventId": 1, "at": h.NOW, "new": True, "text": long % 3 + " asked for a week more for your game of Premiere - Enhanced Jabba's Palace."}]})
        if path.endswith("/accounts") and path.startswith("/lr-event/"):
            return "application/json", json.dumps({"exact": {"name": query["q"], "league": "Challenger League 2026-2027"}, "matches": [{"name": long % n, "league": ""} for n in (7, 8)]})
        if path == "/lr-event/direct":
            return "application/json", "{}"
        if path.startswith("/lr-event/pairing/"):
            deck = [{"type": t, "total": 12, "cards": [{"count": 2, "title": "Obi-Wan Kenobi, Padawan Learner With A Long Title %d" % n} for n in range(6)]} for t in ("Character", "Interrupt - Used Or Lost", "Location - Site")]
            return "application/json", json.dumps({"eventName": "Players Championship 2026-2027", "format": "premiere_ejp", "week": "2026-12-07", "result": long % 1 + " won",
                "seats": [{"name": long % n, "deckName": "Hunt Down And Destroy The Jedi, tuned for Friday", "cards": deck, "replay": "r$%d" % n} for n in (1, 2)]})
        if path.startswith("/lr-event/"):
            day, people = 86400000, ["me"] + [long % n for n in range(1, 12)]
            games = [{"id": n, "format": "premiere_ejp" if n % 2 else "premiere_ds2", "scheduledStart": h.NOW - (20 - n) * 7 * day, "windowStart": h.NOW - (20 - n) * 7 * day, "closes": h.NOW - (19 - n) * 7 * day + (9 * day if n == 22 else 0), "playerA": "me" if n % 3 else people[2],
                      "playerB": people[1 + n % 11 if n % 3 else 3], "light": "me" if n % 3 == 1 else None, "state": "PLAYED" if n < 20 else "PUBLISHED", "winner": "me" if n % 4 else people[1 + n % 11], "aReplay": "a$%d" % n if n < 20 else None, "bReplay": "b$%d" % n if n < 20 else None,
                      "overdue": n == 20, "differential": 14, "lostPile": -3, "tokens": [people[1]] if n == 22 else [], "tokenWeek": n > 20, "tokenEarly": n > 21, "lastChange": {"actor": "x", "action": "extend", "reason": "They both were away for the holidays and asked for it."} if n == 22 else None} for n in range(1, 26)]
            league = {"id": int(path.rsplit("/", 1)[1]), "name": "Players Championship 2026-2027", "league": "Players Championship", "you": "me", "yourTokens": 2, "director": False, "players": [{"name": p} for p in people], "games": games,
                "formats": [{"id": 1, "code": "premiere_ejp", "windowStart": h.NOW - 90 * day, "windowEnd": h.NOW, "settings": "60 minutes a side"}, {"id": 2, "code": "premiere_ds2", "windowStart": h.NOW, "windowEnd": h.NOW + 90 * day}],
                "standings": [{"player": p, "wins": 12 - n, "losses": n, "differential": 100 - 9 * n, "lostPile": 20 - n, "extensions": 3} for n, p in enumerate(people)]}
            return "application/json", json.dumps(self.for_director(league) if self.director else league)
        if path == "/achievements":
            tile = lambda g, n: {"id": "a%d_%d" % (g, n), "name": "Vul Tazaene: Superstar of the Holonet %d" % n, "description": "Win a game with Vul Tazaene on table while three of your aliens stand at the same battleground site.", "points": 5, "side": ("Light Side", "Dark Side", "Generic")[n % 3],
                                 "earns": [{"metal": "gold" if n % 2 else "silver", "at": h.NOW - n * 86400000, "event": "Players Championship 2026-2027", "replay": "me$r1"}] if n % 3 else []}
            return "application/json", json.dumps({"player": "me", "groups": [{"name": n, "tiles": [tile(g, i) for i in range(9)]} for g, n in enumerate(("Retrieving And Losing Force", "Battles", "Campaign"))]})
        if path in ("/achievements/tournament", "/achievements/event"):
            return "application/json", json.dumps({"event": "Players Championship 2026-2027", "rows": [{"id": "a%d" % n, "name": "Vul Tazaene: Superstar of the Holonet %d" % n, "points": 5, "description": "Win a game with Vul Tazaene on table while three of your aliens stand at the same battleground site.",
                "earners": [{"player": long % k, "pairing": k, "replay": "r$%d" % k, "metal": "gold"} for k in range(1, 5)]} for n in range(6)], "prize": [{"player": long % k, "points": 25, "achievements": ["a1", "a2", "a3"]} for k in range(1, 6)]})
        picks = "".join(xml("availablePick", {"id": n, "blueprintId": "1_%d" % n, "side": "light", "horizontal": "false"}) for n in range(1, 16))
        if path.startswith("/soloDraft/"):
            return "text/xml", xml("pickResult" if method == "POST" else "availablePicks", {}, picks + xml("state", {"stage": 7, "stages": 60}) + (xml("pickedCard", {"blueprintId": form.get("choiceId", "1_1") if "_" in form.get("choiceId", "") else "1_1", "count": 1, "horizontal": "false"}) if method == "POST" else ""))
        if path.startswith("/hall/draft/"):
            return "text/xml", xml("draft", {"channelNumber": 1, "timeLeft": 45000}, "".join(xml("pick", {"blueprintId": "1_%d" % n}) for n in range(1, 16)) + "".join(xml("card", {"blueprintId": "1_%d" % n, "count": 2}) for n in range(20, 34)))
        if path.startswith("/collection/") and self.drafted:
            return "text/xml", xml("collection", {"count": 14}, "".join(xml("card", {"blueprintId": "1_%d" % n, "count": 1, "side": "light", "horizontal": "false"}) for n in range(20, 34)))
        if path == "/guest/status":
            return "application/json", json.dumps({"enabled": True, "loggedIn": True, "games": [{"gameId": "g1", "side": "dark", "bot": "yoda", "state": "saved"}]})
        return super().answer(method, path, query, form)


PAGES = ("events/calendar", "events/leagues", "events/tournaments", "account/overview", "account/history", "account/stats", "account/collection", "account/achievements",
         "info/stats", "info/changelog", "info/contribute", "info/about", "help/howtoplay", "help/manual", "help/formats", "help/leagues")


def to_end(page, name):
    """A page is looked at from its top to its end, a screen at a time."""
    look(page, name)
    for n in range(2, 5):
        moved = page.evaluate("""() => { const e = [document.scrollingElement, ...document.querySelectorAll('#main *, #cardFilter, #cardList')].filter((e) => (e === document.scrollingElement || e.clientWidth > 200 && /auto|scroll/.test(getComputedStyle(e).overflowY)) && !e.closest('#chat')
            && e.scrollHeight - e.clientHeight - e.scrollTop > 20).sort((a, b) => b.clientHeight - a.clientHeight)[0];
            if (e) e.scrollTop += e.clientHeight - 40; return !!e; }""")
        if not moved:
            break
        look(page, "%s-%d" % (name, n))


def pages(browser):
    """What else a player reaches from the hall: the other tabs, the merchant, the guest page and signing in."""
    for width, height in ((360, 640), (430, 860), (844, 390), (768, 1024)):
        page = h.open_page(browser, Full(), "hall.html", width, height, phone=True)
        for where in PAGES:
            page.evaluate("(where) => { location.hash = '#' + where; }", where)
            page.wait_for_timeout(700)
            to_end(page, "pages-%d-%s" % (width, where.replace("/", "-")))
        h.check("pages-%d: no script errors" % width, not page.errors, page.errors)
        h.close(page)
        page = h.open_page(browser, Full(), "hall.html", width, height, phone=True)
        page.evaluate("() => { location.hash = '#events/calendar'; }")
        page.wait_for_timeout(900)
        for kind in ("league", "tournament"):
            page.evaluate("(kind) => $('.calendar-bar.kind-' + kind + ':visible, .calendar-item.kind-' + kind + ':visible').first().click()", kind)
            page.wait_for_timeout(700)
            if width != 768:
                top = page.evaluate("() => document.querySelector('#eventDetails').getBoundingClientRect().top - document.querySelector('#main > .ui-tabs-panel:not([style*=none])').getBoundingClientRect().top")
                h.check("pages-%d: a tap on a %s shows its details" % (width, kind), 0 <= top < 40, top)
            else:
                page.evaluate("() => document.querySelector('#eventDetails').scrollIntoView()")
            look(page, "pages-%d-calendar-%s" % (width, kind))
        page.evaluate("() => { location.hash = '#events/leagues'; }")
        page.wait_for_timeout(500)
        page.evaluate("() => $('#eventLeagueList button').first().click()")
        page.wait_for_timeout(900)
        to_end(page, "pages-%d-league-open" % width)
        h.check("pages-%d: no script errors" % width, not page.errors, page.errors)
        h.close(page)
        if width != 768:
            page = h.open_page(browser, Full(), "merchant.html", width, height, phone=True)
            page.locator(".filtersToggle").tap()
            look(page, "pages-%d-merchant-filters" % width)
            page.locator(".filtersToggle").tap()
            page.locator(".card .sellPrice").first.tap()
            page.wait_for_timeout(300)
            look(page, "pages-%d-merchant-ask" % width)
            page.locator(".merchantAsk button").last.tap()
            page.locator(".card .actionArea").nth(1).tap(position={"x": 60, "y": 50})
            page.wait_for_timeout(500)
            h.check("pages-%d: a tap on a card shows it" % width, page.locator("#card-info-outer:visible").count() == 1)
            h.picture(page, "pages-%d-merchant-card" % width)
            h.close(page)
        for url in ("merchant.html", "guest.html", "index.html"):
            server = Full()
            server.failing = {"/deck/list": 401} if url == "index.html" else {}
            page = h.open_page(browser, server, url, width, height, phone=True)
            to_end(page, "pages-%d-%s" % (width, url[:-5]))
            h.check("pages-%d-%s: no script errors" % (width, url[:-5]), not page.errors, page.errors)
            h.close(page)


def leagues(browser):
    """The two leagues with their games, standings and achievements, the achievements of the account, and the drafts."""
    for width, height in ((360, 640), (430, 860), (844, 390), (768, 1024)):
        page = h.open_page(browser, Full(), "hall.html", width, height, phone=True)
        name = "leagues-%d-" % width
        for where in ("championship", "challenger"):
            page.evaluate("(where) => { location.hash = '#events/' + where; }", where)
            page.wait_for_timeout(900)
            to_end(page, name + where)
        page.evaluate("() => $('.league-panel, .league-tab:visible').find('select').first().val('all').change()")
        to_end(page, name + "everyone")
        page.evaluate("() => $('.league-tab:visible .champ-top button[data-pane=achievements]').click()")
        page.wait_for_timeout(500)
        to_end(page, name + "earned")
        page.evaluate("() => { location.hash = '#account/achievements'; }")
        page.wait_for_timeout(900)
        to_end(page, name + "achievements")
        page.locator(".ach-tile:visible").nth(4).tap()
        page.wait_for_timeout(300)
        look(page, name + "achievement")
        h.check(name + "hall: no script errors", not page.errors, page.errors)
        h.close(page)
        for url, title in (("includes/league.html", "page"), ("includes/league-game.html?pairing=3", "game"), ("includes/event-achievements.html?event=x", "event"), ("soloDraft.html?leagueType=x", "solodraft"), ("draft.html?tournamentId=x", "draft")):
            server = Full()
            server.drafted = title == "solodraft"
            page = h.open_page(browser, server, url, width, height, phone=True)
            page.wait_for_timeout(800)
            to_end(page, name + title)
            if title.endswith("draft"):
                sent = []
                page.on("request", lambda r: sent.append(r.url) if r.method == "POST" and "/update" not in r.url else None)
                page.locator("#picksDiv .card .actionArea").nth(2).tap()
                page.wait_for_timeout(400)
                look(page, name + title + "-card")
                h.check(name + title + ": a tap looks, and picks nothing yet", not sent, sent)
                page.locator(".draftPick").tap()
                page.wait_for_timeout(400)
                h.check(name + title + ": the button picks", len(sent) == 1, sent)
            h.check(name + title + ": no script errors", not page.errors, page.errors)
            h.close(page)


def director(browser):
    """The page of a league's director, and the director's part of the league in the hall."""
    for width, height in ((390, 780), (320, 640)):
        server, name = Full(), "director-%d" % width
        server.director = True
        page = h.open_page(browser, server, "includes/league-director.html?event=2", width, height, phone=True)
        for n in range(1, 40):
            look(page, "%s-%d" % (name, n))
            if not page.evaluate("() => { const e = document.scrollingElement, was = e.scrollTop; e.scrollTop += innerHeight - 60; return e.scrollTop > was; }"):
                break
        page.locator(".league-roster button", has_text="Link account").tap()
        page.wait_for_timeout(900)
        look(page, name + "-seat")
        page.locator(".league-roster-editor button", has_text="Cancel").tap()
        page.once("dialog", lambda d: d.accept("They asked for it"))
        server.failing = {"/lr-event/direct": 500}
        page.locator(".league-actions button", has_text="Void").last.tap()
        page.wait_for_timeout(500)
        h.check(name + ": what went wrong is said where the director is", page.evaluate("() => { const r = document.querySelector('.league-note').getBoundingClientRect(); return r.top >= 0 && r.bottom <= innerHeight; }") and "could not" in page.locator(".league-note").first.inner_text())
        h.check(name + ": no script errors", not page.errors, page.errors)
        h.close(page)
        server = Full()
        server.director = True
        page = h.open_page(browser, server, "hall.html", width, height, phone=True)
        page.evaluate("() => { location.hash = '#events/challenger'; }")
        page.wait_for_timeout(900)
        page.locator("#challDirectorBtn").tap()
        page.wait_for_timeout(700)
        to_end(page, name + "-hall")
        page.evaluate("() => $('#challengerDirector a').first().click()")
        page.wait_for_timeout(700)
        to_end(page, name + "-hall-league")
        page.evaluate("() => $('#challengerDirector .championship-director')[0].scrollIntoView()")
        to_end(page, name + "-hall-tools")
        page.locator("#tab-events-championship a, a[href='#events-championship']").first.evaluate("(e) => e.click()")
        page.wait_for_timeout(700)
        page.evaluate("() => $('#champDirectorBtn').click()")
        page.wait_for_timeout(700)
        to_end(page, name + "-hall-season")
        h.check(name + ": no script errors in the hall", not page.errors, page.errors)
        h.close(page)


if __name__ == "__main__":
    with sync_playwright() as playwright:
        chromium = launch(playwright)
        for name, part in (("phone", phone), ("sideways", sideways), ("tablet", tablet), ("windows", windows), ("flow", flow), ("desktop", desktop), ("deckbuilder", deckbuilder), ("pages", pages), ("leagues", leagues), ("director", director)):
            if not ONLY or name in ONLY:
                part(chromium)
        chromium.close()
    sys.exit(1 if h.check.failed else 0)
