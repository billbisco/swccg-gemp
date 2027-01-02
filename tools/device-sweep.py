#!/usr/bin/env python3
"""Looks at every page in every state on every device of devices.json, and says what a person would call a fault. Needs Python
Playwright with its browsers, and Pillow for the pictures; no server. docs/devices.md explains the devices, the rules and how to add a state.

    tools/device-sweep.py --tier 1 --out folder            the devices that matter most
    tools/device-sweep.py --device iphone-17 --page hall   one device (or a group: phone, tablet, ...), pages whose name has "hall" in it
    tools/device-sweep.py --widths --page guest            every width from 320 to 2560 in a window of a computer
    tools/device-sweep.py --tier 1 --engine both           each device in its own engine, and in Chromium too (as GitHub does)
    tools/device-sweep.py --shard 2/6 --json part2.json    a part of the work; then --merge part*.json --out folder
    tools/device-sweep.py --site --page wiki --out folder  live public pages (device-sites.json): only read, one at a time, slowly
    tools/device-sweep.py --self-test                      plants a fault for every rule and proves that each is caught

Known faults are in device-known.json. A new fault fails the run; so does a known one that is gone: take it out of the file.
The folder gets index.html with all pictures side by side, found.json and faults.txt.
"""
import argparse, html, io, json, os, re, sys, time
from playwright.sync_api import sync_playwright

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from device_rules import DEVICES, RULES

SITES = os.path.join(HERE, "device-sites.json")
KNOWN = os.path.join(HERE, "device-known.json")
FIELDS = """() => [...document.querySelectorAll('input:not([type=hidden]):not([type=checkbox]):not([type=radio]):not([type=range]):not([type=button]):not([type=submit]):not([type=file]), textarea')].filter((e) => {
  const r = e.getBoundingClientRect(); if (e.disabled || e.readOnly || r.width < 20 || r.height < 8) return false;
  e.scrollIntoView({block: 'center'}); const q = e.getBoundingClientRect(), hit = document.elementFromPoint(q.left + q.width / 2, q.top + q.height / 2); return hit === e; })"""
NAME = "(e) => e.id && !/\\d{2}/.test(e.id) ? '#' + e.id : e.nodeName.toLowerCase() + [...e.classList].slice(0, 2).map((c) => '.' + c).join('')"
IN_SIGHT = """(e) => { const hit = () => { const r = e.getBoundingClientRect(), top = Math.max(0, r.top), bottom = Math.min(innerHeight, r.bottom); return bottom - top < Math.min(30, r.height - 2) ? null : document.elementFromPoint(r.left + r.width / 2, (top + bottom) / 2); };
  e.scrollIntoView({block: 'nearest'}); let h = hit(); if (!h || h !== e) { e.scrollIntoView({block: 'center'}); h = hit(); }
  if (h === e) return null;
  return h ? 'the field is covered by ' + (h.id ? '#' + h.id : h.nodeName.toLowerCase() + [...h.classList].map((c) => '.' + c).join('')) : 'the field lies at ' + Math.round(e.getBoundingClientRect().top) + ' in the ' + innerHeight + ' px that are left, and nothing scrolls'; }"""
# What must still be there after turning the device and back: the window that was open and what was typed
STATE = """() => { const shown = (e) => { const r = e.getBoundingClientRect(); return r.width > 2 && r.height > 2 && getComputedStyle(e).visibility === 'visible'; };
  return {windows: [...document.querySelectorAll('.ui-dialog, [role=dialog], [aria-modal=true]')].filter(shown).map((e) => e.id || [...e.classList].filter((c) => !/^ui-/.test(c)).slice(0, 2).join('.') || 'window'),
          typed: [...document.querySelectorAll('[data-typed]')].map((e) => e.value), wide: document.scrollingElement.scrollWidth - innerWidth}; }"""


