#!/usr/bin/env python3
"""Checks the 3D table in a browser (ticket 1905, docs/table-3d.md). Needs Python Playwright; no server.

    tools/table-3d-check.py [--shots FOLDER]

The full board of table-perf-check.py (109 cards, late in a long game) with stand-in pictures, on a computer and a phone:
  1. nothing of it is loaded, and no WebGL is used, while the Classic or the Art table is shown;
  2. going around Classic, Art and 3D keeps the question and the game; without WebGL the player stays on a table that
     works, also when WebGL goes away during the game;
  3. the camera: mouse, wheel and fingers move it, and never below the table, away from it or too far;
  4. every card is on the table once, upright and the right way round, and a click where a card is seen means that card;
  5. a card chosen on the table is the answer that goes to the server; the hand as a fan: a click is one answer, with a
     finger the first tap only lifts;
  6. a battle: the camera goes there and comes back, the numbers stand on the page;
  7. nothing is drawn while nothing moves; over 500 events the pictures on the graphics card stay within their number, and
     leaving 3D gives everything back;
     with table mats (#2003) as little as without: one picture for each, none without one;
  8. the rooms (#2018): the choice is remembered, one with a price is only looked at; each room stands still and gives
     everything back; a victory scene covers no window, ends with a press that still does its work, and is loaded only then;
  9. the hand as a fan on the Classic table (only when asked for) and on the Art table of a phone;
 10. games with 3, 4, 6 and 8 players, also with partners: every card once, on the screen and found where it is seen, a name
     at everybody's piles, and the question "which player" answered with their strip.
The end is an error (1) when anything is wrong.
"""
# run-checks: not here: it runs beside the budget of the table, in table-performance.yml
import argparse, importlib.util, json, os, re, sys, urllib.parse
from playwright.sync_api import sync_playwright

spec = importlib.util.spec_from_file_location("perf", os.path.join(os.path.dirname(os.path.abspath(__file__)), "table-perf-check.py"))
perf = importlib.util.module_from_spec(spec)
spec.loader.exec_module(perf)

FULL, failures = perf.board, []
many = lambda name, values: "".join('<parameter name="%s" value="%s"/>' % (name, v) for v in values)
S = "gameViews.solid.scene"
READY = "() => window.gameViews && gameViews.current === '3d' && gameViews.solid.scene && gameViews.solid.scene.stats().loading === 0 && !gameViews.solid.scene.stats().moving"
NO_WEBGL = "const get = HTMLCanvasElement.prototype.getContext; HTMLCanvasElement.prototype.getContext = function (kind, ...more) { return /webgl/.test(kind) ? null : get.call(this, kind, ...more); };"


def choose(number, cards):
    return '<ge type="D" id="%d" participantId="me" decisionType="CARD_SELECTION" text="Choose a card">' % number + many("min", [1]) + many("max", [1]) + many("cardId", cards) + "</ge>"


def report(what, good, more=""):
    print(("ok    " if good else "WRONG ") + what + (" " + str(more) if more != "" else ""), flush=True)
    if not good:
        failures.append(what)


class Page:
    def __init__(self, browser, view="3d", phone=False, question="", init="", saved=None, seat="me"):
        perf.board = lambda: FULL() + question
        self.site, self.errors, self.asked, self.answers = perf.Site(), [], [], []
        size = (390, 844) if phone else (1440, 900)
        screen = dict(zip(("width", "height"), size))
        self.context = browser.new_context(viewport=screen, screen=screen, has_touch=phone, is_mobile=phone)
        self.context.add_init_script(perf.START + init + ("localStorage.setItem('gempTableDisplay', %s);" % json.dumps(json.dumps(saved)) if saved else ""))
        # Three pictures of the board are of the wiki, which answers only where it was asked with a permission
        self.context.route(re.compile("^https://"), lambda r: r.fulfill(body=perf.PICTURE, content_type="image/svg+xml", headers={"Access-Control-Allow-Origin": "*"}))
        page = self.page = self.context.new_page()
        page.on("pageerror", lambda e: self.errors.append(str(e)[:300]))
        page.on("request", lambda r: self.asked.append(r.url))
        page.on("request", lambda r: self.answers.append(urllib.parse.parse_qs(r.post_data or "")) if r.method == "POST" and "decisionId" in (r.post_data or "") else None)
        page.goto(self.site.address + "game.html?gameId=1&participantId=" + seat + ("&view=" + view if view else ""))
        if view == "3d" and not init:
            self.ready()

    def ready(self):
        self.page.wait_for_function(READY, timeout=90000)
        self.page.wait_for_timeout(500)

    def js(self, text, *more):
        return self.page.evaluate(text, *more)

    def stats(self):
        return self.js("() => " + S + ".stats()")

    def view(self):
        return self.js("() => Object.assign({}, " + S + ".view)")

    def still(self):
        self.page.wait_for_function("() => !" + S + ".stats().moving", timeout=20000)
        self.page.wait_for_timeout(450)

    def spot(self, id):
        """Where a card is seen on the page: its middle, or for a card under others the strip that shows."""
        return self.js("""(id) => { const s = gameViews.solid.scene, i = gameViews.solid.plan.items.find((i) => i.id === String(id) || i.id === id), b = s.box(i), c = gameViews.solid.canvas.getBoundingClientRect();
            return {x: c.left + b.left + b.width / 2, y: c.top + b.top + b.height / 2, top: c.top + b.top + b.height * .06}; }""", id)

    def close(self):
        report("no script errors", not self.errors, self.errors[:3] or "")
        self.context.close()


