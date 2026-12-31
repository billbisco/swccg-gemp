/**
 * DeckArtFind: finding cards in the layout Art of the deck builder (deckArt.js). It is where building a deck begins: the
 * title on top, the types of cards one press away, and the cards found in one list that goes on while it is scrolled.
 * The filters are the page's own (CardFilter.js). On a computer all of them stand below the title; on a phone they fill
 * the screen when they are asked for.
 */
class DeckArtFind {
    constructor(art) {
        this.art = art;
        this.ui = art.ui;
        this.bench = art.bench;
        this.phone = art.bench.phone;
        this.cards = [];
        this.large = +(DeckArt.saved("size") || 1);
        this.build();
    }

    build() {
        const make = DeckArt.make, box = this.ui.collectionDiv[0];
        this.head = make("div", "artFind", {role: "search", "aria-label": "Find cards"});
        const line = this.head.appendChild(make("div", "artFindLine"));
        this.title = line.appendChild(make("input", "", {type: "search", id: "artTitle", autocomplete: "off", autocapitalize: "off", spellcheck: "false", maxlength: "100", enterkeyhint: "search",
            "aria-label": "Find cards by title", placeholder: "Find a card by title"}));
        this.said = line.appendChild(make("span", "artCount", {role: "status"}));
        this.size = line.appendChild(make("button", "artSize", {type: "button", "aria-label": "Larger or smaller cards", title: "Larger or smaller cards"}, "\u25a6"));
        this.size.addEventListener("click", () => {
            DeckArt.saved("size", this.large = (this.large + 1) % 3);
            this.sized();
        });
        if (this.phone) {
            this.more = line.appendChild(make("button", "artMore", {type: "button", "aria-expanded": "false"}, "Filters"));
            this.more.addEventListener("click", () => this.open(true));
        }
        this.chips = this.head.appendChild(make("div", "artChips"));
        if (this.phone) {
            this.format = this.chips.appendChild(make("button", "artFormat", {type: "button", "aria-haspopup": "dialog"}));
            this.format.addEventListener("click", () => {
                const select = document.getElementById("formatSelect");
                if (select.searchPicker)
                    select.searchPicker.open();
                else
                    this.open(true);
            });
        }
        this.clear = this.chips.appendChild(make("button", "artClear", {type: "button"}, "\u2715 Clear"));
        this.clear.addEventListener("click", () => {
            this.title.value = "";
            $("#resetAllFiltersButton").click();
            this.tell();
        });
        const sides = this.chips.appendChild(make("span", "artChoice", {role: "group", "aria-label": "Side"}));
        [["LIGHT", "Light"], ["DARK", "Dark"]].forEach(([side, text]) => sides.appendChild(make("button", "", {type: "button", "data-side": side}, text)));
        DeckArtFind.TYPES.forEach(([type, text]) => this.chips.appendChild(make("button", "", {type: "button", "data-type": type}, text)));
        this.list = make("div", "artResults", {tabindex: "-1", role: "group", "aria-label": "Cards found"});
        box.append(this.head, this.list);
        if (this.phone) {
            this.done = make("button", "artDone", {type: "button"}, "Show the cards");
            this.done.addEventListener("click", () => this.open(false));
            box.append(this.done);
        }

        const name = $("#nameInput");
        let typing = null;
        this.title.addEventListener("input", () => {
            clearTimeout(typing);
            typing = setTimeout(() => name.val(this.title.value).trigger("change"), 300);
        });
        this.title.addEventListener("keydown", (event) => {
            event.stopPropagation();
            if (event.key === "Enter") {
                clearTimeout(typing);
                name.val(this.title.value).trigger("change");
                if (this.phone)
                    this.title.blur();   // the keyboard goes, the cards are there
            }
        });
        // one press chooses, the next one takes it back
        const choose = (id, value) => $(id).val($(id).val() === value ? "" : value).trigger("change");
        this.chips.addEventListener("click", (event) => {
            const button = event.target.closest("button");
            if (button && button.dataset.type)
                choose("#cardTypeSelect", button.dataset.type);
            else if (button && button.dataset.side)
                choose("#sideSelect", button.dataset.side);
        });
        [this.head, this.list].forEach((part) => part.addEventListener("click", (event) => event.stopPropagation()));
        $("#filterTable").on("change input", () => this.tell());
        $("#filterTable").on("click", "button", () => setTimeout(() => this.tell()));

        this.list.addEventListener("click", (event) => {
            const button = event.target.closest("button"), card = button && this.cards[button.parentNode.dataset.i];
            if (!card)
                return;
            if (button.className === "artLess")
                return this.art.takeOne(card.blueprintId);
            if (document.activeElement === this.title)
                this.title.select();   // the next title takes the place of this one
                this.art.put({id: card.blueprintId, title: card.cardTitle, full: card.cardTitle, testing: card.testingText, back: card.backSideTestingText, wide: card.wide}, 1);
        });
        // the cursor stays in the title, and with it a phone's keyboard, until the list is scrolled
        this.list.addEventListener("mousedown", (event) => event.preventDefault());
        this.list.addEventListener("touchmove", () => document.activeElement === this.title && this.title.blur(), {passive: true});
        if (this.phone && window.visualViewport) {
            ["resize", "scroll"].forEach((what) => visualViewport.addEventListener(what, () => this.keyboard()));
            this.title.addEventListener("focus", () => this.keyboard());
            this.title.addEventListener("blur", () => this.keyboard());
        }
        this.list.addEventListener("scroll", () => this.more40());
        this.art.reading(this.list, ".artFoundCard", (row) => this.cards[row.dataset.i]);

        // the page fills its own box with every answer; Art shows the same cards in its list
        const ui = this.ui, finish = ui.finishCollection;
        ui.finishCollection = () => {
            finish.call(ui);
            if (this.art.on)
                this.first();
        };
        const say = ui.sayCards;
        ui.sayCards = (text) => {
            say.call(ui, text);
            this.said.textContent = text.replace(/\.$/, "");
            if (this.done)
                this.done.textContent = /^\d/.test(text) ? "Show " + text.replace(/\.$/, "") : "Show the cards";
        };
        this.tell();
    }

