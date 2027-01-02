/**
 * Mouse, fingers and keys at the free table (#2017): dragging cards on the table, out of piles and out of my hand, choosing
 * several, the ring with what can be done with a card, and the camera.
 */
class FreeTableHands {
    constructor(page) {
        this.page = page;
        this.m = page.model;
        this.pickedHand = new Set(); // cards of my hand
        this.leaving = new Set();    // cards of my hand that are on their way out
        this.over = null;            // the pile that a card would be laid on now
        this.at = null;
        this.bind(page.q(".ft-canvas"));
        const hand = page.q(".ft-hand");
        hand.addEventListener("pointerdown", (e) => this.handDown(e));
        hand.addEventListener("pointermove", (e) => { const c = this.handCard(e.target); if (!this.hold && e.pointerType !== "touch") page.read(c, e.clientX); });
        hand.addEventListener("pointerleave", () => page.read(null));
        hand.addEventListener("contextmenu", (e) => { e.preventDefault(); const c = this.handCard(e.target); if (c && !this.touched) this.handRing(c, e.clientX, e.clientY); });
        page.q(".ft-marks").addEventListener("pointerdown", (e) => this.markDown(e));
        document.addEventListener("pointermove", (e) => this.move(e));
        document.addEventListener("pointerup", (e) => this.up(e));
        document.addEventListener("pointercancel", (e) => this.up(e, true));
        document.addEventListener("keydown", (e) => this.key(e));
        document.addEventListener("keyup", (e) => { if (e.key === " ") this.space = false; });
        document.addEventListener("pointerdown", (e) => { if (!page.q(".ft-ring").hidden && !e.target.closest(".ft-ring")) this.closeRing(); }, true);
        page.q(".ft-select").addEventListener("click", () => this.selecting(!this.framing));
        // while something is held and nothing moves, the others still see that it is held
        setInterval(() => { if (this.hold && this.hold.held) page.drag(this.places()); }, 2500);
    }

    selecting(on) {
        this.framing = on;
        const b = this.page.q(".ft-select");
        b.setAttribute("aria-pressed", on);
        if (on) this.page.say("Draw a frame around the cards.");
    }

    get scene() { return this.page.scene; }

    bind(canvas) {
        this.canvas = canvas;
        this.fingers = new Map();
        canvas.addEventListener("pointerdown", (e) => this.down(e));
        canvas.addEventListener("contextmenu", (e) => e.preventDefault());
        canvas.addEventListener("pointerleave", () => { if (!this.hold) { this.hover(null); this.at = null; } });
        canvas.addEventListener("dblclick", () => { const t = this.thingAt(this.at); if (t && this.m.isPile(t) && this.m.mine(t)) this.page.send({do: "put", p: t.i, k: 1, to: "hand"}); });
        canvas.addEventListener("wheel", (e) => {
            e.preventDefault();
            const p = this.point(e), by = e.deltaMode === 1 ? e.deltaY * 30 : e.deltaY;
            this.closeRing();
            if (this.scene) this.scene.zoom(Math.exp(Math.max(-240, Math.min(240, by)) * .0016), p.x, p.y);
        }, {passive: false});
    }

    point(e) { const b = this.canvas.getBoundingClientRect(); return {x: e.clientX - b.left, y: e.clientY - b.top, cx: e.clientX, cy: e.clientY}; }

    thingAt(p, not) {
        if (!p || !this.scene) return null;
        const id = this.scene.pickBut(p.x, p.y, not);
        return id === null ? null : this.m.things.get(id) || null;
    }

    /** The place on the server's table under this point of the screen. */
    spot(p) {
        const at = this.scene && this.scene.under(p.x, p.y);
        if (!at) return null;
        const t = this.m.toTable(at.x, at.z), half = this.m.table.half - .2;
        return {x: t.x, z: Math.max(-half, Math.min(half, t.z))};
    }

    // ---- pressing

    down(e) {
        const p = this.point(e), page = this.page;
        this.touched = e.pointerType === "touch";
        this.at = p;
        if (document.activeElement && document.activeElement !== document.body) document.activeElement.blur();
        this.fingers.set(e.pointerId, p);
        if (this.fingers.size === 2) { // two fingers: nearer, around and lower
            this.drop(true);
            clearTimeout(this.holding);
            this.hold = {kind: "camera2", pair: this.pair()};
            return;
        }
        if (this.hold) return;
        page.read(null);
        const thing = this.thingAt(p), pan = e.button === 1 || e.button === 0 && this.space;
        this.hold = {kind: pan ? "pan" : e.button === 2 ? "right" : "press", thing: thing, start: p, last: p, add: e.shiftKey || e.ctrlKey || e.metaKey, whole: e.shiftKey, moved: false};
        if (e.button === 1) e.preventDefault();
        if (this.touched && thing && thing.top && thing.top.b)
            this.holding = setTimeout(() => { if (this.hold && !this.hold.moved) { page.read(thing.top); this.hold = {kind: "read"}; } }, 420);
    }

    pair() {
        const [a, b] = Array.from(this.fingers.values());
        return {x: (a.x + b.x) / 2, y: (a.y + b.y) / 2, far: Math.max(20, Math.hypot(a.x - b.x, a.y - b.y)), turn: Math.atan2(b.y - a.y, b.x - a.x)};
    }

