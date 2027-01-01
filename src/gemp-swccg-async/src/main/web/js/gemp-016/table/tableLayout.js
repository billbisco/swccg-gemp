/**
 * Where the systems go (ticket 1458): plain numbers in, a plan out, no page needed.
 *
 * A plan says how wide a card picture is, which systems share a row, how many cards stand side by side in a group and
 * how many locations stand side by side in a system. plan() tries the few sensible combinations, works out the largest
 * picture each allows, and takes the best. The order of the systems never changes: the server's order is the table's.
 */
const TableLayout = {
    /**
     * The hand: n whole cards that never scroll. On one line they overlap when they do not fit side by side, and shrink
     * only when less than STRIP of each would show. On a phone they stand in lines, as large as fits.
     * Returns {w, gap}; a negative gap is the overlap.
     */
    HAND: {w: 77, grown: 96, gap: 5, strip: 18, phone: 110, ratio: 1.403},
    hand: function (n, width, height, lines) {
        const o = Object.assign({}, TableLayout.HAND);
        // On a large window the hand's line is higher: its cards grow, side by side while that keeps them well readable
        const high = Math.floor(height / o.ratio);
        if (!lines && high > o.w)
            o.w = Math.min(high, Math.max(Math.min(high, o.grown), Math.floor((width - (n - 1) * o.gap) / n)));
        if (!lines && high > 0 && high < o.w - 1) // a low window
            o.w = high;
        if (n === 0)
            return {w: o.w, gap: o.gap};
        if (!lines) {
            const gap = n === 1 ? o.gap : Math.min(o.gap, Math.floor((width - n * o.w) / (n - 1)));
            if (o.w + gap >= o.strip)
                return {w: o.w, gap: gap};
            const w = Math.max(20, Math.floor(width - (n - 1) * o.strip)); // shows a strip of each and one whole card
            return {w: Math.min(o.w, w), gap: Math.min(o.gap, Math.floor((width - n * Math.min(o.w, w)) / (n - 1)))};
        }
        let best = 20;
        for (let across = 1; across <= n; across++) {
            const down = Math.ceil(n / across);
            best = Math.max(best, Math.floor(Math.min(o.phone, (width - (across - 1) * o.gap) / across, ((height - (down - 1) * o.gap) / down) / o.ratio)));
        }
        return {w: best, gap: o.gap};
    },

    /**
     * The hand as a fan (ticket 1954): n whole cards that overlap, the ones at the ends turned and a little lower. It never
     * scrolls; with more cards the overlap gets tighter, and on a screen for fingers there are more lines before less than
     * FINGER of a card shows. Returns {w, gap, rows, deg, drop}: deg for each step from the middle, drop in pixels for the
     * square of the steps.
     */
    FAN: {overlap: .22, deg: 3.2, most: 12, mostPhone: 6, fall: .11, finger: 32, grown: 132},
    fan: function (n, width, height, touch) {
        const o = TableLayout.FAN, ratio = TableLayout.HAND.ratio, room = ratio + o.fall + .12; // a turned card is higher than an upright one
        const plan = (rows) => {
            const w = Math.max(20, Math.floor(Math.min(touch ? TableLayout.HAND.phone : o.grown, height / rows / room, width / 1.25))), each = Math.ceil(n / rows);
            const step = each < 2 ? w : Math.min(w * (1 - o.overlap), (width - w * 1.25) / (each - 1));
            return {w: w, step: step, rows: rows, each: each};
        };
        let best = plan(1);
        for (let rows = 2; touch && best.step < o.finger && rows <= 4; rows++)
            best = plan(rows);
        const half = Math.max(.5, (best.each - 1) / 2), deg = Math.min(o.deg, (touch ? o.mostPhone : o.most) / half);
        return {w: best.w, gap: Math.floor(best.step - best.w), rows: best.rows, deg: Math.round(deg * 100) / 100, drop: Math.round(Math.min(best.step * deg * Math.PI / 360, best.w * o.fall / (half * half)) * 100) / 100};
    },

    /** Which place a card has in its line of the fan, counted from the middle: -1, 0, 1 for three cards. */
    fanPlace: function (i, n, rows) {
        const each = Math.ceil(n / rows), line = Math.floor(i / each), here = Math.min(each, n - line * each);
        return {f: i - line * each - (here - 1) / 2, ends: i - line * each === here - 1 && i < n - 1};
    },

    /**
     * A hand with a large card (~): rows of regular cards, and the large card at twice their size over two rows and two
     * columns. big says for each card whether it is large. Returns {w, gap, columns}.
     */
    handGrid: function (big, width, height, lines) {
        const o = TableLayout.HAND, most = lines ? o.phone : o.grown;
        let best = {w: 0, gap: o.gap, columns: 2};
        for (let columns = 2; columns <= Math.max(2, big.length * 2); columns++) {
            const rows = TableLayout.gridRows(big, columns);
            const w = Math.floor(Math.min(most, (width - (columns - 1) * o.gap) / columns, (height - (rows - 1) * o.gap) / rows / o.ratio));
            if (w > best.w)
                best = {w: w, gap: o.gap, columns: columns};
        }
        best.w = Math.max(12, best.w);
        return best;
    },

    /** How many rows these cards take, each at the first free place, as CSS "row dense" puts them. */
    gridRows: function (big, columns) {
        const taken = {}, free = (row, column) => !taken[row + " " + column];
        let rows = 0;
        big.forEach((large) => {
            const size = large ? 2 : 1;
            for (let row = 0; ; row++) for (let column = 0; column + size <= columns; column++) {
                const cells = large ? [[row, column], [row, column + 1], [row + 1, column], [row + 1, column + 1]] : [[row, column]];
                if (cells.every((c) => free(c[0], c[1]))) {
                    cells.forEach((c) => taken[c[0] + " " + c[1]] = true);
                    rows = Math.max(rows, row + size);
                    return;
                }
            }
        });
        return rows;
    },

    WIDEST: 150,
    NARROWEST: 34,
    TOTAL: 17, CHIP: 20,
    TOP: 14, // the line of an attached card is never lower: its name is readable
    // The gaps and borders of newTable.css; `narrow` is a phone
    ROOM: {gap: 5, head: 29, pad: 14, column: 14}, NARROW_ROOM: {gap: 3, head: 23, pad: 8, column: 7},

    room: (o) => o.narrow ? TableLayout.NARROW_ROOM : TableLayout.ROOM,

    /** Cards side by side in a group of n when at most `most` fit: 4 with room for 3 stand 2 and 2, not 3 and 1. */
    across: (n, most) => n <= most ? n : Math.ceil(n / Math.ceil(n / most)),

    unitHeight: (unit, w) => w * (unit.scale || 1) / unit.ratio + 4 + unit.tops * (Math.max(TableLayout.TOP, w * .137) + 1) + (unit.notes || 0) * 13,

    group: function (cards, most, w) {
        if (cards.length === 0)
            return {w: 0, h: 0};
        const across = TableLayout.across(cards.length, most);
        let h = 0;
        for (let i = 0; i < cards.length; i += across)
            h += Math.max.apply(null, cards.slice(i, i + across).map((c) => TableLayout.unitHeight(c, w))) + 3;
        return {w: across * w + 3 * (across - 1), h: h - 3};
    },

    /** The players on one side of a location: next to each other while there is room, then below. lines says how many in each. */
    half: function (groups, most, w, seats) {
        const sizes = groups.map((g) => {
            const size = TableLayout.group(g, most, w);
            return seats ? {w: Math.max(size.w, 34) + 6, h: size.h + TableLayout.CHIP + 4} : size;
        }).filter((s) => s.h > 0);
        const room = TableLayout.halfWidth(most, w), lines = [];
        let wide = 0, high = 0, x = 0, line = 0;
        sizes.forEach((s) => {
            if (!lines.length || x + 4 + s.w > room) {
                high += line + (lines.length ? 4 : 0);
                x = line = 0;
                lines.push(0);
            }
            lines[lines.length - 1]++;
            x += (x > 0 ? 4 : 0) + s.w;
            line = Math.max(line, s.h);
            wide = Math.max(wide, x);
        });
        return {w: wide, h: high + line, lines: lines};
    },

    halfWidth: (most, w) => (most + 1) * (w + 10),

    line: function (places, o, w) {
        let wide = 0, far = 0, site = 0, near = 0;
        places.forEach((p) => {
            const a = TableLayout.half(p.far, o.most, w, o.seats), b = TableLayout.half(p.near, o.most, w, o.seats);
            const total = o.power && !o.seats ? TableLayout.TOTAL : 0;
            const siteWidth = w * p.site.scale;
            wide += Math.max(a.w, b.w, siteWidth, p.least || 0);
            far = Math.max(far, a.h ? a.h + total : 0);
            near = Math.max(near, b.h ? b.h + total : 0);
            site = Math.max(site, TableLayout.unitHeight(p.site, w) + (p.above || 0));
        });
        return {w: wide + TableLayout.room(o).column * (places.length - 1), h: far + site + near + 6};
    },

    /** A system folded to a tile: its name, and under it a chip for each player who is there. */
    tile: (block, o) => ({w: Math.max(block.name.length * 7.5, block.chips * 46) + 14, h: block.chips ? 46 : o.narrow ? 40 : 27}),

    block: function (block, o, w) {
        if (block.folded)
            return TableLayout.tile(block, o);
        const lines = Math.ceil(block.places.length / o.per), across = TableLayout.across(block.places.length, o.per);
        let wide = block.name.length * 7.5, high = 0;
        for (let i = 0; i < lines; i++) {
            const size = TableLayout.line(block.places.slice(i * across, (i + 1) * across), o, w);
            wide = Math.max(wide, size.w);
            high += size.h + (i ? 6 : 0);
        }
        return {w: wide + TableLayout.room(o).pad, h: high + TableLayout.room(o).head};
    },

    // Systems where nobody is stand together in a few narrow columns, so the others get the room.
    item: function (item, o, w) {
        if (!item.quiet)
            return TableLayout.block(item.blocks[0], o, w);
        const columns = [];
        item.blocks.forEach((b, i) => {
            const size = TableLayout.block(b, o, w), c = i % o.quiet;
            columns[c] = {w: Math.max(columns[c] ? columns[c].w : 0, size.w), h: (columns[c] ? columns[c].h + TableLayout.room(o).gap : 0) + size.h};
        });
        return {w: columns.reduce((n, c) => n + c.w + TableLayout.room(o).gap, -TableLayout.room(o).gap), h: Math.max.apply(null, columns.map((c) => c.h))};
    },

    /** The rows with the least height at this picture width, or null when something is wider than the table. */
    rows: function (items, o, w, width) {
        const sizes = items.map((item) => TableLayout.item(item, o, w));
        const best = [{h: 0, rows: []}];
        for (let end = 1; end <= items.length; end++) {
            let wide = -TableLayout.room(o).gap, high = 0;
            for (let start = end - 1; start >= 0; start--) {
                wide += sizes[start].w + TableLayout.room(o).gap;
                high = Math.max(high, sizes[start].h);
                if (wide > width) break;
                if (!best[start]) continue;
                const h = best[start].h + (start > 0 ? TableLayout.room(o).gap : 0) + high;
                if (!best[end] || h < best[end].h)
                    best[end] = {h: h, rows: best[start].rows.concat([{from: start, to: end, h: high, sizes: sizes.slice(start, end)}])};
            }
        }
        return best[items.length] || null;
    },

    largest: function (items, o, space) {
        const fit = (w) => { const r = TableLayout.rows(items, o, w, space.width); return r && r.h <= space.height ? r : null; };
        let low = TableLayout.NARROWEST, high = TableLayout.WIDEST, found = fit(high);
        if (found)
            return Object.assign({w: high, fits: true, rows: found.rows}, o);
        found = fit(low);
        if (!found) { // it scrolls, so nothing is gained by making it narrower
            const rows = TableLayout.rows(items, o, low, space.width);
            return rows ? Object.assign({w: low, fits: false, high: rows.h, rows: rows.rows}, o) : null;
        }
        while (high - low > 1) {
            const mid = (low + high) >> 1, r = fit(mid);
            if (r) { low = mid; found = r; } else high = mid;
        }
        return Object.assign({w: low, fits: true, rows: found.rows}, o);
    },

    /**
     * items: [{quiet, blocks: [{name, places: [{far: [[unit]], near: [[unit]], site: unit}]}]}], space: {width, height}.
     * `before` is the plan on the screen: it stays while it is nearly as good, so the table does not jump about.
     */
    plan: function (items, space, options, before) {
        if (items.length === 0)
            return {w: TableLayout.WIDEST, fits: true, rows: [], most: 3, per: 99, quiet: 1};
        const cards = Math.max.apply(null, [1].concat(...items.map((i) => i.blocks.map((b) => Math.max.apply(null, [0].concat(b.places.map((p) => Math.max.apply(null, [0].concat(p.far.concat(p.near).map((g) => g.length))))))))));
        const places = Math.max.apply(null, [].concat(...items.map((i) => i.blocks.map((b) => b.places.length))));
        const quiet = Math.max.apply(null, [1].concat(items.map((i) => i.quiet ? i.blocks.length : 1)));
        // The locations of a system belong in one line, as on a real table; two lines must give much larger pictures.
        const worth = (p) => p.fits ? p.w * (p.per < places ? (options.narrow ? .95 : .87) : 1) - (p.most > 3 ? p.most - 3 : 0) : -p.high / 100;
        let best = null;
        const consider = (most, per, columns) => {
            const plan = TableLayout.largest(items, Object.assign({}, options, {most: most, per: per, quiet: columns}), space);
            if (plan && (!best || worth(plan) > worth(best)))
                best = plan;
        };
        for (let most = Math.min(2, cards); most <= Math.min(6, cards); most++)
            [99, 6, 5, 4, 3, 2].filter((per) => per === 99 || per < places).forEach((per) =>
                [1, 2, 3, 4, 5, quiet].filter((n, i, all) => n <= quiet && all.indexOf(n) === i).forEach((columns) => consider(most, per, columns)));
        if (!best) // something is wider than the table even at the smallest size: one location to a line, and it scrolls
            best = {w: TableLayout.NARROWEST, fits: false, rows: items.map((item, i) => ({from: i, to: i + 1, h: 1, sizes: [{w: 1, h: 1}]})), most: 2, per: 2, quiet: 1};
        const same = before && before.rows.length && before.rows[before.rows.length - 1].to === items.length && before.fits;
        if (same) {
            const o = Object.assign({}, options, {most: before.most, per: before.per, quiet: Math.min(before.quiet, quiet)});
            const kept = TableLayout.largest(items, o, space);
            if (kept && kept.fits && worth(kept) >= worth(best) * .9)
                return kept;
        }
        return best;
    }
};
