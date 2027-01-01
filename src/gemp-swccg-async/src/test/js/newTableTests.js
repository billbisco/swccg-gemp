// The new table (swccg-guild/work#1458): its model holds every card once, and its settings and views behave.
const assert = require('assert'), fs = require('fs'), vm = require('vm');
const dir = process.argv[2];
const load = (names, globals) => {
    const context = vm.createContext(Object.assign({console, window: {}}, globals));
    names.forEach((n) => vm.runInContext(fs.readFileSync(dir + '/' + n + '.js', 'utf8'), context, {filename: n}));
    return (expression) => vm.runInContext(expression, context);
};

const plainly = (value) => JSON.parse(JSON.stringify(value));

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

// Tips for beginners (#1885): on for a guest, off for others until they press it; on another's turn the phases say something else
{
    const shown = (search) => new (load(['displaySettings'], {location: {search}})('DisplaySettings'))({getItem: () => null, setItem() {}}, true).get('tips');
    assert.deepStrictEqual([shown('?gameId=a&playNow=1&guest=1'), shown('?gameId=a&playNow=1'), shown('')], [true, false, false]);
    const Tips = load(['displaySettings'])('QuestionTips');
    ['Activate', 'Control', 'Deploy', 'Battle', 'Move', 'Draw'].forEach((phase) => {
        const mine = Tips.of('Choose ' + phase + ' action or Pass', true);
        assert.ok(mine && mine !== Tips.OTHERS_TURN, phase);
        assert.strictEqual(Tips.of('Choose ' + phase + ' action or Pass', false), Tips.OTHERS_TURN);
    });
    assert.strictEqual(Tips.html('Choose a character to target', true), '');
    assert.ok(Tips.html('Choose Force to lose', false).startsWith("<span class='nt-tip'>"));
}

// A destiny draw (#1918): what the log says, and the events that come with the draw
{
    const D = load(['destinyReveal'])('DestinyReveal'), card = "<div class='cardHint' value='1_168'>\u2022Darth Vader</div>";
    assert.deepStrictEqual(plainly(D.drawn('p2 draws ' + card + ' as a 1 for battle destiny')), {player: 'p2', value: '1', type: 'battle destiny'});
    assert.deepStrictEqual(plainly(D.drawn('p2 draws ' + card + ' as a 3.5 for weapon destiny (draw 2 and choose 1)')), {player: 'p2', value: '3.5', type: 'weapon destiny'});
    assert.strictEqual(D.drawn('p2 draws 3 cards into hand'), null);
    assert.deepStrictEqual(plainly(D.total("p2's total battle destiny is 9")), {player: 'p2', type: 'battle destiny', value: '9'});
    assert.deepStrictEqual(plainly(D.total("Shot 2: p2's total weapon destiny is 4")), {player: 'p2', type: 'weapon destiny', value: '4'});
    assert.strictEqual(D.total("p2's total power is 9"), null);
    assert.ok(D.changes("p1 cancels p2's battle destiny") && !D.changes("p2's total battle destiny is 9") && !D.changes('p1 deploys ' + card));
    assert.strictEqual(D.numbers(['1.5', '2']), 3.5);
    assert.strictEqual(D.numbers(['X', '2']), null, 'nothing is added up with an unknown value');
    const chain = (events) => events.map((a) => ({getAttribute: (n) => a[n] === undefined ? null : a[n]})).reduceRight((next, e) => Object.assign(e, {nextElementSibling: next}), null);
    const draw = {type: 'DD', participantId: 'p2', blueprintId: '-1_1'}, face = (owner) => ({type: 'PCIP', zone: 'TOP_OF_UNRESOLVED_DESTINY_DRAW', zoneOwnerId: owner, blueprintId: '1_168', horizontal: 'true'}), says = {type: 'M', message: 'p2 draws ' + card + ' as a 1 for battle destiny'};
    assert.deepStrictEqual(plainly(D.ahead(chain([draw, {type: 'RCFP'}, face('p2'), says]))), {face: '1_168', wide: true, value: '1'});
    assert.deepStrictEqual(plainly(D.ahead(chain([draw, face('p1'), {type: 'D'}, face('p2'), says]))), {face: null, wide: false, value: null}, 'not from behind a question, and nobody else\'s');
}