def not_loaded(browser):
    for view in ("classic", "new"):
        p = Page(browser, view)
        p.page.wait_for_function("() => window.gameViews && document.querySelectorAll('.card').length > 90", timeout=60000)
        p.page.wait_for_timeout(1500)
        own = [u for u in p.asked if re.search(r"three|table3d", u)]
        report(view + ": nothing of the 3D table is loaded", not own and p.js("() => document.querySelectorAll('canvas').length === 0 && gameViews.solid === null"), own or "")
        p.close()


def switching(browser):
    p = Page(browser, "new", question=choose(5, [101]))
    p.page.wait_for_function("() => window.gameViews && document.querySelectorAll('#newTable .nt-can').length === 1", timeout=60000)
    question = "() => [ui.pendingDecisionId, document.querySelector('.nt-question').textContent, document.querySelectorAll('.card').length].join()"
    before, seen = p.js(question), []
    for wanted in ("3d", "original", "new", "3d"):
        p.js("() => document.querySelector('#tableViewButton').click()")
        p.page.wait_for_function("(id) => gameViews.current === id", arg=wanted, timeout=60000)
        p.page.wait_for_timeout(700)
        seen.append(p.js(question) == before and p.js("() => document.querySelectorAll('#newTable').length === 1"))
    report("around Classic, Art and 3D: the question and the cards stay", all(seen), seen)
    p.ready()
    report("the choice is remembered", p.js("() => localStorage.getItem('gempTableView')") == "3d")
    p.js("() => { const lose = gameViews.solid.scene.renderer.getContext().getExtension('WEBGL_lose_context'); window.LOSE = lose; lose.loseContext(); }")
    p.page.wait_for_timeout(600)
    p.js("() => LOSE.restoreContext()")
    p.page.wait_for_timeout(1500)
    report("WebGL away and back: the 3D table goes on", p.js("() => gameViews.current") == "3d" and p.stats()["calls"] > 50, p.stats()["calls"])
    p.js("() => LOSE.loseContext()")
    p.page.wait_for_function("() => gameViews.current !== '3d'", timeout=15000)
    report("WebGL away for good: another table, the same question", p.js(question) == before)
    p.close()
    p = Page(browser, "3d", init=NO_WEBGL, question=choose(5, [101]))
    p.page.wait_for_function("() => window.gameViews && (gameViews.broken['3d'] || gameViews.current === '3d')", timeout=60000)
    p.page.wait_for_timeout(1000)
    report("no WebGL at all: another table with the question", p.js("() => gameViews.current !== '3d' && ui.pendingDecisionId != null"), p.js("() => gameViews.current"))
    p.page.close()
    p.context.close()


def inside(p):
    return p.js("""() => { const s = gameViews.solid.scene, v = s.view, c = s.camera.position, p = s.plan;
        return c.y > 1 && v.tilt <= 1.2201 && v.tilt >= 0 && v.far >= 3.9 && v.far <= s.most + .01 && Math.abs(v.x) <= p.width / 2 + .01 && Math.abs(v.z) <= p.depth / 2 + .01; }""")


def camera(browser, phone):
    p, name = Page(browser, phone=phone), "phone: " if phone else "computer: "
    start, good = p.view(), []
    if phone:
        finger = """([list]) => { const c = gameViews.solid.canvas; list.forEach(([type, id, x, y]) => c.dispatchEvent(new PointerEvent(type, {pointerId: id, pointerType: 'touch', clientX: x, clientY: y, button: 0, bubbles: true}))); }"""
        p.js(finger, [[["pointerdown", 1, 200, 400], ["pointermove", 1, 200, 380], ["pointermove", 1, 200, 300], ["pointerup", 1, 200, 300]]])
        report(name + "one finger moves the table", p.view()["z"] > start["z"] + .3)
        p.js(finger, [[["pointerdown", 1, 180, 400], ["pointerdown", 2, 220, 400], ["pointermove", 1, 100, 400], ["pointermove", 2, 300, 400], ["pointerup", 1, 100, 400], ["pointerup", 2, 300, 400]]])
        report(name + "two fingers go nearer", p.view()["far"] < start["far"] * .6, round(p.view()["far"], 1))
        for to in ((20, 20), (380, 800)):
            for _ in range(12):
                p.js(finger, [[["pointerdown", 1, 200, 400], ["pointermove", 1, 200, 380]] + [["pointermove", 1, *to], ["pointerup", 1, *to]]])
            good.append(inside(p))
        for apart, together in ((200, 10), (10, 200)):
            for _ in range(8):
                p.js(finger, [[["pointerdown", 1, 200 - apart / 2, 400], ["pointerdown", 2, 200 + apart / 2, 400], ["pointermove", 1, 200 - together / 2, 500], ["pointermove", 2, 200 + together / 2, 500], ["pointerup", 1, 0, 0], ["pointerup", 2, 0, 0]]])
            good.append(inside(p))
        p.page.locator("[data-camera=next]").tap()
        p.still()
        report(name + "the button goes around the views", p.view()["tilt"] < .05)
    else:
        mouse = p.page.mouse
        mouse.move(560, 420); mouse.down(); mouse.move(560, 330, steps=4); mouse.up()
        report(name + "dragging moves the table", p.view()["z"] > start["z"] + .3)
        for wheel in (-900, 900):
            for _ in range(25):
                mouse.wheel(0, wheel)
            p.page.wait_for_timeout(200)
            good.append(inside(p))
        for dx, dy in ((0, -380), (0, 400), (500, 0)):
            mouse.move(560, 430); mouse.down(button="right"); mouse.move(560 + dx, 430 + dy, steps=5); mouse.up(button="right")
            good.append(inside(p))
        for to in ((10, 10), (1100, 880)):
            for _ in range(8):
                mouse.move(560, 430); mouse.down(); mouse.move(*to, steps=3); mouse.up()
            good.append(inside(p))
        for preset, test in (("above", lambda v: v["tilt"] < .05), ("across", lambda v: abs(abs(v["turn"]) - 3.1416) < .01), ("seat", lambda v: all(abs(v[k] - start[k]) < .01 for k in start))):
            p.page.locator("[data-camera=%s]" % preset).click()
            p.still()
            report(name + "view " + preset, test(p.view()))
    report(name + "the camera stays over the table", all(good), good)
    p.close()


