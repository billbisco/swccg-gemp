#!/usr/bin/env python3
"""Browser checks of what a player needs who uses only the keyboard, a screen reader, or sees little. Needs Python
Playwright with Chromium, and Pillow; no server.

    tools/access-check.py [folder for pictures [signin|hall|deck|classic|new|keys|small|director|zoom ...]]
    ENGINE=firefox tools/access-check.py "" keys zoom

On every screen of the main journeys it looks at
  names     what can be reached or pressed has a role and a name (Chromium's own accessibility tree), a page has a language;
  mouse     nothing can be pressed with a mouse only;
  edges     the border or the ground of a field, a list and a box to tick, and the sign on a button without words: 3 to 1;
  contrast  text against what is really behind it: 4.5 to 1, 3 to 1 where it is large (WCAG 2.2 AA);
  focus     every stop of the Tab key is seen: something changes where the keyboard is, and nothing lies over it.
And it goes through the journeys with keys alone: into each window, around in it, out of it, and back to where it was opened;
and with the mouse on a computer whose page is made two and four times as large.
With ENGINE=firefox or webkit it runs there; what only Chromium can tell (names, focus) is left out.
"""
# run-checks: parts signin hall deck classic new keys small director zoom
import importlib.util, io, os, re, sys
from PIL import Image, ImageChops
from check_browser import ENGINE, failed, launch, sync_playwright

HERE = os.path.dirname(os.path.abspath(__file__))
OUT, ONLY = sys.argv[1] if len(sys.argv) > 1 else None, sys.argv[2:]
FIREFOX, CHROMIUM = ENGINE == "firefox", ENGINE == "chromium"


def tool(name):
    argv, sys.argv = sys.argv, sys.argv[:1]
    spec = importlib.util.spec_from_file_location(name.replace("-", "_"), os.path.join(HERE, name + ".py"))
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    sys.argv = argv
    return module


phone, keys, replays, feedbacks = tool("hall-phone-check"), tool("hotkeys-check"), tool("replay-check"), tool("feedback-check")
h = phone.h
FAILED = []


def report(what, good, more=""):
    print(("ok    " if good else "WRONG ") + what + ("" if good else "   " + str(more)), flush=True)
    if not good:
        FAILED.append(what)
        failed(what)


SAY = r"""((e) => (e.id ? '#' + e.id : e.nodeName.toLowerCase() + (typeof e.className === 'string' && e.className.trim() ? '.' + e.className.trim().split(/\s+/).slice(0, 3).join('.') : '')) + ' "' + (e.textContent || e.value || '').trim().replace(/\s+/g, ' ').slice(0, 30) + '"')"""
SEEN = """const seen = (e) => { const r = e.getBoundingClientRect(), c = getComputedStyle(e); return r.width > 1 && r.height > 1 && r.bottom > 0 && r.right > 0 && r.top < innerHeight && r.left < innerWidth && c.visibility !== 'hidden' && !e.closest('[aria-hidden=true], [inert], .visually-hidden') && (() => { let o = e; while (o) { if (getComputedStyle(o).opacity === '0') return false; o = o.parentElement; } return true; })(); };
  const front = (e) => { const r = e.getBoundingClientRect(), at = document.elementFromPoint(Math.min(innerWidth - 1, Math.max(0, r.left + r.width / 2)), Math.min(innerHeight - 1, Math.max(0, r.top + r.height / 2))); return !!at && (e.contains(at) || at.contains(e)); };"""
MOUSE = "() => {" + SEEN + "const say = " + SAY + """;
  const own = 'a[href], button, input, select, textarea, summary, label, [tabindex], [role=button], [role=option], [role=menuitem], [contenteditable]', out = [];
  document.querySelectorAll('body *').forEach((e) => {
    if (getComputedStyle(e).cursor !== 'pointer' || e.parentElement && getComputedStyle(e.parentElement).cursor === 'pointer' && e.parentElement !== document.body) return;
    if (e.closest('.card') && window.GempHotkeys) return;    // on the original table: Tab, N and the arrow keys (hotkeyActions.js)
    if (!e.closest(own) && !e.querySelector(own) && seen(e) && front(e)) out.push(say(e));
  });
  return [...new Set(out)];
}"""
TEXTS = "() => {" + SEEN + "const say = " + SAY + """;
  const out = [], walk = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT), range = document.createRange();
  while (walk.nextNode()) {
    const e = walk.currentNode.parentElement;
    if (!walk.currentNode.nodeValue.trim() || !e || /SCRIPT|STYLE|OPTION/.test(e.nodeName) || e.closest('[disabled], [aria-disabled=true], .ui-state-disabled, option, svg') || !seen(e) || !front(e)) continue;
    range.selectNodeContents(walk.currentNode);
    const r = range.getClientRects()[0], c = getComputedStyle(e);
    if (!r || r.width < 3 || r.height < 5) continue;
    let opacity = 1, o = e;
    while (o) { opacity *= parseFloat(getComputedStyle(o).opacity); o = o.parentElement; }
    out.push({say: say(e), color: c.color, opacity: opacity, size: parseFloat(c.fontSize), bold: parseInt(c.fontWeight, 10) >= 700, box: [r.left, r.top, r.right, r.bottom], filter: !!e.closest('.custom-icon, .bigger-icon')});
  }
  document.querySelectorAll('input:not([type=checkbox]):not([type=radio]):not([type=hidden]):not([type=range]), select, textarea').forEach((e) => {
    if (e.disabled || !seen(e) || !front(e)) return;
    const r = e.getBoundingClientRect(), c = getComputedStyle(e), p = !e.value && e.placeholder ? getComputedStyle(e, '::placeholder') : c;
    out.push({say: say(e) + (p === c ? '' : ' (hint)'), color: p.color, opacity: 1, size: parseFloat(c.fontSize), bold: false, box: [r.left + 3, r.top + 3, r.right - 24, r.bottom - 3], filter: false});
  });
  return out;
}"""
HIDE = "* { color: transparent !important; -webkit-text-fill-color: transparent !important; text-shadow: none !important; caret-color: transparent !important; text-decoration-color: transparent !important; transition: none !important; animation: none !important; } ::placeholder { color: transparent !important; } select { background-image: none !important; }"


