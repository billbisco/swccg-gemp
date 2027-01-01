// The tutorial of Never Tell Me The Odds: what it says when, each tip once, and that it points at something.
const assert = require('assert'), C = require(require('path').resolve(process.argv[2]));

const now = {me: {seat: 'a', total: 0, places: 0, atStake: 0}, them: {seat: 'b', total: 0}};
const seen = {};
function next(decision) { const tip = C.forAsk(decision, now, seen); if (tip) seen[tip.id] = true; return tip; }

// the first question: what the game is about, then the choice itself
const activate = {ask: 'activate', options: [{kind: 'activate', value: 0}, {kind: 'activate', value: 1}]};
assert.deepStrictEqual([next(activate), next(activate)].map((t) => t.id), ['goal', 'activate']);
assert.strictEqual(next(activate), null, 'each tip once');
assert.ok(C.forAsk(activate, now, {}).next, 'the first tip waits for Next');
assert.ok(!C.forAsk(activate, now, {goal: 1}).next, 'the tip about the choice goes away with the choice');

// the odds are explained when an insert is first in the player's deck, with what is at stake
now.me.places = 11;
now.me.atStake = 4;
const odds = next(activate);
assert.strictEqual(odds.id, 'odds');
assert.ok(/11 cards/.test(odds.text) && /lose 4 Force/.test(odds.text), odds.text);

// a turn: the order of the phases first, then what the hand offers; the insert once there are numbers on table
const turn = {ask: 'turn', options: [
    {kind: 'card', action: 'deploy', card: {cardId: 3, title: '8D8'}}, {kind: 'card', action: 'deploy', card: {cardId: 4, title: 'Endor Scout Trooper'}},
    {kind: 'card', action: 'insert', card: {cardId: 6, title: 'Never Tell Me The Odds'}}, {kind: 'card', action: 'deploy', card: {cardId: 7, title: 'LIN-V8K (Elleyein-Veeatekay)'}},
    {kind: 'card', action: 'deploy', card: {cardId: 5, title: 'A280 Sharpshooter Rifle'}}, {kind: 'draw'}, {kind: 'end'}]};
const order = [];
for (let tip = next(turn); tip; tip = next(turn)) { order.push(tip.id); if (tip.id === 'droid') now.me.total = 5; }
assert.deepStrictEqual(order, ['phases', 'droid', 'insert', 'scout', 'lin', 'weapon', 'draw', 'end']);
assert.ok(/data-card='3'/.test(C.forAsk(turn, now, {phases: 1}).at[0]), 'it points at the droid in hand');
assert.ok(/is a 5/.test(C.forAsk(turn, now, {phases: 1}).text));
assert.strictEqual(C.forAsk({ask: 'turn', options: [{kind: 'card', action: 'deploy', card: {cardId: 9, title: 'Timer Mine'}}, {kind: 'end'}]}, now, {phases: 1}).id, 'mine');

// a Force drain and a shot are explained when they can be done
assert.strictEqual(C.forAsk({ask: 'turn', options: [{kind: 'site', action: 'drain'}, {kind: 'end'}]}, now, {phases: 1}).id, 'drain');
assert.strictEqual(C.forAsk({ask: 'turn', options: [{kind: 'piece', action: 'fire'}, {kind: 'site', action: 'drain'}, {kind: 'end'}]}, now, {phases: 1}).id, 'fire');
for (const ask of ['lose', 'cancel', 'missing'])
    assert.strictEqual(C.forAsk({ask: ask, options: []}, now, {}).id, ask);
assert.strictEqual(C.forAsk({ask: 'mine', options: []}, now, {}).id, 'mineHit');
assert.strictEqual(C.forAsk({ask: 'bet'}, now, {}), null);

// what happens: the insert, once
const came = C.forEvent({type: 'insert', amount: 4}, now, {});
assert.ok(came.next && /4 Force/.test(came.text));
assert.ok(/tie/.test(C.forEvent({type: 'insert', amount: 0}, now, {}).text));
assert.strictEqual(C.forEvent({type: 'insert', amount: 4}, now, {insert: true}), null);
assert.strictEqual(C.forEvent({type: 'deploy'}, now, {}), null);
assert.strictEqual(C.forEvent({type: 'insertIn', into: 'a'}, now, {}).id, 'insertIn');
assert.strictEqual(C.forEvent({type: 'insertIn', into: 'b'}, now, {}), null, 'their deck: no pause');
assert.strictEqual(C.forEvent({type: 'explode', mine: true, number: 2}, now, {}).id, 'explodeMine');
assert.ok(C.LAST.length > 20);
console.log('oddsCoach ok');
