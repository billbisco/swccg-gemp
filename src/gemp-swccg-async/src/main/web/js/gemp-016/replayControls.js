/**
 * The controls of a replay: play and pause, one event or one turn forward and back, a list of the turns, the speed, and a
 * link to the moment on the screen (swccg-guild/work#1424). Both tables use them.
 *
 * A replay is the list of events that its player was sent during the game. The page plays them as it plays a live game, so
 * it has nothing to show that the player did not have. To go to a moment, the events up to it are put on the table without
 * their animations; to go back, that starts at the last event that sends the whole table (type P), the first or one after
 * the players undid something. The place in the replay is a number: how many events have been played.
 */
class ReplayControls {
    /** Events that change nothing one could look at. */
    static SILENT = ["GS", "D", "CI", "WF", "PS", "GPC", "M", "W", "TC", "P", "ACH"];
    /** So many events are put on the table before the browser gets a moment to draw and to answer. */
    static AT_ONCE = 60;

    constructor(ui, events) {
        this.ui = ui;
        this.events = events;
        this.types = Array.from(events, (e) => e.getAttribute("type"));
        this.starts = [];
        this.stops = ReplayControls.stopsOf(this.types);
        this.turns = ReplayControls.turnsOf(events, this.stops);
        this.types.forEach((type, i) => { if (type === "P") this.starts.push(i); });
        this.at = 0;
        this.until = null; // playing ends here, when one event is played
        this.playing = false;
        this.seeking = false;
        this.infos = {};
    }

    // ---- places in the replay; no page needed ----

    /** Where a step stops: before each event that shows, and at the end. */
    static stopsOf(types) {
        const stops = [];
        types.forEach((type, i) => { if (ReplayControls.SILENT.indexOf(type) < 0) stops.push(i); });
        stops.push(types.length);
        return stops;
    }

    /** Each turn: {at, player, number}; at is the first thing to see in it. Sent again after an undo, a turn is listed once. */
    static turnsOf(events, stops) {
        const turns = [];
        for (let i = 0; i < events.length; i++) {
            if (events[i].getAttribute("type") !== "TC")
                continue;
            const player = events[i].getAttribute("participantId");
            let number = null;
            for (let j = i + 1; j < events.length && j < i + 40 && number === null && events[j].getAttribute("type") !== "TC"; j++) {
                const text = (events[j].getAttribute("message") || "") + (events[j].getAttribute("phase") || "");
                const found = /turn #(\d+)/.exec(text);
                if (found) number = Number(found[1]);
            }
            const last = turns[turns.length - 1];
            if (last && last.player === player && last.number === number)
                continue;
            turns.push({at: ReplayControls.next(stops, i), player: player, number: number});
        }
        return turns;
    }

    static next(places, at) {
        const later = places.filter((p) => p > at);
        return later.length ? later[0] : at;
    }

    static previous(places, at) {
        const before = places.filter((p) => p < at);
        return before.length ? before[before.length - 1] : 0;
    }

    /** A line of the log as text, cut as in a report (BugReports.moment). The parser runs nothing and loads nothing. */
    static lineText(message) {
        return new DOMParser().parseFromString(message || "", "text/html").body.textContent.replace(/\s+/g, " ").trim().slice(0, 160);
    }

    /** Just after the line of the log that a report names: {turn, after, line} as JSON. 0 if it is not there. */
    placeOf(json) {
        let moment;
        try { moment = JSON.parse(json); } catch (e) { return 0; }
        const places = [], log = [];
        this.types.forEach((type, i) => { if (type === "M") { places.push(i + 1); log.push(ReplayControls.lineText(this.events[i].getAttribute("message"))); } });
        const last = (text, from, to) => { for (let i = to - 1; i >= from; i--) if (log[i] === text) return i; return -1; };
        // A turn that was undone and played again is there twice
        for (let start = moment.turn ? last(moment.turn, 0, log.length) : 0; start >= 0; start = last(moment.turn, 0, start)) {
            if (log[start + moment.after] === moment.line)
                return places[start + moment.after];
            if (!moment.turn)
                break;
        }
        const line = last(moment.line, 0, log.length), turn = last(moment.turn, 0, log.length);
        return line >= 0 ? places[line] : turn >= 0 ? places[turn] : 0;
    }

