#!/usr/bin/env python3
"""Shows crowded tables, with pictures of them. Needs Python Playwright; no server.

    CARD_PICTURES=https://host tools/table-crowd-check.py out-folder [game.xml.gz ...] [--only name,...]

Checks on a made-up crowded board (CROWD below) that both tables show it: every card once, the counts the server sent,
names that can be read, stacks that open, nothing that scrolls sideways. Then draws that board and the fullest moments of
recorded games in both tables, at the sizes of SIZES, and saves a picture of each. CARD_PICTURES is a site that has /cards;
without it the cards are blue.
"""
# run-checks: arguments {pictures} {games}/tables/ffa3-wc96-1-p1.xml.gz
import hashlib, importlib.util, json, os, re, sys, urllib.parse, urllib.request
from check_browser import ENGINE, failed, sync_playwright

spec = importlib.util.spec_from_file_location("checks", os.path.join(os.path.dirname(os.path.abspath(__file__)), "table-browser-check.py"))
checks = importlib.util.module_from_spec(spec)
spec.loader.exec_module(checks)
SIZES = {"1280": (1280, 720), "1024": (1024, 768), "390": (390, 844)}
KEEP = "/tmp/cardpics"
HOST = os.environ.get("CARD_PICTURES")


def fetch(address):
    """Once from the site, then from the disk."""
    name = os.path.join(KEEP, hashlib.sha1(address.encode()).hexdigest())
    if not os.path.exists(name):
        os.makedirs(KEEP, exist_ok=True)
        try:
            data = urllib.request.urlopen(urllib.request.Request(address, headers={"User-Agent": "Mozilla/5.0"}), timeout=20).read()
        except Exception:
            data = b""
        open(name, "wb").write(data)
    return open(name, "rb").read()


def crowd():
    """12 cards a side at one site, a starship with 3 pilots and 2 weapons, a captive, stacked cards, a blown-away site."""
    out, last = ['<ge type="P" allParticipantIds="you,me" participantId="me"/>', '<ge type="TC" participantId="me"/>', '<ge type="GPC" phase="Deploy (turn #9)"/>'], [0]

    def put(blueprint, owner, zone, location=0, on=None, flat=False, system="", more=""):
        last[0] += 1
        out.append('<ge type="PCIP%s" blueprintId="%s" cardId="%d" participantId="%s" zoneOwnerId="%s" zone="%s" locationIndex="%d" horizontal="%s"%s%s phase="Deploy"%s/>' % (
            "AR" if on else "", blueprint, last[0], owner, owner, zone, location, "true" if flat else "false", ' targetCardId="%d"' % on if on else "", ' systemName="%s"' % system if system else "", more))
        return last[0]

    put("1_127", "me", "LOCATIONS", 0, system="Tatooine")          # Tatooine
    put("1_128", "me", "LOCATIONS", 1, flat=True, system="Tatooine")   # Cantina
    put("1_291", "you", "LOCATIONS", 2, flat=True, system="Tatooine")
    collapsed = put("3_57", "me", "LOCATIONS", 3, flat=True, system="Hoth", more=' collapsed="true"')
    put("1_133", "me", "LOCATIONS", 4, flat=True, system="Yavin 4")
    put("-1_2", "you", "LOCATIONS", 5)          # blown away: turned over, and then nobody is told what it was
    mine = [put(b, "me", "AT_LOCATION", 1) for b in ("1_19", "1_11", "1_17", "1_21", "1_4", "1_5", "1_27", "1_28", "1_31", "1_3", "1_12", "1_14")]
    yours = [put(b, "you", "AT_LOCATION", 1) for b in ("1_168", "1_171", "1_179", "1_194", "1_194", "1_173", "1_180", "1_164", "1_167", "1_170", "1_175", "1_178")]
    put("1_155", "me", "ATTACHED", 1, on=mine[0]), put("1_157", "me", "ATTACHED", 1, on=mine[3])
    saber = put("1_324", "you", "ATTACHED", 1, on=yours[0])
    captive = put("1_10", "me", "ATTACHED", 1, on=yours[1])          # a captive with its captor
    ship = put("1_143", "me", "AT_LOCATION", 0)
    [put(b, "me", "ATTACHED", 0, on=ship) for b in ("1_13", "2_1", "1_30", "1_154", "1_161")]
    enemy = put("1_301", "you", "AT_LOCATION", 0)
    [put(b, "you", "ATTACHED", 0, on=enemy) for b in ("1_166", "1_313")]
    effect = put("7_300", "you", "SIDE_OF_TABLE")
    [put("-1_1" if i % 2 else "1_2%02d" % (10 + i), "you", "STACKED_FACE_DOWN" if i % 2 else "STACKED", 0, on=effect) for i in range(7)]
    [put(b, "you", "SIDE_OF_TABLE") for b in ("1_214", "1_216", "1_221", "1_225")]
    mineffect = put("1_55", "me", "SIDE_OF_TABLE")
    [put("1_%d" % (70 + i), "me", "STACKED", 0, on=mineffect) for i in range(4)]
    [put(b, "me", "SIDE_OF_TABLE") for b in ("1_41", "1_46", "1_51")]
    [put("1_%d" % (80 + i), "me", "HAND") for i in range(9)]
    for owner, back in (("me", "-1_1"), ("you", "-1_2")):
        for zone in ("RESERVE_DECK", "FORCE_PILE", "USED_PILE", "LOST_PILE"):
            put("1_90" if zone == "LOST_PILE" else back, owner, "TOP_OF_" + zone)
    zones = "".join('<playerZones name="%s" HAND="%d" RESERVE_DECK="%d" FORCE_PILE="7" USED_PILE="3" LOST_PILE="11" OUT_OF_PLAY="2" SABACC_HAND="0" forceGeneration="9" raceTotal="-1" politicsTotal="-1"/>' % z for z in (("me", 9, 14), ("you", 6, 17)))
    out.append('<ge type="GS" cardStates="%d:Captive %d:Hit %d:Collapsed">%s<darkPowerAtLocations locationIndex0="9" locationIndex1="41"/><lightPowerAtLocations locationIndex0="11" locationIndex1="38"/></ge>' % (captive, yours[3], collapsed, zones))
    return out


