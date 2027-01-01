/**
 * SearchPicker: a searchable list in place of a <select>. The select stays in the page, hidden, and keeps being the
 * form field: everything that fills it, reads it or listens to its "change" works as before, and without this script
 * the plain select is there. Used for formats (formatPicker.js) and decks (deckPicker.js).
 *
 * Settings, all optional:
 *   title        the name of the list, for its heading and for screen readers
 *   sections     function (items, searching): [{heading, items}], default one section with everything
 *   describe     function (item): adds to an item {value, label, option}: note (a line under the name), side (at the end of the row), words (what else
 *                the search finds it by), starred (true/false: shows a star), links ([{text, href}], pages
 *                about it, in the foot), link ({text, href}, the page about it, in its row), disabled, spoken (its name for screen readers), hidden (not in the list at all), uncounted, whole (stands for a whole section: bold, and before its rows in a search)
 *   onStar       function (item), onOpen function (), onPick function (value)
 *   also         a second <select> whose choices are in the same list; one of the two has the value (decks and library decks)
 *   extra        function (): items to show that can't be chosen, with disabled: true
 *   keepOrder    a search keeps the order of the sections
 *   folds        function (): true while the sections with "fold" open and close with an arrow, one at a time. All begin closed, and the one with the chosen item says so; an item's "sub" is a small heading inside it
 *   nothing      function (typed): what to say when the search finds nothing, or null for the usual words
 *   about        function (): more to say in the line that counts the choices
 *   browse       true: on a touch screen the list opens without the keyboard, until the search field is touched
 *   empty        what to say when there is nothing to choose, or a function that says it
 *   groups       function (items): [names]: buttons that show one group only; an item says its own with "group"
 *   tools        function (): [{text, run}], buttons below the list
 *   hint         {about: {text, href}, text, link: {text, href}}: a line for who is new, below the list
 *   onShow       function (value): the field shows this value now, whoever set it
 * Player text is only ever set as text.
 */
class SearchPicker {
    constructor(select, settings) {
        this.select = $(select)[0];
        this.settings = Object.assign({title: "Choose", empty: "Nothing to choose here."}, settings);
        this.selects = [this.select].concat(this.settings.also ? $(this.settings.also)[0] : []);
        this.id = "sp" + (++SearchPicker.count);
        this.button = SearchPicker.element("button", "sp-button", {type: "button", "aria-haspopup": "dialog", "aria-expanded": "false"});
        this.value = this.button.appendChild(SearchPicker.element("span", "sp-value"));
        this.button.appendChild(SearchPicker.element("span", "sp-arrow", {"aria-hidden": "true"})).textContent = "▾";
        this.select.after(this.button);
        this.button.addEventListener("focus", () => this.sync());
        this.button.addEventListener("click", () => this.popup ? this.close() : this.open());
        this.button.addEventListener("keydown", (event) => {
            if (event.key === "ArrowDown" || event.key === "ArrowUp") {
                event.preventDefault();
                this.open();
            } else if (event.key.length === 1 && event.key !== " " && !event.ctrlKey && !event.metaKey && !event.altKey) {
                event.preventDefault();
                this.open(event.key);
            }
        });
        SearchPicker.watchValues();
        this.selects.forEach((select) => {
            select.classList.add("sp-native");
            select.setAttribute("tabindex", "-1");
            select.setAttribute("aria-hidden", "true");
            select.addEventListener("focus", () => this.button.focus());   // also what a click on its label does
            select.searchPicker = this;
            $(select).change(() => this.sync());
            new MutationObserver(() => this.sync()).observe(select, {childList: true, subtree: true, characterData: true, attributes: true});
        });
        this.sync();
    }

    /** The select that has the value now. */
    current() {
        return this.selects.find((select) => select.value) || this.select;
    }

    isChosen(item) {
        return item.select === this.current() && item.value === item.select.value;
    }

