//Tests of what the Senate battle page works out: node senateBattleTableTests.js <path to senateBattleLogic.js>
var assert = require("assert");
var L = require(require("path").resolve(process.argv[2]));

function side(seat, more) {
    return Object.assign({ seat: seat, side: seat === "me" ? "LIGHT" : "DARK", you: seat === "me", name: seat, damage: 0, force: 3, politics: 2, ability: 3, destiny: 0, position: null,
        floor: [{ cardId: seat === "me" ? 1 : 2, name: "Leader of " + seat, politics: 2, printedPolitics: 2, leader: true, agendas: ["peace"], conscience: [{ issue: "Creature rights", stance: "against" }] }] }, more);
}
var MOTION = { blueprintId: "6_139", title: "Rancor", issue: "Creature rights", pro: "for", "for": ["justice", "ambition"], against: ["order", "trade"] };
var yarua = { cardId: 7, name: "Yarua", politics: 4, printedPolitics: 2, agendas: ["justice"], conscience: [{ issue: "Creature rights", stance: "for" }] };
function view(more) { return Object.assign({ number: 1, target: 4, phase: "turn", motion: MOTION, sides: [side("me", { floor: side("me").floor.concat([yarua]) }), side("them")], events: [] }, more); }

//test1: only what is new is played, oldest first
assert.deepStrictEqual(L.pending([{ id: 3 }, { id: 1 }, { id: 2 }], 1).map(function (e) { return e.id; }), [2, 3]);
assert.strictEqual(L.newestId([{ id: 3 }, { id: 9 }]), 9);

//test2: a long line stays longer than a short one
assert.ok(L.time({ type: "banter", line: "A long line about the trade routes" }) > L.time({ type: "banter", line: "No." }));

//test3: on message by agenda or by conscience; torn beats on message; a leader is never torn
assert.strictEqual(L.stance(yarua, MOTION, "for"), "message");
assert.strictEqual(L.stance(yarua, MOTION, "against"), "torn");
assert.strictEqual(L.stance(Object.assign({}, yarua, { agendas: ["order"] }), MOTION, "against"), "torn");
assert.strictEqual(L.stance(Object.assign({}, yarua, { agendas: ["order"], conscience: [] }), MOTION, "for"), "plain");
assert.strictEqual(L.stance(side("me").floor[0], MOTION, "for"), "plain");
assert.strictEqual(L.stance(yarua, null, "for"), "plain");

assert.strictEqual(L.brings(yarua, "message"), 4, "2 of its own, and 2 for agreeing");
assert.strictEqual(L.brings(yarua, "torn"), 2);
assert.strictEqual(L.price(3), "3 Force");
assert.strictEqual(L.price(0), "Free");

assert.strictEqual(L.barred({ barred: "played", when: "In your turn" }).title, "One each turn");
assert.strictEqual(L.barred({ when: "In the battle" }).title, "In the battle");
assert.strictEqual(L.barred({ when: "In your turn or in the battle" }), null);
assert.strictEqual(L.barred({ when: "In your turn", politician: {} }), null);

//test4: where the motion works against its issue, a friend of the issue is against the motion
var turned = Object.assign({}, MOTION, { pro: "against" });
assert.strictEqual(L.stance(Object.assign({}, yarua, { agendas: [] }), turned, "against"), "message");
assert.strictEqual(L.stance(yarua, turned, "for"), "torn");

//test5: what a position would mean, at the Senate and in hand
var look = L.outlook(side("me", { hand: [{ cardId: 7, blueprintId: "12_34", title: "Yarua", politician: yarua }, { cardId: 8, title: "Sense" }] }), MOTION, "against");
assert.strictEqual(look.torn.length, 1);
assert.ok(look.torn[0].hand);
assert.strictEqual(look.message.length, 1, "the leader's conscience agrees");

//test6: the events of a motion change what is on screen
var v = view(), s = L.shownAtStart(v), motions = { "6_139": MOTION };
assert.strictEqual(s.seats.me.floor.length, 1, "whoever was deployed later is not there at the start");
function play(e) { return L.apply(s, Object.assign({ motion: 1 }, e), v, motions); }
play({ type: "session", number: 1 });
play({ type: "motion", card: { blueprintId: "6_139", title: "Rancor" } });
assert.strictEqual(s.motion, MOTION);
play({ type: "position", seat: "them", position: "for" });
assert.strictEqual(s.seats.me.position, "against");
play({ type: "deploy", seat: "me", actor: 7, card: { blueprintId: "12_34", title: "Yarua" }, state: { me: { politics: 4, force: 1 } } });
assert.ok(s.seats.me.floor[1].name === "Yarua" && s.seats.me.politics === 4 && s.seats.me.force === 1);
play({ type: "whip", seat: "me", actor: 7 });
assert.ok(s.seats.me.floor[1].whipped);
play({ type: "cross", seat: "me", actor: 7, to: "them" });
assert.deepStrictEqual(L.standing(s, "them").map(function (x) { return x.senator.cardId; }), [2, 7], "stands on the other side now");
assert.deepStrictEqual(L.standing(s, "me").map(function (x) { return x.senator.cardId; }), [1]);
play({ type: "home", seat: "me", actor: 7 });
assert.strictEqual(L.standing(s, "me").length, 2);
play({ type: "forfeit", seat: "me", actor: 7, value: 4 });
assert.strictEqual(s.seats.me.floor.length, 1);
play({ type: "result", winner: "them", carried: true, headline: "News" });
assert.deepStrictEqual(s.results[1], { winner: "them", carried: true, headline: "News" });
play({ type: "motion", card: { blueprintId: "1_1", title: "New" }, resolution: "That it be so." });
assert.ok(s.motion.resolution === "That it be so." && s.motion["for"].length === 0, "a motion that was never seen before");

