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
assert.deepStrictEqual([choices[0].defense, choices[2].mine, choices[2].theirs], [8, 10, 7]);
choices = L.attackChoices(view(), { options: [{ kind: "attack", action: "duel", detail: "Each draws 2 destiny. You add 12, they add 9." }] });
assert.deepStrictEqual([choices[2].mine, choices[2].theirs, choices[0].cost, choices[1].cost], [12, 9, "Use 1 Force", null]);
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
assert.deepStrictEqual(L.summary(over, "me"), { rounds: 1, how: ["Duel"], best: 15, played: 0, presses: 0, feints: 0 });
assert.strictEqual(L.askedAbout(over).cardId, 4);
assert.deepStrictEqual([L.airOf("Cloud City: Carbonite Chamber"), L.airOf("Dagobah: Cave"), L.airOf("")], ["steam", "mist", "dust"]);

//test14: everything has an end, also what nobody knows
assert.ok(L.time("sandstorm") > 0 && L.time("draw", true) < L.time("draw"));

//test15: the extra destiny and what it draws are one group, also against a strike; a strike back is a group of its own
assert.deepStrictEqual(kinds(L.beats([ev("press", "me"), ev("added", "me"), ev("press", "them"), ev("bonus", "me", { card: card(1), label: "Parry" }), ev("bonus", "me"), ev("miss", "me"), ev("attack", "them", { riposte: true }), ev("activate", "me"), ev("activate", "them"), ev("recirculate", "me"), ev("recirculate", "them")])),
    ["press2", "press2", "bonus1", "miss1", "riposte1", "activate2", "recirculate2"]);

//test16: what pressing costs and what is missing
assert.deepStrictEqual([L.pressPrice("duel"), L.pressPrice("strike"), L.pressPrice("combat")], [1, 2, 2]);
function clash(kind, mine, theirs, attacker, deck, id) {
    return view({ attack: { kind: kind, attacker: attacker, defender: attacker === "me" ? "them" : "me", need: 7 }, events: [{ type: "exchange" }, { type: "press", seat: "me" }, { type: "press", seat: "them" }],
        duelists: [duelist("me", { duelistId: id || "luke", total: mine, force: 5, deck: deck }), duelist("them", { duelistId: "vader", total: theirs })] });
}
var press = { options: [{ index: 0, kind: "press", action: "press", label: "Draw 1 more destiny", cost: "Use 2 Force" }, { index: 1, kind: "yield" }] };
var known6 = { reserve: [{ cardId: 1, printed: 6 }, null], force: [], unseen: [{ destiny: 1, count: 2 }, { destiny: 4, count: 1 }] };
var info = L.pressInfo(clash("combat", 9, 12, "me", known6), press);
assert.deepStrictEqual([info.cost, info.need, info.enough, info.next, info.does], [2, "Behind by 3", 4, 6, true]);
info = L.pressInfo(clash("combat", 9, 12, "me", { reserve: [null], unseen: known6.unseen }), press);
assert.deepStrictEqual([info.next, info.does, info.odds], [null, false, { good: 1, of: 3 }]);
info = L.pressInfo(clash("strike", 4, null, "me", known6), press);
assert.deepStrictEqual([info.need, info.enough, info.does], ["Short by 4", 4, true]);
info = L.pressInfo(clash("strike", null, 12, "them", known6), press);
assert.deepStrictEqual([info.parry, info.need, info.enough], [true, "It hits by 5", 5]);
assert.strictEqual(L.pressInfo(clash("combat", 9, 12, "me", known6, "emperor"), press).next, 7, "the Emperor's presses count 1 more");
var throwing = clash("duel", 9, 12, "me", known6, "vader");
throwing.duelists[0].destinies = [{ printed: 4, value: 5 }];
assert.strictEqual(L.pressInfo(throwing, press).next, 7, "what each destiny adds now, the press adds too");
var cards = { ask: "clash", options: [{ kind: "card" }, { kind: "yield" }] }, used1 = clash("combat", 9, 12, "me");
assert.strictEqual(L.whyNoPress(used1, cards), "You have drawn your 1 more destiny.");
used1.events.push({ type: "attack", seat: "them", riposte: true });
assert.strictEqual(L.whyNoPress(used1, cards), null);
used1.duelists[0].force = 1;
assert.strictEqual(L.whyNoPress(used1, cards), "1 more destiny needs 2 Force.");
assert.strictEqual(L.whyNoPress(clash("combat", 9, 12, "me"), press), null);
assert.strictEqual(L.pressInfo(view(), { options: [{ kind: "yield" }] }), null);
assert.strictEqual(L.places(press, []).main.index, 0);
assert.strictEqual(L.heat(clash("combat", 9, 12, "me")), 2);

