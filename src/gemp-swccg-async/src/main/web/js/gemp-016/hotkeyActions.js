/**
 * What the keyboard shortcuts do on each screen (hotkeys.js). Every action presses the control that is on the page, or calls
 * what a click there calls: so permissions, questions to the player and the server's checks are the same as with the mouse.
 */
class HotkeyPage {
    static shown(element) {
        return !!element && element.isConnected && (element.offsetWidth > 0 || element.offsetHeight > 0) && window.getComputedStyle(element).visibility !== "hidden";
    }

    static all(selector, root) {
        return Array.from((root || document).querySelectorAll(selector)).filter(HotkeyPage.shown);
    }

    static first(selector, root) {
        return HotkeyPage.all(selector, root)[0] || null;
    }

    /** A button that is there and can be pressed. */
    static ready(button) {
        return HotkeyPage.shown(button) && !button.disabled && !button.classList.contains("ui-state-disabled") ? button : null;
    }

    /** A window over the page: until it is closed, only what belongs to it can be done. */
    static covered(...except) {
        return HotkeyPage.all(".ui-dialog, .play-flow, .hk-overlay, [aria-modal=true]").some((e) => except.indexOf(e) < 0 && !except.some((own) => own && own.contains(e)));
    }

    static dialogOf(content) {
        return content && content.length ? content.closest(".ui-dialog")[0] || null : null;
    }

    static focus(element) {
        if (!element)
            return;
        if (element.tabIndex < 0 && !element.hasAttribute("tabindex"))
            element.setAttribute("tabindex", "-1");
        element.focus();
    }

    /** The next or previous of a list; step is 1 or -1, at the place where the focus is or was. */
    static neighbour(list, current, step, was) {
        const at = list.indexOf(current);
        if (!list.length)
            return null;
        if (at < 0)
            return was >= 0 ? list[Math.min(was, list.length - 1)] : list[step > 0 ? 0 : list.length - 1];
        return list[(at + step + list.length) % list.length];
    }

    /** A mouse click in the middle of an element. */
    static press(element) {
        const box = element.getBoundingClientRect();
        element.dispatchEvent(new MouseEvent("click", {bubbles: true, cancelable: true, view: window, button: 0, clientX: box.left + box.width / 2, clientY: box.top + box.height / 2}));
    }

    /** On the original pages the click on a card is one on the clear picture that lies over it. */
    static pressCard(ui, card) {
        ui.successfulDrag = false; // no mouse was pressed that could have dragged it
        HotkeyPage.press(card.querySelector(".actionArea, [data-do=less]") || card);
    }

    /** The card with the keyboard's focus, else the one under the mouse. */
    static card(selector) {
        const focused = document.activeElement ? document.activeElement.closest(selector) : null;
        if (HotkeyPage.shown(focused))
            return focused;
        const under = Array.from(document.querySelectorAll(":hover")).pop();
        const card = under ? under.closest(selector) : null;
        return HotkeyPage.shown(card) ? card : null;
    }

    /** Enter on a card that the shortcuts went to is a click on it, Shift+Enter its details; as on the new table. */
    static enterOnCards(press, details) {
        document.addEventListener("keydown", (e) => {
            const card = document.activeElement;
            if (e.key !== "Enter" || e.repeat || e.ctrlKey || e.altKey || e.metaKey || e.defaultPrevented || !card || !card.matches(".card.hk-card, .deckRow.hk-card"))
                return;
            e.preventDefault();
            (e.shiftKey ? details : press)(card);
        });
    }
}

class HallHotkeys {
    constructor() {
        this.selected = -1;
    }

    static free() {
        return !HotkeyPage.covered();
    }

    static tables() {
        return HotkeyPage.all("#tablesDiv table.yourTables tr, #tablesDiv table.waitingTables tr, #tablesDiv table.playingTables tr, #tablesDiv table.finishedTables tr").filter((row) => !row.querySelector("th"));
    }

    /** Goes to a table's own button (Join, Watch, ...), which Enter then presses as always. */
    go(step) {
        const rows = HallHotkeys.tables(), at = document.activeElement ? document.activeElement.closest("#tablesDiv tr") : null;
        const row = HotkeyPage.neighbour(rows, at, step, this.selected);
        if (!row)
            return;
        this.selected = rows.indexOf(row);
        HotkeyPage.focus(HotkeyPage.first("td:last-child button, td:last-child a[href]", row) || row);
    }

