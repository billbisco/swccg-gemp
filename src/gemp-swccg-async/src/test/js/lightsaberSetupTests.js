// The Lightsaber Combat Dueling panel's choices: defaults, what is kept, Light against Dark, and the stakes.
const assert = require('assert'), fs = require('fs'), vm = require('vm');
const context = vm.createContext({console, Class: {extend: (x) => x}});
vm.runInContext(fs.readFileSync(process.argv[2], 'utf8'), context);
const Setup = vm.runInContext('LightsaberSetup', context);
const plain = (value) => JSON.parse(JSON.stringify(value));
const duelists = [['luke', 'LIGHT'], ['ben', 'LIGHT'], ['vader', 'DARK'], ['maul', 'DARK']].map(([id, side]) => ({id, side}));
const defaults = {duelist: null, opponent: 'random', quick: false, stakes: 'credits', isPrivate: false};

const store = {data: {}, getItem(k) { return k in this.data ? this.data[k] : null; }, setItem(k, v) { this.data[k] = v; }};
assert.deepStrictEqual(plain(Setup.load(store)), defaults, 'nothing kept yet');
const chosen = {duelist: 'vader', opponent: 'ben', quick: true, stakes: 'fun', isPrivate: true};
Setup.save(store, chosen);
assert.deepStrictEqual(plain(Setup.load(store)), chosen, 'the last choices come back');
store.data[Setup.KEY] = '{broken';
assert.deepStrictEqual(plain(Setup.load(store)), defaults, 'unreadable choices fall back');
const blocked = {getItem() { throw new Error('blocked'); }, setItem() { throw new Error('blocked'); }};
assert.deepStrictEqual(plain(Setup.load(blocked)), defaults);
Setup.save(blocked, chosen);
assert.deepStrictEqual(plain(Setup.load(null)), defaults, 'no storage at all');
Setup.save(null, chosen);

assert.strictEqual(Setup.settle(defaults, duelists).duelist, 'luke', 'the first duelist to begin with');
assert.deepStrictEqual(plain(Setup.settle(chosen, duelists)), chosen);
assert.strictEqual(Setup.settle({duelist: 'luke', opponent: 'ben'}, duelists).opponent, 'random', 'always Light against Dark');
assert.strictEqual(Setup.settle({duelist: 'luke', opponent: 'luke'}, duelists).opponent, 'random');
assert.strictEqual(Setup.settle({duelist: 'gone', opponent: 'gone'}, duelists).opponent, 'random', 'a duelist who is no longer there');
assert.strictEqual(Setup.settle(chosen, []).duelist, null);
assert.deepStrictEqual(plain(Setup.ofSide(duelists, Setup.otherSide('LIGHT'))).map((d) => d.id), ['vader', 'maul']);
assert.deepStrictEqual(plain(Setup.ofSide(duelists, Setup.otherSide('DARK'))).map((d) => d.id), ['luke', 'ben']);

assert.strictEqual(Setup.shortName({name: "Mara Jade, The Emperor's Hand"}), 'Mara Jade');
assert.strictEqual(Setup.shortName({name: 'Lord Vader'}), 'Lord Vader');

const credits = {...chosen, stakes: 'credits'};
assert.strictEqual(Setup.stakesFor(credits, 410), 'credits');
assert.strictEqual(Setup.stakesFor(credits, 0), 'fun', 'nothing to bet');
assert.strictEqual(Setup.stakesFor(credits, null), 'credits', 'the server knows better');
assert.strictEqual(Setup.stakesFor(chosen, 410), 'fun');
assert.strictEqual(Setup.creditsText(410), 'You have 410 credits');
assert.strictEqual(Setup.creditsText(1), 'You have 1 credit');
assert.strictEqual(Setup.creditsText(0), 'You have no credits');

assert.deepStrictEqual(plain(Setup.request(credits, 410, null)),
    {duelist: 'vader', opponent: 'ben', quick: 'true', stakes: 'credits', isPrivate: 'true'});
assert.strictEqual(Setup.request(credits, 0, null).stakes, 'fun');
assert.strictEqual(Setup.request(chosen, 410, "O'Neil").participantId, "O'Neil");
