// The Mobile / Desktop switch of a page (#1962): js/gemp-016/viewMode.js. Run: node viewModeTests.js. How it looks: tools/view-switch-check.py.
const assert = require('assert'), fs = require('fs'), path = require('path'), vm = require('vm');
const WEB = path.join(__dirname, '..', '..', 'main', 'web');
const ViewMode = (() => {
    const ctx = vm.createContext({});
    vm.runInContext(fs.readFileSync(path.join(WEB, 'js/gemp-016/viewMode.js'), 'utf8'), ctx, {filename: 'viewMode.js'});
    return ctx.ViewMode;
})();
const OWN = 'width=device-width, initial-scale=1';
const IPHONE = 'Mozilla/5.0 (iPhone; CPU iPhone OS 18_0 like Mac OS X) Mobile/15E148 Safari', MAC = 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) Safari';

/** A browser that obeys the viewport line: w x h is the screen; ignores: one that always gives a page 980. */
function phone(w, h, more) {
    more = Object.assign({ua: IPHONE, touch: 5, coarse: true, search: '', store: {}}, more);
    const marks = new Set(), style = {}, listeners = {};
    const meta = {content: OWN, getAttribute: () => meta.content, setAttribute: (n, v) => { meta.content = v; }};
    const width = () => more.ignores ? 980 : Number((/width=(\d+)/.exec(meta.content) || [])[1]) || win.w;
    const win = {
        w, h, screen: {width: w, height: h}, devicePixelRatio: 3, location: {search: more.search},
        localStorage: {getItem: (k) => k in more.store ? more.store[k] : null, setItem: (k, v) => { more.store[k] = v; }},
        navigator: {userAgent: more.ua, maxTouchPoints: more.touch}, matchMedia: (q) => ({matches: more.coarse && /coarse/.test(q)}),
        addEventListener: (n, f) => { listeners[n] = f; }, setTimeout: () => 0, get innerHeight() { return Math.round(win.h * width() / win.w); }
    };
    win.visualViewport = {get scale() { return win.w / width(); }, get width() { return width(); }};
    win.parent = more.framed ? {} : win;
    win.document = {readyState: 'loading', addEventListener: () => {}, querySelector: () => more.bare ? null : meta,
        documentElement: {get clientWidth() { return width(); }, style: {setProperty: (n, v) => { style[n] = v; }},
            classList: {contains: (c) => marks.has(c), toggle: (c, on) => { if (on) marks.add(c); else marks.delete(c); }}}};
    return {win, meta, marks, style, store: more.store};
}

// which devices have the switch: those that draw a page in a window of its own size
{
    const device = (ua, touch, coarse) => ViewMode.isHandheld({navigator: {userAgent: ua, maxTouchPoints: touch}, matchMedia: () => ({matches: coarse})});
    assert.ok(device(IPHONE, 5, true));
    assert.ok(device('Mozilla/5.0 (Linux; Android 15; Pixel 9) Chrome Mobile', 5, true));
    assert.ok(device('Mozilla/5.0 (X11; Linux x86_64) Chrome', 5, true), 'an Android phone that asks for the desktop site');
    assert.ok(device(MAC, 5, false), 'an iPad says that it is a Mac');
    assert.ok(!device(MAC, 0, false));
    assert.ok(!device('Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome', 10, true), 'a laptop with a touch screen ignores the viewport line');
    assert.ok(!device('Mozilla/5.0 (X11; CrOS x86_64) Chrome', 10, true));
}

// as wide as a computer, and high enough for a page when the phone lies on its side
assert.strictEqual(ViewMode.desktopWidth(390, 844), 1180);
assert.strictEqual(ViewMode.desktopWidth(1366, 1024), 1366);
{
    const wide = ViewMode.desktopWidth(844, 390), drawn = wide / 844;
    assert.ok(Math.abs((390 - 56) * drawn - 620) < 2, String(wide));
}

// nothing forbids enlarging, and the page's own line comes back
for (const view of ['mobile', 'desktop', 'native'])
    assert.ok(!/scalable|maximum|minimum/.test(ViewMode.viewportFor(view, 390, 844, OWN)));
assert.strictEqual(ViewMode.viewportFor('mobile', 390, 844, OWN), OWN);
assert.strictEqual(ViewMode.viewportFor('desktop', 390, 844, OWN + ', viewport-fit=cover'), 'width=1180, viewport-fit=cover');