class Sweep:
    def __init__(self, options):
        self.options, self.found, self.visited, self.pictures = options, [], [], []

    def fault(self, visit, rule, element, more, text="", box=None, **extra):
        self.found.append({**visit, "rule": rule, "element": element, "text": text, "more": more, "box": box, **extra})

    # ---------------------------------------------------------------- one state on one device

    def area(self, page, state):
        """What the page is there for, as the rule main-area wants it: a selector, or (name, script that gives left, top, width, height)."""
        area = state[2].get("area")
        return area and ({"name": area, "selector": area} if isinstance(area, str) else {"name": area[0], "box": page.evaluate("() => (%s)" % area[1])})

    def look(self, page, device, visit, state, sideways):
        width, height, insets, tall = page.shape
        about = {"touch": device["touch"], "ios": device["touch"] and device["mobile"] and device["engine"] == "webkit", "width": width if device["mobile"] else 0,
                 "insets": insets, "tall": 0 if sideways else tall, "main": state[2].get("main"), "area": self.area(page, state)}
        picture = self.picture(page, visit)
        found = page.evaluate(RULES, about)
        if not any(f["rule"] == "not-fitted" for f in found):
            # the words further down on a long page
            for n in range(1, 4):
                if not page.evaluate("() => { const e = document.scrollingElement, was = e.scrollTop; e.scrollTop += innerHeight - 60; return e.scrollTop > was + 20; }"):
                    break
                names = {(f["rule"], f["element"]) for f in found}
                found += [{**f, "below": n} for f in page.evaluate(RULES, {**about, "main": None, "area": None, "only": ["overlap", "small-text", "sticks-out"]}) if (f["rule"], f["element"]) not in names]
            page.evaluate("() => { document.scrollingElement.scrollTop = 0; }")
        for f in found:
            self.fault(visit, f.pop("rule"), f.pop("element"), f.pop("more"), picture=picture, **f)
        for error in dict.fromkeys(page.errors):
            self.fault(visit, "script-error", re.sub(r"\d+", "0", error)[:90], error)
        page.errors.clear()
        if device["mobile"] and not self.options.site and not any(f["rule"] == "not-fitted" for f in self.found[-len(found):] if found):
            if device["engine"] != "webkit":    # by the device, also when Chromium plays an iPhone
                self.keyboard(page, device, visit)
            if not sideways and device["turn"]:
                self.turn(page, device, visit)

    def keyboard(self, page, device, visit):
        """The keyboard on the screen takes nearly half of it. Firefox and Samsung's browser make the page lower then; Safari and Chrome lay the
        keyboard over it and move the page, whatever it says, so an iPhone or iPad is not asked."""
        width, height = page.shape[:2]
        fields = page.evaluate_handle(FIELDS)
        count = fields.evaluate("(l) => l.length")
        for n in sorted({0, count - 1} if count else ()):
            field = fields.evaluate_handle("(l, n) => l[n]", n).as_element()
            page.set_viewport_size({"width": width, "height": round(height * .55)})
            page.wait_for_timeout(120)
            if field.evaluate("(e) => e.isConnected"):
                trouble = field.evaluate(IN_SIGHT)
                if trouble:
                    self.fault(visit, "keyboard", field.evaluate(NAME), "with the keyboard open " + trouble)
            page.set_viewport_size({"width": width, "height": height})
            page.wait_for_timeout(120)

    def turn(self, page, device, visit):
        import device_pages
        width, height, insets, tall = page.shape
        typed = page.evaluate("(l) => (%s)().slice(0, 1).map((e) => { const was = e.value; e.dataset.typed = '1'; e.dataset.was = was; if (!was) e.value = /number|date|time/.test(e.type) ? '' : 'Abc'; return 1; }).length" % FIELDS, None)
        before = page.evaluate(STATE)
        other = device_pages.shape(device, True, bool(insets))
        page.set_viewport_size({"width": other[0], "height": other[1]})
        page.wait_for_timeout(350)
        over = page.evaluate(STATE)
        page.set_viewport_size({"width": width, "height": height})
        page.wait_for_timeout(350)
        after = page.evaluate(STATE)
        if typed:
            page.evaluate("() => document.querySelectorAll('[data-typed]').forEach((e) => { e.value = e.dataset.was; delete e.dataset.typed; delete e.dataset.was; })")
        for when, now in (("turned", over), ("turned back", after)):
            if now["typed"] != before["typed"]:
                self.fault(visit, "turn", "typed text", "what was typed is gone when the device is " + when)
            gone = [w for w in before["windows"] if w not in now["windows"]]
            if gone:
                self.fault(visit, "turn", gone[0], "the window is gone when the device is " + when)
        if after["wide"] > max(2, before["wide"] + 2):
            self.fault(visit, "turn", "body", "turned back, the page is %d px wider than the screen" % after["wide"])
        page.errors.clear()

    def picture(self, page, visit):
        if not self.options.out or self.options.pictures == "none":
            return None
        from PIL import Image
        name = re.sub(r"[^a-z0-9]+", "-", " ".join((visit["page"], visit["flow"], visit["state"], visit["device"], visit["way"], visit.get("engine", ""))).lower()).strip("-") + ".webp"
        try:
            image = Image.open(io.BytesIO(page.screenshot(scale="css", timeout=15000))).convert("RGB")
        except Exception as e:
            print("   no picture of %s: %s" % (name, str(e).splitlines()[0]), flush=True)
            return None
        size = image.size
        image.thumbnail((520, 700) if size[0] > size[1] else (360, 640))
        os.makedirs(os.path.join(self.options.out, "pictures"), exist_ok=True)
        image.save(os.path.join(self.options.out, "pictures", name), "WEBP", quality=55)
        self.pictures.append({**visit, "file": name, "size": size})
        return name

    # ---------------------------------------------------------------- everything

    def flow(self, browser, engine, device, sideways, page_name, flow):
        import device_pages
        visit = {"page": page_name, "flow": flow.name, "state": flow.states[0][0], "device": device["id"], "way": "sideways" if sideways else "upright", "engine": engine}
        page = None
        try:
            page = device_pages.open_page(browser, engine, device, sideways, flow)
            for state in flow.states:
                visit = {**visit, "state": state[0]}
                if state[1]:
                    try:
                        if callable(state[1]):
                            state[1](page)
                        else:
                            page.evaluate("() => { %s }" % state[1])
                    except Exception as e:
                        self.fault(visit, "not-reached", state[0], "this state could not be reached: " + str(e).splitlines()[0][:160])
                        continue
                page.wait_for_timeout(state[2].get("wait", 350))
                self.visited.append(visit)
                self.look(page, device, visit, state, sideways)
        except Exception as e:
            self.fault(visit, "not-reached", flow.name, "the page could not be opened or looked at: " + str(e).splitlines()[0][:160])
        finally:
            if page:
                device_pages.close(page)

    def run(self, playwright):
        import device_pages
        o, all_pages = self.options, device_pages.pages()
        chosen = [p for p in all_pages if not o.page or any(p == q or q in p for q in o.page)]
        devices = [d for d in DEVICES if (not o.tier or d["tier"] <= o.tier) and (not o.device or d["id"] in o.device or d["group"] in o.device)]
        engines = lambda d: sorted({d["engine"], "chromium"}) if o.engine == "both" else [o.engine or d["engine"]]
        work = [(engine, d, way, p, f) for d in devices for engine in engines(d) for way in ((False, True) if d["turn"] and not o.upright else (False,)) for p in chosen for f in all_pages[p] if not o.state or any(s in f.name for s in o.state)]
        work.sort(key=lambda w: w[0])    # one browser at a time; and every shard gets a bit of everything
        if o.shard:
            i, n = map(int, o.shard.split("/"))
            work = work[i - 1::n]
        started, browser, running = time.time(), None, None
        for n, (engine, device, sideways, page_name, flow) in enumerate(work):
            if running != engine or n % 60 == 0:
                if browser:
                    browser.close()
                browser, running = getattr(playwright, engine).launch(args=["--font-render-hinting=none"] if engine == "chromium" else []), engine
            before = len(self.found)
            self.flow(browser, engine, device, sideways, page_name, flow)
            if not o.quiet:
                print("%4d/%d  %5.0fs  %-28s %-18s %-9s %-16s %s" % (n + 1, len(work), time.time() - started, page_name, flow.name, "sideways" if sideways else "", device["id"], len(self.found) - before or ""), flush=True)
        if browser:
            browser.close()

    # ---------------------------------------------------------------- live pages

    def site(self, playwright):
        """Public pages by their address. Nothing is pressed, typed or sent: a request that is not a plain reading one is stopped. Each page is
        loaded once for a device, and turned. A site that says no (403, 429, 5xx) is left alone for the rest of the run. The rules about 100vh and
        the notch need our own copy of a style, so they do not count here."""
        import device_pages
        o = self.options
        plan = json.load(open(SITES if o.site is True else o.site, encoding="utf-8"))
        chosen = [p for p in plan["pages"] if not o.page or any(q in p["page"] for q in o.page)]
        devices = [d for d in DEVICES if (not o.tier or d["tier"] <= o.tier) and (not o.device or d["id"] in o.device or d["group"] in o.device)]
        shut, loaded = set(), 0
        for device in sorted(devices, key=lambda d: o.engine or d["engine"]):
            engine = o.engine or device["engine"]
            browser = getattr(playwright, engine).launch(args=["--font-render-hinting=none"] if engine == "chromium" else [])
            like = playwright.devices.get(device.get("playwright"), {}).get("user_agent")
            if not like:
                blank = browser.new_page()
                like = blank.evaluate("navigator.userAgent").replace("HeadlessChrome", "Chrome")
                blank.close()
            for p in chosen:
                host = re.sub(r"^\w+://([^/]+).*", r"\1", p["url"])
                visit = {"page": p["page"], "flow": "live", "state": "live", "device": device["id"], "way": "upright", "engine": engine}
                if host in shut:
                    continue
                if loaded:
                    time.sleep(max(3, plan.get("pause", 6)))
                loaded += 1
                width, height, _, _ = device_pages.shape(device, False, False)
                more = {"viewport": {"width": width, "height": height}, "screen": dict(zip(("width", "height"), device["screen"])), "device_scale_factor": min(2, device["scale"]), "has_touch": device["touch"],
                        "reduced_motion": "reduce", "user_agent": like + " swccg-device-sweep", "service_workers": "block"}
                if device["mobile"] and engine != "firefox":
                    more["is_mobile"] = True
                page = browser.new_page(**more)
                page.errors, before = [], len(self.found)
                page.on("pageerror", lambda e: page.errors.append(str(e)[:200]))
                page.on("dialog", lambda d: d.dismiss())
                page.route("**/*", lambda route: route.continue_() if route.request.method in ("GET", "HEAD") else route.abort())
                try:
                    status = page.goto(p["url"], wait_until="load", timeout=45000).status
                    if status >= 400:
                        if status in (403, 429) or status >= 500:
                            shut.add(host)
                        raise RuntimeError("the site answers %d" % status)
                    page.wait_for_timeout(1500)
                    for sideways in (False, True) if device["turn"] and not o.upright else (False,):
                        wide, high, _, _ = device_pages.shape(device, sideways, False)
                        if sideways:
                            page.set_viewport_size({"width": wide, "height": high})
                            page.wait_for_timeout(600)
                        page.shape, visit = (wide, high, {}, 0), {**visit, "way": "sideways" if sideways else "upright"}
                        self.visited.append(visit)
                        self.look(page, device, visit, ("live", None, p), sideways)
                except Exception as e:
                    self.fault(visit, "not-reached", p["page"], "the page could not be opened or looked at: " + str(e).splitlines()[0][:160])
                finally:
                    page.close()
                print("%-24s %-18s %s" % (p["page"], device["id"], len(self.found) - before or ""), flush=True)
            browser.close()

    # ---------------------------------------------------------------- every width

    def widths(self, playwright):
        """A window of a computer that is made wider bit by bit; where a rule starts or stops to complain it is looked at more closely."""
        import device_pages
        o, all_pages = self.options, device_pages.pages()
        only = ["sideways", "out-of-reach", "covered", "overlap", "window", "window-close", "sticks-out", "main-action", "main-area"]
        steps = list(range(320, 1000, 40)) + list(range(1000, 1600, 100)) + list(range(1600, 2561, 160))
        desk = {"id": "window", "name": "A window", "width": 1280, "height": 800, "screen": [2560, 1440], "scale": 1, "touch": False, "mobile": False, "engine": o.engine or "chromium", "turn": False}
        browser = getattr(playwright, desk["engine"]).launch(args=["--font-render-hinting=none"] if desk["engine"] == "chromium" else [])
        work = [(p, f) for p in all_pages if not o.page or any(q in p for q in o.page) for f in all_pages[p]]
        if o.shard:
            i, n = map(int, o.shard.split("/"))
            work = work[i - 1::n]
        for page_name, flow in work:
            ranges = {}

            def at(width):
                """What is wrong at this width, state by state: a page that chose its layout for the width, not one that was dragged there."""
                seen, page = {}, None
                try:
                    page = device_pages.open_page(browser, desk["engine"], desk, False, flow, width)
                    for state in flow.states:
                        if state[1]:
                            try:
                                state[1](page) if callable(state[1]) else page.evaluate("() => { %s }" % state[1])
                            except Exception:
                                continue
                        page.wait_for_timeout(state[2].get("wait", 250))
                        for f in page.evaluate(RULES, {"touch": False, "width": 0, "only": only, "main": state[2].get("main"), "area": self.area(page, state)}):
                            seen.setdefault((state[0], f["rule"], f["element"]), f)
                except Exception as e:
                    print("   %s at %d: %s" % (page_name, width, str(e).splitlines()[0][:120]), flush=True)
                finally:
                    if page:
                        device_pages.close(page)
                return seen

            looked = {w: at(w) for w in steps}
            for low, high in zip(steps, steps[1:]):    # the edges, to 10 px
                while high - low > 10 and set(looked[low]) != set(looked[high]):
                    middle = (low + high) // 2
                    looked[middle] = at(middle)
                    if set(looked[middle]) == set(looked[low]):
                        low = middle
                    else:
                        high = middle
            order = sorted(looked)
            for key in {k for seen in looked.values() for k in seen}:
                run = []
                for w in order + [None]:
                    if w is not None and key in looked[w]:
                        run.append(w)
                    elif run:
                        ranges.setdefault(key, []).append((run[0], run[-1]))
                        run = []
            for (state, rule, element), parts in sorted(ranges.items()):
                f = next(looked[w][(state, rule, element)] for w in order if (state, rule, element) in looked[w])
                visit = {"page": page_name, "flow": flow.name, "state": state, "device": "window", "way": "upright"}
                self.fault(visit, rule, element, ", ".join("%d-%d px wide" % p for p in parts) + ": " + f["more"], f["text"])
            for state in flow.states:
                self.visited.append({"page": page_name, "flow": flow.name, "state": state[0], "device": "window", "way": "upright"})
            print("%-28s %-18s %d widths, %d faults" % (page_name, flow.name, len(looked), len(ranges)), flush=True)
        browser.close()