def light(rgb):
    part = [v / 255 / 12.92 if v / 255 <= 0.04045 else ((v / 255 + 0.055) / 1.055) ** 2.4 for v in rgb]
    return 0.2126 * part[0] + 0.7152 * part[1] + 0.0722 * part[2]


def picture_of(page, **more):
    return Image.open(io.BytesIO(page.screenshot(**more))).convert("RGB")


def contrast(page):
    # Playwright's WebKit draws a select box in the colours of Linux, whatever the page says; Safari has its own way, so nothing is learned here
    texts = page.evaluate(TEXTS if ENGINE != "webkit" else TEXTS.replace(", select, textarea", ", textarea"))
    style = page.add_style_tag(content=HIDE)
    page.wait_for_timeout(60)
    behind = picture_of(page, scale="css")
    style.evaluate("(e) => e.remove()")
    low = {}
    for t in texts:
        box = [max(0, int(t["box"][0])), max(0, int(t["box"][1])), min(behind.width, int(t["box"][2]) + 1), min(behind.height, int(t["box"][3]) + 1)]
        if box[2] - box[0] < 2 or box[3] - box[1] < 2:
            continue
        ground = behind.crop(box).resize((1, 1), Image.BOX).getpixel((0, 0))
        color = [float(v) for v in re.findall(r"[\d.]+", t["color"])]
        alpha = (color[3] if len(color) > 3 else 1) * t["opacity"]
        ink = [255] * 3 if t["filter"] else [c * alpha + g * (1 - alpha) for c, g in zip(color, ground)]
        a, b = sorted((light(ink), light(ground)))
        ratio, need = (b + 0.05) / (a + 0.05), 3 if t["size"] >= 24 or t["bold"] and t["size"] >= 18.66 else 4.5
        if ratio < need - 0.05:
            low[t["say"]] = "%s %.1f (%s on %s)" % (t["say"], ratio, tuple(round(v) for v in ink), ground)
    return list(low.values())


EDGES = "() => {" + SEEN + "const say = " + SAY + """;
  const out = [];
  document.querySelectorAll('input:not([type=hidden]):not([type=file]), select, textarea, button, a[href], summary, [role=button], .sp-button').forEach((e) => {
    if (e.disabled || e.matches(':focus') || e.closest('[disabled], [aria-disabled=true], .ui-state-disabled, .card, [data-card]') || !seen(e) || !front(e)) return;
    const r = e.getBoundingClientRect(), field = e.matches('input, select, textarea, .sp-button, .ui-slider-handle') && !/button|submit|range/.test(e.type);
    if (e.nodeName === 'IMG' && /swccg.com/.test(e.src) || /url\\(.?https?:.*swccg.com/.test(getComputedStyle(e).backgroundImage)) return;    // a picture the stand-in does not have
    const words = (e.innerText || '').trim() + (e.getAttribute('data-word') || ''), picture = e.querySelector('img');
    if (!field && (/[a-z0-9]/i.test(words) || picture && !picture.naturalWidth) || r.width < 8 || r.height < 8 || r.left < 5 || r.top < 5 || r.right > innerWidth - 5 || r.bottom > innerHeight - 5) return;
    out.push({say: say(e) + ' ' + (e.getAttribute('title') || e.getAttribute('aria-label') || e.name || ''), field: field, box: [Math.round(r.left), Math.round(r.top), Math.round(r.right), Math.round(r.bottom)]});
  });
  return out;
}"""


def ratio(one, two):
    a, b = sorted((light(one[:3]), light(two[:3])))
    return (b + 0.05) / (a + 0.05)


