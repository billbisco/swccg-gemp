/**
 * What this page knows of the free table (#2017), and where everything lies on its screen. No page and no WebGL here:
 * test/js/freeTableTests.js runs it with Node.
 *
 * The server's table is the same for everybody: x along the two long sides, z from the far side (-) to the near one (+),
 * turns in degrees. On the screen I always sit at the near side, so for a seat at the far side everything is turned around.
 */
class FreeTableModel {
    constructor() {
        this.at = null;
        this.things = new Map();
        this.table = null;
        this.hand = [];
        this.look = null;
        this.shown = [];
        this.log = [];
        this.picked = new Set();
        // where the cards are that I drag: id -> [x, z] on the server's table. Cards under "ghost" are not laid down yet.
        this.carried = new Map();
        this.ghosts = [];
        this.facing = true;    // everybody's cards face me
        this.came = new Map(); // where a new card came from
    }

    // ---- what the server says

    /**
     * Takes an answer of the server. since: what it was asked with. An answer that is older than what is here already is left
     * out: all of it is here. Returns {events, whole, changed} or null.
     */
    take(view) {
        if (!view || !view.at)
            return null;
        const [epoch, number] = FreeTableModel.at(view.at), [mine, have] = FreeTableModel.at(this.at);
        if (!view.whole && (epoch !== mine || number <= have))
            return null;
        if (view.whole && epoch === mine && number < have)
            return null;
        const first = this.at === null;
        this.came.clear();
        if (view.whole) {
            this.things.clear();
            this.look = null;
            this.shown = [];
            this.log = [];
        }
        const before = new Map(), fresh = [], lent = this.table ? new Map(this.table.seats.map((s) => [s.seat, s.hand])) : new Map();
        (view.gone || []).forEach((id) => { before.set(id, this.things.get(id)); this.things.delete(id); this.picked.delete(id); });
        (view.things || []).forEach((thing) => {
            const old = this.things.get(thing.i);
            if (old) before.set(thing.i, old); else fresh.push(thing);
            this.things.set(thing.i, thing);
        });
        (view.live || []).forEach(([id, x, z]) => {
            const thing = this.things.get(id);
            if (thing) { thing.lx = x; thing.lz = z; }
        });
        if (view.table) this.table = view.table;
        if (view.hand) this.hand = view.hand;
        if (view.look !== undefined) this.look = view.look || null;
        if (view.shown) this.shown = view.shown;
        (view.log || []).forEach(([id, seat, text, when]) => {
            const line = {id: id, seat: seat, text: text, at: when}, same = this.log.findIndex((l) => l.id === id);
            if (same >= 0) this.log[same] = line; else this.log.push(line);
        });
        if (this.log.length > 300) this.log.splice(0, this.log.length - 300);
        if (!view.whole) this.sources(fresh, before, lent);
        this.at = view.at;
        return {events: (view.events || []).filter((e) => e.v > have || epoch !== mine), whole: !!view.whole, first: first, log: view.log || []};
    }

    static at(text) {
        const parts = String(text || ".0").split(".");
        return [parts[0], Number(parts[1])];
    }

    /** A new card comes from the pile that has one card less now, or from the hand of its player. */
    sources(fresh, before, lent) {
        if (!fresh.length) return;
        const piles = [];
        before.forEach((old, id) => { const now = this.things.get(id); if (old && old.n > (now ? now.n : 0)) piles.push(old); });
        const hand = this.table.seats.find((s) => lent.has(s.seat) && lent.get(s.seat) > s.hand);
        fresh.forEach((thing) => {
            if (piles.length) this.came.set(thing.i, {x: piles[0].x, z: piles[0].z, r: piles[0].r});
            else if (hand) this.came.set(thing.i, {seat: hand.seat});
        });
    }

    // ---- who and what

    get me() {
        return this.table && this.table.me !== undefined ? this.table.me : null;
    }

    seat(number) {
        return this.table ? this.table.seats.find((s) => s.seat === number) || null : null;
    }

    isCard(thing) {
        return !thing.kind && thing.n === 1;
    }

