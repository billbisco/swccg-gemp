// The campaign host's protocol, with a stand-in for both pages, and the Hall's one tab for a campaign (swccg-guild/work#1849).
// The same in a real browser, with the Sabacc campaign: tools/campaign-host-check.py
const assert = require('assert'), fs = require('fs'), vm = require('vm');
const source = fs.readFileSync(process.argv[2], 'utf8'), hall = fs.readFileSync(process.argv[3], 'utf8');
const ORIGIN = 'https://play.example';

function element(tag) {
    const el = {tag, className: '', style: {}, attributes: {}, children: [], listeners: {}, parentNode: null,
        setAttribute: (k, v) => { el.attributes[k] = v; }, removeAttribute: (k) => { delete el.attributes[k]; },
        addEventListener: (k, f) => { el.listeners[k] = f; },
        appendChild: (c) => { el.children.push(c); c.parentNode = el; if (c.tag === 'iframe') c.contentWindow = c.window; return c; },
        removeChild: (c) => { el.children.splice(el.children.indexOf(c), 1); c.parentNode = null; },
        contains: (c) => el.children.includes(c), focus: () => {}, classList: {toggle: () => {}}};
    if (tag === 'iframe')
        el.window = {sent: [], focus: () => {}, location: {href: ORIGIN + '/play/table.html?gameId=1&hosted=1'},
            postMessage: (m, origin) => { assert.strictEqual(origin, ORIGIN); el.window.sent.push(m.type); }};
    return el;
}

function page(address, parent) {
    const p = {timers: [], sent: [], states: []}, on = {};
    const window = {location: {origin: ORIGIN, search: address.includes('?') ? '?' + address.split('?')[1] : '', href: ORIGIN + '/play/' + address},
        addEventListener: (k, f) => { (on[k] = on[k] || []).push(f); },
        removeEventListener: (k, f) => { on[k] = on[k].filter((g) => g !== f); },
        history: {state: null, pushState: (s) => { window.history.state = s; p.states.push(s); }}, focus: () => {}, Audio: function () {}};
    window.parent = parent ? {postMessage: (m) => p.sent.push(m)} : window;
    p.body = element('body');
    p.map = p.body.appendChild(element('div'));
    p.context = vm.createContext({window, document: {body: p.body, activeElement: null, createElement: element}, Promise,
        setTimeout: (f, ms) => p.timers.push({f, ms}), clearTimeout: (n) => { if (p.timers[n - 1]) p.timers[n - 1].f = null; }});
    vm.runInContext(source, p.context);
    p.host = vm.runInContext('CampaignHost', p.context);
    p.fire = (k, e) => (on[k] || []).slice().forEach((f) => f(e));
    p.after = (ms) => p.timers.filter((t) => t.ms === ms && t.f).forEach((t) => { const f = t.f; t.f = null; f(); });
    p.say = (frame, type, more, how) => p.fire('message', Object.assign({origin: ORIGIN, source: frame.window, data: Object.assign({campaignHost: 1, type}, more)}, how));
    p.frames = () => p.body.children.filter((c) => c.tag === 'iframe');
    p.window = window;
    return p;
}

// ---- the campaign's page
let p = page('map.html'), told = [], played = [];
p.host.setMusic({play: (src) => played.push(src), stop: () => played.push('stop')});
let done, game = p.host.play({page: 'table.html', gameId: 'a b', params: {seat: 7, none: null}, hold: true, back: true,
    onReady: () => told.push('ready'), onFinished: (r, d) => { told.push(r); done = d; }});
let frame = p.frames()[0];
assert.strictEqual(frame.src, 'table.html?gameId=a%20b&hosted=1&seat=7');
p.say(frame, 'music', {src: 'a.mp3', playing: true});
p.say(frame, 'ready');
assert.deepStrictEqual([told, played, frame.window.sent, frame.className], [[], [], [], 'ch-frame'], 'held: out of sight and silent');
game.show();
assert.deepStrictEqual([told, played, frame.window.sent], [['ready'], ['a.mp3'], ['enter']]);
assert.ok('inert' in p.map.attributes, 'the map takes no keys');
assert.strictEqual(p.states.length, 1);
for (const how of [{origin: 'https://elsewhere.example'}, {source: {}}, {data: {type: 'finished'}}])
    p.say(frame, 'finished', {result: 'forged'}, how);
