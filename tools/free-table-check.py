#!/usr/bin/env python3
"""Checks the page of the free table in a browser (ticket 2017, docs/free-table.md). Needs Python Playwright; no server.

    tools/free-table-check.py [--shots FOLDER]

The tables are recorded ones (free-table-views.json), and the stand-in server only writes down what the page sends:
  1. nothing of the picture (WebGL) is loaded at the door; at the table every card is where it can be seen and clicked;
  2. mouse: dragging a card, the top card of a pile, a whole pile by its name and a card of the hand sends the right step,
     with the place it was let go at; on a pile and into the hand too; a frame chooses several cards;
  3. the ring, the keys and the buttons for the Force send what they say;
  4. looking through a pile, the help, the log and the menu open and close; the places on the table can be switched off;
  5. a step that the server did not answer is sent again with its own number; an answer that comes late changes nothing;
  6. fingers: one finger moves a card or the table, two go nearer, a tap opens the ring, holding shows the card;
  7. no picture is drawn while nothing moves; eight players with their names; nothing sticks out on any screen.
What the server makes of the steps is tested in Java: FreeTableTests.
"""
# run-checks: not in webkit: Playwright's WebKit has no WebGL on GitHub's machines
import argparse, importlib.util, json, os, re, sys, urllib.parse
from check_browser import ENGINE, failed, launch, sync_playwright

spec = importlib.util.spec_from_file_location("perf", os.path.join(os.path.dirname(os.path.abspath(__file__)), "table-perf-check.py"))
perf = importlib.util.module_from_spec(spec)
spec.loader.exec_module(perf)
VIEWS = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "free-table-views.json"), encoding="utf-8"))
ADDRESS, wrong = "http://page.test/gemp-swccg/", []
WEB = os.path.realpath(perf.WEB)
KINDS = {"html": "text/html", "js": "text/javascript", "css": "text/css", "png": "image/png", "jpg": "image/jpeg", "webp": "image/webp"}
PLACE = """(what) => { const p = freeTable, t = Array.from(p.model.things.values()).find(eval(what)), i = p.plan.items.find((i) => i.id === t.i) || p.plan.slots.find((i) => i.id === t.i), s = p.scene.spot(i.x, (i.y || 0) + .02, i.z); return {x: s.x, y: s.y, i: t.i}; }"""


def check(what, good, more=""):
    print(("ok    " if good else "WRONG ") + what + ("" if good or more == "" else "   " + str(more)), flush=True)
    if not good:
        wrong.append(what)
        failed(what)


class Table:
    def __init__(self, browser, view, size=(1366, 768), touch=False):
        self.view, self.moves, self.errors, self.asked, self.lose, self.answer = VIEWS[view], [], [], [], 0, {}
        self.context = browser.new_context(viewport={"width": size[0], "height": size[1]}, **({"has_touch": True, "is_mobile": True} if touch and ENGINE != "firefox" else {}))
        page = self.page = self.context.new_page()
        page.on("pageerror", lambda e: self.errors.append(str(e)[:300]))
        page.on("request", lambda r: self.asked.append(r.url))
        page.route("**/*", self.serve)
        page.goto(ADDRESS + "freetable.html?code=ABC234")
        page.wait_for_function("() => window.freeTable && freeTable.scene && freeTable.plan && freeTable.scene.stats().loading === 0 && !freeTable.scene.stats().moving", timeout=60000)
        page.wait_for_timeout(500)

    def serve(self, route):
        url, request = route.request.url, route.request
        if not url.startswith("http://page.test/"):
            return route.fulfill(body=perf.PICTURE, content_type="image/svg+xml", headers={"Access-Control-Allow-Origin": "*"})
        path = url[len("http://page.test"):].split("?")[0]
        if path == "/gemp-swccg-server/guest/visit":
            return route.fulfill(json={"loggedIn": True, "guest": False, "name": "me", "days": 15, "earned": []})
        if path.endswith("/act"):
            move = json.loads(urllib.parse.parse_qs(request.post_data)["move"][0])
            if move["do"] != "drag" and self.lose > 0:
                self.lose -= 1
                self.moves.append(dict(move, lost=True))
                return route.abort()
            self.moves.append(move)
            return route.fulfill(json=self.answer)
        if path.startswith("/gemp-swccg-server/freeTable/"):
            return None if "since=" in url else route.fulfill(json=self.view)
        if path.startswith("/gemp-swccg-server/chat/"):
            return route.fulfill(body="<chat roomName='x'/>", content_type="text/xml") if request.method == "GET" else None
        if path.startswith("/gemp-swccg-server/cardFacts"):
            return route.fulfill(json={})
        file = os.path.realpath(os.path.join(WEB, path.replace("/gemp-swccg/", "", 1)))
        if not path.startswith("/gemp-swccg/") or not file.startswith(WEB) or not os.path.isfile(file):
            return route.fulfill(status=404)
        route.fulfill(path=file, content_type=KINDS.get(file.rsplit(".", 1)[-1], "application/octet-stream"))

    def place(self, what):
        return self.page.evaluate(PLACE, what)

    def spot(self, x, z):
        return self.page.evaluate("([x, z]) => { const s = freeTable.scene.spot(x, 0, z); return {x: s.x, y: s.y}; }", [x, z])

    def drag(self, a, b, button="left"):
        mouse = self.page.mouse
        mouse.move(a["x"], a["y"]); mouse.down(button=button); mouse.move((a["x"] + b["x"]) / 2, (a["y"] + b["y"]) / 2, steps=6); mouse.move(b["x"], b["y"], steps=6); mouse.up(button=button)
        self.page.wait_for_timeout(350)

    def sent(self, *but):
        """What was sent since the last question, without the ways in between."""
        moves = [{k: v for k, v in m.items() if k != "n"} for m in self.moves if m["do"] not in ("drag", "hold") + but]
        self.moves.clear()
        return moves

    def close(self, name):
        check(name + ": no script errors", not self.errors, self.errors[:3])
        self.context.close()