    actions() {
        const free = HallHotkeys.free, deck = () => document.getElementById("deckbuilder-button"), play = () => document.getElementById("open-table-button"), chat = () => document.getElementById("chatTalk");
        const search = () => document.getElementById("hall-filter-text"), unfold = () => document.querySelector(".hall-filter-toggle"); // hallLists.js
        const tables = () => free() && HallHotkeys.tables().length > 0;
        return [
            {id: "hall.deckbuilder", key: "D", label: "Open the Deckbuilder", control: deck, enabled: () => free() && !!HotkeyPage.ready(deck()), run: () => deck().click()},
            {id: "hall.play", key: "T", label: "Open Create Table", control: play, enabled: () => free() && !!HotkeyPage.ready(play()), run: () => play().click()},
            {id: "hall.filter", key: "F", label: "Search the tables", control: search, enabled: () => free() && (HotkeyPage.shown(search()) || HotkeyPage.shown(unfold())), run: () => { if (!HotkeyPage.shown(search())) unfold().click(); search().focus(); search().select(); }},
            {id: "hall.nextTable", key: "N", label: "Go to the next table", help: "Then Enter presses its button", enabled: tables, run: () => this.go(1)},
            {id: "hall.previousTable", key: "Shift+N", label: "Go to the previous table", enabled: tables, run: () => this.go(-1)},
            {id: "hall.chat", key: "C", label: "Write in the chat", control: chat, enabled: () => free() && HotkeyPage.shown(chat()), run: () => chat().focus()}
        ];
    }
}

class DeckHotkeys {
    static FOUND = "#collectionDiv .card";
    static DECK = "#deckDiv .card, #deckDiv .deckRow"; // in the list a row stands for the card
    static HAND = "#testHand .card";

    constructor(ui) {
        this.ui = ui;
        this.at = {};
        HotkeyPage.enterOnCards((card) => HotkeyPage.pressCard(ui, card), (card) => this.inspect(card));
        document.addEventListener("focusin", (e) => {
            const card = e.target.closest ? e.target.closest(DeckHotkeys.FOUND + ", " + DeckHotkeys.DECK) : null;
            if (card) this.remember(card);
        });
        document.addEventListener("keydown", (e) => this.undoKey(e));
    }

    /** Ctrl+Z, and Ctrl+Y or Ctrl+Shift+Z, as everywhere; Cmd on a Mac. In a field they belong to the text there. */
    undoKey(e) {
        const key = String(e.key).toLowerCase(), name = key === "z" ? (e.shiftKey ? "redo" : "undo") : key === "y" && !e.shiftKey ? "redo" : null;
        if (!name || !(e.ctrlKey || e.metaKey) || e.altKey || e.defaultPrevented || this.ui._joinFixState || Hotkeys.isTextField(e.target))
            return;
        e.preventDefault();
        if (this.pressing(name).enabled())
            this.button(name).click();
    }

    free() {
        return !HotkeyPage.covered();
    }

    list(selector) {
        return HotkeyPage.all(selector);
    }

    remember(card) {
        const selector = card.matches(DeckHotkeys.DECK) ? DeckHotkeys.DECK : DeckHotkeys.FOUND;
        this.current = selector;
        this.at[selector] = this.list(selector).indexOf(card);
    }

    focus(card) {
        if (!card)
            return;
        card.classList.add("hk-card");
        HotkeyPage.focus(card);
        this.remember(card);
    }

    go(step) {
        const list = this.list(this.current || DeckHotkeys.FOUND), was = this.at[this.current];
        this.focus(HotkeyPage.neighbour(list, document.activeElement, step, was === undefined ? -1 : was) || this.list(DeckHotkeys.FOUND)[0] || this.list(DeckHotkeys.DECK)[0]);
    }

    /** From the search results to the deck and back, to the card one was at. */
    change() {
        const active = document.activeElement, other = active && active.matches(DeckHotkeys.FOUND) ? DeckHotkeys.DECK : DeckHotkeys.FOUND;
        const list = this.list(other);
        this.focus(list[Math.min(this.at[other] > 0 ? this.at[other] : 0, list.length - 1)]);
    }

    card() {
        return HotkeyPage.card(DeckHotkeys.FOUND + ", " + DeckHotkeys.DECK + ", " + DeckHotkeys.HAND);
    }

    infoIsOpen() {
        return this.ui.cardInfoDialog.isOpen();
    }

    inspect(card) {
        if (this.infoIsOpen())
            this.ui.cardInfoDialog.close();
        else
            this.ui.showCardDetails($(card).data("card"));
    }

    /** The same card in the search results, or in the deck. */
    same(card, selector) {
        const id = $(card).data("card").blueprintId;
        return this.list(selector).find((e) => $(e).data("card") && $(e).data("card").blueprintId === id) || null;
    }

    /** The card whose click adds a copy: one in the search results. Packs are not cards. */
    toAdd() {
        const card = this.free() ? this.card() : null, found = !card ? null : card.matches(DeckHotkeys.DECK) ? this.same(card, "#collectionDiv .cardInCollection") : card;
        return found && found.classList.contains("cardInCollection") ? found : null;
    }

    toRemove() {
        const card = this.free() ? this.card() : null;
        return !card || card.classList.contains("cardInMaybe") ? null : card.matches(DeckHotkeys.DECK) ? card : card.classList.contains("cardInCollection") ? this.same(card, DeckHotkeys.DECK) : null;
    }

    remove() {
        const card = this.toRemove(), focused = document.activeElement === card;
        HotkeyPage.pressCard(this.ui, card);
        if (focused && !card.isConnected) {
            const list = this.list(DeckHotkeys.DECK);
            this.focus(list[Math.min(Math.max(this.at[DeckHotkeys.DECK], 0), list.length - 1)]);
        }
    }

