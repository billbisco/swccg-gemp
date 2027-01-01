// The Senate Politics panel's choices: defaults, what is kept, Light against Dark, and the stakes.
const assert = require('assert'), fs = require('fs'), vm = require('vm');
const context = vm.createContext({console, Class: {extend: (x) => x}});
vm.runInContext(fs.readFileSync(process.argv[2], 'utf8'), context);
const Setup = vm.runInContext('SenateBattleSetup', context);
const plain = (value) => JSON.parse(JSON.stringify(value));
const leaders = [['amidala', 'LIGHT'], ['yarua', 'LIGHT'], ['orn', 'DARK'], ['passel', 'DARK']].map(([id, side]) => ({id, side}));
const defaults = {leader: null, opponent: 'random', quick: false, stakes: 'credits', isPrivate: false, printed: false};

const store = {data: {}, getItem(k) { return k in this.data ? this.data[k] : null; }, setItem(k, v) { this.data[k] = v; }};
assert.deepStrictEqual(plain(Setup.load(store)), defaults, 'nothing kept yet');
const chosen = {leader: 'orn', opponent: 'yarua', quick: true, stakes: 'fun', isPrivate: true, printed: false};
Setup.save(store, chosen);
assert.deepStrictEqual(plain(Setup.load(store)), chosen, 'the last choices come back');
store.data[Setup.KEY] = '{broken';
assert.deepStrictEqual(plain(Setup.load(store)), defaults, 'unreadable choices fall back');
const blocked = {getItem() { throw new Error('blocked'); }, setItem() { throw new Error('blocked'); }};
assert.deepStrictEqual(plain(Setup.load(blocked)), defaults);
Setup.save(blocked, chosen);
assert.deepStrictEqual(plain(Setup.load(null)), defaults, 'no storage at all');
Setup.save(null, chosen);

assert.strictEqual(Setup.settle(defaults, leaders).leader, 'amidala', 'the first leader to begin with');
assert.deepStrictEqual(plain(Setup.settle(chosen, leaders)), chosen);
assert.strictEqual(Setup.settle({leader: 'amidala', opponent: 'yarua'}, leaders).opponent, 'random', 'always Light against Dark');
assert.strictEqual(Setup.settle({leader: 'amidala', opponent: 'amidala'}, leaders).opponent, 'random');
assert.strictEqual(Setup.settle({leader: 'gone', opponent: 'gone'}, leaders).opponent, 'random', 'a leader who is no longer there');
assert.strictEqual(Setup.settle(chosen, []).leader, null);
assert.deepStrictEqual(plain(Setup.ofSide(leaders, Setup.otherSide('LIGHT'))).map((d) => d.id), ['orn', 'passel']);
assert.deepStrictEqual(plain(Setup.ofSide(leaders, Setup.otherSide('DARK'))).map((d) => d.id), ['amidala', 'yarua']);

const credits = {...chosen, stakes: 'credits'};
assert.strictEqual(Setup.stakesFor(credits, 410), 'credits');
assert.strictEqual(Setup.stakesFor(credits, 0), 'fun', 'nothing to bet');
assert.strictEqual(Setup.stakesFor(credits, null), 'credits', 'the server knows better');
assert.strictEqual(Setup.stakesFor(chosen, 410), 'fun');
assert.strictEqual(Setup.creditsText(410), 'You have 410 credits');
assert.strictEqual(Setup.creditsText(1), 'You have 1 credit');
assert.strictEqual(Setup.creditsText(0), 'You have no credits');

assert.deepStrictEqual(plain(Setup.request(credits, 410, null)),
    {leader: 'orn', opponent: 'yarua', quick: 'true', stakes: 'credits', isPrivate: 'true'});
assert.strictEqual(Setup.request(credits, 0, null).stakes, 'fun');
assert.strictEqual(Setup.request(chosen, 410, "O'Neil").participantId, "O'Neil");

// the first game is the tutorial until it is started or skipped; without storage nobody is held up by it
delete store.data[Setup.TUTORIAL_KEY];
assert.strictEqual(Setup.isFirstGame(store), true);
Setup.tutorialDone(store);
assert.strictEqual(Setup.isFirstGame(store), false);
assert.strictEqual(Setup.isFirstGame(blocked), false);
assert.strictEqual(Setup.isFirstGame(null), false);
Setup.tutorialDone(null);
assert.strictEqual(Setup.request(chosen, 410, null, true).tutorial, 'true');
assert.strictEqual('tutorial' in Setup.request(chosen, 410, null, false), false);

// the printed rules: only where the server offers them, for fun and without the tutorial
const trial = {...credits, printed: true};
assert.strictEqual(Setup.byPrintedRules(trial, true), true);
assert.strictEqual(Setup.byPrintedRules(trial, false), false, 'kept from the Test server, opened elsewhere');
assert.strictEqual(Setup.byPrintedRules(credits, true), false);
assert.deepStrictEqual(plain(Setup.request(trial, 410, null, true, true)),
    {leader: 'orn', opponent: 'yarua', quick: 'true', stakes: 'fun', isPrivate: 'true', printed: 'true'});
assert.strictEqual('printed' in Setup.request(trial, 410, null, false, false), false);