    isPile(thing) {
        return thing.kind !== "counter" && !this.isCard(thing);
    }

    /** Whether I may move it. The server decides; this is so that the page does not offer what can't be done. */
    mine(thing) {
        return this.me !== null && (thing.o === this.me || thing.o === -1);
    }

    mayMove(thing) {
        return this.mine(thing) || this.me !== null && this.table.anybody && this.isCard(thing);
    }

    pile(kind, seat) {
        const owner = seat === undefined ? this.me : seat;
        for (const thing of this.things.values())
            if (thing.kind === kind && thing.o === owner) return thing;
        return null;
    }

    /** What the cards on the table give me to activate: one, and my Force icons on every location. facts: blueprint -> what it is. */
    generation(facts) {
        const seat = this.seat(this.me);
        if (!seat || !this.table.game) return 1;
        let sum = 1;
        this.things.forEach((thing) => {
            const card = this.isCard(thing) && thing.top && thing.top.b && facts(thing.top.b);
            if (card && card.category === "LOCATION") sum += (seat.dark ? card.darkIcons : card.lightIcons) || 0;
        });
        return sum;
    }

    /** These and everything that is attached to them. */
    group(ids) {
        const all = new Set(ids);
        for (let more = true; more;) {
            more = false;
            this.things.forEach((thing, id) => { if (thing.on && all.has(thing.on) && !all.has(id)) { all.add(id); more = true; } });
        }
        return all;
    }

    root(thing) {
        let up = thing;
        for (let i = 0; i < 20 && up.on && this.things.has(up.on); i++) up = this.things.get(up.on);
        return up;
    }

    // ---- between the table and the screen

    get far() {
        const seat = this.seat(this.me);
        return !!seat && seat.far;
    }

    get middle() {
        return (this.table.x0 + this.table.x1) / 2;
    }

    toScreen(x, z) {
        const s = this.far ? -1 : 1;
        return {x: s * (x - this.middle), z: s * z};
    }

    toTable(x, z) {
        const s = this.far ? -1 : 1;
        return {x: s * x + this.middle, z: s * z};
    }

    /** Where a thing is now: in my hand, in somebody else's, or lying. */
    spot(thing) {
        const mine = this.carried.get(thing.i);
        return mine ? {x: mine[0], z: mine[1], held: true} : thing.held !== undefined && thing.held !== this.me ? {x: thing.lx, z: thing.lz, held: true} : {x: thing.x, z: thing.z, held: false};
    }

    /** Read sideways: a site with its front up. */
    isWide(thing) {
        return this.isCard(thing) && !!thing.top && !!thing.top.b && !!thing.top.wide;
    }

    /** A location: these lie in the middle row, and carry nothing. */
    isPlace(thing) {
        return this.isCard(thing) && !!thing.top && !!thing.top.place;
    }

    // ---- the picture

