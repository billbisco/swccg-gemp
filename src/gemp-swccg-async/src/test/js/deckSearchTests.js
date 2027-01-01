// Run by DeckSearchWebClientTests (node). Exits non-zero on the first failure.
const assert = require('assert');
const fs = require('fs');
const vm = require('vm');
const W = require(process.argv[2]);

// How many copies match, in the deck and outside it; the Maybe pile is said for itself
const cards = (...ids) => ids.map(id => ({blueprintId: id}));
const deck = {deck: cards('1_1', '1_1', '1_2'), outside: cards('1_1', '200_1'), maybe: cards('1_2')};
const count = W.count(deck, id => id === '1_1');
assert.deepStrictEqual(count, {deck: 2, outside: 1, maybe: 0});
assert.strictEqual(W.found(count), '3 copies match: 2 in the deck, 1 outside the deck.');
assert.strictEqual(W.found(W.count(deck, id => id === '200_1')), '1 copy matches: 0 in the deck, 1 outside the deck.');
assert.strictEqual(W.found(W.count(deck, id => id === '1_2')), '1 copy matches: 1 in the deck, 0 outside the deck. 1 copy in the Maybe pile.');
assert.strictEqual(W.found(W.count(deck, () => false)), 'No card in this deck matches.');
assert.strictEqual(W.hit({inDeck: 2, outside: 1, cards: ['Luke', 'Luke (V)']}), '3 copies (1 outside the deck): Luke, Luke (V)');

// The versions of the cards that were found
assert.deepStrictEqual(W.versions([{value: 'title:luke', label: 'Luke', decks: 3}, {value: 'id:1_19', label: 'Luke, Premiere', decks: 1}, {value: 'title:yoda', label: 'Yoda', decks: 1}]), [
    {group: 'Luke', choices: [{value: 'title:luke', text: 'Any version (3 decks)'}, {value: 'id:1_19', text: 'Only Luke, Premiere (1 deck)'}]},
    {group: 'Yoda', choices: [{value: 'title:yoda', text: 'Any version (1 deck)'}]}]);
assert.strictEqual(W.ofTitle('\u2022Romas "Lock" Navander (V)'), 'Romas Lock Navander');

// The words are read by the card search's own function, and a player's own cards and words are never in an address
const source = fs.readFileSync(process.argv[2], 'utf8');
assert(source.includes('cardFilter.getTextParams'));
assert(!/type: "GET"|console\.|localStorage|log\(/.test(source));
const sent = [];
const context = {window: {}, module: undefined, getUrlParam: () => null, $: {extend: Object.assign, ajax: request => sent.push(request)}};
vm.createContext(context);
vm.runInContext(source + '\nthis.S = OwnDeckServer;', context);
let failed = 0;
context.S.ask({url: '/server', deliveryCheck: use => use, errorCheck: errors => errors}, '/deck/findInThis', {filter: 'name:x', deckContents: '1_1|'}, () => {}, () => failed++);
assert.strictEqual(sent[0].type, 'POST');
assert.strictEqual(sent[0].url, '/server/deck/findInThis');
assert.strictEqual(sent[0].data.deckContents, '1_1|');
for (const status of ['0', '400', '404', '500', '503'])
    sent[0].error[status]();
assert.strictEqual(failed, 5);

// Every kind of event has a plain name, in the finder's list and on the server alike
const finder = fs.readFileSync(require('path').join(require('path').dirname(process.argv[2]), 'deckFinder.js'), 'utf8');
for (const kind of ['world', 'continental', 'national', 'regional', 'state', 'major', 'online', 'local', 'retro', 'other', 'strategy'])
    assert(new RegExp('type: \\{[^}]*\\b' + kind + ': "').test(finder), kind);
console.log('deck search ok');
