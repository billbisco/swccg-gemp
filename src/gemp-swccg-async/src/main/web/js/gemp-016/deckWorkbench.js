/*
 * The deck builder's other layouts, its numbers and its test hand (swccg-guild/work#1794, #1795).
 *
 * Classic is the deck builder as it always was, and stays the layout a player gets without choosing. In Classic this
 * file adds the layout menu to the buttons and nothing else. A new layout is one more entry in DeckLayouts.LIST.
 *
 * DeckNumbers holds the sums and knows no page, so node tests run it. DeckWorkbench shows them beside the deck.
 * The deck itself stays where it was: the cards on the page, changed only through the deck builder's own functions.
 */
var DeckNumbers = {
    HAND: 8,
    ORDER: ["OBJECTIVE", "LOCATION", "CHARACTER", "STARSHIP", "VEHICLE", "WEAPON", "DEVICE", "EFFECT", "EPIC_EVENT", "ADMIRALS_ORDER",
        "INTERRUPT", "JEDI_TEST", "PODRACER", "CREATURE", "MISSION", "DEFENSIVE_SHIELD", "GAME_AID"],
    NAMES: {OBJECTIVE: "Objective", LOCATION: "Locations", CHARACTER: "Characters", STARSHIP: "Starships", VEHICLE: "Vehicles", WEAPON: "Weapons",
        DEVICE: "Devices", EFFECT: "Effects", EPIC_EVENT: "Epic Events", ADMIRALS_ORDER: "Admiral's Orders", INTERRUPT: "Interrupts", JEDI_TEST: "Jedi Tests",
        PODRACER: "Podracers", CREATURE: "Creatures", MISSION: "Missions", DEFENSIVE_SHIELD: "Defensive Shields", GAME_AID: "Game Aids"},

    /** 1_128*, 1_128^ and 1_128~ are the same card as 1_128. */
    bare: function (id) {
        return String(id).replace(/[*^~]+$/, "");
    },

    /** [{id, count}] in the order the ids first appear. */
    count: function (ids) {
        var at = {}, rows = [];
        ids.forEach(function (id) {
            if (at[id] == null) {
                at[id] = rows.length;
                rows.push({id: id, count: 0});
            }
            rows[at[id]].count++;
        });
        return rows;
    },

    rank: function (category) {
        var i = this.ORDER.indexOf(category);
        return i < 0 ? this.ORDER.length : i;
    },

    /** The cards that surely start on the table: the Objective, the Starting Effect and the first Starting Interrupt. */
    startOf: function (rows, factsOf) {
        var start = {}, interrupt = false;
        rows.forEach(function (row) {
            var f = factsOf(row.id);
            if (f == null)
                return;
            var starting = /STARTING/.test(f.subtype || "");
            if (f.category === "OBJECTIVE" || (f.category === "EFFECT" && starting))
                start[row.id] = true;
            else if (f.category === "INTERRUPT" && starting && !interrupt)
                interrupt = start[row.id] = true;
        });
        return start;
    },

    /** One id for each copy that is drawn from: a card that starts on the table leaves one copy fewer. */
    drawPile: function (rows, start) {
        var pile = [];
        rows.forEach(function (row) {
            for (var i = start[row.id] ? 1 : 0; i < row.count; i++)
                pile.push(row.id);
        });
        return pile;
    },

    /** The chance that at least one of the wanted cards is among the first cards drawn. */
    odds: function (size, wanted, drawn) {
        if (wanted <= 0 || size <= 0)
            return 0;
        var none = 1;
        for (var i = 0; i < Math.min(drawn, size); i++)
            none *= Math.max(0, size - wanted - i) / (size - i);
        return 1 - none;
    },

    of: function (rows, factsOf, start, dark) {
        var n = {drawn: [], unknown: 0, low: 0, high: 0, spread: [0, 0, 0, 0, 0, 0, 0, 0], types: {}, cost: [0, 0, 0, 0, 0, 0, 0, 0, 0], locations: 0, mine: 0, theirs: 0, known: 0, pileTypes: {}};
        rows.forEach(function (row) {
            var f = factsOf(row.id);
            if (f == null) {
                n.unknown += row.count;
                return;
            }
            n.types[f.category] = (n.types[f.category] || 0) + row.count;
            if (f.deploy != null)
                n.cost[Math.max(0, Math.min(8, Math.floor(f.deploy)))] += row.count;
            if (f.category === "LOCATION") {
                n.locations += row.count;
                n.mine += row.count * (dark ? f.darkIcons : f.lightIcons);
                n.theirs += row.count * (dark ? f.lightIcons : f.darkIcons);
            }
        });
        n.drawn = this.drawPile(rows, start);
        n.drawn.forEach(function (id) {
            var f = factsOf(id);
            if (f == null)
                return;
            var destiny = f.destiny || 0;
            n.known++;
            n.low += destiny;
            n.high += f.destiny2 != null ? f.destiny2 : destiny;
            n.spread[Math.max(0, Math.min(7, Math.floor(destiny)))]++;
            n.pileTypes[f.category] = (n.pileTypes[f.category] || 0) + 1;
        });
        n.average = n.known ? n.low / n.known : 0;
        n.average2 = n.known ? n.high / n.known : 0;
        n.atLeast = function (value) {
            return n.known ? n.spread.slice(value).reduce(function (a, b) { return a + b; }, 0) / n.known : 0;
        };
        return n;
    },

    /** A new order, every order as likely as any other. */
    shuffle: function (pile, random) {
        pile = pile.slice();
        for (var i = pile.length - 1; i > 0; i--) {
            var j = Math.floor((random || Math.random)() * (i + 1)), card = pile[i];
            pile[i] = pile[j];
            pile[j] = card;
        }
        return pile;
    }
};

