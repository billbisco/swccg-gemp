/**
 * FormatPicker: the SearchPicker for formats, the same wherever a format is asked for: the player's favorites and last
 * used formats on top, then the families of swccgFormats.json (GET /hall/formats/json), each format with a line about it
 * and its wiki page. Buttons show one family only. An option with data-first stays above them all. Favorites are one list for the account. Until the families are here, the names alone are shown.
 *
 * A trial, for who opens a page with ?formatlist=fold (kept in the browser until "Back to the other list"): the kinds of
 * formats below each other, each with an arrow that opens it, and above them buttons for the cards a format has.
 */
class FormatPicker {
    /** @param about an element that says what the chosen format is (formatAbout.js), or nothing */
    static attach(select, comm, about) {
        const catalog = FormatPicker.catalog(comm), saved = PickerSettings.of(comm);
        const picker = new SearchPicker(select, {
            title: "Choose a format",
            describe: (item) => FormatPicker.describe(item, catalog, saved.get("formats")),
            sections: (items, searching) => FormatPicker.sections(items, searching, saved.get("formats")),
            onStar: (item) => saved.change("formats", (values) => {
                const codes = FormatPicker.codes(values.favorites);
                values.favorites = (codes.includes(item.code) ? codes.filter((code) => code !== item.code) : codes.concat(item.code)).join(",");
                return values;
            }),
            onOpen: () => saved.refresh(),
            onShow: (value) => {
                if (about)
                    FormatAbout.show(about, value, comm);
            },
            groups: (items) => FormatPicker.folding ? FormatPicker.CARDS.filter((cards) => items.some((item) => item.group === cards)) : FormatPicker.families(items.filter((item) => !item.first)),
            folds: () => FormatPicker.folding,
            tools: () => (FormatPicker.folding ? [{text: "Open all", run: () => picker.fold(FormatPicker.TREE.map((kind) => kind.name), true)}, {text: "Close all", run: () => picker.fold(FormatPicker.TREE.map((kind) => kind.name), false)},
                {text: "Back to the other list", run: () => { FormatPicker.useFolding(false); picker.show(null, ""); }}] : []).concat(saved.get("formats").recent ? [{text: "Clear last used", run: () => saved.change("formats", (values) => {
                values.recent = "";
                return values;
            })}] : []),
            onPick: (value) => {
                const code = value.split("@")[0];
                // "Any format", or a list that only looks something up: no format was used
                if ($(select)[0].selectedOptions[0].hasAttribute("data-first") || $(select)[0].hasAttribute("data-lookup"))
                    return;
                saved.change("formats", (values) => {
                    values.recent = [code].concat(FormatPicker.codes(values.recent).filter((other) => other !== code)).slice(0, FormatPicker.RECENT).join(",");
                    return values;
                });
            }
        });
        catalog.waiting.push(() => picker.draw());
        saved.listen(() => picker.draw());
        return picker;
    }

    /** What is known about the formats, by code; asked for once for the page. */
    static catalog(comm) {
        if (!FormatPicker.known) {
            const known = FormatPicker.known = {formats: {}, waiting: []};
            comm.getFormatCatalog((list) => {
                (list || []).forEach((format) => known.formats[format.code] = format);
                known.arrived = true;
                known.waiting.forEach((fn) => fn());
            }, PickerSettings.errors(() => {}));
        }
        return FormatPicker.known;
    }

    static describe(item, catalog, saved) {
        if (item.option.hasAttribute("data-first"))     // "Any format" in a filter
            return {first: true, note: item.option.getAttribute("data-note")};
        const code = item.value.split("@")[0], known = catalog.formats[code] || {};
        const family = known.family || item.option.getAttribute("data-family") || "Other";
        // the older codes are names people still know: "open40card", "open_no_shields"
        const words = [family, code].concat(known.formerCodes || []).join(" ");
        const kind = FormatPicker.kindOf(code, family);
        return {code: code, family: family, kind: kind.name, sub: kind.sub ? kind.sub(code) : null, group: FormatPicker.folding ? kind.cards : family, note: known.description || item.option.getAttribute("data-note"), words: words,
            starred: FormatPicker.codes(saved.favorites).includes(code),
            links: [known.code ? {text: "Full definition of " + known.name, href: "formats.html?format=" + code} : null,
                known.wiki ? {text: "About " + known.name + " on the wiki", href: FormatPicker.wikiPage(known.wiki)} : null].filter(Boolean)};
    }

    static wikiPage(title) {
        return "https://wiki.swccg.com/" + encodeURIComponent(title.replace(/ /g, "_"));
    }

