/*
 * event.html: one tournament or league for anybody, without a sign-in (GET /eventHistory/event, docs/event-page.md).
 *
 *   event.html?event=<id>                  the standings and every game
 *   event.html?event=<id>&player=<name>    one player's games, record and deck
 *   event.html?event=<id>&game=<id>        one game
 *
 * The id is that of a tournament, or "league-" and the code of a league. The Players Championship and the Challenger League ("lr3") have
 * a page of their own (leagueUi.js), and this one leads there. Every view has its own address, so each is a plain link.
 * What a player or an event is called is only ever set as text.
 */
var EventPage = function (root) {
    var asked = new URLSearchParams(location.search), that = this;
    this.root = root;
    this.id = asked.get("event") || "";
    this.player = asked.get("player");
    this.game = asked.get("game");
    if (/^lr\d+$/.test(this.id)) {
        location.replace(eventPageUrl(this.id, this.player, this.game));
        return;
    }
    if (!this.id) {
        this.failed("No event was given", "The link is not complete.");
        return;
    }
    $.ajax({
        type: "GET", url: GEMP_SERVER + "/eventHistory/event", cache: false, dataType: "json", data: {id: this.id},
        success: function (event) { that.show(event); },
        error: function (xhr) {
            if (xhr.status === 404)
                that.failed("This event is not here", "It may be a private event, or the link is not complete.");
            else
                that.failed("This event could not be loaded", "Please try again in a moment.");
        }
    });
};

EventPage.MONTHS = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];

EventPage.date = function (millis) {
    var day = new Date(millis);
    return day.getUTCDate() + " " + EventPage.MONTHS[day.getUTCMonth()] + " " + day.getUTCFullYear();
};

EventPage.count = function (number, word) {
    return number + " " + word + (number === 1 ? "" : "s");
};

EventPage.round = function (game) {
    return typeof game.round === "number" ? "Round " + game.round : game.round;
};

/** What is known of a game besides who won it: "Han conceded. 24 Dec 2026" */
EventPage.about = function (game) {
    var text = {bye: "No opponent this round. It counts as a win.", now: "This game is not finished yet.", none: "This game has no result."}[game.state];
    return [text, game.why, game.at ? EventPage.date(game.at) : null].filter(Boolean).join(" ");
};

EventPage.record = function (row) {
    return row.won + (row.won === 1 ? " win, " : " wins, ") + row.lost + (row.lost === 1 ? " loss" : " losses");
};

EventPage.prototype.failed = function (title, text) {
    document.title = title + " - Gemp-Swccg";
    this.root.attr("aria-busy", "false").empty().append($("<h1></h1>").text(title), $("<p role='alert'></p>").text(text), this.ways());
};

/** The link to what is shown now. */
EventPage.prototype.copy = function () {
    return $("<p></p>").append(copyLinkButton(this.url(this.player && !this.game ? this.player : null, this.game)));
};

/** The links at the end of every view. */
EventPage.prototype.ways = function () {
    return $("<nav aria-label='More'></nav>").append($("<a href='decks.html'>Find decks</a>"), $("<a href='hall.html'>Game Hall</a>"));
};

EventPage.prototype.url = function (player, game) {
    return eventPageUrl(this.id, player, game);
};

EventPage.prototype.name = function (player) {
    return $("<a></a>").attr("href", this.url(player)).text(player);
};

EventPage.prototype.show = function (event) {
    var that = this, found;
    this.event = event;
    if (this.game) {
        found = $.grep(event.games, function (one) { return String(one.id) === that.game; })[0];
        if (!found)
            return this.failed("This game is not here", "The link is not complete.");
        this.showGame(found);
    } else if (this.player) {
        found = $.grep(event.standings, function (one) { return one.player === that.player; })[0];
        if (!found)
            return this.failed("This player is not in the event", "The player may have another name now.");
        this.showPlayer(found);
    } else
        this.showEvent();
    this.root.attr("aria-busy", "false");
};

EventPage.prototype.title = function (text) {
    document.title = (text ? text + " - " : "") + this.event.name + " - Gemp-Swccg";
};

/** "12 May 2026 · Open · 8 players · Finished" */
EventPage.prototype.facts = function () {
    var event = this.event, dates = event.start ? EventPage.date(event.start) : null;
    if (dates && event.end && EventPage.date(event.end) !== dates)
        dates += " to " + EventPage.date(event.end);
    return [dates, event.format + (event.options ? " (" + event.options + ")" : ""), EventPage.count(event.standings.length, "player"),
        event.over ? "Finished" : event.kind === "league" ? "Going on" : event.round ? "Going on, round " + event.round : "Not started yet"].filter(Boolean).join(" \u00b7 ");
};

