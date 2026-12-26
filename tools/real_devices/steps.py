"""What is done on every device, and what must be true after each step."""
import io, os, re, time
from PIL import Image, ImageChops, ImageStat

# Where the middle of something is, in points from the corner of what can be seen of the page, and what is wrong with it
WHERE = """(selector, words, scroll) => {
  const shown = (e) => { const r = e.getBoundingClientRect(); return r.width > 1 && r.height > 1 && getComputedStyle(e).visibility !== 'hidden'; };
  const e = [...document.querySelectorAll(selector)].filter((e) => shown(e) && (!words || (e.textContent || e.value || '').includes(words)))[0];
  if (!e) return null;
  const v = LAB.seen(), at = () => { const r = e.getBoundingClientRect(); return {left: r.left, right: r.right, top: r.top, bottom: r.bottom, x: (r.left + r.right) / 2, y: (r.top + r.bottom) / 2}; };
  const inside = (r) => r.y > v.top + 4 && r.y < v.top + v.height - 4 && r.x > v.left && r.x < v.left + v.width;
  let r = at(), scrolled = false;
  const free = () => { const f = document.elementFromPoint(r.x, r.y); return f && (e.contains(f) || f.contains(e) || f.closest('.card') && e.closest('.card')); };
  if (scroll && (!inside(r) || !free())) { e.scrollIntoView({block: 'center', inline: 'nearest'}); r = at(); scrolled = true; }
  // a card that lies partly under another one: the point of it that a finger reaches best
  let hit = null, best = 0, on = '';
  const ours = (x, y) => { const f = document.elementFromPoint(x, y); if (f && (e.contains(f) || f.contains(e) && f.closest('label'))) return true; on = on || f && String(f.id || f.className || f.nodeName); return false; };
  for (const fy of [.5, .3, .7, .15, .85]) for (const fx of [.5, .3, .7, .15, .85]) {
    const x = r.left + fx * (r.right - r.left), y = r.top + fy * (r.bottom - r.top);
    if (best === 9 || !ours(x, y)) continue;
    let good = 1;
    for (const n of [4, 10]) for (const [i, j] of [[n, 0], [-n, 0], [0, n], [0, -n]]) if (ours(x + i / v.scale, y + j / v.scale)) good++;
    if (good > best) { best = good; hit = [x, y]; }
  }
  const at2 = hit || [r.x, r.y];
  return {x: (at2[0] - v.left) * v.scale, y: (at2[1] - v.top) * v.scale, inside: inside(r), whole: r.top >= v.top - 1 && r.bottom <= v.top + v.height + 1 && r.left >= v.left - 1 && r.right <= v.left + v.width + 1,
    covered: hit ? '' : String(on || 'nothing there'), scrolled, box: [r.left, r.top, r.right, r.bottom].map(Math.round), seen: [v.left, v.top, v.left + v.width, v.top + v.height].map(Math.round)};
}"""
FRAME = """(all, on) => {
  clearInterval(LAB.framing);
  if (!on) return document.querySelectorAll('[data-lab-frame]').forEach((e) => { e.style.outline = ''; e.style.outlineOffset = ''; e.removeAttribute('data-lab-frame'); });
  const wide = 4 / LAB.seen().scale, frame = () => {
    for (const [selector, words] of all) {
      const e = [...document.querySelectorAll(selector)].filter((e) => { const r = e.getBoundingClientRect(); return r.width > 1 && r.height > 1 && getComputedStyle(e).visibility !== 'hidden' && (!words || (e.textContent || e.value || '').includes(words)); })[0];
      if (e && !e.dataset.labFrame) { e.dataset.labFrame = 1; e.style.setProperty('outline', wide + 'px solid #ff00ff', 'important'); e.style.setProperty('outline-offset', -wide + 'px', 'important'); }
    }
  };
  frame();
  LAB.framing = setInterval(frame, 40);     // the new table is drawn again each second
}"""
STATE = """() => {
  const ruler = document.createElement('div'), v = LAB.seen(), page = document.scrollingElement, f = document.activeElement, size = {};
  ruler.style.cssText = 'position:fixed;visibility:hidden;pointer-events:none;left:0;top:0;width:0;padding:env(safe-area-inset-top) env(safe-area-inset-right) env(safe-area-inset-bottom) env(safe-area-inset-left)';
  document.documentElement.appendChild(ruler);
  for (const unit of ['vh', 'svh', 'dvh', 'lvh']) { ruler.style.height = '100' + unit; ruler.style.boxSizing = 'border-box'; size[unit] = Math.round(ruler.getBoundingClientRect().height); }
  const c = getComputedStyle(ruler), safe = [c.paddingTop, c.paddingRight, c.paddingBottom, c.paddingLeft].map(parseFloat);
  ruler.remove();
  const typing = f && (/^(TEXTAREA|SELECT)$/.test(f.nodeName) || f.nodeName === 'INPUT' && !/checkbox|radio|button|range|submit/.test(f.type)), r = typing && f.getBoundingClientRect();
  const errors = LAB.errors.splice(0);
  return {errors, inner: [innerWidth, innerHeight], seen: [Math.round(v.left), Math.round(v.top), Math.round(v.width), Math.round(v.height)], zoom: Math.round(v.scale * 100) / 100, size, safe,
    page: [page.scrollWidth, page.scrollHeight, page.clientWidth, page.clientHeight], scrolled: [Math.round(scrollX), Math.round(scrollY)], font: typing ? parseFloat(getComputedStyle(f).fontSize) : 0,
    field: typing ? [f.id || f.className || f.nodeName, Math.round(r.left), Math.round(r.top), Math.round(r.right), Math.round(r.bottom)] : null, hidden: document.hidden};
}"""


