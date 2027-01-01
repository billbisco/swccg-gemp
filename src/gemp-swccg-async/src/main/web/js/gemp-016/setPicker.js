/**
 * SetPicker: the Set filter (#setSelect) as a SearchPicker, by era, with only the sets that have cards in the chosen
 * format. The server has the list (GET /hall/sets/json, SetCatalog.java), so a new set is here without a change.
 * A set that is chosen stays chosen when the format changes; when it has no cards there, the page says so.
 *
 * counted: function, whether the cards searched are all the cards there are, which is what the server counts.
 * relayout: runs when the message below the field comes or goes.
 */
class SetPicker {
    constructor(comm, counted, relayout) {
        this.comm = comm;
        this.counted = counted;
        this.relayout = relayout || (() => {});
        this.select = document.getElementById("setSelect");
        this.format = document.getElementById("formatSelect");
        this.lists = {};    // by format; a list is asked for once
        this.list = [];     // for the format shown, in the server's order
        this.sets = {};     // the same by value
        const row = SearchPicker.element("tr", "setNote"), cell = row.appendChild(SearchPicker.element("td", "", {colspan: "4"}));
        this.note = cell.appendChild(SearchPicker.element("div", "", {role: "status"}));
        row.hidden = true;
        this.select.closest("tr").after(row);
        this.picker = new SearchPicker(this.select, {
            title: "Choose a set",
            browse: true,
            describe: (item) => this.describe(item),
            extra: () => [{first: true, uncounted: true, value: "", label: "All", select: this.select, side: this.counted() ? SetPicker.cards(this.all) : null}],
            groups: (items) => this.eras().filter((era) => items.some((item) => item.group === era)),
            sections: (items, searching) => this.sections(items, searching),
            about: () => this.leftOut(),
            nothing: (typed) => this.notAllowed(typed),
            onOpen: () => this.picker.popup.classList.add("sp-sets")
        });
        this.picker.addClear("", "Clear the set: show the cards of every set");
        $(this.select).change(() => this.say());
        $(this.format).change(() => this.load());
        this.load();
    }

    load() {
        const code = this.format.value;
        if (this.lists[code])
            return this.show(code);
        this.comm.getSetCatalog(code, (list) => {
            this.lists[code] = list;
            if (this.format.value === code)
                this.show(code);
        }, PickerSettings.errors(() => {}));   // the list of before stays; the next change of the format asks again
    }

    show(code) {
        const chosen = this.select.value, list = this.lists[code];
        this.list = list.sets;
        this.sets = {};
        this.all = list.all;
        const groups = {}, options = [new Option("All", "")];
        list.sets.forEach((set) => {
            this.sets[set.value] = set;
            if (!groups[set.era])
                options.push(groups[set.era] = SearchPicker.element("optgroup", "", {label: set.era}));
            const option = new Option(set.name, set.value);
            option.hidden = set.count === 0;
            groups[set.era].append(option);
        });
        this.select.replaceChildren(...options);
        this.select.value = chosen;
        if (this.select.selectedIndex < 0)
            this.select.value = "";
        this.picker.draw(true);
        this.say();
    }

    /** The eras, the one that the format is about first: Virtual Original before Decipher in "Premiere - Original VS17". */
    eras() {
        const eras = [...new Set(this.list.map((set) => set.era))];
        const about = SetPicker.EVERYTHING.includes(this.format.value) ? null : eras.filter((era) => era.startsWith("Virtual") && this.whole(era).count > 0);
        return about && about.length === 1 ? about.concat(eras.filter((era) => era !== about[0])) : eras;
    }

    whole(era) {
        return this.list.find((set) => set.era === era && set.whole);
    }

    describe(item) {
        const set = this.sets[item.value];
        if (!set)
            return null;
        return {label: set.label, group: set.era, hidden: set.count === 0, whole: set.whole, uncounted: set.whole, words: SetPicker.wordsOf(set),
            side: this.counted() ? SetPicker.cards(set.count) : null, spoken: set.name,
            links: set.wiki ? [{text: "About this set on the wiki", href: FormatPicker.wikiPage(set.wiki)}] : []};
    }

    static wordsOf(set) {
        return [set.name, set.era, set.words].join(" ");
    }

    static cards(count) {
        return count == null ? "" : count === 1 ? "1 card" : count.toLocaleString("en-US") + " cards";
    }

    sections(items, searching) {
        const first = {items: searching || this.picker.group ? [] : items.filter((item) => item.first)};
        return [first].concat(this.eras().map((era) => ({heading: era, items: items.filter((item) => item.group === era)})));
    }

    formatName() {
        return this.format.options[this.format.selectedIndex].textContent;
    }

    leftOut() {
        const count = this.list.filter((set) => set.count === 0 && !set.whole && set.era !== "Other versions").length;
        return count ? count + (count === 1 ? " set that " : " sets that ") + this.formatName() + " does not allow " + (count === 1 ? "is" : "are") + " left out" : "";
    }

    /** A search that finds nothing because the set is not in this format says so. */
    notAllowed(typed) {
        const hidden = this.list.filter((set) => set.count === 0 && !set.whole).map((set) => ({label: set.label, words: SetPicker.wordsOf(set), set: set}));
        const found = SearchPicker.search(hidden, typed)[0];
        return found ? found.set.name + " is not allowed in " + this.formatName() + "." : null;
    }

    /** The chosen set has no cards in this format: said below the field, with the way out. */
    say() {
        const set = this.sets[this.select.value], row = this.note.closest("tr"), none = !!set && set.count === 0, was = row.hidden;
        this.note.textContent = none ? set.name + " has no cards in " + this.formatName() + "." : "";
        if (none) {
            const button = this.note.appendChild(SearchPicker.element("button", "", {type: "button"}));
            button.textContent = "Show all sets";
            button.addEventListener("click", () => this.picker.clear.click());
        }
        row.hidden = !none;
        if (was !== row.hidden)
            this.relayout();
    }
}
SetPicker.EVERYTHING = ["anything_goes", "all", "open"];
window.SetPicker = SetPicker;
