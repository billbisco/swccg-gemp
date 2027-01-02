/**
 * Simple graphics, for a slow device or for eyes that do not like movement. It changes looks only: every card, picture,
 * number and sign stays, for as long as before. Things jump to their place instead of moving there, foil does not
 * shimmer, and there are no soft shadows. Both tables follow it; the choice is kept with the new table's settings.
 */
const SimpleGraphics = {
    on: false,

    /** What the browser asks for ("reduce motion" in the computer's or the phone's settings), until the player chooses. */
    wanted: () => typeof window !== "undefined" && !!window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches === true,

    use: function (on) {
        $("body").toggleClass("simple-graphics", on);
        if (SimpleGraphics.on === on)
            return;
        SimpleGraphics.on = on;
        $(".foilOverlay img").attr("src", Card.getFoilOverlaySrc());
    },

    /**
     * Every movement of the classic table goes through here (the run of jQuery's Tween). The first step goes to the end at
     * once and the others do nothing; what follows still waits its time. What fades away stays whole until then, so it is
     * seen as long.
     */
    install: function (fx) {
        const run = fx.prototype.run;
        fx.prototype.run = function (done) {
            if (!SimpleGraphics.on || done >= 1)
                return run.call(this, done);
            if (this.jumped)
                return this;
            this.jumped = true;
            const leaves = this.end < this.start && (this.prop === "opacity" || this.end === 0);
            return run.call(this, leaves ? 0 : 1);
        };
    }
};

/**
 * A destiny draw on the Art table (#1918). The server first tells that a card is drawn, which then still is a card back,
 * and with the next events which card it is and what it counts. So the back comes up in the middle of the table, turns
 * over, and says whose destiny it is, its value, and what that makes together. The numbers stay in the fight (of()).
 *
 * It takes no more time than the classic table's animation: what comes next, a question too, comes as soon as there. The
 * card stays a little longer, lets every press through and leaves with the first one.
 */
class DestinyReveal {
    static STAYS = 1900;        // milliseconds, at the usual speed of the animations
    static SAYS = 2800;
    static POWER = ["battle destiny", "destiny to total power"];
    static IN_FIGHT = ["battle destiny", "destiny to total power", "destiny to attrition", "duel destiny", "lightsaber combat destiny"];

    constructor(view) {
        this.view = view;
        this.fight = null;      // which fight the draws belong to
        this.draws = {};        // by player: {by type: {values, open, total, unsure}}
        this.shown = null;
        this.again = false;     // the log is being sent again, up to the next draw
        this.totals = {};       // each player's side: its total when last seen
        this.box = $("<div id='newTableDestiny' aria-hidden='true'></div>").appendTo(view.root);
        ["pointerdown", "keydown"].forEach((name) => document.addEventListener(name, () => this.end(), true));
    }

    // ---- what the events say

    /** "p2 draws •Vader as a 1 for battle destiny", or null. */
    static drawn(message) {
        const m = /^(.+?) draws <div.*<\/div> as an? (.+?) for (.+?)(?: \(draw .*\))?$/.exec(message || "");
        return m ? {player: m[1], value: m[2], type: m[3]} : null;
    }

