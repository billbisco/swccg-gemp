#!/usr/bin/env python3
"""Makes the shop's pictures of rooms, victory scenes and keepsakes (#2016, #2018) from what the game itself draws.

    tools/paint-room-pictures.py

Needs Python Playwright and Pillow; no server. Run it again when a room or a scene in js/gemp-016/table/ has changed. The pictures
are 560 to 240 and under 30 KB: images/rooms, images/scenes, images/shelf.
"""
# run-checks: not here: it makes pictures
import importlib.util, io, json, os
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location("table", os.path.join(HERE, "table-3d-check.py"))
table = importlib.util.module_from_spec(spec)
spec.loader.exec_module(table)
WEB = os.path.realpath(table.perf.WEB)
LOOKS = json.load(open(os.path.join(HERE, "../src/gemp-swccg-server/src/main/resources/looks.json"), encoding="utf-8"))
CARD = b"<svg xmlns='http://www.w3.org/2000/svg' width='350' height='490'><rect width='350' height='490' rx='16' fill='#181a1f'/><rect x='16' y='16' width='318' height='40' fill='#d9d2bd'/><rect x='16' y='62' width='318' height='210' fill='#7d8b8f'/><path d='M16 272l90-120 70 80 60-50 98 90z' fill='#56645f'/><rect x='16' y='280' width='318' height='194' fill='#c9c0a6'/></svg>"


def keep(png, path):
    picture = Image.open(io.BytesIO(png)).convert("RGB")
    wide, high = picture.size
    take = round(wide * 3 / 7)
    top = (high - take) // 2
    os.makedirs(os.path.dirname(path), exist_ok=True)
    quality = 82
    while True:
        picture.crop((0, top, wide, top + take)).resize((560, 240), Image.LANCZOS).save(path, "WEBP", quality=quality, method=6)
        if os.path.getsize(path) <= 30 * 1024:
            return print(path, os.path.getsize(path))
        quality -= 6


with table.sync_playwright() as playwright:
    browser = playwright.chromium.launch(args=["--font-render-hinting=none", "--use-gl=angle", "--use-angle=swiftshader", "--enable-unsafe-swiftshader"])
    table.perf.PICTURE, table.perf.picture = CARD, lambda path: CARD
    table.FULL = lambda: table.seats(2, False)
    page = table.Page(browser, seat="p1")
    page.page.set_viewport_size({"width": 1400, "height": 700})
    page.page.add_style_tag(content=".nt-board, .t3-marks, #main, .t3-cameras, .ui-tabs, #bottomLeftTabs { visibility: hidden !important; } .t3-stage { visibility: visible !important; z-index: 99999 !important; position: fixed !important; inset: 0 !important; }")
    shot = "() => { const s = gameViews.solid.scene; s.size(1400, 700, {left: 0, right: 0, top: 0, bottom: 0}); %s; s.place(); s.aim(s.view); s.lookIn(); s.renderer.render(s.scene, s.camera); return s.canvas.toDataURL('image/png'); }"
    import base64
    data = lambda text: base64.b64decode(page.js(text).split(",")[1])
    for room in ["convention"] + [i["id"] for i in LOOKS if i["kind"] == "room"]:
        page.js("(id) => { gameViews.solid.rooms.chosen = id; gameViews.draw(); }", "" if room == "convention" else room)
        page.page.wait_for_timeout(2500)
        keep(data(shot % "s.view = {x: 0, z: -1.6, far: 21, tilt: 1.2, turn: .5}"), os.path.join(WEB, "images/rooms", room.replace("room-", "") + ".webp"))
    page.js("() => { gameViews.solid.rooms.chosen = 'room-tavern'; gameViews.draw(); }")
    for thing in [i["id"] for i in LOOKS if i["kind"] == "shelf"]:
        page.js("(id) => { ui.sentShelves = [id, '']; ui.useLooks(); gameViews.draw(); }", thing)
        page.page.wait_for_timeout(1500)
        keep(data(shot % "const r = s.plan.rugs.find((r) => r.shelf); s.view = {x: r.x0 + .1, z: r.z1 - .95, far: 4.2, tilt: 1.02, turn: -.35}"), os.path.join(WEB, "images/shelf", thing.replace("shelf-", "") + ".webp"))
    for scene in [i["id"] for i in LOOKS if i["kind"] == "scene"]:
        keep(data("""async () => { const m = await import(new URL('js/gemp-016/table/victoryScenes.js', document.baseURI).href), c = document.createElement('canvas'); c.width = 1120; c.height = 560; const one = m.SCENES['%s']; one.make(1120, 560)(c.getContext('2d'), one.best); return c.toDataURL('image/png'); }""" % scene), os.path.join(WEB, "images/scenes", scene.replace("scene-", "") + ".webp"))
    print(page.errors or "no script errors")
    browser.close()