def cards(browser, phone, shots):
    p, name = Page(browser, phone=phone), "phone: " if phone else "computer: "
    if shots:
        p.page.screenshot(path=os.path.join(shots, "full-board-%s.png" % ("phone" if phone else "computer")))
    found = p.js("""() => { const s = gameViews.solid.scene, plan = gameViews.solid.plan, model = gameViews.solid.model, ids = plan.items.map((i) => String(i.id));
        const wanted = TableModel.everyCard(model).filter((c) => !model.hand.includes(c)).map((c) => String(c.id));
        const keys = [...document.querySelectorAll('.nt-blocks [data-card]')].map((e) => e.dataset.card);
        const b = (i) => s.box(i), all = plan.items.map(b), free = s.insets;
        const top = (i, v) => s.spot(i.x + Math.sin(i.yaw) * v * i.h / 2, i.y, i.z + Math.cos(i.yaw) * v * i.h / 2).y;
        return {cards: ids.length, once: new Set(ids).size === ids.length && wanted.every((id) => ids.includes(id)) && ids.length === wanted.length, keys: keys.slice().sort().join() === ids.slice().sort().join(),
            seen: all.every((r) => r.left >= -2 && r.top >= free.top - 30 && r.left + r.width <= s.width + 2 && r.top + r.height <= s.height - free.bottom + 30),
            upright: plan.items.filter((i) => Math.abs(i.yaw) < .1).every((i) => top(i, -1) < top(i, 1)) && s.spot(1, 0, 0).x > s.spot(0, 0, 0).x,
            near: Math.min(...plan.items.filter((i) => i.pile && i.near).map((i) => b(i).top)) > Math.max(...plan.items.filter((i) => i.pile && !i.near).map((i) => b(i).top)),
            width: Math.round(Math.min(...plan.items.filter((i) => i.w === 1).map((i) => b(i).width)))}; }""")
    report(name + "every card once, with its element", found["once"] and found["keys"], found["cards"])
    report(name + "all of them on the screen", found["seen"])
    report(name + "upright, not mirrored, my side near me", found["upright"] and found["near"])
    report(name + "the smallest is %d pixels wide" % found["width"], found["width"] >= (14 if phone else 26))
    wrong = p.js("""() => { const s = gameViews.solid.scene, wrong = [];
        gameViews.solid.plan.items.forEach((i) => { const b = s.box(i), covered = i.card.zone === 'ATTACHED', id = s.pick(b.left + b.width / 2, covered ? b.top + 2 : b.top + b.height / 2); if (id !== String(i.id)) wrong.push([i.id, id]); }); return wrong; }""")
    report(name + "pointing at a card finds it", not wrong, wrong[:4] or "")
    p.close()


