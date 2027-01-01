/**
 * DeckArt: the layout "Art" of the deck builder (deckWorkbench.js). The page is the same, with every button and filter it
 * has; here are only the things that Art adds: the deck as stacks by type, as pictures or as a list, a field that adds
 * cards by name, the numbers behind a button, and halves that keep the width the player gave them.
 */
class DeckArt {
    constructor(bench) {
        this.bench = bench;
        this.ui = bench.ui;
        this.mode = DeckArt.saved("mode") || (bench.phone ? "list" : "stacks");
        this.numbers = false;
        this.build();
    }

    static saved(name, value) {
        try {
            if (value === undefined)
                return localStorage.getItem("gemp-deckbuilder-art-" + name);
            localStorage.setItem("gemp-deckbuilder-art-" + name, value);
        } catch (e) { /* storage not available: it holds for this visit */ }
        return null;
    }

    build() {
        const make = DeckArt.make;
        this.bar = make("div", "artBar");
        if (this.bench.phone) {   // the name of the deck stands in the menu too, which is closed
            const name = this.bar.appendChild(make("h2", "artName")), shown = document.getElementById("editingDeck") || this.ui.manageDecksDiv.find("#editingDeck")[0], tell = () => name.textContent = shown.textContent;
            new MutationObserver(tell).observe(shown, {childList: true, characterData: true, subtree: true});
            tell();
        }
        const adding = this.bar.appendChild(make("div", "artAdd"));
        this.input = adding.appendChild(make("input", "", {type: "text", id: "artAddName", autocomplete: "off", autocapitalize: "off", spellcheck: "false", maxlength: "60", enterkeyhint: "done", role: "combobox",
            "aria-expanded": "false", "aria-controls": "artFound", "aria-label": "Add a card by name: type some letters, then Enter. A number first adds that many", placeholder: "Add by name: 2 luke, then Enter"}));
        this.found = adding.appendChild(make("div", "", {id: "artFound", role: "listbox", "aria-label": "Cards with this name"}));
        this.found.hidden = true;
        this.said = adding.appendChild(make("span", "onlySaid", {role: "status"}));
        this.modes = this.bar.appendChild(make("div", "artChoice", {role: "group", "aria-label": "Show the deck as"}));
        [["stacks", "Stacks"], ["pictures", "Pictures"], ["list", "List"]].forEach(([id, text]) => this.modes.appendChild(make("button", "", {type: "button", "data-mode": id}, text)));
        this.zones = this.bar.appendChild(make("div", "artChoice", {role: "group", "aria-label": "New cards go"}));
        [["deck", "In deck"], ["outside", "Outside"], ["maybe", "Maybe"]].forEach(([id, text]) => {
            if (id !== "maybe" || this.ui.extras)
                this.zones.appendChild(make("button", "", {type: "button", "data-zone": id}, text));
        });
        this.numbersBut = this.bar.appendChild(make("button", "artNumbers", this.bench.phone ? {type: "button"} : {type: "button", "aria-pressed": "false"}, "Numbers and test hand"));
        this.ui.deckDiv.append(this.bar);
        if (this.bench.phone)
            this.buildPhone();
        this.find = new DeckArtFind(this);

        this.bar.addEventListener("click", (event) => {
            const button = event.target.closest("button");
            event.stopPropagation();   // the page closes a card's details, and more, on any click
            if (!button)
                return;
            if (button === this.numbersBut && this.bench.phone)
                this.bench.open("numbers");
            else if (button === this.numbersBut) {
                this.numbers = !this.numbers;
                button.setAttribute("aria-pressed", String(this.numbers));
                this.ui.layoutUI(true);
            } else if (button.dataset.mode) {
                DeckArt.saved("mode", this.mode = button.dataset.mode);
                this.bench.refresh();
            } else if (button.dataset.zone) {
                this.ui.selectionFunc = button.dataset.zone === "maybe" ? this.ui.addCardToMaybeAndLayout : button.dataset.zone === "outside" ? this.ui.addCardToOutsideDeckAndLayout : this.ui.addCardToDeckAndLayout;
                this.bench.extras.tell();
                this.bench.refresh();
            }
        });
        this.buildAdding();
        this.buildCards();
        // the tournament decks have a button of their own
        const finder = $("<button type='button' title='Tournament decks and other public decks' data-word='Find decks' class='artOnly'><span class='ui-icon ui-icon-search'></span></button>").button();
        finder.click(() => this.ui.openDeckFinder(false));
        this.ui.manageDecksDiv.children("[title='Sample decks']").after(finder);
        $("#auto-zoom-toggle", this.ui.manageDecksDiv).attr({"data-word": "Zoom", "data-tip": "Large picture of the card under the mouse"});
        const find = this.ui.findInDeck;
        if (find && !find.button) {   // a line of its own in the other layouts, here behind a button as on a touch screen
            find.button = $("<button type='button' title='Find in this deck' data-word='Find in deck' class='artOnly' aria-expanded='false'><span class='ui-icon ui-icon-zoomin'></span></button>").button().click(() => find.toggle());
            this.ui.manageDecksDiv.append(find.button);
            this.findHere = find;
        }
        const all = () => document.body.classList.toggle("artAll", !!this.on && $("#collectionSelect").val() === "default");
        $("#collectionSelect").change(all);
        this.tellAll = all;
    }

