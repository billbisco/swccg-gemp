"""Paints the table mats that players can buy (#2003, docs/credits.md). Needs Python with numpy and Pillow.

    tools/paint-table-mats.py [NAME ...] [--sheet FILE]

Each is a place seen from high above, painted here by numbers like the card backs (paint-card-backs.py). Cards, names and
numbers lie on them: so they are dark and calm, without anything small and bright, and no part of them is needed to know the place. Every mat has
the same brightness in the end (LIGHT). The table shows the part that fits somebody's side, from the middle. They are written to
images/mats/<name>.webp. Painting again gives the same pictures.
"""
import argparse
import importlib.util
import os

import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location("backs", os.path.join(HERE, "paint-card-backs.py"))
p = importlib.util.module_from_spec(spec)
spec.loader.exec_module(p)
rgb, smooth, mix, ramp, clouds, noise, glow, drawn = p.rgb, p.smooth, p.mix, p.ramp, p.clouds, p.noise, p.glow, p.drawn
SIZE = (1400, 600)
K = 2
p.canvas(SIZE[0] * K, SIZE[1] * K)
W, H, U, V, X, Y = p.W, p.H, p.U, p.V, p.X, p.Y
LIGHT = .155                         # the mean brightness of every mat: white words on it are easy to read
MOST = .40                           # no large part is brighter than this


def soft(field, size):
    """Blurred by this many pixels of the finished picture."""
    wide = max(1, int(round(size * K)))
    for axis in (0, 1, 0, 1, 0, 1):                                   # three boxes are as good as a bell
        many = [(0, 0), (0, 0)]
        many[axis] = (wide + 1, wide)
        total = np.cumsum(np.pad(field, many, "edge").astype(np.float64), axis)
        ends = [slice(None), slice(None)], [slice(None), slice(None)]
        ends[0][axis], ends[1][axis] = slice(2 * wide + 1, None), slice(None, -(2 * wide + 1))
        field = ((total[tuple(ends[0])] - total[tuple(ends[1])]) / (2 * wide + 1)).astype(np.float32)
    return field


def relief(height, strength, angle=-2.3):
    """Light from the side on a ground of these heights: 0 in the shadow, .5 flat, 1 in the light."""
    dy, dx = np.gradient(height)
    return np.clip(.5 + (dx * np.cos(angle) + dy * np.sin(angle)) * strength, 0, 1)


def warp(rng, across, down, much):
    return (clouds(rng, across, down, 4) - .5) * much


def dune_sea(rng):
    """Long dunes at night, two moons somewhere, and the pit where nobody should walk."""
    bend = warp(rng, 2.5, 1.6, 2.6)
    wave = V * 5.2 + U * 1.5 + bend
    saw = (wave % 1)
    dunes = np.where(saw < .74, saw / .74, (1 - saw) / .26) ** 1.25      # a long slope to the wind, a short one behind it
    dunes = soft(dunes, 5)
    fine = np.sin((V * 66 + U * 12 + bend * 9 + warp(rng, 7, 4, 2.4)) * 2 * np.pi) * .5 + .5
    lit = relief(dunes * 120, .17, 1.35)
    art = ramp(lit * .8 + dunes * .2, (0, "2a1813"), (.35, "44281a"), (.6, "6b4426"), (1, "b98546"))
    art = art * (.93 + .14 * fine * smooth(.3, .7, lit))[..., None]
    cx, cy, size = .735 * W, .50 * H, .105 * H                           # the Great Pit of Carkoon
    far, way = np.hypot(X - cx, (Y - cy) * 1.15) / size, np.arctan2(Y - cy, X - cx)
    far = far + np.sin(way * 5 + 1) * .035 + np.sin(way * 9) * .02
    slope = smooth(2.3, 1.0, far)
    art = mix(art, rgb("2c1a14"), slope * .72)
    art = mix(art, ramp(np.clip(far, 0, 1), (0, "050304"), (.45, "150a0b"), (1, "3a1d18")), smooth(1.03, .97, far))
    for ring, count, long in ((.93, 26, .30), (.66, 19, .24), (.42, 12, .18)):   # teeth, pointing down
        t = (way / (2 * np.pi) * count + ring * 7) % 1
        inside = (ring - far) / long
        tooth = smooth(.0, .05, inside) * smooth(1.0, .9, inside) * smooth(.06, 0, np.abs(t - .5) - .34 * (1 - np.clip(inside, 0, 1)))
        art = mix(art, rgb("a98a64"), tooth * .62)
    return art


