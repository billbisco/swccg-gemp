// The sabacc table page's own rules: run with node. Exits non-zero on the first failure. argv: js/gemp-016
const assert = require('assert');
const fs = require('fs');
const path = require('path');
const vm = require('vm');
const dir = process.argv[2] || path.join(__dirname, '../../main/web/js/gemp-016');
const same = (a, b) => assert.deepStrictEqual(JSON.parse(JSON.stringify(a)), b);

const context = vm.createContext({document: {}, $: () => ({ready: () => {}})});
for (const file of ['sabaccTable.js', 'sabaccShowdown.js'])
    vm.runInContext(fs.readFileSync(path.join(dir, file), 'utf8'), context, {filename: file});
const {SabaccTablePage, SabaccShowdown} = context;
const T = SabaccTablePage.prototype;

//test1: a scripted hand takes one exact bet; "all" is everything the server allows; anywhere else you bet as you like
const bet = {text: 'Hand 1: choose your bet (1 to 30000)', params: {max: ['30000']}};
const scripted = (step) => ({prologue: {step}});
assert.strictEqual(T.exactBet(scripted({do: 'bet', answer: '40'}), bet), 40);
assert.strictEqual(T.exactBet(scripted({do: 'bet', answer: 'all'}), bet), 30000);
assert.strictEqual(T.exactBet(scripted({do: 'bet'}), bet), null);
assert.strictEqual(T.exactBet(scripted({do: 'draw', answer: '40'}), bet), null);
assert.strictEqual(T.exactBet(scripted({do: 'bet', answer: '40'}), {text: 'Do you want to draw another sabacc card?'}), null);
assert.strictEqual(T.exactBet({}, bet), null);
assert.strictEqual(T.exactBet(scripted(null), null), null);

//test2: a row of cards never gets wider than its place, and keeps its usual spacing when there is room
for (let count = 1; count <= 12; count++) {
    const overlap = T.overlapFor(count, 118, 22, 544);
    assert.ok(118 + (count - 1) * (118 - overlap) <= 544, count + ' cards');
    assert.ok(overlap >= 22 && overlap < 118);
}
assert.strictEqual(T.overlapFor(3, 118, -8, 580), -8);
assert.strictEqual(T.tilt(0, 1, 6, 9), 0);
assert.strictEqual(T.tilt(5, 6, 6, 9), 9);

//test3: the dealer's cards count as face up only when revealed, or at the last hand's showdown
const cards = [{blueprintId: '1_1'}];
assert.strictEqual(T.dealerFaceUp({handInProgress: true, dealerHand: {count: 2, revealed: false}}), null);
assert.strictEqual(T.dealerFaceUp({handInProgress: true, hand: 2, dealerHand: {count: 2}, lastResult: {hand: 1, dealerCards: cards}}), null);
assert.strictEqual(T.dealerFaceUp({hand: 1, dealerHand: {count: 0}, lastResult: {hand: 1, dealerCards: cards}}), cards);

//test4: a swapped card is staged once, before its result; not after a reload, nor over a result already shown
const five = {blueprintId: '5_1', value: 5}, six = {blueprintId: '6_1', value: 6}, other = {blueprintId: '5_2', value: 5};
const swap = {index: 1, from: five, to: six, totalBefore: 10, totalAfter: 11, tell: 'Quick hands'};
const over = (more, view) => ({hand: 3, balance: 0, says: [{id: 9}], decision: {id: '1'}, finished: true, prologue: {coach: 'x', step: {}, sceneAfter: {}, portrait: 'dark.jpg'},
    lastResult: {hand: 3, winner: 'dealer', change: -200, punterTotal: 10, dealerTotal: 11, dealerCards: [other, six], swap, ...more}, ...view});
