/*
 * The ways to the Feedback form: a button in the Game Hall, on the Play now page and under Options in a game, and the panel
 * at the end of a game. The form itself, feedback.js, is loaded the first time it is opened. In a game this also remembers
 * the lines of the log, so that a report can name the moment it is about.
 */
var Feedback = {
    /** So many lines of the log are remembered; a long game has about 2000. */
    MOST_LINES: 5000,
    lines: [],
    notices: 0,

    server: function () {
        return typeof GEMP_SERVER !== "undefined" ? GEMP_SERVER : PlayNow.SERVER;
    },

    load: function (file, then) {
        if (!$("link[href$='css/gemp-001/bugReport.css']").length)
            $("<link rel='stylesheet' type='text/css' href='css/gemp-001/bugReport.css'>").appendTo("head");
        var script = document.createElement("script");
        script.src = "js/gemp-016/" + file;
        script.onload = then;
        document.head.appendChild(script);
    },

    /** where: {hall: the hall page} or {ui: the game page} or {}; step: where to begin, or nothing for the first question. */
    open: function (where, step) {
        if (window.FeedbackForm)
            FeedbackForm.open(where, step);
        else
            this.load("feedback.js", function () { FeedbackForm.open(where, step); });
    },

    /** The form of reportPlayer.js. */
    openPlayer: function (hall, others) {
        if (window.ReportPlayer)
            ReportPlayer.open(hall, others);
        else
            this.load("reportPlayer.js", function () { ReportPlayer.open(hall, others); });
    },

    // ---- in a game

    /** The people of a game, without bots, guests and the player at this page. */
    others: function (ui) {
        return $.grep(ui.allPlayerIds || [], function (name) {
            return PlayerMenu.kindOf(name) === "player" && (ui.spectatorMode || name !== ui.bottomPlayerId);
        });
    },

    addButton: function (ui) {
        var line = $("<div class='br-line'></div>").appendTo("#gameOptionsBox");
        $("<button type='button' id='feedbackButton'></button>").text("Feedback").appendTo(line).button().click(function () { Feedback.open({ui: ui}); });
    },

    /** "Report this player" under Options, when the game's players are known, which the server can tell more than once. */
    addPlayerButton: function (ui) {
        $("#reportThisPlayer").parent().remove();
        var others = this.others(ui);
        this.addFlag(ui);
        if (ui.replayMode || ui.guestMode || others.length === 0)
            return;
        var line = $("<div class='br-line'></div>").appendTo("#gameOptionsBox");
        $("<button type='button' id='reportThisPlayer'></button>").text(others.length === 1 ? "Report this player" : "Report a player")
            .appendTo(line).button().click(function () { Feedback.openPlayer(null, others); });
    },

    // ---- moments of a game (BugReports.moment on the server, ReplayControls.placeOf in a replay)

    /** Whether a line of the log starts a turn. */
    TURN: /^Start of (.+)'s turn #(\d+)$/,

    line: function (index) {
        return ReplayControls.lineText(this.lines[index]);
    },

    /** A line of the log, told by the start of its turn; null when there is no such line. */
    momentOf: function (index) {
        if (index < 0 || !this.lines[index])
            return null;
        var start = index;
        while (start > 0 && !this.TURN.test(this.line(start)))
            start--;
        return {turn: this.TURN.test(this.line(start)) ? this.line(start) : "", after: index - start, line: this.line(index)};
    },

    /** "Turn 3, Leia: Leia deploys Luke" */
    momentName: function (moment) {
        var turn = this.TURN.exec(moment.turn), line = moment.line.length > 70 ? moment.line.substring(0, 70) + "..." : moment.line;
        return (turn ? "Turn " + turn[2] + ", " + playerNameText(turn[1]) + (moment.after ? ": " : "") : "") + (turn && !moment.after ? "" : line);
    },

    /** "Flag this moment": one tap while the game goes on. The panel at its end asks about it. They live as long as this tab. */
    MOST_FLAGS: 20,

    flagKey: function () {
        return "gempFlags " + getUrlParam("gameId");
    },

    flags: function () {
        try {
            return JSON.parse(window.sessionStorage.getItem(this.flagKey())) || [];
        } catch (e) {
            return [];
        }
    },

    keepFlags: function (flags) {
        try {
            window.sessionStorage.setItem(this.flagKey(), JSON.stringify(flags));
            return true;
        } catch (e) {
            return false;
        }
    },

    flag: function () {
        var moment = this.momentOf(this.lines.length - 1), flags = this.flags(), said = "Flagged";
        var same = function (one) { return JSON.stringify(one) === JSON.stringify(moment); };
        if (moment === null)
            said = "Nothing has happened yet";
        else if (flags.length >= this.MOST_FLAGS)
            said = "That is enough for one game";
        else if ($.grep(flags, same).length === 0 && !this.keepFlags(flags.concat(moment)))
            said = "This browser can't keep it";
        $("#flagSaid").remove();
        var note = $("<div id='flagSaid' role='status'></div>").text(said + (said === "Flagged" ? ". You will be asked about it after the game." : ".")).appendTo("body");
        setTimeout(function () { note.remove(); }, 2500);
    },

    /** On the original table; the new one has the button among its own (tableView.js). */
    addFlag: function (ui) {
        $("#flagMoment").remove();
        if (!ui.replayMode && !ui.spectatorMode && !ui.lookCheckMode)
            $("<button type='button' id='flagMoment' title='Flag this moment: something looks wrong' aria-label='Flag this moment'>&#9873;</button>").appendTo("#chatBox")
                .click(function () { Feedback.flag(); });
    },

    // ---- a card

    /** The line under a card's details. where: as for open(). */
    cardButton: function (where, id, title) {
        return $("<p class='card-detail-report'></p>").append($("<button type='button'></button>").text("Something wrong with this card?").click(function () {
            where.card = {id: id, title: title};
            Feedback.open(where, "card");
            return false;
        }));
    },

    /** Every line of the game's log. The line that names the winner brings the panel, once what came before it is shown. */
    logged: function (ui, message) {
        if (ui.replayMode)
            return;
        this.lines.push(message || "");
        if (this.lines.length > this.MOST_LINES)
            this.lines.shift();
        if (!ui.lookCheckMode && window.gameViews)
            $("#main").queue(function (next) { gameViews.won(message); next(); });
        if (ui.gameIsOver || ui.spectatorMode || ui.lookCheckMode || !/ (is the winner|are the winners) due to: /.test(message || ""))
            return;
        ui.gameIsOver = true;
        $("#flagMoment").remove();
        $("#main").queue(function (next) {
            Feedback.open({ui: ui, result: message}, "over");
            next();
        });
    },

    // ---- in the hall

    /** With every answer of the hall: how many notices the player has not read. */
    noticed: function (count, hall) {
        var that = this;
        count = Number(count) || 0;
        if (count === this.notices)
            return;
        this.notices = count;
        $("#notices-button").remove();
        if (count === 0)
            return;
        $.ajax({
            type: "GET", url: this.server() + "/notices", cache: false, dataType: "json",
            success: function (answer) {
                var fresh = $.grep(answer.notices, function (notice) { return notice["new"] && Feedback.wanted(notice); });
                if (fresh.length === 0 || that.notices === 0 || $("#notices-button").length)
                    return;
                $("<button type='button' id='notices-button' class='toolbar-button'></button>").text(fresh[0].kind === "gift" ? "You got a gift" : fresh[0].kind === "thanks" ? "Somebody thanked you" : "News about your report")
                    .insertAfter("#feedback-button").button().click(function () { Feedback.open({hall: hall}, "notices"); });
            }
        });
    },

    /** Nothing from somebody whom the player has muted. */
    wanted: function (notice) {
        return !notice.from || typeof isUserMuted !== "function" || !isUserMuted(notice.from);
    }
};
