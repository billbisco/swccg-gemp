// Run by StatisticsPageTests (node): when a browser is counted, and that a link's address stays in the browser.
const assert = require('assert'), fs = require('fs'), vm = require('vm');
const code = fs.readFileSync(process.argv[2] + '/visitStats.js', 'utf8');

function open(path, stored, storage) {
    const sent = [], listeners = {};
    const document = {addEventListener: (name, f) => listeners[name] = f};
    const window = {document, location: {pathname: path, hostname: 'test.swccg.com'},
        localStorage: storage || {getItem: (key) => stored[key], setItem: (key, value) => stored[key] = value}};
    window.window = window;
    const context = vm.createContext({window, document, Blob: function (parts) { this.text = parts.join(''); },
        navigator: {sendBeacon: (url, blob) => sent.push([url, blob.text])}});
    vm.runInContext(code, context, {filename: 'visitStats.js'});
    return {sent, stats: context.VisitStats, click: (target) => listeners.click({target})};
}

const stored = {};
assert.deepStrictEqual(open('/play/hall.html', stored).sent, [['/play/gemp-swccg-server/metrics/visit', 'page=hall']]);
assert.deepStrictEqual(open('/play/hall.html', stored).sent, []);
assert.deepStrictEqual(open('/gemp-swccg/', stored).sent, [['/gemp-swccg-server/metrics/visit', 'page=start']]);
assert.deepStrictEqual(open('/gemp-swccg/guest.html', stored).sent, []);
stored['gempCounted.hall'] = '2020-01-01';
assert.strictEqual(open('/play/hall.html', stored).sent.length, 1);
assert.deepStrictEqual(open('/play/game.html', {}).sent, []);
assert.deepStrictEqual(open('/play/hall.html', {}, {getItem: () => { throw new Error('blocked'); }}).sent, []);
assert.ok(Object.values(stored).every((value) => /^\d{4}-\d\d-\d\d$/.test(value)));

const page = open('/play/game.html', {}), link = (url) => {
    const u = new URL(url);
    return page.stats.linkOf(u.hostname, u.pathname, u.search, 'test.swccg.com');
};
const is = (url, target, path) => assert.deepStrictEqual({...link(url)}, {target, path}, url);
is('https://swccg.com/wiki/index.php?title=Card:1_168', 'wiki', '/card');
is('https://wiki.swccg.com/', 'wiki', '/');
is('https://swccg.com/wiki/User:Luke', 'wiki', '/article');
is('https://wiki.swccg.com/wiki/Theed_Palace', 'wiki', '/article');
is('https://swccg.com/forum/memberlist.php?u=7', 'site', '/forum');
is('https://test.swccg.com/login/account', 'site', '/login');
is('https://swccg.com/privacy.html', 'site', '/other');
['https://test.swccg.com/play/hall.html', 'https://swccg.com/play/', 'https://example.com/wiki/x', 'https://test.swccg.com/gemp-swccg-server/bugReports'].forEach((url) => assert.strictEqual(link(url), null, url));
const a = new URL('https://swccg.com/wiki/User:Luke');
page.click({tagName: 'SPAN', parentNode: {tagName: 'A', href: a.href, host: a.host, hostname: a.hostname, pathname: a.pathname, search: a.search}});
page.click({tagName: 'DIV', parentNode: null});
assert.deepStrictEqual(page.sent, [['/play/gemp-swccg-server/metrics/click', 'target=wiki&path=%2Farticle']]);

const admin = vm.createContext({});
vm.runInContext(fs.readFileSync(process.argv[2] + '/statisticsAdmin.js', 'utf8'), admin);
assert.strictEqual(admin.StatisticsAdmin.split([4, 1, 3]), '1 guest, 3 members');
assert.strictEqual(admin.StatisticsAdmin.rowName({from: '2026-12-25'}, 0, 'days'), 'Today so far');
assert.ok(/25 Dec/.test(admin.StatisticsAdmin.rowName({from: '2026-12-25'}, 2, 'days')));
assert.strictEqual(admin.StatisticsAdmin.rowName({from: '2026-12-14'}, 1, 'weeks'), 'Week of 14 Dec');
console.log('visitStats ok');
