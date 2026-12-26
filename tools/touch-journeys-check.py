#!/usr/bin/env python3
"""Whole journeys of a player who has only fingers: on phones, the folding phone and a tablet, upright and sideways, each in
its own engine (iPhone and iPad: WebKit, Android: Chromium). Needs Python Playwright with both; no server.

    python3 tools/touch-journeys-check.py [--out folder for pictures] [--devices id,id] [--parts name,name] [--upright | --sideways]

The devices are those of tools/devices.json. The stand-in server is the one of the hall and deck checks, with a game that
answers as the real one does: what happened is told once, a page that is loaded again gets the whole table and the open
question, and a second answer to the same question is noted. Parts:
  guest     first visit, guest page, a game of a few turns, game over, play again and create an account
  hall      make a table with a format and a deck, join one, leave the form again
  builder   search, filter, add, take out, undo, save, open, import, validate, in the three layouts
  deckfinder  find a historic deck, its shields of the day, open it, play it
  newtable, classic   a full table: read any card, choose from 40, an amount, a battle, a long log, concede
  breaks    the device is turned, the keyboard opens, a minute in the background, 20 seconds without a connection, a reload
  replay    watch a replay

Rules: tap, hold, swipe and pinch only, never a mouse. A finger presses only what it can see: before each touch the target
has to be on the screen (or come there by scrolling with a finger), with nothing on it, and large enough. Every fault is one
sentence that says what a player could not do. The views on the way are looked at with the shared rules (docs/devices.md), and
the faults of tools/device-known.json are left out; one of a journey itself has the rule "journey" and its sentence as element.
"""
import argparse, json, os, re, sys, urllib.parse
from playwright.sync_api import sync_playwright

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import device_pages
from device_rules import DEVICES, RULES


shields, crowd = device_pages.tool("deck-shields-check"), device_pages.tool("table-crowd-check")
finder, h = shields.finder, shields.hall
ME, BOT = "Light Side", "~OzzelBot"
FINGER = 28     # what is smaller cannot be hit without aiming; the shared rules (docs/devices.md) ask for 40 where things stand close
CARD = 24       # of a card between others, and of what stands on the table: more would leave no room for the game (WCAG 2.2 asks for 24)


# ---------------------------------------------------------------------------------------------------------------- a game

def values(name, of):
    return "".join('<parameter name="%s" value=%s/>' % (name, h.quoteattr(str(v))) for v in of)


class Game:
    """A game on the stand-in server. play is a generator: it gives (events, question) and gets the answer."""

    def __init__(self, me, others, play, start=()):
        self.me, self.answers, self.twice, self.conceded, self.reloads = me, [], [], False, 0
        self.events = ['<ge type="P" allParticipantIds="%s" participantId="%s"/>' % (",".join([others, me]), me), *start]
        self.told, self.question, self.number, self.said = 0, None, 0, []
        self.play = play(self)
        self.go(None)

    def go(self, answer):
        try:
            events, question = self.play.send(answer)
        except StopIteration:
            events, question = [], None
        self.events += events
        if question:
            self.number += 1
            self.question = (str(self.number), question % self.number)
        else:
            self.question = None

    def update(self, tag, events):
        asked = self.question[1] if self.question else ""
        return '<%s cn="1">%s%s</%s>' % (tag, "".join(events), asked, tag)

    def answer(self, method, what, form):
        if what == "/concede":
            self.conceded = True
            self.question = None
            self.events += over(self.me + " lost due to: Conceded", "~OzzelBot is the winner due to: " + self.me + " conceded")
            return "text/xml", ""
        if what == "/question":
            return "text/xml", '<status question="%s" in="true" again="true"/>' % (self.question[0] if self.question else "")
        if what == "/cardInfo":
            return "text/html", "Power 4, ability 3."
        if what == "/passing":
            return "application/json", "{}"
        if method == "GET":
            self.told = len(self.events)
            self.reloads += 1
            return "text/xml", self.update("gameState", self.events)
        if "decisionId" in form:
            if self.question and form["decisionId"] == self.question[0]:
                self.answers.append(form["decisionValue"])
                self.go(form["decisionValue"])
            else:
                self.twice.append((form["decisionId"], form["decisionValue"]))
        fresh, self.told = self.events[self.told:], len(self.events)
        return "text/xml", self.update("update", fresh)

    # The questions, as the server writes them
    def ask(self, kind, text, **parameters):
        return '<ge type="D" id="%%d" participantId="%s" decisionType="%s" text=%s>' % (self.me, kind, h.quoteattr(text)) \
            + "".join(values(k, v if isinstance(v, (list, range, tuple)) else [v]) for k, v in parameters.items()).replace("%", "%%") + "</ge>"

    def cards(self, text, ids, least=1, most=1):
        return self.ask("CARD_SELECTION", text, min=least, max=most, cardId=ids)

    def window(self, text, blueprints, least=1, most=1):
        n = len(blueprints)
        return self.ask("ARBITRARY_CARDS", text, min=least, max=most, cardId=["temp%d" % i for i in range(n)], blueprintId=blueprints, horizontal=["false"] * n,
                        selectable=["true" if most else "false"] * n, testingText=["null"] * n, backSideTestingText=["null"] * n)

    def actions(self, text, on, kind="CARD_ACTION_CHOICE"):
        n = len(on)
        return self.ask(kind, text, cardId=[a[0] for a in on], actionId=range(n), actionText=[a[1] for a in on], blueprintId=["inPlay"] * n, testingText=["null"] * n,
                        backSideTestingText=["null"] * n, horizontal=["false"] * n, noPass="false")

    def choice(self, text, results, **more):
        return self.ask("MULTIPLE_CHOICE", text, results=results, defaultIndex=-1, **more)

    def amount(self, text, least, most, usual):
        return self.ask("INTEGER", text, min=least, max=most, defaultValue=usual)


def put(blueprint, number, owner, zone, location=0, **more):
    return '<ge type="PCIP" blueprintId="%s" cardId="%s" participantId="%s" zoneOwnerId="%s" zone="%s" locationIndex="%d" horizontal="%s" phase="Deploy"%s/>' % (
        blueprint, number, owner, owner, zone, location, "true" if zone == "LOCATIONS" and more.get("systemName") else "false", "".join(' %s="%s"' % a for a in more.items()))


def move(blueprint, number, owner, zone, location=0):
    return '<ge type="MCIP" blueprintId="%s" cardId="%s" participantId="%s" zoneOwnerId="%s" zone="%s" locationIndex="%d" horizontal="false" phase="Deploy"/>' % (blueprint, number, owner, owner, zone, location)


def said(text):
    return '<ge type="M" message=%s/>' % h.quoteattr(text)


def phase(name, turn, whose):
    return '<ge type="TC" participantId="%s"/><ge type="GPC" phase="%s (turn #%d)"/>' % (whose, name, turn)


def stats(me, other, hand=8, force=5, more=""):
    zones = "".join('<playerZones name="%s" HAND="%d" RESERVE_DECK="30" FORCE_PILE="%d" USED_PILE="2" LOST_PILE="4" OUT_OF_PLAY="0" SABACC_HAND="0" forceGeneration="5" raceTotal="-1" politicsTotal="-1"%s/>' % (n, c, f, more) for n, c, f in ((me, hand, force), (other, 6, 4)))
    return '<ge type="GS" cardStates="">%s<darkPowerAtLocations locationIndex0="3"/><lightPowerAtLocations locationIndex0="4"/></ge>' % zones


def over(lost, won):
    return [said(won), '<ge type="EG"/>']