    /** What the filters say now, also when they were changed below, by a reset or by a deck that was opened. */
    tell() {
        const name = $("#nameInput").val() || "", type = $("#cardTypeSelect").val() || "", side = $("#sideSelect").val() || "";
        if (document.activeElement !== this.title && this.title.value !== name)
            this.title.value = name;
        this.chips.querySelectorAll("[data-type]").forEach((button) => button.setAttribute("aria-pressed", String(type === button.dataset.type || type.startsWith(button.dataset.type + "_"))));
        this.chips.querySelectorAll("[data-side]").forEach((button) => button.setAttribute("aria-pressed", String(side === button.dataset.side)));
        this.clear.hidden = !this.active("#formatSelect").length;
        if (!this.phone)
            return;
        this.format.textContent = $("#formatSelect option:selected").text() + " ▾";
        // how many filters are on that cannot be seen from here
        const hidden = this.active("#formatSelect, #nameInput, #sideSelect, [id=cardTypeSelect]").length;
        this.more.textContent = hidden ? "Filters: " + hidden : "Filters";
        this.more.classList.toggle("artOn", hidden > 0);
    }

    /** The filters that are set, without some of them. */
    active(without) {
        return $("#filterTable").find("select[id$=Select], input[type=text], input[type=number]").not("#sortSelect, #productSelect, [id$=CompareSelect]").not(without).filter((i, field) => field.value !== "" && !$(field).closest("details").length);
    }

    /** On a phone: all the filters over the whole screen, or away again. */
    open(on) {
        document.body.classList.toggle("artFilters", on);
        this.more.setAttribute("aria-expanded", String(on));
        this.tell();
        if (on)
            this.ui.cardFilter.fullFilterDiv.scrollTop(0);
        else
            this.more.focus({preventScroll: true});
    }

    sized() {
        this.list.style.setProperty("--size", (this.phone ? ["23%", "31%", "47%"] : ["96px", "132px", "190px"])[this.large]);
        this.more40();
    }

    /** While a phone's keyboard is up, the title and the cards found have all the room above it. */
    keyboard() {
        const view = visualViewport, wide = innerWidth;
        if (this.wide !== wide)
            this.wide = wide, this.full = 0;
        this.full = Math.max(this.full, innerHeight);
        const up = !!this.art.on && document.activeElement === this.title && view.scale < 1.1 && this.full - view.height > 120, was = document.body.classList.contains("artTyping");
        if (!up && !was)
            return;
        document.body.classList.toggle("artTyping", up);
        this.ui.collectionDiv.css(up ? {top: view.offsetTop, height: view.height, bottom: "auto"} : {top: "", height: "", bottom: ""});
        this.ui.layoutUI(true);
    }

    show(on) {
        const filter = this.ui.cardFilter;
        if (on) {
            this.before = filter.count;
            filter.count = DeckArtFind.PAGE;
        } else if (this.before)
            filter.count = this.before;
        filter.start = 0;
        if (filter.filter != null && this.shown !== undefined)
            filter.getCollection();
        this.shown = on;
        this.sized();
        if (!on && this.phone)
            document.body.classList.remove("artFilters", "artMenu");
        this.tell();
    }

    // ---- the cards ----

    first() {
        const found = [...this.ui.normalCollectionDiv[0].querySelectorAll(".card")].map((element) => $(element));
        // packs and boxes are opened, not added: they stay as they were
        const packs = found.some((card) => !card.hasClass("cardInCollection"));
        document.body.classList.toggle("artPacks", packs);
        this.cards = packs ? [] : found.map((card) => card.data("card"));
        this.total = null;
        this.turn = (this.turn || 0) + 1;
        this.loading = false;
        this.ended = this.cards.length < this.ui.cardFilter.count;
        this.list.textContent = "";
        this.add(0);
        this.list.scrollTop = 0;
        if (!this.cards.length && !packs)
            this.list.appendChild(DeckArt.make("p", "artNone", {}, "No card fits. Take back a filter, or look for fewer letters."));
        this.more40();
    }