def answers(browser):
    p = Page(browser, question=choose(5, [101, 13]))
    at = p.spot(101)
    p.page.mouse.move(at["x"], at["y"])
    p.page.wait_for_timeout(300)
    report("the card under the mouse is enlarged", p.js("() => document.querySelector('#newTableReader').classList.contains('nt-open') && String(gameViews.solid.reading.id) === '101'"))
    p.page.mouse.click(at["x"], at["y"])
    p.page.wait_for_timeout(600)
    if not p.answers:
        done = p.page.locator(".nt-question button:visible", has_text=re.compile("Done|OK"))
        if done.count(): done.first.click()
        p.page.wait_for_timeout(500)
    report("a click on the table is the answer, once", [a.get("decisionValue") for a in p.answers] == [["101"]], p.answers)
    p.close()
    p = Page(browser, question=choose(5, [101, 13]))
    at = p.spot(101)
    p.page.mouse.move(at["x"], at["y"]); p.page.mouse.down(); p.page.mouse.move(at["x"] + 60, at["y"] + 40, steps=5); p.page.mouse.move(at["x"], at["y"], steps=5); p.page.mouse.up()
    p.page.wait_for_timeout(600)
    report("moving the table by a card that can be chosen is no answer", not p.answers and p.js("() => document.querySelectorAll('.card.selectedCard').length === 0"), p.answers or "")
    p.close()
    p = Page(browser)
    shown = "() => $('.ui-dialog:visible .ui-dialog-title').filter((i, e) => e.textContent === 'Card Information').length"
    at, none = p.spot(101), p.js(shown)
    p.page.mouse.move(at["x"], at["y"]); p.page.mouse.down(button="right"); p.page.mouse.move(at["x"] + 80, at["y"] + 40, steps=5); p.page.mouse.up(button="right")
    p.page.wait_for_timeout(400)
    turned = p.js(shown) == none
    p.page.locator("[data-camera=seat]").click()
    p.still()
    p.page.mouse.click(at["x"], at["y"], button="right")
    p.page.wait_for_timeout(600)
    report("the right button: a drag walks around the table, a click shows the card's details", turned and p.js(shown) == none + 1, [none, turned, p.js(shown)])
    p.close()
    p = Page(browser, question=choose(6, [401, 402]))
    fan = p.js("""() => { const cards = [...document.querySelectorAll('.nt-hand .nt-handcard')].map((e) => e.getBoundingClientRect()), faces = [...document.querySelectorAll('.nt-hand .nt-face')].map((e) => e.getBoundingClientRect());
        return {n: cards.length, strip: Math.min(...cards.slice(1).map((r, i) => r.left - cards[i].left)), inside: faces.every((r) => r.left >= 0 && r.right <= innerWidth && r.top >= 0 && r.bottom <= innerHeight + 2)}; }""")
    report("the hand is a fan on the screen", fan["n"] == 9 and fan["strip"] >= 24 and fan["inside"], fan)
    card = p.page.locator(".nt-hand [data-card='402']")
    box = card.bounding_box()
    p.page.mouse.move(box["x"] + 15, box["y"] + 50)
    p.page.wait_for_timeout(300)
    face = p.js("() => { const r = document.querySelector(\".nt-hand [data-card='402'] .nt-face\").getBoundingClientRect(); return [r.width, r.left, r.top, r.right, r.bottom]; }")
    report("the card under the mouse is raised, whole on the screen", face[0] > box["width"] * 1.15 and face[1] >= 0 and face[2] >= 0 and face[4] <= 902, [round(f) for f in face])
    # Up along the raised card: it stays raised, and a click there is a click on it
    p.page.mouse.move(box["x"] + 15, box["y"] - 12, steps=6)
    p.page.mouse.click(box["x"] + 15, box["y"] - 12)
    p.page.wait_for_timeout(600)
    report("a click on the raised card is the answer, once", [a.get("decisionValue") for a in p.answers] == [["402"]], p.answers)
    p.close()
    p = Page(browser, phone=True, question=choose(7, [401, 402]))
    p.page.wait_for_timeout(300)
    card = p.page.locator(".nt-hand [data-card='402']")
    under = p.js("""() => { const at = [], foot = document.querySelector('.nt-foot').getBoundingClientRect();
        for (let x = 2; x < innerWidth; x += 6) for (let y = foot.top + 2; y < innerHeight; y += 6) if (document.elementFromPoint(x, y) === gameViews.solid.canvas) at.push([x, y]); return at; }""")
    report("phone: no card of the table shows between the buttons", not under, under[:3] or "")
    report("phone: a question about the hand opens it", card.is_visible())
    card.tap(position={"x": 12, "y": 40})
    p.page.wait_for_timeout(500)
    report("phone: the first tap lifts the card and answers nothing", not p.answers and p.js("() => gameViews.solid.raised") == "402")
    card.tap(position={"x": 12, "y": 40})
    p.page.wait_for_timeout(700)
    report("phone: the second tap is the answer, once", [a.get("decisionValue") for a in p.answers] == [["402"]], p.answers)
    p.close()


FIGHT = '<ge type="SB" participantId="me" locationIndex="1" otherCardIds="101,110,119,128"/>'


def battle(browser, shots):
    p = Page(browser)
    start = p.view()
    p.js("() => { ui.animations.replaySpeed = .0005; ui.replayMode = true; }")
    p.js(perf.FEED, FIGHT + perf.numbers(1))
    p.js("() => { ui.replayMode = false; }")
    p.page.wait_for_timeout(900)
    p.still()
    there = p.view()
    report("a battle: the camera goes there, its numbers are on the page", there["far"] < start["far"] * .8 and p.page.locator(".t3-fight").is_visible(), p.page.locator(".t3-fight").inner_text().replace("\n", " ")[:90] if p.page.locator(".t3-fight").count() else "")
    if shots:
        p.page.screenshot(path=os.path.join(shots, "battle.png"))
    marked = p.js("() => gameViews.solid.plan.mats.filter((m) => m.fight).length")
    p.js("() => { ui.battleLocationIndex = null; gameViews.changed(); }")
    p.page.wait_for_timeout(900)
    p.still()
    report("only the place of the battle was marked", p.js("() => gameViews.solid.plan.mats.filter((m) => m.fight).length") == 0 and marked == 1, marked)
    report("after it the camera is back", abs(p.view()["far"] - start["far"]) < 1)
    p.close()