    /** A number on the table: the whole pile is taken by it. */
    markDown(e) {
        const mark = e.target.closest("[data-pile]"), thing = mark && this.m.things.get(mark.getAttribute("data-pile"));
        if (!thing || this.hold) return;
        e.preventDefault();
        this.touched = e.pointerType === "touch";
        const p = this.point(e);
        this.hold = {kind: e.button === 2 ? "right" : "press", thing: thing, start: p, last: p, whole: true, moved: false};
    }

    handCard(node) {
        const e = node.closest && node.closest(".ft-card");
        return e ? this.m.hand.find((c) => c.k === e.getAttribute("data-k")) || null : null;
    }

    handDown(e) {
        const card = this.handCard(e.target);
        if (!card || e.button === 2) return;
        e.preventDefault();
        this.touched = e.pointerType === "touch";
        const p = this.point(e);
        this.hold = {kind: "press", card: card, start: p, last: p, add: e.shiftKey || e.ctrlKey || e.metaKey, moved: false};
        if (this.touched)
            this.holding = setTimeout(() => { if (this.hold && !this.hold.moved) { this.page.read(card); this.hold = {kind: "read"}; } }, 420);
    }

    // ---- moving

    move(e) {
        const p = this.point(e), h = this.hold, page = this.page;
        if (!this.scene) return;
        if (this.fingers.has(e.pointerId)) this.fingers.set(e.pointerId, p);
        if (e.target === this.canvas) this.at = p;
        if (!h) {
            if (e.target === this.canvas && e.pointerType !== "touch") this.pointing(p);
            return;
        }
        if (h.kind === "camera2") {
            if (this.fingers.size !== 2) return;
            const next = this.pair(), turn = Math.atan2(Math.sin(next.turn - h.pair.turn), Math.cos(next.turn - h.pair.turn));
            this.scene.zoom(h.pair.far / next.far, next.x, next.y);
            this.scene.drag(h.pair.x, h.pair.y, next.x, next.y);
            this.scene.around(turn, 0);
            h.pair = next;
            return;
        }
        if (h.kind === "read") return;
        if (!h.moved) {
            if (Math.hypot(p.x - h.start.x, p.y - h.start.y) < (this.touched ? 9 : 5)) return;
            h.moved = true;
            clearTimeout(this.holding);
            this.closeRing();
            if (h.kind === "press") this.begin(h);
        }
        if (h.kind === "pan") this.scene.drag(h.last.x, h.last.y, p.x, p.y);
        if (h.kind === "right") this.scene.around(-(p.x - h.last.x) * .006, -(p.y - h.last.y) * .005);
        if (h.kind === "frame") this.frame(h.start, p);
        h.last = p;
        if (h.kind === "cards") { this.carry(p); this.atEdge(); }
    }

    /** The mouse is over something: its card is shown large. */
    pointing(p) {
        if (this.looking) return;
        this.looking = requestAnimationFrame(() => {
            this.looking = 0;
            if (this.hold || !this.scene) return;
            this.hover(this.thingAt(p), p);
        });
    }

    hover(thing, p) {
        const id = thing ? thing.i : null;
        if (!this.scene) return;
        this.scene.hover(id);
        this.canvas.style.cursor = this.attaching ? "crosshair" : id === null ? "" : "pointer";
        const ring = !this.page.q(".ft-ring").hidden;
        this.page.read(thing && !ring ? thing.top : null, p ? p.cx : 0);
    }

    /** A press has become a movement: of cards, of a frame, or of the table. */
    begin(h) {
        const m = this.m, page = this.page;
        if (h.card) { // out of my hand
            const cards = this.pickedHand.has(h.card.k) ? m.hand.filter((c) => this.pickedHand.has(c.k)) : [h.card];
            h.kind = "cards";
            h.from = "hand";
            h.keys = cards.map((c) => c.k);
            this.ghosts(cards);
            return;
        }
        const thing = h.thing;
        if (!thing || !m.mayMove(thing) && !(m.isPile(thing) && m.mine(thing))) {
            if (thing && m.me !== null && !this.touched) page.say(m.isPile(thing) ? "That is " + m.seat(thing.o).name + "'s pile." : "Only " + m.seat(thing.o).name + " moves this card.");
            if (this.touched && !this.framing) { h.kind = "pan"; return; }
            h.kind = "frame";
            return;
        }
        if (this.framing && !m.picked.has(thing.i)) { h.kind = "frame"; return; }
        h.kind = "cards";
        if (m.isPile(thing) && !h.whole && !m.picked.has(thing.i)) { // the top card
            h.from = "pile";
            h.pile = thing.i;
            this.ghosts([Object.assign({}, thing.top)], thing);
            return;
        }
        const ids = m.picked.has(thing.i) ? Array.from(m.picked) : [thing.i], roots = ids.filter((id) => { let t = m.things.get(id); while (t && t.on) { if (ids.includes(t.on)) return false; t = m.things.get(t.on); } return !!t && m.mayMove(m.things.get(id)); });
        h.from = "table";
        h.held = true;
        h.roots = roots;
        h.grab = this.spot(h.start);
        h.was = new Map(Array.from(m.group(roots), (id) => [id, [m.things.get(id).x, m.things.get(id).z]]));
        page.send({do: "hold", t: roots}, (error) => { if (error && this.hold === h) this.drop(true); });
    }

