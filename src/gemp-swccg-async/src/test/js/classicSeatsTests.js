// The classic table for 3 to 8 players (ticket 1806): seats, teams, rows and places at a location.
const assert = require('assert'), fs = require('fs'), vm = require('vm');
const dir = process.argv[2];
const context = vm.createContext({console, setTimeout, clearTimeout, window: {}, $: () => ({toggleClass() {}})});
['table/tableModel', 'table/classicSeats'].forEach((name) => vm.runInContext(fs.readFileSync(dir + '/' + name + '.js', 'utf8'), context, {filename: name}));
const ClassicSeats = vm.runInContext('ClassicSeats', context);
const plain = (value) => JSON.parse(JSON.stringify(value));

// Without its page parts: only the arithmetic
const seats = (count, bottom, teams) => {
    const ids = Array.from({length: count}, (x, i) => 'p' + (i + 1));
    const made = Object.create(ClassicSeats.prototype);
    return Object.assign(made, {ui: {allPlayerIds: ids, bottomPlayerId: bottom, battleLocationIndex: null, locationDivs: []}, teams: teams || ids.map((id, i) => String(i)), sides: [], zoomed: null, asked: null, pass: []});
};

// Two players: no object, so no path of the original changes
const two = {allPlayerIds: ['a', 'b']};
ClassicSeats.begin(two);
assert.strictEqual(two.classicSeats, null);

let table = seats(4, 'p3', ['0', '1', '0', '1']);
assert.deepStrictEqual(plain(table.order()), ['p3', 'p4', 'p1', 'p2'], 'turn order from the player below');
assert.deepStrictEqual(['p1', 'p2', 'p3', 'p4'].map((id) => table.isMine(id)), [true, false, true, false]);
assert.strictEqual(table.number('p4'), 4);
assert.strictEqual(table.teamName('p1'), 'Your team');
assert.strictEqual(table.teamName('p2'), 'Team 2');
table.ui.spectatorMode = true;
assert.strictEqual(table.teamName('p1'), 'Team 1', 'who only watches has no team');
assert.strictEqual(seats(3, 'p1').teamName('p2'), '', 'free-for-all has no teams');

// One row where there is room, otherwise two
const rows = (count, width) => plain(seats(count, 'p1').rows(width)).map((row) => row.length);
assert.deepStrictEqual([3, 4, 5, 6, 7, 8].map((count) => rows(count, 1366)), [[2], [3], [4], [5], [3, 3], [4, 3]]);
assert.deepStrictEqual(rows(8, 1920), [7]);

// At a location: everybody apart, me and my team below, only those with cards
table = seats(4, 'p1', ['0', '1', '0', '1']);
const at = (owner, locationIndex, more) => ({data: Object.assign({zone: 'AT_LOCATION', owner, locationIndex}, more)});
table.pass = [at('p3', 0), at('p2', 0), at('p2', 0), at('p1', 0), at('p4', 1), {data: {zone: 'HAND', owner: 'p1'}}, {data: {zone: 'LOCATIONS', owner: 'p4', locationIndex: 0}}];
assert.deepStrictEqual(plain(table.ownersAt(0)), {above: [{id: 'p2', count: 2}], below: [{id: 'p1', count: 1}, {id: 'p3', count: 1}]});
assert.deepStrictEqual(plain(table.ownersAt(1)), {above: [{id: 'p4', count: 1}], below: []});
table.ui.locationDivs = [{}, {}];
const split = table.split();
assert.ok(Math.abs(split.above + split.location + split.below - 1) < 1e-9 && split.above >= 0.32 && split.above <= 0.48);
// Many locations: the empty ones are narrow, together they are as wide as before; with room for all nothing changes
assert.strictEqual(table.shares(() => false, 300), null);
table.ui.locationDivs = [{}, {}, {}, {}];
assert.deepStrictEqual(plain(table.shares(() => false, 60)), [1.5, 1.5, 0.5, 0.5]);
assert.deepStrictEqual(plain(table.shares((i) => i === 0, 60)), [1, 2, 0.5, 0.5], 'a fight has its own width');

// Several owners share a narrow place so that their cards are largest
const one = {count: 1};
assert.strictEqual(ClassicSeats.bestRows([one, one], 170, 160), 1, 'two in a high place: side by side');
assert.strictEqual(ClassicSeats.bestRows([one, one], 90, 300), 2, 'two in a narrow one: one over the other');
assert.strictEqual(ClassicSeats.bestRows([one], 90, 300), 1);
assert.ok(ClassicSeats.cardWidth(4, 200, 100) < ClassicSeats.cardWidth(1, 200, 100));

console.log('classic seats passed');