def budget(browser, phone):
    p, name = Page(browser, phone=phone), "phone: " if phone else "computer: "
    p.still()
    before = p.stats()
    p.page.wait_for_timeout(3000)
    after = p.stats()
    report(name + "no frame is drawn while nothing moves", after["frames"] == before["frames"], after["frames"] - before["frames"])
    p.js("() => { const c = document.querySelector('#clock1'); if (c) c.textContent = '12:34'; }")
    p.page.wait_for_timeout(600)
    report(name + "a running clock draws at most one", p.stats()["frames"] - after["frames"] <= 1)
    found = []
    for n in range(0, 252, 6):
        p.js("() => { ui.animations.replaySpeed = .0005; ui.replayMode = true; }")
        p.js(perf.FEED, "".join(perf.move(n + i) for i in range(6)))
        found.append(p.stats())
    p.js("() => { ui.replayMode = false; }")
    p.page.wait_for_timeout(1200)
    p.still()
    end = p.stats()
    most = end["cards"] + 9 + 30 + 24 + 20   # its cards, the other hand, unused ones kept, whole scans, the table itself
    report(name + "pictures on the graphics card after 1,500 events", max(s["textures"] for s in found + [end]) <= most, "%d, then %d, at most %d" % (before["textures"], end["textures"], most))
    report(name + "shapes and draw calls", end["geometries"] <= 14 and end["calls"] <= 260, "%d shapes, %d calls, %d triangles" % (end["geometries"], end["calls"], end["triangles"]))
    report(name + "no more pixels than needed", end["ratio"] <= (1.5 if phone else 2))
    left = p.js("""() => { const s = gameViews.solid.scene, info = s.renderer.info.memory; gameViews.use('new'); return {textures: info.textures, geometries: info.geometries, canvas: document.querySelectorAll('canvas').length, scene: gameViews.solid.scene}; }""")
    report(name + "leaving 3D gives everything back", left["textures"] == 0 and left["geometries"] == 0 and left["canvas"] == 0 and left["scene"] is None, left)
    for _ in range(20):   # browsers allow about 16 WebGL pictures at a time
        p.js("() => { gameViews.use('3d'); gameViews.draw(); gameViews.use('new'); }")
    p.js("() => gameViews.use('3d')")
    p.ready()
    report(name + "there and back twenty times", p.js("() => gameViews.current") == "3d" and p.stats()["cards"] == end["cards"])
    p.close()


def mats(browser, shots):
    full, wear = globals()["FULL"], lambda events, mine, yours: events.replace('<ge type="P" ', '<ge type="P" titles="," backs="," mats="%s,%s" ' % (yours, mine), 1)
    for mine, yours, pictures in (("", "", 0), ("mat-endor", "", 1), ("mat-hoth", "mat-hoth", 1), ("mat-endor", "mat-dune-sea", 2)):
        globals()["FULL"] = lambda: wear(full(), mine, yours)
        try:
            p = Page(browser)
        finally:
            globals()["FULL"] = full
        p.page.wait_for_timeout(600)
        p.still()
        name, asked, s = "table mats %s and %s: " % (mine or "none", yours or "none"), [u for u in p.asked if "/mats/" in u], p.stats()
        report(name + "%d pictures, on the table" % pictures, len(set(asked)) == pictures and s["rugs"] == bool(mine) + bool(yours), [asked, s["rugs"]])
        p.page.wait_for_timeout(1500)
        report(name + "no frame while nothing moves", p.stats()["frames"] == s["frames"])
        if shots:
            p.page.screenshot(path=os.path.join(shots, "mats-%s-%s.png" % (mine or "none", yours or "none")))
        p.js("() => { gameViews.settings.toggle('looks'); gameViews.lookChanged(); }")
        p.page.wait_for_timeout(600)
        report(name + "switched off, only mine lies there", p.stats()["rugs"] == bool(mine), p.stats()["rugs"])
        left = p.js("() => { const info = gameViews.solid.scene.renderer.info.memory; gameViews.use('new'); return [info.textures, info.geometries]; }")
        report(name + "leaving 3D gives everything back", left == [0, 0], left)
        p.close()


