// Run by DeckWorkbenchTests (node). Exits non-zero on the first failure.
const assert = require('assert');
const {numbers: N, layouts: L} = require(process.argv[2]);
const near = (a, b) => assert(Math.abs(a - b) < 0.0005, a + ' is not ' + b);
const rows = list => Object.keys(list).map(id => ({id, count: list[id]}));

// Classic is what a player gets without choosing; a phone starts with the list; a choice and ?layout= count, nonsense does not
assert.strictEqual(L.chosen('', null, false), 'classic');
assert.strictEqual(L.chosen('', null, true), 'list');
assert.strictEqual(L.chosen('', 'classic', true), 'classic');
assert.strictEqual(L.chosen('?layout=list', 'classic', false), 'list');
assert.strictEqual(L.chosen('?layout=nothing', 'gone', false), 'classic');

// Odds of at least one: checked against 1 - C(N-K,n)/C(N,n)
near(N.odds(50, 1, 8), 0.16);
near(N.odds(50, 8, 8), 0.7802);
near(N.odds(57, 16, 8), 0.9422);
assert.strictEqual(N.odds(5, 1, 8), 1);
assert.strictEqual(N.odds(0, 0, 8), 0);
assert.strictEqual(N.odds(50, 0, 8), 0);

const facts = {
    obj: {category: 'OBJECTIVE', destiny: 0}, fx: {category: 'EFFECT', subtype: 'STARTING', destiny: 0},
    int: {category: 'INTERRUPT', subtype: 'USED_OR_STARTING', destiny: 3}, int2: {category: 'INTERRUPT', subtype: 'STARTING', destiny: 5},
    site: {category: 'LOCATION', destiny: 0, lightIcons: 2, darkIcons: 1}, luke: {category: 'CHARACTER', destiny: 1, deploy: 5}, r2: {category: 'CHARACTER', destiny: 2, destiny2: 5, deploy: 2}
};
const of = id => facts[N.bare(id)];

// What starts on the table: the Objective, the Starting Effect, one Starting Interrupt. One copy each is not drawn from.
const deck = rows({obj: 1, fx: 1, int: 2, int2: 1, site: 3, 'luke*': 2, r2: 1, gone: 1});
const start = N.startOf(deck, of);
assert.deepStrictEqual(Object.keys(start).sort(), ['fx', 'int', 'obj']);
const pile = N.drawPile(deck, start);
assert.strictEqual(pile.length, 9);
assert.strictEqual(pile.filter(id => id === 'int').length, 1);

const n = N.of(deck, of, start, false);
assert.strictEqual(n.unknown, 1);
assert.strictEqual(n.known, 8);
near(n.average, (3 + 5 + 0 + 1 + 1 + 2) / 8);
near(n.average2, (3 + 5 + 0 + 1 + 1 + 5) / 8);
assert.deepStrictEqual([n.mine, n.theirs, n.locations], [6, 3, 3]);
assert.deepStrictEqual([N.of(deck, of, start, true).mine, N.of(deck, of, start, true).theirs], [3, 6]);
assert.strictEqual(n.types.CHARACTER, 3);
assert.deepStrictEqual(n.cost, [0, 0, 1, 0, 0, 2, 0, 0, 0]);
near(n.atLeast(3), 2 / 8);

// A shuffle keeps every card, and leaves the list it was given alone
const before = pile.slice(), mixed = N.shuffle(pile, () => 0);
assert.deepStrictEqual(pile, before);
assert.deepStrictEqual(mixed.slice().sort(), before.slice().sort());
assert.notDeepStrictEqual(mixed, before);
assert.deepStrictEqual(N.count(['a', 'b', 'a']), [{id: 'a', count: 2}, {id: 'b', count: 1}]);
assert.strictEqual(N.bare('1_128*^'), '1_128');
console.log('deck workbench ok');
