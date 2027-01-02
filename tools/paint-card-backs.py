"""Paints the card backs that players can buy (#2003, docs/credits.md). Needs Python with numpy and Pillow.

    tools/paint-card-backs.py [--sheet FILE]

Each is a picture of our own, painted here by numbers, around the medallion of the usual back (images/cardback-light.jpg,
cardback-dark.jpg), toned to go with it: so a back always says at once whether the card is Light or Dark. Light backs have a
bright steel rim, Dark ones a dark rim. They are written to images/backs/<side>cardback-<name>.webp; the game page finds
them by that name (Card.js). Painting again gives the same pictures.
"""
import argparse
import os

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

WEB = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "gemp-swccg-async", "src", "main", "web", "images")
K = 2                                # painted twice as large, then made smaller
W, H = 350 * K, 490 * K
PLATE = (18 * K, 16 * K, 332 * K, 472 * K)
DISC = {"light": (175.5, 232, 133.5), "dark": (177, 246, 134)}   # the medallion: middle and radius, in the usual back


def canvas(w, h):
    """The size that is painted from now on: also for the table mats (paint-table-mats.py)."""
    global W, H, X, Y, U, V
    W, H = w, h
    Y, X = np.mgrid[0:H, 0:W].astype(np.float32)
    U, V = X / W, Y / H


canvas(W, H)


def rgb(text):
    return np.array([int(text[i:i + 2], 16) for i in (0, 2, 4)], np.float32) / 255


def smooth(a, b, x):
    t = np.clip((x - a) / (b - a), 0, 1)
    return t * t * (3 - 2 * t)


def mix(a, b, t):
    return a + (b - a) * (t[..., None] if isinstance(t, np.ndarray) and t.ndim == 2 else t)


def ramp(x, *stops):
    """Colors along x: (place, color), ..."""
    places = [s[0] for s in stops]
    colors = np.array([rgb(s[1]) for s in stops])
    return np.stack([np.interp(x, places, colors[:, c]) for c in range(3)], -1).astype(np.float32)


def noise(rng, across, down):
    """Soft noise from 0 to 1 with this many bumps across and down."""
    grid = Image.fromarray((rng.random((max(2, int(down) + 2), max(2, int(across) + 2))) * 255).astype(np.uint8))
    return np.asarray(grid.resize((W, H), Image.BICUBIC), np.float32) / 255


def clouds(rng, across, down, octaves=6):
    total, weight, size = 0, 0, 1.0
    for _ in range(octaves):
        total = total + noise(rng, min(W, across), min(H, down)) * size
        weight += size
        size *= .55
        across, down = across * 2, down * 2
    out = total / weight
    return (out - out.min()) / (out.max() - out.min())


def glow(x, y, size, power=2.0):
    return 1 / (1 + (np.hypot(X - x * W, Y - y * H) / (size * W)) ** power)


def drawn(paint, blur=0.0):
    """What paint(draw) draws in white, as numbers from 0 to 1; twice as fine, so that its edges are soft."""
    image = Image.new("L", (W * 2, H * 2), 0)
    paint(ImageDraw.Draw(image))
    image = image.resize((W, H), Image.LANCZOS)
    return np.asarray(image.filter(ImageFilter.GaussianBlur(blur)) if blur else image, np.float32) / 255


def ridge(rng, height, rough, steps=7):
    """The line of hills: a height (part of the picture) for every column."""
    line = np.zeros(W, np.float32)
    for i in range(steps):
        points = rng.random(3 * 2 ** i + 2) - .5
        line += np.interp(np.linspace(0, len(points) - 1, W), np.arange(len(points)), points) * rough * .5 ** i
    return height + line


# ---- the eight pictures: each gives colors from 0 to 1 for the whole card