// Simple graphics: on by itself only when the browser asks for less movement; what the player chooses counts more
{
    const asks = (matches) => load(['simpleGraphics', 'displaySettings'], {window: {matchMedia: () => ({matches})}})('DisplaySettings');
    const box = {data: {}, getItem(k) { return this.data[k] || null; }, setItem(k, v) { this.data[k] = v; }};
    assert.strictEqual(new (asks(false))(box, false).get('simple'), false);
    assert.strictEqual(new (asks(true))(box, false).get('simple'), true);
    new (asks(true))(box, false).toggle('simple');
    assert.strictEqual(new (asks(true))(box, false).get('simple'), false, 'turned off stays off');
    // A movement: one step to the end, then nothing until it is over; what fades away stays whole until then
    const drawn = [], Fx = function (more) { Object.assign(this, more); };    // as jQuery 3's Tween
    Fx.prototype.run = function (done) { drawn.push([this.prop, this.start + (this.end - this.start) * done, done]); return this; };
    const simple = load(['simpleGraphics'], {})('SimpleGraphics');
    simple.install(Fx);
    const run = (fx) => { [0, .3, .7, 1].forEach((t) => assert.strictEqual(fx.run(t), fx)); return drawn.splice(0); };
    assert.strictEqual(run(new Fx({prop: 'left', start: 0, end: 10})).length, 4, 'as always while it is off');
    simple.on = true;
    assert.deepStrictEqual(plainly(run(new Fx({prop: 'left', start: 0, end: 10}))), [['left', 10, 1], ['left', 10, 1]]);
    assert.deepStrictEqual(plainly(run(new Fx({prop: 'opacity', start: 1, end: 0}))), [['opacity', 1, 0], ['opacity', 0, 1]]);
}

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
// The log, as a list of elements that know the one before them; chat lines stand between the game's own
const logOf = (...lines) => [{lastElementChild: lines.reduce((before, text) => ({textContent: text, previousElementSibling: before, querySelector: () => null,
    classList: {contains: (c) => c === (text.startsWith('chat:') ? 'chatMessage' : 'gameMessage')}}), null)}];
const two = {chatBox: {chatMessagesDiv: logOf('you deploys Vader', 'me deploys Luke', 'chat: hello')}, allPlayerIds: ['you', 'me'], bottomPlayerId: 'me', bottomPlayerIndex: 1, currentPlayerId: 'you', locationDivs: [div('')], darkPowerAtLocationDivs: [div('5')], lightPowerAtLocationDivs: [div('8', 'hidden')],
    battleLocationIndex: '0', darkBattlePowerDiv: div('12'), lightBattlePowerDiv: div('9'), darkBattleNumBattleDestinyDiv: div('+2'), lightBattleDamageRemainingDiv: div('6'), darkBattleAttritionRemainingDiv: div('3', '', {backgroundColor: 'rgb(255, 204, 0)'})};
TableModel.background = () => 'black'; TableModel.foil = () => 'foil.jpg';
let model = TableModel.read(two);
complete(model, 'every shown card is in the model exactly once');
assert.strictEqual(model.last, 'me deploys Luke');
assert.strictEqual(model.result, null);
assert.deepStrictEqual(plain(TableModel.result(Object.assign({}, two, {chatBox: {chatMessagesDiv: logOf('me is the winner due to: Conceded', 'chat: well played', 'Order of finish: 1. me; 2. you (out in round 3: Conceded)')}}))),
    {winners: ['me'], reason: 'Conceded', order: [[{id: 'me', out: ''}], [{id: 'you', out: 'out in round 3: Conceded'}]]}, 'the end of the game is read from the last lines of the log');
assert.strictEqual(model.other[0].id, '10', 'a card in an unknown zone is still shown');
const [mine, theirs] = model.locations[0].groups;
assert.deepStrictEqual([mine.player.id, theirs.player.id, mine.near, theirs.near], ['me', 'you', true, false], 'my group first, then the opponent');
assert.deepStrictEqual([...mine.cards[0].attached].map((c) => c.id), ['6', '5'], 'a weapon on a pilot on a ship stays with the ship');
assert.strictEqual(mine.cards[0].state, 'can');
assert.strictEqual(theirs.power, '5');
assert.strictEqual(mine.power, '', 'a total the original hides is not shown');
assert.strictEqual(model.locations[0].fight, 'Battle');
assert.strictEqual(model.players[1].piles.lost.count, '3');