const never = () => false, saw = (...what) => (hand, w) => hand === 3 && what.includes(w);
assert.strictEqual(SabaccShowdown.toPlay(over(), never), 'swap');
assert.strictEqual(SabaccShowdown.toPlay(over(), saw('swap')), null);
assert.strictEqual(SabaccShowdown.toPlay(over(), saw('result')), null);
assert.strictEqual(SabaccShowdown.toPlay(over({swap: null}), never), null);
assert.strictEqual(SabaccShowdown.toPlay(over({}, {handInProgress: true, hand: 4}), never), null);
//test5: before a call it is the swap; after the right call it is the way back
assert.strictEqual(SabaccShowdown.toPlay(over({callPending: true}), never), 'swap');
assert.strictEqual(SabaccShowdown.toPlay(over({winner: 'punter'}), saw('swap', 'result')), 'back');
assert.strictEqual(SabaccShowdown.toPlay(over({winner: 'punter'}), saw('swap', 'back')), null);

//test6: while it is staged nothing in the view tells the outcome
const staged = SabaccShowdown.stagedView(over(), 'swap', null);
same(staged.lastResult.dealerCards, [other, five]);
assert.strictEqual(staged.lastResult.dealerTotal, 10);
assert.strictEqual(staged.balance, 200, 'the purse before the hand');
same([staged.says, staged.decision, staged.finished, staged.lastResult.change, staged.lastResult.swap, staged.lastResult.winner], [[], null, false, 0, null, 'draw']);
same([staged.prologue.coach, staged.prologue.sceneAfter], [null, null]);
same(SabaccShowdown.headline(staged.lastResult), {title: '10 against 10', line: 'A tie'});
assert.strictEqual(SabaccShowdown.stagedView(over(), 'swap', {hand: 2, balance: 150, prologue: {}}).prologue.portrait, null, "the next hand's face waits");
const owing = SabaccShowdown.stagedView(over({}, {prologue: {debt: 40000, putDown: 5, lent: 5}}), 'swap', {hand: 3, balance: 150, prologue: {debt: 20000}});
same([owing.balance, owing.prologue.debt, owing.prologue.putDown], [150, 20000, null]);
assert.strictEqual(SabaccShowdown.stagedView(over({}, {prologue: {debt: 40000}}), 'swap', null).prologue.debt, null, 'a debt the hand may have made');
//test7: caught, the turn back starts from the 6, and the 5 is what stays
const caught = over({winner: 'punter', change: 200});
same(SabaccShowdown.stagedView(caught, 'back', null).lastResult.dealerCards, [other, six]);
same(SabaccShowdown.settled(caught).lastResult.dealerCards, [other, five]);
assert.strictEqual(SabaccShowdown.settled(caught).lastResult.dealerTotal, 10);
same(SabaccShowdown.settled(over()).lastResult.dealerCards, [other, six]);

//test8: the scene after the hand starts once, and only when the staging has ended; views that come meanwhile change nothing
{
    let now = 0, timers = [], played = [];
    // jQuery, as far as it goes: everything can be called and gives itself back; nothing is there, nothing is drawn
    const $ = new Proxy(function () {}, {
        get: (_t, key) => key === 'length' ? 0 : typeof key === 'symbol' ? undefined : $,
        apply: () => $
    });
    const page = vm.createContext({
        $, console, document: {getElementById: () => ({addEventListener: () => {}, removeEventListener: () => {}})},
        window: {location: {}}, getUrlParam: () => null, Image: function () {},
        Card: {getImageUrl: () => null}, Date: function () { this.getTime = () => now; },
        SabaccScenes: {play: (scene) => played.push([scene, page.table.showdownBusy, now]), fill: (t) => t, music: {stop: () => {}}},
        setTimeout: (run, ms) => { timers.push({run, at: now + (ms || 0)}); return timers.length; },
        clearTimeout: (id) => { if (timers[id - 1]) timers[id - 1].done = true; }
    });
    const load = (file) => vm.runInContext(fs.readFileSync(path.join(dir, file), 'utf8'), page, {filename: file});
    page.CampaignHost = {game: {hosted: false, whenShown: (what) => what()}}; // campaignHost.js, for a table opened by itself
    load('sabaccTable.js');
    page.SabaccTablePage.prototype.draw = () => {}; // the table itself
    load('sabaccShowdown.js');
    load('sabaccPrologueTable.js');
    const run = (until) => {
        for (;;) {
            const next = timers.filter((t) => !t.done && t.at <= until).sort((a, b) => a.at - b.at)[0];
            if (!next) break;
            next.done = true;
            now = next.at;
            next.run();
        }
        now = until;
    };
    const scene = {beats: [{text: 'You had a five.'}]};
    const table = page.table = Object.assign(Object.create(page.SabaccTablePage.prototype), {gameId: 'g', lastSayId: 0, view: {hand: 3, balance: 200}, $: () => $});
    const end = table.endShowdown;
    let ended = null;
    table.endShowdown = function () { ended = now; return end.call(this); };
    const view = () => over({}, {says: [], prologue: {sceneAfter: scene, sceneAfterKey: 'lando/2/after'}});
    table.showView(view());
    for (let t = 500; t <= 5000; t += 500) {
        run(t);
        table.showView(view());
        assert.strictEqual(played.length, 0);
        assert.strictEqual(table.showdownBusy, true);
    }
    run(30000);
    assert.ok(ended > 6000 && ended < 9000, 'unhurried: ' + ended);
    table.showView(view());
    run(60000);
    assert.strictEqual(played.length, 1);
    same(played[0][0], scene);
    assert.ok(!played[0][1] && played[0][2] >= ended);
}

