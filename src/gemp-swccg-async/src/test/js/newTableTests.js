// The new table (swccg-guild/work#1458): its model holds every card once, and its settings and views behave.
const assert = require('assert'), fs = require('fs'), vm = require('vm');
const dir = process.argv[2];
const load = (names, globals) => {
    const context = vm.createContext(Object.assign({console, window: {}}, globals));
    names.forEach((n) => vm.runInContext(fs.readFileSync(dir + '/' + n + '.js', 'utf8'), context, {filename: n}));
    return (expression) => vm.runInContext(expression, context);
};

// Settings: defaults, saved values, phone kept apart from desktop, and storage that is blocked
const store = {data: {}, getItem(k) { return this.data[k] || null; }, setItem(k, v) { this.data[k] = v; }};
const DisplaySettings = load(['displaySettings'])('DisplaySettings');
let settings = new DisplaySettings(store, false);
assert.strictEqual(settings.get('virtual'), true);
settings.toggle('virtual');
assert.strictEqual(new DisplaySettings(store, false).get('virtual'), false, 'V can be turned off and stays off');
assert.strictEqual(new DisplaySettings(store, true).get('virtual'), true, 'a phone keeps its own choice');
assert.strictEqual(new DisplaySettings(store, true).get('log'), false, 'chat starts closed on a phone');
const blocked = {getItem() { throw new Error('blocked'); }, setItem() { throw new Error('blocked'); }};
settings = new DisplaySettings(blocked, false);
assert.strictEqual(settings.get('type'), false, 'the card color starts off');
assert.strictEqual(settings.get('owner'), true, 'whose card starts on');
settings.toggle('owner');
assert.strictEqual(settings.get('owner'), false);
store.data.gempTableDisplay = '{broken';
assert.strictEqual(new DisplaySettings(store, false).get('owner'), true, 'unreadable saved values fall back to the defaults');

// Model: small tables, with a fake jQuery that knows only what the model asks
const element = (card, ...classes) => ({card, classList: {contains: (c) => classes.includes(c)}});
const make = (cardId, zone, owner, more, ...classes) => element(Object.assign({cardId, zone, owner, bareBlueprint: '1_' + cardId, attachedCards: [], getTableImageUrl: () => 'x'}, more), ...classes);
let all = [], text = {};
const fake = (what, inside) => typeof what === 'string'
    ? {each: (f) => what === '.card' && all.forEach((e) => f.call(e)), text: () => inside ? inside.card.count || '' : text[what] || '', first: () => ({text: () => 'Battle'})}
    : {data: () => what.card, text: () => ''};
const TableModel = load(['tableModel'], {$: fake, playerNameText: (n) => n})('TableModel');
const div = (value, visibility, style) => ({0: {style: Object.assign({visibility}, style)}, text: () => value, data: () => 'Tatooine'});
const plain = (value) => JSON.parse(JSON.stringify(value));
const everyOther = ['LOST_PILE', 'RESERVE_DECK', 'ANIMATION'];
const complete = (model, message) => {
    const ids = plain(TableModel.ids(model));
    assert.deepStrictEqual(ids.slice().sort(), all.map((e) => e.card).filter((c) => !everyOther.includes(c.zone)).map((c) => c.cardId).sort(), message);
};

// Two players: every number comes from the original's own elements
const weapon = make('5', 'ATTACHED', 'me'), pilot = make('6', 'ATTACHED', 'me', {attachedCards: [weapon]});
const table = () => [make('1', 'LOCATIONS', 'me', {locationIndex: 0}), make('2', 'LOCATIONS', 'you', {locationIndex: 0}), make('3', 'AT_LOCATION', 'me', {locationIndex: 0, attachedCards: [pilot], inBattle: true}, 'actionableCard'),
    make('4', 'AT_LOCATION', 'you', {locationIndex: 0, inBattle: true}), make('40', 'AT_LOCATION', 'you', {locationIndex: 0}), weapon, pilot, make('7', 'SIDE_OF_TABLE', 'you'), make('8', 'TOP_OF_LOST_PILE', 'me', {count: '3'}), make('9', 'HAND', 'me'),
    make('10', 'A_ZONE_ADDED_LATER', 'me'), make('11', 'LOST_PILE', 'me'), make('12', 'BETWEEN_SITES', 'me', {locationIndex: 0}), make('extra3', 'EXTRA', null)];
all = table();
text = {'#hand0': '4', '#hand1': '7'};
const two = {allPlayerIds: ['you', 'me'], bottomPlayerId: 'me', bottomPlayerIndex: 1, currentPlayerId: 'you', locationDivs: [div('')], darkPowerAtLocationDivs: [div('5')], lightPowerAtLocationDivs: [div('8', 'hidden')],
    battleLocationIndex: '0', darkBattlePowerDiv: div('12'), lightBattlePowerDiv: div('9'), darkBattleNumBattleDestinyDiv: div('+2'), lightBattleDamageRemainingDiv: div('6'), darkBattleAttritionRemainingDiv: div('3', '', {backgroundColor: 'rgb(255, 204, 0)'})};
