#!/usr/bin/env python3
"""The minigames' pages on small phones (#1892): every kind of question, as real games asked it, at every size.

The page under a phone's address bar is often only about 360 x 643. Each view in tools/minigame-views (written by
MinigameViewsDump out of games the computer played) is given to its page by a made-up server, and the page is measured:
the buttons that go on are whole in sight and big enough for a finger, all others can be scrolled to, nothing lies on a
button, nothing runs off the page sideways, no text is smaller than 12 pixels, and no script fails.

    python3 tools/minigames-phone-check.py [--only podrace,odds] [--sizes 360x643] [--state REGEX] [--shots FOLDER]
                                                 [--browser firefox] [--jobs 4]

--shots also keeps a picture of each fault; --all-shots of everything.
"""
# run-checks: not here: it has a job of its own, in campaign-scenes.yml
import argparse, concurrent.futures, http.server, json, mimetypes, os, re, subprocess, sys, threading, time
from urllib.parse import parse_qs, urlparse
from playwright.sync_api import sync_playwright

ROOT = os.path.realpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
WEB = os.path.join(ROOT, 'src/gemp-swccg-async/src/main/web')
VIEWS = os.path.join(ROOT, 'tools/minigame-views')
SIZES = [(360, 643), (320, 568), (360, 560), (390, 664), (390, 844), (412, 760), (740, 360), (844, 390)]
THEM = 'MMMWWWMMMWWWMMM1'  # as long as a name may be

# page, where its views come from, its class prefix, the page's object, who sits there, and the buttons that go on:
# whole in sight, without scrolling
GAMES = {
    'podrace': dict(page='podrace.html', view='podrace', pre='pr', obj='podracePage', seats='racers',
                    must='.pr-actions .pr-btn, .pr-tray > .pr-btn, .pr-bet .pr-btn, .pr-bet-box'),
    'lightsaber': dict(page='lightsaber.html', view='lightsaber', pre='ls', obj='lightsaberPage', seats='duelists',
                       must='.ls-actions .ls-btn, .ls-actions .ls-act, .ls-tray > .ls-btn, .ls-choice, .ls-more .ls-btn, .ls-bet button, .ls-bet input'),
    'asteroids': dict(page='asteroids.html', view='asteroids', pre='as', obj='asteroidPage', seats='sides',
                      must='.as-actions .as-btn-main, .as-actions .as-btn-fire, .as-actions .as-end, .as-choice-pass, .as-bet button, .as-bet input'),
    'odds': dict(page='odds.html', view='odds', pre='od', obj='oddsPage', seats='sides',
                 must='.od-actions .od-btn-main, .od-actions .od-end, .od-actions .od-draw, .od-choice-pass, .od-bet button, .od-bet input'),
    'senate': dict(page='senate-battle.html', view='senatebattle', pre='sb', obj='senateBattlePage', seats='sides',
                   must='.sb-end, .sb-position, .sb-tray > .sb-btn, .sb-bet button, .sb-bet input'),
}
# on every page: what a panel, a dialog or the end is left by
LEAVES = '.{0}-help-ok, .{0}-close, .{0}-dialog .{0}-btn, .{0}-finish-links > *, .{0}-coach-next, .{0}-leave, .visitor-go'
SEEN = {'podraceHelp': 'seen', 'lightsaberHelp': 'seen', 'asteroidHelp': 'seen', 'oddsHelp': 'seen', 'senatePrintedHelp': 'seen'}

