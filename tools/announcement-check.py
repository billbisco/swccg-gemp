#!/usr/bin/env python3
"""Browser checks of the announcement pop-up in the Game Hall and its form in General Admin. Needs Python Playwright; no server.

    tools/announcement-check.py [folder for pictures]
"""
import importlib.util, json, os, sys
from playwright.sync_api import sync_playwright

spec = importlib.util.spec_from_file_location("hall_check", os.path.join(os.path.dirname(os.path.abspath(__file__)), "hall-browser-check.py"))
hall = importlib.util.module_from_spec(spec)
spec.loader.exec_module(hall)
TEXT = ("The Winter Championship starts on Saturday at 18:00 UTC. Sign up in Events before Friday.\n\n"
        "Rules and prizes: https://www.example.com/winter?year=2027&round=1.\n<script>window.hacked = 1</script><b>Good luck!</b>")
NEWS = {"id": "n1", "title": "Winter <i>Championship</i>", "text": TEXT, "start": hall.NOW, "end": hall.NOW + 86400000}


class Server(hall.Server):
    due = None      # the announcement this player should see now
    refuse = None   # what the server finds wrong with the administrator's form

    def hall(self):
        return super().hall().replace("<hall ", '<hall announcement="%s" ' % self.due["id"], 1) if self.due else super().hall()

    def answer(self, method, path, query, form):
        if "/announcement" not in path:
            return super().answer(method, path, query, form)
        self.asked.append((method, path, query, form))
        reply = {}
        if path == "/announcement":
            reply = self.due or {}
        elif path in ("/announcement/read", "/announcement/later"):
            self.due = None
        elif path.startswith("/admin/announcement/p"):
            reply = {"error": self.refuse} if self.refuse else {"id": "a1", "title": form["title"], "text": form["text"], "start": int(form["start"] or hall.NOW), "end": int(form["end"])}
        return "application/json", json.dumps(reply)

    def sent(self, start="/announcement"):
        return [(path, form) for method, path, query, form in self.asked if path.startswith(start) and method == "POST"]


BOX = ".announcement-dialog"
seen = lambda page: page.locator(BOX).count()


def refresh(page, server):
    """The next answer of the hall."""
    page.wait_for_function("() => window.hall")
    for route in page.held[:]:
        page.held.remove(route)
        route.fulfill(body=server.hall(), content_type="text/xml")
    page.wait_for_timeout(1500)


def players(browser, width, height):
    server = Server()
    page = hall.open_page(browser, server, "hall.html", width, height)
    hall.check(f"{width}: nothing pops up without an announcement", seen(page) == 0 and not [a for a in server.asked if a[1] == "/announcement"])
    server.due = NEWS
    if page.locator("#hall-chat-toggle:visible").count():
        page.locator("#hall-chat-toggle").click()    # a phone's chat is behind a button
    page.locator(".chatTalk").focus()
    refresh(page, server)
    page.keyboard.type("jawa ")
    hall.check(f"{width}: who is typing goes on typing", page.input_value(".chatTalk") == "jawa " and seen(page) == 1, page.input_value(".chatTalk"))
    page.fill(".chatTalk", "")
    hall.check(f"{width}: it comes with the next answer of the hall", seen(page) == 1)
    hall.picture(page, f"popup-{width}")
    hall.check(f"{width}: title and text are shown as typed, as text", page.locator(BOX + " .ui-dialog-title").inner_text() == NEWS["title"] and page.locator(".announcement-text").text_content() == TEXT
               and page.evaluate("() => !window.hacked && !document.querySelector('.announcement-dialog script, .announcement-dialog b, .announcement-dialog i')"), page.locator(".announcement-text").text_content())
    links = page.evaluate("() => [...document.querySelectorAll('.announcement-text a')].map((a) => [a.getAttribute('href'), a.target, a.rel])")
    hall.check(f"{width}: the web address is a link, without the full stop", links == [["https://www.example.com/winter?year=2027&round=1", "_blank", "noopener noreferrer"]], links)
    box = page.locator(BOX).bounding_box()
    hall.check(f"{width}: it fits the screen", box["x"] >= 0 and box["y"] >= 0 and box["x"] + box["width"] <= width and box["y"] + box["height"] <= height, box)
    refresh(page, server)
    hall.check(f"{width}: the next answer does not open a second one", seen(page) == 1)
    page.locator(BOX).get_by_role("button", name="OK, got it").click()
    hall.check(f"{width}: OK closes it and says so once", seen(page) == 0 and server.sent() == [("/announcement/read", {"id": "n1"})], server.sent())
    server.due = NEWS   # an answer that was under way
    refresh(page, server)
    hall.check(f"{width}: an answer of the hall that was under way does not bring it back", seen(page) == 0)

    server.due = {**NEWS, "id": "n2", "title": "Second"}
    refresh(page, server)
    page.locator(BOX).get_by_role("button", name="Remind me in an hour").click()
    hall.check(f"{width}: Remind me asks for that", server.sent()[1:] == [("/announcement/later", {"id": "n2"})], server.sent())
    server.due = {**NEWS, "id": "n2", "title": "Second"}
    page.evaluate("() => { Announcement.quiet = {}; }")   # an hour later
    refresh(page, server)
    hall.check(f"{width}: and it comes back when the server says so", seen(page) == 1)
    page.locator(BOX + " .ui-dialog-titlebar-close").click()
    hall.check(f"{width}: closing it with the cross means later", server.sent()[2:] == [("/announcement/later", {"id": "n2"})], server.sent())

    server.due = {**NEWS, "id": "n3"}
    refresh(page, server)
    count, server.due = len(server.sent()), None
    refresh(page, server)
    hall.check(f"{width}: when it ends or was read in another window, it closes by itself", seen(page) == 0 and len(server.sent()) == count)
    server.due = {**NEWS, "id": "n4", "title": "W" * 80, "text": "A long line\n" * 80}
    refresh(page, server)
    box = page.locator(BOX).bounding_box()
    ok = page.locator(BOX).get_by_role("button", name="OK, got it").bounding_box()
    hall.check(f"{width}: the longest one still fits, with its buttons", box["y"] >= 0 and box["x"] + box["width"] <= width and ok["y"] + ok["height"] <= height, (box, ok))
    hall.picture(page, f"popup-longest-{width}")
    hall.check(f"{width}: no script errors", not page.errors, page.errors)
    hall.close(page)