CROWD = crowd()


def fullest(events):
    """How many events in is the table fullest: the most cards at one location, and the most cards on one other."""
    cards, best = {}, {"cards": (0, 0), "stack": (0, 0)}
    for i, e in enumerate(events):
        kind = re.search(r'type="(\w+)"', e)[1]
        got = lambda name: (re.search(r'\b%s="([^"]*)"' % name, e) or [None, None])[1]
        if kind == "P":
            cards = {}
        elif kind in ("PCIP", "PCIPAR", "MCIP", "RCIP"):
            cards[got("cardId")] = (got("zone"), got("locationIndex"), got("targetCardId"))
        elif kind == "RCFP":
            for gone in got("otherCardIds").split(","):
                cards.pop(gone, None)
        elif kind == "GS":
            count = lambda values: max([values.count(v) for v in set(values)] or [0])
            for name, many in (("cards", count([c[1] for c in cards.values() if c[0] == "AT_LOCATION"])), ("stack", count([c[2] for c in cards.values() if c[2]]))):
                if many > best[name][0]:
                    best[name] = (many, i + 1)
    return best


def show(p, events, view, size, path):
    with checks.Page(p, "", size, view, server=lambda what, parameters: '<gameState cn="1">' + "".join(events) + "</gameState>" if what == "/start" else "{}" if what == "/passing" else '<update cn="1"/>', touch=size[0] < 700) as t:
        page = t.page
        page.wait_for_timeout(2500)
        page.wait_for_function("[...document.images].every((i) => i.complete || i.getBoundingClientRect().width === 0 || i.loading === 'lazy' && i.getBoundingClientRect().top > innerHeight)", timeout=20000)
        page.wait_for_timeout(700)
        page.screenshot(path=path)
        return page.evaluate("""() => { const v = window.gameViews && gameViews.current === 'new' ? gameViews.view : null, t = document.querySelector('.nt-table'), s = document.scrollingElement;
          return [v ? Math.round(v.width) : null, t ? [t.scrollWidth - t.clientWidth, t.scrollHeight - t.clientHeight] : null, [s.scrollWidth - innerWidth, s.scrollHeight - innerHeight]]; }"""), t.errors


