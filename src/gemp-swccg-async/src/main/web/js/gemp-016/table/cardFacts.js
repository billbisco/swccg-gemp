/**
 * What each card is (category, virtual, printed Force icons), asked from the server once per card and kept
 * (swccg-guild/work#1458). Only cards the page already shows are asked about. Until the answer comes, or if it never
 * does, a card is drawn without those marks.
 */
class CardFacts {
    constructor(url, changed) {
        this.url = url;
        this.changed = changed;
        this.facts = {};
        this.asked = {};
    }

    get(blueprintId) {
        return this.facts[blueprintId] || null;
    }

    want(blueprintIds) {
        const missing = blueprintIds.filter((id, i, all) => !this.asked[id] && !/^-1_/.test(id) && /^\d+_\d+/.test(id) && all.indexOf(id) === i).slice(0, 150);
        if (missing.length === 0)
            return;
        missing.forEach((id) => this.asked[id] = true);
        $.ajax({type: "GET", url: this.url + "/cardFacts", data: {ids: missing.join(",")}, dataType: "json", cache: true,
            success: (answer) => { Object.assign(this.facts, answer); this.changed(); },
            error: () => { /* not asked again: the table works without */ }});
    }
}
