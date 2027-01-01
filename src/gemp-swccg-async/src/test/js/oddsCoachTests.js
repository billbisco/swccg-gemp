// The tutorial of Never Tell Me The Odds: what it says when, each tip once, and that it points at something.
const assert = require('assert'), C = require(require('path').resolve(process.argv[2]));

const now = {me: {total: 5, warning: 'far', atStake: 0}, them: {total: 5}};
const seen = {};
function next(decision) { const tip = C.forAsk(decision, now, seen); if (tip) seen[tip.id] = true; return tip; }

// the first question: what the game is about, then the numbers, then the choice itself
const activate = {ask: 'activate', options: [{kind: 'activate', value: 0}, {kind: 'activate', value: 1}]};
assert.deepStrictEqual([next(activate), next(activate), next(activate)].map((t) => t.id), ['goal', 'numbers', 'activate']);
assert.strictEqual(next(activate), null, 'each tip once');
assert.ok(C.forAsk(activate, now, {}).next, 'the first tip waits for Next');
assert.ok(!C.forAsk(activate, now, {goal: 1, numbers: 1}).next, 'the tip about the choice goes away with the choice');

// the warning is explained when it first says "close", and says what is at stake
now.me.warning = 'close';
now.me.atStake = 4;
const close = next(activate);
assert.strictEqual(close.id, 'close');
assert.ok(/lose 4 Force/.test(close.text), close.text);

// a turn: the order of the phases first, then what the hand offers
const turn = {ask: 'turn', options: [
    {kind: 'card', action: 'deploy', card: {cardId: 3, title: 'R5-D4 (Arfive-Defour)'}}, {kind: 'card', action: 'deploy', card: {cardId: 4, title: 'Endor Scout Trooper'}},
    {kind: 'card', action: 'deploy', card: {cardId: 5, title: 'A280 Sharpshooter Rifle'}}, {kind: 'draw'}, {kind: 'end'}]};
const order = [];
for (let tip = next(turn); tip; tip = next(turn)) order.push(tip.id);
assert.deepStrictEqual(order, ['phases', 'droid', 'scout', 'weapon', 'draw', 'end']);
assert.ok(/data-card='3'/.test(C.forAsk(turn, now, {phases: 1}).at[0]), 'it points at the droid in hand');

// a Force drain and a shot are explained when they can be done
assert.strictEqual(C.forAsk({ask: 'turn', options: [{kind: 'site', action: 'drain'}, {kind: 'end'}]}, now, {phases: 1}).id, 'drain');
assert.strictEqual(C.forAsk({ask: 'turn', options: [{kind: 'piece', action: 'fire'}, {kind: 'site', action: 'drain'}, {kind: 'end'}]}, now, {phases: 1}).id, 'fire');
for (const ask of ['lose', 'cancel', 'missing', 'before'])
    assert.strictEqual(C.forAsk({ask: ask, options: []}, now, {}).id, ask);
assert.strictEqual(C.forAsk({ask: 'bet'}, now, {}), null);

// what happens: the insert, once
const came = C.forEvent({type: 'insert', amount: 4}, now, {});
assert.ok(came.next && /4 Force/.test(came.text));
assert.ok(/tie/.test(C.forEvent({type: 'insert', amount: 0}, now, {}).text));
assert.strictEqual(C.forEvent({type: 'insert', amount: 4}, now, {insert: true}), null);
assert.strictEqual(C.forEvent({type: 'deploy'}, now, {}), null);
assert.ok(C.LAST.length > 20);
console.log('oddsCoach ok');
