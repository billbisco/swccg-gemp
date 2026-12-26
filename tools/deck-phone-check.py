#!/usr/bin/env python3
"""Browser checks of the deck pages with a finger. Needs Python Playwright; no server.

    tools/deck-phone-check.py [folder for pictures]

On small and large phones, upright and on their side, and on a tablet: a deck of 60 cards has room, a card is found, read, added
and taken out by tapping, nothing hides that counts, and a slow server does not stop the page. The windows of both drafts and of the
merchant show the whole card with its button.
"""
import importlib.util, json, os, sys
from playwright.sync_api import sync_playwright

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import device_pages
spec = importlib.util.spec_from_file_location("deck_undo_check", os.path.join(HERE, "deck-undo-check.py"))
undo = importlib.util.module_from_spec(spec)
spec.loader.exec_module(undo)
hall, check = undo.hall, undo.check
FOLDER = sys.argv[1] if len(sys.argv) > 1 else None
SIZES = ((320, 568), (360, 668), (402, 681), (780, 275), (667, 331), (756, 352), (744, 1059), (1133, 670))
IN_SIGHT = "(e) => { const r = e.getBoundingClientRect(); return r.width > 8 && r.height > 8 && r.top >= -1 && r.left >= -1 && r.bottom <= innerHeight + 1 && r.right <= innerWidth + 1 && e.contains(document.elementFromPoint(r.left + r.width / 2, r.top + r.height / 2)); }"
COUNT = "() => $('#cards-in-deck .card').length"


class Server(undo.Server):
    def __init__(self):
        super().__init__()
        self.kept = {"Sixty": ([c for c in undo.NAMES for _ in range(10)], ["200_1"])}
        self.mine = [{"name": "Sixty", "side": "dark"}]

    def answer(self, method, path, query, form):
        if path == "/deck/cardDetails":
            return "application/json", json.dumps(device_pages.details(query["blueprintId"]))
        return super().answer(method, path, query, form)


def picture(page, name):
    if FOLDER:
        os.makedirs(FOLDER, exist_ok=True)
        page.screenshot(path=os.path.join(FOLDER, name + ".png"))


def seen(page, selector):
    e = page.locator(selector).first
    return e.count() > 0 and e.evaluate(IN_SIGHT)


def hold(page, selector):
    """A finger that stays on a card: its details."""
    page.locator(selector).first.evaluate("""async (e) => { const r = e.getBoundingClientRect(), at = {bubbles: true, cancelable: true, clientX: r.left + r.width / 2, clientY: r.top + r.height / 2};
      const t = new Touch({identifier: 1, target: e, clientX: at.clientX, clientY: at.clientY}); e.dispatchEvent(new TouchEvent('touchstart', {...at, touches: [t], targetTouches: [t], changedTouches: [t]}));
      await new Promise((done) => setTimeout(done, 900)); e.dispatchEvent(new TouchEvent('touchend', {...at, touches: [], targetTouches: [], changedTouches: [t]})); }""")
    page.wait_for_timeout(500)


