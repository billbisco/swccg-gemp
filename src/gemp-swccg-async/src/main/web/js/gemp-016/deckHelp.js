/**
 * DeckHelp: the lines below a deck field when there is something to say about it: the decks are loading, could not be
 * loaded, none is legal here, or a saved deck does not fit. Each says what it is and offers the way on: try again, a
 * library deck that is legal here, or the deck builder over the form, so that the form keeps its format and options.
 *
 * It reads the DeckList (deckPicker.js) and the two selects of the field, and is drawn again when either changes.
 */
class DeckHelp {
    /**
     * place, besides the DeckPicker's: rules: function (): the format with the chosen options, for the text,
     * bot: function (): the deck is for a bot, retry: function (), options: function (): opens the game options,
     * prefer: function (), if any: the side of the deck to offer where both are allowed,
     * edit: function (deck, saved): opens the deck builder over the form, without a deck for a new one; saved(name)
     */
    constructor(picker) {
        this.picker = picker;
        this.place = picker.place;
        this.box = SearchPicker.element("div", "deck-help", {role: "status"});
        picker.mine.parentNode.appendChild(this.box);
        const later = () => { if (!this.waiting) this.waiting = setTimeout(() => { this.waiting = 0; this.draw(); }, 0); };
        this.place.list.listen(later);
        [picker.mine, picker.library].forEach((select) => {
            new MutationObserver(later).observe(select, {childList: true});
            $(select).change(later);
        });
    }

    draw() {
        const says = this.says(), key = JSON.stringify([says.state, says.lines, says.buttons.map((b) => b.text)]);
        if (key === this.drawn)
            return;
        this.drawn = key;
        const focused = this.box.contains(document.activeElement);
        this.box.textContent = "";
        this.box.className = "deck-help" + (says.state === "loading" ? " deck-help-wait" : "");
        says.lines.forEach((line) => this.box.appendChild(SearchPicker.element("p", "")).textContent = line);
        says.buttons.forEach((one) => {
            const button = this.box.appendChild(SearchPicker.element("button", "", {type: "button"}));
            button.textContent = one.text;
            button.addEventListener("click", one.run);
        });
        if (focused)
            (this.box.querySelector("button") || this.picker.picker.button).focus();
    }

    /** {state, lines, buttons: [{text, run}]} for what the field has now. */
    says() {
        const list = this.place.list, side = this.place.side(), bot = this.place.bot();
        const nothing = {state: "", lines: [], buttons: []};
        const again = {text: "Try again", run: () => this.place.retry()};
        if (list.state === "loading")
            return {state: "loading", lines: ["Loading your decks…"], buttons: []};
        if (list.state === "options")
            return {state: "options", lines: [list.message + " The decks are checked again when it is."], buttons: [{text: "Open game options", run: () => this.place.options()}]};
        if (list.state === "failed")
            return {state: "failed", lines: [list.message], buttons: list.final ? [] : [again]};
        if (list.state !== "ready")
            return nothing;

        const own = DeckHelp.decks(this.picker.mine), here = own.filter((option) => !option.hasAttribute("data-deck-size"));
        const noLibrary = "The library decks could not be loaded.";
        const saved = this.saved && list.illegal.find((deck) => deck.name === this.saved);
        if (saved)
            return {state: "saved", lines: ["“" + saved.name + "” is saved, but it is not legal in " + this.place.rules() + ": " + saved.reason], buttons: [this.fix(saved)]};
        if (here.length || (bot && (own.length || list.library !== "failed")))
            return list.library === "failed" ? {state: "library", lines: [noLibrary + " Your own decks are in the list."], buttons: [again]} : nothing;

        const sideName = {light: "Light Side ", dark: "Dark Side "}[side] || "", rules = this.place.rules();
        const illegal = list.illegal.filter((deck) => !side || deck.side === side);
        const lines = [], buttons = [];
        if (own.length)
            lines.push((own.length === 1 ? "Your " + sideName + "deck fits " : "Your " + sideName + "decks fit ") + rules + " only with another deck size. If you choose one, the deck size of this table changes with it.");
        else if (illegal.length)
            lines.push((illegal.length === 1 ? "Your " + sideName + "deck is not legal in " + rules + ". It is still saved: open the list to see why it does not fit."
                : "None of your " + illegal.length + " " + sideName + "decks is legal in " + rules + ". They are still saved: open the list to see why each does not fit."));
        else
            lines.push(sideName ? "You have no saved " + sideName + "deck." : "You have no saved decks yet.");

        const starter = DeckHelp.starter(this.picker.library, this.place.prefer && this.place.prefer()), chosen = this.picker.library.value;
        if (list.library === "failed") {
            lines.push(noLibrary);
            buttons.push(again);
        } else if (chosen)
            lines.push("“" + chosen + "” from the library is chosen. It is legal here; pick another in the list if you like.");
        else if (starter)
            buttons.push({text: "Use “" + starter.value + "” from the library", run: () => $(this.picker.library).val(starter.value).trigger("change")});
        else if (list.library === "ready")
            lines.push("The library has no " + sideName + "deck that is legal here.");
        else if (list.library === "off")
            lines.push("This event is played with the cards you got for it, so there are no library decks.");
        if (illegal.length && !own.length)
            buttons.push(this.fix(illegal.slice().sort((a, b) => b.modified - a.modified)[0]));
        buttons.push({text: "Build or import a deck", run: () => this.edit(null)});
        return {state: "none", lines: lines, buttons: buttons};
    }

    fix(deck) {
        return {text: "Edit “" + deck.name + "”", run: () => this.edit(deck)};
    }

    /** After saving, the deck is chosen when it is legal here; otherwise these lines say why it is not. */
    edit(deck) {
        this.place.edit(deck, (name) => {
            this.saved = name;
            const own = () => DeckHelp.decks(this.picker.mine).find((option) => option.value === name);
            this.place.list.once(() => {
                if (own())
                    $(this.picker.mine).val(name).trigger("change");
            });
            this.place.retry();
        });
    }

    static decks(select) {
        return [...select.options].filter((option) => option.value !== "" && !option.disabled);
    }

    /**
     * The library deck to offer: one made for beginners where there is one, never one that changes the deck size.
     * @param side "light" or "dark": of this side where there is one, also where both players may have the same
     */
    static starter(select, side) {
        const all = DeckHelp.decks(select).filter((option) => !option.hasAttribute("data-deck-size")), ofSide = all.filter((option) => option.getAttribute("data-side") === side);
        const decks = side && ofSide.length ? ofSide : all;
        return decks.find((option) => /beginner|starter|intro|precon/i.test(option.value)) || decks.find((option) => /^P-ANH \(/.test(option.value)) || decks[0] || null;
    }

    /** What to do for each way a request for decks can fail; run gets the words for the player and whether trying again is no use. */
    static failures(run, closed) {
        const kept = " Your saved decks are not affected.";
        const say = (text, final) => () => run(text + kept, !!final);
        const server = say("The server could not list the decks.");
        return {"0": say("The decks could not be loaded: no connection to the server."), "400": say("The server did not accept these settings, so no decks are listed."),
            "401": say("You are signed out, so your decks can't be loaded. Sign in again.", true), "403": say("The server did not allow this."),
            "404": say(closed || "This format or event is not there any more.", !!closed), "500": server, "502": server, "503": server, "504": server};
    }
}
window.DeckHelp = DeckHelp;
