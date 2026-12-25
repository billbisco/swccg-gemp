/**
 * Changes only what is different on the page (swccg-guild/work#1458). The clock alone redraws the table every second;
 * replacing the elements each time lost clicks that were under way, the keyboard's place and the picture pointed at.
 *
 * patch(live, html) makes the content of `live` equal to the html. An element with a key (a card, by its id, or data-key)
 * stays the same element for as long as it is on the table, also when it moves. An element with data-keep keeps its content.
 */
const TablePatch = {
    // A document that shows nothing: pictures in it are not loaded
    parse: function (html) {
        const holder = document.implementation.createHTMLDocument("").createElement("div");
        holder.innerHTML = html;
        return holder;
    },

    key: function (node) {
        if (node.nodeType !== 1)
            return null;
        const card = node.getAttribute("data-card");
        return card !== null ? "card " + card : node.getAttribute("data-key");
    },

    patch: function (live, next) {
        if (typeof next === "string")
            next = TablePatch.parse(next);
        const keyed = {};
        live.querySelectorAll("[data-card], [data-key]").forEach((element) => {
            const key = TablePatch.key(element);
            if (!keyed[key]) keyed[key] = element;
        });
        TablePatch.children(live, next, keyed);
    },

    /** Two elements without a key are the same thing when their tag and first class are. */
    kind: (node) => node.nodeType === 1 ? node.nodeName + " " + (node.getAttribute("class") || "").split(" ")[0] : String(node.nodeType),

    children: function (live, next, keyed) {
        const wanted = Array.from(next.childNodes), spare = Array.from(live.childNodes).filter((node) => TablePatch.key(node) === null);
        const chosen = wanted.map((node) => {
            const key = TablePatch.key(node);
            if (key !== null) {
                const known = keyed[key];
                // Not usable: another tag, or an element that would end up inside itself
                if (!known || known.nodeName !== node.nodeName || known.contains(live))
                    return null;
                delete keyed[key];
                return known;
            }
            const at = spare.findIndex((candidate) => TablePatch.kind(candidate) === TablePatch.kind(node));
            return at < 0 ? null : spare.splice(0, at + 1)[at];
        });
        Array.from(live.childNodes).forEach((node) => { if (chosen.indexOf(node) < 0) live.removeChild(node); });
        let at = live.firstChild;
        wanted.forEach((node, i) => {
            const element = chosen[i] || document.importNode(node, false);
            if (element !== at && at && at.nextSibling === element) { // the one before it moves, the others stay
                const mover = at;
                at = element;
                live.removeChild(mover);
            }
            if (element === at)
                at = at.nextSibling;
            else
                live.insertBefore(element, at);
            TablePatch.one(element, node, keyed);
        });
    },

    one: function (element, node, keyed) {
        if (node.nodeType !== 1) {
            if (element.data !== node.data) element.data = node.data;
            return;
        }
        // Mostly nothing in here is different, and the browser itself tells so much faster than a look at every attribute
        if (element.isEqualNode(node)) {
            element.querySelectorAll("[data-card], [data-key]").forEach((same) => delete keyed[TablePatch.key(same)]);
            return;
        }
        Array.from(node.attributes).forEach((a) => { if (element.getAttribute(a.name) !== a.value) element.setAttribute(a.name, a.value); });
        // what somebody opened stays open
        Array.from(element.attributes).forEach((a) => { if (!node.hasAttribute(a.name) && !(a.name === "open" && element.nodeName === "DETAILS")) element.removeAttribute(a.name); });
        if (!node.hasAttribute("data-keep"))
            TablePatch.children(element, node, keyed);
    }
};
