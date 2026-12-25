#!/usr/bin/env python3
"""The Game Hall and the deck builder on phones and tablets. Needs Python Playwright; no server.

    tools/hall-phone-check.py [folder for pictures [phone|sideways|tablet|flow|desktop|deckbuilder ...]]

Opens the pages as a phone does (a page that does not say that it fits the screen is drawn 980 wide and shrunk), with the
stand-in server of hall-browser-check.py. In each place of the hall it looks for what makes a phone hard to use: a page
that moves sideways, something that sticks out, a button or field lower or narrower than 40 px, a field whose text is so small that
the phone zooms in. HALL_WEB: another folder of web files, for pictures of an older version. LOOK=1: only pictures.
"""
import importlib.util, json, os, sys
from playwright.sync_api import sync_playwright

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
    if (e.matches('.info-toggle, .hall-chat-resizer, .ui-slider-handle')) return;    // larger than they look, or no aim needed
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
        page.frame_locator(".join-deck-editor iframe").locator("#joinFixBar").wait_for()
        page.wait_for_timeout(1200)
        h.picture(page, name + "-editor")
        h.check(name + ": the deck editor over a form is as wide as a computer's and fits the screen", page.evaluate("() => { const f = document.querySelector('.join-deck-editor iframe'), r = f.getBoundingClientRect(); return f.contentWindow.innerWidth === 980 && Math.round(r.right) === innerWidth && Math.abs(r.bottom - innerHeight) < 2; }"))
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
    """Phones have a layout of their own there (deckWorkbench.js); a tablet has the one of a computer."""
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
    page = h.open_page(browser, server(), "deckBuild.html", 768, 1024, phone=True)
    h.picture(page, "deckbuilder-768")
    h.close(page)


if __name__ == "__main__":
    with sync_playwright() as playwright:
        chromium = playwright.chromium.launch()
        for name, part in (("phone", phone), ("sideways", sideways), ("tablet", tablet), ("windows", windows), ("flow", flow), ("desktop", desktop), ("deckbuilder", deckbuilder)):
            if not ONLY or name in ONLY:
                part(chromium)
        chromium.close()
    sys.exit(1 if h.check.failed else 0)