FACTS = """() => { const f = gameViews.view.facts.facts; $('.card').each(function () { const c = $(this).data('card'), id = c && c.bareBlueprint;
  if (id && !/^-/.test(id)) f[id] = {title: 'Title of card ' + id, category: c.zone === 'ATTACHED' ? 'WEAPON' : c.zone === 'LOCATIONS' ? 'LOCATION' : 'CHARACTER', darkIcons: 1, lightIcons: 2}; }); gameViews.view.draw(TableModel.read(ui)); }"""
SEEN = """() => { const all = [...document.querySelectorAll('#newTable [data-card]')].map((e) => e.dataset.card), words = (s) => [...document.querySelectorAll('#newTable ' + s)].map((e) => e.textContent.trim());
  const wanted = $('.card').get().map((c) => $(c).data('card')).filter((c) => c && !TableModel.isHidden(c)).map((c) => String(c.cardId)), table = document.querySelector('.nt-table'), box = (e) => e.getBoundingClientRect();
  return {missing: wanted.filter((id) => all.indexOf(id) < 0), twice: all.filter((id, i) => all.indexOf(id) !== i), stacks: words('.nt-stackline'), counts: words('.nt-count'), notes: words('.nt-top .nt-note'), piles: words('.nt-pile > b'),
    low: [...document.querySelectorAll('.nt-topname')].filter((e) => e.offsetParent && (box(e).height < 13 || parseFloat(getComputedStyle(e).fontSize) < 11)).length, names: [...document.querySelectorAll('.nt-topname')].filter((e) => e.offsetParent).length,
    covered: [...document.querySelectorAll('.nt-named > .nt-note')].filter((e) => e.offsetParent && box(e).top < box(e.parentNode.querySelector('.nt-topname')).bottom - 1).length,
    card: Math.min(...[...document.querySelectorAll('.nt-group .nt-card')].map((e) => box(e).width)), sideways: [table.scrollWidth - table.clientWidth, document.scrollingElement.scrollWidth - innerWidth]}; }"""


def check(p):
    wrong = []

    def report(what, good, more=""):
        print(("ok    " if good else "WRONG ") + what + ("" if good else "   " + str(more)[:500]), flush=True)
        if not good:
            wrong.append(what)
            failed(what)

    serve = lambda what, parameters: '<gameState cn="1">' + "".join(CROWD) + "</gameState>" if what == "/start" else "{}" if what == "/passing" else '<update cn="1"/>'
    for size, box in SIZES.items():
        with checks.Page(p, "", box, "new", server=serve, touch=box[0] < 700) as t:
            page = t.page
            page.wait_for_timeout(1500)
            page.evaluate(FACTS)
            page.wait_for_timeout(600)
            seen = page.evaluate(SEEN)
            report(f"{size}: every card is drawn once", not seen["missing"] and not seen["twice"], seen)
            report(f"{size}: stacks and the ship say how many cards", sorted(seen["stacks"]) == ["4 cards", "7 cards"] and seen["counts"] == ["5"], seen)
            report(f"{size}: names can be read, the captive is one", seen["names"] >= 9 and not seen["low"] and not seen["covered"] and seen["notes"] == ["Captive"], seen)
            report(f"{size}: the piles are the server's", seen["piles"] == ["6", "17", "7", "3", "11", "9", "14", "7", "3", "11"], seen["piles"])
            report(f"{size}: nothing scrolls sideways, cards of a readable size", max(seen["sideways"]) <= 0 and seen["card"] >= 44, seen)
            page.locator(".nt-stackline").first.click()
            page.wait_for_timeout(300)
            open_ = page.evaluate("[document.querySelectorAll('.nt-stackview [data-card]').length, document.querySelector('.nt-stackview h2').textContent, (() => { const r = document.querySelector('.nt-stackview').getBoundingClientRect(); return r.left >= 0 && r.right <= innerWidth && r.top >= 0 && r.bottom <= innerHeight; })()]")
            again = page.evaluate(SEEN)
            report(f"{size}: a stack opens, its cards side by side", open_[0] == 7 and open_[1].startswith("7 cards stacked on") and open_[2] and not again["missing"] and not again["twice"], [open_, again])
            page.screenshot(path=os.path.join(sys.argv[1], f"stack-open-{size}.png"))
            page.keyboard.press("Escape")
            page.wait_for_timeout(200)
            report(f"{size}: Escape closes it", page.locator(".nt-stackview").count() == 0 and not page.evaluate(SEEN)["missing"])
            # One of them can be chosen: they stand in sight, each on its line
            page.evaluate("() => { $('.card').filter(function () { return $(this).data('card').zone === 'STACKED'; }).first().addClass('selectableCard'); gameViews.view.draw(TableModel.read(ui)); }")
            page.wait_for_timeout(300)
            report(f"{size}: a stacked card that can be chosen is in sight", page.locator(".nt-top.nt-can:visible").count() == 1 and page.locator(".nt-stackline").count() == 1)
            report(f"{size}: no script error", not t.errors, t.errors)
    with checks.Page(p, "", SIZES["1280"], "original", server=serve) as t:
        t.page.wait_for_timeout(1500)
        wide = t.page.evaluate("[ui.locationDivs.map((d) => d.width()), ui.locationDivs.reduce((sum, d) => Math.max(sum, d.position().left + d.width()), 0), Math.min(...ui.playerSideOfLocationGroups[1].getCardElems().map((e) => e.width()))]")
        report("classic: the crowded location is the widest, all fit, its cards are larger than the 37 pixels they had", max(wide[0]) == wide[0][1] and min(wide[0]) >= 90 and wide[1] <= 1280 and wide[2] >= 40 and not t.errors, [wide, t.errors])
    return wrong


