/**
 * Help > Format Definitions: every format of the server's format library (GET /hall/formats/json?details=true) with a
 * list beside it, a search by format or card, and card lists as names or pictures. What a format says about a card is
 * asked of the server (GET /hall/formats/cards), whose deck check answers it; this page never works that out itself.
 *
 * Links (hallLinks.js): #format-<code> opens a format, #help/formats?card=<name> asks about a card.
 */
class FormatDefinitionsPage {
    constructor(root, comm) {
        this.root = $(root)[0];
        this.comm = comm;
        this.pictures = false;
        this.open = new Set();
        this.build();
        this.load();
    }

    build() {
        const make = SearchPicker.element;
        const find = this.root.appendChild(make("div", "fd-find", {role: "search"}));
        const label = find.appendChild(make("label", "", {for: "fd-search"}));
        label.textContent = "Find a format, or a card";
        this.input = find.appendChild(make("input", "fd-search", {id: "fd-search", type: "text", maxlength: "60", autocomplete: "off",
            placeholder: "A format's name, or a card's name"}));
        this.input.addEventListener("input", () => this.typed());
        const tools = find.appendChild(make("div", "fd-tools"));
        const pictures = tools.appendChild(make("label", "fd-pictures"));
        const box = pictures.appendChild(make("input", "", {type: "checkbox"}));
        pictures.append(" Card pictures");
        box.addEventListener("change", () => {
            this.pictures = box.checked;
            this.draw();
        });
        const button = (text, run) => {
            const element = tools.appendChild(make("button", "", {type: "button"}));
            element.textContent = text;
            element.addEventListener("click", run);
        };
        button("Open all", () => this.openAll(true));
        button("Close all", () => this.openAll(false));
        this.cardNames = find.appendChild(make("div", "fd-card-names"));
        this.status = find.appendChild(make("div", "fd-status", {role: "status"}));
        this.about = this.root.appendChild(make("div", "fd-about"));
        const columns = this.root.appendChild(make("div", "fd-columns"));
        this.index = columns.appendChild(make("nav", "fd-index", {"aria-label": "Formats"}));
        this.list = columns.appendChild(make("div", "fd-list"));
        this.status.textContent = "Loading the format definitions…";
    }

    load() {
        this.comm.getFormatDefinitions((data) => {
            this.data = data;
            this.status.textContent = "";
            this.draw();
            const waiting = this.waiting;
            this.waiting = null;
            if (waiting)
                waiting();
        }, PickerSettings.errors(() => this.status.textContent = "The format definitions could not be loaded. Try again later."));
    }

    whenLoaded(run) {
        if (this.data)
            run();
        else
            this.waiting = run;
    }

    // ---- searching ----

    typed() {
        this.verdict = null;
        this.draw();
        clearTimeout(this.asking);
        const text = this.input.value.trim(), request = this.request = (this.request || 0) + 1;
        if (text.length < 2) {
            this.drawCardNames([]);
            return;
        }
        this.asking = setTimeout(() => this.comm.getFormatCardNames(text, (names) => {
            if (request === this.request)
                this.drawCardNames(names);
        }, PickerSettings.errors(() => {})), 250);
    }

    drawCardNames(names) {
        this.cardNames.textContent = "";
        if (!names.length)
            return;
        this.cardNames.append("What the formats say about the card: ");
        names.forEach((name) => {
            const button = this.cardNames.appendChild(SearchPicker.element("button", "fd-card-name", {type: "button"}));
            button.textContent = name;
            button.addEventListener("click", () => this.askCard(name));
        });
    }

    askCard(name) {
        const request = this.request = (this.request || 0) + 1;
        clearTimeout(this.asking);
        this.input.value = name;
        this.drawCardNames([]);
        this.status.textContent = "Asking about " + name + "…";
        this.comm.getFormatsOfCard(name, (verdict) => this.whenLoaded(() => {
            if (request !== this.request)
                return;
            this.verdict = verdict;
            this.status.textContent = "";
            this.shown = null;
            this.draw();
            this.input.scrollIntoView({block: "nearest"});
            GempLinks.setLink("#help/formats?" + GempLinks.buildQuery({card: name}));
        }), PickerSettings.errors(() => {
            if (request === this.request)
                this.status.textContent = "No card with this name was found.";
        }));
    }

    // ---- drawing ----

    /** The formats to show, in the order of their families. */
    formats() {
        const families = [...new Set(FormatPicker.FAMILIES.concat(this.data.formats.map((format) => format.family)))];
        let formats = families.flatMap((family) => this.data.formats.filter((format) => format.family === family));
        if (this.verdict) {
            const answers = {};
            this.verdict.formats.forEach((answer) => answers[answer.code] = answer);
            formats = formats.map((format) => Object.assign({}, format, {answer: answers[format.code]})).filter((format) => format.answer);
            return this.shown ? formats.filter((format) => format.answer.status === this.shown) : formats;
        }
        const query = this.input.value;
        return SearchPicker.words(query).length === 0 ? formats
            : SearchPicker.search(formats.map((format) => Object.assign({label: format.name, words: format.family + " " + format.code}, format)), query);
    }