EventPage.prototype.showEvent = function () {
    var event = this.event, that = this;
    this.title();
    this.root.empty().append($("<h1></h1>").text(event.name), $("<p class='ep-facts'></p>").text(this.facts()), this.copy());
    if (event.decks)
        this.root.append($("<p class='ep-ways'></p>").append($("<a>The decks of this event</a>").attr("href", "decks.html?event=" + encodeURIComponent(event.id))));

    this.root.append("<h2>Standings</h2>");
    var column = function (title, key, long) { return {title: title, long: long, value: function (row) { return row[key]; }}; };
    var columns = [column("#", "standing", "Place"), {title: "Player", value: function (row) {
        return $("<span></span>").append(that.name(row.player), row.dropped ? " (left early)" : "");
    }}, column("Points", "points"), column("Won", "won"), column("Lost", "lost")];
    if ($.grep(event.standings, function (row) { return row.opponentWin != null; }).length)
        columns.push(column("Opp.", "opponentWin", "How many of their games the opponents have won"));
    if (event.kind === "made")
        columns.push(column("Diff.", "differential", "The Life Force that was left in the games they won"));
    this.root.append(event.standings.length ? EventDrawer.standingsTable(event.standings, columns, false) : $("<p>Nobody is in it yet.</p>"));

    // What a short head means: a finger can't ask for its title
    $.each(columns, function (i, one) {
        if (one.long && event.standings.length && one.title !== "#")
            that.root.append($("<p class='ep-short'></p>").text(one.title + " " + one.long + "."));
    });
    this.root.append("<h2>Games</h2>");
    if (!event.games.length)
        this.root.append("<p>No game has been played yet.</p>");
    this.games(event.games, null);
    this.end();
};

/** The games under their rounds. player: whose games these are, or null for everybody's */
EventPage.prototype.games = function (games, player) {
    var that = this, round = null, list = null;
    $.each(games, function (i, game) {
        if (!list || game.round !== round) {
            round = game.round;
            that.root.append($(player ? "<h2 class='ep-round'></h2>" : "<h3></h3>").text(EventPage.round(game)));
            list = $("<ul class='ep-games'></ul>").appendTo(that.root);
        }
        list.append(that.row(game, player));
    });
};

/** Who won against whom, and with which side. */
EventPage.prototype.words = function (game, first) {
    var that = this, box = $("<span class='ep-who'></span>");
    var one = function (name) {
        var side = game.sides ? (name === game.dark ? " (Dark)" : " (Light)") : "";
        return $("<span></span>").append(that.name(name), side).toggleClass("ep-won", name === game.winner);
    };
    if (game.state === "bye")
        return box.append(one(game.dark), " had a bye");
    var left = first || game.winner || game.dark, right = left === game.dark ? game.light : game.dark;
    return box.append(one(left), !game.winner ? " and " : left === game.winner ? " won against " : " lost to ", one(right));
};

EventPage.prototype.row = function (game, player) {
    var row = $("<li></li>").append($("<div></div>").append(this.words(game, player), $("<span class='ep-how'></span>").text(EventPage.about(game))));
    if (game.state !== "bye")
        row.append($("<a class='ep-open'>Game</a>").attr({href: this.url(null, game.id), "aria-label": "Game: " + game.dark + " and " + game.light + ", " + EventPage.round(game)}));
    return row;
};

EventPage.prototype.back = function () {
    return $("<p class='ep-ways'></p>").append($("<a></a>").attr("href", this.url()).text(this.event.name));
};

/** The deck that a player had: the server only names it when it is public. */
EventPage.prototype.deck = function (row) {
    var href = row.deck ? "decks.html?deck=" + encodeURIComponent(row.deck)
        : row.plainDeck ? GEMP_SERVER + "/tournament/" + encodeURIComponent(this.id) + "/deck/" + encodeURIComponent(row.plainDeck) + "/html" : null;
    return href ? $("<p class='ep-ways'></p>").append($("<a></a>").attr("href", href).text("The deck of " + row.player)) : $();
};

EventPage.prototype.showPlayer = function (row) {
    var games = $.grep(this.event.games, function (game) { return game.dark === row.player || game.light === row.player; });
    this.title(row.player);
    this.root.empty().append(this.back(), $("<h1></h1>").text(row.player),
        $("<p class='ep-facts'></p>").text(["Place " + row.standing + " of " + this.event.standings.length, EventPage.record(row), EventPage.count(row.points, "point"),
            row.dropped ? "Left early" : null].filter(Boolean).join(" \u00b7 ")),
        this.copy(), this.deck(row));
    if (!games.length)
        this.root.append("<p>No game has been played yet.</p>");
    this.games(games, row.player);
    this.end();
};

EventPage.prototype.showGame = function (game) {
    var that = this, names = [game.dark, game.light].filter(Boolean);
    this.title(names.join(" and "));
    this.root.empty().append(this.back(), $("<h1></h1>").text(names.join(" and ")), $("<p class='ep-facts'></p>").text(EventPage.round(game)),
        $("<p></p>").append(this.words(game)), $("<p></p>").text(EventPage.about(game)), this.copy());
    $.each(this.event.standings, function (i, row) {
        if ($.inArray(row.player, names) >= 0)
            that.root.append(that.deck(row));
    });
    this.end();
};

/** What is not there, and why; and where to go from here. */
EventPage.prototype.end = function () {
    var event = this.event, note = event.kind === "tournament" && !event.over ? "The decks are public when the tournament is over. " : "";
    this.root.append($("<p class='ep-note'></p>").text(note + "Players find the replays of their own games in their game history."), this.ways());
};
