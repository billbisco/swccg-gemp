//Tests of what the Lightsaber Combat page shows: node lightsaberTableTests.js <path to lightsaberLogic.js>
var assert = require("assert");
var L = require(require("path").resolve(process.argv[2]));

function card(id, value, source) { return { cardId: id, blueprintId: "1_" + id, title: "Card " + id, printed: value, value: value, source: source || "deck", canceled: false }; }
function duelist(seat, more) {
    return Object.assign({ seat: seat, name: seat, you: seat === "me", force: 3, rounds: 0, handCount: 4, combatCards: 0, destinies: [], extras: [], total: null,
        power: 8, ability: 6, defense: 7, lightsaber: { title: "Lightsaber" }, blade: "#00ff00" }, more);
}
function view(more) {
    return Object.assign({ info: { sites: [{}, {}, {}] }, phase: "ready", round: 1, exchange: 1, site: 0, target: 3, finished: false, events: [],
        duelists: [duelist("me", { duelistId: "luke" }), duelist("them", { duelistId: "vader", power: 7, defense: 8 })] }, more);
}
function kinds(beats) { return beats.map(function (b) { return b.kind + b.events.length; }); }
function ev(type, seat, more) { return Object.assign({ type: type, seat: seat }, more); }

//test1: only what is new is played, oldest first
assert.deepStrictEqual(L.pending([{ id: 3 }, { id: 1 }, { id: 2 }], 1).map(function (e) { return e.id; }), [2, 3]);
assert.strictEqual(L.newestId([{ id: 3 }, { id: 9 }]), 9);
assert.strictEqual(L.newestId(null), 0);

//test2: both draws are shown at once with what is added to them; a second draw of the same seat is a new group
assert.deepStrictEqual(kinds(L.beats([ev("attack", "me"), ev("draw", "me"), ev("draw", "them"), ev("base", "me"), ev("base", "them"), ev("bonus", "them"), ev("play", "me"), ev("bonus", "me"), ev("draw", "me"), ev("draw", "me")])),
    ["attack1", "draw5", "play1", "bonus1", "draw1", "draw1"]);
assert.deepStrictEqual(kinds(L.beats([ev("combatCard", "me"), ev("combatCard", "them"), ev("combatCard", "me"), ev("sandstorm", "me")])), ["combatCard2", "combatCard1", "sandstorm1"]);

//test3: an answer without a card is a note; a bonus with a card shows the card
assert.deepStrictEqual(kinds(L.beats([ev("answer", "me", { card: card(1) }), ev("answer", "me"), ev("bonus", "me", { card: card(2) })])), ["answer1", "note1", "bonusCard1"]);

//test4: a page opened at the start plays the opening, a page opened later starts where things stand
assert.strictEqual(L.firstBeats(view({ events: [{ id: 1, type: "bet" }, { id: 2, type: "initiative" }, { id: 3, type: "round" }] })).length, 3);
assert.strictEqual(L.firstBeats(view({ events: [{ id: 1, type: "round" }, { id: 2, type: "attack" }] })).length, 0);
assert.strictEqual(L.firstBeats(view({ finished: true, events: [{ id: 1, type: "round" }] })).length, 0);

//test5: the numbers follow the events
var v = view(), shown = L.shownFrom(v);
L.apply(shown, ev("combatCard", "me", { count: 1 }), v);
assert.deepStrictEqual([shown.seats.me.combatCards, shown.seats.me.handCount], [1, 3]);
L.apply(shown, ev("attack", "me", { target: "them", kind: "duel", force: { me: 2 } }), v);
assert.deepStrictEqual([shown.attack.kind, shown.attack.attacker, shown.seats.me.force], ["duel", "me", 2]);
L.apply(shown, ev("draw", "me", { cards: [card(1, 4), card(2, 5, "combat")], totals: { me: 9, them: null } }), v);
assert.deepStrictEqual([shown.seats.me.total, shown.seats.them.total, shown.seats.me.combatCards, shown.seats.me.destinies.length], [9, null, 0, 2]);
L.apply(shown, ev("base", "me", { value: 8, text: "Luke adds power 8", totals: { me: 17 } }), v);
assert.deepStrictEqual(shown.seats.me.extras, [{ label: "Power", value: 8 }]);
L.apply(shown, ev("bonus", "me", { value: 1, label: "Dark Strike" }), v);
assert.strictEqual(shown.seats.me.extras[1].label, "Dark Strike");
L.apply(shown, ev("removed", "me", { card: card(1, 4), totals: { me: 13 } }), v);
assert.deepStrictEqual(shown.seats.me.destinies.map(function (d) { return d.canceled; }), [true, false]);
L.apply(shown, ev("added", "me", { card: card(3, 6), totals: { me: 19 } }), v);
assert.strictEqual(shown.seats.me.destinies.length, 3);
L.apply(shown, ev("redraw", "me", { card: card(3, 6), cards: [card(4, 2)] }), v);
assert.deepStrictEqual(shown.seats.me.destinies.map(function (d) { return d.cardId; }), [1, 2, 4]);
L.apply(shown, ev("draw", "me", { cards: [card(8, 1), card(9, 1)] }), v);
assert.strictEqual(shown.seats.me.destinies.length, 2, "a second strike replaces the first one's destinies");
L.apply(shown, ev("play", "me", { card: card(5) }), v);
L.apply(shown, ev("answer", "me"), v);
assert.strictEqual(shown.seats.me.handCount, 2, "only a card leaves the hand");
L.apply(shown, ev("score", "me", { rounds: { me: 1, them: 0 } }), v);
assert.deepStrictEqual([shown.seats.me.rounds, shown.ended.type], [1, "score"]);
L.apply(shown, ev("exchange", null), v);
assert.deepStrictEqual([shown.attack, shown.ended, shown.seats.me.total, shown.seats.me.destinies.length], [null, null, null, 0]);

