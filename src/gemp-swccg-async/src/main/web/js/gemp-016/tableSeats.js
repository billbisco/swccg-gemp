/*
 * The seats of a hall table for more than two players (docs/multiplayer.md; swccg-guild/work#18, #25, #36).
 *
 * The hall sends a "seats" attribute (JSON) only for such a table; a table for two never has one and never comes here.
 * TableSeats reads it and says in words what the seats need and what this player may do; TableSeatsPanel shows it.
 */
var TableSeats = {
    SKILLS: {BEGINNER: "Beginner", ADVANCED: "Advanced", RANDO: "Elite"},

    /** The table's seats, or null for a table for two (or unreadable text). */
    parse: function (text) {
        if (!text)
            return null;
        try {
            var table = JSON.parse(text);
            return table && table.seats && table.seats.length ? table : null;
        } catch (e) {
            return null;
        }
    },

    sideName: function (side) {
        return side === "DARK" ? "Dark" : side === "LIGHT" ? "Light" : "";
    },

    count: function (table) {
        return table.taken + " of " + table.total;
    },

    hasBot: function (table) {
        for (var i = 0; i < table.seats.length; i++)
            if (table.seats[i].state === "bot")
                return true;
        return false;
    },

    /** The table's options other than the number of players, as one text: "true out of play · Deck: 40 cards". */
    rules: function (options, label) {
        var rules = [], parts = (options || "").split(" · ");
        for (var i = 0; i < parts.length; i++) {
            var rule = parts[i].replace(/^Players: /, "");
            if (rule !== "" && rule !== label.replace(" players", ""))
                rules.push(rule);
        }
        return rules.join(" · ");
    },

    own: function (table) {
        return table.yourSeat ? table.seats[table.yourSeat - 1] : null;
    },

    /** One sentence: what is missing, and how the game starts. nameText shows a player's name (playerNameText). */
    status: function (table, nameText) {
        if (table.removedBy)
            return nameText(table.removedBy) + " removed you from this table. You can join another table or open your own.";
        var open = table.total - table.taken;
        var missing = open === 0 ? "Every seat is filled." : open === 1 ? "1 seat is still open." : open + " seats are still open.";
        if (!TableSeats.hasBot(table))
            return missing + (open ? " The game starts by itself when every seat is filled." : "");
        if (table.youAreHost)
            return missing + (open ? " You can start the game when every seat is filled." : " Start the game when everyone is ready.");
        return missing + " " + nameText(table.host) + " starts the game.";
    },

    /**
     * What this player may do with a seat, in button order: [{id, label}].
     * mayJoin: the table can be joined (not invite-only, or this player is invited).
     */
    actions: function (table, seat, mayJoin) {
        var actions = [], own = TableSeats.own(table);
        if (seat.state === "open") {
            if (own && (!seat.needs || seat.needs === own.deckSide))
                actions.push({id: "move", label: "Move here"});
            else if (own)
                actions.push({id: "join", label: "Move here with a " + TableSeats.sideName(seat.needs) + " deck"});
            else if (mayJoin && !table.removedBy)
                actions.push({id: "join", label: "Join this seat"});
            if (table.youAreHost)
                actions.push({id: "bot", label: "Add bot"});
        } else if (seat.state === "bot" && table.youAreHost) {
            actions.push({id: "bot", label: "Change bot"});
            actions.push({id: "removeBot", label: "Remove"});
        } else if (own && own.seat === seat.seat) {
            actions.push({id: "join", label: "Change deck"});
        } else if (seat.state === "person" && table.youAreHost) {
            actions.push({id: "removePerson", label: "Remove"});
        }
        return actions;
    },

    /** The seats one bot deck can go in: the chosen one, then every other open seat that takes a deck of this side. */
    seatsForBot: function (table, seatNumber, side, everyOpenSeat) {
        var numbers = [seatNumber];
        for (var i = 0; everyOpenSeat && i < table.seats.length; i++) {
            var seat = table.seats[i];
            // the usual side, not only the required one: "every open seat" should not fill both teams with one deck
            var takes = seat.needs || seat.usual;
            if (seat.seat !== seatNumber && seat.state === "open" && (!takes || takes === String(side).toUpperCase()))
                numbers.push(seat.seat);
        }
        return numbers;
    },

    /** The taken seats as they read in the tables list: one group per team, or one group where every player is alone. */
    groups: function (table) {
        var groups = [], byTeam = {}, player = 0;
        for (var i = 0; i < table.seats.length; i++) {
            var seat = table.seats[i];
            if (!byTeam[seat.team]) {
                byTeam[seat.team] = {label: seat.team ? "Team " + seat.team : "", players: []};
                groups.push(byTeam[seat.team]);
            }
            // the row's "players" attribute lists the taken seats in this order
            if (seat.state !== "open")
                byTeam[seat.team].players.push(player++);
        }
        return groups;
    }
};

