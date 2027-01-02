#!/usr/bin/env python3
"""Browser checks of the format the deck builder opens on. Needs Python Playwright; no server.

    tools/deck-start-format-check.py [folder for pictures]
"""
import importlib.util, json, os, sys, urllib.parse
from check_browser import launch, sync_playwright

spec = importlib.util.spec_from_file_location("hall_check", os.path.join(os.path.dirname(os.path.abspath(__file__)), "hall-browser-check.py"))
hall = importlib.util.module_from_spec(spec)
spec.loader.exec_module(hall)
FORMAT = "$('#formatSelect').val()"


def cards(server):
    return [q.get("filter", "") for m, path, q, f in server.asked if path.startswith("/collection/")]


HOLD = """Object.defineProperty(window, 'GempSwccgDeckBuildingUI', {configurable: true, set(real) {
    const held = function () { return window.UI = new real(...arguments); };
    held.prototype = real.prototype;
    Object.defineProperty(window, 'GempSwccgDeckBuildingUI', {value: held, writable: true}); }})"""


class Holding:
    def __init__(self, browser):
        self.browser = browser

    def new_page(self, **more):
        page = self.browser.new_page(**more)
        page.add_init_script(HOLD)
        return page


def main():
    with sync_playwright() as p:
        browser, server = launch(p), hall.Server()

        def visit(url="deckBuild.html", **more):
            server.asked.clear()
            return hall.open_page(Holding(browser), server, url, **more)

        def choose(page, code, select="formatSelect"):
            """As a player does: in the list of the picker."""
            page.locator(f"#{select} + .sp-button").click()
            page.fill(".sp-search", page.locator(f"#{select} option[value={code}]").text_content())
            page.keyboard.press("Enter")

        def leave(page):
            # Playwright does not pass on what a page sends while it is left, so it is noted down and handed to the server here
            page.evaluate("() => { navigator.sendBeacon = (url, body) => { localStorage.sent = JSON.stringify([url, body.toString()]); return true; }; }")
            page.goto("http://page.test/gemp-swccg/css/gemp-001/hotkeys.css")  # at once, as a player may
            errors, sent = page.errors, page.evaluate("localStorage.sent")
            if sent:
                url, body = json.loads(sent)
                server.answer("POST", url.split("/gemp-swccg-server")[1], {}, dict(urllib.parse.parse_qsl(body)))
            page.wait_for_timeout(300)
            page.close()
            hall.check("no script error", not errors, errors)

        page = visit()
        hall.check("nothing saved: opens as always, cards asked for once, nothing written", page.evaluate(FORMAT) == "anything_goes" and len(cards(server)) == 1 and not server.saved, [page.evaluate(FORMAT), cards(server), server.saved])
        hall.check("there is nothing to set about it", page.locator(".startFormat").count() == 0)
        hall.picture(page, "closed-1280")
        choose(page, "classic")
        page.wait_for_timeout(600)
        leave(page)
        page = visit()
        hall.check("opens on the last format; its cards are asked for once", page.evaluate(FORMAT) == "classic" and len(cards(server)) == 1 and "format:classic" in cards(server)[0], [page.evaluate(FORMAT), cards(server)])
        choose(page, "jawa")
        leave(page)
        page = visit()
        hall.check("AC2: opened on classic, changed to Jawa and left at once: opens on Jawa", page.evaluate(FORMAT) == "jawa", [page.evaluate(FORMAT), server.saved])
        hall.picture(page, "ac2-last-1280")

        page.click("#formatSelect ~ .sp-clear")
        page.wait_for_timeout(500)
        hall.check("one press clears the format: all cards are asked for, and the cross is gone", page.evaluate(FORMAT) == "anything_goes" and "format:anything_goes" in cards(server)[-1] and page.locator("#formatSelect ~ .sp-clear").is_hidden(), [page.evaluate(FORMAT), cards(server)[-1:]])
        choose(page, "jawa")
        page.wait_for_timeout(300)
        hall.check("the cross is back with a format", page.locator("#formatSelect ~ .sp-clear").is_visible())
        hall.picture(page, "clear-1280")

        def opened(page, name, format=None):
            """A deck as the server sends it is opened."""
            page.evaluate("""([name, format]) => UI.setupDeck(new DOMParser().parseFromString("<deck" + (format ? " format='" + format + "'" : "") + "><card blueprintId='1_19' title='Luke'/></deck>", "text/xml"), name, false)""", [name, format])
            page.wait_for_timeout(500)

        server.saved["picker|deckformats"] = {"My Ewoks": "ewok", "Gone": "gone_format"}
        leave(page)
        page = visit()
        asked = len(cards(server))
        opened(page, "My Ewoks")
        hall.check("a deck opens with the format it was saved with; its cards are asked for once", page.evaluate(FORMAT) == "ewok" and len(cards(server)) == asked + 1 and "format:ewok" in cards(server)[-1], [page.evaluate(FORMAT), cards(server)])
        opened(page, "Never saved here")
        opened(page, "Gone")
        hall.check("a deck without one leaves the format alone", page.evaluate(FORMAT) == "ewok")
        opened(page, None, "Legacy")
        hall.check("a deck of the wiki or an event opens in the format it was played in", page.evaluate(FORMAT) == "legacy", page.evaluate(FORMAT))
        page.evaluate("UI.startFormat.deckSaved('My Ewoks')")
        page.wait_for_timeout(500)
        hall.check("saving a deck keeps the format with it, and it is the newest", list(server.saved["picker|deckformats"].items()) == [("Gone", "gone_format"), ("My Ewoks", "legacy")], server.saved)
        page.evaluate("UI.startFormat.renamed('My Ewoks', 'My Endor')")
        page.wait_for_timeout(500)
        hall.check("a new name keeps it too", server.saved["picker|deckformats"] == {"Gone": "gone_format", "My Endor": "legacy"}, server.saved)
        hall.check("AC3: no deck was written in all this", not [a for a in server.asked if a[0] == "POST" and a[1].startswith("/deck") and a[1] != "/deck/stats"])
        leave(page)
        server.saved["picker|deckbuilder"] = {"open": "chosen", "format": "legacy", "last": "jawa"}
        page = visit()
        hall.check("a default chosen earlier no longer counts: the last one used opens", page.evaluate(FORMAT) == "jawa", page.evaluate(FORMAT))
        leave(page)

        before = dict(server.saved["picker|deckbuilder"])
        page = visit("deckBuild.html?joinFix=1&deckName=My+dark+deck&format=open")
        hall.check("the deck editor of a table's join screen keeps nothing", page.evaluate(FORMAT) == "anything_goes" and server.saved["picker|deckbuilder"] == before)
        leave(page)
        server.saved["picker|deckbuilder"] = {"last": "gone_format"}
        page = visit()
        hall.check("a format that is no longer there: opens as always", page.evaluate(FORMAT) == "anything_goes")
        leave(page)
        server.saved["picker|deckbuilder"] = {"last": "open"}
        page = visit("deckBuild.html?product=pack")
        hall.check("a link to a product still works", page.evaluate("$('#productSelect').val()") == "pack" and "product:pack" in cards(server)[-1], cards(server))
        leave(page)

        # the list of formats: the kinds, each with an arrow
        server.saved["picker|deckbuilder"] = {"last": "premiere_block_8_3"}
        page = visit()
        page.click("#formatSelect + .sp-button")
        page.wait_for_timeout(300)
        labels = lambda: page.locator(".sp-list .sp-label").all_text_contents()
        hall.check("every card on top, then the kinds, all closed", labels() == ["All current cards", "Anything Goes", "Decipher", "Virtual Modern", "Virtual Legacy", "Virtual Original", "Novelty"] and page.locator(".sp-turned").count() == 0, labels())
        hall.check("all of them are seen without scrolling", page.evaluate("() => { const l = document.querySelector('.sp-list'); return l.scrollHeight <= l.clientHeight + 1; }"))
        hall.check("the kind of the chosen format names it", page.locator(".sp-holds .sp-note").all_text_contents() == ["Chosen: Premiere - Virtual Block 8.3"], page.locator(".sp-holds").all_text_contents())
        hall.picture(page, "fold-1280")
        page.locator(".sp-fold", has_text="Virtual Modern").locator(".sp-option").click()
        hall.check("an arrow opens a kind", page.locator(".sp-turned").count() == 1 and "Open (no Episode VII)" in labels(), labels())
        row = page.locator(".sp-row", has=page.locator(".sp-label", has_text="Open (no Episode VII)"))
        hall.check("the page about a format is in its own row", row.locator(".sp-more").get_attribute("href") == "https://wiki.swccg.com/Open_(no_Episode_VII)" and page.locator(".sp-row", has_text="Open (no shields)").locator(".sp-more").count() == 1 and row.locator(".sp-more").is_visible(), row.inner_html())
        hall.picture(page, "fold-open-1280")
        page.locator(".sp-fold", has_text="Virtual Legacy").locator(".sp-option").click()
        hall.check("and closes the one before; Legacy is first in its own", page.locator(".sp-turned").count() == 1 and page.locator(".sp-inside .sp-label").first.text_content() == "Legacy", labels())
        hall.picture(page, "fold-legacy-1280")
        page.keyboard.press("ArrowLeft")
        hall.check("the left arrow key closes it", page.locator(".sp-turned").count() == 0)
        page.keyboard.press("ArrowRight")
        hall.check("and the right one opens it", page.locator(".sp-turned").count() == 1)
        page.keyboard.press("Escape")
        choose(page, "jawa")
        hall.check("typing finds in closed kinds too", page.evaluate(FORMAT) == "jawa", page.evaluate(FORMAT))
        leave(page)
        page = visit(width=390, height=844, phone=True, url="deckBuild.html?layout=art")
        page.click(".artFormat")
        page.wait_for_timeout(300)
        page.locator(".sp-fold", has_text="Virtual Modern").locator(".sp-option").tap()
        page.wait_for_timeout(200)
        hall.picture(page, "fold-phone")
        leave(page)
        browser.close()
    sys.exit(1 if getattr(hall.check, "failed", False) else 0)


main()