// All hands: the bottom player's hand stays in the hand, and the other hand is kept apart
all = table().concat([make('13', 'HAND', 'you')]);
const openHands = TableModel.read(Object.assign({}, two, {allHandsMode: true}));
complete(openHands, 'all hands still holds every card once');
assert.deepStrictEqual(plain(openHands.hand.map((c) => c.id)), ['9'], 'the bottom hand stays at the bottom');
assert.deepStrictEqual(plain(openHands.otherHand.map((c) => c.id)), ['13'], 'the other hand is not mixed into it');
all = table();

all.find((e) => e.card.cardId === '8').card.count = '';
const counted = {tag: 'playerZones', attributes: [{name: 'LOST_PILE', value: '4'}], getAttribute: () => 'me'};
assert.strictEqual(TableModel.read(Object.assign({}, two, {lastGameStats: {getAttribute: () => null, getElementsByTagName: () => [counted]}})).players[1].piles.lost.count, '4', 'a new top card without its number yet: the last statistics count');

// What happened to a card: the server's words, also on attached cards; an old recording has only the three old marks
const said = {getAttribute: () => '3:Hit,Undercover 6:Captive', getElementsByTagName: () => []};
const spoken = TableModel.read(Object.assign({}, two, {lastGameStats: said})).locations[0].groups[0].cards[0];
assert.deepStrictEqual(plain([spoken.notes, spoken.attached.map((c) => c.notes)]), [['Hit', 'Undercover'], [['Captive'], []]]);
all.find((e) => e.card.cardId === '3').card.suspended = true;
assert.deepStrictEqual(plain([TableModel.read(Object.assign({}, two, {lastGameStats: said})), TableModel.read(two)].map((m) => m.locations[0].groups[0].cards[0].notes)), [['Hit', 'Undercover'], ['Suspended']], 'the words of the server count');
all.find((e) => e.card.cardId === '3').card.suspended = false;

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

// More than two players: numbers come from the server's last statistics, by player
const xml = (tag, attributes) => ({tag, attributes: Object.keys(attributes).map((name) => ({name, value: String(attributes[name])})), getAttribute: (n) => attributes[n]});
const event = (...children) => ({getAttribute: () => null, getElementsByTagName: (tag) => children.filter((c) => c.tag === tag)});
const names = ['ann', 'me', 'cat', 'dan', 'eve', 'fay', 'gus', 'hal'];
const seated = (n, teams, more) => Object.assign({
    allPlayerIds: names.slice(0, n), playerTeams: teams || null, bottomPlayerId: 'me', bottomPlayerIndex: 1, currentPlayerId: 'cat', locationDivs: [div('')],
    darkPowerAtLocationDivs: [div('99')], lightPowerAtLocationDivs: [div('99')],
    lastGameStats: event(...names.slice(0, n).map((name, i) => xml('playerZones', Object.assign({name, HAND: i, RESERVE_DECK: 30 + i, LOST_PILE: 2, OUT_OF_PLAY: 0, SABACC_HAND: 0, forceGeneration: 5 + i, raceTotal: -1, politicsTotal: i === 2 ? 4 : -1, outOfGame: i === 3}, i === 1 || i === 2 ? {battlePower: 7 + i, battleNumBattleDestiny: i, battleDamageRemaining: 0} : {}))),
        ...names.slice(0, n).map((name, i) => xml('powerAtLocations', {name, locationIndex0: i === 0 ? -1 : 10 + i})))
}, more);
// Sabacc between two of four: the others have no total and are left out
all = [make('30', 'SABACC_HAND', 'me')];
{
    const four = seated(4, null, {showSabaccHand: true}), zones = four.lastGameStats.getElementsByTagName('playerZones');
    zones.forEach((zone, i) => zone.attributes.push({name: 'sabaccTotal', value: i === 1 ? '5' : i === 3 ? '-2' : '-1'}));
    assert.deepStrictEqual(plain(TableModel.read(four).fight.sides.map((s) => [s.player.id, s.total])), [['dan', '?'], ['me', '5']]);
}

