#!/usr/bin/env python3
"""The campaign host in a real browser against a made-up server (ticket 1849): the Sabacc prologue's scenes and
tables, a campaign sitting, Back and refresh, a table opened by itself, and a stand-in game that knows nothing of sabacc.
Checks that the campaign's page never loads again, that one player plays the music throughout, that no moment of it is an
empty screen, and that the Hall uses one tab.

    python3 tools/campaign-host-check.py [folder for screenshots]
"""
# run-checks: not here: it also runs when a scene on the server changes, in campaign-scenes.yml
import http.server, json, os, sys, threading, time
from urllib.parse import urlparse, parse_qs
from check_browser import ENGINE, failed, launch, sync_playwright

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src')
WEB = os.path.realpath(os.path.join(ROOT, 'gemp-swccg-async/src/main/web'))
PROLOGUE = json.load(open(os.path.join(ROOT, 'gemp-swccg-server/src/main/resources/sabacc/prologue.json')))
ITEMS = PROLOGUE['sequence']
STAND_IN = b"""<!doctype html><title>Stand-in</title><script src="js/gemp-016/campaignHost.js"></script>
<body style="margin:0;background:#264">a game<input id=field><script>
CampaignHost.game.whenShown(function(){document.title='entered'});
if (location.search.indexOf('silent=1')<0) CampaignHost.game.ready();</script>"""


class Server:
    def __init__(self):
        self.reset()

    def reset(self, step=0, active=None, slow=0):
        self.step, self.active, self.game, self.slow = step, active, None, slow
        self.finished, self.calls, self.views = set(), [], []

    def campaign(self):
        body = {'started': True, 'purse': 50, 'chapter': 'one', 'activeGameId': self.active, 'pendingStory': [], 'storySoFar': [],
                'prologueAvailable': True, 'chapters': [{'id': 'one', 'title': 'Stranded', 'location': 'Dune Sea', 'state': 'open',
                'art': 'images/sabacc/bg-dune-ls.png', 'opponents': [{'dealerId': 'kitwik', 'name': 'Kitwik', 'state': 'open',
                'portrait': 'images/sabacc/iasa.png', 'bank': 100, 'bankLeft': 60, 'minBet': 1, 'maxBet': 20, 'canSit': self.active is None}]}]}
        if self.step < len(ITEMS):
            item = ITEMS[self.step]
            body['prologue'] = {'step': self.step, 'steps': len(ITEMS), 'music': PROLOGUE['music'], 'ship': PROLOGUE['ship'],
                                'item': {k: item[k] for k in item if item['type'] == 'scene' or k in ('type', 'id')}}
            if self.game:
                body['prologue']['gameId'] = self.game
        return body

    def close(self):
        """The running table's last hand is over."""
        game = self.game or self.active
        if self.game:
            self.step += 1
        self.finished.add(game)
        self.game = self.active = None

    def view(self, game):
        self.views.append(game)
        t = {'dealer': 'Kitwik', 'variant': 'Dune Sea', 'lair': 'Tatooine: Dune Sea', 'stakes': 'credits', 'dealerSide': 'LIGHT',
             'background': 'images/sabacc/bg-dune-ls.png', 'portrait': 'images/sabacc/iasa.png'}
        v = {'role': 'punter', 'phase': 'bet', 'hand': 0, 'finished': game in self.finished, 'currency': 'credits', 'balance': 60,
             'startingBalance': 50, 'handInProgress': False, 'table': t,
             'says': [{'id': 1, 'text': 'Utinni!', 'translation': 'Sit down!', 'mood': 'happy', 'ageMs': 60000}],
             'decision': None if game in self.finished else {'id': 1, 'type': 'INTEGER', 'text': 'choose your bet',
                                                            'params': {'min': ['1'], 'max': ['20'], 'defaultValue': ['5']}}}
        if game.startswith('prologue-'):
            item = ITEMS[int(game.split('-')[1])]
            t.update(portrait=item['portrait'], background=item['background'], dealer=item['dealer'])
            v['prologue'] = {'hand': 1, 'hands': len(item['hands']), 'music': item['music'], 'portrait': item['portrait'],
                             'background': item['background'], 'ship': PROLOGUE['ship']}
            last = item['hands'][-1]
            if game in self.finished and 'sceneAfter' in last:
                v['prologue'].update(sceneAfter=last['sceneAfter'], sceneAfterKey='after')
        else:
            v['campaign'] = {'chapterTitle': 'Stranded', 'bank': 100, 'bankLeft': 0 if v['finished'] else 60, 'beaten': v['finished'], 'purse': 60}
        return v


S = Server()