def hoth(rng):
    """Snow fields at night with the wind in them, cracks in the ice, and the feet of something very large."""
    bend = warp(rng, 2, 1.4, 1.5)
    drift = np.zeros((H, W), np.float32)
    for across, size in ((3, 1.0), (7, .42), (16, .16)):
        drift = drift + clouds(rng, across, across * .9, 3) * size
    ridges = 1 - np.abs(((V * 3.1 - U * 2.2 + bend * 1.5 + clouds(rng, 5, 3, 4) * .9) % 1) * 2 - 1)
    height = soft(drift * 1.4 + ridges ** 3 * .42 + clouds(rng, 30, 40, 3) * .10, 1.3)
    lit = relief(height * 120, .30, -2.5)
    art = ramp(lit, (0, "0a1b30"), (.35, "1b3a57"), (.55, "34607f"), (.8, "7ba9c4"), (1, "d2ecf6"))
    art = mix(art, rgb("2f8f86"), smooth(.45, .95, clouds(rng, 2, 2, 3)) * .28)      # the lights of the night, mirrored
    crack = np.abs(clouds(rng, 5, 3, 5) - .5)                                          # blue ice
    art = mix(art, rgb("0a2f4d"), smooth(.006, .001, crack) * .25 * smooth(.4, .7, clouds(rng, 3, 2, 3)))
    feet = np.zeros((H, W), np.float32)
    turn = -.16
    for n in range(10):
        for side in (-1, 1):
            along, beside = (n + (.5 if side > 0 else 0)) * .105 - .03, side * .058
            x, y = (along * np.cos(turn) * W - beside * np.sin(turn) * H), (.66 * H + along * np.sin(turn) * W + beside * np.cos(turn) * H)
            r = np.hypot(X - x, (Y - y)) / (.0195 * H)
            feet = np.maximum(feet, smooth(1.12, .9, r))
            for toe in (-.55, .55):
                feet = np.maximum(feet, smooth(1.1, .85, np.hypot(X - x - .020 * H * np.cos(turn + toe), Y - y - .020 * H * np.sin(turn + toe)) / (.0085 * H)))
    steps = relief(soft(-feet, 1.1) * 16, .16, -2.5)
    art = mix(art, rgb("0b2138"), feet * .62)
    return art * (1 + (steps - .5) * .75)[..., None]


def endor(rng):
    """The forest moon from above the trees, and a clearing that the sun reaches."""
    art = np.full((H, W, 3), rgb("0a1710"), np.float32)
    ground = np.zeros((H, W), np.float32)
    shade = np.zeros((H, W), np.float32)
    tone = np.zeros((H, W), np.float32)
    places = []
    for _ in range(9000):
        x, y = rng.random() * W, rng.random() * H
        r = (.030 + rng.random() ** 2 * .050) * H
        path = y - (.60 * H + np.sin(x / W * 5.2) * .13 * H)
        if abs(path) < .028 * H + r * .55:                                            # where the speeder bikes go
            continue
        if all((x - a) ** 2 + (y - b) ** 2 > ((r + c) * .55) ** 2 for a, b, c in places):
            places.append((x, y, r))
    for x, y, r in sorted(places, key=lambda one: one[2]):
        x0, x1, y0, y1 = int(max(0, x - r * 1.3)), int(min(W, x + r * 1.3)), int(max(0, y - r * 1.3)), int(min(H, y + r * 1.3))
        dx, dy = X[y0:y1, x0:x1] - x, Y[y0:y1, x0:x1] - y
        way, far = np.arctan2(dy, dx), np.hypot(dx, dy) / r
        count, start = 13 + int(rng.random() * 9), rng.random() * 6.3
        edge = .84 + .11 * np.abs(np.sin(way * count / 2 + start)) + .05 * np.sin(way * 5 + start)
        crown = smooth(edge + .05, edge - .05, far)
        up = np.clip(1 - far / edge, 0, 1)
        twigs = .5 + .5 * np.sin(way * count + start * 2 + far * 5)
        light = np.clip(.30 + up * .42 - (dx + dy) / r * .17 + (twigs - .5) * .20 * np.clip(far * 1.6, 0, 1), 0, 1)
        own = rng.random()
        for field, value in ((shade, light), (tone, np.full_like(light, own)), (ground, np.ones_like(light))):
            field[y0:y1, x0:x1] = field[y0:y1, x0:x1] * (1 - crown) + value * crown
    leaves = ramp(shade, (0, "06110c"), (.35, "13301f"), (.65, "2d5a34"), (1, "6f9a4f"))
    leaves = mix(leaves, leaves * rgb("ffe9b0") * 1.25, tone * .45)
    soil = ramp(clouds(rng, 24, 12), (0, "141a10"), (1, "3a3a22"))
    art = mix(soil, leaves, ground)
    sun = smooth(.42, .85, clouds(rng, 2.4, 1.8, 3))
    art = art * (.55 + .8 * sun)[..., None]
    return mix(art, rgb("9fc0a0"), smooth(.55, 1, clouds(rng, 3, 2, 4)) * .11)          # a little mist


