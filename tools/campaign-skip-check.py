#!/usr/bin/env python3
"""Every scene of the campaigns leads on, in a real browser against a made-up server: with Skip, and read to its last line.

  - each gambler of campaign.json (all chapters, both Landos): "Sit down" reaches the match, whatever he says first;
  - each chapter's story, and the finale's: it ends at the map and is not shown again, on a slow server too;
  - Lando's last stand: his talk leads to the hand;
  - each scene of the Light Side Campaign: it is sent as read, and the next step comes.

Jabba's audience once started again at its end, so nobody could play him (1 Jan 2027). Everything here is read from the
game's own files: a gambler or a scene that is added later is checked without a change here.

    python3 tools/campaign-skip-check.py
"""
# run-checks: not here: it also runs when a scene on the server changes, in campaign-scenes.yml
import http.server, importlib.util, json, os, sys, threading, time
from playwright.sync_api import TimeoutError as Late
from check_browser import launch, sync_playwright

spec = importlib.util.spec_from_file_location('host', os.path.join(os.path.dirname(os.path.abspath(__file__)), 'campaign-host-check.py'))
host = importlib.util.module_from_spec(spec)
spec.loader.exec_module(host)
RES = os.path.join(host.ROOT, 'gemp-swccg-server/src/main/resources')


def resource(name):
    return json.load(open(os.path.join(RES, name), encoding='utf-8'))


CAMPAIGN, LAST, LIGHT = resource('sabacc/campaign.json'), resource('sabacc/last-stand.json')['sequence'], resource('story/light-prologue.json')
CHAPTERS, LANDOS = CAMPAIGN['chapters'], CAMPAIGN['finale']['landoDealers']


class Server(host.Server):
    """The chapter being played with every gambler open, and the story still to be told."""
    def begin(self, chapter, story=(), slow=0):
        self.reset(step=len(host.ITEMS))
        self.chapter, self.story, self.seen, self.sat, self.slow_seen, self.scene, self.read = chapter, list(story), [], [], slow, None, []

    def campaign(self):
        chapters = []
        for c in CHAPTERS:
            opponents = [{'dealerId': d, 'name': d, 'role': o['role'], 'state': 'open', 'bank': 100, 'bankLeft': 60, 'minBet': o['minBet'],
                          'maxBet': o['maxBet'], 'canSit': self.active is None}
                         for o in c['opponents'] for d in (LANDOS if o['dealerId'] in LANDOS else [o['dealerId']])]
            chapters.append({'id': c['id'], 'title': c['title'], 'location': c['location'], 'art': c.get('art'), 'state': 'open', 'opponents': opponents})
        return {'started': True, 'purse': 5000, 'chapter': self.chapter, 'activeGameId': self.active, 'chapters': chapters, 'prologueAvailable': True,
                'storySoFar': [], 'pendingStory': [p for p in self.story if p['id'] not in self.seen]}

    def view(self, game):
        v = super().view(game if game.startswith('prologue-') else 'table-1')
        item = next((i for i in LAST if i['id'] == game), None)
        if item:
            hand = item['hands'][0]
            del v['campaign']
            v['prologue'] = {'hand': 1, 'hands': 1, 'lastStand': True, 'portrait': item['portrait'], 'background': item['background'],
                             'ship': host.PROLOGUE['ship'], 'coach': hand['steps'][0]['coach'], 'sceneBefore': hand['sceneBefore'], 'sceneKey': 'before'}
        return v


S = host.S = Server()


class Handler(host.Handler):
    def api(self, path, form):
        if path == '/sabacc/campaign/sit':
            S.sat.append(form['dealerId'][0])
        if path == '/sabacc/campaign/seen':
            time.sleep(S.slow_seen)
            S.seen.append(form['pageId'][0])
            return self.send({'ok': True})
        if path == '/story/one':
            return self.send(self.story())
        if path == '/story/one/read':
            if form.get('done') == ['true']:
                S.read.append(form['scene'][0])
            return self.send(self.story())
        super().api(path, form)

    def story(self):
        now = {'id': 'one', 'name': 'Nobody', 'species': 'twilek', 'rank': '', 'objective': ''}
        if S.scene['id'] in S.read:
            return dict(now, step='choose:next', choice={'text': 'The next step', 'options': [{'id': 'a', 'label': 'On'}]})
        return dict(now, step='scene:' + S.scene['id'], scene=dict(S.scene, beat=0))


check = host.check


def scenes(found, node, name=''):
    """Every scene in a campaign's file: whatever has beats."""
    if isinstance(node, dict):
        if node.get('beats'):
            found.append({'id': str(node.get('id') or name), 'beats': node['beats']})
        for key, value in node.items():
            scenes(found, value, (name + '.' if name else '') + key)
    elif isinstance(node, list):
        for i, value in enumerate(node):
            scenes(found, value, '%s.%d' % (name, i))
    return found