//test: a bet over the dealer's last credits gets the dealer's own answer, a new one each time; any other limit is told plainly
{
    const said = [], told = [];
    const lines = [{say: 'a', mood: 'angry'}, {say: 'b', means: 'bb', mood: 'smug'}];
    const at = (view) => Object.assign(Object.create(T), {view, showSay: (...l) => said.push(l), toast: (t) => told.push(t)});
    const page = at({balance: 60, currency: 'credits', campaign: {bankLeft: 4, overBank: lines}});
    page.tooMuch(4);
    page.tooMuch(4);
    same(said.map((l) => l[0]).sort(), ['a', 'b']);
    same(told, []);
    at({balance: 60, currency: 'credits', campaign: {bankLeft: 90, overBank: lines}}).tooMuch(20);
    at({balance: 12, currency: 'credits', campaign: {bankLeft: 90, overBank: lines}}).tooMuch(12);
    same(told, ['The most you can bet here is 20 credits.', "That's all you have: 12 credits."]);
    assert.strictEqual(said.length, 2);
}

//test: ViewMode per-game storage, tablet-defaults-mobile, query override, and orientation with open keyboard (ticket 1961, #1962)
{
    const storeMap = {};
    const store = {
        getItem: (k) => (k in storeMap ? storeMap[k] : null),
        setItem: (k, v) => { storeMap[k] = String(v); },
        removeItem: (k) => { delete storeMap[k]; }
    };
    const ctx = vm.createContext({window: {localStorage: store, location: {search: ''}}});
    vm.runInContext(fs.readFileSync(path.join(dir, 'viewMode.js'), 'utf8'), ctx, {filename: 'viewMode.js'});
    const VM = ctx.ViewMode;

    // Per-game isolation: Sabacc and Hall store separate choices
    assert.strictEqual(VM.key('sabacc'), 'gempViewMode.sabacc');
    assert.strictEqual(VM.key('hall'), 'gempViewMode.hall');
    assert.strictEqual(VM.resolve('sabacc', 412, 915, {touch: true, store}).active, 'mobile');
    assert.strictEqual(VM.resolve('sabacc', 412, 915, {touch: true, store}).orientation, 'upright');
    VM.set('sabacc', 'desktop', store);
    assert.strictEqual(VM.resolve('sabacc', 412, 915, {touch: true, store}).active, 'desktop');
    assert.strictEqual(VM.resolve('hall', 412, 915, {touch: true, store}).active, 'mobile'); // independent!
    VM.set('sabacc', 'auto', store);
    assert.strictEqual(VM.get('sabacc', store), 'auto');

    // Tablet (820x1180 touch) defaults to mobile under Automatic
    assert.strictEqual(VM.autoDefault(820, 1180, {touch: true}), 'mobile');
    assert.strictEqual(VM.resolve('sabacc', 820, 1180, {touch: true, store}).active, 'mobile');
    assert.strictEqual(VM.resolve('sabacc', 820, 1180, {touch: true, store}).orientation, 'upright');

    // Desktop (1440x900 non-touch) defaults to desktop under Automatic
    assert.strictEqual(VM.autoDefault(1440, 900, {touch: false}), 'desktop');
    assert.strictEqual(VM.resolve('sabacc', 1440, 900, {touch: false, store}).active, 'desktop');

    // Landscape phone (915x412) picks side; portrait phone with soft keyboard (412x360) stays upright
    assert.strictEqual(VM.resolve('sabacc', 915, 412, {touch: true, store}).orientation, 'side');
    assert.strictEqual(VM.resolve('sabacc', 412, 360, {touch: true, store}).orientation, 'upright');

    // URL query override (?viewMode=desktop)
    assert.strictEqual(VM.resolve('sabacc', 412, 915, {touch: true, store, search: '?gameId=1&viewMode=desktop'}).active, 'desktop');
}

