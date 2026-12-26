/*
 * Find a deck by year, event, player, card and more: the sample decks, the decks that events have made public and the
 * decklists of the wiki, and for somebody in the deck builder their own decks too. The server does the searching (GET /deck/find) and says for each list
 * what every choice would leave, so a list never offers what leads nowhere.
 *
 * Used by the page decks.html, which needs no sign-in and keeps the search in its address, and by the deck builder, in a
 * window. What a deck, event or player is called is typed by players: it is only ever set as text.
 *
 * new DeckFinder(root, {
 *   mine      true: also my own decks
 *   search    "?card=Darth+Vader": what to start with
 *   intro     a line above the search
 *   changed   function (search), after each search
 *   own       function (): the cards of the deck that is being built, "1_2,1_2|3_4"; then there is a way to decks like it
 *   address   true: the page is only this, so each deck has an address of its own: decks.html?deck=wiki:12345
 *   buttons   function (deck): [{text, run}] for a deck that is shown. deck.xml has its cards; when deck.listed, only their names
 * })
 *
 * From a deck that is shown there are "Similar decks" (GET and POST /deck/similar) and "Play this deck" (/deck/play).
 */
class DeckFinder {
    constructor(root, page) {
        this.root = $(root).addClass("deckFinder");
        this.page = Object.assign({mine: false, search: "", changed: () => {}, buttons: () => [], own: null, address: false, leave: (url) => location.href = url}, page);
        this.asked = DeckFinder.read(this.page.search);
        this.request = 0;
        this.trail = [];
        this.fields = {};
        this.pickers = {};
        this.more = {};
        this.known = {};
        this.build();
        if (this.page.address) {
            this.pageTitle = document.title;
            history.scrollRestoration = "manual";
            window.addEventListener("popstate", () => this.follow());
        }
        if (this.page.address && new URLSearchParams(location.search).get("deck"))
            this.follow();
        else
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

    /** "2001", "2001-07" or "2001-07-14", said as exactly as it is known. */
    static knownDate(date) {
        const parts = date.split("-");
        return parts.length === 3 ? DeckFinder.date(Date.UTC(parts[0], parts[1] - 1, parts[2])) : parts.length === 2 ? DeckFinder.date(Date.UTC(parts[0], parts[1] - 1, 1)).replace(/^1 /, "") : date;
    }

    /** The wiki has "1", "2nd", "Top 8" and "5th-8th". */
    static place(finish) {
        if (!/^\d+$/.test(finish))
            return finish;
        const n = Number(finish), end = n % 100 > 10 && n % 100 < 14 ? "th" : ["th", "st", "nd", "rd"][n % 10] || "th";
        return n + end + " place";
    }

    /** The line under a deck's name: who, where, when, what. */
    static about(deck) {
        return [deck.player, deck.event ? deck.event + (deck.stage ? ", " + deck.stage : "") : null, deck.date ? DeckFinder.knownDate(deck.date) : deck.time ? DeckFinder.date(deck.time) : null, deck.format,
            deck.finish ? DeckFinder.place(deck.finish) : null, deck.wins ? deck.wins + (deck.wins === 1 ? " win" : " wins") : null,
            {sample: "Sample deck", mine: "My deck"}[deck.kind], {DARK: "Dark Side", LIGHT: "Light Side"}[deck.side],
            deck.start && deck.start.toLowerCase() !== deck.name.toLowerCase() ? deck.start : null, deck.whole === false ? "only a part of its cards is known" : deck.cards !== 60 ? deck.cards + " cards" : null, deck.page ? "Wiki" : null].filter(Boolean).join(" · ");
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
        add(box, "type", "Kind of event", list());
        add(box, "event", "Event", list());
        add(box, "player", "Player", list());
        add(box, "card", "Has this card", line("Darth Vader").attr("list", "df-cards"));
        box.append($("<datalist id='df-cards'></datalist>"));
        add(more, "side", "Side", list());
        add(more, "start", "Starts with", list());
        add(more, "format", "Format", list());
        add(more, "kind", "Where from", list());
        add(more, "words", "Words in the name", line("Worlds"));
        const inside = $("<div class='df-filters'></div>").append(more.children("div"));
        more.append(inside);
        if (["side", "start", "format", "kind", "words"].some((name) => this.asked[name]))
            more.attr("open", "open");
        this.said = $("<p class='df-said' role='status'></p>");
        const like = this.page.own ? $("<button type='button' class='df-mine'>Decks like the one you are building</button>").click(() => this.likeMine()) : null;
        this.clear = $("<button type='button'>Clear</button>").click(() => {
            this.asked = {};
            this.find();
        });
        this.list = $("<div class='df-list'></div>");
        this.deck = $("<div class='df-deck'></div>").hide();
        const intro = this.page.intro ? $("<p class='df-small'></p>").text(this.page.intro) : null;
        this.found = $("<div></div>").append(...(intro ? [intro] : []), ...(like ? [like] : []), box, more, $("<div class='df-bar'></div>").append(this.said, this.clear), this.list);
        this.root.append(this.found, this.deck);

        ["year", "type", "event", "player", "side", "start", "format", "kind"].forEach((name) => this.fields[name].change(() => this.choose(name, this.fields[name].val())));
        ["card", "words"].forEach((name) => this.fields[name].bind("input", () => {
            clearTimeout(this.typing);
            this.typing = setTimeout(() => this.choose(name, this.fields[name].val().trim()), 350);
        }));
        if (window.SearchPicker)
            [["event", "Event"], ["player", "Player"], ["start", "Starts with"], ["format", "Format"]].forEach(([name, title]) => this.pickers[name] = new SearchPicker(this.fields[name], {title: title, onOpen: () => this.fillList(name)}));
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
        this.answered = false;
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

    /** A long list comes with its most used choices only. The rest is asked for when somebody opens it. */
    fillList(name) {
        if (!this.more[name])
            return;
        const request = this.request, data = Object.assign({list: name}, this.asked);
        if (this.page.mine)
            data.mine = "true";
        delete this.more[name];
        $.ajax({type: "GET", url: GEMP_SERVER + "/deck/find", cache: false, dataType: "json", data: data, success: (answer) => {
            if (request !== this.request)
                return;
            this.options(name, answer.choices);
            this.pickers[name].draw();
        }});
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
        // The server doesn't know the kind of every event yet: then there is nothing to choose
        if (name === "type")
            select.parent().toggle(choices.length > 0 || chosen !== "");
    }

    show(answer, from) {
        this.more = Object.assign({}, answer.more);
        this.member = answer.member;
        this.answered = true;
        ["year", "type", "event", "player", "side", "start", "format", "kind"].forEach((name) => this.options(name, answer.choices[name] || []));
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

    /** Where the page scrolls: the window of the deck builder, or the page itself. */
    scrolls() {
        const dialog = this.root.closest(".ui-dialog-content");
        return dialog.length ? dialog : $(window);
    }

    /** Shows something instead of the list. "Back" leads to what was there before, at last to the same place in the list. */
    go(view) {
        if (this.found.is(":visible"))
            this.left = {place: this.scrolls().scrollTop(), focus: document.activeElement};
        this.trail.push(view);
        view();
    }

    /** In the page every deck is a step in the browser's history too, so its "Back" and this one are the same. */
    back() {
        if (this.page.address && history.state && history.state.steps)
            history.back();
        else if (this.page.address) {
            // The page was opened with a deck: there is no search to go back to
            history.replaceState(null, "", location.pathname + DeckFinder.write(this.asked));
            this.showList();
        } else {
            this.request++;
            this.trail.pop();
            if (this.trail.length)
                this.trail[this.trail.length - 1]();
            else
                this.showList();
        }
    }

    /** The search as it was left. */
    showList() {
        this.request++;
        this.trail = [];
        this.deck.hide().empty();
        this.found.show();
        this.title(null);
        this.scrolls().scrollTop(this.left ? this.left.place : 0);
        $(this.left ? this.left.focus : this.fields.year).focus();
        if (!this.answered)
            this.find();
    }

    title(name) {
        if (this.page.address)
            document.title = (name ? name + " - " : "") + this.pageTitle;
    }

    /** "decks.html?deck=wiki:12345". play: with "Play this deck" open */
    static address(deck, play) {
        return "decks.html?deck=" + encodeURIComponent(deck.link).replace(/%3A/g, ":") + (play ? "&play=1" : "");
    }

    /** Shows what the address says: a deck, or else the search. */
    follow() {
        const given = new URLSearchParams(location.search), id = given.get("deck"), before = DeckFinder.write(this.asked);
        if (!id) {
            this.asked = DeckFinder.read(location.search);
            if (DeckFinder.write(this.asked) !== before)
                this.answered = false;
            this.showList();
            return;
        }
        const deck = this.known[id], play = given.get("play") === "1";
        this.trail = [];
        if (deck) {
            this.go(() => this.showDeck(deck, play));
            return;
        }
        this.go(() => {
            const request = ++this.request;
            this.blank("Loading...", "");
            $.ajax({type: "GET", url: GEMP_SERVER + "/deck/about", cache: false, dataType: "json", data: {id: id}, success: (answer) => {
                if (request !== this.request)
                    return;
                this.member = answer.member;
                this.known[answer.deck.link] = answer.deck;
                // An older name of the deck
                history.replaceState(history.state, "", DeckFinder.address(answer.deck, play));
                this.showDeck(answer.deck, play);
            }, error: (xhr) => {
                if (request !== this.request)
                    return;
                if (xhr.status === 404)
                    this.blank("This deck is not here", "It was taken away, or the link is not complete. You can search all the other decks.");
                else
                    this.blank("This deck could not be loaded", "Please try again.");
                this.title("Deck not found");
            }});
        });
    }

    /** An empty page with "Back", a heading and a line under it. The answer is the bar for more buttons. */
    blank(name, text) {
        const back = $("<button type='button'></button>").text(this.page.address ? (!history.state || !history.state.steps ? "Search the decks" : history.state.after ? "Back" : "Back to the decks")
            : this.trail.length > 1 ? "Back" : "Back to the decks").click(() => this.back());
        const bar = $("<div class='df-buttons'></div>").append(back);
        this.found.hide();
        this.deck.empty().append(bar, $("<h2></h2>").text(name), $("<p></p>").text(text)).show();
        this.scrolls().scrollTop(0);
        back.focus();
        return bar;
    }

    /** One deck with its cards. */
    open(deck) {
        if (this.page.address) {
            this.known[deck.link] = deck;
            // The place in the list first: the browser's "Back" needs it too
            const steps = (history.state && history.state.steps || 0) + 1, after = !this.found.is(":visible");
            this.go(() => {
                history.pushState({steps: steps, after: after}, "", DeckFinder.address(deck));
                this.showDeck(deck);
            });
            return;
        }
        this.go(() => this.showDeck(deck));
    }

    /** play: with "Play this deck" open, as after signing in for it */
    showDeck(deck, play) {
        this.title(deck.name);
        const request = ++this.request, bar = this.blank(deck.name, DeckFinder.about(deck));
        const beside = $("<div class='df-beside'></div>"), cards = $("<div class='df-cards'></div>").text("Loading..."), copied = $("<span class='df-copied' role='status'></span>");
        this.deck.append(beside, cards);
        const mine = deck.kind === "mine", file = this.member && deck.file && !deck.ready;
        const load = (url, data, failed) => $.ajax({type: "GET", url: GEMP_SERVER + url, cache: false, dataType: "xml", data: data, success: (xml) => {
            if (request !== this.request)
                return;
            deck.xml = xml;
            const buttons = {};
            if (deck.kind !== "mine")
                bar.append(buttons.play = $("<button type='button' class='df-go'>Play this deck</button>").click(() => new DeckPlay(this, deck, beside)));
            bar.append($("<button type='button'>Similar decks</button>").click(() => this.similar(beside, deck)));
            this.page.buttons(deck).forEach((button) => bar.append(button.href ? $("<a class='df-go'></a>").attr("href", button.href).text(button.text)
                : $("<button type='button' class='df-go'></button>").text(button.text).click(button.run)));
            if (deck.page)
                bar.append($("<a class='df-wiki' target='_blank' rel='noopener'>Wiki page</a>").attr("href", DeckFinder.wikiPage(deck.page)));
            if (deck.eventId)
                bar.append($("<a class='df-wiki'>All games of this event</a>").attr("href", eventPageUrl(deck.eventId)));
            if (deck.link)
                bar.append($("<button type='button'>Copy link</button>").click(() => this.copyLink(deck, copied)), copied);
            cards.empty();
            this.drawOthers(cards, xml);
            this.drawCards(cards, xml, "card", "In the deck");
            this.drawCards(cards, xml, "cardOutsideDeck", "Outside the deck");
            this.drawLines(cards, xml, "listed", "In the deck");
            this.drawLines(cards, xml, "listedOutside", "Outside the deck");
            if (play) {
                // Only once: loading the page again shows the deck
                history.replaceState(history.state, "", DeckFinder.address(deck));
                buttons.play.click();
            } else if (deck.similar) // coming back from one of them
                this.similar(beside, deck);
        }, error: () => {
            if (request === this.request)
                failed();
        }});
        const last = () => cards.text("This deck could not be loaded. Please try again.");
        // A deck of the wiki that GEMP has no cards of comes with pictures from its deck file. Without one, or for a visitor, it is the list of the page.
        const found = () => load("/deck/found", {id: deck.id}, last);
        deck.listed = !!deck.page && !file && !deck.ready;
        if (mine)
            load("/deck", {deckName: deck.name}, last);
        else if (file)
            load("/deck/wiki", {file: deck.file}, () => {
                deck.listed = true;
                deck.file = null;
                found();
            });
        else
            found();
    }

    copyLink(deck, said) {
        const link = location.origin + GEMP_UI_ROOT + DeckFinder.address(deck);
        const byHand = () => said.empty().append($("<input type='text' readonly aria-label='Link to this deck'>").val(link)).children("input").focus().select();
        if (navigator.clipboard && navigator.clipboard.writeText)
            navigator.clipboard.writeText(link).then(() => said.text("Link copied."), byHand);
        else
            byHand();
    }

    /** The public decks closest to the one that is being built. */
    likeMine() {
        // Asked for again while something else was shown: "Back" still leads to the list as it was left
        const left = this.trail.length ? this.left : null;
        this.trail = [];
        this.go(() => {
            this.request++;
            this.blank("Decks like the one you are building", "Your deck is only looked at for this. Nobody else sees it.");
            const beside = $("<div class='df-beside'></div>").appendTo(this.deck);
            this.similar(beside, null);
        });
        this.left = left || this.left;
    }

    static contents(xml) {
        const ids = (tag) => $(xml.getElementsByTagName(tag)).map(function () { return this.getAttribute("blueprintId"); }).get().join(",");
        return ids("card") + "|" + ids("cardOutsideDeck");
    }

    /** deck: one that is shown; null for the one that is being built */
    similar(box, deck) {
        const request = this.request, said = $("<p class='df-said' role='status'>Searching...</p>");
        if (deck)
            deck.similar = true;
        box.empty().append(...(deck ? [$("<h3 tabindex='-1'>Similar decks</h3>")] : []), said);
        // A player's own deck is never part of an address
        const own = !deck ? this.page.own() : deck.kind === "mine" ? DeckFinder.contents(deck.xml) : null;
        $.ajax({type: own === null ? "GET" : "POST", url: GEMP_SERVER + "/deck/similar", cache: false, dataType: "json",
            data: own === null ? {id: deck.id} : {deckContents: own, participantId: getUrlParam("participantId")}, success: (answer) => {
                if (request !== this.request)
                    return;
                said.text(answer.decks.length ? "The closest first. Cards that everybody plays count little."
                    : !answer.side ? "Put cards of one side into the deck first." : "No other deck has cards of this one.");
                answer.decks.forEach((other) => box.append(this.similarRow(other, deck)));
                box.children("h3").focus();
            }, error: () => {
                if (request === this.request)
                    said.text("The decks could not be searched. Please try again.");
            }});
    }

    similarRow(other, deck) {
        const has = other.more.map((card) => (card.count > 1 ? card.count + "x " : "") + card.title), few = 6;
        const row = $("<div class='df-like'></div>").append($("<button type='button' class='df-row'></button>").append($("<b></b>").text(other.name), $("<span></span>").text(DeckFinder.about(other)),
            $("<strong></strong>").text(other.shared + " of its " + other.cards + " cards are in " + (deck ? "this deck" : "your deck"))).click(() => this.open(other)));
        if (has.length) {
            const text = $("<p></p>").text("It also has: " + has.slice(0, few).join(", ") + (has.length > few ? " " : "."));
            if (has.length > few)
                text.append($("<button type='button' class='df-all'></button>").text("and " + (has.length - few) + " more").click(() => text.text("It also has: " + has.join(", ") + ".").attr("tabindex", "-1").focus()));
            row.append(text);
        }
        return row;
    }

    static wikiPage(title) {
        return "https://wiki.swccg.com/" + encodeURIComponent(title.replace(/ /g, "_"));
    }

    /** The cards of a wiki page by name, each a link to its own page. */
    drawLines(box, xml, tag, heading) {
        const list = $("<ul class='df-lines'></ul>");
        let all = 0;
        $(xml.getElementsByTagName(tag)).each(function () {
            const count = Number(this.getAttribute("count")), title = this.getAttribute("title"), page = this.getAttribute("page");
            all += count;
            list.append($("<li></li>").append($("<span></span>").text(count + "x "), page ? $("<a target='_blank' rel='noopener'></a>").attr("href", DeckFinder.wikiPage(page)).text(title)
                : $("<span></span>").text(title + " (not known which card)")));
        });
        if (all)
            box.append($("<h3></h3>").text(heading + ": " + all), list);
    }

    /** What the player had and GEMP does not, or not in that version. */
    drawOthers(box, xml) {
        const say = (tag, text) => {
            const lines = $(xml.getElementsByTagName(tag)).map(function () { return text(this); }).get();
            return lines.length > 12 ? lines.slice(0, 12).join(", ") + " and " + (lines.length - 12) + " more" : lines.join(", ");
        };
        const missing = say("missingCard", (card) => (card.getAttribute("count") > 1 ? card.getAttribute("count") + "x " : "") + card.getAttribute("title"));
        const unread = say("unreadCard", (card) => card.getAttribute("title")), wrong = say("otherSideCard", (card) => card.getAttribute("title"));
        const newer = say("newerText", (card) => card.getAttribute("title"));
        const others = say("standIn", (card) => card.getAttribute("played"));
        if (missing)
            box.append($("<p class='df-other'></p>").text("Not in GEMP yet: " + missing + "."));
        if (unread)
            box.append($("<p class='df-other'></p>").text("Nobody could tell which card this is: " + unread + "."));
        if (wrong)
            box.append($("<p class='df-other'></p>").text("Listed, but of the other side: " + wrong + "."));
        if (newer)
            box.append($("<p class='df-other'></p>").text("The list has an older text of these cards. They are here with the text that was in force on the day of the deck: " + newer + "."));
        if (others)
            box.append($("<p class='df-other'></p>").text("Played in a version that GEMP doesn't have, shown in the closest one: " + others + "."));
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

/** From a found deck to a game: against the computer, or at a table for a friend, each side with a deck of the finder. */
class DeckPlay {
    constructor(finder, deck, box) {
        this.finder = finder;
        this.deck = deck;
        this.box = box.empty().append($("<h3 tabindex='-1'>Play this deck</h3>"));
        this.said = $("<p class='df-said' role='status'></p>");
        this.request = finder.request;
        deck.similar = false;
        box.children("h3").focus();
        if (finder.member === false) {
            this.signIn();
            return;
        }
        this.box.append(this.said.text("Loading..."));
        this.ask("", (answer) => {
            this.said.text("");
            if (answer.problem)
                this.said.text(answer.problem);
            else
                this.form(answer);
        });
    }

    signIn() {
        this.box.children(":not(h3)").remove();
        this.box.append($("<p></p>").append($("<a class='df-go'>Sign in to play</a>").attr("href", "index.html?return=" + encodeURIComponent(this.finder.page.address ? GEMP_UI_ROOT + DeckFinder.address(this.deck, true) : location.pathname + location.search))));
    }

    /** Whether the page still shows this. */
    here() {
        return this.request === this.finder.request && this.box.children("h3").text() === "Play this deck";
    }

    failed(xhr, text) {
        if (xhr.status === 401)
            this.signIn();
        else
            this.said.text(text);
    }

    ask(words, use) {
        const mine = this.asked = (this.asked || 0) + 1;
        $.ajax({type: "GET", url: GEMP_SERVER + "/deck/play", cache: false, dataType: "json", data: {id: this.deck.id, words: words, participantId: getUrlParam("participantId")}, success: (answer) => {
            if (this.here() && mine === this.asked)
                use(answer);
        }, error: (xhr) => {
            if (this.here() && mine === this.asked)
                this.failed(xhr, "The decks could not be loaded. Please try again.");
        }});
    }

    static radio(name, value, label) {
        return $("<label class='df-pick'></label>").append($("<input type='radio'>").attr({name: name, value: value}), label);
    }

    static versions(cards) {
        return (cards.length === 1 ? "One card is" : cards.length + " cards are") + " played in another version, because GEMP doesn't have the one in the list: see below.";
    }

    form(answer) {
        const against = $("<fieldset></fieldset>").append($("<legend>Against</legend>")), field = (id, label, input) => $("<div class='df-field'></div>").append($("<label></label>").attr("for", id).text(label), input.attr("id", id));
        if (answer.bots)
            against.append(DeckPlay.radio("df-against", "bot", $("<span>The computer</span>")));
        against.append(DeckPlay.radio("df-against", "person", $("<span>A friend</span>")));
        this.skill = $("<select><option value='BEGINNER'>Beginner</option><option value='ADVANCED'>Advanced</option><option value='RANDO'>Elite</option></select>");
        this.friend = $("<input type='text' maxlength='100' autocomplete='off'>");
        this.skillField = field("df-skill", "How strong the computer plays", this.skill);
        this.friendField = field("df-friend", "Your friend's name in GEMP (leave it empty, and anybody can join)", this.friend);
        const words = $("<input type='text' maxlength='100' autocomplete='off' placeholder='Player, event, year or deck'>");
        this.others = $("<fieldset class='df-others'></fieldset>");
        this.start = $("<button type='button' class='df-go'></button>").click(() => this.play());
        if (answer.standIns.length)
            this.box.append($("<p class='df-other'></p>").text(DeckPlay.versions(answer.standIns)));
        this.box.append(against, this.skillField, this.friendField, this.dayShields(answer.shields), this.others, field("df-other-words", "Look for another deck for the other side", words), this.said, $("<div class='df-buttons'></div>").append(this.start),
            $("<p class='df-small'>Neither deck is saved among your decks. To keep this one, open it in the deck builder and save it there.</p>"));
        against.find("input").change(() => this.choose()).first().attr("checked", "checked");
        this.choose();
        this.draw(answer.others);
        words.bind("input", () => {
            clearTimeout(this.typing);
            this.typing = setTimeout(() => this.ask(words.val().trim(), (found) => this.draw(found.others)), 350);
        });
    }

    /** The Defensive Shields of the deck's own day, for this one game: which, and a box to tick. */
    dayShields(shields) {
        this.shields = $("<input type='checkbox'>");
        if (!shields)
            return $();
        if (shields.problem || !shields.cards.length)
            return $("<p class='df-small'></p>").text(shields.problem || "This deck's list has every Defensive Shield that GEMP knows was legal then.");
        const list = (names) => names.join(", ") + ".";
        return $("<div class='df-shields'></div>").append($("<label class='df-pick'></label>").append(this.shields, $("<span></span>").text("Add the Defensive Shields legal " + (/^\d/.test(shields.day) ? "on " : "in ") + shields.day
                + " that the list doesn't have (" + shields.cards.length + "). The other deck gets those of its own day.")),
            $("<details></details>").append($("<summary></summary>").text("Which ones"), $("<p class='df-small'></p>").text(list(shields.cards.map((card) => card.title)) + " It is not known whether the player had them."),
                shields.unsure.length ? $("<p class='df-small'></p>").text("Left out, because it is not known whether they were legal then: " + list(shields.unsure)) : ""));
    }

    against() {
        return this.box.find("input[name=df-against]:checked").val();
    }

    choose() {
        const bot = this.against() === "bot";
        this.skillField.toggle(bot);
        this.friendField.toggle(!bot);
        this.start.text(bot ? "Start the game" : "Open the table");
    }

    /** The decks for the other side; the first one is chosen. */
    draw(others) {
        this.others.empty().append($("<legend></legend>").text("Deck for the other side"));
        let last = null;
        others.forEach((other, i) => {
            const from = {event: "From the same event", year: "From the same year"}[other.same] || (last ? "From other years" : "");
            if (from !== last && from)
                this.others.append($("<p class='df-from'></p>").text(from));
            last = from || "none";
            const pick = DeckPlay.radio("df-other", other.id, $("<span></span>").append($("<b></b>").text(other.name), $("<span></span>").text(DeckFinder.about(other)
                + (other.standIns.length ? " · " + (other.standIns.length === 1 ? "one card" : other.standIns.length + " cards") + " in another version" : ""))));
            if (!i)
                pick.children("input").attr("checked", "checked");
            this.others.append(pick);
        });
        if (!others.length)
            this.others.append($("<p></p>").text("No deck that can be played fits. Try other words."));
        this.start.prop("disabled", !others.length);
    }

    /** For a hall that is open beside this page: this page goes to the game itself (hallUi.js, openUnlessRematch). */
    static note(gameId) {
        try {
            if (gameId === false)
                localStorage.removeItem("gemp.rematch");
            else
                localStorage.setItem("gemp.rematch", JSON.stringify({at: Date.now(), gameId: gameId}));
        } catch (e) { /* then the hall opens it as well */ }
    }

    play() {
        const bot = this.against() === "bot", friend = this.friend.val().trim(), stay = this.finder.page.own;
        this.start.prop("disabled", true);
        this.said.text(bot ? "Starting the game..." : "Opening the table...");
        if (bot)
            DeckPlay.note(null);
        const refused = (say) => {
            if (bot)
                DeckPlay.note(false);
            this.start.prop("disabled", false);
            say();
        };
        $.ajax({type: "POST", url: GEMP_SERVER + "/deck/play", cache: false, dataType: "json", data: {id: this.deck.id, other: this.others.find("input:checked").val(), against: bot ? "bot" : "person",
            aiSkill: this.skill.val(), shields: this.shields[0].checked, friend: bot ? "" : friend, participantId: getUrlParam("participantId")}, success: (answer) => {
                if (answer.problem) {
                    refused(() => this.said.text(answer.problem));
                    return;
                }
                this.box.children(":not(h3, .df-said, .df-buttons)").remove();
                const next = this.start.parent().empty(), who = getUrlParam("participantId");
                if (bot) {
                    DeckPlay.note(answer.gameId);
                    const url = GEMP_UI_ROOT + "game.html?gameId=" + encodeURIComponent(answer.gameId) + (who ? "&participantId=" + encodeURIComponent(who) : "");
                    this.said.text("Your game has started. Format: " + answer.format + ".");
                    // The deck builder may have a deck that isn't saved: it stays open
                    next.append($("<a class='df-go'>Go to the game</a>").attr("href", url).attr("target", stay ? "_blank" : "_self"));
                    if (!stay)
                        this.finder.page.leave(url);
                } else {
                    this.said.text("Your table is open. Format: " + answer.format + ". " + (friend ? friend + " can join it" : "Anybody can join it") + " in the Game Hall and play the deck you chose for the other side, or one of their own. Wait there, so that the table stays open.");
                    next.append($("<button type='button' class='df-go'>Go to the Game Hall</button>").click(goToHall));
                }
                next.children().first().focus();
            }, error: (xhr) => refused(() => this.failed(xhr, "The server did not answer. Look in the Game Hall before you try again."))});
    }
}
DeckFinder.FILTERS = ["year", "type", "event", "player", "card", "side", "start", "format", "kind", "words"];
DeckFinder.ALL = {year: "All years", type: "All kinds", event: "All events", player: "All players", side: "Both sides", start: "Anything", format: "All formats", kind: "All decks"};
DeckFinder.NAMES = {type: {world: "Worlds", continental: "Continental", national: "National", regional: "Regional", state: "State", major: "Other major event", online: "Online",
        local: "Local tournament", retro: "Retro", other: "Other", strategy: "Not from an event"}, side: {DARK: "Dark Side", LIGHT: "Light Side"}, kind: {tournament: "Tournaments", league: "Leagues", sample: "Sample decks", mine: "My decks", wiki: "Decklists of the wiki"}};
if (typeof window !== "undefined")
    window.DeckFinder = DeckFinder;
if (typeof module !== "undefined")
    module.exports = DeckFinder;