def main():
    out, rest = sys.argv[1], sys.argv[2:]
    only = rest[rest.index("--only") + 1].split(",") if "--only" in rest else None
    games = [a for a in rest if a.endswith(".gz")]
    os.makedirs(out, exist_ok=True)
    boards = {"crowd": CROWD}
    for game in games:
        events = [e for e in re.findall(r"<ge\b[^>]*?/>|<ge\b[^>]*?>.*?</ge>", checks.read(game), re.S) if 'type="CI"' not in e and 'type="D"' not in e]
        for name, (many, count) in fullest(events).items():
            boards[os.path.basename(game).split(".")[0] + "-" + name + str(many)] = events[:count]
    if HOST:
        original = checks.Page.__init__

        def init(self, playwright, *a, **k):
            launch = getattr(playwright, ENGINE).launch

            class Browser:
                """The page with real cards: their pictures and facts come from the site."""
                def __init__(self): self.b = launch(args=["--font-render-hinting=none"] if ENGINE == "chromium" else [])
                def close(self): self.b.close()
                def new_page(self, **more):
                    page = self.b.new_page(**more)
                    route = page.route

                    def routed(pattern, answer):
                        def first(r):
                            u = urllib.parse.urlparse(r.request.url)
                            if re.match(r"/(cards|gemp)/", u.path):
                                data = fetch(HOST + urllib.parse.quote(urllib.parse.unquote(u.path)))
                                return r.fulfill(body=data) if data else r.fulfill(status=404, body="")
                            if u.path.endswith("/cardFacts"):
                                return r.fulfill(body=fetch(HOST + "/gemp-swccg-server/cardFacts?" + u.query) or b"{}", content_type="application/json")
                            return answer(r)
                        route(pattern, first)
                    page.route = routed
                    return page

            original(self, type("P", (), {ENGINE: type("C", (), {"launch": staticmethod(lambda **_: Browser())})})(), *a, **k)
        checks.Page.__init__ = init
    with sync_playwright() as p:
        wrong = [] if only else check(p)
        for name, events in boards.items():
            for view in ("original", "new"):
                for size, box in SIZES.items():
                    label = f"{name}-{view}-{size}"
                    if only and not any(o in label for o in only):
                        continue
                    print(label, *show(p, events, view, box, os.path.join(out, label + ".png")), flush=True)
    print("all right" if not wrong else f"{len(wrong)} wrong")
    sys.exit(1 if wrong else 0)


if __name__ == "__main__":
    main()
