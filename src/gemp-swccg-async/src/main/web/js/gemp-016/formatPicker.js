/**
 * FormatPicker: the SearchPicker for formats, the same wherever a format is asked for: the player's favorites and last
 * used formats on top, then the families of swccgFormats.json (GET /hall/formats/json), each format with a line about it
 * and its wiki page. Buttons show one family only. An option with data-first stays above them all. Favorites are one list for the account. Until the families are here, the names alone are shown.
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
            groups: (items) => FormatPicker.families(items.filter((item) => !item.first)),
            tools: () => saved.get("formats").recent ? [{text: "Clear last used", run: () => saved.change("formats", (values) => {
                values.recent = "";
                return values;
            })}] : [],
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
            return {first: true};
        const code = item.value.split("@")[0], known = catalog.formats[code] || {};
        const family = known.family || item.option.getAttribute("data-family") || "Other";
        // the older codes are names people still know: "open40card", "open_no_shields"
        const words = [family, code].concat(known.formerCodes || []).join(" ");
        return {code: code, family: family, group: family, note: known.description || item.option.getAttribute("data-note"), words: words,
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

    static codes(text) {
        return text ? text.split(",") : [];
    }
}
FormatPicker.RECENT = 5;
FormatPicker.FAMILIES = ["Current play", "Decipher-era", "Premiere - Decipher sets", "Premiere - Virtual Original", "Premiere - Virtual Block",
    "Sealed", "Draft and Cube", "Novelty"];
window.FormatPicker = FormatPicker;