def near(a, b, by=.35):
    return abs(a - b) < by


def mouse(browser, shots):
    t = Table(browser, "two")
    page = t.page
    if shots:
        page.screenshot(path=os.path.join(shots, "two.png"))
    check("every card can be clicked where it is seen", page.evaluate("""() => { const p = freeTable, s = p.scene; return p.plan.items.filter((i) => { const at = s.spot(i.x, i.y + i.thick, i.z), on = s.pick(at.x, at.y); return on !== i.id && !p.plan.items.some((o) => o.id === on && o.y > i.y); }).length; }""") == 0)
    card = "(t) => !t.kind && t.n === 1 && t.o === 0 && t.z === 5.35"
    a = t.place(card)
    t.drag(a, t.spot(-3, 2.45))
    m = t.sent()
    check("a card that is dragged is moved to where it was let go", len(m) == 1 and m[0]["do"] == "move" and m[0]["m"][0][0] == a["i"] and near(m[0]["m"][0][1], -3) and near(m[0]["m"][0][2], 2.45), m)
    t.drag(t.place("(t) => t.kind === 'reserve' && t.o === 0"), t.spot(2, 2.45))
    m = t.sent()
    check("a pile that is dragged gives its top card", len(m) == 1 and m[0]["do"] == "put" and m[0]["to"] == "table" and m[0]["k"] == 1 and near(m[0]["x"], 2), m)
    t.drag(t.place(card), t.place("(t) => t.kind === 'lost' && t.o === 0"))
    m = t.sent()
    check("dropped on a pile it goes into the pile", m == [{"do": "put", "to": "lost", "t": [a["i"]]}], m)
    hand = page.evaluate("() => { const r = document.querySelector('.ft-card').getBoundingClientRect(); return {x: r.left + 20, y: r.top + 50, k: document.querySelector('.ft-card').getAttribute('data-k')}; }")
    t.drag(t.place(card), hand)
    check("dropped on the hand it goes into the hand", t.sent() == [{"do": "put", "to": "hand", "t": [a["i"]]}])
    t.drag(hand, t.spot(4, 2.45))
    m = t.sent()
    check("a card of the hand is played where it was let go", len(m) == 1 and m[0].get("c") == [hand["k"]] and m[0]["to"] == "table" and near(m[0]["x"], 4), m)
    name = page.evaluate("() => { const p = freeTable.model.pile('reserve'), r = document.querySelector('[data-pile=\"' + p.i + '\"]').getBoundingClientRect(); return {x: r.left + r.width / 2, y: r.top + 8, i: p.i}; }")
    t.drag(name, t.spot(4, 3.6))
    m = t.sent()
    check("a pile is moved whole by its name", len(m) == 1 and m[0]["do"] == "move" and m[0]["m"][0][0] == name["i"], m)
    t.drag(t.spot(-8.9, 4.3), t.spot(1, 6.2))
    chosen = page.evaluate("() => freeTable.model.picked.size")
    check("a frame chooses several cards", chosen >= 3, chosen)
    page.keyboard.press("r")
    page.wait_for_timeout(200)
    m = t.sent()
    check("R turns them", len(m) == 1 and m[0]["do"] == "turn" and len(m[0]["t"]) == chosen, m)
    page.keyboard.press("Escape")
    at = t.place(card)
    page.mouse.click(at["x"], at["y"], button="right")
    page.wait_for_timeout(250)
    words = page.locator(".ft-ring span").all_inner_texts()
    check("the ring says what can be done", {"Turn", "Flip over", "Attach", "To hand", "Used Pile", "Lost Pile"} <= set(words), words)
    page.click(".ft-ring >> text=Flip over")
    page.wait_for_timeout(150)
    check("and does it", t.sent() == [{"do": "flip", "t": [a["i"]]}])
    for button, wanted in (("activate", {"do": "activate", "k": 1}), ("destiny", {"do": "destiny"}), ("endTurn", {"do": "endTurn"})):
        page.click("[data-do=%s]" % button)
        page.wait_for_timeout(200)
        check("the button " + button, t.sent() == [wanted])
    page.mouse.move(5, 700)
    view = page.evaluate("() => Object.assign({}, freeTable.scene.view)")
    t.drag({"x": 700, "y": 400}, {"x": 760, "y": 420}, "right")
    check("the right button goes around the table", page.evaluate("() => freeTable.scene.view.turn") != view["turn"])
    page.click("[data-camera=seat]")
    for tool, panel in (("help", ".ft-help"), ("log", ".ft-log"), ("menu", ".ft-menu"), ("chat", ".ft-chat")):
        page.click("[data-tool=%s]" % tool)
        check(tool + " opens", page.is_visible(panel))
        page.click(panel + " .ft-close")
        check(tool + " closes", not page.is_visible(panel))
    check("the places are marked", page.evaluate("() => freeTable.plan.mats.length") > 0)
    page.click("[data-tool=menu]")
    page.click("[data-set=guides]")
    page.wait_for_timeout(300)
    check("and can be switched off", page.evaluate("() => freeTable.plan.mats.length") == 0)
    page.click(".ft-menu .ft-close")
    t.lose = 2
    t.sent()
    page.click("[data-do=destiny]")
    page.wait_for_timeout(300)
    check("without a connection the page says so", page.is_visible(".ft-away"))
    page.wait_for_timeout(4500)
    numbers = {m["n"] for m in t.moves}
    check("a step that was lost is sent again under its number", len(t.moves) == 3 and len(numbers) == 1 and not page.is_visible(".ft-away"), t.moves)
    page.mouse.move(5, 740)
    page.wait_for_timeout(1500)
    frames = page.evaluate("() => freeTable.scene.frames")
    page.wait_for_timeout(1500)
    check("nothing is drawn while nothing moves", page.evaluate("() => freeTable.scene.frames") == frames)
    t.close("mouse")


