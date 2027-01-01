#!/usr/bin/env python3
"""Browser checks of the replay links in the games of a league event. Needs Python Playwright; no server.

    tools/league-replays-check.py [folder for pictures]
"""
import importlib.util, json, os, sys
from playwright.sync_api import sync_playwright

spec = importlib.util.spec_from_file_location("hall_check", os.path.join(os.path.dirname(os.path.abspath(__file__)), "hall-browser-check.py"))
hall = importlib.util.module_from_spec(spec)
spec.loader.exec_module(hall)
WEEK = 7 * 86400000


def game(id, state, winner="", a="", b=""):
    return {"id": id, "format": "open", "playerA": "Leia", "playerB": "Luke", "light": "Luke", "windowStart": id * WEEK, "windowEnd": (id + 1) * WEEK,
            "closes": (id + 1) * WEEK, "state": state, "winner": winner, "aReplay": a, "bReplay": b, "problems": [], "tokens": [], "earlier": []}


GAMES = [game(1, "PLAYED", "Leia", "~game$leiasview", "~game$lukesview"), game(2, "FORFEIT", "Luke"), game(3, "PUBLISHED")]


class Server(hall.Server):
    def answer(self, method, path, query, form):
        if path == "/lr-event":
            return "application/json", json.dumps({"events": [{"id": 5, "name": "Players Championship", "league": "Players Championship", "status": "RUNNING"}]})
        if path == "/lr-event/5":
            return "application/json", json.dumps({"id": 5, "name": "Players Championship", "games": GAMES, "players": [{"name": "Leia"}, {"name": "Luke"}], "standings": [], "formats": []})
        if path.startswith("/lr-event"):
            return "application/json", "{}"
        return super().answer(method, path, query, form)


LINKS = "(root) => [...document.querySelectorAll(root + ' a')].filter((a) => /replayId|pairing=/.test(a.href)).map((a) => [a.textContent, a.href.replace('http://page.test', '')])"
EXPECTED = [["Luke", "/gemp-swccg/includes/league-game.html?pairing=1"], ["Replay", "/gemp-swccg/game.html?replayId=~game%24lukesview"],
            ["Leia", "/gemp-swccg/includes/league-game.html?pairing=1"], ["Replay", "/gemp-swccg/game.html?replayId=~game%24leiasview"],
            ["Luke", "/gemp-swccg/includes/league-game.html?pairing=2"], ["Leia", "/gemp-swccg/includes/league-game.html?pairing=2"]]


def run(browser, width, height):
    server = Server()
    page = hall.open_page(browser, server, "hall.html", width, height)
    page.evaluate("() => { location.hash = '#events'; }")
    page.wait_for_timeout(1500)
    page.evaluate("() => $('#eventsMain').tabs('option', 'active', 3)")
    page.wait_for_timeout(800)
    seen = page.evaluate(LINKS, "#championshipSchedule")
    hall.check(f"{width}: Events in the hall: each finished game has both replays, a forfeit none", seen == EXPECTED, seen)
    results = page.locator("#championshipSchedule table").last.locator("tr").nth(1).locator("td").all_inner_texts()
    hall.check(f"{width}: the result can still be read", results[4:5] == ["Loss Replay"] and results[7:8] == ["Win Replay"], results)
    page.locator("#championshipSchedule a", has_text="Replay").first.scroll_into_view_if_needed()
    hall.picture(page, f"league-hall-{width}")
    hall.check(f"{width}: no script errors in the hall", not page.errors, page.errors)
    page.evaluate("() => { hall.updateHall = () => {}; }")
    page.goto("http://page.test/gemp-swccg/includes/league.html?event=5")
    page.wait_for_timeout(1000)
    seen = page.evaluate(LINKS, "#leagueRoot")
    hall.check(f"{width}: the league's own page has the same links", seen == EXPECTED, seen)
    hall.picture(page, f"league-page-{width}")
    hall.check(f"{width}: no script errors on the league's page", not page.errors, page.errors)
    page.close()


if __name__ == "__main__":
    hall.OUT = sys.argv[1] if len(sys.argv) > 1 else None
    with sync_playwright() as p:
        browser = p.chromium.launch()
        for size in ((1280, 900), (390, 780)):
            run(browser, *size)
        browser.close()
    sys.exit(1 if hall.check.failed else 0)
