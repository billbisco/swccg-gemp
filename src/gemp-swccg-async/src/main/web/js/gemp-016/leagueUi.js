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

    /** The day a game is due (its deadline, Eastern Sunday night), as YYYY-MM-DD. */
    dueText: function (game) {
        if (!game || game.closes == null || game.closes === "")
            return "";
        return LeaguePages.weekText(Number(game.closes) - 12 * 60 * 60 * 1000);
    },

    /** True when the deadline was moved past the game's own week (an extension or a replay). */
    deadlineMoved: function (game) {
        var start = game && game.scheduledStart != null ? game.scheduledStart : game && game.windowStart;
        return game && start != null && game.closes != null
            && Number(game.closes) - Number(start) > 8 * 24 * 60 * 60 * 1000;
    },

    weekOf: function (game) {
        if (!game)
            return "";
        if (game.scheduledStart != null && game.scheduledStart !== "")
            return LeaguePages.weekText(game.scheduledStart);
        if (game.windowStart != null && game.windowStart !== "")
            return LeaguePages.weekText(game.windowStart);
        return LeaguePages.weekText(game.week);
    },

    /** Display names the server sent (body.formatNames), so every format shows its full name. */
    knownFormats: {},

    learnFormats: function (body) {
        if (body && body.formatNames)
            $.each(body.formatNames, function (code, name) {
                if (name) LeaguePages.knownFormats[code] = name;
            });
        if (body && body.formats)
            $.each(body.formats, function (i, format) {
                if (format && format.code && format.name) LeaguePages.knownFormats[format.code] = format.name;
            });
    },

    formatName: function (code) {
        if (code && LeaguePages.knownFormats[code])
            return LeaguePages.knownFormats[code];
        var names = {
            premiere_cc_m: "Cloud City (Modified)",
            premiere_ejp: "Enhanced Jabba's Palace",
            premiere_ds2: "Death Star II",
            classic_no_virtual: "Classic (no v-cards)",
            premiere_reflections_gold: "Reflections Gold",
            reflections_gold_original: "Reflections Gold Original (2001 playtest)"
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
        if (game.playoff && text.indexOf("Playoff") !== 0)
            text = text ? ("Playoff. " + text) : "Playoff";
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

    /** Short lines under a game: a token used, a seat waiting for a replacement. */
    gameNotes: function (game) {
        var notes = $();
        if (game.tokens && game.tokens.length)
            notes = notes.add($("<div></div>").css({color: "#fcd34d", fontSize: "85%"})
                .text((game.tokens.length === 1 ? "Token used" : game.tokens.length + " tokens used")
                    + " (" + game.tokens.join(", ") + ")"));
        if (game.directorExtensions)
            notes = notes.add($("<div></div>").css({color: "#fcd34d", fontSize: "85%"})
                .text("Moved " + game.directorExtensions + (game.directorExtensions === 1 ? " week" : " weeks") + " (director)"));
        if (game.state === "PUBLISHED" && LeaguePages.deadlineMoved(game))
            notes = notes.add($("<div></div>").css({color: "#fcd34d", fontSize: "85%"})
                .text("Now due " + LeaguePages.dueText(game)));
        if (game.state === "PUBLISHED" && game.movedEarly)
            notes = notes.add($("<div></div>").css({color: "#fcd34d", fontSize: "85%"})
                .text("Moved a week early: can be played from " + LeaguePages.weekText(game.windowStart)));
        if (game.seatOpen)
            notes = notes.add($("<div></div>").css({color: "#fca5a5", fontSize: "85%"})
                .text("Seat open: waits for the director to seat a replacement"));
        if (LeaguePages.howText(game))
            notes = notes.add($("<div class='league-how'></div>").css({color: "#c8c8d0", fontSize: "85%"}).text(LeaguePages.howText(game)));
        if (game.conceded)
            notes = notes.add($("<div></div>").css({color: "#fca5a5", fontSize: "85%"}).text("Conceded before play"));
        if (game.differential != null && game.state === "PLAYED")
            notes = notes.add($("<div></div>").css({color: "#8d8d96", fontSize: "85%"})
                .text("Differential " + game.differential + " \u00b7 lost pile " + LeaguePages.signed(game.lostPile)));
        if (game.problems && game.problems.length)
            $.each(game.problems, function (i, problem) {
                notes = notes.add($("<div></div>").css({color: "#fdba74", fontSize: "85%"})
                    .text("Problem reported by " + problem.by + ": " + problem.note + " (the director will look at it)"));
            });
        if (game.review)
            notes = notes.add($("<div></div>").css({color: "#fdba74", fontSize: "85%"})
                .text("Won on time or a timeout: the director reviews it"));
        return notes;
    },

    /** How and when a finished game ended; for one that was never played, that it was not. */
    howText: function (game) {
        if (game.state === "FORFEIT")
            return "Not played";
        return [game.how, game.playedAt ? "Played " + LeaguePages.weekText(game.playedAt) : null].filter(Boolean).join(" ");
    },

    signed: function (value) {
        var n = Number(value || 0);
        return (n > 0 ? "+" : "") + n;
    },

    /**
     * A player's own buttons on an unplayed game: a token to play a week early or late, concede before play, and
     * report a problem (TimeWorm 19 Dec 2026; #1433 R3, R4). {@code reload} runs after a change.
     */
    playerButtons: function (server, body, game, reload) {
        var box = $("<div class='league-player-actions'></div>");
        var said = $("<span></span>").css({marginLeft: "6px", color: "#fcd34d"});
        var open = game.state === "PUBLISHED" && !game.seatOpen && !game.tableOpen;
        var tokens = body.yourTokens || 0;
        function token(label, move, question) {
            var button = $("<button type='button'></button>").text(label + " (" + tokens + " left)")
                .attr("title", "You have 3 tokens a year, across both leagues. The director sees every use.");
            button.bind("click", function () {
                if (!window.confirm(question + "\n\nThis uses one of your " + tokens + " tokens. The director is copied."))
                    return;
                LeaguePages.post(server, {action: "token", eventId: body.id, pairingId: game.id, move: move}, said, reload);
            });
            box.append(button).append(" ");
        }
        if (open && tokens > 0 && game.tokenEarly)
            token("Use a token: play a week early", "early", "Open this game a week early, on the Monday before its week?");
        if (open && tokens > 0 && game.tokenWeek && new Date().getTime() <= game.closes)
            token("Use a token: +1 week", "late", "Move this game's deadline a week later?");
        if (open) {
            var concede = $("<button type='button'>Concede</button>")
                .attr("title", "Give your opponent the win without playing. The director sees how many games you concede.");
            concede.bind("click", function () {
                if (!window.confirm("Concede this game without playing? Your opponent gets the win, and it cannot be undone by you."))
                    return;
                LeaguePages.post(server, {action: "concede", eventId: body.id, pairingId: game.id}, said, reload);
            });
            box.append(concede).append(" ");
        }
        if (game.state !== "VOID") {
            var report = $("<button type='button'>Report a problem</button>")
                .attr("title", "For a GEMP error or anything the director should know. Your note and the replay go to the director.");
            report.bind("click", function () {
                var text = window.prompt("What went wrong? The director gets your note and the game's replay, and can order a replay or award the win.", "");
                if (text == null)
                    return;
                if (!$.trim(text)) {
                    window.alert("Say what went wrong, so nothing was sent.");
                    return;
                }
                LeaguePages.post(server, {action: "problem", eventId: body.id, pairingId: game.id, note: text}, said, reload);
            });
            box.append(report);
        }
        box.append(said);
        return box.children().length > 1 ? box : $();
    },

    post: function (server, fields, note, done) {
        if (!LeaguePages.askReason(fields))
            return;
        fields.participantId = typeof getUrlParam === "function" ? getUrlParam("participantId") : null;
        if (note)
            note.text("Saving…");
        $.ajax({
            type: "POST",
            url: server + "/lr-event/direct",
            data: fields,
            dataType: "json",
            success: function (answer) {
                if (answer && answer.error) {
                    if (note) note.text(answer.error);
                } else if (done) {
                    done();
                }
            },
            error: function () { if (note) note.text("That could not be saved."); }
        });
    },

    /** The director's drop: who, what happens to their games, and why. */
    dropControls: function (direct, note) {
        var line = $("<p></p>");
        var who = $("<input type='text' size='14' placeholder='Player who drops'>");
        var mode = $("<select aria-label='What happens to their remaining games'></select>")
            .append($("<option></option>").attr("value", "").text("Their remaining games…"))
            .append($("<option></option>").attr("value", "wins").text("Opponents get wins"))
            .append($("<option></option>").attr("value", "hold").text("Hold the seat for a replacement"));
        var reason = $("<input type='text' size='18' placeholder='Reason (required)'>");
        var drop = $("<button type='button'>Drop</button>");
        drop.bind("click", function () {
            if (!mode.val()) {
                note.text("Choose what happens to the remaining games.");
                return;
            }
            var text = mode.val() === "wins"
                ? "Every unplayed game of " + who.val() + " becomes a win for the opponent. Played games stay. Drop?"
                : who.val() + "'s games wait, marked “seat open”, until you seat a replacement from the roster. Drop?";
            if (!$.trim(reason.val())) {
                note.text("A reason is required: type it in the Reason box.");
                return;
            }
            if (window.confirm(text))
                direct({action: "withdraw", player: who.val(), mode: mode.val(), reason: reason.val()}, note);
        });
        return line.append(who).append(" ").append(mode).append(" ").append(reason).append(" ").append(drop);
    },

    /** Director changes that need a reason (swccg-guild/work#1431 R2). Matches NEEDS_REASON on the server. */
    needsReason: {"void": 1, "swap": 1, "release": 1, "extend": 1, "result": 1, "forfeit": 1, "withdraw": 1,
        "seat": 1, "assign": 1, "replay": 1, "leg-settings": 1, "change-seat": 1, "claim-seat": 1,
        "reinstate": 1, "season-dates": 1, "close-problem": 1, "reviewed": 1, "align-dates": 1, "playoffs": 1, "directors": 1},

    actionLabel: {"void": "Void", "void-pairing": "Void", "swap": "Swap sides", "swap-sides": "Swap sides",
        "release": "Release table", "release-table": "Release table", "auto-release": "Table freed by GEMP",
        "extend": "Extension", "extension": "Extension", "result": "Result set", "forfeit": "Forfeit",
        "withdraw": "Drop", "seat": "Give seat", "take-seat": "Give seat", "assign": "Assigned game",
        "replay": "Replay ordered", "leg-settings": "Format settings", "seat-change": "Seat change",
        "reinstate": "Reinstated", "season-dates": "Season dates", "seat-claimed": "Seat claimed",
        "change-seat": "Seat change", "claim-seat": "Seat claimed", "game-result": "Game finished",
        "concede": "Conceded before play", "problem": "Problem reported", "problem-closed": "Problem closed",
        "close-problem": "Close the problem report", "reviewed": "Reviewed", "align-dates": "Dates matched to the Championship",
        "playoffs": "Publish the playoffs", "publish-playoffs": "Playoffs published", "directors": "Directors changed"},

    /**
     * Asks the director why, for changes that need it. Returns false when they cancel or leave it empty,
     * and puts the answer in fields.reason.
     */
    askReason: function (fields) {
        if (!LeaguePages.needsReason[fields.action] || (fields.reason && String(fields.reason).trim()))
            return true;
        var what = LeaguePages.actionLabel[fields.action] || fields.action;
        var answer = window.prompt(what + ": give a reason. Players and the audit log will show it.", "");
        if (answer == null || !String(answer).trim()) {
            window.alert("A reason is required, so nothing was changed.");
            return false;
        }
        fields.reason = String(answer).trim();
        return true;
    },

    when: function (millis) {
        if (!millis)
            return "";
        var date = new Date(Number(millis));
        return date.getFullYear() + "-" + LeaguePages.pad(date.getMonth() + 1) + "-" + LeaguePages.pad(date.getDate())
            + " " + LeaguePages.pad(date.getHours()) + ":" + LeaguePages.pad(date.getMinutes());
    },

    /**
     * Changes a player made themselves: named by account, not "Director". A problem report is shown by
     * gameNotes until the director answers it, so it is not repeated as the last change.
     */
    playerActions: {"concede": 1, "problem": "skip"},

    /** Each cell knows the head of its column: a phone shows a row as a card, without the heads (leagues.css). */
    labelCells: function (table) {
        var heads = table.find("th").map(function () { return $(this).text(); });
        table.find("tr").each(function () {
            $(this).children("td:not([colspan])").each(function (i) {
                if (heads[i])
                    $(this).attr("data-label", heads[i]);
            });
        });
        return table.addClass("league-cards");
    },

    /** Under a game: the last director change and its reason, so players see why (#1431 R2). */
    changeNote: function (game) {
        var change = game.lastChange;
        if (!change || !change.reason)
            return null;
        var byPlayer = LeaguePages.playerActions[change.action];
        if (byPlayer === "skip")
            return null;
        var who = change.actor === "GEMP" ? "GEMP" : byPlayer ? change.actor : "Director";
        var label = LeaguePages.actionLabel[change.action] || change.action;
        return $("<div class='league-change'></div>").css({color: "#a5b4fc", fontSize: "85%"})
            .text(who + ": " + label + (change.reason && change.reason !== label ? " \u2014 " + change.reason : ""));
    },

    /** Replay links for games a director sent back for a replay. */
    earlierLinks: function (game) {
        if (!game.earlier || !game.earlier.length)
            return null;
        var box = $("<div></div>").css({fontSize: "85%", color: "#8d8d96"}).text("Earlier game: ");
        $.each(game.earlier, function (i, old) {
            var replay = old.aReplay || old.bReplay;
            if (replay)
                box.append(LeaguePages.replayLink(replay, "replay " + (i + 1))).append(" ");
            else
                box.append(document.createTextNode("#" + old.game + " "));
        });
        return box;
    },

    /** Anybody with the link can watch a replay. These pages and the hall's Events tab lie in different folders. */
    replayLink: function (replay, words) {
        return $("<a></a>").attr("href", GEMP_UI_ROOT + "game.html?replayId=" + encodeURIComponent(replay)).text(words || "Replay");
    },

    overdueBadge: function () {
        return $("<span class='league-overdue'></span>").css({background: "#5b1a1a", color: "#fca5a5", padding: "0 6px", borderRadius: "3px", fontSize: "85%"}).text("Overdue");
    },

    dateRange: function (start, end) {
        return LeaguePages.weekText(start) + " to " + LeaguePages.weekText(end);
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
        // All games in every case: the lists above them choose, and the address can name a player
        url: LeaguePages.eventUrl(this.server, this.eventId, "all"),
        cache: false,
        dataType: "json",
        success: function (body) {
            that.player = player;
            that.show(body);
        },
        error: function () { that.container.html("<p>This league could not be loaded.</p>"); }
    });
};