[3, 4, 8].forEach((n) => {
    all = [make('L', 'LOCATIONS', 'me', {locationIndex: 0})];
    names.slice(0, n).forEach((name, i) => all.push(make('at' + i, 'AT_LOCATION', name, {locationIndex: 0, inBattle: i === 1 || i === 2}), make('side' + i, 'SIDE_OF_TABLE', name), make('pile' + i, 'TOP_OF_RESERVE_DECK', name, {count: 'wrong'}), make('lost' + i, 'TOP_OF_LOST_PILE', name)));
    const game = TableModel.read(seated(n));
    complete(game, n + ' players: every card exactly once');
    assert.deepStrictEqual(plain(game.players.map((p) => p.number)), names.slice(0, n).map((x, i) => i + 1), 'seat order and seat numbers');
    assert.deepStrictEqual(plain(game.locations[0].groups.map((g) => g.player.id)), ['me'].concat(names.slice(0, n).filter((x) => x !== 'me')), 'my group first');
    assert.deepStrictEqual(plain(game.locations[0].groups.map((g) => g.cards.map((c) => c.id))), [['at1']].concat(names.slice(0, n).map((x, i) => ['at' + i]).filter((x, i) => i !== 1)), 'each player has a group');
    assert.strictEqual(game.locations[0].groups[0].power, '11');
    assert.strictEqual(game.locations[0].groups[1].power, '', '-1 is no total');
    assert.deepStrictEqual(plain(game.players[2]).piles.reserve.count, '32', 'a pile counts its own player');
    assert.deepStrictEqual([game.players[2].generation, game.players[2].handSize, game.players[2].politics, game.players[1].politics], ['7', '2', '4', '']);
    assert.deepStrictEqual(plain(game.players.filter((p) => p.near).map((p) => p.id)), ['me'], 'without teams everybody plays alone');
    assert.strictEqual(game.players.length > 3 && game.players[3].gone, n > 3, 'a player who is out is marked');
    const battle = TableModel.read(seated(n, null, {battleLocationIndex: 0})).fight;
    assert.deepStrictEqual(plain(battle.sides.map((s) => [s.player.id, s.total, s.draws, s.damage, s.cards.length])), [['cat', '9', '2', '', 1], ['me', '8', '1', '', 1]], 'the battle is between the two who fight');
    assert.deepStrictEqual(plain(battle.rest.map((s) => s.player.id)).sort(), names.slice(0, n).filter((x) => x !== 'me' && x !== 'cat').sort(), 'the others are apart');
});
const pair = TableModel.read(seated(4, '0,1,0,1', {playerSides: 'DARK,LIGHT,DARK,LIGHT'}));
assert.deepStrictEqual(plain(pair.players.map((p) => p.deck)), ['Dark', 'Light', 'Dark', 'Light']);
assert.deepStrictEqual(plain(pair.locations[0].groups.map((g) => [g.player.id, g.near])), [['me', true], ['dan', true], ['ann', false], ['cat', false]], 'me, my team, then the opponents');
assert.deepStrictEqual(plain(TableModel.read(seated(3, '0,1')).players.map((p) => p.team)), ['0', '1', '2'], 'teams that do not fit the players are ignored');
assert.strictEqual(TableModel.read(seated(3, null, {lastGameStats: null})).players[0].handSize, '0', 'before the first statistics');

