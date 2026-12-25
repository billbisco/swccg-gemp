/*
 * "Report a Player" in the Game Hall: who, why, and what happened. Admins read it under Admin > Problem Reports. The page
 * learns only whether it was saved, and the reported player is not told.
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
            case 429: return "You have sent several reports in the last day. Thank you! Please keep this one and send it tomorrow.";
            case 503: return "This server can't save reports about players yet.";
            default: return "The report was not saved (error " + status + "). Please try again.";
        }
    },

    open: function (hall) {
        if ($("#reportPlayer").length) {
            $("#reportPlayerName").focus();
            return;
        }
        var that = this, box = $("<div id='reportPlayer'></div>");
        var name = $("<input id='reportPlayerName' type='text' maxlength='50' autocomplete='off'>");
        var reason = $("<select id='reportPlayerReason'></select>").append($("<option value=''></option>").text("Choose a reason"));
        $.each(this.REASONS, function (code, words) { reason.append($("<option></option>").attr("value", code).text(words)); });
        var note = $("<textarea id='reportPlayerNote' rows='6'></textarea>").attr("maxlength", this.LENGTH);
        var message = $("<p class='br-message' role='status' aria-live='polite'></p>");
        var label = function (field, words) { return $("<label></label>").attr("for", field.attr("id")).text(words); };
        box.append(label(name, "Player"), name, label(reason, "Reason"), reason,
            label(note, "What happened, and when? If it was in a game, add the link of its replay (My Account, My Game History)."), note,
            $("<p class='br-hint'></p>").text("Only the admins of this site read this, with your name. The player is not told. For a fault of the game itself, use Report a Bug."), message);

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
            var button = box.closest(".ui-dialog").find(".ui-dialog-buttonpane button").first().prop("disabled", true);
            message.removeClass("br-trouble").text("Sending...");
            $.ajax({
                type: "POST", url: GEMP_SERVER + "/bugReports/player", cache: false, dataType: "json",
                data: {player: player, reason: reason.val(), note: words},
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
        new PlayerPicker(name, {
            search: function (prefix, limit, done, failed) {
                hall.comm.searchHallPlayers(prefix, limit, function (json) { done((json && json.players) || []); }, ignore(function () { failed(); }));
            },
            players: function () { return hall.hallPlayerNames || []; },
            self: function () { return (hall.userInfo && hall.userInfo.name) || ""; }
        });
        name.focus();
    }
};