MEASURE = r"""({must, pre, obj, size}) => {
  // (a page that is too wide makes the window of a phone wider: the size asked for counts)
  const W = size[0], H = size[1], faults = [], root = document.body;
  const name = e => { const c = typeof e.className === 'string' ? e.className : ''; return (c.split(/\s+/).filter(x => /^(pr|ls|as|od|sb|fr|mg|for-two|visitor|wl)-/.test(x)).join('.') || e.id || (e.parentElement ? name(e.parentElement) + ' ' : '') + e.tagName.toLowerCase()); };
  // (the cards on the table are told apart by their class alone)
  const words = e => /chip|mini|face|cam/.test(name(e)) ? name(e) : name(e) + ' "' + (e.innerText || e.value || e.getAttribute('aria-label') || '').replace(/\s+/g, ' ').trim().slice(0, 40) + '"';
  const shown = e => { for (let n = e; n && n !== document; n = n.parentElement) { const s = getComputedStyle(n); if (s.display === 'none' || +s.opacity < 0.05) return false; } return getComputedStyle(e).visibility === 'visible'; };
  // what may scroll to bring something into sight
  const scrolls = (e, way) => { for (let n = e.parentElement; n && n !== document.documentElement; n = n.parentElement) { const s = getComputedStyle(n); if (/(auto|scroll)/.test(way === 'x' ? s.overflowX : s.overflowY) && (way === 'x' ? n.scrollWidth > n.clientWidth + 1 : n.scrollHeight > n.clientHeight + 1)) return n; } return null; };
  const pageScrolls = document.documentElement.scrollHeight > H + 1 && getComputedStyle(document.body).overflowY !== 'hidden';
  const paints = e => { if (/^(IMG|VIDEO|INPUT|IFRAME)$/.test(e.tagName)) return true; const s = getComputedStyle(e), m = /rgba?\(([^)]+)\)/.exec(s.backgroundColor), a = m ? m[1].split(/[ ,\/]+/)[3] : '0'; return (m && (a === undefined || +a > 0.35)) || s.backgroundImage !== 'none'; };
  // who lies on this point of the element: what takes the touch, and what only hides it
  const over = (e, x, y) => {
    for (const t of document.elementsFromPoint(x, y)) { if (t === e || e.contains(t) || t.contains(e)) return null; if (t.closest('label') && t.closest('label').contains(e)) return null; return t; }
    return null; };
  const veil = (e, x, y) => {
    for (const t of window.__veils) { const r = t.getBoundingClientRect(); if (x > r.left && x < r.right && y > r.top && y < r.bottom && !t.contains(e) && !e.contains(t)) return t; }
    return null; };
  window.__veils = [...document.querySelectorAll('.for-two-clock, .for-two-bubble')].filter(shown);

  // the layer on top: a dialog or a panel has to be left first, so what lies under it may wait
  const P = '.' + pre + '-', layers = [P + 'dialog', '.visitor-layer', P + 'finish', P + 'help', P + 'chat', P + 'menu', P + 'bet', P + 'tray', P + 'prompt'];
  let layer = null;
  for (const s of layers) { const n = pre && root.querySelector(s + ':not([hidden])'); if (n && shown(n) && n.getBoundingClientRect().height) { layer = n; break; } }
  const tip = pre && root.querySelector(P + 'coach:not([hidden])'), waits = tip && !tip.querySelector(P + 'coach-next').hidden;
  if (waits && !layer) layer = tip;

  const needed = new Set(must ? root.querySelectorAll(must) : []), page = window[obj];
  // a tip that waits for the player to do something: what it speaks about, and the way on, lie free; the rest is dimmed
  const told = new Set(tip && !waits && !layer && page && page.tip && page.tip.at ? page.tip.at.flatMap(s => [...document.querySelectorAll(s)]) : []);
  for (const e of root.querySelectorAll('button, a[href], input, select, [role=button]')) {
    if (!shown(e) || e.disabled || (layer && !layer.contains(e))) continue;
    let r = e.getBoundingClientRect();
    if (r.width < 2 || r.height < 2 || e.closest('.' + pre + '-hidden, .visitor-hidden')) continue;
    if (e.type === 'radio' || e.type === 'checkbox') { const l = e.closest('label'); if (l) r = l.getBoundingClientRect(); }
    const main = needed.has(e), inside = r => r.left >= -1 && r.top >= -1 && r.right <= W + 1 && r.bottom <= H + 1;
    // cut by something it lies in
    const whole = r => { for (let n = e.parentElement; n && n !== document.body; n = n.parentElement) { const s = getComputedStyle(n); if (s.overflowX === 'visible' && s.overflowY === 'visible') continue; const b = n.getBoundingClientRect(); if (r.top < b.top - 2 || r.bottom > b.bottom + 2 || r.left < b.left - 2 || r.right > b.right + 2) return false; if (getComputedStyle(n).position === 'fixed') break; } return true; };
    if (main) {
      if (!inside(r)) { faults.push('not in sight: ' + words(e) + ' at ' + [r.left, r.top, r.right, r.bottom].map(Math.round)); continue; }
      if (!whole(r)) { faults.push('cut off: ' + words(e) + ' at ' + [r.left, r.top, r.right, r.bottom].map(Math.round)); continue; }
      if (r.height < 40) faults.push('only ' + Math.round(r.height) + ' high: ' + words(e));
    }
    const before = [];
    if (!inside(r) || !whole(r)) {
      for (let n = e.parentElement; n; n = n.parentElement) before.push([n, n.scrollLeft, n.scrollTop]);
      // only what a finger can scroll: an overflow that is hidden does not count
      for (let n = e.parentElement; n; n = n.parentElement) {
        const s = getComputedStyle(n), b = n === document.documentElement ? { left: 0, top: 0, right: W, bottom: H } : n.getBoundingClientRect(), t = e.getBoundingClientRect();
        if (/(auto|scroll)/.test(s.overflowY) || (n === document.documentElement && pageScrolls)) n.scrollTop += t.bottom > b.bottom ? Math.min(t.bottom - b.bottom + 2, t.top - b.top) : t.top < b.top ? t.top - b.top - 2 : 0;
        if (/(auto|scroll)/.test(s.overflowX)) n.scrollLeft += t.right > b.right ? Math.min(t.right - b.right + 2, t.left - b.left) : t.left < b.left ? t.left - b.left - 2 : 0;
      }
      r = e.getBoundingClientRect();
      if (r.bottom - r.top < H && r.right - r.left < W && !inside(r)) faults.push('out of reach: ' + words(e) + ' at ' + [r.left, r.top, r.right, r.bottom].map(Math.round));
    }
    const radio = e.type === 'radio' || e.type === 'checkbox', card = /(chip|face|card|mini|cam|small|pick|best|stand|piece|token|site)/.test(name(e)) || !!e.querySelector('img');
    const spots = [[.5, .5], [.15, .25], [.85, .25], [.15, .75], [.85, .75], [.5, .2], [.5, .8]].map(p => [r.left + r.width * p[0], r.top + r.height * p[1]]).filter(p => p[0] >= 0 && p[1] >= 0 && p[0] < W && p[1] < H);
    // a note of forTwo.js passes: it may lie on what only opens a picture, as its own rule says,
    // and on what has to be scrolled to first
    const pic = window.ForTwo && ForTwo.PICTURES.test(typeof e.className === 'string' ? e.className : ''), on = (radio ? [] : spots.map(p => veil(e, p[0], p[1]) || over(e, p[0], p[1]))).filter(t => t && !((pic || before.length) && /for-two/.test(t.className))
      && !(tip && tip.contains(t) && !main && ![...told].some(n => n === e || n.contains(e))));
    // cards may lie over each other like a hand of cards; a button may not
    if (on.length && (main || !card ? on.length : on.length === spots.length)) faults.push('covered by ' + words(on[0]) + ': ' + words(e));
    before.forEach(b => { b[0].scrollLeft = b[1]; b[0].scrollTop = b[2]; });
  }

  // texts: large enough, and not past the edge
  const walk = document.createTreeWalker(root, NodeFilter.SHOW_TEXT), range = document.createRange(), small = new Set(), wide = new Set();
  for (let t; (t = walk.nextNode());) {
    const e = t.parentElement;
    if (!t.nodeValue.trim() || !e || /^(SCRIPT|STYLE|TITLE|OPTION)$/.test(e.tagName) || !shown(e) || e.closest('.visitor-hidden, .' + pre + '-hidden')) continue;
    range.selectNodeContents(t);
    const r = range.getBoundingClientRect();
    if (r.width < 1 || r.height < 1) continue;
    const box = e.getBoundingClientRect(), scale = e.offsetWidth > 40 ? box.width / e.offsetWidth : 1, px = parseFloat(getComputedStyle(e).fontSize) * (scale > 0.3 && scale < 0.95 && !/rotate|matrix/.test(getComputedStyle(e).transform) ? scale : 1);
    if (px < 11.95) small.add(px.toFixed(1) + ' px: ' + words(e));
    let clipped = false;
    for (let n = e; n && n !== root; n = n.parentElement) { const s = getComputedStyle(n), b = n.getBoundingClientRect(); if (s.overflowX !== 'visible' && b.left >= -1 && b.right <= W + 1) clipped = true; }
    if (!clipped && r.bottom > 0 && r.top < H && (r.right > W + 1 || r.left < -1)) wide.add('runs off the side: ' + words(e) + ' ' + Math.round(r.left) + ' to ' + Math.round(r.right));
  }
  small.forEach(s => faults.push(s));
  wide.forEach(s => faults.push(s));
  if (document.documentElement.scrollWidth > W + 1) faults.push('sideways: the page is ' + document.documentElement.scrollWidth + ' wide');
  return faults;
}"""

