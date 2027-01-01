// The Podracing panel's choices: defaults, what is kept, and never yourself as the opponent.
const assert = require('assert'), fs = require('fs'), vm = require('vm');
const context = vm.createContext({console, Class: {extend: (x) => x}});
vm.runInContext(fs.readFileSync(process.argv[2], 'utf8'), context);
const Setup = vm.runInContext('PodraceSetup', context);
const plain = (value) => JSON.parse(JSON.stringify(value));
const racers = ['anakin', 'sebulba', 'ben'].map((id) => ({id}));
const defaults = {racer: null, opponent: 'random', longRace: false, forFun: false, isPrivate: false};

const store = {data: {}, getItem(k) { return k in this.data ? this.data[k] : null; }, setItem(k, v) { this.data[k] = v; }};
assert.deepStrictEqual(plain(Setup.load(store)), defaults, 'nothing kept yet');
const chosen = {racer: 'sebulba', opponent: 'ben', longRace: true, forFun: true, isPrivate: true};
Setup.save(store, chosen);
assert.deepStrictEqual(plain(Setup.load(store)), chosen, 'the last choices come back');
store.data[Setup.KEY] = '{broken';
assert.deepStrictEqual(plain(Setup.load(store)), defaults, 'unreadable choices fall back');
const blocked = {getItem() { throw new Error('blocked'); }, setItem() { throw new Error('blocked'); }};
assert.deepStrictEqual(plain(Setup.load(blocked)), defaults);
Setup.save(blocked, chosen);
assert.deepStrictEqual(plain(Setup.load(null)), defaults, 'no storage at all');
Setup.save(null, chosen);

assert.strictEqual(Setup.settle(defaults, racers).racer, 'anakin', 'the first racer to begin with');
assert.deepStrictEqual(plain(Setup.settle(chosen, racers)), chosen);
assert.strictEqual(Setup.settle({racer: 'ben', opponent: 'ben'}, racers).opponent, 'random', 'not against yourself');
assert.strictEqual(Setup.settle({racer: 'gone', opponent: 'gone'}, racers).opponent, 'random', 'a racer who is no longer there');
assert.strictEqual(Setup.settle(chosen, []).racer, null);

assert.deepStrictEqual(plain(Setup.request(chosen, null)), {racer: 'sebulba', opponent: 'ben', longRace: 'true', stakes: 'fun', isPrivate: 'true'});
assert.strictEqual(Setup.request(chosen, 'Bill').participantId, 'Bill');
assert.strictEqual(Setup.request({}, null).stakes, 'credits');
