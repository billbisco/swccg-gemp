// "Go to Wiki Page": the link is the wiki's permanent address for the card id, and nothing in it can break the HTML.
const assert = require('assert');
const fs = require('fs');
const vm = require('vm');
const [cardPath, imagePath, packPath, dialogPath] = process.argv.slice(2);

// A tiny jQuery stand-in: enough for CardInfoDialog.setFooter, and it keeps what was set.
function el(tag) {
    return {
        tag, attrs: {}, kids: [], content: '', shown: null,
        attr(a) { Object.assign(this.attrs, a); return this; },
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
//test6: no link for a card back or a card the page has no title for.
assert.strictEqual(card('-1_1', 'Hidden').hasWikiInfo(), false);
assert.strictEqual(card('1_19', null).hasWikiInfo(), false);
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
const oddLink = footer({hasWikiInfo: () => true, getWikiLink: () => odd}).footerDiv.kids[0].kids[0];
assert.strictEqual(oddLink.attrs.href, odd);
assert.strictEqual(footer(card('1_19', null)).footerDiv.shown, false);

console.log('wiki links passed');
