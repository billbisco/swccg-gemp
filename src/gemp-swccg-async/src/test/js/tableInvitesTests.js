// Run by TableInvitesWebClientTests (node). Exits non-zero on the first failure. argv: tableInvites.js
var assert = require("assert");
global.window = {};
var TableInvites = require(process.argv[2]);

var clock, heard, title, drawn, muted, inGame;
function hall() {
    clock = 1000000; heard = 0; title = null; drawn = []; muted = []; inGame = false;
    return new TableInvites({
        muted: function (name) { return muted.indexOf(name) >= 0; },
        playing: function () { return inGame; },
        sound: function () { heard++; },
        title: function (text) { title = text; },
        draw: function (open) { drawn = open.map(function (i) { return i.id; }); }
    }, function () { return clock; });
}
var luke = {host: "Luke", format: "Open", words: ""};

//test1: an invitation that was there when the page opened is shown, without the sound
var t = hall();
t.update("1", luke);
t.ready();
assert.deepStrictEqual([drawn, heard, title], [["1"], 0, "Invitation from Luke"]);

//test2: a new one is shown and heard once, however often its table changes
t = hall();
t.ready();
t.update("1", luke);
t.update("1", {host: "Luke", format: "Open", words: "Timer 45"});
assert.deepStrictEqual([drawn, heard, t.open[0].words], [["1"], 1, "Timer 45"]);

//test3: it goes when the table is gone, full or started, and the title with it
t.update("1", null);
t.update("other", null);
assert.deepStrictEqual([drawn, title], [[], null]);

//test4: "Not now" is for good for this table, but not for the next one
t.update("2", luke);
t.notNow("2");
t.update("2", luke);
assert.deepStrictEqual(drawn, []);
t.update("3", luke);
assert.deepStrictEqual(drawn, ["3"]);

//test5: one host is heard once a minute, another host at once
assert.strictEqual(heard, 1);
t.update("4", {host: "Leia", format: "Open", words: ""});
assert.strictEqual(heard, 2);
clock += TableInvites.QUIET;
t.update("5", luke);
assert.strictEqual(heard, 3);
assert.deepStrictEqual([drawn, title], [["3", "4", "5"], "Invitation from Luke"]);

//test6: nothing from a player who is muted, also when muted while the invitation stands
t = hall();
t.ready();
muted = ["Luke"];
t.update("1", luke);
assert.deepStrictEqual([drawn, heard, title], [[], 0, null]);
muted = [];
t.update("1", luke);
muted = ["Luke"];
t.update("1", luke);
assert.deepStrictEqual(drawn, []);

//test7: in the middle of a game it is shown without the sound; a host whose name is hidden is "a player"
t = hall();
t.ready();
inGame = true;
t.update("1", {host: "", format: "Open", words: ""});
assert.deepStrictEqual([drawn, heard, title], [["1"], 0, "Invitation from a player"]);
