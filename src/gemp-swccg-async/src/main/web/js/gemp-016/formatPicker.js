/**
 * FormatPicker: the SearchPicker for formats, the same wherever a format is asked for. Every card on top, then the player's
 * favorites if there are any, then the kinds of formats, closed: an arrow opens one and closes the one before. So all kinds
 * are seen at once. Each format has a line about it and, in its own row, the way to its wiki page. An option with data-first
 * stays above them all. Favorites are one list for the account. What a format is comes from swccgFormats.json
 * (GET /hall/formats/json); until it is here, the names alone are shown.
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
            folds: () => true,
            hint: {about: {text: "Virtual cards", href: FormatPicker.wikiPage("Virtual cards")}, text: "are new cards that players have made since 2002, when Decipher stopped.", link: {text: "Which format should I play?", href: FormatPicker.wikiPage("Formats") + "#Which_format_should_I_play?"}}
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
        return {code: code, kind: kind.name, sub: kind.sub ? kind.sub(code) : null, note: known.description || item.option.getAttribute("data-note"), words: words,
            starred: FormatPicker.codes(saved.favorites).includes(code), link: FormatPicker.more(known.code ? known : {code: code, name: item.label, wiki: item.option.getAttribute("data-wiki")})};
    }

    /** The page that explains a format: the wiki's, or where it has none GEMP's own. */
    static more(format) {
        return format.wiki ? {text: "About " + format.name + ", on the wiki", href: FormatPicker.wikiPage(format.wiki)}
            : !FormatPicker.known.formats[format.code] ? null : {text: "About " + format.name, href: "formats.html?format=" + format.code};
    }

    static wikiPage(title) {
        return "https://wiki.swccg.com/" + encodeURIComponent(title.replace(/ /g, "_"));
    }

    static sections(items, searching, saved) {
        const first = {items: items.filter((item) => item.first).concat(items.filter((item) => item.code === "anything_goes"))};   // every card: of no kind
        items = items.filter((item) => !first.items.includes(item));
        if (!FormatPicker.known.arrived)
            return [first, {heading: "All formats", items: items}];
        const favorites = {heading: "Favorites", items: FormatPicker.codes(saved.favorites).map((code) => items.find((item) => item.code === code)).filter(Boolean)};
        const kinds = FormatPicker.TREE.map((kind) => ({heading: kind.name, note: kind.note, fold: true, items: FormatPicker.ordered(items.filter((item) => item.kind === kind.name), kind, searching)}));
        return searching ? [first].concat(kinds) : [first, favorites].concat(kinds);
    }

    /** The one with the most cards first. A search has an order of its own. */
    static ordered(items, kind, searching) {
        if (searching)
            return items;
        const place = (item) => {
            const i = (kind.order || []).indexOf(item.code);
            return i < 0 ? 1000 : i;
        };
        const number = (item) => kind.newestFirst ? (/_(?:ovs|vs|block_)(\d+)(?:_(\d+))?$/.exec(item.code) || []).slice(1).reduce((sum, n, i) => sum + (+n || 0) * (i ? 1 : 100), 0) : 0;
        return items.map((item, i) => ({item, i})).sort((a, b) => place(a.item) - place(b.item) || number(b.item) - number(a.item) || a.i - b.i).map((x) => x.item);
    }

    static kindOf(code, family) {
        return FormatPicker.TREE.find((kind) => kind.codes && kind.codes.includes(code)) || FormatPicker.TREE.find((kind) => kind.families.includes(family)) || FormatPicker.TREE[FormatPicker.TREE.length - 1];
    }

    /** The families of these formats, in their usual order, for the page that lists them all (formatDefinitions.js). */
    static families(items) {
        const there = new Set(items.map((item) => item.family));
        return [...new Set(FormatPicker.FAMILIES.concat([...there]))].filter((family) => there.has(family));
    }

    static codes(text) {
        return text ? text.split(",") : [];
    }
}
FormatPicker.FAMILIES = ["Current play", "Decipher-era", "Premiere - Decipher sets", "Premiere - Virtual Original", "Premiere - Virtual Block", "Premiere - Virtual Modern",
    "Sealed", "Draft and Cube", "Novelty"];
// The first kind that names a format, or else its family, has it; the last one takes what is left
FormatPicker.TREE = [
    {name: "Decipher", note: "Only the cards Decipher printed, 1995 to 2001", families: ["Decipher-era", "Premiere - Decipher sets"],
        sub: (code) => /^premiere|^reflections/.test(code) ? "Up to one set, as played at the time" : "All sets",
        order: ["open_no_virtual", "open_no_virtual_m", "open_no_shields_no_virtual", "classic_no_virtual", "classic_no_virtual_m"]},
    {name: "Virtual Modern", note: "Adds the Virtual cards of today, since 2014", families: ["Premiere - Virtual Modern"], newestFirst: true,
        codes: ["open", "open_no_shields", "open_no_episodevii", "classic", "premiere_set3", "playtesting"], order: ["open", "open_no_shields", "open_no_episodevii", "classic", "premiere_set3", "playtesting"]},
    {name: "Virtual Legacy", note: "Adds the Virtual cards of 2009 to 2014", families: ["Premiere - Virtual Block"], codes: ["legacy"], order: ["legacy"], newestFirst: true},
    {name: "Virtual Original", note: "Adds the first Virtual cards, 2002 to 2009", families: ["Premiere - Virtual Original"], newestFirst: true},
    {name: "Sealed and draft", note: "Decks built from packs or a cube", families: ["Sealed", "Draft and Cube"]},
    {name: "Novelty", note: "Formats with a twist, for fun", families: ["Novelty"]}
];
window.FormatPicker = FormatPicker;
