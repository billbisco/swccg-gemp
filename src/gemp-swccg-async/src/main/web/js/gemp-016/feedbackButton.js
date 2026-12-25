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
        if (ui.replayMode || ui.guestMode || others.length === 0)
            return;
        var line = $("<div class='br-line'></div>").appendTo("#gameOptionsBox");
        $("<button type='button' id='reportThisPlayer'></button>").text(others.length === 1 ? "Report this player" : "Report a player")
            .appendTo(line).button().click(function () { Feedback.openPlayer(null, others); });
    },

    /** Every line of the game's log. The line that names the winner brings the panel, once what came before it is shown. */
    logged: function (ui, message) {
        if (ui.replayMode)
            return;
        this.lines.push(message || "");
        if (this.lines.length > this.MOST_LINES)
            this.lines.shift();
        if (ui.gameIsOver || ui.spectatorMode || ui.lookCheckMode || !/ (is the winner|are the winners) due to: /.test(message || ""))
            return;
        ui.gameIsOver = true;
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
                $("<button type='button' id='notices-button' class='toolbar-button'></button>").text(fresh[0].kind === "thanks" ? "Somebody thanked you" : "News about your report")
                    .insertAfter("#feedback-button").button().click(function () { Feedback.open({hall: hall}, "notices"); });
            }
        });
    },

    /** Nothing from somebody whom the player has muted. */
    wanted: function (notice) {
        return !notice.from || typeof isUserMuted !== "function" || !isUserMuted(notice.from);
    }
};