// there and back, kept for this game alone
{
    const p = phone(390, 844), page = ViewMode.adopt('podrace', p.win);
    assert.strictEqual(p.meta.content, OWN);
    assert.ok(p.marks.has('gv-hand') && !p.marks.has('gv-desktop'));
    assert.deepStrictEqual(p.store, {}, 'nothing is kept until somebody chooses');
    page.pick('desktop');
    assert.strictEqual(p.meta.content, 'width=1180');
    assert.ok(p.marks.has('gv-desktop') && !p.marks.has('gv-hand'));
    assert.strictEqual(p.style['--gv-strip'], Math.ceil(56 * 1180 / 390) + 'px');
    assert.ok(p.win.devicePixelRatio < 1.1, 'a page drawn small has no more points than the screen');
    assert.deepStrictEqual(p.store, {'gempViewMode.podrace': 'desktop'});
    // turned: wider, so that the page has its height
    Object.assign(p.win, {w: 844, h: 390});
    page.apply();
    assert.ok(Math.abs(parseInt(p.meta.content.slice(6)) - ViewMode.desktopWidth(844, 390)) < 4, p.meta.content);
    // the browser's bar goes: the same page
    const line = p.meta.content;
    p.win.h = 420;
    page.apply();
    assert.strictEqual(p.meta.content, line);
    page.pick('mobile');
    assert.strictEqual(p.meta.content, OWN);
    assert.strictEqual(p.win.devicePixelRatio, 3);
}
{
    const store = {'gempViewMode.podrace': 'desktop'};
    const open = (game, search) => { const p = phone(390, 844, {store, search}); return [ViewMode.adopt(game, p.win), p]; };
    assert.ok(open('podrace')[1].marks.has('gv-desktop'));
    assert.ok(!open('odds')[1].marks.has('gv-desktop'));
    const [page, p] = open('podrace', '?viewMode=mobile');
    assert.ok(!p.marks.has('gv-desktop'));
    page.pick('desktop');  // pressed: that counts, not the address
    assert.ok(p.marks.has('gv-desktop'));
}

// a game in a frame: the window is the phone's while it is there
{
    const p = phone(390, 844, {store: {'gempViewMode.sabacccampaign': 'desktop'}});
    ViewMode.adopt('sabacccampaign', p.win);
    ViewMode.pause(true);
    assert.strictEqual(p.meta.content, OWN);
    ViewMode.pause(false);
    assert.strictEqual(p.meta.content, 'width=1180');
    const inside = phone(390, 844, {framed: true, store: {'gempViewMode.podrace': 'desktop'}});
    ViewMode.adopt('podrace', inside.win);
    assert.strictEqual(inside.meta.content, OWN);
    assert.strictEqual(inside.marks.size, 0);
}

// a computer, whatever is kept, and a page without a viewport line
for (const more of [{ua: MAC, touch: 0, coarse: false}, {bare: true}]) {
    const p = phone(1440, 900, Object.assign({store: {'gempViewMode.hall': 'desktop'}}, more));
    ViewMode.adopt('hall', p.win);
    assert.strictEqual(p.meta.content, OWN);
    assert.strictEqual(p.marks.size, 0);
}

// the browser itself was asked for the desktop site: Automatic is Desktop then
{
    const p = phone(412, 915, {ua: 'Mozilla/5.0 (X11; Linux x86_64) Chrome', ignores: true});
    ViewMode.adopt('hall', p.win);
    assert.ok(p.marks.has('gv-desktop'));
}

// every page that has the switch: its own game, the line, the button, the choice, and no ban on enlarging
{
    const games = {}, all = fs.readdirSync(WEB).filter((f) => f.endsWith('.html'));
    for (const file of all) {
        const text = fs.readFileSync(path.join(WEB, file), 'utf8'), game = (/ViewMode\.adopt\("(\w+)"\)/.exec(text) || [])[1];
        assert.ok(!/user-scalable|maximum-scale/.test(text), file);
        if (!game)
            continue;
        assert.ok(!games[game], game);
        games[game] = file;
        assert.ok(text.indexOf('name="viewport"') > 0 && text.indexOf('name="viewport"') < text.indexOf('ViewMode.adopt'), file + ': the viewport line comes first');
        assert.ok(text.includes('css/gemp-001/viewMode.css') && /gv-to-desktop/.test(text) && /gv-menu" hidden>.*gv-choice/.test(text), file);
    }
    assert.deepStrictEqual(Object.keys(games).sort(), ['asteroids', 'hall', 'lightsaber', 'odds', 'podrace', 'podraceeight', 'sabacccampaign', 'sabaccfull', 'senate', 'senatebattle', 'womphunt']);
}
console.log('viewModeTests: ok');
