// What the page of an Asteroid Dogfight works out: the order of events, sums, the tracker, bets.
const assert = require('assert'), L = require(require('path').resolve(process.argv[2]));

const events = [{id: 3, type: 'turn'}, {id: 1, type: 'activate'}, {id: 2, type: 'damage'}];
assert.deepStrictEqual(L.pending(events, 1).map((e) => e.id), [2, 3]);
assert.strictEqual(L.newestId(events), 3);
assert.strictEqual(L.newestId([]), 0);
assert.ok(L.time({type: 'asteroidDestiny'}) >= 1500, 'time to read a draw');
assert.strictEqual(L.time({type: 'endTurn'}), 0);

// the sum is spelled out as it was made
assert.deepStrictEqual(L.sum({value: 4, total: 6, maneuver: 5}), {drawn: '4', extra: '+2', total: '6', maneuver: '5', over: '1'});
assert.strictEqual(L.sum({value: 4, total: 1, maneuver: 5}).extra, '\u22123');
assert.strictEqual(L.sum({value: 4, total: 4, maneuver: 4}).over, '0', 'a tie does nothing');
assert.strictEqual(L.sum({value: 4, total: 4, maneuver: 4}).extra, '');
assert.deepStrictEqual(L.sum({drawn: [4, 3], total: 7, power: 6}), {drawn: '4 + 3', extra: '', total: '7', maneuver: '6', what: 'Power', over: '1'}, 'a Space Slug against the power');
assert.ok(L.time({type: 'slugDestiny'}) >= 1500);
assert.strictEqual(L.sum({sector: true, value: 0, total: 0, maneuver: 4}), null, 'a sector has no sum');

const view = {sectors: [{}], active: 'a', finished: false, sides: [{seat: 'a', hull: 5, force: 2, maneuver: 6, baseManeuver: 6, arrived: true}, {seat: 'b', hull: 3, force: 1, maneuver: 4, baseManeuver: 4, arrived: false}]};
let now = L.standing(view);
L.apply(now, {type: 'maneuver', seat: 'a', value: 8, hull: {a: 5, b: 3}, force: {a: 1, b: 1}, sectorCount: 2});
assert.strictEqual(now.maneuver.a, 8);
assert.strictEqual(now.force.a, 1);
assert.strictEqual(now.sectors, 2);
L.apply(now, {type: 'endTurn', seat: 'a'});
assert.strictEqual(now.maneuver.a, 6, 'maneuvers last for a turn');
L.apply(now, {type: 'arrive', seat: 'b'});
assert.ok(now.arrived.b);
assert.strictEqual(L.standing({...view, finished: true, winner: 'a', cause: 'sector', sides: [view.sides[0], {...view.sides[1], hull: 0}]}).gone, 'b');

const sorted = L.sort({ask: 'turn', options: [{kind: 'card', action: 'return', card: {cardId: 7}}, {kind: 'card', action: 'deploy', card: {cardId: 7}}, {kind: 'fire'}, {kind: 'draw'}, {kind: 'end'}]});
assert.strictEqual(sorted.cards[7].length, 2);
assert.ok(sorted.draw && sorted.end && sorted.fire.length === 1 && !sorted.prompt);
// the phase bar: where the turn is, and the later phases worth a stop
const bar = L.phases('deploy', [{kind: 'phase', value: 2}, {kind: 'phase', value: 4}]);
assert.deepStrictEqual(bar.map((p) => p.state), ['done', 'done', 'now', 'open', 'later', 'open']);
assert.strictEqual(bar[5].option.value, 4);
assert.deepStrictEqual(L.phases('activate', []).map((p) => p.state), ['now', 'later', 'later', 'later', 'later', 'later']);
assert.strictEqual(L.sort({ask: 'turn', options: [{kind: 'phase', action: 'next', value: 1}]}).phase.length, 1);
assert.ok(L.sort({ask: 'dodge', options: []}).prompt);
assert.ok(!L.sort(null).prompt);
assert.ok(L.canPlay(sorted.cards[7]) && !L.canPlay([{action: 'return'}]) && !L.canPlay(undefined));

const unknown = {destiny: null}, sector = {destiny: 0, sector: true, title: 'Asteroid Field'}, hidden = {destiny: null, returned: true}, five = {destiny: 5, title: 'Dodge'};
assert.deepStrictEqual(L.track([unknown, sector, hidden, five], 10).map((c) => c.kind), ['unknown', 'sector', 'returned', 'known']);
assert.strictEqual(L.track([unknown, sector, hidden], 2).length, 2);
assert.strictEqual(L.sectorAhead([sector]), 'Asteroid Field is on top of your deck!');
assert.strictEqual(L.sectorAhead([five, sector]), 'Asteroid Field: 1 above it');
assert.strictEqual(L.sectorAhead([five, unknown]), null);
assert.strictEqual(L.returnedAhead([five, unknown, hidden]), 'Card put back: 2 above it');
assert.strictEqual(L.returnedAhead([five]), null);

assert.strictEqual(L.why('Boba Fett wins: Red 5 is shot down.'), 'Red 5 is shot down.');
assert.strictEqual(L.why('IG-88 wins: an asteroid sector was drawn.'), 'An asteroid sector was drawn.');

const bet = {min: 1, max: 60, balance: 60};
assert.strictEqual(L.validBet('25', bet), 25);
for (const wrong of ['', '0', '61', '2.5', 'x']) assert.strictEqual(L.validBet(wrong, bet), null, wrong);
assert.strictEqual(L.startBet(null, bet), 10);
assert.strictEqual(L.startBet('100', bet), 60, 'the last bet was more than there is now');
assert.strictEqual(L.startBet('40', bet), 40);
assert.deepStrictEqual(L.quickBets(bet).map((q) => q.amount), [5, 10, 25, 50, 30, 60]);
assert.strictEqual(L.wins(1, 0.2), 1);

const told = L.summary([{type: 'damage', seat: 'b', cause: 'weapon', amount: 2}, {type: 'damage', seat: 'a', cause: 'asteroid', amount: 1}, {type: 'damage', seat: 'a', cause: 'slug', amount: 1}, {type: 'play', seat: 'a'}, {type: 'weaponDestiny', seat: 'a', total: 8}], 'a');
assert.deepStrictEqual(told, {hits: 1, dealt: 2, bites: 1, rocks: 1, rockDamage: 1, cards: 1, best: 8});
assert.ok(L.rocks(3, 1200) > L.rocks(1, 1200), 'the field fills as sectors deploy');