def first_game(game):
    """What a guest gets: the starting location, the Force, a deploy, a battle, the bot's turn, the end."""
    me, bot = game.me, "~OzzelBot"
    a = yield [said("The game begins")], game.window("Choose starting location", ["1_127", "1_133", "1_139"])
    place = ["1_127", "1_133", "1_139"][int(a.replace("temp", ""))]
    hand = ["1_19", "1_11", "1_17", "1_21", "1_4", "1_5", "1_27", "1_28"]
    a = yield [said("Start of %s's turn #1" % me), phase("Activate", 1, me), put(place, 1, me, "LOCATIONS", systemName="Tatooine"), *[put(b, 20 + i, me, "HAND") for i, b in enumerate(hand)],
               *[put("-1_1", 40 + i, me, "TOP_OF_" + z) for i, z in enumerate(("RESERVE_DECK", "FORCE_PILE"))], put("-1_2", 45, bot, "TOP_OF_RESERVE_DECK"), put("1_168", 60, bot, "AT_LOCATION"), stats(me, bot)], \
        game.amount("How much Force do you want to activate?", 0, 5, 5)
    a = yield [said(me + " activates %s Force" % a), phase("Deploy", 1, me), stats(me, bot, 8, 5)], game.actions("Choose Deploy action or Pass", [(20 + i, "Deploy") for i in range(4)])
    a = yield [], game.cards("Choose where to deploy", [1])
    a = yield [move("1_19", 20, me, "AT_LOCATION"), said(me + " deploys Luke Skywalker"), phase("Battle", 1, me), stats(me, bot, 7, 2)], game.actions("Choose Battle action or Pass", [(1, "Initiate battle")])
    a = yield [said(me + " initiates battle"), '<ge type="SB" participantId="%s" locationIndex="0" otherCardIds="20,60"/>' % me], game.actions("Choose Battle action or Pass", [(20, "Swing lightsaber"), (20, "Cancel destiny")])
    a = yield [said("Battle destiny: 4"), '<ge type="EB"/>', phase("Control", 1, bot), said("Start of ~OzzelBot's turn #1")], game.choice("Do you want to respond?", ["Yes", "No"])
    a = yield [said("Start of %s's turn #2" % me), phase("Deploy", 2, me)], game.actions("Choose Deploy action or Pass", [(21, "Deploy")])
    yield over("", me + " is the winner due to: ~OzzelBot has no more life force"), None