# ---------------------------------------------------------------- known faults

def fits(entry, visit):
    """An entry with "engine" is only about those engines; one without, about all."""
    if entry.get("engine") and visit.get("engine") not in entry["engine"]:
        return False
    device = next((d for d in DEVICES if d["id"] == visit["device"]), {"group": "window", "touch": False})
    names = {visit["device"], visit["device"] + " " + visit["way"], device["group"], "touch" if device["touch"] else "mouse", "*"}
    among = lambda asked, have: bool(set(asked if isinstance(asked, list) else [asked]) & have)
    return entry["page"] == visit["page"] and among(entry["state"], {visit["state"], "*"}) and among(entry["device"], names)


def judge(found, visited, known, whole):
    """(new faults, known ones, entries whose fault is gone). whole: every page on every device was looked at."""
    fresh, old, used = [], [], set()
    for f in found:
        n = next((n for n, e in enumerate(known) if e["rule"] == f["rule"] and e["element"] in (f["element"], "*") and fits(e, f)), None)
        (fresh if n is None else old).append(f)
        used.add(n)
    gone = [e for n, e in enumerate(known) if n not in used and any(fits(e, v) for v in visited)] if whole else []
    return fresh, old, gone


def entries(found, reason):
    """One entry for each fault, with the states and devices where it is seen."""
    together = {}
    for f in found:
        e = together.setdefault((f["page"], f["rule"], f["element"]), {"page": f["page"], "state": [], "device": [], "rule": f["rule"], "element": f["element"], "reason": reason, "engine": []})
        for key, value in (("state", f["state"]), ("device", f["device"] + " " + f["way"]), ("engine", f.get("engine"))):
            if value and value not in e[key]:
                e[key].append(value)
    return list(together.values())


