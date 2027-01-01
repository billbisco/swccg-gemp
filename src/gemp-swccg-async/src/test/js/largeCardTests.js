// Large cards (~): ids with markers, pictures, and the places of a large card among regular ones.
const assert = require('assert'), fs = require('fs'), vm = require('vm');
const dir = process.argv[2];
const context = vm.createContext({console, window: {}});
for (const file of ['inheritance', 'cards/CardImages', 'cards/PackImages', 'cards/Card', 'cards/CardGroup', 'cardPoolForm', 'table/tableLayout'])
    vm.runInContext(fs.readFileSync(dir + '/' + file + '.js', 'utf8'), context, {filename: file});
const get = (expression) => vm.runInContext(expression, context), plain = (value) => JSON.parse(JSON.stringify(value));
const Card = get('Card'), NormalCardGroup = get('NormalCardGroup'), TableLayout = get('TableLayout');
const card = (id) => new Card(id, null, null, false, 'HAND', 'c', 'me');

// Ids: any order is read, one is written; the picture is the regular card's
for (const id of ['7_297*~', '7_297~*']) {
    assert.strictEqual(Card.StripBlueprintId(id), '7_297');
    assert.deepStrictEqual([card(id).blueprintId, card(id).bareBlueprint, card(id).foil, card(id).large], ['7_297*~', '7_297', true, true]);
}
assert.strictEqual(Card.NormalizeBlueprintId('1_80~*^'), '1_80^*~');
for (const name of ['~OzzelBot 2', 'Premiere Booster Pack', '7_297', '-1_1', 'rules'])
    assert.strictEqual(Card.NormalizeBlueprintId(name), name);
assert.deepStrictEqual(['7_297', '7_297*', '7_297~', '7_297*~', '1_80~'].map((id) => card(id).large), [false, false, true, true, true]);
assert.deepStrictEqual(['7_297~', '7_297*'].map((id) => card(id).foil), [false, true], 'a large card is foil only with *');
for (const id of ['7_297', '7_138']) {
    const regular = card(id);
    for (const marked of [id + '~', id + '*~']) {
        assert.ok(regular.imageUrl && regular.backSideImageUrl);
        assert.deepStrictEqual([card(marked).imageUrl, card(marked).backSideImageUrl], [regular.imageUrl, regular.backSideImageUrl]);
        assert.strictEqual(card(id + '_BACK' + marked.slice(id.length)).imageUrl, regular.backSideImageUrl, 'a flipped card sent anew');
    }
}
assert.strictEqual(get('CardPoolForm') .normalizeId('7_297*~'), '7_297');

// The original's groups: a large card is exactly twice a regular one, nothing overlaps, nothing is outside
const elem = (data) => ({data: () => data, css: () => {}});
function layout(ids, width, height, attached) {
    const elems = ids.map((id) => elem(card(id))), placed = [];
    (attached || []).forEach(([under, id]) => elems[under].data().attachedCards.push(elem(card(id))));
    const group = new NormalCardGroup({append: () => {}}, () => true, false);
    Object.assign(group, {x: 0, y: 0, width, height, isNeverSeen: () => false, getCardElems: () => elems,
        layoutCard: (e, x, y, w, h, index, data) => placed.push({data, x, y, w, h, index})});
    group.layoutCards();
    return {tops: elems.map((e) => placed.find((p) => p.data === e.data())), placed};
}
const over = (a, b) => a.x < b.x + b.w && b.x < a.x + a.w && a.y < b.y + b.h && b.y < a.y + a.h;
const regulars = (n) => Array.from({length: n}, () => '1_80');
let cases = 0;
for (const [width, height] of [[600, 160], [900, 200], [300, 150], [360, 500], [700, 620], [150, 90]])
    for (const n of [0, 1, 3, 8, 14, 25, 59]) for (const at of [0, n >> 1, n]) for (const larges of [1, 2]) {
        const ids = regulars(n);
        for (let i = 0; i < larges; i++) ids.splice(at, 0, '7_297~');
        const {tops} = layout(ids, width, height), name = [width, height, n, at, larges].join();
        const small = tops.find((t) => !t.data.large), big = tops.find((t) => t.data.large);
        if (small) assert.deepStrictEqual([big.w, big.h], [2 * small.w, 2 * small.h], 'twice the size: ' + name);
        tops.forEach((t, i) => {
            assert.ok(t.w >= 3 && t.x >= 0 && t.y >= 0 && t.x + t.w <= width && t.y + t.h <= height, 'inside: ' + name + JSON.stringify([t.x, t.y, t.w, t.h]));
            tops.slice(i + 1).forEach((u) => assert.ok(!over(t, u), 'no card on another: ' + name));
        });
        cases++;
    }
assert.strictEqual(cases, 252);
// copies lie under a card with a strip at the left, as in the deck builder; a regular card under a large one stays regular
let stacked = layout(['7_297~', '1_80'], 600, 300, [[0, '7_297~'], [0, '1_80']]);
const [big, small] = stacked.tops, under = stacked.placed.filter((p) => !stacked.tops.includes(p));
assert.deepStrictEqual(under.map((p) => p.w), [2 * small.w, small.w]);
assert.ok(under.every((p) => p.index < big.index && p.x < big.x && !over(p, small)) && !over(big, small));
// groups without a large card are laid out by the code they always were
let used = false;
const before = NormalCardGroup.prototype.layoutWithLargeCards;
NormalCardGroup.prototype.layoutWithLargeCards = function () { used = true; };
layout(regulars(7), 600, 160);
assert.strictEqual(used, false);
NormalCardGroup.prototype.layoutWithLargeCards = before;

// The new table's hand
for (const lines of [false, true]) for (const [width, height] of [[600, 200], [900, 170], [370, 480], [340, 380]]) for (const n of [0, 1, 7, 12, 20]) for (const at of [0, 3, n]) {
    const hand = regulars(n).map(() => false);
    hand.splice(at, 0, true);
    const plan = TableLayout.handGrid(hand, width, height, lines), rows = TableLayout.gridRows(hand, plan.columns), name = [width, height, n, at, lines].join();
    assert.ok(plan.columns * plan.w + (plan.columns - 1) * plan.gap <= width && rows * plan.w * 1.403 + (rows - 1) * plan.gap <= height + 1, name);
    assert.ok(plan.w >= 24 && plan.w <= (lines ? 110 : 96), name + ' ' + plan.w);
}
assert.strictEqual(TableLayout.gridRows([false, true, false, false], 4), 2, 'regular cards fill the places around the large one');
assert.deepStrictEqual(plain(TableLayout.hand(5, 613, 108, false)), {w: 77, gap: 5}, 'a hand without one is as before');
console.log('large cards: ok');