let model = TableModel.read(two);
complete(model, 'every shown card is in the model exactly once');
assert.strictEqual(model.other[0].id, '10', 'a card in an unknown zone is still shown');
const [mine, theirs] = model.locations[0].groups;
assert.deepStrictEqual([mine.player.id, theirs.player.id, mine.near, theirs.near], ['me', 'you', true, false], 'my group first, then the opponent');
assert.deepStrictEqual([...mine.cards[0].attached].map((c) => c.id), ['6', '5'], 'a weapon on a pilot on a ship stays with the ship');
assert.strictEqual(mine.cards[0].state, 'can');
assert.strictEqual(theirs.power, '5');
assert.strictEqual(mine.power, '', 'a total the original hides is not shown');
assert.strictEqual(model.locations[0].fight, 'Battle');
assert.strictEqual(model.players[1].piles.lost.count, '3');

// The fight: mine is the last side, cards that do not take part are apart, and numbers go with their side
let fight = model.fight;
assert.deepStrictEqual([fight.kind, fight.index, fight.sides.map((s) => s.player.id)].flat(2), ['Battle', 0, 'you', 'me']);
assert.deepStrictEqual(plain(fight.sides[0].cards.map((c) => c.id).concat('|', fight.sides[0].aside.map((c) => c.id))), ['4', '|', '40']);
assert.deepStrictEqual([fight.sides[0].total, fight.sides[0].draws, fight.sides[0].attrition, fight.sides[0].immune, fight.sides[1].damage, fight.sides[1].immune], ['12', '2', '3', true, '6', false]);
assert.strictEqual(TableModel.read(Object.assign({}, two, {battleLocationIndex: null})).fight, null);

// A duel during a battle is the fight shown; lightsaber combat is told from a duel by the original's frame
all.find((e) => e.card.cardId === '3').card.inDuelOrLightsaberCombat = true;
const duel = Object.assign({}, two, {duelOrLightsaberCombatLocationIndex: 0, darkDuelOrLightsaberCombatTotalDiv: div('6'), duelOrLightsaberCombatGroupDiv: div('', '', {borderColor: 'rgb(114, 0, 255)'})});
fight = TableModel.read(duel).fight;
assert.strictEqual(fight.kind, 'Lightsaber combat');
assert.deepStrictEqual(plain(fight.sides.map((s) => [s.total, s.cards.length, s.aside.length])), [['6', 0, 2], ['', 1, 0]]);
duel.duelOrLightsaberCombatGroupDiv = div('', '', {borderColor: '#ff0000'});
assert.strictEqual(TableModel.read(duel).fight.kind, 'Duel');

// An attack can be between two cards of one player; everybody else's cards are apart
all = [make('1', 'LOCATIONS', 'me', {locationIndex: 0}), make('20', 'AT_LOCATION', 'you', {locationIndex: 0, attackingInAttack: true}), make('21', 'AT_LOCATION', 'you', {locationIndex: 0, defendingInAttack: true}), make('22', 'AT_LOCATION', 'me', {locationIndex: 0})];
model = TableModel.read(Object.assign({}, two, {battleLocationIndex: null, attackLocationIndex: '0', playerIdAttacking: 'you', playerIdDefending: 'you', attackingPowerOrFerocityInAttackDiv: div('7'), defendingNumDestinyInAttackDiv: div('+1')}));
complete(model);
assert.deepStrictEqual(plain(model.fight.sides.map((s) => [s.role, s.total, s.draws, s.cards.map((c) => c.id)])), [['Attacking', '7', '', ['20']], ['Defending', '', '1', ['21']]]);
assert.deepStrictEqual(plain(model.fight.rest.map((s) => [s.player.id, s.aside.map((c) => c.id)])), [['me', ['22']]]);

// Sabacc hands belong to their players; without a game of sabacc such a card is still drawn
all = [make('30', 'SABACC_HAND', 'me'), make('31', 'SABACC_HAND', 'me')];
text['#sabaccHand0'] = '2';
model = TableModel.read(Object.assign({}, two, {battleLocationIndex: null, showSabaccHand: true, lightSabaccHandTotal: div('17')}));
complete(model);
assert.deepStrictEqual(plain(model.fight.sides.map((s) => [s.player.id, s.cards.length, s.total, s.held])), [['you', 0, '', '2'], ['me', 2, '17', '']]);
complete(TableModel.read(Object.assign({}, two, {battleLocationIndex: null})));

// The question box asks only when it says something or has a button
const box = (words, buttons) => ({alertText: {text: () => words}, alertButtons: {children: () => ({length: buttons})}});
assert.deepStrictEqual([box('', 0), box(' ', 0), box('Choose', 0), box('', 1), {}].map((ui) => TableModel.asked(ui)), [false, false, true, true, false]);

