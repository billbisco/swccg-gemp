/*
 * Podracing in the hall's Play flow: choose your Podracer, an opponent and the length of the race, then start it.
 *
 * PodraceSetup holds the choices and their rules (no page needed); PodracePanel shows them. The race itself is a game
 * on podrace.html.
 */
var PodraceSetup = {
    KEY: "gempPodraceSetup",
    RANDOM: "random",

    /** The choices kept in this browser, or the defaults when there are none or storage is blocked. */
    load: function (storage) {
        var saved = null;
        try {
            saved = JSON.parse(storage.getItem(PodraceSetup.KEY));
        } catch (e) {
            saved = null;
        }
        saved = saved && typeof saved === "object" ? saved : {};
        return {racer: saved.racer || null, opponent: saved.opponent || PodraceSetup.RANDOM,
            longRace: saved.longRace === true, forFun: saved.forFun === true, isPrivate: saved.isPrivate === true};
    },

    save: function (storage, choices) {
        try {
            storage.setItem(PodraceSetup.KEY, JSON.stringify(choices));
        } catch (e) {
            // storage is blocked: the choices last until the page is left
        }
    },

    find: function (racers, id) {
        for (var i = 0; i < racers.length; i++)
            if (racers[i].id === id)
                return racers[i];
        return null;
    },

    /** The same choices, made possible: a racer there is, and an opponent who is somebody else. */
    settle: function (choices, racers) {
        var racer = PodraceSetup.find(racers, choices.racer) || racers[0] || null;
        var opponent = PodraceSetup.find(racers, choices.opponent);
        return {racer: racer ? racer.id : null,
            opponent: opponent && racer && opponent.id !== racer.id ? opponent.id : PodraceSetup.RANDOM,
            longRace: choices.longRace === true, forFun: choices.forFun === true, isPrivate: choices.isPrivate === true};
    },

    /** What POST /podrace/race wants. */
    request: function (choices, participantId) {
        var data = {racer: choices.racer, opponent: choices.opponent,
            longRace: choices.longRace ? "true" : "false", stakes: choices.forFun ? "fun" : "credits", isPrivate: choices.isPrivate ? "true" : "false"};
        if (participantId != null)
            data.participantId = participantId;
        return data;
    }
};