    static sections(items, searching, saved) {
        const pinned = (heading, codes) => ({heading: heading, items: FormatPicker.codes(codes).map((code) => items.find((item) => item.code === code)).filter(Boolean)});
        const first = {items: items.filter((item) => item.first)};
        items = items.filter((item) => !item.first);
        if (FormatPicker.folding && FormatPicker.known.arrived) {
            const tree = FormatPicker.TREE.map((kind) => {
                const inside = items.filter((item) => item.kind === kind.name && item.code !== "anything_goes"), subs = [...new Set(inside.map((item) => item.sub))];
                return {heading: kind.name, note: kind.note, fold: true, items: searching ? inside : subs.flatMap((sub) => inside.filter((item) => item.sub === sub))};
            });
            first.items = first.items.concat(items.filter((item) => item.code === "anything_goes"));   // every card: of no kind
            return searching ? [first].concat(tree) : [first, pinned("Favorites", saved.favorites), pinned("Last used by you", saved.recent)].concat(tree);
        }
        const families = FormatPicker.families(items);
        const all = families.map((family) => ({heading: family, items: items.filter((item) => item.family === family)}));
        if (!FormatPicker.known.arrived && all.filter((section) => section.items.length).length === 1 && all.some((section) => section.heading === "Other" && section.items.length))
            all.forEach((section) => section.heading = "All formats");   // the families have not arrived
        return searching ? [first].concat(all) : [first, pinned("Favorites", saved.favorites), pinned("Last used by you", saved.recent)].concat(all);
    }

    /** The families of these formats, in their usual order. */
    static families(items) {
        const there = new Set(items.map((item) => item.family));
        return [...new Set(FormatPicker.FAMILIES.concat([...there]))].filter((family) => there.has(family));
    }

    /** Where a format stands in the list that folds. */
    static kindOf(code, family) {
        return FormatPicker.TREE.find((kind) => kind.codes && kind.codes.includes(code)) || FormatPicker.TREE.find((kind) => kind.families.includes(family)) || FormatPicker.TREE[FormatPicker.TREE.length - 1];
    }

    static useFolding(on) {
        FormatPicker.folding = on;
        try {
            on ? localStorage.setItem("gemp-format-list", "fold") : localStorage.removeItem("gemp-format-list");
        } catch (e) { /* storage not available: it holds for this page */ }
    }

    static startFolding() {
        let kept = null;
        try { kept = localStorage.getItem("gemp-format-list"); } catch (e) { /* storage not available */ }
        const asked = (/[?&]formatlist=(\w+)/.exec(location.search) || [])[1];
        if (asked)
            FormatPicker.useFolding(asked === "fold");
        else
            FormatPicker.folding = kept === "fold";
    }

    static codes(text) {
        return text ? text.split(",") : [];
    }
}
FormatPicker.RECENT = 5;
FormatPicker.FAMILIES = ["Current play", "Decipher-era", "Premiere - Decipher sets", "Premiere - Virtual Original", "Premiere - Virtual Block",
    "Sealed", "Draft and Cube", "Novelty"];
FormatPicker.CARDS = ["Decipher cards only", "With virtual cards", "Sealed and draft"];
// The first kind that names a format, or else its family, has it; the last one takes what is left
FormatPicker.TREE = [
    {name: "Decipher", note: "The cards Decipher made, no virtual cards", cards: "Decipher cards only", families: ["Decipher-era", "Premiere - Decipher sets"],
        sub: (code) => /^premiere|^reflections/.test(code) ? "From Premiere up to one set" : "All sets"},
    {name: "Virtual Modern", note: "With the Virtual Sets since 2014, those of today", cards: "With virtual cards", families: [],
        codes: ["anything_goes", "open", "open_no_shields", "open_no_episodevii", "classic", "premiere_set3", "playtesting"]},
    {name: "Virtual Legacy", note: "With the Virtual Blocks up to 2014", cards: "With virtual cards", families: ["Premiere - Virtual Block"], codes: ["legacy"]},
    {name: "Virtual Original", note: "With the first Virtual Sets, 1 to 17", cards: "With virtual cards", families: ["Premiere - Virtual Original"]},
    {name: "Sealed and draft", note: "Decks built from packs or a cube", cards: "Sealed and draft", families: ["Sealed", "Draft and Cube"]},
    {name: "Novelty", note: "Formats with a twist, for fun", cards: null, families: ["Novelty"]}
];
FormatPicker.startFolding();
window.FormatPicker = FormatPicker;
