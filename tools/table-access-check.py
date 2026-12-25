#!/usr/bin/env python3
"""Browser checks of who can join and who can watch a table. Needs Python Playwright; no server.

    tools/table-access-check.py [folder for pictures]
"""
import importlib.util, os, sys
from playwright.sync_api import sync_playwright

spec = importlib.util.spec_from_file_location("hall_check", os.path.join(os.path.dirname(os.path.abspath(__file__)), "hall-browser-check.py"))
hall = importlib.util.module_from_spec(spec)
spec.loader.exec_module(hall)
SEATS = '{"mode":"ffa3","label":"3 players","teams":0,"total":3,"taken":1,"host":"me","youAreHost":true,"yourSeat":1,"rules":[],"seats":[{"seat":1,"team":0,"state":"person","name":"me","deckSide":"DARK"},{"seat":2,"team":0,"state":"open"},{"seat":3,"team":0,"state":"open"}]}'


class Server(hall.Server):
    refuse = None

    def answer(self, method, path, query, form):
        if path == "/hall/players":
            self.asked.append((method, path, query, form))
            return "application/json", '{"players":["Leia Organa","Lando","Luke"]}'
        if self.refuse and method == "POST" and (path == "/hall" or path.endswith("/invite")):
            self.asked.append((method, path, query, form))
            return "text/xml", hall.xml("error", {"message": self.refuse})
        return super().answer(method, path, query, form)

    def last(self, path):
        return [form for method, p, query, form in self.asked if method == "POST" and p == path][-1:]


def row(page, number):
    return page.locator(f"#tablesDiv tr.table{number}").inner_text()


def buttons(page, number):
    return page.locator(f"#tablesDiv tr.table{number} td:last-child").locator("button, a").all_inner_texts()


def form(browser, width, height):
    server = Server()
    page = hall.open_page(browser, server, "hall.html", width, height)
    hall.play_form(page)
    names = lambda box: page.locator(f".table-access-names:has(#{box}) .invitee-list li span").all_inner_texts()
    seen = lambda css: page.locator(css).is_visible()
    hall.check(f"{width}: at first anyone can join and watch, and nothing more is asked", (page.input_value("#whoCanJoin"), page.input_value("#whoCanWatch"), seen("#inviteeInput"), seen("#watcherInput"), seen(".table-access-note")) == ("anyone", "anyone", False, False, False))
    hall.picture(page, f"form-{width}")
    page.evaluate("$(hall.playerDeckSelect).val($(hall.playerDeckSelect).find('option[value!=\"\"]').first().val()).trigger('change')")
    page.click("#create-unranked-table .play-submit-button:visible")
    page.wait_for_timeout(200)
    sent = server.last("/hall")
    keys = ("isInviteOnly", "invited", "isPrivate", "watch", "watchers")
    hall.check(f"{width}: an untouched form opens the table to all", [tuple(s[k] for k in keys) for s in sent] == [("false", "", "false", "anyone", "")], sent)

    hall.play_form(page)
    page.select_option("#whoCanJoin", "named")
    page.select_option("#whoCanWatch", "named")
    page.wait_for_timeout(2100)
    count = len(server.asked)
    page.click("#create-unranked-table .play-submit-button:visible")
    hall.check(f"{width}: named players without a name: the form says so and sends nothing", "who can join" in page.locator("#create-unranked-table .play-form-result").inner_text() and not [a for a in server.asked[count:] if a[1] == "/hall"], page.locator("#create-unranked-table .play-form-result").inner_text())
    for name in ("Leia Organa", "Han Solo", "leia organa"):
        page.fill("#inviteeInput", name)
        page.keyboard.press("Enter")
    page.fill("#inviteeInput", "Luke")
    page.fill("#watcherInput", "Lando")
    page.locator(".table-access-names:has(#watcherInput) .invitee-add").click()
    page.fill("#create-table-description", "Friday night")
    hall.check(f"{width}: names make a list, none twice", (names("inviteeInput"), names("watcherInput")) == (["Leia Organa", "Han Solo"], ["Lando"]), (names("inviteeInput"), names("watcherInput")))
    page.keyboard.press("Escape")
    hall.picture(page, f"form-named-{width}")
    if not page.locator("#create-unranked-table .play-submit-button:visible").count():
        hall.play_form(page)
    server.refuse = "There is no player named 'Han Solo'"
    page.click("#create-unranked-table .play-submit-button:visible")
    page.wait_for_timeout(200)
    sent = server.last("/hall")
    hall.check(f"{width}: both lists are sent, a name still in the box too; the description stays free", [tuple(s[k] for k in keys + ("tableDesc",)) for s in sent] == [("true", "Leia Organa, Han Solo, Luke", "true", "named", "Lando", "Friday night")], sent)
    hall.check(f"{width}: the server's refusal stays with the form", "Han Solo" in page.locator("#create-unranked-table .play-form-result").inner_text())
    page.select_option("#whoCanWatch", "nobody")
    hall.check(f"{width}: Nobody asks for no names and tells about administrators", not seen("#watcherInput") and seen(".table-access-note"))
    fits = page.evaluate("() => { const p = [...document.querySelectorAll('#create-table-popup .play-flow-panel')].find((e) => e.offsetWidth).getBoundingClientRect(); return [...document.querySelectorAll('.table-access *')].filter((e) => e.offsetWidth).every((e) => e.getBoundingClientRect().right <= p.right + 1); }")
    hall.check(f"{width}: it fits", fits and not page.errors, page.errors)
    hall.close(page)