    static make(tag, className, attributes, text) {
        const element = SearchPicker.element(tag, className, attributes || {});
        if (text)
            element.textContent = text;
        return element;
    }

    /** On a phone: Save and all the other buttons at the bottom, and the deck as a strip while cards are looked for. */
    buildPhone() {
        const tabs = this.bench.tabs[0], button = (text, run) => {
            const made = tabs.appendChild(DeckArt.make("button", "artOnly", {type: "button"}, text));
            made.addEventListener("click", (event) => { event.stopPropagation(); run(); });
            return made;
        };
        button("Save", () => this.ui.manageDecksDiv.children("[title='Save deck']").click());
        this.menuBut = button("Menu", () => this.menu(!document.body.classList.contains("artMenu")));
        this.menuBut.setAttribute("aria-expanded", "false");
        document.addEventListener("click", (event) => {
            if (document.body.classList.contains("artMenu") && !(event.target.closest("#manageDecks") && event.target.closest("select, #editingDeck, [title=Undo], [title=Redo]")))
                this.menu(false);
        }, true);
        const find = this.ui.findInDeck;
        if (find && find.button)
            find.button.click(() => this.on && this.bench.open("deck"));
        this.strip = DeckArt.make("button", "artStrip artOnly", {type: "button", "aria-label": "Show the deck"});
        this.strip.addEventListener("click", () => this.bench.open("deck"));
        document.body.append(this.strip);
    }

    menu(on) {
        // the click that closes it comes first; its own button must not open it again
        if (!on)
            this.menuClosed = Date.now();
        else if (Date.now() - (this.menuClosed || 0) < 50)
            return;
        document.body.classList.toggle("artMenu", on);
        this.menuBut.setAttribute("aria-expanded", String(on));
    }

    drawStrip() {
        const rows = this.bench.groups(this.bench.rows).flatMap((g) => g.rows).concat(this.bench.outside), left = this.strip.scrollLeft;
        this.strip.textContent = "";
        rows.forEach((row) => {
            const card = this.bench.titles[row.id], part = this.strip.appendChild(DeckArt.make("span"));
            part.appendChild(DeckArt.make("img", "", {alt: "", draggable: "false", src: card ? card.imageUrl : ""}));
            if (row.count > 1)
                part.appendChild(DeckArt.make("b", "", {}, String(row.count)));
        });
        this.strip.scrollLeft = left;
        const had = document.body.classList.contains("artHasStrip"), has = rows.length > 0;
        document.body.classList.toggle("artHasStrip", has);
        if (had !== has)
            setTimeout(() => this.ui.layoutUI(true));
    }

    /** How many of each card there are, in the deck and outside it, and in the Maybe pile while cards go there. */
    counts() {
        const deck = this.ui.snapshotDeck(), all = {};
        deck.deck.concat(deck.outside, this.bench.extras.chosen() ? deck.maybe : []).forEach((card) => {
            const id = Card.NormalizeBlueprintId(card.blueprintId);
            all[id] = (all[id] || 0) + 1;
        });
        return all;
    }

    /** Takes one of a card back, first from where new cards go. */
    takeOne(id) {
        const same = (i, element) => Card.NormalizeBlueprintId($(element).data("card").blueprintId) === Card.NormalizeBlueprintId(id);
        const maybe = this.bench.extras.chosen() ? $(".cardInMaybe").filter(same) : $();
        if (maybe.length)
            return this.ui.extras.remove(maybe.last());
        const outside = $(".cardOutsideDeck").filter(same), deck = $(".cardInDeck").filter(same);
        const from = outside.length && (!deck.length || this.ui.selectionFunc === this.ui.addCardToOutsideDeckAndLayout) ? outside : deck;
        if (from.length)
            this.ui.removeCardFromDeckOrOutsideDeck(from.last());
    }