    /** The editor in the lobby's join screen has its own buttons. */
    button(name) {
        const fix = this.ui._joinFixState;
        if (fix)
            return {save: fix.saveBut, saveAs: fix.saveAsBut, undo: fix.undoBut, redo: fix.redoBut}[name][0];
        if (name === "undo" || name === "redo")
            return this.ui[name + "But"][0];
        return name === "save" ? document.querySelector("#manageDecks button[title^='Save deck']") : null;
    }

    pressing(name) {
        return {control: () => this.button(name), enabled: () => this.free() && !!HotkeyPage.ready(this.button(name)), run: () => this.button(name).click()};
    }

    actions() {
        const search = () => document.getElementById("nameInput"), any = () => this.free() && !!(this.list(DeckHotkeys.FOUND)[0] || this.list(DeckHotkeys.DECK)[0]);
        const join = "Only in the deck editor of the lobby's join screen";
        return [
            {id: "deck.search", key: "F", label: "Search for a card", control: search, enabled: () => this.free() && HotkeyPage.shown(search()), run: () => { search().focus(); search().select(); }},
            {id: "deck.inspect", key: "I", label: "Show or close the details of a card", help: "The card you went to, or the one under the mouse", enabled: () => this.infoIsOpen() ? !HotkeyPage.covered(HotkeyPage.dialogOf(this.ui.cardInfoDialog.infoDialog)) : this.free() && !!this.card() && !!$(this.card()).data("card"), run: () => this.inspect(this.card())},
            {id: "deck.next", key: "N", label: "Go to the next card", help: "Then Enter is a click on it", enabled: any, run: () => this.go(1)},
            {id: "deck.previous", key: "Shift+N", label: "Go to the previous card", enabled: any, run: () => this.go(-1)},
            {id: "deck.change", key: "S", label: "Go from the search results to the deck and back", enabled: any, run: () => this.change()},
            {id: "deck.add", key: "", label: "Add a copy of the card", enabled: () => !!this.toAdd(), run: () => HotkeyPage.pressCard(this.ui, this.toAdd())},
            {id: "deck.remove", key: "", label: "Remove a copy of the card", enabled: () => !!this.toRemove(), run: () => this.remove()},
            Object.assign({id: "deck.save", key: "", label: "Save the deck"}, this.pressing("save")),
            Object.assign({id: "deck.saveAs", key: "", label: "Save as a new deck", help: join}, this.pressing("saveAs")),
            Object.assign({id: "deck.undo", key: "", label: "Undo", help: "Ctrl+Z does this too"}, this.pressing("undo")),
            Object.assign({id: "deck.redo", key: "", label: "Redo", help: "Ctrl+Y does this too"}, this.pressing("redo"))
        ];
    }
}

class GameHotkeys {
    static CHOICE = ".selectableCard, .selectedCard, .actionableCard, .actionableCardSilent";

    constructor(ui) {
        this.ui = ui;
        this.at = -1;
        HotkeyPage.enterOnCards((card) => { if (this.asked() && card.matches(GameHotkeys.CHOICE)) this.press(card); }, (card) => this.inspect(card));
        this.byMouse = false;
        document.addEventListener("mousedown", () => { this.byMouse = true; setTimeout(() => { this.byMouse = false; }, 0); }, true);
        document.addEventListener("focusin", (e) => this.focused(e.target));
        document.addEventListener("focusout", () => setTimeout(() => this.told(), 0));
        document.addEventListener("keydown", (e) => this.guard(e), true);
        document.addEventListener("keyup", (e) => { if (e.key === " " && this.stopped) { this.stopped = false; e.preventDefault(); } }, true);
        document.addEventListener("keydown", (e) => {
            if (this.isNew() || e.ctrlKey || e.altKey || e.metaKey)
                return;
            if (e.key === "Tab")
                this.stops();
            else if (/^Arrow/.test(e.key) && document.activeElement && document.activeElement.matches(".card.hk-card"))
                this.beside(e);
        }, true);
    }

    /** The mouse does not leave the keyboard on a card: or Space, meant as Pass, would click that card once more. */
    focused(element) {
        if (this.byMouse && element.matches && element.matches(".card, [data-card]"))
            setTimeout(() => { if (document.activeElement === element) element.blur(); }, 0);
        this.told();
    }

