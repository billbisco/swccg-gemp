/* The look check gallery (lookchecks.html). Test server only: on any other server the list answers 404. */
$(document).ready(function () {
    var url = GEMP_SERVER + "/lookChecks";
    var participantId = getUrlParam("participantId");
    var who = participantId == null ? {} : { participantId: participantId };

    function say(text) {
        $("#message").removeClass("trouble").text(text);
    }

    function sayTrouble(text) {
        $("#message").addClass("trouble").text(text);
        window.scrollTo(0, 0);
    }

    /** Why a request failed, in plain words. */
    function reason(xhr) {
        switch (xhr.status) {
            case 0: return "The server did not answer. Check your internet connection, or wait a minute if the Test server is being updated, then reload the page.";
            case 401: return "Your sign-in is not valid any more. Sign in again, or sign out to look around as a guest.";
            case 403: return "The server refused the request because it did not come from this site. Reload the page and try again.";
            case 404: return "Look checks are only on the Test server, test.swccg.com, and this is not it.";
            case 429: return "Too many games were opened from your address in the last hour. Try again later.";
            case 502: case 503: case 504: return "The Test server is busy or being updated. Try again in a few minutes.";
            default: return "The server had a problem (error " + xhr.status + "). Try again in a few minutes.";
        }
    }

    function when(time) {
        var date = new Date(time);
        return isNaN(date.getTime()) ? "" : date.toLocaleString();
    }

    function open(id, side) {
        $("button").attr("disabled", "disabled");
        say("Setting up the table...");
        $.ajax({
            type: "POST", url: url + "/open", cache: false, dataType: "json", data: $.extend({ id: id, side: side }, who),
            success: function (game) {
                window.location.href = "game.html?gameId=" + encodeURIComponent(game.gameId) + "&lookcheck=1" + (game.guest ? "&guest=1" : "")
                    + (participantId == null ? "" : "&participantId=" + encodeURIComponent(participantId));
            },
            error: function (xhr) {
                $("button").removeAttr("disabled");
                sayTrouble("The game could not be opened. " + reason(xhr));
            }
        });
    }

    function lastResult(last) {
        if (last == null)
            return $("<p class='last'></p>").text("Nobody has checked this yet.");
        return $("<p class='last'></p>").addClass(last.looksRight ? "right" : "wrong")
            .text((last.looksRight ? "Looks right" : "Something is wrong") + ", said " + (last.user || "somebody") + " on " + when(last.time)
                + (last.note ? ": " + last.note : "."));
    }

    function row(check) {
        var pictures = $("<div class='pictures'></div>");
        for (var i = 0; i < check.cards.length; i++) {
            var picture = Card.getImageUrl(check.cards[i]);
            if (picture != null)
                pictures.append($("<a target='_blank'></a>").attr("href", picture)
                    .append($("<img loading='lazy'>").attr({ src: picture, alt: check.title })));
        }
        var other = check.side == "DARK" ? "Light" : "Dark";
        return $("<div class='check'></div>").attr("id", check.id).append(pictures, $("<div class='words'></div>").append(
            $("<h2></h2>").text(check.title),
            $("<p></p>").text(check.why),
            lastResult(check.last),
            $("<div class='buttons'></div>").append(
                $("<button type='button' class='open'></button>").text("Open the game").click(function () { open(check.id, ""); }),
                $("<button type='button'></button>").text("Sit on the other side (" + other + ")").click(function () { open(check.id, other.toLowerCase()); }))));
    }

    function allResults(results) {
        var table = $("<table></table>").append("<tr><th>Time</th><th>Look check</th><th>Who</th><th>Answer</th><th>Note</th><th>Game</th></tr>");
        for (var i = results.length - 1; i >= 0; i--) {
            var result = results[i];
            var line = $("<tr></tr>");
            $.each([when(result.time), result.check, result.user, result.looksRight ? "Looks right" : "Something is wrong", result.note, result.game],
                function (n, text) { line.append($("<td></td>").text(text)); });
            table.append(line);
        }
        $("#results").empty().append($("<h2></h2>").text("All answers"), table);
    }

    $.ajax({
        type: "GET", url: url, cache: false, dataType: "json", data: who,
        success: function (answer) {
            if (answer.checks.length == 0)
                return sayTrouble("The list is empty: this server has no look checks.");
            say("");
            if (answer.guest)
                $("#who").text("You are not signed in, and you don't need to be. Your answers are saved as \"guest\".");
            for (var i = 0; i < answer.checks.length; i++)
                $("#checks").append(row(answer.checks[i]));
            // lookchecks.html#id, the links on howtotest.html
            var asked = document.getElementById(window.location.hash.substring(1));
            if (asked && $(asked).hasClass("check"))
                asked.scrollIntoView();
            if (answer.admin)
                $.ajax({ type: "GET", url: url + "/results", cache: false, dataType: "json", data: who,
                    success: function (all) { if (all.results.length > 0) allResults(all.results); } });
        },
        error: function (xhr) {
            sayTrouble("The list could not be loaded. " + reason(xhr));
        }
    });
});
