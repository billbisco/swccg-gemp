// Run by DeckExtrasTests (node). Exits non-zero on the first failure.
const assert = require('assert');
const C = require(process.argv[2]);
const total = (rows, outside) => C.total(rows.filter(row => row.outside === outside));

// What the server stores
assert.deepStrictEqual(C.read('1_1,1_1|200_1'), {deck: ['1_1', '1_1'], outside: ['200_1']});
assert.deepStrictEqual(C.read('|'), {deck: [], outside: []});
assert.deepStrictEqual(C.read(''), {deck: [], outside: []});

// The three lists add up to both decks, copy by copy; a card outside the deck is not the same as one in it
const mine = C.read('1_1,1_1,1_1,1_2*,1_3|200_1,200_2'), theirs = C.read('1_2,1_1,1_4,1_4,200_2|200_1');
const found = C.of(mine, theirs);
assert.deepStrictEqual(found.mine, [{id: '1_1', count: 2, outside: false}, {id: '1_3', count: 1, outside: false}, {id: '200_2', count: 1, outside: true}]);
assert.deepStrictEqual(found.theirs, [{id: '1_4', count: 2, outside: false}, {id: '200_2', count: 1, outside: false}]);
assert.deepStrictEqual(found.both.map(row => row.id + ' ' + row.count), ['1_1 1', '1_2* 1', '200_1 1']);
for (const [side, deck] of [['mine', mine], ['theirs', theirs]]) {
    assert.strictEqual(total(found[side], false) + total(found.both, false), deck.deck.length);
    assert.strictEqual(total(found[side], true) + total(found.both, true), deck.outside.length);
}
assert.deepStrictEqual(C.of(mine, mine).mine.concat(C.of(mine, mine).theirs), []);
assert.strictEqual(C.of(C.read('constructor'), C.read('|')).mine[0].count, 1);

// With a save goes only what the server does not have
const stored = {name: 'Mine', maybe: '1_1', notes: 'x'};
assert.deepStrictEqual(C.toSend(stored, 'Mine', {maybe: '1_1', notes: 'x'}), {});
assert.deepStrictEqual(C.toSend(stored, 'Mine', {maybe: '', notes: 'x'}), {maybe: ''});
assert.deepStrictEqual(C.toSend(stored, 'Copy', {maybe: '1_1', notes: ''}), {maybe: '1_1'});
assert.deepStrictEqual(C.toSend({name: null, maybe: '', notes: ''}, 'New', {maybe: '', notes: ''}), {});
assert.deepStrictEqual(C.toSend(stored, 'Mine', {maybe: '1_1', notes: 'x'}, true), {maybe: '1_1', notes: 'x'});
assert.deepStrictEqual(C.toSend(null, 'Mine', {maybe: '', notes: ''}), {maybe: '', notes: ''});
console.log('deck extras ok');