    /**
     * Enter and Space on a button or card are the browser's, or the table's. Here too one press is one answer: a held key
     * does not press again what comes next, and nothing is answered in the first moment of a question. On a card that is
     * chosen already, Enter goes on to Done instead of taking the card back.
     */
    guard(event) {
        const space = event.key === " ", at = event.target;
        if ((!space && event.key !== "Enter") || event.shiftKey || event.ctrlKey || event.altKey || event.metaKey || !at.closest)
            return;
        // Some browsers unfold a list with Enter. Here Enter is for OK, and does nothing at a Yes or No
        if (!space && GameHotkeys.isAnswerList(at) && this.ui.replayMode !== true && this.yesOrNo())
            event.preventDefault();
        if (Hotkeys.isTextField(at))
            return;
        const card = at.closest(GameHotkeys.CHOICE + ", #newTable [data-card].nt-can, #newTable [data-card].nt-picked");
        const answer = card || at.closest(".alertButtons button, .contextMenu a, #newTable .nt-whom button") || this.questions().some((d) => d && d.contains(at) && at.closest("button"));
        if (!answer || this.ui.pendingDecisionId == null)
            return;
        const stop = () => { event.preventDefault(); event.stopImmediatePropagation(); this.stopped = space; };
        if (event.repeat || !this.settled())
            return stop();
        if (!card || space)
            return;
        // A double press on one card is one choice; the new table may be about to draw it as chosen
        const which = card.getAttribute("data-card") || card, twice = this.picked === which && Date.now() - this.pickedAt < Hotkeys.SETTLE_MS;
        if (twice)
            return stop();
        if (!card.matches(".selectedCard, .nt-picked")) {
            this.picked = which;
            this.pickedAt = Date.now();
            return;
        }
        const keys = window.GempHotkeys.hotkeys, confirm = keys.action("game.confirm");
        if (!keys.saved.on || keys.player === null || keys.keyOf(confirm) !== "Enter" || !this.asked("game.confirm") || !this.done("Enter"))
            return;
        stop();
        this.done("Enter").click();
    }

    /**
     * On the original table the Tab key stops at the cards that can be chosen now, or else at the first card there is; from
     * there the arrow keys go to any other. On the new table every card is a stop.
     */
    stops() {
        document.querySelectorAll(".card.hk-stop").forEach((card) => { card.classList.remove("hk-stop"); card.tabIndex = -1; });
        const choices = this.choices().filter((e) => e.matches(".card"));
        (choices.length ? choices : HotkeyPage.all("#main .card").slice(0, 1)).forEach((card) => {
            this.describe(card);
            card.classList.add("hk-stop");
            card.tabIndex = 0;
        });
    }

    /** The nearest card in the direction of the arrow. */
    beside(event) {
        const from = document.activeElement, middle = (e) => { const r = e.getBoundingClientRect(); return [r.left + r.width / 2, r.top + r.height / 2]; };
        const at = middle(from), across = /Left|Right/.test(event.key), sign = /Right|Down/.test(event.key) ? 1 : -1;
        let next = null, least = Infinity;
        HotkeyPage.all(".card", from.closest(".ui-dialog") || document.getElementById("main")).forEach((card) => {
            const to = middle(card), ahead = sign * (to[across ? 0 : 1] - at[across ? 0 : 1]), aside = Math.abs(to[across ? 1 : 0] - at[across ? 1 : 0]);
            if (card !== from && ahead > 4 && ahead + 2 * aside < least) {
                least = ahead + 2 * aside;
                next = card;
            }
        });
        event.preventDefault();
        if (next) {
            this.describe(next);
            HotkeyPage.focus(next);
        }
    }

    /** What a screen reader says of a card of the original table; the title comes from the server, once for each card. */
    describe(element) {
        const card = $(element).data("card"), id = card ? String(card.bareBlueprint || card.blueprintId || "").replace(/[\^*~]/g, "") : "";
        element.classList.add("hk-card");
        element.setAttribute("role", "button");
        const say = () => {
            const known = this.facts && this.facts.get(id), picked = element.matches(".selectedCard") ? ", chosen" : element.matches(GameHotkeys.CHOICE) ? ", can be chosen" : "";
            element.setAttribute("aria-label", (known ? known.title + (known.virtual ? " (V)" : "") : /^-1_/.test(id) ? "Face-down card" : "Card") + picked);
        };
        say();
        if (typeof CardFacts === "undefined" || !id)
            return;
        this.facts = this.facts || new CardFacts(GEMP_SERVER, () => { const at = document.activeElement; if (at && at.matches(".card.hk-card")) this.describe(at); });
        this.facts.want([id]);
    }

    isNew() {
        return !!window.gameViews && window.gameViews.current !== "original";
    }

    /** The windows in which the game asks its questions. */
    questions() {
        return [HotkeyPage.dialogOf(this.ui.smallDialog), HotkeyPage.dialogOf(this.ui.cardActionDialog)];
    }

    free() {
        return !HotkeyPage.covered(...this.questions().filter(Boolean));
    }

    /**
     * Whether a question to this player is open and may be answered with a key: not for a watcher, not in a replay, not while
     * another window is open, and not in the first moment, when the press was meant for the question before it.
     */
    asked(id) {
        const ui = this.ui;
        return ui.replayMode !== true && ui.spectatorMode === false && ui.pendingDecisionId != null && this.works(id) && this.free() && this.settled();
    }

    settled() {
        return Date.now() - (this.ui.pendingDecisionAt || 0) >= Hotkeys.SETTLE_MS;
    }

    /** A sabacc table has its own keys: there an answer has one of these only when the player chose it. */
    works(id) {
        return !id || !this.ui.sabaccTable || window.GempHotkeys.hotkeys.isOwn(id);
    }

