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

var LeagueUI = function (server, container, leagueName) {
    this.server = server;
    this.container = container;
    this.leagueName = leagueName || "";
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
        success: function (body) { that.loadAll(body); },
        error: function () { that.container.html("<p>The leagues could not be loaded.</p>"); }
    });
};

LeagueUI.prototype.loadAll = function (body) {
    var that = this;
    var events = (body && body.events) || [];
    if (this.leagueName) {
        events = $.grep(events, function (event) {
            return event.league === that.leagueName;
        });
    }
    if (!events.length) {
        this.container.html("<h1>Leagues</h1><p>No Championship or Challenger League is open.</p>");
        return;
    }
    var left = events.length;
    var details = [];
    $.each(events, function (i, event) {
        $.ajax({
            type: "GET",
            url: LeaguePages.eventUrl(that.server, event.id, "all"),
            cache: false,
            dataType: "json",
            success: function (detail) { details[i] = detail; },
            error: function () { details[i] = {id: event.id, name: event.name, games: []}; },
            complete: function () {
                left--;
                if (left === 0)
                    that.renderLeagues(details);
            }
        });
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

LeagueUI.prototype.renderLeagues = function (details) {
    var that = this;
    var director = false;
    $.each(details, function (i, detail) {
        if (detail && detail.director)
            director = true;
    });
    if (this.onDirector)
        this.onDirector(director);
    if (this.leagueName && details.length === 1 && details[0]) {
        this.container.empty().append(this.leaguePanel(details[0]));
        return;
    }
    var root = $("<div></div>");
    root.append($("<h1></h1>").text("Leagues"));
    root.append($("<p></p>").text("Open a league. The list starts on you. Light stays on the left until you pick a player."));
    $.each(details, function (i, detail) {
        if (!detail)
            return;
        var open = i === 0;
        var chev = $("<span></span>").text(open ? "\u25BC" : "\u25B6");
        var bar = $("<button type='button'></button>").css({display: "flex", width: "100%", textAlign: "left", background: "#1a1a20", color: "#eee", border: "0", borderBottom: "1px solid #2a2a32", padding: "14px 16px", font: "inherit", cursor: "pointer"});
        bar.append(chev).append($("<span></span>").css("marginLeft", "10px").text(detail.name || "League"));
        var panel = $("<div></div>").css("padding", "12px 0 24px");
        if (!open)
            panel.hide();
        panel.append(that.leaguePanel(detail));
        bar.bind("click", function () {
            var shown = panel.is(":visible");
            panel.toggle();
            chev.text(shown ? "\u25B6" : "\u25BC");
        });
        root.append(bar).append(panel);
    });
    this.container.empty().append(root);
};

LeagueUI.prototype.leaguePanel = function (body) {
    var that = this;
    var box = $("<div></div>");
    var games = body.games || [];
    var who = $("<select></select>");
    var me = body.you || "";
    who.append($("<option></option>").attr("value", "all").text("Everyone"));
    $.each(body.players || [], function (i, player) {
        var name = player.name || player;
        var option = $("<option></option>").attr("value", name).text(name + (name === me ? " (you)" : ""));
        if (name === me)
            option.attr("selected", "selected");
        who.append(option);
    });
    var format = $("<select></select>").append($("<option></option>").attr("value", "all").text("All formats"));
    var seen = {};
    $.each(games, function (i, game) {
        var name = LeaguePages.formatName(game.format);
        if (name && !seen[name]) {
            seen[name] = true;
            format.append($("<option></option>").attr("value", name).text(name));
        }
    });
    var status = $("<select></select>");
    status.append($("<option></option>").attr("value", "all").text("All games"));
    status.append($("<option></option>").attr("value", "open").text("Still to play"));
    status.append($("<option></option>").attr("value", "done").text("Finished"));
    var summary = $("<span></span>").css("marginLeft", "12px");
    var tableHost = $("<div></div>");
    function draw() {
        tableHost.empty().append(that.gamesTable(games, who.val(), format.val(), status.val(), summary));
    }
    who.bind("change", draw);
    format.bind("change", draw);
    status.bind("change", draw);
    box.append($("<p></p>").text("Player ").append(who).append(" Format ").append(format).append(" Games ").append(status).append(summary));
    box.append(tableHost);
    draw();
    return box;
};

LeagueUI.prototype.gamesTable = function (games, who, formatName, status, summary) {
    var personal = who && who !== "all";
    var filtered = [];
    var i;
    for (i = 0; i < games.length; i++) {
        var game = games[i];
        if (game.state === "VOID")
            continue;
        if (formatName !== "all" && LeaguePages.formatName(game.format) !== formatName)
            continue;
        if (personal && game.playerA !== who && game.playerB !== who)
            continue;
        var done = game.state === "PLAYED" || game.state === "FORFEIT";
        if (status === "done" && !done)
            continue;
        if (status === "open" && done)
            continue;
        filtered.push(game);
    }
    var wins = 0;
    var losses = 0;
    var table = $("<table></table>").css("width", "100%");
    var head = $("<tr></tr>")
        .append($("<th></th>").text("Due"))
        .append($("<th></th>").text("Format"));
    if (personal) {
        head.append($("<th></th>").text(who)).append($("<th></th>").text("Side")).append($("<th></th>").text("Result"));
        head.append($("<th></th>").text("Opponent")).append($("<th></th>").text("Side")).append($("<th></th>").text("Result"));
        head.append($("<th></th>").text("Record"));
    } else {
        head.append($("<th></th>").text("Light")).append($("<th></th>").text("Side")).append($("<th></th>").text("Result"));
        head.append($("<th></th>").text("Dark")).append($("<th></th>").text("Side")).append($("<th></th>").text("Result"));
    }
    table.append(head);
    function person(name, side, won, played, replay, pairingId) {
        var nameCell = $("<td></td>");
        if (played) {
            nameCell.append($("<a></a>")
                .attr("href", "league-game.html?pairing=" + encodeURIComponent(pairingId))
                .text(name));
        } else {
            nameCell.text(name);
        }
        var sideCell = $("<td></td>").text(side);
        var resultCell = $("<td></td>");
        if (!played) {
            resultCell.text("Not yet played").css("color", "#8d8d96");
        } else if (replay) {
            resultCell.append($("<a></a>")
                .attr("href", "../game.html?replayId=" + encodeURIComponent(replay))
                .text(won ? "Win" : "Loss"));
        } else {
            resultCell.text(won ? "Win" : "Loss");
        }
        return [nameCell, sideCell, resultCell];
    }
    $.each(filtered, function (index, game) {
        var played = game.state === "PLAYED" || game.state === "FORFEIT";
        var lightName = game.light || game.playerA;
        var darkName = lightName === game.playerA ? game.playerB : game.playerA;
        var lightReplay = lightName === game.playerA ? game.aReplay : game.bReplay;
        var darkReplay = lightName === game.playerA ? game.bReplay : game.aReplay;
        var lightWon = played && game.winner === lightName;
        var row = $("<tr></tr>");
        row.append($("<td></td>").text(LeaguePages.weekOf(game)));
        row.append($("<td></td>").text(LeaguePages.formatName(game.format)));
        var leftName = lightName, leftSide = "Light", leftWon = lightWon, leftReplay = lightReplay;
        var rightName = darkName, rightSide = "Dark", rightWon = played && !lightWon, rightReplay = darkReplay;
        if (personal && darkName === who) {
            leftName = darkName; leftSide = "Dark"; leftWon = played && game.winner === darkName; leftReplay = darkReplay;
            rightName = lightName; rightSide = "Light"; rightWon = lightWon; rightReplay = lightReplay;
        }
        if (personal && played) {
            if (leftWon) wins++; else losses++;
        }
        var cells = person(leftName, leftSide, leftWon, played, leftReplay, game.id);
        var other = person(rightName, rightSide, rightWon, played, rightReplay, game.id);
        var c;
        for (c = 0; c < cells.length; c++) row.append(cells[c]);
        for (c = 0; c < other.length; c++) row.append(other[c]);
        if (personal)
            row.append($("<td></td>").text(played ? (wins + "\u2013" + losses) : ""));
        table.append(row);
    });
    if (summary) {
        summary.text(personal ? (who + " is " + wins + "\u2013" + losses + " in this list") : (filtered.length + " games"));
    }
    if (!filtered.length)
        table.append($("<tr></tr>").append($("<td></td>").attr("colspan", personal ? 9 : 8).text("No games match these filters.")));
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
    var focus = LeaguePages.param("player");
    $.each(seats, function (i, seat) {
        var cell = $("<td></td>").css("width", (100 / seats.length) + "%");
        if (focus && seat.name === focus) {
            cell.css({outline: "2px solid #8ecbff"});
            cell.attr("data-focus", "1");
        }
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
    if (focus) {
        var match = root.find("td[data-focus='1']");
        if (match.length && match[0].scrollIntoView)
            match[0].scrollIntoView();
    }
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