    /** Cards that are not on the table yet, and go with the mouse. */
    ghosts(cards, pile) {
        const me = this.m.seat(this.m.me), turn = pile ? pile.r : me.far ? 180 : 0;
        this.m.ghosts = cards.map((c, i) => ({i: "ghost" + i, ghost: true, n: 1, o: this.m.me, r: turn - (c.b && c.wide ? 90 : 0), x: 0, z: 0, l: 1e15 + i, top: c}));
    }

    carry(p) {
        const h = this.hold, m = this.m, page = this.page, inHand = this.inHand(p), at = this.spot(p);
        const player = document.elementsFromPoint(p.cx, p.cy).find((e) => e.classList && e.classList.contains("ft-player")), seat = player ? Number(player.getAttribute("data-seat")) : null;
        h.to = inHand ? "hand" : seat !== null && seat !== m.me ? "seat" + seat : "table";
        let over = null;
        if (at && h.from === "table" && h.grab) {
            const dx = at.x - h.grab.x, dz = at.z - h.grab.z, half = m.table.half - .2;
            const spots = new Map();
            h.was.forEach(([x, z], id) => {
                const place = [x + dx, Math.max(-half, Math.min(half, z + dz))];
                m.carried.set(id, place);
            });
            if (h.to === "table" && !h.whole) { const first = m.carried.get(h.roots[0]); over = m.pileAt(first[0], first[1], new Set(h.was.keys())); }
            page.drag(this.places());
            void spots;
        } else if (at) {
            m.ghosts.forEach((g, i) => { g.x = at.x + i * .45; g.z = at.z; });
            over = h.to === "table" ? m.pileAt(at.x, at.z, h.from === "pile" ? new Set([h.pile]) : null) : null;
        }
        if (h.from === "hand") {
            h.keys.forEach((k) => this.leaving.add(k));
            if (inHand) m.ghosts.forEach((g) => { g.x = 999; });
        }
        h.over = over && m.mine(over) ? over.i : over && h.from === "table" && m.things.get(h.roots[0]).o === over.o ? over.i : null;
        this.over = h.over;
        const tip = h.to === "hand" ? (h.from === "hand" ? "" : "Into my hand") : h.to !== "table" ? "Give to " + m.seat(seat).name : h.over ? "On " + (over.name ? "the " + over.name : "the pile") : "";
        this.tip(tip, p);
        page.redraw();
    }

    /** With cards in hand at the left or right edge the table goes on: to players far away. */
    atEdge() {
        if (this.edging) return;
        const step = () => {
            const h = this.hold, x = h && h.last.x, w = this.canvas.clientWidth, way = !h || h.kind !== "cards" || h.to === "hand" ? 0 : x < 24 ? -1 : x > w - 24 ? 1 : 0;
            if (!way || !this.scene) { this.edging = 0; return; }
            this.scene.steer({x: this.scene.view.x + way * this.scene.view.far * .012});
            this.carry(h.last);
            this.edging = requestAnimationFrame(step);
        };
        this.edging = requestAnimationFrame(step);
    }

    /** In front of somebody's place, at the middle row. */
    sendTo(ids, seat) {
        const roots = ids.filter((id) => !ids.includes((this.m.things.get(id) || {}).on)), z = seat.far ? -1.75 : 1.75;
        this.page.send({do: "move", m: roots.map((id, i) => [id, seat.x + (i - (roots.length - 1) / 2) * 1.1, z])}, (error) => { if (!error) this.page.visit(seat.seat); });
        this.m.picked.clear();
    }

    places() {
        return this.hold.roots.map((id) => [id].concat((this.m.carried.get(id) || [0, 0]).map((v) => Math.round(v * 100) / 100)));
    }

    inHand(p) {
        const hand = this.page.q(".ft-hand");
        if (hand.hidden) return false;
        const b = hand.getBoundingClientRect();
        return p.cy > b.top + 26 && p.cx > b.left && p.cx < b.right;
    }

    tip(text, p) {
        const box = this.page.q(".ft-tip");
        box.hidden = !text;
        if (!text) return;
        box.textContent = text;
        box.style.transform = "translate(" + Math.min(p.x + 16, innerWidth - 150) + "px," + Math.max(4, p.y - 42) + "px)";
    }

    frame(a, b) {
        const box = this.page.q(".ft-frame"), m = this.m;
        box.hidden = false;
        box.style.cssText = "left:" + Math.min(a.x, b.x) + "px;top:" + Math.min(a.y, b.y) + "px;width:" + Math.abs(a.x - b.x) + "px;height:" + Math.abs(a.y - b.y) + "px";
        const before = this.hold.before || (this.hold.before = this.hold.add ? new Set(m.picked) : new Set());
        m.picked = new Set(before);
        this.scene.inside(a.x, a.y, b.x, b.y).forEach((id) => { const t = m.things.get(id); if (t && m.mayMove(t) && !m.isPile(t)) m.picked.add(id); });
        this.page.redraw();
    }

    // ---- letting go

