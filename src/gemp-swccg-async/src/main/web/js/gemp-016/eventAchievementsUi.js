/**
 * Achievements earned in one event, and the players who earned each one.
 * GET /achievements/event?event=KEY. A player is listed once; gold wins over silver.
 * jQuery 1.6.2: bind, not on or off.
 */
var EventAchievementsUI = function (url, container) {
    this.url = url;
    this.container = container;
    this.load();
};

EventAchievementsUI.prototype.load = function () {
    var that = this;
    var eventKey = EventAchievementsUI.eventKey();
    if (!eventKey) {
        this.container.html("<p class='ach-status'>No event was given.</p>");
        return;
    }
    $("#eventAchievementsTitle").text("Achievements in " + eventKey);
    this.container.html("<p class='ach-status'>Loading achievements…</p>");
    $.ajax({
        type: "GET",
        url: this.url + "/achievements/event",
        cache: false,
        dataType: "json",
        data: {event: eventKey},
        success: function (page) { that.show(page); },
        error: function () {
            that.container.html("<p class='ach-status'>Event achievements could not be loaded.</p>");
        }
    });
};

EventAchievementsUI.prototype.show = function (page) {
    var title = page && page.event ? page.event : "";
    $("#eventAchievementsTitle").text(title ? ("Achievements in " + title) : "Event achievements");
    var root = $("<div class='ach-event'></div>");
    var rows = (page && page.rows) || [];
    if (!rows.length) {
        root.append("<p class='ach-status'>No achievements were earned in this event.</p>");
        this.container.empty().append(root);
        return;
    }
    $.each(rows, function (i, row) {
        var section = $("<section class='ach-event-row'></section>");
        section.append($("<h2></h2>").text(row.name || row.id || ""));
        var points = row.points || 0;
        section.append($("<p class='ach-summary'></p>").text(points + (points === 1 ? " point" : " points")));
        var list = $("<ul></ul>");
        $.each(row.earners || [], function (j, earner) {
            var metal = earner.metal || "silver";
            var item = $("<li></li>");
            item.addClass(metal === "gold" ? "ach-earner-gold" : "ach-earner-silver");
            item.text((earner.player || "") + " (" + metal + ")");
            list.append(item);
        });
        section.append(list);
        root.append(section);
    });
    this.container.empty().append(root);
};

EventAchievementsUI.eventKey = function () {
    var raw = typeof getUrlParam === "function" ? getUrlParam("event") : null;
    if (!raw)
        return "";
    try {
        return decodeURIComponent(raw.replace(/\+/g, " "));
    } catch (e) {
        return raw;
    }
};
