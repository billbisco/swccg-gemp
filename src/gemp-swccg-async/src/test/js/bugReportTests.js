// Run by BugReportPageTests (node): what the player reads, and the text an admin copies.
const assert = require('assert'), fs = require('fs'), vm = require('vm');
const context = vm.createContext({console, $: {each: (list, f) => list.forEach((x, i) => f(i, x)), trim: (s) => s.trim()}});
['bugReport', 'reportPlayer', 'bugReportsAdmin'].forEach((n) => vm.runInContext(fs.readFileSync(process.argv[2] + '/' + n + '.js', 'utf8'), context, {filename: n}));

[0, 400, 401, 403, 404, 429, 503, 500].forEach((status) => {
    const said = context.BugReport.problem(status);
    assert.ok(/^[A-Z].*\.$/.test(said), said);
});
assert.ok(context.BugReport.problem('429').includes('last hour'));

const admin = context.BugReportsAdmin;
admin.plainText = (s) => s;
const decks = [{player: 'Luke', replays: '12', deck: 'Mine', cards: ['2x 1_19 Luke Skywalker'], outside: ['1x 1_1 Shield']}, {player: '~OzzelBot', replays: '~OzzelBot', cards: []}];
assert.strictEqual(admin.replayLabel('12$abc', decks), 'Replay as Luke saw it');
assert.strictEqual(admin.replayLabel('13$abc', decks), 'Replay');
assert.strictEqual(admin.replayLabel('13$abc', null), 'Replay');
const text = admin.asText({id: 3, time: 0, gameId: 'g', format: null, replays: ['12$abc'], note: 'words', decks: decks, log: 'line'});
['Problem report 3', '12$abc', 'words', 'Deck of Luke: Mine', '2x 1_19 Luke Skywalker', 'Outside the deck:', 'line'].forEach((part) => assert.ok(text.includes(part), part));
[0, 400, 401, 404, 409, 429, 503, 500].forEach((status) => assert.ok(/^[A-Z].*\.$/.test(context.ReportPlayer.problem(status)), String(status)));
const about = admin.asText({id: 4, time: 0, reportedId: 13, reported: 'Leia', reporter: 'Luke', reason: 'abuse', note: 'words', replays: []});
['Leia (Player ID 13)', 'Insults or harassment', 'words'].forEach((part) => assert.ok(about.includes(part), part));
assert.ok(!about.includes('Luke'), 'the text to pass on does not name the reporter');
assert.deepStrictEqual(Object.keys(context.ReportPlayer.REASONS), process.argv[3].split(','));
console.log('bugReport ok');
