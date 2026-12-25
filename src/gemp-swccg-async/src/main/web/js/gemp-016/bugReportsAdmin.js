/*
 * Admin > Feedback: what players and guests like, their ideas, what is broken, and reports about players. Everything in a report was typed by players
 * (words, names, deck names), so it is only ever shown as text.
 */
var BugReportsAdmin = {
    PAGE: 20,
    AT_ONCE: 1500, // ids in one request
    KINDS: {like: "Liked", idea: "Ideas", broken: "Broken", players: "Reported players"},
    kind: "broken",
    status: "open",
    start: 0,

    /** A line of the game's log without its markup. The parser runs nothing and loads nothing. */
    plainText: function (html) {
        return new DOMParser().parseFromString(String(html == null ? "" : html).replace(/\n/g, "&#10;"), "text/html").body.textContent;
    },

    /** Whose view a replay is: replay ids start with the player's folder (the Player ID), which each deck names. */
    replayLabel: function (id, decks) {
        var folder = id.substring(0, id.indexOf("$"));
        for (var i = 0; decks && i < decks.length; i++)
            if (String(decks[i].replays) === folder)
                return "Replay as " + decks[i].player + " saw it";
        return "Replay";
    },

    reasonWords: function (codes) {
        return $.map(codes, function (code) { return ReportPlayer.REASONS[code] || code; }).join(", ");
    },

    /** {Luke: 2, Han: 1} as "Luke (2), Han". */
    counted: function (counts, words) {
        return $.map(counts, function (count, key) { return (words ? words[key] || key : key) + (count > 1 ? " (" + count + ")" : ""); }).join(", ");
    },

    /** What is known about one player, for a ticket or for an AI. It does not say who sent it. */
    groupAsText: function (group) {
        var that = this, lines = ["Reports about " + (group.player || "a closed account") + " (Player ID " + group.playerId + "): " + group.ids.length];
        $.each(group.reports, function (i, report) {
            lines.push("", "Report " + report.id + ", " + new Date(report.time).toISOString() + ", " + that.reasonWords(report.reasons));
            if (report.replays.length)
                lines.push("Replays: " + report.replays.join(", "));
            lines.push(report.note);
        });
        if (group.reports.length < group.ids.length)
            lines.push("", "And " + (group.ids.length - group.reports.length) + " more.");
        return lines.join("\n");
    },

    /** The whole report as text, for a ticket or for an AI. */
    asText: function (report) {
        if (!report.gameId)
            return ["Feedback " + report.id + ", " + (this.KINDS[report.kind] || "Broken"), "Time: " + new Date(report.time).toISOString()].concat(report.cardId ? ["Card: " + report.card + " (" + report.cardId + ")"] : [], "", report.note).join("\n");
        var lines = ["Problem report " + report.id, "Time: " + new Date(report.time).toISOString(), "Game: " + report.gameId, "Format: " + (report.format || "?"),
            "Replays: " + (report.replays.length ? report.replays.join(", ") : "none")].concat(report.cardId ? ["Card: " + report.card + " (" + report.cardId + ")"] : [], report.moment ? ["Moment: " + this.momentText(report.moment)] : [], "", report.note);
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
        this.kind = "broken";
        $.each(this.KINDS, function (kind) { $("#bug-reports-" + kind).button().click(function () { that.kind = kind; that.show("open", 0); }); });
        $("#bug-reports-errors").button().click(function () { that.showErrors(); });
        $("#bug-reports-blocked").button().click(function () { that.showBlocked(); });
        $("#bug-reports-open").button().click(function () { that.show("open", 0); });
        $("#bug-reports-done").button().click(function () { that.show("done", 0); });
        $("#bug-reports-newer").button().click(function () { that.show(that.status, Math.max(0, that.start - that.PAGE)); });
        $("#bug-reports-older").button().click(function () { that.show(that.status, that.start + that.PAGE); });
        $("#bug-reports-mark").button().click(function () { that.changeTicked(that.status === "open" ? "done" : "open"); });
        $("#bug-reports-fixed").button().click(function () { that.changeTicked("fixed"); });
        $("#bug-reports-delete").button().click(function () { that.changeTicked("delete"); });
        $.each(ReportPlayer.REASONS, function (code, words) { $("#bug-reports-reason").append($("<option></option>").attr("value", code).text(words)); });
        $("#bug-reports-filter").submit(function (event) {
            event.preventDefault();
            that.show(that.status, 0);
        }).find("button").button();
        $("#bug-reports-reason").change(function () { that.show(that.status, 0); });
        $("#bug-reports-list").on("change", "input[type=checkbox]", function () { that.tick($(this)); });
        this.show("open", 0);
    },

    /** The parts of the page that a list needs, and which list is shown. */
    parts: function (shown) {
        var players = shown === "players", list = this.KINDS.hasOwnProperty(shown);
        $("#bug-reports-filter, #bug-reports-states, #bug-reports-bar").toggle(list);
        $(".bug-reports-only-players").toggle(players);
        $("#bug-reports-newer, #bug-reports-older, #bug-reports-export").hide();
        $.each(["like", "idea", "broken", "players", "errors", "blocked"], function (i, name) { $("#bug-reports-" + name).toggleClass("bug-reports-on", name === shown).attr("aria-pressed", name === shown); });
        $("#bug-reports-message").text("Loading...");
    },

    failed: function (xhr) {
        $("#bug-reports-message").text(xhr.status === 403 || xhr.status === 401 ? "Only admins can read the reports." : "That did not work (error " + xhr.status + ").");
    },

    show: function (status, start) {
        var that = this, kind = this.kind;
        this.status = status;
        this.start = start;
        this.parts(kind);
        var data = {status: status, start: start, count: this.PAGE, sender: $.trim($("#bug-reports-sender").val())};
        if (kind !== "players")
            data.kind = kind;
        else {
            data.player = $.trim($("#bug-reports-player").val());
            data.reason = $("#bug-reports-reason").val();
        }
        this.filtered = !!(data.sender || data.player || data.reason);
        $.ajax({
            type: "GET", url: GEMP_SERVER + "/bugReports" + (kind === "players" ? "/players" : ""), cache: false, dataType: "json", data: data,
            success: function (answer) {
                if (that.kind === kind && that.status === status && that.start === start)
                    that.draw(answer);
            },
            error: this.failed
        });
    },

    // ---- many at once

    /** A box for a whole group ticks its reports, and the other way round. */
    tick: function (changed) {
        var card = changed.closest(".bug-report-card"), one = card.find(".bug-report-tick"), all = card.find(".bug-report-tick-all");
        if (changed.is(all))
            one.prop("checked", changed.prop("checked"));
        else
            all.prop("checked", false);
        this.drawTicked();
    },

    /** The ids that are ticked. A ticked group counts whole, also the reports that the page does not write out. */
    ticked: function () {
        var ids = [];
        $("#bug-reports-list .bug-report-card").each(function () {
            if ($(this).find(".bug-report-tick-all").prop("checked"))
                ids = ids.concat($(this).data("ids"));
            else
                $(this).find(".bug-report-tick:checked").each(function () { ids.push($(this).data("id")); });
        });
        return ids;
    },

    drawTicked: function () {
        var count = this.ticked().length;
        $("#bug-reports-ticked").text(count === 0 ? "Tick reports to change several at once." : this.reports(count) + " ticked.");
        $("#bug-reports-mark").button("option", "label", this.status === "open" ? "Mark as done" : "Open again");
        $("#bug-reports-mark, #bug-reports-fixed, #bug-reports-delete").button("option", "disabled", count === 0);
        $("#bug-reports-fixed").toggle(this.kind === "broken" && this.status === "open");
    },

    reports: function (count) {
        return count + (count === 1 ? " report" : " reports");
    },

    changeTicked: function (action) {
        this.change(this.ticked(), action, "");
    },

    /** Marks or deletes these reports, a part at a time; deleting asks once, with the number. from: " from Luke", or nothing */
    change: function (ids, action, from) {
        var that = this, changed = 0, told = 0;
        if (ids.length === 0 || action === "delete" && !confirm("Delete " + this.reports(ids.length) + from + "? They can't be brought back."))
            return;
        var next = function (at) {
            if (at >= ids.length) {
                that.said = that.reports(changed) + (action === "delete" ? " deleted." : action === "done" ? " marked as done." : action === "fixed" ? " marked as fixed. " + (told === 1 ? "One player is" : told + " players are") + " told in the hall." : " opened again.");
                that.show(that.status, 0);
                return;
            }
            $.ajax({
                type: "POST", url: GEMP_SERVER + "/bugReports/change", cache: false, dataType: "json",
                data: {ids: ids.slice(at, at + that.AT_ONCE).join(","), action: action},
                success: function (answer) {
                    changed += answer.changed;
                    told += answer.told || 0;
                    next(at + that.AT_ONCE);
                },
                error: that.failed
            });
        };
        next(0);
    },

    // ---- senders

    deleteFrom: function (id, name) {
        var that = this;
        $.ajax({
            type: "GET", url: GEMP_SERVER + "/bugReports/from", cache: false, dataType: "json", data: {sender: id},
            success: function (answer) { that.change(answer.ids, "delete", " from " + name + " (all they ever sent, of every kind)"); },
            error: this.failed
        });
    },

    block: function (id, name, blocked, then) {
        var that = this;
        $.ajax({
            type: "POST", url: GEMP_SERVER + "/bugReports/block", cache: false, dataType: "json", data: {sender: id, blocked: blocked},
            success: then,
            error: this.failed
        });
    },

    /** The sender's name, and what can be done about that sender. */
    sender: function (id, name) {
        var that = this;
        if (id == null)
            return $("<span></span>").text("a guest");
        name = name || "a closed account";
        var said = $("<span role='status'></span>");
        var button = function (words, run) { return $("<button type='button'></button>").text(words).button().click(run); };
        return $("<details class='bug-report-sender'></details>").append($("<summary></summary>").text(name),
            button("Delete everything from " + name, function () { that.deleteFrom(id, name); }), " ",
            button("Stop feedback from " + name, function () { that.block(id, name, true, function () { said.text(name + " can't send feedback any more. \"Stopped senders\" undoes it."); }); }), " ", said);
    },

    showBlocked: function () {
        var that = this;
        this.kind = "blocked";
        this.parts("blocked");
        $.ajax({
            type: "GET", url: GEMP_SERVER + "/bugReports/blocked", cache: false, dataType: "json",
            success: function (answer) {
                if (that.kind !== "blocked")
                    return;
                var list = $("#bug-reports-list").empty();
                $("#bug-reports-message").text(answer.blocked.length === 0 ? "Everybody can send feedback." : "These accounts can't send feedback of any kind.");
                $.each(answer.blocked, function (i, one) {
                    list.append($("<div class='bug-report-card'></div>").append($("<p></p>").text(one.name + " (Player ID " + one.id + "), since " + new Date(one.since).toLocaleDateString()),
                        $("<button type='button'></button>").text("Allow again").button().click(function () { that.block(one.id, one.name, false, function () { that.showBlocked(); }); })));
                });
            },
            error: this.failed
        });
    },

    /** The address of a captured game's file (docs/errors.md). */
    captureLink: function (id, text) {
        return $("<a></a>").attr("href", GEMP_SERVER + "/bugReports/capture?id=" + encodeURIComponent(id)).text(text);
    },

    /** Faults of games that the server caught by itself, by cause. */
    showErrors: function () {
        var that = this;
        this.kind = "errors";
        this.parts("errors");
        $.ajax({
            type: "GET", url: GEMP_SERVER + "/bugReports/errors", cache: false, dataType: "json",
            success: function (answer) {
                if (that.kind !== "errors")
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
        var that = this, list = $("#bug-reports-list").empty(), players = this.kind === "players";
        $.each(this.KINDS, function (kind, words) {
            if (answer.kinds && answer.kinds[kind] != null)
                $("#bug-reports-" + kind).button("option", "label", words + " (" + answer.kinds[kind] + ")");
        });
        if (!answer.available) {
            $("#bug-reports-message").text("The database has no place for these reports yet. Run db-scripts/" + (players ? "update_add_player_reports.sql." : this.kind === "broken" ? "update_add_bug_reports.sql." : "update_add_feedback.sql."));
            $("#bug-reports-states, #bug-reports-filter, #bug-reports-bar").hide();
            return;
        }
        var total = answer[this.status], items = players ? answer.groups : answer.reports;
        $("#bug-reports-open").button("option", "label", "Open (" + answer.open + ")");
        $("#bug-reports-done").button("option", "label", "Done (" + answer.done + ")");
        var words = items.length === 0 ? (this.filtered ? "Nothing fits what you are looking for." : this.status === "open" ? "Nothing is open here." : "Nothing here yet.")
            : (players ? "Reported players " : this.KINDS[this.kind] + ", ") + (this.start + 1) + " to " + (this.start + items.length) + " of " + total + ", the latest first.";
        $("#bug-reports-message").text((this.said ? this.said + " " : "") + words);
        this.said = null;
        $("#bug-reports-bar").toggle(items.length > 0);
        $("#bug-reports-export").show().attr("href", GEMP_SERVER + "/bugReports/export?kind=" + this.kind);
        $("#bug-reports-newer").toggle(this.start > 0);
        $("#bug-reports-older").toggle(this.start + items.length < total);
        $.each(items, function (i, item) { list.append(players ? that.group(item) : that.card(item)); });
        this.drawTicked();
    },

    box: function (kind, label) {
        return $("<label class='bug-report-box'></label>").append($("<input type='checkbox'>").addClass(kind), $("<span></span>").text(label));
    },

    /** moment: the place in the log that a report is about; the replays of all seats open there. */
    replays: function (ids, decks, moment) {
        var that = this, at = moment ? "&moment=" + encodeURIComponent(JSON.stringify(moment)) : "";
        return $.map(ids, function (id) {
            return $("<a target='_blank' rel='noopener noreferrer'></a>").attr("href", "game.html?replayId=" + encodeURIComponent(id) + at).text(that.replayLabel(id, decks) + (at ? ", at this moment" : "")).add(document.createTextNode(" ")).get();
        });
    },

    /** Everything about one player is one item. */
    group: function (group) {
        var that = this, name = group.player || "a closed account";
        var card = $("<div class='bug-report-card'></div>").data("ids", group.ids);
        card.append($("<h2></h2>").append(this.box("bug-report-tick-all", name + ": " + (group.all ? "" : "the latest ") + this.reports(group.ids.length))),
            $("<p class='page-hint'></p>").text("Player ID " + group.playerId + ". Reasons: " + this.counted(group.reasons, ReportPlayer.REASONS) + ". From: " + this.counted(group.senders) + "."));
        $.each(group.reports, function (i, report) {
            var row = $("<div class='bug-report-row'></div>");
            var tick = that.box("bug-report-tick", new Date(report.time).toLocaleString() + ": " + that.reasonWords(report.reasons));
            tick.find("input").data("id", report.id);
            row.append(tick, $("<p class='bug-report-note'></p>").text(report.note));
            if (report.replays.length)
                row.append($("<p></p>").append(that.replays(report.replays, [{replays: group.playerId, player: name}, {replays: report.reporterId, player: report.reporter}])));
            else if (report.games.length)
                row.append($("<p class='page-hint'></p>").text("Sent from a game. The replay comes when it ends; a game that went on after a restart has none."));
            card.append(row.append($("<div class='page-hint bug-report-from'></div>").append("From ", that.sender(report.reporterId, report.reporter))));
        });
        if (group.reports.length < group.ids.length)
            card.append($("<p></p>").text("And " + (group.ids.length - group.reports.length) + " older ones. The box at the top ticks them too; the filters show them by sender or reason."));
        var said = $("<span class='bug-report-said' role='status'></span>");
        var act = function (words, run) { return $("<button type='button'></button>").text(words).button().click(run); };
        return card.append($("<div class='bug-report-buttons'></div>").append(
            act(this.status === "open" ? "All done" : "Open all again", function () { that.change(group.ids, that.status === "open" ? "done" : "open", ""); }), " ",
            act("Delete all", function () { that.change(group.ids, "delete", " about " + name); }), " ",
            act("Copy as text", function () { that.copy(that.groupAsText(group), "Copied, without who sent it.", said); }), " ", said));
    },

    copy: function (text, words, said) {
        var failed = function () { said.text("This browser does not allow copying."); };
        if (navigator.clipboard)
            navigator.clipboard.writeText(text).then(function () { said.text(words); }, failed);
        else
            failed();
    },

    card: function (report) {
        var that = this;
        var card = $("<div class='bug-report-card'></div>");
        var tick = this.box("bug-report-tick", "Report " + report.id);
        tick.find("input").data("id", report.id);
        card.append($("<h2></h2>").append(tick),
            $("<p class='page-hint'></p>").text(new Date(report.time).toLocaleString() + "." + (report.gameId ? " Game " + report.gameId + (report.format ? ", " + report.format : "") + "." : "")
                + (report.kind === "like" ? report.mayQuote ? " May be quoted, without the name." : " Not to be quoted." : "")),
            $("<div class='page-hint bug-report-from'></div>").append("From ", this.sender(report.reporterId, report.reporter)),
            $("<p class='bug-report-note'></p>").text(report.note));

        if (report.cardId)
            card.append($("<p></p>").append($("<b></b>").text("Card: " + report.card + " (" + report.cardId + ")")));
        if (!report.gameId)
            return card.append(this.buttons(report));
        if (report.moment)
            card.append($("<p></p>").text("About this moment: " + this.momentText(report.moment)));
        var replays = $("<p></p>").append(this.replays(report.replays, report.decks, report.moment));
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

    /** "Start of Leia's turn #3, then: Leia deploys Luke". */
    momentText: function (moment) {
        return (moment.turn && moment.turn !== moment.line ? moment.turn + ", then: " : "") + moment.line;
    },

    buttons: function (report) {
        var that = this;
        var said = $("<span class='bug-report-said' role='status'></span>");
        var mark = $("<button type='button'></button>").text(report.open ? "Mark as done" : "Open again").button().click(function () { that.change([report.id], report.open ? "done" : "open", ""); });
        var copy = $("<button type='button'></button>").text("Copy as text").button().click(function () { that.copy(that.asText(report), report.gameId ? "Copied. It holds both decks: keep it private." : "Copied, without who sent it.", said); });
        var fixed = report.open && this.kind === "broken" ? $("<button type='button'></button>").text(report.reporterId == null ? "Fixed" : "Fixed, tell the sender").button().click(function () { that.change([report.id], "fixed", ""); }) : null;
        return $("<div class='bug-report-buttons'></div>").append(fixed, " ", mark, " ", copy, " ", said);
    },

    fold: function (title, text) {
        return $("<details></details>").append($("<summary></summary>").text(title), $("<pre></pre>").text(text));
    }
};