//test: phoneSizes computes sane card dimensions for upright phone, sideways phone, and tablet (ticket 1961)
{
    const p = Object.create(T);
    const up = p.phoneSizes(412, 915, false);
    assert.ok(up.hand >= 60 && up.hand <= 120 && up.dealer >= 40 && up.dealer <= 80, JSON.stringify(up));
    const side = p.phoneSizes(915, 412, true);
    assert.ok(side.hand >= 56 && side.hand <= 110 && side.dealer >= 40 && side.dealer <= 80, JSON.stringify(side));
    const tab = p.phoneSizes(820, 1180, false);
    assert.ok(tab.hand >= up.hand && tab.handWidth >= up.handWidth, JSON.stringify(tab));
}

//test: Call the cheat? auto-closes any open mobile sheet so dealer cards are immediately tappable (ticket 1961)
{
    const closed = [];
    const fakeEl = () => {
        const el = {ready: () => el, empty: () => el, append: () => el, prepend: () => el, text: () => el, addClass: () => el, bind: () => el};
        return el;
    };
    const ctx = vm.createContext({document: {}, $: () => fakeEl()});
    vm.runInContext(fs.readFileSync(path.join(dir, 'sabaccTable.js'), 'utf8'), ctx, {filename: 'sabaccTable.js'});
    const page = Object.assign(Object.create(ctx.SabaccTablePage.prototype), {
        sheetOpen: 'rules',
        sheet: (name) => { closed.push(name); page.sheetOpen = name; },
        $: () => fakeEl(),
        moneyIcon: () => fakeEl(),
        decide: () => {}
    });
    page.drawControls({role: 'punter', balance: 500, currency: 'credits', hand: 1, handInProgress: true, table: {dealer: 'Lando'}},
        {id: 7, type: 'MULTIPLE_CHOICE', text: 'Call the cheat?', params: {results: ['Call the cheat', 'Let it go']}});
    same(closed, [null]);
    assert.strictEqual(page.sheetOpen, null);
}

//test: upright titles can drop the repeated "Sabacc" while other views keep the full title (#1961)
{
    const fake = () => {
        const el = {parts: [], cls: '', textContent: ''};
        el.empty = () => { el.parts = []; el.textContent = ''; return el; };
        el.attr = (k, v) => { el[k] = v; return el; };
        el.text = (v) => { el.textContent = v; return el; };
        el.append = (child) => { el.parts.push(child); return el; };
        return el;
    };
    const root = fake();
    const ctx = vm.createContext({document: {}, $: (html) => {
        const el = fake();
        el.cls = String(html).indexOf('sb-game-suffix') >= 0 ? 'suffix' : '';
        el.ready = () => el;
        return el;
    }});
    vm.runInContext(fs.readFileSync(path.join(dir, 'sabaccTable.js'), 'utf8'), ctx, {filename: 'sabaccTable.js'});
    const page = Object.assign(Object.create(ctx.SabaccTablePage.prototype), {$: () => root});
    page.titleText('Cloud City Sabacc');
    same(root.parts.map(x => [x.cls, x.textContent]), [['', 'Cloud City'], ['suffix', ' Sabacc']]);
    assert.strictEqual(root.title, 'Cloud City Sabacc');
    page.titleText('The Massassi outpost');
    assert.strictEqual(root.textContent, 'The Massassi outpost');
    page.titleText(' Sabacc');
    assert.strictEqual(root.textContent, 'Sabacc');
}

