/**
 * Full-width league pages (league.html, league-game.html, league-director.html).
 * jQuery 1.6.2: bind, not on.
 * Week is the UTC date of windowStart, YYYY-MM-DD.
 */
var LeaguePages = {
    pad: function (value) {
        return value < 10 ? "0" + value : String(value);
    },

    weekText: function (value) {
        if (value == null || value === "")
            return "";
        if (typeof value === "string" && /[^0-9]/.test(value))
            return value;
        var date = new Date(Number(value));
        if (isNaN(date.getTime()))
            return String(value);
        return date.getUTCFullYear() + "-" + LeaguePages.pad(date.getUTCMonth() + 1) + "-" + LeaguePages.pad(date.getUTCDate());
    },

    weekOf: function (game) {
        if (!game)
            return "";
        if (game.windowStart != null && game.windowStart !== "")
            return LeaguePages.weekText(game.windowStart);
        return LeaguePages.weekText(game.week);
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
    },

    resultText: function (game) {
        var text = "";
        if (game.result != null && game.result !== "")
            text = String(game.result);
        else if (game.winner)
            text = game.winner + " won";
        if (game.week20 && text.indexOf("Week 20") !== 0)
            text = text ? ("Week 20. " + text) : "Week 20";
        return text;
    },

    param: function (name) {
        var raw = typeof getUrlParam === "function" ? getUrlParam(name) : null;
        if (raw == null)
            return null;
        try {
            return decodeURIComponent(String(raw).replace(/\+/g, " "));
        } catch (e) {
            return raw;
        }
    },

    withParticipant: function (href) {
        var pid = typeof getUrlParam === "function" ? getUrlParam("participantId") : null;
        if (pid == null || pid === "")
            return href;
        return href + (href.indexOf("?") >= 0 ? "&" : "?") + "participantId=" + pid;
    },

    eventUrl: function (server, eventId, player) {
        var url = server + "/lr-event/" + eventId;
        var parts = [];
        var pid = typeof getUrlParam === "function" ? getUrlParam("participantId") : null;
        if (pid != null)
            parts.push("participantId=" + pid);
        if (player != null && player !== "")
            parts.push("player=" + encodeURIComponent(player));
        if (parts.length)
            url += "?" + parts.join("&");
        return url;
    },

    filled: function (games, key) {
        var i;
        for (i = 0; i < games.length; i++) {
            var value = games[i][key];
            if (value != null && value !== "")
                return true;
        }
        return false;
    }
};

var LeagueUI = function (server, container) {
    this.server = server;
    this.container = container;
    this.eventId = LeaguePages.param("event");
    if (!this.eventId)
        this.showIndex();
    else
        this.load(LeaguePages.param("player"));
};

LeagueUI.prototype.showIndex = function () {
    var that = this;
    this.container.html("<p>Loading leagues…</p>");
    $.ajax({
        type: "GET",
        url: this.server + "/lr-event",
        cache: false,
        dataType: "json",
        success: function (body) { that.renderIndex(body); },
        error: function () { that.container.html("<p>The leagues could not be loaded.</p>"); }
    });
};

LeagueUI.prototype.renderIndex = function (body) {
    var root = $("<div></div>");
    root.append($("<h1></h1>").text("Leagues"));
    var events = (body && body.events) || [];
    if (!events.length)
        root.append("<p>No Championship or Challenger League is open.</p>");
    var list = $("<ul></ul>");
    $.each(events, function (i, event) {
        var label = event.name || ("League " + event.id);
        if (event.league)
            label += " (" + event.league + ")";
        var href = LeaguePages.withParticipant("league.html?event=" + encodeURIComponent(event.id));
        list.append($("<li></li>").append($("<a></a>").attr("href", href).text(label)));
    });
    root.append(list);
    this.container.empty().append(root);
};

LeagueUI.prototype.load = function (player) {
    var that = this;
    this.container.html("<p>Loading the schedule…</p>");
    $.ajax({
        type: "GET",
        url: LeaguePages.eventUrl(this.server, this.eventId, player),
        cache: false,
        dataType: "json",
        success: function (body) { that.show(body); },
        error: function () { that.container.html("<p>This league could not be loaded.</p>"); }
    });
};

LeagueUI.prototype.show = function (body) {
    var root = $("<div></div>");
    var name = (body && body.name) || "League";
    document.title = name;
    root.append($("<h1></h1>").text(name));
    if (body && body.league)
        root.append($("<p></p>").text(body.league));
    if (body && body.director) {
        var tools = $("<a></a>")
            .attr("href", LeaguePages.withParticipant("league-director.html?event=" + encodeURIComponent(this.eventId)))
            .text("Director tools");
        root.append($("<p></p>").append(tools));
    }
    root.append(this.filterBar(body || {}));
    root.append(this.gamesTable(body || {}));
    this.container.empty().append(root);
};

