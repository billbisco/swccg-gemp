// Run by PlayersAwayWebClientTests (node). Exits non-zero on the first failure. argv: playersAway.js
var assert = require("assert");
var P = require(process.argv[2]);
//test1: nobody away, or nothing readable, gives nothing
[null, "", "x", "12", " Bill", "0 Bill"].forEach(function (text) { assert.deepStrictEqual(P.parse(text), []); });
//test2: names may have spaces
assert.deepStrictEqual(P.parse("1782000000000 Bill,1782000060000 Han Solo"), [{since: 1782000000000, name: "Bill"}, {since: 1782000060000, name: "Han Solo"}]);
//test3: the time in words
var MIN = 60000;
[[2, "2 min"], [6.9, "6 min"], [60, "1 h"], [80, "1 h 20 min"], [47 * 60, "47 h"], [50 * 60, "2 days"], [-1, "0 min"]].forEach(function (c) {
    assert.strictEqual(P.text("Bill", 0, c[0] * MIN), "Bill away for " + c[1]);
});
