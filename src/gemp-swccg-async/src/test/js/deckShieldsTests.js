// Run by DeckShieldsWebClientTests (node). Exits non-zero on the first failure.
const assert = require('assert');
const W = require(process.argv[2]);

assert.strictEqual(W.button('2018-07-04'), 'Add the shields legal on 4 July 2018');
assert.strictEqual(W.button('2001-11'), 'Add the shields legal in November 2001');
for (const bad of ['', null, '2018', '2018-13-01', 'x'])
    assert.strictEqual(W.day(bad), '');

const cards = [{id: '13_1', title: 'A Close Race'}, {id: '200_26o', title: "Don't Do That Again (V)"}];
const answer = {problem: null, day: '4 July 2018', format: 'Open', cards: cards, unsure: ['Your Ship? (V)']};
let lines = W.lines(answer);
assert.strictEqual(lines[0], "Added outside the deck, legal in Open on 4 July 2018: A Close Race, Don't Do That Again (V).");
assert(/it is not known whether the player had them/.test(lines[1]) && /Your Ship\? \(V\)/.test(lines[2]));
assert.deepStrictEqual(W.lines({problem: 'The day is not known.', cards: [], unsure: []}), ['The day is not known.']);
assert(/^Nothing to add/.test(W.lines(Object.assign({}, answer, {cards: [], unsure: []}))[0]));

// The line in the notes: one for each time, changed when cards go, left alone when the player took it out
const whole = W.note(answer, cards, 2000);
assert(whole.startsWith("Added by GEMP, not in the deck's list: 2 cards for outside the deck, legal in Open on 4 July 2018: A Close Race"));
assert(!/Close/.test(W.note(answer, cards, 130)) && W.note(answer, cards, 130).length <= 130);
assert.strictEqual(W.note(answer, cards, 10), '');
assert.strictEqual(W.note(answer, [], 2000), '');
let notes = W.notes('vs Hunt Down', '', whole);
assert.strictEqual(notes, 'vs Hunt Down\n' + whole);
const less = W.note(answer, cards.slice(1), 2000);
assert.strictEqual(W.notes(notes + '\nmore $& ', whole, less), 'vs Hunt Down\n' + less + '\nmore $& ');
assert.strictEqual(W.notes(notes, whole, ''), 'vs Hunt Down');
assert.strictEqual(W.notes('vs Hunt Down', whole, less), null);
console.log('deck shields ok');