//test17: tracking
var d = { deck: { reserve: [{ card: { cardId: 1, printed: 5 } }, null, { cardId: 2, printed: 2 }], force: [null], unseen: [{ destiny: 5, count: 3 }, { destiny: 9, count: 1 }] } };
var deck = L.deckOf(d);
assert.deepStrictEqual([0, 1, 2].map(function (n) { return L.nextDestinies(deck, n); }), [[5, null], [null, 2], [2, null]]);
assert.deepStrictEqual([L.deckOf({}), L.nextDestinies(null, 0)], [null, [null, null]]);
assert.deepStrictEqual([L.odds(deck, 5), L.odds(deck, 6), L.odds({ reserve: [], unseen: [] }, 1)], [{ good: 4, of: 4 }, { good: 1, of: 4 }, null]);
assert.deepStrictEqual([L.bars(deck).length, L.bars(deck)[5].share, L.bars(deck)[7].count], [8, 1, 1]);
assert.deepStrictEqual([L.bracket({ ask: "activate" }, 2).from, L.bracket({ ask: "attack" }).count, L.bracket(press).count, L.bracket({ ask: "cancel" })], [2, 2, 1, null]);
v = view({ duelists: [duelist("me", d), duelist("them", d)] });
shown = L.shownFrom(v);
function left(seat) { return shown.seats[seat].deck.reserve.length; }
L.apply(shown, ev("activate", "me", { amount: 1 }), v);
assert.deepStrictEqual([left("me"), left("them")], [2, 3]);
L.apply(shown, ev("attack", "me", { target: "them", kind: "strike", need: 8 }), v);
L.apply(shown, ev("draw", "me", { cards: [card(1, 3), card(2, 3, "combat")] }), v);
L.apply(shown, ev("bonus", "me", { card: card(3), value: -3, label: "Parry" }), v);
assert.deepStrictEqual([left("me"), left("them")], [1, 2], "a parry is drawn by the defender");
L.apply(shown, ev("stacked", "me"), v);
assert.strictEqual(shown.seats.me.handCount, 3);
assert.strictEqual(v.duelists[0].deck.reserve.length, 3, "the view itself stays as it came");

//test18: activating and putting a card away; Darth Sidious' choice is a tray
p = L.places({ ask: "activate", options: [{ index: 0, kind: "activate", action: "activate0" }, { index: 1, kind: "activate", action: "activate1" }, { index: 2, kind: "stack", action: "stack", card: { cardId: 8 } }] }, hand);
assert.deepStrictEqual([p.activate.length, p.hand[8][0].index], [2, 2]);
p = L.places({ ask: "scheme", options: [{ index: 0, kind: "card", action: "scheme", card: { cardId: 40 } }, { index: 1, kind: "pass" }] }, hand);
assert.deepStrictEqual([p.pick.length, p.done.index], [1, 1]);