    /** "p2's total battle destiny is 9", also of one of several shots, or null. */
    static total(message) {
        const m = /^(?:[^']*: )?(\S.*?)'s total (.+?) is (\S+)$/.exec(message || "");
        return m && /destiny$/.test(m[2]) ? {player: m[1], type: m[2], value: m[3]} : null;
    }

    /** Somebody changed or cancelled a destiny: what was added up so far is not sure any more. */
    static changes(message) {
        return /destin/i.test(message) && /\b(cancel|reset|add|subtract|modif|substitut|switch)/i.test(message) && !DestinyReveal.drawn(message) && !DestinyReveal.total(message);
    }

    /** The card and its value, as far as they came with the draw: the events behind it, up to the next draw or question. */
    static ahead(element) {
        const owner = element.getAttribute("participantId"), found = {face: null, wide: false, value: null};
        for (let e = element.nextElementSibling, n = 0; e && n < 15; e = e.nextElementSibling, n++) {
            const type = e.getAttribute("type");
            if (type === "DD" || type === "D")
                break;
            if (type === "PCIP" && e.getAttribute("zone") === "TOP_OF_UNRESOLVED_DESTINY_DRAW" && e.getAttribute("zoneOwnerId") === owner) {
                found.face = e.getAttribute("blueprintId");
                found.wide = e.getAttribute("horizontal") === "true";
            }
            const said = type === "M" ? DestinyReveal.drawn(e.getAttribute("message")) : null;
            if (said && said.player === owner) {
                found.value = said.value;
                break;
            }
        }
        return found;
    }

    static numbers(values) {
        const all = values.map(Number);
        return all.some((n) => isNaN(n)) ? null : Math.round(all.reduce((a, b) => a + b, 0) * 100) / 100;
    }

    /** The whole game is sent again, as after an undo: what was drawn or said may not have happened. */
    restart() {
        this.end();
        this.hush();
        this.fight = null;
        this.draws = {};
        this.totals = {};
        this.again = true;
    }

    record(player, type) {
        const mine = this.draws[player] = this.draws[player] || {};
        return mine[type] = mine[type] || {values: [], open: [], total: null, unsure: false};
    }

    /** Every line of the log comes by here. */
    said(message) {
        const drawn = DestinyReveal.drawn(message), total = drawn ? null : DestinyReveal.total(message);
        if (drawn) {
            const record = this.record(drawn.player, drawn.type);
            if (!record.open.length && record.total !== null) // drawn again after it was added up, like the next shot
                record.values = [];
            record.values.push(drawn.value);
            record.open.push(drawn.value);
            record.total = null;
            if (this.shown && this.shown.player === drawn.player && this.shown.value === null)
                this.shown.value = drawn.value;
            this.caption();
        } else if (total) {
            const record = this.record(total.player, total.type), several = record.values.length > 1 || record.values[0] !== total.value;
            record.open = [];
            record.total = total.value;
            record.unsure = false;
            if (!this.again && this.seen(total.player))
                this.says({player: total.player, type: total.type, total: total.value, power: this.totals[total.player] || null, several: several});
        } else if (DestinyReveal.changes(message))
            Object.keys(this.draws).forEach((p) => Object.values(this.draws[p]).forEach((r) => { r.unsure = r.unsure || r.open.length > 0; }));
    }

    /** What a player drew in this fight, for the panel of the fight: [{type, text}]. */
    of(player) {
        const mine = this.draws[player] || {};
        return DestinyReveal.IN_FIGHT.concat(this.fight && /^Attack/.test(this.fight) ? ["destiny"] : []).filter((type) => mine[type] && (mine[type].values.length || mine[type].total !== null))
            .map((type) => ({type: type, text: mine[type].total !== null ? mine[type].total : mine[type].values.join(mine[type].unsure ? ", " : " + ")}));
    }

    /** With every drawing of the table: a new fight starts with nothing drawn, and a side whose power grew says so. */
    see(model) {
        const fight = model.fight ? model.fight.kind + " " + model.fight.index : null;
        if (fight !== this.fight) {
            this.fight = fight;
            this.draws = {};
            this.totals = {};
        }
        this.shownFight(model).forEach((side) => side.players.forEach((id) => {
            const says = this.speaks;
            if (says && says.player === id && says.power !== null && says.power !== side.total && !isNaN(Number(side.total))) {
                says.grown = side.total;
                this.line();
            }
            this.totals[id] = side.total;
        }));
        const drawn = this.shown && this.shown.face === null ? model.players.find((p) => p.id === this.shown.player) : null;
        if (drawn && drawn.piles.destiny && drawn.piles.destiny.blueprintId && !/^-/.test(drawn.piles.destiny.blueprintId))
            this.turn(drawn.piles.destiny.blueprintId, drawn.piles.destiny.horizontal);
    }

    shownFight(model) {
        return !model.fight || model.fight.kind === "Sabacc" ? [] : model.fight.sides.map((s) => ({total: String(s.total == null ? "" : s.total), players: (s.parties ? s.parties.map((p) => p.player) : [s.player]).filter(Boolean).map((p) => p.id)}));
    }

    seen(player) {
        return !this.view.ui.replaySeeking && this.view.root.is(":visible") && this.view.model != null && this.view.model.players.some((p) => p.id === player);
    }

    // ---- what is shown

    /** lasts: how long the table waits for it, 0 when it does not. */
    show(element, lasts) {
        this.again = false;
        const player = element.getAttribute("participantId"), speed = this.view.ui.animations.replaySpeed;
        if (!this.seen(player) || speed < .05)
            return;
        const ahead = DestinyReveal.ahead(element);
        this.end();
        this.hush();
        const quick = lasts ? Math.min(1, lasts / 1000) : Math.min(1, speed);
        this.shown = {player: player, type: (element.getAttribute("destinyText") || "destiny").replace(/ \(draw.*/, ""), more: /\(draw.*\)/.exec(element.getAttribute("destinyText") || ""), value: ahead.value, face: null, said: 0};
        const back = TableView.esc(Card.getImageUrl(element.getAttribute("blueprintId")));
        const mine = this.record(player, this.shown.type);
        this.shown.before = mine.open.slice();
        this.shown.unsure = mine.unsure;
        this.box.html("<div class='nt-destiny" + (this.still() ? " nt-still" : "") + "' style='--nt-turn:" + Math.round(700 * quick) + "ms'><div class='nt-dframe'><div class='nt-dcard'><div class='nt-dback'><img alt='' src='" + back + "'></div><div class='nt-dface'></div></div></div><div class='nt-dsays'></div></div>");
        this.caption();
        if (!/^-/.test(element.getAttribute("blueprintId") || "-"))
            this.turn(element.getAttribute("blueprintId"), element.getAttribute("horizontal") === "true");
        else if (ahead.face && !/^-/.test(ahead.face))
            this.turn(ahead.face, ahead.wide);
        this.leaving = setTimeout(() => this.end(), Math.max(lasts, DestinyReveal.STAYS * Math.min(2, speed)));
    }

    still() {
        return typeof SimpleGraphics !== "undefined" && SimpleGraphics.on;
    }

    /** The picture of the card's front is loaded while its back still is the one to see. */
    static fetch(element) {
        const face = DestinyReveal.ahead(element).face;
        if (face && !/^-/.test(face))
            new Image().src = Card.getImageUrl(face);
    }

    turn(blueprint, wide) {
        const url = Card.getImageUrl(blueprint), under = "background:url(\"" + Card.thumbnailUrl(url) + "\") 0 0/100% 100%";
        this.shown.face = blueprint;
        const face = $("<img alt=''>").attr("style", under).on("load", function () { $(this).closest(".nt-dcard").toggleClass("nt-dwide", this.naturalWidth > this.naturalHeight); }).attr("src", url);
        this.box.find(".nt-dface").empty().append(face);
        this.box.find(".nt-dcard").toggleClass("nt-dwide", wide === true).addClass("nt-turns");
    }

    static words(type) {
        return type.charAt(0).toUpperCase() + type.slice(1);
    }

    name(id) {
        const player = this.view.model.players.find((p) => p.id === id);
        return player ? "<span class='nt-dname nt-s" + this.view.color(player) + "'>" + this.view.badge(player) + "<b>" + TableView.esc(player.name) + "</b></span>" : TableView.esc(id);
    }

    /** What the value makes: several draws added up, and with them the power of that side. Null when that is not sure. */
    sum() {
        const s = this.shown, values = s.before.concat(s.value === null ? [] : [s.value]), all = DestinyReveal.numbers(values);
        if (s.value === null || s.unsure || s.more || all === null)
            return "";
        const side = this.view.model ? this.shownFight(this.view.model).find((x) => x.players.indexOf(s.player) >= 0) : null, kind = this.fight || "";
        const counts = side && (/^Battle/.test(kind) && DestinyReveal.POWER.indexOf(s.type) >= 0 || /^Attack/.test(kind) && s.type === "destiny" || /^(Duel|Lightsaber)/.test(kind) && /^(duel|lightsaber combat) destiny$/.test(s.type));
        const base = counts ? Number(side.total) : NaN;
        if (!isNaN(base) && base > 0)
            return (/^(Battle|Attack)/.test(kind) ? "Power " : "Total ") + [base].concat(values).join(" + ") + " = <b>" + Math.round((base + all) * 100) / 100 + "</b>";
        return values.length > 1 ? values.join(" + ") + " = <b>" + all + "</b>" : "";
    }

    caption() {
        if (!this.shown)
            return;
        const s = this.shown, sum = this.sum();
        this.box.find(".nt-dsays").html("<div class='nt-dwho'>" + this.name(s.player) + "<span>" + TableView.esc(DestinyReveal.words(s.type)) + (s.more ? " " + TableView.esc(s.more[0]) : "") + "</span></div>"
            + "<div class='nt-dvalue'>" + (s.value === null ? "&nbsp;" : TableView.esc(s.value)) + "</div>" + (sum ? "<div class='nt-dsum'>" + sum + "</div>" : ""));
    }

    /** The result when all is drawn: one line in the card's place, and the power when the table has it. */
    says(what) {
        this.speaks = what;
        this.line();
        clearTimeout(this.quiet);
        this.quiet = setTimeout(() => this.hush(), DestinyReveal.SAYS);
    }

    line() {
        const s = this.speaks;
        // One draw was just seen with its value: worth a line only for what it did
        if (!s || !s.several && !s.grown)
            return;
        this.end();
        this.box.html("<div class='nt-dline'>" + this.name(s.player) + "<span>" + TableView.esc("Total " + s.type) + " <b>" + TableView.esc(s.total) + "</b></span>"
            + (s.grown ? "<span>" + (/^(Battle|Attack)/.test(this.fight || "") ? "Power" : "Total") + " " + TableView.esc(s.power) + " &rarr; <b>" + TableView.esc(s.grown) + "</b></span>" : "") + "</div>");
    }

    hush() {
        clearTimeout(this.quiet);
        this.speaks = null;
        this.box.children(".nt-dline").remove();
    }

    end() {
        clearTimeout(this.leaving);
        this.shown = null;
        this.box.children(".nt-destiny").remove();
    }
}

if (typeof module !== "undefined")
    module.exports = DestinyReveal;
