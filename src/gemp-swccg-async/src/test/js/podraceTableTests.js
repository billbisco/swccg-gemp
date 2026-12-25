// The Podrace page's own rules: run with node. Exits non-zero on the first failure. argv: podraceLogic.js
var assert = require("assert");
var path = require("path");
var L = require(process.argv[2] ? path.resolve(process.argv[2]) : path.join(__dirname, "../../main/web/js/gemp-016/podraceLogic.js"));

function ev(id, type, seat, more) { return Object.assign({ id: id, type: type, seat: seat }, more || {}); }
function kinds(beats) { return beats.map(function (b) { return b.kind + b.events.length; }); }

//test1: only events not seen yet are played, in order of their ids, whatever order they come in
assert.deepStrictEqual(L.pending([ev(3, "lap"), ev(1, "grid"), ev(2, "leg")], 1).map(function (e) { return e.id; }), [2, 3]);
assert.deepStrictEqual(L.pending(null, 0), []);
assert.strictEqual(L.newestId([ev(3, "lap"), ev(9, "say"), ev(1, "grid")]), 9);

//test2: both racers' draws of a leg are one group, with what is paid and the new race totals
assert.deepStrictEqual(kinds(L.beats([ev(1, "leg"), ev(2, "draw", "A"), ev(3, "damagePaid", "A"), ev(4, "raced", "A"), ev(5, "pitstop", "B"), ev(6, "repaired", "B"), ev(7, "lap", "A")])),
    ["leg1", "race5", "lap1"]);

//test3: a second draw by the same racer (Pit Droid) is a group of its own, and so is a repair by card
assert.deepStrictEqual(kinds(L.beats([ev(1, "draw", "A"), ev(2, "raced", "A"), ev(3, "draw", "A"), ev(4, "raced", "A"), ev(5, "repaired", "B")])), ["race2", "race2", "repaired1"]);

//test4: an event type nobody knows is a group with an end, so the page never waits for ever
assert.deepStrictEqual(kinds(L.beats([ev(1, "sandstorm"), ev(2, "draw", "A")])), ["sandstorm1", "race1"]);
assert.ok(L.time("sandstorm") > 0 && L.time("sandstorm") < 1000);
assert.ok(L.time("race", true) < L.time("race", false));
assert.ok(L.time("leg") + L.time("race") < 3000, "a leg without pit cards is brisk");

//test5: opening the page plays nothing of a race under way or over; a race on the grid gets its start lights
var grid = [ev(1, "grid"), ev(2, "leg")];
assert.deepStrictEqual(kinds(L.firstBeats({ events: grid })), ["grid1", "leg1"]);
assert.deepStrictEqual(L.firstBeats({ events: grid.concat([ev(3, "draw", "A")]) }), []);
assert.deepStrictEqual(L.firstBeats({ events: grid, finished: true }), []);

//test6: the numbers on screen follow the events one at a time
function card(id, value, kept) { return { cardId: id, title: "Card " + id, printed: value, bonus: 0, value: value, kept: kept }; }
var view = { racers: [{ seat: "A", total: 12, force: 4, destinies: [card(1, 12)] }, { seat: "B", total: 5, force: 1, destinies: [card(2, 5)], damaged: true }] };
var shown = L.shownAtStart(view);
assert.deepStrictEqual([shown.A.total, shown.A.destinies.length, shown.B.damaged], [0, 0, false]);
L.apply(shown, ev(1, "draw", "A", { cards: [card(3, 4, true), card(4, 1, false)], totals: { A: 0, B: 0 } }));
assert.deepStrictEqual([shown.A.total, shown.A.destinies.map(function (d) { return d.cardId; })], [0, [3]], "a card left out is not on the Podracer, and the total waits for \"raced\"");
L.apply(shown, ev(2, "raced", "A", { totals: { A: 4, B: 0 }, force: { A: 3 } }));
assert.deepStrictEqual([shown.A.total, shown.A.force], [4, 3]);
L.apply(shown, ev(3, "draw", "B", { cards: [card(5, 6)] }));
L.apply(shown, ev(4, "swap", "B", { target: "A", cards: [card(3, 5), card(5, 6)] }));
assert.deepStrictEqual([shown.A.destinies[0].cardId, shown.B.destinies[0].cardId], [5, 3], "Ben Quadinaros' exchange moves both cards");
L.apply(shown, ev(5, "remove", "B", { card: { cardId: 3 }, to: "hand" }));
assert.strictEqual(shown.B.destinies.length, 0);
L.apply(shown, ev(6, "damaged", "A"));
L.apply(shown, ev(7, "jam", "A"));
assert.ok(shown.A.damaged && shown.A.noDraw && !shown.B.damaged);
L.apply(shown, ev(8, "repaired", "A"));
L.apply(shown, ev(9, "noDraw", "A"));
assert.ok(!shown.A.damaged && !shown.A.noDraw);
assert.strictEqual(L.shownFrom(view).B.damaged, true);