//test19: a strike back is not the attack used last time, and only one who can strike back is told so
assert.strictEqual(L.attackChoices(view({ events: [{ type: "round" }, { type: "attack", seat: "me", kind: "strike", riposte: true }] }), { options: [] })[0].why, "Not possible now");
assert.ok(/strike back/.test(L.attackChoices(view(), { options: [] })[0].how));
assert.ok(!/strike back/.test(L.attackChoices(view({ duelists: [duelist("me"), duelist("them", { duelistId: "vader", lightsaber: null, blade: null })] }), { options: [] })[0].how));
assert.deepStrictEqual([L.powerOf({ duelistId: "sidious" }), L.powerOf({ duelistId: "yoda" }), L.canStrike({ duelistId: "yoda" }), L.canStrike({ duelistId: "vader" })], ["lightning", "force", true, false]);
assert.ok(L.alike("#4aa8ff", "#6f9dff") && !L.alike("#ff2a2a", "#4aa8ff"));

//test20: the tips: the best line-up in reach, a bad card made Force, a good one too deep
function up(cards, unseen) { return L.lineUp({ reserve: cards.map(function (n) { return n === null ? null : { printed: n }; }), unseen: unseen || [{ destiny: 4, count: 5 }] }, [0, 1, 2, 3]); }
assert.strictEqual(up([null, null, null, 6, null]), "Your 6 is 3 cards down. Activate 3 and it is your next destiny.");
assert.strictEqual(up([6, 1, 1, 1, 1]), "Activate none: your next destinies are a 6 and a 1, then a 1 for a feint.");
assert.strictEqual(up([1, 6, 5, 2, 1]), "Activate 1: your next destinies are a 6 and a 5, then a 2 for a feint.");
assert.strictEqual(up([null, null, null, null, 6]), "Your 6 is 4 cards down. Activate 3 and it is your second destiny.");
assert.strictEqual(up([1, null, null, null, null]), "Your 1 is on top. Activate 1 and it becomes Force, not destiny.");
assert.strictEqual(up([null, null, null, null, null, null, 6]), "Your 6 is 6 cards down, out of reach this time.");
assert.strictEqual(up([null, null, null]), null);
assert.strictEqual(up([null, null, null, null, null, null, null, null, null, null, 6]), null, "too far down to matter");
assert.strictEqual(up([]), null);
function asked(ask, options, cards, id) { return L.tip(view({ duelists: [duelist("me", { duelistId: id || "luke", deck: { reserve: cards } }), duelist("them", { defense: 8 })] }), { ask: ask, options: options }); }
var six = { printed: 6 }, two = { printed: 2 };
assert.strictEqual(asked("attack", [{ kind: "attack", action: "strike" }], [six, two]), "Your next destinies are a 6 and a 2: 8 against their defense of 8.");
assert.ok(/10 with your bonus, against/.test(asked("attack", [{ kind: "attack", action: "strike" }], [six, two], "vader")));
assert.strictEqual(asked("draws", [], [six, null]), "Your next destiny is a 6. You have not seen the one after it.");
assert.ok(/Sense works/.test(asked("cancel", [{ action: "sense" }], [two])) && /more than 3: Sense fails/.test(asked("cancel", [{ action: "sense" }], [six])));
assert.ok(/Sense works/.test(asked("cancel", [{ action: "sense", detail: "Draw destiny. 4 or less: cancel an Interrupt." }], [{ printed: 4 }])), "the number on the card itself counts");
assert.deepStrictEqual([asked("attack", [], [null]), L.tip(view(), { ask: "attack" })], [null, null]);
var some = [{ kind: "activate", action: "activate0" }, { kind: "activate", action: "activate1" }];
function later(force) { return L.tip(view({ events: [{ type: "attack", seat: "me" }], duelists: [duelist("me", { force: force, deck: { reserve: [null, null], unseen: [{ destiny: 5, count: 2 }, { destiny: 2, count: 3 }] } }), duelist("them")] }), { ask: "activate", options: some }); }
assert.strictEqual(asked("activate", some, [six, { printed: 5 }]), "Activate none: your next destinies are a 6 and a 5. Force pays for a strike, a duel and 1 more destiny.");
assert.ok(/^Force pays for/.test(asked("activate", some, [null, null])), "the first time it says what Force is for");
assert.deepStrictEqual([later(1), later(0), later(5)], ["You have 1 Force. A strike or duel uses 1, 1 more destiny 2.", "You have no Force. A strike or duel uses 1, 1 more destiny 2.", "Your next card is not seen yet: 2 of 5 unseen cards are a 5 or more."]);
assert.ok(/face down/.test(asked("combatCard", [], [null])));
assert.strictEqual(L.comesBack(view({ duelists: [duelist("me", { deck: { reserve: [null, null, null] } }), duelist("them")] }), { seat: "me", cards: [six] }), "Your 6 comes back under your Reserve Deck, about 3 cards down.");
assert.strictEqual(L.comesBack(view(), { seat: "them", count: 1 }), null);

