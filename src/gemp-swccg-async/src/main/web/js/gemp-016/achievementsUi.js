/**
 * My Account > Achievements. GET /achievements returns every catalog row and the earns for one player.
 * Black is not earned, silver is a casual game, gold is a league or tournament game.
 * The replay link is the earliest earn that still has a recording (game.html?replayId=Name$recording).
 * Another player's board: hall.html#account/achievements?player=Name (hallLinks.js, PlayerMenu.achievementsAction). It
 * is the same page, read-only, and without the replays of that player's casual games.
 * Clicking a plaque opens the explanation on that plaque. Side and category filter the grid.
 * The plaques are made once for a board; a filter hides and shows them, so no picture is made again (#1965).
 */
var AchievementsUI = Class.extend({
    url: null,
    container: null,
    board: null,
    player: "",          // whose board; "" is the viewer's own
    request: 0,
    metalFilter: "all",
    sideFilter: "",
    groupFilter: "",
    eventFilter: "",
    selectedId: null,
    selectedView: null,
    sections: null,      // [{name, element, cells: [{tile, button, metal}]}], as drawn
    parts: null,         // the filters, the totals and the line for an empty board

    init: function (url, options) {
        this.url = url;
        this.container = options.container;
        // A link opened in a new tab names the player before this page is there to be told by the router
        this.player = AchievementsUI.linkedPlayer(window.location.hash);
        this.request = 0;
        this.metalFilter = "all";
        this.sideFilter = "";
        this.groupFilter = "";
        this.eventFilter = "";
        this.selectedId = null;
        this.selectedView = null;
        var that = this;
        this.container.on("click", ".ach-tile", function (event) {
            if ($(event.target).closest("a, .ach-pop-close").length)
                return;
            var id = $(this).attr("data-id");
            that.select(that.selectedId === id ? null : id);
        });
        this.container.on("click", ".ach-pop-close", function () { that.select(null); });
        $(window).on("resize.achievements", function () { that.placePop(); });
        if (options.board)
            this.show(options.board);
        else
            this.refresh();
    },

    refresh: function () {
        var that = this;
        var request = ++this.request;       // an answer for a board that is no longer wanted is dropped
        var data = {participantId: getUrlParam("participantId")};
        if (this.player)
            data.player = this.player;
        this.container.html("<p class='ach-status'>Loading achievements…</p>");
        $.ajax({
            type: "GET",
            url: this.url + "/achievements",
            cache: false,
            dataType: "json",
            data: data,
            success: function (board) {
                if (request === that.request)
                    that.show(board);
            },
            error: function (xhr) {
                if (request !== that.request)
                    return;
                that.board = null;
                that.container.empty();
                if (that.player && xhr && xhr.status === 404)
                    that.container.append($("<p class='ach-status'></p>").text("There is no player called " + that.player + "."));
                else
                    that.container.append("<p class='ach-status'>Achievements could not be loaded.</p>");
                if (that.player)
                    that.container.append(that.ownLink());
            }
        });
    },

    // A hall link (hallLinks.js): ?player=Name shows that player's board, no name the viewer's own.
    applyLink: function (params) {
        var player = params && params.player ? String(params.player).trim() : "";
        if (player === this.player)
            return;
        this.player = player;
        this.eventFilter = "";
        this.selectedId = null;
        this.selectedView = null;
        this.refresh();
    },

    ownLink: function () {
        return $("<p class='ach-own'></p>").append($("<a class='ach-event-page'></a>").attr("href", "#account/achievements").text("My achievements"));
    },

    show: function (board) {
        this.board = board || {player: "", groups: []};
        this.draw();
    },

    draw: function () {
        var that = this;
        var board = this.board;
        var root = $("<div class='ach-board'></div>");
        var summary = $("<p class='ach-summary'></p>");
        var bar = $("<div class='ach-bar'></div>");
        bar.append(summary);

        var metal = $("<select class='ach-metal'></select>");
        metal.append("<option value='all'>All</option><option value='earned'>Earned</option><option value='locked'>Locked</option>");
        metal.val(this.metalFilter);
        bar.append($("<label></label>").text("Show ").append(metal));

        var side = $("<select class='ach-side'></select>");
        side.append("<option value=''>All sides</option>");
        side.append("<option value='Generic'>Generic</option>");
        side.append("<option value='Light Side'>Light Side</option>");
        side.append("<option value='Dark Side'>Dark Side</option>");
        side.val(this.sideFilter);
        bar.append($("<label></label>").text("Side ").append(side));

        var group = $("<select class='ach-group'></select>");
        bar.append($("<label></label>").text("Category ").append(group));

        var events = this.eventNames();
        var event = $("<select class='ach-event'></select>");
        event.append("<option value=''>Lifetime</option>");
        $.each(events, function (i, name) {
            event.append($("<option></option>").attr("value", name).text(name));
        });
        if (this.eventFilter)
            event.val(this.eventFilter);
        bar.append($("<label></label>").text("Event ").append(event));

        var eventPage = $("<a class='ach-event-page'></a>").text("Event achievements");
        bar.append(eventPage);

        var grid = $("<div class='ach-groups'></div>");
        this.sections = $.map(board.groups || [], function (one) {
            var element = $("<section class='ach-group'></section>");
            element.append($("<h2></h2>").text(one.name));
            var cells = $("<div class='ach-grid'></div>");
            var section = {name: one.name, element: element, cells: []};
            $.each(one.tiles || [], function (i, tile) {
                var cell = that.cell(tile);
                section.cells.push(cell);
                cells.append(cell.button);
            });
            grid.append(element.append(cells));
            return section;
        });
        var none = $("<p class='ach-status'>No achievements match these filters.</p>");
        grid.append(none);

        this.parts = {summary: summary, group: group, eventPage: eventPage, none: none};
        this.applyFilters();

        if (this.player && board.self === false)
            root.append($("<h2 class='ach-player'></h2>").text(board.player)).append(this.ownLink());
        root.append(bar).append(grid);
        this.container.empty().append(root);
        this.placePop();

        var refilter = function () {
            that.metalFilter = metal.val();
            that.sideFilter = side.val();
            that.groupFilter = group.val();
            that.eventFilter = event.val();
            that.applyFilters();
            that.placePop();
        };
        metal.add(side).add(group).add(event).on("change", refilter);
    },

    /** Shows the plaques that match the filters, in the metal of the chosen event, and the totals. */
    applyFilters: function () {
        var that = this;
        if (this.groupFilter && this.sideFilter && !this.groupHasSide(this.groupFilter, this.sideFilter))
            this.groupFilter = "";
        this.fillGroups(this.parts.group);

        var eventHref = "includes/event-achievements.html";
        if (this.eventFilter)
            eventHref += "?event=" + encodeURIComponent(this.eventFilter);
        this.parts.eventPage.attr("href", eventHref);

        var shown = 0;
        var gold = 0;
        var points = 0;
        var inView = 0;
        var earned = 0;
        var selected = null;
        $.each(this.sections, function (i, section) {
            var wanted = !that.groupFilter || section.name === that.groupFilter;
            var shownHere = 0;
            $.each(section.cells, function (j, cell) {
                var tile = cell.tile;
                var view = null;
                if (wanted && (!that.sideFilter || tile.side === that.sideFilter)) {
                    var counted = that.viewOf(tile, true);
                    if (counted) {
                        inView++;
                        if (counted.count > 0) {
                            earned++;
                            points += tile.points || 0;
                        }
                        if (counted.metal === "gold")
                            gold++;
                    }
                    view = that.viewOf(tile, false);
                }
                cell.button.prop("hidden", !view);
                if (!view)
                    return;
                shownHere++;
                that.setMetal(cell, view.metal);
                if (tile.id === that.selectedId)
                    selected = view;
            });
            section.element.prop("hidden", !shownHere);
            shown += shownHere;
        });
        this.parts.none.prop("hidden", shown > 0);

        if (this.eventFilter)
            this.parts.summary.text(earned + " earned in this event · " + points + " points");
        else
            this.parts.summary.text(earned + " of " + inView + " earned · " + gold + " gold");

        this.selectedView = selected;
        if (!selected)
            this.selectedId = null;
    },

    /** The categories that have an achievement of the chosen side. */
    fillGroups: function (group) {
        var that = this;
        group.empty().append("<option value=''>All categories</option>");
        $.each(this.board.groups || [], function (i, one) {
            if (that.sideFilter && !that.groupHasSide(one.name, that.sideFilter))
                return;
            group.append($("<option></option>").attr("value", one.name).text(one.name));
        });
        group.val(this.groupFilter);
    },

    /** Opens the details of one plaque, or closes them (null). The board stays as it is. */
    select: function (id) {
        var cell = id === null ? null : this.cellOf(id);
        this.selectedView = cell ? this.viewOf(cell.tile, false) : null;
        this.selectedId = this.selectedView ? id : null;
        this.placePop();
    },

    cellOf: function (id) {
        var found = null;
        $.each(this.sections || [], function (i, section) {
            $.each(section.cells, function (j, cell) {
                if (cell.tile.id === id)
                    found = cell;
            });
        });
        return found;
    },

    groupHasSide: function (name, sideName) {
        var found = false;
        $.each(this.board.groups || [], function (i, one) {
            if (one.name !== name)
                return;
            $.each(one.tiles || [], function (j, tile) {
                if (tile.side === sideName)
                    found = true;
            });
        });
        return found;
    },

    eventNames: function () {
        var seen = {};
        var names = [];
        $.each(this.board.groups || [], function (i, one) {
            $.each(one.tiles || [], function (j, tile) {
                $.each(tile.earns || [], function (k, earn) {
                    if (earn.event && !seen[earn.event]) {
                        seen[earn.event] = true;
                        names.push(earn.event);
                    }
                });
            });
        });
        names.sort();
        return names;
    },

    // The tile as the current filters see it. Null when this event did not earn it.
    // ignoreMetal keeps the lifetime and event totals steady while Show is Earned or Locked.
    viewOf: function (tile, ignoreMetal) {
        var earns = tile.earns || [];
        if (this.eventFilter) {
            var eventName = this.eventFilter;
            earns = $.grep(earns, function (earn) { return earn.event === eventName; });
            if (!earns.length)
                return null;
        }
        var metal = "black";
        var silver = false;
        var first = null;
        var replay = null;
        var replayAt = null;
        $.each(earns, function (i, earn) {
            if (earn.metal === "gold")
                metal = "gold";
            else if (earn.metal === "silver")
                silver = true;
            if (first == null || earn.at < first)
                first = earn.at;
            if (earn.replay && (replayAt == null || earn.at < replayAt)) {
                replay = earn.replay;
                replayAt = earn.at;
            }
        });
        if (metal === "black" && silver)
            metal = "silver";
        var count = earns.length;
        if (!ignoreMetal) {
            if (this.metalFilter === "earned" && count === 0)
                return null;
            if (this.metalFilter === "locked" && count > 0)
                return null;
        }
        return {tile: tile, metal: metal, count: count, first: first, replay: replay};
    },

    /** One plaque. setMetal gives it its colour and its picture. */
    cell: function (tile) {
        var button = $("<button type='button' class='ach-tile'></button>");
        button.attr("data-id", tile.id);
        button.append("<span class='ach-plaque'><span class='ach-fallback'></span></span>");
        button.append($("<span class='ach-name'></span>").text(tile.name));
        return {tile: tile, button: button, metal: null};
    },

    setMetal: function (cell, metal) {
        if (cell.metal === metal)
            return;
        cell.button.removeClass("ach-metal-" + cell.metal).addClass("ach-metal-" + metal);
        cell.metal = metal;
        var plaque = cell.button.children(".ach-plaque");
        plaque.children("img").remove();
        plaque.append(AchievementsUI.fileImg(cell.tile.name, metal));
    },

    placePop: function () {
        var view = this.selectedView;
        this.container.find(".ach-pop").remove();
        this.container.find(".ach-group-open").removeClass("ach-group-open");
        this.container.find(".ach-selected").removeClass("ach-selected");
        if (!view)
            return;
        var tile = this.cellOf(view.tile.id).button.addClass("ach-selected");
        var grid = tile.closest(".ach-grid");
        grid.closest(".ach-group").addClass("ach-group-open");
        var pop = $("<div class='ach-pop'></div>");
        this.fillPop(pop, view);
        grid.append(pop);
        var tr = tile[0].getBoundingClientRect();
        var gr = grid[0].getBoundingClientRect();
        var width = Math.min(300, Math.max(160, gr.width - 8));
        var left = tr.left - gr.left;
        if (left + width > gr.width)
            left = Math.max(0, gr.width - width - 8);
        pop.css({left: left + "px", top: (tr.bottom - gr.top + 6) + "px", width: width + "px"});
    },

    fillPop: function (pop, view) {
        var tile = view.tile;
        pop.append($("<button type='button' class='ach-pop-close'></button>").text("Close"));
        pop.append($("<h2></h2>").text(tile.name));
        pop.append($("<p class='ach-pop-desc'></p>").text(tile.description || ""));
        var facts = $("<dl class='ach-facts'></dl>");
        facts.append("<dt>Points</dt>").append($("<dd></dd>").text(tile.points));
        if (tile.side)
            facts.append("<dt>Side</dt>").append($("<dd></dd>").text(tile.side));
        if (tile.retired)
            facts.append("<dt>Status</dt>").append($("<dd></dd>").text("Retired: no longer earned"));
        facts.append("<dt>Earned</dt>").append($("<dd></dd>").text(view.count ? view.count + " (" + view.metal + ")" : "Not yet"));
        if (view.first != null)
            facts.append("<dt>First</dt>").append($("<dd></dd>").text(AchievementsUI.formatWhen(view.first)));
        if (view.count) {
            var replay = $("<dd></dd>");
            if (view.replay) {
                replay.append($("<a target='_blank' rel='noopener'></a>").text("Replay")
                    .attr("href", "game.html?replayId=" + view.replay)
                    .attr("title", "Opens the replay in a new tab"));
            } else {
                replay.append($("<i></i>").text(this.board && this.board.self === false ? "not shown" : "not stored"));
            }
            facts.append("<dt>Replay</dt>").append(replay);
        }
        pop.append(facts);
    }
});

// Direct wiki picture URLs (achievementImages.js). Same builder as in-game unlocks.
AchievementsUI.fileUrls = function (name, metal) {
    return AchievementImages.urls(name, metal);
};

AchievementsUI.fileUrl = function (name, metal) {
    var urls = AchievementsUI.fileUrls(name, metal);
    return urls.length ? urls[0] : "";
};

/** An <img> for the achievement's picture that falls back to the other wiki name if the first is missing. */
AchievementsUI.fileImg = function (name, metal) {
    return AchievementImages.fileImg(name, metal);
};

/** The player named by a link to somebody's board (#account/achievements?player=Name), else "". */
AchievementsUI.linkedPlayer = function (hash) {
    var query = /^#account\/achievements\/?\?(.*)$/.exec(hash || "");
    var player = query && typeof GempLinks !== "undefined" ? GempLinks.parseQuery(query[1]).player : "";
    return player ? player.trim() : "";
};

AchievementsUI.formatWhen = function (ms) {
    var date = new Date(ms);
    if (isNaN(date.getTime()))
        return "";
    return date.toLocaleString();
};
