// Run by DeckBuilderSessionRestoreTests (node). Exits non-zero on the first failure.
var assert = require("assert");
var R = require(process.argv[2]);

function card(id) {
    return {blueprintId: id, testingText: null, backSideTestingText: null, horizontal: "false"};
}
function snap(deck, outside) {
    return {deck: deck.map(card), outside: (outside || []).map(card)};
}

var now = 1700000000000;
var path = "/play/deckBuild.html";
var meta = {deckName: "Luke", sampleDeck: false, path: path};

//test1: cards and a name are worth storing
var stored = R.payload(snap(["1_1", "1_2"], ["200_16"]), meta, now);
assert.strictEqual(stored.v, 1);
assert.strictEqual(stored.deckName, "Luke");
assert.strictEqual(stored.sampleDeck, false);
assert.strictEqual(stored.deck.length, 2);
assert.strictEqual(stored.outside[0].blueprintId, "200_16");
assert.strictEqual(stored.at, now);
assert.strictEqual(stored.path, path);

//test2: an empty unnamed deck is not stored; a named empty deck is
assert.strictEqual(R.payload(snap([], []), {deckName: null, sampleDeck: false, path: path}, now), null);
assert.strictEqual(R.payload(snap([], []), {deckName: "", sampleDeck: false, path: path}, now), null);
var namedEmpty = R.payload(snap([], []), {deckName: "Luke", sampleDeck: false, path: path}, now);
assert.strictEqual(namedEmpty.deckName, "Luke");
assert.strictEqual(namedEmpty.deck.length, 0);

//test3: the same URL within 45 minutes comes back; a different URL does not
var raw = JSON.stringify(stored);
var back = R.read(raw, now + 1000, path);
assert.strictEqual(back.deck[0].blueprintId, "1_1");
assert.strictEqual(back.outside[0].blueprintId, "200_16");
assert.strictEqual(R.read(raw, now + 1000, "/play/deckBuild.html?joinFix=1&deckName=Luke"), null);
assert.strictEqual(R.read(raw, now + 1000, "/play/hall.html"), null);

//test3b: the Maybe pile and the notes come too, and are enough to be worth storing; a stash from before has none
var beside = R.read(JSON.stringify(R.payload(Object.assign(snap([], []), {maybe: [card("1_9")]}), {deckName: null, path: path, notes: "vs Hunt Down"}, now)), now, path);
assert.strictEqual(beside.maybe[0].blueprintId, "1_9");
assert.strictEqual(beside.notes, "vs Hunt Down");
var before = JSON.parse(raw);
delete before.maybe;
delete before.notes;
assert.deepStrictEqual([R.read(JSON.stringify(before), now, path).maybe, R.read(JSON.stringify(before), now, path).notes], [[], ""]);

//test4: older than 45 minutes, or from the future, is not applied
assert.strictEqual(R.read(raw, now + R.MAX_AGE_MS + 1, path), null);
assert.ok(R.read(raw, now + R.MAX_AGE_MS, path) != null);
assert.strictEqual(R.read(raw, now - 60001, path), null);

//test5: malformed, wrong version, too many cards, and a bad card are not applied
assert.strictEqual(R.read("not json", now, path), null);
assert.strictEqual(R.read("", now, path), null);
assert.strictEqual(R.read("null", now, path), null);
var badVersion = JSON.parse(raw);
badVersion.v = 2;
assert.strictEqual(R.read(JSON.stringify(badVersion), now, path), null);
var huge = [];
for (var i = 0; i < R.MAX_CARDS + 1; i++)
    huge.push("1_1");
assert.strictEqual(R.payload(snap(huge, []), meta, now), null);
var broken = snap(["1_1"], []);
broken.deck[0].blueprintId = "";
assert.strictEqual(R.payload(broken, meta, now), null);
broken.deck[0].blueprintId = 12;
assert.strictEqual(R.payload(broken, meta, now), null);

//test6: a sample deck is marked, and a non-boolean sample flag is not
var sample = R.payload(snap(["1_1"], []), {deckName: "Sample", sampleDeck: true, path: path}, now);
assert.strictEqual(sample.sampleDeck, true);
var notSample = R.payload(snap(["1_1"], []), {deckName: "Sample", sampleDeck: "true", path: path}, now);
assert.strictEqual(notSample.sampleDeck, false);

//test7: testing text is kept; a non-string is rejected
var withText = snap(["1_1"], []);
withText.deck[0].testingText = "A Jedi's strength";
var kept = R.payload(withText, meta, now);
assert.strictEqual(kept.deck[0].testingText, "A Jedi's strength");
withText.deck[0].testingText = {bad: true};
assert.strictEqual(R.payload(withText, meta, now), null);

console.log("deckSessionRestore ok");