    /** The button shows what the select has: its text, whether it can be used and whether it is there at all. */
    sync() {
        const select = this.current(), option = select.options[select.selectedIndex];
        const text = (select !== this.select ? "Library: " : "") + (option ? option.textContent : "");
        if (this.value.textContent !== text)
            this.value.textContent = text;
        this.value.classList.toggle("sp-empty", !option || option.value === "");
        this.button.disabled = this.select.disabled;
        this.button.style.display = this.select.style.display === "none" ? "none" : "";
        this.button.setAttribute("aria-label", [this.name(), text].filter(Boolean).join(": "));
        if (this.clear)
            this.clear.hidden = this.select.disabled || select.value === this.clearTo;
        if (this.settings.onShow && this.shown !== select.value)
            this.settings.onShow(this.shown = select.value);
    }

    /** A cross in the field that goes back to this value; it shows while another one is chosen. */
    addClear(value, title) {
        const clear = this.clear = SearchPicker.element("button", "sp-clear", {type: "button", title: title, "aria-label": title});
        clear.textContent = "\u00d7";
        this.button.after(clear);
        clear.addEventListener("click", () => {
            $(this.select).val(value).trigger("change");
            this.button.focus();   // the cross that had the focus is gone
        });
        this.clearTo = value;
        this.sync();
    }

    name() {
        const label = (this.select.id && document.querySelector("label[for='" + this.select.id + "']"))
            || (this.button.closest(".play-form-row") || this.button).querySelector(".play-form-label, .label-column");
        return (label ? label.textContent : this.settings.title).replace(/\s*(:\s*i?\s*)?$/, "") || this.settings.title;
    }

    items() {
        const usable = this.selects.filter((select, i) => i === 0 || (!select.disabled && select.parentNode.style.display !== "none"));
        return usable.flatMap((select) => [...select.options].filter((option) => option.value !== "" && !option.disabled).map((option) => {
            const item = {value: option.value, label: option.textContent, option: option, select: select};
            return Object.assign(item, this.settings.describe ? this.settings.describe(item) : null);
        })).filter((item) => !item.hidden).concat(this.settings.extra ? this.settings.extra() : []);
    }

    open(typed) {
        if (this.popup || this.select.disabled)
            return;
        if (SearchPicker.opened)
            SearchPicker.opened.close();
        SearchPicker.opened = this;
        const make = SearchPicker.element;
        const popup = this.popup = make("div", "sp-popup", {role: "dialog", "aria-label": this.settings.title});
        const head = popup.appendChild(make("div", "sp-head"));
        this.input = head.appendChild(make("input", "sp-search", {type: "text", role: "combobox", "aria-expanded": "true", "aria-autocomplete": "list",
            "aria-controls": this.id + "-list", "aria-label": this.settings.title + ": type to search", placeholder: "Type to search", autocomplete: "off", maxlength: "60"}));
        const close = head.appendChild(make("button", "sp-close", {type: "button", "aria-label": "Close"}));
        close.textContent = "×";
        close.addEventListener("click", () => this.close(true));
        this.group = null;
        if (this.settings.groups)
            this.groups = popup.appendChild(make("div", "sp-groups", {role: "toolbar", "aria-label": "Show only"}));
        this.list = popup.appendChild(make("div", "sp-list", {role: "listbox", tabindex: "-1", id: this.id + "-list", "aria-label": this.settings.title}));
        this.foot = popup.appendChild(make("div", "sp-foot"));
        this.count = popup.appendChild(make("div", "sp-count", {role: "status"}));
        if (this.settings.hint) {
            const hint = popup.appendChild(make("div", "sp-hint")), given = this.settings.hint;
            const link = (to) => hint.appendChild(make("a", "sp-link", {href: to.href, target: "_blank", rel: "noopener noreferrer"})).textContent = to.text;
            link(given.about);
            hint.append(" " + given.text + " ");
            link(given.link);
        }

        this.input.value = typed || "";
        this.input.addEventListener("input", () => this.draw());
        popup.addEventListener("keydown", (event) => this.key(event));
        popup.addEventListener("focusout", (event) => {
            if (event.relatedTarget && !popup.contains(event.relatedTarget) && event.relatedTarget !== this.button)
                this.close();
        });
        // a press on a row must not take the keyboard away from the search field
        this.list.addEventListener("mousedown", (event) => {
            if (!event.target.closest("a, button") && event.target !== this.list)
                event.preventDefault();
        });
        // inside the dialog the field is in, so that it stays in front of it and belongs to it for screen readers
        (this.button.closest("[role=dialog], .ui-dialog") || document.body).appendChild(popup);
        this.button.setAttribute("aria-expanded", "true");
        this.outside = (event) => {
            if (!popup.contains(event.target) && !this.button.contains(event.target))
                this.close();
        };
        this.moved = (event) => {
            if (event.type === "resize" || !popup.contains(event.target))
                this.place();
        };
        document.addEventListener("mousedown", this.outside, true);
        document.addEventListener("scroll", this.moved, true);
        window.addEventListener("resize", this.moved);
        this.draw(true);
        (this.settings.browse && !typed && matchMedia("(pointer: coarse)").matches ? this.list : this.input).focus();
        if (this.settings.onOpen)
            this.settings.onOpen();
    }

