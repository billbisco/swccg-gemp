// The page of Never Tell Me The Odds. A game is a GEMP game: this page keeps the normal game connection (decisions,
// spectators, chat) and draws the game from /odds/view, which says what this viewer may see and everything that has
// happened. The table is drawn as it stands; what happened is played one event after the other over it, and a click or
// Space goes on to the next. Without a game in the address the page offers to start one.
var OddsPage = (function () {
    var L = OddsLogic, B = AsteroidLogic;
    var ICON = {
        chat: "<svg viewBox='0 0 24 24' aria-hidden='true'><path d='M4 5h16v11H10l-5 4v-4H4z'/></svg>",
        menu: "<svg viewBox='0 0 24 24' aria-hidden='true'><path d='M4 7h16M4 12h16M4 17h16'/></svg>",
        on: "<svg viewBox='0 0 24 24' aria-hidden='true'><path d='M4 9h4l5-4v14l-5-4H4z M16 9a4 4 0 0 1 0 6M18.5 6.5a7.5 7.5 0 0 1 0 11'/></svg>",
        off: "<svg viewBox='0 0 24 24' aria-hidden='true'><path d='M4 9h4l5-4v14l-5-4H4z M16.5 9.5l5 5M21.5 9.5l-5 5'/></svg>"
    };
    var PHASES = [["activate", "Activate"], ["control", "Control"], ["deploy", "Deploy"], ["move", "Move"], ["draw", "Draw"]];
    var THREEPIO = "1_5";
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
    function still() { return window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches; }

    function OddsPage() {
        this.gameId = getUrlParam("gameId");
        this.comm = new GempSwccgCommunication(GEMP_SERVER, function () { });
        this.root = document.getElementById("odds");
        this.view = null;           // the newest view
        this.now = null;            // what the events say meanwhile: Life Force, Force, totals
        this.lastEvent = null;      // id of the newest event played or queued; null before the first view
        this.queue = [];
        this.playing = null;
        this.answered = null;
        this.tips = {};             // the tips of the tutorial that have been shown
        this.sound = new SenateMusic("audio/senate/intrigue.mp3");
    }
    var T = OddsPage.prototype;

    T.q = function (sel) { return this.root.querySelector(sel); };
    T.me = function () { return this.view.sides[0]; };
    T.them = function () { return this.view.sides[1]; };
    T.sideOf = function (seat) { return this.view.sides.filter(function (s) { return s.seat === seat; })[0]; };

    T.start = function () {
        var that = this;
        this.bindChrome();
        if (!this.gameId) { this.setup(); return; }
        this.q(".od-board").hidden = false;
        this.q(".od-desk").hidden = false;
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

    // ---- before a game: choose a side
    T.setup = function () {
        var that = this, box = this.q(".od-setup"), choice = stored("oddsSide") === "dark" ? "dark" : "light";
        this.root.classList.remove("od-loading");
        this.root.classList.add("od-choosing");
        box.hidden = false;
        if (stored("oddsStakes") === "fun") box.querySelector("input[value='fun']").checked = true;
        function say(text) { box.querySelector(".od-setup-error").textContent = text || ""; }
        function begin(tutorial) {
            var stakes = box.querySelector("input[name='od-stakes']:checked").value, data;
            stored("oddsSide", choice);
            stored("oddsStakes", stakes);
            data = { side: choice, stakes: tutorial ? "fun" : stakes, isPrivate: box.querySelector(".od-private").checked, tutorial: !!tutorial };
            if (getUrlParam("participantId")) data.participantId = getUrlParam("participantId");
            say("");
            $.ajax({ type: "POST", url: GEMP_SERVER + "/odds/start", data: data, dataType: "json", timeout: 30000,
                success: function (body) {
                    if (body && body.gameId) window.location.href = "odds.html?gameId=" + encodeURIComponent(body.gameId);
                    else say(body && body.error || "The game could not be started.");
                },
                error: function () { say("The game could not be started. Try again in a moment."); } });
        }
        box.querySelector(".od-start").addEventListener("click", function () { begin(false); });
        box.querySelector(".od-start-tutorial").addEventListener("click", function () { begin(true); });
        // a visitor gets a guest seat first, so that Play works for somebody who is not signed in
        (window.Visitor ? Visitor.visit : function (done) { done(null); })(function () {
        $.ajax({ type: "GET", url: GEMP_SERVER + "/odds/setup", dataType: "json", timeout: 20000, cache: false,
            success: function (body) {
                var sides = box.querySelector(".od-setup-sides"), deck = box.querySelector(".od-setup-deck");
                function show() {
                    var side = body.sides.filter(function (s) { return s.id === choice; })[0];
                    sides.querySelectorAll("button").forEach(function (b) { b.setAttribute("aria-pressed", b.dataset.id === choice ? "true" : "false"); });
                    clear(deck).appendChild(el("h3", null, "The deck of " + side.name + ": 30 cards"));
                    var list = deck.appendChild(el("div", "od-deck"));
                    side.deck.forEach(function (c) {
                        var lines = [c.text, "Destiny " + B.number(c.destiny) + "."], b = list.appendChild(that.small(c, lines));
                        b.appendChild(el("i", "od-count", "\u00d7" + c.count));
                    });
                }
                body.sides.forEach(function (s) {
                    var b = sides.appendChild(el("button", "od-setup-side"));
                    b.dataset.id = s.id;
                    b.dataset.side = s.side;
                    // the side's own leader: the card whose name the side carries (Tarkin, not the first card of his deck)
                    b.appendChild(that.face((s.deck.filter(function (c) { return c.title && c.title.replace(/^[^A-Za-z]+/, "") === s.name; })[0] || s.deck[0]).blueprintId));
                    b.appendChild(el("b", null, s.side === "LIGHT" ? "Light Side" : "Dark Side"));
                    b.appendChild(el("span", null, s.name + (s.side === "LIGHT" ? ": Luke Skywalker, Artoo, 8D8 and Timer Mines" : ": Emperor Palpatine, Tech Mo'r, Program Trap and Timer Mines")));
                    b.addEventListener("click", function () { choice = s.id; show(); });
                });
                if (!body.credits) {
                    // nothing to bet: for fun, and the other choice is closed
                    box.querySelector("input[value='fun']").checked = true;
                    box.querySelector("input[value='credits']").disabled = true;
                }
                if (body.tutorialPays)
                    box.querySelector(".od-start-tutorial").textContent = "Play the tutorial (pays " + credits(body.tutorialPays) + ")";
                box.querySelector(".od-setup-credits").textContent = body.credits ? "You have " + credits(body.credits) + ". A win pays " + B.number(body.pays) + " for each credit you bet." : "For fun needs no credits.";
                show();
                box.querySelector(".od-setup-friend").hidden = false;
            },
            error: function () { say("The server could not be reached. Try again in a moment."); } });
        });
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
            url: GEMP_SERVER + "/odds/view/" + encodeURIComponent(this.gameId),
            cache: false,
            timeout: 20000,
            data: { participantId: getUrlParam("participantId") },
            dataType: "json",
            success: function (view) {
                that.refreshing = false;
                if (that.lost) { that.lost = false; that.call("Back at the table."); }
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
    T.decide = function (option) { this.picked = null; this.answer(String(option.index)); };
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
            var opening = view.turn <= 1 && !document.hidden && news.length < 12;
            this.now = L.standing(view);
            this.queue = opening ? news : [];
            this.dress();
            this.root.classList.remove("od-loading");
        } else
            this.queue = this.queue.concat(news);
        this.log(news);
        this.lastEvent = Math.max(L.newestId(view.events), this.lastEvent || 0);
        if (document.hidden) this.skipAll();
        this.drawAll();
        this.next();
    };
    /** The next event, or, when there are none left, what stands and the question to answer. */
    T.next = function () {
        var that = this, e, time;
        if (this.playing) return;
        e = this.queue.shift();
        if (!e) { this.settle(); return; }
        L.apply(this.now, e);
        time = L.time(e);
        if (!time) { this.next(); return; }
        this.playing = e;
        try { this.show(e); } catch (x) { if (window.console) console.warn(x); }
        this.drawScores();
        this.drawDesk();
        clearTimeout(this.timer);
        // a tip about what has just happened stays until the player goes on
        if (this.coachEvent(e)) return;
        this.timer = setTimeout(function () { that.playing = null; that.next(); }, time);
    };
    T.settle = function () {
        if (!this.view) return;
        this.now = L.standing(this.view);
        this.showCard(null);
        if (!this.lost) this.call("");
        this.drawAll();
        if (this.view.finished) this.showFinish();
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
        this.queue.forEach(function (e) { L.apply(that.now, e); });
        this.queue = [];
    };
    T.replay = function (node, cls) { node.classList.remove(cls); void node.offsetWidth; node.classList.add(cls); };

    // ---- how each event looks: a line of words, and a card over the table for those that have one
    T.call = function (text) { this.q(".od-call").textContent = text || ""; };
    /** A card over the table. @param more {over, lines, stamp, side} */
    T.showCard = function (card, more) {
        var box = clear(this.q(".od-show"));
        more = more || {};
        clearInterval(this.counting);
        clearTimeout(this.flying);
        box.className = "od-show" + (card || more.panel ? " od-has" : "") + (more.bad ? " od-bad" : "") + (more.pop ? " od-pop" : "") + (more.boom ? " od-boom" : "");
        delete box.dataset.side;
        if (!card && !more.panel) return;
        if (more.side) box.dataset.side = more.side;
        if (more.over) box.appendChild(el("h2", null, more.over));
        if (card) box.appendChild(this.face(card.blueprintId, true));
        if (more.panel) box.appendChild(more.panel);
        (more.lines || []).forEach(function (line) { box.appendChild(el("p", null, line)); });
        if (more.stamp) box.appendChild(el("b", "od-stamp", more.stamp));
        if (!still()) this.replay(box, "od-pops");
    };
    T.show = function (e) {
        var handler = this["on_" + e.type], side = e.seat ? this.sideOf(e.seat) : null;
        this.call(e.text || "");
        if (handler) handler.call(this, e, side);
        else if (e.card) this.showCard(e.card, { side: side && side.side });
        else this.showCard(null);
    };
    T.on_turn = function (e, side) { this.showCard(null); this.call(side.you ? "Your turn" : e.text); };
    T.on_destiny = function (e, side) {
        var what = { weapon: "Weapon destiny", grenade: "Concussion Grenade", wilderness: "Destiny", transport: "Destiny: the Force it costs" }[e.what] || "Destiny";
        this.showCard(e.card, { over: what, stamp: String(e.value), side: side.side });
    };
    T.on_lose = function (e, side) { this.showCard(e.card, { over: (side.you ? "You lose" : side.name + " loses") + " 1 Force", side: side.side, bad: side.you }); };
    /**
     * The insert comes up. In order: the card on top of the deck; each side's numbers, one after the other; the totals,
     * counted up; what the lower one loses.
     */
    T.on_insert = function (e, side) {
        var that = this, panel = el("div", "od-sum"), seats = [this.me().seat, this.them().seat], loser = e.loser ? this.sideOf(e.loser) : null, step = 0, totals = [];
        seats.forEach(function (seat) {
            var s = that.sideOf(seat), col = panel.appendChild(el("div", "od-sum-side")), cards = col.appendChild(el("div", "od-sum-cards")), total;
            col.dataset.side = s.side;
            col.insertBefore(el("h3", null, s.you ? "You" : s.name), cards);
            ((e.counted || {})[seat] || []).forEach(function (c) {
                var f = cards.appendChild(that.face(c.blueprintId));
                f.appendChild(el("i", "od-number", String(c.number)));
                f.style.setProperty("--step", step++);
            });
            if (!((e.counted || {})[seat] || []).length) cards.appendChild(el("p", null, "Nobody on table")).style.setProperty("--step", step++);
            total = col.appendChild(el("b", "od-sum-total" + (e.loser === seat ? " od-lower" : ""), still() ? String((e.totals || {})[seat]) : "0"));
            totals.push({ node: total, value: (e.totals || {})[seat] || 0, after: step });
        });
        this.showCard(e.card, { over: "The insert is on top of " + (side.you ? "your" : side.name + "'s") + " deck!", panel: panel, side: side.side, bad: loser && loser.you, pop: true,
            stamp: !loser ? "A tie: nobody loses Force" : (loser.you ? "You lose " : loser.name + " loses ") + e.amount + " Force" });
        var box = this.q(".od-show");
        box.style.setProperty("--steps", step);
        if (still()) return;
        this.replay(this.q(".od-board"), "od-quakes");
        // each total counts up once its numbers are on the table
        clearInterval(this.counting);
        var began = Date.now();
        this.counting = setInterval(function () {
            var t = Date.now() - began, done = true;
            totals.forEach(function (x) {
                var from = 1300 + x.after * 380, part = Math.max(0, Math.min(1, (t - from) / 700));
                x.node.textContent = String(Math.round(x.value * part));
                x.node.classList.toggle("od-counted", part >= 1);
                done = done && part >= 1;
            });
            if (done) {
                clearInterval(that.counting);
                box.classList.add("od-verdict-in");
                if (loser && e.amount) that.replay(that.q(".od-board"), "od-quakes");
            }
        }, 40);
    };
    T.on_explode = function (e, side) {
        this.showCard(e.card, { over: e.mine ? "Timer Mine" : "Program Trap", stamp: e.mine ? "Destiny " + e.number + ": it explodes!" : "It explodes!", side: side.side, boom: true });
        if (!still()) this.replay(this.q(".od-board"), "od-quakes");
    };
    /** The insert goes into a deck: the card is held up, flies to that deck, and the deck is shuffled. */
    T.on_insertIn = function (e, side) {
        var that = this, into = this.sideOf(e.into || this.view.sides.filter(function (s) { return s.seat !== e.seat; })[0].seat), index = this.view.sides.indexOf(into);
        this.showCard(e.card, { over: (side.you ? "You insert it in their deck" : side.name + " inserts it in " + (into.you ? "your" : into.name + "'s") + " deck"), side: side.side, bad: into.you,
            stamp: e.places ? "Shuffled: 1 in " + e.places + " for each card" : "Shuffled" });
        if (still()) return;
        var box = this.q(".od-show"), face = box.querySelector(".od-face"), deck = this.q(".od-score-" + index + " .od-deck-count");
        if (!face || !deck || !face.animate) return;
        clearTimeout(this.flying);
        this.flying = setTimeout(function () {
            var a = face.getBoundingClientRect(), b = deck.getBoundingClientRect();
            if (!a.width || !b.width) return;
            var dx = b.left + b.width / 2 - (a.left + a.width / 2), dy = b.top + b.height / 2 - (a.top + a.height / 2), scale = Math.max(0.08, b.height / a.height);
            box.classList.add("od-flying");
            face.animate([{ transform: "none", opacity: 1 }, { transform: "translate(" + dx * 0.35 + "px," + dy * 0.35 + "px) scale(1.06) rotate(-8deg)", opacity: 1, offset: 0.3 },
                { transform: "translate(" + dx + "px," + dy + "px) scale(" + scale + ") rotate(540deg)", opacity: 0.2 }], { duration: 900, easing: "cubic-bezier(.5,0,.7,.4)", fill: "forwards" });
            setTimeout(function () { that.replay(deck, "od-shuffles"); deck.classList.add("od-armed"); }, 860);
        }, 1150);
    };
    T.on_hit = function (e) { this.showCard(null, { panel: el("p", "od-verdict od-verdict-hit", e.total + " is over " + e.against + ": hit") }); this.shake(e.target); };
    T.on_missed = function (e) { this.showCard(null, { panel: el("p", "od-verdict", e.total != null ? e.total + " is not over " + e.against + ": a miss" : "A miss") }); };
    T.on_characterLost = function (e, side) { this.showCard(e.card, { over: side.you ? "You lose a character" : "They lose a character", stamp: "Lost", side: side.side, bad: side.you }); };
    T.on_missing = function (e, side) { this.showCard(e.card, { over: "Lost in the wilderness", stamp: "Missing", side: side.side, bad: side.you }); };
    T.shake = function (cardId) {
        var node = cardId && this.root.querySelector(".od-piece[data-card='" + cardId + "']");
        if (node && !still()) this.replay(node, "od-shakes");
    };

    // ---- cards
    T.face = function (blueprintId, large) {
        var box = el("div", "od-face"), img = el("img"), url = blueprintId ? Card.getImageUrl(blueprintId) : null;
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
    };
    T.zoomSize = function () { var n = parseInt(stored("oddsCardSize"), 10); return isNaN(n) ? 100 : Math.max(0, Math.min(100, n)); };
    T.zoom = function (card, node, lines) {
        var box = clear(this.q(".od-zoom")), size = this.zoomSize(), wide = window.innerWidth, high = window.innerHeight, words, ratio = 745 / 1039;
        clearTimeout(this.zoomTimer);
        this.zoomTimer = 0;
        this.zoomed = null;
        box.hidden = true;
        if (!card || !document.contains(node) || !size) return;
        this.zoomed = node;
        box.hidden = false;
        var face = box.appendChild(this.face(card.blueprintId, true));
        words = box.appendChild(el("div", "od-zoom-words"));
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
        box.classList.toggle("od-zoom-left", place.left < spot.left);
    };
    /** A card large, with what it does and what may be done with it now. */
    T.openCard = function (card, title, lines, options) {
        var that = this, box = clear(this.q(".od-dialog")), inner = box.appendChild(el("div", "od-dialog-in")), side = el("div", "od-dialog-side"), close = el("button", "od-btn", "Close");
        this.zoom(null);
        this.focusBack = document.activeElement;
        if (card) inner.appendChild(this.face(card.blueprintId, true));
        inner.appendChild(side);
        side.appendChild(el("h2", null, title));
        lines.forEach(function (line) { if (line) side.appendChild(el("p", null, line)); });
        (options || []).forEach(function (o) { side.appendChild(that.button(o, "od-btn-main", null, true)); });
        close.addEventListener("click", function () { that.closeDialog(); });
        side.appendChild(close);
        box.setAttribute("aria-label", title);
        box.hidden = false;
        // a tip of the tutorial steps aside while a card is read
        this.root.classList.add("od-reading");
        side.querySelector("button").focus({ preventScroll: true });
        return side;
    };
    T.closeDialog = function () {
        var box = this.q(".od-dialog");
        if (box.hidden) return;
        box.hidden = true;
        clear(box);
        this.root.classList.remove("od-reading");
        if (this.focusBack && document.contains(this.focusBack)) this.focusBack.focus();
    };
    /** A small card: hover shows it large, a click opens it. */
    T.small = function (card, lines) {
        var that = this, b = el("button", "od-small");
        b.appendChild(this.face(card.blueprintId));
        b.setAttribute("aria-label", card.title);
        this.inspectable(b, card, lines);
        b.addEventListener("click", function (e) { e.stopPropagation(); that.openCard(card, card.title, lines); });
        return b;
    };

    // ---- the tutorial
    T.coachNow = function () { return { me: this.me(), them: this.them() }; };
    T.coachEvent = function (e) {
        var tip = this.coaching && !document.hidden ? OddsCoach.forEvent(e, this.coachNow(), this.tips) : null;
        if (tip) this.tips[tip.id] = true;
        this.showTip(tip);
        return !!tip;
    };
    T.coachAsk = function (d) {
        if (!this.coaching) return;
        if (d) this.showTip(OddsCoach.forAsk(d, this.coachNow(), this.tips));
        else if (!this.playing) this.showTip(null);
    };
    T.showTip = function (tip) {
        var box = this.q(".od-coach"), that = this;
        if (!this.coaching || this.view.finished) tip = null;
        clearInterval(this.pointing);
        this.root.classList.toggle("od-coached", !!tip);
        box.hidden = !tip;
        this.q(".od-dim").toggleAttribute("hidden", !tip); // an svg has no property for it
        this.q(".od-arrow").hidden = true;
        this.tip = tip;
        if (!tip) return;
        box.querySelector("h2").textContent = tip.title;
        box.querySelector("p").textContent = tip.text;
        box.querySelector(".od-coach-next").hidden = !tip.next;
        this.replay(box, "od-coach-new");
        this.pointed = null;
        var lit = tip.at && this.root.querySelector(tip.at[0]);
        if (lit && lit.closest(".od-hand, .od-actions, .od-prompt")) lit.scrollIntoView({ block: "nearest", inline: "nearest" });
        this.point();
        // what it points at may move: pictures load, a card is held up, the window changes
        this.pointing = setInterval(function () { that.point(); }, 200);
    };
    T.point = function () {
        var that = this, tip = this.tip, box = this.q(".od-coach"), arrow = this.q(".od-arrow"), all = [];
        if (!tip) return;
        (tip.at || []).forEach(function (sel) {
            that.root.querySelectorAll(sel).forEach(function (n) {
                var r = n.getBoundingClientRect();
                if (r.width && r.height && r.right > 0 && r.left < window.innerWidth) all.push({ left: Math.max(4, r.left - 5), top: Math.max(4, r.top - 5), right: Math.min(window.innerWidth - 4, r.right + 5), bottom: Math.min(window.innerHeight - 4, r.bottom + 5) });
            });
        });
        var key = JSON.stringify([all, window.innerWidth, window.innerHeight, box.offsetWidth, box.offsetHeight]);
        if (key === this.pointed) return;
        this.pointed = key;
        var ns = "http://www.w3.org/2000/svg", svg = this.q(".od-dim"), mask;
        clear(svg);
        function shape(to, name, at) { var n = to.appendChild(document.createElementNS(ns, name)); Object.keys(at).forEach(function (k) { n.setAttribute(k, at[k]); }); return n; }
        function hole(r, more) { return Object.assign({ x: r.left, y: r.top, width: r.right - r.left, height: r.bottom - r.top, rx: 6 }, more); }
        // a mask, not a path with holes: two holes may overlap
        mask = shape(svg, "mask", { id: "od-holes" });
        shape(mask, "rect", { width: "100%", height: "100%", fill: "#fff" });
        all.forEach(function (r) { shape(mask, "rect", hole(r, { fill: "#000" })); });
        shape(svg, "rect", { "class": "od-dark", width: "100%", height: "100%", mask: "url(#od-holes)" });
        all.forEach(function (r) { shape(svg, "rect", hole(r, { "class": "od-lit" })); });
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
        stored("oddsTutorialSkipped", this.gameId);
        this.showTip(null);
        this.q(".od-skip").hidden = true;
        this.root.classList.remove("od-tutored");
        if (this.playing) this.hurry();
        this.deskKey = null;
        this.drawDesk();
        this.call("Tutorial skipped. You can start it again from the page where you choose your side.");
    };

    // ---- what stands
    T.dress = function () {
        var that = this, v = this.view;
        this.playingSeat = v.role === "player";
        this.people = ForTwo.people(v.sides);
        this.root.classList.toggle("od-people", this.people);
        if (this.people && this.playingSeat) {
            ForTwo.chat(this.root, "od", v.sides[1].seat, function () { that.panel("chat", true); });
            ForTwo.clock(function () { return that.view; }, v.sides[1].seat);
        }
        document.title = "Never Tell Me The Odds: " + v.sides.map(function (s) { return s.name; }).join(" against ");
        this.coaching = v.tutorial && this.playingSeat && !v.finished && stored("oddsTutorialSkipped") !== this.gameId;
        this.q(".od-skip").hidden = !this.coaching;
        this.root.classList.toggle("od-tutored", !!this.coaching);
        this.root.dataset.side = v.sides[0].side;
        if (!this.coaching && this.playingSeat && !v.finished && stored("oddsHelp") !== "seen") this.helpDue = true;
    };
    T.drawAll = function () {
        if (!this.view || !this.now) return;
        this.drawPhase();
        this.drawScores();
        this.drawSites();
        this.drawDesk();
        if (this.zoomed && !document.contains(this.zoomed)) this.zoom(null);
    };
    T.drawPhase = function () {
        var v = this.view, box = clear(this.q(".od-phase")), mine = v.active === this.me().seat && this.playingSeat;
        if (v.finished || !v.turn) return;
        box.appendChild(el("b", null, "Turn " + Math.ceil(v.turn / 2)));
        box.appendChild(el("span", "od-whose", mine ? "Your turn" : this.sideOf(v.active).name + "'s turn"));
        PHASES.forEach(function (p) { box.appendChild(el("i", v.phase === p[0] ? "od-on" : null, p[1])); });
    };
    /** Life Force, Force and hand of both players, and between them what an insert would do now. */
    T.drawScores = function () {
        var that = this, v = this.view, now = this.now, me = this.me(), them = this.them();
        v.sides.forEach(function (s, i) {
            var box = that.q(".od-score-" + i), key = JSON.stringify([now.life[s.seat], now.force[s.seat], s.handCount, s.reserve, s.used, s.lost, s.plan, s.ticking, s.places, now.active === s.seat]);
            if (box.dataset.key === key) return;
            box.dataset.key = key;
            clear(box);
            box.dataset.side = s.side;
            box.classList.toggle("od-active", now.active === s.seat);
            var who = box.appendChild(el("div", "od-who"));
            who.appendChild(el("b", null, s.you ? "You" : s.name)).title = s.you ? "" : s.name;
            who.appendChild(el("span", null, (s.side === "LIGHT" ? "Light Side" : "Dark Side") + (s.you && !that.people ? " \u00b7 " + s.name : "")));
            function stat(name, value, cls, title) { var p = box.appendChild(el("p", "od-stat " + (cls || ""))); p.appendChild(el("b", null, String(value))); p.appendChild(el("span", null, name)); if (title) p.title = title; }
            stat("Life Force", now.life[s.seat], "od-life", "Reserve Deck, Force Pile and Used Pile together. At 0 the game is lost.");
            stat("Force", now.force[s.seat], "od-force", "The Force Pile: what can be used this turn.");
            stat("Deck", s.reserve, "od-deck-count" + (s.places ? " od-armed" : ""), "Cards in the Reserve Deck." + (s.places ? " An insert is in it: 1 in " + s.places + " for each card off the top." : ""));
            stat("Hand", s.handCount, "od-hand-count", "Cards in hand. They are not Life Force.");
            if (s.plan) box.appendChild(that.small(s.plan, ["Every Force drain, by either player, first costs 3 Force."]));
        });
        var odds = this.q(".od-odds"), mine = now.totals[me.seat], theirs = now.totals[them.seat], warn = L.fuse(me.places);
        var key2 = JSON.stringify([mine, theirs, me.places, them.places, me.ticking, them.ticking, this.playingSeat]);
        if (odds.dataset.key === key2) return;
        odds.dataset.key = key2;
        clear(odds);
        var line = odds.appendChild(el("p", "od-odds-line" + (this.playingSeat && mine < theirs ? " od-behind" : this.playingSeat && mine > theirs ? " od-ahead" : "")));
        line.appendChild(el("span", null, "If an insert came up now"));
        line.appendChild(el("b", null, this.playingSeat ? L.oddsLine(mine, theirs) : L.oddsLineOf({ name: me.name, total: mine }, { name: them.name, total: theirs })));
        if (this.playingSeat) {
            var w = odds.appendChild(el("p", "od-warning od-fuse-mine od-warning-" + warn.level)), face = w.appendChild(this.face(THREEPIO));
            face.title = "C-3PO";
            w.appendChild(el("span", null, warn.text));
            odds.appendChild(el("p", "od-theirs" + (them.places ? " od-theirs-in" : ""), them.places ? "Your insert is in their deck: 1 in " + them.places + " for each card." : "No insert of yours is in their deck."));
        } else
            odds.appendChild(el("p", "od-theirs", (me.places ? "An insert is in " + me.name + "'s deck: 1 in " + me.places + ". " : "") + (them.places ? "An insert is in " + them.name + "'s deck: 1 in " + them.places + "." : "")));
    };
    /** The three sites, each with their characters above and yours below. */
    T.drawSites = function () {
        var that = this, v = this.view, box = this.q(".od-sites"), d = this.open(), places = L.sort(d), key = JSON.stringify([v.sites, v.sides.map(function (s) { return s.pieces; }), d && d.id, this.answered, this.picked]);
        if (this.sitesKey === key) return;
        this.sitesKey = key;
        clear(box);
        // a card in hand that has been picked: the sites and characters it may go to
        var placing = this.picked && d ? L.placing(places.cards[this.picked]) : null;
        if (this.picked && !placing) this.picked = null;
        // while a card is on its way to a place, a tip of the tutorial steps aside
        this.root.classList.toggle("od-placing", !!placing);
        v.sites.forEach(function (site, i) {
            var col = box.appendChild(el("section", "od-site")), head, me = that.me(), words;
            col.dataset.site = i;
            col.appendChild(that.row(that.them(), i, {}, placing));
            head = col.appendChild(el("div", "od-site-head"));
            head.appendChild(that.small(site.card, ["Light Side: " + site.light + " Force icon" + (site.light === 1 ? "" : "s") + ". Dark Side: " + site.dark + ".",
                "A Force drain here makes the other player lose Force for each of their icons."]));
            words = head.appendChild(el("div"));
            words.appendChild(el("b", null, site.name));
            words.appendChild(el("span", "od-hold" + (site.controls ? site.controls === me.seat ? " od-hold-you" : " od-hold-them" : ""),
                !site.controls ? "Nobody can Force drain here" : (site.controls === me.seat && that.playingSeat ? "You drain " : that.people && that.playingSeat ? "They drain " : that.sideOf(site.controls).name + " drains ") + site.drain + " here"));
            places.sites.filter(function (o) { return o.site === i && o.action === "drain"; }).forEach(function (o) { words.appendChild(that.button(o, "od-site-do od-btn-main", "Force drain: " + o.value)); });
            (site.mines || []).forEach(function (m) {
                var yours = m.owner === me.seat && that.playingSeat, chip = head.appendChild(el("span", "od-mine" + (yours ? " od-mine-yours" : " od-mine-theirs"), yours ? "Your Timer Mine" : that.people && that.playingSeat ? "Their Timer Mine" : that.sideOf(m.owner).name + "'s Timer Mine"));
                chip.title = "It explodes at the beginning of " + (yours ? "your" : "their") + " next turn: destiny is drawn, and that many characters of " + (yours ? "theirs" : (that.playingSeat ? "yours" : "the other side")) + " here are lost.";
            });
            places.defuse.filter(function (o) { return o.site === i; }).forEach(function (o) { words.appendChild(that.button(o, "od-site-do od-defuse", "Defuse the mine")); });
            var mine = col.appendChild(that.row(me, i, places.pieces, placing));
            if (placing && placing.sites[i]) {
                var o = placing.sites[i], drop = el("button", "od-drop");
                drop.appendChild(el("b", null, /Timer Mine/.test(o.card.title) ? "Lay it here" : "Deploy here"));
                if (o.cost) drop.appendChild(el("span", null, o.cost + " Force"));
                drop.addEventListener("click", function (e) { e.stopPropagation(); that.picked = null; that.decide(o); });
                mine.appendChild(drop);
                col.classList.add("od-site-open");
            }
        });
    };
    T.row = function (side, site, options, placing) {
        var that = this, row = el("div", "od-row od-row-" + (side === this.me() ? "mine" : "theirs"));
        row.dataset.side = side.side;
        side.pieces.filter(function (p) { return p.site === site; }).forEach(function (p) {
            var mine = options[p.cardId] || [], b = row.appendChild(el("button", "od-piece" + (p.counts ? " od-counts" : "") + (p.missing ? " od-missing" : "") + (mine.length ? " od-can" : "") + (p.droid ? " od-droid" : "")));
            var lines = [p.text, p.counts ? "Its number counts for an insert now: one of the three lowest." : p.missing ? "Missing: no presence, and its number does not count." : "Its number does not count now: three lower ones do.",
                p.weapon ? "Carries " + p.weapon.title + "." : null, p.trap ? "Program Trap is on it." : null];
            b.dataset.card = p.cardId;
            b.appendChild(that.face(p.blueprintId));
            b.appendChild(el("i", "od-number", String(p.number))).title = "Destiny number " + p.number;
            b.appendChild(el("span", "od-line", L.pieceLine(p)));
            if (p.weapon) b.appendChild(el("u", "od-carry", /Grenade/.test(p.weapon.title) ? "Grenade" : /A280/.test(p.weapon.title) ? "A280" : "Rifle")).title = p.weapon.title;
            if (p.trap) b.appendChild(el("u", "od-carry od-trap", "Trap")).title = "Program Trap";
            b.setAttribute("aria-label", p.title + ", destiny number " + p.number + (p.missing ? ", missing" : ""));
            that.inspectable(b, p, lines);
            var goes = placing && placing.pieces[p.cardId];
            if (goes) {
                b.classList.add("od-target");
                b.appendChild(el("span", "od-target-word", "Put it here" + (goes.cost ? " \u00b7 " + goes.cost : "")));
            }
            b.addEventListener("click", function (e) {
                e.stopPropagation();
                if (goes) { that.picked = null; that.decide(goes); }
                else that.openCard(p, p.title, lines, mine);
            });
        });
        return row;
    };

    T.open = function () {
        var d = this.view && this.view.decision;
        return d && this.playingSeat && !this.view.finished && d.id !== this.answered && !this.playing && !this.queue.length ? d : null;
    };
    T.button = function (o, cls, label, detail) {
        var that = this, b = el("button", "od-btn " + (cls || ""));
        b.appendChild(el("span", "od-btn-label", label || o.label));
        if (o.cost) b.appendChild(el("span", "od-btn-cost", o.cost + " Force"));
        if (detail && o.detail) b.appendChild(el("span", "od-btn-detail", o.detail));
        else if (o.detail) b.title = o.detail;
        b.addEventListener("click", function (e) { e.stopPropagation(); that.decide(o); });
        return b;
    };

    T.drawDesk = function () {
        var d = this.open(), key = [d && d.id, this.playing ? this.playing.id : 0, this.answered, this.view.finished, this.view.decision && this.view.decision.id, this.queue.length].join(), places;
        if (this.deskKey === key) return;
        this.deskKey = key;
        places = L.sort(d);
        this.root.classList.toggle("od-asked", !!d);
        this.root.dataset.ask = d ? d.ask || "" : "";
        // the rules, once, when the bet is made
        if (this.helpDue && d && d.ask !== "bet") { this.helpDue = false; this.q(".od-help").hidden = false; }
        this.drawSites();
        this.drawHand(places);
        this.drawBet(d);
        this.drawPrompt(d, places);
        this.drawActions(d, places);
        this.coachAsk(d);
    };
    T.status = function (d) {
        var v = this.view;
        if (v.finished) return "";
        if (!this.playingSeat) return "You are watching.";
        if (d && d.ask === "turn" && this.picked) return "Now tap where it goes. Tap the card again to put it back.";
        if (d) return d.ask === "turn" ? { control: "Control phase: fire and Force drain first. Then deploy.", deploy: "Deploy phase. Then move, then draw.", move: "Move phase. Then draw.", draw: "Draw phase: draw, or end your turn." }[v.phase] || "Your turn"
            : d.ask === "activate" ? (this.me().places ? "How much Force? Each is a card off your deck, and the insert is in it: the % is the chance that it comes up." : "Your turn. How much Force do you activate? Each is a card off your deck.") : d.ask === "bet" ? "" : "Your choice";
        if (this.playing || this.queue.length) return "";
        return this.them().name + (this.people ? " is choosing\u2026" : " is thinking\u2026");
    };
    T.drawActions = function (d, places) {
        var that = this, box = clear(this.q(".od-actions")), status = this.q(".od-status");
        status.textContent = this.status(d);
        status.classList.toggle("od-yours", !!d && d.ask !== "bet");
        if (!d || places.prompt || d.ask === "bet") return;
        places.activate.slice().reverse().forEach(function (o, i) {
            var b = box.appendChild(that.button(o, "od-activate" + (i === 0 ? " od-btn-main" : ""), o.value ? "Activate " + o.value : "Activate none"));
            if (o.by) b.appendChild(el("span", "od-risk od-risk-" + L.risk(o.by), o.by + "%")).title = o.detail || "";
        });
        places.sites.filter(function (o) { return o.action !== "drain"; }).forEach(function (o) { box.appendChild(that.button(o, "od-move-all", o.label.replace(/^Move all (\d+) from (.*) to (.*)$/, "Move all $1: $2 \u2192 $3"))); });
        if (places.draw) box.appendChild(this.button(places.draw, "od-draw", "Draw a card (1 Force)"));
        if (places.end) box.appendChild(this.button(places.end, "od-end od-btn-main"));
    };
    /** Something to answer in the middle of a turn. */
    T.drawPrompt = function (d, places) {
        var that = this, box = clear(this.q(".od-prompt")), row;
        box.hidden = !places.prompt;
        if (box.hidden) return;
        box.appendChild(el("h2", null, d.text));
        row = box.appendChild(el("div", "od-prompt-row"));
        d.options.forEach(function (o) {
            var b = el("button", "od-choice" + (o.kind === "pass" ? " od-choice-pass" : "")), words = el("span", "od-choice-words");
            if (o.card) { b.appendChild(that.face(o.card.blueprintId)); that.inspectable(b, o.card, o.detail ? [o.detail] : []); }
            words.appendChild(el("b", null, o.card && d.ask === "lose" ? o.card.title : o.label));
            if (o.cost) words.appendChild(el("span", "od-price", o.cost + " Force"));
            if (o.detail) words.appendChild(el("span", null, o.detail));
            b.appendChild(words);
            b.addEventListener("click", function (e) { e.stopPropagation(); that.decide(o); });
            row.appendChild(b);
        });
    };
    T.drawHand = function (places) {
        var that = this, box = this.q(".od-hand"), at = box.scrollLeft, turn = !!this.open() && this.view.decision.ask === "turn";
        clear(box);
        (this.me().hand || []).forEach(function (c) {
            var options = places.prompt ? [] : places.cards[c.cardId] || [], node = box.appendChild(el("div", "od-card" + (options.length ? " od-can" : ""))), face = node.appendChild(el("button", "od-card-face")), foot = node.appendChild(el("div", "od-card-foot"));
            var lines = [c.text, c.number != null ? null : "Destiny " + B.number(c.destiny) + ".", turn && !options.length ? c.whyNot : null];
            node.dataset.card = c.cardId;
            face.appendChild(that.face(c.blueprintId));
            // a character shows the number it will count with (R2-D2 and Artoo: the higher of their two)
            face.appendChild(el("i", "od-destiny" + (c.number != null ? " od-destiny-number" : ""), c.number != null ? String(c.number) : B.number(c.destiny))).title = "Destiny " + (c.number != null ? c.number : B.number(c.destiny));
            if (c.number != null) face.appendChild(el("span", "od-card-kind", c.droid ? "Droid" : "Ability " + c.ability));
            face.setAttribute("aria-label", c.title);
            that.inspectable(face, c, lines);
            var placing = L.placing(options), picked = that.picked === c.cardId, info;
            function pick(e) {
                e.stopPropagation();
                that.picked = picked ? null : c.cardId;
                that.deskKey = null;
                that.drawDesk();
            }
            if (picked) node.classList.add("od-picked");
            face.addEventListener("click", placing ? pick : function (e) { e.stopPropagation(); that.openCard(c, c.title, lines, options); });
            if (placing) {
                // reading the card stays one tap away
                info = node.appendChild(el("button", "od-card-info", "i"));
                info.setAttribute("aria-label", "Read " + c.title);
                info.addEventListener("click", function (e) { e.stopPropagation(); that.openCard(c, c.title, lines, []); });
                var go = foot.appendChild(el("button", "od-btn od-card-do", picked ? "Put back" : /Rifle|Trap/.test(c.title) ? "Choose who" : "Choose where"));
                if (!picked && options[0].cost) go.appendChild(el("span", "od-btn-cost", options[0].cost + " Force"));
                go.addEventListener("click", pick);
            } else if (options.length === 1)
                foot.appendChild(that.button(options[0], "od-card-do", options[0].action === "insert" ? "Insert" : options[0].label.replace(/^Deploy on table$/, "Deploy")));
            else if (options.length) {
                var b = foot.appendChild(el("button", "od-btn od-card-do", (options[0].action === "transport" ? "Relocate" : "Deploy") + "\u2026"));
                b.addEventListener("click", function (e) { e.stopPropagation(); that.openCard(c, c.title, lines, options); });
            } else if (turn && c.whyNot)
                foot.appendChild(el("span", "od-why", c.whyNot));
        });
        box.scrollLeft = at;
    };

    // ---- the bet
    T.drawBet = function (d) {
        var that = this, box = clear(this.q(".od-bet")), bet = d && d.ask === "bet" ? d.bet || { min: 1, max: 100 } : null;
        box.hidden = !bet;
        this.submitBet = null;
        if (!bet) return;
        var amount = B.startBet(stored("gempLastBet.odds"), bet), pays = bet.pays != null ? bet.pays : (this.view.stakes || {}).pays;
        box.appendChild(el("h2", null, "What do you bet on yourself?"));
        if (bet.balance != null) box.appendChild(el("p", null, "You have " + credits(bet.balance) + "."));
        var quick = box.appendChild(el("div", "od-quick")), row = box.appendChild(el("div", "od-bet-row")), input = row.appendChild(el("input")), go = row.appendChild(el("button", "od-btn od-btn-main")), win = box.appendChild(el("p", "od-win"));
        input.type = "number";
        input.inputMode = "numeric";
        input.min = bet.min;
        input.max = bet.max;
        input.value = amount;
        input.setAttribute("aria-label", "Your bet, " + bet.min + " to " + bet.max);
        B.quickBets(bet).forEach(function (q) {
            var b = quick.appendChild(el("button", "od-btn od-btn-small", q.label));
            b.setAttribute("aria-label", credits(q.amount));
            b.addEventListener("click", function (e) { e.stopPropagation(); input.value = q.amount; show(); });
        });
        function show() {
            var n = B.validBet(input.value, bet);
            go.textContent = n === null ? "Bet" : "Bet " + n;
            go.disabled = n === null;
            win.textContent = n === null ? "Bet from " + bet.min + " to " + bet.max + "." : "Win and you get " + credits(B.wins(n, pays)) + ". Lose, and your bet is gone.";
        }
        function submit() {
            var n = B.validBet(input.value, bet);
            if (n === null) { input.focus(); return; }
            stored("gempLastBet.odds", String(n));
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
        var v = this.view, won = v.sides.filter(function (s) { return s.seat === v.winner; })[0], box = clear(this.q(".od-finish")), stakes = v.stakes || {}, words, table, head, links, again, hall;
        this.call("");
        this.showCard(null);
        if (won) box.dataset.side = won.side;
        words = box.appendChild(el("div"));
        words.appendChild(el("h2", null, !won ? "The game is over" : won.you ? "You win!" : won.name + " wins"));
        if (v.left) words.appendChild(el("p", "od-finish-why", v.left + " left the game."));
        if (v.summary) words.appendChild(el("p", "od-finish-why", L.why(v.summary)));
        if (this.coaching) {
            this.showTip(null);
            this.q(".od-skip").hidden = true;
            stored("oddsHelp", "seen");
            words.appendChild(el("p", "od-finish-lesson", OddsCoach.LAST));
        }
        table = words.appendChild(el("table"));
        head = table.appendChild(el("tr"));
        head.appendChild(el("td"));
        var sums = L.summary(v);
        sums.forEach(function (s) { head.appendChild(el("th", null, s.you ? "You" : s.name)); });
        [["Life Force left", "life"], ["Force lost to Force drains", "drains"], ["Force lost to inserts", "inserts"]].forEach(function (line) {
            var tr = table.appendChild(el("tr"));
            tr.appendChild(el("td", null, line[0]));
            sums.forEach(function (s) { tr.appendChild(el("td", null, String(s[line[1]]))); });
        });
        if (v.reward && v.reward.credits)
            words.appendChild(el("p", "od-money", "+" + credits(v.reward.credits) + " on your account for finishing the tutorial."));
        if (!stakes.forFun && stakes.change && this.playingSeat)
            words.appendChild(el("p", "od-money", (stakes.change > 0 ? "You win " : "You lose ") + credits(Math.abs(stakes.change)) + "." + (stakes.balance != null ? " You have " + credits(stakes.balance) + "." : "")));
        links = words.appendChild(el("div", "od-finish-links"));
        again = links.appendChild(el("a", "od-btn od-btn-main", v.tutorial && this.playingSeat ? "Play a full game" : this.playingSeat ? "Play again" : "Start a game"));
        hall = links.appendChild(el("a", "od-btn", "Back to the Hall"));
        again.href = this.people && this.playingSeat ? ForTwo.again("odds", this.gameId) : "odds.html";
        hall.href = "hall.html";
        if (window.Visitor && Visitor.ending) Visitor.ending(box, "odds");
        box.hidden = false;
        this.q(".od-help").hidden = true;
        box.tabIndex = -1;
        box.focus({ preventScroll: true });
    };
    T.fatal = function (text) {
        // The server closes a finished game while its end is still being played: the result is coming
        if (this.over || (this.view && this.view.finished)) return;
        this.over = true;
        this.root.classList.remove("od-loading");
        var box = clear(this.q(".od-finish")), words = box.appendChild(el("div")), hall = el("a", "od-btn od-btn-main", "Back to the Hall");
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
            var box = clear(that.q(".od-pane-players"));
            players.forEach(function (p) { box.appendChild(el("div", "od-player", p)); });
            that.q(".od-tab[data-tab='players']").textContent = "Players (" + players.length + ")";
        }, false, false, [], false);
        this.chatBox.chatUpdateInterval = 3000;
        this.chatBox.beginGameChat();
        var input = this.root.querySelector("#chatBox .chatTalk");
        if (input) { input.setAttribute("aria-label", "Write in the chat"); input.setAttribute("placeholder", "Write in the chat"); }
    };
    T.log = function (events) {
        var list = this.q(".od-pane-log");
        events.forEach(function (e) {
            if (e.text) list.appendChild(el("li", e.type === "turn" ? "od-log-turn" : /^(insert|characterLost|finish|missing)$/.test(e.type) ? "od-log-result" : "", e.text));
        });
        list.scrollTop = list.scrollHeight;
    };
    T.panel = function (name, open) {
        var that = this;
        ["chat", "menu"].forEach(function (n) {
            var show = n === name && open;
            that.q(".od-" + n).hidden = !show;
            that.q(".od-tool-" + n).setAttribute("aria-expanded", show ? "true" : "false");
        });
        if (name === "chat" && open) {
            var log = this.q(".od-pane-log");
            log.scrollTop = log.scrollHeight;
        }
    };
    T.bindChrome = function () {
        var that = this, sound = this.sound, soundButton = this.q(".od-tool-sound"), volume = this.q(".od-volume");
        this.q(".od-tool-chat").innerHTML = ICON.chat;
        this.q(".od-tool-menu").innerHTML = ICON.menu;
        function showSound() {
            soundButton.innerHTML = sound.on() ? ICON.on : ICON.off;
            soundButton.setAttribute("aria-label", sound.on() ? "Turn the music off" : "Turn the music on");
            volume.value = sound.muted ? 0 : sound.volume;
        }
        function wake() { sound.wake(); }
        document.addEventListener("pointerdown", wake);
        document.addEventListener("pointerdown", function (e) { that.pressed = { x: e.clientX, y: e.clientY }; }, true);
        var size = this.q(".od-size");
        size.value = this.zoomSize();
        size.addEventListener("input", function () { stored("oddsCardSize", size.value); });
        document.addEventListener("keydown", wake);
        soundButton.addEventListener("click", function () {
            sound.muted = sound.on();
            if (!sound.muted && !sound.volume) sound.volume = 35;
            sound.save();
            showSound();
        });
        volume.addEventListener("input", function () { sound.volume = Number(volume.value) || 0; sound.muted = false; sound.save(); showSound(); });
        showSound();
        this.q(".od-tool-chat").addEventListener("click", function () { that.panel("chat", that.q(".od-chat").hidden); });
        this.q(".od-tool-menu").addEventListener("click", function () { that.panel("menu", that.q(".od-menu").hidden); });
        this.q(".od-close").addEventListener("click", function () { that.panel("chat", false); that.q(".od-tool-chat").focus(); });
        var tabs = this.root.querySelectorAll(".od-tab");
        tabs.forEach(function (tab) {
            tab.addEventListener("click", function () {
                tabs.forEach(function (t) {
                    t.setAttribute("aria-selected", t === tab ? "true" : "false");
                    that.q(".od-pane-" + t.dataset.tab).hidden = t !== tab;
                });
                that.panel("chat", true);
            });
        });
        function helpSeen() { that.q(".od-help").hidden = true; stored("oddsHelp", "seen"); }
        this.q(".od-tool-help").addEventListener("click", function () { var h = that.q(".od-help"); if (h.hidden) h.hidden = false; else helpSeen(); });
        this.q(".od-help-ok").addEventListener("click", helpSeen);
        this.q(".od-coach-next").addEventListener("click", function (e) { e.stopPropagation(); that.coachNext(); });
        this.q(".od-skip").addEventListener("click", function (e) { e.stopPropagation(); that.coachSkip(); });
        this.q(".od-leave").addEventListener("click", function () { that.leave(); });
        document.addEventListener("pointerdown", function (e) {
            var help = that.q(".od-help");
            if (!help.hidden && !help.contains(e.target) && !e.target.closest(".od-tool-help")) helpSeen();
        });
        this.root.addEventListener("click", function (e) {
            if (e.target.closest(".od-dialog") && !e.target.closest(".od-dialog-in")) { that.closeDialog(); return; }
            if (e.target.closest("button, a, input, label, .od-panel, .od-dialog, .od-finish, .od-bet, .od-prompt, .od-setup")) return;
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
        var on = document.activeElement, dialog = this.q(".od-dialog"), d;
        if (e.key === "Escape") {
            if (!dialog.hidden) this.closeDialog();
            else if (this.picked) { this.picked = null; this.deskKey = null; this.drawDesk(); }
            else this.panel("", false);
            return;
        }
        if (e.repeat || e.ctrlKey || e.altKey || e.metaKey || !dialog.hidden || !this.view) return;
        if (on && /^(INPUT|TEXTAREA|SELECT)$/.test(on.tagName)) return;
        if ((e.key !== " " && e.key !== "Enter") || (on && on !== document.body && document.contains(on) && /^(BUTTON|A)$/.test(on.tagName))) return;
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
        var side = this.openCard(null, "Leave the game?", [this.them().name + " wins if you leave now" + (bet ? ", and you lose your bet of " + credits(bet) + "." : ".")]), go = el("button", "od-btn od-btn-danger", "Leave the game");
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

    return OddsPage;
})();

$(document).ready(function () {
    window.oddsPage = new OddsPage();
    window.oddsPage.start();
});