/** The seats of one waiting table in an overlay; redrawn whenever the hall says the table changed. */
var TableSeatsPanel = typeof Class === "undefined" ? null : Class.extend({
    hall: null,
    tableId: null,
    known: null,        // table id -> {table, mayJoin, formatName, formatCode, collectionCode, options}
    openWhenKnown: null,

    init: function (hall) {
        var that = this;
        this.hall = hall;
        this.known = {};
        this.overlay = $("#table-seats-popup");
        if (this.overlay.length === 0)
            this.overlay = $("<div id='table-seats-popup' class='play-flow' style='display:none'></div>").insertBefore($("#join-table-popup"));
        this.overlay.empty();
        var backdrop = $("<div class='play-flow-backdrop' aria-hidden='true'></div>").click(function () { that.close(); });
        this.panel = $("<div class='play-flow-panel table-seats-panel' role='dialog' aria-modal='true' aria-labelledby='table-seats-title'></div>");
        var header = $("<div class='play-flow-header'></div>");
        header.append("<h2 id='table-seats-title' class='play-form-heading' tabindex='-1'>Seats</h2>");
        header.append($("<button type='button' class='play-close-button' aria-label='Close'>×</button>").click(function () { that.close(); }));
        this.subtitle = $("<div class='play-subtitle'></div>");
        this.rules = $("<div class='play-subtitle table-seats-rules'></div>");
        this.allRules = $("<details class='players-help'><summary>Show all rules</summary><ul></ul></details>");
        this.status = $("<p class='table-seats-status' role='status'></p>");
        this.list = $("<ol class='table-seats-list'></ol>");
        this.error = $("<div class='join-result' role='alert' style='display:none'></div>");
        this.startButton = $("<button type='button' class='play-submit-button'>Start game</button>").button().click(function () { that.start(); });
        this.leaveButton = $("<button type='button'>Leave table</button>").button().click(function () { that.leave(); });
        this.panel.append(header, this.subtitle, this.rules, this.status, this.list, this.allRules, hall.bigGameTableChoice(), hall.howBigGamesWork(), this.error,
            $("<div class='table-seats-actions'></div>").append(this.startButton, this.leaveButton));
        this.overlay.append(backdrop, this.panel);
        this.overlay.keydown(function (event) {
            if (event.which === 27)
                that.close();
        });
    },

    /** The hall's row for a table with seats was added or changed. */
    update: function (tableId, info) {
        var before = this.known[tableId];
        this.known[tableId] = info;
        // the host took this player out: say so once, whatever they are looking at
        if (info.table.removedBy && before && before.table.yourSeat) {
            if (this.tableId === tableId)
                this.close();
            this.hall.closeJoinOverlay();
            this.hall.showDialog("Removed from the table", $("<span></span>").text(TableSeats.status(info.table, playerNameText)), 200);
            return;
        }
        if (this.openWhenKnown === tableId) {
            this.openWhenKnown = null;
            this.open(tableId);
        } else if (this.tableId === tableId) {
            this.render();
        }
    },

    /** The table is gone, or its game has begun. */
    removed: function (tableId) {
        delete this.known[tableId];
        if (this.tableId === tableId)
            this.close();
    },

    /** Opens a table this player just made, as soon as the hall lists it. */
    openNew: function (tableId) {
        if (this.known[tableId])
            this.open(tableId);
        else
            this.openWhenKnown = tableId;
    },

    open: function (tableId) {
        if (!this.known[tableId])
            return;
        this.tableId = tableId;
        this.showError(null);
        this.render();
        this.overlay.css("display", "flex");
        $("body").addClass("play-flow-open");
        this.panel.find("#table-seats-title").focus();
    },

    close: function () {
        if (this.tableId == null)
            return;
        var row = ".table" + this.tableId;
        this.tableId = null;
        this.overlay.hide();
        if ($(".play-flow").filter(":visible").length === 0)
            $("body").removeClass("play-flow-open");
        $(row + " .seats-button").focus();
    },

    showError: function (message) {
        this.error.text(message || "").toggle(!!message);
    },

    render: function () {
        var that = this, info = this.known[this.tableId], table = info.table;
        var focused = this.list.find(":focus").attr("data-key");
        this.subtitle.text(info.formatName + " · " + table.label);
        var rules = TableSeats.rules(info.options, table.label);
        this.rules.text("Rules: " + rules).toggle(rules !== "");
        var all = typeof BigGames === "undefined" ? [] : BigGames.rulesOf(table.rules);
        this.allRules.toggle(all.length > 0).children("ul").empty().append($.map(all, function (line) { return $("<li></li>").text(line)[0]; }));
        this.status.text(TableSeats.count(table) + " seated. " + TableSeats.status(table, playerNameText));
        this.list.empty();
        $.each(table.seats, function (i, seat) {
            that.list.append(that.renderSeat(table, seat, info.mayJoin));
        });
        if (focused) {
            // the button may be gone (its seat changed): stay in the panel, so Escape and Tab go on working
            var button = this.list.find("[data-key='" + focused + "']");
            (button.length ? button : this.panel.find("#table-seats-title")).focus();
        }
        this.startButton.toggle(!!table.youAreHost && TableSeats.hasBot(table)).button(table.canStart ? "enable" : "disable");
        this.leaveButton.toggle(!!table.yourSeat).parent().toggle(!!table.yourSeat || !!table.youAreHost);
    },

    renderSeat: function (table, seat, mayJoin) {
        var that = this;
        var item = $("<li class='table-seat'></li>").addClass("table-seat--" + seat.state);
        if (seat.team)
            item.addClass("table-seat--team" + seat.team);
        if (seat.seat === table.yourSeat)
            item.addClass("table-seat--yours");
        item.append($("<span class='table-seat-number'></span>").text("Seat " + seat.seat + (seat.team ? " · Team " + seat.team : "")));
        var who = $("<span class='table-seat-who'></span>");
        who.append($("<b></b>").text(seat.state === "open" ? "Open" : playerNameText(seat.name)));
        var notes = [];
        if (seat.state === "open") {
            if (seat.needs)
                notes.push("needs a " + TableSeats.sideName(seat.needs) + " deck");
            else
                notes.push("any deck" + (seat.usual ? ", usually " + TableSeats.sideName(seat.usual) : ""));
        } else {
            if (seat.seat === table.yourSeat)
                notes.push("you");
            if (seat.name === table.host)
                notes.push("host");
            if (seat.state === "bot")
                notes.push((TableSeats.SKILLS[seat.skill] || "Beginner") + " bot");
            notes.push(TableSeats.sideName(seat.deckSide) + (seat.deck ? ": " + seat.deck : ""));
        }
        who.append($("<span class='table-seat-note'></span>").text(notes.join(" · ")));
        item.append(who);
        var buttons = $("<span class='table-seat-buttons'></span>");
        $.each(TableSeats.actions(table, seat, mayJoin), function (i, action) {
            $("<button type='button'></button>").text(action.label)
                .attr("data-key", seat.seat + action.id)
                .attr("aria-label", action.label + (/this seat|here/.test(action.label) ? "" : ",") + " (seat " + seat.seat + ")")
                .button().click(function () { that.act(action.id, seat); }).appendTo(buttons);
        });
        item.append(buttons);
        return item;
    },

    act: function (action, seat) {
        var tableId = this.tableId, comm = this.hall.comm;
        this.showError(null);
        if (action === "join" || action === "bot")
            this.hall.openSeatPopup(action, tableId, seat, this.known[tableId]);
        else if (action === "move")
            comm.joinTable(tableId, "", "false", this.answer(), this.failures(), seat.seat);
        else if (action === "removeBot" || action === "removePerson")
            comm.emptySeat(tableId, seat.seat, action, this.answer(), this.failures());
    },

    start: function () {
        this.showError(null);
        this.hall.comm.startTable(this.tableId, this.answer(), this.failures());
    },

    leave: function () {
        this.hall.comm.leaveTable(this.tableId);
        this.close();
    },

    /** Shows the server's refusal, if the answer is one. */
    answer: function () {
        var that = this;
        return function (xml) {
            var root = xml != null ? xml.documentElement : null;
            if (root != null && root.tagName === "error")
                that.showError(root.getAttribute("message"));
        };
    },

    failures: function () {
        var that = this, failed = function () { that.showError("The server did not answer. Try again."); };
        return {"0": failed, "400": failed, "401": failed, "403": failed, "404": failed, "500": failed, "502": failed, "503": failed};
    }
});

if (typeof module !== "undefined" && module.exports)
    module.exports = TableSeats;
