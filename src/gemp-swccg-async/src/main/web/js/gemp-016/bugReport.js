/*
 * "Report a problem" in a game: a button under Options, and a small box for a few words. The page sends only the words and
 * which game it is; the server adds the log, the decks and the replay, and tells this page nothing about them.
 */
var BugReport = {
    /** The people of a game whom this page can report: no bots, no guests, not the player at this page. */
    others: function (ui) {
        return $.grep(ui.allPlayerIds, function (name) {
            return PlayerMenu.kindOf(name) === "player" && (ui.spectatorMode || name !== ui.bottomPlayerId);
        });
    },

    /** "Report this player" under Options, when the game's players are known, which the server can tell more than once. */
    addPlayerButton: function (ui) {
        $("#reportThisPlayer").parent().remove();
        var others = this.others(ui);
        if (ui.replayMode || ui.guestMode || others.length === 0)
            return;
        var line = $("<div class='br-line'></div>").appendTo("#gameOptionsBox");
        $("<button type='button' id='reportThisPlayer'></button>").text(others.length === 1 ? "Report this player" : "Report a player")
            .appendTo(line).button().click(function () { BugReport.openPlayer(others); });
    },

    /** The same at the end of a game, in its chat. */
    gameOver: function (ui, message) {
        var others = this.others(ui);
        if (ui.replayMode || ui.guestMode || ui.reportOffered || others.length === 0 || !/ (is the winner|are the winners) due to: /.test(message || ""))
            return;
        ui.reportOffered = true;
        ui.chatBox.appendMessage("Was somebody unfair? <a href='#' class='report-after-game'>" + (others.length === 1 ? "Report this player" : "Report a player") + "</a>", "systemMessage");
        ui.chatBox.chatMessagesDiv.find(".report-after-game").last().click(function (event) {
            event.preventDefault();
            BugReport.openPlayer(others);
        });
    },

    /** The form of reportPlayer.js, which is loaded the first time. */
    openPlayer: function (others) {
        if (window.ReportPlayer)
            return ReportPlayer.open(null, others);
        var script = document.createElement("script");
        script.src = "js/gemp-016/reportPlayer.js";
        script.onload = function () { ReportPlayer.open(null, others); };
        document.head.appendChild(script);
    },

    LENGTH: 2000, // as BugReports.NOTE_LENGTH on the server

    /** What the player reads when the report was not saved. */
    problem: function (status) {
        switch (Number(status)) {
            case 0: return "The server did not answer. Your words are still here: try again in a moment.";
            case 400: return "Please write a few words about what went wrong.";
            case 401: return "You are not signed in any more. Sign in in another tab, then send this again.";
            case 403: return "You can't report a problem in this game.";
            case 404: return "This game is closed already, so its log and decks are gone. Next time, report before you leave the table.";
            case 423: return "Your account can't send reports at the moment.";
            case 429: return "You have sent several reports in the last hour. Thank you! Please keep this one and send it later.";
            case 503: return "This server can't save reports yet. Please tell us in the chat of the Game Hall.";
            default: return "The report was not saved (error " + status + "). Please try again.";
        }
    },

    addButton: function (box) {
        var line = $("<div class='br-line'></div>").appendTo(box);
        $("<button type='button' id='reportProblem'></button>").text("Report a problem").appendTo(line).button().click(function () { BugReport.open(); });
    },

    open: function () {
        if ($("#bugReport").length) {
            $("#bugReportNote").focus();
            return;
        }
        var box = $("<div id='bugReport'></div>");
        var note = $("<textarea id='bugReportNote' rows='6'></textarea>").attr("maxlength", BugReport.LENGTH);
        var message = $("<p class='br-message' role='status' aria-live='polite'></p>");
        box.append($("<label for='bugReportNote'></label>").text("What went wrong, and what should have happened? Name the cards."),
            note, $("<p class='br-hint'></p>").text("The game's log, the decks and the replay are added for you. Only the admins of this site can read them. Your game goes on."), message);

        // Letters typed here are words, not the table's shortcuts. Escape still closes the box.
        note.bind("keydown keyup keypress", function (event) {
            if (event.which !== 27)
                event.stopPropagation();
        });

        var send = function () {
            var words = $.trim(note.val());
            if (words === "") {
                message.addClass("br-trouble").text(BugReport.problem(400));
                note.focus();
                return;
            }
            var button = box.closest(".ui-dialog").find(".ui-dialog-buttonpane button").first().attr("disabled", "disabled");
            message.removeClass("br-trouble").text("Sending...");
            var data = {gameId: getUrlParam("gameId"), note: words};
            if (getUrlParam("participantId") != null)
                data.participantId = getUrlParam("participantId");
            $.ajax({
                type: "POST", url: GEMP_SERVER + "/bugReports", cache: false, dataType: "json", data: data,
                success: function () {
                    box.empty().append($("<p class='br-done' role='status'></p>").text("Report sent. Thank you!"));
                    box.dialog("option", "buttons", {"Close": function () { $(this).dialog("close"); }});
                },
                error: function (xhr) {
                    button.removeAttr("disabled");
                    message.addClass("br-trouble").text(BugReport.problem(xhr.status));
                }
            });
        };

        box.dialog({
            title: "Report a problem",
            dialogClass: "bug-report",
            resizable: false,
            width: Math.min(440, $(window).width() - 16),
            buttons: {
                "Send report": send,
                "Cancel": function () { $(this).dialog("close"); }
            },
            close: function () { $(this).dialog("destroy").remove(); }
        });
        note.focus();
    }
};
