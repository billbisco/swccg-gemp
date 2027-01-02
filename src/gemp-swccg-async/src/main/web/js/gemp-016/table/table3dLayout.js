/**
 * Where everything lies on the 3D table (ticket 1905): plain numbers in, plain numbers out, no page and no
 * WebGL needed. A card is 1 wide and 1.4 high. x goes to the right and z towards me, as in Three.js when I sit at +z;
 * y is up. "near" is my side of the table.
 *
 * Nothing here counts on two players (ticket 2006): a location has any number of groups, and each edge of the table any
 * number of seats. With many of them they stand in several rows; plan() tries how many and takes what shows the largest cards.
 */
const Table3dLayout = {
    W: 1, H: 1.4,
    THICK: .014,        // a card; also how much higher the next one in a stack lies
    PEEK: .21,          // what shows of a card under another: its title
    STACK_PEEK: .07,    // of a face-down card under another
    MOST_PEEK: 1.3,     // more cards than that share the room
    GAP: .12, PLACE: .34, SYSTEM: .75, LINE: .55, STRIP: .5, EDGE: .7,
    PILES: ["reserve", "force", "used", "lost"],
    // Every card faces me. true: an opponent's cards face the opponent, as on a real table (Bill, 1 January 2027: try without)
    OPPONENTS_FACE_THEMSELVES: false,

    size: function (card) {
        const s = card.large && !card.faceDown ? 1.6 : 1, lying = card.horizontal && !card.faceDown;
        return {w: (lying ? Table3dLayout.H : Table3dLayout.W) * s, h: (lying ? Table3dLayout.W : Table3dLayout.H) * s, lying: lying, scale: s};
    },

    /** A card with what is on it: those lie under it and show their tops above it. Parts from the top left corner of the whole. */
    unit: function (card, scale) {
        const o = Table3dLayout, k = scale || 1, on = card.attached || [], own = o.size(card), w = own.w * k, h = own.h * k;
        const turned = card.sideways === true, footW = turned ? Math.max(w, h) : w, footH = turned ? Math.max(w, h) : h;
        const wanted = on.reduce((sum, a) => sum + (a.faceDown ? o.STACK_PEEK : o.PEEK) * k, 0), squeeze = wanted > o.MOST_PEEK * k ? o.MOST_PEEK * k / wanted : 1;
        const parts = [];
        let wide = footW, above = wanted * squeeze;
        parts.push({card: card, size: own, scale: k, x: 0, z: above + footH / 2, level: on.length, turned: turned});
        on.forEach((a, i) => {
            const size = o.size(a);
            above -= (a.faceDown ? o.STACK_PEEK : o.PEEK) * k * squeeze;
            // Its top is that much higher than the top of the one before it
            parts.push({card: a, size: size, scale: k, x: 0, z: above + size.h * k / 2, level: on.length - 1 - i, turned: a.sideways === true});
            wide = Math.max(wide, size.w * k);
        });
        return {w: wide, h: Math.max(wanted * squeeze + footH, ...parts.map((p) => p.z + p.size.h * k / 2)), parts: parts};
    },

    /** Units in rows of a given width, each row in the middle. */
    rows: function (units, width, gap) {
        const rows = [];
        units.forEach((u) => {
            const row = rows[rows.length - 1];
            if (row && row.w + gap + u.w <= width + .001) { row.units.push(u); row.w += gap + u.w; row.h = Math.max(row.h, u.h); }
            else rows.push({units: [u], w: u.w, h: u.h});
        });
        return {rows: rows, w: Math.max(0, ...rows.map((r) => r.w)), h: rows.reduce((sum, r) => sum + r.h, 0) + gap * Math.max(0, rows.length - 1)};
    },

    /** How many cards stand side by side in a group: the more there are the wider, so that no location gets very deep. */
    across: (n) => n <= 3 ? n : n <= 8 ? Math.ceil(n / 2) : Math.ceil(n / 3),

    /** reach: how wide the groups of one side may stand side by side before the next ones go behind them. */
    place: function (location, reach) {
        const o = Table3dLayout, cards = location.cards, shown = cards[cards.length - 1];
        const site = shown ? o.unit(Object.assign({}, shown, {attached: (shown.attached || []).concat(cards.slice(0, -1).reverse())})) : {w: 1, h: 1, parts: []};
        const side = (near) => {
            const groups = location.groups.filter((g) => g.near === near && g.cards.length).map((g) => {
                const units = g.cards.map((c) => o.unit(c)), n = o.across(units.length);
                let wide = 0;
                for (let i = 0; i < units.length; i += n)
                    wide = Math.max(wide, units.slice(i, i + n).reduce((sum, u) => sum + u.w + o.GAP, -o.GAP));
                return Object.assign(o.rows(units, wide, o.GAP), {group: g});
            });
            const lines = [];
            groups.forEach((g) => {
                const line = lines[lines.length - 1];
                if (line && line.w + o.GAP * 2 + g.w <= reach) { line.groups.push(g); line.w += o.GAP * 2 + g.w; line.h = Math.max(line.h, g.h); }
                else lines.push({groups: [g], w: g.w, h: g.h});
            });
            return {groups: groups, lines: lines, w: Math.max(0, ...lines.map((l) => l.w)), h: lines.reduce((sum, l) => sum + l.h, 0) + o.GAP * 2 * Math.max(0, lines.length - 1)};
        };
        const near = side(true), far = side(false);
        return {location: location, site: site, near: near, far: far, w: Math.max(site.w, near.w, far.w)};
    },

    /** The locations in one to five lines, in the server's order; a system is only split when that makes the cards much larger. */
    lines: function (places, aspect, least, strips) {
        const o = Table3dLayout;
        const gap = (i) => i === 0 ? 0 : places[i].location.system === places[i - 1].location.system ? o.PLACE : o.SYSTEM;
        const measure = (line) => {
            let w = 0;
            line.forEach((i, k) => w += places[i].w + (k ? gap(i) : 0));
            const far = Math.max(0, ...line.map((i) => places[i].far.h)), near = Math.max(0, ...line.map((i) => places[i].near.h)), site = Math.max(...line.map((i) => places[i].site.h));
            return {places: line, w: w, far: far ? far + o.GAP : 0, site: site, near: near ? near + o.GAP : 0};
        };
        let best = null;
        [true, false].forEach((whole) => { for (let count = 1; count <= Math.min(5, places.length); count++) {
            // The narrowest table on which they fit in this many lines; whole: no system is split
            const parts = [];
            places.forEach((p, i) => {
                if (whole && i && p.location.system === places[i - 1].location.system) { const part = parts[parts.length - 1]; part.list.push(i); part.w += gap(i) + p.w; }
                else parts.push({list: [i], w: p.w});
            });
            const pack = (width) => {
                const lines = [];
                let w = 0;
                parts.forEach((part) => {
                    const more = gap(part.list[0]) + part.w;
                    if (!lines.length || w + more > width + .001) { lines.push(part.list.slice()); w = part.w; }
                    else { lines[lines.length - 1].push(...part.list); w += more; }
                });
                return lines;
            };
            let low = Math.max(...parts.map((p) => p.w)), high = places.reduce((sum, p, i) => sum + p.w + gap(i), 0);
            for (let i = 0; i < 24; i++) {
                const mid = (low + high) / 2;
                if (pack(mid).length <= count) high = mid; else low = mid;
            }
            const lines = pack(high).map(measure), w = Math.max(least, ...lines.map((l) => l.w)) + 2 * o.EDGE;
            const h = lines.reduce((sum, l) => sum + l.far + l.site + l.near, 0) + o.LINE * (lines.length - 1) + strips(w - 2 * o.EDGE) + 2 * o.EDGE;
            const split = lines.filter((l, i) => i > 0 && places[l.places[0]].location.system === places[l.places[0] - 1].location.system).length;
            const worth = Math.min(aspect / w, 1 / (h * .82)) * Math.pow(.85, split) * Math.pow(.97, count - 1);
            if (!best || worth > best.worth)
                best = {lines: lines, worth: worth};
        } });
        return best || {lines: [], worth: 0};
    },

    SIDE: .86, // cards beside the table are a little smaller

    /** A player's edge of the table: the cards on their side, and their piles to the right. */
    strip: function (player, width) {
        const o = Table3dLayout, piles = (player.piles.frozen ? ["frozen"] : []).concat(o.PILES, player.piles.destiny ? ["destiny"] : []);
        const pilesW = piles.length * (o.W + .16) - .16, units = player.side.map((c) => o.unit(c, o.SIDE));
        const beside = width - pilesW - .6, own = units.length > 0 && beside < 2.2;
        const side = o.rows(units, own ? width : Math.max(1, beside), o.GAP);
        return {player: player, piles: piles, pilesW: pilesW, side: side, own: own, w: width, h: own ? o.H + o.GAP * 2 + side.h : Math.max(o.H, side.h)};
    },

    least: (player) => 4.5 + (player.piles.frozen ? 1.2 : 0) + (player.piles.destiny ? 1.2 : 0),

    /** model: TableModel.read(); aspect: width by height of the part of the screen the table has; named: a system's name. */
    plan: function (model, aspect, named) {
        const o = Table3dLayout, items = [], labels = [], mats = [], slots = [], hands = [];
        const edge = (near) => { // mine in the middle of my side, the others in seat order
            const all = TableModel.seated(model.players).filter((p) => p.near === near);
            return near ? all : all.slice().sort((a, b) => a.index - b.index);
        };
        const farSeats = edge(false), nearSeats = edge(true), widest = Math.max(farSeats.length, nearSeats.length);
        const one = Math.max(...model.players.map(o.least));
        // The seats of an edge in rows of at most this many
        const seatRows = (seats, across) => { const rows = [], n = Math.ceil(seats.length / Math.ceil(seats.length / across)); for (let i = 0; i < seats.length; i += n) rows.push(seats.slice(i, i + n)); return rows; };
        const strips = (seats, width) => seats.map((p) => o.strip(p, (width - (seats.length - 1) * o.STRIP) / seats.length));
        const high = (seats, across, width) => seatRows(seats, across).reduce((sum, row) => sum + Math.max(...strips(row, width).map((s) => s.h)) + o.STRIP, 0);
        let chosen = null;
        for (let across = widest; across >= 1; across--) (widest > 2 ? [99, 5.5, 3.6] : [99]).forEach((reach) => {
            const least = across * one + (across - 1) * o.STRIP, places = model.locations.map((l) => o.place(l, reach)), height = (width) => high(farSeats, across, width) + high(nearSeats, across, width);
            const found = places.length ? o.lines(places, aspect, least, height) : {lines: [], worth: Math.min(aspect / (least + 2 * o.EDGE), 1 / ((height(least) + 3) * .82))};
            if (!chosen || found.worth > chosen.worth * 1.03)
                chosen = {across: across, least: least, places: places, lines: found.lines, worth: found.worth};
        });
        const least = chosen.least, places = chosen.places, lines = chosen.lines;
        const width = Math.max(least, ...lines.map((l) => l.w));
        const seat = (id) => model.players.find((p) => p.id === id) || {near: true, index: 0};

        const put = (unit, x, z, owner) => unit.parts.forEach((p) => {
            const across = owner && !owner.near && o.OPPONENTS_FACE_THEMSELVES, middle = unit.h / 2;
            items.push({id: p.card.id, card: p.card, x: x, z: across ? z + 2 * middle - p.z : z + p.z, y: p.level * o.THICK, thick: o.THICK, w: p.size.w * p.scale, h: p.size.h * p.scale, lying: p.size.lying,
                yaw: (p.turned ? -Math.PI / 2 : 0) + (p.card.inverted && p.card.zone !== "LOCATIONS" ? Math.PI : 0) + (across ? Math.PI : 0), near: seat(p.card.owner).near, player: seat(p.card.owner).index});
            (p.card.notes || []).forEach((text, i) => labels.push({key: "note " + p.card.id + " " + i, kind: "note", text: text, x: x, y: p.level * o.THICK, z: z + p.z + i * .28}));
        });
        // outwards: 1 towards me, -1 away from me; z is where the rows begin
        const putRows = (rows, x, z, outwards, owner) => rows.rows.forEach((row) => {
            let left = x - row.w / 2;
            row.units.forEach((u) => { put(u, left + u.w / 2, outwards > 0 ? z : z - u.h, owner); left += u.w + o.GAP; });
            z += outwards * (row.h + o.GAP);
        });

        const putStrip = (strip, left, z, near) => { // z: the edge of the strip that is towards the middle of the table
            const player = strip.player, right = left + strip.w, out = near ? 1 : -1;
            const pilesZ = near ? z + (strip.own ? strip.side.h + o.GAP * 2 : 0) + o.H / 2 : z - (strip.own ? strip.side.h + o.GAP * 2 : 0) - o.H / 2;
            strip.piles.forEach((key, i) => {
                const card = player.piles[key], x = right - strip.pilesW + i * (o.W + .16) + o.W / 2, count = card ? parseInt(card.count, 10) || 1 : 0;
                slots.push({key: player.index + " " + key, x: x, z: pilesZ});
                if (card) {
                    const size = o.size(card), fit = Math.min(1, o.W / (size.lying ? size.h : size.w)), thick = Math.min(60, count) * o.THICK;
                    items.push({id: card.id, card: card, x: x, z: pilesZ, y: 0, thick: thick, w: size.w * fit, h: size.h * fit, lying: size.lying, yaw: size.lying ? -Math.PI / 2 : 0, near: near, player: player.index, pile: key});
                }
                labels.push({key: "pile " + player.index + " " + key, kind: "pile", text: card ? card.count || "1" : "0", name: {reserve: "Reserve", force: "Force", used: "Used", lost: "Lost", frozen: "Frozen", destiny: "Destiny"}[key],
                    x: x, y: card ? Math.min(60, count) * o.THICK : 0, z: pilesZ + o.H / 2 - .02, player: player.index});
            });
            const sideW = strip.own ? strip.w : strip.w - strip.pilesW - .6;
            putRows(strip.side, left + sideW / 2, z, out, player);
            // On the Reserve Deck, which is always there
            if (model.players.length > 2)
                labels.push({key: "seat " + player.index, kind: "seat", text: player.name, number: player.number, player: player.index, x: right - strip.pilesW + o.W / 2 + (strip.piles[0] === "frozen" ? o.W + .16 : 0), y: .3, z: pilesZ - .25});
            // The cards an opponent holds stand at the edge of the table with their backs to me; in several rows they would hide the row behind
            if (!near && Number(player.handSize) > 0 && farSeats.length <= chosen.across)
                hands.push({player: player.index, count: Math.min(16, Number(player.handSize)), x: left + strip.w / 2, z: z - strip.h - .35});
        };

        let z = 0;
        const areas = {};
        const putStrips = (all, near) => seatRows(all, chosen.across).forEach((seats) => {
            const list = strips(seats, width), h = Math.max(...list.map((s) => s.h));
            list.forEach((s, i) => {
                const left = -width / 2 + i * (s.w + o.STRIP), top = near ? z + o.STRIP : z;
                areas[s.player.index] = {x0: left, x1: left + s.w, z0: top, z1: top + h};
                putStrip(s, left, near ? z + o.STRIP : z + h, near);
            });
            z += h + o.STRIP;
        });
        putStrips(farSeats, false);
        const farEnd = z;
        lines.forEach((line, n) => {
            if (n) z += o.LINE;
            const top = z, siteZ = z + line.far;
            let x = -line.w / 2, mat = null;
            line.places.forEach((i, k) => {
                const p = places[i], system = p.location.system;
                if (k) x += system === places[i - 1].location.system ? o.PLACE : o.SYSTEM;
                if (!mat || mat.system !== system)
                    mats.push(mat = {system: system, name: named(system, i), x0: x, x1: x, z0: top, z1: top + line.far + line.site + line.near});
                mat.x1 = x + p.w;
                const middle = x + p.w / 2, siteAt = siteZ + (line.site - p.site.h) / 2;
                put(p.site, middle, siteAt, null);
                const groups = (side, near) => {
                    let begin = near ? siteZ + line.site + o.GAP : siteZ - o.GAP;
                    side.lines.forEach((row) => { let left = middle - row.w / 2; row.groups.forEach((g) => {
                        const at = left + g.w / 2;
                        putRows(g, at, begin, near ? 1 : -1, g.group.player);
                        if (g.group.power !== "" && g.group.power != null)
                            // Beside the location, where its cards begin: the same place whatever lies there
                            labels.push({key: "power " + i + " " + g.group.player.index, kind: "power", text: String(g.group.power), player: g.group.player.index, y: .06,
                                x: side.groups.length > 1 ? at : middle + p.site.w / 2, z: begin + (near ? -.6 : .6) * o.GAP});
                        left += g.w + o.GAP * 2;
                    }); begin += (near ? 1 : -1) * (row.h + o.GAP * 2); });
                };
                groups(p.far, false);
                groups(p.near, true);
                if (p.location.fight !== "")
                    mats.push({name: "", x0: x, x1: x + p.w, z0: top, z1: top + line.far + line.site + line.near, fight: true});
                p.at = {x: middle, z0: top, z1: top + line.far + line.site + line.near, w: p.w};
                x += p.w;
            });
            z += line.far + line.site + line.near;
        });
        if (!lines.length) z += 3;
        // What a player's table mat covers: with two players each their half, with more each their own place
        const middle = (farEnd + z) / 2;
        putStrips(nearSeats, true);
        const rugs = model.players.map((p) => {
            const a = areas[p.index], x = width / 2 + o.EDGE - .2;
            return Object.assign({player: p.index}, model.players.length > 2 ? {x0: a.x0 - .2, x1: a.x1 + .2, z0: a.z0 - .22, z1: a.z1 + .22}
                : p.near ? {x0: -x, x1: x, z0: middle + .05, z1: z + o.EDGE - .45} : {x0: -x, x1: x, z0: .25 - o.EDGE, z1: middle - .05});
        });

        // The middle of the table is 0
        const move = z / 2, all = [items, labels, slots, hands];
        all.forEach((list) => list.forEach((i) => i.z -= move));
        mats.concat(Object.values(areas), rugs).forEach((m) => { m.z0 -= move; m.z1 -= move; });
        return {areas: areas, rugs: rugs, items: items, labels: labels, mats: mats, slots: slots, hands: hands, width: width + 2 * o.EDGE, depth: z + 2 * o.EDGE,
            places: places.map((p) => p.at && {x: p.at.x, z: (p.at.z0 + p.at.z1) / 2 - move, w: p.at.w, h: p.at.z1 - p.at.z0})};
    }
};
