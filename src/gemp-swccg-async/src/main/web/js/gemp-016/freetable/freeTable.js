/**
 * The free table (#2017, docs/free-table.md): a table without rules for up to eight people, who move the cards themselves.
 *
 * The server has the table (FreeTable.java) and tells each page what its player may see. This page asks for news all the time
 * (a question waits at the server until there is some), draws it with the 3D table's scene, and sends what the player does, one
 * step after the other. A step has a number, so that it can be sent again when the connection broke and is done only once.
 *
 *   freeTableModel.js   what is known of the table, and where everything lies on the screen
 *   freeTableScene.js   the picture (WebGL), loaded when somebody sits at a table
 *   freeTableHands.js   mouse, fingers and keys
 */
class FreeTable {
    static PAUSE = 110;          // between an answer and the next question: at most nine pictures a second of what others drag
    static COLORS = [0x5aa9ff, 0xff7a5c, 0x6fd06f, 0xf2c14e, 0xc48bff, 0x4ed3d0, 0xff9bd2, 0xc9d0d8];
    static KEPT = "gempFreeTable";

    constructor() {
        this.root = document.getElementById("freeTable");
        this.door = $(".ft-door");
        this.code = (getUrlParam("code") || "").toUpperCase();
        this.model = new FreeTableModel();
        this.steps = [];
        this.number = Date.now().toString(36) + Math.floor(Math.random() * 1e6).toString(36);
        this.count = 0;
        this.pictures = {};
        this.many = 1;
        this.set = Object.assign({guides: true, snap: true, facing: true, looks: true, simple: false}, this.kept());
        this.facts = new CardFacts(GEMP_SERVER, () => this.redraw());
    }

    kept() {
        try { return JSON.parse(localStorage.getItem(FreeTable.KEPT)) || {}; } catch (e) { return {}; }
    }

    keep(name, value) {
        this.set[name] = value;
        try { localStorage.setItem(FreeTable.KEPT, JSON.stringify(this.set)); } catch (e) { /* storage is blocked: for this page only */ }
        this.redraw();
    }