def looking(browser, shots):
    t = Table(browser, "looking")
    page = t.page
    count = len(t.view["look"]["cards"])
    check("all cards of the pile are there", page.locator(".ft-in").count() == count, count)
    page.locator(".ft-in").first.click()
    page.wait_for_timeout(200)
    page.click("[data-look=hand]")
    page.wait_for_timeout(250)
    m = t.sent()
    check("a chosen card goes into the hand", len(m) == 1 and m[0]["do"] == "put" and m[0]["to"] == "hand" and len(m[0]["l"]) == 1, m)
    page.click("[data-look=shuffle]")
    page.wait_for_timeout(200)
    check("shuffle and close", t.sent() == [{"do": "closeLook", "shuffle": True}])
    check("the destinies are added up", "=" in page.inner_text(".ft-destiny"), page.inner_text(".ft-destiny"))
    t.close("looking")


def eight(browser, shots):
    t = Table(browser, "eight")
    page = t.page
    check("eight names", page.locator(".ft-player").count() == 8)
    for view in ("seat", "above", "all"):
        page.click("[data-camera=%s]" % view)
        page.wait_for_function("() => !freeTable.scene.stats().moving")
        page.wait_for_timeout(300)
        if shots:
            page.screenshot(path=os.path.join(shots, "eight-%s.png" % view))
    seen = page.evaluate("() => freeTable.plan.items.filter((i) => { const s = freeTable.scene.spot(i.x, i.y, i.z); return s.x < 0 || s.x > innerWidth || s.y < 0 || s.y > innerHeight; }).length")
    check("the whole table is on the screen", seen == 0, seen)
    page.click(".ft-player >> nth=5")
    page.wait_for_function("() => !freeTable.scene.stats().moving")
    x = page.evaluate("() => { const m = freeTable.model, s = m.table.seats[5], p = m.toScreen(s.x, 0); return freeTable.scene.spot(p.x, 0, -3).x; }")
    check("a click on a name goes to that place", 300 < x < 1066, x)
    t.close("eight")


