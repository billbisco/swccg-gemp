// The page of a Podrace for up to eight: run with node. argv: js/gemp-016/podraceEight.js
const assert = require('assert'), fs = require('fs'), path = require('path'), vm = require('vm');
const dir = path.dirname(path.resolve(process.argv[2])), read = (f) => fs.readFileSync(path.join(dir, f), 'utf8');
const nothing = () => {};
const $ = Object.assign(() => ({ready: nothing}), {extend: Object.assign});
const sandbox = {$, window: {innerWidth: 1366, innerHeight: 768}, document: {querySelector: () => null, getElementById: () => null}, console, module: undefined,
    getUrlParam: () => null, GEMP_SERVER: '', GempSwccgCommunication: function () {}, PodraceSound: function () {}, performance: {now: () => 0}};
vm.runInNewContext(['podraceLogic.js', 'podraceTable.js', 'podraceEight.js'].map(read).join('\n') + '\nthis.Page = PodraceEight;', sandbox);
const page = new sandbox.Page(), plain = (x) => JSON.parse(JSON.stringify(x));

const seat = (n, name, more) => Object.assign({seat: n, name, house: false, racer: 'Sebulba', racerId: 'sebulba', total: 0}, more);
const view = {me: 4, race: 99, leg: 2, phase: 'pits', seats: [seat(0, 'Rey'), seat(2, 'Dud Bolt', {house: true}), seat(4, 'Finn', {options: [
    {index: 0, action: 'hit', label: 'Hit Racer', card: {cardId: 501}, with: null, targets: [{seat: 0, hint: 'More than 3'}]},
    {index: 1, action: 'prep', label: 'Podrace Prep: race Jawa', card: {cardId: 502}, with: {cardId: 503}, targets: []},
    {index: 2, action: 'sebulba', label: 'Flame emitter', card: null, with: null, targets: [{seat: 2, hint: ''}]},
    {index: 3, action: 'pitstop', label: 'Repair stop', card: null, with: null, targets: []}]})]};

//test1: one's own Podracer first, then the others by their seats; people by their names
const racers = page.racersOf(view);
assert.deepStrictEqual(plain(racers.map((r) => r.seat)), [4, 0, 2]);
assert.strictEqual(racers[0].you, true);
assert.strictEqual(page.who(racers[1]), 'Rey');

//test2: the options lie on the cards they use, and no pit stop is always there, last
const question = page.question(view, racers[0]), places = sandbox.PodraceLogic.places(question, [{cardId: 501}, {cardId: 502}, {cardId: 503}]);
assert.deepStrictEqual(Object.keys(places.hand), ['501', '503']);
assert.strictEqual(places.ability.length, 1);
assert.strictEqual(places.buttons.length, 1);
assert.strictEqual(places.draw.index, -1);
assert.strictEqual(places.draw.label, 'No pit stop');
assert.strictEqual(page.question(Object.assign({}, view, {phase: 'draw'}), racers[0]), null);
assert.strictEqual(page.question(view, racers[1]), null, 'nobody is asked for somebody else');

//test3: the numbers after an event, for all or for one
page.shown = {0: {total: 5}, 4: {total: 1}};
const event = {after: {0: [9, 3, 1, 0], 4: [7, 2, 0, 1]}};
page.afterEvent(event, 4);
assert.deepStrictEqual(plain(page.shown), {0: {total: 5}, 4: {total: 7, force: 2, damaged: false, noDraw: true}});
page.afterEvent(event);
assert.strictEqual(page.shown[0].damaged, true);

//test4: a replay: each frame has only what is new, and no event twice
const frames = plain(sandbox.Page.frames({frames: [
    {at: 0, set: {phase: 'grid', me: 4}, seats: {0: seat(0, 'Rey'), 4: seat(4, 'Finn')}},
    {at: 900, set: {phase: 'draw', events: [{id: 1}]}, seats: {4: seat(4, 'Finn', {total: 6})}},
    {at: 2000, set: {phase: 'pits'}, seats: {0: null}}]}));
assert.deepStrictEqual(frames.map((v) => [v.phase, v.at, v.events.length, v.seats.length]), [['grid', 0, 0, 2], ['draw', 900, 1, 2], ['pits', 2000, 0, 1]]);

//test5: the words on the page keep to the house rules, and the sites are those of the course
const html = fs.readFileSync(path.join(dir, '../../podrace-eight.html'), 'utf8'), script = read('podraceEight.js');
for (const text of [html, script])
    assert.ok(!/[\u2014\u00ab\u00bb]/.test(text) && !/\bfair/i.test(text));
const course = JSON.parse(fs.readFileSync(path.join(dir, '../../../../../../gemp-swccg-server/src/main/resources/podrace/racers.json'), 'utf8')).course;
course.forEach((site) => assert.ok(script.includes('["' + site.card + '", "' + site.title.replace('Tatooine: ', '') + '"]'), site.title));
console.log('ok');