LeagueUI.prototype.show = function (body) {
    var that = this;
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
    // Of what is chosen in the lists below, as the address says it
    var copy = $("<p></p>").appendTo(root), eventId = this.eventId;
    this.drawCopy = function () {
        copy.empty().append(copyLinkButton(eventPageUrl("lr" + eventId, that.player && that.player !== "all" ? that.player : null)));
    };
    this.drawCopy();
    var over = $.grep((body && body.games) || [], function (game) { return game.state === "PLAYED"; }).length;
    if (over)
        root.append($("<p></p>").append($("<a>The decks of these games</a>").attr("href", GEMP_UI_ROOT + "decks.html?event=lr" + encodeURIComponent(this.eventId))));
    root.append(LeaguePages.noticesBox(this.server, body && body.id != null ? [body.id] : null));
    root.append(this.leaguePanel(body || {}));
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
    var eventIds = $.map(details, function (detail) { return detail ? detail.id : null; });
    if (this.leagueName && details.length === 1 && details[0]) {
        this.container.empty().append(LeaguePages.noticesBox(this.server, eventIds)).append(this.leaguePanel(details[0]));
        return;
    }
    var root = $("<div></div>");
    root.append($("<h1></h1>").text("Leagues"));
    root.append(LeaguePages.noticesBox(this.server, this.leagueName ? eventIds : null));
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

/** "How scoring works" (#1434 R3): two or three short lines from the event's settings. */
LeaguePages.scoringBox = function (body) {
    var lines = (body && body.scoring) || ["Equal records are ordered by differential, then lost-pile differential, then at random."];
    var box = $("<div class='league-scoring'></div>").css({fontSize: "85%", color: "#8d8d96", margin: "0 0 6px"});
    $.each(lines, function (i, line) { box.append($("<div></div>").text(line)); });
    return box;
};

/**
 * The director's playoff controls (#1434 R2): which ties need a playoff, and a button that publishes the playoff
 * games once the season is played, or why it can't yet.
 */
LeaguePages.playoffControls = function (body, direct, note) {
    var box = $("<div class='league-playoffs'></div>").css({margin: "8px 0"});
    var ties = (body && body.playoffTies) || [];
    var label = $("<b></b>").text("Playoffs: ");
    box.append(label);
    if (!ties.length)
        box.append(document.createTextNode("no tie needs one. "));
    $.each(ties, function (i, tie) {
        box.append(document.createTextNode("place " + tie.place + ": " + (tie.players || []).join(", ") + ". "));
    });
    var hasPlayoffGames = false;
    $.each((body && body.games) || [], function (i, game) {
        if (game.playoff && game.state !== "VOID")
            hasPlayoffGames = true;
    });
    if (body && body.playoffBlocker) {
        if (!hasPlayoffGames || body.playoffBlocker.indexOf("already") < 0)
            box.append($("<span></span>").css({color: "#8d8d96"}).text("(" + body.playoffBlocker + ")"));
    } else {
        var publish = $("<button type='button'>Publish playoffs</button>");
        publish.bind("click", function () { direct({action: "playoffs"}, note); });
        box.append(publish);
    }
    return box;
};

/** The league's directors, editable by a director (#1428 R4). */
LeaguePages.directorList = function (body, direct, note) {
    var box = $("<div class='league-directors'></div>").css({margin: "8px 0"});
    var input = $("<input type='text' size='40' aria-label='Directors'>").val(((body && body.directors) || []).join(", "));
    var save = $("<button type='button'>Save directors</button>");
    save.bind("click", function () { direct({action: "directors", names: input.val()}, note); });
    return box.append($("<b></b>").text("Directors: ")).append(input).append(" ").append(save);
};

/**
 * The viewer's league notices (#1437 R1), newest first. Only notices for the given events when eventIds is set.
 * "Mark as read" clears the Hall badge.
 */
LeaguePages.noticesBox = function (server, eventIds) {
    var box = $("<div class='league-notices'></div>").css({margin: "0 0 12px"});
    $.ajax({
        type: "GET",
        url: server + "/lr-event/notices",
        cache: false,
        dataType: "json",
        data: {participantId: typeof getUrlParam === "function" ? getUrlParam("participantId") : null},
        success: function (body) {
            var list = $.grep((body && body.notices) || [], function (n) {
                return !eventIds || $.inArray(n.eventId, eventIds) >= 0;
            });
            if (!list.length)
                return;
            var fresh = $.grep(list, function (n) { return n["new"]; }).length;
            var head = $("<div></div>").css({fontWeight: "bold", marginBottom: "4px"})
                .text("Notices" + (fresh ? " (" + fresh + " new)" : ""));
            box.append(head);
            var ul = $("<ul></ul>").css({margin: "0 0 4px 18px", padding: 0});
            $.each(list.slice(0, 8), function (i, n) {
                var li = $("<li></li>").text(LeaguePages.when(n.at) + " · " + n.text);
                if (n["new"])
                    li.css({color: "#fde68a"});
                ul.append(li);
            });
            box.append(ul);
            if (fresh) {
                var read = $("<button type='button'>Mark as read</button>");
                read.bind("click", function () {
                    $.ajax({
                        type: "POST",
                        url: server + "/lr-event/notices/seen",
                        data: {participantId: typeof getUrlParam === "function" ? getUrlParam("participantId") : null},
                        dataType: "json",
                        complete: function () {
                            head.text("Notices");
                            ul.find("li").css({color: ""});
                            read.remove();
                            LeaguePages.noticeBadge(server);
                        }
                    });
                });
                box.append(read);
            }
        }
    });
    return box;
};

/** A count of new league notices on the Hall's Events tab (#1437 R1). */
LeaguePages.noticeBadge = function (server) {
    var tab = $("#tab-events a");
    if (!tab.length)
        return;
    $.ajax({
        type: "GET",
        url: server + "/lr-event/notices",
        cache: false,
        dataType: "json",
        data: {participantId: typeof getUrlParam === "function" ? getUrlParam("participantId") : null},
        success: function (body) {
            tab.find(".league-notice-badge").remove();
            var count = (body && body.unseen) || 0;
            if (count > 0) {
                tab.append($("<span class='league-notice-badge'></span>").text(count)
                    .attr("title", count + " new league notice" + (count === 1 ? "" : "s"))
                    .css({marginLeft: "6px", border: "1px solid", color: "#fff", borderRadius: "9px",   // the tab's icon filter makes all of it white
                        padding: "0 6px", fontSize: "80%", fontWeight: "bold"}));
            }
        }
    });
};

$(function () {
    if ($("#tab-events").length && typeof GEMP_SERVER !== "undefined")
        LeaguePages.noticeBadge(GEMP_SERVER);
});

/** Standings for everyone: wins, losses, and tokens left (#1426 test finding 2). */
LeaguePages.standingsTable = function (body) {
    var rows = (body && body.standings) || [];
    var box = $("<div class='league-standings'></div>");
    if (!rows.length)
        return box;
    box.append($("<h3></h3>").text("Standings"));
    box.append(LeaguePages.scoringBox(body));
    var table = $("<table class='standings'></table>");
    var head = $("<tr></tr>").append($("<th></th>").text("#")).append($("<th></th>").text("Player"))
        .append($("<th></th>").text("Wins")).append($("<th></th>").text("Losses"))
        .append($("<th></th>").text("Differential").attr("title", "Tie-break: the winner's differential, added up over GEMP games"))
        .append($("<th></th>").text("Lost pile").attr("title", "Second tie-break: lost-pile differential"))
        .append($("<th></th>").text("Tokens left"));
    if (body.director)
        head.append($("<th></th>").text("Conceded").attr("title", "Games conceded before play. More than 3 alerts you."));
    table.append(head);
    $.each(rows, function (i, row) {
        var tr = $("<tr></tr>");
        if (body.you && row.player === body.you)
            tr.css({outline: "1px solid #8ecbff"});
        tr.append($("<td></td>").text(i + 1))
            .append($("<td></td>").append($("<a></a>").attr("href", LeaguePages.withParticipant(eventPageUrl("lr" + body.id, row.player))).text(row.player))
                .append(document.createTextNode(row.seatOpen ? " (dropped · seat open)" : row.withdrawn ? " (withdrawn)" : "")))
            .append($("<td></td>").text(row.wins))
            .append($("<td></td>").text(row.losses))
            .append($("<td></td>").text(row.differential != null ? row.differential : 0))
            .append($("<td></td>").text(LeaguePages.signed(row.lostPile)))
            .append($("<td></td>").text(row.extensions));
        if (body.director)
            tr.append($("<td></td>").text(row.concedes || 0).css(row.concedes > 3 ? {color: "#fca5a5"} : {}));
        table.append(tr);
    });
    return box.append(table);
};

LeagueUI.prototype.leaguePanel = function (body) {
    var that = this;
    var box = $("<div></div>");
    LeaguePages.learnFormats(body);
    box.append(LeaguePages.standingsTable(body));
    var games = body.games || [];
    var who = $("<select aria-label='Player'></select>");
    var me = body.you || "";
    that.placeholders = LeagueRoster.placeholderNames(body);
    who.append($("<option></option>").attr("value", "all").text("Everyone"));
    $.each(body.players || [], function (i, player) {
        var name = player.name || player;
        var option = $("<option></option>").attr("value", name)
            .text(name + (name === me ? " (you)" : "") + (that.placeholders[name] ? " (no GEMP account yet)" : ""));
        if (name === me)
            option.attr("selected", "selected");
        who.append(option);
    });
    // The page of one league: its address can name a player, also one who has left
    if (that.eventId && that.player) {
        var known = false;
        who.children().each(function () { known = known || this.value === that.player; });
        if (!known)
            who.append($("<option></option>").attr("value", that.player).text(that.player));
        who.val(that.player);
    }
    var format = $("<select aria-label='Format'></select>").append($("<option></option>").attr("value", "all").text("All formats"));
    var seen = {};
    $.each(games, function (i, game) {
        var name = LeaguePages.formatName(game.format);
        if (name && !seen[name]) {
            seen[name] = true;
            format.append($("<option></option>").attr("value", name).text(name));
        }
    });
    var status = $("<select aria-label='Games'></select>");
    status.append($("<option></option>").attr("value", "all").text("All games"));
    status.append($("<option></option>").attr("value", "open").text("Still to play"));
    status.append($("<option></option>").attr("value", "done").text("Finished"));
    var summary = $("<span></span>").css("marginLeft", "12px");
    var tableHost = $("<div></div>");
    function draw() {
        tableHost.empty().append(that.gamesTable(games, who.val(), format.val(), status.val(), summary, body));
    }
    who.bind("change", function () {
        that.player = who.val();
        if (that.eventId && window.history.replaceState)
            window.history.replaceState(null, "", LeaguePages.withParticipant("league.html?event=" + encodeURIComponent(that.eventId) + "&player=" + encodeURIComponent(that.player)));
        if (that.drawCopy)
            that.drawCopy();
        draw();
    });
    format.bind("change", draw);
    status.bind("change", draw);
    if (body.formats && body.formats.length) {
        var formats = $("<ul class='league-formats'></ul>").css({margin: "0 0 10px", paddingLeft: "18px", color: "#c8c8d0"});
        $.each(body.formats, function (i, leg) {
            formats.append($("<li></li>").text(LeaguePages.formatName(leg.code) + " \u00b7 "
                + LeaguePages.dateRange(leg.windowStart, leg.windowEnd) + (leg.settings ? " \u00b7 " + leg.settings : "")));
        });
        box.append(formats);
    }
    box.append($("<p></p>").text("Player ").append(who).append(" Format ").append(format).append(" Games ").append(status).append(summary));
    box.append(tableHost);
    draw();
    return box;
};

LeagueUI.prototype.gamesTable = function (games, who, formatName, status, summary, body) {
    var that = this;
    body = body || {};
    var personal = who && who !== "all";
    var placeholders = this.placeholders || {};
    var filtered = [];
    var i;
    for (i = 0; i < games.length; i++) {
        var game = games[i];
        // One that the director has taken out is only there with the reason
        if (game.state === "VOID" && !LeaguePages.changeNote(game))
            continue;
        if (formatName !== "all" && LeaguePages.formatName(game.format) !== formatName)
            continue;
        if (personal && game.playerA !== who && game.playerB !== who)
            continue;
        var done = game.state === "PLAYED" || game.state === "FORFEIT" || game.state === "VOID";
        if (status === "done" && !done)
            continue;
        if (status === "open" && done)
            continue;
        filtered.push(game);
    }
    var wins = 0;
    var losses = 0;
    var table = $("<table class='league-games'></table>").css("width", "100%");
    var head = $("<tr></tr>")
        .append($("<th></th>").text("Week"))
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
    var overdue = false, cancelled = false;
    function person(name, side, won, played, replay, pairingId) {
        var nameCell = $("<td></td>");
        if (played) {
            nameCell.append($("<a></a>")
                .attr("href", GEMP_UI_ROOT + "includes/league-game.html?pairing=" + encodeURIComponent(pairingId))
                .text(name));
        } else {
            nameCell.text(name);
        }
        if (placeholders[name])
            nameCell.append($("<br>")).append($("<span></span>").css({color: "#fcd34d", fontSize: "85%"}).text("no GEMP account yet"));
        var sideCell = $("<td></td>").text(side);
        var resultCell = $("<td></td>");
        if (!played) {
            resultCell.text(cancelled ? "Cancelled" : "Not yet played").css("color", "#8d8d96");
            if (overdue)
                resultCell.append(" ").append(LeaguePages.overdueBadge());
        } else {
            resultCell.text(won ? "Win" : "Loss");
            if (replay)
                resultCell.append(" ").append(LeaguePages.replayLink(replay).css("whiteSpace", "nowrap").attr("title", "Watch the game as " + name + " saw it"));
        }
        return [nameCell, sideCell, resultCell];
    }
    $.each(filtered, function (index, game) {
        var played = game.state === "PLAYED" || game.state === "FORFEIT";
        cancelled = game.state === "VOID";
        overdue = !!game.overdue && !cancelled;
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
            row.append($("<td class='league-record'></td>").text(played ? (wins + "\u2013" + losses) : ""));
        var notes = LeaguePages.gameNotes(game);
        var yours = body.you && (game.playerA === body.you || game.playerB === body.you);
        if (yours)
            notes = notes.add(LeaguePages.playerButtons(that.server, body, game, function () {
                if (that.eventId)
                    that.load(that.player);
                else
                    that.showIndex();
            }));
        if (notes.length)
            row.children().eq(1).append(notes);
        table.append(row);
        var note = LeaguePages.changeNote(game);
        var earlier = LeaguePages.earlierLinks(game);
        if (note || earlier) {
            var extra = $("<td></td>").attr("colspan", personal ? 9 : 8);
            if (note) extra.append(note);
            if (earlier) extra.append(earlier);
            table.append($("<tr class='league-change-row'></tr>").append($("<td></td>")).append(extra.attr("colspan", personal ? 8 : 7)));
        }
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
    LeaguePages.learnFormats(body);
    var root = $("<div></div>");
    var title = body.eventName || "League game";
    document.title = title;
    root.append($("<h1></h1>").text(title));
    root.append($("<p></p>").append(body.eventId ? $("<a>All games of this league</a>").attr("href", LeaguePages.withParticipant("league.html?event=" + encodeURIComponent(body.eventId) + "&player=all"))
        : $("<a></a>").attr("href", "league.html").text("Leagues")));
    var bits = [];
    if (body.format)
        bits.push(LeaguePages.formatName(body.format));
    var week = LeaguePages.weekText(body.week);
    if (!week && body.windowStart != null)
        week = LeaguePages.weekText(body.windowStart);
    if (week)
        bits.push(week);
    if (body.result)
        bits.push(body.result + " won");
    if (bits.length)
        root.append($("<p></p>").text(bits.join(" · ")));
    var seats = body.seats || [];
    if (seats.length === 2)
        document.title = seats[0].name + " and " + seats[1].name + " - " + title;
    if (body.id != null && body.eventId)
        root.append($("<p></p>").append(copyLinkButton(eventPageUrl("lr" + body.eventId, null, body.id))));
    root.append($("<div></div>").append(LeaguePages.gameNotes(body)).append(LeaguePages.changeNote(body) || $()));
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
            cell.append($("<p></p>").append(body.eventId ? $("<a></a>").attr("href", LeaguePages.withParticipant(eventPageUrl("lr" + body.eventId, seat.name))).text(seat.name) : document.createTextNode(seat.name)));
        if (seat.cards && seat.cards.length) {
            var list = $("<div class='league-deck'></div>");
            $.each(seat.cards, function (g, group) {
                list.append($("<div></div>").css({fontWeight: "bold", marginTop: "6px"}).text(group.type + " (" + group.total + ")"));
                $.each(group.cards || [], function (c, card) {
                    list.append($("<div></div>").text(card.count + "x " + card.title));
                });
            });
            cell.append(list);
        } else if (seat.deck) {
            cell.append($("<pre class='league-deck'></pre>").text(seat.deck));
        } else {
            cell.append($("<p></p>").css({color: "#8d8d96"}).text(body.state === "FORFEIT" ? "This game was not played." : body.state === "PLAYED" ? "No deck was saved." : "The deck shows here once the game is finished."));
        }
        if (seat.replay != null && String(seat.replay) !== "") {
            cell.append($("<p></p>").append(LeaguePages.replayLink(seat.replay)));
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
    LeaguePages.learnFormats(body);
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
    var note = $("<p class='league-note' role='status'></p>");
    root.append(note);
    if (body.director) {
        var director = this;
        root.append(this.attentionPanel(body, note));
        root.append(LeagueRoster.panel(this.server, this.eventId, body, function () { director.load(); }));
        root.append(this.directorPanel(body, note));
        root.append(this.formatPanel(body, note));
    } else {
        root.append("<p>You are not a director of this league.</p>");
    }
    root.append($("<h2></h2>").text("Games"));
    root.append(this.gamesTable(body, note));
    if (body.director)
        root.append(this.auditPanel(body));
    this.container.empty().append(root);
};

/** Overdue games and tables GEMP freed on its own, so the director is told (#1432 R3, R4). */
LeagueDirectorUI.prototype.attentionPanel = function (body, note) {
    var that = this;
    var items = body.attention || [];
    var panel = $("<div class='league-attention'></div>").css({border: "1px solid #7c2d12", background: "#1f1410", padding: "8px 12px", margin: "10px 0"});
    panel.append($("<h2></h2>").css("marginTop", "0").text("Needs attention (" + items.length + ")"));
    if (!items.length) {
        panel.css({borderColor: "#2a2a32", background: "transparent"});
        panel.append($("<p></p>").text("Nothing overdue, and no table was freed in the last two weeks."));
        return panel;
    }
    var list = $("<ul></ul>");
    $.each(items, function (i, item) {
        var line = $("<li></li>");
        if (item.kind === "overdue")
            line.append(LeaguePages.overdueBadge()).append(" ").append(document.createTextNode(item.game + " \u00b7 deadline was " + LeaguePages.weekText(Number(item.deadline) - 12 * 60 * 60 * 1000)));
        else if (item.kind === "problem" || item.kind === "review") {
            var label = item.kind === "problem" ? "Problem reported" : "Won on time";
            line.append($("<span></span>").css({color: "#fdba74"}).text(label)).append(document.createTextNode(" " + (item.game || "") + " \u00b7 " + LeaguePages.when(item.at)));
            if (item.kind === "problem")
                $.each(item.notes || [], function (j, text) {
                    line.append($("<div></div>").css({fontSize: "90%", color: "#e5e5ea"}).text(text));
                });
            else
                line.append($("<div></div>").css({fontSize: "90%", color: "#e5e5ea"}).text((item.winner || "") + " won: " + (item.reason || "")));
            var replay = item.aReplay || item.bReplay;
            if (replay)
                line.append(LeaguePages.replayLink(replay)).append(" ");
            line.append(that.attentionButtons(item, note));
        } else if (item.kind === "concedes")
            line.append($("<span></span>").css({color: "#fca5a5"}).text("Concedes"))
                .append(document.createTextNode(" " + item.player + " has conceded " + item.count + " games before play. The rules let you remove them (not required)."));
        else
            line.append($("<span></span>").css({color: "#fcd34d"}).text("Table freed")).append(document.createTextNode(" " + (item.game || "") + " \u00b7 " + LeaguePages.when(item.at) + " \u00b7 " + (item.reason || "")));
        list.append(line);
    });
    panel.append(list);
    panel.append($("<p></p>").css({fontSize: "85%", color: "#8d8d96"}).text("You decide what happens to an overdue game: extend it, set a result, a forfeit, or void it. For a problem report or a win on time, order a replay, award the win, or let the result stand."));
    return panel;
};

/** What a director can do about a problem report or a game won on time: replay, award, or close it. */
LeagueDirectorUI.prototype.attentionButtons = function (item, note) {
    var that = this;
    var box = $("<div></div>");
    function button(label, fields) {
        var control = $("<button type='button'></button>").text(label);
        control.bind("click", function () { that.direct(fields, note); });
        box.append(control).append(" ");
    }
    if (item.state !== "PUBLISHED")
        button("Order a replay", {action: "replay", pairingId: item.pairingId});
    if (item.playerA)
        button("Win " + item.playerA, {action: "result", pairingId: item.pairingId, winner: item.playerA});
    if (item.playerB)
        button("Win " + item.playerB, {action: "result", pairingId: item.pairingId, winner: item.playerB});
    if (item.kind === "problem")
        button("Close report", {action: "close-problem", pairingId: item.pairingId});
    else
        button("Result stands", {action: "reviewed", pairingId: item.pairingId});
    return box;
};

/** Every change to the league, newest first, with the reason (#1431 R5, #1433). */
LeagueDirectorUI.prototype.auditPanel = function (body) {
    var rows = body.audit || [];
    var panel = $("<div class='league-audit'></div>");
    panel.append($("<h2></h2>").text("Audit log"));
    var table = $("<table></table>").css("width", "100%");
    table.append($("<tr></tr>").append($("<th>When</th>")).append($("<th>Who</th>")).append($("<th>What</th>"))
        .append($("<th>Game</th>")).append($("<th>Before</th>")).append($("<th>After</th>")).append($("<th>Reason</th>")));
    $.each(rows, function (i, row) {
        table.append($("<tr></tr>")
            .append($("<td></td>").text(LeaguePages.when(row.at)))
            .append($("<td></td>").text(row.actor || ""))
            .append($("<td></td>").text(LeaguePages.actionLabel[row.action] || row.action || ""))
            .append($("<td></td>").text(row.game || ""))
            .append($("<td></td>").text(row.before || ""))
            .append($("<td></td>").text(row.after || ""))
            .append($("<td></td>").text(row.reason || "")));
    });
    if (!rows.length)
        table.append($("<tr></tr>").append($("<td colspan='7'></td>").text("No changes yet.")));
    panel.append(LeaguePages.labelCells(table));
    return panel;
};

LeagueDirectorUI.prototype.directorPanel = function (body, note) {
    var that = this;
    var panel = $("<div class='league-director'></div>");
    panel.append($("<h2></h2>").text("Director"));
    var week20 = $("<button type='button'>Fill week 20</button>");
    week20.bind("click", function () { that.direct({action: "week20"}, note); });
    panel.append(week20).append(" ");
    panel.append(LeaguePages.playoffControls(body, function (fields, n) { that.direct(fields, n); }, note));
    panel.append(LeaguePages.directorList(body, function (fields, n) { that.direct(fields, n); }, note));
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
    panel.append($("<p></p>").css({fontSize: "85%", color: "#8d8d96"}).text("Every change asks for a reason. Players see it on the game, and it goes in the audit log at the bottom."));
    return panel;
};

LeagueDirectorUI.prototype.formatPanel = function (body, note) {
    var that = this;
    var formats = body.formats || [];
    if (!formats.length)
        return $("<div></div>");
    var panel = $("<div></div>");
    panel.append($("<h2></h2>").text("Formats"));
    if (body.director) {
        var started = false;
        var first = null;
        $.each(formats, function (i, format) {
            if (format.started) started = true;
            if (first == null || format.windowStart < first) first = format.windowStart;
        });
        var dates = $("<p></p>").text("Season starts " + LeaguePages.weekText(first) + " ");
        if (!started) {
            var start = $("<input type='date' aria-label='The season starts on'>").val(LeaguePages.weekText(first));
            var move = $("<button type='button'>Move season</button>");
            move.bind("click", function () {
                that.direct({action: "season-dates", start: start.val()}, note);
            });
            dates.append(start).append(" ").append(move).append($("<span></span>").css({color: "#8d8d96", fontSize: "85%"})
                .text(" Pick a Monday. Every format and game moves with it. Only until the first game."));
        } else {
            dates.append($("<span></span>").css({color: "#8d8d96", fontSize: "85%"}).text("(fixed: games have started)"));
        }
        panel.append(dates);
        if (body.league === "Challenger League" && body.championshipId) {
            var align = $("<button type='button'>Match the Championship's dates</button>");
            align.bind("click", function () {
                that.direct({action: "align-dates", championshipId: body.championshipId}, note);
            });
            panel.append($("<p></p>").append(align).append($("<span></span>").css({color: "#8d8d96", fontSize: "85%"})
                .text(" The Challenger League plays each format in the same weeks as the Championship's Series. Formats that already have games keep their dates.")));
        }
    }
    $.each(formats, function (i, format) {
        var line = $("<p></p>").text(LeaguePages.formatName(format.code) + " (" + format.id + ") \u00b7 "
            + LeaguePages.dateRange(format.windowStart, format.windowEnd) + " \u00b7 ");
        if (format.gameMinutes) {
            var gameMinutes = $("<input type='number' min='10' max='180' size='4' aria-label='Minutes a side'>").css("width", "4.5em").val(format.gameMinutes);
            var decisionMinutes = $("<input type='number' min='1' max='30' size='3' aria-label='Minutes to act'>").css("width", "3.5em").val(format.decisionMinutes);
            line.append(gameMinutes).append(document.createTextNode(" min a side, ")).append(decisionMinutes).append(document.createTextNode(" min to act "));
            if (body.director && !format.started) {
                var save = $("<button type='button'>Save timers</button>");
                save.bind("click", function () {
                    that.direct({action: "leg-settings", legId: format.id, gameMinutes: gameMinutes.val(), decisionMinutes: decisionMinutes.val()}, note);
                });
                line.append(save).append(" ");
            } else {
                gameMinutes.attr("disabled", "disabled");
                decisionMinutes.attr("disabled", "disabled");
                line.append($("<span></span>").css({color: "#8d8d96", fontSize: "85%"}).text("(fixed: games have started) "));
            }
        }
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
        if (game.overdue)
            cell.append(LeaguePages.overdueBadge()).append(" ");
        if (game.tableOpen)
            cell.append(document.createTextNode("Table open "));
        cell.append(LeaguePages.gameNotes(game));
        if (body.director)
            cell.append(that.directorGame(game, note));
        var change = LeaguePages.changeNote(game);
        if (change)
            result.append(change);
        var earlier = LeaguePages.earlierLinks(game);
        if (earlier)
            result.append(earlier);
        if (game.log && game.log.length) {
            var history = $("<div class='league-history'></div>").css({fontSize: "85%", color: "#c8c8d0"}).hide();
            $.each(game.log, function (j, entry) {
                history.append($("<div></div>").text(LeaguePages.when(entry.at) + " \u00b7 " + entry.actor + " \u00b7 "
                    + (LeaguePages.actionLabel[entry.action] || entry.action) + (entry.reason ? " \u2014 " + entry.reason : "")
                    + (entry.before || entry.after ? " (" + (entry.before || "") + " \u2192 " + (entry.after || "") + ")" : "")));
            });
            var toggle = $("<a href='#'></a>").text("History (" + game.log.length + ")");
            toggle.bind("click", function (click) {
                click.preventDefault();
                history.toggle();
            });
            cell.append(toggle).append(history);
        }
        row.append(cell);
        table.append(row);
    });
    if (!games.length)
        table.append($("<tr></tr>").append($("<td></td>").text("No games.")));
    return LeaguePages.labelCells(table);
};

LeagueDirectorUI.prototype.directorGame = function (game, note) {
    var that = this;
    var box = $("<span></span>");
    function button(label, fields) {
        var control = $("<button type='button'></button>").text(label);
        control.bind("click", function () { that.direct(fields, note); });
        box.append(control).append(" ");
    }
    if (game.state === "VOID") {
        button("Replay", {action: "replay", pairingId: game.id});
        return box;
    }
    if (game.state === "PUBLISHED") {
        button("Swap sides", {action: "swap", pairingId: game.id});
        LeaguePages.extendButtons(game, function (fields) { that.direct(fields, note); }, box);
        if (game.tableOpen)
            button("Release table", {action: "release", pairingId: game.id});
    } else {
        button("Replay", {action: "replay", pairingId: game.id});
    }
    button("Win " + game.playerA, {action: "result", pairingId: game.id, winner: game.playerA});
    button("Win " + game.playerB, {action: "result", pairingId: game.id, winner: game.playerB});
    button("Forfeit " + game.playerA, {action: "forfeit", pairingId: game.id, winner: game.playerB});
    button("Void", {action: "void", pairingId: game.id});
    return box;
};

/**
 * The director's Extend buttons. A director extension costs the player nothing; the director can instead
 * spend the player's own token when the player asked for one (#1426 test finding 3).
 */
LeaguePages.extendButtons = function (game, direct, box) {
    $.each([game.playerA, game.playerB], function (i, name) {
        var control = $("<button type='button'></button>").text("Move " + name + "'s week");
        control.bind("click", function () {
            var kind = window.prompt("Move " + name + "'s game by a week.\n\n"
                + "1 = A week later, director extension (no token: costs " + name + " nothing)\n"
                + "2 = A week later, using " + name + "'s own token (counts against their 3 a year)\n"
                + "3 = A week earlier, director extension (no token)\n"
                + "4 = A week earlier, using " + name + "'s own token", "1");
            if (kind == null)
                return;
            kind = $.trim(kind);
            if (kind !== "1" && kind !== "2" && kind !== "3" && kind !== "4") {
                window.alert("Type 1, 2, 3 or 4, so nothing was changed.");
                return;
            }
            direct({action: "extend", pairingId: game.id, player: name,
                kind: kind === "2" || kind === "4" ? "token" : "director", move: kind === "3" || kind === "4" ? "early" : "late"});
        });
        box.append(control).append(" ");
    });
};

LeagueDirectorUI.prototype.direct = function (fields, note) {
    var that = this;
    if (!LeaguePages.askReason(fields))
        return;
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

/**
 * The director's roster (swccg-guild/work#1431, Bill 12 Dec 2026): every seat, who is in it, and a Change
 * button. A seat is a place in the schedule; its games and record stay with it whoever sits there. A name
 * with no GEMP account is a placeholder, whose games wait until the director links an account.
 * Used by the Events tab director view (championshipUi.js) and league-director.html. jQuery 1.6 safe.
 */
var LeagueRoster = {
    amber: {background: "#3a2e0a", color: "#fcd34d"},

    /** Names of seats that are placeholders, for marking them in schedules. */
    placeholderNames: function (body) {
        var names = {};
        $.each((body && body.roster) || [], function (i, seat) {
            if (seat.placeholder && !seat.withdrawn)
                names[seat.name] = true;
        });
        return names;
    },

    panel: function (server, eventId, body, reload) {
        var roster = body.roster || [];
        var box = $("<div class='league-roster'></div>");
        box.append($("<h3></h3>").text("Roster"));
        var linked = 0, waiting = 0, i;
        for (i = 0; i < roster.length; i++) {
            if (roster[i].withdrawn)
                continue;
            if (roster[i].placeholder) waiting++; else linked++;
        }
        var summary = $("<p></p>").text(linked + " with a GEMP account");
        if (waiting)
            summary.append(" · ").append($("<span></span>").css(LeagueRoster.amber).css("padding", "0 6px")
                .text(waiting + (waiting === 1 ? " placeholder" : " placeholders") + ": their games wait for an account"));
        box.append(summary);
        var table = $("<table class='standings'></table>");
        var head = $("<tr></tr>")
            .append($("<th></th>").text("Seat"))
            .append($("<th></th>").text("Name in the league"))
            .append($("<th></th>").text("GEMP account"))
            .append($("<th></th>").text("Record"))
            .append($("<th></th>").text("Games left"));
        if (body.director)
            head.append($("<th></th>"));
        table.append(head);
        var editor = $("<div class='league-roster-editor'></div>");
        $.each(roster, function (index, seat) {
            var row = $("<tr></tr>");
            if (seat.placeholder && !seat.withdrawn)
                row.css(LeagueRoster.amber);
            row.append($("<td></td>").text(seat.number));
            row.append($("<td></td>").text(seat.name + (seat.held ? " (dropped · seat open)" : seat.withdrawn ? " (withdrawn)" : "")));
            var account = $("<td></td>");
            if (seat.placeholder)
                account.text("Placeholder · no account");
            else
                account.text("✓ " + seat.account);
            row.append(account);
            row.append($("<td></td>").text(seat.wins + "–" + seat.losses));
            row.append($("<td></td>").text(seat.gamesLeft));
            if (body.director) {
                var cell = $("<td></td>");
                if (!seat.withdrawn) {
                    var change = $("<button type='button'></button>").text(seat.placeholder ? "Link account" : "Change…");
                    change.bind("click", function () {
                        LeagueRoster.edit(server, eventId, seat, editor, reload);
                    });
                    cell.append(change);
                } else {
                    if (seat.held) {
                        var claim = $("<button type='button'>Seat a replacement…</button>");
                        claim.bind("click", function () {
                            LeagueRoster.edit(server, eventId, seat, editor, reload);
                        });
                        cell.append(claim).append(" ");
                    }
                    var back = $("<button type='button'>Reinstate</button>");
                    var said = $("<span></span>");
                    back.bind("click", function () {
                        if (window.confirm("Bring " + seat.name + " back into the league? Games already given away stay given. You'll be asked for a reason."))
                            LeaguePages.post(server, {action: "reinstate", eventId: eventId, seatId: seat.seatId}, said, reload);
                    });
                    cell.append(back).append(said);
                }
                row.append(cell);
            }
            table.append(row);
        });
        if (!roster.length)
            table.append($("<tr></tr>").append($("<td></td>").attr("colspan", 6).text("No seats yet.")));
        box.append(LeaguePages.labelCells(table)).append(editor);
        return box;
    },

    edit: function (server, eventId, seat, editor, reload) {
        var choice = null;
        editor.empty().css({border: "1px solid #666", padding: "10px 14px", margin: "10px 0"});
        editor.append($("<h3></h3>").text(seat.held
            ? "Who claims seat " + seat.number + "'s record and remaining games?"
            : "Who plays in seat " + seat.number + "?"));
        var now = $("<p></p>").text((seat.held ? "Dropped: " : "Now: ") + seat.name + (seat.placeholder ? " (placeholder, no GEMP account)" : " (GEMP account " + seat.account + ")"));
        editor.append(now);
        var inputId = "roster-name-" + seat.seatId;
        editor.append($("<label></label>").attr("for", inputId).text("GEMP account, or a placeholder name"));
        var input = $("<input type='text' size='28'>").attr("id", inputId).val(seat.placeholder && !seat.held ? seat.name : "");
        editor.append($("<p></p>").append(input));
        var results = $("<div></div>");
        var preview = $("<p></p>").css("color", "#9fd49f");
        var noteInput = $("<input type='text' size='40' placeholder='Reason for the change (required)'>");
        var message = $("<p class='league-note championship-note'></p>");
        var confirm = $("<button type='button'></button>").text("Save").attr("disabled", "disabled");
        var cancel = $("<button type='button'>Cancel</button>");
        editor.append(results).append(preview).append($("<p></p>").append(noteInput))
            .append($("<p></p>").append(confirm).append(" ").append(cancel)).append(message);

        function choose(next) {
            choice = next;
            if (!choice) {
                preview.text("");
                confirm.attr("disabled", "disabled").text("Save");
                return;
            }
            var games = seat.gamesLeft + (seat.gamesLeft === 1 ? " game" : " games");
            if (choice.account) {
                var text = "Seat " + seat.number + " will be played by GEMP account " + choice.account
                    + ". Its record (" + seat.wins + "–" + seat.losses + ") and its " + games
                    + " left stay as they are, and the schedule and standings will show “" + choice.account
                    + "”. “" + seat.name + "” stays in this seat's history.";
                if (choice.league)
                    text += " Note: " + choice.account + " is also in " + choice.league + ".";
                preview.text(text);
                confirm.removeAttr("disabled").text("Put " + choice.account + " in seat " + seat.number);
            } else {
                preview.text("Seat " + seat.number + " will be held by the placeholder “" + choice.placeholder
                    + "”. Its record and " + games + " stay with the seat; its games wait until you link a GEMP account.");
                confirm.removeAttr("disabled").text("Use placeholder “" + choice.placeholder + "”");
            }
        }

        function option(label, detail, next) {
            var button = $("<button type='button'></button>").css({display: "block", margin: "4px 0", textAlign: "left"});
            button.text(label + (detail ? " · " + detail : ""));
            button.bind("click", function () {
                results.find("button").css("font-weight", "normal");
                button.css("font-weight", "bold");
                choose(next);
            });
            return button;
        }

        var timer = null;
        function search() {
            var typed = $.trim(input.val());
            choose(null);
            results.empty();
            if (typed.length < 2)
                return;
            results.text("Looking up “" + typed + "”…");
            $.ajax({
                type: "GET",
                url: server + "/lr-event/" + eventId + "/accounts",
                data: {q: typed, participantId: getUrlParam("participantId")},
                cache: false,
                dataType: "json",
                success: function (found) {
                    if ($.trim(input.val()) !== typed)
                        return;
                    results.empty();
                    var first = null;
                    if (found.exact) {
                        results.append($("<p></p>").text("GEMP account found:"));
                        first = option(found.exact.name, found.exact.league ? "in " + found.exact.league : "",
                            {account: found.exact.name, league: found.exact.league});
                        results.append(first);
                    } else {
                        results.append($("<p></p>").text("No GEMP account is called “" + typed + "”."
                            + ((found.matches || []).length ? " Close matches:" : "")));
                    }
                    if (found.exact && (found.matches || []).length)
                        results.append($("<p></p>").text("Other close names:"));
                    $.each(found.matches || [], function (i, match) {
                        results.append(option(match.name, match.league ? "in " + match.league : "",
                            {account: match.name, league: match.league}));
                    });
                    results.append(option("Use “" + typed + "” as a placeholder", "no GEMP account yet",
                        {placeholder: typed}));
                    if (first)
                        first.click();
                },
                error: function () { results.text("The account lookup failed."); }
            });
        }
        input.bind("keyup", function () {
            if (timer)
                clearTimeout(timer);
            timer = setTimeout(search, 300);
        });
        confirm.bind("click", function () {
            if (!choice)
                return;
            message.text("Saving…");
            var fields = {action: seat.held ? "claim-seat" : "change-seat", eventId: eventId, seatId: seat.seatId, note: noteInput.val(),
                participantId: getUrlParam("participantId")};
            if (choice.account) fields.account = choice.account; else fields.placeholder = choice.placeholder;
            $.ajax({
                type: "POST",
                url: server + "/lr-event/direct",
                data: fields,
                dataType: "json",
                success: function (answer) {
                    if (answer && answer.error)
                        message.text(answer.error);
                    else
                        reload();
                },
                error: function () { message.text("That could not be saved."); }
            });
        });
        cancel.bind("click", function () { editor.empty().css({border: "0", padding: "0"}); });

        var history = seat.history || [];
        if (history.length) {
            editor.append($("<h4></h4>").text("Seat history"));
            var list = $("<ul></ul>");
            $.each(history, function (i, line) {
                var when = new Date(line.at);
                var date = when.toLocaleDateString ? when.toLocaleDateString() : String(when);
                var what = line.action === "seat-added"
                    ? "Added as " + (line.to || seat.name) + (line.note === "placeholder" ? " (placeholder)" : "")
                    : line.action === "withdraw" ? "Dropped: " + (line.to || "")
                    : line.action === "reinstate" ? "Reinstated"
                    : line.action === "seat-claimed" ? "Seat claimed: " + (line.from || "?") + " → " + (line.to || "?")
                    : (line.from || "?") + " → " + (line.to || "?");
                var by = line.actor && line.actor !== "roster" ? " · by " + line.actor : "";
                var note = line.note && line.note !== "placeholder" && line.action !== "withdraw" ? " · " + line.note : "";
                list.append($("<li></li>").text(date + " · " + what + by + note));
            });
            editor.append(list);
        }
        if (seat.placeholder)
            search();
        input.focus();
    }
};