    up(e, cancelled) {
        this.fingers.delete(e.pointerId);
        clearTimeout(this.holding);
        const h = this.hold, p = this.point(e);
        if (!h) return;
        if (h.kind === "camera2") { if (!this.fingers.size) this.hold = null; return; }
        if (h.kind === "read") { this.page.read(null); this.hold = null; this.readHeld = true; setTimeout(() => this.readHeld = false, 300); return; }
        if (cancelled) return this.drop(true);
        if (!h.moved) { this.hold = null; return this.click(h, p); }
        if (h.kind === "frame") {
            this.page.q(".ft-frame").hidden = true;
            this.hold = null;
            this.selecting(false);
            const n = this.m.picked.size;
            if (n > 1) this.page.say(n + " cards chosen." + (this.touched ? " Tap one of them." : " Drag one of them, or right click."), 3);
            return;
        }
        if (h.kind !== "cards") { this.hold = null; return; }
        this.drop(false, e.altKey);
    }

    /** Ends carrying. The cards stay where they were let go until the server has answered. */
    drop(cancel, free) {
        const h = this.hold, m = this.m, page = this.page;
        this.hold = null;
        this.over = null;
        this.tip("");
        page.q(".ft-frame").hidden = true;
        if (!h || h.kind !== "cards") return;
        page.drag(null);
        const ghosts = m.ghosts, ids = h.was ? Array.from(h.was.keys()) : [];
        const done = (error) => {
            if (!this.hold || this.hold.kind !== "cards") m.ghosts = m.ghosts === ghosts ? [] : m.ghosts;
            ids.forEach((id) => { if (!this.hold || !this.hold.was || !this.hold.was.has(id)) m.carried.delete(id); });
            (h.keys || []).forEach((k) => this.leaving.delete(k));
            page.redraw();
            return error;
        };
        if (cancel) {
            if (h.from === "table") page.send({do: "letGo", t: h.roots});
            return done();
        }
        const source = h.from === "hand" ? {c: h.keys} : h.from === "pile" ? {p: h.pile, k: 1} : {t: h.roots};
        if (h.to === "hand") {
            if (h.from !== "hand") return page.send(Object.assign({do: "put", to: "hand"}, source), done);
            this.reorder(h);
            return done();
        }
        if (h.to && h.to !== "table") return page.send(Object.assign({do: "put", to: h.to}, source), done);
        if (h.over && !free) {
            const pile = m.things.get(h.over), own = pile.o === m.me && pile.kind;
            return page.send(Object.assign({do: "put", to: own ? pile.kind : pile.i}, source), done);
        }
        if (h.from === "table") {
            const moving = new Set(ids), single = h.roots.length === 1 && m.things.get(h.roots[0]);
            const first = m.carried.get(h.roots[0]) || h.was.get(h.roots[0]);
            let shift = [0, 0];
            if (page.set.snap && !free && single && !m.isPile(single)) { const s = m.snap(first[0], first[1], m.isPlace(single), moving); shift = [s.x - first[0], s.z - first[1]]; }
            ids.forEach((id) => { const at = m.carried.get(id); if (at) m.carried.set(id, [at[0] + shift[0], at[1] + shift[1]]); });
            const to = single && m.isCard(single) && !m.isPlace(single) ? m.cardAt(first[0], first[1], moving) : null;
            page.send({do: "move", m: h.roots.map((id) => [id].concat(m.carried.get(id) || h.was.get(id)))}, (error) => { done(error); if (!error && to) this.offerAttach(h.roots[0], to); });
            page.redraw();
            return;
        }
        const g = ghosts[0];
        if (!g || g.x === 999) return done();
        const s = page.set.snap && !free ? m.snap(g.x, g.z, !!(g.top.b && g.top.place)) : g;
        ghosts.forEach((one, i) => { one.x = s.x + i * .45; one.z = s.z; });
        const to = ghosts.length === 1 && g.top.b && !g.top.place ? m.cardAt(s.x, s.z) : null, before = new Set(m.things.keys()), card = g.top;
        page.send(Object.assign({do: "put", to: "table", x: Math.round(s.x * 100) / 100, z: Math.round(s.z * 100) / 100}, source), (error) => {
            done(error);
            if (error) return;
            if (h.from === "hand" && ghosts.length === 1) this.offerForce(card);
            if (to) setTimeout(() => { const laid = Array.from(m.things.values()).find((t) => !before.has(t.i) && t.o === m.me && m.isCard(t)); if (laid) this.offerAttach(laid.i, to); }, 60);
        });
        page.redraw();
    }

    offerAttach(id, to) {
        const page = this.page, thing = this.m.things.get(id);
        if (!thing || thing.on === to.i) return;
        page.chip("attach", "Attach to <b>" + FreeTable.esc(page.title(to.top)) + "</b>", () => page.send({do: "attach", t: [id], to: to.i}), 7);
    }

    /** A card that was played costs Force: one click pays it. */
    offerForce(card) {
        const page = this.page, fact = page.fact(card.b), pile = this.m.pile("force"), cost = fact ? Number(fact.deploy) : 0;
        if (this.m.table.game && cost > 0 && pile && pile.n > 0)
            page.chip("pay", "Use <b>" + cost + " Force</b> for " + FreeTable.esc(fact.title), () => page.send({do: "use", k: cost}), 9);
    }

    reorder(h) {
        const box = this.page.q(".ft-hand"), x = h.last.cx, rest = this.m.hand.filter((c) => !h.keys.includes(c.k)), cards = Array.from(box.querySelectorAll(".ft-card"));
        let at = rest.length;
        for (let i = 0; i < rest.length; i++) {
            const e = cards.find((c) => c.getAttribute("data-k") === rest[i].k), b = e && e.getBoundingClientRect();
            if (b && x < b.left + b.width / 2) { at = i; break; }
        }
        const moved = this.m.hand.filter((c) => h.keys.includes(c.k));
        this.m.hand = rest.slice(0, at).concat(moved, rest.slice(at));
        this.page.send({do: "order", c: this.m.hand.map((c) => c.k)});
    }