var DeckLayouts = {
    KEY: "gemp-deckbuilder-layout",
    LIST: [
        {id: "classic", name: "Classic"},
        {id: "pictures", name: "Pictures and numbers"},
        {id: "list", name: "List and numbers"}
    ],

    /** ?layout= in the address, then what the player chose last; on a phone the list, elsewhere Classic. */
    chosen: function (search, saved, phone) {
        var asked = (/[?&]layout=([a-z]+)/.exec(search || "") || [])[1];
        var known = this.LIST.map(function (layout) { return layout.id; });
        if (known.indexOf(asked) >= 0)
            return asked;
        return known.indexOf(saved) >= 0 ? saved : phone ? "list" : "classic";
    }
};

var DeckWorkbench = typeof Class === "undefined" ? null : Class.extend({
    SIDE: 310,

    init: function (ui) {
        this.ui = ui;
        this.facts = {};
        this.asked = {};
        this.start = {};
        this.startChosen = false;
        this.pile = null;
        this.hand = [];
        this.destinies = [];
        this.phone = $("body").hasClass("deckPhone");
        this.view = window.deckLayout || "classic";
        this.tab = "deck";
        this.build();
    },

    build: function () {
        var that = this;
        this.menu = $("<select id='deckLayout' title='Layout of the deck builder' aria-label='Layout'></select>");
        $.each(DeckLayouts.LIST, function (i, layout) {
            that.menu.append($("<option></option>").attr("value", layout.id).text(layout.name));
        });
        this.menu.val(this.view).change(function () { that.show(that.menu.val()); });
        this.ui.manageDecksDiv.append(this.menu);

        this.list = $("<div id='deckList'></div>");
        this.ui.deckDiv.append(this.list);
        this.side = $("<div id='deckNumbers'></div>");
        this.handBox = $("<div id='testHand'></div>");
        this.sums = $("<div></div>");
        this.side.append($("<h3>Test hand</h3>"), this.handButtons(), this.handNote = $("<p class='deckNote' role='status'></p>"), this.handBox, this.sums);
        $("body").append(this.side);
        this.handGroup = new NormalCardGroup(this.handBox, function () { return true; });
        this.handGroup.maxCardHeight = 200;

        // Beside the numbers the pictures stand by type and title, also those added last. The order in the deck stays.
        var cardsOf = this.ui.deckGroup.getCardElems;
        this.ui.deckGroup.getCardElems = function () {
            var cards = cardsOf.call(this);
            return that.view === "classic" ? cards : that.byType(cards);
        };

        if (this.phone) {
            this.tabs = $("<div id='deckTabs'></div>");
            $.each([["deck", "Deck"], ["cards", "Cards"], ["numbers", "Test hand"]], function (i, tab) {
                that.tabs.append($("<button type='button'></button>").attr("data-tab", tab[0]).text(tab[1]).click(function () {
                    that.tab = tab[0];
                    that.ui.layoutUI(true);
                }));
            });
            $("body").append(this.tabs);
        }
        this.list.click(function (event) { that.listClicked($(event.target)); });
        this.sums.change(function (event) {
            var id = $(event.target).attr("data-start");
            if (id != null)
                that.setStart(id, event.target.checked);
        });
    },

    handButtons: function () {
        var that = this;
        var buttons = $("<div class='deckButtons'></div>");
        var button = function (text, title, run) {
            buttons.append($("<button type='button'></button>").text(text).attr("title", title).click(run));
        };
        button("Opening hand", "Shuffle and draw 8 cards", function () { that.deal(DeckNumbers.HAND); });
        button("Draw 1", "Draw the next card", function () { that.draw(1); });
        button("Draw 3", "Draw the next three cards", function () { that.draw(3); });
        button("Draw destiny", "Turn over the next card for its destiny", function () { that.drawDestiny(); });
        return buttons;
    },

    show: function (view) {
        try {
            window.localStorage.setItem(DeckLayouts.KEY, view);
        } catch (e) { /* storage not available: the choice holds for this visit */ }
        if (window.deckPhoneScreen && (view === "classic") === this.phone) {
            // On a phone Classic is another page setup
            if (!this.ui.okToReplaceDeck()) {
                this.menu.val(this.view);
                return;
            }
            this.ui._unsavedChanges = false;
            window.location.reload();
            return;
        }
        this.view = view;
        this.ui.layoutUI(true);
    },

    /** The room the numbers take beside the deck. */
    sideWidth: function (deckWidth) {
        return !this.phone && this.view !== "classic" ? Math.min(this.SIDE, Math.floor(deckWidth * 0.45)) : 0;
    },

    /** On a phone the cards found get at least half of the page; the filters scroll. */
    filtersHeight: function (height, pageHeight) {
        return this.phone ? Math.min(height, Math.round((pageHeight - 40) * 0.48)) : height;
    },

    toolbarHeight: function (height) {
        return this.phone ? this.ui.manageDecksDiv.css({height: "auto"}).outerHeight() : height;
    },

    /** Called at the end of the page's layout with the place of the deck and of the cards outside it. */
    place: function (left, top, width, height) {
        var list = this.view === "list";
        this.menu.toggleClass("classic", this.view === "classic");
        this.ui.drawDeckDiv.add(this.ui.outsideDeckDiv).add(this.ui.drawDeckLabelDiv).add(this.ui.outsideDeckLabelDiv).css({display: list ? "none" : ""});
        this.list.css({display: list ? "" : "none", left: left, top: top, width: width, height: height});

        var deck = this.ui.deckDiv.offset(), side = this.sideWidth(this.ui.deckDiv.width()), shown = side > 0;
        if (this.phone) {
            shown = this.tab === "numbers";
            this.side.css({left: 0, top: 0, width: "auto", right: 0, height: "auto"});
            this.ui.deckDiv.css({visibility: this.tab === "deck" ? "" : "hidden"});
            this.ui.collectionDiv.css({visibility: this.tab === "cards" ? "" : "hidden"});
            var tab = this.tab;
            this.tabs.children().each(function () { $(this).attr("aria-pressed", $(this).attr("data-tab") === tab); });
        } else {
            this.side.css({left: deck.left + left + width + 8, top: deck.top + top, width: side - 2, height: this.ui.deckDiv.height() - top - 4});
        }
        this.side.css({display: shown ? "" : "none"});
        this.shown = shown;
        this.layoutHand();
        this.refresh();
    },

    /** The deck changed. Several changes in a row (a deck being opened) are drawn once. */
    changed: function () {
        var that = this;
        clearTimeout(this.waiting);
        this.waiting = setTimeout(function () {
            that.forgetHand();
            that.refresh();
        }, 60);
    },

    opened: function () {
        this.start = {};
        this.startChosen = false;
        this.changed();
    },

    factsOf: function (id) {
        return this.facts[DeckNumbers.bare(id)];
    },

    refresh: function () {
        var that = this;
        if (this.view === "classic")
            return;
        var deck = this.ui.snapshotDeck();
        var id = function (card) { return card.blueprintId; };
        this.rows = DeckNumbers.count(deck.deck.map(id));
        this.outside = DeckNumbers.count(deck.outside.map(id));
        this.titles = {};
        $(".card", this.ui.drawDeckDiv).add($(".card", this.ui.outsideDeckDiv)).each(function () {
            var card = $(this).data("card");
            that.titles[card.blueprintId] = that.titles[card.blueprintId] || card;
        });
        var missing = Object.keys(this.titles).map(DeckNumbers.bare).filter(function (bare, i, all) {
            return !that.asked[bare] && all.indexOf(bare) === i;
        });
        if (missing.length > 0)
            this.ask(missing);
        if (!this.startChosen)
            this.start = DeckNumbers.startOf(this.rows, function (card) { return that.factsOf(card); });
        if (this.phone)
            this.tabs.children("[data-tab=deck]").text("Deck: " + this.total(this.rows));
        if (this.view === "list")
            this.drawList();
        if (this.shown)
            this.drawSums();
        if (this.pile == null)
            this.handNote.text(this.rows.length ? "Shuffle the deck and see what you open with." : "Add cards or open a deck first.");
    },

    ask: function (ids) {
        var that = this;
        ids.forEach(function (id) { that.asked[id] = true; });
        for (var i = 0; i < ids.length; i += 100)
            (function (some) {
                $.ajax({type: "GET", url: GEMP_SERVER + "/cardFacts", data: {ids: some.join(","), v: 2}, dataType: "json", cache: true, success: function (facts) {
                    $.extend(that.facts, facts);
                    that.refresh();
                    if (that.view === "pictures")
                        that.ui.layoutDeck();
                }, error: function () {
                    some.forEach(function (id) { delete that.asked[id]; });
                }});
            })(ids.slice(i, i + 100));
    },

    title: function (id) {
        var facts = this.factsOf(id), card = this.titles[id];
        return (card != null && card.cardTitle) || (facts != null && facts.title) || id;
    },

    /** The title; pointing at it shows the card, as in the game's log. */
    name: function (id) {
        var card = this.titles[id] || {};
        return $("<span class='cardHint deckName'></span>").attr({value: id, "data-horizontal": card.blueprintHorizontal != null ? !!card.blueprintHorizontal : card.horizontal === true || card.horizontal === "true"}).text(this.title(id));
    },

    byType: function (cards) {
        var that = this;
        return cards.map(function (elem, i) {
            var card = elem.data("card"), f = that.factsOf(card.blueprintId);
            return {elem: elem, rank: DeckNumbers.rank(f == null ? "" : f.category), title: card.cardTitle || (f != null && f.title) || "", at: i};
        }).sort(function (a, b) {
            return a.rank - b.rank || a.title.localeCompare(b.title) || a.at - b.at;
        }).map(function (card) {
            return card.elem;
        });
    },

    destiny: function (id) {
        var f = this.factsOf(id);
        return f == null || f.destiny == null ? "–" : f.destiny2 != null ? f.destiny + "/" + f.destiny2 : String(f.destiny);
    },

    groups: function (rows) {
        var that = this, groups = {};
        rows.forEach(function (row) {
            var f = that.factsOf(row.id), category = f == null ? "" : f.category;
            (groups[category] = groups[category] || []).push(row);
        });
        return Object.keys(groups).sort(function (a, b) { return DeckNumbers.rank(a) - DeckNumbers.rank(b); }).map(function (category) {
            return {name: DeckNumbers.NAMES[category] || "Other cards", rows: groups[category].sort(function (a, b) { return that.title(a.id).localeCompare(that.title(b.id)); })};
        });
    },

    total: function (rows) {
        return rows.reduce(function (sum, row) { return sum + row.count; }, 0);
    },

    drawList: function () {
        var that = this, columns = $("<div class='deckColumns'></div>"), scroll = this.list.scrollTop();
        var adding = this.ui.selectionFunc === this.ui.addCardToOutsideDeckAndLayout;
        var bar = $("<div class='deckButtons'></div>").append($("<span></span>").text(this.total(this.rows) + " in the deck, " + this.total(this.outside) + " outside. New cards go: "));
        $.each([["deck", "in the deck", !adding], ["outside", "outside the deck", adding]], function (i, zone) {
            bar.append($("<button type='button'></button>").attr({"data-zone": zone[0], "aria-pressed": zone[2]}).text(zone[1]));
        });
        var group = function (name, rows, zone) {
            var box = $("<div class='deckGroup'></div>").append($("<h3></h3>").text(name + " " + that.total(rows)));
            rows.forEach(function (row) {
                var line = $("<div class='deckRow'></div>").attr({"data-id": row.id, "data-in": zone}).append($("<b></b>").text(row.count), that.name(row.id));
                if (that.start[row.id] && zone === "deck")
                    line.append($("<span class='deckStar' title='Starts on the table'>&#9733;</span>"));
                box.append(line.append(
                    $("<span class='deckDestiny' title='Destiny'></span>").text(that.destiny(row.id)),
                    $("<button type='button' data-do='less'>&minus;</button>").attr("aria-label", "Remove one " + that.title(row.id)),
                    $("<button type='button' data-do='more'>+</button>").attr("aria-label", "Add one " + that.title(row.id))));
            });
            columns.append(box);
        };
        this.groups(this.rows).forEach(function (g) { group(g.name, g.rows, "deck"); });
        if (this.outside.length)
            group("Outside the deck", this.outside, "outside");
        this.list.empty().append(bar, columns).scrollTop(scroll);
    },

    listClicked: function (target) {
        var ui = this.ui, zone = target.attr("data-zone");
        if (zone != null) {
            ui.selectionFunc = zone === "outside" ? ui.addCardToOutsideDeckAndLayout : ui.addCardToDeckAndLayout;
            this.drawList();
            return;
        }
        var row = target.closest(".deckRow"), id = row.attr("data-id");
        if (id == null)
            return;
        var outside = row.attr("data-in") === "outside", card = this.titles[id], what = target.attr("data-do");
        if (what === "more")
            (outside ? ui.addCardToOutsideDeckAndLayout : ui.addCardToDeckAndLayout).call(ui, id, card.testingText, card.backSideTestingText, card.blueprintHorizontal != null ? card.blueprintHorizontal : card.horizontal, card.cardTitle);
        else if (what === "less") {
            var found = $(outside ? ".cardOutsideDeck" : ".cardInDeck").filter(function () { return $(this).data("card").blueprintId === id; }).last();
            if (found.length)
                ui.removeCardFromDeckOrOutsideDeck(found);
        } else if (target.hasClass("deckName")) {
            if (ui.showCardDetails)
                ui.showCardDetails(card);
            else
                ui.cardInfoDialog.showCard(card);
        }
    },

    setStart: function (id, on) {
        this.startChosen = true;
        if (on)
            this.start[id] = true;
        else
            delete this.start[id];
        this.forgetHand();
        this.refresh();
    },

    isDark: function () {
        var light = 0, dark = 0;
        for (var id in this.titles) {
            var side = (this.factsOf(id) || {}).side;
            if (side === "LIGHT") light++;
            if (side === "DARK") dark++;
        }
        return dark > light;
    },

    drawSums: function () {
        var that = this, n = DeckNumbers.of(this.rows, function (id) { return that.factsOf(id); }, this.start, this.isDark());
        var percent = function (x) { return Math.round(x * 100) + "%"; };
        var line = function (name, value) { return $("<div class='deckLine'></div>").append($("<span></span>").text(name), $("<b></b>").text(value)); };
        var bars = function (values, last) {
            var most = Math.max.apply(null, values.concat([1])), box = $("<div class='deckBars'></div>");
            values.forEach(function (value, i) {
                box.append($("<div></div>").append($("<span></span>").text(value || ""), $("<i></i>").css({height: Math.round(value / most * 56) + "px"}), $("<span></span>").text(i === values.length - 1 ? last : i)));
            });
            return box;
        };
        var open = this.sums.find("details").attr("open") != null, out = this.sums.empty();
        if (!this.rows.length)
            return;
        var size = n.drawn.length;
        out.append($("<h3>In an opening hand of 8</h3>"));
        var copies = $("<p class='deckNote'></p>").text([1, 2, 3, 4].map(function (k) { return percent(DeckNumbers.odds(size, k, DeckNumbers.HAND)) + (k === 1 ? " with 1 copy" : " with " + k); }).join(", "));
        out.append(copies);
        ["CHARACTER", "LOCATION", "INTERRUPT", "STARSHIP"].forEach(function (type) {
            if (n.pileTypes[type])
                out.append(line("At least one of " + n.pileTypes[type] + " " + DeckNumbers.NAMES[type].toLowerCase(), percent(DeckNumbers.odds(size, n.pileTypes[type], DeckNumbers.HAND))));
        });
        out.append($("<h3>Destiny</h3>"), line("Average of the " + size + " cards you draw from", n.average.toFixed(2) + (n.average2 !== n.average ? " to " + Math.max(n.average, n.average2).toFixed(2) : "")),
            bars(n.spread, "7+"), line("Next draw is 4 or more", percent(n.atLeast(4))), line("Next draw is 5 or more", percent(n.atLeast(5))));
        out.append($("<h3>Force icons on your locations</h3>"), line("For you", n.mine), line("For your opponent", n.theirs));
        out.append($("<h3>Cards by type</h3>"));
        DeckNumbers.ORDER.forEach(function (type) {
            if (n.types[type])
                out.append(line(DeckNumbers.NAMES[type], n.types[type]));
        });
        out.append($("<h3>Deploy cost</h3>"), $("<p class='deckNote'>Characters, starships and vehicles</p>"), bars(n.cost, "8+"));
        if (n.unknown)
            out.append($("<p class='deckNote'></p>").text(n.unknown + " cards are left out: GEMP sent no data for them."));

        var starts = $("<details></details>").append($("<summary></summary>").text("Starts on the table: " + (Object.keys(this.start).map(function (id) { return that.title(id); }).join(", ") || "nothing chosen")));
        if (open)
            starts.attr("open", "open");
        starts.append($("<p class='deckNote'>Ticked cards are left out of the test hand and the odds. Tick your starting location and what your Starting Interrupt brings.</p>"));
        this.groups(this.rows.filter(function (row) {
            return /^(OBJECTIVE|LOCATION|EFFECT|INTERRUPT|EPIC_EVENT|JEDI_TEST)$/.test((that.factsOf(row.id) || {}).category || "");
        })).forEach(function (g) {
            g.rows.forEach(function (row) {
                starts.append($("<label></label>").append($("<input type='checkbox'>").attr("data-start", row.id).prop("checked", !!that.start[row.id]), document.createTextNode(" " + that.title(row.id))));
            });
        });
        out.prepend(starts);
    },

    /* The test hand */
    forgetHand: function () {
        this.pile = null;
        this.hand = [];
        this.destinies = [];
        this.handBox.empty().css({height: 0});
    },

    deal: function (cards) {
        this.forgetHand();
        this.pile = DeckNumbers.shuffle(DeckNumbers.drawPile(this.rows || [], this.start));
        this.draw(cards);
    },

    draw: function (cards) {
        if (this.pile == null)
            this.pile = DeckNumbers.shuffle(DeckNumbers.drawPile(this.rows || [], this.start));
        for (; cards > 0 && this.pile.length > 0; cards--) {
            var id = this.pile.shift(), known = this.titles[id] || {};
            this.hand.push(id);
            var card = new Card(id, known.testingText, known.backSideTestingText, known.blueprintHorizontal != null ? known.blueprintHorizontal : known.horizontal, "testHand", "testHand" + this.hand.length, "player");
            var div = Card.CreateCardDiv(card.imageUrl, card.testingText, null, card.isFoil(), false, false, card.incomplete);
            div.data("card", card);
            this.handBox.append(div);
        }
        this.layoutHand();
        this.tellHand();
    },

    drawDestiny: function () {
        if (this.pile == null)
            this.deal(DeckNumbers.HAND);
        if (this.pile.length > 0)
            this.destinies.push(this.pile.shift());
        this.tellHand();
    },

    tellHand: function () {
        var that = this;
        this.handNote.empty().text(this.hand.length + " drawn, " + this.pile.length + " left to draw from.");
        if (this.destinies.length > 0)
            this.handNote.append($("<br>"), document.createTextNode("Destiny " + this.destinies.map(function (id) { return that.destiny(id); }).join(", ") + ". Last: "), this.name(this.destinies[this.destinies.length - 1]));
    },

    layoutHand: function () {
        if (!this.shown || this.hand.length === 0)
            return;
        // Four cards in a row; the box then closes up to the lowest card
        var width = this.side.width(), rows = Math.ceil(this.hand.length / 4), bottom = 0;
        this.handGroup.maxCardHeight = Math.floor((width - 44) / 4 * 1.4);
        this.handGroup.setBounds(0, 0, width, rows * (this.handGroup.maxCardHeight + 16) + 30);
        this.handBox.children(".card").each(function () {
            bottom = Math.max(bottom, $(this).position().top + $(this).height());
        });
        this.handBox.css({width: width, height: bottom + 6});
    }
});

if (typeof module !== "undefined")
    module.exports = {numbers: DeckNumbers, layouts: DeckLayouts};
