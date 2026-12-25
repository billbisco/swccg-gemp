/**
 * Passing in advance (docs/passing.md, swccg-guild/work#1732): when the game asks this player, and what was passed for them.
 * The server decides and passes; this keeps what it says, for both tables, and sends what the player wants. While the
 * server has said nothing (an old one, a replay, somebody who watches) state is null and nothing about it is shown.
 */
var Passing = Class.extend({
    PRESETS: [
        {value: "EVERY_TIME", label: "Ask every time", now: "Asks every time", about: "Whenever you could do something."},
        {value: "CONCERNS_ME", label: "When it concerns me", now: "Asks when it concerns you", about: "When you are attacked, drained or targeted, in your battles, and for cards you marked."},
        {value: "QUICK", label: "Quick", now: "Quick: asks rarely", about: "The same, and most other choices are passed too, also some on your own turn."}
    ],
    STORE: "gempPassing",

    init: function (ui, send, changed) {
        this.ui = ui;
        this.send = send; // (method, data, done): the request; done gets the answer, or null when there is none
        this.changed = changed;
        this.state = null;
        this.asked = false;
    },

    many: function () {
        return this.ui.allPlayerIds != null && this.ui.allPlayerIds.length > 2;
    },

    // ---- what the server says

    load: function () {
        var that = this;
        this.send("GET", {}, function (answer) {
            var first = that.state === null;
            that.take(answer);
            if (first && that.state !== null && that.state.kept === false)
                that.sendStored();
        });
    },

    take: function (answer) {
        if (answer == null || !answer.preset)
            return;
        this.state = answer;
        this.told();
    },

    /** The event PS: only what can change while the page waits; the list comes when it is opened. */
    event: function (element) {
        var get = function (name) { return element.getAttribute(name); };
        var state = this.state || {cards: [], passed: []};
        this.state = $.extend({}, state, {
            preset: get("preset") || state.preset, until: get("until") || "NONE", next: get("next") === "true",
            passedCount: Number(get("passed")) || 0
        });
        this.told();
    },

    told: function () {
        this.renderSettings();
        this.changed();
    },

    // ---- what the player wants

    /** @param done when the server has it, or could not be asked */
    change: function (what, data, done) {
        var that = this;
        this.store(what, data);
        this.send("POST", $.extend({"do": what}, data), function (answer) { that.take(answer); if (done) done(); });
    },

    preset: function (value) { this.change("preset", {value: value, keep: true}); },
    until: function (value, done) { this.change("until", {value: value}, done); },
    askNext: function (on) { this.change("next", {value: on}); },

    /** @param keep also in later games; left out: as it was */
    mark: function (blueprintId, value, keep, done) {
        var known = this.markOf(blueprintId);
        this.change("card", {card: blueprintId, value: value, keep: keep === undefined ? known != null && known.kept === true : keep}, done);
    },

    /** "ALWAYS 1_44", "NONE 1_44", or KEEP and FORGET: for later games, or only this one. */
    wants: function (text) {
        var at = text.indexOf(" "), what = text.slice(0, at), blueprintId = text.slice(at + 1);
        if (what === "KEEP" || what === "FORGET")
            this.mark(blueprintId, (this.markOf(blueprintId) || {value: "ALWAYS"}).value, what === "KEEP");
        else
            this.mark(blueprintId, what);
    },

    markOf: function (blueprintId) {
        return this.state === null ? null : (this.state.cards || []).filter(function (c) { return c.card === blueprintId; })[0] || null;
    },

    /** Like the original's blueprint ids, without the letters for another picture. */
    blueprintOf: function (card) {
        return String(card.bareBlueprint || card.blueprintId || "").replace(/ai$/, "");
    },

    isOn: function () {
        return this.state !== null && (this.state.preset !== "EVERY_TIME" || this.isPassing());
    },

    isPassing: function () {
        return this.state !== null && (this.state.until === "TURN" || this.state.until === "PHASE");
    },

    /** A question that still comes with a preset is one to think about: the old countdown must not answer it. */
    countdownAllowed: function () {
        return this.state === null || this.state.preset === "EVERY_TIME";
    },

    /** The state in a few words, for the control. @param myTurn then "until your turn" means the one after this */
    words: function (myTurn) {
        var state = this.state;
        if (state.next)
            return "Asks you next";
        if (this.isPassing())
            return state.until === "TURN" ? (myTurn ? "Passing until your next turn" : "Passing until your turn") : "Passing this phase";
        return this.PRESETS.filter(function (p) { return p.value === state.preset; }).map(function (p) { return p.now; })[0] || "";
    },

    /**
     * What was passed, newest first, with repeats as one: a loss of 10 Force is asked about ten times ("Just lost 1
     * Force" to "Just lost 10 Force"), so what differs only by a number that went up belongs together.
     */
    passed: function () {
        var found = [], number = function (text) { var n = /\d+/.exec(text); return n ? Number(n[0]) : null; };
        ((this.state || {}).passed || []).forEach(function (p) {
            var what = String(p.what).replace(/\s*-\s*Optional responses\s*$/i, "").replace(/^Choose (.+) action or Pass$/, "$1 phase");
            var key = what.replace(/\d+/, "#") + "|" + (p.could || []).map(function (c) { return c.card; }).join();
            var last = found[found.length - 1], now = number(what);
            if (last && last.key === key && (what === last.what || now < last.least)) {
                last.times++;
                last.least = now;
            } else
                found.push({key: key, what: what, could: p.could || [], times: 1, least: now});
        });
        return found;
    },

    // ---- a question on the screen

    /** The cards of a question that has only standing options, by blueprint; none when something else is offered too. */
    standingCards: function (decision) {
        var that = this, values = function (name) { return that.ui.getDecisionParameters(decision, name); };
        var standing = values("standing"), ids = values("cardId"), blueprints = values("blueprintId"), found = [];
        if (this.state === null || !standing.length || standing.length !== ids.length || standing.some(function (s) { return s !== "true"; }))
            return [];
        ids.forEach(function (id, i) {
            var card = blueprints[i] === "inPlay" ? $(".card:cardId(" + id + ")").data("card") : null;
            var blueprint = card ? that.blueprintOf(card) : blueprints[i] === "inPlay" ? "" : blueprints[i].replace(/[*^]+$/, "");
            if (blueprint && found.indexOf(blueprint) < 0)
                found.push(blueprint);
        });
        return found;
    },

    // ---- an account that keeps nothing (a guest): this browser does

    stored: function () {
        try { return JSON.parse(window.localStorage.getItem(this.STORE)) || {}; } catch (e) { return {}; }
    },

    store: function (what, data) {
        if (this.state === null || this.state.kept !== false || (what !== "preset" && what !== "card"))
            return;
        var all = this.stored();
        if (what === "preset")
            all[this.many() ? "many" : "two"] = data.value;
        else {
            all.cards = all.cards || {};
            if (data.keep && data.value !== "NONE") all.cards[data.card] = data.value;
            else delete all.cards[data.card];
        }
        try { window.localStorage.setItem(this.STORE, JSON.stringify(all)); } catch (e) { /* for this game only */ }
    },

    sendStored: function () {
        var all = this.stored(), preset = all[this.many() ? "many" : "two"], that = this;
        if (preset && preset !== this.state.preset)
            this.preset(preset);
        $.each(all.cards || {}, function (blueprintId, value) {
            var known = that.markOf(blueprintId);
            if (known === null || known.value !== value)
                that.mark(blueprintId, value, true);
        });
    },

    // ---- the original page: in its settings, nothing more

    renderSettings: function () {
        var box = $("#settingsBox"), that = this, state = this.state;
        if (!box.length || state === null)
            return;
        var row = box.children(".passingSettings");
        if (!row.length) {
            row = $("<div class='passingSettings'><label for='passingPreset'>When the game asks you: </label><select id='passingPreset'></select><br/><button type='button' data-until='TURN'></button> <button type='button' data-until='PHASE'></button></div>").appendTo(box);
            this.PRESETS.forEach(function (p) { $("<option></option>").attr("value", p.value).text(p.label).appendTo(row.find("select")); });
            row.find("select").change(function () { that.preset($(this).val()); });
            row.find("button").click(function () {
                var until = $(this).attr("data-until");
                that.until(that.state.until === until ? "NONE" : until);
            });
        }
        row.find("select").val(state.preset);
        row.find("[data-until=TURN]").text(state.until === "TURN" ? "Stop passing until my turn" : "Pass until my next turn");
        row.find("[data-until=PHASE]").text(state.until === "PHASE" ? "Stop passing this phase" : "Pass this phase");
    }
});