    /** The turn on the screen: its place in the list, or -1 before the first. */
    turnIndex() {
        let index = -1;
        this.turns.forEach((turn, i) => { if (turn.at <= this.at) index = i; });
        return index;
    }

    /** Where the way to a moment starts: here, or at the last event before it that sends the whole table. */
    startFor(target) {
        const whole = this.starts.filter((s) => s < target).pop() || 0;
        return target < this.at || whole >= this.at ? whole : this.at;
    }

    // ---- playing ----

    play() {
        if (this.playing || this.seeking)
            return;
        this.playing = true;
        this.until = null;
        this.show();
        this.playNext();
    }

    pause() {
        this.playing = false;
        this.show();
    }

    toggle() {
        if (this.playing) this.pause(); else this.play();
    }

    playNext() {
        const ui = this.ui;
        if (!this.playing)
            return;
        if (this.at >= (this.until === null ? this.events.length : this.until)) {
            this.pause();
            return;
        }
        $("#main").queue((next) => { ui.cleanupDecision(); next(); });
        this.apply(this.at, true);
        this.at++;
        this.showPlace();
        $("#main").queue((next) => { this.playNext(); next(); });
    }

    /** One event on the table. The infos of the cards belong to the inspector. */
    apply(index, animate) {
        const event = this.events[index];
        if (this.types[index] === "CI")
            $("#main").queue((next) => { this.infos[event.getAttribute("cardId")] = event.getAttribute("info"); next(); });
        else {
            // The table is made at once, not in its turn: what comes after it asks for its players
            if (this.types[index] === "P")
                this.infos = {};
            this.ui.processGameEvent(event, animate);
        }
    }

    stepForward() {
        if (this.seeking)
            return;
        if (this.playing) {
            this.pause();
            return;
        }
        // The event that shows, with its animation, and what belongs to it
        this.until = ReplayControls.next(this.stops, Math.max(this.at, this.stops.find((s) => s >= this.at)));
        this.playing = true;
        this.show();
        this.playNext();
    }

    stepBack() {
        this.seek(ReplayControls.previous(this.stops, this.at));
    }

    turnForward() {
        const turn = this.turns.find((t) => t.at > this.at);
        this.seek(turn ? turn.at : this.events.length);
    }

    /** To the start of this turn; from there to the turn before. */
    turnBack() {
        this.seek(ReplayControls.previous(this.turns.map((t) => t.at), this.at));
    }

    /** To the moment when so many events have been played. What is moving now is finished first. */
    seek(target, done) {
        target = Math.max(0, Math.min(this.events.length, Math.floor(Number(target)) || 0));
        if (this.seeking)
            return;
        this.playing = false;
        this.seeking = true;
        this.show();
        $("#main").queue((next) => {
            const from = this.startFor(target);
            this.ui.cleanupDecision();
            this.ui.replaySeeking = true;
            if (from !== this.at) {
                this.closeDetails();
                this.log(from);
            }
            this.at = from;
            this.applyUntil(target, done);
            next();
        });
    }

    applyUntil(target, done) {
        // What sends the whole table comes first in its part, when all before it is done
        const whole = this.starts.find((s) => s > this.at);
        const end = Math.min(target, this.at + ReplayControls.AT_ONCE, whole === undefined ? target : whole);
        for (; this.at < end; this.at++)
            if (["D", "ACH"].indexOf(this.types[this.at]) < 0)
                this.apply(this.at, false);
        $("#main").queue((next) => {
            if (this.at < target) {
                // The rest later: so many events in one go would stop the browser
                setTimeout(() => { this.applyUntil(target, done); next(); }, 0);
                return;
            }
            this.ui.replaySeeking = false;
            this.seeking = false;
            this.ui.layoutUI(false);
            if (window.gameViews) {
                window.gameViews.view.result = null; // how it ended is read again from the log of this moment
                window.gameViews.changed();
            }
            this.show();
            if (done) done();
            next();
        });
    }