    /** A button of the question on the screen, by its id under the question or its words in a window. */
    button(id, words) {
        const under = id ? HotkeyPage.ready(HotkeyPage.first(".alertButtons #" + id)) : null;
        if (under)
            return under;
        for (const dialog of this.questions()) {
            const button = HotkeyPage.shown(dialog) ? HotkeyPage.all(".ui-dialog-buttonpane button", dialog).find((b) => words.indexOf(b.textContent.trim()) >= 0 || id === "Done" && b.getAttribute("data-answer") === "done") : null;
            if (HotkeyPage.ready(button))
                return button;
        }
        return null;
    }

    pass() {
        const done = this.button("Done", []);
        return this.button("Pass", []) || (done && /^Pass to /.test(done.textContent.trim()) ? done : null);
    }

    /** Enter is for OK and Done: not for "Pass to ...", a Yes or No, or the start of a battle. */
    done(key) {
        const done = this.button("Done", ["Done", "OK", "Bet"]) || this.only();
        if (key === "Enter")
            return done && done !== this.pass() && !this.yesOrNo() ? done : null;
        return done || (this.isNew() ? HotkeyPage.ready(HotkeyPage.first("#newTable .nt-decide button:first-child")) : null);
    }

    /** The one answer of a question that has no other ("Select OK to start game"): it stands in the window, not under it. */
    only() {
        for (const dialog of this.questions()) {
            const inside = HotkeyPage.shown(dialog) ? HotkeyPage.all(".ui-dialog-content button, .ui-dialog-content select, .ui-dialog-content .card, .ui-dialog-buttonpane button", dialog) : [];
            if (inside.length === 1 && inside[0].matches("button"))
                return HotkeyPage.ready(inside[0]);
        }
        return null;
    }

    confirmKey() {
        const keys = window.GempHotkeys.hotkeys;
        return keys.keyOf(keys.action("game.confirm"));
    }

    /** The two answers of a question that is answered with Yes or No: buttons, or a list with OK. */
    yesOrNo() {
        const dialog = this.questions()[0], is = (e, word) => e.textContent.trim() === word;
        if (!HotkeyPage.shown(dialog))
            return null;
        const all = HotkeyPage.all(".ui-dialog-content button, .ui-dialog-content option", dialog).concat(Array.from(dialog.querySelectorAll("#multipleChoiceDecision option")));
        const yes = all.find((e) => is(e, "Yes")), no = all.find((e) => is(e, "No"));
        return yes && no ? {yes: yes, no: no} : null;
    }

    say(word) {
        const answer = this.yesOrNo()[word];
        if (answer.nodeName !== "OPTION")
            return answer.click();
        answer.parentNode.value = answer.value;
        this.button("", ["OK"]).click();
    }

    /** The list of answers in a question has the focus from the start. While it is unfolded its keys are its own. */
    static isAnswerList(field) {
        if (field.id !== "multipleChoiceDecision")
            return false;
        try { return !field.matches(":open"); } catch (e) { return false; /* a browser that cannot tell */ }
    }

    /** The arrows beside a number that is asked for; they are not buttons, so the keyboard does not get to them. */
    arrow(name) {
        const dialog = this.questions()[0];
        return HotkeyPage.shown(dialog) ? HotkeyPage.first(".SpinnerControl ." + name, dialog) : null;
    }

    // ---- the keys on the buttons ----

    watch() {
        const boxes = [this.ui.alertButtons && this.ui.alertButtons[0], ...this.questions()].filter(Boolean);
        this.observer = this.observer || new MutationObserver(() => this.mark());
        this.observer.disconnect();
        boxes.forEach((box) => this.observer.observe(box, {childList: true, subtree: true}));
        // A window is filled first and opened then
        this.questions().filter(Boolean).forEach((box) => this.observer.observe(box, {childList: true, subtree: true, attributes: true, attributeFilter: ["style"]}));
        // The new table shows the question by a class of the page
        this.observer.observe(document.body, {attributes: true, attributeFilter: ["class"]});
        this.mark();
    }

    /** Marks the buttons that a key presses; which key, the page's style says (GempHotkeys.showKeys). */
    mark() {
        const ui = this.ui, boxes = [ui.alertButtons && ui.alertButtons[0], ...this.questions()].filter(Boolean);
        const shown = {};
        if (ui.replayMode !== true && ui.spectatorMode === false) {
            const both = this.yesOrNo(), own = this.confirmKey();
            Object.assign(shown, {pass: this.pass(), confirm: this.done(own), clear: this.clear(), yes: both && both.yes, no: both && both.no});
        }
        boxes.forEach((box) => box.querySelectorAll("button").forEach((button) => {
            const name = Object.keys(shown).find((n) => shown[n] === button && this.works("game." + n));
            if (name) button.setAttribute("data-hk", name);
            else button.removeAttribute("data-hk");
        }));
        this.told();
    }

