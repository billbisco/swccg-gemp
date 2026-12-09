/**
 * Events tab: Players Championship and Challenger League.
 * Standings are wins, then losses. Play opens a private table for that pairing.
 */
var ChampionshipUI = Class.extend({
    init: function (server, container) {
        this.server = server;
        this.container = container;
        this.eventId = null;
        this.deckName = "";
        this.refresh();
    },

    refresh: function () {
        var that = this;
        $.ajax({
            type: "GET",
            url: this.server + "/lr-event",
            cache: false,
            dataType: "json",
            success: function (body) { that.showList(body); },
            error: function () { that.container.html("<p>The leagues could not be loaded.</p>"); }
        });
    },

    showList: function (body) {
        var that = this;
        var root = $("<div class='championship-leagues'></div>");
        var events = (body && body.events) || [];
        if (!events.length)
            root.append("<p>No Championship or Challenger League is open.</p>");
        $.each(events, function (i, event) {
            var link = $("<a href='#'></a>").text(event.name + " (" + event.league + ")");
            link.bind("click", function (click) {
                click.preventDefault();
                that.open(event.id);
            });
            root.append($("<p></p>").append(link));
        });
        root.append("<div class='championship-detail'></div>");
        this.container.empty().append(root);
        if (this.eventId)
            this.open(this.eventId);
    },

    open: function (eventId) {
        var that = this;
        this.eventId = eventId;
        $.ajax({
            type: "GET",
            url: this.server + "/lr-event/" + eventId,
            cache: false,
            dataType: "json",
            data: {participantId: getUrlParam("participantId")},
            success: function (body) { that.showEvent(body); },
            error: function () { that.detail().html("<p>This league could not be loaded.</p>"); }
        });
    },

    detail: function () {
        return this.container.find(".championship-detail");
    },

    showEvent: function (body) {
        var that = this;
        var box = $("<div></div>");
        box.append($("<h2></h2>").text(body.name));
        box.append($("<p></p>").text(body.league));

        var standings = $("<table class='standings'><tr><th>Player</th><th>Wins</th><th>Losses</th></tr></table>");
        $.each(body.standings || [], function (i, row) {
            standings.append($("<tr></tr>")
                .append($("<td></td>").text(row.player))
                .append($("<td></td>").text(row.wins))
                .append($("<td></td>").text(row.losses)));
        });
        box.append($("<h3></h3>").text("Standings")).append(standings);

        var deck = $("<input type='text' class='championship-deck' size='24'>").val(this.deckName);
        box.append($("<p></p>").text("Deck name ").append(deck));
        var note = $("<p class='championship-note'></p>");
        box.append(note);

        var games = $("<table class='standings'><tr><th>Week</th><th>Format</th><th>Light</th><th>Dark</th><th>Result</th><th></th></tr></table>");
        $.each(body.games || [], function (i, game) {
            if (game.state === "VOID")
                return;
            var light = game.light || game.playerA;
            var dark = light === game.playerA ? game.playerB : game.playerA;
            var result = game.winner ? game.winner + " won" : game.state;
            if (game.week20)
                result = "Week 20. " + result;
            var row = $("<tr></tr>")
                .append($("<td></td>").text(that.weekLabel(game.windowStart)))
                .append($("<td></td>").text(that.formatName(game.format)))
                .append($("<td></td>").text(light))
                .append($("<td></td>").text(dark))
                .append($("<td></td>").text(result));
            var yours = body.you && (body.you === game.playerA || body.you === game.playerB);
            if (yours && game.state === "PUBLISHED") {
                var play = $("<button type='button'>Play</button>");
                play.bind("click", function () {
                    that.deckName = deck.val();
                    that.play(game.id, note);
                });
                row.append($("<td></td>").append(play));
            } else {
                row.append("<td></td>");
            }
            games.append(row);
        });
        box.append($("<h3></h3>").text("Schedule")).append(games);
        this.detail().empty().append(box);
    },

    play: function (pairingId, note) {
        var that = this;
        note.text("Opening the table…");
        $.ajax({
            type: "POST",
            url: this.server + "/lr-event/pairing/" + pairingId + "/table",
            data: {participantId: getUrlParam("participantId"), deckName: this.deckName},
            dataType: "json",
            success: function (body) {
                if (body && body.error)
                    note.text(body.error);
                else
                    note.text("Table opened. Your opponent can join it from the hall.");
            },
            error: function () { note.text("The table could not be opened."); }
        });
    },

    weekLabel: function (millis) {
        if (!millis)
            return "";
        var date = new Date(millis);
        return date.getUTCFullYear() + "-" + this.pad(date.getUTCMonth() + 1) + "-" + this.pad(date.getUTCDate());
    },

    pad: function (value) {
        return value < 10 ? "0" + value : String(value);
    },

    formatName: function (code) {
        var names = {
            premiere_cc_m: "Cloud City (Modified)",
            premiere_ejp: "Enhanced Jabba's Palace",
            premiere_ds2: "Death Star II",
            classic_no_virtual: "Classic (no v-cards)",
            premiere_reflections_gold: "Reflections Gold"
        };
        return names[code] || code || "";
    }
});