class Checks:
    def __init__(self, phone, site, device, folder):
        self.phone, self.site, self.device, self.folder = phone, site, device, folder
        self.steps, self.place, self.corner, self.zoom, self.began = [], "", {}, None, time.time()

    # ---- steps and what is found in them

    def step(self, name):
        self.steps.append({"place": self.place, "step": name, "checks": [], "pictures": [], "facts": None, "at": round(time.time() - self.began)})
        print("%4d s  %s: %s" % (time.time() - self.began, self.place, name), flush=True)

    def check(self, what, ok, saw=""):
        self.steps[-1]["checks"].append({"what": what, "ok": bool(ok), "saw": "" if ok else str(saw)[:500]})
        if not ok:
            print("        FAIL  %s   saw: %s" % (what, str(saw)[:300]), flush=True)
        return ok

    def shot(self):
        return Image.open(io.BytesIO(self.phone.picture())).convert("RGB")

    def picture(self):
        """When the screen has come to rest: these devices have no graphics card, and draw some time after the page is ready."""
        end, before, same = time.time() + 15, None, 0
        while True:
            image = self.shot()
            small = image.convert("L").resize((90, 90))
            same = same + 1 if before and ImageStat.Stat(ImageChops.difference(small, before)).mean[0] < 0.4 else 0
            if same == 2 or time.time() > end:
                return self.keep(image)
            before = small
            time.sleep(0.5)

    def keep(self, image, more=""):
        name = "%02d-%s%s.jpg" % (len(self.steps), re.sub(r"[^a-z0-9]+", "-", (self.place + " " + self.steps[-1]["step"]).lower()).strip("-"), more)
        if name in self.steps[-1]["pictures"]:
            return
        image = image.copy()
        image.thumbnail((900, 900))
        image.save(os.path.join(self.folder, name), quality=72)
        self.steps[-1]["pictures"].append(name)

    def look(self, *wanted, still=True, drawn=True):
        """A picture, what is always true, and that each thing in wanted (selector, or selector and words) can be seen and
        touched. still: the page is one that never scrolls as a whole. drawn: see below."""
        time.sleep(0.6)
        self.picture()
        s = self.site.run(STATE)
        self.steps[-1]["facts"] = s
        self.check("no script errors", not s["errors"], s["errors"])
        self.check("the page does not move sideways", s["page"][0] <= s["page"][2] + 1, "%d wide in %d" % (s["page"][0], s["page"][2]))
        if still:
            self.check("the page is no higher than the screen", s["page"][1] <= max(s["inner"][1], s["size"]["dvh"]) + 1, "%d high in %d; 100vh is %d, 100dvh %d" % (s["page"][1], s["inner"][1], s["size"]["vh"], s["size"]["dvh"]))
        if self.zoom is not None and not s["field"]:
            self.zoom = s["zoom"]
        if s["field"] and self.keyboard(s):
            name, left, top, right, bottom = s["field"]
            x, y, width, height = s["seen"]
            self.check("the field stays in sight above the keyboard", top >= y - 2 and min(bottom, top + 30) <= y + height + 2 and left >= x - 2, "%s at %d to %d, seen is %d to %d" % (name, top, bottom, y, y + height))
            self.check("the browser does not zoom in on the field", self.zoom is None or s["zoom"] <= self.zoom + 0.02, "from %s to %s; the text of the field is %s px" % (self.zoom, s["zoom"], s["font"]))
        boxes = []
        for one in wanted:
            selector, words = (one, "") if isinstance(one, str) else one
            w = self.site.run(WHERE, selector, words, False)
            name = words or selector
            if not self.check("%s is there" % name, w):
                continue
            self.check("%s is wholly in sight" % name, w["whole"], "it is at %s, seen is %s" % (w["box"], w["seen"]))
            self.check("nothing lies over %s" % name, not w["inside"] or not w["covered"], w["covered"])
            boxes.append((name, w["box"]))
            top, right, bottom, left = s["safe"]
            self.check("%s is clear of the round corners and the home bar" % name, w["box"][3] <= s["inner"][1] - bottom + 1 and w["box"][0] >= left - 1 and w["box"][2] <= s["inner"][0] - right + 1, "it is at %s, the safe area is %s" % (w["box"], s["safe"]))
        if boxes and drawn:
            self.drawn(wanted, boxes, s)
        return s

    def drawn(self, wanted, boxes, state):
        """A page can't tell that a browser draws something cut off, or that the keyboard or a bar lies over it. So each
        thing gets a frame for one picture, and all four sides of the frame must be in that picture."""
        left, top = self.find_corner()
        self.site.run(FRAME, [[one, ""] if isinstance(one, str) else one for one in wanted], True)
        size, zoom = self.phone.size(), state["zoom"]

        def framed(image, x, y):
            dense = image.width / size[0]
            for i in range(-5, 6):
                for j in range(-5, 6):
                    at = round((left + (x - state["seen"][0]) * zoom) * dense) + i, round((top + (y - state["seen"][1]) * zoom) * dense) + j
                    if 0 <= at[0] < image.width and 0 <= at[1] < image.height:
                        r, g, b = image.getpixel(at)
                        if r > 170 and g < 110 and b > 170:
                            return True

        for _ in range(7):
            time.sleep(0.7)
            image, lost = self.shot(), {}
            for name, (x1, y1, x2, y2) in boxes:
                lost[name] = [side for side, x, y in (("top", (x1 + x2) / 2, y1 + 2), ("bottom", (x1 + x2) / 2, y2 - 2), ("left", x1 + 2, (y1 + y2) / 2), ("right", x2 - 2, (y1 + y2) / 2)) if not framed(image, x, y)]
            if not any(lost.values()):
                break
        self.site.run(FRAME, [], False)
        for name, sides in lost.items():
            if not self.check("the browser draws %s whole" % name, not sides, "not in the picture: its %s" % ", ".join(sides)):
                self.keep(image, "-framed")

    def keyboard(self, state):
        """Is it there? Then less of the page is seen than there is of it."""
        return state["seen"][3] * state["zoom"] < state["inner"][1] * (self.zoom or state["zoom"]) - 100 or self.phone.keyboard()

    # ---- fingers

    def find_corner(self):
        """Where the corner of the page is on the screen: a tap at a known place, which the page tells and swallows."""
        key = str(self.site.run("() => [innerWidth, innerHeight, Math.round(visualViewport.height), Math.round(visualViewport.offsetTop - 0), visualViewport.scale.toFixed(2), scrollY > 0]"))
        if key not in self.corner:
            width, height = self.phone.size()
            for share in (0.3, 0.22, 0.4):
                self.site.run("() => { LAB.tap = null; LAB.armed = true; }")
                x, y = round(width * 0.45), round(height * share)
                self.phone.tap(x, y)
                tap = self.site.run("async () => { for (let i = 0; i < 20 && !LAB.tap; i++) await LAB.sleep(100); await LAB.sleep(450); LAB.armed = false; const v = LAB.seen(); return LAB.tap && [(LAB.tap[0] - v.left) * v.scale, (LAB.tap[1] - v.top) * v.scale]; }")
                if tap:
                    break
            else:
                raise RuntimeError("the page felt no tap")
            self.corner[key] = (x - tap[0], y - tap[1])
        return self.corner[key]

    def tap(self, selector, words="", wait=0.7, until=None):
        """until: what is true in the page once the tap has done its work; else there is a second and a third one."""
        for again in range(3 if until else 1):
            self.tap_once(selector, words, wait)
            if until is None or self.site.run(until):
                return
        self.check("a tap on %s does its work" % (words or selector), False, "nothing after three")

    def tap_once(self, selector, words, wait):
        found = self.site.run(WHERE, selector, words, True)
        if not found:
            raise RuntimeError("nothing to tap: %s %s" % (selector, words))
        if found["scrolled"]:
            time.sleep(0.4)
        left, top = self.find_corner()
        found = self.site.run(WHERE, selector, words, True)
        if found["covered"]:
            self.check("a finger reaches %s" % (words or selector), False, "%s lies over it" % found["covered"])
        self.phone.tap(left + found["x"], top + found["y"])
        time.sleep(wait)

    def swipe(self, up=True):
        width, height = self.phone.size()
        self.phone.swipe(width / 2, height * (0.6 if up else 0.35), width / 2, height * (0.35 if up else 0.6))
        time.sleep(0.8)

    def type(self, text):
        self.phone.type(text)
        time.sleep(0.8)

    def value(self, code, *more):
        return self.site.run(code, *more)

    def wait(self, what, code, seconds=20):
        end = time.time() + seconds
        while not self.site.run(code):
            if time.time() > end:
                raise TimeoutError(what + " did not come")
            time.sleep(0.3)

    def open(self, page, ready):
        before = self.site.page
        self.phone.open("http://localhost:%d/gemp-swccg/%s" % (self.site.port, page))
        self.site.arrived(page.split("?")[0], before, 90)
        self.wait(page, ready, 60)
        time.sleep(1.5)
        self.zoom = self.site.run(STATE)["zoom"]

    def turned(self, sideways):
        self.phone.turn(sideways)
        self.wait("the turned page", "() => innerWidth %s innerHeight" % (">" if sideways else "<"))
        time.sleep(3)

    def close_keyboard(self):
        self.value("() => document.activeElement.blur()")
        time.sleep(0.8)