    /** Called when the player goes to Art or leaves it. */
    show(on) {
        if (this.on === on)
            return;
        this.on = on;
        document.body.classList.toggle("deckArt", on);
        this.bar.hidden = !on;
        this.tellAll();
        this.find.show(on);
        if (this.findHere) {
            this.findHere.shown = !on || this.findHere.field.val() !== "";
            this.findHere.button.attr("aria-expanded", String(this.findHere.shown)).toggleClass("deckChosen", this.findHere.shown);
        }
        this.ui.normalCollectionGroup.maxCardHeight = on ? 300 : 200;
        if (on && this.ui.panes && !this.bench.touch) {
            const kept = parseFloat(DeckArt.saved("width"));
            this.ui.panes.sizePane("east", Math.round(innerWidth * (kept > 0.2 && kept < 0.8 ? kept : innerWidth < 1500 ? 0.5 : 0.46)));
        }
        if (on && !this.bench.touch)
            this.find.title.focus({preventScroll: true});   // finding a card is what comes first
    }

    /** The line between the halves was moved. */
    resized() {
        if (this.on && !this.bench.touch)
            DeckArt.saved("width", (this.ui.collectionDiv.outerWidth() / innerWidth).toFixed(3));
    }

    // ---- the deck ----

    /** The stacks or the pictures, in the box of the list; its rows are the same for "Find in this deck" and the keyboard. */
    draw() {
        const bench = this.bench, box = bench.list, scroll = box.scrollTop(), focus = bench.focusIn(box);
        const zone = this.ui.selectionFunc === this.ui.addCardToOutsideDeckAndLayout ? "outside" : bench.extras.chosen() ? "maybe" : "deck";
        this.zones.querySelectorAll("button").forEach((button) => button.setAttribute("aria-pressed", String(button.dataset.zone === zone)));
        this.modes.querySelectorAll("button").forEach((button) => button.setAttribute("aria-pressed", String(button.dataset.mode === this.mode)));
        box.toggleClass("artList", this.mode === "list");
        this.find.counted();
        if (this.strip)
            this.drawStrip();
        if (this.mode === "list")
            return bench.drawList();
        const all = $("<div></div>").addClass(this.mode === "stacks" ? "artStacks" : "artPictures");
        const group = (name, rows, where) => {
            if (!rows.length)
                return;
            const part = $("<section></section>").append($("<h3></h3>").text(name + " ").append($("<span></span>").text(bench.total(rows)))), cards = $("<div class='artCards'></div>").appendTo(part);
            let before = null;
            rows.forEach((row) => {
                const card = bench.titles[row.id] || {}, wide = bench.name(row.id).attr("data-horizontal") === "true", title = bench.title(row.id);
                const button = $("<button type='button' class='cardHint' data-do='less'></button>").attr({value: row.id, "data-horizontal": String(wide),
                    "aria-label": title + ", " + row.count + (where === "deck" ? " in the deck" : where === "outside" ? " outside the deck" : " in the Maybe pile") + ". Takes one out"});
                button.append($("<img alt='' loading='lazy' draggable='false'>").attr("src", card.imageUrl));
                if (row.count > 1)
                    button.append($("<b></b>").text(row.count));
                cards.append($("<div class='deckRow artCard'></div>").toggleClass("artWide", wide).toggleClass("artUnderWide", before === true).attr({"data-id": row.id, "data-in": where}).data("card", card).append(button));
                before = wide;
            });
            all.append(part);
        };
        bench.groups(bench.rows).forEach((g) => group(g.name, g.rows, "deck"));
        group("Outside the deck", bench.groups(bench.outside).flatMap((g) => g.rows), "outside");
        group("Maybe pile", bench.groups(bench.maybe).flatMap((g) => g.rows), "maybe");
        box.empty().append(all);
        if (bench.rows.length + bench.outside.length + bench.maybe.length === 0 && this.ui._joinFix == null)
            all.append(this.start());
        box.scrollTop(scroll);
        bench.focusAgain(box, focus);
        if (this.ui.findInDeck != null)
            this.ui.findInDeck.mark();
    }

    /** An empty deck: the ways to begin. */
    start() {
        const box = $("<div class='artStart'><h3>Start a deck</h3><p></p></div>");
        box.children("p").text(this.bench.phone ? "Find a card and tap it. Or begin with a deck there is:" : "Find a card at the side and click it, or add cards by name above. Or begin with a deck there is:");
        [["Open a sample deck", () => this.ui.loadLibraryDeckList()], ["Find a tournament deck", () => this.ui.openDeckFinder(false)], ["Open one of my decks", () => this.ui.loadDeckList()]].forEach(([text, run]) =>
            box.append($("<button type='button'></button>").text(text).click((event) => { event.stopPropagation(); run(); })));
        return box;
    }