    /** Where the focus is decides which key a button shows: Space and Enter press what has it. */
    told() {
        const at = document.activeElement, held = Hotkeys.isControl(at);
        const id = held && at.getAttribute("data-card"); // on the new table, which draws a card as chosen a moment later
        const picked = held && (at.matches("[data-hk=confirm], .selectedCard, .nt-picked") || (!!id && $(".card:cardId(" + id + ")").hasClass("selectedCard")));
        const turn = (name, on) => { if (document.body.classList.contains(name) !== on) document.body.classList.toggle(name, on); };
        turn("hk-held", held && !at.matches("[data-hk=pass]"));
        turn("hk-held-other", held && !picked);
    }

    clear() {
        return this.button("ClearSelection", ["Clear selection"]);
    }

    /** What can be chosen now, in the order of the page. An open menu of actions comes before the cards. */
    choices() {
        const menu = HotkeyPage.all(".contextMenu a");
        if (menu.length)
            return menu;
        for (const dialog of this.questions()) {
            const inside = HotkeyPage.shown(dialog) ? HotkeyPage.all(".ui-dialog-content button, .ui-dialog-content select, .ui-dialog-content .card", dialog).filter((e) => !e.matches(".card") || e.matches(GameHotkeys.CHOICE)) : [];
            if (inside.length)
                return inside;
        }
        if (this.isNew())
            return HotkeyPage.all("#newTable .nt-answers button, #newTable .nt-decide button, #newTable [data-card].nt-can, #newTable [data-card].nt-picked").filter((e) => !e.disabled);
        return HotkeyPage.all(".card").filter((e) => e.matches(GameHotkeys.CHOICE));
    }

    go(step) {
        if (this.question !== this.ui.pendingDecisionId) { // a new question starts at its first choice
            this.question = this.ui.pendingDecisionId;
            this.at = -1;
        }
        const list = this.choices(), next = HotkeyPage.neighbour(list, document.activeElement, step, this.at);
        if (!next)
            return;
        this.at = list.indexOf(next);
        if (next.matches(".card"))
            this.describe(next);
        HotkeyPage.focus(next);
    }

    /** The choice with the focus, unless it is chosen already: choosing it again would take it back. */
    active() {
        const at = document.activeElement;
        return this.choices().indexOf(at) >= 0 && !at.matches("select, .selectedCard, .nt-picked, [aria-pressed=true]") ? at : null;
    }

    press(element) {
        if (element.matches(".card"))
            HotkeyPage.pressCard(this.ui, element);
        else
            HotkeyPage.press(element);
        // A card with several actions opens a menu
        const menu = HotkeyPage.first(".contextMenu a");
        if (menu && !element.closest(".contextMenu"))
            menu.focus();
    }

    confirm() {
        const active = this.active();
        if (active)
            this.press(active);
        else
            this.goesOn().click();
    }

    /** OK or Done; and where a question has neither, Enter is Pass ("Choose Activate action or Pass"). Not for "Pass to ...". */
    goesOn() {
        const key = this.confirmKey();
        return this.done(key) || (key === "Enter" && !this.yesOrNo() ? this.button("Pass", []) : null);
    }

    /**
     * Space, P or Enter at a question to pass, while the hotkeys are switched off: says so, instead of doing nothing, and
     * switches them on when the player wants that.
     */
    off(name) {
        if (["Space", "P", "Enter"].indexOf(name) < 0 || this.offNote || !this.asked("game.pass") || !this.pass())
            return;
        const make = HotkeysWindow.make, keys = window.GempHotkeys.hotkeys, id = this.ui.pendingDecisionId;
        const close = () => { clearInterval(wait); note.remove(); this.offNote = null; };
        const note = this.offNote = make("div", {class: "hk-off-note", role: "status"}, "Hotkeys are switched off. ",
            make("button", {type: "button", click: () => { close(); keys.setOn(true); }}, "Switch them on"), make("button", {type: "button", "aria-label": "Close", click: close}, "\u00d7"));
        const wait = setInterval(() => { if (this.ui.pendingDecisionId !== id) close(); }, 500);
        document.body.append(note);
    }

    card() {
        return HotkeyPage.card(this.isNew() ? "#newTable [data-card]" : ".card");
    }

    info() {
        return this.ui.cardInfoDialog;
    }

    /** The details of a card, as Shift and a click show them. */
    inspect(card) {
        if (this.info().isOpen())
            this.info().close();
        else if (this.isNew() && card.hasAttribute("data-card"))
            window.gameViews.view.details(card.getAttribute("data-card"));
        else
            this.ui.displayCardInfo($(card).data("card"));
    }

    tab(name) {
        const link = document.querySelector("#bottomLeftTabs a[href='#" + name + "']");
        if (link) link.click();
    }

    log() {
        if (this.isNew()) {
            const button = document.querySelector("#newTable [data-tool=log]");
            if (button) button.click();
        }
        this.tab("chatBox");
    }

    panel() {
        const menu = this.isNew() ? document.querySelector("#newTable [data-tool=menu]") : null;
        if (menu)
            menu.click();
        else
            this.tab(HotkeyPage.shown(document.getElementById("settingsBox")) ? "chatBox" : "settingsBox");
    }