class Handler(http.server.SimpleHTTPRequestHandler):
    def __init__(self, *a):
        super().__init__(*a, directory=WEB)

    def log_message(self, *a):
        pass

    def send(self, body, kind='application/json'):
        body = body if isinstance(body, bytes) else (json.dumps(body) if kind.endswith('json') else body).encode()
        self.send_response(200)
        self.send_header('Content-Type', kind)
        self.send_header('Content-Length', str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def api(self, path, form):
        S.calls.append(path)
        if path == '/sabacc/campaign':
            return self.send(S.campaign())
        if path == '/sabacc/campaign/prologue/next':
            if int(form['step'][0]) == S.step and S.game is None:
                S.step += 1
            return self.send(S.campaign())
        if path == '/sabacc/campaign/prologue/sit':
            time.sleep(S.slow)
            S.game = S.game or 'prologue-%d' % S.step
            return self.send({'gameId': S.game})
        if path == '/sabacc/campaign/prologue/skip':
            S.step, S.game = len(ITEMS), None
            return self.send(S.campaign())
        if path == '/sabacc/campaign/sit':
            S.active = 'table-1'
            return self.send({'gameId': S.active})
        if path.startswith('/sabacc/view/'):
            return self.send(S.view(path.split('/')[-1]))
        if path.startswith('/game/'):
            if self.command == 'POST':
                time.sleep(0.4)
            return self.send('<gameState cn="1"/>', 'text/xml')
        if path.startswith('/chat/'):
            time.sleep(0.4)
            return self.send('<chat roomName="Game"/>', 'text/xml')
        self.send_error(404)

    def handle_any(self):
        url = urlparse(self.path)
        length = int(self.headers.get('Content-Length') or 0)
        form = parse_qs(self.rfile.read(length).decode()) if length else {}
        if url.path.startswith('/gemp-swccg-server'):
            return self.api(url.path[len('/gemp-swccg-server'):], form)
        if url.path.endswith('/stand-in.html'):
            return self.send(STAND_IN, 'text/html')
        if url.path == '/js/swccg-auth.js':
            return self.send('', 'text/javascript')
        self.path = url.path.replace('/gemp-swccg/', '/', 1)
        super().do_GET()

    def do_GET(self):
        try:
            self.handle_any()
        except (BrokenPipeError, ConnectionResetError):
            pass

    do_POST = do_GET


# Every Audio that plays anywhere, and how it starts, stops and changes track
SPY = r"""(() => { const top = window.top; top.__audios = top.__audios || []; // A scene's sound effects (an engine, dropped credits) are not the music
  top.__music = () => top.__audios.filter((a) => !/\/(engine|credits)-/.test(a.src));
  const Real = window.Audio;
window.Audio = function (src) { const a = new Real(); let playing = false, track = src || '';
  const o = { get src() { return track; }, set src(v) { track = v; o.log.push('src ' + v); }, volume: 1, loop: false, log: [],
    get paused() { return !playing; }, play() { playing = true; o.log.push('play'); return Promise.resolve(); },
    pause() { if (playing) o.log.push('pause'); playing = false; } };
  top.__audios.push(o); return o; }; })()"""

failures = []


def check(what, ok, more=''):
    print(('ok    ' if ok else 'WRONG ') + what + (' ' + str(more) if more != '' and not ok else ''))
    if not ok:
        failures.append(what)
        failed(what)


def run(out):
    server = http.server.ThreadingHTTPServer(('127.0.0.1', 0), Handler)
    threading.Thread(target=server.serve_forever, daemon=True).start()
    base = 'http://127.0.0.1:%d/gemp-swccg/' % server.server_address[1]
    with sync_playwright() as p:
        browser = launch(p)

        def open_page(url='campaign.html', size=(1440, 900), spy=True):
            context = browser.new_context(viewport={'width': size[0], 'height': size[1]})
            page = context.new_page()
            page.errors, page.loads = [], []
            page.on('pageerror', lambda e: page.errors.append(str(e)))
            page.on('request', lambda r: page.loads.append(r.url) if r.is_navigation_request() and r.frame == page.main_frame else None)
            if spy:
                page.add_init_script(SPY)
            page.goto(base + url)
            return page

        def on_screen(page):
            page.wait_for_selector('.ch-frame-on', state='attached', timeout=20000)
            page.wait_for_timeout(1000)
            frame = [f for f in page.frames if f != page.main_frame][-1]
            frame.wait_for_selector('.sb-hud')
            return frame

        def last_beat(page, item):
            for _ in range(len(item['beats']) * 3):
                if page.evaluate("CampaignHost.current() !== null") or S.step != ITEMS.index(item):
                    return
                page.wait_for_timeout(150)
                page.keyboard.press('Enter')

        def shot(page, name):
            if out:
                page.screenshot(path=os.path.join(out, name + '.png'))

        # ---- scene, table, scene, …
        S.reset()
        page = open_page()
        page.evaluate("window.__same = true")
        page.wait_for_selector('.ss-overlay')
        page.wait_for_timeout(800)
        shot(page, '1-scene')
        last_beat(page, ITEMS[0])
        page.wait_for_function("CampaignHost.current() !== null")
        for _ in range(100):    # until the table that loads out of sight has asked for its game
            if 'prologue-1' in S.views:
                break
            page.wait_for_timeout(100)
        check('the table loads during the last line, out of sight', S.game == 'prologue-1' and 'prologue-1' in S.views
              and page.locator('.ch-frame-on').count() == 0 and page.locator('.ss-overlay').count() == 1)
        # In every frame drawn: how much of the bare page shows through the scene, the table and the cover
        page.evaluate("""() => { window.bare = []; (function look() {
            let through = 1;
            document.querySelectorAll('.ss-overlay, .ch-frame, .ch-cover').forEach((el) => {
                const style = getComputedStyle(el);
                if (!el.classList.contains('ch-cover') || style.backgroundImage !== 'none') through *= 1 - style.opacity;
            });
            bare.push(through); requestAnimationFrame(look); })(); }""")

        def bare(name):
            seen = page.evaluate("bare.splice(0)")
            # WebKit without a graphics card draws only a few frames a second
            check('no empty screen ' + name, len(seen) >= (1 if ENGINE == 'webkit' else 3) and max(seen) < 0.02, (len(seen), max(seen or [1])))

        page.keyboard.press('Enter')
        started = time.time()
        page.wait_for_selector('.ch-frame-on', state='attached')
        check('the loaded table comes on at once', time.time() - started < 1, time.time() - started)
        frame = on_screen(page)
        bare('from scene to table')
        check('the dealer still says the first line', frame.locator('.sb-bubble').is_visible())
        check('the keyboard is in the table', page.evaluate("document.activeElement.className").startswith('ch-frame'))
        shot(page, '2-table')
        frame.locator('.sb-volume').evaluate("e => { e.value = 40; $(e).trigger('change'); }")
        page.wait_for_timeout(200)
        check('the slider on the table sets the page\'s player', page.evaluate("__music().length === 1 && __music()[0].volume") == 0.4,
              page.evaluate("__music().map(a => a.volume)"))
        frame.locator('.sb-music-btn').click()
        page.wait_for_timeout(200)
        check('so does mute', page.evaluate("__music()[0].paused"))
        frame.locator('.sb-music-btn').click()
        page.wait_for_timeout(200)
        check('and sound again', not page.evaluate("__music()[0].paused"))
        page.evaluate("__music()[0].log.length = 0")
        # the last hand's cards are still turning when the server says the table is closed
        frame.evaluate("""() => { const P = SabaccTablePage.prototype, showView = P.showView; P.showdownBusy = true;
            P.showView = function () { window.table = this; return showView.apply(this, arguments); }; }""")
        S.close()
        page.wait_for_timeout(4500)
        check('no scene and no leaving while the showdown is staged', frame.locator('.ss-overlay').count() == 0
              and page.locator('.ch-frame-over').count() == 0 and page.locator('.ch-frame-on').count() == 1)
        frame.evaluate("SabaccTablePage.prototype.showdownBusy = false; table.endShowdown()")
        over = time.time()
        frame.wait_for_selector('.ss-overlay', timeout=10000)   # the technician's scene after the hand, at the table
        check('then the result stays for a moment before the scene', time.time() - over > 2, time.time() - over)
        for _ in range(20):
            if page.locator('body > .ss-overlay').count():
                break
            page.wait_for_timeout(250)
            page.keyboard.press('Enter')
        page.wait_for_selector('.ch-frame', state='detached')
        bare('from table to scene')
        check('the next scene plays', page.locator('.ss-text').inner_text() in [b.get('text') for b in ITEMS[2]['beats']])
        check('and the table\'s page is gone', len(page.frames) == 1)
        shot(page, '3-next-scene')
        log = page.evaluate("__music()[0].log")
        check('the music never stopped or started again', page.evaluate("__music().length") == 1 and not [x for x in log if x != 'play'], log)
        views = len(S.views)
        page.wait_for_timeout(1200)
        check('nothing polls for a finished table', len(S.views) == views)

        # ---- a slow server: the last place of the scene stays until the table is there
        S.slow = 2
        last_beat(page, ITEMS[2])
        page.wait_for_timeout(200)
        page.keyboard.press('Enter')
        page.wait_for_selector('.ss-overlay', state='detached')
        check('a slow table is covered by the scene\'s place', page.locator('.ch-cover-on').count() == 1 and page.locator('.ch-frame-on').count() == 0)
        shot(page, '3b-covered')
        frame = on_screen(page)
        bare('while a slow table loads')
        S.slow = 0

        # ---- skip, at the table, to the map
        frame.locator('.sb-prologue-skip').click()
        page.wait_for_selector('.ch-frame', state='detached', timeout=15000)
        check('Skip at the table leads to the map', page.locator('.cp-opp-name').is_visible())
        check('with the music on', page.evaluate("__music().length === 1 && !__music()[0].paused"))
        shot(page, '4-map')

        # ---- map, table, map
        track = page.evaluate("__music()[0].log.length = 0, __music()[0].src")
        page.locator('.cp-opp .cp-btn').click()
        frame = on_screen(page)
        shot(page, '5-sitting')
        page.go_back()
        page.wait_for_selector('.ch-frame', state='detached')
        check('Back leaves the table for the map, which offers it again', page.locator('.cp-opp .cp-btn').inner_text() == 'Back to your table')
        page.locator('.cp-opp .cp-btn').click()
        frame = on_screen(page)
        S.close()
        frame.locator('.sb-camp-result .sb-btn').click(timeout=8000)
        page.wait_for_selector('.ch-frame', state='detached')
        check('the result leads back to the map', page.locator('.cp-opp .cp-btn').inner_text() == 'Sit down')
        log = page.evaluate("__music()[0].log")
        check('one track from the map to the table and back', not [x for x in log if x != 'play'] and page.evaluate("__music()[0].src") == track, log)
        check('the page never loaded again', page.evaluate("window.__same === true") and len(page.loads) == 1, page.loads)
        check('no script errors', not page.errors, page.errors)

        # ---- refresh while a table runs
        S.active = 'table-1'
        S.finished.clear()
        page.reload()
        frame = on_screen(page)
        check('a refresh returns to the running table', 'table-1' in frame.url)
        page.context.close()

        # ---- a phone, from the start of a table's step
        S.reset(step=1)
        page = open_page(size=(390, 800))
        on_screen(page)
        shot(page, '6-phone')
        page.context.close()

        # ---- the table opened by itself
        S.reset(step=len(ITEMS), active='table-1')
        page = open_page('sabacc.html?gameId=table-1&campaign=1')
        page.wait_for_selector('.sb-camp-bank')
        check('a table by itself plays its own music', page.evaluate("__music().length === 1 && __music()[0].src === 'audio/sabacc-song.m4a' && !__music()[0].paused"))
        S.close()
        page.locator('.sb-camp-result .sb-btn').click(timeout=8000)
        page.wait_for_url('**/campaign.html')
        page.wait_for_selector('.cp-opp-name')
        check('and leads to the campaign', not page.errors, page.errors)
        page.context.close()

        # ---- any other game: a stand-in page, nothing of sabacc
        page = open_page(spy=False)
        page.wait_for_selector('.cp-opp-name')
        page.evaluate("""() => { window.told = []; window.start = (silent) => CampaignHost.play({ page: 'stand-in.html', gameId: 'g 1', back: true,
            params: { silent }, onReady() { told.push('ready'); }, onFinished(r, done) { told.push(r); done(); } }); start(); }""")
        page.wait_for_function("told[0] === 'ready'")
        frame = page.frames[-1]
        check('a stand-in game is told that it is on', frame.evaluate("document.title") == 'entered' and 'gameId=g%201&hosted=1' in frame.url)
        page.wait_for_timeout(300)
        frame.locator('#field').focus()
        page.keyboard.type('hi')
        check('and has the keys', frame.locator('#field').input_value() == 'hi')
        page.evaluate("window.postMessage({campaignHost: 1, type: 'finished', result: {forged: true}}, location.origin)")
        page.wait_for_timeout(200)
        check('a message from elsewhere is not the game\'s', page.evaluate("told.length") == 1)
        frame.evaluate("CampaignHost.game.finish({winner: 'me', card: '1_1'})")
        page.wait_for_selector('.ch-frame', state='detached')
        check('its result comes back', page.evaluate("told[1]") == {'winner': 'me', 'card': '1_1'}, page.evaluate("told"))
        check('the map takes keys again', page.locator('.cp-page[inert]').count() == 0)
        page.evaluate("told.length = 0; start(1)")
        page.wait_for_function("told[0] === 'ready'", timeout=12000)
        check('a page that never says ready is shown all the same', True)
        page.frames[-1].evaluate("location.href = 'campaign.html'")
        page.wait_for_selector('.ch-frame', state='detached')
        check('a link in it to the campaign\'s page is a game left', page.evaluate("told[1]") is None and len(page.loads) == 1, page.loads)
        check('no script errors there', not page.errors, page.errors)
        page.context.close()
        browser.close()
    server.shutdown()


if __name__ == '__main__':
    folder = sys.argv[1] if len(sys.argv) > 1 else None
    if folder:
        os.makedirs(folder, exist_ok=True)
    run(folder)
    print('%d wrong' % len(failures))
    sys.exit(1 if failures else 0)