    /** A right click, or a finger that stays on a card, shows its details; a click takes one out, as in Classic. */
    buildCards() {
        this.reading(this.bench.list[0], ".artCard", (row) => this.bench.titles[row.dataset.id]);
    }

    reading(box, selector, cardOf) {
        const open = (row) => {
            const card = cardOf(row);
            if (card)
                this.bench.showCard(card);
        };
        let held = null, done = false;
        const stop = () => clearTimeout(held);
        box.addEventListener("contextmenu", (event) => {
            const row = event.target.closest(selector);
            if (!row)
                return;
            event.preventDefault();
            event.stopPropagation();
            stop();
            if (!done)
                open(row);
            done = event.pointerType === "touch";
        });
        box.addEventListener("pointerdown", (event) => {
            const row = event.target.closest(selector);
            done = false;
            stop();
            if (row && event.pointerType !== "mouse")
                held = setTimeout(() => { done = true; open(row); }, 500);
        });
        ["pointerup", "pointercancel"].forEach((name) => box.addEventListener(name, stop));
        box.addEventListener("scroll", stop);
        box.addEventListener("click", (event) => {
            if (done) {
                done = false;
                event.preventDefault();
                event.stopPropagation();
            }
        }, true);
    }

    // ---- adding by name ----

    /** "2 luke", "luke 2" and "2x luke": how many, and the name. A number alone is part of a name ("4-LOM", "Tempest 1"). */
    static asked(text) {
        text = String(text).trim();
        const before = /^([1-9])\s*x?\s+(\S.*)$/i.exec(text), after = /^(.*\S)\s+x([1-9])$/i.exec(text) || /^(.*\S)\s+([1-9])x$/i.exec(text);
        return before ? {count: +before[1], name: before[2]} : after ? {count: +after[2], name: after[1]} : {count: 1, name: text};
    }

    /** The best answers first: names that begin with what was typed, then names with a word that does, then the rest. */
    static order(cards, name) {
        const typed = SearchPicker.words(name).join(" "), rank = (card) => {
            const title = SearchPicker.words(card.title).join(" ");
            return title === typed ? 0 : title.startsWith(typed) ? 1 : (" " + title).includes(" " + typed) ? 2 : 3;
        };
        return cards.map((card, i) => ({card, i, r: rank(card)})).sort((a, b) => a.r - b.r || a.card.title.length - b.card.title.length || a.i - b.i).map((x) => x.card);
    }

    buildAdding() {
        this.cards = [];
        this.at = 0;
        this.input.addEventListener("input", () => {
            clearTimeout(this.waiting);
            this.waiting = setTimeout(() => this.look(), 160);
        });
        this.input.addEventListener("keydown", (event) => {
            event.stopPropagation();   // no hotkey while a name is typed
            if (event.key === "ArrowDown" || event.key === "ArrowUp") {
                event.preventDefault();
                if (this.cards.length)
                    this.at = (this.at + (event.key === "ArrowDown" ? 1 : this.cards.length - 1)) % this.cards.length;
                this.drawFound();
            } else if (event.key === "Enter") {
                event.preventDefault();
                clearTimeout(this.waiting);
                if (this.shownFor === this.input.value.trim() && !this.loading)
                    this.take(this.at);
                else {
                    this.enter = true;   // typed faster than the server answers: added when it does
                    this.look();
                }
            } else if (event.key === "Escape")
                this.close();
        });
        this.input.addEventListener("blur", () => { this.found.hidden = true; this.input.setAttribute("aria-expanded", "false"); });
        this.input.addEventListener("focus", () => this.drawFound());
        this.found.addEventListener("mousedown", (event) => event.preventDefault());   // the field keeps the cursor
        this.found.addEventListener("click", (event) => {
            const row = event.target.closest("[data-at]");
            if (row)
                this.take(+row.dataset.at);
        });
    }

    close() {
        this.input.value = "";
        this.shownFor = "";
        this.cards = [];
        this.enter = false;
        this.drawFound();
    }