def full_table():
    """The crowded board of table-crowd-check with a hand of 15, eleven locations and a log of 120 lines; I am "me"."""
    more = [put("1_%d" % (90 + i), 300 + i, "me", "HAND") for i in range(6)]
    more += [put("1_%d" % (134 + i), 320 + i, "me" if i % 2 else "you", "LOCATIONS", 6 + i, systemName=("Hoth", "Endor", "Dagobah", "Bespin", "Kessel")[i]) for i in range(5)]
    more += [put("1_%d" % (6 + i), 340 + i, "me" if i % 2 else "you", "AT_LOCATION", 6 + i // 2) for i in range(10)]
    log = [said("Start of %s's turn #%d" % ("me" if t % 2 else "you", t // 2 + 1)) if n == 0 else said("%s line %d of turn %d: <div class='cardHint' value='1_19'>Luke Skywalker</div> moves" % ("me" if t % 2 else "you", n, t)) for t in range(12) for n in range(10)]
    return [e for e in crowd.CROWD if 'type="P"' not in e] + more + log


FORTY = ["1_%d" % (20 + i) for i in range(40)]


def full_turn(game):
    """A turn of the full table with each kind of question."""
    hand = [m for m in re.findall(r'cardId="(\d+)" participantId="me" zoneOwnerId="me" zone="HAND"', "".join(game.events))]
    game.hand = hand
    yield [], game.actions("Choose Deploy action or Pass", [(hand[0], "Deploy"), (hand[7], "Deploy"), (hand[14], "Deploy"), (hand[14], "Use the card's text")])
    yield [], game.cards("Choose where to deploy", [2, 5, 320, 324])
    yield [], game.window("Take a card from your Reserve Deck", FORTY)
    yield [], game.window("Choose up to 3 cards to lose", FORTY, 0, 3)
    yield [], game.amount("How much Force do you want to use?", 0, 12, 3)
    yield ['<ge type="SB" participantId="me" locationIndex="1" otherCardIds="%s"/>' % ",".join(crowd_at(1))], \
        game.actions("Choose Battle action or Pass", [(crowd_at(1)[0], "Fire blaster"), (crowd_at(1)[1], "Add one battle destiny"), (crowd_at(1)[2], "Cancel a destiny just drawn by the opponent, and look at the top card of any Reserve Deck")])
    yield [], game.choice("Which player draws first?", ["me", "you", "Nobody", "Both together"])
    yield ['<ge type="EB"/>'], game.actions("Choose Move action or Pass", [(2, "Move from here")])


def crowd_at(location):
    return [m for m in re.findall(r'cardId="(\d+)" participantId="\w+" zoneOwnerId="\w+" zone="AT_LOCATION" locationIndex="%d"' % location, "".join(crowd.CROWD))]


class Site(shields.Server):
    """Everything a journey needs: the hall and the decks of the other checks, guests, one game, replays."""

    def __init__(self):
        super().__init__()
        self.log = []   # every request once; the checks this one is made of keep lists of their own
        self.failing, self.game, self.next_game, self.replay = {}, None, None, None
        self.library = [h.xml("darkDeck", {}, "Precon Dark Intro"), h.xml("lightDeck", {}, "Precon Light Intro")]
        self.mine.append({"name": "Racing", "side": "light"})
        self.kept["Racing"] = (["1_3", "1_4"], [])
        self.tables = [h.table("t1", "WAITING", "open", ["A_rather_long_player_name (DARK)"], 5, options="Deck: 80 cards"), h.table("t3", "PLAYING", "jawa", ["Luke", "Vader"], 30, watchable="true"),
                       *[h.table("p%d" % i, "PLAYING", "open", ["Player_%d" % i, "Other_%d" % i], 40 + i, watchable="true") for i in range(12)]]

    def posted(self, path):
        return [f for m, p, q, f in self.log if m == "POST" and p == path]

    def answer(self, method, path, query, form):
        self.log.append((method, path, query, form))
        if path == "/guest/status":
            return "application/json", json.dumps({"enabled": True, "games": [], "loggedIn": False})
        if path == "/deck" and method == "GET" and query["deckName"] not in self.kept:
            return "text/xml", "<deck/>"
        if path == "/guest/start":
            self.game = Game(ME, BOT, first_game)
            return "application/json", json.dumps({"gameId": "g1", "participantId": ME, "guest": True})
        if path.startswith("/game/"):
            what = path[6:].partition("/")
            if what[2] == "cardDetails":
                return super().answer(method, "/deck/cardDetails", query, form)
            return self.game.answer(method, "/" + what[2] if what[2] else "", form)
        if path.startswith("/replay/") and not path.endswith("/cardDetails"):
            return "text/xml", self.replay or "<gameReplay/>"
        if path == "/replay/cardDetails":
            return super().answer(method, "/deck/cardDetails", query, form)
        if path.startswith("/chat"):
            return "text/xml", '<chat roomName="Game1"/>'
        if path == "/notices/after":
            return "application/json", '{"replay":"12$mine"}'
        if path.startswith("/bugReports") or path.startswith("/notices") or path.startswith("/metrics"):
            return "application/json", '{"saved":true}'
        return super().answer(method, path, query, form)


# ------------------------------------------------------------------------------------------------------------ the finger

# Is it there for a finger? Scrolls to it as a finger can (never what cannot be scrolled), and says where to press, or why not.
REACH = """(e) => {
  const scale = deviceWide() / innerWidth, v = visualViewport, name = (x) => x ? (x.id ? '#' + x.id : x.nodeName.toLowerCase() + '.' + String(x.className && x.className.baseVal === undefined ? x.className : '').trim().split(/\\s+/).slice(0, 2).join('.')) : 'nothing';
  const box = () => e.getBoundingClientRect();
  if (!e.isConnected || !box().width || getComputedStyle(e).visibility === 'hidden') return {why: 'it is not shown'};
  if (e.disabled) return {why: 'it cannot be used now'};
  for (let p = e.parentElement; p; p = p.parentElement) {
    const root = p === document.scrollingElement, c = getComputedStyle(p), r = root ? {left: 0, top: 0, right: innerWidth, bottom: innerHeight, width: innerWidth, height: innerHeight} : p.getBoundingClientRect(), b = box();
    const up = root ? c.overflowY !== 'hidden' : /auto|scroll/.test(c.overflowY), side = root ? c.overflowX !== 'hidden' : /auto|scroll/.test(c.overflowX);
    if (b.height <= r.height ? b.top < r.top || b.bottom > r.bottom : b.bottom < r.top + 40 || b.top > r.bottom - 40) { if (up) p.scrollTop += b.top - r.top - Math.max(0, r.height - b.height) / 2; }
    if (b.width <= r.width && (b.left < r.left - 1 || b.right > r.right + 1) && side) p.scrollLeft += b.left - r.left - (r.width - b.width) / 2;
  }
  const b = box();
  if (b.bottom < 2 || b.right < 2 || b.top > innerHeight - 2 || b.left > innerWidth - 2) return {why: 'it is off the screen, and scrolling does not bring it'};
  const mine = (x, y) => { const hit = document.elementFromPoint(x, y); return hit && (hit === e || e.contains(hit) || (hit.nodeName === 'LABEL' && hit.control === e)) ? true : hit; };
  let free = [], on = null; const steps = 9;
  for (let i = 0; i < steps; i++) for (let j = 0; j < steps; j++) {
    const x = b.left + b.width * (i + .5) / steps, y = b.top + b.height * (j + .5) / steps, hit = x > 0 && y > 0 && x < innerWidth && y < innerHeight ? mine(x, y) : null;
    if (hit === true) free.push([x, y, i, j]); else if (hit) on = on || hit;
  }
  if (!free.length) return {why: 'it lies under ' + name(on)};
  const far = (p) => Math.hypot(p[2] - (steps - 1) / 2, p[3] - (steps - 1) / 2);
  free.sort((p, q) => far(p) - far(q));
  // The free part around the point that is pressed: how large is it for a finger?
  const at = free[0], along = (dx, dy) => { let n = 0; while (n < 60 && mine(at[0] + dx * (n + 1), at[1] + dy * (n + 1)) === true) n++; return n; };
  const label = e.closest('label') || e.id && document.querySelector('label[for="' + CSS.escape(e.id) + '"]'), l = label && label.getBoundingClientRect();
  let w = along(-1, 0) + along(1, 0) + 1, t = along(0, -1) + along(0, 1) + 1;
  if (l && /checkbox|radio/.test(e.type)) { w = Math.max(w, l.width); t = Math.max(t, l.height); }
  return {x: at[0], y: at[1], w: Math.round(w * scale), h: Math.round(t * scale), card: !!e.closest('.card, [data-card], .cardInDeck, .nt-table, .nt-seat, .nt-fight-panel'), font: parseFloat(getComputedStyle(e).fontSize) * scale, shrunk: scale < .6 ? Math.round(scale * 100) : 0};
}"""

# WebKit has no way in for a finger that moves: the page gets the same events, and what it leaves alone scrolls
TOUCH = """([kind, x, y]) => {
  const F = window.FINGER = window.FINGER || {};
  if (kind === 'touchstart') F.on = document.elementFromPoint(x, y);
  if (!F.on) return false;
  const one = {identifier: 1, target: F.on, clientX: x, clientY: y, pageX: x + scrollX, pageY: y + scrollY, screenX: x, screenY: y}, now = /start|move/.test(kind) ? [one] : [];
  const e = new Event(kind, {bubbles: true, cancelable: true});
  Object.defineProperties(e, {touches: {value: now}, targetTouches: {value: now}, changedTouches: {value: [one]}});
  F.on.dispatchEvent(e);
  if (kind === 'touchmove' && !e.defaultPrevented) for (let p = F.on; p; p = p.parentElement) {
    const c = getComputedStyle(p), root = p === document.scrollingElement;
    if (/none/.test(c.touchAction)) break;
    const before = p.scrollTop + p.scrollLeft;
    if (root ? c.overflowY !== 'hidden' : /auto|scroll/.test(c.overflowY)) p.scrollTop -= y - F.y;
    if (root ? c.overflowX !== 'hidden' : /auto|scroll/.test(c.overflowX)) p.scrollLeft -= x - F.x;
    if (p.scrollTop + p.scrollLeft !== before) break;
  }
  F.x = x; F.y = y;
  return e.defaultPrevented;
}"""


class Trouble(Exception):
    """The journey cannot go on."""


class Player:
    """One device in a player's hands."""

    def __init__(self, browser, playwright, device, sideways, part, report):
        self.device, self.report, self.sideways, self.part = device, report, sideways, part
        self.name = device["id"] + ("-sideways" if sideways else "")
        self.sizes, self.phone, self.webkit = [device_pages.shape(device, way, False)[:2] for way in (False, True)], min(device["screen"]) < 600, device["engine"] == "webkit"
        size, more = self.sizes[sideways], playwright.devices.get(device.get("playwright", ""), {})
        # An iPhone says the same screen however it is held
        screen = sorted(device["screen"], reverse=sideways and not self.webkit)
        self.context = browser.new_context(viewport={"width": size[0], "height": size[1]}, screen={"width": screen[0], "height": screen[1]}, device_scale_factor=device["scale"],
                                           is_mobile=device["mobile"], has_touch=True, **({"user_agent": more["user_agent"]} if "user_agent" in more else {}))
        # How wide the device is, whatever width the page asks for
        self.context.add_init_script("window.deviceWide = () => %s;" % ("%d" % size[0] if size[0] == size[1] else "innerWidth > innerHeight ? %d : %d" % (max(self.sizes[1]), min(self.sizes[0]))))
        if self.webkit:     # Playwright cannot answer a request here that the page stands still for
            self.context.add_init_script("{ const open = XMLHttpRequest.prototype.open; XMLHttpRequest.prototype.open = function (method, url) { return open.call(this, method, url, true); }; }")
        self.site, self.page, self.away, self.shots = Site(), None, False, 0
        self.answers = []

    def new_page(self, **ignored):
        """For open_page of the hall check: its page and its stand-in server, on this device."""
        page = self.page = self.context.new_page()
        page.clock.install()
        route = page.route

        def both(pattern, handler):
            route(pattern, handler)
            route(re.compile(r"\.(html|css)(\?|$)"), self.dressed)
            route(re.compile(r"\.(gif|jpe?g|png|webp)(\?|$)", re.I), self.card_picture)
            route("**/gemp-swccg-server/**", lambda r: r.abort() if self.away else r.fallback())
        page.route = both
        page.on("dialog", lambda d: (self.answers.append(d.message), d.accept("My copy") if d.type == "prompt" else d.accept()))
        if not self.webkit:
            self.pointer = self.context.new_cdp_session(page)
        return page

    def dressed(self, route):
        """100vh is higher than what is seen, as with a real phone's browser."""
        path = os.path.join(h.WEB, urllib.parse.unquote(urllib.parse.urlparse(route.request.url).path)[len("/gemp-swccg/"):])
        if not os.path.isfile(path):
            return route.fallback()
        html = path.endswith("html")
        route.fulfill(body=device_pages.dress(open(path, encoding="utf-8").read(), {}, 0 if self.sideways else self.device.get("tall", 0), html), content_type="text/%s; charset=utf-8" % ("html" if html else "css"))

    @staticmethod
    def card_picture(route):
        name = os.path.splitext(os.path.basename(urllib.parse.urlparse(route.request.url).path))[0]
        if name != "pixel" and os.path.isfile(os.path.join(h.WEB, urllib.parse.unquote(urllib.parse.urlparse(route.request.url).path)[len("/gemp-swccg/"):])):
            return route.fallback()
        if name == "pixel":
            return route.fulfill(content_type="image/svg+xml", body="<svg xmlns='http://www.w3.org/2000/svg' width='1' height='1'/>")
        color = "#%02x%02x%02x" % tuple(40 + (hash_of(name) >> s) % 90 for s in (0, 7, 14))
        route.fulfill(content_type="image/svg+xml", body="<svg xmlns='http://www.w3.org/2000/svg' width='350' height='490'><rect width='350' height='490' rx='16' fill='%s'/><rect x='25' y='70' width='300' height='190' fill='#0006'/>"
                      "<text x='25' y='50' font-size='34' font-family='Arial' fill='#fff'>%s</text><text x='25' y='320' font-size='22' font-family='Arial' fill='#fff'>Power 4  Ability 3</text></svg>" % (color, name[:18]))

    def open(self, url):
        if self.page:
            self.page.close()
        self.page = h.open_page(self, self.site, "guest.html" if url.startswith("decks.html") else url)
        if url.startswith("decks.html"):    # open_page does not know when this one is ready
            self.page.goto("http://page.test/gemp-swccg/" + url)
        return self.page

    def close(self):
        self.context.close()

    # ---- what a finger does

    def fault(self, sentence, seen="", stop=False):
        self.report(self, sentence, seen)
        self.look("fault")
        if stop:
            raise Trouble(sentence)

    def ok(self, sentence, good, seen=""):
        """sentence: what a player could not do, when it is wrong."""
        if not good:
            self.fault(sentence, seen)
        return good

    def wait(self, ms=300):
        self.page.wait_for_timeout(ms)

    def find(self, what):
        """The first that is shown of a selector, or a locator."""
        found = self.page.locator(what) if isinstance(what, str) else what
        shown = found.locator("visible=true")
        return shown.first if shown.count() else None

    def reach(self, what, words, small=True):
        e = self.find(what)
        for _ in range(20):
            if e:
                break
            self.wait(100)
            e = self.find(what)
        if not e:
            self.fault("cannot %s: it is not on the screen" % words, str(what)[:120], stop=True)
        at = e.evaluate(REACH)
        if "why" in at:
            self.wait(500)  # something may just be moving away
            at = e.evaluate(REACH)
        if "why" in at:
            self.fault("cannot %s: %s" % (words, at["why"]), str(what)[:120], stop=True)
        least = CARD if at["card"] else FINGER - .5
        if at["shrunk"]:
            self.report(self, "gets a page made for a computer, drawn at %d%%: nothing can be read or hit without zooming" % at["shrunk"], "", "not-fitted", "")
        elif small and (at["w"] < least or at["h"] < least):
            self.report(self, "has to aim to %s: %d x %d for a finger" % (words, at["w"], at["h"]), str(what)[:120])
        return e, at

    def tap(self, what, words, twice=False, small=True, wait=300):
        e, at = self.reach(what, words, small)
        for _ in range(2 if twice else 1):
            self.press(at["x"], at["y"])
        self.wait(wait)
        if self.page.evaluate("visualViewport.scale > 1.02 * Math.min(1, deviceWide() / innerWidth)"):
            self.fault("the page is zoomed after a finger tried to " + words)
        return at

    def pick(self, what, value, words):
        """A list of the browser: the phone itself shows its choices."""
        e, at = self.reach(what, words)
        e.select_option(value)
        self.wait(200)

    def press(self, x, y):
        """Playwright's finger in WebKit counts in the screen's pixels, everything else in the page's."""
        zoom = self.page.evaluate("visualViewport.scale") if self.webkit else 1
        self.page.touchscreen.tap(x * zoom, y * zoom)

    def touch(self, kind, x=0, y=0):
        if self.webkit:
            return self.page.evaluate(TOUCH, [kind, x, y])
        kind = {"touchstart": "touchStart", "touchmove": "touchMove", "touchend": "touchEnd"}[kind]
        self.pointer.send("Input.dispatchTouchEvent", {"type": kind, "touchPoints": [] if kind == "touchEnd" else [{"x": x, "y": y}]})

    def hold(self, what, words, ms=700):
        e, at = self.reach(what, words, small=False)
        self.touch("touchstart", at["x"], at["y"])
        self.wait(ms)
        self.touch("touchend", at["x"], at["y"])
        self.wait(400)

    def swipe(self, x, y, dx, dy, steps=10):
        self.touch("touchstart", x, y)
        for i in range(1, steps + 1):
            self.touch("touchmove", x + dx * i / steps, y + dy * i / steps)
            self.wait(16)
        self.touch("touchend", x + dx, y + dy)
        self.wait(500)

    def type(self, what, text, words, results=None):
        """A field with the keyboard open: the text goes in, the field and what is looked for stay in sight above the keys."""
        e, at = self.reach(what, words)
        self.press(at["x"], at["y"])
        self.wait(200)
        if at["font"] < 15.9 and self.webkit and not at["shrunk"]:
            self.report(self, "the page jumps larger when a player wants to %s: the letters are %.0f px, an iPhone zooms in below 16" % (words, at["font"]), str(what)[:100])
        if not self.ok("cannot %s: the field does not take the keyboard" % words, e.evaluate("(e) => document.activeElement === e")):
            e.focus()
        e.fill("")
        e.press_sequentially(text)
        self.wait(500)
        keys = self.keyboard()
        room = self.page.evaluate("innerHeight") - keys
        box = e.bounding_box()
        if box and box["height"] > room:
            self.report(self, "cannot see what is typed to %s: the field is higher than the room above the keyboard" % words, [box, room])
        if results:
            r = self.find(results)
            rb = r and r.bounding_box()
            if rb and box and (rb["y"] + min(rb["height"], 40) - box["y"] > room):
                self.report(self, "cannot see the results while typing to %s: the keyboard covers them" % words, [box, rb, room])
        return e

    def keyboard(self):
        """How much of the page the on-screen keyboard covers, in the page's pixels: about 2/5 upright, 3/5 sideways."""
        return self.page.evaluate("innerHeight") * (.44 if self.page.evaluate("innerWidth < innerHeight") else .58)

    # ---- what happens to a device

    def turn(self):
        self.sideways = not self.sideways
        self.page.set_viewport_size(dict(zip(("width", "height"), self.sizes[self.sideways])))
        self.wait(700)

    def background(self, seconds=60):
        """Another app for a minute: the system lets go of the connections and stops the page's clocks."""
        self.page.evaluate("Object.defineProperty(document, 'hidden', {value: true, configurable: true}), Object.defineProperty(document, 'visibilityState', {value: 'hidden', configurable: true}), document.dispatchEvent(new Event('visibilitychange'))")
        self.away = True
        self.page.clock.fast_forward(1000 * seconds)
        self.wait(300)
        self.away = False
        self.page.evaluate("delete document.hidden, delete document.visibilityState, document.dispatchEvent(new Event('visibilitychange')), window.dispatchEvent(new Event('focus'))")
        self.after_break()

    def offline(self, seconds=20):
        self.away = True
        for _ in range(seconds // 5):
            self.page.clock.fast_forward(5000)
            self.wait(250)
        self.away = False
        self.after_break()

    def after_break(self):
        for _ in range(5):
            try:
                self.page.clock.fast_forward(5000)
                self.wait(500)
            except Exception:       # the page loads itself again
                self.page.wait_for_load_state()
        self.wait(800)

    # ---- looking

    def look(self, name):
        """A picture; and in every view: nothing to press is too small, sticks out or lies under something."""
        if OPTIONS.out:
            self.shots += 1
            os.makedirs(OPTIONS.out, exist_ok=True)
            self.page.screenshot(path=os.path.join(OPTIONS.out, "%s-%s-%02d-%s.png" % (self.part, self.name, self.shots, name)))

    def view(self, name, where, main=None):
        """The shared rules of the device sweep, here in the states that only a player on the way comes to."""
        self.look(name)
        about = {"touch": True, "ios": self.webkit, "width": self.sizes[self.sideways][0], "insets": {}, "tall": 0 if self.sideways else self.device.get("tall", 0), "main": main}
        for f in self.page.evaluate(RULES, about):
            self.report(self, "%s: %s: %s" % (where, f["rule"], f["element"]), ('"%s" ' % f["text"] if f["text"] else "") + f["more"], f["rule"], f["element"])

    def end(self):
        errors = [e for e in self.page.errors if "access control checks" not in e]    # WebKit: a question was still open when the page was left
        self.ok("a script failed on the way", not errors, errors[:3])


def hash_of(text):
    n = 7
    for c in text:
        n = (n * 31 + ord(c)) & 0xffffff
    return n


# ---------------------------------------------------------------------------------------------------------- the journeys

PARTS = {}


def part(f):
    PARTS[f.__name__] = f
    return f


def question(p):
    return p.site.game.question and p.site.game.question[0]


def answered(p, words, before, wanted=None):
    """The last thing that was done has answered the question, once."""
    game = p.site.game
    for _ in range(20):
        if len(game.answers) > before:
            break
        p.wait(100)
    if len(game.answers) == before:
        p.fault("cannot " + words + ": nothing happens", stop=True)
    p.ok("%s, and the game gets another answer" % words, wanted is None or game.answers[-1] in ([wanted] if isinstance(wanted, str) else wanted), [game.answers[-1], wanted])
    p.ok("%s, and it counts twice" % words, len(game.answers) == before + 1 and not game.twice, [game.answers, game.twice])
    p.wait(700)


class Table:
    """The game page, either table, as a finger meets it."""

    def __init__(self, p, view, game, more=""):
        self.p, self.new, self.game = p, view == "new", game
        p.site.game = game
        p.open("game.html?gameId=g1&participantId=%s&view=%s%s" % (urllib.parse.quote(game.me), view, more))
        p.wait(1500)

    def card(self, number):
        """Where this card is on the table that is shown. The hand is opened for its cards, as a player would."""
        p = self.p
        if self.new:
            what, number = "#newTable [data-card='%s']" % number, str(number)
            zone, on = p.page.evaluate("(n) => { const c = $('.card:cardId(' + n + ')').data('card'); return c ? [c.zone, c.targetCardId] : ['', null]; }", number)
            pile = "#newTable [data-look='%s']" % number
            if p.find(pile):
                return pile
            is_open = p.page.evaluate("gameViews.view.handOpen === true")
            if (zone == "HAND") != is_open and p.find("#newTable [data-tool=hand]"):
                p.tap("#newTable [data-tool=hand]", "close the hand" if is_open else "open the hand")
            if not p.find(what):    # one card of a stack, or in a folded system
                below = re.search(r'cardId="%s"[^>]* targetCardId="(\d+)"' % number, "".join(self.game.events))
                if zone.startswith("STACKED") and below:
                    p.tap("#newTable [data-stack='%s']" % below[1], "open a stack of cards")
                else:
                    home = p.page.evaluate("""(n) => { const e = document.querySelector("#newTable [data-card='" + n + "']"), b = e && e.closest('.nt-folded'); return b ? b.querySelector('[data-system]').dataset.system : ''; }""", number)
                    if home:
                        p.tap('#newTable [data-system="%s"]' % home, "open a folded system")
            return what
        p.page.evaluate("(n) => { $('[data-wanted]').removeAttr('data-wanted'); $('.card:cardId(' + n + ')').attr('data-wanted', n); }", str(number))
        return ".card[data-wanted='%s']" % number

    def picture_of(self):
        """The picture that is shown large, or nothing."""
        return self.p.page.evaluate("""() => { const w = Math.min(innerWidth, innerHeight), all = [...document.querySelectorAll('.ui-dialog:not([style*="display: none"]) img, #newTableReader.nt-open img, .card-detail img')];
          const big = all.map((e) => e.getBoundingClientRect()).filter((r) => r.width * deviceWide() / innerWidth >= 140); return big.length ? Math.round(Math.max(...big.map((r) => r.width)) * deviceWide() / innerWidth) : 0; }""")

    def read(self, number, where):
        """Any card can be read: by a tap or by holding it; and what shows it goes away again."""
        p = self.p
        try:
            what = self.card(number)
            if "data-look" in what:
                p.tap(what, "read a card " + where)
            else:
                p.hold(what, "read a card " + where)
            p.wait(500)
            seen = self.picture_of()
            if not seen:
                more = "; only a swipe up on it does, and nothing says so" if not self.new and self.read_again(number, where) else ""
                p.fault("cannot read a card %s by holding it%s" % (where, more))
            else:
                p.look("read-" + re.sub(r"\W+", "-", where))
            self.close_windows("close the card")
            if p.find(".nt-stackview") and not where.startswith("stacked"):
                p.fault("a stack of cards stays over what is opened next")
            if p.find(".nt-stackview"):
                p.tap(".nt-stackview .nt-menuhead button", "close a stack of cards")
            if p.find("#newTableReader.nt-open"):
                p.press(*self.empty())
                p.wait()
                p.ok("cannot put away the enlarged card with a tap beside it", not p.find("#newTableReader.nt-open"))
        except Trouble:
            self.leave_windows()

    def read_again(self, number, where):
        """Without holding: Classic also shows a card after a swipe up on it."""
        p = self.p
        e, at = p.reach(self.card(number), "read a card " + where, small=False)
        p.swipe(at["x"], at["y"], 0, -60)
        return self.picture_of()

    def empty(self):
        """A place on the table with nothing to press."""
        return self.p.page.evaluate("() => { for (let y = 60; y < innerHeight - 60; y += 9) for (let x = innerWidth - 5; x > 0; x -= 9) { const e = document.elementFromPoint(x, y); if (e && e.closest('#newTable') && !e.closest('[data-card], button, [data-system], .nt-folded, [data-look], [data-seat]')) return [x, y]; } return [2, 2]; }")

    def close_windows(self, words):
        p = self.p
        for _ in range(3):
            e = p.find(".ui-dialog .ui-dialog-titlebar-close")
            if not e:
                break
            p.tap(e, words)
        p.ok("cannot " + words, not p.find(".ui-dialog .card-detail") and not p.find(".ui-dialog:has(.ui-dialog-titlebar-close)"))

    def leave_windows(self):
        self.p.page.evaluate("$('.ui-dialog-content:visible').each(function () { if ($(this).closest('.ui-dialog').find('.ui-dialog-titlebar-close:visible').length) $(this).dialog('close'); })")


def table(p, view):
    """A full table: whatever a turn asks can be answered, and every card be read."""
    game = Game("me", "you", full_turn, full_table())
    t = Table(p, view, game)
    p.view("full", "the full table")
    hand = game.hand

    def step(words, wanted, *taps, then=None):
        """One question answered; a journey that is stuck goes on with the next question."""
        before = len(game.answers)
        p.look(re.sub(r"\W+", "-", words)[:40])
        try:
            for what in taps:
                if len(game.answers) > before:
                    break       # answered already: a single choice needs no "Done"
                what() if callable(what) else p.tap(what, words)
            answered(p, words, before, wanted)
        except Trouble:
            if len(game.answers) == before:
                t.leave_windows()
                p.page.evaluate("(a) => { $('.contextMenu').remove(); ui.cleanupDecision(); $('.ui-dialog-content:visible').dialog('close'); ui.decisionFunction(ui.pendingDecisionId, a); }", wanted if isinstance(wanted, str) else wanted[0])
                p.wait(900)

    tap = lambda number, words, **more: p.tap(t.card(number), words, **more)
    menu, done = ".contextMenu:visible li:first-child a", DONE
    window = lambda n: p.page.locator("#arbitraryChoice .card").nth(n)
    for number, where in ((hand[7], "of the hand"), ("8", "at a crowded location"), ("32", "on another card"), ("36", "aboard a ship"), ("320", "of a location far away"), ("61", "beside the table"), ("57", "stacked on another"), ("76", "on the Lost Pile")):
        t.read(number, where)
    step("choose an action of the last card of 15 in the hand", "2", lambda: tap(hand[14], "choose the last card of 15 in the hand"), menu)
    step("choose where to deploy", "320", lambda: tap("320", "choose a location far down the table"), "#Done")
    step("choose one of 40 cards", "temp33", lambda: p.tap(window(33), "choose card 34 of 40"), done)
    step("choose 3 of 40 cards", "temp0,temp20,temp39", *[lambda n=n: p.tap(window(n), "choose card %d of 40" % (n + 1)) for n in (0, 20, 39)], done)
    step("choose an amount", "5", ".SpinnerControl .RightButton", ".SpinnerControl .RightButton", OK)
    p.view("battle", "a battle at a crowded location")
    step("choose one of several answers in a battle", "2", lambda: tap(crowd_at(1)[2], "choose a card in a battle"), menu)
    step("choose one of four answers", "2", lambda: p.pick("#multipleChoiceDecision", "2", "choose one of four answers"), OK)
    step("pass", "", "#Pass")
    long_log(p, t)
    concede(p, t)
    p.end()


DONE = ".ui-dialog-buttonset button:visible:text-is('Done')"
OK = ".ui-dialog-buttonset button:visible, .nt-box button:visible:text-is('OK')"


def open_chat(p, t):
    if t.new and not p.find(".chatMessages, #chatMessages"):
        p.tap("#newTable [data-tool=log]", "open the chat and the log")


def long_log(p, t):
    """The log goes back to its first line by swiping, and a card's name in it shows the card."""
    try:
        open_chat(p, t)
        log = p.page.evaluate("""() => { const e = ui.chatBox.chatMessagesDiv[0], r = e.getBoundingClientRect(); return {x: r.left + r.width / 2, y: r.top + r.height / 2, w: r.width * deviceWide() / innerWidth, h: r.height * deviceWide() / innerWidth, at: e.scrollTop, font: parseFloat(getComputedStyle(e).fontSize) * deviceWide() / innerWidth,
            seen: r.width > 0 && r.bottom <= innerHeight + 1 && r.top >= 0 && e.contains(document.elementFromPoint(r.left + r.width / 2, r.top + r.height / 2))}; }""")
        p.view("log", "the log")
        if not p.ok("cannot see the log of the game", log["seen"], log):
            return
        p.ok("can hardly read the log: letters of %.0f px" % log["font"], log["font"] >= 11.5)
        p.ok("sees only %d lines of the log" % (log["h"] // (log["font"] * 1.25)), log["h"] > 5 * log["font"] * 1.25)
        p.ok("sees old lines when the log opens, not the newest", p.page.evaluate("() => { const e = ui.chatBox.chatMessagesDiv[0]; return e.scrollHeight - e.scrollTop - e.clientHeight < 40; }"), log["at"])
        p.swipe(log["x"], log["y"], 0, min(200, log["h"] * .45))
        after = p.page.evaluate("ui.chatBox.chatMessagesDiv[0].scrollTop")
        p.ok("cannot go back in the log by swiping", after < log["at"], [log["at"], after])
        p.site.game.events.append(said("a new line while reading"))
        p.wait(700)
        p.ok("loses the place in the log when a new line comes", abs(p.page.evaluate("ui.chatBox.chatMessagesDiv[0].scrollTop") - after) < 5)
        p.tap(p.page.locator(".gameMessage .cardHint").last, "read a card named in the log", small=False)
        p.ok("cannot read a card named in the log", t.picture_of())
        t.close_windows("close the card")
        field = p.type(".chatTalk", "one moment", "write in the chat")
        p.ok("loses what was typed in the chat", field.input_value() == "one moment", field.input_value())
        field.press("Enter")
        p.wait(300)
        p.ok("cannot send a chat message", [f["message"] for m, w, q, f in p.site.log if m == "POST" and w.startswith("/chat/") and f.get("message")] == ["one moment"], [w for m, w, q, f in p.site.log if "/chat" in w][-3:])
    except Trouble:
        pass


def concede(p, t):
    try:
        open_chat(p, t)
        p.tap(p.page.locator("a, button").filter(has_text=re.compile("^(Options|Game options)$")), "find how to concede")
        p.view("options", "the options of a game")
        p.tap("#concedeGame", "concede")
        if p.ok("concedes by one wrong tap: nothing asks whether it is meant", not p.site.game.conceded):
            p.tap(p.page.locator(".ui-dialog-buttonset button", has_text="Keep playing"), "go on playing after all")
            p.ok("concedes although going on was chosen", not p.site.game.conceded)
            p.tap("#concedeGame", "concede")
            p.tap(p.page.locator(".ui-dialog-buttonset button", has_text="Concede"), "concede")
            p.wait(600)
            p.ok("cannot concede", p.site.game.conceded)
        p.wait(900)
        p.look("conceded")
    except Trouble:
        pass


@part
def newtable(p):
    table(p, "new")


@part
def classic(p):
    table(p, "original")


@part
def breaks(p):
    """What happens to a player on the way: nothing chosen or typed is lost, nothing counts twice."""
    def fresh(play, view=None):
        view = view or ("new" if p.phone else "original")
        return Table(p, view, Game("me", "you", play, full_table()))

    def three_of_forty(game):
        game.hand = []
        yield [], game.window("Choose up to 3 cards to lose", FORTY, 0, 3)
        yield [], game.actions("Choose Deploy action or Pass", [(2, "Deploy")])

    window = lambda n: p.page.locator("#arbitraryChoice .card").nth(n)
    chosen = "() => $('#arbitraryChoice .selectedCard').length"
    for what, words in ((p.turn, "the device is turned"), (lambda: p.background(60), "another app was open for a minute"), (lambda: p.offline(20), "the connection was away for 20 seconds")):
        t = fresh(three_of_forty)
        try:
            for n in (0, 20):
                p.tap(window(n), "choose card %d of 40" % (n + 1))
            p.ok("cannot mark two of 40 cards", p.page.evaluate(chosen) == 2, p.page.evaluate(chosen))
            what()
            p.look("after-" + re.sub(r"\W+", "-", words)[:24])
            p.ok("loses the cards already chosen when " + words, p.page.evaluate(chosen) == 2, p.page.evaluate(chosen))
            before = len(t.game.answers)
            p.tap(DONE, "answer after " + words, twice=True)
            answered(p, "answer after " + words, before)
        except Trouble:
            pass
        if what == p.turn:
            p.turn()
    # The answer itself is lost on the way
    t = fresh(three_of_forty)
    try:
        p.tap(window(0), "choose card 1 of 40")
        p.away = True
        p.tap(DONE, "answer without a connection")
        p.offline(20)
        p.wait(1000)
        p.look("answer-lost")
        p.ok("cannot go on after an answer that was given without a connection", len(t.game.answers) == 1 or p.find("#arbitraryChoice .card") is not None, t.game.answers)
        p.ok("an answer given without a connection counts twice", len(t.game.answers) <= 1 and not t.game.twice, [t.game.answers, t.game.twice])
    except Trouble:
        pass
    # Typing in the chat
    for what, words in ((p.turn, "the device is turned"), (lambda: p.background(60), "another app was open for a minute"), (lambda: p.offline(20), "the connection was away for 20 seconds")):
        t = fresh(waiting)
        try:
            open_chat(p, t)
            field = p.type(".chatTalk", "I need a moment, sorry", "write in the chat")
            what()
            open_chat(p, t)
            kept = p.find(".chatTalk")
            p.look("typed-" + re.sub(r"\W+", "-", words)[:24])
            p.ok("loses a chat message being written when " + words, kept and kept.input_value() == "I need a moment, sorry", kept and kept.input_value())
        except Trouble:
            pass
        if what == p.turn:
            p.turn()
    # The game is loaded again, in the middle of a turn
    t = fresh(three_turns)
    try:
        before = p.page.evaluate("$('.card').length")
        p.page.reload()
        p.wait(1800)
        p.ok("sees another table after loading the game again", p.page.evaluate("$('.card').length") == before, [before, p.page.evaluate("$('.card').length")])
        p.tap("#Pass", "pass after loading the game again", twice=True)
        answered(p, "pass twice by a double tap", 0, "")
    except Trouble:
        pass
    # The keyboard makes the page lower: that is no other device
    try:
        open_chat(p, t)
        field = p.type(".chatTalk", "hello", "write in the chat")
        size = p.page.viewport_size
        p.page.set_viewport_size({"width": size["width"], "height": int(size["height"] - p.keyboard())})
        p.wait(700)
        p.look("keyboard")
        there = p.page.evaluate("() => { const e = document.querySelector('.chatTalk'), r = e.getBoundingClientRect(); return [e.value, document.activeElement === e, r.width > 40 && r.top >= 0 && r.bottom <= innerHeight + 1]; }")
        p.ok("loses the chat field when the keyboard opens", there == ["hello", True, True], there)
        p.page.set_viewport_size(size)
    except Trouble:
        pass
    p.end()


def waiting(game):
    """The opponent thinks: this is when the page asks the server all the time."""
    yield [], None


def three_turns(game):
    game.hand = []
    for _ in range(6):
        yield [], game.actions("Choose Deploy action or Pass", [(2, "Deploy")])


@part
def guest(p):
    """From the first visit to the second game."""
    p.open("guest.html")
    p.view("guest", "the page to play without an account")
    p.tap(p.page.locator("label", has_text="Dark Side"), "choose a side")
    p.ok("cannot choose a side", p.page.evaluate("$('input[name=side]:checked').val()") == "dark")
    p.tap(p.page.locator("label", has_text="Light Side"), "choose a side")
    p.tap("#playNowButton", "start a game", twice=True)
    p.wait(2500)
    p.ok("starts two games by a double tap", len(p.site.posted("/guest/start")) == 1, p.site.posted("/guest/start"))
    game = p.site.game
    t = Table(p, "", game, "&playNow=1&guest=1") if "game.html" not in p.page.url else Table.__new__(Table)
    t.p, t.game = p, game
    t.new = p.page.evaluate("$('body').hasClass('new-table')")
    menu = ".contextMenu:visible li:first-child a"
    window = p.page.locator("#arbitraryChoice .card")

    def step(words, wanted, *taps):
        before = len(game.answers)
        p.look(re.sub(r"\W+", "-", words)[:40])
        for what in taps:
            if len(game.answers) > before:
                break
            what() if callable(what) else p.tap(what, words)
        answered(p, words, before, wanted)
        if game.answers[-1] != wanted:
            raise Trouble(words)

    p.view("start", "the first question of a new player")
    step("choose a starting location", "temp1", lambda: p.tap(window.nth(1), "choose a starting location"), OK)
    step("activate Force", "5", OK)
    p.view("turn", "the first turn")
    step("choose a card to deploy", "0", lambda: p.tap(t.card(20), "choose a card to deploy"), menu, "#Done")
    step("choose where to deploy", "1", lambda: p.tap(t.card(1), "choose where to deploy"), "#Done")
    step("start a battle", "0", lambda: p.tap(t.card(1), "start a battle"), menu, "#Done")
    p.view("battle", "the first battle")
    step("choose the second of two actions of a card", "1", lambda: p.tap(t.card(20), "choose a card with two actions"), ".contextMenu:visible li:nth-child(2) a", "#Done")
    step("answer no", "1", lambda: p.tap(p.page.locator("button:visible", has_text=re.compile("^No$")), "answer no"))
    step("pass", "", "#Pass")
    p.wait(1200)
    p.view("over", "the end of the game")
    p.tap(p.page.locator(".ui-dialog button", has_text="Create an account"), "create an account after the game")
    p.wait(900)
    p.ok("does not come to the page for a new account", re.search(r"gemp-swccg/(index.html)?(\?.*)?$", p.page.url), p.page.url)
    p.end()


@part
def hall(p):
    """From the lists to a table of one's own, to somebody else's, and back."""
    s = p.site
    p.open("hall.html")
    p.view("hall", "the hall")

    def choose(field, search, name, words):
        p.tap(field, words)
        if search:
            p.type(".sp-search", search, words, results=p.page.locator(".sp-option", has_text=name))
        p.look("choose-" + name.split()[0])
        p.tap(p.page.locator(".sp-option", has_text=name), words)
        p.ok("cannot " + words, name in p.find(field).inner_text(), p.find(field).inner_text())

    try:
        p.tap("#open-table-button", "open the form for a table")
        p.view("play", "the ways to play")
        p.tap(p.page.locator("#create-table-popup button", has_text="Open Casual Table"), "make a casual table")
        p.wait()
        p.view("form", "the form of a table")
        choose("#create-table-popup .sp-button", "jawa", "Jawa", "choose a format")
        choose("#create-table-popup .play-form-deck-row .sp-button", "", "Precon Light", "choose a deck")
        p.turn()
        p.ok("loses the chosen format or deck when the device is turned", [p.find(f) and p.find(f).inner_text().split()[0] for f in ("#create-table-popup .sp-button", "#create-table-popup .play-form-deck-row .sp-button")] == ["Jawa", "Library:"])
        p.look("form-turned")
        p.turn()
        p.background(60)
        p.ok("loses the chosen format or deck when another app was open", p.find("#create-table-popup .sp-button") is not None and p.find("#create-table-popup .sp-button").inner_text().startswith("Jawa"))
        p.tap("#create-table-popup .play-submit-button", "create the table", twice=True)
        p.wait(500)
        p.ok("does not create exactly one table by a double tap", [(f["format"], f["deckName"]) for f in s.posted("/hall")] == [("jawa", "Precon Light Intro")], s.posted("/hall"))
    except Trouble:
        pass
    p.open("hall.html")
    try:
        p.tap("#open-table-button", "open the form for a table")
        p.tap(p.page.locator("#create-table-popup button", has_text="Open Casual Table"), "make a casual table")
        p.tap(p.page.locator("#create-table-popup button", has_text=re.compile("^\\s*[×x]\\s*$")), "leave the form of a table")
        p.ok("cannot leave the form of a table", not p.find("#create-table-popup"))
        p.tap(p.page.locator("tr.tablet1 button", has_text="Join table"), "join a table")
        p.wait()
        p.view("join", "the form to join a table")
        p.tap("#join-table-popup .play-submit-button", "join with this deck", twice=True)
        p.wait(400)
        p.ok("does not join exactly once by a double tap", len(s.posted("/hall/t1")) == 1, s.posted("/hall/t1"))
    except Trouble:
        pass
    s.tables[0] = h.table("t1", "WAITING", "open", ["A_rather_long_player_name (DARK)", "me (LIGHT)"], 5, playing="true")
    p.open("hall.html")
    try:
        p.tap(p.page.locator("tr.tablet1 button", has_text="Leave"), "leave a table")
        p.wait()
        p.ok("cannot leave a table that has not begun", any(m == "POST" and "leave" in w for m, w, q, f in s.log), [a[:2] for a in s.log[-4:]])
        chat = p.find("#hall-chat-toggle")
        if chat:
            p.tap("#hall-chat-toggle", "open the chat of the hall")
        p.type("#chatTalk", "anyone for a game?", "write in the chat of the hall")
        p.look("chat")
        p.turn()
        p.ok("loses what was written in the hall's chat when the device is turned", p.page.input_value("#chatTalk") == "anyone for a game?")
        p.turn()
        p.offline(20)
        p.ok("loses what was written in the hall's chat when the connection was away", p.page.input_value("#chatTalk") == "anyone for a game?")
    except Trouble:
        pass
    p.end()


@part
def builder(p):
    """A deck changed, undone, saved and checked in each layout."""
    for layout in ("classic", "pictures", "list"):
        s = p.site = Site()
        p.open("deckBuild.html?layout=" + layout)
        p.answers.clear()
        name = "in the layout " + layout
        deck = lambda: p.page.evaluate(h_deck())
        marked = lambda number, inside: (p.page.evaluate("([n, s]) => { $('[data-wanted]').removeAttr('data-wanted'); $(s).filter(function () { return $(this).data('card').blueprintId === n; }).first().attr('data-wanted', n); }", [number, inside]), inside.split()[0] + " [data-wanted='%s']" % number)[1]

        def tab(which):
            if p.find("#deckTabs [data-tab=%s]" % which):
                p.tap("#deckTabs [data-tab=%s]" % which, "go to the %s %s" % (which, name))

        def press(title):
            tab("deck")
            p.tap("#manageDecks > button[title^='%s']" % title, "%s %s" % (title.lower(), name))

        def changed(words, act, wanted):
            act()
            p.ok("cannot %s %s" % (words, name), deck() == wanted, [deck(), wanted])

        try:
            p.view(layout, "the deck builder " + name)
            press("Deck list")
            p.view(layout + "-decks", "the list of decks")
            p.tap(p.page.locator(".deckItem", has_text="My dark deck").locator("button[title='Open deck']"), "open a deck " + name)
            p.wait(400)
            if p.find(".ui-dialog-titlebar-close"):
                p.tap(".ui-dialog-titlebar-close", "close the list of decks")
            p.ok("cannot open a deck " + name, deck() == "1_3,1_3,1_4,1_5|200_1", deck())
            tab("cards")
            p.view(layout + "-cards", "the cards " + name)
            field = p.find("#nameInput")
            if not field:
                p.tap(p.page.locator("button, summary").filter(has_text=re.compile("ilter|Search")), "open the search for cards " + name)
            p.type("#nameInput", "vader", "search for a card " + name)
            p.find("#nameInput").press("Enter")
            p.wait(500)
            p.ok("cannot search for a card " + name, any("vader" in q.get("filter", "").lower() for m, w, q, f in s.log if w.startswith("/collection")), [q for m, w, q, f in s.log if w.startswith("/collection")][-1:])
            p.look(layout + "-searched")
            changed("add a card", lambda: p.tap(marked("1_6", "#normal-collection .card"), "add a card " + name), "1_3,1_3,1_4,1_5,1_6|200_1")
            p.hold(marked("1_7", "#normal-collection .card"), "read a card before adding it " + name)
            p.wait(400)
            p.ok("cannot read a card of the search by holding it " + name, p.find(".ui-dialog .card-detail, .ui-dialog img") and deck() == "1_3,1_3,1_4,1_5,1_6|200_1", deck())
            p.look(layout + "-read")
            if p.find(".ui-dialog-titlebar-close"):
                p.tap(".ui-dialog-titlebar-close", "close the card")
            tab("deck")
            out = ".deckRow[data-id='1_4'][data-in=deck] [data-do=less]" if layout == "list" else marked("1_4", "#cards-in-deck .cardInDeck")
            changed("take out a card", lambda: p.tap(out, "take out a card " + name), "1_3,1_3,1_5,1_6|200_1")
            p.view(layout + "-changed", "the changed deck " + name)
            changed("undo", lambda: press("Undo"), "1_3,1_3,1_4,1_5,1_6|200_1")
            p.turn()
            p.look(layout + "-turned")
            p.ok("loses changes when the device is turned " + name, deck() == "1_3,1_3,1_4,1_5,1_6|200_1", deck())
            p.turn()
            p.background(60)
            p.ok("loses changes when another app was open " + name, deck() == "1_3,1_3,1_4,1_5,1_6|200_1", deck())
            before, told = len(s.sent), len(p.answers)
            p.away = True
            press("Save deck")
            p.wait(500)
            p.look(layout + "-save-offline")
            p.ok("is not told that saving failed without a connection " + name, p.page.evaluate("/modified/.test($('#editingDeck').text())") and len(s.sent) == before, [p.page.evaluate("$('#editingDeck').text()"), p.answers[-1:]])
            p.ok("is not told that saving failed without a connection " + name, len(p.answers) > told or p.find(".ui-dialog"), p.answers)
            p.away = False
            p.after_break()
            while p.find(".ui-dialog-titlebar-close"):
                p.tap(".ui-dialog-titlebar-close", "close the message")
            tab("deck")
            p.tap("#manageDecks > button[title^='Save deck']", "save " + name, twice=True)
            p.wait(400)
            p.ok("cannot save " + name, len(s.sent) > before and s.sent[-1]["deckContents"] == "1_3,1_3,1_4,1_5,1_6|200_1", s.sent[-1:])
            press("Validate Deck")
            p.wait(400)
            p.look(layout + "-checked")
            p.ok("cannot check a deck " + name, any(w in ("/deck/stats", "/deck/legality") for m, w, q, f in s.log), [w for m, w, q, f in s.log][-4:])
            while p.find(".ui-dialog-titlebar-close"):
                p.tap(".ui-dialog-titlebar-close", "close the answer about the deck")
            tab("deck")
            before = len(s.sent)
            with p.page.expect_file_chooser(timeout=5000) as picker:
                p.tap("#manageDecks > button[title^='Import Deck']", "import a deck " + name)
            picker.value.set_files({"name": "From my phone.xml", "mimeType": "text/xml", "buffer": ("<deck>" + shields.undo.card("card", "1_3") + shields.undo.card("card", "1_8") + "</deck>").encode()})
            p.wait(2000)
            p.ok("cannot import a deck " + name, len(s.sent) > before and s.sent[-1]["deckContents"].startswith("1_3,1_8") and s.sent[-1]["deckName"] == "From my phone", s.sent[-1:])
        except Trouble:
            pass
        p.end()


def h_deck():
    return shields.undo.DECK


@part
def deckfinder(p):
    """A historic deck: found, its shields, played."""
    s = p.site
    p.open("decks.html?event=Winter+Cup")
    p.page.wait_for_selector(".df-row")
    p.view("found", "the decks found")
    try:
        p.tap(".df-more summary", "open the other filters")
        p.type("#df-words", "Hunt", "search for a deck", results=".df-row")
        p.turn()
        p.ok("loses the search for a deck when the device is turned", p.page.input_value("#df-words") == "Hunt")
        p.turn()
        p.tap(".df-row", "open a deck")
        p.page.wait_for_selector(".df-grid")
        p.wait(400)
        p.view("deck", "a deck of the past")
        p.hold(".df-grid .card, .df-grid img, .df-grid button", "read a card of the deck")
        p.look("card")
        if p.find(".ui-dialog-titlebar-close"):
            p.tap(".ui-dialog-titlebar-close", "close the card")
        p.tap(p.page.locator("button", has_text="Play this deck"), "play this deck")
        p.page.wait_for_selector(".df-others label")
        p.view("play", "the choices before a game with a historic deck")
        p.tap(".df-shields summary", "see which shields are added")
        p.tap(".df-shields input", "add the shields of the day")
        p.ok("cannot add the shields of the day", p.page.locator(".df-shields input").is_checked())
        p.background(60)
        p.ok("loses the choices for the game when another app was open", p.page.locator(".df-shields input").is_checked())
        s.game = Game("me", "you", three_turns, full_table())
        p.tap(p.page.locator("button", has_text="Start the game"), "start the game", twice=True)
        p.wait(1500)
        p.ok("does not start exactly one game by a double tap", len(s.played) == 1 and s.played[0].get("shields") == "true", s.played)
        p.ok("does not come to the table", "game.html" in p.page.url, p.page.url)
    except Trouble:
        pass
    p.open("deckBuild.html?finddeck=t1")
    p.wait(700)
    try:
        if p.find("#deckTabs [data-tab=deck]"):
            p.tap("#deckTabs [data-tab=deck]", "see the deck that was opened")
        p.view("builder", "a historic deck in the deck builder")
        p.tap(".deckDayShields", "add the shields of the day in the deck builder")
        p.wait(400)
        p.ok("cannot add the shields of the day in the deck builder", p.page.evaluate(h_deck()).endswith("13_1,200_26o"), p.page.evaluate(h_deck()))
    except Trouble:
        pass
    p.end()


@part
def replay(p):
    """A game watched again: play, stop, step, jump to a turn, read a card, faster."""
    turns = []
    for t in range(1, 7):
        who = "me" if t % 2 else "you"
        turns += [said("Start of %s's turn #%d" % (who, (t + 1) // 2)), '<ge type="TC" participantId="%s"/>' % who, *[said("%s does thing %d" % (who, n)) for n in range(6)]]
    p.site.replay = '<gameReplay><ge type="P" allParticipantIds="you,me" participantId="me"/>' + "".join(full_table()[:-120]) + "".join(turns) + "</gameReplay>"
    p.open("game.html?replayId=12$mine")
    p.wait(1200)
    p.view("replay", "a replay")
    at = lambda: p.page.evaluate("ui.replay.at")
    try:
        first = at()
        p.tap("#replayButton", "play the replay")
        p.wait(2500)
        p.tap("#replayButton", "stop the replay")
        p.wait(1500)
        there = at()
        p.ok("cannot play a replay", there > first, [first, there])
        p.wait(800)
        p.ok("cannot stop a replay", at() == there, [there, at()])
        for button, words in (("#replayStep", "go one step on"), ("#replayTurn", "go to the next turn"), ("#replayStepBack", "go one step back")):
            if button == "#replayTurn" and p.find("#replayMore"):
                continue    # on a phone the list of turns does it, below
            was = at()
            p.tap(button, words + " in a replay", wait=900)
            p.ok("cannot %s in a replay" % words, at() != was, [was, at()])
        if p.find("#replayMore") and not p.find("#replayTurns"):
            p.tap("#replayMore", "open the other buttons of a replay")
            p.view("replay-more", "the buttons of a replay")
        p.pick("#replayTurns", str(p.page.locator("#replayTurns option").count() - 2), "go to a turn of a replay")
        p.wait(900)
        was = at()
        p.turn()
        p.look("turned")
        p.ok("loses the place in a replay when the device is turned", at() == was, [was, at()])
        p.turn()
        p.background(60)
        p.ok("loses the place in a replay when another app was open", at() == was, [was, at()])
    except Trouble:
        pass
    p.end()


# ----------------------------------------------------------------------------------------------------------------- main

FAULTS = {}
KNOWN = json.load(open(os.path.join(HERE, "device-known.json"), encoding="utf-8"))["faults"]


PAGES = {"hall": "hall.html", "builder": "deckBuild.html", "deckfinder": "decks.html"}     # the others play in game.html


def known(p, rule, element):
    """Whether tools/device-known.json has this fault, for any state of the page."""
    names = {p.device["id"], p.name.replace("-sideways", " sideways"), p.device["id"] + " upright" if not p.sideways else "", p.device["group"], "touch", "*"}
    among = lambda asked: bool(set(asked if isinstance(asked, list) else [asked]) & names)
    return any(e["page"] == PAGES.get(p.part, "game.html") and e["rule"] == rule and e["element"] == element and among(e["device"]) for e in KNOWN)


def report(p, sentence, seen="", rule="journey", element=None):
    """The same fault on many devices is one line."""
    if known(p, rule, sentence if element is None else element):
        return
    where = FAULTS.setdefault((p.part, sentence), {})
    if p.name not in where:
        where[p.name] = seen
        print("FAIL  %s, %s: %s%s" % (p.part, p.name, sentence, "   saw: %s" % str(seen)[:300] if seen not in ("", None) else ""), flush=True)


def main():
    global OPTIONS
    options = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    options.add_argument("--out", help="folder for pictures")
    options.add_argument("--devices", help="ids of tools/devices.json; else those of tier 1 with a touch screen")
    options.add_argument("--parts", default=",".join(PARTS))
    options.add_argument("--upright", action="store_true")
    options.add_argument("--sideways", action="store_true")
    OPTIONS = options.parse_args()
    devices = [d for d in DEVICES if d["touch"] and (d["id"] in OPTIONS.devices.split(",") if OPTIONS.devices else d["tier"] == 1)]
    with sync_playwright() as playwright:
        for engine in ("webkit", "chromium"):
            mine = [d for d in devices if d["engine"] == engine]
            if not mine:
                continue
            browser = getattr(playwright, engine).launch()
            for device in mine:
                for sideways in (False, True):
                    if sideways and (OPTIONS.upright or not device["turn"]) or not sideways and OPTIONS.sideways:
                        continue
                    for name in OPTIONS.parts.split(","):
                        p = Player(browser, playwright, device, sideways, name, report)
                        try:
                            PARTS[name](p)
                        except Trouble:
                            pass
                        except Exception as e:
                            report(p, "the journey stops: " + str(e).splitlines()[0][:160])
                        print("done  %s, %s" % (name, p.name), flush=True)
                        p.close()
            browser.close()
    print("\n%d faults" % len(FAULTS) if FAULTS else "\nall right")
    for (name, sentence), where in FAULTS.items():
        print("%s: %s   [%s]" % (name, sentence, ", ".join(where)))
    sys.exit(1 if FAULTS else 0)


if __name__ == "__main__":
    main()