# Pictures of cards come from elsewhere: one drawn here stands for each
CARD = ('<svg xmlns="http://www.w3.org/2000/svg" width="350" height="490"><rect width="350" height="490" fill="#8a8f9c"/><rect x="18" y="18" width="314" height="454" fill="#c9c2ae"/>'
        '<rect x="34" y="70" width="282" height="190" fill="#5b6b80"/><text x="34" y="54" font-size="30" font-family="sans-serif">A card</text></svg>').encode()


class Handler(http.server.BaseHTTPRequestHandler):
    views = {}      # game id: view
    seats = {}      # friend code: seat
    guest = False
    race = {}       # of a Podrace for up to eight

    def log_message(self, *args):
        pass

    def send(self, body, kind='application/json', status=200):
        body = body if isinstance(body, bytes) else (body if isinstance(body, str) else json.dumps(body)).encode()
        try:
            self.send_response(status)
            self.send_header('Content-Type', kind)
            self.send_header('Content-Length', str(len(body)))
            self.end_headers()
            self.wfile.write(body)
        except (BrokenPipeError, ConnectionResetError):
            pass

    def do_POST(self):
        self.rfile.read(int(self.headers.get('Content-Length') or 0))
        self.answer(True)

    def do_GET(self):
        self.answer(False)

    def answer(self, post):
        path = urlparse(self.path).path
        if not path.startswith('/gemp-swccg-server/'):
            file = os.path.realpath(os.path.join(WEB, path.replace('/gemp-swccg/', '/', 1).lstrip('/')))
            if not file.startswith(WEB) or not os.path.isfile(file):
                return self.send('not here', 'text/plain', 404)
            with open(file, 'rb') as f:
                return self.send(f.read(), mimetypes.guess_type(file)[0] or 'application/octet-stream')
        parts = path.split('/')[2:]
        if parts[0] == 'game':
            if post and len(parts) == 2:
                time.sleep(15)  # nothing new happens at this table
            return self.send('<?xml version="1.0"?><gameState cn="1"/>', 'text/xml')
        if parts[0] == 'chat':
            if post:
                time.sleep(15)
            lines = ''.join('<message from="%s" date="1767225600000" msgId="%d">%s</message>' % (THEM, i, 'A line of chat that is long enough to need a second one on a phone.') for i in range(12))
            return self.send('<?xml version="1.0"?><chat roomName="Game">%s<user>%s</user><user>Wampa_Wrangler20</user></chat>' % (lines, THEM), 'text/xml')
        if len(parts) == 3 and parts[1] == 'view':
            return self.send(Handler.views.get(parts[2]) or {}, status=200 if parts[2] in Handler.views else 404)
        if parts[0] == 'raceTable' and len(parts) >= 2:
            return self.send(Handler.race)
        if path.endswith('/guest/visit'):
            return self.send({'guest': Handler.guest, 'loggedIn': not Handler.guest, 'days': 15, 'name': 'Wampa_Wrangler20'})
        if parts[0] == 'friend' and len(parts) == 2 and parts[1] in Handler.seats:
            return self.send(Handler.seats[parts[1]])
        if path.endswith('/friend'):
            return self.send({'seats': list(Handler.seats.values())})
        if path.endswith('/podrace/race'):
            return self.send({'gameId': 'g1'})
        if path.endswith('/odds/setup'):
            deck = [{'blueprintId': '1_%d' % n, 'title': 'Card %d' % n, 'text': 'What it does.', 'destiny': n % 7, 'count': 2} for n in range(1, 16)]
            return self.send({'credits': 123456, 'sides': [dict(id=i, side=i.upper(), name=n, deck=deck) for i, n in (('light', 'Han Solo'), ('dark', 'Grand Moff Tarkin'))]})
        if path.endswith('/setup') or path.endswith('/campaign'):
            return self.send({'credits': 123456, 'sides': [], 'ships': [], 'leaders': []})
        self.send({}, status=404)


