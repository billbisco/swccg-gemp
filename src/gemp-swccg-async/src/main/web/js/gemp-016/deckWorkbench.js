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
            n.low += Math.min(destiny, f.destiny2 != null ? f.destiny2 : destiny);
            n.high += Math.max(destiny, f.destiny2 != null ? f.destiny2 : destiny);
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
        {id: "classic", name: "Classic+"},
        {id: "pictures", name: "Pictures and numbers"},
        {id: "list", name: "List and numbers"},
        {id: "art", name: "Art"}
    ],

    /** ?layout= in the address, then what the player chose last; on a phone the list, elsewhere Classic. */
    chosen: function (search, saved, phone) {
        var asked = (/[?&]layout=([a-z]+)/.exec(search || "") || [])[1];
        var known = this.LIST.map(function (layout) { return layout.id; });
        if (known.indexOf(asked) >= 0)
            return asked;
        return known.indexOf(saved) >= 0 ? saved : phone ? "list" : "classic";
    },

    /** Whether this is a window of a computer that has no room for the deck beside the cards. */
    narrow: function () {
        return !window.deckPhoneScreen && window.innerWidth > 0 && window.innerWidth < 700 && !window.matchMedia("(pointer: coarse)").matches;
    }
};

var DeckWorkbench = typeof Class === "undefined" ? null : Class.extend({
    SIDE: 310,
    SAVED: "gemp-deckbuilder-was-saved",

    init: function (ui) {
        this.ui = ui;
        this.facts = {};
        this.asked = {};
        this.pending = 0;
        this.failed = 0;
        this.whenKnown = null;
        this.start = {};
        this.startChosen = false;
        this.pile = null;
        this.hand = [];
        this.destinies = [];
        this.phone = $("body").hasClass("deckPhone");
        this.touch = $("body").hasClass("deckTouch");
        // The editor over a form of the hall has no Maybe pile
        this.extras = ui.extras || {chosen: function () { return false; }, cards: function () { return $(); }, tell: function () { }};
        this.view = window.deckLayout || "classic";
        this.tab = "cards";   // an empty deck begins with finding cards; a deck that is opened shows itself
        this.build();
    },

    build: function () {
        var that = this;
        this.menu = $("<select id='deckLayout' title='Layout of the deck builder' aria-label='Layout'></select>");
        $.each(DeckLayouts.LIST, function (i, layout) {
            that.menu.append($("<option></option>").attr("value", layout.id).text(layout.name));
        });
        if (window.deckNarrow)
            this.menu.children("[value=classic]").remove();
        this.menu.val(this.view).change(function () { that.show(that.menu.val()); });
        // With what it changes, at the top beside the choice of the cards
        if (this.touch)
            this.ui.manageDecksDiv.append(this.menu);
        else
            this.placeMenu();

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
                    that.open(tab[0]);
                }));
            });
            $("body").append(this.tabs);
        }
        // The buttons say what they do: a finger gets no tooltip, and Art shows the words too
        var words = {"New deck": "New", "Save deck": "Save", "Undo": "Undo", "Find in this deck": "Find", "Maybe pile: cards you may want, beside the deck": "Maybe", "Notes, earlier versions and compare": "Notes", "Redo": "Redo", "Rename deck": "Rename", "Copy deck to new": "Copy", "Deck list": "My decks", "Sample decks": "Samples",
            "Import Deck": "Import", "Export deck": "Export", "Validate Deck": "Check", "Add Light Shields": "Light shields", "Add Dark Shields": "Dark shields", "Defensive Shields of a day": "Shields by day"};
        this.ui.manageDecksDiv.children("button").each(function () {
            $(this).attr("data-word", words[$(this).attr("title")] || null);
        });
        if (!this.touch && this.ui._joinFix == null)
            this.buildWords();
        if (this.touch)
            // The links below the page have no place of their own in a narrow window
            this.ui.manageDecksDiv.append(window.deckNarrow ? $(".page-hall-links") : $("<a id='deckHall' href='hall.html#game-hall'>Game Hall</a>"));
        if (window.DeckArt && this.ui._joinFix == null)
            this.art = new DeckArt(this);
        else
            this.menu.children("[value=art]").remove();
        // The page closes a card on any click, also on the one that opened it: these clicks end here
        this.list.click(function (event) {
            if ($(event.target).hasClass("deckName")) {
                var row = $(event.target).closest(".deckRow"), id = row.attr("data-id");
                that.showCard(row.attr("data-in") === "maybe" ? that.ui.extras.copies(".cardInMaybe", id).data("card") : that.titles[id]);
                return false;
            }
            that.listClicked($(event.target));
        });
        this.list.add(this.side).bind("contextmenu", function (event) {
            var name = $(event.target).closest(".deckName"), card = name.length ? that.titles[name.attr("value")] : null;
            if (card == null)
                return true;
            that.showCard(card);
            return false;
        });
        this.side.click(function (event) {
            var card = $(event.target).closest(".card").data("card"), name = $(event.target).closest(".deckName");
            if (card == null && name.length)
                card = that.titles[name.attr("value")];
            if (card == null)
                return true;
            that.showCard(card);
            return false;
        });
        this.sums.change(function (event) {
            var id = $(event.target).attr("data-start");
            if (id != null)
                that.setStart(id, event.target.checked);
        });
    },

    /** On a phone: the part of the page that is shown. */
    open: function (tab) {
        this.tab = tab;
        this.ui.layoutUI(true);
    },

    /** The small buttons of Classic+: in groups, each with its name as soon as it is pointed at, or all names at once. */
    buildWords: function () {
        var that = this, bar = this.ui.manageDecksDiv, saved = null;
        ["Undo", "Rename deck", "Deck list", "Validate Deck", "Add Light Shields", "Maybe pile: cards you may want, beside the deck"].forEach(function (title) {
            bar.children("button").filter(function () { return this.title === title; }).addClass("deckGroup");
        });
        var tip = $("<div id='deckTip' aria-hidden='true'></div>").hide().appendTo("body");
        bar.on("mouseenter focusin", "> button[data-word]", function () {
            if (!$(this).parent().is("#manageDecks") || $("body").is(".deckWords, .deckArt"))
                return;
            var at = this.getBoundingClientRect();
            tip.text($(this).attr("data-tip") || $(this).attr("title") || $(this).attr("data-word")).css({left: Math.max(2, at.left), top: at.bottom + 3}).show();
        }).on("mouseleave focusout click", "> button", function () { tip.hide(); });
        this.wordsBut = $("<button type='button' id='deckWordsBut' title='Show the names of the buttons' aria-pressed='false'>Aa</button>").click(function () {
            that.showWords(!$("body").hasClass("deckWords"), true);
        });
        bar.children("button").last().after(this.wordsBut);
        try {
            saved = window.localStorage.getItem("gemp-deckbuilder-words");
        } catch (e) { /* storage not available */ }
        this.showWords(saved === "yes");
    },

    showWords: function (on, chosen) {
        $("body").toggleClass("deckWords", on);
        this.wordsBut.attr("aria-pressed", String(on));
        if (!chosen)
            return;
        $("#deckTip").hide();
        try {
            window.localStorage.setItem("gemp-deckbuilder-words", on ? "yes" : "no");
        } catch (e) { /* storage not available: it holds for this visit */ }
        this.ui.layoutUI(true);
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
        // The player's choice now counts, no longer the one in the address
        if (/[?&]layout=/.test(window.location.search))
            window.history.replaceState(null, "", window.location.pathname + window.location.search.replace(/([?&])layout=[^&]*&?/, "$1").replace(/[?&]$/, ""));
        if (window.deckPhoneScreen && (view === "classic") === this.phone) {
            // On a phone Classic is another page setup
            this.loadAgain();
            return;
        }
        this.view = view;
        if (this.art != null)
            this.art.show(view === "art");
        this.ui.layoutUI(true);
    },

    /** The page loads again and puts the deck back, as after signing in again. */
    loadAgain: function () {
        try {
            window.sessionStorage.setItem(this.SAVED, this.ui._unsavedChanges ? "no" : "yes");
        } catch (e) { /* storage not available */ }
        window.swccgDeckBuilderBeforeSessionRestore();
        window.location.reload();
    },

    /** The window became narrow or wide while the page was open: the player is offered the layout for it. */
    offerOther: function () {
        var that = this, narrow = DeckLayouts.narrow();
        var other = !window.deckPhoneScreen && !window.deckTablet && this.ui._joinFix == null && window.deckNarrow != null && narrow !== window.deckNarrow;
        if (other && this.offer == null)
            this.offer = $("<div id='deckOffer' role='status'></div>").append(
                $("<button type='button'></button>").text(narrow ? "Show the deck and the cards one at a time, for this narrow window" : "Show the deck beside the cards again").click(function () { that.loadAgain(); })).appendTo("body");
        else if (!other && this.offer != null) {
            this.offer.remove();
            this.offer = null;
        }
    },

    /** After the page loaded again for another layout: true when the deck it put back had no unsaved changes. */
    wasSaved: function () {
        try {
            var saved = window.sessionStorage.getItem(this.SAVED) === "yes";
            window.sessionStorage.removeItem(this.SAVED);
            return saved;
        } catch (e) {
            return false;
        }
    },

    /** The card in full: its details where the page has them, else its picture. */
    showCard: function (card) {
        if (this.ui.showCardDetails) {
            this.ui.showCardDetails(card);
            return;
        }
        if (!this.phone) {
            this.ui.cardInfoDialog.showCard(card);
            return;
        }
        var view = $("<button type='button' id='deckCardView' aria-label='Close'></button>").append($("<img alt=''>").attr("src", card.imageUrl));
        $("body").append(view.click(function () {
            view.remove();
            return false;
        }));
    },

    /** The deck's part of the page has a least width: on a narrow page the search lies over the rest of it. */
    seenWidth: function (deckWidth) {
        var search = !this.phone && this.ui.collectionDiv.is(":visible") ? this.ui.collectionDiv.offset().left - this.ui.deckDiv.offset().left : 0;
        return search > 0 ? Math.min(deckWidth, search - 6) : deckWidth;
    },

    /** The room the numbers take beside the deck; none when the player made the deck too narrow for both. */
    sideWidth: function (deckWidth) {
        var seen = this.seenWidth(deckWidth);
        return !this.phone && this.view !== "classic" && !(this.inArt() && !this.art.numbers) && seen >= 440 ? Math.min(this.SIDE, Math.floor(seen * 0.45)) : 0;
    },

    inArt: function () {
        return this.view === "art" && this.art != null;
    },

    /** On a touch screen the cards found get at least half of the page; the filters scroll. */
    filtersHeight: function (height, pageHeight) {
        return this.touch ? Math.min(height, Math.round((pageHeight - 40) * 0.48)) : height;
    },

    toolbarHeight: function (height) {
        if (this.phone && this.inArt())
            return 0;   // its buttons are behind "Menu"
        // the bar of the editor over a form gets lines while the page is open: the deck below it moves down
        if (this.touch && !this.watch && window.ResizeObserver) {
            var ui = this.ui, bar = ui.manageDecksDiv, seen = null;
            this.watch = new ResizeObserver(function () {
                var now = bar.outerHeight();
                if (seen != null && now !== seen)
                    ui.layoutUI(true);
                seen = now;
            });
            this.watch.observe(bar[0]);
        }
        return this.touch || this.inArt() || $("body").hasClass("deckWords") ? this.ui.manageDecksDiv.css({height: "auto"}).outerHeight() : height;
    },

    /** At the top on the right: in the line of "Find in this deck", or in Art, which hides that line, beside the choice of the cards. */
    placeMenu: function () {
        var find = this.ui.findInDeck, line = !this.inArt() && find != null ? find.bar : this.ui.manageDecksDiv;
        if (!this.touch && !$.contains(line[0], this.menu[0]))
            line === this.ui.manageDecksDiv ? $("#collectionSelect").after(this.menu) : line.append(this.menu);
    },

    /** Called at the end of the page's layout with the place of the deck and of the cards outside it. */
    place: function (left, top, width, height) {
        this.offerOther();
        this.placeMenu();
        var list = this.view === "list" || this.view === "art";
        this.menu.toggleClass("classic", this.view === "classic");
        this.ui.drawDeckDiv.add(this.ui.outsideDeckDiv).add(this.ui.drawDeckLabelDiv).add(this.ui.outsideDeckLabelDiv).css({display: list ? "none" : ""});
        if (this.inArt()) {
            $(this.art.bar).css({left: left, top: top, width: this.seenWidth(this.ui.deckDiv.width()) - left - 8});
            var bar = this.art.bar.offsetHeight + 6;
            top += bar;
            // the counts of Light and Dark cards stand below the list; a phone has no room for them
            height = this.phone ? this.ui.deckDiv.height() - top - 4 : height - bar;
        }
        this.list.css({display: list ? "" : "none", left: left, top: top, width: Math.min(width, Math.max(150, this.seenWidth(this.ui.deckDiv.width()) - left)), height: height});

        var deck = this.ui.deckDiv.offset(), side = this.sideWidth(this.ui.deckDiv.width()), shown = side > 0;
        if (this.phone) {
            shown = this.tab === "numbers";
            this.side.css({left: 0, top: 0, width: "auto", right: 0, height: "auto"});
            var both = this.inArt() && window.matchMedia("(orientation: landscape) and (min-width: 600px)").matches && !shown;
            var before = $("body").hasClass("artBoth");
            $("body").toggleClass("artBoth", both).attr("data-part", this.tab);
            if (before !== both) {   // the halves have another width now
                this.ui.layoutUI(true);
                return;
            }
            this.ui.deckDiv.css({visibility: both || this.tab === "deck" ? "" : "hidden"});
            this.ui.collectionDiv.css({visibility: both || this.tab === "cards" ? "" : "hidden"});
            var tab = this.tab;
            this.tabs.children().each(function () { $(this).attr("aria-pressed", $(this).attr("data-tab") === tab); });
        } else {
            this.side.css({left: deck.left + left + width + 8, top: deck.top + top, width: side - 2, height: this.ui.deckDiv.height() - top - 4});
        }
        this.side.css({display: shown ? "" : "none"});
        this.shown = shown;
        if (this.inArt())
            this.art.find.place(this.ui.collectionDiv.width(), this.ui.collectionDiv.height());
        this.layoutHand();
        this.refresh();
    },

    /** The deck changed. Several changes in a row (a deck being opened) are drawn once. */
    changed: function () {
        var that = this;
        clearTimeout(this.waiting);
        this.waiting = setTimeout(function () { that.refresh(); }, 60);
    },

    opened: function () {
        this.start = {};
        this.startChosen = false;
        this.cards = null;
        this.another = true;
        // Another deck: its cards go into the deck again. Classic keeps the choice, as it always did.
        if (this.view !== "classic")
            this.ui.selectionFunc = this.ui.addCardToDeckAndLayout;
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
        this.maybe = DeckNumbers.count(deck.maybe.map(id));
        // Other cards in the deck: the hand drawn from it is gone. Saving or renaming leaves it.
        var cards = this.rows.map(function (row) { return row.id + "x" + row.count; }).sort().join();
        if (cards !== this.cards)
            this.forgetHand();
        this.cards = cards;
        this.titles = {};
        $(".card", this.ui.drawDeckDiv).add($(".card", this.ui.outsideDeckDiv)).add(this.extras.cards()).each(function () {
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
            this.tellTabs();
        if (this.phone && this.another) {
            this.another = false;
            this.open(this.rows.length + this.outside.length + this.maybe.length ? "deck" : "cards");
            return;
        }
        if (this.view === "list")
            this.drawList();
        if (this.inArt())
            this.art.draw();
        if (this.shown)
            this.drawSums();
        if (this.pile == null)
            this.handNote.text(this.rows.length ? "Shuffle the deck and see what you open with." : "Add cards or open a deck first.");
    },

    tellTabs: function () {
        var outside = this.total(this.outside);
        this.tabs.children("[data-tab=deck]").text("Deck: " + this.total(this.rows) + (outside ? " + " + outside : ""));
        this.tabs.children("[data-tab=cards]").text(this.extras.chosen() ? "Cards (Maybe)" : this.ui.selectionFunc === this.ui.addCardToOutsideDeckAndLayout ? "Cards (outside)" : "Cards");
    },

    ask: function (ids) {
        var that = this;
        var answered = function () {
            that.pending--;
            if (that.pending === 0 && that.whenKnown != null) {
                var run = that.whenKnown;
                that.whenKnown = null;
                run();
            }
        };
        ids.forEach(function (id) { that.asked[id] = true; });
        for (var i = 0; i < ids.length; i += 100)
            (function (some) {
                that.pending++;
                $.ajax({type: "GET", url: GEMP_SERVER + "/cardFacts", data: {ids: some.join(","), v: 2}, dataType: "json", cache: true, success: function (facts) {
                    $.extend(that.facts, facts);
                    that.refresh();
                    if (that.view === "pictures")
                        that.ui.layoutDeck();
                    answered();
                }, error: function () {
                    // Asked again a little later, a few times; after that with the next change of the deck
                    some.forEach(function (id) { delete that.asked[id]; });
                    if (++that.failed <= 5)
                        setTimeout(function () { that.refresh(); }, 3000 * that.failed);
                    answered();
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
        var adding = this.ui.selectionFunc === this.ui.addCardToOutsideDeckAndLayout, maybe = this.extras.chosen();
        var bar = $("<div class='deckButtons'></div>").append($("<span></span>").text(this.total(this.rows) + " in the deck, " + this.total(this.outside) + " outside" + (this.maybe.length ? ", " + this.total(this.maybe) + " in the Maybe pile" : "") + ". New cards go: "));
        $.each([["deck", "in the deck", !adding && !maybe], ["outside", "outside the deck", adding], ["maybe", "in the Maybe pile", maybe]], function (i, zone) {
            if (zone[0] === "maybe" && that.ui.extras == null)
                return;
            bar.append($("<button type='button'></button>").attr({"data-zone": zone[0], "aria-pressed": zone[2]}).text(zone[1]));
        });
        var group = function (name, rows, zone) {
            var box = $("<div class='deckGroup'></div>").append($("<h3></h3>").text(name + " " + that.total(rows)));
            rows.forEach(function (row) {
                var line = $("<div class='deckRow'></div>").attr({"data-id": row.id, "data-in": zone}).append($("<b></b>").text(row.count), that.name(row.id));
                if (that.start[row.id] && zone === "deck")
                    line.append($("<span class='deckStar' title='Starts on the table'>&#9733;</span>"));
                if (zone === "maybe")
                    line.append($("<button type='button' class='deckUse' data-do='use'>To deck</button>").attr("aria-label", "Put one into the deck: " + that.title(row.id)));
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
        if (this.maybe.length)
            group("Maybe pile", this.maybe, "maybe");
        var focus = this.focusIn(this.list);
        this.list.empty().append(bar, columns);
        if (this.rows.length + this.outside.length + this.maybe.length === 0 && this.ui._joinFix == null)
            columns.append($("<p class='deckNote'></p>").text("No cards yet."));
        $(".deckRow", this.list).each(function () { $(this).data("card", that.titles[$(this).attr("data-id")]); });
        this.list.scrollTop(scroll);
        this.focusAgain(this.list, focus);
        if (this.ui.findInDeck != null)
            this.ui.findInDeck.mark();
    },

    /** What has the keyboard's focus in a part that is about to be drawn again. */
    focusIn: function (box) {
        var at = document.activeElement;
        if (at == null || at === box[0] || !$.contains(box[0], at))
            return null;
        var row = $(at).closest(".deckRow");
        return {
            row: row.length ? [row.attr("data-id"), row.attr("data-in")] : null, index: $(".deckRow", box).index(row), what: $(at).attr("data-do"),
            zone: $(at).attr("data-zone"), start: $(at).attr("data-start"), summary: at.tagName === "SUMMARY"
        };
    },

    /** The same button or card again; where the card is gone, the one that took its place. */
    focusAgain: function (box, was) {
        if (was == null)
            return;
        var to;
        if (was.row != null) {
            var rows = $(".deckRow", box), row = rows.filter(function () { return $(this).attr("data-id") === was.row[0] && $(this).attr("data-in") === was.row[1]; });
            row = row.length ? row : rows.eq(Math.min(was.index, rows.length - 1));
            to = was.what ? $("[data-do=" + was.what + "]", row) : row.addClass("hk-card").attr("tabindex", "-1");
        } else
            to = was.summary ? $("summary", box) : $("[data-zone], [data-start]", box).filter(function () {
                return was.zone != null ? $(this).attr("data-zone") === was.zone : $(this).attr("data-start") === was.start;
            });
        if (to.length)
            to[0].focus();
    },

    listClicked: function (target) {
        var ui = this.ui, zone = target.attr("data-zone");
        if (zone != null) {
            ui.selectionFunc = zone === "maybe" ? ui.addCardToMaybeAndLayout : zone === "outside" ? ui.addCardToOutsideDeckAndLayout : ui.addCardToDeckAndLayout;
            this.extras.tell();
            if (this.phone)
                this.tellTabs();
            this.drawList();
            return;
        }
        var row = target.closest(".deckRow"), id = row.attr("data-id");
        if (id == null)
            return;
        var outside = row.attr("data-in") === "outside", card = this.titles[id], what = target.attr("data-do");
        if (row.attr("data-in") === "maybe") {
            if (what === "more")
                ui.addCardToMaybeAndLayout(id, card.testingText, card.backSideTestingText, ui.extras.horizontal(card), card.cardTitle);
            else if (what === "less" || what === "use")
                ui.extras[what === "use" ? "use" : "remove"](ui.extras.copies(".cardInMaybe", id).last());
        } else if (what === "more") {
            (outside ? ui.addCardToOutsideDeckAndLayout : ui.addCardToDeckAndLayout).call(ui, id, card.testingText, card.backSideTestingText, card.blueprintHorizontal != null ? card.blueprintHorizontal : card.horizontal, card.cardTitle);
            // One less to take from the search results, as after a click there
            $(".cardInCollection", ui.normalCollectionDiv).each(function () {
                var found = $(this).data("card");
                if (found.blueprintId === id) {
                    found.tokens = {count: parseInt(found.tokens["count"]) - 1};
                    layoutTokens($(this));
                }
            });
        } else if (what === "less") {
            var found = $(outside ? ".cardOutsideDeck" : ".cardInDeck").filter(function () { return $(this).data("card").blueprintId === id; }).last();
            if (found.length)
                ui.removeCardFromDeckOrOutsideDeck(found);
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
        var open = this.sums.find("details").attr("open") != null, focus = this.focusIn(this.sums), out = this.sums.empty();
        if (!this.rows.length)
            return;
        if (!n.known) {
            out.append($("<p class='deckNote'></p>").text(this.pending > 0 ? "Getting the cards' numbers from GEMP..." : "GEMP sent no numbers for these cards."));
            return;
        }
        var size = n.drawn.length;
        out.append($("<h3>In an opening hand of 8</h3>"));
        var copies = $("<p class='deckNote'></p>").text([1, 2, 3, 4].map(function (k) { return percent(DeckNumbers.odds(size, k, DeckNumbers.HAND)) + (k === 1 ? " with 1 copy" : " with " + k); }).join(", "));
        out.append(copies);
        ["CHARACTER", "LOCATION", "INTERRUPT", "STARSHIP"].forEach(function (type) {
            if (n.pileTypes[type])
                out.append(line("At least one of " + n.pileTypes[type] + " " + DeckNumbers.NAMES[type].toLowerCase(), percent(DeckNumbers.odds(size, n.pileTypes[type], DeckNumbers.HAND))));
        });
        out.append($("<h3>Destiny</h3>"), line("Average of the " + size + " cards you draw from", n.average.toFixed(2) + (n.average2 !== n.average ? " to " + n.average2.toFixed(2) : "")),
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

        var starts = $("<details></details>").append($("<summary></summary>").text("Starts on the table: " + (this.rows.filter(function (row) { return that.start[row.id]; }).map(function (row) { return that.title(row.id); }).join(", ") || "nothing chosen")));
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
        this.focusAgain(this.sums, focus);
    },

    /* The test hand */
    forgetHand: function () {
        this.pile = null;
        this.hand = [];
        this.destinies = [];
        this.handBox.empty().css({height: 0});
    },

    /** Runs now, or when GEMP has said which cards start on the table. */
    known: function (run) {
        if (this.pending > 0) {
            this.whenKnown = run;
            this.handNote.text("Getting the cards' numbers from GEMP...");
        } else
            run();
    },

    deal: function (cards) {
        var that = this;
        this.known(function () { that.dealNow(cards); });
    },

    dealNow: function (cards) {
        this.forgetHand();
        this.pile = DeckNumbers.shuffle(DeckNumbers.drawPile(this.rows || [], this.start));
        this.draw(cards);
    },

    draw: function (cards) {
        if (this.pile == null) {
            this.deal(cards);
            return;
        }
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
        var that = this;
        if (this.pile == null) {
            this.known(function () {
                that.dealNow(DeckNumbers.HAND);
                that.drawDestiny();
            });
            return;
        }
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
