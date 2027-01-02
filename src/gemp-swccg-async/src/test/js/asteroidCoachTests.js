// The tutorial of an Asteroid Dogfight: each tip once, at the question it is about, with the right numbers.
const assert = require('assert'), C = require(require('path').resolve(process.argv[2]));
const me = {seat: 'me', pilot: 'Han Solo', shipName: 'the Millennium Falcon', maneuver: 6, next: [{destiny: null}]};
const them = {seat: 'it', pilot: 'Boba Fett', shipName: 'Slave I', maneuver: 5, next: [{destiny: null}]};
const now = {me, them, sectors: 1}, seen = {};
const ask = (ask, options) => C.forAsk({ask, options: options || []}, now, seen);

let tip = C.forEvent({type: 'turn', seat: 'it'}, now, seen);
assert.strictEqual(tip.id, 'goal');
assert.ok(tip.next && tip.text.includes('Slave I'));
seen.goal = true;
assert.strictEqual(ask('activate').id, 'activate');
seen.activate = true;
assert.strictEqual(ask('activate'), null);
assert.strictEqual(ask('turn', [{kind: 'phase', action: 'next', value: 1}]).id, 'phases');
seen.phases = true;
assert.strictEqual(ask('turn', [{kind: 'phase', action: 'next', value: 1}]), null, 'the end of the turn is explained in the draw phase');

const field = {kind: 'card', action: 'return', card: {cardId: 9, title: 'Asteroid Field'}}, fire = {kind: 'fire', action: 'fire'}, draw = {kind: 'draw', action: 'draw'};
tip = ask('turn', [field, fire, draw]);
assert.strictEqual(tip.id, 'field');
assert.ok(tip.at[0].includes("[data-card='9']"));
seen.field = true;
tip = ask('turn', [field, fire, draw]);
assert.strictEqual(tip.id, 'fire');
assert.ok(tip.text.includes('more than 5'));
seen.fire = true;
them.next = [{destiny: null, returned: true}];
assert.strictEqual(ask('turn', [draw]).id, 'watch');
seen.watch = true;
me.next = [{sector: true, destiny: 0}];
assert.strictEqual(ask('turn', [draw]).id, 'track');
seen.track = true;
assert.strictEqual(ask('turn', [draw]).id, 'draw');
seen.draw = true;
assert.strictEqual(ask('turn', [{kind: 'end', action: 'end'}]).id, 'end');
for (const about of ['before', 'dodge', 'aim', 'shot']) assert.strictEqual(ask(about).id, about);
assert.strictEqual(ask('swap'), null);

tip = C.forEvent({type: 'asteroidDestiny', seat: 'it', target: 'me', maneuver: 6}, now, seen);
assert.ok(tip.id === 'asteroids' && tip.next);
assert.strictEqual(C.forEvent({type: 'asteroidDestiny', seat: 'me', target: 'it', maneuver: 5}, now, seen).id, 'theirs');
assert.strictEqual(C.forEvent({type: 'turn', seat: 'me'}, now, seen), null);

// the Space Slug: how to use it, how to be rid of it, and the first time it comes
me.power = 5; them.power = 7;
assert.ok(ask('turn', [{kind: 'card', action: 'deploy', card: {cardId: 4, title: 'Space Slug'}}]).text.includes('its power, 7'));
assert.strictEqual(ask('turn', [{kind: 'ability', action: 'attackSlug'}]).id, 'attackSlug');
tip = C.forEvent({type: 'slugAttack', seat: 'it', target: 'me'}, now, seen);
assert.ok(tip.id === 'bitten' && tip.next && tip.text.includes('your power, 5'));
assert.strictEqual(C.forEvent({type: 'slugAttack', seat: 'me', target: 'it'}, now, seen), null);

// the bubble never covers what it points at, and stays on the screen
for (const r of [{left: 10, top: 10, right: 110, bottom: 60}, {left: 300, top: 760, right: 380, bottom: 830}, {left: 100, top: 400, right: 300, bottom: 440}]) {
    const p = C.place(r, 360, 200, 390, 844);
    assert.ok(p.left >= 0 && p.left + 360 <= 390 && p.top >= 0 && p.top + 200 <= 844, JSON.stringify(p));
    assert.ok(p.top >= r.bottom || p.top + 200 <= r.top, JSON.stringify(p));
}
