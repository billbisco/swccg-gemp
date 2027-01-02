/**
 * The 3D table (ticket 1905): the Art table (TableView) with a table in space where that one has its systems and
 * its players' cards. Questions, hand, menus, chat, clocks and what a click does are the Art table's own.
 *
 * Table3dLayout says where everything lies, Table3dScene draws it. Every card on the 3D table also has an element on the
 * page, without a look of its own, where the card is: it is what the keyboard goes to and what a screen reader reads, and
 * everything that asks the Art table "where is this card" finds it.
 */
class Table3dView extends TableView {
    constructor(ui, facts, settings, actions, Scene) {
        super(ui, facts, settings, actions);
        this.Scene = Scene;
        this.scene = null;
        this.stage = $("<div class='t3-stage'></div>").insertBefore(this.board)[0];
        this.marks = $("<div class='t3-marks' aria-hidden='true'></div>").insertAfter(this.stage)[0];
        this.cameras = $("<div class='t3-cameras' role='group' aria-label='Look at the table'>" + [["seat", "My seat"], ["above", "From above"], ["across", "Other side"], ["next", "View"]].map(([id, label]) => "<button type='button' data-camera='" + id + "'>" + label + "</button>").join("") + "</div>").insertAfter(this.marks);
        this.cameras.delegate("button", "click", (e) => {
            const order = ["seat", "above", "across"], wanted = $(e.currentTarget).attr("data-camera");
            // A phone has one button that goes around
            this.camera = wanted !== "next" ? wanted : order[(order.indexOf(this.camera || "seat") + 1) % order.length];
            if (this.scene) this.scene.preset(this.camera);
            return false;
        });
        this.root.addClass("t3-root");
        this.at = null;       // the mouse or finger on the canvas
        this.quietUntil = 0;  // letting go after moving the camera is no click
        this.marksHtml = null;
        this.fighting = null;
        this.rooms = new RoomPicker(GEMP_SERVER, () => this.actions.redraw());
    }

    get id() {
        return "3d";
    }

    isLarge() {
        return false;
    }

    // ---- the page around it

    /** Name, clock and numbers. The piles and cards are on the table. */
    seat(player) {
        const many = this.many();
        const stat = (value, label) => "<div class='nt-stat'><b>" + TableView.esc(value) + "</b><span>" + label + "</span></div>";
        const out = player.outOfPlay && player.outOfPlay !== "0" ? "<button type='button' class='nt-out' data-out='" + player.index + "'><b>" + TableView.esc(player.outOfPlay) + "</b><span>Out</span></button>" : "";
        const choosing = player.choosing ? "<em class='nt-choosing-now'" + (this.phone() ? " aria-label='Choosing'" : "") + ">" + (this.phone() ? player.choosing.clock || "..." : ("Choosing " + player.choosing.clock).trim()) + "</em>" : "";
        const watch = this.model.spectator && !player.mine ? " data-watch='" + player.index + "'" : "";
        return "<div" + this.choice(player) + watch + " class='nt-seat t3-seat nt-s" + this.color(player) + (player.turn ? " nt-turn" : "") + (player.gone ? " nt-gone" : "") + "'>" + (many && !watch ? "<button type='button' class='nt-who t3-look' data-look3d='" + player.index + "' title='Look at this player\'s side'>" : "<div class='nt-who'>") + "<div class='nt-name'>" + this.badge(player) + "<b>" + TableView.esc(player.name) + "</b>" + this.titleTag(player) + choosing + "</div>"
            + (player.clock.text ? "<i class='nt-clock nt-" + (player.clock.level || "calm") + "'>" + TableView.esc(player.clock.text) + "</i>" : "") + (many && !watch ? "</button>" : "</div>") + "<div class='nt-numbers'>"
            + (many && !player.mine ? "" : stat(player.generation || "0", "Per turn")) + stat(this.life(player), "Life") + stat(player.handSize || "0", "Hand")
            + (player.race !== "" && !this.model.race ? stat(player.race, "Race") : "") + (player.politics !== "" ? stat(player.politics, "Politics") : "") + "</div>" + out + "</div>";
    }

