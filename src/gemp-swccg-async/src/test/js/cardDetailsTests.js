// Card details in the deck builder: how a version is named, and which cards have details.
const assert = require('assert');
const fs = require('fs');
const vm = require('vm');
const context = vm.createContext({});
vm.runInContext(fs.readFileSync(process.argv[2], 'utf8') + '\nthis.Panel = CardDetailsPanel;', context, {filename: process.argv[2]});
const {Panel} = context;

//test1: label, GEMP's short label, date; the first of a month stands for the month; the plain labels are not said twice
assert.strictEqual(Panel.nameOf({kind: 'older', label: 'Decipher errata 1', code: 'D-E1', date: '1998-11-01'}), 'Decipher errata 1 [D-E1], Nov 1998');
assert.strictEqual(Panel.nameOf({kind: 'older', label: 'Original printing', code: 'Printed', date: '2009-09-04'}), 'Original printing, 4 Sep 2009');
assert.strictEqual(Panel.nameOf({kind: 'older', label: 'Preview', code: 'Preview', date: '2009-05-30'}), 'Preview, 30 May 2009');
//test2: the current text: the day is the latest it can have come into use
assert.strictEqual(Panel.nameOf({kind: 'current', label: 'Current text', code: '', date: '2013-04-27'}), 'Current text, since 27 Apr 2013 or earlier');
assert.strictEqual(Panel.nameOf({kind: 'current', label: 'Current text', code: ''}), 'Current text');
//test3: cards have details, with any marker; packs, card backs and rules do not
const has = (blueprintId, pack) => Panel.hasDetails({blueprintId, isPack: () => !!pack});
['1_109', '2_45o', '1250_45ai', '7_138*~', '200_39^'].forEach((id) => assert.ok(has(id), id));
['-1_1', 'rules', '(S)Booster'].forEach((id) => assert.ok(!has(id), id));
assert.ok(!has('1_1', true));

//test4: the dialog takes the largest part of the window beside the question; the whole window when there is none, or no room
const area = (w, h, ...boxes) => ({...Panel.freeArea(w, h, boxes.map(([left, top, right, bottom]) => ({left, top, right, bottom, width: right - left, height: bottom - top})))});
assert.deepStrictEqual(area(1280, 800), {left: 0, top: 0, width: 1280, height: 800});
assert.deepStrictEqual(area(1280, 800, [426, 680, 574, 800]), {left: 0, top: 0, width: 1280, height: 674});
assert.deepStrictEqual(area(1280, 800, [424, 260, 856, 540], [426, 680, 574, 800]), {left: 0, top: 0, width: 418, height: 800});
assert.deepStrictEqual(area(390, 800, [5, 5, 385, 795]), {left: 0, top: 0, width: 390, height: 800});
//test5: a card on its back side is asked by its front
assert.strictEqual(Panel.idOf({blueprintId: '7_138_BACK'}), '7_138');

console.log('card details passed');