//test: calling Lando's cheat: the changed card answers as the finger lands, another card costs nothing, and the seconds
// run from the first time it is asked, however often the table draws itself again
{
    let clock = 1000, timers = [];
    const ctx = vm.createContext({document: {}, Date: function () { this.getTime = () => clock; },
        setTimeout: (fn, ms) => { timers.push({fn, ms}); return timers.length; }, clearTimeout: (id) => { if (id) timers[id - 1].off = true; }});
    const box = (i) => {
        const el = {handlers: {}, classes: {}, attrs: {'data-dealer-card': String(i), 'data-big-card': '1_1'}, tap: 0};
        el.attr = (k) => el.attrs[k]; el.removeAttr = (k) => { delete el.attrs[k]; return el; };
        el.addClass = (c) => { el.classes[c] = true; return el; }; el.removeClass = (c) => { delete el.classes[c]; return el; };
        el.toggleClass = (c, on) => { if (on) el.classes[c] = true; else delete el.classes[c]; return el; };
        el.children = () => ({length: el.tap}); el.append = () => { el.tap++; return el; };
        el.unbind = () => { el.handlers = {}; return el; };
        el.bind = (names, fn) => { names.split(' ').forEach((n) => { el.handlers[n.split('.')[0]] = fn; }); return el; };
        return el;
    };
    const boxes = [box(0), box(1), box(2)];
    ctx.$ = (x) => typeof x === 'function' ? null : x && x.handlers ? x : {ready: () => {}};
    vm.runInContext(fs.readFileSync(path.join(dir, 'sabaccTable.js'), 'utf8'), ctx, {filename: 'sabaccTable.js'});
    const said = [];
    const page = Object.assign(Object.create(ctx.SabaccTablePage.prototype), {
        $: () => ({each: (fn) => boxes.forEach((b) => fn.call(b))}), decide: (id, v) => said.push([id, v])});
    const e = {preventDefault: () => {}, stopPropagation: () => {}};
    assert.strictEqual(page.armCheatTap({id: '7'}, 2), 8000);
    clock += 3000;
    assert.strictEqual(page.armCheatTap({id: '7'}, 2), 5000);
    assert.deepStrictEqual(timers.filter((t) => !t.off).map((t) => t.ms), [5000]);
    assert.deepStrictEqual(boxes.map((b) => [!!b.classes['sb-cheat-changed'], b.tap]), [[false, 0], [false, 0], [true, 1]]);
    assert.ok(!('data-big-card' in boxes[2].attrs), 'a tap never opens the card large instead');
    boxes[0].handlers.pointerdown(e);
    same(said, []);
    boxes[2].handlers.pointerdown(e);
    same(said, [['7', '0']]);
    timers.filter((t) => !t.off && t.ms === 5000)[0].fn();
    same(said[1], ['7', '1']);
    assert.strictEqual(page.armCheatTap({id: '8'}, 1), 8000);
}

console.log('sabacc table: ok');

// a table of two people: who got up early gives it to the other
const ends = (won, net) => T.peopleEnd({won, punter: 'Me', role: 'punter', table: {dealer: 'Rey'}}, net);
same(ends('Me', 30), {title: 'You win the table', line: null});
same(ends('Me', 0), {title: 'You win the table', line: 'Rey left the table.'});
same(ends('Rey', 20), {title: 'Rey wins the table', line: 'You left the table.'});
same(ends('Rey', -100), {title: 'Rey wins the table', line: null});

//test: somebody watching an empty table is told what it waits for, and a visitor is not called by their id
{
    const at = (more) => ({role: 'spectator', punter: 'Lisa', phase: 'bet', table: {}, ...more});
    assert.strictEqual(T.playerName(at()), 'Lisa');
    assert.strictEqual(T.playerName(at({punter: 'guest-z6RPSHwNGcEv'})), 'a visitor');
    assert.strictEqual(T.watchingHint(at()), 'Waiting for Lisa to bet. The cards are dealt after the bet.');
    assert.strictEqual(T.watchingHint(at({punter: 'guest-z6RPSHwNGcEv'})), 'Waiting for the visitor to bet. The cards are dealt after the bet.');
    assert.strictEqual(T.watchingHint(at({phase: 'hand'})), 'The cards are being shuffled.');
}
