/*
 * The Defensive Shields of a day: a deck that was played once gets those that were legal then, in its format and for its side, each with the text of that
 * day. The server says which (POST /deck/shields). What the deck's list had stays as it is, and nobody says that the player had the others: the page names
 * each one that it adds, Undo takes them back in one step, and a line in the deck's notes says it after a save.
 *
 * ShieldWords holds the texts and knows no page, so node tests run it.
 */
var ShieldWords = {
    MOST: 2000,
    MONTHS: ["January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"],

    /** "2018-07-14" or "2001-07" as it is read; "" for anything else. */
    day: function (date) {
        var parts = /^(\d{4})-(\d\d)(?:-(\d\d))?$/.exec(date || "");
        return !parts || !this.MONTHS[parts[2] - 1] ? "" : (parts[3] ? Number(parts[3]) + " " : "") + this.MONTHS[parts[2] - 1] + " " + parts[1];
    },

    button: function (date) {
        return "Add the shields legal " + (date.length === 7 ? "in " : "on ") + this.day(date);
    },

    names: function (cards) {
        return cards.map(function (card) { return card.title; }).join(", ");
    },

    when: function (answer) {
        return "in " + answer.format + (/^\d/.test(answer.day) ? " on " : " in ") + answer.day;
    },

    /** What the player reads after the button. */
    lines: function (answer) {
        if (answer.problem)
            return [answer.problem];
        var lines = answer.cards.length ? ["Added outside the deck, legal " + this.when(answer) + ": " + this.names(answer.cards) + ".",
            "The deck's list does not have " + (answer.cards.length === 1 ? "this card" : "these cards") + ", and it is not known whether the player had " + (answer.cards.length === 1 ? "it" : "them") + ". Undo takes " + (answer.cards.length === 1 ? "it" : "them") + " back."]
            : ["Nothing to add: this deck has every shield that GEMP knows was legal " + this.when(answer) + "."];
        if (answer.unsure.length)
            lines.push("Not added, because it is not known whether they were legal then, or with which text: " + answer.unsure.join(", ") + ".");
        return lines;
    },

    /** The line in the deck's notes; short when there is no room for the names. */
    note: function (answer, cards, room) {
        if (!cards.length)
            return "";
        var start = "Added by GEMP, not in the deck's list: " + (cards.length === 1 ? "1 card" : cards.length + " cards") + " for outside the deck, legal " + this.when(answer);
        var whole = start + ": " + this.names(cards) + ".";
        return whole.length <= room ? whole : start.length < room ? start + "." : "";
    },

    /** The notes with this line in the place of the one before. null when the player took that one out. */
    notes: function (notes, before, line) {
        if (before && notes.indexOf(before) < 0)
            return null;
        if (before)
            return notes.replace(before, function () { return line; }).replace(/\n+$/, line ? "$&" : "");
        return !line ? notes : notes + (notes ? "\n" : "") + line;
    }
};

