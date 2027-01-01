// The last bet is the first offer at the next table, brought into what can be bet now.
const assert = require('assert'), LastBet = require(require('path').resolve(process.argv[2]));
const store = {data: {}, getItem(k) { return k in this.data ? this.data[k] : null; }, setItem(k, v) { this.data[k] = v; }};
assert.strictEqual(LastBet.get('podrace', 1, 100, undefined, store), 10, 'nothing bet yet');
assert.strictEqual(LastBet.get('podrace', 1, 4, undefined, store), 4, 'not more than there is');
LastBet.set('podrace', 35, store);
assert.strictEqual(LastBet.get('podrace', 1, 100, undefined, store), 35);
assert.strictEqual(LastBet.get('podrace', 1, 20, undefined, store), 20);
assert.strictEqual(LastBet.get('sabacc', 2, 100, undefined, store), 10, 'each game has its own');
const blocked = {getItem() { throw new Error('blocked'); }, setItem() { throw new Error('blocked'); }};
LastBet.set('podrace', 5, blocked);
assert.strictEqual(LastBet.get('podrace', 1, 100, undefined, blocked), 10);
assert.deepStrictEqual(LastBet.amounts(1, 100, 400).map((a) => a.label + a.amount), ['55', '1010', '2525', '5050', 'Max100']);
assert.deepStrictEqual(LastBet.amounts(1, 30, 30).map((a) => a.label), ['5', '10', '25', 'Half', 'All']);
assert.deepStrictEqual([LastBet.winnings(10, 0.96), LastBet.winnings(1, 0.3), LastBet.winnings(0, 2), LastBet.winnings(50, 1.1)], [10, 1, 0, 55]);