def settings(browser, shots):
    p = Page(browser)
    p.page.locator("[data-tool=menu]").click()
    p.page.locator("[data-room=room-kitchen]").click()
    p.page.wait_for_timeout(500)
    room = "() => gameViews.solid.scene.roomFor.split(',')[0]"
    first = p.js(room)
    p.page.reload()
    p.ready()
    report("the kitchen table, also after a reload", first == "kitchen" and p.js(room) == "kitchen")
    # Each of the others: drawn, still, few draw calls, and leaving gives everything back
    for name in ("lookout", "tavern", "treetops", "terrace", "war-room", "tournament"):
        p.js("(id) => { gameViews.solid.rooms.chosen = id; gameViews.draw(); }", "room-" + name)
        p.page.wait_for_function("(id) => " + S + ".stats().room === id", arg="room-" + name, timeout=20000)
        p.still()
        before = p.stats()
        p.page.wait_for_timeout(1000)
        report("room %s: no frame while nothing moves, few draw calls" % name, p.stats()["frames"] == before["frames"] and before["calls"] <= 260, [before["calls"], before["triangles"]])
        left = p.js("() => { const info = gameViews.solid.scene.renderer.info.memory; gameViews.use('new'); return [info.textures, info.geometries]; }")
        report("room %s: leaving 3D gives everything back" % name, left == [0, 0], left)
        p.js("() => gameViews.use('3d')")
        p.ready()
    p.js("() => { gameViews.solid.rooms.list = [{id: 'room-tavern', name: 'Desert Tavern', price: 1000, owned: false}]; }")
    p.page.locator("[data-tool=menu]").click()
    p.page.locator("[data-room=room-tavern]").click()
    p.page.wait_for_timeout(600)
    looked = p.js(room)
    if shots: p.page.screenshot(path=os.path.join(shots, "room-picker.png"))
    p.page.locator("[data-tool=menu]").click()
    p.page.wait_for_timeout(600)
    report("a room with a price: a look around that ends with the menu", looked == "room-tavern" and p.js(room) != "room-tavern", [looked, p.js(room)])
    p.js("() => { gameViews.solid.rooms.chosen = ''; gameViews.draw(); }")
    p.page.locator("[data-tool=menu]").click()
    p.page.locator("[data-choice=simple]").click()
    p.page.wait_for_function("() => " + S + ".simple", timeout=5000)
    report("simple graphics: the camera jumps", p.js("() => { document.querySelector('[data-camera=above]').click(); return " + S + ".view.tilt; }") < .05)
    p.close()


def victory(browser, shots):
    full = globals()["FULL"]
    for view, phone, simple in (("classic", False, False), ("new", True, False), ("3d", False, True)):
        globals()["FULL"] = lambda: full().replace('<ge type="P" ', '<ge type="P" titles="," backs="," mats="," shelves="," scenes=",scene-fortress" ', 1)
        try:
            p = Page(browser, view, phone=phone, saved={"simple": simple, "phone.simple": simple})
        finally:
            globals()["FULL"] = full
        p.page.wait_for_function("() => window.gameViews && document.querySelectorAll('.card').length > 90", timeout=60000)
        p.page.wait_for_timeout(800)
        name = "victory scene, %s%s: " % (view, ", simple graphics" if simple else "")
        early = any("victoryScenes" in u for u in p.asked)
        p.js("() => Feedback.logged(ui, 'me is the winner due to: Opponent conceded')")
        p.page.wait_for_selector(".victory-scene", timeout=8000)
        p.page.wait_for_selector("#afterGame", timeout=8000)
        p.page.wait_for_timeout(700)
        report(name + "loaded only now, under the window with the result", not early and p.js("() => { const r = document.querySelector('#afterGame .fb-result').getBoundingClientRect(); return !!document.elementFromPoint(r.left + 9, r.top + 9).closest('#afterGame') && Number(getComputedStyle(document.querySelector('.victory-scene')).zIndex) < Number(getComputedStyle(document.querySelector('#afterGame').closest('.ui-dialog')).zIndex); }"))
        if shots: p.page.screenshot(path=os.path.join(shots, "victory-%s.png" % view))
        if simple:
            picture = "() => document.querySelector('.victory-scene canvas').toDataURL().length"
            report(name + "a picture that stands still", p.js(picture) == (p.page.wait_for_timeout(300), p.js(picture))[1])
        p.page.locator(".ui-dialog-buttonpane button", has_text="Stay here").click()
        p.page.wait_for_timeout(500)
        report(name + "one press ends it and does its own work", p.js("() => !document.querySelector('.victory-scene') && !document.querySelector('#afterGame')"))
        p.close()


CLASSIC = """() => { const all = $('.card').filter((i, e) => $(e).data('card').zone === 'HAND').get(), at = all.map((e) => e.getBoundingClientRect());
    return {cards: all.length, fans: all.filter((e) => e.classList.contains('handFan')).length, others: document.querySelectorAll('.handFan').length, inside: at.every((r) => r.left >= 0 && r.right <= innerWidth && r.top >= 0 && r.bottom <= innerHeight + 2), strip: Math.round(Math.min(...at.slice(1).map((r, i) => Math.abs(r.left - at[i].left)))), places: all.map((e) => e.style.cssText).join()}; }"""


