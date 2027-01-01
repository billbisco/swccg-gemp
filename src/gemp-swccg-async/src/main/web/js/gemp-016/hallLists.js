/**
 * HallLists: finding a table in a busy Game Hall. A bar above the Waiting, Playing and Finished Tables filters and sorts
 * them; my own tables and those I was invited to are always shown, in a list of their own on top. It works on the rows the hall has drawn
 * (hallUi.js processHall gives each its facts with describe), so it asks the server for nothing. What was
 * chosen is kept on the account (PickerSettings, "hall").
 */
class HallLists {
    constructor(tablesDiv, formatSelect, comm) {
        this.div = $(tablesDiv)[0];
        this.saved = PickerSettings.of(comm);
        this.order = new Map();     // table and section -> when it came there
        this.finishedShown = HallLists.FINISHED;
        this.bar = this.build();
        this.div.insertBefore(this.bar, document.getElementById("waitingTablesHeader"));
        this.fillFormats(formatSelect);
        FormatPicker.attach(this.fields.format, comm);
        this.bar.addEventListener("input", (event) => this.changed(event));
        this.bar.addEventListener("change", (event) => this.changed(event));
        $(this.fields.format).change(() => this.changed());     // jQuery's own trigger is no event for addEventListener
        this.saved.listen(() => this.restore());
        this.apply();
    }

    /** Keeps with a row what it can be found and sorted by. */
    describe(row, facts) {
        $(row)[0].hallFacts = facts;
    }

    /** The hall puts a new or changed row with those of its status; mine and my invitations go on top. */
    bringMine() {
        const yours = this.div.querySelector("table.yourTables");
        const pinned = (row) => row.hallFacts && row.hallFacts.status !== "FINISHED" ? row.hallFacts.mine ? 2 : row.hallFacts.invited ? 1 : 0 : 0;
        ["waitingTables", "playingTables"].forEach((section) =>
            [...this.div.querySelector("table." + section).rows].slice(1).filter(pinned).forEach((row) => yours.tBodies[0].appendChild(row)));
        const rows = [...yours.rows].slice(1);
        // games first, as somebody may be waiting there; then my open tables, then invitations
        const rank = (row) => pinned(row) * 2 + (row.hallFacts.status === "PLAYING" ? 1 : 0);
        HallLists.reorder(rows, [...rows].sort((a, b) => rank(b) - rank(a) || (a.hallFacts.since || 0) - (b.hallFacts.since || 0)));
    }

    build() {
        const make = SearchPicker.element, bar = make("div", "hall-filter", {role: "search", "aria-label": "Find a table"});
        const toggle = this.toggle = bar.appendChild(make("button", "hall-filter-toggle", {type: "button", "aria-expanded": "false", "aria-controls": "hall-filter-fields"}));
        toggle.addEventListener("click", () => toggle.setAttribute("aria-expanded", String(bar.classList.toggle("hall-filter-open"))));
        const box = bar.appendChild(make("div", "hall-filter-fields", {id: "hall-filter-fields"}));
        this.fields = {};
        const field = (name, label, element) => {
            const cell = box.appendChild(make("div", "hall-filter-field hall-filter-" + name));
            element.id = "hall-filter-" + name;
            cell.appendChild(make("label", "", {for: element.id})).textContent = label;
            this.fields[name] = cell.appendChild(element);
        };
        const choices = (list) => {
            const select = make("select", "");
            list.forEach(([value, text]) => select.add(new Option(text, value)));
            return select;
        };
        field("format", "Format", choices([["any", "Any format"]]));
        this.fields.format.options[0].setAttribute("data-first", "true");
        field("player", "Player", make("input", "", {type: "text", maxlength: "60", placeholder: "Name", autocomplete: "off"}));
        field("status", "Status", choices([["", "Any"], ["open", "Open seat"], ["playing", "In progress"], ["watch", "Can be watched"]]));
        field("text", "Search", make("input", "", {type: "text", maxlength: "60", placeholder: "Any words", autocomplete: "off"}));
        field("sort", "Sort by", choices([["", "Longest wait"], ["newest", "Newest"], ["format", "Format"], ["players", "Players"]]));
        const end = box.appendChild(make("div", "hall-filter-end"));
        this.clear = end.appendChild(make("button", "hall-filter-clear", {type: "button"}));
        this.clear.textContent = "Clear filter";
        this.clear.addEventListener("click", () => {
            ["format", "player", "status", "text"].forEach((name) => $(this.fields[name]).val(name === "format" ? "any" : ""));
            this.changed();
        });
        this.count = bar.appendChild(make("div", "hall-filter-count", {role: "status"}));
        this.more = document.getElementById("finishedTablesContent").appendChild(make("button", "hall-finished-more", {type: "button"}));
        this.more.addEventListener("click", () => {
            this.finishedShown += HallLists.FINISHED;
            this.apply();
        });
        return bar;
    }

    /** The formats of the Play form; they arrive with the hall's first answer. */
    fillFormats(from) {
        const copy = () => {
            const have = new Set([...this.fields.format.options].map((option) => option.value));
            [...$(from)[0].options].filter((option) => option.value && !have.has(option.value))
                .forEach((option) => this.fields.format.add(new Option(option.textContent, option.value)));
            this.restore();
        };
        new MutationObserver(copy).observe($(from)[0], {childList: true});
        copy();
    }