LeagueUI.prototype.filterBar = function (body) {
    var that = this;
    var select = $("<select></select>");
    var seen = {};
    function addOption(value, label) {
        if (value == null || value === "" || seen[value])
            return;
        seen[value] = true;
        select.append($("<option></option>").attr("value", value).text(label));
    }
    if (body.filter && body.filter !== "all")
        addOption(body.you || body.filter, body.you || body.filter);
    addOption("all", "Everyone");
    $.each(body.players || [], function (i, player) {
        var playerName = player && player.name != null ? player.name : player;
        addOption(playerName, playerName);
    });
    if (body.filter && body.filter !== "all")
        addOption(body.filter, body.filter);
    var selected = body.filter;
    if (selected == null || selected === "")
        selected = LeaguePages.param("player") || "all";
    select.val(selected);
    select.bind("change", function () {
        var href = "league.html?event=" + encodeURIComponent(that.eventId) + "&player=" + encodeURIComponent($(this).val());
        window.location.href = LeaguePages.withParticipant(href);
    });
    return $("<p></p>").text("Show ").append(select);
};

LeagueUI.prototype.gamesTable = function (body) {
    var games = body.games || [];
    var filterAll = !body.filter || body.filter === "all";
    var opponent = LeaguePages.filled(games, "opponent") || LeaguePages.filled(games, "side");
    var pair = LeaguePages.filled(games, "playerA") || LeaguePages.filled(games, "playerB");
    var usePair = filterAll ? (pair || !opponent) : (!opponent && pair);
    var table = $("<table></table>");
    var head = $("<tr></tr>")
        .append($("<th></th>").text("Week"))
        .append($("<th></th>").text("Format"));
    if (usePair) {
        head.append($("<th></th>").text("Player A")).append($("<th></th>").text("Player B"));
    } else {
        head.append($("<th></th>").text("Opponent")).append($("<th></th>").text("Side"));
    }
    head.append($("<th></th>").text("State")).append($("<th></th>").text("Result"));
    var showRecord = LeaguePages.filled(games, "record");
    if (showRecord)
        head.append($("<th></th>").text("Record"));
    var showReady = false;
    var i;
    for (i = 0; i < games.length; i++) {
        if (games[i].ready != null) {
            showReady = true;
            break;
        }
    }
    if (showReady)
        head.append($("<th></th>").text("Ready"));
    head.append($("<th></th>").text("Game"));
    table.append(head);
    if (!games.length)
        table.append($("<tr></tr>").append($("<td></td>").attr("colspan", 8).text("No games.")));
    $.each(games, function (index, game) {
        var row = $("<tr></tr>");
        row.append($("<td></td>").text(LeaguePages.weekOf(game)));
        row.append($("<td></td>").text(LeaguePages.formatName(game.format)));
        if (usePair) {
            row.append($("<td></td>").text(game.playerA || ""));
            row.append($("<td></td>").text(game.playerB || ""));
        } else {
            row.append($("<td></td>").text(game.opponent || ""));
            row.append($("<td></td>").text(game.side || ""));
        }
        row.append($("<td></td>").text(game.state || ""));
        row.append($("<td></td>").text(LeaguePages.resultText(game)));
        if (showRecord)
            row.append($("<td></td>").text(game.record == null ? "" : game.record));
        if (showReady)
            row.append($("<td></td>").text(game.ready === false ? "No account yet" : (game.ready ? "Yes" : "")));
        var gameCell = $("<td></td>");
        if (game.state === "PLAYED" || game.state === "FORFEIT") {
            var href = LeaguePages.withParticipant("league-game.html?pairing=" + encodeURIComponent(game.id));
            gameCell.append($("<a></a>").attr("href", href).text("Game"));
        }
        row.append(gameCell);
        table.append(row);
    });
    return table;
};

var LeagueGameUI = function (server, container) {
    this.server = server;
    this.container = container;
    this.pairingId = LeaguePages.param("pairing");
    if (!this.pairingId) {
        this.container.html("<p>No game was given.</p>");
        return;
    }
    this.load();
};

LeagueGameUI.prototype.load = function () {
    var that = this;
    this.container.html("<p>Loading the game…</p>");
    $.ajax({
        type: "GET",
        url: this.server + "/lr-event/pairing/" + this.pairingId,
        cache: false,
        dataType: "json",
        success: function (body) { that.show(body); },
        error: function () { that.container.html("<p>This game could not be loaded.</p>"); }
    });
};