def twin_suns(rng):
    """Two suns go down over the Dune Sea."""
    art = ramp(V, (0, "2d3a63"), (.18, "6b5a86"), (.36, "c97f72"), (.5, "f2ae6a"), (.62, "ffdc95"), (1, "ffdc95"))
    wisps = clouds(rng, 2, 22)
    art = mix(art, rgb("ffd9b0"), smooth(.55, .9, wisps) * smooth(.62, .2, V) * .5)
    for x, y, size, color in ((.165, .115, .062, "fff6d8"), (.335, .062, .036, "ffc9a0")):
        art = art + glow(x, y, size * 1.9, 2.2)[..., None] * rgb("ff9a4a") * .55
        art = mix(art, rgb(color), smooth(size * W + 1.5, size * W - 1.5, np.hypot(X - x * W, Y - y * H)))
    for i, (height, color, edge) in enumerate((("0.615", "c98a5d", "ffd7a0"), ("0.72", "a8643f", "f6b578"), ("0.83", "7a4430", "d98a58"))):
        line = ridge(rng, float(height), .10)
        under = V - line[None, :]
        ground = mix(rgb(color), rgb(color) * .55, np.clip(under * 3.2, 0, 1))
        ripples = np.sin((V * 210 + np.sin(U * 9 + i * 2) * 3 + noise(rng, 6, 9) * 9)) * .5 + .5
        ground = ground * (1 + (ripples[..., None] - .5) * .16 * np.clip(under * 9, 0, 1)[..., None])
        ground = mix(ground, rgb(edge), np.exp(-np.clip(under, 0, 1) * 75))
        art = mix(art, ground, smooth(-.0012, .0012, under))
    return art


