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

//test9: which windows get the table made for a phone; an open keyboard doesn't turn it on its side
for (const [w, h, layout] of [[402, 681, 'upright'], [320, 568, 'upright'], [402, 375, 'upright'], [756, 352, 'side'], [780, 275, 'side'], [568, 320, 'side'],
        [744, 1059, null], [744, 582, null], [1133, 670, null], [1133, 368, null], [984, 1016, null], [1366, 650, null], [1440, 500, null]])
    assert.strictEqual(T.phoneLayout(w, h), layout, w + 'x' + h);
for (const [layout, w, h] of [['upright', 320, 568], ['upright', 402, 681], ['side', 568, 320], ['side', 780, 275], ['side', 838, 390]]) {
    const s = T.phoneSizes(layout, w, h), wide = (n) => s.hand + (n - 1) * (s.hand - T.overlapFor(n, s.hand, 22, s.handWidth));
    assert.ok(s.hand >= 64 && s.handWidth > s.hand + 50, 'room for a hand on ' + w + 'x' + h);
    for (let n = 1; n <= 10; n++) assert.ok(wide(n) <= s.handWidth, n + ' cards on ' + w + 'x' + h);
}

console.log('sabacc table: ok');