//test7: a battle destiny counts at once, and only once
function drawn(before) { return { me: { destiny: before }, them: { destiny: 0 } }; }
play({ type: "rollcall" });
play({ type: "destiny", seat: "me", card: { blueprintId: "1_2" }, value: 5, state: drawn(0) });
assert.strictEqual(L.destinyOf(s.seats.me), 5);
play({ type: "change", seat: "me", destiny: true, value: 2, state: drawn(0) });
assert.strictEqual(L.destinyOf(s.seats.me), 2);
play({ type: "destiny", seat: "me", card: { blueprintId: "1_3" }, value: 4, state: drawn(2) });
assert.strictEqual(L.destinyOf(s.seats.me), 6);
play({ type: "banter", seat: "me", state: drawn(6) });
assert.strictEqual(L.destinyOf(s.seats.me), 6);
assert.strictEqual(s.seats.me.drawn.length, 2);
play({ type: "session", number: 2 });
assert.ok(!s.seats.me.drawn.length && !s.seats.me.position);

//test8: a seat for each politics, and never more seats than there are
assert.strictEqual(L.seats().length, L.SEATS);
assert.deepStrictEqual(L.held(12, 5), [12, 5]);
var many = L.held(90, 30);
assert.ok(many[0] + many[1] <= L.SEATS && many[0] > many[1]);

//test9: the choices are sorted by where they are shown; 0 is nobody
var p = L.places({ options: [
    { index: 0, kind: "card", card: { cardId: 30 }, actor: 0, target: 2 }, { index: 1, kind: "card", card: { cardId: 30 }, actor: 0, target: 7 }, { index: 2, kind: "whip", actor: 7, target: 0 },
    { index: 3, kind: "lobby", actor: 0, target: 2 }, { index: 4, kind: "position", action: "for" }, { index: 5, kind: "end" }, { index: 6, kind: "forfeit", actor: 0, target: 7, value: 4 }, { index: 7, kind: "pick", value: 0, actor: 0, target: 0 }] });
assert.strictEqual(p.hand[30].length, 2, "one card, two targets");
assert.deepStrictEqual(Object.keys(p.senators), ["2", "7"]);
assert.deepStrictEqual(p.senators[7].map(function (o) { return o.kind; }), ["whip", "forfeit"]);
assert.ok(p.positions["for"].index === 4 && p.end.index === 5 && p.picks.length === 1 && p.lobby.length === 1 && !p.pass);
assert.strictEqual(Object.keys(L.places(null).hand).length, 0);

//test10: bets
assert.strictEqual(L.startBet(null, { min: 1, max: 6 }), 6);
assert.strictEqual(L.validBet("2.5", { min: 1, max: 9 }), null);
assert.strictEqual(L.wins(10, 1.27), 13);
assert.deepStrictEqual(L.quickBets({ min: 1, max: 12, balance: 12 }).map(function (q) { return q.label; }), ["5", "10", "Half", "All"]);

//test11: words, names, and the end
assert.strictEqual(L.words({ type: "draw", seat: "me", count: 2 }, function () { return "Yarua"; }), "Yarua draws 2 cards.");
assert.strictEqual(L.shortName("Senator Palpatine"), "Palpatine");
assert.strictEqual(L.shared(["Weaken Chancellor Valorum by 1", "Weaken Chancellor Valorum by 2"]), "Weaken Chancellor Valorum");
var sum = L.summary({ events: [{ type: "result", winner: "me" }, { type: "totals", winner: "me", damage: 4 }, { type: "cross", seat: "them", to: "me" }, { type: "forfeit", seat: "them" }, { type: "destiny", seat: "me", value: 6 }] }, "me");
assert.deepStrictEqual([sum.won, sum.dealt, sum.crossed, sum.forfeited, sum.best], [1, 4, 1, 0, 6]);

//test12: the Objectives of the printed rules flip on screen when they are seen to flip, not before
var front = { blueprintId: "12_88", flipped: false, text: "front" }, flipped = { blueprintId: "12_88_BACK", flipped: true, text: "back" };
var pv = view({ printed: true, sides: [side("me", { objective: flipped, floor: [Object.assign({ senator: true }, yarua), { cardId: 8, politics: 4, senator: false }] }), side("them", { objective: Object.assign({}, front, { blueprintId: "12_179" }) })] }), ps = L.shownAtStart(pv);
assert.deepStrictEqual([ps.seats.me.objective.blueprintId, ps.seats.me.objective.title, ps.seats.me.objective.text], ["12_88", "Plead My Case To The Senate", ""]);
L.apply(ps, { type: "flip", seat: "me", flipped: true, motion: 1 }, pv, {});
assert.deepStrictEqual([ps.seats.me.objective.blueprintId, ps.seats.me.objective.title, ps.seats.me.objective.text], ["12_88_BACK", "Sanity And Compassion", "back"]);
assert.strictEqual(ps.seats.them.objective.blueprintId, "12_179");
assert.strictEqual(L.senators(L.shownFrom(pv), "me"), 1, "only senators count");
assert.strictEqual(L.shownFrom(view()).seats.me.objective, undefined);
console.log("ok");