def hall(c):
    c.step("open")
    c.open("hall.html", "() => window.hall && hall.supportedFormatsInitialized")
    c.look("#open-table-button", "#deckbuilder-button")
    c.step("Play, against a player")
    c.tap("#open-table-button", until="() => !!hall.playCasualChoice && hall.playCasualChoice.is(':visible')")
    c.tap(CASUAL, until="() => $('#create-table-popup .play-form-deck-row .sp-button:visible').length > 0")
    c.look("#create-table-popup .play-form-deck-row .sp-button")
    c.step("list of decks")
    c.tap("#create-table-popup .play-form-deck-row .sp-button", until="() => !!document.querySelector('.sp-search')")
    c.look(".sp-search", ".sp-close" if c.device["group"] == "phone" else ".sp-search")
    c.step("search in it with the keyboard")
    c.tap(".sp-search")
    c.check("the keyboard comes", c.phone.keyboard() or c.keyboard(c.site.run(STATE)), "none")
    c.type("rac")
    c.check("what is typed arrives", c.value("() => document.querySelector('.sp-search').value").lower() == "rac", c.value("() => document.querySelector('.sp-search').value"))
    c.look(".sp-search", (".sp-option", "Racing"))
    c.step("choose a deck")
    c.tap(".sp-option", "Racing")
    c.check("the form shows the deck", c.value("() => [...document.querySelectorAll('#create-table-popup .play-form-deck-row .sp-button')].some((e) => e.textContent.includes('Racing'))"), "another one")
    c.look()
    c.step("scroll to the end of the form")
    c.swipe()
    c.swipe()
    c.value("() => document.querySelector('#create-table-popup .play-submit-button').scrollIntoView({block: 'nearest'})")
    c.look("#create-table-popup .play-submit-button")
    c.value("() => hall.closePlayOverlay()")
    c.step("write in the chat")
    if c.value("() => { const e = document.querySelector('#hall-chat-toggle'); return !!e && e.getBoundingClientRect().height > 0; }"):
        c.tap("#hall-chat-toggle")
    c.tap("#chatTalk", until="() => document.activeElement.id === 'chatTalk'")
    c.type("hello")
    c.check("what is typed arrives", c.value("() => document.querySelector('#chatTalk').value").lower() == "hello", c.value("() => document.querySelector('#chatTalk').value"))
    c.look("#chatTalk")
    c.step("keyboard away again")
    c.close_keyboard()
    c.look("#chatTalk")
    turn_and_leave(c, ["#open-table-button"])


