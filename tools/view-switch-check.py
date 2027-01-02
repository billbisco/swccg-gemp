#!/usr/bin/env python3
"""The Mobile / Desktop switch (#1962, docs/view-switch.md) on every page that has it, as a phone, a tablet and a computer see it.

Switching must not load the page again, must keep what was typed, must make the page as wide as a computer's and back,
and the way back must have its real size in sight, also when the page is turned or enlarged with two fingers.

    python3 tools/view-switch-check.py [--only podrace,hall] [--shots FOLDER]
"""
# run-checks: arguments --shots {pictures} --only {part}
# run-checks: parts podrace,lightsaber,asteroids,odds senate,debate,sabacc-full,campaign womphunt,hall,podrace-eight
import argparse, http.server, importlib.util, json, os, re, sys, threading
from playwright.sync_api import sync_playwright

HERE = os.path.dirname(os.path.abspath(__file__))


def tool(name):
    spec = importlib.util.spec_from_file_location(name.replace('-', '_'), os.path.join(HERE, name + '.py'))
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


games = tool('minigames-phone-check')
# page: (file, the game its choice is kept under)
PAGES = {'podrace': ('podrace.html', 'podrace'), 'lightsaber': ('lightsaber.html', 'lightsaber'), 'asteroids': ('asteroids.html', 'asteroids'), 'odds': ('odds.html', 'odds'),
         'senate': ('senate-battle.html', 'senatebattle'), 'debate': ('senate.html', 'senate'), 'sabacc-full': ('sabacc-full.html', 'sabaccfull'), 'podrace-eight': ('podrace-eight.html', 'podraceeight'), 'campaign': ('campaign.html', 'sabacccampaign'),
         'womphunt': ('wompHunt.html', 'womphunt'), 'hall': ('hall.html', 'hall')}
DEVICES = {'phone': (390, 844), 'phone-side': (844, 390), 'tablet': (768, 1024)}
LOOK = """() => { const e = document.documentElement, v = visualViewport, b = document.querySelector('.gv-back'), r = b && b.getBoundingClientRect(), s = v.scale;
    return { same: window.sameLoad === true, wide: e.clientWidth, sideways: e.scrollWidth - e.clientWidth, line: document.querySelector('meta[name=viewport]').content, desktop: e.classList.contains('gv-desktop'),
        screen: [v.width * s, v.height * s], scale: s, back: b && !b.hidden ? [(r.left - v.offsetLeft) * s, (r.top - v.offsetTop) * s, (r.right - v.offsetLeft) * s, (r.bottom - v.offsetTop) * s] : null,
        over: b && !b.hidden ? document.elementFromPoint(r.left + r.width / 2, r.top + r.height / 2) === b : null, typed: (document.getElementById('typed-here') || {}).value }; }"""


