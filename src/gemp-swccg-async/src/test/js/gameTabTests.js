// A running game has one tab: the Hall opens it only when no page shows it.
const assert = require('assert'), fs = require('fs'), vm = require('vm');
const source = fs.readFileSync(process.argv[2], 'utf8');
function browser(options) {
    const held = options.held || [], store = {}, b = {now: 1000, timers: [], requested: []};
    const params = options.params || {};
    b.context = vm.createContext({
        window: {location: {pathname: options.page || '/play/hall.html'}}, getUrlParam: (p) => p in params ? params[p] : null,
        Date: {now: () => b.now}, setTimeout: (f) => b.timers.push(f),
        localStorage: {getItem: (k) => k in store ? store[k] : null, setItem: (k, v) => { store[k] = v; }, removeItem: (k) => { delete store[k]; }},
        navigator: options.noLocks ? {} : {locks: {query: () => Promise.resolve({held: held.map((name) => ({name}))}),
            request: (name, how, run) => { if (how.mode === 'exclusive') return Promise.resolve().then(run); b.requested.push([name, how.mode]); return Promise.resolve(); }}}
    });
    vm.runInContext(source, b.context);
    b.tab = vm.runInContext('GameTab', b.context);
    b.held = held;
    b.asks = async (id, seat) => { let n = 0; b.tab.openUnlessShown(id, seat === undefined ? null : seat, () => n++); await new Promise(setImmediate); return () => n; };
    return b;
}
(async function () {
    assert.strictEqual((await browser({}).asks('a'))(), 1, 'a game without a tab is opened');
    assert.strictEqual((await browser({held: ['gemp.game.a']}).asks('a'))(), 0, 'a refreshed Hall leaves an open game alone');
    assert.strictEqual((await browser({held: ['gemp.game.b']}).asks('a'))(), 1, 'another game does not count');
    assert.strictEqual((await browser({held: ['gemp.game.a.7']}).asks('a', '8'))(), 1, 'the other seat has its own tab');
    assert.strictEqual((await browser({noLocks: true}).asks('a'))(), 1, 'an old browser opens it, as before');

    let b = browser({});
    b.tab.opening('a', null);
    let opened = await b.asks('a');
    assert.strictEqual(opened(), 0, 'its page is still loading');
    b.held.push('gemp.game.a');
    b.timers.shift()(); await new Promise(setImmediate);
    assert.deepStrictEqual([opened(), b.timers.length], [0, 0], 'and has loaded');

    b = browser({});
    b.tab.opening('a', null);
    opened = await b.asks('a');
    b.now += 20000;
    b.timers.shift()(); await new Promise(setImmediate);
    assert.strictEqual(opened(), 1, 'the page never came, so the game is opened');

    // "Play again" on a game's page: the Hall hears of the game before the page does
    b = browser({});
    b.tab.starting(true);
    opened = await b.asks('a');
    b.held.push('gemp.game.a');
    b.timers.shift()(); await new Promise(setImmediate);
    assert.strictEqual(opened(), 0, 'the page that started the game shows it');
    b = browser({});
    b.tab.starting(true);
    opened = await b.asks('a');
    b.now += 7000;
    b.timers.shift()(); await new Promise(setImmediate);
    assert.strictEqual(opened(), 1, 'a start that came to nothing does not keep a game closed');

    assert.deepStrictEqual(browser({page: '/play/lightsaber.html', params: {gameId: 'g'}}).requested, [['gemp.game.g', 'shared']]);
    assert.deepStrictEqual(browser({page: '/play/game.html', params: {gameId: 'g', participantId: '7'}}).requested, [['gemp.game.g.7', 'shared']]);
    // every page that loads this script shows a game, except the Hall
    const web = require('path').join(__dirname, '../../main/web');
    const pages = fs.readdirSync(web).filter((f) => f.endsWith('.html') && f !== 'hall.html' && fs.readFileSync(web + '/' + f, 'utf8').includes('js/gemp-016/gameTab.js'));
    assert.ok(pages.includes('senate-battle.html') && pages.includes('asteroids.html') && pages.includes('odds.html') && pages.length >= 5, pages.join());
    for (const page of pages)
        assert.deepStrictEqual(browser({page: '/play/' + page, params: {gameId: 'g'}}).requested, [['gemp.game.g', 'shared']], page);
    assert.deepStrictEqual(browser({page: '/play/game.html'}).requested, [], 'a replay is not a running game');
    assert.deepStrictEqual(browser({params: {gameId: 'g'}}).requested, [], 'the Hall holds nothing');
})().catch((e) => { console.error(e); process.exit(1); });