def other_fans(browser, shots):
    p = Page(browser, "classic", question=choose(6, [401, 402]))
    p.page.wait_for_function("() => window.gameViews && document.querySelectorAll('.card').length > 90", timeout=60000)
    p.page.wait_for_timeout(1500)
    before = p.js(CLASSIC)
    report("Classic: no fan unless asked for", before["cards"] == 9 and before["others"] == 0, before["others"])
    p.js("() => document.querySelector('#fanClassic').click()")
    p.page.wait_for_timeout(500)
    fan = p.js(CLASSIC)
    report("Classic: the whole hand is a fan, and nothing else", fan["fans"] == fan["others"] == 9 and fan["inside"] and fan["strip"] >= 24, [fan[k] for k in ("fans", "others", "inside", "strip")])
    if shots: p.page.screenshot(path=os.path.join(shots, "classic-fan.png"))
    card = p.js("() => { const r = $('.card').filter((i, e) => $(e).data('card').cardId == 402)[0].getBoundingClientRect(); return [r.left, r.top, r.width, r.height]; }")
    x, y, seen = card[0] + 18, card[1] + card[3] * .6, []
    p.page.mouse.move(x, y)
    for _ in range(12):
        p.page.wait_for_timeout(40)
        seen.append(p.js("([x, y]) => $(document.elementFromPoint(x, y)).closest('.card').data('card').cardId", [x, y]))
    report("Classic: the card under the mouse is raised without flicker", len(set(map(str, seen))) == 1, set(map(str, seen)))
    p.page.mouse.click(x, y)
    p.page.wait_for_timeout(700)
    report("Classic: a click is the answer, once", len(p.answers) == 1 and p.answers[0].get("decisionValue") == [str(seen[0])], p.answers)
    p.js("() => { const c = $('.card').filter((i, e) => $(e).data('card').cardId == 403); c.data('card').zone = 'SIDE_OF_TABLE'; ui.layoutUI(false); }")
    p.page.wait_for_timeout(300)
    report("Classic: a card that left the hand lies straight", not p.js("() => $('.card').filter((i, e) => $(e).data('card').cardId == 403).hasClass('handFan')") and p.js(CLASSIC)["others"] == 8)
    p.js("() => { const c = $('.card').filter((i, e) => $(e).data('card').cardId == 403); c.data('card').zone = 'HAND'; document.querySelector('#fanClassic').click(); ui.layoutUI(false); }")
    p.page.wait_for_timeout(400)
    after = p.js(CLASSIC)
    report("Classic: turned off, the hand lies as before", after["others"] == 0 and after["places"].replace(" ", "").split("--fan")[0][:40] == before["places"].replace(" ", "")[:40])
    p.close()
    p = Page(browser, "new", phone=True, question=choose(7, [401, 402]))
    p.page.wait_for_function("() => window.gameViews && document.querySelectorAll('.nt-hand .nt-face').length === 9", timeout=60000)
    p.page.wait_for_timeout(700)
    faces = p.js("() => { const r = [...document.querySelectorAll('.nt-hand .nt-face')].map((e) => e.getBoundingClientRect()); return r.every((b) => b.left >= -1 && b.right <= innerWidth + 1 && b.top >= 0) && document.scrollingElement.scrollWidth <= innerWidth; }")
    if shots: p.page.screenshot(path=os.path.join(shots, "art-phone-fan.png"))
    card = p.page.locator(".nt-hand [data-card='402']")
    card.tap(position={"x": 12, "y": 40})
    p.page.wait_for_timeout(400)
    first = len(p.answers)
    card.tap(position={"x": 12, "y": 40})
    p.page.wait_for_timeout(700)
    report("Art on a phone: a fan on the screen; the first tap lifts, the second answers once", faces and first == 0 and [a.get("decisionValue") for a in p.answers] == [["402"]], [faces, first, p.answers])
    p.close()


def seats(n, teams):
    """A game of n in its sixth turn: 7 locations, everybody at one of them and at every third other."""
    ids = ["p%d" % i for i in range(1, n + 1)]
    out = ['<ge type="P" allParticipantIds="%s" participantId="p1" teams="%s" sides="%s"/>' % (",".join(ids), ",".join(str(i % 2 if teams else i) for i in range(n)), ",".join("LIGHT DARK".split()[i % 2] for i in range(n))), '<ge type="TC" participantId="p2"/>', '<ge type="GPC" phase="Deploy (turn #6)"/>']
    out += [perf.card(10 + i, ids[i % n], "LOCATIONS", i, "1_%d" % (287 + i)) for i in range(7)]
    for i, p in enumerate(ids):
        out += [perf.card(100 + 40 * i + 2 * l + k, p, "AT_LOCATION", l) for l in range(7) if l == 1 or (i + l) % 3 == 0 for k in range(1 + (i + l) % 2)]
        out += [perf.card(130 + 40 * i + k, p, "SIDE_OF_TABLE") for k in range(2)]
        out += [perf.card(600 + 10 * i + j, p, "TOP_OF_" + zone, blueprint="-1_%d" % (1 + i % 2)) for j, zone in enumerate(("RESERVE_DECK", "FORCE_PILE", "USED_PILE"))]
    out += [perf.card(900 + i, "p1", "HAND") for i in range(5)]
    zones = "".join('<playerZones name="%s" HAND="5" RESERVE_DECK="%d" FORCE_PILE="4" USED_PILE="2" LOST_PILE="0" OUT_OF_PLAY="0" SABACC_HAND="0" forceGeneration="6" raceTotal="-1" politicsTotal="-1"/>' % (p, 30 - i) for i, p in enumerate(ids))
    power = "".join('<powerAtLocations name="%s" locationIndex1="%d"/>' % (p, 3 + i) for i, p in enumerate(ids))
    return "".join(out) + '<ge type="GS" cardStates="">' + zones + power + "<darkPowerAtLocations/><lightPowerAtLocations/></ge>"


