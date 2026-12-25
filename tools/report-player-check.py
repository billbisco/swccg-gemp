#!/usr/bin/env python3
"""Browser checks of "Report a Player" in the Game Hall and of its reports in Admin. Needs Python Playwright; no server.

    tools/report-player-check.py [folder for pictures]
"""
import importlib.util, json, os, sys
from playwright.sync_api import sync_playwright

spec = importlib.util.spec_from_file_location("hall_check", os.path.join(os.path.dirname(os.path.abspath(__file__)), "hall-browser-check.py"))
hall = importlib.util.module_from_spec(spec)
spec.loader.exec_module(hall)
WORDS = "He said <b>no</b> <script>window.hacked = 1</script>"
REPORTS = [{"id": 8, "time": hall.NOW, "open": True, "reporter": "Luke", "reporterId": 12, "reported": "Leia <i>O</i>", "reportedId": 13, "reason": "abuse", "gameId": "", "note": WORDS, "replays": [], "running": False, "decksHidden": False},
           {"id": 7, "time": hall.NOW, "open": True, "reporter": "Luke", "reporterId": 12, "gameId": "g1", "format": "Open", "note": "A card is wrong", "log": "a line", "replays": [], "running": False, "decksHidden": False, "decks": []}]


class Server(hall.Server):
    status = 200

    def answer(self, method, path, query, form):
        if path == "/hall/players":
            return "application/json", '{"players":["Leia Organa"]}'
        if path == "/bugReports":
            return "application/json", json.dumps({"available": True, "open": 2, "done": 0, "reports": REPORTS})
        if path == "/bugReports/player":
            self.asked.append((method, path, query, form))
            return "application/json", '{"saved":true}'
        return super().answer(method, path, query, form)

    def sent(self):
        return [form for method, path, query, form in self.asked if path == "/bugReports/player"]


def run(browser, width, height):
    server = Server()
    page = hall.open_page(browser, server, "hall.html", width, height)
    button = page.locator("#report-player-button")
    order = page.evaluate("() => [...document.querySelectorAll('#infoButtons > *')].map((e) => e.id).slice(0, 2)")
    hall.check(f"{width}: the button is beside Report a Bug, with its icon", order == ["bug-button", "report-player-button"] and button.is_visible()
               and "person-report.svg" in page.evaluate("() => getComputedStyle(document.querySelector('#report-player-button .icon-report')).backgroundImage"), order)
    bug, mine = page.locator("#bug-button").bounding_box(), button.bounding_box()
    hall.check(f"{width}: it looks like the other", bug["height"] == mine["height"], (bug, mine))
    hall.picture(page, f"bar-{width}")
    button.click()
    box = page.locator(".bug-report")
    says = lambda: page.locator("#reportPlayer .br-message").inner_text()
    send = box.get_by_role("button", name="Send report")
    at = box.bounding_box()
    hall.check(f"{width}: the form fits the screen", at["x"] >= 0 and at["y"] >= 0 and at["x"] + at["width"] <= width and at["y"] + at["height"] <= height, at)
    hall.check(f"{width}: it says who reads it and what to write", all(w in box.inner_text() for w in ("Only the admins", "The player is not told", "link of its replay")), box.inner_text())
    send.click()
    hall.check(f"{width}: without a name nothing is sent", "name the player" in says() and not server.sent(), says())
    page.locator("#reportPlayerName").press_sequentially("Leia", delay=30)
    page.wait_for_timeout(700)
    page.locator(".ui-autocomplete:visible li", has_text="Leia Organa").first.click()
    hall.check(f"{width}: a name can be chosen from the list", page.input_value("#reportPlayerName") == "Leia Organa", page.input_value("#reportPlayerName"))
    send.click()
    hall.check(f"{width}: without a reason or words nothing is sent", "choose a reason" in says() and not server.sent(), says())
    page.select_option("#reportPlayerReason", "abuse")
    page.fill("#reportPlayerNote", WORDS)
    hall.picture(page, f"form-{width}")
    for status, words in ((404, "no player"), (429, "last day"), (503, "can't save")):
        page.route("**/bugReports/player", lambda route, request, s=status: route.fulfill(status=s, body=""))
        send.click()
        page.wait_for_timeout(200)
        hall.check(f"{width}: {status} is explained, and the words stay", words in says() and page.input_value("#reportPlayerNote") == WORDS and send.is_enabled(), says())
        page.unroute("**/bugReports/player")
    send.click()
    page.wait_for_timeout(300)
    hall.check(f"{width}: it is sent once, and says so", server.sent() == [{"player": "Leia Organa", "reason": "abuse", "note": WORDS}] and "Report sent" in box.inner_text(), server.sent())
    box.get_by_role("button", name="Close", exact=True).last.click()
    hall.check(f"{width}: and closes", box.count() == 0)

    page.evaluate("() => $(\"<div style='position:absolute;top:0;left:0;right:0;z-index:50;background:#000;color:#fff'></div>\").appendTo('body').load('includes/admin/bugReports.html')")
    page.wait_for_timeout(1000)
    cards = page.locator(".bug-report-card")
    first = cards.first.inner_text()
    hall.check(f"{width}: Admin shows who, why and by whom, as text", all(w in first for w in ("player Leia <i>O</i>", "Player ID 13", "Insults or harassment", "from Luke", WORDS)) and not page.evaluate("() => window.hacked"), first)
    hall.check(f"{width}: without decks, log and replay; a problem in a game still has them", cards.first.locator("details").count() == 0 and "replay" not in first and cards.nth(1).locator("details").count() == 1 and "Game g1" in cards.nth(1).inner_text(), first)
    hall.picture(page, f"admin-{width}")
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
