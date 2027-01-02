// Run by BugReportPageTests (node): what the player reads, and the text an admin copies.
const assert = require('assert'), fs = require('fs'), vm = require('vm');
const context = vm.createContext({console, $: {each: (list, f) => list.forEach((x, i) => f(i, x)), trim: (s) => s.trim()}});
['feedbackButton', 'feedback', 'reportPlayer', 'bugReportsAdmin'].forEach((n) => vm.runInContext(fs.readFileSync(process.argv[2] + '/' + n + '.js', 'utf8'), context, {filename: n}));

[0, 400, 401, 403, 404, 409, 423, 429, 503, 500].forEach((status) => {
    const said = context.FeedbackForm.problem(status);
    assert.ok(/^[A-Z].*\.$/.test(said), said);
});
assert.ok(context.FeedbackForm.problem('429').includes('one hour'));

const admin = context.BugReportsAdmin;
admin.plainText = (s) => s;
const decks = [{player: 'Luke', replays: '12', deck: 'Mine', cards: ['2x 1_19 Luke Skywalker'], outside: ['1x 1_1 Shield']}, {player: '~OzzelBot', replays: '~OzzelBot', cards: []}];
assert.strictEqual(admin.replayLabel('12$abc', decks), 'Replay as Luke saw it');
assert.strictEqual(admin.replayLabel('13$abc', decks), 'Replay');
assert.strictEqual(admin.replayLabel('13$abc', null), 'Replay');
const text = admin.asText({id: 3, time: 0, gameId: 'g', format: null, replays: ['12$abc'], note: 'words', decks: decks, log: 'line'});
['Problem report 3', '12$abc', 'words', 'Deck of Luke: Mine', '2x 1_19 Luke Skywalker', 'Outside the deck:', 'line'].forEach((part) => assert.ok(text.includes(part), part));
[0, 400, 401, 404, 409, 423, 429, 503, 500].forEach((status) => assert.ok(/^[A-Z].*\.$/.test(context.ReportPlayer.problem(status)), String(status)));
context.$.map = (list, f) => Array.isArray(list) ? list.map((x) => f(x)) : Object.keys(list).map((k) => f(list[k], k));
const about = admin.groupAsText({player: 'Leia', playerId: 13, ids: [4, 3], senders: {Luke: 2}, reports: [{id: 4, time: 0, reasons: ['abuse', 'name'], reporter: 'Luke', note: 'words', replays: ['13$a']}]});
['Leia (Player ID 13): 2', 'Insults or harassment, Offensive name', 'words', '13$a', 'And 1 more'].forEach((part) => assert.ok(about.includes(part), part));
assert.ok(!about.includes('Luke'), 'the text to pass on does not name the sender');
assert.strictEqual(admin.counted({abuse: 2, name: 1}, context.ReportPlayer.REASONS), 'Insults or harassment (2), Offensive name');
assert.deepStrictEqual(Object.keys(context.ReportPlayer.REASONS), process.argv[3].split(','));
assert.deepStrictEqual(Object.keys(context.FeedbackForm.THANKS), process.argv[4].split(','));
// A moment: the line, and how far it is from the start of its turn
const log = ['Luke deals', "Start of Leia's turn #1", 'Leia activates', "Start of Luke's turn #1", 'Luke hits', 'Luke hits'];
context.ReplayControls = {lineText: (line) => line};
context.playerNameText = (name) => name;
context.Feedback.lines = log;
const moment = (i) => JSON.parse(JSON.stringify(context.Feedback.momentOf(i)));
assert.deepStrictEqual(moment(5), {turn: "Start of Luke's turn #1", after: 2, line: 'Luke hits'});
assert.deepStrictEqual(moment(3), {turn: "Start of Luke's turn #1", after: 0, line: "Start of Luke's turn #1"});
assert.deepStrictEqual(moment(0), {turn: '', after: 0, line: 'Luke deals'});
assert.strictEqual(context.Feedback.momentOf(-1), null);
assert.strictEqual(context.Feedback.momentName(moment(5)), 'Turn 1, Luke: Luke hits');
assert.strictEqual(context.Feedback.momentName(moment(3)), 'Turn 1, Luke');
assert.strictEqual(context.Feedback.momentName(moment(0)), 'Luke deals');
const idea = admin.asText({id: 9, time: 0, kind: 'idea', reporter: 'Luke', gameId: '', note: 'More music', replays: []});
assert.ok(idea.includes('Ideas') && idea.includes('More music') && !idea.includes('Luke'), idea);
// The end of a game, said to the player; with several players, or without a reason, the log's line stays
context.TableModel = {why: (reason, won) => reason + (won ? ' +' : ' -')};
const ending = (line, others) => context.FeedbackForm.ending(line, others);
assert.strictEqual(ending('Leia is the winner due to: Opponent conceded', ['Leia']), 'Leia won: Opponent conceded -.');
assert.strictEqual(ending('Luke is the winner due to: Opponent conceded', ['Leia']), 'You won: Opponent conceded +.');
assert.strictEqual(ending('Luke is the winner due to: X', ['Leia', 'Han']), 'Luke won: X -.');
assert.strictEqual(ending('Luke and Han are the winners due to: X', ['Leia', 'Han', 'Lando']), 'Luke and Han won: X -.');
// What the game paid, or why not
context.GEMP_SERVER = '';
vm.runInContext(fs.readFileSync(process.argv[2] + '/common.js', 'utf8'), context, {filename: 'common'});
context.playerNameText = (name) => name;
const paid = (why) => context.FeedbackForm.credits({why: why, credits: why === 'paid' ? 150 : 0, opponent: 'Rey', opponents: 5, turns: 4});
assert.strictEqual(paid('paid'), '+150 credits for playing Rey.');
assert.strictEqual(paid('same'), 'No credits: you were already paid for a game with Rey this week.');
['week', 'short', 'visitor'].forEach((why) => assert.ok(/^No credits: .*\.$/.test(paid(why)), paid(why)));
// Where a table is made: the amounts are the server's
const line = (amounts) => context.SiteCredits.gameLine(amounts);
assert.ok(line({game: 175, opponentsPerWeek: 3}).startsWith('A finished game between two people pays you both 175 credits'));
assert.ok(line({game: 150, opponentsPerWeek: 5, opponentsThisWeek: 2}).endsWith('You have had 2 this week.'));
assert.ok(line({game: 150, opponentsPerWeek: 5, opponentsThisWeek: 5}).endsWith('You have had them all this week.'));
assert.strictEqual(line({game: 0, opponentsPerWeek: 5}), '');
console.log('feedback ok');