//test21: the look at the first cards: one moment for both, with your own cards whoever looked first; then they are known
var eight = [6, 2, 5].map(function (n, i) { return { cardId: 70 + i, printed: n }; });
assert.deepStrictEqual(kinds(L.beats([ev("initiative", "me"), ev("look", "them", { count: 3 }), ev("look", "me", { cards: eight }), ev("round")])), ["initiative1", "look2", "round1"]);
assert.deepStrictEqual(kinds(L.beats([ev("look", "me", { count: 3 }), ev("look", "them", { count: 3 })])), ["lookAway2"]);
v = view({ events: [{ id: 1, type: "initiative" }, { id: 2, type: "look", seat: "me", cards: eight }], duelists: [duelist("me", { deck: { reserve: eight.concat([null, null]) } }), duelist("them", { deck: { reserve: [null, null] } })] });
assert.strictEqual(L.firstBeats(v).length, 2);
shown = L.shownAtStart(v);
assert.deepStrictEqual(shown.seats.me.deck.reserve, [null, null, null, null, null, null], "nothing is known yet, and the first draw is still on top");
v.events.forEach(function (e) { L.apply(shown, e, v); });
assert.deepStrictEqual([shown.seats.me.deck.reserve, shown.seats.them.deck.reserve.length], [eight.concat([null, null]), 2]);

//test22: a feint: the low card is not added, their highest destiny goes; in a strike their defense value is less
assert.deepStrictEqual(kinds(L.beats([ev("press", "me"), ev("feint", "me", { card: card(9, 1) }), ev("removed", "them", { card: card(5, 6) }), ev("press", "them"), ev("feint", "them"), ev("miss", "me")])), ["feint3", "feint2", "miss1"]);
assert.deepStrictEqual(kinds(L.beats([ev("feint", "me"), ev("removed", "them")])), ["feint2"], "also when the view came between the Force and the draw");
assert.deepStrictEqual(kinds(L.beats([ev("feint", "me"), ev("miss", "me")])), ["feint1", "miss1"]);
function low(kind, attacker, number, more) {
    var x = clash(kind, kind === "strike" && attacker !== "me" ? null : 5, kind === "strike" && attacker === "me" ? null : 11, attacker, { reserve: [{ cardId: 1, printed: number }], unseen: [] });
    x.duelists[0].destinies = [card(20, 2), card(21, 3)];
    x.duelists[1].destinies = kind === "strike" && attacker === "me" ? [] : [card(30, 6), Object.assign(card(31, 7), { canceled: true }), card(32, 5)];
    Object.assign(x.attack, more);
    return L.pressInfo(x, press);
}
info = low("combat", "me", 1);
assert.deepStrictEqual([info.feint.cancels, info.enough, info.does, L.pressWords(info, true)], [6, 7, false, "Your next card is a 1: a feint, it cancels their 6. You need 7."]);
info = low("strike", "me", 2);
assert.deepStrictEqual([info.feint, info.does, L.pressWords(info, true)], [{ need: 4 }, true, "Your next card is a 2: a feint, their defense is 4 less. That does it."]);
info = low("strike", "them", 0);
assert.deepStrictEqual([info.feint.cancels, info.enough, info.does], [6, 4, true]);
assert.strictEqual(low("combat", "me", 3).feint, null);
info = low("combat", "me", 1, { lowerWins: true });
assert.strictEqual(info.lowerWins, true);
var high = clash("combat", 11, 5, "me", { reserve: [{ cardId: 1, printed: 1 }], unseen: [] });
high.attack.lowerWins = true;
high.duelists[0].destinies = [card(20, 7), card(21, 4)];
info = L.pressInfo(high, press);
assert.deepStrictEqual([info.need, info.does, L.pressWords(info, true)], ["Too high by 6", true, "Your next card is a 1: a feint, it cancels your own 7. That does it."]);
v = clash("combat", 5, 11, "me", { reserve: [{ cardId: 1, printed: 2 }], unseen: [] });
v.duelists[0].pressOutcome = { feint: false, value: 2 };
assert.deepStrictEqual([L.pressInfo(v, press).feint, L.pressInfo(v, press).next], [null, 2], "nothing to cancel: it counts normally");
shown = L.shownFrom(view({ duelists: [duelist("me", { deck: { reserve: [null, null] } }), duelist("them", { destinies: [card(30, 6)] })] }));
L.apply(shown, ev("attack", "me", { target: "them", kind: "strike", need: 8 }));
L.apply(shown, ev("feint", "me", { card: card(9, 1), value: 4, need: 4 }));
assert.deepStrictEqual([shown.attack.need, shown.seats.me.destinies.length, shown.seats.me.deck.reserve.length], [4, 0, 1]);

