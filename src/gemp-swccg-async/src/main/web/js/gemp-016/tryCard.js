/* try.html?card=5_23: one button into a game with this card. Test server only: on any other server the page says so. */
var TryCard = {
    ONLY_ON_TEST: "This page works only on the Test server. This is the live site, where nobody can start a game with a card of their choice.",

    /** Why something failed, in plain words. */
    problem: function (status) {
        switch (Number(status)) {
            case 0: return "The server did not answer. Wait a minute, in case it is being updated, and try again.";
            case 401: return "Your sign-in is not valid any more. Sign in again, or sign out to play as a guest.";
            case 403: return "The server refused the request because it did not come from this site. Reload the page and try again.";
            case 422: return "No table could be set up for this card. Please report the card number.";
            case 429: return "Too many games were opened from your address in the last hour. Try again later.";
            case 502: case 503: case 504: return "The Test server is busy or being updated. Try again in a few minutes.";
            default: return "The server had a problem (error " + status + "). Try again in a few minutes.";
        }
    },

    /** The words on the button for each way to start; the first one is the usual one. */
    label: function (start, usual) {
        var where = start === "ON_TABLE" ? "on the table" : "in my hand";
        return usual ? "Play it" : "Play it " + where;
    },

    /** The address of the game that the server opened. */
    gameLink: function (game, participantId) {
        return "game.html?gameId=" + encodeURIComponent(game.gameId) + "&lookcheck=1" + (game.guest ? "&guest=1" : "")
            + (participantId == null ? "" : "&participantId=" + encodeURIComponent(participantId));
    },

    /** getUrlParam gives the raw text of the address. */
    decode: function (text) {
        try {
            return decodeURIComponent(text.replace(/\+/g, " "));
        } catch (e) {
            return text;
        }
    },

    start: function () {
        this.participantId = getUrlParam("participantId");
        var asked = getUrlParam("card");
        if (asked != null)
            asked = $.trim(this.decode(asked));
        if (GEMP_UI_ROOT === "/play/")
            return this.onlyOnTest(asked);
        if (this.participantId != null)
            $("<input type='hidden' name='participantId'>").val(this.participantId).appendTo("#choose");
        $("#cardId").val(asked || "");
        this.show(asked || "1_168", !asked);
    },

    trouble: function (text) {
        $("#message").addClass("trouble").text(text);
    },

    onlyOnTest: function (asked) {
        $("#choose").hide();
        this.trouble(this.ONLY_ON_TEST + " ");
        $("#message").append($("<a></a>").css("color", "#fff").attr("href", "https://test.swccg.com/gemp-swccg/try.html" + (asked ? "?card=" + encodeURIComponent(asked) : ""))
            .text("Open it on the Test server"));
    },

    show: function (asked, onlyLooking) {
        var that = this;
        $.ajax({
            type: "GET", url: GEMP_SERVER + "/lookChecks/card", cache: false, dataType: "json", data: this.with({card: asked}),
            success: function (card) {
                if (onlyLooking)
                    $("#cardId").focus();
                else if (card.found)
                    that.draw(card);
                else
                    that.trouble("There is no card with the number \"" + asked + "\". Write the set and the card, for example 5_23. Older versions have a letter at the end, for example 211_10o.");
            },
            error: function (xhr) {
                if (Number(xhr.status) === 404)
                    that.onlyOnTest(asked);
                else
                    that.trouble(that.problem(xhr.status));
            }
        });
    },

    with: function (data) {
        if (this.participantId != null)
            data.participantId = this.participantId;
        return data;
    },

    draw: function (card) {
        var that = this;
        var picture = Card.getImageUrl(card.card) || Card.getImageUrl(Card.StripBlueprintId(card.card));
        var words = $("<div class='words'></div>").append($("<h2></h2>").text(card.title),
            $("<p></p>").text(card.kind + ", " + (card.side === "DARK" ? "Dark" : "Light") + " Side, number " + card.card));
        var buttons = $("<div class='buttons'></div>").appendTo(words);
        $.each(card.starts, function (i, start) {
            $("<button type='button'></button>").addClass(i === 0 ? "play" : "").text(that.label(start, i === 0))
                .click(function () { that.open(card.card, start); }).appendTo(buttons);
        });
        $("<p></p>").text(card.starts[0] === "ON_TABLE" ? "The card starts on the table." : "The card starts in your hand.").appendTo(words);
        if (card.prepared.length) {
            var list = $("<ul></ul>");
            $.each(card.prepared, function (i, check) {
                list.append($("<li></li>").append($("<a></a>").attr("href", "lookchecks.html#" + encodeURIComponent(check.id)).text(check.title)));
            });
            words.append($("<p></p>").text("There are also games with written steps for this card:"), list);
        }
        $("#card").empty().append(picture ? $("<img>").attr({src: picture, alt: card.title}) : "", words).show();
    },

    open: function (card, start) {
        var that = this;
        $("#card button").attr("disabled", "disabled");
        $("#message").removeClass("trouble").text("Setting up the table...");
        $.ajax({
            type: "POST", url: GEMP_SERVER + "/lookChecks/open", cache: false, dataType: "json", data: this.with({card: card, start: start}),
            success: function (game) { window.location.href = that.gameLink(game, that.participantId); },
            error: function (xhr) {
                $("#card button").removeAttr("disabled");
                that.trouble(that.problem(xhr.status));
            }
        });
    }
};
$(document).ready(function () { TryCard.start(); });
