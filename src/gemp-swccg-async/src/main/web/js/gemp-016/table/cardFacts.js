/**
 * What each card is (category, virtual, printed Force icons), asked from the server once per card and kept
 * (swccg-guild/work#1458). Only cards the page already shows are asked about. If the answer never comes, a card is
 * drawn without those marks.
 */
class CardFacts {
    constructor(url, changed) {
        this.url = url;
        this.changed = changed;
        this.facts = {};
        this.asked = {};
        this.waiting = {};
    }

    get(blueprintId) {
        return this.facts[blueprintId] || null;
    }

    /** Asked and not answered yet: where the picture is on the card is not known, so it is not shown for that moment. */
    pending(blueprintId) {
        return this.waiting[blueprintId] === true;
    }

    want(blueprintIds) {
        const missing = blueprintIds.filter((id, i, all) => !this.asked[id] && !/^-1_/.test(id) && /^\d+_\d+/.test(id) && all.indexOf(id) === i).slice(0, 150);
        if (missing.length === 0)
            return;
        missing.forEach((id) => this.asked[id] = this.waiting[id] = true);
        const settled = () => { missing.forEach((id) => delete this.waiting[id]); this.changed(); };
        const patience = setTimeout(settled, 2000); // a slow answer must not hide pictures
        $.ajax({type: "GET", url: this.url + "/cardFacts", data: {ids: missing.join(",")}, dataType: "json", cache: true,
            success: (answer) => { clearTimeout(patience); Object.assign(this.facts, answer); settled(); },
            error: () => { clearTimeout(patience); settled(); /* not asked again: the table works without */ }});
    }
}
