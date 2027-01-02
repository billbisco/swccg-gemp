/**
 * Which table is on the screen, and switching between them during a game (ticket 1458).
 *
 * The original (called Classic on the page) always runs, visible or not: it holds the game and asks the questions. The
 * new table watches it and draws on top. So switching changes only what is shown, a view added later is one more entry
 * in LIST, and if one fails another is shown at once. The 3D table (ticket 1905) is the Art table with another middle; its files
 * are loaded when it is first asked for.
 *
 * With more than two players the classic table needs ui.classicSeats (#1806), which gives everybody a place. Without it,
 * or when it reports a failure with classicFailed(), such a game is shown in the new table.
 *
 * Nobody's screen changes unasked: a choice is kept apart for games for two and for bigger ones (BigGames.savedTable).
 */
class GameViews {
    static LIST = [{id: "original", label: "Classic"}, {id: "new", label: "Art"}, {id: "3d", label: "3D"}];
    // Loaded when the 3D table is first shown, and only then (ticket 1905)
    static FILES_3D = {style: "css/gemp-001/table3d.css", scripts: ["js/gemp-016/table/table3dLayout.js", "js/gemp-016/table/roomPicker.js", "js/gemp-016/table/table3dView.js"], scene: "js/gemp-016/table/table3dScene.js"};

    constructor(ui, url) {
        this.ui = ui;
        this.current = "original";
        this.pending = null;
        this.big = false;       // more than two players
        this.broken = {};       // views that failed in this game
        const phone = window.matchMedia ? window.matchMedia("(max-width: 700px)") : {matches: false};
        // A phone held sideways is wider, and still a phone
        const small = () => phone.matches || typeof PhoneScreen !== "undefined" && PhoneScreen.is();
        this.settings = new DisplaySettings(GameViews.storage(), small());
        if (phone.addEventListener)
            phone.addEventListener("change", () => { this.settings.phone = small(); this.lookChanged(); });
        const still = window.matchMedia ? window.matchMedia("(prefers-reduced-motion: reduce)") : {};
        if (still.addEventListener)
            still.addEventListener("change", () => this.lookChanged());
        SimpleGraphics.install($.fx);
        this.facts = new CardFacts(url, () => this.changed());
        this.actions = {
            current: () => this.current, views: () => GameViews.LIST.filter((v) => this.works(v.id)), use: (id) => this.use(id), redraw: () => this.changed(), look: () => this.lookChanged(), hall: () => this.ui.leaveTable(), again: () => this.ui.playAgain(), watchFrom: (id) => { this.ui.watchFrom = id; this.changed(); }, pickPlayer: (id) => this.pickPlayer(id), answerAt: (index) => this.answerAt(index), moveCard: (id, target, after) => this.moveCard(id, target, after)
        };
        this.art = new TableView(ui, this.facts, this.settings, this.actions);
        this.solid = null; // the 3D table, once it was asked for
        $("#main").before(this.art.root.hide());
        this.observer = new MutationObserver((changes) => { GameViews.keepAnimationsVisible(changes); this.changed(); });
        window.addEventListener("resize", () => this.changed());
        this.addSwitch();
        this.lookChanged();
        this.show(this.wanted(), true);
    }

    /** The table that is drawn over the original one now. */
    get view() {
        return this.current === "3d" && this.solid ? this.solid : this.art;
    }

    /** Shows destiny draws on that table. */
    get destiny() {
        return this.view.destiny;
    }

    /** The log named who won. Their victory scene, if they wear one (#2018), is loaded now and plays once; it covers the table and nothing else. */
    won(message) {
        const names = / (is the winner|are the winners) due to: /.test(message || "") ? message.split(/ (?:is the winner|are the winners) due to: /)[0].split(" and ") : [], id = names.find((n) => (this.ui.playerScenes || {})[n]);
        if (!id || this.celebrated) return;
        this.celebrated = true;
        import(new URL("js/gemp-016/table/victoryScenes.js", document.baseURI).href).then((m) => m.play(this.ui.playerScenes[id], {still: SimpleGraphics.on, title: names.map((n) => playerNameText(n)).join(" and ") + (names.length > 1 ? " win" : " wins")})).catch(() => {});
    }

