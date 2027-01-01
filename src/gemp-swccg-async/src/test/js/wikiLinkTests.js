// "Go to Wiki Page": the link is the wiki's permanent address for the card id, and nothing in it can break the HTML.
// It is there wherever a card is shown large, except where the player sees no card: a back, the rules card, a pack.
const assert = require('assert');
const fs = require('fs');
const path = require('path');
const vm = require('vm');
const [cardPath, imagePath, packPath, dialogPath] = process.argv.slice(2);

// A tiny jQuery stand-in: enough for CardInfoDialog.setFooter, and it keeps what was set.
function el(tag) {
    return {
        tag, attrs: {}, kids: [], content: '', shown: null,
        attr(a) { Object.assign(this.attrs, a); return this; },
        addClass() { return this; },
        css() { return this; },
        text(t) { this.content = t; return this; },
        html(h) { this.content = h; this.kids = []; return this; },
        empty() { this.kids = []; this.content = ''; return this; },
        append(k) { this.kids.push(k); return this; },
        show() { this.shown = true; return this; },
        hide() { this.shown = false; return this; }
    };
}
const context = vm.createContext({window: {}, CardDisplay: {MinTarget: 1, TargetVertRatio: 1}, $: (t) => el(t)});
for (const file of [imagePath, packPath, cardPath, dialogPath])
    vm.runInContext(fs.readFileSync(file, 'utf8'), context, {filename: file});
vm.runInContext('this.Card = Card; this.Dialog = CardInfoDialog;', context);

function card(id, title) {
    const c = new context.Card(id, null, null, false, 'card', 'collection', 'player');
    c.cardTitle = title;
    return c;
}
const at = 'https://swccg.com/wiki/index.php?title=Card:';

//test1: the id decides, not the title. The first two are the links that were reported broken.
assert.strictEqual(card('6_3', 'Artoo').getWikiLink(), at + '6_3');
const office = card('7_290', "Spaceport Prefect's Office");
assert.strictEqual(office.getWikiLink(), at + '7_290');
//test2: printed-text and errata versions have their own ids, so their own articles.
assert.strictEqual(card('1_19o', 'Luke Skywalker').getWikiLink(), at + '1_19o');
assert.strictEqual(card('2210_1105', 'Luke Skywalker').getWikiLink(), at + '2210_1105');
//test3: a foil opens the plain card's article.
assert.strictEqual(card('1_19*', 'Luke Skywalker').getWikiLink(), at + '1_19');
//test4: an alternate image opens its own article; without a separate image it opens the card's.
assert.strictEqual(card('200_39^', "I Don't Like Sand").getWikiLink(), at + '200_39ai');
assert.strictEqual(card('200_39*^', "I Don't Like Sand").getWikiLink(), at + '200_39ai');
assert.strictEqual(card('1_19^', 'Luke Skywalker').getWikiLink(), at + '1_19');
//test5: a back side opens the front's article, and flipping the card on screen does not change the link.
assert.strictEqual(card('7_300_BACK', 'Ralltiir Operations').getWikiLink(), at + '7_300');
const flipped = card('7_300', 'Ralltiir Operations');
flipped.bareBlueprint = '7_300_BACK';
assert.strictEqual(flipped.getWikiLink(), at + '7_300');
//test6: only the deck builder knows titles. The link does not need one: games, drafts and the merchant have it too.
assert.strictEqual(card('1_19', undefined).hasWikiInfo(), true);
assert.strictEqual(office.hasWikiInfo(), true);

//test7: the dialog sets the whole address as an attribute, apostrophes and all.
function footer(c) {
    const d = {card: c, footerDiv: el('<div>')};
    context.Dialog.prototype.setFooter.call(d);
    return d;
}
const shown = footer(office);
const link = shown.footerDiv.kids[0].kids[0];
assert.strictEqual(link.attrs.href, at + '7_290');
assert.strictEqual(link.attrs.target, '_blank');
assert.strictEqual(link.content, 'Go to Wiki Page');
assert.strictEqual(shown.footerDiv.shown, true);
const odd = "https://example.test/?title=Prefect's\"<b>";
const oddCard = card('1_19');
oddCard.getWikiLink = () => odd;
assert.strictEqual(footer(oddCard).footerDiv.kids[0].kids[0].attrs.href, odd);

// A card as the game page builds it from the server's event: no title, a zone, and the id this player was sent.
function inGame(id, zone) {
    return new context.Card(id, null, null, false, zone, '17', 'player', '0');
}
// The address in the popup's footer, or null when there is none.
function shownLink(c) {
    const f = footer(c).footerDiv;
    return f.shown ? f.kids[0].kids[0].attrs.href : null;
}

