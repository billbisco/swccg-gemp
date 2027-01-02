/*
 * Asteroid Dogfight in the hall's Play flow: choose your ship, an opponent and the stakes, then start the game. It looks
 * like the panel of Lightsaber Combat Dueling and shares its styles (hall.css, "lightsaber-").
 *
 * AsteroidSetup holds the choices and their rules (no page needed); AsteroidPanel shows them. The game itself is on
 * asteroids.html, where the bet is made.
 */
var AsteroidSetup = {
    KEY: "gempAsteroidSetup",
    RANDOM: "random",
    TUTORIAL_KEY: "gempAsteroidTutorial",

    /** The choices kept in this browser, or the defaults when there are none or storage is blocked. */
    load: function (storage) {
        var saved = null;
        try {
            saved = JSON.parse(storage.getItem(AsteroidSetup.KEY));
        } catch (e) {
            saved = null;
        }
        saved = saved && typeof saved === "object" ? saved : {};
        return {ship: saved.ship || null, opponent: saved.opponent || AsteroidSetup.RANDOM,
            stakes: saved.stakes === "fun" ? "fun" : "credits", isPrivate: saved.isPrivate === true};
    },

    save: function (storage, choices) {
        try {
            storage.setItem(AsteroidSetup.KEY, JSON.stringify(choices));
        } catch (e) {
            // storage is blocked: the choices last until the page is left
        }
    },

    /** Whether the next game is the first one here, which is the tutorial. Without storage it is never forced on anybody. */
    isFirstGame: function (storage) {
        try {
            return storage.getItem(AsteroidSetup.TUTORIAL_KEY) !== "done";
        } catch (e) {
            return false;
        }
    },

    /** The tutorial has been started or skipped. */
    tutorialDone: function (storage) {
        try {
            storage.setItem(AsteroidSetup.TUTORIAL_KEY, "done");
        } catch (e) {
            // storage is blocked: see above
        }
    },

    find: function (ships, id) {
        for (var i = 0; i < ships.length; i++)
            if (ships[i].id === id)
                return ships[i];
        return null;
    },

    ofSide: function (ships, side) {
        return ships.filter(function (ship) { return ship.side === side; });
    },

    otherSide: function (side) {
        return side === "DARK" ? "LIGHT" : "DARK";
    },

    /** The same choices, made possible: a ship there is, and an opponent of the other side of the Force. */
    settle: function (choices, ships) {
        var ship = AsteroidSetup.find(ships, choices.ship) || ships[0] || null;
        var opponent = AsteroidSetup.find(ships, choices.opponent);
        return {ship: ship ? ship.id : null,
            opponent: opponent && ship && opponent.side !== ship.side ? opponent.id : AsteroidSetup.RANDOM,
            stakes: choices.stakes === "fun" ? "fun" : "credits", isPrivate: choices.isPrivate === true};
    },

    /** What is really played for: without a credit it is for fun, whatever was chosen. Unknown credits (null) don't matter. */
    stakesFor: function (choices, credits) {
        return choices.stakes === "fun" || (credits != null && credits < 1) ? "fun" : "credits";
    },

    /** What a win for credits brings against this opponent; "" against a random one. */
    paysText: function (ship, opponent) {
        var pays = ship && ship.pays ? ship.pays[opponent] : null;
        return pays == null ? "" : ". A win pays " + pays + " for each credit bet";
    },

    creditsText: function (credits) {
        if (credits == null)
            return "Bet on yourself";
        return credits < 1 ? "You have no credits" : "You have " + credits + (credits === 1 ? " credit" : " credits");
    },

    /** What POST /asteroids/start wants. */
    request: function (choices, credits, participantId, tutorial) {
        var data = {ship: choices.ship, opponent: choices.opponent,
            stakes: AsteroidSetup.stakesFor(choices, credits), isPrivate: choices.isPrivate ? "true" : "false"};
        if (tutorial)
            data.tutorial = "true";
        if (participantId != null)
            data.participantId = participantId;
        return data;
    }
};