//test7: where the leader is decides the site: the first is the start, the last only near the finish; totals may pass it
assert.strictEqual(L.sector([0, 0], 24, 12), 0);
assert.strictEqual(L.sector([3, 13], 24, 12), 6);
assert.strictEqual(L.sector([22, 1], 24, 12), 10);
assert.strictEqual(L.sector([31, 24], 24, 12), 11);
assert.strictEqual(L.sector([25, 0], 49, 12), 6);
assert.deepStrictEqual([0, 8, 9, 16, 17, 30].map(function (t) { return L.lap(t, 24); }), [1, 1, 2, 2, 3, 3]);

//test8: every option of a question has its place: hand cards, draw, ability, done, cards to pick, and buttons
var hand = [{ cardId: 7 }, { cardId: 8 }];
var asked = { options: [{ index: 0, kind: "card", action: "redraw", card: { cardId: 7 } }, { index: 1, kind: "card", action: "repair", card: { cardId: 7 } }, { index: 2, kind: "ability", card: { cardId: 1 } }, { index: 3, kind: "done" }] };
var places = L.places(asked, hand);
assert.deepStrictEqual(places.hand[7].map(function (o) { return o.index; }), [0, 1]);
assert.deepStrictEqual([places.ability.length, places.done.index, places.draw, places.buttons.length], [1, 3, null, 0]);
places = L.places({ options: [{ index: 0, kind: "draw" }, { index: 1, kind: "pitstop" }, { index: 2, kind: "prep", card: { cardId: 8 } }] }, hand);
assert.deepStrictEqual([places.draw.index, places.buttons[0].index, places.hand[8][0].index], [0, 1, 2]);
places = L.places({ options: [{ index: 0, kind: "pick", card: { cardId: 7 } }, { index: 1, kind: "keep", card: null }] }, hand);
assert.deepStrictEqual([places.pick.length, places.buttons.length], [1, 1], "\"Exchange nothing\" stays a button beside the cards");
places = L.places({ options: [{ index: 0, kind: "cancel", card: { cardId: 7 } }, { index: 1, kind: "keep" }] }, hand);
assert.strictEqual(places.buttons.length, 2);
places = L.places({ options: [{ index: 0, kind: "card", card: { cardId: 99 } }, { index: 1, kind: "somethingNew" }] }, hand);
assert.strictEqual(places.buttons.length, 2, "nothing is dropped");
assert.strictEqual(L.places(null, null).count, 0);

//test9: a question without options of its own gets a button for each of its results
assert.deepStrictEqual(L.withOptions({ params: { results: ["Yes", "No"] } }).options.map(function (o) { return o.index + o.label; }), ["0Yes", "1No"]);
assert.strictEqual(L.withOptions(null), null);

//test10: the course is a loop driven three times inside its frame; the summary finds the biggest race destiny
for (var t = 0; t <= 1; t += 0.01) {
    var p = L.trackPoint(t);
    assert.ok(p.x > 0 && p.x < 1 && p.y > 0 && p.y < 1);
}
assert.ok(Math.abs(L.trackPoint(1 / 3).x - L.trackPoint(0).x) < 0.05, "each lap comes back to the start line");
assert.strictEqual(L.summary({ total: 9, destinies: [card(1, 2), card(2, 7)] }).best.cardId, 2);
assert.strictEqual(L.summary({}).best, null);
//test11: the start lights wait for the bet, and come once it is placed
var grid = [ev(1, "grid"), ev(2, "say", "B")];
assert.strictEqual(L.firstBeats({ events: grid, decision: { ask: "bet" } }).length, 0);
assert.deepStrictEqual(L.firstBeats({ events: grid.concat([ev(3, "bet", "A"), ev(4, "leg")]) }).map(function (b) { return b.kind; }), ["say", "bet", "leg"]);
assert.strictEqual(L.withOptions({ ask: "bet", options: [] }).options.length, 0);
console.log("podraceTableTests: ok");