    draw() {
        if (!this.data)
            return;
        const formats = this.formats(), make = SearchPicker.element;
        this.drawVerdict();
        this.index.textContent = this.list.textContent = "";
        let family = null;
        formats.forEach((format) => {
            if (!this.input.value.trim() && format.family !== family) {
                family = format.family;
                this.index.appendChild(make("div", "fd-family")).textContent = family;
            }
            const link = this.index.appendChild(make("a", "", {href: "#format-" + format.code}));
            link.textContent = format.name;
            link.addEventListener("click", (event) => {
                event.preventDefault();
                this.show(format.code);
            });
            this.list.appendChild(this.entry(format));
        });
        if (!this.verdict && this.input.value.trim())
            this.status.textContent = formats.length ? formats.length + (formats.length === 1 ? " format found" : " formats found") : "No format has this name.";
        else if (!this.verdict)
            this.status.textContent = "";
    }

    /** The card that was asked about: its versions, and how many formats give each answer. */
    drawVerdict() {
        this.about.textContent = "";
        if (!this.verdict)
            return;
        const make = SearchPicker.element, ids = Object.keys(this.verdict.cards);
        this.about.appendChild(make("h2", "")).textContent = this.verdict.name;
        this.about.appendChild(this.cards(ids, this.verdict.cards, true));
        const row = this.about.appendChild(make("div", "fd-answers"));
        [[null, "All formats"]].concat(Object.entries(FormatDefinitionsPage.ANSWERS)).forEach(([status, text]) => {
            const count = this.verdict.formats.filter((answer) => !status || answer.status === status).length;
            if (count === 0)
                return;
            const button = row.appendChild(make("button", "fd-answer-" + (status || "all"), {type: "button", "aria-pressed": String(this.shown === status)}));
            button.textContent = text + " (" + count + ")";
            button.addEventListener("click", () => {
                this.shown = status;
                this.draw();
                [...this.about.querySelectorAll(".fd-answers button")].find((one) => one.getAttribute("aria-pressed") === "true").focus();
            });
        });
    }

    entry(format) {
        const make = SearchPicker.element, open = this.open.has(format.code);
        const entry = make("section", "fd-format", {id: "format-" + format.code});
        const heading = entry.appendChild(make("h3", ""));
        const toggle = heading.appendChild(make("button", "fd-toggle", {type: "button", "aria-expanded": String(open), "aria-controls": "fd-body-" + format.code}));
        toggle.textContent = format.name;
        entry.appendChild(make("p", "fd-line")).textContent = format.description;
        if (format.answer) {
            const said = entry.appendChild(make("p", "fd-said fd-said-" + format.answer.status));
            said.appendChild(make("b", "")).textContent = FormatDefinitionsPage.ANSWERS[format.answer.status];
            if (format.answer.sets)
                said.append(" from " + format.answer.sets.join(", "));
            if (["Sealed", "Draft and Cube"].includes(format.family) && !format.answer.reason)
                said.append(", if it is among the cards you are given");
            if (format.answer.reason)
                said.append(": " + format.answer.reason);
        }
        const body = entry.appendChild(make("div", "fd-body", {id: "fd-body-" + format.code}));
        if (open)
            this.fill(body, format);
        toggle.addEventListener("click", () => {
            const now = !this.open.has(format.code);
            this.open[now ? "add" : "delete"](format.code);
            toggle.setAttribute("aria-expanded", String(now));
            body.textContent = "";
            if (now) {
                this.fill(body, format);
                GempLinks.setLink("#format-" + format.code);
            }
        });
        return entry;
    }

