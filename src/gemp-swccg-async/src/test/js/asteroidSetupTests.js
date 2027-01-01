// The Asteroid Dogfight panel's choices: defaults, what is kept, Light against Dark, and the stakes.
const assert = require('assert'), fs = require('fs'), vm = require('vm');
const context = vm.createContext({console, Class: {extend: (x) => x}});
vm.runInContext(fs.readFileSync(process.argv[2], 'utf8'), context);
const Setup = vm.runInContext('AsteroidSetup', context);
const plain = (value) => JSON.parse(JSON.stringify(value));
const ships = [['han', 'LIGHT'], ['luke', 'LIGHT'], ['fel', 'DARK'], ['fett', 'DARK']].map(([id, side]) => ({id, side}));
const defaults = {ship: null, opponent: 'random', stakes: 'credits', isPrivate: false};

const store = {data: {}, getItem(k) { return k in this.data ? this.data[k] : null; }, setItem(k, v) { this.data[k] = v; }};
assert.deepStrictEqual(plain(Setup.load(store)), defaults, 'nothing kept yet');
const chosen = {ship: 'fel', opponent: 'luke', stakes: 'fun', isPrivate: true};
Setup.save(store, chosen);
assert.deepStrictEqual(plain(Setup.load(store)), chosen, 'the last choices come back');
store.data[Setup.KEY] = '{broken';
assert.deepStrictEqual(plain(Setup.load(store)), defaults, 'unreadable choices fall back');
const blocked = {getItem() { throw new Error('blocked'); }, setItem() { throw new Error('blocked'); }};
assert.deepStrictEqual(plain(Setup.load(blocked)), defaults);
Setup.save(blocked, chosen);
assert.deepStrictEqual(plain(Setup.load(null)), defaults, 'no storage at all');
Setup.save(null, chosen);

assert.strictEqual(Setup.settle(defaults, ships).ship, 'han', 'the first ship to begin with');
assert.deepStrictEqual(plain(Setup.settle(chosen, ships)), chosen);
assert.strictEqual(Setup.settle({ship: 'han', opponent: 'luke'}, ships).opponent, 'random', 'always Light against Dark');
assert.strictEqual(Setup.settle({ship: 'han', opponent: 'han'}, ships).opponent, 'random');
assert.strictEqual(Setup.settle({ship: 'gone', opponent: 'gone'}, ships).opponent, 'random', 'a ship who is no longer there');
assert.strictEqual(Setup.settle(chosen, []).ship, null);
assert.deepStrictEqual(plain(Setup.ofSide(ships, Setup.otherSide('LIGHT'))).map((d) => d.id), ['fel', 'fett']);
assert.deepStrictEqual(plain(Setup.ofSide(ships, Setup.otherSide('DARK'))).map((d) => d.id), ['han', 'luke']);

const credits = {...chosen, stakes: 'credits'};
assert.strictEqual(Setup.stakesFor(credits, 410), 'credits');
assert.strictEqual(Setup.stakesFor(credits, 0), 'fun', 'nothing to bet');
assert.strictEqual(Setup.stakesFor(credits, null), 'credits', 'the server knows better');
assert.strictEqual(Setup.stakesFor(chosen, 410), 'fun');
assert.strictEqual(Setup.creditsText(410), 'You have 410 credits');
assert.strictEqual(Setup.creditsText(1), 'You have 1 credit');
assert.strictEqual(Setup.creditsText(0), 'You have no credits');

assert.deepStrictEqual(plain(Setup.request(credits, 410, null)),
    {ship: 'fel', opponent: 'luke', stakes: 'credits', isPrivate: 'true'});
assert.strictEqual(Setup.request(credits, 0, null).stakes, 'fun');
assert.strictEqual(Setup.request(chosen, 410, "O'Neil").participantId, "O'Neil");

// the first game is the tutorial until it is started or skipped; without storage nobody is held up by it
delete store.data[Setup.TUTORIAL_KEY];
assert.strictEqual(Setup.isFirstGame(store), true);
Setup.tutorialDone(store);
assert.strictEqual(Setup.isFirstGame(store), false);
assert.strictEqual(Setup.isFirstGame(blocked), false);
assert.strictEqual(Setup.isFirstGame(null), false);
Setup.tutorialDone(null);
assert.strictEqual(Setup.request(chosen, 410, null, true).tutorial, 'true');
assert.strictEqual('tutorial' in Setup.request(chosen, 410, null, false), false);

// what a win pays is said before the bet, when the opponent is known
assert.strictEqual(Setup.paysText({pays: {rhymer: 0.1, fel: 1.6}}, 'fel'), '. A win pays 1.6 for each credit bet');
assert.strictEqual(Setup.paysText({pays: {fel: 1.6}}, 'random'), '');
assert.strictEqual(Setup.paysText(null, 'fel'), '');
