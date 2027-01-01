/*
 * Senate Politics in the hall's Play flow: choose who leads your side, an opponent, the length and the stakes, then start
 * the game. It looks like the panel of Lightsaber Combat Dueling and shares its styles (hall.css, "lightsaber-").
 *
 * SenateBattleSetup holds the choices and their rules (no page needed); SenateBattlePanel shows them. The game itself is on
 * senate-battle.html, where the bet is made.
 */
var SenateBattleSetup = {
    KEY: "gempSenateBattleSetup",
    RANDOM: "random",
    TUTORIAL_KEY: "gempSenateTutorial",

    /** The choices kept in this browser, or the defaults when there are none or storage is blocked. */
    load: function (storage) {
        var saved = null;
        try {
            saved = JSON.parse(storage.getItem(SenateBattleSetup.KEY));
        } catch (e) {
            saved = null;
        }
        saved = saved && typeof saved === "object" ? saved : {};
        return {leader: saved.leader || null, opponent: saved.opponent || SenateBattleSetup.RANDOM,
            quick: saved.quick === true, stakes: saved.stakes === "fun" ? "fun" : "credits", isPrivate: saved.isPrivate === true, printed: saved.printed === true};
    },

    save: function (storage, choices) {
        try {
            storage.setItem(SenateBattleSetup.KEY, JSON.stringify(choices));
        } catch (e) {
            // storage is blocked: the choices last until the page is left
        }
    },

    /** Whether the next game is the first one here, which is the tutorial. Without storage it is never forced on anybody. */
    isFirstGame: function (storage) {
        try {
            return storage.getItem(SenateBattleSetup.TUTORIAL_KEY) !== "done";
        } catch (e) {
            return false;
        }
    },

    /** The tutorial has been started or skipped. */
    tutorialDone: function (storage) {
        try {
            storage.setItem(SenateBattleSetup.TUTORIAL_KEY, "done");
        } catch (e) {
            // storage is blocked: see above
        }
    },

    find: function (leaders, id) {
        for (var i = 0; i < leaders.length; i++)
            if (leaders[i].id === id)
                return leaders[i];
        return null;
    },

    ofSide: function (leaders, side) {
        return leaders.filter(function (leader) { return leader.side === side; });
    },

    otherSide: function (side) {
        return side === "DARK" ? "LIGHT" : "DARK";
    },

    /** The same choices, made possible: a leader there is, and an opponent of the other side of the Force. */
    settle: function (choices, leaders) {
        var leader = SenateBattleSetup.find(leaders, choices.leader) || leaders[0] || null;
        var opponent = SenateBattleSetup.find(leaders, choices.opponent);
        return {leader: leader ? leader.id : null,
            opponent: opponent && leader && opponent.side !== leader.side ? opponent.id : SenateBattleSetup.RANDOM,
            quick: choices.quick === true, stakes: choices.stakes === "fun" ? "fun" : "credits", isPrivate: choices.isPrivate === true, printed: choices.printed === true};
    },

    /** Whether the game goes by the printed rules: only where the server offers them. */
    byPrintedRules: function (choices, offered) {
        return offered === true && choices.printed === true;
    },

    /** What is really played for: without a credit it is for fun, whatever was chosen. Unknown credits (null) don't matter. */
    stakesFor: function (choices, credits) {
        return choices.stakes === "fun" || (credits != null && credits < 1) ? "fun" : "credits";
    },

    creditsText: function (credits) {
        if (credits == null)
            return "Bet on yourself";
        return credits < 1 ? "You have no credits" : "You have " + credits + (credits === 1 ? " credit" : " credits");
    },

    /** What POST /senatebattle/start wants. */
    request: function (choices, credits, participantId, tutorial, printed) {
        var data = {leader: choices.leader, opponent: choices.opponent, quick: choices.quick ? "true" : "false",
            stakes: SenateBattleSetup.stakesFor(choices, credits), isPrivate: choices.isPrivate ? "true" : "false"};
        if (printed) {
            data.printed = "true";
            data.stakes = "fun";
        } else if (tutorial)
            data.tutorial = "true";
        if (participantId != null)
            data.participantId = participantId;
        return data;
    }
};

