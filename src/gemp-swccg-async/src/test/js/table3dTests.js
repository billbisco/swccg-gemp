// The 3D table (ticket 1905) without a browser: where everything lies, for two players and for eight, the fan of
// the hand (ticket 1954), and going around three tables.
const assert = require('assert'), fs = require('fs'), vm = require('vm');
const dir = process.argv[2];
const load = (names, globals) => {
    const context = vm.createContext(Object.assign({console, window: {}}, globals));
    names.forEach((n) => vm.runInContext(fs.readFileSync(dir + '/' + n + '.js', 'utf8'), context, {filename: n}));
    return (expression) => vm.runInContext(expression, context);
};
const run = load(['tableModel', 'table3dLayout', 'tableLayout']), Layout = run('Table3dLayout'), TableLayout = run('TableLayout');

let id = 0;
const card = (owner, more) => Object.assign({id: ++id, owner: owner, zone: 'AT_LOCATION', image: 'x', attached: [], notes: [], horizontal: false, faceDown: false}, more);
const table = (seats, places, teams) => {
    const players = Array.from({length: seats}, (_, i) => ({id: 'p' + i, index: i, mine: i === 0, near: teams ? i % 2 === 0 : i === 0, team: String(teams ? i % 2 : i), handSize: '7', frozen: '',
        side: [card('p' + i), card('p' + i)], piles: {reserve: card('p' + i, {faceDown: true, count: '30'}), force: card('p' + i, {faceDown: true, count: '5'}), lost: card('p' + i, {count: '3'})}}));
    const locations = Array.from({length: places}, (_, n) => ({index: n, system: ['Tatooine', 'Hoth', 'Endor'][Math.floor(n / 4) % 3], fight: '', cards: [card('p0', {zone: 'LOCATIONS', horizontal: n % 4 > 0})],
        groups: players.map((p) => ({player: p, near: p.near, power: '3', cards: [card(p.id, {attached: [card(p.id, {zone: 'ATTACHED'})]}), card(p.id)]}))}));
    return {players, locations, fight: null};
};
const plan = (model, aspect) => Layout.plan(model, aspect, (name) => name);
const box = (i) => ({x0: i.x - i.w / 2, x1: i.x + i.w / 2, z0: i.z - i.h / 2, z1: i.z + i.h / 2});
const apart = (a, b) => a.x1 <= b.x0 + .01 || b.x1 <= a.x0 + .01 || a.z1 <= b.z0 + .01 || b.z1 <= a.z0 + .01;

[[2, 9], [2, 1], [2, 0], [4, 6], [8, 12]].forEach(([seats, count]) => [1.7, .55].forEach((aspect) => [false, true].forEach((teams) => {
    const model = table(seats, count, teams), p = plan(model, aspect), what = seats + ' players, ' + count + ' locations, ' + aspect;
    const wanted = model.players.reduce((n, q) => n + 2 + 3, 0) + count + count * seats * 3;
    assert.strictEqual(p.items.length, wanted, what + ': every card once');
    assert.strictEqual(new Set(p.items.map((i) => i.id)).size, wanted);
    // Cards lie side by side; only what is on a card lies under it
    const flat = p.items.filter((i) => i.card.zone !== 'ATTACHED');
    flat.forEach((a, i) => flat.slice(i + 1).forEach((b) => assert.ok(apart(box(a), box(b)), what + ': ' + JSON.stringify([box(a), box(b)]))));
    p.items.forEach((i) => assert.ok(Math.abs(i.x) + i.w / 2 <= p.width / 2 + .01 && Math.abs(i.z) + i.h / 2 <= p.depth / 2 + .01, what + ': on the table'));
    // My side is the one towards me
    const mine = p.items.filter((i) => i.pile && i.near), theirs = p.items.filter((i) => i.pile && !i.near);
    if (theirs.length) assert.ok(Math.min(...mine.map((i) => i.z)) > Math.max(...theirs.map((i) => i.z)), what);
    assert.ok([0, model.players.filter((q) => !q.near).length].includes(p.hands.length) && (seats > 2 || p.hands.length === 1));
    // Everybody's own part of the table
    model.players.forEach((q) => { const a = p.areas[q.index]; p.items.filter((i) => i.player === q.index && i.pile).forEach((i) => assert.ok(i.x > a.x0 && i.x < a.x1 && i.z > a.z0 && i.z < a.z1, what)); });
    assert.strictEqual(p.labels.filter((l) => l.kind === 'seat').length, seats > 2 ? seats : 0);
    assert.strictEqual(p.places.length, count);
})));