    close(focus) {
        if (!this.popup)
            return;
        document.removeEventListener("mousedown", this.outside, true);
        document.removeEventListener("scroll", this.moved, true);
        window.removeEventListener("resize", this.moved);
        const popup = this.popup;
        this.popup = this.input = this.list = this.foot = this.groups = this.folded = null;
        SearchPicker.opened = null;
        popup.remove();
        this.button.setAttribute("aria-expanded", "false");
        if (focus)
            this.button.focus();
    }

    /** Beside the field, on the side with more room; on a phone the style sheet lets it fill the screen. */
    place() {
        const field = this.button.getBoundingClientRect(), style = this.popup.style;
        const below = innerHeight - field.bottom, up = below < 320 && field.top > below;
        const width = Math.min(Math.max(field.width, 380), innerWidth - 16);
        style.width = width + "px";
        style.left = Math.max(8, Math.min(field.left, innerWidth - width - 8)) + "px";
        style.top = up ? "auto" : field.bottom + 2 + "px";
        style.bottom = up ? innerHeight - field.top + 2 + "px" : "auto";
        style.maxHeight = Math.max(200, Math.min(520, (up ? field.top : below) - 10)) + "px";
    }

    /** Draws the list again, e.g. after a search or when the favorites arrive; the marked row stays where it can. */
    draw(first) {
        if (!this.popup)
            return;
        const query = this.input.value, searching = SearchPicker.words(query).length > 0;
        let items = this.items();
        this.popup.classList.toggle("sp-folding", !!(this.settings.folds && this.settings.folds()));
        this.drawGroups(items);
        if (this.group)
            items = items.filter((item) => item.group === this.group);
        const all = items.length, counted = (list) => list.filter((item) => !item.uncounted).length, total = counted(items);
        if (searching)
            items = SearchPicker.search(items, query);
        let sections = this.settings.sections ? this.settings.sections(items, searching) : [{items: items}];
        sections = sections.filter((section) => section.items.length > 0);
        if (searching && !this.settings.keepOrder)   // the best answer first, with its section
            sections.sort((a, b) => a.items[0].score - b.items[0].score);
        const kept = !first && !searching && this.active;
        this.rows = [];
        this.list.textContent = "";
        sections.forEach((section, s) => {
            const group = this.list.appendChild(SearchPicker.element("div", "sp-group", section.heading ? {role: "group", "aria-labelledby": this.id + "-h" + s} : {role: "none"}));
            const folds = section.fold && !searching && this.settings.folds && this.settings.folds();
            let sub = null;
            if (folds && !this.isOpen(section))
                group.appendChild(this.row(this.foldItem(section, false)));
            else {
                if (folds)
                    group.appendChild(this.row(this.foldItem(section, true)));
                else if (section.heading)
                    group.appendChild(SearchPicker.element("div", "sp-heading", {id: this.id + "-h" + s, role: "presentation"})).textContent = section.heading;
                section.items.forEach((item) => {
                    if (folds && item.sub && item.sub !== sub)
                        group.appendChild(SearchPicker.element("div", "sp-sub", {role: "presentation"})).textContent = item.sub;
                    sub = item.sub;
                    group.appendChild(this.row(item)).classList.toggle("sp-inside", !!folds);
                });
            }
        });
        if (this.rows.length === 0)
            this.drawNothing(all, searching);
        const found = counted(items);
        this.count.textContent = (searching ? found + " of " + total + " found" : total + " to choose from") + (this.group ? " in " + this.group : "")
            + (this.settings.about && this.settings.about() ? ". " + this.settings.about() : "");
        const same = (item) => kept ? item.value === kept.value && item.select === kept.select : this.isChosen(item) || item.holds;
        const at = searching ? 0 : this.rows.findIndex((row) => same(row.item));
        this.mark(at >= 0 ? at : 0);
        this.place();
    }