    fill(body, format) {
        const make = SearchPicker.element, facts = body.appendChild(make("dl", "fd-facts"));
        const fact = (name, value) => {
            facts.appendChild(make("dt", "")).textContent = name;
            const cell = facts.appendChild(make("dd", ""));
            typeof value === "string" ? cell.textContent = value : cell.append(...value);
        };
        const link = (text, href) => {
            const element = make("a", "", {href: href, target: "_blank", rel: "noopener noreferrer"});
            element.textContent = text;
            return element;
        };
        fact("Deck size", format.minDeckSize === format.maxDeckSize ? format.minDeckSize + " cards" : format.minDeckSize + " to " + format.maxDeckSize + " cards");
        fact("Game timer", format.gameTimer + " minutes for each player, unless the table says otherwise");
        fact("Sets", format.sets.join(", "));
        if (format.bannedIcons.length)
            fact("Icons not allowed", format.bannedIcons.join(", "));
        if (format.bannedRarities.length)
            fact("Rarities not allowed", format.bannedRarities.join(", "));
        if (format.rules.length)
            fact("Special rules", format.rules.join(" "));
        if (format.tenets)
            fact("Tenets", [link(format.tenets, format.tenets)]);
        if (format.wiki)
            fact("Wiki", [link("About " + format.name + " on the wiki", FormatPicker.wikiPage(format.wiki))]);
        const lists = [["Banned cards", format.banned], ["Restricted cards (one copy in a deck)", format.restricted], ["Also allowed, from other sets", format.alsoValid]];
        lists.forEach(([name, ids]) => {
            if (!ids.length)
                return;
            body.appendChild(make("h4", "")).textContent = name + " (" + ids.length + ")";
            body.appendChild(this.cards(ids, this.data.cards));
        });
        if (!lists.some(([, ids]) => ids.length))
            body.appendChild(make("p", "fd-line")).textContent = "No cards are banned or restricted by name.";
    }

    /** The cards under the names of their sets, as names or as pictures; pressing one shows it large. */
    cards(ids, known, nameless) {
        const make = SearchPicker.element, box = make("div", "fd-cards"), sets = new Map();
        ids.forEach((id) => sets.set(known[id].set, (sets.get(known[id].set) || []).concat(id)));
        sets.forEach((members, set) => {
            const group = box.appendChild(make("div", "fd-set"));
            group.appendChild(make("span", "fd-set-name")).textContent = set;
            members.sort((a, b) => known[a].name.localeCompare(known[b].name, undefined, {numeric: true})).forEach((id) => {
                const facts = known[id], side = {dark: "Dark Side", light: "Light Side"}[facts.side] || "";
                const chip = group.appendChild(make("button", "fd-card fd-" + (facts.side || "none"), {type: "button", title: [facts.name, side].filter(Boolean).join(", ")}));
                if (this.verdict && !nameless && facts.name === this.verdict.name)
                    chip.classList.add("fd-found");
                const card = FormatDefinitionsPage.cardOf(id, facts);
                if (this.pictures && card.imageUrl)
                    chip.appendChild(make("img", "", {src: card.imageUrl, loading: "lazy", alt: chip.title}));
                else
                    chip.append(nameless ? "See this card" : facts.name);
                chip.addEventListener("click", () => this.showCard(card));
            });
        });
        return box;
    }

    static cardOf(id, facts) {
        const card = new Card(id, facts.testingText || null, facts.backSideTestingText || null, !!facts.horizontal, "card", "collection", "player");
        card.cardTitle = facts.name;
        return card;
    }

    showCard(card) {
        if (!this.panel)
            this.panel = new CardDetailsPanel(new CardInfoDialog(window.innerWidth, window.innerHeight), {
                load: (id, callback, failed) => this.comm.getCardDetails(id, null, callback, PickerSettings.errors(failed)),
                canAdd: () => false,
                feedback: () => ({signedIn: true})
            });
        this.panel.show(card);
    }

    // ---- opening and links ----

    openAll(open) {
        if (!this.data)
            return;
        this.open = new Set(open ? this.data.formats.map((format) => format.code) : []);
        this.draw();
    }

    /** Opens one format and scrolls to it; a search that hides it is cleared. */
    show(code) {
        this.whenLoaded(() => {
            if (!this.data.formats.some((format) => format.code === code)) {
                this.status.textContent = "There is no format with this link.";
                return;
            }
            this.open.add(code);
            if (!this.formats().some((format) => format.code === code)) {
                this.input.value = "";
                this.verdict = null;
                this.drawCardNames([]);
            }
            this.draw();
            const entry = document.getElementById("format-" + code);
            entry.scrollIntoView();
            entry.querySelector(".fd-toggle").focus({preventScroll: true});
            GempLinks.setLink("#format-" + code);
        });
    }

    /** Runs a link on the page, now or once Help has loaded it: the page of this sub-tab comes after the link. */
    static openLink(run) {
        FormatDefinitionsPage.link = FormatDefinitionsPage.page ? null : run;
        if (FormatDefinitionsPage.page)
            run(FormatDefinitionsPage.page);
    }

    static start(root, comm) {
        const page = FormatDefinitionsPage.page = new FormatDefinitionsPage(root, comm), link = FormatDefinitionsPage.link;
        FormatDefinitionsPage.link = null;
        if (link)
            link(page);
    }

    applyLink(params) {
        if (params.card)
            this.askCard(params.card);
    }
}
FormatDefinitionsPage.ANSWERS = {banned: "Banned", restricted: "Restricted, one copy", allowed: "Allowed", sets: "Not in its sets"};
window.FormatDefinitionsPage = FormatDefinitionsPage;