class Check:
    def __init__(self, browser, base, shots):
        self.browser, self.base, self.shots, self.faults, self.done = browser, base, shots, [], 0

    def open(self, name, size, touch=True, search='', choice=None):
        context = self.browser.new_context(viewport={'width': size[0], 'height': size[1]}, screen={'width': size[0], 'height': size[1]}, is_mobile=touch, has_touch=touch, device_scale_factor=2 if touch else 1)
        context.route(re.compile(r'^https?://(?!127\.0\.0\.1)'), lambda route: route.abort())
        if choice:
            context.add_init_script("if (!sessionStorage.gvSet) { sessionStorage.gvSet = 1; localStorage.setItem('gempViewMode.%s', '%s'); }" % (PAGES[name][1], choice))
        if name in games.GAMES:
            with open(os.path.join(games.VIEWS, games.GAMES[name]['view'] + '.json'), encoding='utf-8') as f:
                views = json.load(f)
            games.Handler.views['g1'] = dict(next(v for v in views.values() if v.get('decision')), tutorial=False)
            search = '?gameId=g1' + search.replace('?', '&')
        if name == 'sabacc-full':  # somebody who sits at a table, or there is only its door
            card = lambda n: {'blueprintId': '1_%d' % n, 'title': 'A card', 'value': n, 'kind': 'fixed'}
            seats = [{'seat': n, 'name': 'me' if n == 0 else 'Player %d' % n, 'house': False, 'portrait': 'images/sabacc/rkik.png', 'points': 90, 'net': 0, 'stake': 5, 'in': True, 'passed': False, 'leaving': False, 'count': 2} for n in range(8)]
            seats[0].update(cards=[card(3), card(4)], total=7)
            table = {'code': 'ABC234', 'version': 1, 'name': 'Dune Sea Sabacc', 'house': 'rkik', 'wild': 'Wild', 'clone': 'Clone', 'perk': 'Perk', 'open': True, 'host': 'me', 'me': 0, 'phase': 'draw', 'hand': 4, 'bet': 5, 'pot': 40, 'result': None, 'turn': 0, 'seconds': 30, 'most': 90, 'seats': seats, 'log': []}
            context.route('**/fullTable/**', lambda route: route.fulfill(json=table))
            search = '?code=ABC234' + search.replace('?', '&')
        if name == 'podrace-eight':  # the same: a race that is on
            with open(os.path.join(games.VIEWS, 'podrace-eight.json'), encoding='utf-8') as f:
                race = json.load(f)['pits']
            context.route('**/raceTable/**', lambda route: route.fulfill(json=race))
            search = '?code=ABC234' + search.replace('?', '&')
        page = context.new_page()
        page.goto(self.base + PAGES[name][0] + search, wait_until='domcontentloaded')
        page.wait_for_timeout(700)
        page.evaluate("() => { window.sameLoad = true; const i = document.createElement('input'); i.id = 'typed-here'; i.hidden = true; i.value = 'half a line'; document.body.appendChild(i); }")
        return page

    def say(self, where, fine, what):
        self.done += 1
        if not fine:
            self.faults.append('%s: %s' % (where, what))

    def look(self, page, where, desktop, size):
        page.wait_for_timeout(600)
        s = page.evaluate(LOOK)
        self.say(where, s['same'] and s['typed'] == 'half a line', 'the page was loaded again')
        self.say(where, not re.search(r'user-scalable|maximum-scale|minimum-scale', s['line']), 'enlarging is forbidden: ' + s['line'])
        self.say(where, s['desktop'] == desktop, 'shows the wrong view')
        self.say(where, s['wide'] >= 1180 if desktop else s['wide'] == size[0], 'the page is %d wide' % s['wide'])
        self.say(where, not desktop or s['sideways'] <= 1, 'Desktop view sticks out by %d' % s['sideways'])
        self.say(where, bool(s['back']) == desktop, 'the way back is %s' % ('not there' if desktop else 'there'))
        if s['back']:
            left, top, right, low = s['back']
            self.say(where, 43 <= low - top <= 45 and right - left >= 100, 'the way back is %d x %d' % (right - left, low - top))
            self.say(where, left >= 0 and top >= 0 and right <= s['screen'][0] + 1 and low <= s['screen'][1] + 1 and s['over'], 'the way back is out of sight: %s on %s' % (s['back'], s['screen']))
        if self.shots:
            page.screenshot(path=os.path.join(self.shots, re.sub(r'[^a-z0-9]+', '-', where) + '.png'), timeout=60000)
        return s

    def page(self, name):
        key = PAGES[name][1]
        kept = "() => JSON.stringify(Object.keys(localStorage).filter(k => k.startsWith('gempViewMode')).map(k => k + '=' + localStorage[k]))"
        for device, size in DEVICES.items():
            where = '%s, %s' % (name, device)
            page = self.open(name, size)
            self.look(page, where + ', as it opens', False, size)
            self.say(where, page.evaluate(kept) == '[]', 'a choice was kept that nobody made')
            self.say(where, page.evaluate("() => { const r = document.querySelector('.gv-to-desktop').getBoundingClientRect(); return r.width >= 33 && r.height >= 33 && r.right <= innerWidth && r.top >= 0 && r.bottom <= innerHeight; }"), 'no button for Desktop view in sight')
            page.evaluate("() => document.querySelector('.gv-to-desktop').click()")
            self.look(page, where + ', desktop', True, size)
            self.say(where, page.evaluate(kept) == '["gempViewMode.%s=desktop"]' % key, 'kept: ' + page.evaluate(kept))
            page.set_viewport_size({'width': size[1], 'height': size[0]})
            self.look(page, where + ', desktop turned', True, size[::-1])
            page.set_viewport_size({'width': size[0], 'height': size[1]})
            page.wait_for_timeout(500)
            if device == 'phone' and name != 'womphunt':  # two fingers
                page.context.new_cdp_session(page).send('Input.synthesizePinchGesture', {'x': 195, 'y': 300, 'scaleFactor': 2.5, 'relativeSpeed': 300})
                s = self.look(page, where + ', desktop enlarged', True, size)
                self.say(where, s['scale'] > 0.5, 'two fingers do not enlarge it: %.2f' % s['scale'])
            at = page.evaluate(LOOK)['back']
            page.touchscreen.tap(*page.evaluate("() => { const r = document.querySelector('.gv-back').getBoundingClientRect(); return [r.left + r.width / 2, r.top + r.height / 2]; }")) if at else None
            self.look(page, where + ', mobile again', False, size)
            self.say(where, page.evaluate(kept) == '["gempViewMode.%s=mobile"]' % key, 'kept: ' + page.evaluate(kept))
            page.evaluate("() => document.querySelector('.gv-choice [data-view=auto]').click()")
            self.look(page, where + ', automatic', False, size)
            page.context.close()
        page = self.open(name, DEVICES['phone'], choice='desktop')
        self.look(page, name + ', phone, opened with Desktop kept', True, DEVICES['phone'])
        page.context.close()
        page = self.open(name, DEVICES['phone'], search='?viewMode=desktop')
        self.look(page, name + ', phone, opened with ?viewMode=desktop', True, DEVICES['phone'])
        page.context.close()
        # a computer has no button and no choice: its page goes by the window
        page = self.open(name, (1440, 900), touch=False, choice='desktop')
        s = page.evaluate("() => ({ seen: [...document.querySelectorAll('.gv-to-desktop, .gv-menu, .gv-back')].filter(e => e.getClientRects().length).length, mark: document.documentElement.className })")
        self.say(name + ', computer', not s['seen'] and not re.search('gv-(desktop|hand)', s['mark']), 'the switch shows: %s' % s)
        if self.shots:
            page.screenshot(path=os.path.join(self.shots, name + '-computer.png'), timeout=60000)
        page.context.close()


def main():
    args = argparse.ArgumentParser()
    args.add_argument('--only', default='')
    args.add_argument('--shots', default='')
    args = args.parse_args()
    if args.shots:
        os.makedirs(args.shots, exist_ok=True)
    http.server.ThreadingHTTPServer.daemon_threads = True
    server = http.server.ThreadingHTTPServer(('127.0.0.1', 0), games.Handler)
    threading.Thread(target=server.serve_forever, daemon=True).start()
    with sync_playwright() as p:
        browser = p.chromium.launch(args=['--font-render-hinting=none'])
        check = Check(browser, 'http://127.0.0.1:%d/gemp-swccg/' % server.server_address[1], args.shots)
        for name in [n for n in args.only.split(',') if n] or PAGES:
            before = len(check.faults)
            check.page(name)
            print('%-12s %s' % (name, 'ok' if len(check.faults) == before else '%d faults' % (len(check.faults) - before)), flush=True)
        browser.close()
    for fault in check.faults:
        print('FAIL', fault)
    print('%d faults, %d things looked at' % (len(check.faults), check.done))
    sys.exit(1 if check.faults else 0)


if __name__ == '__main__':
    main()