def lists(browser, width, height):
    server, table = Server(), hall.table
    server.tables = [table("own", "WAITING", "open", ["me"], 1, playing="true", isInviteOnly="true", invited="Leia, Han", watch="nobody", youAreHost="true"),
                     table("big", "WAITING", "open", ["me"], 1, playing="true", isInviteOnly="true", invited="Leia", youAreHost="true", seats=SEATS),
                     table("mine2", "WAITING", "open", ["me"], 1, playing="true", youAreHost="true"),
                     table("asked", "WAITING", "open", ["friend"], 2, isInviteOnly="true", invitedYou="true", invited="me, Han", watch="named"),
                     table("closed", "WAITING", "open", ["stranger"], 3, isInviteOnly="true", invited="Han <b>x</b>"),
                     table("plain", "WAITING", "open", ["somebody"], 4)]
    page = hall.open_page(browser, server, "hall.html", width, height)
    page.wait_for_timeout(300)
    hall.check(f"{width}: only those invited see Join", ("Join table" in buttons(page, "asked"), "Join table" in buttons(page, "closed"), "Join table" in buttons(page, "plain")) == (True, False, True), [buttons(page, n) for n in ("asked", "closed", "plain")])
    hall.check(f"{width}: a table says who can join and watch", "Invite only: Leia, Han" in row(page, "own") and "Nobody can watch" in row(page, "own") and "Only named players can watch" in row(page, "asked") and "Invite only: Han" in row(page, "closed") and page.locator("#tablesDiv tr.tableclosed b").count() == 0
               and page.locator("#tablesDiv tr.tableplain .table-access-chip").count() == 0, [row(page, n) for n in ("own", "asked", "closed")])
    hall.check(f"{width}: the host can invite at a table that is not open to all, also a big one", ["Invite" in buttons(page, n) for n in ("own", "big", "mine2", "asked")] == [True, True, False, False], [buttons(page, n) for n in ("own", "big", "mine2", "asked")])
    hall.picture(page, f"list-{width}")
    page.locator("#tablesDiv tr.tableown .table-invite").click()
    page.fill("#inviteMoreInput", "Luke")
    server.refuse = "There is no player named 'Luke'"
    ask = page.locator(".ui-dialog:visible .ui-dialog-buttonpane button", has_text="Invite")
    ask.click()
    page.wait_for_timeout(300)
    hall.check(f"{width}: a refusal is shown and the window stays", "no player named" in page.locator(".table-invite-more .join-result").inner_text())
    hall.picture(page, f"invite-{width}")
    server.refuse = None
    ask.click()
    page.wait_for_timeout(300)
    hall.check(f"{width}: the names are sent and the window closes", server.last("/hall/own/invite") and server.last("/hall/own/invite")[0]["invited"] == "Luke" and page.locator(".table-invite-more").count() == 0, server.last("/hall/own/invite"))
    hall.check(f"{width}: no script error", not page.errors, page.errors)
    page.evaluate("hall.openCasualInvite('Leia')")
    page.wait_for_timeout(200)
    hall.check(f"{width}: 'Invite to table' opens a table for that player", page.input_value("#whoCanJoin") == "named" and page.locator(".invitee-list:visible li span").all_inner_texts() == ["Leia"])
    hall.close(page)


with sync_playwright() as p:
    chromium = p.chromium.launch()
    for size in ((1280, 1000), (390, 844)):
        form(chromium, *size)
        lists(chromium, *size)
    chromium.close()
sys.exit(1 if getattr(hall.check, "failed", False) else 0)
