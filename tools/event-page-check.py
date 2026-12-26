#!/usr/bin/env python3
"""Browser checks of the page of an event (event.html) and of the ways to it. Needs Python Playwright; no server.

    tools/event-page-check.py [folder for pictures]
"""
import importlib.util, json, os, sys
from check_browser import launch, sync_playwright

spec = importlib.util.spec_from_file_location("hall_check", os.path.join(os.path.dirname(os.path.abspath(__file__)), "hall-browser-check.py"))
hall = importlib.util.module_from_spec(spec)
spec.loader.exec_module(hall)
BAD = "<b>Lando</b> & sons"
AT = 1794822346493


def standing(player, place, won, lost, **more):
    return {"player": player, "standing": place, "points": won, "played": won + lost, "won": won, "lost": lost, "opponentWin": "50%", **more}


def game(id, round, dark, light, winner, why, state="played", sides=True):
    return {"id": id, "round": round, "dark": dark, "light": light, "sides": sides, "winner": winner, "why": why, "at": AT if winner else None, "state": state}


CUP = {"id": "cup", "kind": "tournament", "name": "Autumn <i>Open</i>", "format": "Open", "options": "", "over": True, "start": AT, "round": 2, "decks": True,
       "standings": [standing("Leia", 1, 2, 0, deck="t11"), standing(BAD, 2, 1, 1, plainDeck=BAD), standing("Han", 3, 0, 1, dropped=True)],
       "games": [game("m1", 1, BAD, "Leia", "Leia", BAD + " conceded."), game("m2", 1, "Han", None, None, None, "bye", False), game("m3", 2, "Leia", BAD, None, None, "none", False)]}
LEAGUE_GAME = {"id": 1, "format": "open", "playerA": "Leia", "playerB": "Luke", "light": "Luke", "windowStart": AT, "windowEnd": AT, "closes": AT, "state": "PLAYED", "winner": "Leia",
               "aReplay": "41$a", "bReplay": "", "problems": [], "tokens": [], "earlier": [], "how": "Luke conceded.", "playedAt": AT}
CHANGE = {"actor": "Director", "action": "void-pairing", "reason": "It was there twice"}
LR = {"id": 5, "name": "Challenger League", "formats": [], "players": [{"name": "Leia"}, {"name": "Luke"}, {"name": "Han"}], "standings": [{"player": "Leia", "wins": 1, "losses": 0}],
      "games": [LEAGUE_GAME, {**LEAGUE_GAME, "id": 2, "playerA": "Han", "state": "VOID", "winner": "", "aReplay": "", "how": None, "playedAt": None, "lastChange": CHANGE},
                {**LEAGUE_GAME, "id": 3, "state": "PUBLISHED", "winner": "", "aReplay": "", "how": None, "playedAt": None}]}


class Server(hall.Server):
    def answer(self, method, path, query, form):
        if path == "/eventHistory/event":
            return "application/json", json.dumps(CUP)
        if path == "/lr-event/5":
            return "application/json", json.dumps(LR)
        if path == "/tournament/cup":
            return "text/xml", hall.xml("tournament", {"id": "cup", "name": CUP["name"], "format": "Open", "options": "", "collection": "All cards", "round": 2, "stage": "Finished"},
                                        "".join(hall.xml("tournamentStanding", {"player": r["player"], "standing": r["standing"], "points": r["points"], "gamesPlayed": r["played"], "opponentWin": "50%"}) for r in CUP["standings"]))
        return super().answer(method, path, query, form)


def go(page, address):
    page.goto("http://page.test/gemp-swccg/" + address)
    page.wait_for_timeout(700)


def fits(page, name, phone):
    hall.check(name + ": fits the screen", page.evaluate("() => document.documentElement.scrollWidth <= innerWidth"))
    if phone:
        small = page.evaluate("() => [...document.querySelectorAll('a')].filter((a) => a.offsetParent && a.getBoundingClientRect().height < 39.5).map((a) => a.textContent)")
        hall.check(name + ": every link is 40 px high", not small, small)