var AsteroidPanel = Class.extend({
    init: function (hall) {
        var that = this;
        this.hall = hall;
        this.ships = [];
        this.credits = null;
        this.starting = false;
        this.deckOpen = false;
        try {
            this.storage = window.localStorage;
        } catch (e) {
            this.storage = null;
        }
        this.choices = AsteroidSetup.load(this.storage);

        this.panel = $("<div id='create-asteroids' class='table-form inner-table-form lightsaber-setup senate-setup' style='display:none'></div>");
        this.panel.append("<h1 class='play-form-heading'>Asteroid Dogfight <span class='sabacc-beta-tag senate-beta-tag'>Beta</span></h1>");
        this.panel.append("<p class='play-subtitle'>Two ships in an asteroid field. Three hits destroy a ship, and an Asteroid Field drawn at the right moment does it at once. Keep track of yours.</p>");
        this.panel.append("<p class='play-subtitle'><a href='friend.html?game=asteroids'>Dogfight a friend instead</a>: you send a link, they take the other side.</p>");
        this.shipCards = $("<div class='lightsaber-duelists' role='radiogroup' aria-label='Your ship'></div>");
        this.about = $("<div class='lightsaber-about' aria-live='polite'></div>");
        this.panel.append(this.part("Your ship", this.shipCards).append(this.about));
        this.opponentCards = $("<div class='lightsaber-opponents' role='radiogroup' aria-label='Opponent'></div>");
        this.panel.append(this.part("Opponent", this.opponentCards));
        this.stakesCards = $("<div class='lightsaber-pair' role='radiogroup' aria-label='Stakes'></div>");
        this.stakesCards.append(this.option("asteroidStakes", "credits", "lightsaber-plain", "<b>Credits</b><span class='lightsaber-credits'></span>"));
        this.stakesCards.append(this.option("asteroidStakes", "fun", "lightsaber-plain", "<b>For fun</b><span>Nothing to win or lose</span>"));
        this.panel.append($("<div class='lightsaber-rules'></div>")
            .append(this.part("Stakes", this.stakesCards)));
        this.privateBox = $("<label class='play-private-label'><input type='checkbox' id='asteroidPrivate'> Private Mode (no one may watch)</label>");
        this.panel.append($("<div class='play-form-row'></div>").append(this.privateBox));
        this.result = $("<div class='play-form-result' role='status'></div>");
        this.panel.append(this.result);
        this.startButton = $("<button type='button' class='play-submit-button lightsaber-start'>Launch</button>");
        this.startButton.button().click(function () { that.start(that.isFirst); });
        this.startButton.button("disable");
        this.otherButton = $("<button type='button' class='senate-other-start'></button>");
        this.otherButton.click(function () { that.start(!that.isFirst); });
        this.tutorialNote = $("<p class='senate-first-note tutorial-pays'></p>").hide();
        this.firstNote = $("<p class='senate-first-note'>Your first game is a tutorial: a real dogfight with tips at each step, and nothing to bet.</p>");
        this.panel.append($("<div class='play-form-row play-form-actions lightsaber-actions senate-actions'></div>")
            .append(this.firstNote).append(this.tutorialNote).append(this.startButton).append(this.otherButton));
        this.markTutorial();
        this.panel.bind("change", function () { that.read(); });
        this.mark();
    },

    /** The first game is the tutorial, and the other button skips it; later it is the other way round. */
    markTutorial: function () {
        this.isFirst = AsteroidSetup.isFirstGame(this.storage);
        this.firstNote.toggle(this.isFirst);
        // for playing it to its end, the first time only
        this.tutorialNote.toggle(this.tutorialPays > 0).text("The tutorial pays " + creditsText(this.tutorialPays) + " once you finish it.");
        this.startButton.button("option", "label", this.isFirst ? "Start the tutorial" : "Launch");
        this.otherButton.text(this.isFirst ? "Skip the tutorial" : "Play the tutorial");
        this.otherButton.prop("disabled", !this.ships.length);
    },

    part: function (label, content) {
        return $("<div class='lightsaber-part'></div>").append($("<div class='lightsaber-label'></div>").text(label)).append(content);
    },

    choiceButton: function () {
        var hall = this.hall;
        var button = $("<button type='button' id='create-asteroids-button' class='play-choice-button'><span class='play-choice-title'>"
            + "<svg width='28' height='28' viewBox='0 0 42 42' style='flex:none' aria-hidden='true'>"
            + "<path d='M6 25l4-10 9-6 11 2 7 9-2 11-10 6-12-2z' fill='#8d7f72'/><circle cx='17' cy='18' r='3.5' fill='#5f554d'/><circle cx='26' cy='26' r='2.6' fill='#5f554d'/>"
            + "<path d='M3 37L39 5' stroke='#ff5a4e' stroke-width='2.4' stroke-linecap='round' stroke-dasharray='9 6'/></svg>"
            + "<span>Asteroid Dogfight</span><span class='sabacc-beta-tag senate-beta-tag'>Beta</span></span>"
            + "<span class='play-subtitle'>The Falcon, Red 5 or Slave I against the other side, in the middle of an asteroid field.</span></button>");
        button.button().click(function () { hall.showAsteroidPanel(); });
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
        this.loadShips();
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

    loadShips: function () {
        var that = this;
        var participantId = getUrlParam("participantId");
        $.ajax({
            url: GEMP_SERVER + "/asteroids/setup",
            data: participantId != null ? {participantId: participantId} : {},
            dataType: "json",
            cache: false,
            timeout: 20000,
            success: function (body) {
                that.credits = body && typeof body.credits === "number" ? body.credits : null;
                that.tutorialPays = body && body.tutorialPays || 0;
                that.markTutorial();
                if (that.ships.length) {
                    that.mark();
                    return;
                }
                that.ships = (body && body.ships) || [];
                that.drawShips();
            },
            error: function (xhr) {
                if (!that.ships.length)
                    that.say(xhr && xhr.status === 404 ? "The asteroid field is closed at the moment." : "The asteroid field could not be reached.", true);
            }
        });
    },

    drawShips: function () {
        this.choices = AsteroidSetup.settle(this.choices, this.ships);
        this.shipCards.empty();
        var sides = [["LIGHT", "Light Side"], ["DARK", "Dark Side"]];
        for (var s = 0; s < sides.length; s++) {
            var group = $("<div class='lightsaber-side'></div>").addClass("lightsaber-side-" + sides[s][0].toLowerCase());
            group.append($("<div class='lightsaber-side-name'></div>").text(sides[s][1]));
            var row = $("<div class='lightsaber-side-cards'></div>");
            var ships = AsteroidSetup.ofSide(this.ships, sides[s][0]);
            for (var i = 0; i < ships.length; i++)
                row.append(this.shipCard("asteroidShip", ships[i], "lightsaber-duelist"));
            this.shipCards.append(group.append(row));
        }
        this.drawnSide = null;
        this.mark();
        this.markTutorial();
        if (this.ships.length)
            this.startButton.button("enable");
        else
            this.say("The asteroid field is closed at the moment.", true);
    },

    shipCard: function (group, ship, cssClass) {
        var card = this.option(group, ship.id, cssClass, "<img alt=''><b></b>");
        card.find("img").attr("src", "images/asteroids/pilot-" + ship.id + ".webp");
        card.find("b").text(ship.pilot);
        return card;
    },

    /** Those you can play against: the ships of the other side of the Force. */
    drawOpponents: function (side) {
        this.opponentCards.empty();
        this.opponentCards.append(this.option("asteroidOpponent", AsteroidSetup.RANDOM, "lightsaber-opponent",
            "<span class='lightsaber-any' aria-hidden='true'>?</span><b>Random opponent</b>"));
        var others = AsteroidSetup.ofSide(this.ships, AsteroidSetup.otherSide(side));
        for (var i = 0; i < others.length; i++)
            this.opponentCards.append(this.shipCard("asteroidOpponent", others[i], "lightsaber-opponent"));
    },

    /** The chosen ship: what they do for their side, and a line about them. */
    drawAbout: function (ship) {
        this.about.empty();
        if (!ship)
            return;
        this.about.append($("<img class='asteroid-ship' alt=''>").attr("src", "images/asteroids/ship-" + ship.id + ".webp"));
        this.about.append($("<div class='lightsaber-about-name'></div>").append($("<b></b>").text(ship.name)).append($("<span></span>").text(ship.shipName)));
        this.about.append($("<div class='lightsaber-perk'></div>").text("Maneuver " + ship.maneuver + " \u00b7 " + ship.weapon.title + ": " + ship.weapon.text));
        for (var i = 0; i < ship.abilities.length; i++)
            this.about.append($("<div class='lightsaber-perk'></div>").text(ship.abilities[i]));
        this.about.append($("<div class='lightsaber-blurb'></div>").text(ship.blurb + (ship.underdog ? " An underdog: seldom wins, and pays more." : "")));
        if (ship.note)
            this.about.append($("<div class='lightsaber-blurb'></div>").text(ship.note));
        if (ship.deck && ship.deck.length)
            this.drawDeck(ship);
    },

    /** "Show the deck", and the deck when it is open: it stays open to compare the ships. */
    drawDeck: function (ship) {
        var that = this;
        var box = $("<div class='lightsaber-deck' id='asteroidDeck'></div>").toggle(this.deckOpen);
        var label = function () { return that.deckOpen ? "Hide the deck" : "Show the deck"; };
        var button = $("<button type='button' class='lightsaber-deck-button' aria-controls='asteroidDeck'></button>").text(label()).attr("aria-expanded", String(this.deckOpen));
        button.click(function () {
            that.deckOpen = !that.deckOpen;
            button.text(label()).attr("aria-expanded", String(that.deckOpen));
            if (that.deckOpen && box.is(":empty"))
                that.fillDeck(box, ship.deck);
            box.toggle(that.deckOpen);
        });
        if (this.deckOpen)
            this.fillDeck(box, ship.deck);
        this.about.append(button).append(box);
    },

    fillDeck: function (box, deck) {
        var big = $("<div class='lightsaber-card-about'></div>").hide();
        box.append(big);
        this.deckPart(box, big, "Cards that do something", "Each as printed", deck.filter(function (card) { return card.text; }));
        this.deckPart(box, big, "Only a number", "Copies of what is on table already, for destiny", deck.filter(function (card) { return !card.text; }));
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
            .append($("<p></p>").text(card.text || "Here it is only a destiny number.")));
    },

    /** Takes the choices from the page after a click, and keeps them. */
    read: function () {
        var value = function (group, otherwise) {
            var checked = group.find("input:checked");
            return checked.length ? checked.val() : otherwise;
        };
        var broke = this.credits != null && this.credits < 1;
        var choices = {
            ship: value(this.shipCards, this.choices.ship),
            opponent: value(this.opponentCards, this.choices.opponent),
            // without credits "For fun" was not your choice: keep what you had chosen for when you have some again
            stakes: broke ? this.choices.stakes : value(this.stakesCards, "credits"),
            isPrivate: !!this.privateBox.find("input").prop("checked")
        };
        this.choices = this.ships.length ? AsteroidSetup.settle(choices, this.ships) : choices;
        AsteroidSetup.save(this.storage, this.choices);
        this.say("");
        this.mark();
    },

    /** Shows the choices on the page. */
    mark: function () {
        var choices = this.choices;
        var ship = AsteroidSetup.find(this.ships, choices.ship);
        if (ship && this.drawnSide !== ship.side) {
            this.drawnSide = ship.side;
            this.drawOpponents(ship.side);
        }
        var show = function (group, value) {
            group.find("input").each(function () {
                var chosen = $(this).val() === value;
                $(this).prop("checked", chosen);
                $(this).closest(".lightsaber-option").toggleClass("lightsaber-chosen", chosen);
            });
        };
        show(this.shipCards, choices.ship);
        show(this.opponentCards, choices.opponent);
        show(this.stakesCards, AsteroidSetup.stakesFor(choices, this.credits));
        var broke = this.credits != null && this.credits < 1;
        var credits = this.stakesCards.find("input[value=credits]");
        credits.prop("disabled", broke);
        credits.closest(".lightsaber-option").toggleClass("lightsaber-off", broke);
        this.stakesCards.find(".lightsaber-credits").text(AsteroidSetup.creditsText(this.credits) + AsteroidSetup.paysText(ship, choices.opponent));
        this.privateBox.find("input").prop("checked", choices.isPrivate);
        this.panel.toggleClass("lightsaber-dark", !!ship && ship.side === "DARK");
        if (this.drawnAbout !== ship) {
            this.drawnAbout = ship;
            this.drawAbout(ship);
        }
    },

    say: function (message, isError) {
        this.result.removeClass("result-error result-success").text(message || "");
        if (message)
            this.result.addClass(isError ? "result-error" : "result-success");
    },

    start: function (tutorial) {
        var that = this;
        if (this.starting || !this.choices.ship)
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
        this.say("Engines on\u2026", false);
        $.ajax({
            type: "POST",
            url: GEMP_SERVER + "/asteroids/start",
            data: AsteroidSetup.request(this.choices, this.credits, getUrlParam("participantId"), tutorial),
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
                AsteroidSetup.tutorialDone(that.storage);
                that.markTutorial();
                that.hall.markAsteroidGame(body.gameId);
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