    // ---- sections that open and close ----

    isOpen(section) {
        return this.folded === section.heading;
    }

    foldItem(section, open) {
        const chosen = section.items.find((item) => this.isChosen(item));
        return {fold: section.heading, open: open, label: section.heading, value: "fold " + section.heading, side: String(section.items.length), note: chosen && !open ? "Chosen: " + chosen.label : section.note, holds: !!chosen && !open,
            spoken: section.heading + ", " + (chosen ? "chosen: " + chosen.label + ", " : "") + (open ? "open" : "closed") + ", " + section.items.length + " choices", uncounted: true};
    }

    /** Opens a section and closes the one before, or closes it; the row that was pressed stays marked, its formats below it. */
    fold(name, open) {
        if (!open && this.folded !== name)
            return;
        this.folded = open ? name : null;
        this.draw();
        const row = this.rows[this.at];
        if (row && open)
            this.list.scrollTop += row.row.getBoundingClientRect().top - this.list.getBoundingClientRect().top;
    }

    /** One button for each group and one for all; not when there is only one group. One stop for the Tab key, then left and right. */
    drawGroups(items) {
        if (!this.groups)
            return;
        const names = this.settings.groups(items), key = names.join("|") + "/" + this.group;
        if (key === this.groupsDrawn && this.groups.childNodes.length)
            return;
        const focused = this.groups.contains(document.activeElement), scrolled = this.groups.scrollLeft;
        this.groupsDrawn = key;
        this.groups.textContent = "";
        this.groups.style.display = names.length > 1 ? "" : "none";
        [null].concat(names).forEach((name) => {
            const button = this.groups.appendChild(SearchPicker.element("button", "", {type: "button", "aria-pressed": String(this.group === name), tabindex: this.group === name ? "0" : "-1"}));
            button.textContent = name || "All";
            button.addEventListener("click", () => this.show(name, this.input.value));
        });
        this.groups.scrollLeft = scrolled;
        if (focused)
            this.groups.querySelector("[aria-pressed=true]").focus();
    }

    show(group, query) {
        this.group = group;
        this.input.value = query;
        this.active = null;
        this.draw(true);
        this.list.scrollTop = 0;
    }

    /** Says that nothing was found, and offers the way back to the whole list. */
    drawNothing(all, searching) {
        const nothing = this.list.appendChild(SearchPicker.element("div", "sp-nothing"));
        const own = searching && this.settings.nothing ? this.settings.nothing(this.input.value) : null;
        nothing.textContent = own || (all === 0 && !this.group ? (typeof this.settings.empty === "function" ? this.settings.empty() : this.settings.empty) : "Nothing found" + (this.group ? " in " + this.group : "") + ". Try fewer letters, or see the whole list.");
        if (!searching && !this.group)
            return;
        const button = nothing.appendChild(SearchPicker.element("button", "sp-all", {type: "button"}));
        button.textContent = "Show all";
        button.addEventListener("click", () => {
            this.show(null, "");
            this.input.focus();
        });
    }