def run():
    server = http.server.ThreadingHTTPServer(('127.0.0.1', 0), Handler)
    threading.Thread(target=server.serve_forever, daemon=True).start()
    base = 'http://127.0.0.1:%d/gemp-swccg/' % server.server_address[1]
    with sync_playwright() as p:
        browser = launch(p)
        context = browser.new_context(viewport={'width': 1280, 'height': 800}, reduced_motion='no-preference')
        errors = []

        def open_page(url):
            page = context.new_page()
            page.on('pageerror', lambda e: errors.append(str(e)))
            page.add_init_script(host.SPY)
            page.goto(base + url)
            return page

        def leave(where, page, skip, over, most=400):
            """Out of whatever scene is on, by Skip or by reading it to its end, until over() says it led on."""
            skips, until = 0, time.time() + (12 if skip else 60)
            while time.time() < until and not over():
                scene = where.locator('.ss-overlay:not(.ss-out)')
                try:
                    if scene.count() and skip:
                        scene.locator('.ss-skip').first.click(timeout=2000)
                        skips += 1
                    elif scene.count():
                        page.keyboard.press('Enter')
                except Late:
                    return False, skips
                page.wait_for_timeout(60)
            page.wait_for_timeout(200)
            return bool(over()) and where.locator('.ss-overlay:not(.ss-out)').count() == 0, skips

        ways = ((True, 'Skip'), (False, 'the last line'))

        # ---- every gambler
        for chapter in CHAPTERS:
            S.begin(chapter['id'])
            dealers = [o['dealerId'] for c in S.campaign()['chapters'] if c['id'] == chapter['id'] for o in c['opponents']]
            for at, dealer in enumerate(dealers):
                for skip, way in ways:
                    S.begin(chapter['id'])
                    page = open_page('campaign.html')
                    page.locator('.cp-opp .cp-btn').nth(at).click()
                    ok, skips = leave(page, page, skip, lambda: S.sat)
                    try:
                        page.wait_for_selector('.ch-frame-on', state='attached', timeout=15000)
                    except Late:
                        ok = False
                    check('%s, %s: the match is there after %s' % (chapter['id'], dealer, way), ok and S.sat == [dealer] and skips <= 1, (S.sat, skips))
                    page.close()

        # ---- every chapter's story
        stories = [(c['id'], part, c[part]) for c in CHAPTERS for part in ('intro', 'arrival', 'outro') if c.get(part)]
        stories += [('finale', part, pages) for part, pages in CAMPAIGN['finale'].items()
                    if isinstance(pages, list) and pages and isinstance(pages[0], dict) and 'id' in pages[0]]
        for chapter, part, pages in stories:
            for skip, way in ways:
                # two parts at once, as after a boss: Skip leaves them all
                told = pages + [dict(pages[0], id='and-then')]
                S.begin(CHAPTERS[0]['id'] if chapter == 'finale' else chapter, told, slow=0.6)
                page = open_page('campaign.html')
                page.wait_for_selector('.cp-opp-name', state='attached')
                page.wait_for_timeout(100)

                def over():
                    if page.locator('.cp-story').is_visible():
                        page.locator('.cp-story-skip' if skip else '.cp-story-nav .cp-btn').click()
                    return len(S.seen) >= len(told)
                ok, skips = leave(page, page, skip, over)
                page.wait_for_timeout(900)
                again = page.locator('.ss-overlay:not(.ss-out)').count() or page.locator('.cp-story').is_visible()
                check('%s, %s: the map is there after %s' % (chapter, part, way), ok and not again and skips <= 1
                      and sorted(S.seen) == sorted(q['id'] for q in told), (ok, bool(again), skips, S.seen))
                page.close()

        # ---- Lando's last stand
        for item in LAST:
            for skip, way in ways:
                S.begin(CHAPTERS[-1]['id'])
                page = open_page('sabacc.html?gameId=%s&campaign=1' % item['id'])
                page.wait_for_selector('.ss-overlay')
                ok, skips = leave(page, page, skip, lambda: page.locator('.sb-coach').count())
                check('%s: the hand is there after %s' % (item['id'], way), ok and skips <= 1, skips)
                page.close()

        # ---- the Light Side Campaign
        for scene in scenes([], LIGHT):
            for skip, way in ways:
                S.begin(CHAPTERS[0]['id'])
                S.scene = scene
                page = open_page('story-campaign.html#one')
                page.wait_for_selector('.ss-overlay')
                ok, skips = leave(page, page, skip, lambda: page.locator('.st-options').count())
                check('Light Side Campaign, %s: the next step after %s' % (scene['id'], way), ok and S.read == [scene['id']] and skips <= 1, (S.read, skips))
                page.close()
        check('no script errors', not errors, errors[:3])
        browser.close()
    server.shutdown()


if __name__ == '__main__':
    run()
    print('%d wrong' % len(host.failures))
    sys.exit(1 if host.failures else 0)