    actions() {
        const free = () => this.free();
        const tabs = () => free() && !!document.getElementById("bottomLeftTabs");
        const replay = () => free() && !!this.ui.replay;
        return [
            {id: "game.pass", key: "Space", also: "P", answers: true, label: "Pass", help: "P also works while a button or a card has the focus. Enter passes too, when there is no OK or Done", control: () => this.pass(), enabled: () => this.asked("game.pass") && !!this.pass(), run: () => this.pass().click()},
            {id: "game.confirm", key: "Enter", answers: true, label: "OK or Done", help: "On a card or button, Enter presses that first", control: () => this.done(this.confirmKey()), inField: (field, name) => name === "Enter" && GameHotkeys.isAnswerList(field),
                enabled: () => this.asked("game.confirm") && !!(this.active() || this.goesOn()), run: () => this.confirm()},
            {id: "game.log", key: "L", label: "Open the game log", help: "On the Art table it also closes it", control: () => this.isNew() ? document.querySelector("#newTable [data-tool=log]") : document.querySelector("#bottomLeftTabs a[href='#chatBox']"), enabled: tabs, run: () => this.log()},
            {id: "game.panel", key: "S", label: "Open or close the display settings", control: () => this.isNew() ? document.querySelector("#newTable [data-tool=menu]") : document.querySelector("#bottomLeftTabs a[href='#settingsBox']"), enabled: tabs, run: () => this.panel()},
            {id: "game.inspect", key: "I", label: "Show or close the details of a card", help: "The card you went to, or the one under the mouse",
                enabled: () => this.info().isOpen() ? !HotkeyPage.covered(HotkeyPage.dialogOf(this.info().infoDialog), ...this.questions().filter(Boolean)) : free() && !!this.card() && (this.isNew() || !!$(this.card()).data("card")), run: () => this.inspect(this.card())},
            {id: "game.yes", key: "Y", answers: true, label: "Answer Yes", control: () => (this.yesOrNo() || {}).yes, inField: GameHotkeys.isAnswerList, enabled: () => this.asked("game.yes") && !!this.yesOrNo(), run: () => this.say("yes")},
            {id: "game.no", key: "N", beside: "game.next", answers: true, label: "Answer No", control: () => (this.yesOrNo() || {}).no, inField: GameHotkeys.isAnswerList, enabled: () => this.asked("game.no") && !!this.yesOrNo(), run: () => this.say("no")},
            {id: "game.more", key: "ArrowUp", repeats: true, label: "A number: one more", enabled: () => this.asked("game.more") && !!this.arrow("RightButton"), run: () => this.arrow("RightButton").click()},
            {id: "game.less", key: "ArrowDown", repeats: true, label: "A number: one less", enabled: () => this.asked("game.less") && !!this.arrow("LeftButton"), run: () => this.arrow("LeftButton").click()},
            {id: "game.next", key: "N", label: "Go to the next choice", help: "Then Enter chooses it", enabled: () => free() && this.ui.spectatorMode === false && this.choices().length > 0, run: () => this.go(1)},
            {id: "game.previous", key: "Shift+N", label: "Go to the previous choice", enabled: () => free() && this.ui.spectatorMode === false && this.choices().length > 0, run: () => this.go(-1)},
            {id: "replay.play", key: "K", label: "Replay: play or pause", control: () => document.getElementById("replayButton"), enabled: replay, run: () => this.ui.replay.toggle()},
            {id: "replay.step", key: ".", label: "Replay: one event forward", control: () => document.getElementById("replayStep"), enabled: replay, run: () => this.ui.replay.stepForward()},
            {id: "replay.stepBack", key: ",", label: "Replay: one event back", control: () => document.getElementById("replayStepBack"), enabled: replay, run: () => this.ui.replay.stepBack()},
            {id: "replay.turn", key: "]", label: "Replay: the next turn", control: () => document.getElementById("replayTurn"), enabled: replay, run: () => this.ui.replay.turnForward()},
            {id: "replay.turnBack", key: "[", label: "Replay: start of this turn, or the turn before", control: () => document.getElementById("replayTurnBack"), enabled: replay, run: () => this.ui.replay.turnBack()},
            {id: "game.clear", key: "", answers: true, label: "Clear my choice", help: "Answers the game, so it has no key until you choose one", control: () => this.clear(), enabled: () => this.asked("game.clear") && !!this.clear(), run: () => this.clear().click()}
        ];
    }
}

