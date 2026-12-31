/**
 * Which table is on the screen, and switching between them during a game (swccg-guild/work#1458).
 *
 * The original (called Classic on the page) always runs, visible or not: it holds the game and asks the questions. The
 * new table watches it and draws on top. So switching changes only what is shown, a view added later is one more entry
 * in LIST, and if the new table fails the player is back on the classic one at once.
 *
 * With more than two players the classic table needs ui.classicSeats (#1806), which gives everybody a place. Without it,
 * or when it reports a failure with classicFailed(), such a game is shown in the new table.
 *
 * Nobody's screen changes unasked: a choice is kept apart for games for two and for bigger ones (BigGames.savedTable).
 */
class GameViews {
    static LIST = [{id: "original", label: "Classic"}, {id: "new", label: "Art"}];

    constructor(ui, url) {
        this.ui = ui;
        this.current = "original";
        this.pending = null;
        this.big = false;       // more than two players
        this.broken = {};       // views that failed in this game
        const media = (query) => window.matchMedia ? window.matchMedia(query) : {matches: false};
        const phone = media("(max-width: 700px)");
        // A tablet held upright: no room for the chat beside the table, but height for the hand below the question
        const tall = media("(pointer: coarse) and (min-width: 701px) and (max-width: 1099px) and (min-height: 480px)");
        this.settings = new DisplaySettings(GameViews.storage(), false);
        const shape = () => {
            // A phone held sideways is wider, and still a phone
            this.settings.phone = phone.matches || typeof PhoneScreen !== "undefined" && PhoneScreen.is();
            this.settings.tall = tall.matches;
        };
        shape();
        [phone, tall].forEach((m) => { if (m.addEventListener) m.addEventListener("change", () => { shape(); this.lookChanged(); }); });
        const still = window.matchMedia ? window.matchMedia("(prefers-reduced-motion: reduce)") : {};
        if (still.addEventListener)
            still.addEventListener("change", () => this.lookChanged());
        SimpleGraphics.install($.fx);
        this.view = new TableView(ui, new CardFacts(url, () => this.changed()), this.settings, {
            views: () => GameViews.LIST.filter((v) => this.works(v.id)), use: (id) => this.use(id), redraw: () => this.changed(), look: () => this.lookChanged(), hall: () => this.ui.leaveTable(), again: () => this.ui.playAgain(), watchFrom: (id) => { this.ui.watchFrom = id; this.changed(); }, pickPlayer: (id) => this.pickPlayer(id), answerAt: (index) => this.answerAt(index), moveCard: (id, target, after) => this.moveCard(id, target, after)
        });
        $("#main").before(this.view.root.hide());
        this.observer = new MutationObserver((changes) => { GameViews.keepAnimationsVisible(changes); this.changed(); });
        window.addEventListener("resize", () => { this.changed(); this.askLarger(); this.keepField(); });
        this.addSwitch();
        this.lookChanged();
        this.show(this.wanted(), true);
    }

    static storage() {
        try { return window.localStorage; } catch (e) { return {getItem: () => null, setItem: () => {}}; }
    }

    /** What the address asks for, else this player's own choice for games of this size, else the usual table. */
    wanted() {
        const asked = getUrlParam("view") === "classic" ? "original" : getUrlParam("view");
        const id = GameViews.LIST.some((v) => v.id === asked) ? asked : BigGames.savedTable(this.big, GameViews.storage());
        return this.works(id) ? id : GameViews.other(id);
    }

    static other(id) {
        return id === "new" ? "original" : "new";
    }

    /** Whether this table can show this game. */
    works(id) {
        return !this.broken[id] && (id !== "original" || !this.big || !!this.ui.classicSeats);
    }

