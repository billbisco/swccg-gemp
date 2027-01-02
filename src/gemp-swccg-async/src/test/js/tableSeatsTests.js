// Run by TableSeatsWebClientTests (node). Exits non-zero on the first failure. argv: tableSeats.js
var assert = require("assert");
var T = require(process.argv[2]);
var name = function (n) { return n; };

function table(mode, seats, more) {
    var t = {mode: mode, teams: mode === "2v2", total: seats.length, taken: 0, host: "Bill", yourSeat: 0, seats: seats};
    seats.forEach(function (s, i) {
        s.seat = i + 1;
        s.team = t.teams ? i % 2 + 1 : 0;
        s.state = s.state || "open";
        if (t.teams && !s.free) s.needs = s.usual = i % 2 ? "LIGHT" : "DARK";
        if (s.state !== "open") t.taken++;
    });
    for (var k in more || {}) t[k] = more[k];
    return t;
}
function person(n, side) { return {state: "person", name: n, deckSide: side || "DARK"}; }
function bot(n, side) { return {state: "bot", name: n, deckSide: side || "DARK", skill: "BEGINNER"}; }
function ids(t, seat, mayJoin) { return T.actions(t, t.seats[seat - 1], mayJoin).map(function (a) { return a.id; }); }

//test1: a table for two (no seats attribute) or broken text gives null, so its row is drawn as before
[null, "", "{broken", "{}", "[]", '{"seats":[]}'].forEach(function (text) { assert.strictEqual(T.parse(text), null); });
assert.strictEqual(T.parse('{"seats":[{"seat":1}]}').seats[0].seat, 1);

//test2: a visitor may join open seats only, and none at a table they are not invited to
var t = table("2v2", [person("Bill"), {}, bot("~OzzelBot"), {}]);
assert.deepStrictEqual(ids(t, 2, true), ["join"]);
assert.deepStrictEqual(ids(t, 2, false), []);
assert.deepStrictEqual(ids(t, 1, true), []);
assert.deepStrictEqual(ids(t, 3, true), []);

//test3: the host adds bots to open seats, changes or removes bots, and changes their own deck
t = table("2v2", [person("Bill"), {}, bot("~OzzelBot"), {}], {yourSeat: 1, youAreHost: true});
assert.deepStrictEqual(ids(t, 1, true), ["join"]);
assert.deepStrictEqual(ids(t, 3, true), ["bot", "removeBot"]);
assert.deepStrictEqual(ids(t, 2, true), ["join", "bot"], "a Light seat needs another deck");
assert.strictEqual(T.actions(t, t.seats[1], true)[0].label, "Move here with a Light deck");

//test4: a seated player who is not the host moves with the same deck where it fits, and touches no bot
t = table("2v2", [{}, person("Bill", "LIGHT"), person("Leia"), bot("~YodaBot", "LIGHT")], {yourSeat: 3});
assert.deepStrictEqual(ids(t, 1, true), ["move"]);
assert.deepStrictEqual(ids(t, 2, true), []);
assert.deepStrictEqual(ids(t, 4, true), []);

//test5: the sentence says what is missing and who starts
assert.strictEqual(T.status(table("ffa3", [person("Bill"), {}, {}]), name), "2 seats are still open. The game starts by itself when every seat is filled.");
assert.strictEqual(T.status(table("ffa3", [person("Bill"), bot("~B"), {}]), name), "1 seat is still open. Bill starts the game.");
assert.strictEqual(T.status(table("ffa3", [person("Bill"), bot("~B"), person("Leia")], {youAreHost: true}), name), "Every seat is filled. Start the game when everyone is ready.");
assert.strictEqual(T.count(table("ffa3", [person("Bill"), {}, {}])), "1 of 3");