def turn_and_leave(c, wanted):
    """To the other way of holding it and back; to the background and back."""
    sideways = c.device.get("sideways", False)
    c.step("turned")
    c.turned(not sideways)
    c.look(*wanted)
    c.step("turned back")
    c.turned(sideways)
    c.look(*wanted)


def deck_builder(c):
    c.step("open")
    c.open("deckBuild.html", "() => window.jQuery && $('#nameInput').length && $('#normal-collection .card').length > 0")
    tabs = c.value("() => $('#deckTabs:visible').length")
    c.look("#deckTabs [data-tab=cards]" if tabs else "#manageDecks button")
    c.step("search for a card with the keyboard")
    if tabs:
        c.tap("#deckTabs [data-tab=cards]", until="() => $('#nameInput:visible').length > 0")
    c.tap("#nameInput", until="() => document.activeElement.id === 'nameInput'")
    c.check("the keyboard comes", c.phone.keyboard() or c.keyboard(c.site.run(STATE)), "none")
    c.type("card 6")
    c.check("what is typed arrives", c.value("() => $('#nameInput').val()") .lower() == "card 6", c.value("() => $('#nameInput').val()"))
    c.look("#nameInput")
    c.step("add a card")
    c.close_keyboard()
    c.wait("the cards", "() => $('#normal-collection .card').length > 0")
    before = c.value("() => $('#cards-in-deck .card').length")
    c.tap("#normal-collection .card")
    c.look()
    c.check("one tap puts it into the deck", c.value("() => $('#cards-in-deck .card').length") == before + 1, c.value("() => $('#cards-in-deck .card').length"))
    c.step("the deck")
    if tabs:
        c.tap("#deckTabs [data-tab=deck]", until="() => $('#manageDecks:visible').length > 0")
    c.look("#manageDecks button")
    c.step("scroll")
    c.swipe()
    c.look()