//test6: a combat card is only gone when it was really taken; a card can lower the defense value
shown = L.shownFrom(view());
shown.seats.them.combatCards = 2;
L.apply(shown, ev("blocked", "them", { success: false }));
assert.strictEqual(shown.seats.them.combatCards, 2);
L.apply(shown, ev("blocked", "them", { success: true }));
assert.strictEqual(shown.seats.them.combatCards, 1);
L.apply(shown, ev("attack", "me", { target: "them", kind: "strike", need: 8 }));
L.apply(shown, ev("bonus", "them", { need: 4 }));
assert.strictEqual(shown.attack.need, 4);

//test7: every round has its own site, also while an older round is still being played, and the sites go round
var late = view({ round: 5, site: 1 });
shown = L.shownAtStart(late);
assert.strictEqual(shown.site, 0);
L.apply(shown, ev("round", null, { round: 4 }), late);
assert.strictEqual(shown.site, 0);
L.apply(shown, ev("round", null, { round: 5 }), late);
assert.strictEqual(shown.site, 1);

//test8: the crossing moves toward whoever is behind; a strike has to be more than the defense value
function standing(kind, mine, theirs, need, attacker) {
    var s = L.shownFrom(view());
    s.attack = { kind: kind, attacker: attacker || "me", defender: attacker === "them" ? "me" : "them", need: need };
    s.seats.me.total = mine;
    s.seats.them.total = theirs;
    return L.standing(s, "me", "them");
}
var st = standing("combat", 12, 7);
assert.deepStrictEqual([st.ahead, st.behind, st.gap, st.push > 0], ["me", "them", 5, true]);
assert.ok(standing("combat", 5, 7).push < 0 && standing("combat", 0, 30).push === -1);
st = standing("combat", 7, 7);
assert.deepStrictEqual([st.ahead, st.push], [null, 0]);
st = standing("strike", 8, null, 8);
assert.deepStrictEqual([st.rightIs, st.right, st.ahead], ["defense", 8, "them"], "level is a miss");
assert.strictEqual(standing("strike", 9, null, 8).ahead, "me");
st = standing("strike", null, 9, 7, "them");
assert.deepStrictEqual([st.leftIs, st.left, st.ahead], ["defense", 7, "them"]);
assert.strictEqual(standing("duel", null, null).ahead, null);

//test9: the words under the crossing
function words(kind, mine, theirs, need) {
    var s = L.shownFrom(view());
    s.attack = { kind: kind, attacker: "me", defender: "them", need: need };
    s.seats.me.total = mine;
    s.seats.them.total = theirs;
    return L.verdict(s, view());
}
assert.deepStrictEqual([words("duel", 12, 15).line, words("duel", 12, 15).must], ["Vader leads by 3", "You must answer"]);
assert.deepStrictEqual([words("strike", 5, null, 8).line, words("strike", 11, null, 8).line, words("strike", null, null, 8).line], ["Needs 4 more", "Hits by 3", "Must be more than 8"]);
assert.strictEqual(L.called({ name: "Someone New, Jedi" }), "Someone New");