    // ---- clicking

    click(h, p) {
        const m = this.m, page = this.page;
        if (h.kind === "pan") return;
        if (h.card) {
            if (h.add) { if (this.pickedHand.has(h.card.k)) this.pickedHand.delete(h.card.k); else this.pickedHand.add(h.card.k); return page.redraw(); }
            return this.handRing(h.card, p.cx, p.cy);
        }
        const thing = h.thing;
        if (this.attaching) {
            const ids = this.attaching;
            this.attaching = null;
            if (thing && !ids.includes(thing.i)) page.send({do: "attach", t: ids, to: thing.i});
            return page.redraw();
        }
        if (h.kind === "right") {
            if (thing && !m.picked.has(thing.i)) m.picked = new Set(m.mayMove(thing) && !m.isPile(thing) ? [thing.i] : []);
            page.redraw();
            return thing ? this.ring(thing, p) : this.tableRing(p);
        }
        if (!thing) {
            if (!h.add) { m.picked.clear(); this.pickedHand.clear(); }
            return page.redraw();
        }
        if (h.add && !m.isPile(thing)) { if (m.picked.has(thing.i)) m.picked.delete(thing.i); else if (m.mayMove(thing)) m.picked.add(thing.i); return page.redraw(); }
        if (!m.picked.has(thing.i)) m.picked = new Set(m.mayMove(thing) && !m.isPile(thing) ? [thing.i] : []);
        page.redraw();
        if (this.touched || m.isPile(thing) || thing.kind === "counter") this.ring(thing, p);
    }

    // ---- the ring

    /** What can be done with a thing on the table, around it. */
    ring(thing, p) {
        const m = this.m, page = this.page, send = (move) => page.send(move), me = m.me;
        if (me === null) return thing.top && thing.top.b ? page.details(thing.top) : undefined;
        if (thing.kind === "counter")
            return this.openRing(p, String(thing.mark || 0), [["plus", "One more", "", () => send({do: "mark", t: thing.i, by: 1}), true], ["minus", "One less", "", () => send({do: "mark", t: thing.i, by: -1}), true],
                ["pen", "Set", "", () => page.prompt("Counter", "Number", thing.mark || 0, (v) => send({do: "mark", t: thing.i, k: Number(v) || 0}), true)], ["bin", "Take away", "", () => send({do: "counter", t: thing.i})]], thing.i);
        if (m.isPile(thing)) return this.pileRing(thing, p);
        const ids = m.picked.has(thing.i) ? Array.from(m.picked) : [thing.i], many = ids.length, top = thing.top, may = m.mayMove(thing), own = m.mine(thing);
        if (!may) return top.b ? page.details(top) : page.say("Only " + m.seat(thing.o).name + " moves this card.");
        const entries = [["turn", "Turn", "R", () => send({do: "turn", t: ids, by: -90})], ["flip", "Flip over", "F", () => send({do: "flip", t: ids})],
            thing.on ? ["link", "Detach", "", () => { const at = m.spot(thing); send({do: "move", m: [[thing.i, at.x + 1.1, at.z]]}); }] : ["link", "Attach", "A", () => this.attach(ids)]];
        if (own) entries.push(["hand", "To hand", "H", () => send({do: "put", t: ids, to: "hand"})]);
        entries.push(["used", "Used Pile", "U", () => this.toPile(ids, "used")], ["lost", "Lost Pile", "L", () => this.toPile(ids, "lost")]);
        if (many > 1) entries.push(["stack", "Make a pile", "G", () => send({do: "stack", t: ids})]);
        else entries.push(["pen", "Marker", "", () => page.prompt("Marker", "Number on " + page.title(top) + " (empty takes it away)", thing.mark === undefined ? "" : thing.mark, (v) => send(v === "" ? {do: "mark", t: thing.i} : {do: "mark", t: thing.i, k: Number(v) || 0}), true)]);
        entries.push(["more", "More", "", () => this.menu(p, [
            top.b ? ["Read the card", () => page.details(top)] : own ? ["Look at it", () => send({do: "look", p: thing.i})] : null,
            ["Turn upside down", () => send({do: "turn", t: ids, by: 180})],
            own ? ["On top of the Reserve Deck", () => this.toPile(ids, "reserve")] : null, own ? ["Under the Reserve Deck", () => this.toPile(ids, "reserve", true)] : null,
            ...(m.table.seats.length > 2 ? this.others().map((s) => ["Move to " + s.name + "'s place", () => this.sendTo(ids, s)]) : []),
            own ? ["On the Force Pile", () => this.toPile(ids, "force")] : null, own && m.pile("outside") ? ["Outside the deck", () => this.toPile(ids, "outside")] : null
        ].concat(own ? this.others().map((s) => ["Give to " + s.name, () => send({do: "put", t: ids, to: "seat" + s.seat})]) : []))]);
        this.openRing(p, many > 1 ? many + " cards" : page.title(top), entries, thing.i);
    }

    others() { return this.m.table.seats.filter((s) => s.seat !== this.m.me); }

