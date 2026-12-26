/*
 * Admin > Statistics: visits, and games started, finished and left, by day and by week (docs/statistics.md).
 */
var StatisticsAdmin = {
    COLUMNS: [["hall", "Hall visits"], ["start", "Start page visits"], ["started", "Games started"], ["finished", "Games finished"], ["left", "Games left"]],
    MORE: [["cancelled", "Games cancelled"], ["resumed", "Games taken up again"], ["turn3", "Reached turn 3"], ["turn5", "Reached turn 5"], ["turn10", "Reached turn 10"],
        ["frontpage", "Games from the swccg.com buttons"], ["signups", "Guests who signed up"], ["wiki", "Links to the wiki"], ["site", "Links to swccg.com"]],
    answer: null,
    by: "days",

    init: function () {
        var that = this;
        $("#statistics-days").button().click(function () { that.by = "days"; that.draw(); });
        $("#statistics-weeks").button().click(function () { that.by = "weeks"; that.draw(); });
        $("#statistics-reload").button().click(function () { that.load(); });
        this.load();
    },

    load: function () {
        var that = this;
        $("#statistics-message").text("Loading...");
        $.ajax({
            type: "GET", url: GEMP_SERVER + "/metrics", cache: false, dataType: "json",
            success: function (answer) {
                that.answer = answer;
                that.draw();
            },
            error: function (xhr) {
                $("#statistics-message").text(xhr.status === 403 || xhr.status === 401 ? "Only admins can see the statistics."
                    : "The statistics could not be loaded (error " + xhr.status + ").");
            }
        });
    },

    /** "3 guests, 9 members" */
    split: function (values) {
        return values[1] + (values[1] === 1 ? " guest, " : " guests, ") + values[2] + (values[2] === 1 ? " member" : " members");
    },

    /** "Fri, 25 Dec" for a day such as "2026-12-25". */
    dayName: function (day) {
        return new Date(day + "T00:00:00Z").toLocaleDateString("en-GB", {weekday: "short", day: "numeric", month: "short", timeZone: "UTC"});
    },

    rowName: function (row, index, by) {
        if (index === 0)
            return by === "days" ? "Today so far" : "This week so far";
        return by === "days" ? this.dayName(row.from) : "Week of " + this.dayName(row.from).replace(/^\w+,? /, "");
    },

    /** "12 of 15 fine (80%)" */
    fine: function (ran) {
        var all = ran[0] + ran[1];
        return all === 0 ? "no answers" : ran[0] + " of " + all + " fine (" + Math.round(100 * ran[0] / all) + "%)";
    },

    /** How the games ran, by the one tap of their players: by day or week, and for 12 weeks by bot and by format. */
    drawRan: function (root) {
        var that = this;
        var one = function (title, rows) {
            $("<h2></h2>").text(title).appendTo(root);
            if (rows.length === 0) {
                $("<p></p>").text("No answers yet.").appendTo(root);
                return;
            }
            var body = $("<tbody></tbody>").appendTo($("<table></table>").appendTo(root).append($("<thead></thead>").append($("<tr></tr>").append(
                $.map(["", "Fine", "Something off", "Together"], function (name) { return $("<th scope='col'></th>").text(name).get(); })))));
            $.each(rows, function (i, row) {
                $("<tr></tr>").appendTo(body).append($("<th scope='row'></th>").text(row[0]), $("<td data-name='Fine'></td>").append($("<b></b>").text(row[1][0])),
                    $("<td data-name='Something off'></td>").append($("<b></b>").text(row[1][1])), $("<td data-name='Together'></td>").text(that.fine(row[1])));
            });
        };
        var named = function (counts, names) { return $.map(counts || {}, function (ran, name) { return [[names[name] || name, ran]]; }); };
        one("How did the game run? " + (this.by === "days" ? "By day" : "By week"), $.map(this.answer[this.by], function (row, index) {
            return row.ran[0] + row.ran[1] > 0 ? [[that.rowName(row, index, that.by), row.ran]] : [];
        }));
        one("The same by opponent, the last 12 weeks", named(this.answer.ranByBot, {none: "People only", several: "More than two players", ozzel: "OzzelBot", yoda: "YodaBot", rando: "Another bot"}));
        one("The same by format, the last 12 weeks", named(this.answer.ranByFormat, {}));
    },

    /** "4 of 10 (40%)"; nothing when no player's time is over yet. */
    cameBack: function (back) {
        return back[1] === 0 ? "\u2013" : back[0] + " of " + back[1] + " (" + Math.round(100 * back[0] / back[1]) + "%)";
    },

    /** Whether new players come back, by the month of their first game. */
    drawReturning: function (root) {
        var that = this, names = ["New players", "Back in days 1 to 7", "Back in days 8 to 30", "Back in days 31 to 90"];
        $("<h2></h2>").text("Do new players come back?").appendTo(root);
        $("<p></p>").text("Accounts by the month of their first finished game, and how many finished another one later. All kinds of games count, also sabacc and Podraces; "
            + "guests do not. One person with two accounts is two. Only players whose days are over are counted.").appendTo(root);
        var body = $("<tbody></tbody>").appendTo($("<table></table>").appendTo(root).append($("<thead></thead>").append($("<tr></tr>").append(
            $.map(["First game"].concat(names), function (name) { return $("<th scope='col'></th>").text(name).get(); })))));
        $.each(this.answer.returning || [], function (i, row) {
            var line = $("<tr></tr>").appendTo(body).append($("<th scope='row'></th>").text(
                new Date(row.month + "-01T00:00:00Z").toLocaleDateString("en-GB", {month: "short", year: "numeric", timeZone: "UTC"})));
            $.each([row.players].concat($.map(row.back, function (back) { return that.cameBack(back); })), function (k, text) {
                $("<td></td>").attr("data-name", names[k]).text(text).appendTo(line);
            });
        });
    },

    draw: function () {
        var that = this;
        var today = $("#statistics-today").empty(), table = $("#statistics-table").empty();
        if (this.answer == null)
            return;
        if (!this.answer.available) {
            $("#statistics-message").text("There are no statistics on this server: the database could not be read.");
            return;
        }
        $("#statistics-message").text("");
        $("#statistics-days").toggleClass("ui-state-active", this.by === "days");
        $("#statistics-weeks").toggleClass("ui-state-active", this.by === "weeks");

        $("<h2></h2>").text("Today so far").appendTo(today);
        var tiles = $("<div class='statistics-tiles'></div>").appendTo(today);
        $.each(this.COLUMNS, function (i, column) {
            var values = that.answer.days[0][column[0]];
            $("<div class='statistics-tile'></div>").append($("<b></b>").text(values[0]), $("<span></span>").text(column[1]),
                $("<small></small>").text(that.split(values))).appendTo(tiles);
        });
        var more = $("<p class='statistics-more'></p>").appendTo(today);
        more.text($.map(this.MORE, function (one) { return one[1] + ": " + that.answer.days[0][one[0]]; }).join(", ") + ".");

        $("<h2></h2>").text(this.by === "days" ? "The last 30 days" : "The last 12 weeks").appendTo(table);
        var rows = $("<table></table>").appendTo(table);
        var head = $("<tr></tr>").appendTo($("<thead></thead>").appendTo(rows)).append($("<th scope='col'></th>").text(this.by === "days" ? "Day" : "Week"));
        $.each(this.COLUMNS, function (i, column) { $("<th scope='col'></th>").text(column[1]).appendTo(head); });
        var body = $("<tbody></tbody>").appendTo(rows);
        $.each(this.answer[this.by], function (index, row) {
            var line = $("<tr></tr>").appendTo(body).append($("<th scope='row'></th>").text(that.rowName(row, index, that.by)));
            $.each(that.COLUMNS, function (i, column) {
                var values = row[column[0]];
                var cell = $("<td></td>").attr("data-name", column[1]).append($("<b></b>").text(values[0])).appendTo(line);
                if (values[0] > 0)
                    $("<small></small>").text(that.split(values)).appendTo(cell);
            });
        });
        this.drawReturning(table);
        this.drawRan(table);
        if (this.by === "weeks")
            $("<p></p>").text("A week adds up its days: a browser that comes on three days is three visits.").appendTo(table);
    }
};
if (typeof module !== "undefined")
    module.exports = StatisticsAdmin;