def order(f):
    """The heaviest first: the devices of tier 1 and the pages on the way to a game, then what stops somebody before what is only ugly."""
    way = ["index.html", "guest.html", "hall.html", "game.html", "deckBuild.html"]
    heavy = ["script-error", "not-reached", "main-action", "main-area", "window-close", "window", "out-of-reach", "covered", "vh", "keyboard", "safe-area", "turn", "not-fitted", "sideways", "overlap", "sticks-out", "zooms-in", "small-target", "hover-only", "small-text"]
    tier = next((d["tier"] for d in DEVICES if d["id"] == f["device"]), 2)
    if f["state"].startswith("admin/") or re.search("admin|ban", f["page"], re.I):    # few people, who know their way
        tier += 2
    return tier, way.index(f["page"]) if f["page"] in way else len(way), heavy.index(f["rule"]) if f["rule"] in heavy else 99


def kinds(faults):
    """{(page, rule, element): its faults}, the heaviest first."""
    together = {}
    for f in sorted(faults, key=order):
        together.setdefault((f["page"], f["rule"], f["element"]), []).append(f)
    return together


def places(many):
    """The devices of some faults, in words; the engine where it is not the device's own."""
    own = {d["id"]: d["engine"] for d in DEVICES}
    return sorted({f["device"] + (" sideways" if f["way"] == "sideways" else "") + (" in " + f["engine"] if f.get("engine") not in (None, own.get(f["device"])) else "") for f in many})