    /** Each card to the pile of whoever it belongs to. */
    toPile(ids, kind, under) {
        const by = new Map(), m = this.m;
        ids.forEach((id) => { const t = m.things.get(id); if (t) by.set(t.o, (by.get(t.o) || []).concat(id)); });
        by.forEach((some, owner) => {
            const pile = m.pile(kind, owner);
            this.page.send({do: "put", t: some, to: owner === m.me || owner === -1 || !pile ? kind : pile.i, under: !!under});
        });
        m.picked.clear();
    }

    attach(ids) {
        this.attaching = ids;
        this.page.say("Now " + (this.touched ? "tap" : "click") + " the card it goes on.", 6);
        this.canvas.style.cursor = "crosshair";
    }

    pileRing(pile, p) {
        const m = this.m, page = this.page, send = (move) => page.send(move), own = m.mine(pile), id = pile.i, open = pile.n > 0 && pile.top && pile.top.b, many = pile.n > 1;
        const name = pile.name || "Pile of " + pile.n;
        if (!own) {
            const entries = [];
            if (many) entries.push(["cut", "Cut", "", () => send({do: "cut", p: id})]);
            if (open) entries.push(["eye", "Look through", "V", () => send({do: "look", p: id})]);
            return entries.length ? this.openRing(p, name, entries, id) : undefined;
        }
        if (!pile.n) return this.menu(p, [["Take the empty pile along: drag its name", () => {}]].slice(0, 0).concat([["Nothing lies here", () => {}]]));
        const ask = (title, run) => page.prompt(title, "How many cards", 2, (v) => { const k = Number(v); if (k > 0) run(k); }, true);
        this.openRing(p, name, [
            ["hand", "Draw", "D", () => send({do: "put", p: id, k: 1, to: "hand"})],
            ["card", "Lay top card open", "", () => send({do: "put", p: id, k: 1, to: "table", up: true})],
            ["star", "Destiny", "Y", () => send({do: "destiny", p: id})],
            ["shuffle", "Shuffle", "S", () => send({do: "shuffle", p: id})],
            ["eye", "Look through", "V", () => send({do: "look", p: id})],
            ["peek", "Top cards", "", () => ask("Look at the top cards", (k) => send({do: "look", p: id, k: k}))],
            ["cut", "Cut", "", () => send({do: "cut", p: id})],
            ["more", "More", "", () => this.menu(p, [
                ["Draw several", () => ask("Draw several cards", (k) => send({do: "put", p: id, k: k, to: "hand"}))],
                ["Turn the top card over", () => send({do: "flipTop", p: id})],
                pile.kind === "lost" ? ["Retrieve to the Used Pile", () => ask("Retrieve", (k) => send({do: "retrieve", k: k}))] : null,
                pile.kind === "lost" ? null : ["Top card to the Lost Pile", () => send({do: "put", p: id, k: 1, to: "lost"})],
                ["Bottom card into my hand", () => send({do: "put", p: id, k: 1, bottom: true, to: "hand"})],
                many && pile.n <= 30 ? ["Spread the cards", () => send({do: "spread", p: id})] : null,
                pile.kind === "used" ? ["Put it under the Reserve Deck", () => send({do: "recirculate"})] : null,
                ["Turn the whole pile over", () => send({do: "flip", t: [id]})], ["Turn it sideways", () => send({do: "turn", t: [id], by: -90})],
                pile.kind ? null : ["Name it", () => page.prompt("Name of the pile", "Name", pile.name || "", (v) => send({do: "name", p: id, name: v}))]
            ])]
        ], id);
    }

    handRing(card, x, y) {
        const m = this.m, page = this.page, chosen = this.pickedHand.has(card.k) ? m.hand.filter((c) => this.pickedHand.has(c.k)).map((c) => c.k) : [card.k], one = chosen.length === 1;
        const put = (more) => { this.pickedHand.clear(); page.send(Object.assign({do: "put", c: chosen}, more), (error) => { if (!error && one && more.to === "table" && more.up !== false) this.offerForce(card); }); };
        const p = {x: x - this.canvas.getBoundingClientRect().left, y: y - this.canvas.getBoundingClientRect().top - 60, cx: x, cy: y - 60};
        this.openRing(p, one ? page.title(card) : chosen.length + " cards", [
            ["card", "Play", "", () => put({to: "table"})], ["flip", "Face down", "", () => put({to: "table", up: false})],
            ["used", "Used Pile", "", () => put({to: "used"})], ["lost", "Lost Pile", "", () => put({to: "lost"})],
            ["eye", "Show", "", () => this.menu(p, [["To everybody", () => page.send({do: "show", c: chosen})]].concat(this.others().map((s) => ["To " + s.name, () => page.send({do: "show", c: chosen, to: s.seat})]), [["My whole hand to everybody", () => page.send({do: "show"})]]))],
            ["book", "Read", "E", () => page.details(card)],
            ["more", "More", "", () => this.menu(p, [["On top of the Reserve Deck", () => put({to: "reserve"})], ["Under the Reserve Deck", () => put({to: "reserve", under: true})], ["On the Force Pile", () => put({to: "force"})]]
                .concat(this.others().map((s) => ["Give to " + s.name, () => put({to: "seat" + s.seat})])))]
        ]);
    }

