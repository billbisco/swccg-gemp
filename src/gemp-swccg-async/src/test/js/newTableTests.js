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
settings.toggle('type');
assert.strictEqual(settings.get('type'), false);
store.data.gempTableDisplay = '{broken';
assert.strictEqual(new DisplaySettings(store, false).get('type'), true, 'unreadable saved values fall back to the defaults');

// Model: a small table, with a fake jQuery that knows only what the model asks
const element = (card, ...classes) => ({card, classList: {contains: (c) => classes.includes(c)}});
const make = (cardId, zone, owner, more, ...classes) => element(Object.assign({cardId, zone, owner, bareBlueprint: '1_' + cardId, attachedCards: [], getTableImageUrl: () => 'x'}, more), ...classes);
const weapon = make('5', 'ATTACHED', 'me'), pilot = make('6', 'ATTACHED', 'me', {attachedCards: [weapon]});
const all = [make('1', 'LOCATIONS', 'me', {locationIndex: 0}), make('2', 'LOCATIONS', 'you', {locationIndex: 0}), make('3', 'AT_LOCATION', 'me', {locationIndex: 0, attachedCards: [pilot], inBattle: true}, 'actionableCard'),
    make('4', 'AT_LOCATION', 'you', {locationIndex: 0}), weapon, pilot, make('7', 'SIDE_OF_TABLE', 'you'), make('8', 'TOP_OF_LOST_PILE', 'me'), make('9', 'HAND', 'me'),
    make('10', 'A_ZONE_ADDED_LATER', 'me'), make('11', 'LOST_PILE', 'me'), make('extra3', 'EXTRA', null)];
const text = {'#hand0': '4', '#hand1': '7'};
const fake = (what) => typeof what === 'string'
    ? {each: (f) => what === '.card' && all.forEach((e) => f.call(e)), text: () => text[what] || '', first: () => ({text: () => 'Battle'})}
    : {data: () => what.card, text: () => ''};
const TableModel = load(['tableModel'], {$: fake, playerNameText: (n) => n})('TableModel');
const div = (value, visibility) => ({0: {style: {visibility}}, text: () => value, data: () => 'Tatooine'});
const ui = {allPlayerIds: ['you', 'me'], bottomPlayerId: 'me', bottomPlayerIndex: 1, currentPlayerId: 'you', locationDivs: [div('')], darkPowerAtLocationDivs: [div('5')], lightPowerAtLocationDivs: [div('8', 'hidden')], battleLocationIndex: '0'};
const model = TableModel.read(ui), ids = TableModel.ids(model);
assert.deepStrictEqual([...ids].sort(), ['1', '10', '2', '3', '4', '5', '6', '7', '8', '9', 'extra3'], 'every shown card is in the model exactly once');
assert.strictEqual(model.other[0].id, '10', 'a card in an unknown zone is still shown');
assert.deepStrictEqual([...model.locations[0].mine[0].attached].map((c) => c.id), ['6', '5'], 'a weapon on a pilot on a ship stays with the ship');
assert.strictEqual(model.locations[0].mine[0].state, 'can');
assert.strictEqual(model.locations[0].theirPower, '5');
assert.strictEqual(model.locations[0].myPower, '', 'a total the original hides is not shown');
assert.strictEqual(model.locations[0].fight, 'Battle');

// View: names that come from outside are escaped, and systems keep the server's order
const TableView = load(['tableView'])('TableView');
assert.strictEqual(TableView.esc('<b>"x"'), '&lt;b&gt;&quot;x&quot;');
assert.deepStrictEqual([...TableView.systems([{system: 'B'}, {system: 'A'}, {system: 'B'}])].map((g) => g.name + g.places.length), ['B2', 'A1']);
console.log('new table passed');
