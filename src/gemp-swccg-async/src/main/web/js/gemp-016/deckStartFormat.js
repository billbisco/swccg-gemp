/**
 * DeckStartFormat: the format that is selected when the deck builder opens: the last one the player used there, or one
 * they chose. It is only the first choice of the format filter: it can be changed at once, and no deck is changed by it.
 * Kept on the account with the pickers' settings (PickerSettings, "deckbuilder": open, last, format).
 */
class DeckStartFormat {
    /** relayout: runs when the setting under the format is opened or closed, as the filters are then taller or shorter. */
    constructor(comm, relayout) {
        this.comm = comm;
        this.saved = PickerSettings.of(comm);
        this.select = document.getElementById("formatSelect");
        this.build(relayout);
        $(this.select).change(() => {
            if (this.applying)
                return;
            this.touched = true;
            this.keep({last: this.select.value});
        });
        this.saved.listen(() => this.show());
        // Leaving right after a change: what is not yet with the server is sent on the way out
        window.addEventListener("pagehide", () => {
            if (this.unsaved && navigator.sendBeacon)
                navigator.sendBeacon(comm.url + "/playerStats/gameSettings", new URLSearchParams(Object.assign({form: "picker", format: DeckStartFormat.STORE, options: JSON.stringify(this.values())},
                    getUrlParam("participantId") ? {participantId: getUrlParam("participantId")} : {})));
        });
    }

    values() {
        return this.saved.get(DeckStartFormat.STORE);
    }

    /** The format to open on, or null to open as always: nothing is saved yet, or the list no longer has it. */
    static wanted(values, codes) {
        const code = values.open === "chosen" ? values.format : values.last;
        return code && codes.includes(code) ? code : null;
    }

    /**
     * Selects the format once the account's settings are here, then runs load, unless selecting it has loaded the cards
     * already. A slow server does not hold up the cards: they come first and the format follows.
     */
    open(load) {
        let loaded = false;
        const first = () => { if (!loaded) { loaded = true; load(); } };
        const slow = setTimeout(first, DeckStartFormat.WAIT);
        this.saved.refresh().then(() => {
            clearTimeout(slow);
            const values = this.values(), code = this.touched ? null : DeckStartFormat.wanted(values, [...this.select.options].map((o) => o.value));
            if (code && code !== this.select.value) {
                loaded = true;
                this.applying = true;
                try { $(this.select).val(code).trigger("change"); } finally { this.applying = false; }
            }
            first();
            this.show();
            if (!this.touched && values.open === "chosen" && values.last !== this.select.value)
                this.keep({last: this.select.value});
        });
    }

    keep(changes) {
        const turn = this.unsaved = (this.turn = (this.turn || 0) + 1);
        return this.saved.change(DeckStartFormat.STORE, (values) => Object.assign(values, changes)).then((kept) => {
            if (this.unsaved === turn)
                this.unsaved = 0;
            this.note.textContent = kept ? "" : "This could not be saved. Try again later.";
        });
    }

    build(relayout) {
        const make = SearchPicker.element, row = make("tr", "startFormat"), cell = make("td", "", {colspan: "3"});
        row.append(make("td", ""), cell);
        const box = cell.appendChild(make("details", ""));
        this.summary = box.appendChild(make("summary", ""));
        const choices = box.appendChild(make("div", "", {role: "radiogroup", "aria-label": "When I open the deck builder"}));
        this.radios = {};
        [["last", "Load the last format I used"], ["chosen", "Load this format as my default:"]].forEach(([value, text]) => {
            const label = choices.appendChild(make("label", "")), radio = this.radios[value] = make("input", "", {type: "radio", name: "startFormat", value: value});
            label.append(radio, " " + text);
            radio.addEventListener("change", () => this.keep(value === "last" ? {open: "last", last: this.select.value} : {open: "chosen", format: this.chosen.value}));
        });
        this.chosen = choices.appendChild(make("select", "filterInput", {id: "startFormatSelect", "aria-label": "Default format"}));
        [...this.select.options].forEach((option) => this.chosen.add(option.cloneNode(true)));
        this.note = box.appendChild(make("div", "", {role: "status"}));
        this.select.closest("tr").after(row);
        $(this.chosen).val(this.select.value).change(() => this.keep({open: "chosen", format: this.chosen.value}));
        if (window.FormatPicker)
            FormatPicker.attach(this.chosen, this.comm);
        box.addEventListener("toggle", relayout);
        this.addClear();
        this.show();
    }

    /** One press back to every card: a format was easy to choose and hard to leave ("Anything Goes" in a list of 57). */
    addClear() {
        this.clear = SearchPicker.element("button", "formatClear", {type: "button", title: "Show the cards of every format", "aria-label": "Clear the format: show the cards of every format"});
        this.clear.textContent = "\u00d7";
        const last = this.select.closest("td").lastElementChild;
        last.after(this.clear);
        this.clear.addEventListener("click", () => {
            $(this.select).val(DeckStartFormat.EVERY).trigger("change");
            (this.select.searchPicker ? this.select.searchPicker.button : this.select).focus();   // the button that had the focus is gone
        });
        const shown = () => { this.clear.hidden = this.select.value === DeckStartFormat.EVERY; };
        $(this.select).change(shown);
        shown();
    }

    show() {
        const values = this.values(), chosen = values.open === "chosen" && !!values.format;
        this.radios.last.checked = !chosen;
        this.radios.chosen.checked = chosen;
        $(this.chosen).val(values.format || this.select.value);
        const name = [...this.select.options].filter((o) => o.value === values.format).map((o) => o.textContent)[0];
        this.summary.textContent = "Opens on: " + (chosen && name ? name : "the last format I used");
    }
}
DeckStartFormat.STORE = "deckbuilder";
DeckStartFormat.EVERY = "anything_goes";
DeckStartFormat.WAIT = 1500;
window.DeckStartFormat = DeckStartFormat;