QUESTION = '<ge type="D" id="%d" participantId="me" decisionType="CARD_SELECTION" text="Choose a card to test"><parameter name="min" value="1"/><parameter name="max" value="1"/>%s</ge>'
YES_NO = '<ge type="D" id="%d" participantId="me" decisionType="MULTIPLE_CHOICE" text="Do you want to go on?"><parameter name="results" value="Yes"/><parameter name="results" value="No"/><parameter name="defaultIndex" value="-1"/></ge>'


def table(c, view):
    site, game = c.site, "1" if view == "new" else "2"
    cards, one = ("#newTable [data-card]", "#newTable [data-card='%d']") if view == "new" else ("#main .card", ".gemp-lab-%d")
    mark = "() => { document.querySelectorAll('#main .card').forEach((e) => { const card = $(e).data('card'); if (card) e.classList.add('gemp-lab-' + card.cardId); }); }"

    def answered(number, seconds=8):
        end = time.time() + seconds
        while time.time() < end:
            for game_of, id, value in site.answers:
                if (game_of, id) == (game, str(number)):
                    return value
            time.sleep(0.3)

    c.step("a full board")
    c.open("game.html?gameId=%s&participantId=me&view=%s" % (game, view), "() => window.gameViews && document.querySelectorAll(%r).length >= 80" % cards)
    time.sleep(3)
    c.check("it is the table that was asked for", c.value("() => document.body.classList.contains('new-table')") == (view == "new"))
    log = "() => { const e = [...document.querySelectorAll('.chatMessages')].filter((e) => e.clientHeight > 20)[0]; return !e || e.scrollHeight - e.scrollTop - e.clientHeight < 40 || Math.round(e.scrollTop + e.clientHeight) + ' of ' + e.scrollHeight; }"
    c.check("the log shows its last lines", c.value(log) is True, c.value(log))
    c.look()
    c.step("tap a card")
    c.value(mark)
    c.tap(one % 101, wait=1.2)
    c.look()
    c.step("a question about the cards")
    c.value("() => { if (gameViews.view && gameViews.view.closeReader) gameViews.view.closeReader(); }")     # the card that was shown large
    site.send(game, QUESTION % (31, "".join('<parameter name="cardId" value="%d"/>' % i for i in (101, 103, 105))))
    c.wait("the question", "() => String(ui.pendingDecisionId) === '31' || !!$('#statsDiv, .nt-can').length && /Choose a card to test/.test(document.body.textContent)")
    time.sleep(1)
    c.value(mark)
    c.look(one % 103, drawn=False)     # cards lie over each other, and pictures over a card's frame
    c.step("answer it")
    c.tap(one % 103)
    if answered(31, 2) is None:
        c.value(mark)
        c.tap("#Done")       # unless the player has it otherwise, the original table wants a last word
    c.look()
    c.check("the answer reaches the server", answered(31) == "103", site.answers)
    c.step("turned")
    sideways = c.device.get("sideways", False)
    c.turned(not sideways)
    c.look()
    c.step("a question in a window, turned")
    site.send(game, YES_NO % 32)
    c.wait("the question", "() => $('.ui-dialog button:visible, .nt-answer:visible, #smallDialog button:visible').filter((i, e) => /^\\s*Yes/.test(e.textContent)).length > 0")
    c.look(("button", "Yes"), ("button", "No"))
    c.step("answer it")
    c.tap(".ui-dialog button", "Yes")
    c.check("the answer reaches the server", answered(32) == "0", site.answers)
    c.look()
    c.step("turned back")
    c.turned(sideways)
    c.look()
    c.step("to the background and back")
    before = c.value("() => performance.now()")
    c.phone.away()
    time.sleep(2)
    site.send(game, site.perf.move(5))
    time.sleep(6)
    c.picture()
    c.phone.back()
    time.sleep(2)
    c.wait("the page after the pause", "() => !document.hidden")
    c.check("the page is the same one, not loaded again", c.value("() => performance.now()") > before)
    c.wait("what happened meanwhile", "() => !!document.body && $('#main .card').get().some((e) => $(e).data('card') && String($(e).data('card').cardId) === '1005')", 30)
    c.look()


