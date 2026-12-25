/*
 * Admin > Problem Reports: what players sent with "Report a problem" in a game or "Report a Player" in the hall. Everything in a report was typed by players
 * (words, names, deck names), so it is only ever shown as text.
 */
var BugReportsAdmin = {
    PAGE: 20,
    status: "open",
    start: 0,

    /** A line of the game's log without its markup. The parser runs nothing and loads nothing. */
    plainText: function (html) {
        return new DOMParser().parseFromString(String(html == null ? "" : html).replace(/\n/g, "&#10;"), "text/html").body.textContent;
    },

    /** Whose view a replay is: replay ids start with the player's folder, which each deck names. */
    replayLabel: function (id, decks) {
        var folder = id.substring(0, id.indexOf("$"));
        for (var i = 0; decks && i < decks.length; i++)
            if (String(decks[i].replays) === folder)
                return "Replay as " + decks[i].player + " saw it";
        return "Replay";
    },

    about: function (report) {
        return (report.reported || "a closed account") + " (Player ID " + report.reportedId + ")";
    },

    reason: function (report) {
        return ReportPlayer.REASONS[report.reason] || report.reason;
    },

    /** The whole report as text, for a ticket or for an AI. */
    asText: function (report) {
        if (report.reportedId != null)
            return ["Report " + report.id + " about a player", "Time: " + new Date(report.time).toISOString(), "Player: " + this.about(report),
                "Reason: " + this.reason(report), "", report.note].join("\n");
        var lines = ["Problem report " + report.id, "Time: " + new Date(report.time).toISOString(), "Game: " + report.gameId, "Format: " + (report.format || "?"),
            "Replays: " + (report.replays.length ? report.replays.join(", ") : "none"), "", report.note];
        $.each(report.decks || [], function (i, deck) {
            lines.push("", "Deck of " + deck.player + ": " + (deck.deck || ""));
            lines = lines.concat(deck.cards || []);
            if (deck.outside && deck.outside.length)
                lines = lines.concat(["Outside the deck:"], deck.outside);
        });
        lines.push("", "Last lines of the log:", BugReportsAdmin.plainText(report.log));
        return lines.join("\n");
    },

    init: function () {
        var that = this;
        $("#bug-reports-open").button().click(function () { that.show("open", 0); });
        $("#bug-reports-done").button().click(function () { that.show("done", 0); });
        $("#bug-reports-errors").button().click(function () { that.showErrors(); });
        $("#bug-reports-newer").button().click(function () { that.show(that.status, Math.max(0, that.start - that.PAGE)); });
        $("#bug-reports-older").button().click(function () { that.show(that.status, that.start + that.PAGE); });
        this.show("open", 0);
    },

    show: function (status, start) {
        var that = this;
        this.status = status;
        this.start = start;
        $("#bug-reports-message").text("Loading...");
        $.ajax({
            type: "GET", url: GEMP_SERVER + "/bugReports", cache: false, dataType: "json",
            data: {status: status, start: start, count: this.PAGE},
            success: function (answer) {
                if (that.status === status && that.start === start)
                    that.draw(answer);
            },
            error: function (xhr) {
                $("#bug-reports-message").text(xhr.status === 403 || xhr.status === 401 ? "Only admins can read the reports." : "The reports could not be loaded (error " + xhr.status + ").");
            }
        });
    },

    /** The address of a captured game's file (docs/errors.md). */
    captureLink: function (id, text) {
        return $("<a></a>").attr("href", GEMP_SERVER + "/bugReports/capture?id=" + encodeURIComponent(id)).text(text);
    },

    /** Faults of games that the server caught by itself, by cause. */
    showErrors: function () {
        var that = this;
        this.status = "errors";
        $("#bug-reports-message").text("Loading...");
        $("#bug-reports-newer, #bug-reports-older").hide();
        $.ajax({
            type: "GET", url: GEMP_SERVER + "/bugReports/errors", cache: false, dataType: "json",
            success: function (answer) {
                if (that.status !== "errors")
                    return;
                var list = $("#bug-reports-list").empty();
                $("#bug-reports-message").text(answer.errors.length === 0 ? "No game has failed since the server started to watch for it."
                    : "Games that failed by themselves, by cause, the latest first. At most five games are kept for each cause.");
                $.each(answer.errors, function (i, group) { list.append(that.errorCard(group)); });
            },
            error: function (xhr) { $("#bug-reports-message").text("The errors could not be loaded (error " + xhr.status + ")."); }
        });
    },

    errorCard: function (group) {
        var that = this;
        var when = new Date(group.last).toLocaleString();
        var links = $("<p></p>").text("Captured games: ");
        $.each(group.captures, function (i, id) { links.append(that.captureLink(id, "file " + (i + 1)), " "); });
        return $("<div class='bug-report-card'></div>").append($("<h2></h2>").text(group.cause),
            $("<p class='page-hint'></p>").text((group.kind === "bot" ? "A bot failed, and the game went on. " : group.kind === "resume" ? "A saved game could not go on after a restart. "
                : "The game was called off. ") + "Kept " + group.count + (group.count === 1 ? " time, on " + when : " times, last on " + when) + "."),
            $("<p class='bug-report-note'></p>").text(group.message || ""), links);
    },

    draw: function (answer) {
        var list = $("#bug-reports-list").empty();
        if (!answer.available) {
            $("#bug-reports-message").text("The database has no table for reports yet. Run db-scripts/update_add_bug_reports.sql.");
            $("#bug-reports-newer, #bug-reports-older").hide();
            return;
        }
        var total = answer[this.status];
        $("#bug-reports-open").button("option", "label", "Open (" + answer.open + ")");
        $("#bug-reports-done").button("option", "label", "Done (" + answer.done + ")");
        $("#bug-reports-message").text(answer.reports.length === 0 ? (this.status === "open" ? "No open reports." : "Nothing here yet.")
            : (this.status === "open" ? "Open" : "Done") + " reports " + (this.start + 1) + " to " + (this.start + answer.reports.length) + " of " + total + ", newest first.");
        $("#bug-reports-newer").toggle(this.start > 0);
        $("#bug-reports-older").toggle(this.start + answer.reports.length < total);
        for (var i = 0; i < answer.reports.length; i++)
            list.append(this.card(answer.reports[i]));
    },

    card: function (report) {
        var that = this;
        var card = $("<div class='bug-report-card'></div>");
        var who = report.reporterId == null ? "a guest" : (report.reporter || "a closed account") + " (Player ID " + report.reporterId + ")";
        if (report.reportedId != null)
            return card.append($("<h2></h2>").text("Report " + report.id + ": player " + (report.reported || "of a closed account")),
                $("<p class='page-hint'></p>").text(new Date(report.time).toLocaleString() + ", from " + who + "."),
                $("<p></p>").text("About " + this.about(report) + ". Reason: " + this.reason(report) + "."),
                $("<p class='bug-report-note'></p>").text(report.note), this.buttons(report));
        card.append($("<h2></h2>").text("Report " + report.id),
            $("<p class='page-hint'></p>").text(new Date(report.time).toLocaleString() + ", from " + who + ". Game " + report.gameId + (report.format ? ", " + report.format : "") + "."),
            $("<p class='bug-report-note'></p>").text(report.note));

        var replays = $("<p></p>");
        $.each(report.replays, function (i, id) {
            replays.append($("<a target='_blank' rel='noopener noreferrer'></a>").attr("href", "game.html?replayId=" + encodeURIComponent(id)).text(that.replayLabel(id, report.decks)), " ");
        });
        if (report.replays.length === 0)
            replays.text(report.running ? "The replay comes when the game ends." : "No replay was kept (a guest's game, or one that went on after a restart).");
        card.append(replays);

        if (report.capture)
            card.append($("<p></p>").append(this.captureLink(report.capture, "The game up to this moment, as a file to play it again")));
        if (report.decksHidden)
            card.append($("<p></p>").text("You play in this game. The decks are shown here when it has ended."));
        $.each(report.decks || [], function (i, deck) {
            var lines = (deck.cards || []).concat(deck.outside && deck.outside.length ? ["", "Outside the deck:"].concat(deck.outside) : []);
            card.append(that.fold("Deck of " + deck.player + (deck.deck ? ": " + deck.deck : ""), lines.join("\n")));
        });
        card.append(this.fold("Last lines of the log", report.log == null ? "Not there: the game was too busy to be read, or an account in it was closed." : this.plainText(report.log)));
        return card.append(this.buttons(report));
    },

    buttons: function (report) {
        var that = this;
        var said = $("<span class='bug-report-said' role='status'></span>");
        var mark = $("<button type='button'></button>").text(report.open ? "Mark as done" : "Open again").button().click(function () {
            $.ajax({
                type: "POST", url: GEMP_SERVER + "/bugReports/status", cache: false, dataType: "json",
                data: {id: report.id, status: report.open ? "done" : "open"},
                success: function () { that.show(that.status, that.start); },
                error: function (xhr) { said.text("Not changed (error " + xhr.status + ")."); }
            });
        });
        var copy = $("<button type='button'></button>").text("Copy as text").button().click(function () {
            var failed = function () { said.text("This browser does not allow copying."); };
            if (navigator.clipboard)
                navigator.clipboard.writeText(that.asText(report)).then(function () { said.text(report.reportedId != null ? "Copied. Keep it private." : "Copied. It holds both decks: keep it private."); }, failed);
            else
                failed();
        });
        return $("<div class='bug-report-buttons'></div>").append(mark, " ", copy, " ", said);
    },

    fold: function (title, text) {
        return $("<details></details>").append($("<summary></summary>").text(title), $("<pre></pre>").text(text));
    }
};
