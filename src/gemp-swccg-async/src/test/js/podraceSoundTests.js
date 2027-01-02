// The music of a Podrace: which one plays when, and that who has it off loads nothing. node podraceSoundTests.js podraceSound.js
const assert = require('assert'), vm = require('vm'), fs = require('fs');
const param = () => ({value: 0, setTargetAtTime(v) { this.value = v; }, setValueAtTime() {}, exponentialRampToValueAtTime() {}});
const node = () => ({gain: param(), frequency: param(), Q: param(), connect() {}, start() {}, stop() {}});
const kept = {}, tracks = [];
function Context() {
    Object.assign(this, {currentTime: 0, sampleRate: 100, state: 'running', destination: {}, createBuffer: () => ({getChannelData: () => []})});
    ['createGain', 'createDynamicsCompressor', 'createBiquadFilter', 'createOscillator', 'createMediaElementSource'].forEach(name => this[name] = node);
}
class Track { constructor() { this.paused = true; this.on = {}; tracks.push(this); } addEventListener(name, f) { this.on[name] = f; } play() { this.paused = false; } pause() { this.paused = true; } }
const made = () => {
    const window = {localStorage: {getItem: k => k in kept ? kept[k] : null, setItem: (k, v) => kept[k] = v}, AudioContext: Context};
    return new (vm.runInNewContext(fs.readFileSync(process.argv[2], 'utf8') + '; PodraceSound', {window, Audio: Track, Math, parseInt, isNaN}))();
};
let s = made();
s.mood('grid');
assert.strictEqual(tracks.length, 0, 'nothing before a click');
s.wake();
const t = tracks[0], grid = s.tune.gain.value;
assert.ok(/desert-race/.test(t.src) && !t.paused && s.clear.frequency.value < 1000, 'behind the stands');
t.currentTime = 9;
s.mood('race');
assert.ok(/desert-race/.test(t.src) && t.currentTime === 0 && s.tune.gain.value > grid, 'the race begins with the first bar');
t.currentTime = 50;
s.mood('last');
assert.ok(t.currentTime === 50 && t.playbackRate > 1, 'the last lap hurries');
s.mood('over');
s.mood('grid');
assert.ok(/darbuka-chase/.test(t.src), 'the next race has the other');
t.on.ended();
assert.ok(/desert-race/.test(t.src) && !t.paused, 'one follows the other');
s.hush(true);
assert.ok(t.paused, 'quiet while the page is hidden');
s.hush(false);
s.musicOn = false;
s.save();
assert.ok(t.paused);
s = made();
s.mood('race');
s.wake();
assert.ok(!s.musicOn && tracks.length === 1, 'off stays off and loads nothing');
