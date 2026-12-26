/**
 * FormatAbout: what a format is, in a few lines, where a player chooses one or is about to join a table in one: its line,
 * what is not as usual in it (the server's own words, FormatDefinitions.notes), what this table has chosen besides, and the
 * ways to more. The links open a page of their own, so that the form stays as it is. Nothing is shown for a format that the
 * server said nothing about.
 */
class FormatAbout {
    /** @param chosen the settings of the table that differ from the format, as the hall shows them, or nothing */
    static show(box, value, comm, chosen) {
        const root = $(box)[0], code = (value || "").split("@")[0], catalog = FormatPicker.catalog(comm);
        root.formatShown = value;
        const draw = () => {
            if (root.formatShown === value)
                FormatAbout.draw(root, catalog.formats[code], chosen || []);
        };
        if (catalog.arrived)
            return draw();
        root.textContent = "";
        catalog.waiting.push(draw);
    }

    static draw(root, format, chosen) {
        const make = SearchPicker.element;
        root.textContent = "";
        root.style.display = format ? "" : "none";
        if (!format)
            return;
        root.appendChild(make("p", "format-about-line")).textContent = format.description;
        const list = (heading, lines) => {
            if (!lines.length)
                return;
            const part = root.appendChild(make("p", "format-about-part"));
            part.appendChild(make("b", "")).textContent = heading + ": ";
            part.append(lines.join(" "));
        };
        list("Different here", format.notes || []);
        list("Chosen for this table", chosen.length ? [chosen.join(", ") + "."] : []);
        const links = root.appendChild(make("p", "format-about-links"));
        FormatAbout.links(format).forEach((link) => {
            links.appendChild(make("a", "", {href: link.href, target: "_blank", rel: "noopener noreferrer"})).textContent = link.text;
            links.append(" ");
        });
    }

    static links(format) {
        return [{text: "Sets, banned cards and rules", href: "formats.html?format=" + format.code},
            {text: "Compare with another format", href: "formats.html#help/formats?" + "compare=" + encodeURIComponent(format.code)},
            format.wiki ? {text: "On the wiki", href: FormatPicker.wikiPage(format.wiki)} : null].filter(Boolean);
    }
}
window.FormatAbout = FormatAbout;