def admin(browser, width, height):
    server = Server()
    page = hall.open_page(browser, server, "hall.html", width, height)
    page.evaluate("() => $(\"<div style='position:absolute;top:0;left:0;right:0;z-index:50;background:#000;color:#fff'></div>\").appendTo('body').load('includes/admin/generalAdmin.html')")
    page.wait_for_timeout(1000)
    form = page.locator("#announcement-admin")
    say = lambda: form.locator(".announcement-response").inner_text()
    now = lambda: form.locator(".announcement-current").inner_text()
    hall.check(f"{width}: the form says that there is none", "no announcement" in now() and not form.locator(".announcement-end").is_visible(), now())
    form.locator("[name=title]").fill(NEWS["title"])
    form.locator("[name=text]").fill(TEXT)
    form.locator(".announcement-preview").click()
    page.wait_for_timeout(300)
    hall.check(f"{width}: the preview is the players' pop-up", seen(page) == 1 and page.locator(".announcement-text").text_content() == TEXT and "Nobody else" in say(), say())
    form.scroll_into_view_if_needed()
    hall.picture(page, f"admin-preview-{width}")
    page.locator(BOX).get_by_role("button", name="OK, got it").click()
    asked = [path for path, sent in server.sent("/admin/announcement")]
    hall.check(f"{width}: the preview posts nothing and answers nothing", asked == ["/admin/announcement/preview"] and server.sent() == [], asked)
    server.refuse = "The end must be after the start, and not in the past."
    form.locator(".announcement-post").click()
    page.wait_for_timeout(200)
    hall.check(f"{width}: a refusal is shown with the form, which keeps its text", say() == server.refuse and form.locator("[name=text]").input_value() == TEXT, say())
    server.refuse = None
    form.locator(".announcement-post").click()
    page.wait_for_timeout(200)
    sent = server.sent("/admin/announcement/post")[-1][1]
    hours = (int(sent["end"]) - page.evaluate("() => Date.now()")) / 3600000
    hall.check(f"{width}: without other times it starts now and ends in a day", sent["start"] == "" and 23.9 < hours <= 24.1, sent)
    hall.check(f"{width}: the form shows what is posted", say() == "Posted." and NEWS["title"] in now() and form.locator(".announcement-end").is_visible(), now())
    form.scroll_into_view_if_needed()
    hall.picture(page, f"admin-{width}")
    page.once("dialog", lambda d: d.accept())
    form.locator(".announcement-end").click()
    page.wait_for_timeout(200)
    hall.check(f"{width}: End it now ends it", server.sent("/admin/announcement/end") != [] and "no announcement" in now(), now())
    hall.check(f"{width}: no script errors in the form", not page.errors, page.errors)
    hall.close(page)


if __name__ == "__main__":
    hall.OUT = sys.argv[1] if len(sys.argv) > 1 else None
    with sync_playwright() as p:
        browser = p.chromium.launch()
        for size in ((1280, 900), (390, 780)):
            players(browser, *size)
            admin(browser, *size)
        browser.close()
    sys.exit(1 if hall.check.failed else 0)