    /** The search of the page itself, in the format and the collection chosen there, by title only. */
    look() {
        const typed = this.input.value.trim(), name = DeckArt.asked(typed).name, turn = this.turn = (this.turn || 0) + 1;
        if (name.length < 2) {
            this.shownFor = typed;
            this.cards = [];
            this.enter = this.loading = false;
            return this.drawFound();
        }
        const side = $("#sideSelect").val(), format = $("#formatSelect").val();
        const filter = ("product:card" + (side ? " side:" + side : "") + (format ? " format:" + format : "") + this.ui.cardFilter.getTextParams("name", name) + " sort:name").trim();
        const failed = () => {
            if (turn !== this.turn)
                return;
            this.loading = this.enter = false;
            this.say("The cards could not be loaded. Try again.");
        };
        this.loading = true;
        this.ui.comm.getCollection(this.ui.collectionType, filter, 0, 60, (xml) => {
            if (turn !== this.turn)
                return;
            this.loading = false;
            this.shownFor = typed;
            this.cards = DeckArt.order([...xml.getElementsByTagName("card")].map((card) => ({id: card.getAttribute("blueprintId"), title: (card.getAttribute("title") || "").replace(/<[^>]*>/g, ""), full: card.getAttribute("title"),
                testing: card.getAttribute("testingText"), back: card.getAttribute("backSideTestingText"), wide: card.getAttribute("horizontal")})), name).slice(0, 7);
            this.at = 0;
            this.bench.ask(this.cards.map((card) => DeckNumbers.bare(card.id)).filter((id, i, all) => !this.bench.asked[id] && all.indexOf(id) === i));
            this.drawFound();
            if (this.enter) {
                this.enter = false;
                this.take(0);
            }
        }, PickerSettings.errors(failed));
    }

    drawFound() {
        const wanted = DeckArt.asked(this.input.value), open = document.activeElement === this.input && wanted.name.length > 1 && this.shownFor === this.input.value.trim();
        this.found.hidden = !open;
        this.input.setAttribute("aria-expanded", String(open));
        this.found.textContent = "";
        this.cards.forEach((card, i) => {
            const row = this.found.appendChild(SearchPicker.element("div", i === this.at ? "artAt" : "", {role: "option", id: "artFound" + i, "data-at": i, "aria-selected": String(i === this.at)}));
            const picture = row.appendChild(SearchPicker.element("img", "", {alt: "", src: Card.getImageUrl(card.id.replace(/\*$/, ""))}));
            picture.addEventListener("error", () => picture.style.visibility = "hidden");
            row.appendChild(SearchPicker.element("span", "")).textContent = card.title;
            const set = this.ui.setPicker && this.ui.setPicker.sets[card.id.split("_")[0]];
            row.appendChild(SearchPicker.element("small", "")).textContent = (set ? set.name : "") + (i === this.at ? (set ? " · " : "") + "Enter adds " + wanted.count : "");
        });
        if (open && !this.cards.length)
            this.found.appendChild(SearchPicker.element("p", "")).textContent = "No card in " + $("#formatSelect option:selected").text() + " has this name.";
        if (open && this.cards.length)
            this.input.setAttribute("aria-activedescendant", "artFound" + this.at);
        else
            this.input.removeAttribute("aria-activedescendant");
    }

    take(at) {
        const card = this.cards[at], count = DeckArt.asked(this.input.value).count;
        if (!card)
            return;
        this.close();
        this.put(card, count);
    }

    /** Adds a card to where new cards go. */
    put(card, count) {
        const chosen = this.ui.selectionFunc;
        this.whenKnown(card.id, (facts) => {
            // Defensive Shields start outside the deck, whatever new cards do at the moment
            const shield = !!facts && facts.category === "DEFENSIVE_SHIELD" && chosen === this.ui.addCardToDeckAndLayout, add = shield ? this.ui.addCardToOutsideDeckAndLayout : chosen;
            for (let i = 0; i < count; i++)
                add.call(this.ui, card.id, card.testing, card.back, card.wide, card.full);
            this.say("Added " + count + " " + card.title + (add === this.ui.addCardToOutsideDeckAndLayout ? ", outside the deck" : add === this.ui.addCardToMaybeAndLayout ? ", to the Maybe pile" : "") + ".");
            this.bench.changed();
        });
    }

    /** What kind of card it is comes a moment after its name; the card waits for that, but not for long. */
    whenKnown(id, run, since) {
        const facts = this.bench.factsOf(id), start = since || Date.now();
        if (facts || this.bench.pending === 0 || Date.now() - start > 1500)
            run(facts);
        else
            setTimeout(() => this.whenKnown(id, run, start), 40);
    }

    say(text) {
        this.said.textContent = text;
        this.said.classList.add("artSaid");
        clearTimeout(this.saying);
        this.saying = setTimeout(() => this.said.classList.remove("artSaid"), 2500);
    }
}
if (typeof window !== "undefined")
    window.DeckArt = DeckArt;
