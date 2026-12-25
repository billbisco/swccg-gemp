/*
 * Find a deck by year, event, player, card and more: the sample decks and the decks that events have made public, and for
 * somebody in the deck builder their own decks too. The server does the searching (GET /deck/find) and says for each list
 * what every choice would leave, so a list never offers what leads nowhere.
 *
 * Used by the page decks.html, which needs no sign-in and keeps the search in its address, and by the deck builder, in a
 * window. What a deck, event or player is called is typed by players: it is only ever set as text.
 *
 * new DeckFinder(root, {
 *   mine      true: also my own decks
 *   search    "?card=Darth+Vader": what to start with
 *   changed   function (search), after each search
 *   buttons   function (deck): [{text, run}] for a deck that is shown
 * })
 */
class DeckFinder {
    constructor(root, page) {
        this.root = $(root).addClass("deckFinder");
        this.page = Object.assign({mine: false, search: "", changed: () => {}, buttons: () => []}, page);
        this.asked = DeckFinder.read(this.page.search);
        this.request = 0;
        this.fields = {};
        this.build();
        this.find();
    }

    /** The search that an address says. */
    static read(search) {
        const asked = {}, given = new URLSearchParams(search);
        DeckFinder.FILTERS.forEach((name) => {
            const value = (given.get(name) || "").trim();
            if (value !== "")
                asked[name] = value.slice(0, 200);
        });
        return asked;
    }

    static write(asked) {
        const search = new URLSearchParams();
        DeckFinder.FILTERS.forEach((name) => {
            if (asked[name])
                search.set(name, asked[name]);
        });
        const text = search.toString();
        return text === "" ? "" : "?" + text;
    }

    static date(millis) {
        const day = new Date(millis);
        return day.getUTCDate() + " " + ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"][day.getUTCMonth()] + " " + day.getUTCFullYear();
    }

    /** The line under a deck's name: who, where, when, what. */
    static about(deck) {
        return [deck.player, deck.event, deck.time ? DeckFinder.date(deck.time) : null, deck.format, deck.wins ? deck.wins + (deck.wins === 1 ? " win" : " wins") : null,
            {sample: "Sample deck", mine: "My deck"}[deck.kind], {DARK: "Dark Side", LIGHT: "Light Side"}[deck.side],
            deck.start && deck.start.toLowerCase() !== deck.name.toLowerCase() ? deck.start : null, deck.cards !== 60 ? deck.cards + " cards" : null].filter(Boolean).join(" · ");
    }

    build() {
        const box = this.filters = $("<div class='df-filters'></div>"), more = $("<details class='df-more'></details>").append($("<summary>More filters</summary>"));
        const add = (to, name, label, field) => {
            const id = "df-" + name;
            this.fields[name] = field.attr("id", id);
            to.append($("<div></div>").append($("<label></label>").attr("for", id).text(label), field));
        };
        const list = () => $("<select></select>"), line = (hint) => $("<input type='text' maxlength='100' autocomplete='off'>").attr("placeholder", hint);
        add(box, "year", "Year", list());
        add(box, "event", "Event", list());
        add(box, "player", "Player", list());
        add(box, "card", "Has this card", line("Darth Vader").attr("list", "df-cards"));
        box.append($("<datalist id='df-cards'></datalist>"));
        add(more, "side", "Side", list());
        add(more, "start", "Objective", list());
        add(more, "format", "Format", list());
        add(more, "kind", "Where from", list());
        add(more, "words", "Words in the name", line("Worlds"));
        const inside = $("<div class='df-filters'></div>").append(more.children("div"));
        more.append(inside);
        if (["side", "start", "format", "kind", "words"].some((name) => this.asked[name]))
            more.attr("open", "open");
        this.said = $("<p class='df-said' role='status'></p>");
        this.clear = $("<button type='button'>Clear</button>").click(() => {
            this.asked = {};
            this.find();
        });
        this.list = $("<div class='df-list'></div>");
        this.deck = $("<div class='df-deck'></div>").hide();
        this.found = $("<div></div>").append(box, more, $("<div class='df-bar'></div>").append(this.said, this.clear), this.list);
        this.root.append(this.found, this.deck);

        ["year", "event", "player", "side", "start", "format", "kind"].forEach((name) => this.fields[name].change(() => this.choose(name, this.fields[name].val())));
        ["card", "words"].forEach((name) => this.fields[name].bind("input", () => {
            clearTimeout(this.typing);
            this.typing = setTimeout(() => this.choose(name, this.fields[name].val().trim()), 350);
        }));
        if (window.SearchPicker)
            [["event", "Event"], ["player", "Player"], ["start", "Objective"], ["format", "Format"]].forEach(([name, title]) => new SearchPicker(this.fields[name], {title: title}));
    }

    choose(name, value) {
        if ((this.asked[name] || "") === (value || ""))
            return;
        if (value)
            this.asked[name] = value;
        else
            delete this.asked[name];
        this.find();
    }

    find(from) {
        clearTimeout(this.typing);
        const request = ++this.request, data = Object.assign({from: from || 0}, this.asked);
        if (this.page.mine)
            data.mine = "true";
        this.said.text("Searching...");
        $.ajax({type: "GET", url: GEMP_SERVER + "/deck/find", cache: false, dataType: "json", data: data, success: (answer) => {
            if (request === this.request)
                this.show(answer, from || 0);
        }, error: () => {
            if (request === this.request)
                this.said.text("The decks could not be searched. Please try again.");
        }});
        if (!from)
            this.page.changed(DeckFinder.write(this.asked));
    }

