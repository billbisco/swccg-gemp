/*
 * "Report a Player" in the Game Hall and "Report this player" in a game: who, why, and what happened. Admins read it under
 * Admin > Problem Reports. The page learns only whether it was saved, and the reported player is not told. A report from a
 * game names the game; the server adds its replay when it ends. The hall and the game have different versions of jQuery.
 */
var ReportPlayer = {
    LENGTH: 2000, // as BugReports.NOTE_LENGTH on the server

    /** The codes that the server knows (BugReports.REASONS), and their words. */
    REASONS: {
        cheating: "Cheating",
        abuse: "Insults or harassment",
        stalling: "Stalling, or leaving games",
        name: "Offensive name",
        other: "Something else"
    },

    /** What the player reads when the report was not saved. */
    problem: function (status) {
        switch (Number(status)) {
            case 0: return "The server did not answer. Your words are still here: try again in a moment.";
            case 400: return "Please choose a reason and write what happened.";
            case 401: return "You are not signed in any more. Sign in in another tab, then send this again.";
            case 404: return "There is no player with this name. Please check the spelling.";
            case 409: return "You can't report yourself.";
            case 423: return "Your account can't send reports at the moment.";
            case 429: return "You have sent several reports in the last day. Thank you! Please keep this one and send it tomorrow.";
            case 503: return "This server can't save reports about players yet.";
            default: return "The report was not saved (error " + status + "). Please try again.";
        }
    },

    /** The people of a game whom this page can report: no bots, no guests, not the player at this page. */
    others: function (ui) {
        return $.grep(ui.allPlayerIds, function (name) {
            return PlayerMenu.kindOf(name) === "player" && (ui.spectatorMode || name !== ui.bottomPlayerId);
        });
    },

    /** The button under Options, when the game's players are known, which the server can tell more than once. */
    addButton: function (ui) {
        $("#reportThisPlayer").parent().remove();
        var others = this.others(ui);
        if (ui.replayMode || ui.guestMode || others.length === 0)
            return;
        var line = $("<div class='br-line'></div>").appendTo("#gameOptionsBox");
        $("<button type='button' id='reportThisPlayer'></button>").text(others.length === 1 ? "Report this player" : "Report a player")
            .appendTo(line).button().click(function () { ReportPlayer.open(null, others); });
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
            ReportPlayer.open(null, others);
        });
    },

    /**
     * @param hall   the hall page, which knows names to choose from; null in a game
     * @param others in a game: the players to choose from
     */
    open: function (hall, others) {
        if ($("#reportPlayer").length) {
            $("#reportPlayerName").focus();
            return;
        }
        var that = this, box = $("<div id='reportPlayer'></div>");
        var name = $(others ? "<select id='reportPlayerName'></select>" : "<input id='reportPlayerName' type='text' maxlength='50' autocomplete='off'>");
        if (others && others.length > 1)
            name.append($("<option value=''></option>").text("Choose a player"));
        $.each(others || [], function (i, other) { name.append($("<option></option>").attr("value", other).text(playerNameText(other))); });
        var reason = $("<select id='reportPlayerReason'></select>").append($("<option value=''></option>").text("Choose a reason"));
        $.each(this.REASONS, function (code, words) { reason.append($("<option></option>").attr("value", code).text(words)); });
        var note = $("<textarea id='reportPlayerNote' rows='6'></textarea>").attr("maxlength", this.LENGTH);
        var message = $("<p class='br-message' role='status' aria-live='polite'></p>");
        var label = function (field, words) { return $("<label></label>").attr("for", field.attr("id")).text(words); };
        var mute = $("<button type='button' id='reportPlayerMute'></button>").text("Mute this player").button().click(function () {
            var player = $.trim(name.val());
            if (player === "") {
                muted.text("Name the player first.");
                name.focus();
                return;
            }
            addMutedUser({name: player, reason: ""});
            muted.text(playerNameText(player) + " is muted: you no longer see their words in the chat of the Game Hall. \"Show Muted Users\" there undoes it.");
        });
        var muted = $("<span role='status'></span>").text("Do you only want to stop reading somebody? This helps at once, in the chat of the Game Hall.");
        box.append(label(name, "Player"), name, $("<p class='br-mute'></p>").append(mute, " ", muted), label(reason, "Reason"), reason,
            label(note, others ? "What happened?"
                : "What happened, and when? If it was in a game, add the link of its replay (My Account, My Game History)."), note,
            $("<p class='br-hint'></p>").text((others ? "The game and its replay are added for you. " : "")
                + "The admins of this site see your name. The player does not learn of the report. For a fault of the game itself, use "
                + (others ? "Report a problem." : "Report a Bug.")), message);

        var trouble = function (words, field) {
            message.addClass("br-trouble").text(words);
            if (field)
                field.focus();
        };
        var send = function () {
            var player = $.trim(name.val()), words = $.trim(note.val());
            if (player === "")
                return trouble("Please name the player.", name);
            if (reason.val() === "" || words === "")
                return trouble(that.problem(400), reason.val() === "" ? reason : note);
            var data = {player: player, reason: reason.val(), note: words};
            if (others)
                data.gameId = getUrlParam("gameId");
            var button = box.closest(".ui-dialog").find(".ui-dialog-buttonpane button").first().prop("disabled", true);
            message.removeClass("br-trouble").text("Sending...");
            $.ajax({
                type: "POST", url: GEMP_SERVER + "/bugReports/player", cache: false, dataType: "json",
                data: data,
                success: function () {
                    box.empty().append($("<p class='br-done' role='status'></p>").text("Report sent. Thank you! The admins will look at it."));
                    box.dialog("option", "buttons", {"Close": function () { $(this).dialog("close"); }});
                },
                error: function (xhr) {
                    button.prop("disabled", false);
                    trouble(that.problem(xhr.status), xhr.status === 404 || xhr.status === 409 ? name : null);
                }
            });
        };

        // Letters typed here are words, not the table's shortcuts. Escape still closes the box.
        box.bind("keydown keyup keypress", function (event) {
            if (others && event.which !== 27)
                event.stopPropagation();
        });
        box.dialog({
            title: "Report a Player",
            dialogClass: "bug-report",
            resizable: false,
            width: Math.min(440, $(window).width() - 16),
            maxHeight: $(window).height() - 16,
            buttons: {
                "Send report": send,
                "Cancel": function () { $(this).dialog("close"); }
            },
            close: function () { $(this).dialog("destroy").remove(); }
        });
        var ignore = function (failed) { return {"0": failed, "401": failed, "403": failed, "500": failed}; };
        if (!others)
            new PlayerPicker(name, {
                search: function (prefix, limit, done, failed) {
                    hall.comm.searchHallPlayers(prefix, limit, function (json) { done((json && json.players) || []); }, ignore(function () { failed(); }));
                },
                players: function () { return hall.hallPlayerNames || []; },
                self: function () { return (hall.userInfo && hall.userInfo.name) || ""; }
            });
        (others && others.length === 1 ? reason : name).focus();
    }
};