    add(from) {
        const mine = this.art.counts();
        for (let i = from; i < this.cards.length; i++) {
            const card = this.cards[i], wide = String(card.blueprintHorizontal != null ? card.blueprintHorizontal : card.horizontal) === "true";
            card.wide = card.blueprintHorizontal != null ? card.blueprintHorizontal : card.horizontal;
            const row = DeckArt.make("div", "artFoundCard" + (wide ? " artWide" : ""), {"data-i": i, "data-id": card.blueprintId});
            const button = row.appendChild(DeckArt.make("button", "cardHint", {type: "button", value: card.blueprintId, "data-horizontal": String(wide)}));
            button.appendChild(DeckArt.make("img", "", {alt: "", loading: "lazy", draggable: "false", src: card.imageUrl}));
            this.list.appendChild(row);
            this.mark(row, card, mine);
        }
        this.bench.ask(this.cards.slice(from).map((card) => DeckNumbers.bare(card.blueprintId)).filter((id, i, all) => !this.bench.asked[id] && all.indexOf(id) === i));
    }

    /** How many of a card are in the deck, and a button to take one back. */
    mark(row, card, mine) {
        const count = mine[Card.NormalizeBlueprintId(card.blueprintId)] || 0, button = row.firstChild;
        row.querySelectorAll("b, .artLess").forEach((old) => old.remove());
        button.setAttribute("aria-label", "Add " + (card.cardTitle || "this card").replace(/<[^>]*>/g, "") + (count ? ", " + count + " chosen" : ""));
        if (count) {
            button.appendChild(DeckArt.make("b", "", {}, String(count)));
            row.appendChild(DeckArt.make("button", "artLess", {type: "button", "aria-label": "Take one back"}, "−"));
        }
    }

    /** The deck changed. */
    counted() {
        const mine = this.art.counts();
        this.list.querySelectorAll(".artFoundCard").forEach((row) => this.mark(row, this.cards[row.dataset.i], mine));
    }

    /** The next cards, when the end of the list comes near. */
    more40() {
        const list = this.list, filter = this.ui.cardFilter;
        if (!this.art.on || this.loading || this.ended || !this.cards.length || list.scrollHeight - list.scrollTop - list.clientHeight > 900)
            return;
        const turn = this.turn, from = this.cards.length;
        this.loading = true;
        const over = () => {
            if (turn === this.turn)
                this.loading = false;
        };
        this.ui.comm.getCollection(this.ui.collectionType, filter.filter, from, DeckArtFind.PAGE, (xml) => {
            if (turn !== this.turn)
                return;
            this.loading = false;
            const cards = [...xml.getElementsByTagName("card")].map((found) => {
                const card = new Card(found.getAttribute("blueprintId"), found.getAttribute("testingText"), found.getAttribute("backSideTestingText"), found.getAttribute("horizontal"), "card", "collection", "player");
                card.cardTitle = found.getAttribute("title");
                return card;
            });
            this.ended = cards.length < DeckArtFind.PAGE;
            this.cards = this.cards.concat(cards);
            this.add(from);
            this.more40();
        }, PickerSettings.errors(over));
    }

    /** Called with the size of its part of the page. */
    place(width, height) {
        const filters = this.ui.cardFilter.fullFilterDiv, head = this.head.offsetHeight;
        let top = head;
        if (!this.phone) {
            const wanted = Math.min($("#filterTable").outerHeight() + 6, Math.max(150, Math.round((height - head) * 0.46)));
            filters.css({left: 6, top: head, width: width - 8, height: wanted});
            top += wanted + 4;
        } else
            filters.css({left: 0, top: 0, width: "100%", height: ""});
        $(this.list).css({top: top, height: Math.max(80, height - top)});
        if (document.body.classList.contains("artPacks")) {
            this.ui.normalCollectionDiv.css({top: top, height: height - top});
            this.ui.normalCollectionGroup.setBounds(5, 0, width, height - top);
        }
        this.more40();
    }
}
DeckArtFind.PAGE = 36;
DeckArtFind.TYPES = [["CHARACTER", "Characters"], ["LOCATION", "Locations"], ["STARSHIP", "Starships"], ["VEHICLE", "Vehicles"], ["WEAPON", "Weapons"], ["DEVICE", "Devices"], ["EFFECT", "Effects"], ["INTERRUPT", "Interrupts"],
    ["OBJECTIVE", "Objectives"], ["DEFENSIVE_SHIELD", "Defensive Shields"], ["ADMIRALS_ORDER", "Admiral's Orders"], ["EPIC_EVENT", "Epic Events"], ["CREATURE", "Creatures"], ["PODRACER", "Podracers"], ["JEDI_TEST", "Jedi Tests"]];
window.DeckArtFind = DeckArtFind;