var SenateBattlePanel = Class.extend({
    init: function (hall) {
        var that = this;
        this.hall = hall;
        this.leaders = [];
        this.credits = null;
        this.starting = false;
        this.deckOpen = false;
        try {
            this.storage = window.localStorage;
        } catch (e) {
            this.storage = null;
        }
        this.choices = SenateBattleSetup.load(this.storage);

        this.panel = $("<div id='create-senate' class='table-form inner-table-form lightsaber-setup senate-setup' style='display:none'></div>");
        this.panel.append("<h1 class='play-form-heading'>Senate Politics <span class='sabacc-beta-tag senate-beta-tag'>Beta</span></h1>");
        this.panel.append("<p class='play-subtitle'>A Star Wars CCG battle, fought with politics: win the motions, forfeit your senators, and take the least damage.</p>");
        this.panel.append("<p class='play-subtitle'><a href='friend.html?game=senate'>Debate a friend instead</a>: you send a link, they take the other side.</p>");
        this.rulesCards = $("<div class='lightsaber-pair' role='radiogroup' aria-label='Rules'></div>");
        this.rulesCards.append(this.option("senateRules", "now", "lightsaber-plain", "<b>Current rules</b><span>Conscience, whips and twists</span>"));
        this.rulesCards.append(this.option("senateRules", "printed", "lightsaber-plain", "<b>Printed rules (trial)</b><span>Cards as printed, and both Objectives</span>"));
        this.rulesPart = this.part("Rules", this.rulesCards).hide();
        this.panel.append(this.rulesPart);
        this.leaderCards = $("<div class='lightsaber-duelists' role='radiogroup' aria-label='Your leader'></div>");
        this.about = $("<div class='lightsaber-about' aria-live='polite'></div>");
        this.panel.append(this.part("Your leader", this.leaderCards).append(this.about));
        this.opponentCards = $("<div class='lightsaber-opponents' role='radiogroup' aria-label='Opponent'></div>");
        this.panel.append(this.part("Opponent", this.opponentCards));
        this.lengthCards = $("<div class='lightsaber-pair' role='radiogroup' aria-label='Length'></div>");
        this.lengthCards.append(this.option("senateLength", "full", "lightsaber-plain", "<b>4 motions</b><span>The full game</span>"));
        this.lengthCards.append(this.option("senateLength", "quick", "lightsaber-plain", "<b>Quick: 2 motions</b><span>A short game</span>"));
        this.stakesCards = $("<div class='lightsaber-pair' role='radiogroup' aria-label='Stakes'></div>");
        this.stakesCards.append(this.option("senateStakes", "credits", "lightsaber-plain", "<b>Credits</b><span class='lightsaber-credits'></span>"));
        this.stakesCards.append(this.option("senateStakes", "fun", "lightsaber-plain", "<b>For fun</b><span>Nothing to win or lose</span>"));
        this.panel.append($("<div class='lightsaber-rules'></div>")
            .append(this.part("Length", this.lengthCards)).append(this.part("Stakes", this.stakesCards)));
        this.privateBox = $("<label class='play-private-label'><input type='checkbox' id='senatePrivate'> Private Mode (no one may watch)</label>");
        this.panel.append($("<div class='play-form-row'></div>").append(this.privateBox));
        this.result = $("<div class='play-form-result' role='status'></div>");
        this.panel.append(this.result);
        this.startButton = $("<button type='button' class='play-submit-button lightsaber-start'>Open the session</button>");
        this.startButton.button().click(function () { that.start(that.isFirst && !that.isPrinted()); });
        this.startButton.button("disable");
        this.otherButton = $("<button type='button' class='senate-other-start'></button>");
        this.otherButton.click(function () { that.start(!that.isFirst); });
        this.firstNote = $("<p class='senate-first-note'>Your first game is a short tutorial: 2 motions with tips at each step, and nothing to bet.</p>");
        this.panel.append($("<div class='play-form-row play-form-actions lightsaber-actions senate-actions'></div>")
            .append(this.firstNote).append(this.startButton).append(this.otherButton));
        this.markTutorial();
        this.panel.bind("change", function () { that.read(); });
        this.mark();
    },

    /** The first game is the tutorial, and the other button skips it; later it is the other way round. */
    markTutorial: function () {
        this.isFirst = SenateBattleSetup.isFirstGame(this.storage);
        var printed = this.isPrinted();
        this.firstNote.toggle(this.isFirst && !printed);
        this.otherButton.toggle(!printed);
        this.startButton.button("option", "label", this.isFirst && !printed ? "Start the tutorial" : "Open the session");
        this.otherButton.text(this.isFirst ? "Skip the tutorial" : "Play the tutorial");
        this.otherButton.prop("disabled", !this.leaders.length);
    },

    isPrinted: function () {
        return SenateBattleSetup.byPrintedRules(this.choices, this.offersPrinted);
    },

    part: function (label, content) {
        return $("<div class='lightsaber-part'></div>").append($("<div class='lightsaber-label'></div>").text(label)).append(content);
    },

    choiceButton: function () {
        var hall = this.hall;
        var button = $("<button type='button' id='create-senate-button' class='play-choice-button'><span class='play-choice-title'>"
            + "<svg width='28' height='28' viewBox='0 0 42 42' style='flex:none' aria-hidden='true'>"
            + "<g fill='#4fb3ff'><circle cx='6' cy='30' r='3'/><circle cx='9' cy='19' r='3'/><circle cx='17' cy='11' r='3'/><circle cx='14' cy='30' r='3'/><circle cx='17' cy='21' r='3'/></g>"
            + "<g fill='#ff5a4e'><circle cx='36' cy='30' r='3'/><circle cx='33' cy='19' r='3'/><circle cx='25' cy='11' r='3'/><circle cx='28' cy='30' r='3'/><circle cx='25' cy='21' r='3'/></g></svg>"
            + "<span>Senate Politics</span><span class='sabacc-beta-tag senate-beta-tag'>Beta</span></span>"
            + "<span class='play-subtitle'>A battle in the Galactic Senate: politics for power, senators who switch sides, and creature rights.</span></button>");
        button.button().click(function () { hall.showSenatePanel(); });
        return button;
    },

    isOpen: function () {
        return this.panel.is(":visible");
    },

    show: function () {
        this.hall.playOverlay.addClass("play-flow-lightsaber");
        this.say("");
        this.markTutorial();
        this.panel.show();
        // each time: the credits may have changed since
        this.loadLeaders();
    },

    hide: function () {
        if (this.isOpen() && this.hall.playOverlay != null)
            this.hall.playOverlay.removeClass("play-flow-lightsaber");
        this.panel.hide();
    },

    /** One choice of a group: a radio button that looks like a card. */
    option: function (name, value, cssClass, html) {
        var label = $("<label class='lightsaber-option'></label>").addClass(cssClass);
        label.append($("<input type='radio'>").attr({name: name, value: value}));
        return label.append($("<span class='lightsaber-option-body'></span>").html(html));
    },

    loadLeaders: function () {
        var that = this;
        var participantId = getUrlParam("participantId");
        $.ajax({
            url: GEMP_SERVER + "/senatebattle/setup",
            data: participantId != null ? {participantId: participantId} : {},
            dataType: "json",
            cache: false,
            timeout: 20000,
            success: function (body) {
                that.credits = body && typeof body.credits === "number" ? body.credits : null;
                that.offersPrinted = !!body && body.printed === true;
                that.rulesPart.toggle(that.offersPrinted);
                if (that.leaders.length) {
                    that.mark();
                    return;
                }
                that.leaders = (body && body.leaders) || [];
                that.drawLeaders();
            },
            error: function (xhr) {
                if (!that.leaders.length)
                    that.say(xhr && xhr.status === 404 ? "The Senate is not in session at the moment." : "The Senate could not be reached.", true);
            }
        });
    },

    drawLeaders: function () {
        this.choices = SenateBattleSetup.settle(this.choices, this.leaders);
        this.leaderCards.empty();
        var sides = [["LIGHT", "Light Side"], ["DARK", "Dark Side"]];
        for (var s = 0; s < sides.length; s++) {
            var group = $("<div class='lightsaber-side'></div>").addClass("lightsaber-side-" + sides[s][0].toLowerCase());
            group.append($("<div class='lightsaber-side-name'></div>").text(sides[s][1]));
            var row = $("<div class='lightsaber-side-cards'></div>");
            var leaders = SenateBattleSetup.ofSide(this.leaders, sides[s][0]);
            for (var i = 0; i < leaders.length; i++)
                row.append(this.leaderCard("senateLeader", leaders[i], "lightsaber-duelist"));
            this.leaderCards.append(group.append(row));
        }
        this.drawnSide = null;
        this.mark();
        this.markTutorial();
        if (this.leaders.length)
            this.startButton.button("enable");
        else
            this.say("The Senate is not in session at the moment.", true);
    },

    leaderCard: function (group, leader, cssClass) {
        var card = this.option(group, leader.id, cssClass, "<img alt=''><b></b>");
        card.find("img").attr("src", leader.portrait);
        card.find("b").text(leader.name);
        return card;
    },

    /** Those you can play against: the leaders of the other side of the Force. */
    drawOpponents: function (side) {
        this.opponentCards.empty();
        this.opponentCards.append(this.option("senateOpponent", SenateBattleSetup.RANDOM, "lightsaber-opponent",
            "<span class='lightsaber-any' aria-hidden='true'>?</span><b>Random opponent</b>"));
        var others = SenateBattleSetup.ofSide(this.leaders, SenateBattleSetup.otherSide(side));
        for (var i = 0; i < others.length; i++)
            this.opponentCards.append(this.leaderCard("senateOpponent", others[i], "lightsaber-opponent"));
    },

    /** The chosen leader: what they do for their side, and a line about them. */
    drawAbout: function (leader) {
        this.about.empty();
        if (!leader)
            return;
        this.about.append($("<div class='lightsaber-about-name'></div>").append($("<b></b>").text(leader.name)).append($("<span></span>").text(leader.world)));
        this.about.append($("<div class='lightsaber-perk'></div>").text(this.isPrinted() ? leader.printedAbout : leader.about));
        this.about.append($("<div class='lightsaber-blurb'></div>").text(leader.blurb));
        var deck = this.isPrinted() ? leader.printedDeck : leader.deck;
        if (deck && deck.length)
            this.drawDeck(deck);
    },

    /** "Show the deck", and the deck when it is open: it stays open to compare the leaders. */
    drawDeck: function (deck) {
        var that = this;
        var box = $("<div class='lightsaber-deck' id='senateDeck'></div>").toggle(this.deckOpen);
        var label = function () { return that.deckOpen ? "Hide the deck" : "Show the deck"; };
        var button = $("<button type='button' class='lightsaber-deck-button' aria-controls='senateDeck'></button>").text(label()).attr("aria-expanded", String(this.deckOpen));
        button.click(function () {
            that.deckOpen = !that.deckOpen;
            button.text(label()).attr("aria-expanded", String(that.deckOpen));
            if (that.deckOpen && box.is(":empty"))
                that.fillDeck(box, deck);
            box.toggle(that.deckOpen);
        });
        if (this.deckOpen)
            this.fillDeck(box, deck);
        this.about.append(button).append(box);
    },

    fillDeck: function (box, deck) {
        var big = $("<div class='lightsaber-card-about'></div>").hide();
        box.append(big);
        this.deckPart(box, big, "Politicians", "Their politics count as power", deck.filter(function (card) { return card.politician; }));
        this.deckPart(box, big, "Tactics", "Interrupts and Effects", deck.filter(function (card) { return !card.politician; }));
    },

    deckPart: function (box, big, name, note, cards) {
        var that = this;
        box.append($("<div class='lightsaber-deck-name'></div>").append($("<b></b>").text(name)).append($("<span></span>").text(note)));
        var row = $("<div class='lightsaber-deck-cards'></div>");
        $.each(cards, function (i, card) {
            var face = $("<button type='button' class='lightsaber-card'><img alt='' loading='lazy'><b></b></button>")
                .attr("aria-label", card.title + ", destiny " + card.destiny + (card.count > 1 ? ", " + card.count + " copies" : ""))
                .attr("title", card.title);
            face.find("img").attr("src", Card.getImageUrl(card.blueprintId));
            face.find("b").text(card.destiny);
            if (card.count > 1)
                face.append($("<span class='lightsaber-copies'></span>").text("\u00d7" + card.count));
            face.click(function () {
                var again = face.hasClass("lightsaber-card-chosen");
                box.find(".lightsaber-card-chosen").removeClass("lightsaber-card-chosen");
                face.toggleClass("lightsaber-card-chosen", !again);
                that.showCard(big, again ? null : card);
                // below the row of the card, so that it is seen where it was tapped
                if (!again) {
                    big.insertAfter(row);
                    big[0].scrollIntoView({block: "nearest"});
                }
            });
            row.append(face);
        });
        box.append(row);
    },

    /** One card of the deck, large, with what it does here; null closes it. */
    showCard: function (big, card) {
        big.empty().toggle(card != null);
        if (card == null)
            return;
        big.append($("<img>").attr({src: Card.getImageUrl(card.blueprintId), alt: card.title}));
        big.append($("<div></div>").append($("<b></b>").text(card.title))
            .append($("<span></span>").text("Destiny " + card.destiny + (card.count > 1 ? " \u00b7 " + card.count + " in the deck" : "")))
            .append($("<p></p>").text(card.text)));
    },

    /** Takes the choices from the page after a click, and keeps them. */
    read: function () {
        var value = function (group, otherwise) {
            var checked = group.find("input:checked");
            return checked.length ? checked.val() : otherwise;
        };
        var broke = this.credits != null && this.credits < 1;
        var choices = {
            leader: value(this.leaderCards, this.choices.leader),
            opponent: value(this.opponentCards, this.choices.opponent),
            quick: value(this.lengthCards, "full") === "quick",
            // without credits "For fun" was not your choice: keep what you had chosen for when you have some again
            stakes: broke || this.isPrinted() ? this.choices.stakes : value(this.stakesCards, "credits"),
            isPrivate: !!this.privateBox.find("input").prop("checked"),
            printed: value(this.rulesCards, "now") === "printed"
        };
        this.choices = this.leaders.length ? SenateBattleSetup.settle(choices, this.leaders) : choices;
        SenateBattleSetup.save(this.storage, this.choices);
        this.say("");
        this.mark();
        this.markTutorial();
    },

    /** Shows the choices on the page. */
    mark: function () {
        var choices = this.choices;
        var leader = SenateBattleSetup.find(this.leaders, choices.leader);
        if (leader && this.drawnSide !== leader.side) {
            this.drawnSide = leader.side;
            this.drawOpponents(leader.side);
        }
        var show = function (group, value) {
            group.find("input").each(function () {
                var chosen = $(this).val() === value;
                $(this).prop("checked", chosen);
                $(this).closest(".lightsaber-option").toggleClass("lightsaber-chosen", chosen);
            });
        };
        show(this.leaderCards, choices.leader);
        show(this.opponentCards, choices.opponent);
        show(this.lengthCards, choices.quick ? "quick" : "full");
        var printed = this.isPrinted();
        show(this.rulesCards, printed ? "printed" : "now");
        show(this.stakesCards, printed ? "fun" : SenateBattleSetup.stakesFor(choices, this.credits));
        // the trial is only for fun
        var broke = printed || (this.credits != null && this.credits < 1);
        var credits = this.stakesCards.find("input[value=credits]");
        credits.prop("disabled", broke);
        credits.closest(".lightsaber-option").toggleClass("lightsaber-off", broke);
        this.stakesCards.find(".lightsaber-credits").text(printed ? "Not in the trial" : SenateBattleSetup.creditsText(this.credits));
        this.privateBox.find("input").prop("checked", choices.isPrivate);
        this.panel.toggleClass("lightsaber-dark", !!leader && leader.side === "DARK");
        if (this.drawnAbout !== leader || this.drawnPrinted !== printed) {
            this.drawnAbout = leader;
            this.drawnPrinted = printed;
            this.drawAbout(leader);
        }
    },

    say: function (message, isError) {
        this.result.removeClass("result-error result-success").text(message || "");
        if (message)
            this.result.addClass(isError ? "result-error" : "result-success");
    },

    start: function (tutorial) {
        var that = this;
        if (this.starting || !this.choices.leader)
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
            that.say(message || "The game could not be started.", true);
        };
        this.starting = true;
        this.startButton.button("disable");
        this.say("The senators take their pods\u2026", false);
        $.ajax({
            type: "POST",
            url: GEMP_SERVER + "/senatebattle/start",
            data: SenateBattleSetup.request(this.choices, this.credits, getUrlParam("participantId"), tutorial, this.isPrinted()),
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
                SenateBattleSetup.tutorialDone(that.storage);
                that.markTutorial();
                that.hall.markSenateBattleGame(body.gameId);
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
