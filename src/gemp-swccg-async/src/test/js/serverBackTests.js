// node serverBackTests.js <js/gemp-016>
const fs = require("fs"), assert = require("assert"), path = require("path");
const ServerBack = new Function(fs.readFileSync(path.join(process.argv[2], "serverBack.js"), "utf8") + "; return ServerBack;")();
function table(saved, answers, store) {
    const t = {now: 1000000, said: [], reloads: 0, gaveUp: null, jobs: [], asked: 0};
    const data = store || {};
    t.data = data;
    t.back = new ServerBack({gameId: "g1", saved: () => saved, say: (x) => t.said.push(x), reload: () => t.reloads++, giveUp: (s) => { t.gaveUp = s; },
        ask: (done) => { t.asked++; done(answers.length > 1 ? answers.shift() : answers[0]); }}, () => t.now, (run, wait) => t.jobs.push([run, wait]),
        {getItem: (k) => data[k] === undefined ? null : data[k], setItem: (k, v) => { data[k] = v; }, removeItem: (k) => { delete data[k]; }});
    t.run = (max) => { while (t.jobs.length && max-- > 0) { const [run, wait] = t.jobs.shift(); t.now += wait; run(); } };
    return t;
}
// A restart: away, then signed out: the page loads again once
let t = table(true, [502, 0, 503, 401]);
assert(t.back.failed(502)); assert(t.back.failed(502)); assert.strictEqual(t.said.length, 1); assert(/saved/.test(t.said[0]));
t.run(50); assert.strictEqual(t.reloads, 1); assert.strictEqual(t.asked, 4); assert.strictEqual(t.gaveUp, null);
// The page loaded again: the game is not back yet, and the page does not know its players yet
t = table(false, [404, 404, 200], t.data);
t.now = 1000000 + 30000;
assert(t.back.failed(404)); t.run(50); assert.strictEqual(t.reloads, 1);
// The game does not come back
t = table(true, [404]); assert(t.back.failed(404)); t.run(500); assert.strictEqual(t.gaveUp, 404); assert.strictEqual(t.reloads, 0); assert(t.asked < 40);
// A finished two-player game that was removed: as before
t = table(false, [404]); assert(!t.back.failed(404)); assert.strictEqual(t.said.length, 0);
t = table(false, [502, 404]); assert(t.back.failed(502)); assert(!/saved/.test(t.said[0])); t.run(50); assert.strictEqual(t.gaveUp, 404);
// Other errors are not its business; a server that stays away ends the waiting
for (const status of [400, 401, 403, 409, 410, 500]) assert(!table(true, [200]).back.failed(status));
t = table(true, [502]); t.back.failed(502); t.run(1000); assert.strictEqual(t.gaveUp, 502);
assert(t.back.failed(502), "a later failure starts again");
console.log("server back passed");