    /**
     * Everything for the scene (freeTableScene.js), in the form of Table3dLayout.plan: items, hands, slots, mats and labels.
     * options: {guides, glow(thing), back(dark, seat), mat(seat): the picture of a player's table mat or ""}
     */
    plan(options) {
        const t = this.table, width = t.x1 - t.x0, items = [], labels = [], slots = [], order = Array.from(this.things.values()).sort((a, b) => a.l - b.l), rad = Math.PI / 180;
        const carry = this.carried.size > 0;
        order.concat(this.ghosts).forEach((thing) => {
            const where = thing.ghost ? {x: thing.x, z: thing.z, held: true} : this.spot(thing);
            let at = this.toScreen(where.x, where.z), turn = thing.r + (this.far ? 180 : 0);
            // Who sits across has their cards the other way around: with "facing" their cards, and what hangs on them, are turned towards me
            const root = thing.ghost ? thing : this.root(thing);
            if (this.facing && root.o >= 0 && this.seat(root.o) && this.seat(root.o).far !== this.far) {
                const middle = root === thing ? at : ((r) => this.toScreen(r.x, r.z))(this.spot(root));
                at = {x: 2 * middle.x - at.x, z: 2 * middle.z - at.z};
                turn += 180;
            }
            if (thing.kind === "counter") {
                const item = {id: thing.i, x: at.x, z: at.z, yaw: 0, w: .62, h: .62, thick: .05, lying: false, pile: true, counter: true, card: {text: " ", counter: true}, held: where.held};
                this.lay(item, items);
                items.push(item);
                labels.push({key: "c" + thing.i, kind: "counter", id: thing.i, x: at.x, y: item.y + .06, z: at.z, text: String(thing.mark || 0), name: thing.name || ""});
                return;
            }
            const pile = this.isPile(thing), wide = this.isWide(thing);
            if (pile && thing.n === 0) {
                slots.push({x: at.x, z: at.z, id: thing.i, yaw: turn * rad});
                labels.push(this.pileLabel(thing, at, 0));
                return;
            }
            const yaw = (turn + (wide ? 90 : 0)) * rad, item = {
                id: thing.i, x: at.x, z: at.z, yaw: Math.atan2(Math.sin(yaw), Math.cos(yaw)), w: wide ? 1.4 : 1, h: wide ? 1 : 1.4, lying: wide, pile: pile,
                thick: pile ? Math.min(.75, .012 + thing.n * .009) : .012, player: thing.o, near: !this.seat(thing.o) || this.seat(thing.o).far === this.far, held: where.held,
                card: Object.assign({glow: options.glow ? options.glow(thing) : undefined}, thing.top)
            };
            if (!pile) item.card.back = undefined;
            if (thing.top && !thing.top.b) item.card.by = thing.o; // whose back it has
            this.lay(item, items);
            if (where.held) item.y += .45;
            const from = this.came.get(thing.i);
            if (from && from.seat === undefined) { const p = this.toScreen(from.x, from.z); item.from = {x: p.x, y: .5, z: p.z, yaw: item.yaw}; }
            else if (from && from.seat !== this.me) { const s = this.seat(from.seat), p = s && this.toScreen(s.x, (s.far ? -1 : 1) * t.half); if (p) item.from = {x: p.x, y: 1, z: p.z, yaw: item.yaw}; }
            items.push(item);
            if (pile) labels.push(this.pileLabel(thing, at, item.y + item.thick));
            if (thing.mark !== undefined) labels.push({key: "m" + thing.i, kind: "mark", id: thing.i, x: at.x, y: item.y + .03, z: at.z, text: String(thing.mark)});
        });
        const hands = t.seats.filter((s) => s.seat !== this.me && s.hand > 0).map((s) => {
            const at = this.toScreen(s.x, (s.far ? -1 : 1) * (t.half + .15));
            return {player: s.seat, count: s.hand, x: at.x, z: at.z, back: options.back ? options.back(s.dark, s.seat) : null};
        });
        t.seats.forEach((s) => {
            const at = this.toScreen(s.x, (s.far ? -1 : 1) * (t.half + (s.seat === this.me ? -.05 : .1)));
            if (s.seat !== this.me && t.seats.length > 2) labels.push({key: "s" + s.seat, kind: "seat", seat: s.seat, x: at.x, y: s.hand ? 1.5 : .1, z: at.z, text: s.name});
        });
        const mats = [], rugs = !options.mat ? [] : t.seats.map((s) => {
            const c = this.toScreen(s.x, 0).x, near = s.far === this.far;
            return {player: s.seat, x0: c - 8.85, x1: c + 8.85, z0: near ? .62 : .1 - t.half, z1: near ? t.half - .1 : -.62, picture: options.mat(s.seat), shelf: options.shelf ? options.shelf(s.seat) : ""};
        });
        if (options.guides) {
            mats.push({x0: -width / 2 + .7, x1: width / 2 - .5, z0: -.52, z1: .52, name: null});
            t.seats.forEach((s) => {
                const c = this.toScreen(s.x, 0).x, sign = s.far === this.far ? 1 : -1;
                const box = (a, b, c0, c1) => mats.push({x0: Math.min(c + sign * a, c + sign * b), x1: Math.max(c + sign * a, c + sign * b), z0: Math.min(sign * c0, sign * c1), z1: Math.max(sign * c0, sign * c1), name: null});
                box(-8.45, 1.1, 4.85, 5.85); // Objective, Effects and what else starts there
                box(-8.45, 8.45, 1.2, 3.75); // characters, ships and vehicles
            });
        }
        return {width: width, depth: t.half * 2, items: items, slots: slots, mats: mats, rugs: rugs, hands: hands, labels: labels, areas: [], places: [], carry: carry};
    }