//SEATS

// Layout: plain numbers in, rows and a size out
const TableLayout = load(['tableLayout'])('TableLayout');
const unit = (tops) => ({ratio: 1.53, tops: tops || 0, scale: 1});
const place = (far, near) => ({far: far ? [Array(far).fill(0).map(() => unit())] : [], near: near ? [Array(near).fill(0).map(() => unit(1))] : [], site: {ratio: 2.37, tops: 0, scale: far + near ? 1 : .8}});
const system = (name, ...places) => ({quiet: false, blocks: [{name, places}]});
const space = {width: 1125, height: 545};
assert.deepStrictEqual([[1, 3], [3, 3], [4, 3], [5, 3], [7, 3], [5, 2]].map(([n, most]) => TableLayout.across(n, most)), [1, 3, 2, 3, 3, 2], '4 cards with room for 3 stand 2 and 2');
let plan = TableLayout.plan([system('Tatooine', place(0, 0), place(0, 0))], space, {power: true});
assert.strictEqual(plan.w, 150, 'few cards: large pictures');
const full = [system('Bespin', place(2, 1), place(2, 1), place(0, 0), place(0, 0)), system('Tatooine', place(5, 0), place(1, 0), place(3, 0), place(0, 0), place(1, 2)), system('Kessel', place(0, 2))];
plan = TableLayout.plan(full, space, {power: true});
assert.ok(plan.fits && plan.w > 70, 'a full table: ' + plan.w);
assert.ok(plan.rows.length < 3, 'a lone system stands beside another');
assert.deepStrictEqual(plain(plan.rows.map((r) => [r.from, r.to]).flat()).filter((n, i, a) => i % 2 && i < a.length - 1 && a[i + 1] !== n), [], 'the systems keep their order, none missing');
assert.strictEqual(plan.rows[plan.rows.length - 1].to, 3);
const again = TableLayout.plan(full.slice(0, 2).concat(system('Kessel', place(0, 3))), space, {power: true}, plan);
assert.deepStrictEqual([again.most, again.per], [plan.most, plan.per], 'one more card does not move the table about');
plan = TableLayout.plan(full.concat(full, full, full), {width: 380, height: 300}, {power: true, narrow: true});
assert.ok(!plan.fits && plan.rows[plan.rows.length - 1].to === 12, 'too much for a small phone: smallest pictures, everything there, it scrolls');
assert.strictEqual(TableLayout.plan([], space, {}).rows.length, 0, 'an empty table');

// Facts: a card is "pending" only between the question and the answer
const asked = [];
const CardFacts = load(['cardFacts'], {$: {ajax: (o) => asked.push(o)}, setTimeout: () => 1, clearTimeout: () => {}})('CardFacts');
const facts = new CardFacts('', () => {});
facts.want(['1_2', '1_2', '-1_1', '1_3']);
assert.strictEqual(asked[0].data.ids, '1_2,1_3');
assert.strictEqual(facts.pending('1_2'), true);
asked[0].success({'1_2': {title: 'Vader'}});
assert.deepStrictEqual([facts.pending('1_2'), facts.get('1_2').title, facts.pending('1_3'), facts.get('1_3')], [false, 'Vader', false, null]);

// View: names that come from outside are escaped, systems keep the server's order, sizes do not wait for facts
const TableView = load(['tableLayout', 'tableModel', 'displaySettings', 'tableView'], {$: () => ({appendTo() { return this; }, delegate() {}, click() {}, 0: {addEventListener() {}}})})('TableView');
assert.strictEqual(TableView.esc('<b>"x"'), '&lt;b&gt;&quot;x&quot;');
assert.deepStrictEqual([...TableView.systems([{system: 'B'}, {system: 'A'}, {system: 'B'}])].map((g) => g.name + g.places.length), ['B2', 'A1']);
const size = (card, known) => { const f = TableView.frame(card, known); return ((f[2] - f[0]) / (f[3] - f[1])).toFixed(2); };
[[{zone: 'SIDE_OF_TABLE'}, {category: 'OBJECTIVE', title: 'x'}], [{zone: 'AT_LOCATION'}, {category: 'CHARACTER', title: 'a & b'}], [{zone: 'LOCATIONS'}, {category: 'LOCATION', subtype: 'SYSTEM', title: 'x'}], [{zone: 'LOCATIONS', horizontal: true}, {category: 'LOCATION', title: 'x'}]]
    .forEach(([card, known]) => assert.strictEqual(size(card, null), size(card, known), card.zone + ' has the same shape before and after its facts'));
assert.deepStrictEqual([[90, 34, 150], [40, 34, 150], [150, 34, 150], [34, 34, 150]].map(([guess, least, most]) => [35, 77, 150, 999, 20].map((right) => TableView.search(guess, least, most, (w) => w <= right)).join()),
    Array(4).fill('35,77,150,150,34'), 'the largest size is found from any first guess');
console.log('new table passed');
