#!/usr/bin/env python3
"""Browser checks of the page of a card, the address of a format and the "Copy link" buttons (docs/share-links.md). Needs Python Playwright; no server.

    tools/share-links-check.py [folder for pictures]
"""
import importlib.util, json, os, sys
from playwright.sync_api import sync_playwright

spec = importlib.util.spec_from_file_location("hall_check", os.path.join(os.path.dirname(os.path.abspath(__file__)), "hall-browser-check.py"))
hall = importlib.util.module_from_spec(spec)
spec.loader.exec_module(hall)
ROOT = "http://page.test/gemp-swccg/"
NAME = "Darth <b>Vader</b>"
COPIED = "() => { window.copied = null; Object.defineProperty(navigator, 'clipboard', {configurable: true, value: {writeText: (t) => { window.copied = t; return Promise.resolve(); }}}); }"


def version(id, kind, label):
    return {"id": id, "kind": kind, "label": label, "code": "", "date": None, "source": None, "title": NAME, "horizontal": False, "testingText": None, "backSideTestingText": None}


def details(id):
    versions = [version("1_168", "current", "Current text"), version("1_168o", "older", "Original printing")]
    return {"id": id, "title": NAME, "errata": "", "version": next(v for v in versions if v["id"] == id), "texts": [{"heading": None, "text": "Text of " + id, "back": False}],
            "formats": [{"code": "open", "name": "Open", "playedText": None}], "versions": versions}


class Server(hall.Server):
    def answer(self, method, path, query, form):
        if path == "/deck/cardDetails" and query.get("blueprintId") in ("1_168", "1_168o"):
            return "application/json", json.dumps(details(query["blueprintId"]))
        return super().answer(method, path, query, form)


def copy(page, name, expected):
    page.evaluate(COPIED)
    page.get_by_role("button", name="Copy link", exact=True).first.click()
    page.wait_for_timeout(150)
    got = page.evaluate("() => window.copied")
    hall.check(name + ": Copy link", got == ROOT + expected and "Link copied." in page.locator(".copy-link-said").first.inner_text(), got)
    page.evaluate("() => Object.defineProperty(navigator, 'clipboard', {configurable: true, value: undefined})")
    page.get_by_role("button", name="Copy link", exact=True).first.click()
    hall.check(name + ": by hand where the browser does not allow it", page.locator(".copy-link-said input").first.input_value() == ROOT + expected)


def fits(page, name, phone):
    hall.check(name + ": fits the screen", page.evaluate("() => document.documentElement.scrollWidth <= innerWidth"))
    if phone:
        small = page.evaluate("() => [...document.querySelectorAll('main a, main button')].filter((e) => e.offsetParent && e.getBoundingClientRect().height < 39.5).map((e) => e.textContent)")
        hall.check(name + ": everything to press is 40 px high", not small, small[:8])


def run(browser, width, height):
    server, phone = Server(), width < 700
    page = hall.open_page(browser, server, "card.html?card=1_168", width, height)
    hall.check(f"{width}: a card opens by its address", page.inner_text("h1") == NAME and "Text of 1_168" in page.inner_text("main") and page.locator("main b", has_text="Vader").count() == 0)
    hall.check(f"{width}: with its picture, which has words", page.locator(".card-page-pictures img").first.get_attribute("alt") == NAME)
    hall.check(f"{width}: the title", page.title().startswith(NAME), page.title())
    copy(page, f"{width}: card", "card.html?card=1_168")
    fits(page, f"{width}: card", phone)
    hall.picture(page, f"card-{width}")
    page.get_by_role("button", name="Original printing").focus()
    page.keyboard.press("Enter")
    page.wait_for_timeout(400)
    hall.check(f"{width}: another version has its own address", page.url.endswith("card.html?card=1_168o") and "Text of 1_168o" in page.inner_text("main"), page.url)
    hall.check(f"{width}: and the keyboard stays in the list", page.evaluate("() => document.activeElement.getAttribute('aria-pressed')") == "true")
    page.go_back()
    page.wait_for_timeout(400)
    hall.check(f"{width}: Back", page.url.endswith("card=1_168") and "Text of 1_168\n" in page.inner_text("main") + "\n")
    server.failing = {"/deck/cardDetails": 404}
    page.goto(ROOT + "card.html?card=x")
    page.wait_for_timeout(500)
    hall.check(f"{width}: an unknown card", page.inner_text("h1") == "This card is not here", page.inner_text("main"))
    page.evaluate("() => document.documentElement.setAttribute('data-theme', 'light')")
    hall.check(f"{width}: the light theme", page.evaluate("() => getComputedStyle(document.body).backgroundColor") == "rgb(255, 255, 255)")
    server.failing = {}

    page.goto(ROOT + "formats.html?format=ewok")
    page.wait_for_selector("#format-ewok .fd-body dl")
    hall.check(f"{width}: a format opens by its address, which stays", page.url == ROOT + "formats.html?format=ewok", page.url)
    copy(page, f"{width}: format", "formats.html?format=ewok")
    fits(page, f"{width}: format", False)
    page.goto(ROOT + "formats.html#format-ewok")
    page.wait_for_selector("#format-ewok .fd-body dl")
    hall.check(f"{width}: an old link gets the address that has a preview", page.url == ROOT + "formats.html?format=ewok", page.url)
    page.evaluate("() => { location.hash = '#help/formats?compare=ewok&with=jawa'; }")
    page.wait_for_timeout(500)
    hall.check(f"{width}: a comparison names no single format", "?format=" not in page.url and "compare=ewok" in page.url, page.url)
    hall.check(f"{width}: no script errors", not page.errors, page.errors)
    hall.close(page)


if __name__ == "__main__":
    hall.OUT = sys.argv[1] if len(sys.argv) > 1 else None
    with sync_playwright() as p:
        browser = p.chromium.launch()
        for size in ((1280, 900), (390, 780)):
            run(browser, *size)
        browser.close()
    sys.exit(1 if hall.check.failed else 0)