var PodracePanel = Class.extend({
    init: function (hall) {
        var that = this;
        this.hall = hall;
        this.racers = [];
        this.starting = false;
        try {
            this.storage = window.localStorage;
        } catch (e) {
            this.storage = null;
        }
        this.choices = PodraceSetup.load(this.storage);

        this.panel = $("<div id='create-podrace' class='table-form inner-table-form podrace-setup' style='display:none'></div>");
        this.panel.append("<h1 class='play-form-heading'>Podracing <span class='sabacc-beta-tag podrace-beta-tag'>Beta</span></h1>");
        this.panel.append("<p class='play-subtitle'>Draw race destinies, play pit cards and be the first to finish three laps.</p>");
        this.panel.append("<p class='play-subtitle'><a href='friend.html?game=podrace'>Race a friend instead</a>: you send a link, they pick a Podracer. Or <a href='friend.html?game=podrace&amp;many=8'>race with up to eight</a>, people and racers of the house.</p>");

        this.racerCards = $("<div class='podrace-racers' role='radiogroup' aria-label='Your Podracer'></div>");
        this.panel.append($("<div class='podrace-part'></div>").append("<div class='podrace-label'>Your Podracer</div>").append(this.racerCards));
        this.opponentCards = $("<div class='podrace-opponents' role='radiogroup' aria-label='Opponent'></div>");
        this.panel.append($("<div class='podrace-part'></div>").append("<div class='podrace-label'>Opponent</div>").append(this.opponentCards));

        this.lengthCards = $("<div class='podrace-lengths' role='radiogroup' aria-label='Race length'></div>");
        this.lengthCards.append(this.option("podraceLength", "short", "podrace-length",
            "<b>Boonta Eve Podrace</b><span>Race total over 24</span>"));
        this.lengthCards.append(this.option("podraceLength", "long", "podrace-length",
            "<b>Long race</b><span>Race total over 49</span>"));
        this.panel.append($("<div class='podrace-part'></div>").append("<div class='podrace-label'>Race length</div>").append(this.lengthCards));

        this.stakesCards = $("<div class='podrace-lengths' role='radiogroup' aria-label='Stakes'></div>");
        this.stakesCards.append(this.option("podraceStakes", "credits", "podrace-length", "<b>Credits</b><span class='podrace-credits'>Bet before the race</span>"));
        this.stakesCards.append(this.option("podraceStakes", "fun", "podrace-length", "<b>For fun</b><span>Nothing to bet</span>"));
        this.panel.append($("<div class='podrace-part'></div>").append("<div class='podrace-label'>Stakes</div>").append(this.stakesCards));

        this.privateBox = $("<label class='play-private-label'><input type='checkbox' id='podracePrivate'> Private Mode (no one may watch)</label>");
        this.panel.append($("<div class='play-form-row'></div>").append(this.privateBox));
        this.result = $("<div class='play-form-result' role='status'></div>");
        this.panel.append(this.result);
        this.startButton = $("<button type='button' class='play-submit-button podrace-start'>Start your engines</button>");
        this.startButton.button().click(function () { that.start(); });
        this.startButton.button("disable");
        this.panel.append($("<div class='play-form-row play-form-actions podrace-actions'></div>").append(this.startButton));

        this.panel.bind("change", function () { that.read(); });
        this.mark();
    },

    choiceButton: function () {
        var hall = this.hall;
        var button = $("<button type='button' id='create-podrace-button' class='play-choice-button'><span class='play-choice-title'>"
            + "<svg width='28' height='28' viewBox='0 0 42 42' aria-hidden='true'>"
            + "<g fill='#ffb347'><path d='M17 7h15l7 4-7 4H17l-3-4z'/><path d='M17 27h15l7 4-7 4H17l-3-4z'/></g>"
            + "<path d='M25 15v12' stroke='#8fd8ff' stroke-width='2.5' stroke-dasharray='3 2'/>"
            + "<path d='M15 12 7 20M15 30l-8-8' stroke='#ffb347' stroke-width='1.8' fill='none'/>"
            + "<ellipse cx='7' cy='21' rx='5.5' ry='3.6' fill='#fff1d6'/></svg>"
            + "<span>Podracing</span><span class='sabacc-beta-tag podrace-beta-tag'>Beta</span></span>"
            + "<span class='play-subtitle'>Race your Podracer through the desert against another racer.</span></button>");
        button.button().click(function () { hall.showPodracePanel(); });
        return button;
    },

    isOpen: function () {
        return this.panel.is(":visible");
    },

    show: function () {
        this.hall.playOverlay.addClass("play-flow-podrace");
        this.say("");
        this.panel.show();
        this.loadRacers(); // each time: the credits change
    },

    hide: function () {
        this.panel.hide();
        if (this.hall.playOverlay != null)
            this.hall.playOverlay.removeClass("play-flow-podrace");
    },

    /** One choice of a group: a radio button that looks like a card. */
    option: function (name, value, cssClass, html) {
        var label = $("<label class='podrace-option'></label>").addClass(cssClass);
        label.append($("<input type='radio'>").attr({name: name, value: value}));
        return label.append($("<span class='podrace-option-body'></span>").html(html));
    },

    loadRacers: function () {
        var that = this;
        $.ajax({
            url: GEMP_SERVER + "/podrace/setup",
            dataType: "json",
            timeout: 20000,
            success: function (body) {
                var known = that.racers.length > 0;
                that.racers = (body && body.racers) || [];
                that.credits = (body && body.credits) || 0;
                if (!known)
                    that.drawRacers();
                that.showCredits();
            },
            error: function (xhr) {
                that.say(xhr && xhr.status === 404 ? "There are no Podraces at the moment." : "The Podrace Arena could not be reached.", true);
            }
        });
    },

    /** Without credits a race is for fun; the choice for credits comes back with the credits. */
    showCredits: function () {
        var broke = this.credits < 1;
        this.stakesCards.find(".podrace-credits").text(broke ? "You have no credits left" : "You have " + this.credits + ". Bet before the race");
        this.stakesCards.find("input[value='credits']").prop("disabled", broke);
        this.mark();
    },

    drawRacers: function () {
        this.racerCards.empty();
        this.opponentCards.empty();
        this.opponentCards.append(this.option("podraceOpponent", PodraceSetup.RANDOM, "podrace-opponent",
            "<span class='podrace-dice' aria-hidden='true'>?</span><b>Random opponent</b>"));
        for (var i = 0; i < this.racers.length; i++) {
            var racer = this.racers[i];
            var card = this.option("podraceRacer", racer.id, "podrace-racer",
                "<img alt=''><span class='podrace-racer-text'><b></b><i></i><span class='podrace-blurb'></span></span>");
            card.find("img").attr("src", racer.pod);
            card.find("b").text(racer.name);
            card.find("i").text(racer.bonusText || "");
            card.find(".podrace-blurb").text(racer.blurb || "");
            this.racerCards.append(card);
            var other = this.option("podraceOpponent", racer.id, "podrace-opponent", "<img alt=''><b></b>");
            other.find("img").attr("src", racer.pod);
            other.find("b").text(racer.name);
            this.opponentCards.append(other);
        }
        this.choices = PodraceSetup.settle(this.choices, this.racers);
        this.mark();
        if (this.racers.length)
            this.startButton.button("enable");
        else
            this.say("There are no Podraces at the moment.", true);
    },

    /** Takes the choices from the page after a click, and keeps them. */
    read: function () {
        var value = function (group, otherwise) {
            var checked = group.find("input:checked");
            return checked.length ? checked.val() : otherwise;
        };
        var choices = {
            racer: value(this.racerCards, this.choices.racer),
            opponent: value(this.opponentCards, this.choices.opponent),
            longRace: value(this.lengthCards, "short") === "long",
            forFun: this.credits < 1 ? this.choices.forFun : value(this.stakesCards, "credits") === "fun",
            isPrivate: !!this.privateBox.find("input").prop("checked")
        };
        this.choices = this.racers.length ? PodraceSetup.settle(choices, this.racers) : choices;
        PodraceSetup.save(this.storage, this.choices);
        this.say("");
        this.mark();
    },

    /** Shows the choices on the page. */
    mark: function () {
        var choices = this.choices;
        var show = function (group, value) {
            group.find("input").each(function () {
                var chosen = $(this).val() === value;
                $(this).prop("checked", chosen);
                $(this).closest(".podrace-option").toggleClass("podrace-chosen", chosen);
            });
        };
        show(this.racerCards, choices.racer);
        show(this.opponentCards, choices.opponent);
        show(this.lengthCards, choices.longRace ? "long" : "short");
        show(this.stakesCards, choices.forFun || this.credits < 1 ? "fun" : "credits");
        this.privateBox.find("input").prop("checked", choices.isPrivate);
        // you can't race against yourself
        this.opponentCards.find("input").each(function () {
            var own = $(this).val() === choices.racer;
            $(this).prop("disabled", own);
            $(this).closest(".podrace-option").toggleClass("podrace-own", own).attr("title", own ? "This is your Podracer" : "");
        });
    },

    say: function (message, isError) {
        this.result.removeClass("result-error result-success").text(message || "");
        if (message)
            this.result.addClass(isError ? "result-error" : "result-success");
    },

    start: function () {
        var that = this;
        if (this.starting || !this.choices.racer)
            return;
        // Open the window now, while the click still counts, so the browser does not block it
        var gameWin = null;
        try {
            gameWin = window.open("about:blank", "_blank");
        } catch (e) {
            gameWin = null;
        }
        this.hall.pendingBotWin = gameWin; // the Hall may hear of the game before this panel gets its answer
        var failed = function (message) {
            that.hall.pendingBotWin = null;
            if (gameWin && !gameWin.closed)
                gameWin.close();
            that.say(message || "The Podrace could not be started.", true);
        };
        this.starting = true;
        this.startButton.button("disable");
        this.say("The Podracers are lining up...", false);
        $.ajax({
            type: "POST",
            url: GEMP_SERVER + "/podrace/race",
            data: PodraceSetup.request($.extend({}, this.choices, this.credits < 1 ? {forFun: true} : {}), getUrlParam("participantId")),
            dataType: "json",
            timeout: 30000,
            success: function (body) {
                that.starting = false;
                that.startButton.button("enable");
                if (!body || !body.gameId) {
                    failed(body && body.error);
                    return;
                }
                that.say("");
                that.hall.markPodraceGame(body.gameId);
                that.hall.openStartedGame(body.gameId, gameWin);
                that.hall.closePlayOverlay();
            },
            error: function () {
                that.starting = false;
                that.startButton.button("enable");
                failed();
            }
        });
    }
});
