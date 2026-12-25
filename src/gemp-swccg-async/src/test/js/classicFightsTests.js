// Fights on the classic table with 3 to 8 players (swccg-guild/work#1806): who stands where, and that no card is left out.
const assert = require('assert'), fs = require('fs'), vm = require('vm');
const dir = process.argv[2];
const div = () => ({css() {}, append() {}, remove() {}});
const $ = (what) => what === '<div/>' ? {text: (t) => ({html: () => String(t)})} : {text: () => '', 0: {style: {}}};
const context = vm.createContext({console, window: {}, playerNameText: (n) => n, $,
    ClassicSeats: {esc: String, nothing: () => ({}), cardWidth: (count, w, h) => Math.min(w, h / (1 + (count - 1) / 2) / 1.4)}});
['tableModel', 'classicFights'].forEach((n) => vm.runInContext(fs.readFileSync(dir + '/' + n + '.js', 'utf8'), context, {filename: n}));
const get = (name) => vm.runInContext(name, context);
const ClassicFights = get('ClassicFights');

const element = (attributes) => ({attributes: Object.entries(attributes).map(([name, value]) => ({name, value})), getAttribute: (n) => attributes[n] === undefined ? null : attributes[n]});
const event = (tags) => ({getAttribute: () => null, getElementsByTagName: (name) => (tags[name] || []).map(element)});
const table = (ids, teams, me, cards, more, tags) => {
    const ui = Object.assign({allPlayerIds: ids, playerTeams: teams, playerSides: '', bottomPlayerId: me, currentPlayerId: ids[0], locationDivs: [div(), div()],
        lastGameStats: event(Object.assign({playerZones: ids.map((name) => ({name}))}, tags))}, more);
    const team = (id) => teams.split(',')[ids.indexOf(id)];
    const seats = {ui, cards: () => cards.map((data) => ({data})), isAt: (card, i) => card.zone === 'AT_LOCATION' && card.locationIndex === i,
        isMine: (id) => team(id) === team(me), color: (id) => ids.indexOf(id), index: (id) => ids.indexOf(id), badge: () => ''};
    return new ClassicFights(seats);
};
let next = 1;
const card = (owner, more) => Object.assign({cardId: String(next++), owner, zone: 'AT_LOCATION', locationIndex: 1}, more);
const ids = (parties) => Array.from(parties, (p) => p.player.id);
const everyCardOnce = (fights, fight, cards) => {
    const taking = [].concat(...[0, 1].map((i) => [].concat(...fight.sides[i].parties.map((p) => cards.filter((c) => c.owner === p.player.id && fights.takes(fight, i)(c))))));
    assert.strictEqual(new Set(taking).size, taking.length, 'no card is in two places');
    assert.strictEqual(taking.length + [].concat(...fight.strips).reduce((sum, s) => sum + s.count, 0), cards.length, 'every card has a place');
};

// A battle of several, seen by a defender, an attacker's partner who stays out, and somebody of a third team
const sides = {battleSide: [{side: 'attackers', players: 'a,c', joined: 'c', turn: 'c', acted: 'a', power: '12', numBattleDestiny: '1', go: 'true'},
    {side: 'defenders', players: 'b', power: '7', battleDamageRemaining: '5', battleAttritionRemaining: '4', immuneToRemainingAttrition: 'true'}]};