def cloud_city(rng):
    """The sea of clouds under the city, after the sun has gone."""
    bend = warp(rng, 2, 1.5, .5)
    banks = clouds(rng, 3, 3.4, 4)                                                      # where they stand high
    puffs = np.zeros((H, W), np.float32)
    for _ in range(5200):
        x, y = rng.random() * W, rng.random() * H
        high = float(banks[int(y), int(x)])
        r = (.018 + rng.random() ** 2 * .075 * (.35 + high)) * H
        x0, x1, y0, y1 = int(max(0, x - r)), int(min(W, x + r)), int(max(0, y - r)), int(min(H, y + r))
        round_ = np.sqrt(np.clip(1 - ((X[y0:y1, x0:x1] - x) ** 2 + (Y[y0:y1, x0:x1] - y) ** 2) / r ** 2, 0, 1)) * r / H
        puffs[y0:y1, x0:x1] = np.maximum(puffs[y0:y1, x0:x1], high * .30 * (round_ > 0) + round_)
    puffs = soft(puffs, 2.5) + soft(puffs, 10) + clouds(rng, 30, 40, 4) * .018
    lit = relief(puffs * H, .30, -2.1)
    tall = (puffs - puffs.min()) / (puffs.max() - puffs.min())
    art = ramp(np.clip(lit * .55 + tall * .62 - .06, 0, 1), (0, "1d1838"), (.3, "43325c"), (.5, "79526f"), (.72, "c58375"), (1, "ffd3a0"))
    art = mix(art, rgb("2a3566"), smooth(.25, .95, V + bend) * .34)
    cx, cy, size = .74 * W, .47 * H, .135 * H                                           # the city from above: rings and lights
    far, way = np.hypot(X - cx, Y - cy) / size, np.arctan2(Y - cy, X - cx)
    art = art * (1 - .50 * smooth(1.5, .8, np.hypot(X - cx - .03 * H, Y - cy - .05 * H) / size))[..., None]
    disc = ramp(np.clip(far, 0, 1), (0, "e0b9a4"), (.30, "96748a"), (.34, "40325a"), (.62, "8c6c84"), (.66, "3c3058"), (.94, "a88494"), (1, "ffd9b8"))
    spokes = smooth(.10, .03, np.abs(((way / (2 * np.pi) * 12) % 1) - .5)) * smooth(.34, .40, far)
    disc = disc * (1 - .35 * spokes)[..., None] * (1.05 - .35 * ((X - cx) + (Y - cy)) / size / 2)[..., None]
    art = mix(art, disc, smooth(1.015, .985, far) * .92)
    for ring, count in ((.48, 40), (.81, 64), (.17, 12)):
        t = (way / (2 * np.pi) * count) % 1
        lights = smooth(.016, .005, np.abs(far - ring)) * smooth(.22, .10, np.abs(t - .5)) * (noise(rng, 120, 60) > .42)
        art = mix(art, rgb("ffdb9a"), lights * .75)
    return art