    values() {
        const values = {};
        for (const name in this.fields) {
            const value = this.fields[name].value.trim();
            if (value && value !== "any")
                values[name] = value;
        }
        return values;
    }

    /** Puts the account's choices in the bar, unless the player is changing them now. */
    restore() {
        if (!this.saved.loaded || this.saving)
            return;
        const saved = this.saved.get("hall");
        for (const name in this.fields)
            if (this.fields[name] !== document.activeElement)
                $(this.fields[name]).val(saved[name] || (name === "format" ? "any" : ""));
        if (this.fields.format.selectedIndex < 0)
            $(this.fields.format).val("any");
        this.apply();
    }

    changed(event) {
        if (event && event.target.closest(".sp-popup"))
            return;     // typing in the format list
        this.apply();
        clearTimeout(this.saving);
        this.saving = setTimeout(() => {
            this.saving = null;
            const values = this.values();
            this.saved.change("hall", () => values);
        }, 1000);
    }

    /** Filters, sorts and counts; called after every answer of the hall and every change in the bar. */
    apply() {
        const wanted = this.values(), filtering = ["format", "player", "status", "text"].some((name) => wanted[name]);
        let shown = 0, all = 0;
        this.bringMine();
        const known = new Map();
        HallLists.SECTIONS.forEach((section) => {
            const finished = section === "finishedTables", table = this.div.querySelector("table." + section);
            const rows = [...table.rows].slice(1);
            rows.forEach((row) => {
                const key = section + " " + row.classList[0];
                known.set(key, this.order.get(key) || ++HallLists.counter);
            });
            const entries = rows.map((row) => {
                const facts = row.hallFacts || {};
                return {row: row, facts: facts, came: known.get(section + " " + row.classList[0]), fits: HallLists.fits(facts, row.textContent, wanted)};
            });
            entries.sort(HallLists.sorter(wanted.sort, finished));
            HallLists.reorder(rows, entries.map((entry) => entry.row));
            let fitting = 0;
            entries.forEach((entry) => {
                const visible = entry.fits && (!finished || fitting < this.finishedShown);
                fitting += entry.fits ? 1 : 0;
                entry.row.classList.toggle("hall-row-hidden", !visible);
            });
            if (finished) {
                const left = fitting - this.finishedShown;
                this.more.style.display = left > 0 ? "" : "none";
                this.more.textContent = "Show " + Math.min(left, HallLists.FINISHED) + " more (" + left + " older)";
            }
            HallLists.sayNone(table, fitting, rows.length);
            $("#" + section + "Header .count").text(filtering ? "(" + fitting + " of " + rows.length + ")" : "(" + rows.length + ")");
            shown += fitting;
            all += rows.length;
        });
        this.order = known;
        this.count.textContent = filtering ? shown + " of " + all + " tables shown" : "";
        this.clear.style.visibility = filtering ? "visible" : "hidden";
        this.toggle.textContent = filtering ? "Filter and sort (on)" : "Filter and sort";
        this.bar.classList.toggle("hall-filter-on", filtering);
    }

    /** A list with nothing in it says so, in place of its column titles. */
    static sayNone(table, fitting, rows) {
        const none = table.parentNode.querySelector(".hall-none");
        none.dataset.words = none.dataset.words || none.innerHTML;
        const words = rows > 0 ? "No table here fits the filter." : none.dataset.words;
        if (none.innerHTML !== words)
            none.innerHTML = words;
        table.hidden = fitting === 0;
        none.hidden = fitting > 0;
    }

    static fits(facts, text, wanted) {
        const has = (where, words) => {
            const inside = SearchPicker.words(where).join(" ");
            return SearchPicker.words(words).every((word) => inside.includes(word));
        };
        return (!wanted.format || String(facts.formatCode || "").split("@")[0] === wanted.format)
            && (!wanted.player || has((facts.players || []).join(" "), wanted.player))
            && (!wanted.status || {open: facts.open, playing: facts.status === "PLAYING", watch: facts.watchable}[wanted.status])
            && (!wanted.text || has(text, wanted.text));
    }

    static sorter(by, finished) {
        const text = (entry) => by === "format" ? entry.facts.format || "" : (entry.facts.players || []).join(", ");
        const age = (entry) => entry.facts.since || 0, newest = finished || by === "newest";
        return (a, b) => (by === "format" || by === "players" ? text(a).localeCompare(text(b), undefined, {numeric: true, sensitivity: "base"}) : 0)
            || (age(a) - age(b) || a.came - b.came) * (newest ? -1 : 1);
    }

    /** Moves rows only when the order differs, and leaves the keyboard where it was. */
    static reorder(now, wanted) {
        if (wanted.every((row, i) => row === now[i]))
            return;
        const focused = document.activeElement;
        wanted.forEach((row) => row.parentNode.appendChild(row));
        if (focused && focused !== document.activeElement && wanted.some((row) => row.contains(focused)))
            focused.focus({preventScroll: true});
    }
}
HallLists.SECTIONS = ["waitingTables", "playingTables", "finishedTables"];
HallLists.FINISHED = 20;
HallLists.counter = 0;
window.HallLists = HallLists;