//test23: when the lower total wins, whoever has the higher one is behind, and it is said
shown = L.shownFrom(view());
shown.attack = { kind: "combat", attacker: "me", defender: "them" };
L.apply(shown, ev("lowerWins", "them"));
shown.seats.me.total = 12;
shown.seats.them.total = 7;
st = L.standing(shown, "me", "them");
assert.deepStrictEqual([st.ahead, st.push < 0, L.verdict(shown, view()).rule], ["them", true, "The lower total wins"]);

//test24: cards that move in and between the piles
v = view({ duelists: [duelist("me", { deck: { reserve: [card(1), card(2), card(3), null] } }), duelist("them", { deck: { reserve: [null, null, null] } })] });
shown = L.shownFrom(v);
function top(seat) { return shown.seats[seat].deck.reserve.map(function (c) { return c && c.cardId; }); }
L.apply(shown, ev("arranged", "me", { cards: [card(3), card(1), card(2)] }), v);
assert.deepStrictEqual(top("me"), [3, 1, 2, null]);
L.apply(shown, ev("onTop", "me", { cards: [card(7)] }), v);
assert.deepStrictEqual([top("me"), shown.seats.me.handCount], [[7, 3, 1, 2, null], 3]);
L.apply(shown, ev("under", "me", { amount: 2 }), v);
assert.deepStrictEqual(top("me"), [1, 2, null]);
L.apply(shown, ev("peek", "me", { target: "them", cards: [card(40), card(41)] }), v);
L.apply(shown, ev("rattle", "me", { target: "them", card: card(40) }), v);
assert.deepStrictEqual(top("them"), [41, null]);
L.apply(shown, ev("draw", "me", { cards: [card(1, 4), card(2, 5), Object.assign(card(3, 0, "left"), { canceled: true })] }), v);
assert.deepStrictEqual([shown.seats.me.destinies.length, top("me")], [2, []], "the third of three is drawn but not used");

//test25: cards with nothing but a number; the choice of the top card is a tray
assert.deepStrictEqual([L.isPlain({ plain: true }), L.isPlain({ short: "Add 2." }), L.isPlain({ short: null }), L.isPlain({ plain: false })], [true, false, true, false]);
p = L.places({ ask: "pick", options: [{ index: 0, kind: "card", action: "top", card: { cardId: 7 } }, { index: 1, kind: "card", action: "top", card: { cardId: 40 } }] }, hand);
assert.strictEqual(p.pick.length, 2);
p = L.places({ ask: "activate", options: [{ index: 0, kind: "activate", action: "activate0" }, { index: 1, kind: "card", action: "ready", card: { cardId: 7 } }, { index: 2, kind: "stack", action: "stack", card: { cardId: 7 } }] }, hand);
assert.strictEqual(p.hand[7].length, 2);
console.log("lightsaberTableTests: ok");