    /** The choice in the settings, and a button beside the chat's tabs that goes straight to the other table. */
    addSwitch() {
        $("#settingsBox").prepend("<div class='tableViewSwitch'><label for='tableView'>Table: </label><select id='tableView'>" + GameViews.LIST.map((v) => "<option value='" + v.id + "'>" + v.label + "</option>").join("") + "</select></div>");
        $("#settingsBox").delegate("select", "change", () => this.changed()); // background and foil
        $("#settingsBox .tableViewSwitch").after("<div><input type='checkbox' id='simpleGraphics'><label for='simpleGraphics' title='Cards jump to their place, foil does not shimmer, no soft shadows. For slow devices.'>Simple graphics (no movement)</label></div>");
        this.simple = $("#simpleGraphics").change(() => { this.settings.toggle("simple"); this.lookChanged(); });
        this.select = $("#tableView");
        this.select.change(() => this.use(this.select.val()));
        this.button = $("<button type='button' id='tableViewButton'></button>").click(() => this.use(GameViews.other(this.current)));
        $("<li class='tableViewTab'></li>").append(this.button).insertBefore("#auto-zoom-li");
    }

    /** Simple graphics are for both tables. */
    lookChanged() {
        SimpleGraphics.use(this.settings.get("simple"));
        this.simple.prop("checked", SimpleGraphics.on);
        this.changed();
    }

    /** The switch says which table is shown, and is there only while there are two to choose from. */
    showSwitch() {
        const both = GameViews.LIST.every((v) => this.works(v.id));
        const other = GameViews.LIST.find((v) => v.id !== this.current);
        this.select.val(this.current).closest(".tableViewSwitch").toggle(both);
        this.button.text(other.label + " table").attr("title", "Show the game on the " + other.label.toLowerCase() + " table. You can change back at any time.")
            .parent().toggle(both);
    }

    /** Some browsers make the page lower for the keyboard: the field one writes in stays in sight. */
    keepField() {
        setTimeout(() => {
            const field = document.activeElement;
            if (field && /^(INPUT|TEXTAREA|SELECT)$/.test(field.tagName) && $(field).closest("#bottomLeftTabs").length)
                field.scrollIntoView({block: "nearest", inline: "nearest"});
        }, 80);
    }

    /** A phone held sideways leaves the Classic table no room for the locations: a line says so and leads to the New one. */
    askLarger() {
        const small = this.current === "original" && !this.classicAnyway && this.works("new") && PhoneScreen.is() && window.innerHeight < 500;
        if (!small)
            return $("#classicTooSmall").remove();
        if ($("#classicTooSmall").length)
            return;
        $("<div id='classicTooSmall' role='status'><span>Classic needs a larger screen</span><button type='button'>New table</button><button type='button' aria-label='Close'>\u00d7</button></div>").appendTo("body")
            .find("button").first().click(() => this.use("new")).end().last().click(() => { this.classicAnyway = true; this.askLarger(); });
    }

    /** Answers "which player" through the original's own dialog, as if the player had chosen there. */
    pickPlayer(id) {
        this.answer(TableModel.playerAnswers(this.ui).find((a) => a.player === id));
    }

    /** Gives the answer with this place in the list of the original's dialog. */
    answerAt(index) {
        this.answer(TableModel.playerAnswers(this.ui)[index]);
    }

    answer(answer) {
        if (!answer || this.ui.replayMode)
            return;
        if (answer.element.tagName === "OPTION") {
            answer.element.parentNode.value = answer.element.value;
            this.ui.smallDialog.closest(".ui-dialog").find(".ui-dialog-buttonpane button").first().click();
        } else
            $(answer.element).click();
    }

    /** Where the new table shows this card, or null while the original is the one on the screen. */
    boxOf(cardId) {
        const element = this.current === "new" ? this.view.find("data-card", String(cardId)) : null;
        return element && element.offsetWidth ? element.getBoundingClientRect() : null;
    }

    /** Puts a card before or after another one of the same group, as dragging does on the original table. */
    moveCard(id, targetId, after) {
        const card = this.view.cardOf(id), target = this.view.cardOf(targetId);
        if (card && target && card.card.zone === target.card.zone && card.card.owner === target.card.owner) {
            target.element[after ? "after" : "before"](card.element);
            this.draw();
        }
    }

    /** The original tells how many players there are, at the start and after every revert. */
    seatsKnown(count) {
        if (this.big === count > 2)
            return this.showSwitch();
        this.big = count > 2;
        this.show(this.wanted(), true);
    }

    /** A big game's cards on the classic table are not placed while the new one covers them: that would cost time for nothing. */
    hidesTable() {
        return this.big && this.current === "new";
    }