    row(item) {
        const make = SearchPicker.element, row = make("div", "sp-row" + (item.whole ? " sp-whole" : ""), {role: "none"}), index = this.rows.length;
        if (item.fold)
            row.classList.add(...(item.holds ? ["sp-fold", "sp-holds"] : ["sp-fold"]));
        const option = row.appendChild(make("div", "sp-option", {role: "option", id: this.id + "-" + index, "aria-selected": String(this.isChosen(item))}));
        if (item.disabled)
            option.setAttribute("aria-disabled", "true");
        if (item.spoken)
            option.setAttribute("aria-label", [item.spoken, item.side].filter(Boolean).join(", "));
        if (item.fold)
            option.appendChild(make("span", "sp-turn" + (item.open ? " sp-turned" : ""), {"aria-hidden": "true"})).textContent = "\u25b8";
        option.appendChild(make("span", "sp-label")).textContent = item.label;
        if (item.side)
            option.appendChild(make("span", "sp-side")).textContent = item.side;
        if (item.note)
            option.appendChild(make("span", "sp-note")).textContent = item.note;
        option.addEventListener("click", () => this.pick(item));
        row.addEventListener("mousemove", () => this.mark(index, true));
        // for the mouse and the finger; the keyboard and screen readers have the same in the foot
        if (item.link) {
            const link = row.appendChild(make("a", "sp-more", {href: item.link.href, title: item.link.text, target: "_blank", rel: "noopener noreferrer", tabindex: "-1", "aria-hidden": "true"}));
            link.textContent = "i";
        }
        if (item.starred != null) {
            const star = row.appendChild(this.star(item));
            star.setAttribute("tabindex", "-1");
            star.setAttribute("aria-hidden", "true");
        }
        this.rows.push({item: item, option: option, row: row});
        return row;
    }

    star(item) {
        const star = SearchPicker.element("button", "sp-star" + (item.starred ? " sp-starred" : ""), {type: "button",
            title: item.starred ? "Remove from favorites" : "Add to favorites"});
        star.textContent = item.starred ? "★" : "☆";
        star.addEventListener("click", () => this.settings.onStar(item));
        return star;
    }

    mark(index, byMouse) {
        const row = this.rows[index];
        if (row && this.active === row.item && row.row.classList.contains("sp-active"))
            return;
        this.rows.forEach((other) => other.row.classList.remove("sp-active"));
        this.active = row ? row.item : null;
        this.at = row ? index : -1;
        this.drawFoot(row ? row.item : {});
        if (!row) {
            this.input.removeAttribute("aria-activedescendant");
            return;
        }
        row.row.classList.add("sp-active");
        this.input.setAttribute("aria-activedescendant", row.option.id);
        if (!byMouse)
            row.row.scrollIntoView({block: "nearest"});
    }

    /** What can be done with the marked row besides choosing it; the Tab key goes there. */
    drawFoot(item) {
        const focused = this.foot.contains(document.activeElement);
        this.foot.textContent = "";
        if (item.starred != null) {
            const star = this.foot.appendChild(this.star(item));
            star.append(" " + (item.starred ? "Remove from favorites" : "Add to favorites"));
            star.setAttribute("aria-label", (item.starred ? "Remove from favorites: " : "Add to favorites: ") + item.label);
        }
        (item.links || []).concat(item.link || []).forEach((page) => {
            const link = this.foot.appendChild(SearchPicker.element("a", "sp-link", {href: page.href, target: "_blank", rel: "noopener noreferrer"}));
            link.textContent = page.text;
        });
        (this.settings.tools ? this.settings.tools() : []).forEach((tool) => {
            const button = this.foot.appendChild(SearchPicker.element("button", "sp-tool", {type: "button"}));
            button.textContent = tool.text;
            button.addEventListener("click", () => {
                tool.run();
                if (this.input)
                    this.input.focus();
            });
        });
        this.foot.style.display = this.foot.childNodes.length ? "" : "none";
        if (focused)
            (this.foot.firstChild || this.input).focus();
    }

