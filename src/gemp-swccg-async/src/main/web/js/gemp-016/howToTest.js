/* The list "Try these cards" on howtotest.html: the look checks, which only the Test server has. */
$(document).ready(function () {
    if (GEMP_UI_ROOT === "/play/") // the live site
        return elsewhere();
    $.ajax({
        type: "GET", url: GEMP_SERVER + "/lookChecks", cache: false, dataType: "json",
        success: function (answer) {
            if (!answer.checks || answer.checks.length === 0)
                return elsewhere();
            $("#any-card").show();
            $("#cards-message").text("Each link leads to a prepared game: the cards are on the table already, and a small box tells you what to do and what you should see.");
            $.each(answer.checks, function (i, check) {
                $("#cards").append($("<li></li>").append(
                    $("<div class='words'></div>").append($("<b></b>").text(check.title), $("<div></div>").text(check.why)),
                    $("<a class='try'></a>").attr("href", "lookchecks.html#" + encodeURIComponent(check.id)).text("Try this card")));
            });
        },
        error: elsewhere
    });

    function elsewhere() {
        $("#cards-message").empty().append("The Test server has prepared games for single cards, with the cards on the table already. Open ",
            $("<a href='https://test.swccg.com/' target='_blank' rel='noopener noreferrer'></a>").text("test.swccg.com"),
            " and look for \"How to test\" in its Game Hall.");
    }
});
