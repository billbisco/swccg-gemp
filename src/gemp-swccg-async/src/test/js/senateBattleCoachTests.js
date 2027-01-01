//Tests of the tips of the Senate Politics tutorial: node senateBattleCoachTests.js <path to senateBattleCoach.js>
var assert = require("assert");
var C = require(require("path").resolve(process.argv[2]));

function now(me, them, more) {
    return Object.assign({ me: Object.assign({ seat: "me", name: "Amidala", politics: 2, force: 8, damage: 0, attrition: 0, battleDamage: 0, seats: 1 }, me),
        them: Object.assign({ seat: "them", name: "Lott Dod", politics: 4, force: 8, damage: 0, attrition: 0, battleDamage: 0, seats: 1 }, them), number: 1, target: 2, agree: { "for": 3, against: 1 } }, more);
}
var NOTHING = { whips: [], lobby: [] };
function deploy(name, value) { return { kind: "deploy", label: "Deploy " + name, value: value, card: { cardId: value } }; }
function ids(decision, places, state) {
    var seen = {}, out = [], tip;
    while ((tip = C.forAsk(decision, places, state, seen))) { seen[tip.id] = true; out.push(tip.id); assert.ok(tip.title && tip.text && tip.at.length); assert.ok(tip.text.length < 150, tip.text); }
    return out;
}

//test1: first how to win, by a button, then what to choose
assert.deepStrictEqual(ids({ ask: "position" }, NOTHING, now()), ["goal", "position"]);
assert.strictEqual(C.forAsk({ ask: "position" }, NOTHING, now(), {}).next, true);
assert.strictEqual(C.forAsk({ ask: "position" }, NOTHING, now(), { goal: true }).next, false);
assert.strictEqual(C.forAsk({ ask: "position" }, NOTHING, now(), { goal: true }).title, "Click For");
assert.deepStrictEqual(C.forAsk({ ask: "position" }, NOTHING, now({}, {}, { agree: { "for": 0, against: 2 } }), { goal: true }).at, [".sb-position-against"]);
assert.strictEqual(C.forAsk({ ask: "position" }, NOTHING, now({}, {}, { agree: { "for": 2, against: 2 } }), { goal: true }).at.length, 2);

//test2: a turn: the senator with the most politics, the whip before more senators, and the end at last
var turn = { ask: "turn", options: [deploy("Yarua", 4), deploy("Sei Taria", 5), { kind: "card", card: { cardId: 9 } }, { kind: "end" }] };
assert.ok(C.forAsk(turn, NOTHING, now(), {}).text.indexOf("Sei Taria gives the most: 5.") > 0);
assert.strictEqual(C.forAsk(turn, NOTHING, now(), {}).at[0], ".sb-hand [data-hand='5']", "points at that very card");
assert.deepStrictEqual(ids(turn, { whips: [{ label: "Whip Leia Organa" }], lobby: [{ label: "Lobby Orn Free Taa", value: 2 }] }, now()), ["deploy", "whip", "more", "end"], "no cards and no lobbying in the first motion");
assert.deepStrictEqual(ids(turn, { whips: [{ label: "Whip Leia Organa" }], lobby: [{ label: "Lobby Orn Free Taa", value: 2 }] }, now({}, {}, { number: 2 })), ["deploy", "whip", "more", "cards", "lobby", "end"]);
assert.deepStrictEqual(ids({ ask: "turn", options: [{ kind: "end" }] }, NOTHING, now()), ["end"]);
assert.ok(C.forAsk(turn, NOTHING, now({ seats: 3 }), {}).text.indexOf("1 more senator.") > 0);

var lobby = C.forAsk({ ask: "turn", options: [{ kind: "lobby" }] }, { whips: [], lobby: [{ label: "Lobby Orn Free Taa", value: 2 }] }, now({}, {}, { number: 2 }), {});
assert.ok(lobby.text.indexOf("Lobby Orn Free Taa") === 0 && lobby.text.indexOf("higher than 2") > 0, "with the name and the number of this game");

var twice = now({}, {}, { barred: { barred: "played", title: "Vote Now!", cardId: 12 } });
assert.deepStrictEqual(ids(turn, NOTHING, twice), ["deploy", "unique", "more", "end"]);
var dot = C.forAsk(turn, NOTHING, twice, { deploy: true });
assert.ok(dot.next && dot.text.indexOf("Vote Now!") > 0 && dot.at[0].indexOf("'12'") > 0, "why this card cannot be played");

//test3: attrition must be paid, battle damage may be taken
assert.strictEqual(C.forAsk({ ask: "forfeit" }, NOTHING, now({ attrition: 3, battleDamage: 2 }), {}).id, "attrition");
assert.strictEqual(C.forAsk({ ask: "forfeit" }, NOTHING, now({ battleDamage: 2 }), {}).id, "forfeit");

//test4: what happens is explained once, from the player's point of view
var totals = { type: "totals", winner: "them", me: 14, them: 5, damage: 9 };
assert.strictEqual(C.forEvent(Object.assign({}, totals, { winner: "me" }), now(), {}).title, "You win this battle");
assert.strictEqual(C.forEvent({ type: "totals", winner: "them", me: 5, them: 14, damage: 9 }, now(), {}).text.indexOf("14 to 5. You have to pay the difference."), 0);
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

//test6: the bubble never covers what it speaks about, and its arrow is on the side of it
function box(left, top, right, bottom) { return { left: left, top: top, right: right, bottom: bottom }; }
function placed(b, arrow, screen) {
    var p = C.place(b, b, 300, 150, screen[0], screen[1]);
    assert.strictEqual(p.arrow, arrow);
    assert.ok(p.left >= 0 && p.top >= 0 && p.left + 300 <= screen[0] && p.top + 150 <= screen[1], "on the screen");
    if (arrow) assert.ok(p.left + 300 <= b.left || p.left >= b.right || p.top + 150 <= b.top || p.top >= b.bottom, "beside it");
}
placed(box(1200, 700, 1300, 780), "down", [1400, 800]);
placed(box(500, 0, 900, 60), "up", [1400, 800]);
placed(box(700, 20, 900, 780), "right", [1400, 800]);
placed(box(10, 20, 300, 780), "left", [1400, 800]);
placed(box(0, 0, 360, 640), null, [360, 640]);
