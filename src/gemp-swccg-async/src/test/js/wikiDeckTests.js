// Run by WikiDeckWebClientTests (node). Exits non-zero on the first failure.
var assert = require("assert");
var W = require(process.argv[2]);

//test1: names that deck files on the wiki really have
["PANH TRM Sorgjerd LS 1996 Worlds.txt", "2020-worlds-d1-d'AmboiseDS-TTO.txt", "2022-mpc-Drew_L_-_day_1_(I_think)_-_DARK.txt",
    "PANH Dark Side Super Control! Witkowski.txt", "PTat HD .prototype. DS 2001 DeckTech.txt", "Müller’s Mañana.txt"].forEach(function (name) {
    assert.strictEqual(W.isValidName(name), true, name);
});

//test2: anything that could be another address, another file or markup is refused
[null, undefined, 7, "", ".txt", "deck.xml", "a.txt.html", "../secrets.txt", "a/../b.txt", "a..b.txt", "/etc/passwd.txt", "a/b.txt", "a\\b.txt",
    "https://evil.example/x.txt", "//evil.example/x.txt", "x:y.txt", "a%2Fb.txt", "a?b.txt", "a#b.txt", "a\n.txt", "a\u0000.txt",
    "<img src=x onerror=alert(1)>.txt", "a\"onload=.txt", "a|b.txt", "{{x}}.txt", new Array(200).join("a") + ".txt"].forEach(function (name) {
    assert.strictEqual(W.isValidName(name), false, String(name));
});

//test3: the title and the name offered for saving (at most 40 characters)
assert.strictEqual(W.title("PANH_TRM_Sorgjerd__LS_1996_Worlds.txt"), "PANH TRM Sorgjerd LS 1996 Worlds");
assert.strictEqual(W.deckName("PANH TRM Sorgjerd LS 1996 Worlds.txt"), "PANH TRM Sorgjerd LS 1996 Worlds");
assert.strictEqual(W.deckName("2021-throwback-PREF2_2021_Event_Decklists_14_PREF2_ObiHut_Harvest.txt"), "2021-throwback-PREF2 2021 Event Decklist");

//test4: signing in comes back to the same deck, on swccg.com and on the Test server
var search = "?wikideck=PANH%20Rock%20%26%20Roll.txt";
["/play/", "/gemp-swccg/"].forEach(function (root) {
    var href = W.signInHref(root, search);
    assert.strictEqual(href.indexOf("index.html?return="), 0);
    assert.strictEqual(href.indexOf("&"), -1);
    assert.strictEqual(decodeURIComponent(href.split("return=")[1]), root + "deckBuild.html" + search);
});

//test5: a plain deck gets one line; missing cards, stand-ins and outside cards each get their own
var plain = {title: "Mains", missing: [], standIns: [], outside: 0};
assert.strictEqual(W.lines(plain).length, 1);
assert.ok(W.lines(plain)[0].indexOf("isn't saved yet") > 0);
var full = W.lines({title: "Mains", missing: [{title: "Bubo", count: 2}, {title: "Ghhhk", count: 1}],
    standIns: [{title: "Sith Fury", played: "Sith Fury (V)"}, {title: "Elis Helrot", played: "Elis Helrot"}], outside: 1});
assert.strictEqual(full.length, 4);
assert.ok(full[1].indexOf("these cards yet: 2x Bubo, Ghhhk.") > 0, full[1]);
assert.ok(full[2].indexOf("Sith Fury for Sith Fury (V), Elis Helrot (another version).") > 0, full[2]);
assert.ok(full[3].indexOf("1 card is outside the deck") === 0, full[3]);

//test5b: a deck made from a wiki page: its own title, unread lines and cards of the other side in their own words
assert.strictEqual(W.isValidName("deck-12345.txt"), true);
assert.strictEqual(W.title("deck-12345.txt"), "Wiki deck 12345");
assert.strictEqual(W.deckName("deck-12345.txt", "PVB7.1 Vile Culpepper DS 2010 Worlds"), "PVB7.1 Vile Culpepper DS 2010 Worlds");
var page = W.lines({title: "Mains", missing: [], unread: [{title: "Blasted Orchid", count: 2}], otherSide: [{title: "Battle Plan", count: 1}], standIns: [], outside: 0});
assert.strictEqual(page.length, 3);
assert.ok(page[1].indexOf("nobody could tell which card the player wrote: 2x Blasted Orchid.") > 0, page[1]);
assert.ok(page[2].indexOf("cards of the other side: Battle Plan.") > 0, page[2]);

//test6: a long list is cut short, so the notice stays a notice
var many = [];
for (var i = 0; i < 30; i++)
    many.push({title: "Card" + i, count: 1});
var line = W.lines({title: "x", missing: many, standIns: [], outside: 0})[1];
assert.ok(line.indexOf("Card11, 18 more.") > 0, line);
assert.ok(line.indexOf("Card12") < 0);

//test8: an older text that was read as the one of the day is said
var newer = W.lines({title: "x", missing: [], standIns: [], newerTexts: ["Vote Of No Confidence"], outside: 0});
assert.strictEqual(newer.length, 2);
assert.ok(newer[1].indexOf("in force on the day of the deck: Vote Of No Confidence.") > 0, newer[1]);

//test7: every failure has its own words, and an unknown one still says something
["0", "400", "404", "422", "502"].forEach(function (status) {
    assert.ok(W.problem(status).length > 10);
});
assert.strictEqual(W.problem(404), W.problem("404"));
assert.strictEqual(W.problem(599), W.problem(503));

console.log("wikiDeck ok");