def death_star(rng):
    """The plates of the battle station, its trench, and the lights of a hundred thousand offices."""
    shade = np.zeros((H, W), np.float32)

    def split(x0, y0, x1, y1, depth, start=.5):
        wide, high = x1 - x0, y1 - y0
        if depth == 0 or (wide < 44 and high < 44) or (depth < 6 and rng.random() < .13):
            x0, y0, x1, y1 = int(x0), int(y0), int(x1), int(y1)
            if x1 - x0 < 5 or y1 - y0 < 5:
                return
            tone = start + (rng.random() - .5) * .16
            shade[y0:y1, x0:x1] = tone
            shade[y0:y0 + 2, x0:x1] = tone + .13
            shade[y0:y1, x0:x0 + 2] = tone + .08
            shade[y1 - 2:y1, x0:x1] = tone - .26
            shade[y0:y1, x1 - 2:x1] = tone - .20
            if rng.random() < .16 and y1 - y0 > 24:
                for y in range(y0 + 8, y1 - 7, 8):
                    shade[y:y + 2, x0 + 8:x1 - 8] = tone - .10
            return
        cut = .3 + rng.random() * .4
        near = start + (rng.random() - .5) * .10
        if wide > high * 1.15:
            split(x0, y0, x0 + wide * cut, y1, depth - 1, near), split(x0 + wide * cut, y0, x1, y1, depth - 1, start)
        else:
            split(x0, y0, x1, y0 + high * cut, depth - 1, near), split(x0, y0 + high * cut, x1, y1, depth - 1, start)
    split(0, 0, W, H, 12)
    art = ramp(np.clip(shade, 0, 1), (0, "0b0e12"), (.35, "2a313a"), (.6, "525d69"), (1, "98a4b0"))
    art = art * (.72 + .5 * clouds(rng, 3, 2, 3))[..., None]
    gap = np.abs(V - .52) * H / K                                                       # the trench, from side to side
    art = mix(art, rgb("05070a"), smooth(19, 17, gap))
    walls = smooth(9, 16, gap) * smooth(18, 16.5, gap)
    art = art + (walls * (.5 + .5 * np.sin(U * 900)))[..., None] * rgb("59708a") * .40
    art = art + np.exp(-((gap - 19) / 1.0) ** 2)[..., None] * rgb("a9c0d6") * .28
    cx, cy, size = .27 * W, .20 * H, .30 * H                                           # the edge of the great dish
    far = np.hypot(X - cx, Y - cy) / size
    bowl = ramp(np.clip(.5 + ((X - cx) + (Y - cy)) / size * .32, 0, 1), (0, "151a20"), (1, "56616d")) * (.94 + .06 * np.cos(far * 40))[..., None]
    bowl = bowl * (1 - .45 * smooth(.028, .010, np.abs((np.arctan2(Y - cy, X - cx) / (2 * np.pi) * 8) % 1 - .5)) * smooth(.15, .25, far))[..., None]
    bowl = mix(bowl, rgb("3ea866"), np.exp(-(far / .075) ** 2) * .55)
    art = mix(art, bowl, smooth(1.004, .996, far))
    art = art + np.exp(-((far - 1) / .012) ** 2)[..., None] * rgb("8fa0b0") * .22
    for _ in range(620):
        x, y = int(rng.random() * (W - 8)), int(rng.random() * (H - 4))
        if far[y, x] > 1.03 and gap[y, x] > 22:
            art[y:y + 2, x:x + 3] = rgb("ffe7a8") * (.35 + rng.random() * .35)
    return art


MATS = {"hoth": (hoth, .9), "cloud-city": (cloud_city, .95), "death-star": (death_star, .9), "endor": (endor, 1.0), "dune-sea": (dune_sea, 1.0)}


def mat(name):
    painter, color = MATS[name]
    rng = np.random.default_rng(sum(map(ord, name)) * 7919)
    art = np.clip(painter(rng), 0, 1)
    grey = (art @ np.array([.3, .59, .11], np.float32))[..., None]
    art = np.clip(grey + (art - grey) * color, 0, 1)
    # Cloth: a fine weave, and what is bright is held back
    art = art * (.985 + .03 * rng.random((H, W)).astype(np.float32))[..., None]
    art = art * (LIGHT / float(art.mean()))
    art = np.where(art > MOST * .6, MOST * .6 + (MOST * .4) * (1 - np.exp(-(art - MOST * .6) / (MOST * .4))), art)
    return Image.fromarray((np.clip(art, 0, 1) * 255).astype(np.uint8)).resize(SIZE, Image.LANCZOS)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Paints images/mats")
    parser.add_argument("names", nargs="*", help="only these")
    parser.add_argument("--sheet", help="also one picture with all of them")
    options = parser.parse_args()
    folder = os.path.join(p.WEB, "mats")
    os.makedirs(folder, exist_ok=True)
    for name in options.names or MATS:
        path = os.path.join(folder, name + ".webp")
        mat(name).save(path, quality=72, method=6)
        print(path.split("images/")[1], os.path.getsize(path) // 1024, "KB")
    if options.sheet:
        sheet = Image.new("RGB", (SIZE[0], (SIZE[1] + 10) * 3), (40, 52, 64))
        for i, name in enumerate(MATS):
            one = Image.open(os.path.join(folder, name + ".webp")).convert("RGB").resize((SIZE[0] // 2 - 5, SIZE[1] // 2), Image.LANCZOS)
            sheet.paste(one, (i % 2 * (SIZE[0] // 2 + 5), i // 2 * (SIZE[1] // 2 + 10)))
        sheet.crop((0, 0, SIZE[0], (SIZE[1] // 2 + 10) * 3)).save(options.sheet)