class Check:
    def __init__(self, browser, base, sizes, state, shots, every):
        self.base, self.sizes, self.state, self.shots, self.every = base, sizes, re.compile(state), shots, every
        self.found, self.looked, self.errors = {}, 0, []
        options = dict(viewport={'width': sizes[0][0], 'height': sizes[0][1]}, has_touch=True, device_scale_factor=1)
        if browser.browser_type.name != 'firefox':  # it has no phone mode
            options['is_mobile'] = True
        self.context = browser.new_context(**options)
        self.context.route(re.compile(r'^https?://(?!127\.0\.0\.1)'), lambda route: route.fulfill(body=CARD, content_type='image/svg+xml') if route.request.resource_type == 'image' else route.abort())
        if not shots:  # the moving pictures behind the game take most of the time and change nothing here
            self.context.add_init_script("['drawImage', 'fillRect', 'fill', 'stroke', 'fillText'].forEach(f => { CanvasRenderingContext2D.prototype[f] = function () {}; });")
        self.page = self.context.new_page()
        self.page.on('pageerror', lambda e: self.errors.append(str(e).split('\n')[0]))

    def fonts(self):
        """The page's own fonts are narrower than what stands in for them until they have come."""
        self.page.evaluate("() => Promise.all([...document.fonts].map(f => f.load().catch(() => 0))).then(() => document.fonts.ready).then(() => 0)")

    def resize(self, size):
        self.page.set_viewport_size({'width': size[0], 'height': size[1]})
        # until the page has taken it in, with every picture and movement at its end
        self.fonts()
        self.page.evaluate("""() => new Promise(done => requestAnimationFrame(() => requestAnimationFrame(() => setTimeout(() => {
            document.getAnimations().forEach(a => { try { a.finish(); } catch (e) { a.cancel(); } });
            requestAnimationFrame(done); }, 30))))""")

    def measure(self, what, must='', pre='', at=None):
        if not self.state.search(what):
            return
        for size in at or self.sizes:
            self.resize(size)
            look = lambda: self.page.evaluate(MEASURE, {'must': must, 'pre': pre, 'size': list(size), 'obj': GAMES.get(what.split(':')[0], {}).get('obj', '')})
            faults = look()
            for _ in range(3):  # a slow machine is still moving things: what a player would see is there half a second later as well
                if not faults:
                    break
                self.page.wait_for_timeout(500)
                faults = look()
            self.looked += 1
            self.note(what, size, faults)

    def note(self, what, size, faults):
        faults = list(faults) + ['script error: ' + e for e in self.errors]
        self.errors.clear()
        for f in faults:
            # the same button with other words on it is the same fault
            kind = re.sub(r' at [-0-9,]+$| [-0-9]+ to [-0-9]+$|only \d+ ', ' ', re.sub(r'(?<=[a-z]) "[^"]*"', '', f) if not f.startswith('script') else f).strip()
            self.found.setdefault((what.split(':')[0], kind), []).append((what, '%dx%d' % size, f))
        if self.shots and (faults or self.every):
            self.page.screenshot(path=os.path.join(self.shots, re.sub(r'[^A-Za-z0-9]+', '-', what)[:90] + '-%dx%d.png' % size))

    def open(self, url, storage=None, script=''):
        self.page.goto('about:blank')
        self.page.goto(self.base + 'welcome-not-there.txt')  # the same origin, to set what the browser remembers
        self.page.evaluate('s => { localStorage.clear(); Object.keys(s).forEach(k => localStorage.setItem(k, s[k])); }', storage or {})
        self.page.goto(self.base + url)

    # ---- a game's page
    def game(self, g, view, seen=True, bubble=False):
        """Opens the page on this view, and waits until the question is asked."""
        Handler.views['g1'] = view
        self.resize(self.sizes[0])
        self.open(g['page'] + '?gameId=g1', SEEN if seen else {})
        self.page.wait_for_function("o => window[o] && window[o].view && !document.querySelector('[class$=-loading]')", arg=g['obj'])
        self.fonts()
        self.settle(g)
        if seen and self.page.evaluate("s => { const h = document.querySelector(s); return h && !h.hidden; }", '.%s-help' % g['pre']):
            self.errors.append('the help is in the way, though it has been seen: SEEN needs the name it is kept under now')
        if not bubble:
            self.page.evaluate("() => document.querySelectorAll('.for-two-bubble').forEach(b => { b.hidden = true; })")

    def settle(self, g):
        self.page.evaluate("""o => { const p = window[o]; if (p.skip) p.skip(); else if (p.skipAll) { p.skipAll(); p.next(); } }""", g['obj'])
        try:
            self.page.wait_for_function("o => !window[o].playing && !(window[o].queue || []).length", arg=g['obj'], timeout=9000)
        except Exception:
            self.errors.append('the page never stopped playing what had happened')
        self.page.evaluate("() => Promise.all([...document.images].filter(i => !i.complete).map(i => new Promise(d => { i.onload = i.onerror = d; setTimeout(d, 1500); })))")

    def play(self, game):
        g = GAMES[game]
        pre = g['pre']
        must = g['must'] + ', ' + LEAVES.format(pre)
        with open(os.path.join(VIEWS, g['view'] + '.json'), encoding='utf-8') as f:
            views = json.load(f)
        plain = {}
        for key, view in views.items():
            view['tutorial'] = False
            plain[key] = view
            if not self.state.search('%s: %s' % (game, key)):
                continue
            self.game(g, view)
            if view.get('decision') and not self.page.evaluate("s => [...document.querySelectorAll(s)].some(e => e.getClientRects().length && !e.disabled)", '#%s button' % self.page.evaluate("() => document.body.firstElementChild.id")):
                self.errors.append('nothing to press')
            self.measure('%s: %s' % (game, key), must, pre)
        # two people: the clock of the last minute, a word in the bubble, and the longest name
        asks = {}
        for key, view in plain.items():
            asks.setdefault(key.rsplit(' [', 1)[0], (key, view))
        for key, view in asks.values():
            if 'bet' in key or not self.state.search('%s: for two, %s' % (game, key)):
                continue
            two = json.loads(json.dumps(view))
            other = two[g['seats']][1]
            old, other['seat'], other['ai'] = other['seat'], THEM, False
            two = json.loads(json.dumps(two).replace(json.dumps(old), json.dumps(THEM)))
            two.update(stakes=None, info=dict(two.get('info') or {}, people=True, seconds=61))
            self.game(g, two, bubble=True)
            if view.get('decision'):
                self.page.wait_for_function("() => !document.querySelector('.for-two-clock').hidden", timeout=8000)
            for size in self.sizes:
                self.resize(size)
                # said again, as it would be at this size
                self.page.evaluate("t => { const l = document.querySelector('.chatMessages'), d = document.createElement('div'); d.textContent = t; if (l) l.appendChild(d); }", THEM + ': I have a good deal more to say about this than fits in one line of a phone.')
                self.page.wait_for_timeout(450)
                self.measure('%s: for two, %s' % (game, key), must, pre, [size])
        # what can be opened on top, over the fullest question
        fullest = max((k for k in plain if plain[k].get('decision') and '[]' not in k), key=lambda k: len(json.dumps(plain[k]['decision'])))
        self.game(g, plain[fullest])
        for panel, button in (('chat', 'chat'), ('menu', 'menu')):
            self.page.evaluate("s => document.querySelector(s).click()", '.%s-tool-%s' % (pre, button))
            self.measure('%s: %s open' % (game, panel), must, pre)
            if panel == 'chat':
                self.page.evaluate("s => document.querySelectorAll(s)[1].click()", '.%s-tab' % pre)
                self.measure('%s: log open' % game, must, pre)
                self.page.evaluate("s => document.querySelector(s).click()", '.%s-close' % pre)
        self.page.evaluate("s => document.querySelector(s).click()", '.%s-leave' % pre)
        self.measure('%s: leaving' % game, must, pre)
        # a card held large, upright and lying, with all that can be done with it
        self.game(g, plain[fullest])
        for way in ('upright', 'lying'):
            opened = self.page.evaluate("""([pre, way]) => { const all = [...document.querySelectorAll('.' + pre + '-hand button')].filter(b => /(card|face)/.test(b.className) && !/play|do|return/.test(b.className)), can = all.filter(b => b.parentElement.querySelectorAll('button').length > 1), b = document.querySelector('.' + pre + '-can .' + pre + '-card-info') || can[0] || all[0];
                if (!b) return false; b.click(); const f = document.querySelector('.' + pre + '-dialog .' + pre + '-face'); if (way === 'lying' && f) f.classList.add(pre + '-sideways'); return !document.querySelector('.' + pre + '-dialog').hidden; }""", [pre, way])
            if not opened:
                self.errors.append('no card dialog')
            self.measure('%s: a card held large, %s' % (game, way), must, pre)
        # a card picked, which asks where it goes
        if game == 'odds':
            for key in plain:
                if key.startswith('turn') and 'card' in key:
                    self.game(g, plain[key])
                    cards = self.page.evaluate("() => { const all = [...document.querySelectorAll('.od-can .od-card-face')]; return all.length; }")
                    for n in range(cards):
                        if self.page.evaluate("n => { const p = window.oddsPage; p.picked = null; p.deskKey = null; p.drawDesk(); document.querySelectorAll('.od-can .od-card-face')[n].click(); return !!p.picked; }", n):
                            self.measure('odds: card %d picked, %s' % (n + 1, key), must + ', .od-drop', pre)
                        else:
                            break
        # the help as it comes by itself on a first visit, and the end for somebody without an account
        self.game(g, plain[fullest], seen=False)
        self.page.evaluate("s => { const h = document.querySelector(s); h.hidden = false; }", '.%s-help' % pre)
        self.measure('%s: help' % game, must, pre)
        for key in plain:
            if key.startswith('end won'):
                Handler.guest = True
                self.game(g, plain[key])
                self.measure('%s: the end for a visitor' % game, must, pre)
                Handler.guest = False
        # the tips of the tutorial, one after the other
        if game in ('asteroids', 'odds', 'senate'):
            for key, view in plain.items():
                if not view.get('decision') or '[]' in key or not self.state.search('%s: tip, %s' % (game, key)):
                    continue
                self.game(g, dict(view, tutorial=True))
                for n in range(8):
                    title = self.page.evaluate("s => { const t = document.querySelector(s); return t && !t.hidden && t.querySelector('h2').textContent; }", '.%s-coach' % pre)
                    if not title:
                        break
                    for size in self.sizes:
                        self.resize(size)
                        self.page.evaluate("o => window[o].point()", g['obj'])
                        self.measure('%s: tip, %s "%s"' % (game, key, title), must, pre, [size])
                    if not self.page.evaluate("([s, o]) => { const b = document.querySelector(s); if (b.hidden) return false; b.click(); return true; }", ['.%s-coach-next' % pre, g['obj']]):
                        break

    # ---- the pages around the games
    def around(self):
        def look(what, url, must='', wait='main', then=None, guest=False, pre=''):
            Handler.guest = guest
            self.resize(self.sizes[0])
            self.open(url)
            self.page.wait_for_selector(wait)
            self.page.wait_for_timeout(250)
            if then:
                then()
            self.measure(what, must, pre)
            Handler.guest = False

        def seat(**more):
            return dict(dict(code='abc', game='podrace', name='Podracing', host=THEM, hostThere=True, mine=False, me=True, taken=False, over=24, choice='anakin',
                             portrait='images/podrace/pilot-anakin.webp', waits='waits for somebody to race against', gameId=None, guest=None, open=False, table='anakin'), **more)
        Handler.seats = {}
        look('minigames: a visitor', 'minigames.html', '.mg-first .mg-btn', '.mg-tile', guest=True)
        look('welcome: a new account', 'welcome.html', '.mg-first .mg-btn', '.mg-tile')
        Handler.seats = {'abc': seat()}
        look('minigames: somebody waits', 'minigames.html', '.mg-seat', '.mg-seat')
        for game in ('sabacc', 'podrace', 'lightsaber', 'senate', 'asteroids', 'odds'):
            look('friend: %s, the host chooses' % game, 'friend.html?game=' + game, '.fr-big', '.fr-table')
        look('friend: a visitor needs an account', 'friend.html?game=podrace', '.fr-big', '.fr-big', guest=True)
        for what, one in (('a visitor sits down', dict(me=False)), ('the guest chooses', {}), ('the host is away', dict(hostThere=False)), ('the host waits', dict(mine=True)),
                          ('waiting for the same one', dict(mine=True, expects=THEM)), ('taken', dict(taken=True))):
            Handler.seats = {'abc': seat(**one)}
            look('friend: ' + what, 'friend.html?code=abc', '.fr-big, .fr-link .mg-btn', 'h1')
        look('friend: gone', 'friend.html?code=nobody', '.fr-big', 'h1')
        # the host passes the time with the computer, and then the friend is here
        with open(os.path.join(VIEWS, 'podrace.json'), encoding='utf-8') as f:
            Handler.views['g1'] = next(v for k, v in json.load(f).items() if k.startswith('Leg'))
        Handler.seats = {'abc': seat(mine=True)}

        def wait():
            self.page.click('.mg-second')
            self.page.wait_for_selector('iframe')
            self.page.wait_for_timeout(1500)

        def here():
            wait()
            self.page.evaluate('s => { Friend.EVERY = 1e6; clearTimeout(Friend.timer); Friend.friendIsHere(s); }', seat(mine=True, guest=THEM, gameId='g1'))
        look('friend: a game while waiting', 'friend.html?code=abc', '.fr-link .mg-btn, iframe', 'h1', wait)
        look('friend: the friend is here', 'friend.html?code=abc', '.fr-here .mg-btn, iframe', 'h1', here)
        # Podracing for up to eight (#2021): the grid, a choice in the pits, whom a card is for, and the podium
        with open(os.path.join(VIEWS, 'podrace-eight.json'), encoding='utf-8') as f:
            races = json.load(f)
        buttons = '.pr-actions .pr-btn, .pe-go .pr-btn, .pr-tray > .pr-btn, .pr-finish-links .pr-btn-draw'
        aim = "(() => { const p = podracePage; p.decide(p.view.decision.options.filter(o => o.targets && o.targets.length > 1)[0]); })()"
        for what, view, then in (('the grid', 'grid', None), ('the pits', 'pits', None), ('whom', 'pits', aim), ('watching', 'watching', None), ('the podium', 'podium', None)):
            Handler.race = races[view]
            look('podrace for eight: ' + what, 'podrace-eight.html?code=ABC234', buttons, '#podrace:not([hidden])', lambda: (self.page.wait_for_timeout(1500), then and self.page.evaluate(then)), pre='pr')
        look('odds page: choosing a side', 'odds.html', '.od-start', '.od-setup-side')


