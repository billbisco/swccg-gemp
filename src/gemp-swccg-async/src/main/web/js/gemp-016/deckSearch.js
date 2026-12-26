/*
 * Searching inside one's own decks: "Find in this deck" beside the deck on the page, and "With this card" in the list "My decks".
 *
 * The words are those of the card search (CardFilter): "luke sky" finds titles with both, "exact words" in quotes as they stand. The server says
 * which cards they mean (POST /deck/findInThis and /deck/findInMine). A deck is sent in the body of the request, never in an address, and not kept.
 *
 * OwnDeckWords holds the texts and sums and knows no page, so node tests run it.
 */
var OwnDeckWords = {
    copies: function (number) {
        return number === 1 ? "1 copy" : number + " copies";
    },

    decks: function (number) {
        return number === 1 ? "1 deck" : number + " decks";
    },

    /** How many copies match: {deck, outside, maybe}, each the ids there; isHit: function (id). */
    count: function (deck, isHit) {
        var of = function (cards) { return (cards || []).filter(function (card) { return isHit(card.blueprintId); }).length; };
        return {deck: of(deck.deck), outside: of(deck.outside), maybe: of(deck.maybe)};
    },

    /** "4 copies match: 3 in the deck, 1 outside the deck." */
    found: function (count) {
        var all = count.deck + count.outside, maybe = count.maybe ? " " + this.copies(count.maybe) + " in the Maybe pile." : "";
        if (!all)
            return "No card in this deck matches." + maybe;
        return this.copies(all) + (all === 1 ? " matches: " : " match: ") + count.deck + " in the deck, " + count.outside + " outside the deck." + maybe;
    },

    /** The same for one of the saved decks. */
    hit: function (hit) {
        return this.copies(hit.inDeck + hit.outside) + (hit.outside ? " (" + hit.outside + " outside the deck)" : "") + ": " + hit.cards.join(", ");
    },

    /** The choices after a search for a card: [{group, choices: [{value, text}]}], a group for each card that the words found. */
    versions: function (versions) {
        var that = this, groups = [];
        versions.forEach(function (one) {
            if (/^title:/.test(one.value))
                groups.push({group: one.label, choices: [{value: one.value, text: "Any version (" + that.decks(one.decks) + ")"}]});
            else if (groups.length)
                groups[groups.length - 1].choices.push({value: one.value, text: "Only " + one.label + " (" + that.decks(one.decks) + ")"});
        });
        return groups;
    },

    /** The words that find a card by its title. Quotes in a title would be read as signs of the search. */
    ofTitle: function (title) {
        return String(title || "").replace(/["\u2022]/g, " ").replace(/\(V\)/g, " ").replace(/\s+/g, " ").trim();
    }
};

var OwnDeckServer = {
    ask: function (comm, path, data, use, failed) {
        var errors = {};
        ["0", "400", "401", "404", "413", "500", "502", "503", "504"].forEach(function (status) { errors[status] = failed; });
        $.ajax({type: "POST", url: comm.url + path, cache: false, dataType: "json", data: $.extend({participantId: getUrlParam("participantId")}, data),
            success: comm.deliveryCheck(use), error: comm.errorCheck(errors)});
    }
};

/** Shows which cards of the open deck a search finds. The deck, its order and what is saved of it stay as they are: cards only get a frame. */
var FindInDeck = typeof Class === "undefined" ? null : Class.extend({
    init: function (ui) {
        var that = this;
        this.ui = ui;
        this.request = 0;
        this.filter = "";
        this.known = {};
        this.shown = !$("body").hasClass("deckTouch");
        this.field = $("<input type='text' id='deckFindWords' maxlength='100' autocomplete='off'>");
        this.where = $("<select id='deckFindWhere' aria-label='Where to look for the words'><option value='name'>In titles</option><option value='gametext'>In game text</option><option value='lore'>In lore</option></select>");
        this.next = $("<button type='button'>Next</button>").attr("title", "Go to the next match").click(function () { that.go(); });
        this.clear = $("<button type='button'>Clear</button>").click(function () {
            that.field.val("");
            that.changed();
            that.field.focus();
        });
        this.said = $("<span id='deckFindSaid' role='status'></span>");
        this.bar = $("<div id='deckFind' role='search' aria-label='Find in this deck'></div>").append($("<label for='deckFindWords'>Find in this deck</label>"), this.field, this.where, this.next, this.clear, this.said,
            $("<span id='deckFindHit' hidden>Matches your search</span>"));
        this.field.bind("input", function () {
            clearTimeout(that.typing);
            that.typing = setTimeout(function () { that.changed(); }, 300);
        }).keydown(function (event) {
            if (event.which === 13) {
                event.preventDefault();
                if (that.wanted() !== that.filter)
                    that.changed();
                else if (that.next.is(":visible"))
                    that.go();
            } else if (event.which === 27 && that.field.val() !== "") {
                event.stopPropagation();
                that.field.val("");
                that.changed();
            }
        });
        this.where.change(function () { that.changed(); });
        if (!this.shown) {
            // On a touch screen the deck needs the room until somebody searches
            this.button = $("<button type='button' title='Find in this deck' aria-expanded='false'><span class='ui-icon ui-icon-search'></span></button>").button().click(function () { that.toggle(); });
            ui.manageDecksDiv.append(this.button);
        }
        this.next.add(this.clear).hide();
    },

    toggle: function () {
        this.shown = !this.shown;
        this.button.attr("aria-expanded", String(this.shown)).toggleClass("deckChosen", this.shown);
        if (!this.shown) {
            this.field.val("");
            this.changed();
        }
        this.ui.layoutUI(true);
        if (this.shown)
            this.field.focus();
    },

    /** Called from the page's layout with the place under the buttons; answers the height it takes there. */
    place: function (left, top, width) {
        this.bar.css({display: this.shown ? "" : "none", left: left, top: top, width: width});
        this.height = this.shown ? this.bar.outerHeight() : 0;
        return this.height;
    },

    wanted: function () {
        return this.ui.cardFilter.getTextParams(this.where.val(), this.field.val()).trim();
    },

    changed: function () {
        clearTimeout(this.typing);
        var filter = this.wanted();
        if (filter !== this.filter) {
            this.filter = filter;
            this.known = {};
            this.failed = false;
            this.at = null;
            this.jump = true;
        }
        this.mark();
    },

    isHit: function (id) {
        return this.known[id] === true;
    },

    /** The frames and the numbers for the deck as it is on the page now. A card that came in since the last answer is asked about. */
    mark: function () {
        var that = this, deck = this.ui.snapshotDeck(), all = deck.deck.concat(deck.outside, deck.maybe || []);
        var missing = this.filter !== "" && all.some(function (card) { return that.known[card.blueprintId] == null; });
        var frame = function (elem, hit) {
            elem.toggleClass("deckHit", hit);
            if (hit)
                elem.attr("aria-describedby", "deckFindHit");
            else if (elem.attr("aria-describedby") === "deckFindHit")
                elem.removeAttr("aria-describedby");
        };
        $(".card", this.ui.deckDiv).each(function () { frame($(this), that.isHit($(this).data("card").blueprintId)); });
        $(".deckRow", this.ui.deckDiv).each(function () {
            var hit = that.isHit($(this).attr("data-id"));
            $(this).toggleClass("deckHit", hit);
            $(".deckName", this).each(function () {
                $(this).children(".onlySaid").remove();
                if (hit)
                    $(this).append("<span class='onlySaid'>, matches your search</span>");
            });
        });
        var hits = $(".deckHit", this.ui.deckDiv).length;
        this.ui.deckDiv.toggleClass("deckFinding", hits > 0);
        this.clear.toggle(this.filter !== "");
        this.next.toggle($("#deckList .deckHit").filter(":visible").length > 1);
        if (this.filter === "")
            this.say("");
        else if (!all.length)
            this.say("This deck has no cards yet.");
        else if (this.failed)
            this.say("The deck could not be searched. Change the words to try again.");
        else if (missing) {
            this.say("Searching this deck…");
            this.ask(all.map(function (card) { return card.blueprintId; }));
        } else {
            var names = {};
            deck.deck.concat(deck.outside).forEach(function (card) {
                if (that.isHit(card.blueprintId))
                    names[card.title || card.blueprintId] = (names[card.title || card.blueprintId] || 0) + 1;
            });
            this.say(OwnDeckWords.found(OwnDeckWords.count(deck, function (id) { return that.isHit(id); })),
                Object.keys(names).map(function (name) { return names[name] + "x " + name; }).join(", "));
            if (this.jump && $("#deckList .deckHit").filter(":visible").length)
                this.go();
            this.jump = false;
        }
    },

    /** names: which cards, for somebody who does not see the frames */
    say: function (text, names) {
        if (this.told === text + (names || ""))
            return;
        this.told = text + (names || "");
        this.said.text(text).attr("title", names || null);
        if (names)
            this.said.append($("<span class='onlySaid'></span>").text(" " + names));
        // The line got longer or shorter than its room
        if (this.shown && this.height && this.bar.outerHeight() !== this.height)
            this.ui.layoutUI(true);
    },

    ask: function (ids) {
        ids = ids.filter(function (id, i) { return ids.indexOf(id) === i; });
        var that = this, filter = this.filter, question = filter + "|" + ids;
        // One change of the deck leads here more than once
        if (question === this.asked)
            return;
        this.asked = question;
        var request = ++this.request;
        OwnDeckServer.ask(this.ui.comm, "/deck/findInThis", {filter: filter, deckContents: ids.join(",") + "|"}, function (answer) {
            if (request !== that.request || filter !== that.filter)
                return;
            that.asked = null;
            ids.forEach(function (id) { that.known[id] = answer.cards.indexOf(id) >= 0; });
            that.mark();
        }, function () {
            if (request !== that.request || filter !== that.filter)
                return;
            that.asked = null;
            that.failed = true;
            that.mark();
        });
    },

    /** In the list: the next line that matches comes into sight. */
    go: function () {
        var rows = $("#deckList .deckHit").filter(":visible"), last = -1, that = this;
        rows.each(function (i) {
            if (that.at === $(this).attr("data-id") + $(this).attr("data-in"))
                last = i;
        });
        var row = rows.eq((last + 1) % rows.length);
        this.at = row.attr("data-id") + row.attr("data-in");
        rows.removeClass("deckHitNow");
        row.addClass("deckHitNow")[0].scrollIntoView({block: "nearest"});
    }
});

/** The search on top of "My decks": by name, side and tag among the lines that are there, by card on the server. */
var MyDeckSearch = typeof Class === "undefined" ? null : Class.extend({
    init: function (ui, dialog) {
        var that = this;
        this.ui = ui;
        this.dialog = dialog;
        this.request = 0;
        this.words = $("<input type='text' class='deckSearch' id='myDeckWords' maxlength='60' autocomplete='off'>");
        this.card = $("<input type='text' class='deckSearch' id='myDeckCard' maxlength='100' autocomplete='off'>");
        this.version = $("<select class='deckSearch' id='myDeckVersion'></select>");
        this.versionBox = $("<div></div>").append($("<label for='myDeckVersion'>Which version</label>"), this.version).hide();
        this.said = $("<p class='deckSaid' role='status'></p>");
        this.words.bind("input", function () { that.show(); });
        this.card.bind("input", function () {
            clearTimeout(that.typing);
            that.typing = setTimeout(function () { that.find(); }, 350);
        });
        this.version.change(function () { that.ask(that.version.val()); });
        this.box = $("<div class='myDeckSearch' role='search' aria-label='Search my decks'></div>").append($("<h3>Search my decks</h3>"),
            $("<label for='myDeckWords'>Name, side or tag</label>"), this.words, $("<label for='myDeckCard'>With this card</label>"), this.card, this.versionBox, this.said);
    },

    /** state: "loading", "failed" or "ready" with the lines of the decks in the dialog */
    set: function (state) {
        this.state = state;
        if (state === "ready" && this.filter)
            this.ask(this.chosen);
        this.show();
    },

    /** From the details of a card: the decks with any version of it. */
    startWith: function (card) {
        this.words.val("");
        this.card.val(OwnDeckWords.ofTitle(card.cardTitle));
        this.find("card:" + card.blueprintId);
    },

    find: function (version) {
        clearTimeout(this.typing);
        var filter = this.ui.cardFilter.getTextParams("name", this.card.val()).trim();
        if (filter === this.filter && !version)
            return;
        this.filter = filter;
        this.versionBox.hide();
        this.version.empty();
        this.ask(version || "");
    },

    ask: function (version) {
        var that = this, request = ++this.request;
        this.chosen = version;
        this.hits = null;
        this.failed = false;
        if (this.filter && this.state === "ready")
            OwnDeckServer.ask(this.ui.comm, "/deck/findInMine", {filter: this.filter, version: version || ""}, function (answer) {
                if (request !== that.request)
                    return;
                that.hits = {};
                answer.decks.forEach(function (hit) { that.hits["_" + hit.name] = hit; });
                that.chosen = answer.version || "";
                that.choices(answer.versions);
                that.show();
            }, function () {
                if (request !== that.request)
                    return;
                that.failed = true;
                that.show();
            });
        this.show();
    },

    choices: function (versions) {
        var that = this, groups = OwnDeckWords.versions(versions);
        this.version.empty();
        if (groups.length !== 1)
            this.version.append($("<option value=''></option>").text("Every card found"));
        groups.forEach(function (group) {
            var box = $("<optgroup></optgroup>").attr("label", group.group);
            group.choices.forEach(function (choice) { box.append($("<option></option>").attr("value", choice.value).text(choice.text)); });
            that.version.append(box);
        });
        if (this.chosen && !versions.some(function (one) { return one.value === that.chosen; }))
            this.versionBox.hide();
        else {
            this.version.val(this.chosen || (groups.length === 1 ? groups[0].choices[0].value : ""));
            this.versionBox.toggle(groups.length > 0);
        }
    },

    show: function () {
        var that = this, rows = this.dialog.find(".deckItem"), words = $.trim(this.words.val()).toLowerCase().split(/\s+/), left = 0;
        var waiting = !!this.filter && !this.hits;
        rows.each(function () {
            var row = $(this), text = row.attr("data-words").toLowerCase() + " " + row.find(".deckTags").text().toLowerCase(), hit = that.hits && that.hits["_" + row.attr("data-deck")];
            var fits = words.every(function (word) { return text.indexOf(word) >= 0; }) && (!that.filter || !!hit);
            row.toggle(fits).children(".deckHas").remove();
            if (fits && that.filter)
                row.append($("<div class='deckHas'></div>").text(OwnDeckWords.hit(hit)));
            left += fits ? 1 : 0;
        });
        this.said.text(this.state === "loading" ? "Loading your decks…" : this.state === "failed" ? "Your decks could not be loaded. Close this window and open it again."
            : !rows.length ? "You have no saved decks yet." : this.failed ? "Your decks could not be searched. Please try again." : waiting ? "Searching your decks…"
            : left ? (left === rows.length ? OwnDeckWords.decks(left) : left + " of " + OwnDeckWords.decks(rows.length)) + "."
            : this.filter ? "None of your decks fits. They were all searched." : "None of your decks has these words.");
    }
});

if (typeof module !== "undefined")
    module.exports = OwnDeckWords;
