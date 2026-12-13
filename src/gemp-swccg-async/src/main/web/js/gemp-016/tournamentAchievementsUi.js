/**
 * Achievements earned in the running Players Championship and Challenger League.
 * GET /achievements/tournament. An icon appears once someone earns it.
 * The name opens that game's deck. Replay opens at the achievement popup.
 * jQuery 1.6.2: bind, not on or off.
 */
var TournamentAchievementsUI = function (url, container) {
    this.url = url;
    this.container = container;
    this.load();
};

TournamentAchievementsUI.prototype.load = function () {
    var that = this;
    this.container.html("<p>Loading achievements…</p>");
    $.ajax({
        type: "GET",
        url: this.url + "/achievements/tournament",
        cache: false,
        dataType: "json",
        success: function (page) { that.show(page); },
        error: function () { that.container.html("<p>Achievements could not be loaded.</p>"); }
    });
};

TournamentAchievementsUI.prototype.show = function (page) {
    var root = $("<div></div>");
    var rows = (page && page.rows) || [];
    var prize = (page && page.prize) || [];
    if (!rows.length)
        root.append("<p>No achievements have been earned in this tournament yet.</p>");
    $.each(rows, function (i, row) {
        var block = $("<div></div>").css({display: "flex", gap: "16px", alignItems: "flex-start", padding: "12px 0", borderBottom: "1px solid #333"});
        var img = $("<img>").attr("alt", row.name || "").attr("width", "80").attr("height", "80")
            .attr("src", AchievementsUI.fileUrl(row.name, "gold"));
        block.append(img);
        var text = $("<div></div>");
        text.append($("<h2></h2>").css({margin: "0 0 6px", fontWeight: "normal"}).text(row.name || ""));
        $.each(row.earners || [], function (j, earner) {
            var line = $("<div></div>").css({margin: "2px 0"});
            if (earner.pairing != null) {
                line.append($("<a></a>")
                    .attr("href", "includes/league-game.html?pairing=" + encodeURIComponent(earner.pairing) + "&player=" + encodeURIComponent(earner.player || ""))
                    .text(earner.player || ""));
            } else {
                line.append($("<span></span>").text(earner.player || ""));
            }
            if (earner.replay) {
                line.append(" ");
                line.append($("<a></a>")
                    .attr("href", "game.html?replayId=" + encodeURIComponent(earner.replay) + "&achievement=" + encodeURIComponent(row.id || ""))
                    .text("Replay"));
            }
            text.append(line);
        });
        block.append(text);
        root.append(block);
    });
    if (prize.length) {
        var score = $("<div></div>").css({marginTop: "18px"});
        score.append($("<h2></h2>").css("fontWeight", "normal").text("Challenger prize"));
        score.append($("<p></p>").text("Points for achievements earned in Challenger League games. A player scores each achievement's points once, however many times they earn it."));
        score.append($("<p></p>").text("Achievements earned in Players Championship games are listed above, but they don't score points for this prize."));
        var list = $("<ul></ul>");
        $.each(prize, function (i, row) {
            var points = row.points || 0;
            list.append($("<li></li>").text((row.player || "") + " — " + points + (points === 1 ? " point" : " points")));
        });
        score.append(list);
        root.append(score);
    }
    this.container.empty().append(root);
};
