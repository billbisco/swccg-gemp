#!/usr/bin/env python3
"""Browser checks of the format the deck builder opens on. Needs Python Playwright; no server.

    tools/deck-start-format-check.py [folder for pictures]
"""
import importlib.util, json, os, sys, urllib.parse
from playwright.sync_api import sync_playwright

spec = importlib.util.spec_from_file_location("hall_check", os.path.join(os.path.dirname(os.path.abspath(__file__)), "hall-browser-check.py"))
hall = importlib.util.module_from_spec(spec)
spec.loader.exec_module(hall)
FORMAT = "$('#formatSelect').val()"


def cards(server):
    return [q.get("filter", "") for m, path, q, f in server.asked if path.startswith("/collection/")]


def main():
    with sync_playwright() as p:
        browser, server = p.chromium.launch(), hall.Server()

        def visit(url="deckBuild.html", **more):
            server.asked.clear()
            return hall.open_page(browser, server, url, **more)

        def choose(page, code, select="formatSelect"):
            """As a player does: in the list of the picker."""
            page.locator(f"#{select} + .sp-button").click()
            page.fill(".sp-search", page.locator(f"#{select} option[value={code}]").text_content())
            page.keyboard.press("Enter")

        def leave(page):
            # Playwright does not pass on what a page sends while it is left, so it is noted down and handed to the server here
            page.evaluate("() => { navigator.sendBeacon = (url, body) => { localStorage.sent = JSON.stringify([url, body.toString()]); return true; }; }")
            page.goto("http://page.test/gemp-swccg/hotkeys.css")  # at once, as a player may
            errors, sent = page.errors, page.evaluate("localStorage.sent")
            if sent:
                url, body = json.loads(sent)
                server.answer("POST", url.split("/gemp-swccg-server")[1], {}, dict(urllib.parse.parse_qsl(body)))
            page.wait_for_timeout(300)
            page.close()
            hall.check("no script error", not errors, errors)

        page = visit()
        hall.check("nothing saved: opens as always, cards asked for once, nothing written", page.evaluate(FORMAT) == "anything_goes" and len(cards(server)) == 1 and not server.saved, [page.evaluate(FORMAT), cards(server), server.saved])
        hall.check("it says what it opens on", page.locator(".startFormat summary").text_content() == "Opens on: the last format I used")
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

        page.click(".startFormat summary")
        page.check(".startFormat input[value=chosen]")
        choose(page, "legacy", "startFormatSelect")
        page.wait_for_timeout(800)
        hall.check("choosing the default leaves this visit's format alone", page.evaluate(FORMAT) == "jawa" and server.saved["picker|deckbuilder"] == {"open": "chosen", "format": "legacy", "last": "jawa"}, server.saved)
        hall.picture(page, "setting-1280")
        fits = page.evaluate("() => { const t = document.querySelector('#filterTable').getBoundingClientRect(), c = document.querySelector('#normal-collection .card, #normal-collection').getBoundingClientRect(); return [t.bottom, c.top, document.querySelector('.startFormat').getBoundingClientRect().height]; }")
        hall.check("the cards move down below the opened setting", fits[2] > 50 and fits[1] >= fits[0] - 12, fits)
        leave(page)
        page = visit()
        hall.check("AC1: opens on the chosen default", page.evaluate(FORMAT) == "legacy" and page.locator(".startFormat summary").text_content() == "Opens on: Legacy", page.evaluate(FORMAT))
        hall.picture(page, "ac1-default-1280")
        choose(page, "ewok")
        page.wait_for_timeout(600)
        leave(page)
        page = visit()
        hall.check("another format for one visit does not change the default", page.evaluate(FORMAT) == "legacy")
        page.wait_for_timeout(600)
        page.click(".startFormat summary")
        page.check(".startFormat input[value=last]")
        page.wait_for_timeout(600)
        leave(page)
        page = visit()
        hall.check("back to the last format: the one in use then", page.evaluate(FORMAT) == "legacy" and server.saved["picker|deckbuilder"]["open"] == "last", server.saved)
        hall.check("AC3: no deck was written in all this", not [a for a in server.asked if a[0] == "POST" and a[1].startswith("/deck") and a[1] != "/deck/stats"])
        leave(page)

        before = dict(server.saved["picker|deckbuilder"])
        page = visit("deckBuild.html?joinFix=1&deckName=My+dark+deck&format=open")
        hall.check("the deck editor of a table's join screen has no such choice", page.locator(".startFormat").count() == 0 and page.evaluate(FORMAT) == "anything_goes" and server.saved["picker|deckbuilder"] == before)
        leave(page)
        server.saved["picker|deckbuilder"] = {"open": "chosen", "format": "gone_format"}
        page = visit()
        hall.check("a format that is no longer there: opens as always", page.evaluate(FORMAT) == "anything_goes")
        leave(page)
        server.saved["picker|deckbuilder"] = {"open": "last", "last": "open"}
        page = visit("deckBuild.html?product=pack")
        hall.check("a link to a product still works", page.evaluate("$('#productSelect').val()") == "pack" and "product:pack" in cards(server)[-1], cards(server))
        leave(page)
        page = visit(width=980, height=2120)  # a phone shows this page 980 wide, shrunk to its screen
        page.click(".startFormat summary")
        hall.picture(page, "setting-phone-980")
        leave(page)
        browser.close()
    sys.exit(1 if getattr(hall.check, "failed", False) else 0)


main()