def run(browser, width, height):
    server, phone = Server(), width < 700
    page = hall.open_page(browser, server, "event.html?event=cup", width, height)
    page.wait_for_timeout(500)
    text = page.inner_text("main")
    hall.check(f"{width}: names are text", BAD in text and "Autumn <i>Open</i>" in text and not page.locator("main b, main i").count(), text[:200])
    hall.check(f"{width}: three players, three games", page.locator(".standings tr").count() == 4 and page.locator(".ep-games li").count() == 3)
    # line by line, for WebKit leaves out a space where a line is broken
    lines = [" ".join(line.replace("against", "against ").split()) for line in page.locator(".ep-games li").all_inner_texts()]
    hall.check(f"{width}: who won, how, and what has no result", lines[0].startswith(f"Leia (Light) won against {BAD} (Dark) {BAD} conceded. 16 Nov 2026")
               and lines[1].startswith("Han had a bye") and "This game has no result." in lines[2], lines)
    hall.check(f"{width}: the decks of the event", page.get_by_role("link", name="The decks of this event").get_attribute("href") == "decks.html?event=cup")
    hall.check(f"{width}: every head of the table has its scope", page.locator(".standings th").count() == page.locator(".standings th[scope=col]").count())
    fits(page, f"{width}: event", phone)
    hall.picture(page, f"event-{width}")
    # by keyboard to a player, and back
    page.locator(".standings a").nth(1).focus()
    page.keyboard.press("Enter")
    page.wait_for_timeout(700)
    hall.check(f"{width}: a player has an address", "&player=" in page.url and page.inner_text("h1") == BAD, page.url)
    hall.check(f"{width}: only the games of that player", page.locator(".ep-games li").count() == 2)
    deck = page.locator("a", has_text="The deck of").get_attribute("href")
    hall.check(f"{width}: the deck by its plain list", deck.endswith("/tournament/cup/deck/%3Cb%3ELando%3C%2Fb%3E%20%26%20sons/html"), deck)
    hall.check(f"{width}: the title names both", page.title().startswith(BAD + " - Autumn"), page.title())
    fits(page, f"{width}: player", phone)
    page.go_back()
    page.wait_for_timeout(700)
    hall.check(f"{width}: Back leads to the event", page.inner_text("h1") == CUP["name"])
    page.locator(".ep-open").first.click()
    page.wait_for_timeout(700)
    hall.check(f"{width}: a game has an address", page.url.endswith("&game=m1") and "won against" in page.inner_text("main"), page.url)
    fits(page, f"{width}: game", phone)
    page.evaluate("() => document.documentElement.setAttribute('data-theme', 'light')")
    hall.check(f"{width}: the light theme", page.evaluate("() => getComputedStyle(document.body).backgroundColor") == "rgb(255, 255, 255)")
    server.failing = {"/eventHistory/event": 404}
    go(page, "event.html?event=other")
    hall.check(f"{width}: an unknown event", page.inner_text("h1") == "This event is not here")
    server.failing = {}

    go(page, "event.html?event=lr5&player=Leia")
    hall.check(f"{width}: a long league has its own page", page.url.endswith("/includes/league.html?event=5&player=Leia"), page.url)
    hall.check(f"{width}: the player is chosen", page.locator("select[aria-label=Player]").input_value() == "Leia")
    text = page.inner_text("#leagueRoot")
    hall.check(f"{width}: how it was won, and what is still to play", "Luke conceded. Played 2026-11-16" in text and "Not yet played" in text and "twice" not in text, text[-500:])
    page.locator("select[aria-label=Player]").select_option("all")
    text = page.inner_text("#leagueRoot")
    hall.check(f"{width}: the choice is in the address", page.url.endswith("&player=all"), page.url)
    hall.check(f"{width}: a cancelled game has the reason", "Cancelled" in text and "It was there twice" in text, text[-500:])
    fits(page, f"{width}: league", phone)
    hall.check(f"{width}: no script errors", not page.errors, page.errors)
    page.close()

    page = hall.open_page(browser, server, "hall.html", width, height)
    page.wait_for_timeout(800)
    links = page.evaluate("""() => { const xml = $.parseXML("<t>" + ["Leia", "Han"].map((p, i) => `<tournamentStanding player='${p}' standing='${i + 1}' points='1' gamesPlayed='1' opponentWin='50%'/>`).join("") + "</t>");
        const table = TournamentResultsUI.prototype.createStandingsTable(xml.getElementsByTagName("tournamentStanding"), "cup");
        return [...table.find("a")].map((a) => a.getAttribute("href")); }""")
    hall.check(f"{width}: names in the hall's standings lead to the player's games", len(links) == 2 and links[0].endswith("event.html?event=cup&player=Leia"), links)
    hall.close(page)


if __name__ == "__main__":
    hall.OUT = sys.argv[1] if len(sys.argv) > 1 else None
    with sync_playwright() as p:
        browser = launch(p)
        for size in ((1280, 900), (390, 780)):
            run(browser, *size)
        browser.close()
    sys.exit(1 if hall.check.failed else 0)