// Which player: only a question whose every answer is a player, and only with more than two
const asks = (more, ...answers) => Object.assign({allPlayerIds: names.slice(0, 4), smallDialog: {0: {querySelectorAll: (q) => q === 'button' ? answers.map((a) => ({textContent: a})) : []}, dialog: () => true}}, more);
assert.deepStrictEqual(plain(TableModel.playerChoice(asks({}, 'ann', 'cat'))), ['ann', 'cat']);
assert.deepStrictEqual([asks({}, 'Yes', 'No'), asks({}, 'ann', 'No'), asks({}, 'ann'), asks({allPlayerIds: ['ann', 'me']}, 'ann', 'me'), {allPlayerIds: names}].map((ui) => TableModel.playerChoice(ui)), [null, null, null, null, null]);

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
// Several players on one side of a location: side by side while there is room, then below
const two2 = [[unit(), unit()], [unit(), unit()]], widest = TableLayout.half(two2, 2, 60, true);
assert.deepStrictEqual(plain([widest.lines, TableLayout.half(two2, 4, 60, true).lines, TableLayout.half([], 2, 60, true).lines]), [[1, 1], [2], []]);
const TableView = load(['tableLayout', 'tableModel', 'displaySettings', 'tableView'], {$: () => ({appendTo() { return this; }, delegate() {}, click() {}, 0: {addEventListener() {}}})})('TableView');
assert.strictEqual(TableView.esc('<b>"x"'), '&lt;b&gt;&quot;x&quot;');
// The end of a game: a guest has no hall to go back to, so the way on is a new game (#1885)
const ended = (ui) => { const view = Object.assign(Object.create(TableView.prototype), {ui}); return view.news({players: [{id: 'a', name: 'a', mine: true}, {id: 'b', name: 'b'}], result: {winners: ['b'], reason: 'Opponent conceded'}}); };
assert.ok(ended({}).includes('>Back to the hall<'));
assert.ok(ended({guestMode: true}).includes("data-tool='hall'>New game<"));
// Why a game for two ended, said to the one who reads it: "Opponent conceded" stood there also for the one who conceded (#1885)
assert.deepStrictEqual([['Opponent conceded', false], ['Opponent conceded', true], ["Depleted opponent's Life Force", false], ['Unknown', true]].map(([reason, won]) => TableModel.why(reason, won)), ['you conceded', 'your opponent conceded', 'you have no Life Force left', 'unknown']);
// A place with somebody who may be chosen does not stay folded, unless there are many of them (#1806)
const foldedPlace = (n, state) => {
    const places = Array.from({length: n}, (x, i) => ({index: i, system: 'S', cards: [{id: 'L' + i}], groups: [{near: false, cards: [{id: i, state: state}]}]}));
    const view = Object.assign(Object.create(TableView.prototype), {model: {locations: places}, systemOpen: {}});
    return [view.foldsPlace(places[0], TableView.CROWDED), view.folds({name: 'S', places: places}, 3)];
};
assert.deepStrictEqual(foldedPlace(2, ''), [true, true]);
assert.deepStrictEqual(foldedPlace(2, 'can'), [false, false]);
assert.deepStrictEqual(foldedPlace(4, 'can'), [true, true]);
// The open hand on a phone: any question that it cannot answer closes it, one with buttons as well (#1806)
const handAfter = (hand, other) => {
    const view = {handOpen: true, phone: () => true, ui: {pendingDecisionId: 7}, settings: {get: () => false, toggle() {}}};
    TableView.prototype.handForQuestion.call(view, {hand: hand, extra: [], sabacc: [], other: other || [], players: [], locations: [], fight: null});
    return view.handOpen;
};
assert.strictEqual(handAfter([{state: ''}]), false, 'answers to press');
assert.strictEqual(handAfter([{state: ''}], [{state: 'can'}]), false, 'cards elsewhere');
assert.deepStrictEqual([...TableView.systems([{system: 'B'}, {system: 'A'}, {system: 'B'}])].map((g) => g.name + g.places.length), ['B2', 'A1']);
const size = (card, known) => { const f = TableView.frame(card, known); return ((f[2] - f[0]) / (f[3] - f[1])).toFixed(2); };
[[{zone: 'SIDE_OF_TABLE'}, {category: 'OBJECTIVE', title: 'x'}], [{zone: 'AT_LOCATION'}, {category: 'CHARACTER', title: 'a & b'}], [{zone: 'LOCATIONS'}, {category: 'LOCATION', subtype: 'SYSTEM', title: 'x'}], [{zone: 'LOCATIONS', horizontal: true}, {category: 'LOCATION', title: 'x'}]]
    .forEach(([card, known]) => assert.strictEqual(size(card, null), size(card, known), card.zone + ' has the same shape before and after its facts'));
assert.deepStrictEqual([[90, 34, 150], [40, 34, 150], [150, 34, 150], [34, 34, 150]].map(([guess, least, most]) => [35, 77, 150, 999, 20].map((right) => { const steps = TableView.search(guess, least, most); let step = steps.next(); while (!step.done) step = steps.next(step.value <= right); return step.value; }).join()),
    Array(4).fill('35,77,150,150,34'), 'the largest size is found from any first guess');