//test10: the attack used last time is there with the reason, but every round starts afresh
var options = [{ index: 0, kind: "attack", action: "strike", label: "Strike" }, { index: 1, kind: "attack", action: "duel", label: "Duel", cost: "Use 1 Force" }];
var used = [{ id: 1, type: "round" }, { id: 2, type: "attack", seat: "me", kind: "combat" }];
var choices = L.attackChoices(view({ events: used }), { options: options });
assert.deepStrictEqual(choices.map(function (c) { return c.option ? c.option.index : c.why; }), [0, "You used this last time", 1]);
assert.deepStrictEqual([choices[0].defense, choices[2].mine.value, choices[2].theirs.label], [8, 8, "power"]);
choices = L.attackChoices(view({ duelists: [duelist("me", { force: 0, blade: null }), duelist("them")], events: used.concat({ id: 3, type: "round" }) }), { options: [] });
assert.deepStrictEqual(choices.map(function (c) { return c.why; }), ["You have no lightsaber", "Not possible now", "Needs 1 Force"]);

//test11: every option has its place, nothing is dropped
var hand = [{ cardId: 7 }, { cardId: 8 }];
var p = L.places({ ask: "draws", options: [{ index: 0, kind: "combat", action: "use", card: { cardId: 50 } }, { index: 1, kind: "draw", action: "useBoth" }, { index: 2, kind: "draw", action: "draw" }] }, hand);
assert.deepStrictEqual([p.main.index, p.buttons.length], [2, 2], "drawing is the big button");
p = L.places({ ask: "clash", options: [{ index: 0, kind: "card", card: { cardId: 7 } }, { index: 1, kind: "ability", card: { cardId: 1 } }, { index: 2, kind: "yield" }] }, hand);
assert.deepStrictEqual([p.hand[7][0].index, p.buttons[0].index, p.done.index], [0, 1, 2]);
p = L.places({ ask: "pick", options: [{ index: 0, kind: "keep", cost: "Use 2 Force" }, { index: 1, kind: "pass" }] }, hand);
assert.deepStrictEqual([p.buttons[0].index, p.done.index], [0, 1]);
p = L.places({ ask: "attack", options: options.concat({ index: 2, kind: "attack", action: "throw", card: { cardId: 60 } }, { index: 3, kind: "card", card: { cardId: 8 } }) }, hand);
assert.deepStrictEqual([p.attack.length, p.buttons[0].index, p.hand[8][0].index], [2, 2, 3]);
p = L.places({ ask: "pick", options: [{ index: 0, kind: "pick", card: { cardId: 7 } }, { index: 1, kind: "keep" }] }, hand);
assert.deepStrictEqual([p.pick.length, p.done.index], [1, 1]);
assert.strictEqual(L.places(null, null).count, 0);
assert.deepStrictEqual(L.withOptions({ params: { results: ["Yes", "No"] } }).options.map(function (o) { return o.index + o.label; }), ["0Yes", "1No"]);
assert.strictEqual(L.withOptions({ ask: "bet" }).options, undefined);

//test12: the bet starts at the last one, inside the limits
var bet = { min: 1, max: 100, balance: 410, pays: 0.95 };
assert.deepStrictEqual([L.startBet("25", bet), L.startBet(null, bet), L.startBet("500", bet), L.startBet("x", bet), L.startBet("25", { min: 1, max: 7 })], [25, 10, 100, 10, 7]);
assert.deepStrictEqual([L.validBet("25", bet), L.validBet("0", bet), L.validBet("101", bet), L.validBet("2.5", bet), L.validBet("", bet)], [25, null, null, null, null]);
assert.deepStrictEqual(L.quickBets(bet).map(function (q) { return q.label + q.amount; }), ["55", "1010", "2525", "5050", "Max100"]);
assert.deepStrictEqual(L.quickBets({ min: 1, max: 40, balance: 40 }).map(function (q) { return q.label + q.amount; }), ["55", "1010", "2525", "Half20", "All40"]);
assert.deepStrictEqual([L.wins(10, 0.95), L.wins(1, 0.2), L.wins(25, 1.4), L.wins(0, 1)], [10, 1, 35, 0], "as the server rounds it");

//test13: the finish, the card a question is about, the air of a site
var over = view({ duelists: [duelist("me", { rounds: 1 }), duelist("them")], events: [{ type: "attack", kind: "duel" }, { type: "play", seat: "them", card: card(4) }, { type: "score", seat: "me", totals: { me: 15, them: 12 } }] });
assert.deepStrictEqual(L.summary(over, "me"), { rounds: 1, how: ["Duel"], best: 15, played: 0 });
assert.strictEqual(L.askedAbout(over).cardId, 4);
assert.deepStrictEqual([L.airOf("Cloud City: Carbonite Chamber"), L.airOf("Dagobah: Cave"), L.airOf("")], ["steam", "mist", "dust"]);

//test14: everything has an end, also what nobody knows
assert.ok(L.time("sandstorm") > 0 && L.time("draw", true) < L.time("draw"));
console.log("lightsaberTableTests: ok");