def summary(fresh, old, gone, visited, pictures, missing=()):
    """Short Markdown for the summary of a run on GitHub."""
    key = lambda x: tuple(x.get(k) for k in ("page", "flow", "state", "device", "way", "engine"))
    taken = {key(p): p["file"] for p in pictures}
    plain = lambda s: re.sub(r"([\\`*_{}\[\]<>|#@])", r"\\\1", re.sub(r"\s+", " ", str(s)))
    some = lambda l, n: ", ".join(l[:n]) + (" and %d more" % (len(l) - n) if len(l) > n else "")
    new = kinds(fresh)
    lines = ["## Devices: " + ("%d new faults" % len(new) if new else "nothing new") + (", %d known ones are gone" % len(gone) if gone else ""), "", "%d states looked at, %d known faults seen." % (len(visited), len(kinds(old))), ""]
    if missing:
        lines += ["**Not finished:** part %s. Look at the log of that machine." % ", ".join(missing), ""]
    for (page, rule, element), many in list(new.items())[:25]:
        picture = next((taken[key(f)] for f in many if key(f) in taken), None)
        lines.append("- **%s** on %s: %s, %s%s: %s" % (rule, plain(some(places(many), 4)), page, plain(element), ' "%s"' % plain(many[0]["text"][:60]) if many[0]["text"] else "", plain(many[0]["more"][:200])) + ("<br>picture: `devices/pictures/%s`" % picture if picture else ""))
    if len(new) > 25:
        lines.append("- and %d more, see `devices/faults.txt`" % (len(new) - 25))
    for e in gone[:25]:
        lines.append("- **gone**: %s, %s, %s. Take it out of `tools/device-known.json`." % (e["page"], e["rule"], plain(e["element"])))
    return "\n".join(lines) + "\n"