def hoth(rng):
    """Green and blue light over the ice."""
    art = ramp(V, (0, "0e2440"), (.35, "2c5f86"), (.62, "9cc9dd"), (1, "9cc9dd"))
    stars = (rng.random((H // 2, W // 2)) > .9982).astype(np.float32)
    art = art + np.asarray(Image.fromarray((stars * 255).astype(np.uint8)).resize((W, H), Image.BILINEAR), np.float32)[..., None] / 255 * smooth(.45, .05, V)[..., None]
    for place, wide, color, power in ((.10, .17, "6dffd0", .62), (.21, .13, "59b8ff", .5), (.32, .10, "b6f3ff", .33)):
        middle = place + .055 * np.sin(U * 7 + place * 30) + .03 * np.sin(U * 17 + place * 9)
        d = V - middle
        curtain = np.where(d < 0, np.exp(d / .018), np.exp(-d / wide))
        rays = .55 + .45 * noise(rng, 70, 2) * (.5 + noise(rng, 14, 2))
        art = art + (curtain * rays * power)[..., None] * rgb(color)
    for height, rough, top, low in ((.60, .17, "d9eef7", "6d9fbd"), (.74, .13, "f2fbff", "82b0cb"), (.86, .08, "ffffff", "a9cbdf")):
        line = ridge(rng, height, rough)
        under = V - line[None, :]
        slope = np.gradient(np.convolve(np.pad(line, 60, "edge"), np.ones(121) / 121, "valid"))[None, :] * H
        facets = clouds(rng, 9, 16)
        ground = mix(rgb(top), rgb(low), np.clip(.25 + slope * .55 + (facets - .5) * 1.1 + under * 1.2, 0, 1))
        art = mix(art, ground, smooth(-.001, .001, under))
    return art


def endor(rng):
    """Under the trees of the forest moon."""
    art = ramp(V, (0, "dff2b4"), (.3, "8fbf6a"), (.65, "3f7d48"), (1, "1d4a30"))
    art = mix(art, rgb("f4ffd0"), glow(.72, .05, .30, 2) * .95)
    for depth in range(5):
        near = depth / 4
        color = rgb("86b070") * (1 - near) + rgb("16311f") * near
        count = 9 - depth
        places = (np.arange(count) + rng.random(count) * .8) / count * 1.1 - .05
        def trees(draw):
            for x in places:
                wide = (.010 + .030 * near) * (.8 + rng.random() * .5)
                lean = (rng.random() - .5) * .05
                draw.polygon([((x - wide * .7 + lean) * W * 2, 0), ((x + wide * .7 + lean) * W * 2, 0), ((x + wide * 1.5) * W * 2, H * 2), ((x - wide * 1.5) * W * 2, H * 2)], fill=255)
        mask = drawn(trees, 2.2 * (1 - near))
        bark = .8 + .4 * noise(rng, 120, 14)
        art = mix(art, color * bark[..., None], mask * (.55 + .45 * near))
        art = mix(art, rgb("cfe89c"), smooth(.35, .95, clouds(rng, 3, 5)) * .22 * (1 - near))
    beams = np.exp(-((((U - .72) * 1.0 + (V - .05) * .75) % .17 - .085) / .030) ** 2) * smooth(1.0, .05, V) * smooth(-.25, .1, V - (U - .72) * -.2)
    art = art + (beams * .22)[..., None] * rgb("f0ffb8")
    for (top, turn, color, sign) in ((.83, 0, "2f6b3a", 1), (.91, 3, "1a4427", 1)):
        def ferns(draw):
            for _ in range(46):
                x, high = rng.random() * 1.1 - .05, .05 + rng.random() * .07
                for side in (-1, 1):
                    for step in range(9):
                        t = step / 8
                        px, py = x + side * t * .085, top + .06 - np.sin(t * 2.4) * high
                        draw.ellipse([(px - .010) * W * 2, (py - .003) * H * 2, (px + .010) * W * 2, (py + .012 * (1 - t)) * H * 2], fill=255)
            draw.rectangle([0, (top + .055) * H * 2, W * 2, H * 2], fill=255)
        art = mix(art, rgb(color) * (.75 + .5 * clouds(rng, 30, 40))[..., None], drawn(ferns))
    motes = np.zeros((H, W), np.float32)
    for _ in range(26):
        motes += glow(rng.random(), .1 + rng.random() * .75, .0022 + rng.random() * .0022, 3)
    return art + np.clip(motes, 0, 1)[..., None] * rgb("f6ffc0") * .8


def cloud_city(rng):
    """Above the clouds of Bespin in the evening."""
    art = ramp(V, (0, "5d6fa5"), (.25, "b58fb0"), (.48, "f3b39a"), (.7, "ffdcae"), (1, "f6c59f"))
    art = mix(art, rgb("fff3cf"), glow(.22, .40, .34, 2) * .7)
    for i in range(9):
        t = i / 8
        bank = clouds(rng, 2.4 + i * .25, 5 + i * .7, 4) * .86 + clouds(rng, 16, 22, 3) * .14
        line = .12 + t * .80
        body = smooth(.40, .72, bank * .75 + np.exp(-((V - line) / .10) ** 2) * .42) * np.exp(-((V - line) / .15) ** 4)
        lit = np.clip((bank - np.roll(bank, 16, 0)) * 5 + .55, 0, 1)
        color = mix(mix(rgb("b9788f"), rgb("8d6a93"), 1 - t), mix(rgb("fff1d6"), rgb("ffd0b4"), 1 - t), lit)
        art = mix(art, color, body * (.35 + .6 * t))
    def city(draw):
        x, y, s = .795 * W * 2, .105 * H * 2, W * 2 * .105
        draw.ellipse([x - s, y - s * .17, x + s, y + s * .17], fill=255)
        draw.polygon([(x - s * .9, y), (x + s * .9, y), (x + s * .16, y + s * .62), (x + s * .05, y + s * 1.15), (x - s * .05, y + s * 1.15), (x - s * .16, y + s * .62)], fill=255)
        for at, wide, high in ((-.45, .05, .28), (-.22, .07, .42), (0, .10, .55), (.25, .06, .36), (.5, .05, .25)):
            draw.rounded_rectangle([x + (at - wide) * s, y - high * s, x + (at + wide) * s, y], s * .05, fill=255)
    shape = drawn(city)
    art = mix(art, ramp(U, (0, "fff0d8"), (.72, "ffe2c4"), (.9, "7d5a7f"), (1, "7d5a7f")), shape * .92)
    return art


def carbonite(rng):
    """A slab of carbonite, just out of the chamber."""
    bend = clouds(rng, 2, 3, 3)
    folds = (np.sin(V * 9 + bend * 11 + U * 5) * .5 + .5) * .5 + clouds(rng, 5, 7, 4) * .5
    dy, dx = np.gradient(np.asarray(Image.fromarray((folds * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(5)), np.float32))
    light = np.clip(.44 + (-dx - dy) * .085, 0, 1.3)
    art = ramp(np.clip(light, 0, 1), (0, "0a0a0c"), (.35, "29272a"), (.6, "574b43"), (.85, "a17c55"), (1, "f2cf98"))
    art = art * (.90 + .18 * noise(rng, 170, 240))[..., None]
    steam = smooth(.42, .9, clouds(rng, 3, 4))
    art = mix(art, rgb("e0803a"), steam * smooth(.55, 1.0, V) * .50)
    art = mix(art, rgb("7fa6c8"), smooth(.5, .95, clouds(rng, 4, 5)) * smooth(.45, 0, V) * .38)
    for x in (.085, .915):
        for y in np.linspace(.09, .91, 8):
            art = art + glow(x, y, .006, 2.4)[..., None] * rgb("ff8a3c" if int(y * 100) % 3 else "7fd0ff") * 1.1
    return art


def lightning(rng):
    """What the Emperor gives those who will not be turned."""
    art = ramp(V, (0, "0c0820"), (.5, "1b1240"), (1, "07050f"))
    art = art + (clouds(rng, 3, 4)[..., None] ** 2) * rgb("4a3aa8") * .55
    def bolt(points, x0, y0, x1, y1, rough):
        if abs(x1 - x0) + abs(y1 - y0) < .012:
            points.append((x1, y1))
            return
        mx, my = (x0 + x1) / 2 + (rng.random() - .5) * rough, (y0 + y1) / 2 + (rng.random() - .5) * rough * .7
        bolt(points, x0, y0, mx, my, rough * .53)
        bolt(points, mx, my, x1, y1, rough * .53)
    strands = []
    for start, end, size in (((.04, .02), (.55, .98), 5), ((.97, .03), (.40, .97), 5), ((.30, .0), (.03, .74), 3.5), ((.66, .0), (.98, .70), 3.5), ((.50, .0), (.72, .99), 3)):
        points = [start]
        bolt(points, *start, *end, .34)
        strands.append((points, size))
        for _ in range(7):
            at = points[int(rng.random() * len(points) * .9)]
            branch = [at]
            bolt(branch, *at, at[0] + (rng.random() - .5) * .42, at[1] + rng.random() * .20, .14)
            strands.append((branch, 1.6))
    def draw_all(draw):
        for points, size in strands:
            draw.line([(x * W * 2, y * H * 2) for x, y in points], fill=255, width=int(size), joint="curve")
    lines = drawn(draw_all)
    wide, near = drawn(draw_all, 26), drawn(draw_all, 6)
    return art + wide[..., None] * rgb("5a3cff") * 3.4 + near[..., None] * rgb("8a8cff") * 1.25 + lines[..., None] * rgb("f2f0ff")


def trench(rng):
    """The plates of a battle station from above, its trench, and green fire."""
    art = np.full((H, W, 3), rgb("23272d"), np.float32)
    shade = np.zeros((H, W), np.float32)
    def split(x0, y0, x1, y1, depth):
        wide, high = x1 - x0, y1 - y0
        if depth == 0 or (wide < 34 and high < 34) or (depth < 4 and rng.random() < .16):
            x0, y0, x1, y1 = int(x0), int(y0), int(x1), int(y1)
            if x1 - x0 < 4 or y1 - y0 < 4:
                return
            tone = .30 + rng.random() * .5
            shade[y0:y1, x0:x1] = tone
            shade[y0:y0 + 2, x0:x1] = tone + .28
            shade[y0:y1, x0:x0 + 2] = tone + .18
            shade[y1 - 2:y1, x0:x1] = .06
            shade[y0:y1, x1 - 2:x1] = .10
            if rng.random() < .33:                      # a grating
                for y in range(y0 + 6, y1 - 5, 7):
                    shade[y:y + 2, x0 + 6:x1 - 6] = tone - .22
            return
        cut = .3 + rng.random() * .4
        if wide > high:
            split(x0, y0, x0 + wide * cut, y1, depth - 1), split(x0 + wide * cut, y0, x1, y1, depth - 1)
        else:
            split(x0, y0, x1, y0 + high * cut, depth - 1), split(x0, y0 + high * cut, x1, y1, depth - 1)
    split(0, 0, W, H, 9)
    art = ramp(np.clip(shade, 0, 1), (0, "05070a"), (.3, "1b2027"), (.6, "39414c"), (1, "7d8896"))
    art = art * (.8 + .4 * clouds(rng, 5, 7))[..., None]
    middle = .5
    gap = np.abs(U - middle)
    art = mix(art, rgb("040608"), smooth(.075, .065, gap))
    walls = smooth(.035, .065, gap) * smooth(.075, .068, gap)
    art = art + (walls * (.5 + .5 * np.sin(V * 420)))[..., None] * rgb("59708a") * .55
    for side in (-1, 1):
        art = art + np.exp(-((U - middle - side * .078) / .0035) ** 2)[..., None] * rgb("a9c0d6") * .55
    for _ in range(150):                                # lit windows
        x, y = int(rng.random() * (W - 6)), int(rng.random() * (H - 4))
        art[y:y + 2, x:x + 3] = rgb("ffe7a8") * (.5 + rng.random() * .5)
    def fire(draw):
        for x, y, long in ((.486, .03, .09), (.514, .115, .07), (.487, .80, .10), (.513, .90, .08)):
            draw.line([(x * W * 2, y * H * 2), (x * W * 2, (y + long) * H * 2)], fill=255, width=9)
    return art + drawn(fire, 13)[..., None] * rgb("2bff5a") * 4 + drawn(fire, 3)[..., None] * rgb("46ff6c") + drawn(fire)[..., None] * rgb("eaffea")


def royal_guard(rng):
    """The red of the Emperor's guards."""
    wave = U * 26 + np.sin(V * 3.1 + U * 5) * 1.5 + (clouds(rng, 3, 2, 3) - .5) * 9
    fold = np.sin(wave) * .6 + np.sin(wave * .47 + 1.3) * .4
    art = ramp(np.clip(fold * .5 + .5, 0, 1), (0, "120204"), (.35, "4c070c"), (.7, "a01319"), (.9, "cf2a28"), (1, "ef6a55"))
    art = art * (.90 + .2 * noise(rng, 340, 480))[..., None] * (1.05 - .55 * np.abs(V - .42))[..., None]
    lines = np.zeros((H, W), np.float32)
    for inset, wide in ((.085, 2.6), (.105, 1.2)):
        d = np.maximum(np.abs(X - W / 2) - (W / 2 - inset * W), np.abs(Y - .4985 * H) - (.4985 * H - inset * W - .004 * H))
        lines = np.maximum(lines, smooth(wide + 1, wide - 1, np.abs(d)))
    gold = ramp(np.clip(.5 + .5 * np.sin((U + V) * 9), 0, 1), (0, "7a5420"), (.5, "d9a94c"), (1, "fff0b8"))
    return mix(art, gold, lines * .95)


BACKS = {  # name: (painter, tone of the medallion, how much of it, brightness)
    "light": {"twin-suns": (twin_suns, "ffdcb0", .75, 1.10), "hoth": (hoth, "cfeaff", .80, 1.16), "endor": (endor, "dfeec0", .78, 1.08), "cloud-city": (cloud_city, "ffe0d6", .75, 1.14)},
    "dark": {"carbonite": (carbonite, "e8b87c", .75, .95), "force-lightning": (lightning, "b9b4ff", .80, 1.0), "trench": (trench, "bcd0e0", .6, .95), "royal-guard": (royal_guard, "ffdda0", .80, .95)},
}


def back(side, name):
    painter, tone, much, bright = BACKS[side][name]
    rng = np.random.default_rng(sum(map(ord, name)) * 7919)
    usual = np.asarray(Image.open(os.path.join(WEB, "cardback-" + side + ".jpg")).convert("RGB").resize((W, H), Image.LANCZOS), np.float32) / 255
    art = np.clip(painter(rng), 0, 1)
    # On metal: fine grain, darker towards the corners
    art = art * (.965 + .07 * rng.random((H, W)).astype(np.float32))[..., None]
    art = art * (1 - .42 * np.clip(np.hypot((U - .5) * 1.5, (V - .5) * 1.5) - .55, 0, 1))[..., None]
    x0, y0, x1, y1 = PLATE
    inside = np.minimum(np.minimum(X - x0, x1 - X), np.minimum(Y - y0, y1 - Y)) / K
    rim = rgb("e4e7ea" if side == "light" else "6d747d") * .75 + rgb(tone) * .25
    light = np.where((X - x0 < 3 * K) | (Y - y0 < 3 * K), 1.06, .62)
    art = mix(art, np.clip(rim * light[..., None], 0, 1), smooth(3.2, 2.2, inside))
    art = art * (1 - .5 * np.exp(-np.clip(inside - 3, 0, 99) / 2.2) * (inside > 2.8))[..., None]
    # The medallion, with its shadow on the plate
    cx, cy, radius = (n * K for n in DISC[side])
    far = np.hypot(X - cx, Y - cy)
    shadow = smooth(radius + 20 * K, radius - 6 * K, np.hypot(X - cx - 3 * K, Y - cy - 6 * K))
    art = art * (1 - .62 * shadow)[..., None]
    grey = usual @ np.array([.3, .59, .11], np.float32)
    toned = mix(usual, grey[..., None] * rgb(tone) * 1.12, much) * bright
    art = mix(art, np.clip(toned, 0, 1), smooth(radius + .6 * K, radius - .6 * K, far))
    edge = np.exp(-((far - radius + 1.2 * K) / (1.1 * K)) ** 2) * np.clip(.55 - ((X - cx) + (Y - cy)) / radius * .45, 0, 1)
    art = art + edge[..., None] * rgb(tone) * (.75 if side == "light" else .55)
    out = mix(np.zeros(3, np.float32), np.clip(art, 0, 1), smooth(-.5, .5, inside))
    return Image.fromarray((np.clip(out, 0, 1) * 255).astype(np.uint8)).resize((350, 490), Image.LANCZOS)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Paints images/backs")
    parser.add_argument("--sheet", help="also one picture with all of them beside the usual backs, large and as small as on a table")
    options = parser.parse_args()
    os.makedirs(os.path.join(WEB, "backs"), exist_ok=True)
    shown = []
    for side, names in BACKS.items():
        row = [Image.open(os.path.join(WEB, "cardback-" + side + ".jpg")).convert("RGB")]
        for name in names:
            path = os.path.join(WEB, "backs", side + "cardback-" + name + ".webp")
            back(side, name).save(path, quality=84, method=6)
            row.append(Image.open(path).convert("RGB"))
            print(path.split("images/")[1], os.path.getsize(path) // 1024, "KB")
        shown.append(row)
    if options.sheet:
        sheet = Image.new("RGB", (5 * 360, 2 * 580), (40, 52, 64))
        for y, row in enumerate(shown):
            for x, one in enumerate(row):
                sheet.paste(one, (x * 360 + 5, y * 580 + 5))
                sheet.paste(one.resize((43, 60), Image.LANCZOS), (x * 360 + 150, y * 580 + 503))
        sheet.save(options.sheet)