    tableRing(p) {
        const at = this.spot(p), page = this.page;
        if (!at || this.m.me === null) return;
        this.openRing(p, "", [["pin", "Point here", "P", () => this.ping(p)], ["plus", "Counter", "", () => page.prompt("A new counter", "Name (or nothing)", "", (v) => page.send({do: "counter", x: at.x, z: at.z, name: v}))],
            ["die", "Roll a die", "", () => page.send({do: "roll", sides: 6})], ["coin", "Flip a coin", "", () => page.send({do: "roll", sides: 2})]]);
    }

    ping(p) {
        const at = this.spot(p), s = at && this.m.toScreen(at.x, at.z);
        if (!at) return;
        this.page.ping(s.x, s.z, this.m.me);
        this.page.send({do: "ping", x: at.x, z: at.z});
    }

    static ICONS = {
        turn: "M19 12a7 7 0 1 1-2-5M17 3v4h-4", flip: "M4 10V6h11M12 3l3 3-3 3M20 14v4H9M12 15l-3 3 3 3", link: "M10 14l4-4M8 11l-2 2a3.5 3.5 0 0 0 5 5l2-2M16 13l2-2a3.5 3.5 0 0 0-5-5l-2 2", hand: "M7 20h9l3-8-2-1-2 2V5h-2v6V4h-2v7V5H9v9l-3-2-1 2z",
        used: "M5 8l7-4 7 4-7 4zM5 12l7 4 7-4M5 16l7 4 7-4", lost: "M7 7l10 10M17 7L7 17", stack: "M6 9h9v12H6zM9 6h9v12", pen: "M5 19l1-4L16 5l3 3L9 18z", more: "M6 12h.01M12 12h.01M18 12h.01", plus: "M12 6v12M6 12h12", minus: "M6 12h12", bin: "M6 8h12M9 8V5h6v3M8 8l1 12h6l1-12",
        card: "M7 3h10v18H7z", star: "M12 4l2.4 5 5.6.8-4 3.9.9 5.5-4.9-2.6-4.9 2.6.9-5.5-4-3.9 5.6-.8z", shuffle: "M4 7h3l9 10h4M4 17h3l3-3.5M13 9.500l3-2.500h4M18 4l3 3-3 3M18 14l3 3-3 3", eye: "M3 12c3-5 6-6.500 9-6.500s6 1.500 9 6.500c-3 5-6 6.500-9 6.500S6 17 3 12zM12 9.500a2.500 2.500 0 1 0 0 5 2.500 2.500 0 0 0 0-5", peek: "M5 10h14v11H5zM7 7h10M9 4h6",
        cut: "M4 6h12v5H4zM8 14h12v5H8z", pin: "M12 21s-6-6-6-11a6 6 0 0 1 12 0c0 5-6 11-6 11zM12 8v4", die: "M5 5h14v14H5zM9 9h.01M15 15h.01M12 12h.01", coin: "M12 4a8 8 0 1 0 0 16 8 8 0 0 0 0-16M12 8v8", book: "M5 5h6l1 1 1-1h6v14h-6l-1 1-1-1H5zM12 6v13"
    };

    /** entries: [icon, words, key, run, stays]. id: the thing it is about, which it goes along with. */
    openRing(p, title, entries, id) {
        const box = this.page.q(".ft-ring"), n = entries.length, small = innerWidth < 560 || innerHeight < 480, size = small ? 62 : 68, r = Math.max(n < 4 ? 62 : 74, size * n / 5.6) * (small ? .95 : 1);
        this.page.read(null);
        this.ringFor = {p: p, r: r + size / 2, id: id};
        box.className = "ft-ring";
        box.innerHTML = "<button type='button' class='ft-hub' aria-label='Close'>" + FreeTable.esc(title) + "</button>" + entries.map(([icon, words, key], i) => {
            const a = (i / n) * 2 * Math.PI - Math.PI / 2;
            return "<button type='button' data-entry='" + i + "' style='width:" + size + "px;height:" + size + "px;transform:translate(-50%,-50%) translate(" + (Math.cos(a) * r).toFixed(1) + "px," + (Math.sin(a) * r).toFixed(1) + "px)'><svg viewBox='0 0 24 24' aria-hidden='true'><path d='" + (FreeTableHands.ICONS[icon] || "") + "'/></svg><span>" + words + "</span>" + (key && !this.page.touch ? "<kbd>" + key + "</kbd>" : "") + "</button>";
        }).join("");
        box.hidden = false;
        // a finger that opened it is let go, and the browser makes a click of that
        const opened = this.touched ? Date.now() + 350 : 0;
        box.onclick = (e) => {
            if (Date.now() < opened) return;
            const b = e.target.closest("button"), entry = b && entries[b.getAttribute("data-entry")];
            if (!b) return;
            if (!entry || !entry[4]) this.closeRing();
            if (entry) entry[3]();
            if (entry && entry[4] && id) { const t = this.m.things.get(id); if (t) t.mark = (t.mark || 0) + (entry[0] === "plus" ? 1 : -1); box.querySelector(".ft-hub").textContent = t ? t.mark : ""; this.page.redraw(); }
        };
        this.placeRing();
    }

