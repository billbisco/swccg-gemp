/**
 * "Bill away for 6 min": who of a table's people is not at the game, in the hall's list of games being played. The server names them
 * two minutes after their page last asked for news (HallServer.processHall, docs/idle-tables.md).
 */
var PlayersAway = {
    /** "1782000000000 Bill,1782000060000 Han Solo" as [{since, name}]; empty for null. */
    parse: function (text) {
        return (text || "").split(",").map(function (entry) {
            var space = entry.indexOf(" ");
            return {since: parseInt(entry.substring(0, space), 10), name: entry.substring(space + 1)};
        }).filter(function (away) { return away.since > 0 && away.name !== ""; });
    },

    /** "6 min", "1 h 20 min", "2 days" */
    time: function (millis) {
        var minutes = Math.max(0, Math.floor(millis / 60000)), hours = Math.floor(minutes / 60);
        if (hours >= 48)
            return Math.floor(hours / 24) + " days";
        return (hours > 0 ? hours + " h " : "") + (hours > 0 && minutes % 60 === 0 ? "" : minutes % 60 + " min");
    },

    text: function (name, since, now) {
        return name + " away for " + PlayersAway.time(now - since).trim();
    },

    show: function (cell, text, clockOffset) {
        PlayersAway.parse(text).forEach(function (away) {
            var name = typeof playerNameText === "function" ? playerNameText(away.name) : away.name;
            cell.append($("<div class='table-away'></div>").attr({"data-since": away.since, "data-name": name})
                .text(PlayersAway.text(name, away.since, Date.now() + (clockOffset || 0))));
        });
    },

    /** Every second, with the ages of the tables. */
    refresh: function (within, clockOffset) {
        $(".table-away", within).each(function () {
            var line = $(this), text = PlayersAway.text(line.attr("data-name"), +line.attr("data-since"), Date.now() + (clockOffset || 0));
            if (line.text() !== text)
                line.text(text);
        });
    }
};

if (typeof module !== "undefined" && module.exports)
    module.exports = PlayersAway;