    /** Whether this card of the classic table is hidden because the new table is shown. */
    covers(card) {
        return this.current === "new" && card.parentNode != null && card.parentNode.id === "main" && !card.classList.contains("nt-animation");
    }

    /** The player's own choice: shown and remembered. */
    use(id) {
        if (!this.works(id))
            return this.showSwitch();
        this.show(id);
        BigGames.saveTable(this.big, id, GameViews.storage());
    }

    show(id, starting) {
        const unplaced = this.hidesTable();
        this.current = id;
        if (typeof PhoneScreen !== "undefined") PhoneScreen.fit(id);
        this.showSwitch();
        $("body").toggleClass("new-table", id === "new").toggleClass("nt-unplaced", this.hidesTable());
        this.observer.disconnect();
        if (id === "new") {
            this.view.root.show();
            this.observer.observe($("#main")[0], {childList: true, subtree: true, attributes: true, attributeFilter: ["class", "style", "src"], characterData: true});
            // Its dialogs stand outside #main; opening and closing one changes its style
            if (this.ui.smallDialog)
                this.ui.smallDialog.closest(".ui-dialog").addClass("nt-box");
            if (this.ui.smallDialog)
                this.observer.observe(this.ui.smallDialog.closest(".ui-dialog")[0], {attributes: true, attributeFilter: ["style"]});
            this.changed();
        } else {
            this.view.root.hide();
            if (this.ui.cardInfoDialog && this.ui.cardInfoDialog.stacked) this.ui.cardInfoDialog.stack(false);
            this.view.html = null;
            if (!starting || unplaced) this.ui.layoutUI(true);
        }
        this.askLarger();
    }

    /** The classic table of a big game reports that it cannot go on: the new one takes over, if it still works. */
    classicFailed(error) {
        if (window.console && console.error) console.error("The classic table failed; the new one is shown", error);
        this.failed("original", "The classic table had a problem, so this is the Art table. Your game is not affected.");
    }

    /** Shows the other table for now; what the player chose stays saved for the next game. */
    failed(id, message) {
        this.broken[id] = true;
        const other = GameViews.other(id), helps = this.works(other);
        if (this.current !== id)
            return this.showSwitch();
        if (helps)
            this.show(other);
        if (this.ui.chatBox)
            this.ui.chatBox.appendMessage(helps ? message : "This table had a problem. Your game is not affected: reload the page to go on.", "warningMessage");
    }

    // The original's big "card played" pictures are cards too; they stay visible over the new table.
    static keepAnimationsVisible(changes) {
        changes.forEach((change) => (change.addedNodes || []).forEach((node) => {
            const card = node.nodeType === 1 && node.classList.contains("card") ? $(node).data("card") : null;
            if (card && (card.zone === "ANIMATION" || card.zone === "DESTINY_ANIMATION"))
                node.classList.add("nt-animation");
        }));
    }

    changed() {
        if (this.current !== "new" || this.pending != null)
            return;
        this.pending = setTimeout(() => { this.pending = null; this.draw(); }, 60);
    }

    /** With two players nobody says who is asked. Between two of my own questions there is a moment without one; it is not shown. */
    waitABit(model) {
        if (!model.waits || !model.waits[0].guess) {
            this.waitsSince = null;
            return;
        }
        if (!this.waitsSince) {
            this.waitsSince = Date.now();
            setTimeout(() => this.changed(), 1000);
        }
        if (Date.now() - this.waitsSince < 1000) {
            model.waits = null;
            model.players.forEach((p) => p.choosing = null);
        }
    }

    draw() {
        if (this.current !== "new" || !this.ui.gameUiInitialized || this.ui.replaySeeking)
            return;
        try {
            const alertBox = this.ui.alertBox;
            if (alertBox && !alertBox.hasClass("nt-question")) alertBox.addClass("nt-question");
            const model = TableModel.read(this.ui);
            if (this.ui.smallDialog)
                this.ui.smallDialog.closest(".ui-dialog").addClass("nt-box").toggleClass("nt-choice", model.choice != null || model.battleChoice != null);
            this.waitABit(model);
            this.view.draw(model);
        } catch (e) {
            if (window.console && console.error) console.error("The new table failed; the classic one is shown", e);
            this.failed("new", "The Art table had a problem, so this is the classic table. Your game is not affected.");
        }
    }
}
