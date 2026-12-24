/**
 * Which table is on the screen, and switching between them during a game (swccg-guild/work#1458).
 *
 * The original always runs, visible or not: it holds the game and asks the questions. The new table watches it and
 * draws on top. So switching changes only what is shown, a view added later is one more entry in LIST, and if the new
 * table fails the player is back on the original at once.
 *
 * The original has places for two players only. With more, the new table is the only view (#25).
 */
class GameViews {
    static LIST = [{id: "original", label: "Original"}, {id: "new", label: "New (prototype)"}];
    static STORE = "gempTableView";

    constructor(ui, url) {
        this.ui = ui;
        this.current = "original";
        this.pending = null;
        this.onlyNew = false;
        const phone = window.matchMedia ? window.matchMedia("(max-width: 700px)") : {matches: false};
        this.settings = new DisplaySettings(GameViews.storage(), phone.matches);
        if (phone.addEventListener)
            phone.addEventListener("change", (e) => { this.settings.phone = e.matches; this.changed(); });
        this.view = new TableView(ui, new CardFacts(url, () => this.changed()), this.settings, {
            views: () => GameViews.LIST.filter((v) => !this.onlyNew || v.id === "new"), use: (id) => this.use(id), redraw: () => this.changed(), hall: () => { window.location.href = GEMP_UI_ROOT + "hall.html"; }, again: () => this.ui.playAgain(), watchFrom: (id) => { this.ui.watchFrom = id; this.changed(); }, pickPlayer: (id) => this.pickPlayer(id), answerAt: (index) => this.answerAt(index), moveCard: (id, target, after) => this.moveCard(id, target, after)
        });
        $("#main").before(this.view.root.hide());
        this.observer = new MutationObserver((changes) => { GameViews.keepAnimationsVisible(changes); this.changed(); });
        window.addEventListener("resize", () => this.changed());
        if (!GameViews.offered())
            return;
        this.addSwitch();
        this.use(GameViews.wanted(), true);
        if (getUrlParam("view") === "new")
            this.remember("new");
    }

    static storage() {
        try { return window.localStorage; } catch (e) { return {getItem: () => null, setItem: () => {}}; }
    }

    /** While it is a prototype, the live site offers it only to someone who opened it with ?view=new. */
    static offered() {
        let used = false;
        try { used = GameViews.storage().getItem(GameViews.STORE) !== null; } catch (e) { /* not used */ }
        return window.location.hostname !== "swccg.com" || getUrlParam("view") === "new" || used;
    }

    static wanted() {
        const asked = getUrlParam("view");
        const known = (id) => GameViews.LIST.some((v) => v.id === id);
        if (known(asked)) return asked;
        let saved = null;
        try { saved = GameViews.storage().getItem(GameViews.STORE); } catch (e) { /* the original */ }
        return known(saved) ? saved : "original";
    }

    addSwitch() {
        const box = $("#settingsBox").length ? $("#settingsBox") : null;
        const html = $("<div class='tableViewSwitch'><label for='tableView'>Table: </label><select id='tableView'>" + GameViews.LIST.map((v) => "<option value='" + v.id + "'>" + v.label + "</option>").join("") + "</select></div>");
        if (box) box.prepend(html);
        else $("#main").before(html.addClass("tableViewCorner")); // replays have no settings tab
        if (box) box.delegate("select", "change", () => this.changed()); // background and foil
        this.select = $("#tableView");
        this.select.change(() => this.use(this.select.val()));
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
        if (count <= 2 || this.onlyNew)
            return;
        this.onlyNew = true;
        if (this.select)
            this.select.closest(".tableViewSwitch").hide();
        this.use("new", true);
    }

    /** The original's table cannot be switched to in this game. */
    hidesTable() {
        return this.onlyNew && this.current === "new";
    }

    use(id, starting) {
        this.current = id;
        if (this.select)
            this.select.val(id);
        $("body").toggleClass("new-table", id === "new").toggleClass("nt-only", this.hidesTable());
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
            if (!starting) this.ui.layoutUI(true);
        }
        if (!starting)
            this.remember(id);
    }

    remember(id) {
        try { GameViews.storage().setItem(GameViews.STORE, id); } catch (e) { /* this page only */ }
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
        if (this.current !== "new" || !this.ui.gameUiInitialized)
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
            if (window.console && console.error) console.error("The new table failed; back to the original", e);
            this.use("original");
            if (this.ui.chatBox)
                this.ui.chatBox.appendMessage("The new table had a problem, so this is the original table. Your game is not affected."
                    + (this.onlyNew ? " It has places for two players only: reload the page to get the new table back." : ""), "warningMessage");
        }
    }
}