assert.strictEqual(told.length, 1, 'only the game itself is heard');
p.say(frame, 'finished', {result: {winner: 'me'}});
p.say(frame, 'finished', {result: 'again'});
assert.deepStrictEqual(told, ['ready', {winner: 'me'}]);
assert.ok(!('inert' in p.map.attributes));
assert.strictEqual(p.frames().length, 1, 'its last picture stays until the page has the next thing up');
// straight on to the next game
p.host.play({page: 'table.html', gameId: 'c'});
assert.strictEqual(p.frames().length, 2);
const second = p.frames()[1];
p.say(second, 'ready');
p.after(600); p.after(600);
assert.deepStrictEqual(p.frames(), [second], 'the first is gone, and its polling and sound with it');
// one that says nothing is shown after a while
p.host.play({page: 'table.html', gameId: 'd', onReady: () => told.push('late')});
assert.strictEqual(p.frames().length, 1, 'one game at a time');
p.frames()[0].listeners.load();
p.after(8000);
assert.strictEqual(told.pop(), 'late');
// Back leaves the game: no result
p = page('map.html'); told = [];
p.host.play({page: 'table.html', gameId: 'e', onFinished: (r) => told.push(r)});
p.say(p.frames()[0], 'ready');
p.fire('popstate', {});
assert.deepStrictEqual(told, [null]);
// a link out of the game takes the whole window
p = page('map.html');
p.host.play({page: 'table.html', gameId: 'f'});
p.frames()[0].window.location.href = ORIGIN + '/play/hall.html';
p.frames()[0].listeners.load();
assert.strictEqual(p.window.location.href, ORIGIN + '/play/hall.html');

// ---- the game's page
let g = page('table.html?gameId=1&hosted=1', true), saw = 0;
assert.ok(g.host.game.hosted);
g.host.game.whenShown(() => saw++);
g.host.game.ready();
const audio = new g.host.game.Audio('song.mp3');
audio.play();
assert.strictEqual(saw, 0);
g.fire('message', {origin: ORIGIN, source: g.window.parent, data: {campaignHost: 1, type: 'enter'}});
g.host.game.finish({winner: 'you'});
assert.strictEqual(saw, 1);
assert.deepStrictEqual(JSON.parse(JSON.stringify(g.sent)), [{campaignHost: 1, type: 'ready'}, {campaignHost: 1, type: 'music', src: 'song.mp3', playing: true},
    {campaignHost: 1, type: 'finished', result: {winner: 'you'}}]);
g = page('table.html?gameId=1');
g.host.game.whenShown(() => saw++);
assert.deepStrictEqual([g.host.game.hosted, saw, g.host.game.Audio === g.window.Audio], [false, 2, true], 'by itself the page is as it was');

assert.ok(!/sabacc|lando|prologue/i.test(source.replace(/^\/\/.*$/gm, '')), 'nothing of one game in the host');

// ---- the Hall: one tab for a campaign
const method = (name) => hall.match(new RegExp('\\n    ' + name + ':(function[\\s\\S]*?\\n    })'))[1];
const tabs = {};
const context = vm.createContext({getUrlParam: () => null, window: {open: (url, name) => {
    assert.strictEqual(url, '', 'an open tab is not loaded again');
    return tabs[name] = tabs[name] || {focused: 0, focus() { this.focused++; }, location: {pathname: 'blank', set href(v) { this.went = (this.went || 0) + 1; this.pathname = '/play/' + v; }}};
}}});
const lobby = vm.runInContext('({campaignUrl: ' + method('campaignUrl') + ', openCampaign: ' + method('openCampaign') + '})', context);
lobby.openCampaign('campaign.html');
lobby.openCampaign('campaign.html');
assert.strictEqual(Object.keys(tabs).length, 1);
const tab = Object.values(tabs)[0];
assert.deepStrictEqual([tab.location.went, tab.focused], [1, 2]);