def report(fresh, old, gone, visited, pictures, options):
    lines, together = [], kinds(fresh)
    for (page, rule, element), many in together.items():
        where = places(many)
        states = list(dict.fromkeys(f["state"] for f in many))
        lines.append("%-12s %s  %s  %s\n             %s\n             in: %s\n             on: %s" % (rule, page, element, '"%s"' % many[0]["text"] if many[0]["text"] else "", many[0]["more"], ", ".join(states[:8]) + (" and %d more" % (len(states) - 8) if len(states) > 8 else ""),
                                                                                                ", ".join(where[:10]) + (" and %d more" % (len(where) - 10) if len(where) > 10 else "")))
    for e in gone:
        lines.append("GONE         %s  %s  %s\n             is in device-known.json but was not found any more: take it out" % (e["page"], e["rule"], e["element"]))
    text = "\n".join(lines) + ("\n\n" if lines else "") + "%d states on devices, %d new faults (%d kinds), %d known, %d known ones gone\n" % (len(visited), len(fresh), len(together), len(old), len(gone))
    print(text)
    if options.out:
        os.makedirs(options.out, exist_ok=True)
        open(os.path.join(options.out, "faults.txt"), "w", encoding="utf-8").write(text)
        from device_report import page
        open(os.path.join(options.out, "index.html"), "w", encoding="utf-8").write(page(pictures, fresh, old, DEVICES))


# ---------------------------------------------------------------- does it see?

PHONE = {"id": "iphone-17", "touch": True, "mobile": True, "engine": "webkit", "turn": True, "width": 402, "height": 681, "screen": [402, 874], "sideways": [756, 352]}
CLEAN = """<h1>A page</h1><p>Words that are easy to read, on two lines or more when the screen is narrow, with <a href="#a">a link in them</a> that may be low.</p>
<form><label>Name <input style="font-size:16px;height:40px;width:200px"></label> <button style="min-height:44px;padding:0 20px">Send</button></form><label style="display:inline-block;padding:12px"><input type="checkbox"> Remember</label>
<div class="ui-dialog" style="position:fixed;left:20px;top:300px;width:300px;height:200px;background:#fff"><p>A window</p><button aria-label="Close" style="width:44px;height:44px">x</button></div>"""
PLANTED = [
    ("not-fitted", '<div style="width:980px;height:40px">wide</div>', {"meta": "width=980"}),
    ("sideways", '<div style="width:700px;height:40px;background:#ccc">A table that is too wide</div>', {}),
    ("sticks-out", '<div style="overflow:hidden;width:100%"><p style="white-space:nowrap;margin:0">Words that go on and on over the edge of the screen where nobody can read them any more</p></div>', {}),
    ("out-of-reach", '<style>body{overflow:hidden}</style><div style="position:fixed;right:-120px;top:200px"><button style="width:100px;height:44px">Leave</button></div>', {}),
    ("covered", '<div style="position:relative;height:60px"><button style="width:100px;height:44px">Join</button><div style="position:absolute;inset:0;background:#fff;width:120px">Welcome</div></div>', {}),
    ("small-target", '<button style="height:22px;width:60px;padding:0">Join</button><button style="height:22px;width:60px;padding:0">Leave</button>', {}),
    ("zooms-in", '<input style="font-size:13px;height:44px;width:200px" aria-label="Name">', {}),
    ("small-text", '<p style="font-size:9px">This is a sentence that somebody is meant to read on a phone.</p>', {}),
    ("overlap", '<div style="position:relative;height:40px"><span style="position:absolute;left:0;top:0">Players Championship</span><span style="position:absolute;left:30px;top:3px">Challenger League</span></div>', {}),
    ("window", '<div role="dialog" style="position:fixed;left:20px;top:100px;width:300px;height:900px;background:#fff"><button style="height:44px;width:90px">Send</button></div>', {}),
    ("window-close", '<div role="dialog" style="position:fixed;left:20px;top:20px;width:300px;height:900px;background:#fff"><p>Words</p><button style="position:absolute;bottom:4px;height:44px;width:90px">Close</button></div>', {}),
    ("vh", '<style>body{overflow:hidden;margin:0}</style><div style="position:fixed;left:0;top:0;width:100%;height:740px"><button style="position:absolute;bottom:0;height:44px;width:120px">Pass</button></div>', {"tall": 740}),
    ("main-action", '<div style="height:1500px"></div><button id="go" style="height:44px;width:100px">Play</button>', {"main": "#go"}),
    ("main-area", '<div style="height:500px">Hands and chat</div><div id="table" style="height:90px;background:#246">The table</div>', {"area": "#table"}),
    ("safe-area", '<button style="position:fixed;left:0;top:100px;width:60px;height:44px">Menu</button>', {"insets": {"left": 59, "right": 59}}),
    ("hover-only", '<style>.tip{display:none}.word:hover .tip{display:block}</style><div class="word">Force drain <span class="tip">What the opponent loses at your sites</span></div>', {}),
    ("keyboard", '<style>body{overflow:hidden}</style><input style="position:fixed;top:560px;left:10px;width:200px;height:44px;font-size:16px" aria-label="Chat">', {}),
    ("turn", '<div role="dialog" id="ask" style="position:fixed;left:10px;top:20px;width:200px;height:100px;background:#fff">Sure? <button style="width:80px;height:44px">No</button></div><script>setTimeout(() => addEventListener("resize", () => document.getElementById("ask")?.remove()), 150)</script>', {}),
    ("script-error", '<script>setTimeout(() => { nothing.here(); }, 50)</script>', {}),
]


