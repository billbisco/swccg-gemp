// What the free table's page knows and where it puts everything: run with node. argv: js/gemp-016/freetable/freeTableModel.js
const assert = require('assert');
const Model = require(require('path').resolve(process.argv[2]));
const seat = (n, more) => Object.assign({seat: n, name: 'P' + n, x: [0, 0, 18, 18][n], far: n % 2 === 1, hand: 5, here: true, dark: n % 2 === 0, deck: true}, more);
const card = (i, x, z, more) => Object.assign({i: i, v: 1, x: x, z: z, r: 0, l: Number(i.slice(1)), o: 0, n: 1, top: {b: '1_' + i.slice(1)}}, more);
const table = (me, more) => Object.assign({me: me, x0: -9, x1: 27, half: 6.35, turn: 0, game: true, anybody: true, watchers: [], seats: [seat(0), seat(1), seat(2)]}, more);
const view = (at, more) => Object.assign({at: 'e.' + at}, more);

// answers that come in another order than they were asked for
let m = new Model();
assert.ok(m.take(view(5, {whole: true, table: table(0), things: [card('t1', 0, 2), card('t2', 1.5, 2)], hand: []})).first);
assert.strictEqual(m.take(view(9, {gone: ['t1'], things: [card('t3', 3, 2)], events: [{v: 4, kind: 'ping'}, {v: 8, kind: 'roll'}]})).events.length, 1);
assert.strictEqual(m.take(view(7, {things: [card('t1', 5, 5)]})), null, 'an older answer brings nothing back');
assert.deepStrictEqual(Array.from(m.things.keys()), ['t2', 't3']);
// a server that started again: everything anew, also with a smaller number
assert.ok(m.take({at: 'f.2', whole: true, table: table(0), things: [card('t9', 0, 0)], hand: []}).whole);
assert.deepStrictEqual(Array.from(m.things.keys()), ['t9']);
assert.strictEqual(m.take(view(12, {things: [card('t1', 5, 5)]})), null);
console.log('ok 1');

// everybody sits at the near side of their own screen, and a place on the screen is the same place at the server
for (const me of [0, 1, 2, null]) {
    m = new Model();
    m.take(view(1, {whole: true, table: table(me === null ? undefined : me), things: [], hand: []}));
    for (const [x, z] of [[0, 0], [8.1, 5.35], [-3, -2]]) {
        const s = m.toScreen(x, z), back = m.toTable(s.x, s.z);
        assert.ok(Math.abs(back.x - x) < 1e-9 && Math.abs(back.z - z) < 1e-9);
    }
    if (me !== null) assert.ok(m.toScreen(0, me === 1 ? -5 : 5).z > 0);
}
console.log('ok 2');

// the plan: a card on another lies higher, an attached one lower than its carrier, and the cards of the other side are turned towards me
const things = [card('t2', 0, 1.75, {l: 5}), card('t1', 0, 1.43, {l: 4, on: 't2'}), card('t3', 4, 1.75), card('t4', -4, -1.75, {o: 1, r: 180}), card('t6', -4, -1.43, {o: 1, r: 180, l: 3, on: 't4'}), card('t5', 0, 0, {r: -90, top: {b: '1_5', wide: 1, place: 1}}),
    {i: 'p1', v: 1, x: 3.9, z: 5.35, r: 0, l: 9, o: 0, kind: 'reserve', name: 'Reserve Deck', n: 40, top: {dark: 1}}, {i: 'p2', v: 1, x: 8.1, z: 5.35, r: 0, l: 9, o: 0, kind: 'lost', name: 'Lost Pile', n: 0}];
things.find((t) => t.i === 't4').l = 8;
const plan = (me, facing) => {
    m = new Model();
    m.take(view(1, {whole: true, table: table(me), things: JSON.parse(JSON.stringify(things)), hand: []}));
    m.facing = facing;
    const p = m.plan({guides: true});
    return {p: p, of: (id) => p.items.find((i) => i.id === id)};
};
let near = plan(0, true);
assert.ok(near.of('t2').y > near.of('t1').y);
assert.strictEqual(near.of('t3').y, 0);
assert.ok(near.of('t5').lying && Math.abs(near.of('t5').yaw) < 1e-9, 'a site is read sideways');
assert.ok(Math.abs(near.of('t4').yaw) < 1e-9, 'faces me');
assert.ok(near.of('t6').z < near.of('t4').z, 'what is attached shows its upper edge to me');
assert.ok(Math.abs(Math.abs(plan(0, false).of('t4').yaw) - Math.PI) < 1e-9, 'as on a real table');
assert.strictEqual(near.p.slots.length, 1);
assert.strictEqual(near.p.hands.length, 2, 'my own hand is not on the table');
const across = plan(1, true);
assert.ok(across.of('t4').z > 0 && across.of('t3').z < 0);
assert.ok(near.p.mats.length > 0 && m.plan({guides: false}).mats.length === 0, 'the places are only a help');
assert.strictEqual(near.p.rugs.length, 0);
// what players wear (#2003): a back is its owner's, a card that is seen has none, and a mat lies on its player's side
const worn = m.plan({mat: (s) => s === 1 ? '' : 'mat' + s, back: (dark, s) => [dark, s]});
assert.deepStrictEqual(worn.items.filter((i) => i.card.by !== undefined).map((i) => [i.id, i.card.by]), [['p1', 0]]);
assert.ok(worn.hands.every((h) => h.back[1] === h.player));
assert.deepStrictEqual(worn.rugs.map((r) => r.picture), ['mat0', '', 'mat2']);
worn.rugs.forEach((r) => assert.ok(r.player === 1 ? r.z0 > 0 : r.z1 < 0, 'seen from the seat across'));
console.log('ok 3');

// laying down: on piles, in rows, side by side
near = plan(0, true);
assert.strictEqual(m.pileAt(4.1, 5.2).i, 'p1');
assert.strictEqual(m.pileAt(4.1, 5.2, new Set(['p1'])), null);
assert.strictEqual(m.cardAt(4.2, 1.9).i, 't3');
assert.strictEqual(m.cardAt(0, 0.05), null, 'nothing is attached to a location by laying it there');
assert.deepStrictEqual(m.snap(2, 1.9, false), {x: 2, z: 1.75});
assert.deepStrictEqual(m.snap(2, -3.3, false), {x: 2, z: -3.2});
assert.deepStrictEqual(m.snap(2, 2.5, false), {x: 2, z: 2.5});
assert.deepStrictEqual(m.snap(1.4, .3, true), {x: 1.55, z: 0});
assert.strictEqual(m.generation(() => ({category: 'LOCATION', darkIcons: 2, lightIcons: 1})) , 1 + 2 * 6, 'my icons and one');
// who may move what
m.table.anybody = false;
assert.ok(m.mayMove(m.things.get('t2')) && !m.mayMove(m.things.get('t4')));
m.table.anybody = true;
assert.ok(m.mayMove(m.things.get('t4')) && !m.mine(m.things.get('t4')));
assert.deepStrictEqual(Array.from(m.group(['t2'])).sort(), ['t1', 't2']);
// where a new card came from
m.take(view(2, {things: [Object.assign({}, things[6], {n: 39}), card('t20', 1, 3)]}));
assert.deepStrictEqual(m.came.get('t20'), {x: 3.9, z: 5.35, r: 0});
console.log('ok 4');