def big_games(browser, shots):
    whom = '<ge type="D" id="9" participantId="p1" decisionType="MULTIPLE_CHOICE" text="Choose a player">'
    for n, teams, phone in ((3, False, False), (4, True, False), (4, False, True), (6, True, False), (8, False, False), (8, False, True)):
        name = "%d players%s%s: " % (n, ", partners" if teams else "", ", phone" if phone else "")
        ask = whom + many("results", ["p%d" % i for i in range(2, n + 1)]) + many("defaultIndex", [-1]) + "</ge>"
        full, perf.board = globals()["FULL"], None
        globals()["FULL"] = lambda: seats(n, teams)
        try:
            p = Page(browser, phone=phone, question=ask, seat="p1")
        finally:
            globals()["FULL"] = full
        if shots:
            p.page.screenshot(path=os.path.join(shots, "players-%d%s%s.png" % (n, "-partners" if teams else "", "-phone" if phone else "")))
        found = p.js("""() => { const v = gameViews.solid, s = v.scene, items = v.plan.items, ids = items.map((i) => i.id), wanted = TableModel.everyCard(v.model).filter((c) => !v.model.hand.includes(c));
            const boxes = items.map((i) => s.box(i)), lost = items.filter((i, k) => s.pick(boxes[k].left + boxes[k].width / 2, boxes[k].top + boxes[k].height / 2) !== String(i.id)).map((i) => i.id);
            return {once: new Set(ids).size === ids.length && ids.length === wanted.length, seen: boxes.every((b) => b.left >= -2 && b.left + b.width <= s.width + 2 && b.top >= s.insets.top - 30 && b.top + b.height <= s.height - s.insets.bottom + 30), lost: lost,
                names: document.querySelectorAll('.t3-marks .t3-seat').length, width: Math.round(Math.min(...items.map((i, k) => boxes[k].width / i.w))), sideways: document.scrollingElement.scrollWidth - innerWidth}; }""")
        report(name + "every card once, on the screen, found where it is seen; names at the piles", found["once"] and found["seen"] and not found["lost"] and found["names"] == n and found["sideways"] <= 0, found)
        if not phone:
            under = p.js("""() => { const s = gameViews.solid.scene, c = s.canvas || document.querySelector('.t3-stage canvas'), o = c.getBoundingClientRect(), m = document.querySelector('.t3-seats.nt-mine'), r = m.getBoundingClientRect();
                return m.children.length < 2 ? 0 : gameViews.solid.plan.items.filter((i) => { const b = s.box(i); return o.top + b.top + b.height > r.top + 2 && o.left + b.left < r.right && o.left + b.left + b.width > r.left; }).length; }""")
            report(name + "no card under the partners' strip", under == 0, under)
            apart = p.js("""async () => { const news = document.createElement('div'); news.className = 'nt-news'; news.innerHTML = '<div><b>The game passes for you</b><span>With this many players</span></div>';
                document.querySelector('.t3-seats:not(.nt-mine)').after(news); gameViews.solid.fitQuestion(); await new Promise((d) => setTimeout(d, 50));
                const gap = document.querySelector('.t3-cameras').getBoundingClientRect().top - news.getBoundingClientRect().bottom; news.remove(); gameViews.solid.fitQuestion(); return gap; }""")
            report(name + "the camera buttons stand below a message", apart >= 0, apart)
        report(name + "the smallest card is %d pixels wide" % found["width"], found["width"] >= (20 if phone else 28))
        strip = p.page.locator(".t3-seats [data-pick='1']").first
        (strip.tap if phone else strip.click)()
        p.page.wait_for_timeout(700)
        report(name + "a player's strip is the answer", [a.get("decisionValue") for a in p.answers] == [["0"]], p.answers)
        ends = "; ".join("%d. p%d%s" % (i, i, " (out in round 9: Life Force depleted)" if i > 1 else "") for i in range(1, n + 1))
        p.js("(lines) => { lines.forEach((l) => ui.chatBox.appendMessage(l, 'gameMessage')); gameViews.solid.changed && gameViews.solid.changed(); }", ["p1 is the winner due to: everybody else is out of the game", "Order of finish: " + ends])
        try:
            p.page.wait_for_selector(".nt-news .nt-order", timeout=8000)
            p.page.wait_for_timeout(600)
            over = p.js("""() => { const n = document.querySelector('.nt-news').getBoundingClientRect(); return [...document.querySelectorAll('.t3-cameras button')].filter((b) => { const r = b.getBoundingClientRect(); return r.width && r.top < n.bottom && r.bottom > n.top; }).length; }""")
        except Exception as e:
            over = str(e)[:200]
        report(name + "at the end no camera button covers the result", over == 0, over)
        p.close()


def main():
    parser = argparse.ArgumentParser(description="The 3D table in a browser: docs/table-3d.md")
    parser.add_argument("--shots", metavar="FOLDER", help="save pictures of the tables there")
    shots = parser.parse_args().shots
    if shots: os.makedirs(shots, exist_ok=True)
    with sync_playwright() as pw:
        # A computer without a graphics card draws in software
        chrome = {"executable_path": os.environ["CHROME"]} if os.environ.get("CHROME") else {}
        browser = pw.chromium.launch(args=["--font-render-hinting=none", "--use-angle=swiftshader", "--enable-unsafe-swiftshader", "--ignore-gpu-blocklist"], **chrome)
        not_loaded(browser)
        switching(browser)
        for phone in (False, True):
            camera(browser, phone)
            cards(browser, phone, shots)
            budget(browser, phone)
        answers(browser)
        battle(browser, shots)
        mats(browser, shots)
        settings(browser, shots)
        victory(browser, shots)
        other_fans(browser, shots)
        big_games(browser, shots)
        browser.close()
    print("%d wrong" % len(failures) if failures else "all good")
    sys.exit(1 if failures else 0)


if __name__ == "__main__":
    main()