window.GempHotkeys = {
    // A screen's class makes its actions; for the other screens only their names and keys are needed
    SCREENS: {hall: HallHotkeys, deck: DeckHotkeys, game: GameHotkeys},

    actions: function (scope, ui) {
        const all = [];
        Object.keys(this.SCREENS).forEach((name) => {
            const screen = name === scope ? new this.SCREENS[name](ui) : Object.create(this.SCREENS[name].prototype);
            if (name === "game" && name === scope)
                this.game = screen;
            screen.actions().forEach((action) => all.push(Object.assign({scope: name}, action)));
        });
        all.push({id: "all.help", scope: "all", key: "?", label: "Show the hotkeys of this screen", enabled: () => !HotkeyPage.covered(...(scope === "game" ? screenQuestions(ui) : [])), run: () => this.open("reference")});
        return all;

        function screenQuestions(game) {
            return [HotkeyPage.dialogOf(game.smallDialog), HotkeyPage.dialogOf(game.cardActionDialog)].filter(Boolean);
        }
    },

    start: function (scope, ui, comm) {
        let storage = null;
        try { storage = window.localStorage; } catch (e) { /* blocked: hotkeys work, but are not saved */ }
        const hotkeys = this.hotkeys = new Hotkeys(this.actions(scope, ui), scope, storage);
        this.window = new HotkeysWindow(hotkeys);
        this.addButton(scope, ui);
        hotkeys.changed = () => { this.showKeys(); this.window.draw(); };
        if (this.game)
            this.game.watch();
        hotkeys.whenOff = (name) => { if (this.game) this.game.off(name); };
        hotkeys.listen();
        const hint = (e) => this.hint(e.target);
        document.addEventListener("mouseover", hint);
        document.addEventListener("focusin", hint);
        if (ui && ui.guestMode)
            hotkeys.usePlayer("");
        else
            this.askPlayer(comm, 5);
    },

    /** Whose keys these are. A guest's are kept under no name; when the server does not answer it is asked again. */
    askPlayer: function (comm, tries) {
        const guest = () => this.hotkeys.usePlayer("");
        const again = () => { if (tries > 0) setTimeout(() => this.askPlayer(comm, tries - 1), 4000); };
        comm.getPlayerInfo((info) => this.hotkeys.usePlayer(info && info.name), {"0": again, "401": guest, "403": guest, "404": guest, "500": again, "502": again, "503": again, "504": again});
    },

    /** The key of a control is told where the control is pointed at or has the focus. */
    hint: function (target) {
        const hotkeys = this.hotkeys;
        if (!target || !target.closest || hotkeys.player === null)
            return;
        hotkeys.here().forEach((action) => {
            const control = action.control ? action.control() : null;
            if (!control || !control.contains(target))
                return;
            if (control.hkTitle === undefined)
                control.hkTitle = control.getAttribute("title") || "";
            const key = hotkeys.saved.on && !(action.answers && this.game && !this.game.works(action.id)) ? hotkeys.keyOf(action) : "", title = key ? (control.hkTitle ? control.hkTitle + " " : "") + "(Key: " + key + ")" : control.hkTitle;
            if ((control.getAttribute("title") || "") !== title)
                control.setAttribute("title", title);
            if (key) control.setAttribute("aria-keyshortcuts", key);
            else control.removeAttribute("aria-keyshortcuts");
        });
    },

    /** The key of Pass, Done, OK, Yes, No and Reset choice stands on the button itself, however often it is drawn. */
    showKeys: function () {
        const hotkeys = this.hotkeys;
        if (hotkeys.scope !== "game")
            return;
        if (!this.style)
            this.style = document.head.appendChild(document.createElement("style"));
        const shows = (selector, key) => selector + "::after { content: " + (key ? "'" + key.replace(/[\\'<\n]/g, (c) => "\\" + c.charCodeAt(0).toString(16) + " ") + "'" : "none") + "; }";
        const rules = hotkeys.saved.on ? ["pass", "confirm", "clear", "yes", "no"].map((name) => {
            const action = hotkeys.action("game." + name), key = hotkeys.keyOf(action), button = "[data-hk=" + name + "]";
            return !key ? "" : shows(button, key) + (key === "Space" ? "\n" + shows(".hk-held " + button, hotkeys.alsoOf(action)) : "") + (key === "Enter" ? "\n" + ".hk-held-other " + button + "::after { visibility: hidden; }" : "");
        }) : [];
        // No button may change its size: it would slip away under the mouse that presses it. A phone has no keys to show
        this.style.textContent = "@media not all and (hover: none) and (pointer: coarse) {\n" + rules.join("\n") + "\n}";
        this.game.mark();
    },

    open: function (view) {
        // Clicked before the player is known: his own keys must not be replaced by others
        if (this.hotkeys && this.hotkeys.player !== null)
            this.window.open(view || "edit");
    },

    /** The way in with the mouse: the lobby's buttons, the Deckbuilder's links, the Settings of a game. */
    addButton: function (scope, ui) {
        const button = this.button();
        if (scope === "hall") {
            button.classList.add("toolbar-button");
            $("#account-link").before(button);
            $(button).button();
        } else if (scope === "deck") {
            const fix = ui._joinFixState;
            $(fix ? fix.cancelBut.parent() : ".page-hall-links").append(button);
        } // a game adds it when it makes its settings (gameUi.js)
    },

    /** The button that opens the settings, for the places where a page keeps its own. */
    button: function (words) {
        return HotkeysWindow.make("button", {type: "button", class: "hk-open", click: (e) => { e.preventDefault(); this.open("edit"); }}, words || "Hotkeys");
    }
};
