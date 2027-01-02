// The page of an Asteroid Dogfight. A game is a GEMP game: this page keeps the normal game connection (decisions, spectators,
// chat) and draws the dogfight from /asteroids/view, which says what this viewer may see and everything that has happened:
// both ships in the field, the card drawn against one of them and what it adds up to, and the known cards of both decks.
// What happened is played one event after the other; a click or Space goes on to the next.
var AsteroidPage = (function () {
    var L = AsteroidLogic, number = L.number;
    var ICON = {
        chat: "<svg viewBox='0 0 24 24' aria-hidden='true'><path d='M4 5h16v11H10l-5 4v-4H4z'/></svg>",
        menu: "<svg viewBox='0 0 24 24' aria-hidden='true'><path d='M4 7h16M4 12h16M4 17h16'/></svg>",
        on: "<svg viewBox='0 0 24 24' aria-hidden='true'><path d='M4 9h4l5-4v14l-5-4H4z M16 9a4 4 0 0 1 0 6M18.5 6.5a7.5 7.5 0 0 1 0 11'/></svg>",
        off: "<svg viewBox='0 0 24 24' aria-hidden='true'><path d='M4 9h4l5-4v14l-5-4H4z M16.5 9.5l5 5M21.5 9.5l-5 5'/></svg>"
    };
    function stored(key, value) {
        try {
            if (value === undefined) return window.localStorage.getItem(key);
            window.localStorage.setItem(key, value);
        } catch (e) { }
        return null;
    }
    function el(tag, cls, text) {
        var node = document.createElement(tag);
        if (cls) node.className = cls;
        if (text != null) node.textContent = text;
        if (tag === "button") node.type = "button";
        return node;
    }
    function clear(node) { while (node.firstChild) node.removeChild(node.firstChild); return node; }
    function credits(n) { return n + (n === 1 ? " credit" : " credits"); }
    function plain(text) { return String(text || "").replace(/<[^>]*>/g, ""); }
    function still() { return window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches; }

    function AsteroidPage() {
        this.gameId = getUrlParam("gameId");
        this.comm = new GempSwccgCommunication(GEMP_SERVER, function () { });
        this.root = document.getElementById("asteroids");
        this.view = null;           // the newest view
        this.stood = null;          // the view that is drawn: the newest one once its events have been played
        this.now = null;            // what the events say meanwhile: hull, Force, sectors, maneuver
        this.lastEvent = null;      // id of the newest event played or queued; null before the first view
        this.queue = [];
        this.playing = null;
        this.answered = null;
        this.tips = {};             // the tips of the tutorial that have been shown
        this.sound = new SenateMusic("audio/asteroids/determined-pursuit.mp3", 2500);
    }
    var T = AsteroidPage.prototype;

    T.q = function (sel) { return this.root.querySelector(sel); };
    T.indexOf = function (seat) { return this.view.sides.findIndex(function (s) { return s.seat === seat; }); };
    T.sideOf = function (i) { return this.q(".as-side-" + i); };
    T.shipOf = function (i) { return this.sideOf(i).querySelector(".as-ship"); };
    T.words = function (e) { return String(e.text || ""); };

    T.start = function () {
        var that = this;
        this.space = new AsteroidSpace(this.q(".as-space"), this.q(".as-fx"), still());
        this.bindChrome();
        this.join();
    };
    T.join = function () {
        var that = this;
        this.comm.startGameSession(function (xml) {
            that.readChannel(xml);
            that.startChat();
            that.refresh();
            that.poll();
        }, this.gameErrorMap(function () {
            setTimeout(function () { that.join(); }, 2500);
        }));
    };


    // ---- the game connection, as at any other GEMP table
    T.readChannel = function (xml) {
        var root = xml && xml.documentElement;
        if (root && root.getAttribute("cn"))
            this.channelNumber = root.getAttribute("cn");
    };
    T.poll = function () {
        var that = this;
        if (this.over || (this.view && this.view.finished)) return;
        this.comm.updateGameState(this.channelNumber, function (xml) {
            that.readChannel(xml);
            that.refresh();
            setTimeout(function () { that.poll(); }, 150);
        }, this.gameErrorMap(function () {
            that.refresh(); // says that there is no answer, and when there is one again
            setTimeout(function () { that.poll(); }, 2500);
        }));
    };
    T.gameErrorMap = function (retry) {
        // While Play starts again the gateway answers for it, with 502 to 504: as good as no answer
        var that = this, none = function () { if (retry) retry(); };
        return {
            "0": none, "502": none, "503": none, "504": none,
            "401": function () { that.fatal("Your sign-in has ended. Sign in again, then reopen the game from the Hall."); },
            "403": function () { that.fatal("This game is private."); },
            "404": function () { that.fatal("This game is over. A game ends when you are away for 15 minutes."); },
            "409": function () { that.fatal("This game is open in another window."); },
            "410": function () { that.fatal("You were away too long and the game let you go. Reopen it from the Hall."); }
        };
    };
    T.refresh = function () {
        var that = this;
        if (this.refreshing) { this.refreshAgain = true; return; }
        this.refreshing = true;
        $.ajax({
            type: "GET",
            url: GEMP_SERVER + "/asteroids/view/" + encodeURIComponent(this.gameId),
            cache: false,
            timeout: 20000,
            data: { participantId: getUrlParam("participantId") },
            dataType: "json",
            success: function (view) {
                that.refreshing = false;
                if (that.lost) { that.lost = false; that.call("Back in the field."); }
                if (view && view.sides && view.sides.length) that.take(view);
                if (that.refreshAgain) { that.refreshAgain = false; that.refresh(); }
            },
            error: function (xhr) {
                that.refreshing = false;
                if (xhr && xhr.status === 403) that.fatal("This game is private.");
                else if (xhr && xhr.status === 404 && !that.over) that.fatal("This game is over.");
                else if (!that.over) {
                    that.lost = true;
                    that.call("No answer from the server. Trying again\u2026");
                    clearTimeout(that.retryTimer);
                    that.retryTimer = setTimeout(function () { that.refresh(); }, 2500);
                }
            }
        });
    };
    T.decide = function (option) { this.answer(String(option.index)); };
    T.answer = function (value) {
        var that = this, decision = this.view.decision;
        if (!decision || this.answered === decision.id) return;
        this.answered = decision.id;
        if (this.tip) this.tips[this.tip.id] = true;
        this.closeDialog();
        this.zoom(null);
        this.drawDesk();
        this.comm.gameDecisionMade(decision.id, value, this.channelNumber, function (xml) {
            that.readChannel(xml);
            that.refresh();
        }, this.gameErrorMap(function () {
            // Not heard: ask again, unless the answer did arrive and the game has gone on
            setTimeout(function () { that.answered = null; that.refresh(); }, 1500);
        }));
    };

    // ---- a new view: play what is new, end at what it says
    T.take = function (view) {
        var first = this.lastEvent === null, news = L.pending(view.events, this.lastEvent || 0);
        this.view = view;
        if (first) {
            // A game that has just begun is played from its opening; whoever comes later sees where it stands
            var opening = view.turn <= 2 && !document.hidden && news.length < 14;
            this.stood = view;
            this.now = L.standing(view, opening);
            this.queue = opening ? news : [];
            this.dress();
            this.root.classList.remove("as-loading");
            // reopened in the middle of a draw
            var drawn = !opening && view.against && news.filter(function (e) { return /^(asteroid|weapon)Destiny$/.test(e.type); }).pop();
            if (drawn) this.show(drawn, this.indexOf(drawn.seat));
        } else
            this.queue = this.queue.concat(news);
        this.log(news);
        this.lastEvent = Math.max(L.newestId(view.events), this.lastEvent || 0);
        if (document.hidden) this.skipAll();
        this.next();
    };
    /** The next event, or, when there are none left, what stands and the question to answer. */
    T.next = function () {
        var that = this, e, time;
        if (this.playing) return;
        e = this.queue.shift();
        if (!e) { this.settle(); return; }
        this.applyEvent(e);
        time = L.time(e);
        if (!time) { this.next(); return; }
        this.playing = e;
        try { this.show(e, this.indexOf(e.seat)); } catch (x) { if (window.console) console.warn(x); }
        this.drawAll();
        clearTimeout(this.timer);
        // a tip about what has just happened stays until the player goes on
        if (this.coachEvent(e)) return;
        (function wait(ms) {
            that.timer = setTimeout(function () {
                // whoever is looking at a card is left to it
                if (that.zoomed || !that.q(".as-dialog").hidden) { wait(300); return; }
                that.playing = null;
                that.next();
            }, ms);
        })(time);
    };
    T.applyEvent = function (e) { L.apply(this.now, e); };
    T.settle = function () {
        if (!this.view) return;
        this.stood = this.view;
        this.now = L.standing(this.view);
        this.drawAll();
        if (this.view.finished) this.showFinish();
        else if (!this.view.decision && !this.view.against) this.middle(null);
    };
    T.hurry = function () {
        if (!this.playing) return;
        clearTimeout(this.timer);
        this.playing = null;
        this.next();
    };
    T.skipAll = function () {
        var that = this;
        clearTimeout(this.timer);
        this.playing = null;
        this.queue.forEach(function (e) { that.applyEvent(e); });
        this.queue = [];
    };
    T.replay = function (node, cls) { node.classList.remove(cls); void node.offsetWidth; node.classList.add(cls); };

    // ---- how each event looks
    T.call = function (text) { this.q(".as-call").textContent = text || ""; };
    /** A card in the middle. @param more {over, sum: {…}, text, stamp, side, bad} */
    T.middle = function (card, more) {
        var box = clear(this.q(".as-draw-card")), words, s;
        more = more || {};
        box.className = "as-draw-card" + (more.sum || more.stamp ? " as-drawn" : "") + (card ? " as-has" : "");
        delete box.dataset.side;
        if (!card) return;
        if (more.side != null) box.dataset.side = this.view.sides[more.side].side;
        if (more.over) box.appendChild(el("h2", null, more.over));
        var held = box.appendChild(el("button", "as-held")), that = this, lines = ["Destiny " + number(card.destiny) + "."];
        held.appendChild(this.face(card.blueprintId, true));
        held.setAttribute("aria-label", "Look at " + card.title);
        this.inspectable(held, card, lines);
        held.addEventListener("click", function (e) { e.stopPropagation(); that.openCard(card, card.title, lines); });
        words = box.appendChild(el("div", "as-sum"));
        s = more.sum;
        if (more.stamp) words.appendChild(el("b", "as-stamp", more.stamp));
        else if (s) {
            var line = words.appendChild(el("p", "as-adds"));
            line.appendChild(el("span", null, s.drawn));
            if (s.extra) line.appendChild(el("span", "as-extra", s.extra));
            if (s.extra || s.what) { line.appendChild(el("b", null, "= " + s.total)); }
            line.appendChild(el("i", null, "against"));
            line.appendChild(el("span", "as-maneuver-mark", (s.what || "Maneuver") + " " + s.maneuver));
            words.appendChild(el("b", "as-verdict" + (s.over !== "0" ? " as-over" : ""), s.over !== "0" ? "Over by " + s.over + ": a hit" : "Not over: a miss"));
        } else if (more.text) words.appendChild(el("p", null, more.text));
        if (!still()) this.replay(box, "as-pops");
    };
    T.show = function (e, i) {
        var handler = this["on_" + e.type], other = 1 - i;
        if (handler) handler.call(this, e, i, other);
        else this.call(this.words(e));
    };
    T.on_turn = function (e, i) {
        this.middle(null);
        this.bubble(0, null);
        this.bubble(1, null);
        this.call(this.view.sides[i].you ? "Your turn" : this.people ? this.who(this.view.sides[i]) + "'s turn" : this.words(e));
    };
    T.on_arrive = function (e, i) {
        var that = this;
        this.call(this.words(e));
        setTimeout(function () { that.replay(that.shipOf(i), "as-arrives"); }, 30);
    };
    T.on_play = T.on_deploy = function (e, i) { this.middle(e.card, { over: this.view.sides[i].pilot + (e.type === "play" ? " plays" : " deploys"), side: i }); this.call(""); };
    T.on_sector = function (e, i) { this.middle(e.card, { over: "The field gets thicker", text: "Asteroid destiny +" + Math.max(0, this.now.sectors - 1) + " from now on", side: i }); this.call(""); };
    T.on_asteroidDestiny = function (e, i, other) {
        this.middle(e.card, e.sector ? { over: "Asteroid destiny", stamp: "Asteroid sector!", side: i } : { over: "Asteroid destiny", sum: L.sum(e), side: i });
        this.call("Against " + this.view.sides[other].shipName);
        this.threat = other;
    };
    T.on_weaponDestiny = function (e, i, other) {
        this.middle(e.card, { over: "Weapon destiny", sum: L.sum(e), side: i });
        this.call("Against " + this.view.sides[other].shipName);
    };
    T.on_drawCard = T.on_returned = T.on_swapped = function (e) { this.middle(null); this.call(this.words(e)); };
    T.on_fire = function (e, i) { this.middle(null); this.call(this.words(e)); this.replay(this.shipOf(i), "as-charges"); };
    T.on_nearMiss = function (e, i) { this.space.rock(this.shipOf(i), false); this.replay(this.shipOf(i), "as-dodges"); this.call(this.words(e)); };
    T.on_missed = function (e, i, other) {
        if (this.view.sides[i].weapon) this.space.bolt(this.shipOf(i), this.shipOf(other), false, this.boltOf(i));
        this.replay(this.shipOf(other), "as-dodges");
        this.call(this.words(e));
    };
    T.boltOf = function (i) { var s = this.view.sides[i]; return /Missile/.test(s.weapon.title) ? "missile" : s.side === "LIGHT" ? "#ff5748" : "#6bff78"; };
    T.on_damage = function (e, i, other) {
        var that = this, ship = this.shipOf(i);
        function hit() {
            that.replay(ship, "as-hit");
            var n = ship.parentNode.appendChild(el("b", "as-minus", "\u2212" + e.amount));
            setTimeout(function () { n.remove(); }, 1400);
        }
        this.call(this.words(e));
        if (e.cause === "weapon") this.space.bolt(this.shipOf(other), ship, true, this.boltOf(other), hit);
        else if (e.cause === "slug") { this.middle(null); this.space.jaws(ship, true, hit); }
        else this.space.rock(ship, true, hit);
    };
    T.on_destroyed = function (e, i) {
        var that = this, ship = this.shipOf(i);
        function boom() { that.space.burst(ship, true); that.now.gone = e.seat; ship.classList.add("as-gone"); }
        this.call(this.words(e));
        if (e.cause === "sector") this.space.rock(ship, true, boom, true); else boom();
    };
    // the Space Slug: seen from the cave, with its teeth
    T.on_slug = function (e, i) { this.middle(e.card, { over: "This is no cave!", text: "A Space Slug lives in the Big One", side: i }); this.call(""); };
    T.on_slugAttack = function (e, i, other) {
        this.middle(e.card, { over: "The Space Slug attacks", side: i });
        this.call("Against " + this.view.sides[other].shipName);
    };
    T.on_slugDestiny = function (e, i) { this.middle(e.card, { over: "Ferocity", sum: L.sum(e), side: i }); };
    T.on_slugDefense = function (e, i) { this.middle(e.card, { over: this.words(e), side: i }); this.call(""); };
    T.on_slugMissed = function (e, i) { this.middle(null); this.space.jaws(this.shipOf(i), false); this.replay(this.shipOf(i), "as-dodges"); this.call(this.words(e)); };
    T.on_slugFight = T.on_slugAttacked = T.on_slugLost = function (e) { this.middle(null); this.call(this.words(e)); };
    T.on_say = function (e, i) { this.bubble(i, this.words(e)); };
    T.on_tallonRoll = function (e, i) {
        this.middle(null);
        this.call(this.words(e));
        this.replay(this.shipOf(0), "as-rolls");
        this.replay(this.shipOf(1), "as-rolls");
    };
    T.bubble = function (i, text) {
        var box = this.sideOf(i).querySelector(".as-bubble"), that = this;
        box.textContent = text || "";
        box.hidden = !text;
        clearTimeout(box.timer);
        if (text) box.timer = setTimeout(function () { that.bubble(i, null); }, 6000);
    };

    // ---- cards
    T.face = function (blueprintId, large) {
        var box = el("div", "as-face"), img = el("img"), url = blueprintId ? Card.getImageUrl(blueprintId) : null;
        img.alt = "";
        img.draggable = false;
        if (url && large) img.src = Card.resUrl(url);
        else if (url) Card.setFaceSrc(img, url);
        box.appendChild(img);
        return box;
    };
    T.inspectable = function (node, card, lines) {
        var that = this;
        node.addEventListener("pointermove", function (e) {
            if (e.pointerType === "touch" || that.zoomed === node || that.zoomTimer) return;
            // a card that comes under a resting mouse is not pointed at
            var at = that.pressed;
            if (at && Math.abs(at.x - e.clientX) + Math.abs(at.y - e.clientY) < 6) return;
            that.zoomTimer = setTimeout(function () { that.zoom(card, node, lines); }, 320);
        });
        node.addEventListener("pointerleave", function () { that.zoom(null); });
        node.addEventListener("contextmenu", function (e) {
            e.preventDefault();
            that.openCard(card, card.title, typeof lines === "function" ? lines() : lines || []);
        });
    };
    T.zoomSize = function () { var n = parseInt(stored("asteroidCardSize"), 10); return isNaN(n) ? 100 : Math.max(0, Math.min(100, n)); };
    T.zoom = function (card, node, lines) {
        var box = clear(this.q(".as-zoom")), size = this.zoomSize(), wide = window.innerWidth, high = window.innerHeight, words, ratio = 745 / 1039;
        clearTimeout(this.zoomTimer);
        this.zoomTimer = 0;
        this.zoomed = null;
        box.hidden = true;
        if (!card || !document.contains(node) || !size) return;
        this.zoomed = node;
        box.hidden = false;
        var face = box.appendChild(this.face(card.blueprintId, true));
        words = box.appendChild(el("div", "as-zoom-words"));
        (typeof lines === "function" ? lines() : lines || []).forEach(function (line) { if (line) words.appendChild(el("p", null, line)); });
        // the largest card of the game table (autoZoomHandler.js), and its place beside what is pointed at
        var tall = Math.min(Math.min(wide, high) * 0.9, 1039) * size / 100, beside = words.offsetWidth + 10, all = tall * ratio + beside;
        var place = AutoZoom.placeBeside(node.getBoundingClientRect(), all, tall, wide, high);
        if (place.width < all) tall = Math.max(200, (place.width - beside) / ratio);
        face.style.width = tall * ratio + "px";
        face.style.height = tall + "px";
        var spot = node.getBoundingClientRect(), whole = Math.max(tall, words.offsetHeight);
        box.style.left = place.left + "px";
        box.style.top = Math.max(8, Math.min(high - whole - 8, (spot.top + spot.bottom) / 2 - tall / 2)) + "px";
        // the words on the far side: the card stays next to what is pointed at
        box.classList.toggle("as-zoom-left", place.left < spot.left);
    };
    T.openCard = function (card, title, lines, options) {
        var that = this, box = clear(this.q(".as-dialog")), inner = box.appendChild(el("div", "as-dialog-in")), side = el("div", "as-dialog-side"), close = el("button", "as-btn", "Close");
        this.zoom(null);
        this.focusBack = document.activeElement;
        if (card) inner.appendChild(this.face(card.blueprintId, true));
        inner.appendChild(side);
        var more = side.appendChild(el("div", "as-dialog-more"));
        more.appendChild(el("h2", null, title));
        lines.forEach(function (line) { if (line) more.appendChild(el("p", null, line)); });
        (options || []).forEach(function (o) {
            // of a card, what it would do; of a senator, the name of the choice too
            var same = o.detail && (o.label === title || (options.length > 1 && o.card && o.kind === "card"));
            more.appendChild(that.button(o, "as-btn-main", same ? o.detail : null, !same));
        });
        close.addEventListener("click", function () { that.closeDialog(); });
        side.appendChild(close);
        box.setAttribute("aria-label", title);
        box.hidden = false;
        side.querySelector("button").focus({ preventScroll: true });
        return side;
    };
    T.closeDialog = function () {
        var box = this.q(".as-dialog");
        if (box.hidden) return;
        box.hidden = true;
        clear(box);
        if (this.focusBack && document.contains(this.focusBack)) this.focusBack.focus();
    };

    // ---- the tutorial
    T.coachNow = function () {
        return { me: this.stood.sides[0], them: this.stood.sides[1], sectors: this.now.sectors };
    };
    T.coachEvent = function (e) {
        var tip = this.coaching && !document.hidden ? AsteroidCoach.forEvent(e, this.coachNow(), this.tips) : null;
        if (tip) this.tips[tip.id] = true;
        this.showTip(tip);
        return !!tip;
    };
    T.coachAsk = function (d) {
        if (!this.coaching) return;
        if (d) this.showTip(AsteroidCoach.forAsk(d, this.coachNow(), this.tips));
        else if (!this.playing) this.showTip(null);
    };
    T.showTip = function (tip) {
        var box = this.q(".as-coach"), that = this;
        if (!this.coaching || this.view.finished) tip = null;
        clearInterval(this.pointing);
        this.root.classList.toggle("as-coached", !!tip);
        box.hidden = !tip;
        this.q(".as-dim").toggleAttribute("hidden", !tip); // an svg has no property for it
        this.q(".as-arrow").hidden = true;
        this.tip = tip;
        if (!tip) return;
        box.querySelector("h2").textContent = tip.title;
        box.querySelector("p").textContent = tip.text;
        box.querySelector(".as-coach-next").hidden = !tip.next;
        this.replay(box, "as-coach-new");
        this.pointed = null;
        var lit = tip.at && this.root.querySelector(tip.at[0]);
        if (lit && lit.closest(".as-hand, .as-actions, .as-prompt")) lit.scrollIntoView({ block: "nearest", inline: "nearest" });
        this.point();
        // what it points at may move: pictures load, a card is held up, the window changes
        this.pointing = setInterval(function () { that.point(); }, 200);
    };
    T.point = function () {
        var that = this, tip = this.tip, box = this.q(".as-coach"), arrow = this.q(".as-arrow"), all = [];
        if (!tip) return;
        (tip.at || []).forEach(function (sel) {
            that.root.querySelectorAll(sel).forEach(function (n) {
                var r = n.getBoundingClientRect(), pop = n.querySelector(".as-pop"), p = pop && pop.getBoundingClientRect();
                if (p) r = { left: r.left, top: Math.min(r.top, p.top), right: Math.max(r.right, p.right), bottom: r.bottom, width: r.width, height: r.height };
                if (r.width && r.height && r.right > 0 && r.left < window.innerWidth) all.push({ left: Math.max(4, r.left - 5), top: Math.max(4, r.top - 5), right: Math.min(window.innerWidth - 4, r.right + 5), bottom: Math.min(window.innerHeight - 4, r.bottom + 5) });
            });
        });
        var key = JSON.stringify([all, window.innerWidth, window.innerHeight, box.offsetWidth, box.offsetHeight]);
        if (key === this.pointed) return;
        this.pointed = key;
        var ns = "http://www.w3.org/2000/svg", svg = this.q(".as-dim"), mask;
        clear(svg);
        function shape(to, name, at) { var n = to.appendChild(document.createElementNS(ns, name)); Object.keys(at).forEach(function (k) { n.setAttribute(k, at[k]); }); return n; }
        function hole(r, more) { return Object.assign({ x: r.left, y: r.top, width: r.right - r.left, height: r.bottom - r.top, rx: 6 }, more); }
        // a mask, not a path with holes: two holes may overlap
        mask = shape(svg, "mask", { id: "as-holes" });
        shape(mask, "rect", { width: "100%", height: "100%", fill: "#fff" });
        all.forEach(function (r) { shape(mask, "rect", hole(r, { fill: "#000" })); });
        shape(svg, "rect", { "class": "as-dark", width: "100%", height: "100%", mask: "url(#as-holes)" });
        all.forEach(function (r) { shape(svg, "rect", hole(r, { "class": "as-lit" })); });
        if (!all.length) { box.style.left = (window.innerWidth - box.offsetWidth) / 2 + "px"; box.style.top = "80px"; arrow.hidden = true; return; }
        var whole = all.reduce(function (a, r) { return { left: Math.min(a.left, r.left), top: Math.min(a.top, r.top), right: Math.max(a.right, r.right), bottom: Math.max(a.bottom, r.bottom) }; });
        var at = AsteroidCoach.place(whole, box.offsetWidth, box.offsetHeight, window.innerWidth, window.innerHeight);
        box.style.left = at.left + "px";
        box.style.top = at.top + "px";
        arrow.hidden = !at.arrow;
        if (at.arrow) { arrow.dataset.way = at.arrow; arrow.style.left = at.x + "px"; arrow.style.top = at.y + "px"; }
    };
    T.coachNext = function () {
        if (!this.tip || !this.tip.next) return;
        this.tips[this.tip.id] = true;
        if (this.playing) this.hurry();
        else { this.deskKey = null; this.drawDesk(); }
    };
    T.coachSkip = function () {
        this.coaching = false;
        stored("asteroidTutorialSkipped", this.gameId);
        this.showTip(null);
        this.q(".as-skip").hidden = true;
        this.root.classList.remove("as-tutored");
        if (this.playing) this.hurry();
        this.call("Tutorial skipped. You can start it again in the Hall, under Asteroid Dogfight.");
    };

    // ---- what stands
    /** What to call who flies this ship: a person by their own name. */
    T.who = function (s) { return ForTwo.who(s, s && s.pilot); };
    T.dress = function () {
        var that = this, v = this.view;
        this.playingSeat = v.role === "player";
        this.people = ForTwo.people(v.sides);
        this.root.classList.toggle("as-people", this.people);
        if (this.people && this.playingSeat) {
            ForTwo.chat(this.root, "as", v.sides[1].seat, function () { that.panel("chat", true); });
            ForTwo.clock(function () { return that.view; }, v.sides[1].seat);
        }
        document.title = "Dogfight: " + v.sides.map(function (s) { return s.pilot; }).join(" against ");
        v.sides.forEach(function (s, i) {
            var box = clear(that.sideOf(i)), head, air, img, cards;
            box.dataset.side = s.side;
            box.setAttribute("aria-label", (s.you ? "Your ship: " : "The other ship: ") + s.shipName);
            head = box.appendChild(el("div", "as-who"));
            img = head.appendChild(el("img"));
            img.src = "images/asteroids/pilot-" + s.id + ".webp";
            img.alt = "";
            head = head.appendChild(el("div"));
            head.appendChild(el("b", null, s.pilot));
            head.appendChild(el("span", null, s.shipName.replace(/^the /, "") + (s.you ? " \u00b7 you" : "")));
            if (that.people && !s.you) head.appendChild(el("span", "as-person", s.seat));
            box.appendChild(el("div", "as-hull"));
            air = box.appendChild(el("div", "as-air"));
            img = air.appendChild(el("img", "as-ship"));
            img.src = "images/asteroids/ship-" + s.id + ".webp";
            img.alt = s.shipName;
            air.appendChild(el("p", "as-bubble")).hidden = true;
            box.appendChild(el("div", "as-numbers"));
            box.appendChild(el("div", "as-track"));
        });
        this.coaching = v.tutorial && this.playingSeat && !v.finished && stored("asteroidTutorialSkipped") !== this.gameId;
        this.q(".as-skip").hidden = !this.coaching;
        this.root.classList.toggle("as-tutored", !!this.coaching);
        this.preload();
        if (!this.coaching && this.playingSeat && !v.finished && stored("asteroidHelp") !== "seen") this.helpDue = true;
    };
    /** The cards of both decks, so that one that is played or drawn is there at once. */
    T.preload = function () {
        var ids = this.view.sides.map(function (s) { return s.id; });
        $.ajax({ type: "GET", url: GEMP_SERVER + "/asteroids/setup", data: getUrlParam("participantId") ? { participantId: getUrlParam("participantId") } : {}, dataType: "json", timeout: 20000, success: function (body) {
            ((body || {}).ships || []).forEach(function (s) {
                if (ids.indexOf(s.id) >= 0) (s.deck || []).forEach(function (c) { new Image().src = Card.resUrl(Card.getImageUrl(c.blueprintId)); });
            });
        } });
    };
    T.drawAll = function () {
        if (!this.view || !this.now) return;
        this.drawField();
        this.drawSides();
        this.drawDesk();
        if (this.zoomed && !document.contains(this.zoomed)) this.zoom(null);
    };
    /** A small card: hover shows it large, a click opens it. */
    T.small = function (card, lines) {
        var that = this, b = el("button", "as-small");
        b.appendChild(this.face(card.blueprintId));
        b.setAttribute("aria-label", card.title);
        this.inspectable(b, card, lines);
        b.addEventListener("click", function (e) { e.stopPropagation(); that.openCard(card, card.title, lines); });
        return b;
    };
    T.drawField = function () {
        var v = this.stood, n = this.now.sectors, key = n + "," + v.sectors.length + "," + v.sides.map(function (s) { return s.slug ? s.slug.cardId : 0; }), box = this.q(".as-field"), that = this, words;
        if (this.fieldKey === key) return;
        this.fieldKey = key;
        clear(box);
        v.sectors.forEach(function (c) { box.appendChild(that.small(c, ["An asteroid sector. When it is drawn for asteroid destiny, the ship is destroyed at once."])); });
        v.sides.forEach(function (s) {
            if (!s.slug) return;
            var b = box.appendChild(that.small(s.slug, [(s.you ? "Your" : that.who(s) + "'s") + " Space Slug. It attacks the other ship in each of " + (s.you ? "your" : "its player's") + " battle phases: two destiny against that ship's power."]));
            b.classList.add("as-slug");
            b.dataset.side = s.side;
        });
        words = box.appendChild(el("p"));
        // beside a Space Slug there is less room on a phone: as-long goes there
        [["b", n + " ", "asteroid ", "sector" + (n === 1 ? "" : "s")], ["span", "", "Asteroid ", "destiny +" + Math.max(0, n - 1)]].forEach(function (line) {
            var node = words.appendChild(el(line[0], null, line[1]));
            node.appendChild(el("i", "as-long", line[2]));
            node.appendChild(document.createTextNode(line[3]));
        });
        this.space.crowd(L.rocks(n, window.innerWidth));
    };
    T.drawSides = function () {
        var that = this;
        this.stood.sides.forEach(function (s, i) {
            var box = that.sideOf(i), now = that.now, hull = now.hull[s.seat], maneuver = now.maneuver[s.seat], bar = box.querySelector(".as-hull"), full = Math.max(s.fullHull, hull), k, key;
            box.classList.toggle("as-active", now.active === s.seat);
            that.shipOf(i).classList.toggle("as-away", !now.arrived[s.seat]);
            that.shipOf(i).classList.toggle("as-gone", now.gone === s.seat);
            key = [hull, full].join();
            if (bar.dataset.key !== key) {
                bar.dataset.key = key;
                clear(bar).appendChild(el("span", null, "Hull"));
                var pips = bar.appendChild(el("span", "as-pips"));
                for (k = 1; k <= full; k++) pips.appendChild(el("i", k <= hull ? "as-on" : null));
                bar.appendChild(el("b", null, hull + "/" + full));
                bar.classList.toggle("as-low", hull <= 1);
            }
            that.drawNumbers(box.querySelector(".as-numbers"), s, maneuver, now.force[s.seat]);
            that.drawTrack(box.querySelector(".as-track"), s);
        });
    };
    T.drawNumbers = function (box, s, maneuver, force) {
        var key = JSON.stringify([maneuver, force, s.handCount, s.onTable, s.evasive, s.targeted, s.weaponBonus, this.hunted(s)]), that = this, cards, w = s.weapon;
        if (box.dataset.key === key) return;
        box.dataset.key = key;
        clear(box);
        function stat(name, value, cls, title) { var p = box.appendChild(el("p", cls)); p.appendChild(el("b", null, String(value))); p.appendChild(el("span", null, name)); if (title) p.title = title; }
        stat("Maneuver", number(maneuver), "as-maneuver" + (maneuver > s.baseManeuver ? " as-up" : maneuver < s.baseManeuver ? " as-down" : ""), "A destiny total over this is a hit.");
        stat("Force", force, "as-force");
        if (this.hunted(s)) stat("Power", s.power, "as-power", "What the Space Slug has to beat.");
        if (!s.you) stat("In hand", s.handCount, "as-hand-count");
        if (s.evasive) box.appendChild(el("p", "as-tag", "Asteroids \u22123"));
        if (s.targeted) box.appendChild(el("p", "as-tag as-tag-bad", "Destiny against +2"));
        cards = box.appendChild(el("div", "as-cards"));
        cards.appendChild(this.small({ blueprintId: s.ship, title: s.name }, ["Maneuver " + s.maneuver + "."].concat(s.abilities)));
        (s.pilots || []).forEach(function (p) { cards.appendChild(that.small({ blueprintId: p, title: s.pilot }, s.abilities)); });
        cards.appendChild(this.small({ blueprintId: w.blueprintId, title: w.title }, [w.text.charAt(0).toUpperCase() + w.text.slice(1) + ".", s.note]));
        (s.onTable || []).forEach(function (c) { cards.appendChild(that.small(c, [])); });
    };
    /** Whether the other player's Space Slug is after this ship. */
    T.hunted = function (s) { return this.stood.sides.some(function (o) { return o !== s && o.seat !== s.seat && o.slug; }); };
    /** The deck as somebody who pays attention knows it: the next card first. */
    T.drawTrack = function (box, s) {
        var next = L.track(s.next, 10), that = this, ahead = L.sectorAhead(s.next) || (s.you ? null : L.returnedAhead(s.next)), key = JSON.stringify([next, ahead]), row, used = false;
        if (box.dataset.key === key) return;
        box.dataset.key = key;
        clear(box);
        box.appendChild(el("p", ahead ? "as-ahead" : null, ahead || (s.you ? "Your deck, next card first" : "Their deck, next card first")));
        row = box.appendChild(el("div", "as-chips"));
        next.forEach(function (c) {
            if (c.used && !used) { used = true; row.appendChild(el("u", null, "")).title = "From here on the Used Pile: under the deck when the turn ends."; }
            var chip = row.appendChild(el("i", "as-chip as-chip-" + c.kind, c.kind === "returned" ? "" : c.text));
            if (c.blueprintId) { that.inspectable(chip, { blueprintId: c.blueprintId, title: c.title }, []); chip.addEventListener("click", function (e) { e.stopPropagation(); that.openCard({ blueprintId: c.blueprintId }, c.title, []); }); }
            else chip.title = c.kind === "unknown" ? "Nobody has seen this card yet." : c.kind === "returned" ? "Put back from hand, face down." : c.title;
        });
    };

    T.open = function () {
        var d = this.view && this.view.decision;
        return d && this.playingSeat && !this.view.finished && d.id !== this.answered && !this.playing && !this.queue.length ? d : null;
    };
    T.button = function (o, cls, label, detail) {
        var that = this, b = el("button", "as-btn " + (cls || ""));
        b.appendChild(el("span", "as-btn-label", label || o.label));
        if (o.cost) b.appendChild(el("span", "as-btn-cost", this.cost(o)));
        if (detail && o.detail) b.appendChild(el("span", "as-btn-detail", o.detail));
        else if (o.detail) b.title = o.detail;
        b.addEventListener("click", function (e) { e.stopPropagation(); that.decide(o); });
        return b;
    };
    T.cost = function (o) { return typeof o.cost === "number" ? o.cost + " Force" : String(o.cost).replace(/^Use /, ""); };

    T.drawDesk = function () {
        var d = this.open(), key = [d && d.id, this.playing ? this.playing.id : 0, this.answered, this.view.finished, this.view.decision && this.view.decision.id].join(), places;
        if (this.deskKey === key) return;
        this.deskKey = key;
        places = L.sort(d);
        this.root.classList.toggle("as-asked", !!d);
        this.root.dataset.ask = d ? d.ask || "" : "";
        // the rules, once, when the bet is made
        if (this.helpDue && d && d.ask !== "bet") { this.helpDue = false; this.q(".as-help").hidden = false; }
        this.drawPhases(d, places);
        this.drawHand(places);
        this.drawBet(d);
        this.drawPrompt(d, places);
        this.drawActions(d, places);
        this.coachAsk(d);
    };
    /** The six phases, and where the turn is; a later one worth a stop can be gone to at once. */
    T.drawPhases = function (d, places) {
        var that = this, box = clear(this.q(".as-phases")), active = this.stood.sides.filter(function (s) { return s.seat === that.now.active; })[0];
        box.hidden = !active || this.view.finished;
        if (box.hidden) return;
        box.dataset.side = active.side;
        box.setAttribute("aria-label", (active.you ? "Your" : this.who(active) + "'s") + " turn");
        L.phases(this.now.phase, places.phase).forEach(function (p) {
            var item = box.appendChild(el("li", "as-phase as-phase-" + p.state)), inner = item.appendChild(el(p.option ? "button" : "span", null, p.name));
            if (p.state === "now") item.setAttribute("aria-current", "step");
            if (p.option) { inner.title = p.option.label; inner.addEventListener("click", function (e) { e.stopPropagation(); that.decide(p.option); }); }
        });
    };
    /** What a phase is for, in a line. */
    T.PHASE = {
        control: "Control phase. {terminal}: you may return cards from your hand to your Used Pile.",
        deploy: "Deploy phase. Deploy cards, or go on.",
        battle: "Battle phase. Fire your weapon once.",
        move: "Move phase. {ship} may fire once more.",
        draw: "Draw phase. Force you have left can become cards in hand."
    };
    T.status = function (d) {
        var v = this.view, me = v.sides[0];
        if (v.finished) return "";
        if (!this.playingSeat) return "You are watching.";
        if (d) return d.ask === "turn" ? (this.PHASE[v.phase] || "Your turn").replace("{terminal}", me.onTable.length ? me.onTable[0].title : "").replace("{ship}", me.shipName.replace(/^the /, "")) : d.ask === "activate" ? "Activate phase. How much Force do you activate?" : d.ask === "bet" ? "" : "Your choice";
        if (this.playing) return "";
        return this.people ? this.who(v.sides[1]) + " is choosing\u2026" : v.sides[1].pilot + " is thinking\u2026";
    };
    T.drawActions = function (d, places) {
        var that = this, box = clear(this.q(".as-actions")), status = this.q(".as-status");
        status.textContent = this.status(d);
        status.classList.toggle("as-yours", !!d && d.ask !== "bet");
        if (!d || places.prompt || d.ask === "bet") return;
        places.activate.slice().reverse().forEach(function (o, i) {
            var next = (that.stood.sides[0].next || [])[o.value], b = that.button(o, "as-activate" + (next && next.sector ? " as-rocky" : i === 0 ? " as-btn-main" : ""), o.value ? "Activate " + o.value : "Activate none");
            b.appendChild(el("span", "as-btn-detail", !next || next.used ? "no card left" : next.sector ? "then: " + next.title + "!" : next.destiny != null ? "then on top: " + number(next.destiny) : "then on top: ?"));
            box.appendChild(b);
        });
        places.fire.forEach(function (o, i) { box.appendChild(that.button(o, "as-fire" + (i === places.fire.length - 1 ? " as-btn-fire" : ""), o.value ? "Fire +" + o.value : null)); });
        places.ability.forEach(function (o) { box.appendChild(that.button(o, "as-ability", null, /slug/i.test(o.action))); });
        places.phase.slice(0, 1).forEach(function (o) { box.appendChild(that.button(o, "as-next" + (places.fire.length ? "" : " as-btn-main"))); });
        if (places.draw) box.appendChild(this.button(places.draw, "as-draw"));
        if (places.end) box.appendChild(this.button(places.end, "as-end as-btn-main"));
    };
    /** Something to answer in the middle of a turn. */
    T.drawPrompt = function (d, places) {
        var that = this, box = clear(this.q(".as-prompt")), row;
        box.hidden = !places.prompt;
        if (box.hidden) return;
        box.appendChild(el("h2", null, d.text));
        var body = box.appendChild(el("div", "as-prompt-body"));
        row = body.appendChild(el("div", "as-prompt-row"));
        d.options.forEach(function (o) {
            var b = el("button", "as-choice" + (o.kind === "pass" ? " as-choice-pass" : "")), words = el("span", "as-choice-words");
            if (o.card) { b.appendChild(that.face(o.card.blueprintId)); that.inspectable(b, o.card, o.detail ? [o.detail] : []); }
            words.appendChild(el("b", null, (d.ask === "swap" || d.ask === "before") && o.card && o.label.indexOf(o.card.title) < 0 ? o.card.title : o.label));
            if (d.ask === "before" && o.card && !/^Play$/.test(o.label) && o.label.indexOf("Use") !== 0) words.appendChild(el("span", null, o.label));
            if (o.cost) words.appendChild(el("span", "as-price", that.cost(o)));
            if (o.detail) words.appendChild(el("span", null, o.detail));
            b.appendChild(words);
            b.addEventListener("click", function (e) { e.stopPropagation(); that.decide(o); });
            // the way on stays beside what scrolls
            (o.kind === "pass" ? body : row).appendChild(b);
        });
    };
    T.drawHand = function (places) {
        var that = this, box = this.q(".as-hand"), at = box.scrollLeft;
        clear(box);
        (this.stood.sides[0].hand || []).forEach(function (c) {
            var options = places.prompt ? [] : places.cards[c.cardId] || [], node = box.appendChild(el("div", "as-card" + (L.canPlay(options) ? " as-can" : ""))), face = node.appendChild(el("button", "as-card-face")), foot = node.appendChild(el("div", "as-card-foot"));
            var lines = [c.text || "Here it is only a destiny number.", "Destiny " + number(c.destiny) + "."];
            node.dataset.card = c.cardId;
            face.appendChild(that.face(c.blueprintId));
            face.setAttribute("aria-label", c.title);
            that.inspectable(face, c, lines);
            face.addEventListener("click", function (e) { e.stopPropagation(); that.openCard(c, c.title, lines, options); });
            if (c.whyNot && !L.canPlay(options)) foot.appendChild(el("span", "as-card-why", c.whyNot));
            options.forEach(function (o) {
                var label = o.action === "return" ? "To Used Pile" : o.action === "self" ? "On you" : o.action === "other" ? "On them" : o.label;
                var b = foot.appendChild(el("button", "as-card-do" + (o.action === "return" ? " as-card-back" : ""), label + (o.cost ? " (" + o.cost + ")" : "")));
                b.title = o.detail || "";
                b.addEventListener("click", function (e) { e.stopPropagation(); that.decide(o); });
            });
        });
        box.scrollLeft = at;
    };

    // ---- the bet
    T.drawBet = function (d) {
        var that = this, box = clear(this.q(".as-bet")), bet = d && d.ask === "bet" ? d.bet || { min: 1, max: 100 } : null;
        box.hidden = !bet;
        this.submitBet = null;
        if (!bet) return;
        var amount = L.startBet(stored("gempLastBet.asteroids"), bet), pays = bet.pays != null ? bet.pays : (this.view.stakes || {}).pays;
        box.appendChild(el("h2", null, "What do you bet on yourself?"));
        if (bet.balance != null) box.appendChild(el("p", null, "You have " + credits(bet.balance) + "."));
        var quick = box.appendChild(el("div", "as-quick")), row = box.appendChild(el("div", "as-bet-row")), input = row.appendChild(el("input")), go = row.appendChild(el("button", "as-btn as-btn-main")), win = box.appendChild(el("p", "as-win"));
        input.type = "number";
        input.inputMode = "numeric";
        input.min = bet.min;
        input.max = bet.max;
        input.value = amount;
        input.setAttribute("aria-label", "Your bet, " + bet.min + " to " + bet.max);
        L.quickBets(bet).forEach(function (q) {
            var b = quick.appendChild(el("button", "as-btn as-btn-small", q.label));
            b.setAttribute("aria-label", credits(q.amount));
            b.addEventListener("click", function (e) { e.stopPropagation(); input.value = q.amount; show(); });
        });
        function show() {
            var n = L.validBet(input.value, bet);
            go.textContent = n === null ? "Bet" : "Bet " + n;
            go.disabled = n === null;
            win.textContent = n === null ? "Bet from " + bet.min + " to " + bet.max + "." : "Win and you get " + credits(L.wins(n, pays)) + ". Lose, and your bet is gone.";
        }
        function submit() {
            var n = L.validBet(input.value, bet);
            if (n === null) { input.focus(); return; }
            stored("gempLastBet.asteroids", String(n));
            that.answer(String(n));
        }
        input.addEventListener("input", show);
        input.addEventListener("keydown", function (e) { if (e.key === "Enter") { e.preventDefault(); e.stopPropagation(); submit(); } });
        go.addEventListener("click", function (e) { e.stopPropagation(); submit(); });
        this.submitBet = submit;
        show();
    };

    // ---- the end
    T.showFinish = function () {
        if (this.over) return;
        this.over = true;
        var v = this.view, won = v.sides.filter(function (s) { return s.seat === v.winner; })[0], box = clear(this.q(".as-finish")), stakes = v.stakes || {}, that = this, words, table, head, sums, links, again, hall;
        this.call("");
        this.middle(null);
        if (won) {
            box.dataset.side = won.side;
            var img = box.appendChild(el("img"));
            img.src = "images/asteroids/pilot-" + won.id + ".webp";
            img.alt = "";
        }
        words = box.appendChild(el("div"));
        words.appendChild(el("h2", null, !won ? "The game is over" : won.you ? "You win!" : this.who(won) + " wins"));
        if (v.left) words.appendChild(el("p", "as-finish-why", v.left + " left the game."));
        if (v.summary) words.appendChild(el("p", "as-finish-why", L.why(v.summary)));
        if (this.coaching) {
            this.showTip(null);
            this.q(".as-skip").hidden = true;
            stored("asteroidHelp", "seen");
            words.appendChild(el("p", "as-finish-lesson", AsteroidCoach.LAST));
        }
        table = words.appendChild(el("table"));
        head = table.appendChild(el("tr"));
        head.appendChild(el("td"));
        v.sides.forEach(function (s) { head.appendChild(el("th", null, s.pilot)).appendChild(el("span", "as-person", that.people && !s.you ? s.seat : "")); });
        sums = v.sides.map(function (s) { var x = L.summary(v.events, s.seat); x.hull = Math.max(0, s.hull); return x; });
        [["Hull left", "hull"], ["Damage by shots", "dealt"], ["Best weapon destiny", "best"], ["Damage from asteroids", "rockDamage"], ["Bites by the Space Slug", "bites"], ["Cards played", "cards"]].forEach(function (line) {
            if (line[1] === "bites" && !sums.some(function (s) { return s.bites; })) return;
            var tr = table.appendChild(el("tr"));
            tr.appendChild(el("td", null, line[0]));
            sums.forEach(function (s) { tr.appendChild(el("td", null, number(s[line[1]]))); });
        });
        if (v.reward && v.reward.credits)
            words.appendChild(el("p", "as-money", "+" + credits(v.reward.credits) + " on your account for finishing the tutorial."));
        if (!stakes.forFun && stakes.change && this.playingSeat)
            words.appendChild(el("p", "as-money", (stakes.change > 0 ? "You win " : "You lose ") + credits(Math.abs(stakes.change)) + "." + (stakes.balance != null ? " You have " + credits(stakes.balance) + "." : "")));
        links = words.appendChild(el("div", "as-finish-links"));
        var rematch = this.playingSeat && !this.people && !v.tutorial && !(window.Visitor && Visitor.guest());
        if (rematch) {
            var once = links.appendChild(el("button", "as-btn as-btn-main", "Play again"));
            once.addEventListener("click", function () { that.again(once); });
        }
        again = links.appendChild(el("a", "as-btn" + (rematch ? "" : " as-btn-main"), rematch ? "Change ships" : v.tutorial && this.playingSeat ? "Play a full game" : this.playingSeat ? "Play again" : "Start a game"));
        hall = links.appendChild(el("a", "as-btn", "Back to the Hall"));
        again.href = this.people && this.playingSeat ? ForTwo.again("asteroids", this.gameId) : "hall.html?asteroids=1";
        hall.href = "hall.html";
        if (window.Visitor) Visitor.ending(box, "asteroids");
        box.hidden = false;
        this.q(".as-help").hidden = true;
        box.tabIndex = -1;
        box.focus({ preventScroll: true });
    };
    /** The same two ships once more, in this tab. */
    T.again = function (button) {
        var v = this.view, seat = getUrlParam("participantId"), request = { ship: v.sides[0].id, opponent: v.sides[1].id, stakes: v.stakes && !v.stakes.forFun ? "credits" : "fun", isPrivate: v.private ? "true" : "false", tutorial: "false" };
        function hall() { GameTab.starting(false); window.location.href = "hall.html?asteroids=1"; }
        if (seat != null) request.participantId = seat;
        button.disabled = true;
        GameTab.starting(true);
        $.ajax({ type: "POST", url: GEMP_SERVER + "/asteroids/start", data: request, dataType: "json", timeout: 30000, error: hall, success: function (body) {
            if (!body || !body.gameId) { hall(); return; }
            GameTab.opening(body.gameId, seat);
            GameTab.starting(false);
            window.location.href = "asteroids.html?gameId=" + encodeURIComponent(body.gameId) + (seat != null ? "&participantId=" + encodeURIComponent(seat) : "");
        } });
    };
    T.fatal = function (text) {
        // The server closes a finished game while its end is still being played: the result is coming
        if (this.over || (this.view && this.view.finished)) return;
        this.over = true;
        this.root.classList.remove("as-loading");
        var box = clear(this.q(".as-finish")), words = box.appendChild(el("div")), hall = el("a", "as-btn as-btn-main", "Back to the Hall");
        words.appendChild(el("h2", null, text));
        hall.href = "hall.html";
        words.appendChild(hall);
        box.hidden = false;
        hall.focus();
    };

    // ---- chat, log, players, menu
    T.startChat = function () {
        var that = this;
        this.chatBox = new ChatBoxUI("Game" + this.gameId, $("#chatBox"), GEMP_SERVER, false, function (players) {
            var box = clear(that.q(".as-pane-players"));
            players.forEach(function (p) { box.appendChild(el("div", "as-player", p)); });
            that.q(".as-tab[data-tab='players']").textContent = "Players (" + players.length + ")";
        }, false, false, [], false);
        this.chatBox.chatUpdateInterval = 3000;
        this.chatBox.beginGameChat();
        var input = this.root.querySelector("#chatBox .chatTalk");
        if (input) { input.setAttribute("aria-label", "Write in the chat"); input.setAttribute("placeholder", "Write in the chat"); }
    };
    T.log = function (events) {
        var list = this.q(".as-pane-log"), that = this;
        events.forEach(function (e) {
            var text = that.words(e);
            if (text) list.appendChild(el("li", e.type === "turn" ? "as-log-turn" : /^(damage|destroyed|finish)$/.test(e.type) ? "as-log-result" : "", text));
        });
        list.scrollTop = list.scrollHeight;
    };
    T.panel = function (name, open) {
        var that = this;
        ["chat", "menu"].forEach(function (n) {
            var show = n === name && open;
            that.q(".as-" + n).hidden = !show;
            that.q(".as-tool-" + n).setAttribute("aria-expanded", show ? "true" : "false");
        });
        if (name === "chat" && open) {
            var log = this.q(".as-pane-log");
            log.scrollTop = log.scrollHeight;
        }
    };
    T.bindChrome = function () {
        var that = this, sound = this.sound, soundButton = this.q(".as-tool-sound"), volume = this.q(".as-volume");
        this.q(".as-tool-chat").innerHTML = ICON.chat;
        this.q(".as-tool-menu").innerHTML = ICON.menu;
        function showSound() {
            soundButton.innerHTML = sound.on() ? ICON.on : ICON.off;
            soundButton.setAttribute("aria-label", sound.on() ? "Turn the music off" : "Turn the music on");
            volume.value = sound.muted ? 0 : sound.volume;
        }
        function wake() { sound.wake(); }
        document.addEventListener("pointerdown", wake);
        document.addEventListener("pointerdown", function (e) { that.pressed = { x: e.clientX, y: e.clientY }; }, true);
        var size = this.q(".as-size");
        size.value = this.zoomSize();
        size.addEventListener("input", function () { stored("asteroidCardSize", size.value); });
        document.addEventListener("keydown", wake);
        soundButton.addEventListener("click", function () {
            sound.muted = sound.on();
            if (!sound.muted && !sound.volume) sound.volume = 35;
            sound.save();
            showSound();
        });
        volume.addEventListener("input", function () { sound.volume = Number(volume.value) || 0; sound.muted = false; sound.save(); showSound(); });
        showSound();
        this.q(".as-tool-chat").addEventListener("click", function () { that.panel("chat", that.q(".as-chat").hidden); });
        this.q(".as-tool-menu").addEventListener("click", function () { that.panel("menu", that.q(".as-menu").hidden); });
        this.q(".as-close").addEventListener("click", function () { that.panel("chat", false); that.q(".as-tool-chat").focus(); });
        var tabs = this.root.querySelectorAll(".as-tab");
        tabs.forEach(function (tab) {
            tab.addEventListener("click", function () {
                tabs.forEach(function (t) {
                    t.setAttribute("aria-selected", t === tab ? "true" : "false");
                    that.q(".as-pane-" + t.dataset.tab).hidden = t !== tab;
                });
                that.panel("chat", true);
            });
        });
        function helpSeen() { that.q(".as-help").hidden = true; stored("asteroidHelp", "seen"); }
        this.q(".as-tool-help").addEventListener("click", function () { var h = that.q(".as-help"); if (h.hidden) h.hidden = false; else helpSeen(); });
        this.q(".as-help-ok").addEventListener("click", helpSeen);
        this.q(".as-coach-next").addEventListener("click", function (e) { e.stopPropagation(); that.coachNext(); });
        this.q(".as-skip").addEventListener("click", function (e) { e.stopPropagation(); that.coachSkip(); });
        this.q(".as-leave").addEventListener("click", function () { that.leave(); });
        document.addEventListener("pointerdown", function (e) {
            var help = that.q(".as-help");
            if (!help.hidden && !help.contains(e.target) && !e.target.closest(".as-tool-help")) helpSeen();
        });
        this.root.addEventListener("click", function (e) {
            if (e.target.closest(".as-dialog") && !e.target.closest(".as-dialog-in")) { that.closeDialog(); return; }
            if (e.target.closest("button, a, input, .as-panel, .as-dialog, .as-finish, .as-bet, .as-prompt")) return;
            that.panel("", false);
            that.hurry();
        });
        document.addEventListener("keydown", function (e) { that.key(e); });
        document.addEventListener("visibilitychange", function () {
            sound.hush(document.hidden);
            if (document.hidden && that.view) { that.skipAll(); that.settle(); }
        });
    };
    T.key = function (e) {
        var on = document.activeElement, dialog = this.q(".as-dialog"), d;
        if (e.key === "Escape") {
            if (!dialog.hidden) this.closeDialog();
            else this.panel("", false);
            return;
        }
        if (e.repeat || e.ctrlKey || e.altKey || e.metaKey || !dialog.hidden || !this.view) return;
        if (on && /^(INPUT|TEXTAREA|SELECT)$/.test(on.tagName)) return;
        if ((e.key !== " " && e.key !== "Enter") || (on && on !== document.body && document.contains(on) && /^(BUTTON|A)$/.test(on.tagName) && !on.classList.contains("as-onward"))) return;
        d = this.open();
        e.preventDefault();
        if (this.coaching && this.tip && this.tip.next) this.coachNext();
        else if (this.playing) this.hurry();
        else if (d && d.ask === "bet" && this.submitBet) this.submitBet();
    };
    T.leave = function () {
        var that = this, v = this.view, bet = v && v.stakes && !v.stakes.forFun && v.stakes.bet;
        if (!this.playingSeat || !v || v.finished) { window.location.href = window.Visitor ? Visitor.hall() : "hall.html"; return; }
        this.panel("", false);
        var side = this.openCard(null, "Leave the game?", [(this.people ? this.who(v.sides[1]) : v.sides[1].name) + " wins if you leave now" + (bet ? ", and you lose your bet of " + credits(bet) + "." : ".")]), go = el("button", "as-btn as-btn-danger", "Leave the game");
        side.lastChild.textContent = "Stay";
        go.addEventListener("click", function () {
            go.disabled = true;
            that.over = true;
            var hall = function () { window.location.href = window.Visitor ? Visitor.hall() : "hall.html"; };
            that.comm.concede({ "0": hall, "403": hall, "404": hall, "410": hall }, hall);
            setTimeout(hall, 4000);
        });
        side.insertBefore(go, side.lastChild);
    };

    return AsteroidPage;
})();

$(document).ready(function () {
    window.asteroidPage = new AsteroidPage();
    window.asteroidPage.start();
});