def sign_in(c):
    c.step("open")
    c.open("index.html", "() => !!document.querySelector('#signInButton')")
    c.look("#signInButton", still=False)
    c.step("scroll")
    c.swipe()
    c.look(still=False)


def guest(c):
    c.step("open")
    c.open("guest.html", "() => $('#playNowPicker:visible').length > 0")
    c.look("#playNowButton", still=False)
    c.step("choose the Dark Side")
    c.tap("label", "Dark Side")
    c.check("it is chosen", c.value("() => $('input[name=side]:checked').val()") == "dark")
    c.look("#playNowButton", still=False)


CASUAL = "#create-unranked-table-button"
PLACES = {"hall": hall, "deck builder": deck_builder, "new table": lambda c: table(c, "new"), "original table": lambda c: table(c, "original"), "sign-in": sign_in, "guest": guest}


def run(phone, site, device, folder, only=()):
    c = Checks(phone, site, device, folder)
    c.place = "start"
    c.step("the browser's own greetings")     # tips of a new browser, which the first tap sends away
    c.open("guest.html", "() => $('#playNowPicker:visible').length > 0")
    c.find_corner()
    if device.get("sideways"):
        c.turned(True)
    c.picture()
    for name, part in PLACES.items():
        if only and name not in only:
            continue
        c.place = name
        try:
            part(c)
        except Exception as e:      # the other places are still worth a look
            c.check("the step can be done", False, "%s: %s" % (type(e).__name__, e))
            try:
                c.picture()
                phone.turn(bool(device.get("sideways")))
                phone.back()
            except Exception as more:
                print("        and no picture: %s" % str(more)[:300], flush=True)
    return c