def main():
    args = argparse.ArgumentParser()
    args.add_argument('--only', default='')
    args.add_argument('--sizes', default='')
    args.add_argument('--state', default='')
    args.add_argument('--shots', default='')
    args.add_argument('--all-shots', action='store_true')
    args.add_argument('--browser', default='chromium')
    args.add_argument('--jobs', type=int, default=1)
    args = args.parse_args()
    sizes = [tuple(int(n) for n in s.split('x')) for s in args.sizes.split(',') if s] or SIZES
    only = [o for o in args.only.split(',') if o] or list(GAMES) + ['around']
    if args.shots:
        os.makedirs(args.shots, exist_ok=True)
    if args.jobs > 1:  # each game by itself, the longest first
        rest = [a for a in sys.argv[1:] if not a.startswith('--jobs') and a != str(args.jobs)]
        todo = sorted(only, key=lambda o: ['senate', 'lightsaber', 'podrace', 'asteroids', 'around', 'odds'].index(o))
        with concurrent.futures.ThreadPoolExecutor(args.jobs) as pool:
            sys.exit(max(pool.map(lambda one: subprocess.call([sys.executable, os.path.abspath(__file__)] + rest + ['--only', one]), todo)))
    http.server.ThreadingHTTPServer.daemon_threads = True
    server = http.server.ThreadingHTTPServer(('127.0.0.1', 0), Handler)
    threading.Thread(target=server.serve_forever, daemon=True).start()
    began = time.time()
    with sync_playwright() as p:
        # letters as wide as on a phone: without this a machine without a screen rounds each to whole pixels
        browser = getattr(p, args.browser).launch(args=['--font-render-hinting=none'] if args.browser == 'chromium' else [])
        check = Check(browser, 'http://127.0.0.1:%d/gemp-swccg/' % server.server_address[1], sizes, args.state, args.shots, args.all_shots)
        for one in only:
            check.around() if one == 'around' else check.play(one)
            print('%-11s looked at %d, %d s' % (one, check.looked, time.time() - began), flush=True)
        browser.close()
    for (game, fault), where in sorted(check.found.items()):
        print('FAIL %s: %s\n     %d times, at %s\n     first at %s, %s: %s' % (game, fault, len(where), ' '.join(sorted({w[1] for w in where})), where[0][1], where[0][0], where[0][2]))
    print('%d faults in %d pages at %d sizes' % (len(check.found), check.looked // max(1, len(sizes)), len(sizes)))
    sys.exit(1 if check.found else 0)


if __name__ == '__main__':
    main()