    placeRing() {
        const f = this.ringFor, box = this.page.q(".ft-ring"), card = f.id && this.scene && this.scene.cards.get(f.id);
        let at = f.p;
        if (card && !f.list) { const s = this.scene.spot(card.at.x, card.at.y + .05, card.at.z); at = {x: s.x, y: s.y}; }
        const w = this.page.root.clientWidth, h = this.page.root.clientHeight, k = f.r + 6;
        const x = Math.max(k, Math.min(w - k, at.x)), y = Math.max(k, Math.min(h - k, at.y));
        box.style.transform = "translate(" + x.toFixed(0) + "px," + y.toFixed(0) + "px)";
    }

    menu(p, entries) {
        const box = this.page.q(".ft-ring"), list = entries.filter(Boolean);
        this.ringFor = {p: p, r: 20, list: true};
        box.className = "ft-ring ft-list";
        box.innerHTML = list.map(([words], i) => "<button type='button' data-entry='" + i + "'>" + FreeTable.esc(words) + "</button>").join("");
        box.hidden = false;
        box.onclick = (e) => { const b = e.target.closest("button"); if (!b) return; this.closeRing(); list[b.getAttribute("data-entry")][1](); };
        const w = box.offsetWidth, h = box.offsetHeight, x = Math.max(6, Math.min(this.page.root.clientWidth - w - 6, p.x - w / 2)), y = Math.max(6, Math.min(this.page.root.clientHeight - h - 6, p.y - 20));
        this.placeRing = this.placeRing; // the list stays where it is
        box.style.transform = "translate(" + x + "px," + y + "px)";
        this.ringFor = null;
    }

    closeRing() {
        this.page.q(".ft-ring").hidden = true;
        this.ringFor = null;
    }

    // ---- keys

    key(e) {
        const page = this.page, m = this.m;
        if (page.left || !page.sits || e.target.closest && e.target.closest("input, textarea, select") || !page.q(".ft-sheet").hidden && e.key !== "Escape") return;
        if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "z") { e.preventDefault(); return page.undo(); }
        if (e.ctrlKey || e.metaKey || e.altKey) return;
        const thing = this.thingAt(this.at), ids = m.picked.size ? Array.from(m.picked) : thing && !m.isPile(thing) ? [thing.i] : [], pile = thing && m.isPile(thing) ? thing : null, send = (move) => page.send(move);
        const steps = {ArrowLeft: [-1, 0], ArrowRight: [1, 0], ArrowUp: [0, -1], ArrowDown: [0, 1]}[e.key];
        if (steps && this.scene && !(e.target.closest && e.target.closest("button"))) { e.preventDefault(); const v = this.scene.view, by = v.far * .07; return this.scene.steer({x: v.x + steps[0] * by, z: v.z + steps[1] * by}); }
        switch (e.key.length === 1 ? e.key.toLowerCase() : e.key) {
            case "Escape":
                if (!page.q(".ft-sheet").hidden) return m.shown.length ? send({do: "seen"}) : page.sheet(null);
                this.attaching = null;
                this.closeRing();
                m.picked.clear();
                this.pickedHand.clear();
                if (this.hold && this.hold.kind === "cards") this.drop(true);
                return page.redraw();
            case " ": if (e.target.closest && e.target.closest("button")) return; e.preventDefault(); this.space = true; return;
            case "r": return ids.length ? send({do: "turn", t: ids, by: e.shiftKey ? 90 : -90}) : pile && m.mine(pile) ? send({do: "turn", t: [pile.i], by: -90}) : undefined;
            case "f": return ids.length ? send({do: "flip", t: ids}) : pile && m.mine(pile) ? send({do: "flipTop", p: pile.i}) : undefined;
            case "a": return ids.length ? this.attach(ids) : undefined;
            case "g": return ids.length > 1 ? (send({do: "stack", t: ids}), m.picked.clear()) : undefined;
            case "h": return ids.length ? send({do: "put", t: ids, to: "hand"}) : undefined;
            case "l": return ids.length ? this.toPile(ids, "lost") : undefined;
            case "u": return ids.length ? this.toPile(ids, "used") : undefined;
            case "d": return pile && m.mine(pile) ? send({do: "put", p: pile.i, k: 1, to: "hand"}) : page.press("draw");
            case "y": return send(pile && m.mine(pile) ? {do: "destiny", p: pile.i} : {do: "destiny"});
            case "s": return pile ? send({do: "shuffle", p: pile.i}) : undefined;
            case "v": return thing ? send({do: "look", p: thing.i}) : undefined;
            case "e": return thing && thing.top && thing.top.b ? page.details(thing.top) : undefined;
            case "p": return this.at ? this.ping(this.at) : undefined;
            case "c": return page.camera("seat");
            case "+": case "=": return this.scene && this.scene.steer({far: this.scene.view.far * .85});
            case "-": return this.scene && this.scene.steer({far: this.scene.view.far * 1.18});
        }
    }

    /** A card in a window: shown large while the mouse is on it, or a finger holds it. */
    readable(element, card) {
        element.onpointerenter = (e) => { if (e.pointerType !== "touch") this.page.read(card, e.clientX); };
        element.onpointerleave = (e) => { if (e.pointerType !== "touch") this.page.read(null); };
        element.onpointerdown = (e) => { if (e.pointerType === "touch") this.holding = setTimeout(() => { this.page.read(card); this.hold = {kind: "read"}; }, 420); };
        element.oncontextmenu = (e) => { e.preventDefault(); if (e.button === 2) this.page.details(card); };
    }
}
