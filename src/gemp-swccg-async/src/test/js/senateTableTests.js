//Tests of what the Senate page works out: node senateTableTests.js <path to senateLogic.js>
var assert = require("assert");
var L = require(require("path").resolve(process.argv[2]));

function side(seat, more) {
    return Object.assign({ seat: seat, side: seat === "me" ? "LIGHT" : "DARK", you: seat === "me", name: seat, votes: 0, force: 3, wins: 0, laws: [],
        floor: [{ cardId: seat === "me" ? 1 : 2, name: "Leader of " + seat, politics: 2, leader: true, spoken: false, shamed: false }] }, more);
}
function view(more) { return Object.assign({ number: 1, target: 3, rancor: 0, motion: { title: "A motion", patience: 12 }, sides: [side("me"), side("them")], events: [] }, more); }

//test1: only what is new is played, oldest first
assert.deepStrictEqual(L.pending([{ id: 3 }, { id: 1 }, { id: 2 }], 1).map(function (e) { return e.id; }), [2, 3]);
assert.strictEqual(L.newestId([{ id: 3 }, { id: 9 }]), 9);

//test2: a long line stays longer than a short one, and everything is shorter at the fast pace
assert.ok(L.time({ type: "speech", line: "A long line about the trade routes" }) > L.time({ type: "speech", line: "No." }));
assert.ok(L.time({ type: "votes" }, true) < L.time({ type: "votes" }));

//test3: events change what is on screen: who has spoken, who is silenced, who joins and leaves, the numbers
var v = view({ sides: [side("me", { floor: [side("me").floor[0], { cardId: 7, name: "Yarua", politics: 2 }] }), side("them")] }), s = L.shownAtStart(v);
assert.strictEqual(s.seats.me.floor.length, 1, "whoever joined later is not there at the start");
L.apply(s, { type: "session", motion: 1 }, v);
L.apply(s, { type: "motion", motion: 1, seat: "me" }, v);
assert.strictEqual(s.motion.title, "A motion");
L.apply(s, { type: "join", seat: "me", actor: 7 }, v);
assert.strictEqual(s.seats.me.floor[1].name, "Yarua");
L.apply(s, { type: "speech", seat: "me", actor: 7, rancor: 5, votes: { me: 7, them: 0 } }, v);
assert.ok(s.seats.me.floor[1].spoken && s.seats.me.votes === 7 && s.rancor === 5);
L.apply(s, { type: "verdict", seat: "them", actor: 2, target: 7, success: true }, v);
assert.ok(s.seats.me.floor[1].shamed);
L.apply(s, { type: "again", seat: "me", actor: 7 }, v);
assert.ok(!s.seats.me.floor[1].spoken && !s.seats.me.floor[1].shamed);
L.apply(s, { type: "leave", seat: "me", actor: 7 }, v);
assert.strictEqual(s.seats.me.floor.length, 1);

//test4: a seat for each vote, and never more seats than there are
assert.strictEqual(L.seats().length, L.SEATS);
assert.deepStrictEqual(L.held(12, 5), [12, 5]);
var many = L.held(90, 30);
assert.ok(many[0] + many[1] <= L.SEATS && many[0] === 3 * many[1] || Math.abs(many[0] - 3 * many[1]) <= 3);

//test5: the choices are sorted by where they are shown, and the best speaker is chosen first
var p = L.places({ options: [
    { index: 0, kind: "speech", action: "case", actor: 1, value: 2 }, { index: 1, kind: "speech", action: "accuse", actor: 1, target: 2, value: 9 },
    { index: 2, kind: "speech", action: "case", actor: 7, value: 5 }, { index: 3, kind: "join", action: "join", card: { cardId: 30 } },
    { index: 4, kind: "ability", action: "draw" }, { index: 5, kind: "yield", action: "yield" }] });
assert.strictEqual(L.speakerOf(p, 0), 7);
assert.strictEqual(L.speakerOf(p, 1), 1, "a choice made before stays");
assert.strictEqual(p.hand[30].index, 3);
assert.strictEqual(p.yield.index, 5);
assert.strictEqual(L.speakerOf(L.places(null), 5), 0);

//test6: the temper of the chamber
assert.deepStrictEqual([0, 4, 7, 9].map(function (r) { return L.mood(r, 12); }), [0, 1, 2, 3]);
assert.strictEqual(L.mood(5, 0), 0, "no motion, no rancor");

//test7: bets
assert.strictEqual(L.startBet(null, { min: 1, max: 6 }), 6);
assert.strictEqual(L.startBet("25", { min: 1, max: 100 }), 25);
assert.strictEqual(L.validBet("2.5", { min: 1, max: 9 }), null);
assert.strictEqual(L.wins(10, 1.27), 13);
assert.deepStrictEqual(L.quickBets({ min: 1, max: 12, balance: 12 }).map(function (q) { return q.label; }), ["5", "10", "Half", "All"]);

//test8: the end counts what each side did
var sum = L.summary({ events: [{ type: "speech", seat: "me" }, { type: "accuse", seat: "me" }, { type: "verdict", seat: "me", success: true }, { type: "comeback", seat: "them", success: true }, { type: "uproar", seat: "them" }] }, "me");
assert.deepStrictEqual([sum.speeches, sum.accusations, sum.shamed, sum.comebacks, sum.uproars], [1, 1, 1, 0, 0]);
console.log("ok");