// A card on a card: lower, and its top shows above it (-z is away from me)
{
    const unit = Layout.unit(card('p0', {attached: [card('p0'), card('p0')]})), [carrier, first, second] = unit.parts;
    assert.ok(carrier.level > first.level && first.level > second.level && carrier.z > first.z && first.z > second.z);
    const many = Layout.unit(card('p0', {attached: Array.from({length: 20}, () => card('p0', {faceDown: true}))}));
    assert.ok(many.h < 1.4 + Layout.MOST_PEEK + .01, 'twenty cards under one do not reach across the table');
}
// All cards face me for now; one switch turns the opponent's around, and their tops with them
{
    const model = table(2, 3), theirs = (p) => p.items.find((i) => i.card === model.locations[0].groups[1].cards[0]), on = (p) => p.items.find((i) => i.card === model.locations[0].groups[1].cards[0].attached[0]);
    let p = plan(model, 1.7);
    assert.ok(p.items.every((i) => Math.abs(i.yaw) < 2));
    assert.ok(on(p).z < theirs(p).z);
    Layout.OPPONENTS_FACE_THEMSELVES = true;
    p = plan(model, 1.7);
    assert.ok(Math.abs(theirs(p).yaw - Math.PI) < .001 && on(p).z > theirs(p).z);
    Layout.OPPONENTS_FACE_THEMSELVES = false;
}
// On an upright phone the locations stand in more lines than on a computer
{
    const model = table(2, 9), depth = (aspect) => { const p = plan(model, aspect); return p.depth / p.width; };
    assert.ok(depth(.55) > depth(1.7) * 1.5);
    const eight = plan(table(8, 7), .55);
    assert.ok(eight.depth / eight.width > 1.2, 'eight players on a phone: several rows of seats')
}

// The table mats (#2003): with two each their half, with more each their own place; on the table, and never one on another
[[2, 9], [2, 0], [3, 5], [4, 7], [8, 7]].forEach(([n, count]) => [.5, 1.6].forEach((aspect) => {
    const model = table(n, count), p = plan(model, aspect), what = [n, count, aspect].join();
    assert.strictEqual(p.rugs.length, n, what);
    p.rugs.forEach((r, i) => {
        assert.ok(r.x0 >= -p.width / 2 && r.x1 <= p.width / 2 && r.z0 >= -p.depth / 2 && r.z1 <= p.depth / 2 && r.x1 - r.x0 > 1 && r.z1 - r.z0 > 1, what + JSON.stringify(r));
        p.rugs.slice(i + 1).forEach((q) => assert.ok(r.x1 <= q.x0 || q.x1 <= r.x0 || r.z1 <= q.z0 || q.z1 <= r.z0, what));
        const a = p.areas[r.player];
        assert.ok(r.x0 <= a.x0 && r.x1 >= a.x1 && r.z0 <= a.z0 && r.z1 >= a.z1, 'their piles lie on it: ' + what);
    });
}));

// The fan: inside its room, symmetric, never more turned than allowed, and wide enough strips for a finger
for (let n = 1; n <= 40; n++) [[1000, 170, false], [500, 110, false], [370, 420, true], [560, 250, true]].forEach(([width, height, touch]) => {
    const f = TableLayout.fan(n, width, height, touch), places = Array.from({length: n}, (_, i) => TableLayout.fanPlace(i, n, f.rows)), each = Math.ceil(n / f.rows), step = f.w + f.gap, what = JSON.stringify([n, width, height, f]);
    assert.ok((each - 1) * step + f.w <= width && f.rows * f.w * 1.403 <= height, what);
    assert.ok(Math.max(...places.map((p) => Math.abs(p.f))) * f.deg <= (touch ? 6 : 12) + .1, what);
    assert.ok(places[0].f === -places[each - 1].f || n < each, what);
    if (touch && n <= 24) assert.ok(n === 1 || step >= 31, what);
    assert.strictEqual(places.filter((p) => p.ends).length, Math.ceil(n / each) - 1, what);
});

// Three tables: 3D for two players where there is WebGL, and a way out of each
{
    const views = (big, webgl, broken) => {
        const GameViews = load(['phoneScreen', '../bigGames', 'gameViews'], {screen: {width: 1440, height: 900}, window: webgl ? {WebGL2RenderingContext: 1} : {}, getUrlParam: () => null})('GameViews');
        return Object.assign(Object.create(GameViews.prototype), {big: big, broken: broken || {}, current: 'original', ui: {classicSeats: {}}});
    };
    const around = (v) => [1, 2, 3].map(() => v.current = v.next().id);
    assert.deepStrictEqual(around(views(false, true)), ['new', '3d', 'original']);
    assert.deepStrictEqual(around(views(false, false)), ['new', 'original', 'new']);
    assert.deepStrictEqual(around(views(true, true)), ['new', '3d', 'original'], 'and for more than two players');
    assert.strictEqual(views(false, true).instead('3d'), 'new');
    assert.strictEqual(views(false, true, {new: true}).instead('3d'), 'original');
}
console.log('3D table passed');
