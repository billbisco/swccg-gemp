/*
 * What the deck builder keeps beside a deck: the Maybe pile, notes, the versions before the last saves, and the
 * comparison with a version or with another deck. A game never sees any of it: the Maybe pile and the notes are stored
 * apart from the deck, and every sum and check of the deck builder counts the deck's own two parts only.
 *
 * DeckCompare holds the sums and knows no page, so node tests run it. The join screen's editor goes without all this.
 */
/** A deck file: the cards in the deck, outside it, and in the Maybe pile. Notes stay off the file. */
var DeckFile = {
    escape: function (text) {
        return String(text == null ? "" : text).replace(/&/g, "&amp;").replace(/"/g, "&quot;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
    },

    card: function (tag, card) {
        var horizontal = card.horizontal === true || card.horizontal === "true";
        return "<" + tag + " blueprintId=\"" + this.escape(card.blueprintId) + "\" horizontal=\"" + horizontal + "\""
            + (card.title ? " title=\"" + this.escape(card.title) + "\"" : "") + "/>";
    },

    xml: function (state) {
        var that = this, lines = ["<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"no\"?>", "<deck>"];
        [["card", state.deck], ["cardOutsideDeck", state.outside], ["maybeCard", state.maybe]].forEach(function (part) {
            (part[1] || []).forEach(function (card) { lines.push("    " + that.card(part[0], card)); });
        });
        lines.push("</deck>", "");
        return lines.join("\n");
    },

    /** What a reader that knows only card and cardOutsideDeck takes from a file: the Players Committee import. */
    committee: function (xml) {
        var ids = function (tag) {
            var found = [], re = new RegExp("<" + tag + "\\b[^>]*\\bblueprintId=\"([^\"]+)\"", "g"), match;
            while ((match = re.exec(xml)))
                found.push(match[1]);
            return found;
        };
        return {deck: ids("card"), outside: ids("cardOutsideDeck")};
    }
};

var DeckCompare = {
    /** "1_2,1_2|200_1", as the server stores a deck: {deck: [ids], outside: [ids]}. */
    read: function (contents) {
        var parts = String(contents).split("|");
        var ids = function (part) { return (part || "").split(",").filter(function (id) { return id !== ""; }); };
        return {deck: ids(parts[0]), outside: ids(parts[1])};
    },

    /**
     * What two decks have in common, and what only one of them has: {mine, both, theirs}, each [{id, count, outside}].
     * mine and both make up the one deck, theirs and both the other. A foil or altered picture is the same card.
     */
    of: function (mine, theirs) {
        var found = {mine: [], both: [], theirs: []};
        ["deck", "outside"].forEach(function (zone) {
            var cards = {}, order = [];
            var count = function (ids, whose) {
                (ids || []).forEach(function (id) {
                    var bare = "_" + String(id).replace(/[*^~]+$/, "");
                    if (cards[bare] == null) {
                        cards[bare] = {mine: [], theirs: []};
                        order.push(bare);
                    }
                    cards[bare][whose].push(id);
                });
            };
            count(mine[zone], "mine");
            count(theirs[zone], "theirs");
            order.forEach(function (bare) {
                var m = cards[bare].mine, t = cards[bare].theirs, both = Math.min(m.length, t.length);
                var add = function (list, id, copies) {
                    if (copies > 0)
                        found[list].push({id: id, count: copies, outside: zone === "outside"});
                };
                add("both", m[0], both);
                add("mine", m[m.length - 1], m.length - both);
                add("theirs", t[t.length - 1], t.length - both);
            });
        });
        return found;
    },

    total: function (rows) {
        return rows.reduce(function (sum, row) { return sum + row.count; }, 0);
    },

    /** What to send with a save: only what the server doesn't have, so that a deck that was never opened here keeps its own. */
    toSend: function (stored, deckName, now, all) {
        var send = {};
        ["maybe", "notes"].forEach(function (part) {
            if (all || stored == null || (stored.name === deckName ? stored[part] !== now[part] : now[part] !== ""))
                send[part] = now[part];
        });
        return send;
    }
};

var DeckExtras = typeof Class === "undefined" ? null : Class.extend({
    MOST: 100,
    NOTES: 2000,
    MONTHS: ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"],

    init: function (ui) {
        var that = this;
        this.ui = ui;
        this.notes = "";
        this.savedNotes = "";
        this.stored = {name: null, maybe: "", notes: ""};
        this.tab = "notes";
        this.request = 0;

        this.label = $("<div id='maybeLabel'></div>");
        this.pile = $("<div id='maybe-pile' title='Cards beside the deck. A click puts one into it.'></div>");
        this.pile.click(function (event) {
            if (!$(event.target).closest(".card").length)
                that.choose(true);
        });
        this.group = new NormalCardGroup(this.pile, function (card) { return card.zone === "maybe"; });
        this.group.maxCardHeight = 100;

        this.maybeBut = $("<button type='button' title='Maybe pile: cards you may want, beside the deck'><span class='ui-icon ui-icon-lightbulb'></span></button>").button();
        this.maybeBut.click(function () { that.choose(!that.chosen()); });
        this.notesBut = $("<button type='button' title='Notes, earlier versions and compare'><span class='ui-icon ui-icon-note'></span></button>").button();
        this.notesBut.click(function () { that.open(); });
        ui.manageDecksDiv.append(this.maybeBut, this.notesBut);
    },

    /** Called when the parts of the page for the deck are there. */
    place: function () {
        var that = this;
        this.ui.deckDiv.append(this.label, this.pile);
        // A click there sends new cards to the deck again
        this.ui.drawDeckDiv.add(this.ui.outsideDeckDiv).click(function () {
            that.tell();
            if (that.shown && that.share() === 0)
                that.ui.layoutUI(true);
        });
        this.tell();
    },

    /* The Maybe pile */
    cards: function () {
        return $(".cardInMaybe", this.pile);
    },

    chosen: function () {
        return this.ui.selectionFunc === this.ui.addCardToMaybeAndLayout;
    },

    /** Whether new cards go into the Maybe pile. */
    choose: function (on) {
        this.ui.selectionFunc = on ? this.ui.addCardToMaybeAndLayout : this.ui.addCardToDeckAndLayout;
        this.tell();
        this.ui.layoutUI(true);
    },

    tell: function () {
        var count = this.cards().length, on = this.chosen();
        this.label.text(this.narrow ? "Maybe: " + count + (on ? ", adding" : "") : "Maybe pile: " + count + (on ? ", adding here" : count ? ", click to use" : ""));
        this.maybeBut.attr("aria-pressed", String(on)).toggleClass("deckChosen", on);
    },

    /** The part of the row below the deck that the Maybe pile takes: none while it is empty and not chosen. */
    share: function () {
        return this.cards().length > 0 || this.chosen() ? 0.4 : 0;
    },

    /** Called from the page's layout with the place of the row; answers the width left for the cards outside the deck. */
    layout: function (left, top, width, height) {
        var mine = Math.floor(width * this.share());
        this.shown = mine > 0;
        if (this.narrow !== mine < 180) {
            this.narrow = mine < 180;
            this.tell();
        }
        this.label.add(this.pile).css({display: this.shown && this.ui.workbench.view !== "list" ? "" : "none"});
        this.label.css({position: "absolute", left: left + width - mine + 8, top: top + 2, width: mine - 12});
        this.pile.css({position: "absolute", left: left + width - mine, top: top, width: mine, height: height});
        // The line above the cards says how many there are and what a click does
        this.group.setBounds(0, 18, mine, height - 18);
        return width - mine;
    },

    /** False when the pile is full. */
    add: function (blueprintId, testingText, backSideTestingText, horizontal, title) {
        if (this.cards().length >= this.MOST)
            return false;
        this.ui.addCardToContainer(blueprintId, testingText, backSideTestingText, horizontal, "maybe", this.pile, false, title).addClass("cardInMaybe");
        return true;
    },

    changed: function () {
        this.tell();
        this.ui.countCopiesLeft();
        this.ui.deckDirty = true;
        this.ui.layoutUI(true);
        this.ui.layoutDeck();
        this.ui.deckModified(true);
    },

    full: function () {
        alert("The Maybe pile holds " + this.MOST + " cards. Take one out first.");
    },

    /** One copy from the Maybe pile into the deck, as one step for Undo. */
    use: function (elem) {
        var card = elem.data("card");
        elem.remove();
        this.ui.addCardToDeck(card.blueprintId, card.testingText, card.backSideTestingText, this.horizontal(card), card.cardTitle);
        this.changed();
    },

    remove: function (elem) {
        elem.remove();
        this.changed();
    },

    horizontal: function (card) {
        return card.blueprintHorizontal != null ? card.blueprintHorizontal : card.horizontal;
    },

    copies: function (selector, id) {
        return $(selector).filter(function () { return $(this).data("card").blueprintId === id; });
    },

    /** For the card's details: the button about the Maybe pile, {text, run, said}; run answers false when nothing is left to do. */
    action: function (card) {
        var that = this, id = card.blueprintId;
        if (card.zone === "maybe")
            return {text: "Take out of the Maybe pile", said: "Taken out.", run: function () {
                var found = that.copies(".cardInMaybe", id);
                if (found.length)
                    that.remove(found.last());
                return found.length > 1;
            }};
        if (card.zone === "deck" || card.zone === "attached" || card.zone === "outsideDeck") {
            var where = card.zone === "outsideDeck" ? ".cardOutsideDeck" : ".cardInDeck";
            return {text: "Move to the Maybe pile", said: "Moved.", run: function () {
                var found = that.copies(where, id);
                if (!found.length)
                    return false;
                if (!that.add(id, card.testingText, card.backSideTestingText, that.horizontal(card), card.cardTitle)) {
                    that.full();
                    return true;
                }
                that.ui.takeOut(found.last());
                that.changed();
                return that.copies(where, id).length > 0;
            }};
        }
        // A league's cards come from its own list, as for the deck
        if (this.chosen() || this.ui.collectionType !== "default" && this.ui.collectionType !== "permanent")
            return null;
        return {text: "Add to the Maybe pile", said: "Added.", run: function () {
            that.ui.addCardToMaybeAndLayout(id, card.testingText, card.backSideTestingText, that.horizontal(card), card.cardTitle);
            return true;
        }};
    },

    /* What belongs to the deck on the page, and what of it the server has */
    now: function () {
        return {maybe: this.cards().map(function () { return $(this).data("card").blueprintId; }).get().join(","), notes: this.notes};
    },

    /** Another deck comes: nothing of the last one stays. */
    clear: function () {
        this.cards().remove();
        this.notes = this.savedNotes = "";
        this.stored = {name: null, maybe: "", notes: ""};
        if (this.ui.dayShields != null)
            this.ui.dayShields.forget();
        if (this.chosen())
            this.ui.selectionFunc = this.ui.addCardToDeckAndLayout;
        this.tell();
    },

    /** From the server's answer about a deck. */
    read: function (root, deckName) {
        var cards = root.getElementsByTagName("maybeCard"), notes = root.getElementsByTagName("notes")[0];
        for (var i = 0; i < cards.length; i++)
            this.add(cards[i].getAttribute("blueprintId"), cards[i].getAttribute("testingText"), cards[i].getAttribute("backSideTestingText"), cards[i].getAttribute("horizontal"), cards[i].getAttribute("title"));
        this.notes = this.savedNotes = notes != null ? $(notes).text() : "";
        this.stored = $.extend({name: deckName}, this.now());
        this.tell();
    },

    /** After the page loaded again: what the server has is not known. */
    restore: function (maybe, notes) {
        for (var i = 0; i < maybe.length; i++)
            this.add(maybe[i].blueprintId, maybe[i].testingText, maybe[i].backSideTestingText, maybe[i].horizontal, maybe[i].title);
        this.notes = notes;
        this.savedNotes = null;
        this.stored = null;
        this.tell();
    },

    notesChanged: function () {
        return this.notes !== this.savedNotes;
    },

    toSend: function (deckName, all) {
        return DeckCompare.toSend(this.stored, deckName, this.now(), all);
    },

    /** The deck was saved with now under this name. False when the server could not store the Maybe pile and notes. */
    saved: function (deckName, now, xml) {
        if (xml != null && xml.documentElement != null && xml.documentElement.getAttribute("extras") === "false")
            return false;
        this.stored = $.extend({name: deckName}, now);
        this.savedNotes = now.notes;
        return true;
    },

    renamed: function (deckName) {
        if (this.stored != null)
            this.stored.name = deckName;
    },

    /* The window with the notes, the versions and the comparison */
    open: function () {
        var that = this;
        if (this.dialog == null) {
            this.tabs = $("<div class='deckButtons' id='deckExtrasTabs'></div>");
            $.each([["notes", "Notes"], ["versions", "Earlier versions"], ["compare", "Compare"]], function (i, tab) {
                that.tabs.append($("<button type='button'></button>").attr("data-tab", tab[0]).text(tab[1]).click(function () { that.show(tab[0]); }));
            });
            this.body = $("<div id='deckExtrasBody'></div>");
            this.dialog = $("<div id='deckExtras'></div>").append(this.tabs, this.body).dialog({title: "Notes and versions", autoOpen: false, closeOnEscape: true, resizable: true, modal: true});
            this.dialog.click(function (event) { return that.clicked($(event.target)); });
        }
        this.dialog.dialog("option", {width: Math.min(820, $(window).width() - 20), height: Math.min(620, $(window).height() - 20)});
        this.dialog.dialog("open");
        this.show(this.tab);
    },

    /** Another deck that was found somewhere beside the one here. */
    compareWith: function (xml, name) {
        this.tab = "compare";
        this.open();
        this.showDeck(xml, name);
    },

    showDeck: function (xml, name) {
        this.shownDeck = {theirs: this.cardsOf(xml), mine: "Only in this deck", theirName: "Only in " + name};
        this.compare();
    },

    show: function (tab) {
        this.tab = tab;
        this.request++;
        $("[data-tab]", this.tabs).each(function () { $(this).attr("aria-pressed", String($(this).attr("data-tab") === tab)); });
        this.body.empty();
        this[tab === "notes" ? "showNotes" : tab === "versions" ? "showVersions" : "showCompare"]();
    },

    say: function (text) {
        this.body.empty().append($("<p class='deckNote' role='status'></p>").text(text));
    },

    /** Runs an answer only while the page still waits for it. */
    waiting: function (run) {
        var that = this, request = this.request;
        return function (answer) {
            if (request === that.request)
                run.call(that, answer);
        };
    },

    failing: function (run) {
        var failed = this.waiting(run), errors = {};
        $.each(["0", "400", "404", "500", "502", "503", "504"], function (i, status) { errors[status] = function () { failed(); }; });
        return errors;
    },

    showNotes: function () {
        var that = this, left = $("<span></span>");
        var field = $("<textarea id='deckNotes' aria-label='Notes about this deck'></textarea>").attr({maxlength: this.NOTES, placeholder: "vs Hunt Down: ..."}).val(this.notes);
        var count = function () { left.text(that.NOTES - field.val().length < 200 ? " " + (that.NOTES - field.val().length) + " characters left." : ""); };
        field.bind("input", function () {
            that.notes = field.val();
            count();
            that.ui.deckModified(true);
        });
        count();
        this.body.append(field, $("<p class='deckNote'>Only you see these. They are saved when you save the deck.</p>").append(left));
        field.focus();
    },

    /** "24 Dec 2026, 14:03", in the player's own time. */
    date: function (millis) {
        var d = new Date(millis), two = function (n) { return (n < 10 ? "0" : "") + n; };
        return d.getDate() + " " + this.MONTHS[d.getMonth()] + " " + d.getFullYear() + ", " + two(d.getHours()) + ":" + two(d.getMinutes());
    },

    ids: function (deck) {
        var ids = function (cards) { return cards.map(function (card) { return card.blueprintId; }); };
        return {deck: ids(deck.deck), outside: ids(deck.outside)};
    },

    showVersions: function () {
        var name = this.ui.deckName;
        if (name == null || this.ui.sampleDeck) {
            this.say("Save this deck first. From then on, each save keeps the version before it here.");
            return;
        }
        this.say("Loading...");
        this.ui.comm.getDeckVersions(name, this.waiting(function (answer) { this.listVersions(name, answer); }),
            this.failing(function () { this.say("The versions could not be loaded. Please try again."); }));
    },

    listVersions: function (name, answer) {
        var that = this, mine = this.ids(this.ui.snapshotDeck());
        if (!answer.available) {
            this.say("Earlier versions can't be kept here yet.");
            return;
        }
        if (!answer.versions.length) {
            this.say("No earlier version yet. Each save keeps the version before it, up to 30 of them.");
            return;
        }
        this.body.empty().append($("<p class='deckNote'>What this deck was before each of the last saves, up to 30 of them.</p>"));
        $.each(answer.versions, function (i, version) {
            var found = DeckCompare.of(mine, DeckCompare.read(version.contents)), when = version.saved ? "Saved " + that.date(version.saved) : "Replaced " + that.date(version.replaced);
            var more = DeckCompare.total(found.mine), less = DeckCompare.total(found.theirs);
            var line = more + less === 0 ? "The same cards as now" : "Since then: " + [more ? more + " added" : "", less ? less + " taken out" : ""].filter(Boolean).join(", ");
            that.body.append($("<div class='deckVersion'></div>").append($("<span></span>").append($("<b></b>").text(when), $("<br>"), document.createTextNode(line)),
                $("<button type='button'>Look at it</button>").attr("aria-label", "Look at the version: " + when).click(function () { that.lookAt(name, version, when); })));
        });
    },

    lookAt: function (name, version, when) {
        this.request++;
        this.say("Loading...");
        this.ui.comm.getDeckVersion(name, version.id, this.waiting(function (xml) {
            var that = this, theirs = this.cardsOf(xml);
            this.body.empty().append(
                $("<div class='deckButtons'></div>").append(
                    $("<button type='button'>Back to the list</button>").click(function () { that.show("versions"); }),
                    $("<button type='button'>Put this version back</button>").click(function () { that.putBack(theirs, when); })),
                $("<h3></h3>").text(when),
                this.lists = $("<div class='deckCompare'></div>"));
            this.shownDeck = {theirs: theirs, mine: "Only in the deck now", theirName: "Only in this version"};
            this.compare();
            $("button", this.body).first().focus();
        }), this.failing(function () { this.say("This version could not be loaded. Please try again."); }));
    },

    /** The cards of a version take the place of those on the page. One step for Undo, and stored only by Save. */
    putBack: function (theirs, when) {
        var ui = this.ui;
        this.dialog.dialog("close");
        ui.placeCards({deck: theirs.deck, outside: theirs.outside, maybe: ui.snapshotDeck().maybe});
        ui.countCopiesLeft();
        ui.deckModified(true);
        ui.showWikiDeckNotice([when.replace(/^(Saved|Replaced) /, "The version of ") + " is back on the page. Save the deck to keep it; the version you have saved now then becomes an earlier one. Undo takes this back."]).addClass("versionBack");
    },

    cardsOf: function (xml) {
        var root = xml.documentElement;
        return {deck: this.ui.cardsFromElements(root.getElementsByTagName("card")), outside: this.ui.cardsFromElements(root.getElementsByTagName("cardOutsideDeck"))};
    },

    showCompare: function () {
        var that = this, select = $("<select id='compareWith' aria-label='Compare with'></select>").append($("<option value=''>Choose a deck</option>"));
        var fill = function (heading, prefix, xml) {
            var group = $("<optgroup></optgroup>").attr("label", heading);
            $("darkDeck, lightDeck, otherDeck", xml).each(function () {
                var name = $(this).text(), side = {darkDeck: "Dark: ", lightDeck: "Light: "}[this.tagName] || "";
                if (name !== "" && (prefix === "sample|" || that.ui.sampleDeck || name !== that.ui.deckName))
                    group.append($("<option></option>").attr("value", prefix + name).text(side + name));
            });
            if (group.children().length)
                select.append(group);
        };
        this.body.append($("<div class='deckCompareWith'></div>").append($("<span>Compare with</span>"), select), this.lists = $("<div class='deckCompare'></div>"));
        this.ui.comm.getDecks(this.waiting(function (xml) {
            fill("My decks", "mine|", xml);
            this.ui.comm.getLibraryDecks(this.waiting(function (samples) { fill("Sample decks", "sample|", samples); }));
        }));
        this.offerPlayed(select);
        if (window.SearchPicker)
            new SearchPicker(select, {title: "Compare with", empty: "No other deck here."});
        // The answer to the choice before this one is dropped; the lists of decks still come
        var choice = 0;
        select.change(function () {
            var value = select.val() || "", name = value.slice(value.indexOf("|") + 1), mine = ++choice;
            that.lists.empty();
            if (!value)
                return;
            if (/^played/.test(value)) {
                that.showPlayed(name, that.waiting(function (run) {
                    if (mine === choice)
                        run();
                }));
                return;
            }
            var show = that.waiting(function (xml) {
                if (mine !== choice)
                    return;
                this.showDeck(xml, name);
            });
            that.ui.comm[/^sample/.test(value) ? "getLibraryDeck" : "getDeck"](name, show, that.failing(function () {
                if (mine === choice)
                    this.lists.text("This deck could not be loaded. Please try again.");
            }));
        });
    },

    /** The Objective of the deck here, if it has one, is one more thing to compare with: what other decks with it played. */
    offerPlayed: function (select) {
        var ids = this.ids(this.ui.snapshotDeck()).deck.map(function (id) { return id.replace(/[*^~]+$/, ""); });
        ids = ids.filter(function (id, i) { return ids.indexOf(id) === i; }).slice(0, 200);
        if (ids.length)
            $.ajax({type: "GET", url: GEMP_SERVER + "/cardFacts", data: {ids: ids.join(","), v: 2}, dataType: "json", cache: true, success: this.waiting(function (facts) {
                var starts = [];
                this.facts = facts;
                $.each(facts, function (id, card) {
                    if (card.category === "OBJECTIVE" && starts.indexOf(card.title) < 0)
                        starts.push(card.title);
                });
                starts.forEach(function (start) {
                    select.children("option").first().after($("<option></option>").attr("value", "played|" + start).text("All decks with " + start + ": what they played"));
                });
            })});
    },

    /** year: only the decks of that year, the one before and the one after it */
    showPlayed: function (start, whenWanted, year) {
        var that = this;
        var ask = this.asks = (this.asks || 0) + 1;
        this.lists.text("Loading...");
        this.ui.comm.getPlayedCards(start, year, function (played) {
            if (ask === that.asks)
                whenWanted(function () { that.drawPlayed(start, played, whenWanted, year); });
        }, this.failing(function () { this.lists.text("These decks could not be loaded. Please try again."); }));
    },

    /** How many of those decks have each card, and which of them are in the deck here. */
    drawPlayed: function (start, played, whenWanted, year) {
        var that = this, box = $("<div class='deckPlayed'></div>");
        if (!year)
            this.span = played.from == null ? null : [played.from, played.to];
        if (this.span != null && this.span[1] - this.span[0] > 1) {
            var years = $("<select aria-label='Years'></select>").append($("<option value=''>All years</option>"));
            for (var y = this.span[1]; y >= this.span[0]; y--)
                years.append($("<option></option>").attr("value", y).text("Around " + y));
            years.val(year || "").change(function () { that.showPlayed(start, whenWanted, years.val()); });
            box.append($("<div class='deckCompareWith'></div>").append($("<span>Played</span>"), years));
        }
        if (!played.decks) {
            this.lists.empty().append(box.append($("<p class='deckNote'></p>").text(year ? "No deck with " + start + " is known from those years." : "No other deck with " + start + " is known here.")));
            return;
        }
        box.append($("<p class='deckNote'></p>").text((played.decks === 1 ? "1 deck" : played.decks + " decks") + " with " + start
            + (played.from == null ? "" : played.from === played.to ? ", " + played.from : ", " + played.from + " to " + played.to) + ", from the wiki, GEMP's events and the sample decks. The number is the share of them with at least one copy. Yellow: in your deck."));
        var have = {}, all = this.all = {}, list = $("<div class='deckPlayedList'></div>");
        this.ui.snapshotDeck().deck.forEach(function (card) {
            // The card's own title: some printings show another one
            var facts = (that.facts || {})[card.blueprintId.replace(/[*^~]+$/, "")];
            have[that.plainTitle(facts != null ? facts.title : card.title)] = true;
        });
        played.cards.forEach(function (card) {
            all[card.id] = {blueprintId: card.id, title: card.title, testingText: null, backSideTestingText: null, horizontal: card.horizontal};
            var mine = !!have[that.plainTitle(card.title)];
            list.append($("<div class='deckRow' data-in='deck'></div>").attr("data-compare", card.id).toggleClass("deckHas", mine).append($("<b></b>").text(Math.round(card.decks / played.decks * 100) + "%"),
                $("<span class='deckName'></span>").text(card.title), mine ? $("<small>in your deck</small>")
                    : $("<button type='button' data-do='more'>+</button>").attr({"aria-label": "Add one to the deck: " + card.title, title: "Add one to the deck: " + card.title})));
        });
        this.redraw = function () { that.drawPlayed(start, played, whenWanted, year); };
        this.lists.empty().append(box.append(list));
    },

    /** Titles without what tells versions of a card apart. */
    plainTitle: function (title) {
        return String(title || "").replace(/( \((V|AI|foil)\))+$/i, "").replace(/[\u2022<>]/g, "").trim().toLowerCase();
    },

    /** Three lists: what only this deck has, what only the other one has, and what both have. */
    compare: function () {
        this.redraw = this.compare;
        var theirs = this.shownDeck.theirs, now = this.ui.snapshotDeck(), all = this.all = {};
        $.each([theirs.outside, theirs.deck, now.outside, now.deck], function (i, cards) {
            $.each(cards, function (j, card) {
                if (all[card.blueprintId] == null || card.title)
                    all[card.blueprintId] = card;
            });
        });
        var found = DeckCompare.of(this.ids(now), this.ids(theirs));
        var title = function (id) { return all[id].title || id; };
        var list = function (heading, rows, what, label) {
            var box = $("<div></div>").append($("<h3></h3>").text(heading + ": " + DeckCompare.total(rows)));
            rows.sort(function (a, b) { return a.outside - b.outside || title(a.id).localeCompare(title(b.id)); }).forEach(function (row) {
                var line = $("<div class='deckRow'></div>").attr({"data-compare": row.id, "data-in": row.outside ? "outside" : "deck"}).append($("<b></b>").text(row.count),
                    $("<span class='deckName'></span>").text(title(row.id)));
                if (row.outside)
                    line.append($("<small>outside</small>"));
                if (what)
                    line.append($("<button type='button'></button>").attr({"data-do": what, "aria-label": label + title(row.id), title: label + title(row.id)}).text(what === "more" ? "+" : "\u2212"));
                box.append(line);
            });
            if (!rows.length)
                box.append($("<p class='deckNote'>None</p>"));
            return box;
        };
        this.lists.empty().append(list(this.shownDeck.mine, found.mine, "less", "Take out one: "), list(this.shownDeck.theirName, found.theirs, "more", "Add one to the deck: "), list("In both", found.both));
    },

    clicked: function (target) {
        var row = target.closest("[data-compare]"), id = row.attr("data-compare"), what = target.attr("data-do");
        if (id == null || what == null)
            return true;
        var ui = this.ui, card = this.all[id], outside = row.attr("data-in") === "outside", at = $("[data-do]", this.lists).index(target);
        if (what === "more")
            (outside ? ui.addCardToOutsideDeckAndLayout : ui.addCardToDeckAndLayout).call(ui, id, card.testingText, card.backSideTestingText, card.horizontal, card.title);
        else {
            var found = this.copies(outside ? ".cardOutsideDeck" : ".cardInDeck", id);
            if (found.length)
                ui.removeCardFromDeckOrOutsideDeck(found.last());
        }
        ui.countCopiesLeft();
        this.redraw();
        // The keyboard goes on with the button that took the place of the one pressed
        var buttons = $("[data-do]", this.lists);
        if (buttons.length)
            buttons.eq(Math.min(at, buttons.length - 1)).focus();
        return false;
    }
});

if (typeof module !== "undefined") {
    module.exports = DeckCompare;
    module.exports.DeckFile = DeckFile;
}
