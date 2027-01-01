// Run by StaySignedInTests (node). Exits non-zero on the first failure.
var assert = require("assert");
var R = require(process.argv[2]);

assert.strictEqual(R.decide("410", false), "rejoin");
assert.strictEqual(R.decide("401", false), "stop");
assert.strictEqual(R.decide("403", false), "stop");
assert.strictEqual(R.decide("404", false), "stop");
assert.strictEqual(R.decide("0", false), "stop");
assert.strictEqual(R.decide("500", false), "stop");

assert.strictEqual(R.decide("404", true), "closed");
assert.strictEqual(R.decide("410", true), "closed");
assert.strictEqual(R.decide("0", true), "closed");
assert.strictEqual(R.decide("401", true), "stop");
assert.strictEqual(R.decide("403", true), "stop");

assert.strictEqual(R.sawRemovalWarning("This game is already finished and will be shortly removed, please move to the Game Hall"), true);
assert.strictEqual(R.sawRemovalWarning("Hello"), false);
assert.strictEqual(R.sawRemovalWarning(null), false);

assert.strictEqual(R.RECONNECTING, "Reconnecting\u2026");
assert.strictEqual(R.CLOSED, "This table has been closed.");

console.log("chatReconnect ok");