// Strips and colors: a seat keeps its color and number for everybody, mine is the whole strip, names are escaped
const player = (id, index, mine, near) => ({id, index, number: index + 1, name: '<' + id + '>', mine, near: mine || near === true, side: [], piles: {}, race: '', politics: '', clock: {text: '', level: ''}, outOfPlay: '0'});
const drawn = (players, phone) => { const view = Object.create(TableView.prototype); Object.assign(view, {model: {players}, settings: {phone}, facts: {get: () => null, pending: () => false}, ui: {}}); return view; };
let view = drawn([player('a', 0, false), player('b', 1, true)], false), seats = view.seats(view.model);
assert.ok(/nt-lv-full nt-s1/.test(seats.far) && /nt-lv-full nt-s0/.test(seats.near) && !/'nt-num /.test(seats.far), 'two players: my color first, no numbers');
assert.ok(seats.far.includes('&lt;a&gt;') && !seats.far.includes('<a>'));
view = drawn(names.map((n, i) => player(n, i, i === 1)), false); seats = view.seats(view.model);
assert.strictEqual(seats.far.split('nt-lv-small').length, 8, 'seven opponents: short strips');
assert.ok(/nt-lv-full nt-s1/.test(seats.near) && /<i class='nt-num nt-s1'>2</.test(seats.near));
view = drawn([0, 1, 2, 3].map((i) => player(names[i], i, i === 1, i === 3)), true); seats = view.seats(view.model);
assert.ok(seats.near.indexOf('nt-s3') < seats.near.indexOf('nt-lv-full') && seats.near.indexOf('nt-s3') >= 0, 'my team above me, mine at the bottom');

// A crowded table: systems without me fold first unless opponents face each other there, then all without me, then single locations
const card = (id, owner) => ({id, blueprintId: '1_1', owner, zone: 'AT_LOCATION', image: 'x', attached: [], notes: [], state: ''});
const crowded = drawn(names.map((n, i) => Object.assign(player(n, i, i === 1), {team: String(i)})), false);
const spot = (system, id, ...owners) => ({index: id, system, cards: [Object.assign(card('loc' + id, 'me'), {zone: 'LOCATIONS'})], fight: '', groups: crowded.model.players.map((p) => ({player: p, near: p.mine, power: 3, cards: owners.filter((o) => o === p.id).map((o) => card(o + id, o))}))});
crowded.model.fight = null; crowded.systemOpen = {}; crowded.crowd = 0; crowded.opening = false;
crowded.model.locations = [spot('Hoth', 0), spot('Endor', 1, 'ann'), spot('Kessel', 2, 'ann', 'cat'), spot('Tatooine', 3, 'me', 'ann'), spot('Tatooine', 4, 'ann')];
const folded = (crowd) => { crowded.crowd = crowd; return [...TableView.systems(crowded.model.locations)].filter((g) => crowded.folds(g, crowd)).map((g) => g.name).join(); };
assert.deepStrictEqual([0, 1, 2, 3].map(folded), ['', 'Hoth,Endor', 'Hoth,Endor,Kessel', 'Hoth,Endor,Kessel']);
assert.deepStrictEqual([2, 3].map((crowd) => crowded.model.locations.map((p) => crowded.foldsPlace(p, crowd)).join()), ['false,false,false,false,false', 'false,true,true,false,true']);
crowded.systemOpen = {Endor: true, Tatooine: false};
assert.strictEqual(folded(1), 'Hoth,Tatooine', 'what the player opens or folds stays that way');
crowded.systemOpen = {'location loc4': true}; crowded.crowd = 3;
assert.ok(crowded.location(crowded.model.locations[4]).includes("class='nt-fold-again' data-system='location loc4'"), 'a location opened by hand can be folded again');
assert.ok(!crowded.location(crowded.model.locations[3]).includes('nt-fold-again'));
crowded.model.choice = ['ann', 'cat'];
assert.ok(crowded.location(crowded.model.locations[4]).includes("data-pick='0'") && /data-pick='2'/.test(crowded.seat(crowded.model.players[2], 'small')) && !/data-pick/.test(crowded.seat(crowded.model.players[3], 'small')), 'the players asked about are the answers');
crowded.model.choice = null;
crowded.systemOpen = {}; crowded.crowd = 3;
const drawnBlocks = [...TableView.systems(crowded.model.locations)].map((g) => crowded.block(g, 3)).join('');
crowded.model.locations.forEach((l) => l.cards.concat(...l.groups.map((g) => g.cards)).forEach((c) => assert.strictEqual(drawnBlocks.split("data-card='" + c.id + "'").length, 2, 'folded cards are still there, once: ' + c.id)));
assert.strictEqual(crowded.items(1)[0].groups.length, 2, 'the tiles stand together');

// A strip: the clock and how urgent it is, the life with frozen Force, the back of the cards for the hand, the open top of a pile to look at
const own = Object.assign(player('b', 1, true), {clock: {text: '0:40', level: 'danger'}, frozen: '3', handSize: '2',
    piles: {reserve: {id: 'r', faceDown: true, image: 'back.gif', count: '10'}, lost: {id: 'l', blueprintId: '1_1', image: 'front.gif', count: '4'}}});
// The small picture first, the scan once it is loaded; one that has no small picture is shown as it is
{
    const V = load(['tableView'], {Card: {thumbnailUrl: (url) => url.replace('big', 'small')}})('TableView'), v = Object.create(V.prototype);
    v.scans = {};
    assert.strictEqual(v.source("big'1"), "loading='lazy' data-full='big&#39;1' src='small&#39;1'");
    assert.strictEqual(v.source('other'), "loading='lazy' src='other'");
    v.scans.big2 = true;
    assert.strictEqual(v.source('big2'), "loading='lazy' src='big2'");
}
const strip = drawn([player('a', 0, false), own], false).seat(own, 'full');
assert.ok(strip.includes("<i class='nt-clock nt-danger'>0:40</i>") && strip.includes('<b>13</b><span>Life</span>'), strip);
assert.ok(/nt-handback'><img alt='' loading='lazy' src='back.gif'/.test(strip) && strip.includes("nt-p-lost' data-look='l'") && !strip.includes("data-look='r'"));
assert.ok([['TOP_OF_FROZEN_PILE', '1_9', true], ['TOP_OF_FROZEN_PILE', '5_23', false], ['HAND', '1_9', false]].every(([zone, bareBlueprint, hidden]) => TableModel.isHidden({zone, bareBlueprint}) === hidden), 'only Frozen Assets itself shows');

// The hand never scrolls: it overlaps when it must, shrinks last, and stands in lines on a phone
[1, 8, 12, 20, 40, 60].forEach((n) => [300, 613, 850].forEach((width) => {
    const h = TableLayout.hand(n, width, 108, false);
    assert.ok(n * h.w + (n - 1) * h.gap <= width + 1 && (n === 1 || h.w + h.gap >= 4), n + ' cards in ' + width + ': ' + JSON.stringify(h));
}));
assert.deepStrictEqual(plain(TableLayout.hand(5, 613, 108, false)), {w: 77, gap: 5});
assert.deepStrictEqual([3, 7, 10, 20].map((n) => TableLayout.hand(n, 800, 182, false).w), [129, 110, 96, 96], 'a large window: larger cards, side by side while there is room');
assert.strictEqual(TableLayout.hand(20, 613, 108, false).w, 77, '20 cards overlap at full size');
assert.strictEqual(TableLayout.hand(5, 613, 98, false).w, 69, 'a low window: the cards are as low as their line');
[8, 12, 20].forEach((n) => { const h = TableLayout.hand(n, 370, 503, true), across = Math.floor((370 + 5) / (h.w + 5)); assert.ok(Math.ceil(n / across) * (h.w * 1.403 + 5) <= 510, n + ' on a phone'); });

// The enlarged card is whole inside the window wherever the card pointed at is
const AutoZoom = load(['../autoZoomHandler'], {})('AutoZoom');
[[1040, 992], [1280, 720], [500, 900]].forEach(([width, height]) => [0, 200, 420, 800, width - 100].forEach((left) => [0, 300, height - 60].forEach((top) => [[640, 459], [459, 640]].forEach(([w, h]) => {
    const at = AutoZoom.placeBeside({left, right: left + 210, top, bottom: top + 150}, w, h, width, height);
    if (w > width) return;
    assert.ok(at.left >= 0 && at.top >= 0 && at.left + at.width <= width && at.top + h * at.width / w <= height, JSON.stringify([width, left, top, at]));
}))));
assert.deepStrictEqual(plain(AutoZoom.placeBeside({left: 100, right: 200, top: 300, bottom: 400}, 300, 400, 1040, 992)), {left: 185, top: 150, width: 300}, 'beside the card when there is room');
// Classic or new: which table a game opens in, what is remembered, and what happens when one fails (swccg-guild/work#1806)
const viewsWith = (saved, asked, classicSeats, screen) => {
    const kept = {data: Object.assign({}, saved), getItem(k) { return this.data[k] || null; }, setItem(k, v) { this.data[k] = v; }};
    const GameViews = load(['phoneScreen', '../bigGames', 'gameViews'], {screen: screen || {width: 1440, height: 900}, window: {localStorage: kept}, getUrlParam: () => asked || null})('GameViews');
    const views = Object.create(GameViews.prototype), said = [];
    Object.assign(views, {ui: {classicSeats, chatBox: {appendMessage: (text) => said.push(text)}}, big: false, broken: {}, current: null});
    views.show = function (id) { this.current = id; };
    views.showSwitch = () => {};
    views.show(views.wanted());
    return {views, kept: kept.data, said, opens: (count) => { views.seatsKnown(count); return views.current; }};
};
assert.strictEqual(viewsWith({}).opens(2), 'original');
assert.strictEqual(viewsWith({}, null, {}).opens(4), 'new', 'the usual table of a big game');
[[390, 844], [932, 430]].forEach(([width, height]) => {
    assert.strictEqual(viewsWith({}, null, {}, {width, height}).opens(2), 'new', 'a phone opens the table that has a layout for it');
    assert.strictEqual(viewsWith({gempTableView: 'original'}, null, {}, {width, height}).opens(2), 'original', 'unless the player chose the other one');
});
assert.strictEqual(viewsWith({}, null, {}, {width: 768, height: 1024}).opens(2), 'original', 'a tablet is no phone');
assert.strictEqual(viewsWith({gempTableView: 'new'}).opens(2), 'new', 'a choice from before counts for two players');
assert.strictEqual(viewsWith({gempTableView: 'original'}, null, {}).opens(4), 'new', 'and only for two');
assert.strictEqual(viewsWith({gempTableViewBig: 'original'}, null, {}).opens(8), 'original');
assert.strictEqual(viewsWith({gempTableViewBig: 'original'}).opens(8), 'new', 'no classic seats on this page');
assert.strictEqual(viewsWith({gempTableViewBig: 'original'}, null, {}).opens(2), 'original');
assert.strictEqual(viewsWith({}, 'new').opens(2), 'new');
assert.strictEqual(viewsWith({}, 'classic', {}).opens(3), 'original');
let page = viewsWith({}, null, {});
page.opens(3);
page.views.use('original');
assert.deepStrictEqual(page.kept, {gempTableViewBig: 'original'}, 'the choice for two players stays as it was');
page.opens(3); // after going back in the game
assert.strictEqual(page.views.current, 'original');
page.views.classicFailed(null);
assert.strictEqual(page.views.current, 'new');
assert.ok(page.said[0].startsWith('The classic table had a problem') && page.kept.gempTableViewBig === 'original');
page.views.use('original');
assert.strictEqual(page.views.current, 'new', 'it stays away from a table that failed');
page.views.failed('new', '');
assert.ok(page.views.current === 'new' && page.said[1].includes('reload'), 'nothing else is left');

console.log('new table passed');

// What was passed in advance: repeats are one entry, newest first
const passingContext = {Class: {extend: (x) => x}};
vm.runInNewContext(fs.readFileSync(dir + '/../passing.js', 'utf8') + '\nthis.Passing = Passing;', passingContext);
const passings = Object.assign(Object.create(passingContext.Passing), {state: {passed: ['Just lost 3 Force - Optional responses', 'Just lost 2 Force - Optional responses',
    'Just lost 1 Force - Optional responses', 'Just lost 1 Force - Optional responses', 'Choose Deploy action or Pass', 'Choose Deploy action or Pass'].map((what) => ({what, could: [{card: '1_1', title: 'A card'}]}))}});
assert.deepStrictEqual(Array.from(passings.passed(), (p) => p.what + ' x' + p.times), ['Just lost 3 Force x3', 'Just lost 1 Force x1', 'Deploy phase x2']);

// The order of finish of a big game, from its line in the log
const finish = TableModel.order(['x', 'Order of finish: 1. Leia and Han (out in round 4: Conceded); 2. ~OzzelBot 2 (out in round 9: Life Force depleted) and Bill (out in round 3: Conceded)'], ['Bill', 'Leia', '~OzzelBot 2', 'Han']);
assert.deepStrictEqual(JSON.parse(JSON.stringify(finish)), [[{id: 'Leia', out: ''}, {id: 'Han', out: 'out in round 4: Conceded'}],
    [{id: '~OzzelBot 2', out: 'out in round 9: Life Force depleted'}, {id: 'Bill', out: 'out in round 3: Conceded'}]]);
assert.strictEqual(TableModel.order(['Order of finish: 1. Somebody'], ['Bill']).length, 0, 'not a line about these players');
assert.strictEqual(TableModel.order([], ['Bill']).length, 0, 'an older replay has no such line');