    /** Whether the Classic table shows my hand as a fan. */
    fansHand() {
        return this.current === "original" && this.settings.get("fanClassic");
    }

    /** Whether one of our own tables is on the screen, not the original page. */
    drawn() {
        return this.current !== "original";
    }

    static storage() {
        try { return window.localStorage; } catch (e) { return {getItem: () => null, setItem: () => {}}; }
    }

    /** What the address asks for, else this player's own choice for games of this size, else the usual table. */
    wanted() {
        const asked = getUrlParam("view") === "classic" ? "original" : getUrlParam("view");
        const id = GameViews.LIST.some((v) => v.id === asked) ? asked : BigGames.savedTable(this.big, GameViews.storage());
        return this.works(id) ? id : this.instead(id);
    }

    /** What is shown when this table cannot be. */
    instead(id) {
        return ["new", "original"].find((other) => other !== id && this.works(other)) || (id === "original" ? "new" : "original");
    }

    /** The button beside the chat goes around: Classic, Art, 3D. */
    next() {
        const list = GameViews.LIST.filter((v) => this.works(v.id)), at = list.findIndex((v) => v.id === this.current);
        return list[(at + 1) % list.length] || GameViews.LIST[0];
    }

    /** Whether this table can show this game. */
    works(id) {
        if (id === "3d" && typeof window.WebGL2RenderingContext === "undefined")
            return false;
        return !this.broken[id] && (id !== "original" || !this.big || !!this.ui.classicSeats);
    }

    /** The choice in the settings, and a button beside the chat's tabs that goes straight to the other table. */
    addSwitch() {
        $("#settingsBox").prepend("<div class='tableViewSwitch'><label for='tableView'>Table: </label><select id='tableView'>" + GameViews.LIST.map((v) => "<option value='" + v.id + "'>" + v.label + "</option>").join("") + "</select></div>");
        $("#settingsBox").delegate("select", "change", () => this.changed()); // background and foil
        $("#settingsBox .tableViewSwitch").after("<div><input type='checkbox' id='simpleGraphics'><label for='simpleGraphics' title='Cards jump to their place, foil does not shimmer, no soft shadows. For slow devices.'>Simple graphics (no movement)</label></div>");
        $("#simpleGraphics").parent().after("<div><input type='checkbox' id='fanClassic'><label for='fanClassic' title='Your cards overlap as if you held them. The Art and the 3D table have a choice of their own, under Display.'>Hand as a fan (Classic table)</label></div>");
        $("#simpleGraphics").parent().after("<div><input type='checkbox' id='showLooks'><label for='showLooks' title='Card backs, titles, table mats, keepsakes and victory scenes. Your own are always shown.'>Show other players' looks</label></div>");
        this.looksBox = $("#showLooks").change(() => { this.settings.toggle("looks"); this.lookChanged(); });
        this.fanBox = $("#fanClassic").change(() => { this.settings.toggle("fanClassic"); this.lookChanged(); this.ui.layoutUI(false); });
        this.simple = $("#simpleGraphics").change(() => { this.settings.toggle("simple"); this.lookChanged(); });
        this.select = $("#tableView");
        this.select.change(() => this.use(this.select.val()));
        this.button = $("<button type='button' id='tableViewButton'></button>").click(() => this.use(this.next().id));
        $("<li class='tableViewTab'></li>").append(this.button).insertBefore("#auto-zoom-li");
    }

    /** Simple graphics are for both tables. */
    lookChanged() {
        SimpleGraphics.use(this.settings.get("simple"));
        this.simple.prop("checked", SimpleGraphics.on);
        this.fanBox.prop("checked", this.settings.get("fanClassic"));
        this.looksBox.prop("checked", this.settings.get("looks"));
        if (this.looksShown !== this.settings.get("looks")) {
            this.looksShown = this.settings.get("looks");
            this.ui.looksChanged();
        }
        this.changed();
    }