def self_test(playwright, engines):
    failed = 0
    for engine in engines:
        browser = getattr(playwright, engine).launch(args=["--font-render-hinting=none"] if engine == "chromium" else [])
        for rule, body, more in [("", CLEAN, {})] + PLANTED:
            sweep = Sweep(argparse.Namespace(out=None, pictures="none", site=None))
            context = {"viewport": {"width": 402, "height": 681}, "screen": {"width": 402, "height": 874}, "has_touch": True}
            if engine != "firefox":
                context["is_mobile"] = True
            elif rule == "not-fitted":    # Firefox for computers has no pages made small
                continue
            page = browser.new_page(**context)
            page.errors, page.shape = [], (402, 681, more.get("insets", {}), more.get("tall", 0))
            page.on("pageerror", lambda e: page.errors.append(str(e)))
            page.set_content('<!DOCTYPE html><html><head><meta name="viewport" content="%s"><style>body{font:16px sans-serif;background:#fff;color:#000}</style></head><body>%s</body></html>' % (more.get("meta", "width=device-width, initial-scale=1"), body))
            page.wait_for_timeout(200)
            sweep.look(page, {**PHONE, "engine": "chromium"} if rule == "keyboard" else PHONE, {"page": "planted", "flow": "", "state": rule or "clean", "device": "iphone-17", "way": "upright"}, (rule, None, {"main": more.get("main"), "area": more.get("area")}), False)
            seen = {f["rule"] for f in sweep.found}
            good = rule in seen if rule else not seen
            # a planted fault may be a second one too (a window that ends below the screen hides its button), but not something else altogether
            also = {"window": {"window-close", "out-of-reach"}, "window-close": {"window", "out-of-reach"}, "vh": {"out-of-reach"}, "not-fitted": set(), "small-target": set(), "sideways": set(), "out-of-reach": {"sideways"}}.get(rule, set())
            noise = seen - {rule} - also
            failed += not good or bool(noise)
            print(("ok    " if good and not noise else "WRONG ") + engine + ": " + (rule or "a clean page is quiet") + ("" if good and not noise else "   saw " + str([(f["rule"], f["element"], f["more"]) for f in sweep.found])), flush=True)
            page.close()
        browser.close()
    known = [{"page": "a.html", "state": "*", "device": "phone", "rule": "vh", "element": "#x"}]
    visit = {"page": "a.html", "state": "s", "device": "iphone-17", "way": "upright"}
    fault = {**visit, "rule": "vh", "element": "#x"}
    for what, good in (("a known fault passes", judge([fault], [visit], known, True)[0] == []), ("a new one does not", judge([{**fault, "element": "#y"}], [visit], known, True)[0] != []),
                       ("a known one that is gone is told", judge([], [visit], known, True)[2] == known), ("one of another engine does not pass", judge([{**fault, "engine": "webkit"}], [visit], [{**known[0], "engine": ["chromium"]}], True)[0] != []),
                       ("but not after a part of the work", judge([], [visit], known, False)[2] == [])):
        failed += not good
        print(("ok    " if good else "WRONG ") + what)
    return failed


