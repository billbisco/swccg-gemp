/*
 * Lightsaber Combat Dueling in the hall's Play flow: choose your duelist, an opponent, the match and the stakes, then
 * start it.
 *
 * LightsaberSetup holds the choices and their rules (no page needed); LightsaberPanel shows them. The match itself is a
 * game on lightsaber.html, where the bet is made.
 */
var LightsaberSetup = {
    KEY: "gempLightsaberSetup",
    RANDOM: "random",

    /** The choices kept in this browser, or the defaults when there are none or storage is blocked. */
    load: function (storage) {
        var saved = null;
        try {
            saved = JSON.parse(storage.getItem(LightsaberSetup.KEY));
        } catch (e) {
            saved = null;
        }
        saved = saved && typeof saved === "object" ? saved : {};
        return {duelist: saved.duelist || null, opponent: saved.opponent || LightsaberSetup.RANDOM,
            quick: saved.quick === true, stakes: saved.stakes === "fun" ? "fun" : "credits", isPrivate: saved.isPrivate === true};
    },

    save: function (storage, choices) {
        try {
            storage.setItem(LightsaberSetup.KEY, JSON.stringify(choices));
        } catch (e) {
            // storage is blocked: the choices last until the page is left
        }
    },

    find: function (duelists, id) {
        for (var i = 0; i < duelists.length; i++)
            if (duelists[i].id === id)
                return duelists[i];
        return null;
    },

    /** The duelists of one side of the Force: "LIGHT" or "DARK". */
    ofSide: function (duelists, side) {
        var found = [];
        for (var i = 0; i < duelists.length; i++)
            if (duelists[i].side === side)
                found.push(duelists[i]);
        return found;
    },

    /** The name without its title: "Luke Skywalker" for "Luke Skywalker, Jedi Knight". */
    shortName: function (duelist) {
        return String(duelist.name || "").split(",")[0];
    },

    otherSide: function (side) {
        return side === "DARK" ? "LIGHT" : "DARK";
    },

    /** The same choices, made possible: a duelist there is, and an opponent of the other side of the Force. */
    settle: function (choices, duelists) {
        var duelist = LightsaberSetup.find(duelists, choices.duelist) || duelists[0] || null;
        var opponent = LightsaberSetup.find(duelists, choices.opponent);
        return {duelist: duelist ? duelist.id : null,
            opponent: opponent && duelist && opponent.side !== duelist.side ? opponent.id : LightsaberSetup.RANDOM,
            quick: choices.quick === true, stakes: choices.stakes === "fun" ? "fun" : "credits", isPrivate: choices.isPrivate === true};
    },

    /** A deck as it is shown: each different card once with its "count", the power cards and the filler apart. */
    deckParts: function (deck) {
        var parts = {power: [], filler: [], powerCount: 0, fillerCount: 0}, seen = {};
        for (var i = 0; i < deck.length; i++) {
            var card = deck[i], part = card.text ? "power" : "filler";
            parts[part + "Count"]++;
            if (seen[card.blueprintId]) {
                seen[card.blueprintId].count++;
                continue;
            }
            seen[card.blueprintId] = {blueprintId: card.blueprintId, title: card.title, destiny: card.destiny, text: card.text || null, count: 1};
            parts[part].push(seen[card.blueprintId]);
        }
        return parts;
    },

    /** How many cards there are of each destiny number, from 0 (or 1) up to the highest, and the average. */
    destinies: function (deck) {
        var counts = {}, sum = 0, cards = 0, low = 1, high = 1, most = 0;
        for (var i = 0; i < deck.length; i++) {
            var destiny = deck[i].destiny;
            if (typeof destiny !== "number")
                continue;
            var number = Math.floor(destiny);
            counts[number] = (counts[number] || 0) + 1;
            most = Math.max(most, counts[number]);
            low = Math.min(low, number);
            high = Math.max(high, number);
            sum += destiny;
            cards++;
        }
        var bars = [];
        for (var n = low; cards && n <= high; n++)
            bars.push({destiny: n, count: counts[n] || 0});
        return {average: cards ? Math.round(sum / cards * 10) / 10 : null, most: most, bars: bars};
    },

    /** What is really played for: without a credit it is for fun, whatever was chosen. Unknown credits (null) don't matter. */
    stakesFor: function (choices, credits) {
        return choices.stakes === "fun" || (credits != null && credits < 1) ? "fun" : "credits";
    },

    /** The line under "Credits": what you have. */
    creditsText: function (credits) {
        if (credits == null)
            return "Bet on yourself";
        return credits < 1 ? "You have no credits" : "You have " + credits + (credits === 1 ? " credit" : " credits");
    },

    /** What POST /lightsaber/duel wants. */
    request: function (choices, credits, participantId) {
        var data = {duelist: choices.duelist, opponent: choices.opponent, quick: choices.quick ? "true" : "false",
            stakes: LightsaberSetup.stakesFor(choices, credits), isPrivate: choices.isPrivate ? "true" : "false"};
        if (participantId != null)
            data.participantId = participantId;
        return data;
    }
};