LeagueGameUI.prototype.show = function (body) {
    body = body || {};
    var root = $("<div></div>");
    var title = body.eventName || "League game";
    document.title = title;
    root.append($("<h1></h1>").text(title));
    root.append($("<p></p>").append($("<a></a>").attr("href", "league.html").text("Leagues")));
    var bits = [];
    if (body.format)
        bits.push(LeaguePages.formatName(body.format));
    var week = LeaguePages.weekText(body.week);
    if (!week && body.windowStart != null)
        week = LeaguePages.weekText(body.windowStart);
    if (week)
        bits.push(week);
    if (body.result)
        bits.push(body.result);
    if (bits.length)
        root.append($("<p></p>").text(bits.join(" · ")));
    var seats = body.seats || [];
    if (!seats.length) {
        root.append("<p>No decks were saved for this game.</p>");
        this.container.empty().append(root);
        return;
    }
    var table = $("<table class='league-seats'></table>");
    var row = $("<tr></tr>");
    $.each(seats, function (i, seat) {
        var cell = $("<td></td>").css("width", (100 / seats.length) + "%");
        cell.append($("<h2></h2>").text(seat.deckName || ""));
        if (seat.name)
            cell.append($("<p></p>").text(seat.name));
        cell.append($("<pre class='league-deck'></pre>").text(seat.deck || ""));
        if (seat.replay != null && String(seat.replay) !== "") {
            cell.append($("<p></p>").append(
                $("<a></a>").attr("href", "../game.html?replayId=" + encodeURIComponent(seat.replay)).text("Replay")));
        }
        row.append(cell);
    });
    table.append(row);
    root.append(table);
    this.container.empty().append(root);
};

var LeagueDirectorUI = function (server, container) {
    this.server = server;
    this.container = container;
    this.eventId = LeaguePages.param("event");
    if (!this.eventId) {
        this.container.html("<p>No league was given.</p>");
        return;
    }
    this.load();
};

LeagueDirectorUI.prototype.load = function () {
    var that = this;
    this.container.html("<p>Loading the schedule…</p>");
    $.ajax({
        type: "GET",
        url: LeaguePages.eventUrl(this.server, this.eventId, "all"),
        cache: false,
        dataType: "json",
        success: function (body) { that.show(body); },
        error: function () { that.container.html("<p>This league could not be loaded.</p>"); }
    });
};

LeagueDirectorUI.prototype.show = function (body) {
    body = body || {};
    var root = $("<div></div>");
    var name = body.name || "League";
    document.title = name + " director";
    root.append($("<h1></h1>").text(name));
    if (body.league)
        root.append($("<p></p>").text(body.league));
    var back = $("<a></a>")
        .attr("href", LeaguePages.withParticipant("league.html?event=" + encodeURIComponent(this.eventId)))
        .text("Schedule");
    root.append($("<p></p>").append(back));
    var note = $("<p class='league-note'></p>");
    root.append(note);
    if (body.director) {
        root.append(this.directorPanel(body, note));
        root.append(this.formatPanel(body, note));
    } else {
        root.append("<p>You are not a director of this league.</p>");
    }
    root.append($("<h2></h2>").text("Games"));
    root.append(this.gamesTable(body, note));
    this.container.empty().append(root);
};

LeagueDirectorUI.prototype.directorPanel = function (body, note) {
    var that = this;
    var panel = $("<div class='league-director'></div>");
    panel.append($("<h2></h2>").text("Director"));
    var week20 = $("<button type='button'>Fill week 20</button>");
    week20.bind("click", function () { that.direct({action: "week20"}, note); });
    panel.append(week20).append(" ");
    var outgoing = $("<input type='text' size='12' placeholder='Leaving'>");
    var incoming = $("<input type='text' size='12' placeholder='Taking the seat'>");
    var challenger = $("<input type='text' size='4' placeholder='League 2 id'>");
    var give = $("<button type='button'>Give seat</button>");
    give.bind("click", function () {
        that.direct({action: "seat", outgoing: outgoing.val(), incoming: incoming.val(), challengerId: challenger.val()}, note);
    });
    panel.append(outgoing).append(incoming).append(challenger).append(give).append(" ");
    var dropName = $("<input type='text' size='12' placeholder='Drop player'>");
    var drop = $("<button type='button'>Drop</button>");
    drop.bind("click", function () { that.direct({action: "withdraw", player: dropName.val(), reason: "dropped"}, note); });
    panel.append(dropName).append(drop);
    var seatInput = $("<input type='text' size='12' placeholder='Seat'>");
    var accountInput = $("<input type='text' size='16' placeholder='Account'>");
    var attach = $("<button type='button'>Attach account</button>");
    attach.bind("click", function () {
        that.direct({action: "bind", seat: seatInput.val(), player: accountInput.val()}, note);
    });
    panel.append($("<p></p>").append(seatInput).append(accountInput).append(attach));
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
    return panel;
};