    key(event) {
        event.stopPropagation();   // Escape closes this list, not the dialog behind it
        if (event.key === "Escape") {
            event.preventDefault();
            this.close(true);
        }
        if (this.groups && this.groups.contains(event.target)) {
            const next = {ArrowRight: event.target.nextSibling, ArrowLeft: event.target.previousSibling}[event.key];
            if (next) {
                event.preventDefault();
                next.focus();
            }
        }
        if (event.target !== this.input)
            return;
        const last = this.rows.length - 1;
        const to = {ArrowDown: this.at >= last ? 0 : this.at + 1, ArrowUp: this.at <= 0 ? last : this.at - 1,
            PageDown: Math.min(last, this.at + 8), PageUp: Math.max(0, this.at - 8)}[event.key];
        if (to != null) {
            event.preventDefault();
            if (last >= 0)
                this.mark(to);
        } else if (this.active && this.active.fold && !this.input.value && (event.key === "ArrowRight" || event.key === "ArrowLeft")) {
            event.preventDefault();
            this.fold(this.active.fold, event.key === "ArrowRight");
        } else if (event.key === "Enter") {
            event.preventDefault();
            if (this.active)
                this.pick(this.active);
        }
    }

    pick(item) {
        if (item.disabled)
            return;
        if (item.fold)
            return this.fold(item.fold, !item.open);
        const changed = !this.isChosen(item);
        this.close(true);
        if (changed) {
            item.select.value = item.value;
            $(item.select).trigger("change");
        }
        this.sync();
        if (this.settings.onPick)
            this.settings.onPick(item.value, item);
    }

    // ---- search ----

    /** "VS10", "Jabba's Palace" and "II" as words that can be compared: vs10 vs 10, jabbas palace, ii 2 */
    static words(text) {
        return String(text == null ? "" : text).toLowerCase().normalize("NFD").replace(/[\u0300-\u036f'’]/g, "").match(/[\p{L}\p{N}]+/gu) || [];
    }

    static indexWords(text) {
        return SearchPicker.words(text).flatMap((word) => {
            const parts = word.match(/\p{L}+|\p{N}+/gu) || [];
            return [word].concat(parts.length > 1 ? parts : [], SearchPicker.ROMAN[word] || []);
        });
    }

    /** The items that have every typed word, the best answers first: the whole name, then whole words before beginnings before the rest. */
    static search(items, query) {
        const asked = SearchPicker.words(query);
        return items.map((item) => {
            const words = SearchPicker.indexWords(item.label + " " + (item.words || ""));
            const score = asked.reduce((sum, word) => sum + (words.includes(word) ? 0 : words.some((w) => w.startsWith(word)) ? 1 : words.some((w) => w.includes(word)) ? 2 : Infinity), item.whole ? -0.5 : SearchPicker.words(item.label).join(" ") === asked.join(" ") ? -1 : 0);
            return Object.assign({}, item, {score: score});
        }).filter((item) => item.score < Infinity).sort((a, b) => a.score - b.score);
    }

    // ---- helpers ----

    static element(tag, className, attributes) {
        const element = document.createElement(tag);
        element.className = className;
        for (const name in attributes)
            element.setAttribute(name, attributes[name]);
        return element;
    }

    /** $(select).val(...) sends no event, so jQuery tells the picker of the select that its value was set. */
    static watchValues() {
        if (SearchPicker.watching)
            return;
        SearchPicker.watching = true;
        const hook = $.valHooks.select = $.valHooks.select || {}, set = hook.set;
        hook.set = function (select) {
            const result = set ? set.apply(this, arguments) : undefined;
            if (select.searchPicker)
                Promise.resolve().then(() => select.searchPicker.sync());
            return result;
        };
    }
}
SearchPicker.count = 0;
SearchPicker.ROMAN = {ii: "2", iii: "3", iv: "4", vi: "6", vii: "7"};
window.SearchPicker = SearchPicker;