var LightsaberPanel = Class.extend({
    init: function (hall) {
        var that = this;
        this.hall = hall;
        this.duelists = [];
        this.credits = null;
        this.starting = false;
        try {
            this.storage = window.localStorage;
        } catch (e) {
            this.storage = null;
        }
        this.choices = LightsaberSetup.load(this.storage);

        this.panel = $("<div id='create-lightsaber' class='table-form inner-table-form lightsaber-setup' style='display:none'></div>");
        this.panel.append("<h1 class='play-form-heading'>Lightsaber Combat Dueling <span class='sabacc-beta-tag lightsaber-beta-tag'>Beta</span></h1>");
        this.panel.append("<p class='play-subtitle'>Track your destiny, surprise them with a feint and win the rounds.</p>");
        this.panel.append("<p class='play-subtitle'><a href='friend.html?game=lightsaber'>Duel a friend instead</a>: you send a link, they take the other side.</p>");

        this.duelistCards = $("<div class='lightsaber-duelists' role='radiogroup' aria-label='Your duelist'></div>");
        this.deckOpen = false;
        this.about = $("<div class='lightsaber-about' aria-live='polite'></div>");
        this.panel.append(this.part("Your duelist", this.duelistCards).append(this.about));
        this.opponentCards = $("<div class='lightsaber-opponents' role='radiogroup' aria-label='Opponent'></div>");
        this.panel.append(this.part("Opponent", this.opponentCards));

        this.matchCards = $("<div class='lightsaber-pair' role='radiogroup' aria-label='Match'></div>");
        this.matchCards.append(this.option("lightsaberMatch", "full", "lightsaber-plain", "<b>First to 3 rounds</b><span>The full match</span>"));
        this.matchCards.append(this.option("lightsaberMatch", "quick", "lightsaber-plain", "<b>Quick: first to 2</b><span>A short match</span>"));
        this.stakesCards = $("<div class='lightsaber-pair' role='radiogroup' aria-label='Stakes'></div>");
        this.stakesCards.append(this.option("lightsaberStakes", "credits", "lightsaber-plain", "<b>Credits</b><span class='lightsaber-credits'></span>"));
        this.stakesCards.append(this.option("lightsaberStakes", "fun", "lightsaber-plain", "<b>For fun</b><span>Nothing to win or lose</span>"));
        this.panel.append($("<div class='lightsaber-rules'></div>")
            .append(this.part("Match", this.matchCards)).append(this.part("Stakes", this.stakesCards)));

        this.privateBox = $("<label class='play-private-label'><input type='checkbox' id='lightsaberPrivate'> Private Mode (no one may watch)</label>");
        this.panel.append($("<div class='play-form-row'></div>").append(this.privateBox));
        this.result = $("<div class='play-form-result' role='status'></div>");
        this.panel.append(this.result);
        this.startButton = $("<button type='button' class='play-submit-button lightsaber-start'>Draw your lightsaber</button>");
        this.startButton.button().click(function () { that.start(); });
        this.startButton.button("disable");
        this.panel.append($("<div class='play-form-row play-form-actions lightsaber-actions'></div>").append(this.startButton));

        this.panel.bind("change", function () { that.read(); });
        this.mark();
    },

    part: function (label, content) {
        return $("<div class='lightsaber-part'></div>").append($("<div class='lightsaber-label'></div>").text(label)).append(content);
    },

    choiceButton: function () {
        var hall = this.hall;
        var button = $("<button type='button' id='create-lightsaber-button' class='play-choice-button'><span class='play-choice-title'>"
            + "<svg width='28' height='28' viewBox='0 0 42 42' style='flex:none' aria-hidden='true'><g fill='none' stroke-linecap='round'>"
            + "<path d='M12.5 29.5 36 6' stroke='#4aa8ff' stroke-width='6' opacity='.45'/><path d='M12.5 29.5 36 6' stroke='#eaf6ff' stroke-width='2.6'/>"
            + "<path d='M29.5 29.5 6 6' stroke='#ff3b3b' stroke-width='6' opacity='.45'/><path d='M29.5 29.5 6 6' stroke='#ffecec' stroke-width='2.6'/>"
            + "<path d='M11 31 5.5 36.5M31 31l5.5 5.5' stroke='#b9bec6' stroke-width='5'/></g></svg>"
            + "<span>Lightsaber Combat Dueling</span><span class='sabacc-beta-tag lightsaber-beta-tag'>Beta</span></span>"
            + "<span class='play-subtitle'>Light against Dark: track your destiny, surprise them with a feint and win the rounds.</span></button>");
        button.button().click(function () { hall.showLightsaberPanel(); });
        return button;
    },

    isOpen: function () {
        return this.panel.is(":visible");
    },

    show: function () {
        this.hall.playOverlay.addClass("play-flow-lightsaber");
        this.say("");
        this.panel.show();
        // each time: the credits may have changed since
        this.loadDuelists();
    },

    hide: function () {
        this.panel.hide();
        if (this.hall.playOverlay != null)
            this.hall.playOverlay.removeClass("play-flow-lightsaber");
    },

    /** One choice of a group: a radio button that looks like a card. */
    option: function (name, value, cssClass, html) {
        var label = $("<label class='lightsaber-option'></label>").addClass(cssClass);
        label.append($("<input type='radio'>").attr({name: name, value: value}));
        return label.append($("<span class='lightsaber-option-body'></span>").html(html));
    },

    loadDuelists: function () {
        var that = this;
        var participantId = getUrlParam("participantId");
        $.ajax({
            url: GEMP_SERVER + "/lightsaber/setup",
            data: participantId != null ? {participantId: participantId} : {},
            dataType: "json",
            cache: false,
            timeout: 20000,
            success: function (body) {
                that.credits = body && typeof body.credits === "number" ? body.credits : null;
                if (that.duelists.length) {
                    that.mark();
                    return;
                }
                that.duelists = (body && body.duelists) || [];
                that.drawDuelists();
            },
            error: function (xhr) {
                if (!that.duelists.length)
                    that.say(xhr && xhr.status === 404 ? "There is no Lightsaber Combat Dueling at the moment." : "The duelists could not be reached.", true);
            }
        });
    },

    drawDuelists: function () {
        this.choices = LightsaberSetup.settle(this.choices, this.duelists);
        this.duelistCards.empty();
        var sides = [["LIGHT", "Light Side"], ["DARK", "Dark Side"]];
        for (var s = 0; s < sides.length; s++) {
            var group = $("<div class='lightsaber-side'></div>").addClass("lightsaber-side-" + sides[s][0].toLowerCase());
            group.append($("<div class='lightsaber-side-name'></div>").text(sides[s][1]));
            var row = $("<div class='lightsaber-side-cards'></div>");
            var duelists = LightsaberSetup.ofSide(this.duelists, sides[s][0]);
            for (var i = 0; i < duelists.length; i++)
                row.append(this.duelistCard(duelists[i]));
            this.duelistCards.append(group.append(row));
        }
        this.drawnSide = null;
        this.mark();
        if (this.duelists.length)
            this.startButton.button("enable");
        else
            this.say("There is no Lightsaber Combat Dueling at the moment.", true);
    },

    duelistCard: function (duelist) {
        var card = this.option("lightsaberDuelist", duelist.id, "lightsaber-duelist", "<img alt=''><b></b><span class='lightsaber-numbers'></span>");
        card.find("img").attr("src", duelist.portrait);
        card.find("b").text(LightsaberSetup.shortName(duelist));
        var numbers = [["P", "Power", duelist.power], ["A", "Ability", duelist.ability], ["D", "Defense", duelist.defense]];
        for (var i = 0; i < numbers.length; i++)
            card.find(".lightsaber-numbers").append($("<span></span>").attr("title", numbers[i][1] + " " + numbers[i][2])
                .append($("<i></i>").text(numbers[i][0])).append(document.createTextNode(" " + numbers[i][2])));
        return card;
    },

    /** Those you can fight: the duelists of the other side of the Force. */
    drawOpponents: function (side) {
        this.opponentCards.empty();
        this.opponentCards.append(this.option("lightsaberOpponent", LightsaberSetup.RANDOM, "lightsaber-opponent",
            "<span class='lightsaber-any' aria-hidden='true'>?</span><b>Random opponent</b>"));
        var others = LightsaberSetup.ofSide(this.duelists, LightsaberSetup.otherSide(side));
        for (var i = 0; i < others.length; i++) {
            var card = this.option("lightsaberOpponent", others[i].id, "lightsaber-opponent", "<img alt=''><b></b>");
            card.find("img").attr("src", others[i].portrait);
            card.find("b").text(LightsaberSetup.shortName(others[i]));
            this.opponentCards.append(card);
        }
    },

    /** The chosen duelist: numbers in words, what they can do, and a line about them. */
    drawAbout: function (duelist) {
        this.about.empty();
        if (!duelist)
            return;
        this.about.append($("<div class='lightsaber-about-name'></div>").append($("<b></b>").text(duelist.name))
            .append($("<span></span>").text("Power " + duelist.power + " \u00b7 Ability " + duelist.ability + " \u00b7 Defense " + duelist.defense)));
        if (duelist.perk)
            this.about.append($("<div class='lightsaber-perk'></div>").text(duelist.perk));
        if (duelist.blurb)
            this.about.append($("<div class='lightsaber-blurb'></div>").text(duelist.blurb));
        if (duelist.deck && duelist.deck.length)
            this.drawDeck(duelist);
    },

    /** "Show the deck", and the deck when it is open: it stays open to compare the duelists. */
    drawDeck: function (duelist) {
        var that = this;
        var box = $("<div class='lightsaber-deck' id='lightsaberDeck'></div>").toggle(this.deckOpen);
        var label = function () { return that.deckOpen ? "Hide the deck" : "Show the deck"; };
        var button = $("<button type='button' class='lightsaber-deck-button' aria-controls='lightsaberDeck'></button>").text(label()).attr("aria-expanded", String(this.deckOpen));
        button.click(function () {
            that.deckOpen = !that.deckOpen;
            button.text(label()).attr("aria-expanded", String(that.deckOpen));
            if (that.deckOpen && box.is(":empty"))
                that.fillDeck(box, duelist.deck);
            box.toggle(that.deckOpen);
        });
        if (this.deckOpen)
            this.fillDeck(box, duelist.deck);
        this.about.append(button).append(box);
    },

    fillDeck: function (box, deck) {
        var destinies = LightsaberSetup.destinies(deck), parts = LightsaberSetup.deckParts(deck);
        var numbers = $("<div class='lightsaber-destinies'></div>");
        numbers.append($("<div class='lightsaber-average'></div>").append($("<b></b>").text(destinies.average))
            .append($("<span></span>").text("average destiny of " + deck.length + " cards")));
        var bars = $("<div class='lightsaber-bars'></div>").attr({role: "img", "aria-label": "Cards of each destiny: " + $.map(destinies.bars, function (bar) {
            return bar.count + " of destiny " + bar.destiny;
        }).join(", ")});
        for (var i = 0; i < destinies.bars.length; i++) {
            var bar = destinies.bars[i];
            bars.append($("<div class='lightsaber-bar'></div>").attr("title", bar.count + (bar.count === 1 ? " card" : " cards") + " of destiny " + bar.destiny)
                .append($("<span></span>").text(bar.count || ""))
                .append($("<i></i>").css("height", Math.round(bar.count / destinies.most * 34) + "px"))
                .append($("<b></b>").text(bar.destiny)));
        }
        box.append(numbers.append(bars));
        var big = $("<div class='lightsaber-card-about'></div>").hide();
        box.append(big);
        this.deckPart(box, big, "Power cards", parts.powerCount, "They do something when you play them", parts.power);
        this.deckPart(box, big, "Filler", parts.fillerCount, "Drawn for their destiny", parts.filler);
    },

    deckPart: function (box, big, name, count, note, cards) {
        var that = this;
        box.append($("<div class='lightsaber-deck-name'></div>").append($("<b></b>").text(name + " (" + count + ")")).append($("<span></span>").text(note)));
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

    /** One card of the deck, large, with what it does in a match; null closes it. */
    showCard: function (big, card) {
        big.empty().toggle(card != null);
        if (card == null)
            return;
        big.append($("<img>").attr({src: Card.getImageUrl(card.blueprintId), alt: card.title}));
        big.append($("<div></div>").append($("<b></b>").text(card.title))
            .append($("<span></span>").text("Destiny " + card.destiny + (card.count > 1 ? " \u00b7 " + card.count + " in the deck" : "")))
            .append($("<p></p>").text(card.text || "Worth its destiny number: drawn, or as a combat card in lightsaber combat.")));
    },

    /** Takes the choices from the page after a click, and keeps them. */
    read: function () {
        var value = function (group, otherwise) {
            var checked = group.find("input:checked");
            return checked.length ? checked.val() : otherwise;
        };
        var broke = this.credits != null && this.credits < 1;
        var choices = {
            duelist: value(this.duelistCards, this.choices.duelist),
            opponent: value(this.opponentCards, this.choices.opponent),
            quick: value(this.matchCards, "full") === "quick",
            // without credits "For fun" was not your choice: keep what you had chosen for when you have some again
            stakes: broke ? this.choices.stakes : value(this.stakesCards, "credits"),
            isPrivate: !!this.privateBox.find("input").prop("checked")
        };
        this.choices = this.duelists.length ? LightsaberSetup.settle(choices, this.duelists) : choices;
        LightsaberSetup.save(this.storage, this.choices);
        this.say("");
        this.mark();
    },

    /** Shows the choices on the page. */
    mark: function () {
        var choices = this.choices;
        var duelist = LightsaberSetup.find(this.duelists, choices.duelist);
        if (duelist && this.drawnSide !== duelist.side) {
            this.drawnSide = duelist.side;
            this.drawOpponents(duelist.side);
        }
        var show = function (group, value) {
            group.find("input").each(function () {
                var chosen = $(this).val() === value;
                $(this).prop("checked", chosen);
                $(this).closest(".lightsaber-option").toggleClass("lightsaber-chosen", chosen);
            });
        };
        show(this.duelistCards, choices.duelist);
        show(this.opponentCards, choices.opponent);
        show(this.matchCards, choices.quick ? "quick" : "full");
        show(this.stakesCards, LightsaberSetup.stakesFor(choices, this.credits));
        var broke = this.credits != null && this.credits < 1;
        var credits = this.stakesCards.find("input[value=credits]");
        credits.prop("disabled", broke);
        credits.closest(".lightsaber-option").toggleClass("lightsaber-off", broke);
        this.stakesCards.find(".lightsaber-credits").text(LightsaberSetup.creditsText(this.credits));
        this.privateBox.find("input").prop("checked", choices.isPrivate);
        this.panel.toggleClass("lightsaber-dark", !!duelist && duelist.side === "DARK");
        if (this.drawnAbout !== duelist) {
            this.drawnAbout = duelist;
            this.drawAbout(duelist);
        }
    },

    say: function (message, isError) {
        this.result.removeClass("result-error result-success").text(message || "");
        if (message)
            this.result.addClass(isError ? "result-error" : "result-success");
    },

    start: function () {
        var that = this;
        if (this.starting || !this.choices.duelist)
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
            that.say(message || "The match could not be started.", true);
        };
        this.starting = true;
        this.startButton.button("disable");
        this.say("The duelists take their places...", false);
        $.ajax({
            type: "POST",
            url: GEMP_SERVER + "/lightsaber/duel",
            data: LightsaberSetup.request(this.choices, this.credits, getUrlParam("participantId")),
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
                that.hall.markLightsaberGame(body.gameId);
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
