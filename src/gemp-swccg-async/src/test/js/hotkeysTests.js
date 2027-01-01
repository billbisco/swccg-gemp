// Keyboard shortcuts: names of keys, saved keys, conflicts, and which presses count (hotkeys.js). No page is needed;
// tools/hotkeys-check.py tries them in the real pages.
const assert = require("assert"), fs = require("fs"), vm = require("vm");
const ctx = {document: {activeElement: null, addEventListener() {}}, window: {addEventListener() {}}, Date};
vm.runInNewContext(fs.readFileSync(process.argv[2], "utf8") + "\nthis.Hotkeys = Hotkeys;", ctx);
const Hotkeys = ctx.Hotkeys, plain = (x) => JSON.parse(JSON.stringify(x));

const press = (key, code, more) => Object.assign({key, code, stopped: 0, preventDefault() { this.stopped++; }, getModifierState(name) { return name === "AltGraph" && !!this.altGraph; }, target: {nodeType: 1, nodeName: "BODY", closest: () => null}}, more);
const name = (key, code, more) => Hotkeys.nameOf(press(key, code, more));

// 1. Names: the character that the player's keyboard writes, on any layout
assert.strictEqual(name("d", "KeyD"), "D");
assert.strictEqual(name("D", "KeyD"), "D"); // Caps Lock
assert.strictEqual(name("N", "KeyN", {shiftKey: true}), "Shift+N");
assert.strictEqual(name("?", "Slash", {shiftKey: true}), "?");
assert.strictEqual(name("?", "Minus", {shiftKey: true}), "?"); // German
assert.strictEqual(name("a", "KeyQ"), "A"); // French
assert.strictEqual(name("é", "Digit2"), "É");
assert.strictEqual(name("а", "KeyF"), "F"); // Cyrillic
assert.strictEqual(name("@", "KeyQ", {ctrlKey: true, altKey: true, altGraph: true}), "@"); // AltGr
assert.strictEqual(name("œ", "KeyQ", {altKey: true}), "Alt+Q"); // Option on a Mac
assert.strictEqual(name(" ", "Space"), "Space");
assert.strictEqual(name("s", "KeyS", {ctrlKey: true}), "Ctrl+S");
["Shift", "Dead", "Process", "CapsLock"].forEach((key) => assert.strictEqual(name(key, "x"), null));

// 2. What stays with the browser, the computer and assistive technology
["Tab", "Shift+Tab", "Enter", "Escape", "Backspace", "ArrowLeft", "PageDown", "F1", "F5", "F12", "Shift+F10", "Ctrl+S", "Ctrl+Shift+T", "Meta+K", "Alt+D", "Alt+F4", "Alt+Space", "Alt+1"].forEach((key) => assert.ok(Hotkeys.refused(key), key));
["D", "?", "+", "Shift+N", "Alt+Q", "Alt+Shift+Q", "Space", "F2", "Delete", "É"].forEach((key) => assert.strictEqual(Hotkeys.refused(key), null, key));

function setup(scope, store, player) {
    const ran = [], can = {}, make = (id, own, key) => ({id, scope: own, key, label: id, enabled: () => can[id] !== false, run: () => ran.push(id)});
    const actions = [make("hall.a", "hall", "D"), make("hall.b", "hall", "F"), make("game.a", "game", "D"), make("game.pass", "game", ""), make("help", "all", "?")];
    const hotkeys = new Hotkeys(actions, scope, store);
    if (player !== undefined) hotkeys.usePlayer(player);
    return {hotkeys, ran, can, get: (id) => hotkeys.keyOf(hotkeys.action(id))};
}
const storage = () => { const kept = {}; return {kept, getItem: (k) => k in kept ? kept[k] : null, setItem: (k, v) => { kept[k] = v; }}; };

