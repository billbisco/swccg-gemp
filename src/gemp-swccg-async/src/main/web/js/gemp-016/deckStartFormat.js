/**
 * DeckStartFormat: the format that is selected in the deck builder: the last one the player used there, and with a deck
 * that is opened the one it was last saved with, or the one a deck of the wiki or of an event was played in. There is
 * nothing to set: another format can be chosen at any time, and no deck is changed by it.
 * Kept on the account with the pickers' settings (PickerSettings): "deckbuilder" has last, "deckformats" a format for each deck.
 */
class DeckStartFormat {
    constructor(comm) {
        this.comm = comm;
        this.saved = PickerSettings.of(comm);
        this.select = document.getElementById("formatSelect");
        // "Anything Goes" was hard to find again in a list of 57
        if (this.select.searchPicker)
            this.select.searchPicker.addClear("anything_goes", "Clear the format: show the cards of every format");
        $(this.select).change(() => {
            if (this.applying)
                return;
            this.touched = true;
            this.keep();
        });
        // Leaving right after a change: what is not yet with the server is sent on the way out
        window.addEventListener("pagehide", () => {
            if (this.unsaved && navigator.sendBeacon)
                navigator.sendBeacon(comm.url + "/playerStats/gameSettings", new URLSearchParams(Object.assign({form: "picker", format: DeckStartFormat.STORE, options: JSON.stringify({last: this.select.value})},
                    getUrlParam("participantId") ? {participantId: getUrlParam("participantId")} : {})));
        });
    }

    codes() {
        return [...this.select.options].map((option) => option.value);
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
            if (this.early)   // a deck was opened before the settings were here
                this.deck(...this.early);
            const last = this.saved.get(DeckStartFormat.STORE).last;
            if (!this.touched && this.choose(last, true))
                loaded = true;
            this.ready = true;
            first();
        });
    }

    /** Selects a format as a player does; quietly: it is the one that is kept already. False when nothing changes. */
    choose(code, quietly) {
        if (!code || code === this.select.value || !this.codes().includes(code))
            return false;
        this.applying = !!quietly;
        try { $(this.select).val(code).trigger("change"); } finally { this.applying = false; }
        return true;
    }

    keep() {
        const turn = this.unsaved = (this.turn = (this.turn || 0) + 1), last = this.select.value;
        return this.saved.change(DeckStartFormat.STORE, () => ({last: last})).then(() => {
            if (this.unsaved === turn)
                this.unsaved = 0;
        });
    }

    /** A deck was opened: its format, by name when the deck says one. True when that has loaded the cards. */
    deck(name, format) {
        if (!this.ready)
            this.early = [name, format];
        const named = format && [...this.select.options].find((option) => option.textContent === format);
        return this.choose(named ? named.value : name && this.formats()[name]);
    }

    formats() {
        return this.saved.get(DeckStartFormat.DECKS);
    }

    /** A deck was saved: the format that is selected now goes with it. */
    deckSaved(name) {
        if (this.formats()[name] !== this.select.value)
            this.change((decks) => decks[name] = this.select.value, name);
    }

    renamed(from, to) {
        const format = this.formats()[from];
        if (format)
            this.change((decks) => { delete decks[from]; decks[to] = format; }, to);
    }

    change(fn, newest) {
        return this.saved.change(DeckStartFormat.DECKS, (decks) => {
            delete decks[newest];   // the newest stand last: the server drops the first when there are too many
            fn(decks);
            return Object.fromEntries(Object.entries(decks).slice(-DeckStartFormat.MOST));
        });
    }
}
DeckStartFormat.STORE = "deckbuilder";
DeckStartFormat.DECKS = "deckformats";
DeckStartFormat.MOST = 100;
DeckStartFormat.WAIT = 1500;
window.DeckStartFormat = DeckStartFormat;