    /** The log as it was after so many events. */
    log(count) {
        const chat = this.ui.chatBox;
        if (!chat)
            return;
        chat.chatMessagesDiv.children(".message").remove();
        const lines = [];
        for (let i = 0; i < count; i++)
            if (this.types[i] === "M" || this.types[i] === "W")
                lines.push(this.events[i]);
        lines.slice(-chat.maxMessageCount).forEach((e) => chat.appendMessage(e.getAttribute("message"), e.getAttribute("type") === "M" ? "gameMessage" : "warningMessage"));
    }

    closeDetails() {
        if (this.ui.cardInfoDialog && this.ui.cardInfoDialog.isOpen())
            this.ui.cardInfoDialog.close();
    }

    // ---- the buttons ----

    /** Puts the buttons beside the play button that the page has already. */
    draw(box) {
        const button = (id, label, text, run) => $("<button type='button'></button>").attr({id: id, title: label, "aria-label": label}).text(text).click((e) => { run(); e.stopPropagation(); });
        this.box = box;
        box.attr({role: "group", "aria-label": "Replay"});
        const play = $("#replayButton", box).attr({alt: "Play", role: "button", tabindex: 0}).click(() => this.toggle())
            .keydown((e) => { if (e.which === 13 || e.which === 32) { this.toggle(); return false; } });
        const main = $("<div class='rp-main'></div>").append(
            button("replayTurnBack", "Start of this turn, or the turn before", "\u23EE\uFE0E", () => this.turnBack()),
            button("replayStepBack", "One event back", "\u25C0\uFE0E", () => this.stepBack()),
            play,
            button("replayStep", "One event forward", "\u25B6\uFE0E", () => this.stepForward()),
            button("replayTurn", "The next turn", "\u23ED\uFE0E", () => this.turnForward()));
        this.select = $("<select id='replayTurns' aria-label='Go to a turn'></select>").append($("<option value=''></option>").text("Start"));
        this.turns.forEach((turn, i) => this.select.append($("<option></option>").attr("value", i).text(ReplayControls.nameOf(turn))));
        this.select.change(() => this.seek(this.select.val() === "" ? 0 : this.turns[Number(this.select.val())].at));
        this.speed = $("<span class='rp-speed' role='status'></span>");
        const link = button("replayLink", "Copy a link to this moment", "Copy link", () => this.copyLink());
        // Where there is no room for the two buttons of the turns (a phone), they stand here
        const turns = $("<div class='rp-turns'></div>").append(
            $("<button type='button' class='rp-turnback'></button>").text("Turn back").click(() => this.turnBack()),
            $("<button type='button' class='rp-turn'></button>").text("Next turn").click(() => this.turnForward()));
        const more = $("<div class='rp-more'></div>").append(turns, this.select, $("#slowerButton", box), this.speed, $("#fasterButton", box), link);
        const opener = button("replayMore", "Turns and speed", "\u22EF", () => { box.toggleClass("rp-open"); opener.attr("aria-expanded", String(box.hasClass("rp-open"))); }).attr("aria-expanded", "false");
        main.append(opener);
        $("#slowerButton, #fasterButton", more).click(() => this.show());
        box.children("br").remove();
        box.append(more, main);
        this.show();
    }

    static nameOf(turn) {
        const name = typeof playerNameText === "function" ? playerNameText(turn.player) : turn.player;
        return turn.number === null ? name : "Turn " + turn.number + ": " + name;
    }

    show() {
        if (!this.box)
            return;
        const label = this.playing ? "Pause" : "Play", image = $("#replayButton", this.box);
        image.attr({src: "https://swccg.com/gemp/" + (this.playing ? "pause" : "play") + ".png", alt: label, "aria-label": label});
        this.box.toggleClass("rp-busy", this.seeking);
        this.speed.text(Math.round(100 / this.ui.animations.replaySpeed) / 100 + "\u00D7");
        this.showPlace();
    }