//test6: "fill the other open seats" keeps to seats that take, or usually take, the deck's side
t = table("2v2", [person("Bill"), {}, {}, {}]);
assert.deepStrictEqual(T.seatsForBot(t, 2, "light", false), [2]);
assert.deepStrictEqual(T.seatsForBot(t, 2, "light", true), [2, 4]);
assert.deepStrictEqual(T.seatsForBot(table("ffa4", [person("Bill"), {}, bot("~B"), {}]), 2, "dark", true), [2, 4]);

//test7: the list groups teammates; the numbers point into the row's "players", which skips open seats
var groups = T.groups(table("2v2", [person("A"), {}, person("C"), person("D", "LIGHT")]));
assert.deepStrictEqual(groups, [{label: "Team 1", players: [0, 1]}, {label: "Team 2", players: [2]}]);
assert.deepStrictEqual(T.groups(table("ffa3", [person("A"), {}, person("C")])), [{label: "", players: [0, 1]}]);
//test8: the host may take out a person, not themselves; someone who was taken out is told so and can't join again
t = table("ffa3", [person("Bill"), person("Leia"), {}], {yourSeat: 1, youAreHost: true});
assert.deepStrictEqual(ids(t, 2, true), ["removePerson"]);
assert.deepStrictEqual(ids(t, 1, true), ["join"]);
t = table("ffa3", [person("Bill"), {}, {}], {removedBy: "Bill"});
assert.deepStrictEqual(ids(t, 2, true), []);
assert.strictEqual(T.status(t, name), "Bill removed you from this table. You can join another table or open your own.");

//test9: the rules of a table, without the number of players that stands above them
assert.strictEqual(T.rules("Players: 2 against 2 · Players: true out of play · Deck: 40 cards", "2 against 2"), "true out of play · Deck: 40 cards");
assert.strictEqual(T.rules("Players: 5, every player alone", "5 players, every player alone"), "");
assert.strictEqual(T.rules("", "2 against 2"), "");
//test10: every option on the form has sentences, the first choice is the usual one, and only changed rules can be asked for
var B = require(require("path").join(require("path").dirname(process.argv[2]), "bigGames.js"));
assert.deepStrictEqual(Object.keys(B.OPTIONS).sort(), Object.keys(B.RULES).sort());
var sent = "battlePayments:mostPaid,podraces:unlimited,somethingNew:1,insertCards:one";
assert.strictEqual(B.rulesOf(sent).length, 3);
assert.deepStrictEqual(B.rulesOf(sent, true), [B.RULES.podraces.unlimited]);
assert.deepStrictEqual(B.rulesOf(""), []);
console.log("table seats passed");

// Which table a game opens in with nothing chosen: a newcomer's is the new one, everybody else keeps the classic one
function store(kept) { return {getItem: function (k) { return k in kept ? kept[k] : null; }, setItem: function (k, v) { kept[k] = v; }}; }
assert.strictEqual(B.savedTable(false, store({})), "original");
assert.strictEqual(B.savedTable(false, store({gempNewcomer: "0"})), "original");
assert.strictEqual(B.savedTable(false, store({gempNewcomer: "1"})), "new");
assert.strictEqual(B.savedTable(false, store({gempNewcomer: "1", gempTableView: "original"})), "original");
assert.strictEqual(B.savedTable(true, store({})), "new");
var kept = {}, asked = 0;
global.window = {localStorage: store(kept)};
global.$ = {ajax: function (o) { asked++; o.success({documentElement: {getAttribute: function () { return "0"; }}}); }};
B.meetNewcomer("/server");
B.meetNewcomer("/server");
assert.deepStrictEqual([asked, kept], [1, {gempNewcomer: "1"}]);
// the hall's "New here?" asks again on each visit, as long as there is no game; closed, it stays away
let greeted = 0;
B.meetNewcomer("/server", () => greeted++);
assert.deepStrictEqual([asked, greeted], [2, 1]);
B.hideFirstGame();
B.meetNewcomer("/server", () => greeted++);
assert.deepStrictEqual([asked, greeted], [2, 1]);