const battling = () => [card('a', {inBattle: true}), card('a'), card('c', {inBattle: true}), card('b', {inBattle: true}), card('d'), card('d')];
const battle = (me, teams) => {
    const cards = battling(), fights = table(['a', 'b', 'c', 'd'], teams, me, cards, {battleLocationIndex: '1'}, sides), fight = fights.fight();
    everyCardOnce(fights, fight, cards);
    return {fights, fight};
};
let {fights, fight} = battle('b', '0,1,0,1');
assert.deepStrictEqual(ids(fight.sides[0].parties), ['a', 'c'], 'the attackers are above for a defender');
assert.deepStrictEqual(ids(fight.sides[1].parties), ['b']);
assert.deepStrictEqual(ids(fight.strips[1]), ['d'], 'a partner who is not in it is on my edge');
assert.deepStrictEqual(ids(fight.strips[0]), ['a'], 'a card of an attacker that stays out is on the other edge');
let html = ClassicFights.headHtml(fight.sides[1], 'Battle');
assert(/>7</.test(html) && />5</.test(html) && /cf-immune/.test(html), 'power, damage and immunity: ' + html);
assert(/Attackers, to act/.test(ClassicFights.headHtml(fight.sides[0], 'Battle')));
assert(/joined, to act/.test(fights.labelHtml(fight.sides[0].parties[1])) && /has acted/.test(fights.labelHtml(fight.sides[0].parties[0])));
assert.deepStrictEqual(ids(battle('c', '0,1,0,1').fight.sides[1].parties), ['a', 'c'], 'my side is below');
assert.strictEqual(battle('d', '0,1,2,3').fight.sides[1].role, 'Attackers', 'for somebody in neither side the attackers are below');
const key = ClassicFights.keyOf(fight);
fight.sides[0].total = '99';
assert.strictEqual(ClassicFights.keyOf(fight), key, 'a new number moves nothing');

// An attack: creatures of the same player on both sides, and one of nobody at the table
let cards = [card('b', {attackingInAttack: true}), card('b', {defendingInAttack: true}), card('a')];
fights = table(['a', 'b', 'c'], '0,1,2', 'b', cards, {attackLocationIndex: 1, playerIdAttacking: 'b', playerIdDefending: 'b'});
fight = fights.fight();
everyCardOnce(fights, fight, cards);
assert.deepStrictEqual([ids(fight.sides[0].parties), ids(fight.sides[1].parties)], [['b'], ['b']]);
fights = table(['a', 'b', 'c'], '0,1,2', 'c', cards, {attackLocationIndex: 1, playerIdAttacking: null, playerIdDefending: 'b'});
everyCardOnce(fights, fights.fight(), cards);

// A duel during a battle: the duel is shown, the rest of the battle waits at the edges
cards = [card('a', {inBattle: true, inDuelOrLightsaberCombat: true}), card('a', {inBattle: true}), card('b', {inBattle: true, inDuelOrLightsaberCombat: true})];
fights = table(['a', 'b', 'c'], '0,1,2', 'a', cards, {battleLocationIndex: 1, duelOrLightsaberCombatLocationIndex: 1}, sides);
fight = fights.fight();
assert.strictEqual(fight.kind, 'Duel');
everyCardOnce(fights, fight, cards);
assert.deepStrictEqual(ids(fight.sides[1].parties), ['a']);

// Sabacc and Podrace
const zones = {playerZones: [{name: 'a', sabaccTotal: '21', raceTotal: '9', SABACC_HAND: '2'}, {name: 'b', sabaccTotal: '-2', raceTotal: '14', SABACC_HAND: '3'}, {name: 'c', sabaccTotal: '-1', raceTotal: '-1'}],
    podrace: [{racers: 'a,b', controlOf: 'c'}]};
fights = table(['a', 'b', 'c'], '0,1,2', 'a', [], {showSabaccHand: true}, zones);
const hands = fights.sabacc();
assert.deepStrictEqual(Array.from(hands.sides, (s) => s.player.id + s.total), ['a21', 'b?'], 'those with a hand, me first; a hidden total stays hidden');
assert(/b[^]*14[^]*a/.test(fights.raceHtml(fights.race())) && /Next race destiny: c/.test(fights.raceHtml(fights.race())));
assert(fights.bandHeight(400) > 0);
assert.strictEqual(table(['a', 'b', 'c'], '0,1,2', 'a', [], {}).bandHeight(400), 0, 'no band without either');
assert.strictEqual(table(['a', 'b', 'c'], '0,1,2', 'a', [], {}).fight(), null);

// Everybody gets a cell, and a row fits its width
const party = (n) => ({cards: new Array(n)});
[[4, 1, 1, 9], [2], [1, 1, 1, 1, 1, 1, 1]].forEach((counts) => {
    const rows = ClassicFights.rows(counts.map(party), 420, 150);
    assert.strictEqual([].concat(...rows).length, counts.length);
    rows.forEach((row) => assert(row.reduce((sum, c) => sum + c.width, 0) <= 421));
});
console.log('classic fights passed');