    pileLabel(thing, at, y) {
        return {key: "p" + thing.i, kind: "pile", id: thing.i, owner: thing.o, x: at.x, y: y, z: at.z, text: String(thing.n), name: thing.name || "", mine: thing.o === this.me, looked: this.table.seats.some((s) => s.looks === thing.i && s.seat !== this.me)};
    }

    /** Puts an item on top of whatever it covers. items: those that lie lower. */
    lay(item, items) {
        item.y = 0;
        for (const other of items)
            if (other.y + other.thick > item.y && !other.held && FreeTableModel.cover(item, other))
                item.y = other.y + other.thick;
    }

    /** Whether two cards, turned as they are, have a place of the table in common. */
    static cover(a, b) {
        const dx = b.x - a.x, dz = b.z - a.z, far = (Math.hypot(a.w, a.h) + Math.hypot(b.w, b.h)) / 2;
        if (dx * dx + dz * dz >= far * far) return false;
        for (const [one, two] of [[a, b], [b, a]])
            for (const side of [0, 1]) {
                // the direction of one's side on the table, as in Table3dScene.box
                const c = Math.cos(one.yaw), s = Math.sin(one.yaw), ux = side ? s : c, uz = side ? c : -s, half = (side ? one.h : one.w) / 2 - .02;
                const c2 = Math.cos(two.yaw), s2 = Math.sin(two.yaw);
                const reach = Math.abs((ux * c2 - uz * s2) * two.w / 2) + Math.abs((ux * s2 + uz * c2) * two.h / 2);
                if (Math.abs(dx * ux + dz * uz) >= half + reach - .02) return false;
            }
        return true;
    }

    // ---- where something is laid down

    /** The pile that a card is laid on at this place of the server's table, or null. not: ids that are on their way themselves. */
    pileAt(x, z, not) {
        let best = null, near = .62;
        this.things.forEach((thing) => {
            if (!this.isPile(thing) || not && not.has(thing.i)) return;
            const far = Math.hypot(thing.x - x, (thing.z - z) * .8);
            if (far < near) { near = far; best = thing; }
        });
        return best;
    }

    /** The card that this one is laid on: a carrier, perhaps. Locations carry nothing by themselves. */
    cardAt(x, z, not) {
        let best = null, near = .6;
        this.things.forEach((thing) => {
            if (!this.isCard(thing) || !thing.top.b || this.isPlace(thing) || not && not.has(thing.i)) return;
            const far = Math.hypot(thing.x - x, (thing.z - z) * .8);
            if (far < near) { near = far; best = thing; }
        });
        return best;
    }

    static ROWS = [1.75, 3.2, 5.35];

    /** Cards come to lie in rows, locations side by side in the middle. place: it is a location. */
    snap(x, z, place, not) {
        if (place) {
            if (Math.abs(z) > .8) return {x: x, z: z};
            let at = x;
            this.things.forEach((thing) => {
                if (!this.isPlace(thing) || not && not.has(thing.i) || Math.abs(thing.z) > .3) return;
                const gap = x - thing.x;
                if (Math.abs(Math.abs(gap) - 1.55) < .45) at = thing.x + Math.sign(gap) * 1.55;
            });
            return {x: Math.round(at * 100) / 100, z: 0};
        }
        const row = FreeTableModel.ROWS.find((r) => Math.abs(Math.abs(z) - r) < .28);
        return {x: x, z: row === undefined ? z : Math.sign(z) * row};
    }
}

if (typeof module !== "undefined") module.exports = FreeTableModel;
