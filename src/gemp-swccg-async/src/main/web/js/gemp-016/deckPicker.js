/**
 * DeckPicker: the SearchPicker for decks. One list has the player's own decks that are legal here first (by their tags),
 * then the other own decks with the reason why they are not, then the library decks. It stands in for the pair of fields
 * "Your Deck" and "Library Deck", which stay as the form's fields. The last deck used is remembered for every format on
 * the account and is chosen again.
 */
class DeckPicker {
    /**
     * place: {list: DeckList, format: function (): the format's name for the headings, key: function (): what the last
     * deck is remembered under, e.g. "open" or "open light", side: function (): "light", "dark" or null for both}
     */
    constructor(mine, library, comm, place) {
        this.mine = $(mine)[0];
        this.library = $(library)[0];
        this.place = Object.assign({list: new DeckList(), format: () => null, key: () => null, side: () => null}, place);
        this.saved = PickerSettings.of(comm);
        this.picker = new SearchPicker(this.mine, {
            title: "Choose a deck", also: this.library, keepOrder: true, empty: "You have no decks yet.",
            describe: (item) => this.describe(item),
            extra: () => this.others(),
            sections: (items, searching) => this.sections(items, searching),
            onPick: (value, item) => this.remember((item.select === this.library ? "library:" : "mine:") + value)
        });
        this.library.parentNode.classList.add("sp-merged");
        this.saved.listen(() => this.useLast());
    }

    describe(item) {
        const own = item.select === this.mine, about = own ? this.place.list.decks[item.value] || {} : {};
        const side = about.side || item.option.getAttribute("data-side"), size = item.option.getAttribute("data-deck-size");
        return Object.assign(DeckPicker.row(item.option.textContent.replace(/^(Sample: )?\[(DARK|LIGHT|UNKNOWN)\] /, "").replace(/ \(\d+ cards\)$/, ""), side, about, size), {kind: own ? "legal" : "library"});
    }

    static row(name, side, about, size) {
        const sideName = {dark: "Dark Side", light: "Light Side"}[side] || "";
        const saved = about.modified ? "saved " + new Date(about.modified).toLocaleDateString(undefined, {day: "numeric", month: "short", year: "numeric"}) : "";
        return {label: name, tags: about.tags || [], words: sideName + " " + (about.tags || []).join(" "),
            note: about.reason || [sideName, size ? size + " cards" : "", saved].concat(about.tags || []).filter(Boolean).join(" · ")};
    }

    others() {
        const side = this.place.side();
        return this.place.list.illegal.filter((deck) => !side || deck.side === side)
            .map((deck) => Object.assign({value: deck.name, kind: "other", disabled: true}, DeckPicker.row(deck.name, deck.side, deck)));
    }

    sections(items, searching) {
        const of = (kind) => items.filter((item) => item.kind === kind);
        const format = this.place.format(), legal = of("legal"), heading = format ? "Legal in " + format : "Your decks";
        const tags = [...new Set(legal.flatMap((item) => item.tags))].sort((a, b) => a.localeCompare(b));
        const groups = searching || !tags.length ? [{heading: heading, items: legal}]
            : tags.map((tag) => ({heading: heading + ": " + tag, items: legal.filter((item) => item.tags.includes(tag))}))
                .concat({heading: heading + ": no tag", items: legal.filter((item) => !item.tags.length)});
        return groups.concat({heading: "Other decks, not legal" + (format ? " in " + format : " here"), items: of("other")}, {heading: "Library decks", items: of("library")});
    }

    remember(deck) {
        const key = this.place.key();
        if (!key)
            return;
        this.usedFor = key;
        this.saved.change("decks", (values) => {
            delete values[key];     // so that the newest is the last
            values[key] = deck;
            Object.keys(values).slice(0, -DeckPicker.REMEMBERED).forEach((old) => delete values[old]);
            return values;
        });
    }

    /** Chooses the deck last used in this format, once when the format is chosen. Call it when the lists are filled. */
    useLast() {
        const key = this.place.key();
        if (!key || !this.saved.loaded || this.usedFor === key || !this.picker.button.offsetParent || !this.filled())
            return;
        this.usedFor = key;
        const [, from, name] = /^(mine|library):(.*)$/.exec(this.saved.get("decks")[key] || "") || [];
        const select = from === "library" ? this.library : this.mine;
        const item = name && this.picker.items().find((one) => one.select === select && one.value === name);
        // a deck of another size would change the form's deck size: that is left to the player
        if (!item || item.option.hasAttribute("data-deck-size") || this.picker.isChosen(item))
            return;
        select.value = name;
        $(select).trigger("change");
    }

    filled() {
        return this.place.list.complete;
    }

    /** The form was opened again: the last deck may be chosen again. */
    reset() {
        this.usedFor = null;
    }
}
DeckPicker.REMEMBERED = 40;

/** What the server said about the player's own decks for one form: GET /deck/list with withIllegal. */
class DeckList {
    constructor() {
        this.clear();
    }

    clear() {
        this.decks = {};
        this.illegal = [];
        this.complete = false;
    }

    /** Reads the list, and takes the decks that can't be played here out of it: the form's fields have only the others. */
    take(xml) {
        this.clear();
        [["darkDeck", "dark"], ["lightDeck", "light"], ["otherDeck", "other"]].forEach(([tag, side]) => {
            [...xml.getElementsByTagName(tag)].forEach((element) => {
                const deck = {name: element.textContent, side: side, tags: DeckList.tags(element.getAttribute("tags")),
                    modified: Number(element.getAttribute("modified")) || 0, reason: element.getAttribute("reason")};
                if (deck.reason) {
                    this.illegal.push(deck);
                    element.parentNode.removeChild(element);
                } else {
                    this.decks[deck.name] = deck;
                }
            });
        });
    }

    static tags(text) {
        return text ? text.split(",") : [];
    }
}
window.DeckPicker = DeckPicker;
window.DeckList = DeckList;