// 3. Changing, clearing, switching off; kept for this player only, and after a reload; restored
{
    const store = storage();
    let t = setup("hall", store, "Luke");
    assert.deepStrictEqual([...t.hotkeys.setKey(t.hotkeys.action("hall.a"), "X", false)], []);
    t.hotkeys.setKey(t.hotkeys.action("hall.b"), "", false);
    t.hotkeys.setOn(false);
    t = setup("game", store, "luke");
    assert.deepStrictEqual([t.get("hall.a"), t.get("hall.b"), t.get("game.a"), t.hotkeys.saved.on], ["X", "", "D", false]);
    assert.deepStrictEqual([setup("hall", store, "Leia").get("hall.a"), setup("hall", store, "").get("hall.b")], ["D", "F"]);
    t.hotkeys.restore();
    t = setup("hall", store, "Luke");
    assert.deepStrictEqual([t.get("hall.a"), t.get("hall.b"), t.hotkeys.saved.on], ["D", "F", true]);
}
// 4. The same key: refused where both work, replaced only when asked; free on another screen; "every screen" meets all
{
    const t = setup("hall", storage(), "Luke"), a = t.hotkeys.action("hall.a");
    assert.deepStrictEqual(plain(t.hotkeys.setKey(a, "F", false).map((x) => x.id)), ["hall.b"]);
    assert.deepStrictEqual([t.get("hall.a"), t.get("hall.b")], ["D", "F"]);
    t.hotkeys.setKey(a, "F", true);
    assert.deepStrictEqual([t.get("hall.a"), t.get("hall.b")], ["F", ""]);
    assert.strictEqual(t.get("game.a"), "D"); // the first key of hall.a too
    assert.deepStrictEqual(plain(t.hotkeys.setKey(t.hotkeys.action("game.pass"), "?", false).map((x) => x.id)), ["help"]);
}
// 5. A new action whose first key the player already uses has none; what is damaged is not read; old keys stay
{
    const store = storage();
    store.setItem("gempHotkeys:luke", JSON.stringify({version: 1, on: true, keys: {"hall.b": "D", "gone": "Q", "game.a": 7, "game.pass": "Ctrl+W"}}));
    const t = setup("hall", store, "Luke");
    assert.deepStrictEqual([t.get("hall.a"), t.get("hall.b"), t.get("game.a"), t.get("game.pass")], ["", "D", "D", ""]);
    store.setItem("gempHotkeys:luke", "{broken");
    assert.strictEqual(setup("hall", store, "Luke").get("hall.a"), "D");
    assert.strictEqual(setup("hall", null, "Luke").get("hall.a"), "D"); // storage is blocked
}
// 6. Presses: this screen only; once while held, repeated or doubled; nothing while typing, composing, off or unknown
{
    const t = setup("hall", storage()), keys = t.hotkeys, down = (event) => { keys.keyDown(event); return event; }, up = (code) => keys.keyUp({code});
    down(press("d", "KeyD")); up("KeyD");
    assert.deepStrictEqual(t.ran, []); // whose keys is not known yet
    keys.usePlayer("Luke");
    down(press("d", "KeyD"));
    assert.deepStrictEqual(t.ran, ["hall.a"]);
    const again = down(press("d", "KeyD", {repeat: true}));
    down(press("d", "KeyD"));
    assert.deepStrictEqual([t.ran.length, again.stopped], [1, 1]);
    up("KeyD");
    down(press("d", "KeyD")); up("KeyD");
    assert.strictEqual(t.ran.length, 2);
    t.ran.length = 0;
    const field = {nodeType: 1, closest: () => null};
    [{target: Object.assign({nodeName: "INPUT", type: "text"}, field)}, {target: Object.assign({nodeName: "TEXTAREA"}, field)}, {target: Object.assign({nodeName: "SELECT"}, field)},
        {target: Object.assign({nodeName: "DIV", isContentEditable: true}, field)}, {isComposing: true}, {keyCode: 229}, {ctrlKey: true}, {metaKey: true}, {defaultPrevented: true}].forEach((more) => {
        assert.strictEqual(down(press("d", "KeyD", more)).stopped, 0); up("KeyD");
    });
    t.can["hall.a"] = false;
    assert.strictEqual(down(press("d", "KeyD")).stopped, 0); up("KeyD");
    t.can["hall.a"] = true;
    keys.setOn(false);
    down(press("d", "KeyD")); up("KeyD");
    assert.deepStrictEqual(t.ran, []);
}
// 7. First keys that are not for choosing (Enter), a second key, and two actions that may share one
{
    const ran = [], can = {yes: false}, actions = [
        {id: "no", beside: "next", scope: "game", key: "N", enabled: () => can.yes, run: () => ran.push("no")},
        {id: "next", scope: "game", key: "N", enabled: () => true, run: () => ran.push("next")},
        {id: "ok", scope: "game", key: "Enter", inField: (field, key) => field.id === "answer" && key === "Enter", enabled: () => true, run: () => ran.push("ok")},
        {id: "pass", scope: "game", key: "Space", also: "P", enabled: () => true, run: () => ran.push("pass")},
        {id: "more", scope: "game", key: "ArrowUp", repeats: true, enabled: () => true, run: () => ran.push("more")},
        {id: "other", scope: "game", key: "", enabled: () => true, run: () => ran.push("other")}];
    const keys = new Hotkeys(actions, "game", storage()), get = (id) => keys.keyOf(keys.action(id));
    keys.usePlayer("Luke");
    const tap = (key, code, more) => { ran.length = 0; const event = press(key, code, more); keys.keyDown(event); keys.keyUp({code}); return ran.join() + event.stopped; };
    const control = {target: {nodeType: 1, nodeName: "BUTTON", closest: () => ({})}};
    assert.strictEqual(tap("n", "KeyN"), "next1");
    can.yes = true;
    assert.strictEqual(tap("n", "KeyN"), "no1");
    // What has the focus is pressed by the browser; P still passes
    assert.deepStrictEqual([tap(" ", "Space"), tap(" ", "Space", control), tap("p", "KeyP", control), tap("Enter", "Enter"), tap("Enter", "Enter", control)], ["pass1", "0", "pass1", "ok1", "0"]);
    // Typing stays typing, except Enter in the field that is the question
    const field = (id) => ({target: {nodeType: 1, nodeName: "INPUT", type: "text", id, closest: () => null}});
    assert.deepStrictEqual([tap("Enter", "Enter", field("chat")), tap("p", "KeyP", field("answer")), tap("Enter", "Enter", field("answer"))], ["0", "0", "ok1"]);
    // Only what repeats goes on while it is held
    ran.length = 0;
    ["ArrowUp", "Enter"].forEach((key) => { keys.keyDown(press(key, key)); for (let i = 0; i < 3; i++) keys.keyDown(press(key, key, {repeat: true})); keys.keyUp({code: key}); });
    assert.deepStrictEqual(ran, ["more", "more", "more", "more", "ok"]);
    // Enter is for OK alone; it can be cleared and comes back
    assert.deepStrictEqual([Hotkeys.refusedFor(keys.action("ok"), "Enter"), !!Hotkeys.refusedFor(keys.action("pass"), "Enter")], [null, true]);
    keys.setKey(keys.action("ok"), "", false);
    assert.deepStrictEqual([tap("Enter", "Enter"), get("ok")], ["0", ""]);
    keys.reload();
    assert.strictEqual(get("ok"), "");
    keys.setKey(keys.action("ok"), "Enter", false);
    assert.strictEqual(tap("Enter", "Enter"), "ok1");
    // The second key goes with the first, and to whoever is given it
    assert.strictEqual(keys.alsoOf(keys.action("pass")), "P");
    keys.setKey(keys.action("pass"), "Q", false);
    assert.deepStrictEqual([keys.alsoOf(keys.action("pass")), tap("p", "KeyP"), tap("q", "KeyQ")], ["", "0", "pass1"]);
    keys.setKey(keys.action("pass"), "Space", false);
    keys.setKey(keys.action("other"), "P", false);
    assert.deepStrictEqual([tap("p", "KeyP"), tap(" ", "Space")], ["other1", "pass1"]);
}
console.log("hotkeys passed");
