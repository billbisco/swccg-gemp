/**
 * Events tab: Players Championship and Challenger League.
 * Standings are wins, then losses. Play opens a private table for that pairing.
 */
var ChampionshipUI = Class.extend({
    init: function (server, container, league) {
        this.server = server;
        this.container = container;
        this.league = league || "";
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
        if (this.league)
            events = $.grep(events, function (event) { return event.league === that.league; });
        if (this.league !== "Challenger League")
            root.append(this.seasonForm());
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

    seasonForm: function () {
        var that = this;
        var form = $("<div class='championship-season'></div>");
        form.append($("<h3></h3>").text("Open a season"));
        var directors = $("<textarea rows='2' cols='40' aria-label='Directors'></textarea>");
        var championship = $("<textarea rows='6' cols='40' aria-label='Championship players' placeholder='One name per line'></textarea>");
        var challenger = $("<textarea rows='6' cols='40' aria-label='Challenger League players' placeholder='One name per line'></textarea>");
        var championshipStart = $("<input type='text' size='12' value='2027-02-01' aria-label='Season starts Monday'>");
        var note = $("<p class='championship-note'></p>");
        var open = $("<button type='button'>Open the season</button>");
        open.bind("click", function () {
            that.direct({
                action: "season",
                eventId: 0,
                directors: directors.val(),
                championship: championship.val(),
                challenger: challenger.val(),
                championshipStart: championshipStart.val(),
                challengerStart: championshipStart.val()
            }, note);
        });
        form.append($("<p></p>").text("Directors, one name per line. Include yourself.").append("<br>").append(directors));
        form.append($("<p></p>").text("Championship players, one name per line. From 2 to 20 players. With an odd number, each week one player has a bye and there is no final standings week. A name can be a placeholder until that person has an account.").append("<br>").append(championship));
        form.append($("<p></p>").text("Challenger League, one name per line. Placeholders are fine.").append("<br>").append(challenger));
        form.append($("<p></p>").text("Season starts Monday ").append(championshipStart).append(" ").append(open));
        form.append($("<p></p>").css({fontSize: "85%", color: "#8d8d96"})
            .text("The Challenger League plays the same formats in the same weeks as the Championship's Series."));
        form.append(note);
        return form;
    },

    detail: function () {
        return this.container.find(".championship-detail");
    },

    showEvent: function (body) {
        var that = this;
        if (typeof LeaguePages !== "undefined")
            LeaguePages.learnFormats(body);
        var box = $("<div></div>");
        box.append($("<h2></h2>").text(body.name));
        box.append($("<p></p>").text(body.league));

        var standings = $("<table class='standings'><tr><th>Player</th><th>Wins</th><th>Losses</th><th>Differential</th><th>Lost pile</th><th>Extensions left</th><th>Conceded</th></tr></table>");
        $.each(body.standings || [], function (i, row) {
            standings.append($("<tr></tr>")
                .append($("<td></td>").text(row.player + (row.seatOpen ? " (dropped · seat open)" : row.withdrawn ? " (withdrawn)" : "")))
                .append($("<td></td>").text(row.wins))
                .append($("<td></td>").text(row.losses))
                .append($("<td></td>").text(row.differential || 0))
                .append($("<td></td>").text((row.lostPile > 0 ? "+" : "") + (row.lostPile || 0)))
                .append($("<td></td>").text(row.extensions))
                .append($("<td></td>").text(row.concedes || 0)));
        });
        box.append($("<h3></h3>").text("Standings"));
        if (typeof LeaguePages !== "undefined")
            box.append(LeaguePages.scoringBox(body));
        box.append(LeaguePages.labelCells(standings));
        if (body.director) {
            box.append(LeagueRoster.panel(this.server, this.eventId, body, function () { that.open(that.eventId); }));
            box.append(this.directorPanel(body));
        }
        if (body.league === "Challenger League")
            box.append(this.formatPanel(body));

        var deck = $("<input type='text' class='championship-deck' size='24' aria-label='Deck name'>").val(this.deckName);
        box.append($("<p></p>").text("Deck name ").append(deck));
        var note = $("<p class='championship-note'></p>");
        box.append(note);

        var placeholders = LeagueRoster.placeholderNames(body);
        var games = $("<table class='standings'><tr><th>Week</th><th>Format</th><th>Light</th><th>Dark</th><th>Result</th><th></th></tr></table>");
        $.each(body.games || [], function (i, game) {
            if (game.state === "VOID")
                return;
            var light = game.light || game.playerA;
            var dark = light === game.playerA ? game.playerB : game.playerA;
            var result = game.winner ? game.winner + " won" : (game.state === "PUBLISHED" ? "Not yet played" : game.state);
            if (game.week20)
                result = "Week 20. " + result;
            if (game.playoff)
                result = "Playoff. " + result;
            var row = $("<tr></tr>")
                .append($("<td></td>").text(that.weekLabel(game.windowStart)))
                .append($("<td></td>").text(that.formatName(game.format)))
                .append(that.nameCell(light, placeholders))
                .append(that.nameCell(dark, placeholders))
                .append($("<td></td>").text(result));
            var yours = body.you && (body.you === game.playerA || body.you === game.playerB);
            var cell = $("<td></td>");
            if (yours && game.state === "PUBLISHED" && !game.tableOpen && game.ready !== false) {
                var play = $("<button type='button'>Play</button>");
                play.bind("click", function () {
                    that.deckName = deck.val();
                    that.play(game.id, note);
                });
                cell.append(play).append(" ");
            }
            if (game.tableOpen)
                cell.append("Table open ");
            if (yours && game.state === "PUBLISHED" && !game.seatOpen && game.tokenWeek
                    && body.yourTokens > 0 && new Date().getTime() <= game.closes) {
                var token = $("<button type='button'></button>").text("Use a token (+1 week, " + body.yourTokens + " left)");
                token.bind("click", function () {
                    if (window.confirm("Use one of your " + body.yourTokens + " tokens to move this game's deadline a week?"))
                        that.direct({action: "token", pairingId: game.id}, note);
                });
                cell.append(token).append(" ");
            }
            cell.append(LeaguePages.gameNotes(game));
            if (game.overdue && game.state === "PUBLISHED")
                cell.append(LeaguePages.overdueBadge()).append(" ");
            var change = LeaguePages.changeNote(game);
            if (change)
                cell.append(change);
            if (body.director && game.state !== "VOID")
                cell.append(that.directorGame(game));
            row.append(cell);
            games.append(row);
        });
        box.append($("<h3></h3>").text("Schedule")).append(LeaguePages.labelCells(games));
        this.detail().empty().append(box);
    },

    /** A player's name; a placeholder gets a small note that it has no GEMP account yet. */
    nameCell: function (name, placeholders) {
        var cell = $("<td></td>").text(name);
        if (placeholders[name])
            cell.append($("<br>")).append($("<span></span>").css({color: "#fcd34d", fontSize: "85%"}).text("no GEMP account yet"));
        return cell;
    },

    directorPanel: function (body) {
        var that = this;
        var panel = $("<div class='championship-director'></div>");
        panel.append($("<h3></h3>").text("Director"));
        var note = $("<p class='championship-note'></p>");
        var week20 = $("<button type='button'>Fill week 20</button>");
        week20.bind("click", function () { that.direct({action: "week20"}, note); });
        panel.append(week20).append(" ");
        if (typeof LeaguePages !== "undefined")
            panel.append(LeaguePages.playoffControls(body, function (fields, n) { that.direct(fields, n); }, note));
        var outgoing = $("<input type='text' size='12' placeholder='Leaving'>");
        var incoming = $("<input type='text' size='12' placeholder='Taking the seat'>");
        var challenger = $("<input type='text' size='4' placeholder='League 2 id'>");
        var give = $("<button type='button'>Give seat</button>");
        give.bind("click", function () {
            that.direct({action: "seat", outgoing: outgoing.val(), incoming: incoming.val(), challengerId: challenger.val()}, note);
        });
        panel.append(outgoing).append(incoming).append(challenger).append(give).append(" ");
        panel.append(LeaguePages.dropControls(function (fields, n) { that.direct(fields, n); }, note));
        if (body.league === "Challenger League") {
            var addName = $("<input type='text' size='16' placeholder='Add a player'>");
            var add = $("<button type='button'>Add to Challenger</button>");
            add.bind("click", function () { that.direct({action: "add-player", player: addName.val()}, note); });
            panel.append($("<p></p>").append(addName).append(add));
        }
        var playerA = $("<input type='text' size='12' placeholder='Player A'>");
        var playerB = $("<input type='text' size='12' placeholder='Player B'>");
        var light = $("<input type='text' size='12' placeholder='Light'>");
        var leg = $("<input type='text' size='4' placeholder='Format id'>");
        var assign = $("<button type='button'>Assign game</button>");
        assign.bind("click", function () {
            that.direct({action: "assign", playerA: playerA.val(), playerB: playerB.val(), light: light.val(), legId: leg.val()}, note);
        });
        panel.append($("<p></p>").append(playerA).append(playerB).append(light).append(leg).append(assign));
        panel.append(note);
        return panel;
    },

    directorGame: function (game) {
        var that = this;
        var box = $("<span></span>");
        function button(label, fields) {
            var control = $("<button type='button'></button>").text(label);
            control.bind("click", function () { that.direct(fields, null); });
            box.append(control).append(" ");
        }
        if (game.state === "VOID") {
            button("Replay", {action: "replay", pairingId: game.id});
            return box;
        }
        if (game.state !== "PUBLISHED")
            button("Replay", {action: "replay", pairingId: game.id});
        if (game.state === "PUBLISHED") {
            button("Swap sides", {action: "swap", pairingId: game.id});
            LeaguePages.extendButtons(game, function (fields) { that.direct(fields, null); }, box);
            if (game.tableOpen)
                button("Release table", {action: "release", pairingId: game.id});
        }
        button("Win " + game.playerA, {action: "result", pairingId: game.id, winner: game.playerA});
        button("Win " + game.playerB, {action: "result", pairingId: game.id, winner: game.playerB});
        button("Forfeit " + game.playerA, {action: "forfeit", pairingId: game.id, winner: game.playerB});
        button("Void", {action: "void", pairingId: game.id});
        return box;
    },

    formatPanel: function (body) {
        var that = this;
        var panel = $("<div></div>");
        panel.append($("<h3></h3>").text("Formats"));
        var note = $("<p class='championship-note'></p>");
        $.each(body.formats || [], function (i, format) {
            var join = $("<button type='button'>Join</button>");
            var leave = $("<button type='button'>Leave</button>");
            join.bind("click", function () { that.direct({action: "join", legId: format.id}, note); });
            leave.bind("click", function () { that.direct({action: "leave", legId: format.id}, note); });
            var line = $("<p></p>").text(that.formatName(format.code) + " ").append(join).append(leave);
            if (body.director && !format.scheduled) {
                var publish = $("<button type='button'>Publish schedule</button>");
                publish.bind("click", function () { that.direct({action: "publish-format", legId: format.id}, note); });
                line.append(publish);
            } else if (format.scheduled) {
                line.append(document.createTextNode(" Scheduled"));
            }
            panel.append(line);
        });
        panel.append(note);
        return panel;
    },

    direct: function (fields, note) {
        var that = this;
        if (!LeaguePages.askReason(fields))
            return;
        fields.participantId = getUrlParam("participantId");
        if (fields.eventId == null)
            fields.eventId = this.eventId;
        if (!note || !note.length)
            note = this.detail().find(".championship-note").eq(0);
        if (note)
            note.text("Saving…");
        $.ajax({
            type: "POST",
            url: this.server + "/lr-event/direct",
            data: fields,
            dataType: "json",
            success: function (body) {
                if (body && body.error) {
                    if (note)
                        note.text(body.error);
                } else if (body.championshipId) {
                    that.eventId = body.championshipId;
                    that.refresh();
                } else {
                    that.open(that.eventId);
                }
            },
            error: function () {
                if (note)
                    note.text("That could not be saved.");
            }
        });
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
        if (typeof LeaguePages !== "undefined")
            return LeaguePages.formatName(code);
        var names = {
            premiere_cc_m: "Cloud City (Modified)",
            premiere_ejp: "Enhanced Jabba's Palace",
            premiere_ds2: "Death Star II",
            classic_no_virtual: "Classic (no v-cards)",
            premiere_reflections_gold: "Reflections Gold",
            reflections_gold_original: "Reflections Gold Original (2001 playtest)"
        };
        return names[code] || code || "";
    }
});