var DeckShields = typeof Class === "undefined" ? null : Class.extend({
    init: function (ui) {
        var that = this;
        this.ui = ui;
        this.added = [];
        ui.manageDecksDiv.append($("<button type='button' title='Defensive Shields of a day'><span class='ui-icon ui-icon-calendar'></span></button>").button().click(function () { that.open(); }));
    },

    /** Another deck comes. */
    forget: function () {
        this.added = [];
        this.date = this.format = null;
    },

    /** Under a deck that was found, or opened from the wiki: the button, or why there is none. */
    offer: function (notice, root) {
        if (root.getAttribute("ofADay") !== "true")
            return;
        var that = this, date = this.date = root.getAttribute("date"), format = this.format = root.getAttribute("format"), said = $("<div></div>");
        if (!date || !format) {
            notice.append($("<p></p>").text("The " + (!date && !format ? "day and the format" : !date ? "day" : "format") + " of this deck " + (!date && !format ? "are" : "is") + " not known, so GEMP can't tell which Defensive Shields were legal for it."));
            return;
        }
        var button = $("<button type='button' class='deckDayShields'></button>").text(ShieldWords.button(date)).click(function () {
            button.attr("disabled", "disabled");
            that.add(date, format, said, function (done) {
                if (done) {
                    button.remove();
                    said.attr("tabindex", "-1").focus();
                } else
                    button.removeAttr("disabled");
            });
            return false;
        });
        notice.append(button, said);
    },

    say: function (box, lines) {
        box.empty();
        $.each(lines, function (i, line) { box.append($("<p></p>").text(line)); });
        this.ui.layoutUI(true);
    },

    add: function (date, format, box, then) {
        var that = this, ui = this.ui, contents = ui.getDeckContents(), history = ui.history;
        this.say(box, ["Looking for the shields…"]);
        OwnDeckServer.ask(ui.comm, "/deck/shields", {deckContents: contents, date: date, format: format}, function (answer) {
            if (history !== ui.history)
                return; // another deck is here now
            if (contents !== ui.getDeckContents()) {
                that.say(box, ["The deck was changed meanwhile. Press the button again."]);
                then(false);
                return;
            }
            if (answer.cards.length)
                that.place(answer);
            that.say(box, ShieldWords.lines(answer));
            then(!answer.problem);
        }, function () {
            that.say(box, ["The shields could not be loaded. Please try again."]);
            then(false);
        });
    },

    /** One step for Undo. */
    place: function (answer) {
        var ui = this.ui;
        $.each(answer.cards, function (i, card) { ui.addCardToContainer(card.id, null, null, false, "outsideDeck", ui.outsideDeckDiv, false, card.title).addClass("cardOutsideDeck"); });
        this.added.push({answer: answer, line: ""});
        ui.outsideDeckGroup.layoutCards();
        ui.countCopiesLeft();
        ui.deckDirty = true;
        ui.deckModified(true);
    },

    /** The deck changed: the notes name those of the added cards that are still there. Undo and redo lead here too. */
    changed: function () {
        if (!this.added.length)
            return;
        var that = this, extras = this.ui.extras, there = {};
        $(".cardOutsideDeck").each(function () { there[$(this).data("card").blueprintId] = true; });
        this.added = this.added.filter(function (one) {
            var left = one.answer.cards.filter(function (card) { return there[card.id]; });
            var line = ShieldWords.note(one.answer, left, ShieldWords.MOST - extras.notes.length + one.line.length - 1), notes = ShieldWords.notes(extras.notes, one.line, line);
            if (notes == null)
                return false;
            extras.notes = notes;
            one.line = line;
            return true;
        });
    },

    /** For any deck: the player says the day. */
    open: function () {
        var that = this, ui = this.ui, select = $("<select id='shieldFormat'></select>"), day = $("<input type='date' id='shieldDay' min='2001-10-31'>"), said = $("<div class='deckSaid' role='status'></div>");
        $("#formatSelect option").each(function () {
            if (this.value !== "all" && this.value !== "anything_goes")
                select.append($("<option></option>").attr("value", this.value).text($(this).text()));
        });
        select.val(this.format || ui.getDeckFormatCode() || "open");
        if (select[0].selectedIndex < 0)
            select.val("open");
        day.val(this.date && this.date.length === 10 ? this.date : "");
        if (this.dialog == null)
            this.dialog = $("<div id='dayShields'></div>").dialog({title: "Defensive Shields of a day", autoOpen: false, closeOnEscape: true, resizable: true, modal: true});
        var button = $("<button type='button' class='deckFindMore'></button>").text("Add the shields legal on this day").click(function () {
            if (!ShieldWords.day(day.val())) {
                said.text("Choose the day first.");
                day.focus();
                return;
            }
            button.attr("disabled", "disabled");
            that.add(day.val(), select.val(), said, function () { button.removeAttr("disabled"); });
        });
        this.dialog.empty().append($("<p>For an older deck: adds the shields that its side could have then, with the text of that day. Cards that are outside the deck now stay.</p>"),
            $("<label for='shieldDay'>Day</label>"), day, $("<label for='shieldFormat'>Format</label>"), select, button, said);
        this.dialog.dialog("option", {width: Math.min(460, $(window).width() - 20)}).dialog("open");
        day.focus();
    }
});

if (typeof module !== "undefined")
    module.exports = ShieldWords;