    seats(model) {
        const row = (players, more) => players.length ? "<div class='nt-seats t3-seats" + more + (players.length > 2 ? " t3-several" : "") + "'>" + players.map((p) => this.seat(p)).join("") + "</div>" : "";
        const all = TableModel.seated(model.players);
        return {far: row(all.filter((p) => !p.near), ""), near: row(all.filter((p) => p.near), " nt-mine")};
    }

    /** The cards fight on the table; here are the numbers, and the destinies just drawn. A hand of sabacc has the Art table's panel. */
    fight(fight) {
        if (!fight || fight.kind === "Sabacc")
            return super.fight(fight);
        const place = fight.index == null ? null : this.model.locations[fight.index], shown = place && place.cards.length ? this.facts.get(place.cards[place.cards.length - 1].blueprintId) : null;
        const number = (value, label, more) => value === "" || value == null ? "" : "<div class='nt-fnumber" + (more || "") + "'><b>" + TableView.esc(value) + "</b><span>" + label + "</span></div>";
        const side = (s) => {
            const players = s.player ? [s.player] : (s.parties || []).map((p) => p.player);
            return "<div class='t3-side" + (s.player ? " nt-s" + this.color(s.player) : "") + "'><div class='nt-fname'>" + (players.length ? players.map((p) => this.badge(p) + "<b>" + TableView.esc(p.name) + "</b>").join(" ") : "<b>" + TableView.esc(s.role) + "</b>") + "</div><div class='t3-numbers'>"
                + number(s.total, fight.kind === "Battle" || fight.kind === "Attack" ? "Power" : "Total", " nt-fmain") + number(s.damage, "Damage left", " nt-fbad") + number(s.attrition, s.immune ? "Attrition (immune)" : "Attrition left", s.immune ? "" : " nt-fbad")
                + number(s.draws, "Destiny") + number(s.toPower, "To power") + number(s.toAttrition, "To attrition") + this.drawnNumbers(players) + "</div>" + players.filter((p) => p.piles.destiny).map((p) => "<div class='t3-drawn'>" + this.full(p.piles.destiny) + "</div>").join("") + "</div>";
        };
        return "<section class='t3-fight' data-key='fight3d' role='status'><h3>" + fight.kind + (shown ? " at " + TableView.esc(shown.title) : "") + "</h3><div class='t3-sides'>" + fight.sides.slice().reverse().map(side).join("<i>against</i>") + "</div></section>";
    }

    fitQuestion() {
        super.fitQuestion();
        // The buttons for the camera stand below the opponents' strip and any message under it, on a phone also below the numbers of a fight
        const top = this.board[0].getBoundingClientRect().top, over = this.board[0].querySelectorAll(".t3-seats:not(.nt-mine), .nt-news, .nt-race" + (this.phone() ? ", .t3-fight" : ""));
        if (over.length) this.measureTo("--t3-top", Math.round(Math.max(...Array.from(over, (e) => e.getBoundingClientRect().bottom)) - top + 6));
    }

    // ---- the table

    enter() {
        this.canvas = document.createElement("canvas");
        this.canvas.setAttribute("aria-hidden", "true");
        this.stage.appendChild(this.canvas);
        this.scene = new this.Scene({
            canvas: this.canvas, phone: this.phone(),
            url: (card) => Table3dView.pictures(card.image),
            words: (card) => card.text || (this.facts.get(card.blueprintId) || {}).title || "Card",
            framed: () => this.mark3d(), rested: () => this.keys3d(), lost: () => this.failed(new Error("WebGL context lost"))
        });
        this.bindCanvas(this.canvas);
    }

