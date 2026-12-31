//Tests of the tips of the Senate Politics tutorial: node senateBattleCoachTests.js <path to senateBattleCoach.js>
var assert = require("assert");
var C = require(require("path").resolve(process.argv[2]));

function now(me, them, more) {
    return Object.assign({ me: Object.assign({ seat: "me", name: "Amidala", politics: 2, force: 8, damage: 0, attrition: 0, battleDamage: 0, seats: 1 }, me),
        them: Object.assign({ seat: "them", name: "Lott Dod", politics: 4, force: 8, damage: 0, attrition: 0, battleDamage: 0, seats: 1 }, them), number: 1, target: 2 }, more);
}
var NOTHING = { whips: [], lobby: [] };
function deploy(name, value) { return { kind: "deploy", label: "Deploy " + name, value: value }; }
function ids(decision, places, state) {
    var seen = {}, out = [], tip;
    while ((tip = C.forAsk(decision, places, state, seen))) { seen[tip.id] = true; out.push(tip.id); assert.ok(tip.title && tip.text); }
    return out;
}

//test1: first how to win, by a button, then what to choose
assert.deepStrictEqual(ids({ ask: "position" }, NOTHING, now()), ["goal", "position"]);
assert.strictEqual(C.forAsk({ ask: "position" }, NOTHING, now(), {}).next, true);
assert.strictEqual(C.forAsk({ ask: "position" }, NOTHING, now(), { goal: true }).next, false);

//test2: a turn: the senator with the most politics, the whip before more senators, and the end at last
var turn = { ask: "turn", options: [deploy("Yarua", 4), deploy("Sei Taria", 5), { kind: "card" }, { kind: "end" }] };
assert.ok(C.forAsk(turn, NOTHING, now(), {}).text.indexOf("Sei Taria brings the most politics: 5.") > 0);
assert.deepStrictEqual(ids(turn, { whips: [{ label: "Whip Leia Organa" }], lobby: [{}] }, now()), ["deploy", "whip", "more", "cards", "lobby", "end"]);
assert.deepStrictEqual(ids({ ask: "turn", options: [{ kind: "end" }] }, NOTHING, now()), ["end"]);
assert.ok(C.forAsk(turn, NOTHING, now({ seats: 3 }), {}).text.indexOf("1 more senator.") > 0);

//test3: attrition must be paid, battle damage may be taken
assert.strictEqual(C.forAsk({ ask: "forfeit" }, NOTHING, now({ attrition: 3, battleDamage: 2 }), {}).id, "attrition");
assert.strictEqual(C.forAsk({ ask: "forfeit" }, NOTHING, now({ battleDamage: 2 }), {}).id, "forfeit");

//test4: what happens is explained once, from the player's point of view
var totals = { type: "totals", winner: "them", me: 14, them: 5, damage: 9 };
assert.strictEqual(C.forEvent(Object.assign({}, totals, { winner: "me" }), now(), {}).text.indexOf("14 to 5. Lott Dod has to pay 9 battle damage."), 0);
assert.strictEqual(C.forEvent({ type: "totals", winner: "them", me: 5, them: 14, damage: 9 }, now(), {}).text.indexOf("14 to 5. You have to pay 9 battle damage."), 0);
assert.strictEqual(C.forEvent({ type: "totals", winner: null, me: 5, them: 5, damage: 0 }, now(), {}).title, "A tie");
assert.strictEqual(C.forEvent(totals, now(), { totals: true }), null);
assert.strictEqual(C.forEvent({ type: "destiny", seat: "them", value: 3 }, now(), {}), null, "only your own");
assert.ok(C.forEvent({ type: "destiny", seat: "me", value: 3 }, now(), {}).next);
assert.strictEqual(C.forEvent({ type: "result" }, now({}, {}, { number: 2 }), {}), null, "nothing comes after the last motion");
assert.strictEqual(C.forEvent({ type: "position", seat: "them" }, now(), {}), null);
assert.ok(C.forEvent({ type: "position", seat: "them" }, now({}, {}, { number: 2 }), {}));

//test5: nothing to say about what is new or unknown
assert.strictEqual(C.forAsk(null, NOTHING, now(), {}), null);
assert.strictEqual(C.forAsk({ ask: "bet" }, NOTHING, now(), {}), null);
assert.strictEqual(C.forEvent({ type: "banter" }, now(), {}), null);
