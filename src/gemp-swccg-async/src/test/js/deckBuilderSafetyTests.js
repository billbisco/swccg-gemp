// Run by DeckBuilderSafetyTests (node). The deck builder never drops or replaces a deck without asking.
const assert = require('assert');
const fs = require('fs');
const vm = require('vm');

let answers = [], asked = [], told = [], timers = 0, outsideCards = 0, removed = 0;
const listeners = {};
const chain = () => new Proxy(function () {}, {get: (t, k) => k === 'length' ? outsideCards : k === 'remove' ? () => { removed++; } : () => chain(), apply: () => chain()});
const context = {
    Class: {extend: value => value}, $: Object.assign(() => chain(), {extend: Object.assign}), GEMP_SERVER: '', setTimeout: () => { timers++; },
    confirm: text => { asked.push(text); return answers.shift(); }, alert: text => told.push(text),
    DeckDraftHistory: {contentsOf: () => '1_1|'},
    window: {addEventListener: (name, fn) => { listeners[name] = fn; }}
};
vm.createContext(context);
vm.runInContext(fs.readFileSync(process.argv[2], 'utf8') + '\nthis.UI = GempSwccgDeckBuildingUI;', context);
const reset = (...next) => { answers = next; asked = []; told = []; timers = 0; removed = 0; };
const make = extra => Object.assign(Object.create(context.UI), {
    checkDirtyInterval: 1, collectionType: 'default', getDeckContents: () => '1_1|', forgetWikiDeck() {},
    deckModified(value) { this._unsavedChanges = value; }, snapshotDeck: () => ({}), hideWikiDeckNotice() {},
    history: {markSaved() {}, isDirty: () => false},
    extras: {now: () => ({maybe: '', notes: ''}), toSend: (name, all) => ({all}), saved: () => true, notesChanged: () => false, renamed() {}}
}, extra);

// Unsaved changes: ask; nothing to lose: don't
let ui = make({_unsavedChanges: true});
reset(false); assert.strictEqual(ui.okToReplaceDeck(), false); assert.strictEqual(asked.length, 1);
reset(true); assert.strictEqual(ui.okToReplaceDeck(), true);
ui = make({}); reset(); assert.strictEqual(ui.okToReplaceDeck(), true); assert.strictEqual(asked.length, 0);

// A new name that another deck has: replaced only after a yes, and the open deck keeps its name after a no
let saves = [];
const server = {saveDeck(name, contents, ok, errors, type, options) { saves.push(options.createOnly); if (options.createOnly) errors['409'](); else ok(); }};
ui = make({deckName: 'Mine', _unsavedChanges: true, comm: server});
reset(false); ui.saveDeckAs('Taken', false);
assert.deepStrictEqual(saves, [true]); assert.strictEqual(ui.deckName, 'Mine'); assert.strictEqual(ui._unsavedChanges, true);
saves = []; reset(true); ui.saveDeckAs('Taken', false);
assert.deepStrictEqual(told, ['Deck was saved']);
assert.deepStrictEqual(saves, [true, false]); assert.strictEqual(ui.deckName, 'Taken'); assert.strictEqual(ui._unsavedChanges, false);
saves = []; reset(); make({comm: server, getDeckContents: () => null}).saveDeckAs('Empty', false);
assert.strictEqual(saves.length, 0);

// The answer to a save that was sent before another deck was opened leaves that deck and its name alone
let answer; ui = make({deckName: 'Mine', _unsavedChanges: true, history: {}, comm: {saveDeck: (name, contents, ok) => { answer = ok; }}});
reset(); ui.saveDeckAs('Late', true); ui.history = {}; ui.deckName = 'Another'; answer();
assert.strictEqual(ui.deckName, 'Another'); assert.strictEqual(ui._unsavedChanges, true);

// The Maybe pile and notes could not be stored: the player is told, and they stay unsaved
ui = make({deckName: 'Mine', comm: {saveDeck: (name, contents, ok) => ok()}});
ui.extras = Object.assign({}, ui.extras, {saved: () => false, notesChanged: () => true});
reset(); ui.saveDeck(false); assert(told[0].includes('not its Maybe pile and notes'), told[0]); assert.strictEqual(ui._unsavedChanges, true);

// A rename that the server refuses leaves the name as it was; unsaved changes stay unsaved
ui = make({deckName: 'Mine', _unsavedChanges: true, comm: {renameDeck: (from, to, ok, errors) => errors['409']()}});
reset(); ui.renameDeckTo('Taken'); assert.strictEqual(ui.deckName, 'Mine'); assert.strictEqual(told.length, 1);
ui.comm = {renameDeck: (from, to, ok) => ok()};
reset(false); ui.renameDeckTo('Better'); assert.strictEqual(ui.deckName, 'Better'); assert.strictEqual(ui._unsavedChanges, true);

// The shield buttons ask before they replace cards outside the deck, and remove nothing until the shields are there
let loads = 0; ui = make({comm: {loadShields() { loads++; }}});
outsideCards = 3; reset(false); ui.loadShields('LIGHT'); assert.strictEqual(loads, 0); assert(asked[0].includes('3 cards'), asked[0]);
reset(true); ui.loadShields('DARK'); assert.strictEqual(loads, 1); assert.strictEqual(removed, 0);
outsideCards = 0; reset(); ui.loadShields('LIGHT'); assert.strictEqual(loads, 2); assert.strictEqual(asked.length, 0);

// The deck check goes on after an error
ui = make({comm: {getDeckStats() {}}}); reset(); ui.updateDeckStats(); assert.strictEqual(timers, 1);

// Leaving the page: asks only with unsaved changes, and not for the reload that signs the player in again
const leave = () => { let stopped = false; listeners.beforeunload({preventDefault() { stopped = true; }}); return stopped; };
ui = make({_unsavedChanges: true, _joinFix: null, stashSessionRestore() {}}); ui.installSessionRestoreHook();
assert.strictEqual(leave(), true); ui._unsavedChanges = false; assert.strictEqual(leave(), false);
ui._unsavedChanges = true; context.window.swccgDeckBuilderBeforeSessionRestore(); assert.strictEqual(leave(), false);
console.log('deck builder safety ok');
