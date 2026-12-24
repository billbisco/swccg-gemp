/* The look check gallery (lookchecks.html). Test server only: on any other server the list answers 404. */
$(document).ready(function () {
    var url = GEMP_SERVER + "/lookChecks";
    var participantId = getUrlParam("participantId");
    var who = participantId == null ? {} : { participantId: participantId };

    function say(text) {
        $("#message").text(text);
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
                window.location.href = "game.html?gameId=" + encodeURIComponent(game.gameId) + "&lookcheck=1"
                    + (participantId == null ? "" : "&participantId=" + encodeURIComponent(participantId));
            },
            error: function () {
                $("button").removeAttr("disabled");
                say("The game could not be opened.");
            }
        });
    }

    function lastResult(last) {
        if (last == null)
            return $("<p class='last'></p>").text("Nobody has checked this yet.");
        return $("<p class='last'></p>").addClass(last.looksRight ? "right" : "wrong")
            .text((last.looksRight ? "Looks right" : "Something is wrong") + ", said " + last.user + " on " + when(last.time)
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
            for (var i = 0; i < answer.checks.length; i++)
                $("#checks").append(row(answer.checks[i]));
            if (answer.admin)
                $.ajax({ type: "GET", url: url + "/results", cache: false, dataType: "json", data: who,
                    success: function (all) { if (all.results.length > 0) allResults(all.results); } });
        },
        error: function (xhr) {
            if (xhr.status == 401)
                $("#message").empty().append("Please ", $("<a href='index.html'></a>").text("sign in"), " first, then open this page again.");
            else
                say(xhr.status == 404 ? "Look checks are only on the Test server." : "The list could not be loaded.");
        }
    });
});