    options(name, choices) {
        const select = this.fields[name], chosen = this.asked[name] || "", names = DeckFinder.NAMES[name] || {};
        select.empty().append($("<option value=''></option>").text(DeckFinder.ALL[name]));
        choices.forEach((choice) => select.append($("<option></option>").attr("value", choice.value)
            .text((names[choice.value] || choice.label) + (!choice.count ? "" : " (" + choice.count + ")"))));
        // What was chosen stays there to be seen, also when nothing is left for it
        if (chosen !== "" && !choices.some((choice) => choice.value === chosen))
            select.append($("<option></option>").attr("value", chosen).text(names[chosen] || chosen));
        select.val(chosen);
    }

    show(answer, from) {
        ["year", "event", "player", "side", "start", "format", "kind"].forEach((name) => this.options(name, answer.choices[name] || []));
        ["card", "words"].forEach((name) => {
            if (this.fields[name][0] !== document.activeElement || !this.asked[name])
                this.fields[name].val(this.asked[name] || "");
        });
        const cards = this.asked.card ? answer.choices.card : [];
        $("#df-cards").empty().append(cards.map((card) => $("<option></option>").attr("value", card.value)[0]));
        const which = cards.length > 1 ? " Found by: " + cards.slice(0, 5).map((card) => card.label).join(", ") + (cards.length > 5 ? " and more" : "") + "." : "";
        this.said.text((answer.count === 0 ? "No deck fits all of this. Take one filter away." : answer.count === 1 ? "1 deck." : answer.count + " decks.") + which);
        this.clear.toggle(Object.keys(this.asked).length > 0);
        if (!from)
            this.list.empty();
        this.list.children(".df-next").remove();
        answer.decks.forEach((deck) => this.list.append($("<button type='button' class='df-row'></button>").append($("<b></b>").text(deck.name), $("<span></span>").text(DeckFinder.about(deck)))
            .click(() => this.open(deck))));
        const shown = from + answer.decks.length;
        if (shown < answer.count)
            this.list.append($("<button type='button' class='df-next'></button>").text("Show more (" + (answer.count - shown) + ")").click(() => this.find(shown)));
    }

    /** One deck with its cards. "Back" leads to the same place in the list. */
    open(deck) {
        const dialog = this.root.closest(".ui-dialog-content"), scrolls = dialog.length ? dialog : $(window), place = scrolls.scrollTop(), from = document.activeElement, request = ++this.request;
        const back = $("<button type='button'>Back to the decks</button>").click(() => {
            this.request++;
            this.deck.hide().empty();
            this.found.show();
            scrolls.scrollTop(place);
            $(from).focus();
        });
        const bar = $("<div class='df-buttons'></div>").append(back), cards = $("<div class='df-cards'></div>").text("Loading...");
        this.found.hide();
        this.deck.empty().append(bar, $("<h2></h2>").text(deck.name), $("<p></p>").text(DeckFinder.about(deck)), cards).show();
        scrolls.scrollTop(0);
        back.focus();
        const mine = deck.kind === "mine";
        $.ajax({type: "GET", url: GEMP_SERVER + (mine ? "/deck" : "/deck/found"), cache: false, dataType: "xml", data: mine ? {deckName: deck.name} : {id: deck.id}, success: (xml) => {
            if (request !== this.request)
                return;
            deck.xml = xml;
            this.page.buttons(deck).forEach((button) => bar.append(button.href ? $("<a class='df-go'></a>").attr("href", button.href).text(button.text)
                : $("<button type='button' class='df-go'></button>").text(button.text).click(button.run)));
            cards.empty();
            this.drawCards(cards, xml, "card", "In the deck");
            this.drawCards(cards, xml, "cardOutsideDeck", "Outside the deck");
        }, error: () => {
            if (request === this.request)
                cards.text("This deck could not be loaded. Please try again.");
        }});
    }

    drawCards(box, xml, tag, heading) {
        const counts = new Map();
        $(xml.getElementsByTagName(tag)).each(function () {
            const id = this.getAttribute("blueprintId"), known = counts.get(id);
            if (known)
                known.count++;
            else
                counts.set(id, {id: id, title: this.getAttribute("title") || id, count: 1});
        });
        if (!counts.size)
            return;
        const grid = $("<div class='df-grid'></div>");
        let all = 0;
        counts.forEach((card) => {
            all += card.count;
            const picture = $("<img loading='lazy' alt=''>");
            Card.setFaceSrc(picture, Card.getImageUrl(Card.StripBlueprintId(card.id)));
            const face = $("<figure></figure>").append(picture, $("<figcaption></figcaption>").text((card.count > 1 ? card.count + "x " : "") + card.title));
            // A press makes the pictures large enough to read, and small again
            picture.click(() => {
                grid.toggleClass("df-large");
                if (grid.hasClass("df-large"))
                    grid.find("img").each(function () {
                        this.src = this.getAttribute("data-full") || this.src;
                    });
                face[0].scrollIntoView({block: "nearest"});
            });
            grid.append(face);
        });
        box.append($("<h3></h3>").text(heading + ": " + all), grid);
    }
}
DeckFinder.FILTERS = ["year", "event", "player", "card", "side", "start", "format", "kind", "words"];
DeckFinder.ALL = {year: "All years", event: "All events", player: "All players", side: "Both sides", start: "Any Objective, or none", format: "All formats", kind: "All decks"};
DeckFinder.NAMES = {side: {DARK: "Dark Side", LIGHT: "Light Side"}, kind: {tournament: "Tournaments", league: "Leagues", sample: "Sample decks", mine: "My decks"}};
if (typeof window !== "undefined")
    window.DeckFinder = DeckFinder;
if (typeof module !== "undefined")
    module.exports = DeckFinder;
