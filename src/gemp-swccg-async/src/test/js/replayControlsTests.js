// The places a replay stops at, its turns, where the way to a moment starts, and what the inspector tells without written infos.
const assert = require('assert');
const fs = require('fs');
const vm = require('vm');
const cards = new Map();
const context = vm.createContext({URL, $: (div) => ({data: () => cards.get(div)})});
vm.runInContext(fs.readFileSync(process.argv[2], 'utf8') + '\nthis.Replay = ReplayControls;', context, {filename: process.argv[2]});
const {Replay} = context;
const plain = (value) => JSON.parse(JSON.stringify(value));
const events = (...list) => list.map(([type, more]) => ({getAttribute: (name) => name === 'type' ? type : (more || {})[name] || null}));

const game = events(['P'], ['PCIP'], ['GS'], ['TC', {participantId: 'a'}], ['M', {message: "Start of a's turn #1"}], ['RCFP'], ['M'],
    ['P'], ['PCIPAR'], ['TC', {participantId: 'a'}], ['GPC', {phase: 'Deploy (turn #1)'}], ['CI'], ['MCIP'], ['TC', {participantId: 'b'}], ['M', {message: "Start of b's turn #1"}], ['D']);
const types = game.map((e) => e.getAttribute('type'));

//test1: a step stops before each event that shows, and at the end
const stops = Replay.stopsOf(types);
assert.deepStrictEqual(plain(stops), [1, 5, 8, 12, 16]);
assert.strictEqual(Replay.next(stops, 5), 8);
assert.strictEqual(Replay.previous(stops, 5), 1);
assert.strictEqual(Replay.previous(stops, 1), 0);
//test2: the turns; the one sent again after an undo is listed once, a turn without anything to see leads to the end
assert.deepStrictEqual(plain(Replay.turnsOf(game, stops)), [{at: 5, player: 'a', number: 1}, {at: 16, player: 'b', number: 1}]);
assert.strictEqual(Replay.nameOf({player: 'b', number: 1}), 'Turn 1: b');
//test3: the way to a moment goes on from here, or starts where the whole table is sent
const replay = new Replay({}, game);
replay.at = 6;
assert.strictEqual(replay.startFor(6), 6);
assert.strictEqual(replay.startFor(3), 0);
assert.strictEqual(replay.startFor(12), 7);
replay.at = 14;
assert.strictEqual(replay.startFor(15), 14);
assert.strictEqual(replay.startFor(9), 7);
//test4: a link to a moment keeps the address of the replay
assert.strictEqual(Replay.linkTo('https://swccg.com/gemp/game.html?replayId=17$abc&achievement=x#y', 42), 'https://swccg.com/gemp/game.html?replayId=17$abc&at=42');
//test4b: the place of a line of the log; the replays of the two seats have different events and the same log
Replay.lineText = (text) => text || '';
const say = (message) => ['M', {message: message}];
const one = new Replay({}, events(['P'], say("Start of a's turn #1"), say('a hits'), ['RCFP'], say('undone'), say("Start of a's turn #1"), say('a hits'), say('a hits'), ['X'], say('a wins')));
const other = new Replay({}, events(['P'], ['GS'], ['X'], say("Start of a's turn #1"), say('a hits'), say('undone'), say("Start of a's turn #1"), say('a hits'), ['X'], ['X'], say('a hits'), say('a wins')));
const place = (turn, after, line) => [one, other].map((r) => r.placeOf(JSON.stringify({turn: turn, after: after, line: line})));
assert.deepStrictEqual(place("Start of a's turn #1", 2, 'a hits'), [8, 11]);
assert.deepStrictEqual(place("Start of a's turn #1", 0, "Start of a's turn #1"), [6, 7]);
assert.deepStrictEqual(place("Start of a's turn #1", 2, 'undone'), [5, 6], 'in the turn that was undone');
assert.deepStrictEqual(place('', 400, 'a wins'), [10, 12], 'the page was loaded again during the game');
assert.deepStrictEqual(place("Start of a's turn #1", 9, 'not there'), [6, 7], 'at least the turn');
assert.deepStrictEqual([place('', 0, 'nothing'), one.placeOf('{no')], [[0, 0], 0]);
//test5: what the table shows; a face-down card is counted, not named, and a title cannot break the page
const site = {cardId: '1', zone: 'LOCATIONS', locationIndex: 2, blueprintId: '1_128', bareBlueprint: '1_128', blueprintHorizontal: true, owner: 'a', attachedCards: []};
const saber = {cardId: '3', zone: 'ATTACHED', blueprintId: '1_324', bareBlueprint: '1_324', owner: 'b', attachedCards: []};
const down = {cardId: '4', zone: 'STACKED_FACE_DOWN', blueprintId: '-1_2', bareBlueprint: '-1_2', owner: 'b', attachedCards: []};
const vader = {cardId: '2', zone: 'AT_LOCATION', locationIndex: 2, blueprintId: '1_168', bareBlueprint: '1_168', owner: '<b>', attachedCards: ['s', 'd']};
cards.set('s', saber); cards.set('d', down);
const told = (card) => Replay.describe(card, [site, vader, saber, down], (c) => ({'1_128': 'Cantina', '1_168': "<Vader's>"})[c.blueprintId]);
assert.ok(told(vader).includes("<div>Owner: &#60;b&#62;</div><div>At: <div class='cardHint' value='1_128' data-horizontal='true'>Cantina</div></div>"), told(vader));
assert.ok(told(vader).includes("Cards on it: <div class='cardHint' value='1_324'>1_324</div>"));
assert.ok(told(vader).includes('Stacked cards: 1 (1 face down)'));
assert.ok(told(saber).includes("On: <div class='cardHint' value='1_168'>&#60;Vader&#39;s&#62;</div>") && told(saber).includes('At: '));
//test6: written infos are for cards on table only
replay.infos = {2: 'info', 9: 'old'};
assert.strictEqual(replay.infoOf(vader), 'info');
assert.strictEqual(replay.infoOf({cardId: '9', zone: 'HAND'}), null);
assert.strictEqual(replay.infoOf(site), null);

console.log('replay controls passed');