    /** The small picture and the scan. The two card backs are most of what lies on the table: they come with this page. */
    static pictures(image) {
        const back = /(light|dark)cardback/.exec(image || ""), own = back ? "images/cardback-" + back[1] + ".jpg" : null;
        if (/^images\/backs\//.test(image)) return {small: image, full: image}; // one that a player chose
        return own ? {small: own, full: own} : image ? {small: Card.thumbnailUrl(image), full: Card.resUrl(image)} : {small: null, full: null};
    }

    /** Another table is shown: the graphics card gets everything back. */
    leave() {
        if (this.scene) this.scene.dispose();
        this.scene = null;
        this.stage.textContent = this.marks.textContent = "";
        this.marksHtml = this.fighting = null;
    }

    /** In place of the Art table's systems. */
    fit() {
        const middle = $(".nt-middle", this.board)[0], blocks = $(".nt-blocks", this.board)[0], all = this.root[0].getBoundingClientRect(), free = middle ? middle.getBoundingClientRect() : null;
        if (!free || !all.width || !all.height)
            return true;
        if (!this.scene) this.enter();
        const fight = this.board[0].querySelector(".t3-fight"), model = this.onTable(this.model);
        const insets = {left: free.left - all.left, right: 0, top: free.top - all.top + (fight ? fight.offsetHeight + 4 : 0), bottom: 0};
        // On an upright phone the table ends above the bar with the buttons: a card seen between them would be tapped there
        const end = this.phone() && !this.flat() ? this.board[0].querySelector(".nt-foot").getBoundingClientRect().top : all.bottom;
        insets.bottom = end - free.bottom;
        // The strip of several partners is as wide as the table: their piles and cards lie above it, not under it
        const mine = this.phone() ? null : this.board[0].querySelector(".t3-seats.nt-mine");
        if (mine && mine.children.length > 1)
            insets.bottom = Math.max(insets.bottom, end - mine.getBoundingClientRect().top + 4);
        const width = Math.round(free.right - all.left), height = Math.round(end - all.top), groups = TableView.systems(model.locations);
        const plan = Table3dLayout.plan(model, (width - insets.left) / Math.max(80, height - insets.top - insets.bottom),
            (name, index) => this.systemName(groups.find((g) => g.places.some((p) => p.index === model.locations[index].index)) || {name: name, places: []}));
        plan.hands.forEach((hand) => hand.back = this.backOf(model.players.find((p) => p.index === hand.player)));
        plan.rugs.forEach((rug) => rug.picture = (model.players.find((p) => p.index === rug.player) || {}).mat);
        plan.rugs.forEach((rug) => rug.shelf = (model.players.find((p) => p.index === rug.player) || {}).shelf);
        this.plan = plan;

        const show = this.settings.get("power") ? plan.labels : plan.labels.filter((l) => l.kind !== "power");
        const marks = show.map((l) => "<div class='t3-" + l.kind + (l.player == null ? "" : " nt-s" + this.color(model.players.find((p) => p.index === l.player))) + "' data-key='" + TableView.esc(l.key) + "'>" + (l.kind === "pile" ? "<b>" + TableView.esc(l.text) + "</b><span>" + l.name + "</span>" : l.kind === "seat" ? "<i>" + TableView.esc(l.number) + "</i><b>" + TableView.esc(l.text) + "</b>" : TableView.esc(l.text)) + "</div>").join("");
        if (marks !== this.marksHtml) {
            this.marksHtml = marks;
            TablePatch.patch(this.marks, marks);
        }
        this.labels = show.map((l, i) => ({x: l.x, y: l.y, z: l.z, kind: l.kind, element: this.marks.children[i]}));
        const keys = plan.items.map((i) => "<div" + this.attrs(i.card, i.card.faceDown ? null : this.facts.get(i.card.blueprintId), "t3-key") + "></div>").join("");
        if (keys !== this.blocksHtml) {
            this.blocksHtml = keys;
            TablePatch.patch(blocks, keys);
        }
        this.scene.show(plan, {simple: this.settings.get("simple"), room: this.rooms.room, insets: insets, width: width, height: height});
        this.follow(model);
        return true;
    }

    /** A destiny shown beside the numbers of a fight is not on the table as well. */
    onTable(model) {
        const fight = model.fight && model.fight.kind !== "Sabacc" ? model.fight : null;
        if (!fight) return model;
        const inIt = (p) => fight.sides.some((s) => s.player === p || (s.parties || []).some((q) => q.player === p));
        const players = model.players.map((p) => inIt(p) && p.piles.destiny ? Object.assign({}, p, {piles: Object.assign({}, p.piles, {destiny: undefined})}) : p), now = (p) => players[model.players.indexOf(p)];
        return Object.assign({}, model, {players: players, locations: model.locations.map((l) => Object.assign({}, l, {groups: l.groups.map((g) => Object.assign({}, g, {player: now(g.player)}))}))});
    }

    backOf(player) {
        const card = player && Object.keys(player.piles).map((key) => player.piles[key]).find((c) => c && c.faceDown);
        return card && card.image ? Table3dView.pictures(card.image) : null;
    }

    /** The camera goes to a fight, and stays back far enough for every card that can be chosen. */
    follow(model) {
        const index = model.fight && model.fight.index != null ? model.fight.index : null;
        const chosen = index === null ? [] : this.plan.items.filter((i) => i.card.state === "can" || i.card.state === "picked");
        this.scene.visit(index, chosen);
    }

    /** With every frame: numbers and words stay on their cards. */
    mark3d() {
        const s = this.scene;
        if (!s || !this.labels) return;
        const far = s.spot(1, 0, 0).x - s.spot(0, 0, 0).x < 66; // no room for words beside a card's number
        if (far !== this.farAway) this.marks.classList.toggle("t3-faraway", this.farAway = far);
        this.labels.forEach((l) => {
            const at = s.spot(l.x, l.y, l.z), seen = at.seen && at.x > -40 && at.y > -40 && at.x < s.width + 40 && at.y < s.height + 40;
            l.element.style.transform = seen ? "translate(" + at.x.toFixed(1) + "px," + at.y.toFixed(1) + "px) translate(-50%,-50%)" : "translate(-999px,0)";
        });
    }

    /** When the camera stands still: the elements of the cards go where the cards are. */
    keys3d() {
        const blocks = $(".nt-blocks", this.board)[0], boxes = {};
        if (!this.scene || !blocks) return;
        this.plan.items.forEach((i) => boxes[i.id] = this.scene.box(i));
        Array.from(blocks.children).forEach((e) => {
            const b = boxes[e.getAttribute("data-card")];
            if (b) e.style.cssText = "left:" + b.left.toFixed(0) + "px;top:" + b.top.toFixed(0) + "px;width:" + b.width.toFixed(0) + "px;height:" + b.height.toFixed(0) + "px";
        });
    }

    // ---- mouse and fingers

    /** What is under the mouse is a card of the scene. */
    target(node, plain) {
        if (node !== this.canvas) {
            const room = node.closest("[data-room]");
            if (room) return {name: "data-room", value: room.getAttribute("data-room")};
            const look = node.closest("[data-look3d]");
            return look && !node.closest("[data-pick], [data-enemy]") ? {name: "data-look3d", value: look.getAttribute("data-look3d")} : super.target(node, plain);
        }
        const id = this.at && Date.now() > this.quietUntil ? this.scene.pick(this.at.x, this.at.y) : null;
        return id === null ? null : {name: "data-card", value: id};
    }

    act(target, e, question) {
        if (target.name === "data-room")
            return this.rooms.press(target.value.replace(/^usual$/, ""));
        if (target.name !== "data-look3d")
            return super.act(target, e, question);
        if (this.scene) this.scene.look(Number(target.value));
    }

    /**
     * Mouse: drag moves the table, the wheel goes nearer, drag with the right button walks around it. Fingers: one moves the
     * table, two go nearer, turn and tilt. A press without moving is a click; holding a card shows its details.
     */
    bindCanvas(canvas) {
        const fingers = new Map(), at = (e) => { const b = canvas.getBoundingClientRect(); return {x: e.clientX - b.left, y: e.clientY - b.top}; };
        let start = null, moved = false, held = null, pair = null;
        const two = () => { const [a, b] = Array.from(fingers.values()); return {x: (a.x + b.x) / 2, y: (a.y + b.y) / 2, far: Math.max(20, Math.hypot(a.x - b.x, a.y - b.y)), turn: Math.atan2(b.y - a.y, b.x - a.x)}; };
        const end = (e) => {
            // Windows sends "contextmenu" when the right button is let go, others when it goes down: so this decides itself
            if (e.type === "pointerup" && start && start.button === 2 && !moved && this.scene && e.pointerType !== "touch") {
                const id = this.scene.pick(start.x, start.y);
                if (id !== null) this.details(id);
            }
            fingers.delete(e.pointerId);
            clearTimeout(held);
            pair = fingers.size === 2 ? two() : null;
            if (moved && !fingers.size) { this.quietUntil = Date.now() + 250; moved = false; canvas.classList.remove("t3-moving"); }
            if (!fingers.size) start = null;
        };
        canvas.addEventListener("pointerdown", (e) => {
            this.at = at(e);
            fingers.set(e.pointerId, this.at);
            try { canvas.setPointerCapture(e.pointerId); } catch (x) { /* a made-up event */ }
            clearTimeout(held);
            if (fingers.size === 2) { pair = two(); moved = true; return; }
            start = {x: this.at.x, y: this.at.y, button: e.button};
            moved = false;
            if (e.pointerType === "touch")
                held = setTimeout(() => {
                    const id = this.scene ? this.scene.pick(start.x, start.y) : null;
                    if (id !== null) { this.quietUntil = Date.now() + 800; this.details(id); }
                }, 500);
        });
        canvas.addEventListener("pointermove", (e) => {
            const now = at(e), before = fingers.get(e.pointerId);
            this.at = now;
            if (!this.scene) return;
            if (!before) return e.pointerType === "touch" ? undefined : this.point(now, e.pageX);
            fingers.set(e.pointerId, now);
            if (fingers.size === 2) {
                const next = two(), turn = Math.atan2(Math.sin(next.turn - pair.turn), Math.cos(next.turn - pair.turn));
                this.scene.zoom(pair.far / next.far, next.x, next.y);
                this.scene.around(turn, (pair.y - next.y) * .006);
                pair = next;
                return;
            }
            if (!start || (!moved && Math.hypot(now.x - start.x, now.y - start.y) < (e.pointerType === "touch" ? 10 : 6)))
                return;
            if (!moved) { moved = true; clearTimeout(held); this.closeReader(); this.scene.hover(null); canvas.classList.add("t3-moving"); }
            if (start.button === 2) this.scene.around(-(now.x - before.x) * .006, -(now.y - before.y) * .005);
            else this.scene.drag(before.x, before.y, now.x, now.y);
        });
        canvas.addEventListener("pointerup", end);
        canvas.addEventListener("pointercancel", end);
        canvas.addEventListener("pointerleave", (e) => { if (!fingers.size && e.pointerType !== "touch") this.point(null); });
        canvas.addEventListener("wheel", (e) => {
            e.preventDefault();
            const p = at(e), by = e.deltaMode === 1 ? e.deltaY * 30 : e.deltaY;
            if (this.scene) this.scene.zoom(Math.exp(Math.max(-240, Math.min(240, by)) * .0016), p.x, p.y);
        }, {passive: false});
        canvas.addEventListener("contextmenu", (e) => { e.preventDefault(); e.stopPropagation(); });
    }

    /** The mouse is over this point: its card rises a little and is shown enlarged. Looked up once for each frame at most. */
    point(at, pageX) {
        this.pointing = at ? {at: at, x: pageX} : null;
        if (this.looking) return;
        this.looking = requestAnimationFrame(() => {
            this.looking = 0;
            if (!this.scene) return;
            const id = this.pointing ? this.scene.pick(this.pointing.at.x, this.pointing.at.y) : null;
            if (id === this.scene.hovered) return;
            this.scene.hover(id);
            this.canvas.style.cursor = id === null ? "" : "pointer";
            if (this.touching) return;
            this.turned = false;
            if (id !== null && this.ui.autoZoom.showPreviewImage !== false) this.read(id, this.pointing.x);
            else this.closeReader();
        });
    }

    /** Display, and below it the rooms. They are asked for when it opens, and a look around ends when it closes. */
    menu() {
        const html = super.menu();
        if (this.helpOpen) return html;
        this.rooms.open();
        return html.replace(/<\/div>$/, this.rooms.html() + "</div>");
    }

    draw(model) {
        if (this.rooms.trying !== null && !this.menuOpen) this.rooms.close();
        return super.draw(model);
    }

    help() {
        const touch = this.touching || this.phone();
        return super.help().replace("<dl>", "<dl><div><dt>Camera</dt><dd>" + (touch ? "One finger moves the table, two fingers go nearer, turn it and tilt it." : "Drag to move the table, turn the wheel to go nearer, drag with the right button to walk around it.") + "</dd></div>");
    }
}
