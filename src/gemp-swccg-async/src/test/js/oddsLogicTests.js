// What the page of Never Tell Me The Odds works out: the order of events, the line about the totals, the warning, where choices go.
const assert = require('assert'), L = require(require('path').resolve(process.argv[2]));

const events = [{id: 3, type: 'turn'}, {id: 1, type: 'activate'}, {id: 2, type: 'insert'}];
assert.deepStrictEqual(L.pending(events, 1).map((e) => e.id), [2, 3]);
assert.strictEqual(L.newestId(events), 3);
assert.strictEqual(L.newestId([]), 0);
assert.ok(L.time({type: 'insert'}) >= 4000, 'time to read the totals');
assert.strictEqual(L.time({type: 'endTurn'}), 0);
assert.strictEqual(L.time({type: 'drawCard'}), 0);

// what an insert would do now, for the player and for somebody who watches
assert.strictEqual(L.oddsLine(9, 5), 'You 9, them 5: they would lose 4');
assert.strictEqual(L.oddsLine(5, 9), 'You 5, them 9: you would lose 4');
assert.strictEqual(L.oddsLine(7, 7), 'You 7, them 7: a tie, nobody would lose');
assert.strictEqual(L.oddsLineOf({name: 'Han Solo', total: 5}, {name: 'Grand Moff Tarkin', total: 9}), 'Han Solo 5, Grand Moff Tarkin 9: Han Solo would lose 4');
assert.strictEqual(L.oddsLineOf({name: 'Han Solo', total: 5}, {name: 'Grand Moff Tarkin', total: 5}), 'Han Solo 5, Grand Moff Tarkin 5: a tie');

// the warning is rough: four words for where the insert is, never a number
assert.deepStrictEqual(['none', 'far', 'close', 'now', undefined].map((b) => L.warning(b).level), ['none', 'far', 'close', 'now', 'none']);
for (const band of ['none', 'far', 'close', 'now'])
    assert.ok(!/\d/.test(L.warning(band).text), 'no number in: ' + L.warning(band).text);

const view = {active: 'a', sides: [{seat: 'a', life: 20, force: 2, total: 5}, {seat: 'b', life: 18, force: 1, total: 9}]};
const now = L.standing(view);
L.apply(now, {type: 'lose', seat: 'a', life: {a: 19, b: 18}, force: {a: 2, b: 1}, totals: {a: 5, b: 9}});
assert.strictEqual(now.life.a, 19);
L.apply(now, {type: 'turn', seat: 'b'});
assert.strictEqual(now.active, 'b');

// where the choices of a turn go: on a card in hand, on a character on table, at a site, or among the buttons
const sorted = L.sort({ask: 'turn', options: [
    {kind: 'card', action: 'deploy', card: {cardId: 7}, site: 0}, {kind: 'card', action: 'deploy', card: {cardId: 7}, site: 1},
    {kind: 'piece', action: 'fire', by: 12, target: 30}, {kind: 'piece', action: 'move', by: 12, site: 2},
    {kind: 'site', action: 'drain', site: 1}, {kind: 'site', action: 'moveAll', site: 2}, {kind: 'draw'}, {kind: 'end'}]});
assert.strictEqual(sorted.cards[7].length, 2);
assert.strictEqual(sorted.pieces[12].length, 2);
assert.strictEqual(sorted.sites.length, 2);
assert.ok(sorted.draw && sorted.end && !sorted.prompt);
assert.ok(L.sort({ask: 'lose', options: [{kind: 'pile'}]}).prompt, 'losing Force is asked in the middle of something');
assert.ok(!L.sort({ask: 'activate', options: [{kind: 'activate', value: 0}]}).prompt);
assert.strictEqual(L.sort(null).activate.length, 0);

assert.strictEqual(L.pieceLine({droid: true, ability: 0}), 'Droid');
assert.strictEqual(L.pieceLine({droid: false, ability: 3, missing: true}), 'Ability 3, missing');
assert.strictEqual(L.why('Han Solo wins: the insert takes the last of Grand Moff Tarkin\'s Life Force.'), 'The insert takes the last of Grand Moff Tarkin\'s Life Force.');
assert.deepStrictEqual(L.summary({sides: [{name: 'Han Solo', you: true, life: -1, lostToDrains: 3, lostToInserts: 4, total: 8}]}), [{name: 'Han Solo', you: true, life: 0, drains: 3, inserts: 4, total: 8}]);
console.log('oddsLogic ok');