    /** The switch says which table is shown, and is there only while there are two to choose from. */
    showSwitch() {
        const can = GameViews.LIST.filter((v) => this.works(v.id)), both = can.length > 1, other = this.next();
        this.select.find("option").each((i, option) => { option.disabled = option.hidden = !this.works(option.value); });
        this.select.val(this.current).closest(".tableViewSwitch").toggle(both);
        this.button.text(other.label + " table").attr("title", "Show the game on the " + other.label + " table. You can change back at any time.")
            .parent().toggle(both);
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
        const element = this.drawn() ? this.view.find("data-card", String(cardId)) : null;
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
        return this.big && this.drawn();
    }

    /** Whether this card of the classic table is hidden because the new table is shown. */
    covers(card) {
        return this.drawn() && card.parentNode != null && card.parentNode.id === "main" && !card.classList.contains("nt-animation");
    }

    /** The player's own choice: shown and remembered. */
    use(id) {
        if (!this.works(id))
            return this.showSwitch();
        this.show(id);
        BigGames.saveTable(this.big, id, GameViews.storage());
    }

    show(id, starting) {
        if (id === "3d" && !this.solid) {
            // Another table stands there until the files have come
            this.load3d(starting);
            if (!starting) return this.showSwitch();
            id = this.instead(id);
        } else
            this.awaiting = false;
        const unplaced = this.hidesTable(), before = this.current;
        this.current = id;
        if (before === "3d" && id !== "3d" && this.solid) this.solid.leave();
        if (typeof PhoneScreen !== "undefined") PhoneScreen.fit(id);
        this.showSwitch();
        $("body").toggleClass("new-table", id !== "original").toggleClass("table-3d", id === "3d").toggleClass("nt-unplaced", this.hidesTable());
        this.observer.disconnect();
        if (id !== "original") {
            // Both have the same name on the page (#newTable): only one of them is in it
            [this.art, this.solid].filter((v) => v && v !== this.view).forEach((v) => v.root.detach());
            if (!this.view.root[0].isConnected) $("#main").before(this.view.root);
            this.view.root.show();
            this.view.html = this.view.blocksHtml = null;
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
    }

    /** Brings the 3D table's files and shows it, if the player still wants it then. */
    load3d(starting) {
        this.awaiting = true;
        if (this.loading3d)
            return;
        const files = GameViews.FILES_3D, style = $("<link rel='stylesheet' type='text/css'>").attr("href", files.style).appendTo(document.head)[0];
        const come = (element) => new Promise((done, failed) => { element.onload = done; element.onerror = failed; });
        const script = (src) => { const e = document.createElement("script"); e.src = src; e.async = false; const there = come(e); document.head.appendChild(e); return there; };
        const scene = import(new URL(files.scene, document.baseURI).href);
        this.loading3d = Promise.all([come(style)].concat(files.scripts.map(script), scene)).then((loaded) => {
            this.solid = new Table3dView(this.ui, this.facts, this.settings, this.actions, loaded[loaded.length - 1].Table3dScene);
            this.solid.failed = (error) => this.broke("3d", error);
            if (this.awaiting && this.works("3d")) this.show("3d");
        }).catch((error) => { this.loading3d = null; this.broke("3d", error); });
    }

    broke(id, error) {
        if (window.console && console.error) console.error("The table " + id + " failed; another one is shown", error);
        this.failed(id, "The " + GameViews.LIST.find((v) => v.id === id).label + " table had a problem, so this is another one. Your game is not affected.");
    }

    /** The classic table of a big game reports that it cannot go on: the new one takes over, if it still works. */
    classicFailed(error) {
        if (window.console && console.error) console.error("The classic table failed; the new one is shown", error);
        this.failed("original", "The classic table had a problem, so this is the Art table. Your game is not affected.");
    }

    /** Shows the other table for now; what the player chose stays saved for the next game. */
    failed(id, message) {
        this.broken[id] = true;
        const other = this.instead(id), helps = this.works(other);
        if (this.current !== id) {
            if (id === "3d" && this.awaiting && this.ui.chatBox)
                this.ui.chatBox.appendMessage("The 3D table could not be shown here. Your game is not affected.", "warningMessage");
            this.awaiting = false;
            return this.showSwitch();
        }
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
        if (!this.drawn() || this.pending != null)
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
        if (!this.drawn() || !this.ui.gameUiInitialized || this.ui.replaySeeking)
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
            this.broke(this.current, e);
        }
    }
}