    showPlace() {
        if (!this.box)
            return;
        const turn = this.turnIndex();
        this.select.val(turn < 0 ? "" : String(turn));
        this.box.attr("data-at", this.at);
        $("#replayStep, #replayTurn, .rp-turn", this.box).prop("disabled", this.at >= this.events.length);
        $("#replayStepBack, #replayTurnBack, .rp-turnback", this.box).prop("disabled", this.at === 0);
    }

    /** The address of the replay at this moment. The same number is the same moment for ever: a replay does not change. */
    static linkTo(address, at) {
        const url = new URL(address);
        url.searchParams.delete("achievement");
        url.searchParams.set("at", String(at));
        url.hash = "";
        return url.href.replace(/%24/g, "$");
    }

    copyLink() {
        const link = ReplayControls.linkTo(window.location.href, this.at), said = $("#replayLink", this.box);
        const tell = (text) => { said.text(text); setTimeout(() => said.text("Copy link"), 2000); };
        const byHand = () => window.prompt("The link to this moment:", link);
        if (navigator.clipboard && navigator.clipboard.writeText)
            navigator.clipboard.writeText(link).then(() => tell("Link copied."), byHand);
        else
            byHand();
    }

    // ---- the inspector ----

    /** What was written down about the card at this moment, or null: replays from before December 2026 have nothing. */
    infoOf(card) {
        return ReplayControls.shows(card) ? this.infos[card.cardId] || null : null;
    }

    static shows(card) {
        return ["AT_LOCATION", "SIDE_OF_TABLE", "LOCATIONS", "BETWEEN_SITES", "ATTACHED", "STACKED"].indexOf(card.zone) >= 0;
    }

    /**
     * For a replay without infos, what the table itself shows: whose the card is, where it is and which cards are with it.
     * all: the cards on the page; titleOf gives the title of a card's id, or null.
     */
    static describe(card, all, titleOf) {
        const esc = (text) => String(text).replace(/[&<>"']/g, (c) => "&#" + c.charCodeAt(0) + ";");
        const known = (c) => !/^-1_/.test(c.bareBlueprint);
        const link = (c) => "<div class='cardHint' value='" + esc(c.blueprintId) + "'" + (c.blueprintHorizontal ? " data-horizontal='true'" : "") + ">" + esc(titleOf(c) || c.blueprintId) + "</div>";
        const list = (cards) => {
            const seen = cards.filter(known), hidden = cards.length - seen.length;
            return seen.map(link).concat(hidden ? [hidden + " face down"] : []).join(", ");
        };
        const line = (name, value) => "<div>" + name + ": " + value + "</div>";
        const onIt = (c) => (c.attachedCards || []).map((div) => $(div).data("card")).filter(Boolean);
        const lines = [line("Owner", esc(card.owner))];
        if (!ReplayControls.shows(card) && card.zone !== "STACKED_FACE_DOWN")
            return "<div class='cardInfo'>" + lines[0] + "</div>";
        const holder = all.find((c) => onIt(c).indexOf(card) >= 0);
        let base = card;
        for (let c = holder, i = 0; c && i < 20; i++, c = all.find((other) => onIt(other).indexOf(base) >= 0))
            base = c;
        const location = base.zone === "AT_LOCATION" ? all.find((c) => c.zone === "LOCATIONS" && c.locationIndex === base.locationIndex) : null;
        if (location && location !== card)
            lines.push(line("At", link(location)));
        if (holder && known(holder))
            lines.push(line(/^STACKED/.test(card.zone) ? "Stacked on" : "On", link(holder)));
        const attached = onIt(card).filter((c) => !/^STACKED/.test(c.zone)), stacked = onIt(card).filter((c) => /^STACKED/.test(c.zone));
        if (attached.length)
            lines.push(line("Cards on it", list(attached)));
        if (stacked.length)
            lines.push(line("Stacked cards", stacked.length + " (" + list(stacked) + ")"));
        return "<div class='cardInfo'>" + lines.join("") + "</div>";
    }
}