def main():
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--tier", type=int, choices=(1, 2), help="1: the devices that matter most; 2: all (the same as no tier)")
    p.add_argument("--device", action="append", help="an id or a group of devices.json; more than once for more")
    p.add_argument("--page", action="append", help="pages with this in their name; more than once for more")
    p.add_argument("--state", action="append", help="flows (rows of states in device_pages.py) with this in their name")
    p.add_argument("--engine", choices=("chromium", "firefox", "webkit", "both"), help="this engine for every device; both: its own, and Chromium")
    p.add_argument("--upright", action="store_true", help="do not turn the devices")
    p.add_argument("--shard", metavar="i/n", help="the i-th of n parts of the work")
    p.add_argument("--widths", action="store_true", help="every width from 320 to 2560 instead of the devices")
    p.add_argument("--site", nargs="?", const=True, metavar="FILE", help="live public pages, from device-sites.json or another file: only read, one at a time, slowly")
    p.add_argument("--out", help="folder for the page with the pictures and the lists")
    p.add_argument("--pictures", choices=("all", "none"), default="all")
    p.add_argument("--json", help="write what was found to this file (for --merge)")
    p.add_argument("--merge", nargs="+", metavar="FILE", help="put the parts of several shards together; their pictures/ folders are expected in --out")
    p.add_argument("--summary", metavar="FILE", help="also write a short summary as Markdown")
    p.add_argument("--known", default=KNOWN, help="another file of known faults, or - for none")
    p.add_argument("--write-known", metavar="REASON", help="add the new faults to the file of known ones, with this reason")
    p.add_argument("--self-test", action="store_true")
    p.add_argument("--list", action="store_true", help="only tell the pages and their states")
    p.add_argument("--quiet", action="store_true")
    o = p.parse_args()
    sweep, missing = Sweep(o), []
    if o.list:
        import device_pages
        for name, flows in device_pages.pages().items():
            print(name + "\n" + "\n".join("    %s: %s" % (f.name, ", ".join(s[0] for s in f.states)) for f in flows))
        return 0
    if o.self_test:
        with sync_playwright() as playwright:
            failed = self_test(playwright, [o.engine] if o.engine not in (None, "both") else ["chromium", "webkit", "firefox"])
        print("%d wrong" % failed)
        return 1 if failed else 0
    if o.merge:
        parts = [json.load(open(f, encoding="utf-8")) for f in o.merge]
        sweep.found, sweep.visited, sweep.pictures = ([x for part in parts for x in part[key]] for key in ("found", "visited", "pictures"))
        shards = {part["shard"] for part in parts if part.get("shard")}
        missing = ["%d/%s" % (i + 1, n) for n in {s.split("/")[1] for s in shards} for i in range(int(n)) if "%d/%s" % (i + 1, n) not in shards]
    else:
        with sync_playwright() as playwright:
            sweep.site(playwright) if o.site else sweep.widths(playwright) if o.widths else sweep.run(playwright)
    if o.json or o.out:
        if o.out:
            os.makedirs(o.out, exist_ok=True)
        json.dump({"found": sweep.found, "visited": sweep.visited, "pictures": sweep.pictures, "shard": o.shard}, open(o.json or os.path.join(o.out, "found.json"), "w", encoding="utf-8"))
    known = [] if o.known == "-" or not os.path.exists(o.known) else json.load(open(o.known, encoding="utf-8"))["faults"]
    whole = not (missing or o.shard or o.engine not in (None, "both") or o.state or o.upright)
    fresh, old, gone = judge(sweep.found, sweep.visited, known, whole)
    report(fresh, old, gone, sweep.visited, sweep.pictures, o)
    if o.summary:
        with open(o.summary, "w", encoding="utf-8") as f:
            f.write(summary(fresh, old, gone, sweep.visited, sweep.pictures, missing))
    if missing:
        print("these parts did not finish: " + ", ".join(missing))
    if os.environ.get("GITHUB_ACTIONS") and o.merge:    # the first ones beside the change, too
        for (page, rule, element), many in list(kinds(fresh).items())[:9]:
            print("::error title=%s on %s::%s" % (rule, ", ".join(places(many)[:3]).replace(",", "%2C"), re.sub(r"\s+", " ", "%s %s: %s" % (page, element, many[0]["more"]))[:400].replace("%", "%25")))
        for e in gone[:9]:
            print("::warning title=A known fault is gone::%s %s %s: take it out of tools/device-known.json" % (e["page"], e["rule"], e["element"]))
    if o.write_known and fresh:
        write_known(o.known, known + entries(fresh, o.write_known))
        print("%d entries added to %s" % (len(entries(fresh, "")), o.known))
    return 1 if fresh or gone or missing else 0


def write_known(path, faults):
    about = "Faults that are known, and why they are still there (docs/devices.md). A new fault fails device-sweep.py; one that was repaired must be taken out here."
    with open(path, "w", encoding="utf-8") as f:
        f.write('{\n  "about": %s,\n  "faults": [\n%s\n  ]\n}\n' % (json.dumps(about), ",\n".join("    " + json.dumps(e, ensure_ascii=False) for e in sorted(faults, key=lambda e: (e["page"], e["rule"], e["element"])))))


if __name__ == "__main__":
    sys.exit(main())