def edges(page):
    """A field is found by its border or its ground, a button without words by its sign (WCAG 2.2, 1.4.11)."""
    things = page.evaluate(EDGES)
    seen, low = picture_of(page, scale="css"), {}
    for t in things:
        x, y, right, bottom = t["box"]
        if t["field"]:
            # From outside to inside across each side, in three places; the least of the four sides counts
            across, down = [x + (right - x) * n // 4 for n in (1, 2, 3)], [y + (bottom - y) * n // 4 for n in (1, 2, 3)]
            sides = [[[(px, y + d) for d in range(-3, 5)] for px in across], [[(px, bottom - 1 - d) for d in range(-3, 5)] for px in across],
                     [[(x + d, py) for d in range(-3, 5)] for py in down], [[(right - 1 - d, py) for d in range(-3, 5)] for py in down]]
            best = min(max(max(ratio(seen.getpixel(line[0]), seen.getpixel(at)) for at in line[1:]) for line in side) for side in sides)
        else:
            inside = seen.crop((x + 3, y + 3, right - 3, bottom - 3))
            dots = sorted(light(c) for c in (inside.getpixel((n % inside.width, n // inside.width)) for n in range(inside.width * inside.height)))
            ground, few = dots[len(dots) // 2], max(1, len(dots) // 50)
            if not CHROMIUM:
                few = 1    # their thin signs have few dots of the full colour, and that colour is what counts
            best = max((dots[-few] + 0.05) / (ground + 0.05), (ground + 0.05) / (dots[few - 1] + 0.05))
        if best < 2.95:
            low[t["say"]] = "%s %.1f" % (t["say"], best)
    return list(low.values())


CONTROLS = {"button", "link", "textbox", "searchbox", "combobox", "listbox", "option", "checkbox", "radio", "slider", "spinbutton", "tab", "menuitem", "switch", "DisclosureTriangle", "dialog", "alertdialog", "image", "generic"}


def names(page):
    """What Chromium tells a screen reader: a control, a window or a picture without a name; a stop of the Tab key without a role."""
    if not CHROMIUM:
        return []
    cdp = page.context.new_cdp_session(page)
    wrong = []
    for node in cdp.send("Accessibility.getFullAXTree")["nodes"]:
        if node.get("ignored"):
            continue
        role, name = node.get("role", {}).get("value", ""), node.get("name", {}).get("value", "").strip()
        focusable = any(p["name"] == "focusable" and p["value"].get("value") for p in node.get("properties", []))
        if role not in CONTROLS or name and role != "generic" or role == "generic" and not focusable or role == "listbox" and not focusable:
            continue
        try:
            object = cdp.send("DOM.resolveNode", {"backendNodeId": node["backendDOMNodeId"]})["object"]["objectId"]
            say = cdp.send("Runtime.callFunctionOn", {"objectId": object, "functionDeclaration": "function () { if (this.nodeType !== 1) return ''; " + SEEN + " return seen(this) && (this.tabIndex >= 0 || this.nodeName === 'IMG' || !" + str(role == "generic").lower() + ") ? (" + SAY + ")(this) : ''; }", "returnByValue": True})["result"].get("value")
        except Exception:
            continue
        if say:
            wrong.append(role + " " + say)
    cdp.detach()
    return sorted(set(wrong))


WHERE = "() => {" + SEEN + "const say = " + SAY + """; let e = document.activeElement;
  if (!e || e === document.body) return null;
  if (e.nodeName === 'IFRAME') return {say: 'iframe', key: 'iframe', box: null, front: true};
  window.STOPS = window.STOPS || []; let n = STOPS.indexOf(e); if (n < 0) n = STOPS.push(e) - 1;
  const r = e.getBoundingClientRect();
  return {say: say(e), key: n, box: [r.left, r.top, r.width, r.height], front: r.width < 2 || front(e), inside: !!e.closest(window.INSIDE || 'body')};
}"""


def tab_through(page, most=90, inside=None, back=False):
    """Tab until the keyboard is where it was; what it passes, and which stops are not seen."""
    page.evaluate("(inside) => { window.STOPS = []; window.INSIDE = inside; }", inside)
    stops, unseen, left = [], [], []
    for _ in range(most):
        page.keyboard.press("Shift+Tab" if back else "Tab")
        page.wait_for_timeout(15)
        at = page.evaluate(WHERE)
        if at is None:
            if stops:
                break
            continue
        if any(s["key"] == at["key"] for s in stops):
            break
        stops.append(at)
        if inside and not at["inside"]:
            left.append(at["say"])
            break
        if at["box"] is None:
            continue
        x, y, w, hh = at["box"]
        view = page.viewport_size
        if w < 2 or hh < 2 or x + w <= 0 or y + hh <= 0 or x >= view["width"] or y >= view["height"]:
            unseen.append(at["say"] + " (off the screen)")
            continue
        if not at["front"] and "chatTalk" in at["say"] and page.locator(".ui-dialog:visible").count():
            continue    # a question's window can be moved and leaves the page in use: the chat may lie under it
        if not at["front"]:
            unseen.append(at["say"] + " (something lies over it)")
            continue
        clip = {"x": max(0, x - 6), "y": max(0, y - 6)}
        clip.update(width=max(1, min(view["width"], x + w + 6) - clip["x"]), height=max(1, min(view["height"], y + hh + 6) - clip["y"]))
        page.wait_for_timeout(120)
        on = picture_of(page, clip=clip, caret="hide")
        page.evaluate("() => { const e = document.activeElement, off = document.createElement('style'); off.id = 'nofocus'; window.FOCUSED = e; e.setAttribute('data-was', '1'); }")
        off = without_focus(page, clip)
        difference = ImageChops.difference(on, off).convert("L").point(lambda v: 255 if v > 40 else 0)
        changed = sum(1 for v in difference.tobytes() if v)
        if changed < min(24, 0.4 * (w + hh)):
            unseen.append(at["say"])
    return stops, unseen, left


def without_focus(page, clip):
    """The same place while the keyboard is nowhere, without the page's scripts hearing of it."""
    cdp = page.context.new_cdp_session(page)
    cdp.send("Emulation.setFocusEmulationEnabled", {"enabled": True})
    page.evaluate("""() => { window.QUIET = (e) => e.stopImmediatePropagation(); ['blur', 'focus', 'focusin', 'focusout', 'change'].forEach((n) => window.addEventListener(n, QUIET, true)); FOCUSED.blur(); }""")
    page.wait_for_timeout(120)
    off = picture_of(page, clip=clip, caret="hide")
    page.evaluate("""() => { FOCUSED.focus({preventScroll: true}); ['blur', 'focus', 'focusin', 'focusout', 'change'].forEach((n) => window.removeEventListener(n, QUIET, true)); }""")
    cdp.detach()
    return off


def screen(page, name, inside=None, most=90, focus=True, system=False):
    """All that is looked at on one screen. inside: the window that is open. system: the browser itself makes the text readable."""
    for route in getattr(page, "held", [])[:]:    # the hall waits for news; without an answer it would say that the server is gone
        page.held.remove(route)
        route.fulfill(body=re.sub("<table .*?</table>", "", page.answers.answer("GET", "/hall", {}, {})[1], flags=re.S), content_type="text/xml")
        page.wait_for_timeout(1500)    # a table that changed is lit for a moment
    page.wait_for_timeout(300)
    if OUT:
        os.makedirs(OUT, exist_ok=True)
        page.screenshot(path=os.path.join(OUT, name.replace(" ", "-").replace(":", "") + ".png"))
    page.set_default_timeout(40000)
    list_ = lambda what: "".join("\n          " + str(w) for w in what[:40])
    for what, wrong in (("names", names(page)), ("mouse", page.evaluate(MOUSE)), ("contrast", [] if system else contrast(page)), ("edges", [] if system else edges(page))):
        report("%s, %s" % (name, what), not wrong, list_(wrong))
    if focus and CHROMIUM:
        stops, unseen, left = tab_through(page, most, inside)
        report("%s, focus (%d stops)" % (name, len(stops)), stops and not unseen, list_(unseen) or "no stop")
        if inside:
            report("%s, Tab stays in the window" % name, not left, left)
        return stops


def server():
    s = phone.Full()
    s.tables, s.mine, s.library = phone.server().tables, phone.server().mine, phone.server().library
    return s


def signin(browser):
    s = server()
    s.failing = {"/deck/list": 401}
    page = h.open_page(browser, s, "index.html")
    screen(page, "sign in")
    h.close(page)
    page = h.open_page(browser, server(), "guest.html")
    screen(page, "guest page")
    h.close(page)


def hall(browser):
    s = server()
    page = h.open_page(browser, s, "hall.html")
    page.answers = s
    screen(page, "hall")
    for opener, name, window in (("#open-table-button", "hall play menu", ".play-flow"), ("#feedback-button", "hall feedback", ".ui-dialog:visible")):
        page.locator(opener).focus()
        page.keyboard.press("Enter")
        page.wait_for_timeout(500)
        screen(page, name, window.replace(":visible", ""))
        page.keyboard.press("Escape")
        page.wait_for_timeout(300)
        report(name + ", Escape goes back to where it was opened", page.evaluate("(o) => !!document.activeElement.closest(o)", opener), page.evaluate(WHERE))
    page.evaluate("() => { hall.playButton.click(); hall.playCasualChoice.click(); }")
    page.wait_for_timeout(500)
    screen(page, "hall create form", ".play-flow")
    page.locator("#create-table-popup .sp-button:visible").first.focus()
    page.keyboard.press("Enter")
    page.wait_for_timeout(300)
    screen(page, "hall format list", ".sp-popup", focus=False)
    page.keyboard.press("Escape")
    page.evaluate("() => $('.play-options-trigger:visible').click()")
    page.wait_for_timeout(300)
    screen(page, "hall game options", ".play-flow")
    page.evaluate("() => hall.closePlayOverlay()")
    page.evaluate("() => $('tr.tablet1 button:contains(Join)').click()")
    page.wait_for_timeout(500)
    screen(page, "hall join form", ".play-flow")
    page.evaluate("() => hall.closeJoinOverlay()")
    for where in ("events/calendar", "events/leagues", "events/championship", "account/overview", "account/history", "account/achievements", "info/stats", "help/howtoplay", "help/formats"):
        page.evaluate("(where) => { location.hash = '#' + where; }", where)
        page.wait_for_timeout(900)
        screen(page, "tab " + where, most=45)
    h.close(page)


def deck(browser):
    for layout in ("classic", "list"):
        with keys.Page(PLAYWRIGHT[0], "deckBuild.html?layout=" + layout, keys.Server()) as t:
            screen(t.page, "deck builder " + layout)
            for word in ("Deck list", "Sample decks", "Validate Deck", "Notes, earlier versions"):
                button = t.page.locator("#manageDecks button[title^='%s']" % word)
                if not button.count():
                    print("      no button", word)
                    continue
                button.focus()
                t.page.keyboard.press("Enter")
                t.page.wait_for_timeout(600)
                if t.page.locator(".ui-dialog:visible").count():
                    screen(t.page, "deck builder %s %s" % (layout, word), ".ui-dialog")
                    t.page.keyboard.press("Escape")
                    t.page.wait_for_timeout(300)
                    report("deck builder %s %s, Escape goes back to the button" % (layout, word), t.page.evaluate("(w) => (document.activeElement.getAttribute('title') || '').startsWith(w)", word), t.page.evaluate(WHERE))
                else:
                    print("      no window for", word)


def to(page, selector, most=160):
    """Goes with Tab to what the selector names. True when the keyboard is there. After the last stop Chromium begins again at
    the top; Firefox goes to its own buttons, from where a player comes back with Shift+Tab, and so does this."""
    for key in ("Tab", "Shift+Tab") if FIREFOX else ("Tab",):
        for _ in range(most):
            page.keyboard.press(key)
            page.wait_for_timeout(10)
            if page.evaluate("(s) => !!document.activeElement && $(document.activeElement).is(s)", selector):
                return True
    return False


def by_keys(browser):
    """The journeys, with keys alone."""
    s = server()
    s.failing = {"/deck/list": 401}
    page = h.open_page(browser, s, "index.html")
    report("keys: sign in", to(page, "#signInButton") and "/oidc/start" in page.evaluate("() => document.activeElement.href"))
    h.close(page)

    s = server()
    page = h.open_page(browser, s, "hall.html")
    sent = lambda path: [f for m, p, q, f in s.asked if m == "POST" and p == path]
    go = [to(page, "#open-table-button")]
    page.keyboard.press("Enter")
    page.wait_for_timeout(400)
    go.append(to(page, ".play-choice-button:contains(Casual)"))
    page.keyboard.press("Enter")
    page.wait_for_timeout(500)
    go.append(to(page, "#create-table-popup .sp-button"))
    page.keyboard.press("Enter")
    page.wait_for_timeout(300)
    page.keyboard.type("jawa")
    page.keyboard.press("Enter")
    page.wait_for_timeout(500)
    go.append(page.evaluate("() => !!document.activeElement.closest('#create-table-popup')"))
    go.append(to(page, ".play-submit-button"))
    page.keyboard.press("Enter")
    page.wait_for_timeout(500)
    report("keys: create a table, with a format from the list", all(go) and [f.get("format") for f in sent("/hall")] == ["jawa"], [go, sent("/hall")])
    page.evaluate("() => hall.closePlayOverlay()")
    page.wait_for_timeout(200)
    go = [to(page, "#hall-filter-text")]
    page.keyboard.type("learn")
    page.wait_for_timeout(500)
    go.append(to(page, "tr.tablet1 button:contains(Join)"))
    page.keyboard.press("Enter")
    page.wait_for_timeout(500)
    go.append(to(page, "#join-table-popup .sp-button"))
    go.append(to(page, "#join-table-popup button:contains(Join table)"))
    page.keyboard.press("Enter")
    page.wait_for_timeout(500)
    report("keys: find a table and join it", all(go) and len(sent("/hall/t1")) == 1, [go, s.asked[-3:]])
    h.close(page)

    server_ = feedbacks.Server()
    page = h.open_page(browser, server_, "hall.html")
    go = [to(page, "#feedback-button")]
    page.keyboard.press("Enter")
    page.wait_for_timeout(700)
    go.append(to(page, ".bug-report button:contains(Something is broken), .bug-report label:contains(Something is broken) input, .bug-report input"))
    page.keyboard.press("Enter")
    page.keyboard.press("Space")
    page.wait_for_timeout(400)
    go.append(to(page, "#feedbackNote"))
    page.keyboard.type("The clock is wrong")
    go.append(to(page, ".ui-dialog button:contains(Send)"))
    page.keyboard.press("Enter")
    page.wait_for_timeout(500)
    report("keys: send feedback", all(go) and "The clock is wrong" in str(server_.sent()[-1:]), [go, server_.sent()[-1:]])
    h.close(page)

    with keys.Page(PLAYWRIGHT[0], "deckBuild.html", keys.Server()) as t:
        go = [to(t.page, "#nameInput")]
        t.page.keyboard.type("luke")
        t.page.wait_for_timeout(700)
        go.append(to(t.page, "#collectionDiv .card"))
        t.page.keyboard.press("Enter")
        t.page.keyboard.press("Enter")
        t.page.wait_for_timeout(300)
        go.append(t.see("$('#deckDiv .card').length") == 2)
        go.append(to(t.page, "button[title='Save deck']"))
        t.page.keyboard.press("Enter")
        t.page.wait_for_timeout(500)
        report("keys: build a deck and save it", all(go) and any(p == "/deck" for p, f in t.server.sent) and not t.errors, [go, t.server.sent, t.errors])

    for view in ("original", "new"):
        card = ".card" if view == "original" else "#newTable [data-card]"
        with keys.Page(PLAYWRIGHT[0], "game.html?gameId=1&participantId=me&view=" + view, keys.Server([keys.select(5, 1, 1), keys.yes_no(6), keys.actions(7)])) as t:
            t.page.wait_for_timeout(700)
            said = [t.see("$('.onlySaid').text()")]
            go = [to(t.page, card)]
            name = t.see("document.activeElement.getAttribute('aria-label') + ' ' + document.activeElement.getAttribute('role')")
            t.page.keyboard.press("Enter")
            t.page.wait_for_timeout(300)
            if len(t.server.answers) == 0:
                go.append(to(t.page, "button:contains(Done)"))
                t.page.keyboard.press("Enter")
            t.page.wait_for_timeout(700)
            said.append(t.see("$('.onlySaid').text()"))
            go.append(to(t.page, "button:contains(No)"))
            t.page.keyboard.press("Enter")
            t.page.wait_for_timeout(700)
            go.append(to(t.page, "button:contains(Pass)"))
            t.page.keyboard.press("Enter")
            t.page.wait_for_timeout(300)
            report("keys: play, %s table: a card, Yes or No, Pass" % view, all(go) and [a.split(":")[0] for a in t.server.answers] == ["5", "6", "7"], [go, t.server.answers])
            report("a screen reader hears each question, and a card has a name, %s table" % view, said == ["Choose cards", "Draw destiny?"] and "button" in name, [said, name])
            if view == "original":
                t.page.evaluate("() => document.activeElement.blur()")
                to(t.page, card)
                first = t.see("$(document.activeElement).data('card').cardId")
                t.page.keyboard.press("ArrowRight")
                report("keys: the arrow keys go from card to card, original table", t.see("$(document.activeElement).data('card') && $(document.activeElement).data('card').cardId") not in (None, first))

    for view in ("original", "new"):
        with replays.Page(PLAYWRIGHT[0], REPLAY, view) as t:
            t.page.wait_for_timeout(600)
            before = t.at()
            go = [to(t.page, "#nextButton, #stepButton, .rp-main button:not([disabled])")]
            screen(t.page, "replay, %s table" % view)
            t.page.evaluate("() => document.activeElement.blur()")
            go.append(to(t.page, "#replayButton"))
            t.page.keyboard.press("Enter")
            t.page.wait_for_timeout(1200)
            report("keys: play a replay, %s table" % view, all(go) and t.at() != before and not t.errors, [go, before, t.at(), t.errors])


PLAYWRIGHT = []
REPLAY = '<gameReplay><ge type="P" allParticipantIds="you,me" participantId="me"/>' + "".join(
    '<ge type="PCIP" blueprintId="1_%d" cardId="%d" participantId="me" zoneOwnerId="me" zone="HAND" locationIndex="0" horizontal="false" phase="Deploy"/><ge type="M" message="me draws card %d"/>' % (20 + n, 20 + n, n) for n in range(8)) + "</gameReplay>"


def cards_in_a_window(number):
    many = keys.many
    return '<ge type="D" id="%d" participantId="me" decisionType="ARBITRARY_CARDS" text="Choose a starting location">' % number + many("cardId", ["temp%d" % n for n in range(4)]) + many("blueprintId", ["1_%d" % (120 + n) for n in range(4)]) \
        + many("horizontal", ["true"] * 4) + many("selectable", ["true"] * 4) + many("testingText", ["null"] * 4) + many("backSideTestingText", ["null"] * 4) + many("min", [1]) + many("max", [1]) + "</ge>"


def table(browser, view):
    many = keys.many
    several = cards_in_a_window(8)
    number = '<ge type="D" id="9" participantId="me" decisionType="INTEGER" text="How much Force?">' + many("min", [0]) + many("max", [5]) + many("defaultValue", [1]) + "</ge>"
    for name, question in (("action", keys.actions(5)), ("selection", keys.select(6, 1, 3)), ("yes or no", keys.yes_no(7)), ("cards in a window", several), ("number", number)):
        with keys.Page(PLAYWRIGHT[0], "game.html?gameId=1&participantId=me&view=" + view, keys.Server([question, keys.actions(9)])) as t:
            t.page.wait_for_timeout(700)
            screen(t.page, "%s table, %s" % (view, name))
            if name == "action" and view == "new":
                for what in ("menu", "help"):
                    t.page.evaluate("(w) => document.querySelector('#newTable [data-tool=' + w + ']').click()", what)
                    screen(t.page, "%s table, %s" % (view, what))
            if name == "action" and view == "original":
                t.page.evaluate("() => $('#bottomLeftTabs a[href=\"#settingsBox\"]').click()")
                screen(t.page, "original table, settings")
            if name == "action":
                t.page.evaluate("() => ui.displayCardInfo($('.card:cardId(11)').data('card'))")
                screen(t.page, "%s table, details of a card" % view, ".ui-dialog")


def small(browser):
    """A page of 320 pixels, which is also 1280 at 400 percent: nothing is to be moved sideways. Twice as large words. The
    colors of the system, and no movement, for those who asked their system for it."""
    for url in ("hall.html", "deckBuild.html", "merchant.html", "guest.html", "index.html"):
        s = server()
        s.failing = {"/deck/list": 401} if url == "index.html" else {}
        page = h.open_page(browser, s, url, 320, 640, phone=True)
        page.wait_for_timeout(500)
        wide = page.evaluate("() => Math.max(document.scrollingElement.scrollWidth, innerWidth)")
        report("320 wide: " + url, wide <= 320, wide)
        h.close(page)
    s = server()
    page = h.open_page(browser, s, "hall.html")
    page.answers = s
    page.emulate_media(forced_colors="active", reduced_motion="reduce")
    page.evaluate("() => hall.playButton.click()")
    screen(page, "colors of the system, play menu", ".play-flow", system=True)
    page.evaluate("() => hall.closePlayOverlay()")
    screen(page, "colors of the system, hall", system=True)
    moving = page.evaluate("() => document.getAnimations().filter((a) => a.playState === 'running').map((a) => a.animationName || a.transitionProperty)")
    report("nothing moves by itself for who asked for that, hall", not moving, moving)
    h.close(page)


def director(browser):
    """The page of a league's director. The page is long: its parts are looked at from the top to the end."""
    s = server()
    s.director = True
    page = h.open_page(browser, s, "includes/league-director.html?event=2")
    screen(page, "director", most=30)
    for n in range(2, 5):
        page.evaluate("() => { scrollBy(0, innerHeight - 60); document.activeElement.blur(); }")
        screen(page, "director %d" % n, focus=False)
    page.locator(".league-roster button", has_text="Link account").click()
    page.wait_for_timeout(800)
    screen(page, "director, a seat", focus=False)
    h.close(page)


LARGER = ((200, 640, 450), (400, 320, 256))
IN_SIGHT = """(s) => { const e = [...document.querySelectorAll(s)].filter((e) => e.offsetWidth && getComputedStyle(e).visibility !== 'hidden').pop(); if (!e) return false;
  const r = e.getBoundingClientRect(), at = document.elementFromPoint(r.left + r.width / 2, r.top + r.height / 2); return r.top >= 0 && r.left >= 0 && r.right <= innerWidth + 1 && r.bottom <= innerHeight + 1 && !!at && (e.contains(at) || at.contains(e)); }"""


def zoom(browser):
    """A computer with a mouse whose page is made two and four times as large: from the hall to a move, the deck builder, both tables."""
    def shot(page, name):
        if OUT:
            os.makedirs(OUT, exist_ok=True)
            page.screenshot(path=os.path.join(OUT, name + ".png"))

    fits = lambda page: page.evaluate("() => document.scrollingElement.scrollWidth <= innerWidth")
    big = {"screen": {"width": 1280, "height": 900}}
    for percent, width, height in LARGER:
        name, s = "zoom %d%%" % percent, server()
        page = h.open_page(browser, s, "hall.html", width, height, zoomed=True)
        page.set_default_timeout(6000)
        shot(page, "zoom-%d-hall" % percent)
        report(name + ", hall: nothing moves sideways", fits(page))
        wheel = "() => { const e = document.querySelector('tr.tablet3'); e.scrollIntoView({block: 'center'}); const r = e.getBoundingClientRect(); return Math.min(r.bottom, innerHeight - 60) - Math.max(r.top, 0); }"
        report(name + ", hall: the tables can be scrolled to", page.evaluate(wheel) >= 40, page.evaluate(wheel))
        page.locator("#open-table-button").click()
        page.locator("#create-table-popup").get_by_text("Open Casual Table").first.click()
        page.wait_for_timeout(500)
        shot(page, "zoom-%d-create" % percent)
        page.locator("#create-table-popup .sp-button:visible").first.click()
        page.locator(".sp-search").fill("jawa")
        page.locator(".sp-option", has_text="Jawa").first.click()
        page.wait_for_timeout(400)
        page.locator("#create-table-popup .play-submit-button:visible").first.click()
        page.wait_for_timeout(400)
        made = [f.get("format") for m, p, q, f in s.asked if m == "POST" and p == "/hall"]
        report(name + ", hall: a table is created with the mouse", made == ["jawa"], made)
        page.evaluate("() => hall.closePlayOverlay()")
        page.locator("tr.tablet1 button", has_text="Join").first.click()
        page.wait_for_timeout(400)
        page.locator("#join-table-popup .play-submit-button").click()
        page.wait_for_timeout(400)
        report(name + ", hall: a table is joined with the mouse", any(m == "POST" and p == "/hall/t1" for m, p, q, f in s.asked), s.asked[-3:])
        h.close(page)

        with keys.Page(PLAYWRIGHT[0], "deckBuild.html", keys.Server(), size=(width, height), **big) as t:
            t.page.set_default_timeout(6000)
            shot(t.page, "zoom-%d-deck" % percent)
            report(name + ", deck builder: nothing moves sideways", fits(t.page))
            tab = lambda word: t.page.locator("#deckTabs button", has_text=word).click(timeout=2000)
            try:
                tab("Cards")
                t.page.wait_for_timeout(300)
                shot(t.page, "zoom-%d-deck-cards" % percent)
                t.page.locator("#collectionDiv .card").first.click()
                t.page.wait_for_timeout(200)
                tab("Deck")
                t.page.locator("button[title='Save deck']").click()
                t.page.wait_for_timeout(500)
                good = t.see("$('#deckDiv .card').length") == 1 and any(p == "/deck" for p, f in t.server.sent) and not t.errors
            except Exception as e:
                good = str(e)[:200]
            report(name + ", deck builder: a card is added and the deck saved with the mouse", good is True, [good, t.server.sent, t.errors])
            report(name + ", deck builder: the page's links are there", t.page.locator(".page-hall-links a:visible").count() >= 3)

        for view in ("original", "new"):
            with keys.Page(PLAYWRIGHT[0], "game.html?gameId=1&participantId=me&view=" + view, keys.Server([keys.select(5, 1, 1), keys.yes_no(6), keys.actions(7)]), size=(width, height), **big) as t:
                t.page.set_default_timeout(6000)
                t.page.wait_for_timeout(700)
                asks, seen = ("#main > .nt-question" if view == "new" else "#main > .ui-widget-content"), []
                try:
                    seen.append(t.page.evaluate(IN_SIGHT, asks))
                    if view == "new" and not t.page.locator("#newTable .nt-hand [data-card]:visible").count():
                        t.page.locator("#newTable [data-tool=hand]").click()
                    shot(t.page, "zoom-%d-%s-choose" % (percent, view))
                    t.page.locator("#newTable .nt-hand [data-card].nt-can, #newTable .nt-hand .nt-can" if view == "new" else ".card:visible .actionArea").first.click()
                    t.page.wait_for_timeout(300)
                    if not t.server.answers:
                        t.page.locator("button:visible", has_text="Done").first.click()
                    t.page.wait_for_timeout(700)
                    shot(t.page, "zoom-%d-%s-yesno" % (percent, view))
                    seen.append(t.page.evaluate(IN_SIGHT, ".ui-dialog-content button"))
                    t.page.locator("button:visible", has_text=re.compile("^No$")).first.click()
                    t.page.wait_for_timeout(700)
                    shot(t.page, "zoom-%d-%s-pass" % (percent, view))
                    seen.append(t.page.evaluate(IN_SIGHT, ".alertButtons button"))
                    t.page.locator("button:visible", has_text="Pass").first.click()
                    t.page.wait_for_timeout(300)
                except Exception as e:
                    seen.append(str(e)[:300])
                report(name + ", %s table: a card, No and Pass with the mouse" % view, [a.split(":")[0] for a in t.server.answers] == ["5", "6", "7"] and not t.errors, [t.server.answers, seen, t.errors])
                report(name + ", %s table: each question comes into sight by itself" % view, seen == [True] * 3, seen)
            with keys.Page(PLAYWRIGHT[0], "game.html?gameId=1&participantId=me&view=" + view, keys.Server([cards_in_a_window(8)]), size=(width, height), **big) as t:
                t.page.set_default_timeout(6000)
                t.page.wait_for_timeout(900)
                shot(t.page, "zoom-%d-%s-window" % (percent, view))
                try:
                    t.page.locator(".ui-dialog .card:visible .actionArea").nth(3).click()
                    t.page.wait_for_timeout(300)
                    if not t.server.answers:
                        t.page.locator(".ui-dialog button:visible", has_text="Done").first.click()
                    t.page.wait_for_timeout(300)
                    good = t.server.answers == ["8:temp3"]
                except Exception as e:
                    good = str(e)[:300]
                report(name + ", %s table: a card is chosen in a window of cards" % view, good is True and not t.errors, [good, t.server.answers, t.errors])

    # The page is made larger, and small again, while a deck is open: the player is offered the layout for it
    with keys.Page(PLAYWRIGHT[0], "deckBuild.html", keys.Server(), **big) as t:
        t.page.locator("#collectionDiv .card").first.click()
        # Playwright changes the screen with the window; a computer's stays
        t.context.add_init_script("Object.defineProperty(screen, 'width', {value: 1280}); Object.defineProperty(screen, 'height', {value: 900});")
        said = [t.page.locator("#deckOffer").count()]
        for size in ((640, 450), (1280, 860)):
            t.page.set_viewport_size({"width": size[0], "height": size[1]})
            t.page.wait_for_timeout(500)
            said.append(t.page.locator("#deckOffer button").count())
            t.page.locator("#deckOffer button").click()
            t.page.wait_for_timeout(2500)
            said.append([t.see("$('#deckDiv .card').length"), t.page.locator("#deckTabs").count(), t.page.locator("#deckOffer").count()])
        report("deck builder: in a window that became narrow, and wide again, the layout for it is offered and the deck stays", said == [0, 1, [1, 1, 0], 1, [1, 0, 0]] and not t.errors, [said, t.errors])


def main():
    with sync_playwright() as playwright:
        PLAYWRIGHT.append(playwright)
        browser = launch(playwright)
        for name, part in (("signin", signin), ("hall", hall), ("deck", deck), ("classic", lambda b: table(b, "original")), ("new", lambda b: table(b, "new")), ("keys", by_keys), ("small", small), ("director", director), ("zoom", zoom)):
            if not ONLY or name in ONLY:
                part(browser)
        browser.close()
    print("all right" if not FAILED else "%d wrong" % len(FAILED))
    return 1 if FAILED else 0


if __name__ == "__main__":
    sys.exit(main())