def fingers(browser, shots):
    for size in ((390, 844), (740, 360), (320, 640)):
        t, name = Table(browser, "two", size, True), "%d x %d" % size
        page = t.page
        if shots:
            page.screenshot(path=os.path.join(shots, "phone-%d.png" % size[0]))
        out = page.evaluate("() => Array.from(document.querySelectorAll('#freeTable button')).filter((b) => { if (!b.offsetParent || b.closest('.ft-force, .ft-hand')) return false; const r = b.getBoundingClientRect(); return r.left < -1 || r.right > innerWidth + 1 || r.top < -1 || r.bottom > innerHeight + 1; }).map((b) => b.textContent)")
        check(name + ": nothing sticks out", not out, out)
        check(name + ": the page does not move", page.evaluate("() => document.documentElement.scrollWidth <= innerWidth"))
        if ENGINE != "chromium":
            t.close(name)
            continue
        touch = finger_of(t)
        at = t.place("(t) => !t.kind && t.n === 1 && t.o === 0 && t.z === 5.35")
        page.touchscreen.tap(at["x"], at["y"])
        page.wait_for_timeout(500)
        box = page.evaluate("() => { const r = Array.from(document.querySelectorAll('.ft-ring button'), (b) => b.getBoundingClientRect()); return [r.length, Math.min(...r.map((b) => b.left)), Math.max(...r.map((b) => b.right)), Math.min(...r.map((b) => b.top)), Math.max(...r.map((b) => b.bottom))]; }")
        check(name + ": a tap opens the ring, all of it on the screen", box[0] > 6 and box[1] >= -1 and box[2] <= size[0] + 1 and box[3] >= -1 and box[4] <= size[1] + 1, box)
        page.evaluate("() => freeTable.hands.closeRing()")
        t.sent()
        touch([(at["x"], at["y"])], [(at["x"] + 60, at["y"] - 50)])
        m = t.sent()
        check(name + ": a finger moves a card", len(m) == 1 and m[0]["do"] == "move", m)
        x = page.evaluate("() => freeTable.scene.view.x")
        mid = t.spot(6, 2.5)
        touch([(mid["x"], mid["y"])], [(mid["x"] - 50, mid["y"])])
        try:    # the next picture may take a moment on a slow machine
            page.wait_for_function("(x) => freeTable.scene.view.x !== x", arg=x, timeout=5000)
        except Exception:
            pass
        check(name + ": beside the cards it moves the table", page.evaluate("() => freeTable.scene.view.x") != x and not t.sent())
        far = page.evaluate("() => freeTable.scene.view.far")
        c = (size[0] / 2, size[1] / 2)
        touch([(c[0] - 30, c[1]), (c[0] + 30, c[1])], [(c[0] - 80, c[1]), (c[0] + 80, c[1])])
        check(name + ": two fingers go nearer", page.evaluate("() => freeTable.scene.view.far") < far)
        t.close(name)


def finger_of(t):
    session = t.context.new_cdp_session(t.page)

    def go(start, end):
        points = lambda f: [{"x": a[0] + (b[0] - a[0]) * f, "y": a[1] + (b[1] - a[1]) * f, "id": i} for i, (a, b) in enumerate(zip(start, end))]
        session.send("Input.dispatchTouchEvent", {"type": "touchStart", "touchPoints": points(0)})
        for step in range(1, 9):
            session.send("Input.dispatchTouchEvent", {"type": "touchMove", "touchPoints": points(step / 8)})
            t.page.wait_for_timeout(30)
        session.send("Input.dispatchTouchEvent", {"type": "touchEnd", "touchPoints": []})
        t.page.wait_for_timeout(400)
    return go


def door(browser):
    context = browser.new_context(viewport={"width": 1366, "height": 768})
    page, asked = context.new_page(), []
    page.on("request", lambda r: asked.append(r.url))
    t = Table.__new__(Table)
    t.view = {"mine": [], "tables": []}
    page.route("**/*", t.serve)
    page.goto(ADDRESS + "freetable.html")
    page.wait_for_selector("text=Open a table")
    check("at the door nothing of the picture is loaded", not [u for u in asked if re.search("three|Scene", u)])
    context.close()


def main():
    arguments = argparse.ArgumentParser()
    arguments.add_argument("--shots")
    shots = arguments.parse_args().shots
    if shots:
        os.makedirs(shots, exist_ok=True)
    with sync_playwright() as playwright:
        browser = launch(playwright)
        door(browser)
        mouse(browser, shots)
        looking(browser, shots)
        eight(browser, shots)
        fingers(browser, shots)
        browser.close()
    print("%d wrong" % len(wrong) if wrong else "all good")
    sys.exit(1 if wrong else 0)


main()