def builder(browser, layout, width, height):
    name, server = "%s %dx%d" % (layout, width, height), Server()
    page = hall.open_page(browser, server, "deckBuild.html?layout=" + layout, width, height, phone=True, folded=True)
    file, phone, told = name.replace(" ", "-"), min(width, height) < 600, []
    page.on("dialog", lambda d: (told.append(d.message), d.accept()))
    if phone:
        check(name + ": an empty page shows all buttons", seen(page, "#manageDecks [data-word=Import]"))
    page.locator("#manageDecks [data-word='My decks']").tap()
    page.locator(".deckItemName").tap()
    page.wait_for_timeout(300)
    page.evaluate("$('.ui-dialog-content').dialog('close')")
    page.wait_for_timeout(400)
    check(name + ": the name of a deck opens it", page.evaluate(COUNT) == 60, page.evaluate(COUNT))
    picture(page, file + "-deck")
    room = page.evaluate("() => { const e = $('#deckList:visible, #cards-in-deck:visible')[0].getBoundingClientRect(); return [e.height, e.right]; }")
    check(name + ": the deck has half of the page, and its frame is in sight", room[0] >= height * (0.45 if height > 300 else 0.4) and room[1] <= width, room)
    if phone:
        check(name + ": the buttons needed most are there", all(seen(page, "#manageDecks [data-word='%s']" % w) for w in ("My decks", "Save", "Check", "More")) and page.locator("#manageDecks [data-word=Undo]").is_visible())
        page.locator("#deckMore").tap()
        page.wait_for_timeout(300)
        check(name + ": More shows the others", seen(page, "#manageDecks [data-word=Notes]") and seen(page, "#deckLayout"))
        picture(page, file + "-more")
        page.locator("#deckMore").tap()
        page.locator("#deckTabs [data-tab=cards]").tap()
        page.wait_for_timeout(300)
        check(name + ": the title, the filters and the cards are in sight together", seen(page, "#nameInput") and seen(page, "#deckFilters") and seen(page, "#normal-collection .card"))
        picture(page, file + "-cards")
        page.locator("#deckFilters").tap()
        page.wait_for_timeout(300)
        check(name + ": the filters open", page.locator("#sideSelect").is_visible())
        page.select_option("#sideSelect", index=1)
        page.locator("#deckFilters").tap()
        page.wait_for_timeout(300)
        check(name + ": a filter that is folded away is still told", "and 1 more" in page.locator("#deckFilters").inner_text() and not page.locator("#sideSelect").is_visible(), page.locator("#deckFilters").inner_text())
        page.wait_for_timeout(500)
    page.locator("#normal-collection .card .actionArea").first.tap()
    page.wait_for_timeout(300)
    check(name + ": a tap adds a card" + (", and the number of the deck says so" if phone else ""), page.evaluate(COUNT) == 61 and (not phone or "61" in page.locator("#deckTabs [data-tab=deck]").inner_text()))
    hold(page, "#normal-collection .card .actionArea")
    picture(page, file + "-card")
    check(name + ": the card, its cross and the button to add it are in sight", all(seen(page, s) for s in (".ui-dialog:visible .ui-dialog-titlebar-close", ".card-detail-main button")), [seen(page, s) for s in (".ui-dialog:visible .ui-dialog-titlebar-close", ".card-detail-main button")])
    page.locator(".card-detail-main button", has_text="Add to deck").tap()
    page.locator(".card-detail-main button", has_text="Take one out").tap()
    page.locator(".card-detail-main button", has_text="Take one out").tap()
    check(name + ": the window adds and takes out", page.evaluate(COUNT) == 60, page.evaluate(COUNT))
    box = page.evaluate("() => { const e = $('.ui-dialog:visible')[0].getBoundingClientRect(), c = $('.card-info-detailed')[0]; c.scrollTop = 1e6; $('#cardEffects')[0].scrollTop = 1e6; const b = $('.card-detail-report button')[0]?.getBoundingClientRect(); return [e.top, e.bottom, b ? b.bottom : 0]; }")
    check(name + ": the window ends in sight, also what is at its end", box[0] >= 0 and box[1] <= height and box[2] <= height, box)
    picture(page, file + "-card-end")
    page.locator(".ui-dialog:visible .ui-dialog-titlebar-close").tap()
    if phone:
        page.locator("#deckTabs [data-tab=deck]").tap()
    # A slow server: the page lives, and a second press sends nothing
    page.evaluate("() => { const ajax = $.ajax; window.sent = []; $.ajax = (o) => { if (o.type === 'POST' && /\\/deck$/.test(o.url)) { sent.push(o); const d = $.Deferred(); d.always = d.promise().always; window.answer = () => { o.success($.parseXML('<ok revision=\"2\"/>'), 'success', {getResponseHeader: () => null}); d.resolve(); }; return d.promise(); } return ajax(o); }; }")
    page.locator("#manageDecks [title='Save deck']").tap()
    page.locator("#manageDecks [title='Save deck']").tap()
    check(name + ": saving says so, once", page.evaluate("[sent.length, sent[0].async !== false, $('#manageDecks [title=\"Save deck\"]').attr('data-word')]") == [1, True, "Saving"])
    page.evaluate("answer()")
    check(name + ": saved", told[-1:] == ["Deck was saved"] and page.locator("#manageDecks [title='Save deck']").get_attribute("data-word") == "Save", told)
    check(name + ": no script errors", not page.errors, page.errors)
    hall.close(page)


def draft(browser, url, width, height):
    name = "%s %dx%d" % (url.split(".")[0], width, height)
    page = hall.open_page(browser, device_pages.Drafter(), url, width, height, phone=True)
    page.locator("#picksDiv .card .actionArea").first.tap()
    page.wait_for_timeout(400)
    picture(page, name.replace(" ", "-") + "-card")
    check(name + ": the card, the button that picks it and the cross are in sight", all(seen(page, s) for s in (".ui-dialog:visible .ui-dialog-titlebar-close", ".draftPick")), page.evaluate("$('.ui-dialog:visible')[0].getBoundingClientRect().toJSON()"))
    size = page.evaluate("() => { const e = $('.draftPicture .fullcard')[0].getBoundingClientRect(); return [e.top, e.bottom, e.height]; }")
    check(name + ": the whole card, as large as there is room", size[0] >= 0 and size[1] <= height and size[2] >= min(490, height * 0.5), size)
    page.set_viewport_size({"width": height, "height": width})
    page.wait_for_timeout(500)
    check(name + ": also after turning", seen(page, ".draftPick"))
    hall.close(page)


def merchant(browser, width, height):
    name = "merchant %dx%d" % (width, height)
    page = hall.open_page(browser, device_pages.Server(), "merchant.html", width, height, phone=True)
    page.locator("#cardList .card .actionArea").first.tap(position={"x": 60, "y": 60})
    page.wait_for_timeout(400)
    picture(page, name.replace(" ", "-") + "-card")
    size = page.evaluate("() => { const e = $('#card-image-content')[0].getBoundingClientRect(), w = $('.ui-dialog:visible')[0].getBoundingClientRect(); return [e.height, w.top, w.bottom, w.left, w.right]; }")
    check(name + ": the card is large, its window in sight", size[0] >= min(490, height * 0.5) and size[1] >= 0 and size[2] <= height and size[3] >= 0 and size[4] <= width, size)
    if width >= 700 and height >= 600:
        page.evaluate("$('.ui-dialog-content').dialog('close')")
        page.locator("#nameInput").tap()
        page.set_viewport_size({"width": width, "height": 340})
        page.wait_for_timeout(500)
        check(name + ": the field stays in sight over the keyboard", seen(page, "#nameInput"))
    hall.close(page)


with sync_playwright() as playwright:
    browser = playwright.chromium.launch()
    for width, height in SIZES:
        for layout in ("pictures", "list") if min(width, height) < 600 else ("pictures",):
            builder(browser, layout, width, height)
        for url in ("draft.html?tournamentId=x", "soloDraft.html?leagueType=x"):
            draft(browser, url, width, height)
        merchant(browser, width, height)
    browser.close()
sys.exit(1 if check.failed else 0)