    static esc(text) {
        return String(text == null ? "" : text).replace(/[&<>"']/g, (c) => "&#" + c.charCodeAt(0) + ";");
    }

    q(selector) { return this.root.querySelector(selector); }
    url(what) { return GEMP_SERVER + "/freeTable/" + encodeURIComponent(this.code) + (what ? "/" + what : ""); }
    get phone() { return Math.min(innerWidth, innerHeight) <= 560 && matchMedia("(pointer: coarse)").matches || innerWidth <= 560; }
    get touch() { return matchMedia("(pointer: coarse)").matches; }

    // ---- the door

    start() {
        Visitor.visit((who) => {
            this.who = who || {};
            if (this.code) this.look();
            else this.welcome();
        });
    }

    head(title, lead) {
        this.door.empty().append($("<h1></h1>").text(title));
        if (lead) this.door.append($("<p class='fr-lead'></p>").text(lead));
    }

    account(page) {
        const login = GEMP_SERVER + "/oidc/start?return=" + encodeURIComponent(location.pathname + location.search);
        this.door.append($("<a class='mg-btn fr-big'>Create free account</a>").attr("href", Visitor.accountUrl()).on("click", () => Visitor.comeBackTo(page)))
            .append($("<p class='fr-more'></p>").append($("<a>I have an account</a>").attr("href", login)));
    }

    welcome() {
        this.head("Free table", "A table without rules. Lay down your decks and move the cards yourselves, alone or with up to seven friends.");
        if (!this.who.loggedIn)
            return this.account("freetable.html");
        this.door.append("<label class='fr-open'><input type='checkbox'> Anybody may sit down, not just who has my link</label>")
            .append($("<button type='button' class='mg-btn fr-big'>Open a table</button>").on("click", (e) => {
                $(e.target).prop("disabled", true);
                $.ajax({type: "POST", url: GEMP_SERVER + "/freeTable/open", data: {open: this.door.find("input").prop("checked")}, dataType: "json", timeout: 20000,
                    success: (body) => {
                        $(e.target).prop("disabled", false);
                        if (body.error) return this.error(body.error);
                        this.code = body.code;
                        history.replaceState(null, "", "?code=" + body.code);
                        this.look();
                    },
                    error: () => { $(e.target).prop("disabled", false); this.error("The table could not be opened. Try again in a moment."); }});
            })).append("<p class='fr-error' role='alert'></p><div class='ft-tables'></div>");
        $.ajax({url: GEMP_SERVER + "/freeTable", cache: false, dataType: "json", timeout: 20000, success: (body) => {
            const box = this.door.find(".ft-tables"), me = this.who.name;
            const row = (table, words, button) => $("<a class='ft-open'></a>").attr("href", "freetable.html?code=" + table.code).append($("<span></span>").text(words)).append($("<em></em>").text(button));
            const others = (people) => people.filter((name) => name !== me);
            if (body.mine.length) box.append("<h2>Your tables</h2>");
            body.mine.forEach((t) => box.append(row(t, others(t.people).length ? "With " + others(t.people).join(", ") : "Only you so far", "Go on")));
            const open = body.tables.filter((t) => !body.mine.some((m) => m.code === t.code));
            if (open.length) box.append("<h2>Tables with a free seat</h2>");
            open.forEach((t) => box.append(row(t, t.people.join(", "), "Sit down")));
        }});
    }

    error(text) {
        this.door.find(".fr-error").text(text || "");
    }

    atTheDoor(row) {
        const key = JSON.stringify(row);
        if (this.doorKey === key) return;
        this.doorKey = key;
        const others = row.people.length;
        this.head(row.room ? "A seat is free" : "Every seat is taken", "This is " + row.host + "'s free table" + (others > 1 ? ", with " + row.people.filter((p) => p !== row.host).join(", ") : "") + ". There are no rules here: you lay down a deck and move the cards yourselves.");
        if (!row.viewer)
            this.account("freetable.html?code=" + this.code);
        else if (row.room)
            this.door.append($("<button type='button' class='mg-btn fr-big'>Sit down</button>").on("click", (e) => {
                $(e.target).prop("disabled", true);
                $.ajax({type: "POST", url: this.url("sit"), data: {since: "-"}, dataType: "json", timeout: 20000, success: (body) => { if (body.error) this.error(body.error); this.look(); },
                    error: () => { $(e.target).prop("disabled", false); this.error("That did not work. Try again."); }});
            }));
        if (row.watch)
            this.door.append($("<p class='fr-more'></p>").append($("<button type='button'>Only watch</button>").on("click", () => { this.watching = true; this.look(); })));
        this.door.append("<p class='fr-error' role='alert'></p>");
    }

    gone(title, lead) {
        this.left = true;
        clearTimeout(this.timer);
        if (this.scene) this.scene.dispose();
        this.scene = null;
        this.root.hidden = true;
        $("body").removeClass("ft-sits");
        $(".ft-door-only").show();
        this.head(title, lead);
        this.door.append("<a class='mg-btn fr-big' href='freetable.html'>Another table</a>");
    }

    // ---- news

    look() {
        clearTimeout(this.timer);
        if (this.left) return;
        const since = this.model.at;
        $.ajax({
            url: this.url(), cache: false, dataType: "json", timeout: 40000, data: Object.assign(since ? {since: since} : {}, this.watching ? {watch: true} : {}),
            success: (view) => {
                this.online(true);
                if (!view.at) {
                    if (this.sits && !this.watching && !view.viewer) return this.signedOut();
                    if (this.sits) return this.gone("You have no seat here any more", "Your cards are off the table.");
                    this.atTheDoor(view);
                    this.timer = setTimeout(() => this.look(), 4000);
                    return;
                }
                this.take(view);
                this.timer = setTimeout(() => this.look(), document.hidden ? 2000 : FreeTable.PAUSE);
            },
            error: (xhr, why) => {
                if (xhr.status === 404)
                    return this.gone("This table is gone", "Everybody has got up, or nobody has looked at it for a month.");
                if (this.sits) { this.online(false); if (window.console) console.warn("free table: " + xhr.status + " " + why); }
                this.timer = setTimeout(() => this.look(), this.failed = Math.min(10000, (this.failed || 500) * 2));
            }
        });
    }

    /** The server was started again and has forgotten who this is: signs in anew and comes back, with the steps not yet done. */
    signedOut() {
        if (this.leaving) return;
        this.leaving = true;
        try { if (this.steps.length) sessionStorage.setItem("gempFreeTable." + this.code, JSON.stringify(this.steps.map((s) => s.move))); } catch (e) { /* storage is blocked */ }
        if (typeof swccgSilentSignIn === "function" && swccgSilentSignIn()) return;
        this.gone("You are signed out", "Your seat and your cards are still there. Sign in and go on.");
        this.door.find(".fr-big").text("Sign in").attr("href", GEMP_SERVER.indexOf("/play/") === 0 ? GEMP_SERVER + "/oidc/start?return=" + encodeURIComponent(location.pathname + location.search) : "index.html").on("click", () => Visitor.comeBackTo("freetable.html?code=" + this.code));
    }

    /** Steps from before that the server may not have heard; what it has done already it does not do again. */
    unfinished() {
        try {
            const key = "gempFreeTable." + this.code, steps = JSON.parse(sessionStorage.getItem(key)) || [];
            sessionStorage.removeItem(key);
            steps.forEach((move) => this.send(move));
        } catch (e) { /* none */ }
    }

    online(yes) {
        if (yes) this.failed = 0;
        this.q(".ft-away").hidden = yes;
    }

    take(view) {
        const news = this.model.take(view);
        if (!news) return;
        if (!this.sits) this.sitDown();
        this.facts.want(this.known());
        if (!news.first)
            news.events.forEach((event) => this.event(event));
        if (!news.first && !news.whole)
            news.log.filter((l) => l[1] !== this.model.me).forEach((l) => this.line(l));
        this.logged = false;
        this.redraw();
        if (news.first) this.welcomed();
    }

    /** The cards of which this page shows the front. */
    known() {
        const m = this.model, ids = new Set();
        const add = (card) => { if (card && card.b) ids.add(FreeTable.plain(card.b)); };
        m.things.forEach((thing) => add(thing.top));
        m.hand.forEach(add);
        if (m.look) m.look.cards.forEach(add);
        return Array.from(ids);
    }

    static plain(id) { return Card.StripBlueprintId(id); }
    fact(id) { return this.facts.get(FreeTable.plain(id)); }
    title(card) { const fact = card && card.b ? this.fact(card.b) : null; return fact ? fact.title : card && card.b ? "Card" : "A face-down card"; }

    /** The small picture and the scan of a card: {small, full}. */
    picture(card) {
        if (!card) return {small: null, full: null};
        if (!card.b) return this.back(!!card.dark, card.by);
        const key = card.b + (card.other ? "!" : "");
        if (!this.pictures[key]) {
            const c = new Card(card.b), url = card.other ? c.backSideImageUrl : c.imageUrl;
            this.pictures[key] = {small: url ? Card.thumbnailUrl(url) : null, full: url || null};
        }
        return this.pictures[key];
    }

    /** Some scans lie, some stand: a picture is turned as the card is read. Called when it has loaded. */
    static upright(image, wide) {
        image.classList.toggle("ft-quarter", image.naturalWidth > image.naturalHeight !== !!wide);
    }

    // ---- steps

    /** One step of mine, after those before it. then(error) when the server has answered. */
    send(move, then) {
        this.steps.push({move: Object.assign({n: this.number + "." + ++this.count}, move), then: then});
        if (!this.sending) this.next();
    }

    next() {
        const step = this.steps[0];
        if (!step || this.left) return;
        this.sending = true;
        const since = this.model.at;
        $.ajax({
            type: "POST", url: this.url("act"), dataType: "json", timeout: 15000, data: {move: JSON.stringify(step.move), since: since || ""},
            success: (view) => {
                this.online(true);
                this.steps.shift();
                this.sending = false;
                if (view.left) return this.gone("You got up", "Your cards are off the table.");
                const told = step.then ? step.then(view.error || null) === "told" : false;
                if (view.error && !told) this.say(view.error);
                this.take(view);
                this.redraw();
                this.next();
            },
            error: (xhr) => {
                if (xhr.status === 401) return this.signedOut();
                if (xhr.status >= 400 && xhr.status < 500) { // it will not be taken the next time either
                    this.steps.shift();
                    this.sending = false;
                    if (step.then) step.then("no");
                    this.say("That did not work.");
                    this.redraw();
                    return this.next();
                }
                this.online(false);
                step.tried = (step.tried || 0) + 1;
                setTimeout(() => this.next(), Math.min(8000, 500 * Math.pow(2, step.tried)));
            }
        });
    }

    /** Where the cards are that I drag: the latest only, one at a time, and not kept when it is lost. */
    drag(places) {
        this.dragged = places;
        if (this.telling || !places) return;
        this.telling = true;
        this.dragged = null;
        $.ajax({type: "POST", url: this.url("act"), dataType: "json", timeout: 5000, data: {move: JSON.stringify({do: "drag", m: places}), since: "-"},
            complete: () => setTimeout(() => { this.telling = false; if (this.dragged) this.drag(this.dragged); }, FreeTable.PAUSE)});
    }

    // ---- at the table

    sitDown() {
        this.sits = true;
        document.title = "Free table - Star Wars CCG";
        $(".ft-door-only").hide();
        $("body").addClass("ft-sits");
        this.root.hidden = false;
        this.hands = new FreeTableHands(this);
        $(this.root).on("click", "[data-tool]", (e) => this.tool(e.currentTarget.getAttribute("data-tool")));
        $(this.root).on("click", "[data-camera]", (e) => this.camera(e.currentTarget.getAttribute("data-camera")));
        $(this.root).on("click", ".ft-close", () => this.panel(null));
        $(this.root).on("click", "[data-do]", (e) => this.press(e.currentTarget.getAttribute("data-do"), e.currentTarget));
        $(this.root).on("click", ".ft-player", (e) => this.visit(Number(e.currentTarget.getAttribute("data-seat"))));
        $(this.root).on("click", ".ft-mark[data-seat]", (e) => this.visit(Number(e.currentTarget.getAttribute("data-seat"))));
        $(this.root).on("click", ".ft-sheet", (e) => { if (e.target === this.q(".ft-sheet")) this.sheet(null); });
        $(window).on("resize", () => this.redraw());
        setInterval(() => this.ticker(), 1000);
        import("./freeTableScene.js").then((module) => {
            if (this.left) return;
            this.Scene = module.FreeTableScene;
            this.enter();
        }).catch((e) => this.noPicture(e));
        if (!this.watching && window.ChatBoxUI) this.chat();
    }

    enter() {
        try {
            this.rooms = new RoomPicker(GEMP_SERVER, () => { if (!this.q(".ft-menu").hidden) this.menu(); this.redraw(); });
            this.scene = new this.Scene({
                canvas: this.q(".ft-canvas"), phone: this.phone, url: (card) => card.counter ? {small: null, full: null} : this.picture(card), words: (card) => card.counter ? " " : this.title(card),
                framed: () => this.follow(), rested: () => {}, lost: () => { this.scene.dispose(); this.scene = null; const old = this.q(".ft-canvas"), fresh = old.cloneNode(); old.replaceWith(fresh); this.hands.bind(fresh); this.enter(); }
            });
        } catch (e) { return this.noPicture(e); }
        this.redraw();
    }

    noPicture(e) {
        if (window.console) console.warn(e);
        this.gone("This table can't be drawn here", "It needs WebGL, which this browser does not offer. Try another browser, or turn on hardware acceleration in its settings.");
    }

    /** The first look at the table: who has no deck yet chooses one. */
    welcomed() {
        const me = this.model.seat(this.model.me);
        if (me) this.unfinished();
        if (me && !me.deck) this.chooseDeck();
    }

    redraw() {
        if (this.drawing || !this.sits || this.left) return;
        this.drawing = requestAnimationFrame(() => { this.drawing = 0; this.draw(); });
    }

    /** What a player bought at the Merchant (#2003); what others wear can be switched off. */
    worn(seat) { const s = this.model.seat(seat); return s && s.look && (this.set.looks || seat === this.model.me) ? s.look : {}; }
    back(dark, seat) {
        const side = dark ? "dark" : "light", own = Card.chosenBack(this.worn(seat)[side], side) || "images/cardback-" + side + ".jpg";
        return {small: own, full: own};
    }
    color(seat) { return FreeTable.COLORS[(seat || 0) % 8]; }
    css(seat) { return "#" + this.color(seat).toString(16).padStart(6, "0"); }

    draw() {
        const m = this.model;
        if (!m.table) return;
        m.facing = this.set.facing;
        this.players();
        this.hand();
        this.force();
        this.destiny();
        this.lookPanel();
        this.shown();
        this.asked();
        if (!this.q(".ft-log").hidden) this.logPanel();
        this.q("[data-tool=undo]").hidden = m.me === null;
        if (!this.scene) return;
        const plan = m.plan({
            guides: this.set.guides, back: (dark, seat) => this.back(dark, seat), mat: (seat) => Card.matUrl(this.worn(seat).mat), shelf: (seat) => this.worn(seat).shelf || "",
            glow: (thing) => m.picked.has(thing.i) ? 0xffffff : this.hands.over === thing.i ? 0x5fd068 : thing.held !== undefined && thing.held !== m.me ? this.color(thing.held) : thing.destiny ? 0xffe14d : undefined
        });
        this.plan = plan;
        this.marks(plan.labels);
        const box = this.root.getBoundingClientRect(), top = this.q(".ft-top").offsetHeight + 4, hand = this.q(".ft-hand"), force = this.q(".ft-force");
        const bottom = m.me === null ? 8 : this.phone ? box.height - Math.min(hand.offsetTop, force.hidden || innerHeight <= 520 ? 1e9 : force.offsetTop) : box.height - hand.offsetTop - 14;
        const me = m.seat(m.me), low = innerHeight <= 520 && me; // a phone on its side has its piles at the right
        this.root.classList.toggle("ft-crowd", m.table.seats.length > 3);
        this.scene.show(plan, {simple: this.set.simple, room: this.rooms ? this.rooms.room : "convention", insets: {left: low ? 64 : 0, right: low ? 200 : 0, top: top, bottom: Math.max(8, bottom)}, width: Math.round(box.width), height: Math.round(box.height), place: me ? m.toScreen(me.x, 0).x : null});
    }

    // ---- words on the table

    marks(labels) {
        const box = this.q(".ft-marks"), old = this.labels || new Map(), now = new Map();
        labels.forEach((l) => {
            const element = old.get(l.key) ? old.get(l.key).element : document.createElement("div"), words = JSON.stringify([l.kind, l.text, l.name, l.owner, l.looked, l.seat]);
            if (!old.get(l.key)) box.appendChild(element);
            if (element.words !== words) {
                element.words = words;
                element.className = "ft-mark ft-" + l.kind + (l.text === "0" && l.kind === "pile" ? " ft-none" : "");
                element.innerHTML = l.kind === "pile" ? "<b>" + FreeTable.esc(l.text) + "</b>" + (l.name ? "<span>" + FreeTable.esc(l.name) + "</span>" : "") + (l.looked ? "<i>being searched</i>" : "") : l.kind === "counter" ? "<b>" + FreeTable.esc(l.text) + "</b>" + (l.name ? "<span>" + FreeTable.esc(l.name) + "</span>" : "") : l.kind === "seat" ? "<b>" + FreeTable.esc(l.text) + "</b>" : FreeTable.esc(l.text);
                if (l.kind === "pile" && l.owner >= 0 || l.kind === "seat") element.style.setProperty("--ft-seat", this.css(l.kind === "seat" ? l.seat : l.owner));
                if (l.kind === "seat") element.setAttribute("data-seat", l.seat);
                if (l.id) element.setAttribute("data-pile", l.id); else element.removeAttribute("data-pile");
            }
            now.set(l.key, {x: l.x, y: l.y, z: l.z, kind: l.kind, id: l.id, element: element});
            old.delete(l.key);
        });
        old.forEach((l) => l.element.remove());
        this.labels = now;
    }

    /** With every picture: words and numbers stay where they belong. */
    follow() {
        const s = this.scene;
        if (!s || !this.labels) return;
        const wide = s.spot(1, 0, 0).x - s.spot(0, 0, 0).x, away = wide < 50;
        if (away !== this.faraway) this.q(".ft-marks").classList.toggle("ft-faraway", this.faraway = away);
        this.labels.forEach((l) => {
            let z = l.z;
            if (l.kind === "pile") z += .7 + .16; // at the lower edge of the pile
            if (l.kind === "mark") z -= .45;
            const held = l.id && this.scene.cards.get(l.id), at = held && l.kind !== "pile" ? s.spot(held.at.x, held.at.y + .05, held.at.z + (z - l.z)) : s.spot(l.x, l.kind === "pile" ? 0 : l.y, z);
            const seen = at.seen && at.x > -60 && at.y > -60 && at.x < s.width + 60 && at.y < s.height + 60;
            l.element.style.transform = seen ? "translate(" + at.x.toFixed(1) + "px," + at.y.toFixed(1) + "px) translate(-50%,-50%)" : "translate(-999px,0)";
        });
        (this.pings || []).forEach((p) => { const at = s.spot(p.x, .05, p.z); p.element.style.transform = "translate(" + at.x + "px," + at.y + "px)"; });
        if (this.hands.ringFor) this.hands.placeRing();
    }

    // ---- who is here

    players() {
        const m = this.model, html = m.table.seats.map((s) => "<button type='button' class='ft-player" + (s.here ? "" : " ft-gone") + (m.table.turn === s.seat && m.table.game ? " ft-up" : "") + "' data-seat='" + s.seat + "' style='--ft-seat:" + this.css(s.seat) + "' title='" + FreeTable.esc(s.seat === m.me ? "My seat" : "Look at " + s.name + "'s place, " + s.hand + " cards in hand") + "'><b>" + FreeTable.esc(s.name) + "</b><span>"
            + (s.here || m.table.seats.length > 3 ? "" : "away, ") + (s.starting ? "choosing the start" : s.hand + (m.table.seats.length > 3 ? "" : " in hand")) + "</span></button>").join("") + (m.table.watchers.length ? "<span class='ft-watchers'>" + m.table.watchers.length + " watching</span>" : "");
        if (html !== this.playersHtml) this.q(".ft-players").innerHTML = this.playersHtml = html;
    }

    visit(seat) {
        const s = this.model.seat(seat);
        if (!s || !this.scene) return;
        if (seat === this.model.me) return this.camera("seat");
        this.root.classList.remove("ft-overview");
        this.scene.visitSeat(this.model.toScreen(s.x, 0).x, s.far === this.model.far);
    }

    camera(name) {
        if (!this.scene) return;
        const order = ["seat", "above", "all"];
        this.view = name === "next" ? order[(order.indexOf(this.view || "seat") + 1) % 3] : name;
        this.scene.preset(this.view);
        this.root.classList.toggle("ft-overview", this.view === "all"); // the whole table has all of the screen
    }

    // ---- my hand

    hand() {
        const box = this.q(".ft-hand"), m = this.model, cards = m.hand.filter((c) => !this.hands.leaving.has(c.k));
        box.hidden = m.me === null;
        if (box.hidden) return;
        const phone = this.phone, flat = phone && innerWidth > innerHeight, wide = box.clientWidth, high = phone ? (flat ? 84 : 116) : Math.min(178, Math.max(120, innerHeight * .2));
        const fan = TableLayout.fan(Math.max(1, cards.length), wide, high * 1.02, false), step = fan.w + fan.gap, w = Math.min(fan.w, phone ? 78 : 118);
        this.root.style.setProperty("--ft-hand", Math.round(high) + "px");
        this.root.style.setProperty("--ft-over", Math.round(high) + 14 + "px");
        const shape = JSON.stringify([cards.map((c) => c.k), wide, high, Array.from(this.hands.pickedHand), this.hands.gap]);
        if (shape === this.handShape && !this.handNew) return;
        this.handShape = shape;
        box.style.height = Math.round(high) + "px";
        const old = new Map(Array.from(box.querySelectorAll(".ft-card"), (e) => [e.getAttribute("data-k"), e]));
        cards.forEach((card, i) => {
            let e = old.get(card.k);
            old.delete(card.k);
            if (!e) {
                e = document.createElement("button");
                e.type = "button";
                e.className = "ft-card";
                e.setAttribute("data-k", card.k);
                const picture = this.picture(card);
                e.innerHTML = "<img alt='' draggable='false' src='" + FreeTable.esc(picture.small) + "'>";
                e.firstChild.onerror = function () { if (this.src !== picture.full && picture.full) this.src = picture.full; };
                e.firstChild.onload = function () { FreeTable.upright(this, false); };
                box.appendChild(e);
            }
            e.setAttribute("aria-label", this.title(card));
            const f = i - (cards.length - 1) / 2, x = wide / 2 + f * Math.min(step, w * .8) - w / 2;
            e.style.cssText = "width:" + w + "px;height:" + Math.round(w * 1.4) + "px;z-index:" + (i + 1) + ";transform:translate(" + x.toFixed(1) + "px," + (8 + Math.abs(f) * Math.abs(f) * fan.drop).toFixed(1) + "px) rotate(" + (f * fan.deg).toFixed(2) + "deg)";
            e.classList.toggle("ft-picked", this.hands.pickedHand.has(card.k));
        });
        old.forEach((e) => e.remove());
        box.classList.toggle("ft-empty", !cards.length);
    }

    // ---- my piles and what the card game does with them

    force() {
        const m = this.model, me = m.seat(m.me), box = this.q(".ft-force");
        box.hidden = !me;
        if (!me) return;
        const b = (act, words, more) => "<button type='button' data-do='" + act + "'" + (more || "") + ">" + words + "</button>";
        let html;
        if (!me.deck)
            html = b("deck", "Lay down a deck", " class='ft-main'");
        else if (me.starting)
            html = b("openLook", "Choose starting cards") + b("ready", "Shuffle and draw 8", " class='ft-main'");
        else {
            const n = m.generation((id) => this.fact(id));
            if (this.generated !== n || this.activate === undefined) { this.generated = n; this.activate = n; }
            const count = (kind) => { const p = m.pile(kind); return p ? p.n : 0; }, up = m.table.turn === m.me, step = "aria-label='One ";
            html = "<div class='ft-step'>" + b("less", "&#8722;", " " + step + "less'") + b("activate", "Activate " + this.activate, count("reserve") ? "" : " disabled") + b("more", "+", " " + step + "more'") + "</div>" + b("draw", "Draw", m.table.game && !count("force") ? " disabled" : " title='Draw (D)'")
                + "<div class='ft-step'>" + b("less2", "&#8722;", " " + step + "less'") + b("use", "Use " + this.many, count("force") ? "" : " disabled") + b("lose", "Lose " + this.many) + b("more2", "+", " " + step + "more'") + "</div>" + b("destiny", "Destiny", " title='Draw destiny (Y)'")
                + (m.table.game ? b("endTurn", "End turn", up || !m.seat(m.table.turn) || !m.seat(m.table.turn).here ? " class='ft-main'" : " class='ft-main' disabled") : b("start", "Start a Star Wars CCG game", " class='ft-main'"))
                + b("recirculate", "Recirculate", count("used") ? " title='Used Pile under the Reserve Deck'" : " disabled");
        }
        if (html !== this.forceHtml) box.innerHTML = this.forceHtml = html;
    }

    press(what, element) {
        const m = this.model, tell = (move) => this.send(move);
        switch (what) {
            case "deck": return this.chooseDeck();
            case "start": return this.startGame();
            case "ready": return tell({do: "ready"});
            case "openLook": { const pile = m.pile("reserve"); if (!m.look && pile) tell({do: "look", p: pile.i}); this.lookClosed = false; return this.redraw(); }
            case "less": this.activate = Math.max(1, this.activate - 1); return this.redraw();
            case "more": this.activate++; return this.redraw();
            case "less2": this.many = Math.max(1, this.many - 1); return this.redraw();
            case "more2": this.many++; return this.redraw();
            case "activate": tell({do: "activate", k: this.activate}); return;
            case "use": case "lose": tell({do: what, k: this.many}); this.many = 1; return;
            case "draw": { const pile = m.pile(m.table.game ? "force" : "reserve"); return pile ? tell({do: "put", p: pile.i, k: 1, to: "hand"}) : undefined; }
            case "destiny": case "recirculate": case "endTurn": case "destinyDone": return tell({do: what});
            case "destinyLost": return tell({do: "destinyDone", to: "lost"});
            case "seen": return tell({do: "seen", id: element.getAttribute("data-id")});
            case "yes": case "no": return tell({do: "answerUndo", yes: what === "yes"});
        }
    }

    startGame() {
        const without = this.model.table.seats.filter((s) => !s.deck && s.here).map((s) => s.name);
        if (!without.length && !this.model.table.game) return this.send({do: "start"});
        this.ask(this.model.table.game ? "Start a new game?" : without.join(" and ") + (without.length > 1 ? " have" : " has") + " no deck yet", this.model.table.game ? "All cards go back into the decks." : "Start without " + (without.length > 1 ? "them" : "one") + "? Their deck can come later.", "Start", () => this.send({do: "start"}));
    }

    // ---- what is seen for a moment

    destiny() {
        const m = this.model, box = this.q(".ft-destiny"), by = new Map();
        m.things.forEach((t) => { if (t.destiny && t.o >= 0) by.set(t.o, (by.get(t.o) || []).concat(t)); });
        let html = "";
        by.forEach((cards, seat) => {
            const who = m.seat(seat), numbers = cards.map((c) => c.destiny), plain = numbers.every((n) => !isNaN(n)), sum = plain ? numbers.reduce((a, n) => a + Number(n), 0) : null;
            html += "<div style='--ft-seat:" + this.css(seat) + "'><span>" + (seat === m.me ? "Your destiny" : FreeTable.esc(who ? who.name : "") + "'s destiny") + "</span>" + numbers.map((n) => "<b>" + FreeTable.esc(n) + "</b>").join("") + (numbers.length > 1 && plain ? "<em>= " + sum + "</em>" : "")
                + (seat === m.me ? "<button type='button' data-do='destinyDone'>To the Used Pile</button>" : "") + "</div>";
        });
        box.hidden = !html;
        if (html !== this.destinyHtml) box.innerHTML = this.destinyHtml = html;
    }

    event(e) {
        const s = this.model.seat(e.seat);
        if (e.kind === "ping") {
            const at = this.model.toScreen(e.x, e.z);
            return this.ping(at.x, at.z, e.seat);
        }
        if (e.kind === "destiny")
            return this.big((e.seat === this.model.me ? "Your" : e.who + "'s") + " destiny", e.number, this.picture(e.card).full, e.title);
        if (e.kind === "roll")
            this.big(e.who + (e.sides === 2 ? " flips a coin" : " rolls"), e.sides === 2 ? (e.number === 1 ? "Heads" : "Tails") : e.number, null, s && e.sides !== 2 ? e.sides + "-sided die" : "");
    }

    big(title, number, picture, words) {
        const box = this.q(".ft-big");
        box.innerHTML = (picture ? "<img alt='' src='" + FreeTable.esc(picture) + "'>" : "") + "<div><span>" + FreeTable.esc(title) + "</span><b" + (String(number).length > 2 ? " class='ft-long'" : "") + ">" + FreeTable.esc(number) + "</b><em>" + FreeTable.esc(words) + "</em></div>";
        box.hidden = true;
        void box.offsetWidth; // the movement begins anew
        box.hidden = false;
        clearTimeout(this.bigTimer);
        this.bigTimer = setTimeout(() => box.hidden = true, 2600);
    }

    ping(x, z, seat) {
        const element = document.createElement("div"), ping = {x: x, z: z, element: element}, who = this.model.seat(seat);
        element.className = "ft-ping";
        element.style.setProperty("--ft-seat", this.css(seat));
        element.innerHTML = "<i></i><b>" + FreeTable.esc(who ? who.name : "") + "</b>";
        this.q(".ft-marks").appendChild(element);
        this.pings = (this.pings || []).concat(ping);
        setTimeout(() => { element.remove(); this.pings = this.pings.filter((p) => p !== ping); }, 2400);
        if (this.scene) this.scene.request();
    }

    say(text, seconds) {
        this.chip("say", FreeTable.esc(text), null, seconds || 4);
    }

    /** A short word above the hand, perhaps with something to press. */
    chip(key, html, run, seconds) {
        const box = this.q(".ft-chips"), old = box.querySelector("[data-chip='" + key + "']");
        if (old) old.remove();
        const chip = document.createElement(run ? "button" : "div");
        chip.className = "ft-chip";
        chip.setAttribute("data-chip", key);
        chip.innerHTML = html;
        if (run) { chip.type = "button"; chip.onclick = () => { chip.remove(); run(); }; }
        box.appendChild(chip);
        while (box.children.length > 3) box.firstChild.remove();
        setTimeout(() => chip.remove(), (seconds || 6) * 1000);
    }

    asked() {
        const m = this.model, ask = m.table.ask, key = ask && ask.of === m.me ? ask.from + ask.text : null;
        if (key === this.askKey) return;
        this.askKey = key;
        const old = this.q("[data-chip=ask]");
        if (old) old.remove();
        if (!key) return;
        const chip = document.createElement("div");
        chip.className = "ft-chip ft-ask";
        chip.setAttribute("data-chip", "ask");
        chip.innerHTML = "<span>" + FreeTable.esc(ask.from) + " asks to take back: " + FreeTable.esc(ask.text) + "</span><button type='button' data-do='yes'>Yes</button><button type='button' data-do='no'>No</button>";
        this.q(".ft-chips").appendChild(chip);
    }

    /** The last words of the log, for a moment. */
    line(l) {
        const box = this.q(".ft-lines");
        let line = box.querySelector("[data-line='" + l[0] + "']");
        if (!line) { line = document.createElement("p"); line.setAttribute("data-line", l[0]); box.appendChild(line); }
        line.textContent = l[2];
        line.style.setProperty("--ft-seat", this.css(l[1]));
        line.until = Date.now() + 7000;
        while (box.children.length > (this.phone ? 2 : 5)) box.firstChild.remove();
    }

    ticker() {
        Array.from(this.q(".ft-lines").children).forEach((line) => { if (line.until < Date.now()) line.remove(); });
    }

    // ---- looking through a pile

    lookPanel() {
        const m = this.model, box = this.q(".ft-look"), look = m.look, me = m.seat(m.me), starting = me && me.starting;
        if (!look || this.lookClosed) {
            box.hidden = true;
            this.lookKey = null;
            if (!look) { this.lookClosed = false; this.pickedLook = new Set(); this.lookWords = ""; }
            return;
        }
        const key = JSON.stringify([look, starting, this.byKind, this.lookWords, Object.keys(this.facts.facts).length, Array.from(this.pickedLook || [])]);
        box.hidden = false;
        if (key === this.lookKey) return;
        const fresh = this.lookKey === null || this.lookKey === undefined;
        this.lookKey = key;
        if (fresh) { this.pickedLook = new Set(); this.byKind = !!starting || look.cards.length > 20; }
        const field = fresh ? null : box.querySelector("input[type=search]");
        if (field) this.lookWords = field.value;
        const list = box.querySelector(".ft-cards"), scrolled = list ? list.scrollTop : 0, typing = box.querySelector("input") === document.activeElement;
        const order = ["OBJECTIVE", "LOCATION", "EFFECT", "INTERRUPT", "EPIC_EVENT", "JEDI_TEST", "ADMIRALS_ORDER", "CHARACTER", "STARSHIP", "VEHICLE", "WEAPON", "DEVICE", "CREATURE", "PODRACER", "DEFENSIVE_SHIELD"];
        const words = (this.lookWords || "").toLowerCase(), sorted = look.cards.map((c, i) => ({c: c, i: i, f: this.fact(c.b) || {}, t: this.title(c)})).filter((o) => !words || o.t.toLowerCase().indexOf(words) >= 0);
        if (this.byKind) sorted.sort((a, b) => (order.indexOf(a.f.category) + 1 || 99) - (order.indexOf(b.f.category) + 1 || 99) || a.t.localeCompare(b.t) || a.i - b.i);
        const picked = this.pickedLook, name = look.name || "the pile", many = picked.size;
        const act = (to, label, more) => "<button type='button' data-look='" + to + "'" + (many ? "" : " disabled") + (more || "") + ">" + label + "</button>";
        box.innerHTML = "<div class='ft-head'><b>" + (starting ? "Choose the cards you start with" : look.all ? FreeTable.esc(name.charAt(0).toUpperCase() + name.slice(1)) + ", " + look.cards.length + " cards" : "The top " + (look.cards.length === 1 ? "card" : look.cards.length + " cards") + " of " + FreeTable.esc(name)) + "</b><button type='button' class='ft-lookaway' aria-label='Close'>&#215;</button></div>"
            + (starting ? "<p class='ft-note'>Click your starting location and whatever else you start with. They go on the table.</p>" : "")
            + (look.cards.length > 12 ? "<div class='ft-find'><input type='search' placeholder='Find a card' aria-label='Find a card' value='" + FreeTable.esc(this.lookWords || "") + "'><label><input type='checkbox'" + (this.byKind ? " checked" : "") + "> Sorted by kind</label></div>" : "")
            + "<div class='ft-cards'>" + sorted.map((o) => "<button type='button' class='ft-in" + (picked.has(o.c.k) ? " ft-picked" : "") + (o.c.wide ? " ft-inwide" : "") + "' data-look-card='" + o.c.k + "' aria-label='" + FreeTable.esc(o.t) + "'><img alt='' loading='lazy' src='" + FreeTable.esc(this.picture(o.c).small) + "'></button>").join("") + "</div>"
            + (starting ? "<div class='ft-acts'><button type='button' class='ft-main' data-do='ready'>Shuffle and draw 8</button></div>"
                : "<div class='ft-acts'>" + act("hand", "To hand") + act("table", "On the table") + act("lost", "Lost Pile") + act("used", "Used Pile") + act(look.pile, "On top") + act("under", "Under it") + "</div>"
                + "<div class='ft-acts'><button type='button' class='ft-main' data-look='shuffle'>Shuffle and close</button><button type='button' data-look='close'>" + (look.all ? "Close without shuffling" : "Close") + "</button></div>");
        const fieldNow = box.querySelector("input[type=search]");
        if (field && fieldNow) fieldNow.replaceWith(field); // the same field, with what is typed in it
        box.querySelector(".ft-cards").scrollTop = scrolled;
        if (typing) { const input = box.querySelector("input"), at = input.value.length; input.focus(); if (input.type === "search") input.setSelectionRange(at, at); }
        box.querySelectorAll(".ft-in").forEach((e) => {
            e.firstChild.onload = function () { FreeTable.upright(this, e.classList.contains("ft-inwide")); };
            const card = look.cards.find((c) => c.k === e.getAttribute("data-look-card"));
            e.onclick = () => {
                if (this.hands.readHeld) return;
                if (starting) { this.read(null); return this.send({do: "put", l: [card.k], to: "table"}); }
                if (picked.has(card.k)) picked.delete(card.k); else picked.add(card.k);
                this.redraw();
            };
            this.hands.readable(e, card);
        });
        box.querySelectorAll("[data-look]").forEach((e) => e.onclick = () => {
            const to = e.getAttribute("data-look"), cards = look.cards.filter((c) => picked.has(c.k)).map((c) => c.k);
            if (to === "close" || to === "shuffle") this.send({do: "closeLook", shuffle: to === "shuffle"});
            else this.send(to === "under" ? {do: "put", l: cards, to: look.pile, under: true} : {do: "put", l: cards, to: to});
            this.pickedLook = new Set();
        });
        box.querySelector(".ft-lookaway").onclick = () => { if (starting) this.lookClosed = true; else this.send({do: "closeLook"}); this.redraw(); };
        const find = box.querySelector("input[type=search]"), sort = box.querySelector("input[type=checkbox]");
        if (find) find.oninput = () => { this.lookWords = find.value; this.redraw(); };
        if (sort) sort.onchange = () => { this.byKind = sort.checked; this.redraw(); };
    }

    shown() {
        const shown = this.model.shown[0], key = shown ? shown.id : null;
        if (key === this.shownKey) return;
        const was = this.shownKey;
        this.shownKey = key;
        if (!shown) return was ? this.sheet(null) : undefined;
        this.sheet("<h2>" + FreeTable.esc(shown.from) + " shows you " + (shown.hand ? "their hand" : shown.cards.length === 1 ? "a card" : shown.cards.length + " cards") + "</h2><div class='ft-cards'>" + shown.cards.map((c) => "<img class='" + (c.wide ? "ft-inwide" : "") + "' alt='" + FreeTable.esc(this.title(c)) + "' src='" + FreeTable.esc(this.picture(c).full) + "'>").join("") + "</div><div class='ft-acts'><button type='button' class='ft-main' data-do='seen' data-id='" + shown.id + "'>Seen</button></div>", "ft-wide");
    }

    // ---- one card, large

    /** x: where the mouse is; the card is shown at the other side. */
    read(card, x) {
        const box = this.q(".ft-reader"), full = card && card.b ? this.picture(card) : null;
        if (!full || !full.full) { box.hidden = true; this.reading = null; return; }
        const key = card.b + (card.other || "");
        if (this.reading !== key) {
            this.reading = key;
            box.innerHTML = "<img alt='' src='" + FreeTable.esc(full.full) + "' style='background-image:url(\"" + FreeTable.esc(full.small) + "\")'>";
        }
        box.className = "ft-reader" + (card.wide ? " ft-lying" : "") + (x !== undefined && x > innerWidth / 2 ? " ft-atleft" : "");
        box.hidden = false;
    }

    /** With the text that GEMP knows, and the way to the wiki. */
    details(card) {
        const c = new Card(card.b), picture = this.picture(card);
        this.sheet("<div class='ft-details'><img" + (card.wide ? " class='ft-lying'" : "") + " alt='' src='" + FreeTable.esc(picture.full) + "'><div><h2>" + FreeTable.esc(this.title(card)) + "</h2><div class='ft-text'></div><p class='ft-acts'>" + (c.backSideImageUrl && !/cardback/.test(c.backSideImageUrl) ? "<button type='button' class='ft-otherside'>Other side</button>" : "") + (c.hasWikiInfo() ? "<a href='" + FreeTable.esc(c.getWikiLink()) + "' target='_blank' rel='noopener'>Go to Wiki Page</a>" : "") + "<button type='button' class='ft-main ft-done'>Close</button></p></div></div>", "ft-wide");
        $(".ft-done", this.root).on("click", () => this.sheet(null));
        $(".ft-otherside", this.root).on("click", () => this.details(Object.assign({}, card, {other: !card.other})));
        $.ajax({url: GEMP_SERVER + "/deck/cardDetails", data: {blueprintId: FreeTable.plain(card.b)}, dataType: "json", timeout: 15000, success: (d) => {
            const box = this.q(".ft-text");
            if (box) box.innerHTML = (d.texts || []).filter((t) => !!t.back === !!card.other).map((t) => "<p>" + (t.heading ? "<b>" + FreeTable.esc(t.heading) + ": </b>" : "") + FreeTable.esc(t.text).replace(/\n/g, "<br>") + "</p>").join("");
        }});
    }

    // ---- windows

    sheet(html, more) {
        const box = this.q(".ft-sheet");
        box.hidden = !html;
        box.innerHTML = html ? "<div class='ft-inner " + (more || "") + "'>" + html + "</div>" : "";
        if (html) { const first = box.querySelector(".ft-main, button, input"); if (first && !this.touch) first.focus(); }
    }

    ask(title, text, yes, run) {
        this.sheet("<h2>" + FreeTable.esc(title) + "</h2><p>" + FreeTable.esc(text) + "</p><div class='ft-acts'><button type='button' class='ft-main'>" + FreeTable.esc(yes) + "</button><button type='button' class='ft-not'>Not now</button></div>");
        $(".ft-sheet .ft-main", this.root).on("click", () => { this.sheet(null); run(); });
        $(".ft-sheet .ft-not", this.root).on("click", () => this.sheet(null));
    }

    /** What a field is answered with. */
    prompt(title, label, value, run, number) {
        this.sheet("<h2>" + FreeTable.esc(title) + "</h2><form><label>" + FreeTable.esc(label) + "<input class='ft-field' " + (number ? "type='number' inputmode='numeric'" : "maxlength='24'") + "></label><div class='ft-acts'><button class='ft-main'>OK</button></div></form>");
        const field = $(".ft-field", this.root).val(value).trigger("focus").trigger("select");
        $(".ft-sheet form", this.root).on("submit", () => { const given = field.val(); this.sheet(null); run(given); return false; });
    }

    panel(name) {
        ["chat", "log", "help", "menu"].forEach((n) => {
            const box = this.q(".ft-" + n + ".ft-panel"), show = n === name && box.hidden;
            box.hidden = !show;
            this.q("[data-tool=" + n + "]").setAttribute("aria-expanded", show);
        });
        if (name === "log") this.logPanel();
        if (name === "menu") this.menu();
        if (this.q(".ft-menu").hidden && this.rooms) this.rooms.close();
        if (name === "help") this.help();
        const lines = this.q(".chatMessages");
        if (name === "chat" && lines) { lines.scrollTop = lines.scrollHeight; this.q(".ft-tool-chat").classList.remove("ft-news"); }
    }

    tool(name) {
        if (name === "undo") return this.undo();
        if (name === "invite") return this.invite();
        this.panel(name);
    }

    undo() {
        const last = this.model.log[this.model.log.length - 1];
        this.send({do: "undo"}, (error) => {
            if (error === "There is nothing to take back." && last && last.seat !== this.model.me && last.seat >= 0 && this.model.seat(last.seat)) {
                this.chip("askundo", "Ask to take back: " + FreeTable.esc(last.text), () => this.send({do: "askUndo"}), 8);
                return "told";
            }
        });
    }

    invite() {
        const link = location.origin + location.pathname + "?code=" + this.code;
        this.sheet("<h2>Invite</h2><p>Whoever opens this link sits down at your table. There is room for eight.</p><div class='fr-link'><input readonly aria-label='The link'><button type='button' class='ft-main'>Copy</button></div>");
        const field = $(".ft-sheet input", this.root).val(link);
        $(".ft-sheet .ft-main", this.root).on("click", (e) => {
            field.trigger("select");
            const done = () => $(e.target).text("Copied");
            if (navigator.clipboard) navigator.clipboard.writeText(link).then(done, () => { document.execCommand("copy"); done(); }); else { document.execCommand("copy"); done(); }
        });
    }

    logPanel() {
        const last = this.model.log[this.model.log.length - 1], key = last ? last.id + last.text : "";
        if (this.logKey === key) return;
        this.logKey = key;
        const list = this.q(".ft-log ol"), down = list.scrollTop + list.clientHeight > list.scrollHeight - 40;
        list.innerHTML = this.model.log.map((l) => "<li style='--ft-seat:" + this.css(l.seat) + "'><time>" + new Date(l.at).toLocaleTimeString([], {hour: "2-digit", minute: "2-digit"}) + "</time>" + FreeTable.esc(l.text) + "</li>").join("");
        if (down || !list.scrollTop) list.scrollTop = list.scrollHeight;
    }

    help() {
        const touch = this.touch, row = (key, text) => "<div><dt>" + key + "</dt><dd>" + text + "</dd></div>";
        this.q(".ft-help").innerHTML = "<div class='ft-head'><b>Help</b><button type='button' class='ft-close' aria-label='Close the help'>&#215;</button></div><p>There are no rules here. You move the cards, and everybody sees it. Nobody sees your hand, and nobody can tell what lies face down.</p><dl>"
            + (touch ? row("Drag", "moves a card. From a pile it takes the top card; the pile's name moves all of it. Drag onto a pile or into your hand to put it there.")
                + row("Tap", "a card or a pile to see what can be done with it.") + row("Hold", "a card to read it.") + row("Table", "One finger moves it, two fingers go nearer and turn it. \"Select\" draws a frame around several cards.")
                : row("Drag", "moves a card. From a pile it takes the top card; with <kbd>Shift</kbd>, or by its name, all of it. Drag onto a pile or into your hand to put it there.")
                + row("Right click", "a card, a pile or the table to see what can be done.") + row("Select", "by clicking, or with a frame around several cards. <kbd>Shift</kbd> adds one.")
                + row("Camera", "Wheel: nearer. Right button: around. Middle button or <kbd>Space</kbd> and drag: along the table. Arrow keys too.")
                + [["R", "Turn"], ["F", "Flip over"], ["A", "Attach to the next card you click"], ["G", "Make a pile"], ["H", "To my hand"], ["L / U", "To the Lost or Used Pile"], ["D", "Draw"], ["Y", "Draw destiny"], ["S", "Shuffle the pile under the mouse"], ["V", "Look through the pile under the mouse"], ["E", "Read the card"], ["P", "Point at a place"], ["Ctrl+Z", "Take back"], ["C", "My seat"]].map(([k, t]) => row(k.split(" / ").map((x) => "<kbd>" + x + "</kbd>").join(" "), t)).join("")) + "</dl>";
    }

    menu() {
        const m = this.model, host = m.table.host === (m.seat(m.me) || {}).name, box = this.q(".ft-menu");
        const check = (name, on, words, mine) => "<label><input type='checkbox' data-" + (mine ? "set" : "rule") + "='" + name + "'" + (on ? " checked" : "") + (mine || host ? "" : " disabled") + "><span>" + words + "</span></label>";
        const away = m.table.seats.filter((s) => !s.here && s.seat !== m.me);
        box.innerHTML = "<div class='ft-head'><b>The table</b><button type='button' class='ft-close' aria-label='Close the menu'>&#215;</button></div><h3>For everybody" + (host ? "" : " (" + FreeTable.esc(m.table.host) + " decides)") + "</h3>"
            + check("anybody", m.table.anybody, "Everybody may move all cards on the table") + check("watch", m.table.watch, "Who has the link may watch") + check("open", m.table.open, "Listed for everybody who looks for a table")
            + "<h3>For me</h3>" + check("guides", this.set.guides, "Places marked on the table", true) + check("snap", this.set.snap, "Cards snap into rows", true) + check("facing", this.set.facing, "All cards face me", true) + check("looks", this.set.looks, "Other players' looks", true) + check("simple", this.set.simple, "No movement", true) + this.rooms.html()
            + (m.me === null ? "" : "<h3>Do</h3><div class='ft-acts'>" + (m.table.game ? "<button type='button' data-menu='start'>New game</button>" : "") + (m.seat(m.me).deck ? "<button type='button' data-menu='clear'>Take my cards off</button>" : "") + "<button type='button' data-menu='longer'>Longer table</button>" + away.map((s) => host ? "<button type='button' data-menu='free' data-seat='" + s.seat + "'>Free " + FreeTable.esc(s.name) + "'s seat</button>" : "").join("") + "<a href='freetable.html'>Leave, keep my seat</a><button type='button' data-menu='getUp'>Get up for good</button></div>");
        this.rooms.open();
        box.querySelectorAll("[data-room]").forEach((e) => e.onclick = () => this.rooms.pressed(e));
        box.querySelectorAll("[data-set]").forEach((e) => e.onchange = () => this.keep(e.getAttribute("data-set"), e.checked));
        box.querySelectorAll("[data-rule]").forEach((e) => e.onchange = () => this.send({do: "settings", [e.getAttribute("data-rule")]: e.checked}));
        box.querySelectorAll("[data-menu]").forEach((e) => e.onclick = () => {
            const what = e.getAttribute("data-menu"), seat = m.seat(Number(e.getAttribute("data-seat")));
            this.panel(null);
            if (what === "longer") return this.send({do: "longer"});
            if (what === "start") return this.startGame();
            if (what === "clear") return this.ask("Take your cards off the table?", "All cards of your deck go, wherever they are. You can lay down another deck then.", "Take them off", () => this.send({do: "clear"}));
            if (what === "free") return this.ask("Free " + seat.name + "'s seat?", "Their cards leave the table with them.", "Free the seat", () => this.send({do: "free", seat: seat.seat}));
            this.ask("Get up for good?", "Your cards leave the table, and your seat is free for somebody else.", "Get up", () => this.send({do: "getUp"}));
        });
    }

    // ---- a deck of mine, or of the library

    chooseDeck() {
        this.sheet("<h2>Lay down a deck</h2><p>One of yours, or one from the library. Only its back is seen.</p><div class='ft-deck'><select class='ft-mine' aria-label='Your deck'></select><span><select class='ft-library' aria-label='Library deck'></select></span></div><p class='ft-deckerror' role='alert'></p><div class='ft-acts'><button type='button' class='ft-main' disabled>Lay it on the table</button><button type='button' class='ft-not'>Later</button></div>");
        const mine = this.q(".ft-mine"), library = this.q(".ft-library"), go = this.q(".ft-sheet .ft-main"), list = new DeckList();
        list.set({state: "loading"});
        this.comm = this.comm || new GempSwccgCommunication(GEMP_SERVER, () => {});
        new DeckPicker(mine, library, this.comm, {list: list, key: () => "freetable"});
        PickerSettings.of(this.comm).refresh();
        const fill = (select, xml, label, decks) => {
            select.innerHTML = "<option value=''>" + label + "</option>";
            [["darkDeck", "dark", "[DARK] "], ["lightDeck", "light", "[LIGHT] "], ["otherDeck", "other", "[UNKNOWN] "]].forEach(([tag, side, words]) => Array.from(xml.getElementsByTagName(tag)).forEach((e) => {
                const option = document.createElement("option");
                option.value = e.textContent;
                option.textContent = words + e.textContent;
                option.setAttribute("data-side", side);
                select.appendChild(option);
            }));
        };
        const failed = () => this.q(".ft-deckerror") && (this.q(".ft-deckerror").textContent = "The decks could not be loaded. Close this and try again.");
        this.comm.getDecks((xml) => { list.take(xml); fill(mine, xml, "Choose a deck"); this.comm.getLibraryDecks((xml2) => { fill(library, xml2, "Choose a library deck"); list.set({library: "ready"}); }, {"0": failed, "500": failed}); }, {"0": failed, "500": failed});
        const chosen = () => library.value ? {deck: library.value, library: true} : mine.value ? {deck: mine.value, library: false} : null;
        $([mine, library]).on("change", () => go.disabled = !chosen());
        $(".ft-not", this.root).on("click", () => this.sheet(null));
        go.onclick = () => {
            go.disabled = true;
            $.ajax({type: "POST", url: this.url("deck"), data: Object.assign({since: this.model.at}, chosen()), dataType: "json", timeout: 20000,
                success: (view) => { if (view.error) { failed(); this.q(".ft-deckerror").textContent = view.error; go.disabled = false; } else this.sheet(null); this.take(view); },
                error: () => { go.disabled = false; this.q(".ft-deckerror").textContent = "That did not work. Try again."; }});
        };
    }

    // ---- talking

    chat() {
        this.chatBox = new ChatBoxUI("Free table " + this.code, $("#chatBox"), GEMP_SERVER, false, null, false, false, [], false);
        this.chatBox.chatUpdateInterval = 3000;
        this.chatBox.beginGameChat();
        $("#chatBox .chatTalk").attr({"aria-label": "Write in the chat", placeholder: "Write in the chat"});
        const me = this.who.name, lines = this.q(".chatMessages");
        if (!lines) return;
        new MutationObserver((changes) => changes.forEach((c) => c.addedNodes.forEach((node) => {
            const text = (node.textContent || "").trim();
            if (!this.q(".ft-chat").hidden || /^System:/.test(text) || !/^[^:]{1,40}: ./.test(text) || text.indexOf(me + ":") === 0 || this.chatStart > Date.now() - 2500) return;
            this.q(".ft-tool-chat").classList.add("ft-news");
            this.chip("chat", "<b>" + FreeTable.esc(text.split(":")[0]) + "</b> " + FreeTable.esc(text.substring(text.indexOf(":") + 1).slice(0, 160)), () => this.panel("chat"), 9);
        }))).observe(lines, {childList: true});
        this.chatStart = Date.now();
    }
}

$(function () {
    window.freeTable = new FreeTable();
    window.freeTable.start();
});
