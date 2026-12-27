/*
 * Womp Hunt in the hall's Play flow. Opening a hunt sends you to wompHunt.html. Friends join with the code.
 */
var WompHuntPanel = Class.extend({
    init: function (hall) {
        var that = this;
        this.hall = hall;
        this.panel = $("<div id='create-womp-hunt' class='table-form inner-table-form' style='display:none'></div>");
        this.panel.append("<h1 class='play-form-heading'>Womp Hunt <span class='sabacc-beta-tag'>Beta</span></h1>");
        this.panel.append("<p class='play-subtitle'>One shared screen, one to eight shooters. Beggar's Canyon first. A womp rat's ferocity is a destiny draw, plus one for every other womp rat still here.</p>");
        var seats = $("<div class='play-form-row'></div>");
        seats.append("<span class='play-form-label'>Players</span>");
        this.seats = $("<select class='play-form-select'></select>");
        for (var n = 1; n <= 8; n++)
            this.seats.append("<option value='" + n + "'>" + n + "</option>");
        seats.append(this.seats);
        this.panel.append(seats);
        this.result = $("<div class='play-form-result' role='status'></div>");
        this.panel.append(this.result);
        var actions = $("<div class='play-form-row play-form-actions'></div>");
        var open = $("<button type='button'>Open a hunt</button>");
        open.button().click(function () { that.openHunt(); });
        actions.append(open);
        this.panel.append(actions);
        var joinRow = $("<div class='play-form-row'></div>");
        joinRow.append("<span class='play-form-label'>Code</span>");
        this.code = $("<input type='text' class='play-form-select' maxlength='4' placeholder='ABCD'>");
        joinRow.append(this.code);
        var join = $("<button type='button'>Join</button>");
        join.button().click(function () { that.joinCode(); });
        joinRow.append(join);
        this.panel.append(joinRow);
        this.list = $("<div class='play-form-result'></div>");
        this.panel.append(this.list);
    },

    choiceButton: function () {
        var hall = this.hall;
        var button = $("<button type='button' id='create-womp-hunt-button' class='play-choice-button'><span class='play-choice-title'>"
            + "<svg width='28' height='28' viewBox='0 0 42 42' aria-hidden='true'>"
            + "<ellipse cx='16' cy='24' rx='10' ry='7' fill='#c4844a'/>"
            + "<circle cx='24' cy='20' r='5' fill='#8a5a2b'/>"
            + "<path d='M8 18c2-6 8-8 12-4' stroke='#6b3a1f' stroke-width='2' fill='none'/>"
            + "</svg><span>Womp Hunt</span><span class='sabacc-beta-tag'>Beta</span></span>"
            + "<span class='play-subtitle'>Shoot womp rats before their destiny draw eats the farmers.</span></button>");
        button.button().click(function () { hall.showWompHuntPanel(); });
        return button;
    },

    isOpen: function () {
        return this.panel.is(":visible");
    },

    show: function () {
        this.result.text("");
        this.panel.show();
        this.refresh();
    },

    hide: function () {
        this.panel.hide();
    },

    refresh: function () {
        var that = this;
        $.ajax({
            url: GEMP_SERVER + "/wompHunt/open",
            dataType: "json",
            timeout: 15000,
            success: function (body) {
                that.list.empty();
                var matches = body.matches || [];
                if (!matches.length) {
                    that.list.text("No open hunts right now.");
                    return;
                }
                for (var i = 0; i < matches.length; i++) {
                    var row = matches[i];
                    var button = $("<button type='button'></button>").text(row.matchId + "  " + row.filled + "/" + row.seats + "  " + row.host);
                    button.button().click(function (matchId) {
                        return function () { that.go(matchId, false); };
                    }(row.matchId));
                    that.list.append(button);
                }
            }
        });
    },

    openHunt: function () {
        var that = this;
        $.ajax({
            type: "POST",
            url: GEMP_SERVER + "/wompHunt/open",
            data: {seats: this.seats.val()},
            dataType: "json",
            timeout: 15000,
            success: function (body) {
                if (body.matchId)
                    that.go(body.matchId, true);
                else
                    that.result.text("Could not open a hunt.");
            },
            error: function () { that.result.text("Could not open a hunt."); }
        });
    },

    joinCode: function () {
        var code = $.trim(this.code.val() || "");
        if (code)
            this.go(code.toUpperCase(), false);
    },

    go: function (matchId, alreadyIn) {
        var that = this;
        var leave = function () {
            window.location = GEMP_UI_ROOT + "wompHunt.html?matchId=" + encodeURIComponent(matchId);
        };
        if (alreadyIn) {
            leave();
            return;
        }
        $.ajax({
            type: "POST",
            url: GEMP_SERVER + "/wompHunt/join",
            data: {matchId: matchId},
            dataType: "json",
            timeout: 15000,
            success: function () { leave(); },
            error: function () { that.result.text("That hunt is full or already over."); }
        });
    }
});