LeagueDirectorUI.prototype.formatPanel = function (body, note) {
    var that = this;
    var formats = body.formats || [];
    if (!formats.length)
        return $("<div></div>");
    var panel = $("<div></div>");
    panel.append($("<h2></h2>").text("Formats"));
    $.each(formats, function (i, format) {
        var line = $("<p></p>").text(LeaguePages.formatName(format.code) + " (" + format.id + ") ");
        if (body.director && !format.scheduled) {
            var publish = $("<button type='button'>Publish schedule</button>");
            publish.bind("click", function () { that.direct({action: "publish-format", legId: format.id}, note); });
            line.append(publish);
        } else if (format.scheduled) {
            line.append(document.createTextNode(" Scheduled"));
        }
        panel.append(line);
    });
    return panel;
};

LeagueDirectorUI.prototype.gamesTable = function (body, note) {
    var that = this;
    var games = body.games || [];
    var showLight = LeaguePages.filled(games, "light");
    var table = $("<table></table>");
    var head = $("<tr></tr>")
        .append($("<th></th>").text("Week"))
        .append($("<th></th>").text("Format"))
        .append($("<th></th>").text("Player A"))
        .append($("<th></th>").text("Player B"));
    if (showLight)
        head.append($("<th></th>").text("Light"));
    head.append($("<th></th>").text("State")).append($("<th></th>").text("Result")).append($("<th></th>").text(""));
    table.append(head);
    $.each(games, function (i, game) {
        var row = $("<tr></tr>");
        row.append($("<td></td>").text(LeaguePages.weekOf(game)));
        row.append($("<td></td>").text(LeaguePages.formatName(game.format)));
        row.append($("<td></td>").text(game.playerA || game.opponent || ""));
        row.append($("<td></td>").text(game.playerB || ""));
        if (showLight)
            row.append($("<td></td>").text(game.light || ""));
        row.append($("<td></td>").text(game.state || ""));
        var result = $("<td></td>").text(LeaguePages.resultText(game));
        if (game.state === "PLAYED" || game.state === "FORFEIT") {
            var href = LeaguePages.withParticipant("league-game.html?pairing=" + encodeURIComponent(game.id));
            result.append(result.text() ? " " : "").append($("<a></a>").attr("href", href).text("Game"));
        }
        row.append(result);
        var cell = $("<td class='league-actions'></td>");
        if (game.ready === false)
            cell.append(document.createTextNode("No account yet "));
        if (game.tableOpen)
            cell.append(document.createTextNode("Table open "));
        if (body.director && game.state !== "VOID")
            cell.append(that.directorGame(game, note));
        row.append(cell);
        table.append(row);
    });
    if (!games.length)
        table.append($("<tr></tr>").append($("<td></td>").text("No games.")));
    return table;
};

LeagueDirectorUI.prototype.directorGame = function (game, note) {
    var that = this;
    var box = $("<span></span>");
    function button(label, fields) {
        var control = $("<button type='button'></button>").text(label);
        control.bind("click", function () { that.direct(fields, note); });
        box.append(control).append(" ");
    }
    if (game.state === "PUBLISHED") {
        button("Swap sides", {action: "swap", pairingId: game.id});
        button("Extend " + game.playerA, {action: "extend", pairingId: game.id, player: game.playerA});
        button("Extend " + game.playerB, {action: "extend", pairingId: game.id, player: game.playerB});
        if (game.tableOpen)
            button("Release table", {action: "release", pairingId: game.id});
    }
    button("Win " + game.playerA, {action: "result", pairingId: game.id, winner: game.playerA});
    button("Win " + game.playerB, {action: "result", pairingId: game.id, winner: game.playerB});
    button("Forfeit " + game.playerA, {action: "forfeit", pairingId: game.id, winner: game.playerB});
    button("Void", {action: "void", pairingId: game.id, reason: "director"});
    return box;
};

LeagueDirectorUI.prototype.direct = function (fields, note) {
    var that = this;
    fields.participantId = getUrlParam("participantId");
    if (fields.eventId == null)
        fields.eventId = this.eventId;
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
            } else {
                that.load();
            }
        },
        error: function () {
            if (note)
                note.text("That could not be saved.");
        }
    });
};