//test8: every card whose front the player sees has the link, whatever the zone.
for (const zone of ['LOCATIONS', 'AT_LOCATION', 'ATTACHED', 'SIDE_OF_TABLE', 'STACKED', 'HAND', 'TOP_OF_LOST_PILE',
        'OUT_OF_PLAY', 'REVEALED_SABACC_HAND', 'SPECIAL', 'EXTRA', 'merchant', 'picks', 'drafted', 'selection'])
    assert.strictEqual(shownLink(inGame('1_19', zone)), at + '1_19', zone);
assert.strictEqual(shownLink(inGame('1_19*', 'HAND')), at + '1_19');
assert.strictEqual(shownLink(inGame('200_39*^', 'HAND')), at + '200_39ai');
assert.strictEqual(shownLink(inGame('1_19o', 'HAND')), at + '1_19o');
assert.strictEqual(shownLink(inGame('2210_1105', 'HAND')), at + '2210_1105');

//test9: a card this player may not see arrives as a card back. No footer, in any zone.
for (const back of ['-1_1', '-1_2'])
    for (const zone of ['STACKED_FACE_DOWN', 'TOP_OF_RESERVE_DECK', 'TOP_OF_FORCE_PILE', 'TOP_OF_USED_PILE',
            'TOP_OF_FROZEN_PILE', 'SIDE_OF_TABLE_FACE_DOWN_NOT_IN_PLAY'])
        assert.strictEqual(shownLink(inGame(back, zone)), null, back + ' ' + zone);

//test10: the owner who may look at a face-down stacked card was sent its front, and sees it in the popup.
const mine = inGame('1_20', 'STACKED_FACE_DOWN');
assert.strictEqual(mine.canExamineFaceDown(), true);
assert.strictEqual(shownLink(mine), at + '1_20');

// What the page does when the server says a card on the table was turned.
function turned(c, act) {
    context.$ = () => ({each() {}});
    act(c);
    context.$ = (t) => el(t);
    return c;
}

//test11: an objective flipped during the game keeps the front's article, there and back.
const objective = inGame('7_300', 'SIDE_OF_TABLE');
turned(objective, (c) => c.flipOverCard());
assert.strictEqual(objective.bareBlueprint, '7_300_BACK');
assert.strictEqual(shownLink(objective), at + '7_300');
assert.strictEqual(shownLink(turned(objective, (c) => c.flipOverCard())), at + '7_300');

//test12: once a card shows its back, the link goes, although blueprintId still names the card.
const hidden = turned(inGame('1_7', 'TOP_OF_RESERVE_DECK'), (c) => c.turnCardOver('-1_1'));
assert.strictEqual(hidden.blueprintId, '1_7');
assert.strictEqual(shownLink(hidden), null);
assert.strictEqual(shownLink(turned(inGame('1_128', 'LOCATIONS'), (c) => c.flipOverCard())), null);
//test13: a card back turned face up gets the link of the card it turns out to be.
assert.strictEqual(shownLink(turned(inGame('-1_1', 'TOP_OF_RESERVE_DECK'), (c) => c.turnCardOver('1_21*'))), at + '1_21');

//test14: no link for the rules card, packs and boxes, or playtest cards.
for (const id of ['rules', 'Premiere Booster Pack', '(S)All Cards', '501_1'])
    assert.strictEqual(shownLink(inGame(id, 'picks')), null, id);

//test15: in a game a click on the link is left to the browser. It neither closes the popup nor chooses a card.
for (const file of ['inheritance.js', 'gameUi.js'])
    vm.runInContext(fs.readFileSync(path.join(path.dirname(cardPath), '..', file), 'utf8'), context, {filename: file});
vm.runInContext('this.GameUI = GempSwccgGameUI;', context);
function click(onLink) {
    const did = [];
    const target = {
        hasClass: () => false, data: () => null,
        closest: (s) => ({length: onLink && s === '.card-wiki-link a' ? 1 : 0})
    };
    context.$ = () => target;
    const result = context.GameUI.prototype.clickCardFunction.call({
        suspendDecisionCountdown() {}, successfulDrag: false, clickToZoomLocationDisabled: true,
        cardInfoDialog: {isOpen: () => true, mouseUp: () => did.push('closed')},
        selectionFunction: () => did.push('selected')
    }, {target, stopPropagation() {}});
    return {result, did};
}
assert.deepStrictEqual(click(true), {result: true, did: []});
assert.deepStrictEqual(click(false), {result: false, did: ['closed']});

console.log('wiki links passed');
