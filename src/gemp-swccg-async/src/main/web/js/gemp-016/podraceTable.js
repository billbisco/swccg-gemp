// The Podrace page. A Podrace is a GEMP game: this page keeps the normal game connection (decisions, spectators,
// chat) and draws the race from /podrace/view, which says what this viewer may see and everything that has happened.
// What happened is played in order (podraceLogic.js groups it); numbers on screen follow the playing, and the state
// of the view is what they end at. The moving picture is podraceScene.js, the sounds podraceSound.js.
var PodraceTablePage = (function () {
    var L = PodraceLogic;
    // Each racer's own paint: the plate, its darker edge, the numbers on it and the text
    var PAINT = {
        anakin: { base: "#1d5b9f", edge: "#123a68", mark: "#ffd54a", ink: "#ffffff" },
        sebulba: { base: "#e07a1f", edge: "#a94d0c", mark: "#1d0f06", ink: "#1d0f06" },
        teemto: { base: "#22695a", edge: "#123f36", mark: "#ffb36b", ink: "#ffffff" },
        dud: { base: "#6f6a2c", edge: "#444119", mark: "#ffe08f", ink: "#ffffff" },
        ben: { base: "#8d2a22", edge: "#541511", mark: "#ffcf7a", ink: "#ffffff" }
    };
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
    function number(n) { return n == null ? "" : String(Math.round(n * 10) / 10); }

    function credits(n) { return number(n) + (Number(n) === 1 ? " credit" : " credits"); }

    function PodraceTablePage() {
        this.gameId = getUrlParam("gameId");
        this.comm = new GempSwccgCommunication(GEMP_SERVER, function () { });
        this.root = document.getElementById("podrace");
        this.view = null;
        this.shown = {};
        this.lastEvent = null;      // id of the newest event played or skipped; null before the first view
        this.queue = [];
        this.playing = null;
        this.answered = null;
        this.fast = stored("podracePace") === "fast";
        this.reduced = !!(window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches);
        this.sound = new PodraceSound();
    }
    var T = PodraceTablePage.prototype;

    T.q = function (sel) { return this.root.querySelector(sel); };
    T.both = function (fn) { for (var i = 0; i < 2; i++) if (this.view.racers[i]) fn.call(this, this.view.racers[i], i); };
    T.indexOf = function (seat) { return this.view.racers.findIndex(function (r) { return r.seat === seat; }); };
    /** What to call a racer's player: a person by their own name, the computer by its racer's. */
    T.who = function (r) { return ForTwo.who(r, r && r.name); };
    T.racer = function (seat) { return this.view.racers[this.indexOf(seat)]; };

    T.start = function () {
        var that = this, sound = this.sound;
        this.scene = new PodraceScene(this.q(".pr-canvas"), { reduced: this.reduced, onSpeed: function (v) { sound.speed(v); } });
        this.layout();
        window.addEventListener("resize", function () { that.layout(); });
        this.scene.start();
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

    /** Where the race runs between the panels: the stylesheet moves the panels, this moves the race. */
    T.layout = function () {
        var w = window.innerWidth, h = window.innerHeight, scene = this.scene;
        if (w <= 640 && h > w) scene.setView({ x: 0.42, y: 0.475, lane: 0.062, size: 0.5, spread: 0.13, ground: 0.42 });
        else if (h <= 520) scene.setView({ x: 0.46, y: 0.47, lane: 0.1, size: 0.24, spread: 0.13, ground: 0.5 });
        else scene.setView({ x: 0.47, y: 0.535, lane: 0.09, size: w < 1100 ? 0.33 : 0.27, spread: 0.17, ground: 0.5 });
        scene.resize();
        if (this.view) { this.drawStacks(); this.fitHand(); }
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
            "401": function () { that.fatal("Your sign-in has ended. Sign in again, then reopen the race from the Hall."); },
            "403": function () { that.fatal("This race is private."); },
            "404": function () { that.fatal("This race is over."); },
            "409": function () { that.fatal("This race is open in another window."); },
            "410": function () { that.fatal("You were away too long and the race let you go. Reopen it from the Hall."); }
        };
    };

    T.refresh = function () {
        var that = this;
        if (this.refreshing) { this.refreshAgain = true; return; }
        this.refreshing = true;
        $.ajax({
            type: "GET",
            url: GEMP_SERVER + "/podrace/view/" + encodeURIComponent(this.gameId),
            cache: false,
            timeout: 20000,
            data: { participantId: getUrlParam("participantId") },
            dataType: "json",
            success: function (view) {
                that.refreshing = false;
                if (that.lost) { that.lost = false; that.call("Back in the race."); }
                if (view && view.racers && view.racers.length) that.take(view);
                if (that.refreshAgain) { that.refreshAgain = false; that.refresh(); }
            },
            error: function (xhr) {
                that.refreshing = false;
                if (xhr && xhr.status === 403) that.fatal("This race is private.");
                else if (xhr && xhr.status === 404 && !that.over) that.fatal("This race is over.");
                else if (!that.over) {
                    that.lost = true;
                    that.call("No answer from the server. Trying again…");
                    clearTimeout(that.retryTimer);
                    that.retryTimer = setTimeout(function () { that.refresh(); }, 2500);
                }
            }
        });
    };

    T.decide = function (option) {
        var that = this, decision = this.view.decision;
        if (!decision || this.answered === decision.id) return;
        this.answered = decision.id;
        this.sound.play("tick");
        if (option.kind === "draw") { this.scene.rev(); this.sound.play("whoosh"); }
        this.closeDialog();
        this.zoom(null);
        this.q(".pr-help").hidden = true; // out of the way of the race; the menu has it
        this.drawChoices();
        this.comm.gameDecisionMade(decision.id, String(option.index), this.channelNumber, function (xml) {
            that.readChannel(xml);
            that.refresh();
        }, this.gameErrorMap(function () {
            // Not heard: ask again, unless the answer did arrive and the race has gone on
            setTimeout(function () { that.answered = null; that.refresh(); }, 1500);
        }));
    };

    // ---- a new view: play what is new, end at what it says
    T.take = function (view) {
        var first = this.lastEvent === null, that = this;
        L.withOptions(view.decision);
        this.view = view;
        var newest = L.newestId(view.events);
        if (first) {
            this.dress();
            this.queue = document.hidden ? [] : L.firstBeats(view);
            this.shown = this.queue.length ? L.shownAtStart(view) : L.shownFrom(view);
            this.root.classList.remove("pr-loading");
            this.scene.go(this.queue.length || view.phase === "grid" ? 0 : 0.14);
            this.reach(true);
        } else
            this.queue = this.queue.concat(L.beats(L.pending(view.events, this.lastEvent)));
        this.log(L.pending(view.events, this.lastEvent || 0));
        this.lastEvent = Math.max(newest, this.lastEvent || 0);
        if (view.decision && view.decision.id !== this.asked) {
            this.asked = view.decision.id;
            this.askedAt = Date.now();
            // A question never waits long behind the pictures
            clearTimeout(this.askTimer);
            this.askTimer = setTimeout(function () { if (that.playing) that.skip(); }, this.fast ? 2600 : 4600);
        }
        if (document.hidden || this.queue.length > 14) this.skip();
        if (first) this.drawAll();
        this.next();
    };

    // ---- the player of events: one group at a time, each a short list of steps with their moments. Skipping runs the
    // steps that are left at once, so nothing is lost and nothing can wait for ever.
    T.next = function () {
        if (this.playing) return;
        var beat = this.queue.shift();
        if (!beat) { this.settle(); return; }
        var steps = [], that = this, play = this["beat_" + beat.kind] || this.beatOther;
        var at = function (share, fn) { steps.push({ at: share, fn: fn }); };
        try { play.call(this, beat.events, at); } catch (e) { steps = []; if (window.console) console.warn(e); }
        // All of them before the race moves: the first event of a leg still has the race totals from before the draws
        at(1, function () { that.applied.apply(that, beat.events); });
        steps.sort(function (a, b) { return a.at - b.at; }); // two racers' steps run through each other
        this.playing = { steps: steps, length: L.time(beat.kind, this.fast), began: performance.now() };
        this.drawChoices();
        this.run();
    };

    T.run = function () {
        var that = this, p = this.playing;
        if (!p) return;
        clearTimeout(this.timer);
        var gone = performance.now() - p.began;
        while (p.steps.length && p.steps[0].at * p.length <= gone + 4)
            this.runStep(p.steps.shift());
        if (p.steps.length) {
            this.timer = setTimeout(function () { that.run(); }, Math.max(4, p.steps[0].at * p.length - gone));
            return;
        }
        this.playing = null;
        this.next();
    };
    T.runStep = function (step) { try { step.fn(); } catch (e) { if (window.console) console.warn(e); } };

    /** A click on the race, or a key: straight to where things stand. */
    T.skip = function () {
        var that = this;
        clearTimeout(this.timer);
        this.skipping = true;
        if (this.playing) this.playing.steps.forEach(function (s) { that.runStep(s); });
        this.playing = null;
        var finish = false;
        this.queue.forEach(function (beat) {
            beat.events.forEach(function (e) {
                if (e.type === "finish") finish = true;
                that.applied(e);
            });
        });
        this.queue = [];
        this.skipping = false;
        clear(this.q(".pr-stage"));
        this.q(".pr-lights").hidden = true;
        if (finish) this.finished = this.finished || "skipped";
        this.settle();
    };

    T.applied = function () {
        for (var i = 0; i < arguments.length; i++) {
            if (arguments[i].done) continue;
            arguments[i].done = true;
            L.apply(this.shown, arguments[i]);
        }
        if (!this.skipping) this.reach(false);
    };

    /** Nothing left to play: what is on screen is what the view says. */
    T.settle = function () {
        if (!this.view) return;
        clearTimeout(this.askTimer);
        this.shown = L.shownFrom(this.view);
        this.reach(false);
        this.drawAll();
        if (this.view.finished) this.showFinish();
        else if (this.view.phase !== "grid" && this.view.events.length) this.scene.go(0.14);
    };

    /** Site, light, gap and damage of the scene, from the numbers on screen. */
    T.reach = function (now) {
        var v = this.view, shown = this.shown, course = (v.info && v.info.course) || [];
        var totals = v.racers.map(function (r) { return (shown[r.seat] || {}).total || 0; });
        this.scene.setGap(totals[0] - (totals[1] || 0));
        this.scene.setSun(L.lap(Math.max.apply(null, totals), v.target), now);
        this.sound.mood(v.finished && !this.playing && !this.queue.length ? "over" : !v.leg ? "grid" : L.lap(Math.max.apply(null, totals), v.target) > 2 ? "last" : "race");
        this.both(function (r, i) { this.scene.setDamaged(i, (shown[r.seat] || {}).damaged); });
        if (!course.length) return;
        var at = L.sector(totals, v.target, course.length);
        if (at === this.sector) return;
        this.sector = at;
        if (this.scene.setSite(at, now) && !now) this.sound.play("whoosh");
        var place = clear(this.q(".pr-place")), title = String(course[at].title || "").replace(/^[<>•]+/, "").split(": ");
        place.appendChild(el("span", "pr-place-planet", title.length > 1 ? title[0] : ""));
        place.appendChild(el("span", "pr-place-site", title[title.length - 1]));
        this.replay(place, "pr-place-in");
    };

    T.replay = function (node, cls) {
        node.classList.remove(cls);
        void node.offsetWidth;
        node.classList.add(cls);
    };

    // ---- how each kind of event is played
    T.beat_grid = function (events, at) {
        var that = this, lights = this.q(".pr-lights"), lamps = lights.children;
        at(0, function () {
            lights.hidden = false;
            lights.className = "pr-lights";
            for (var i = 0; i < 3; i++) lamps[i].className = "";
        });
        [0, 1, 2].forEach(function (i) { at(0.12 + i * 0.22, function () { lamps[i].className = "pr-lit"; that.sound.play("light"); }); });
        at(0.76, function () {
            lights.classList.add("pr-go");
            that.sound.play("go");
            that.scene.go(0.14);
            that.scene.surge(0, 4);
            that.scene.surge(1, 4);
            that.call("Go!");
        });
        at(1, function () { lights.hidden = true; });
    };

    T.beat_bet = T.beat_grid; // a race for credits starts when the bet is placed

    T.beat_leg = function (events, at) {
        var that = this;
        at(0, function () { that.applied.apply(that, events); that.drawPlates(); });
    };
    T.beat_force = T.beat_leg;

    T.beatOther = function (events, at) {
        var that = this;
        at(0, function () { if (events[0].text) that.call(events[0].text); });
    };

    // Both racers' draws, side by side: the card turns over, its destiny number jumps out, the Podracer's bonus is
    // added, the sum flies into the race total and the Podracer leaps ahead
    T.beat_race = function (events, at) {
        var that = this, seats = [];
        events.forEach(function (e) { if (seats.indexOf(e.seat) < 0) seats.push(e.seat); });
        at(0, function () { clear(that.q(".pr-stage")); that.zoom(null); that.scene.rev(); });
        seats.forEach(function (seat, k) {
            var i = that.indexOf(seat), mine = events.filter(function (e) { return e.seat === seat; });
            var draw = mine.filter(function (e) { return e.type === "draw" || e.type === "prep"; })[0];
            var raced = mine.filter(function (e) { return e.type === "raced"; })[0];
            var lost = mine.filter(function (e) { return e.type === "damageLost"; }).map(function (e) { return (L.cardsOf(e)[0] || {}).cardId; });
            var paid = mine.some(function (e) { return e.type === "damagePaid"; });
            var late = k * 0.05, slot;
            if (i < 0) return;
            at(0, function () {
                slot = el("div", "pr-slot pr-slot-" + i);
                that.q(".pr-stage").appendChild(slot);
            });
            if (!draw || !(draw.cards || []).length) {
                at(0.05, function () {
                    var pit = mine[0].type === "pitstop";
                    slot.appendChild(el("div", "pr-nodraw", pit ? "Pit stop" : "No race destiny"));
                    if (pit) that.sound.play("repair");
                });
                return;
            }
            var racer = that.view.racers[i], sum = 0, flips = [];
            draw.cards.forEach(function (c) { if (c.kept !== false && lost.indexOf(c.cardId) < 0) sum += c.value != null ? c.value : c.printed || 0; });
            at(0.02 + late, function () {
                draw.cards.forEach(function (c, n) {
                    var flip = that.flipCard(c, racer.side);
                    flip.style.setProperty("--n", n);
                    slot.appendChild(flip);
                    flips.push(flip);
                    that.fly(flip, that.q(".pr-plate-" + i), null, 0.17, "in");
                });
                slot.dataset.cards = draw.cards.length;
            });
            at(0.16 + late, function () { flips.forEach(function (f) { f.classList.add("pr-up"); }); that.sound.play("flip"); });
            at(0.32 + late, function () {
                flips.forEach(function (f, n) {
                    var c = draw.cards[n];
                    f.appendChild(el("b", "pr-pop", number(c.printed != null ? c.printed : c.value)));
                    if (c.kept === false) f.classList.add("pr-out");
                });
                that.sound.play("tick");
            });
            at(0.44 + late, function () {
                flips.forEach(function (f, n) {
                    var c = draw.cards[n];
                    if (c.bonus && c.kept !== false) {
                        f.querySelector(".pr-pop").textContent = number(c.value);
                        f.appendChild(el("span", "pr-bonus", (c.bonus > 0 ? "+" : "") + number(c.bonus) + " " + ((racer.podracer || {}).title || "Podracer")));
                    }
                    if (lost.indexOf(c.cardId) >= 0) { f.classList.add("pr-out"); f.appendChild(el("span", "pr-bonus pr-bad", "Lost: no Force to pay")); }
                    else if (paid && c.kept !== false && n === 0) f.appendChild(el("span", "pr-bonus pr-bad", "'Damaged': 1 Force"));
                });
            });
            if (!sum && !raced) return;
            at(0.64 + late, function () {
                var ball = el("b", "pr-ball pr-paint-" + i, "+" + number(sum));
                slot.appendChild(ball);
                that.fly(ball, that.q(".pr-plate-" + i + " .pr-total"), null, 0.14, "out");
            });
            at(0.78 + late, function () {
                events.forEach(function (e) { if (e.seat === seat) that.appliedOnly(e, seat); });
                that.scene.surge(i, sum);
                that.reach(false);
                that.drawPlates(i);
                that.drawRail();
                that.sound.play("whoosh");
                flips.forEach(function (f) { f.classList.add("pr-away"); });
                slot.querySelectorAll(".pr-ball").forEach(function (b) { b.remove(); });
            });
            at(0.9 + late, function () { that.drawStacks(); });
        });
        at(1, function () { clear(that.q(".pr-stage")); });
    };

    // While both draws play side by side, one racer's numbers must not bring the other's along
    T.appliedOnly = function (e, seat) {
        var one = {}, part = Object.assign({}, e);
        ["totals", "force"].forEach(function (key) {
            if (e[key] && e[key][seat] != null) { one = {}; one[seat] = e[key][seat]; part[key] = one; } else delete part[key];
        });
        L.apply(this.shown, part);
    };

    /** One card held up in the middle, with the sentence for it: a pit card, an ability, a drawn destiny. */
    T.showCard = function (e, at, note) {
        var that = this, i = this.indexOf(e.seat), card = L.cardsOf(e)[0], racer = this.view.racers[i] || {}, flip;
        at(0, function () {
            that.zoom(null);
            clear(that.q(".pr-stage"));
            that.call(e.text);
            if (!card) return;
            var slot = el("div", "pr-slot pr-slot-mid");
            slot.dataset.cards = 1;
            flip = that.flipCard(card, racer.side);
            slot.appendChild(flip);
            that.q(".pr-stage").appendChild(slot);
            that.fly(flip, that.q(".pr-plate-" + Math.max(0, i)), null, 0.17, "in");
        });
        at(0.14, function () { if (flip) flip.classList.add("pr-up"); that.sound.play("flip"); });
        if (note) at(0.4, function () { if (flip) note(flip); });
        at(1, function () { clear(that.q(".pr-stage")); });
    };

    T.beat_play = T.beat_ability = T.beat_cancel = function (events, at) {
        var that = this, e = events[0];
        this.showCard(e, at);
        at(0.15, function () { that.appliedOnly(e, e.seat); that.drawPlates(); });
    };
    T.beat_destiny = function (events, at) {
        var e = events[0], that = this;
        this.showCard(e, at, function (flip) {
            flip.appendChild(el("b", "pr-pop", number(e.value)));
            flip.appendChild(el("span", "pr-bonus" + (e.success ? "" : " pr-bad"), e.success ? "Beats " + number(e.need) : "Needed more than " + number(e.need)));
            that.sound.play("tick");
        });
    };
    T.beat_damaged = function (events, at) {
        var that = this, e = events[0], i = this.indexOf(e.target || e.seat);
        at(0, function () { that.scene.hit(i); that.sound.play("hit"); that.call(e.text); that.applied(e); that.drawPlates(); });
    };
    T.beat_repaired = function (events, at) {
        var that = this;
        at(0, function () { that.sound.play("repair"); that.call(events[0].text); that.applied(events[0]); that.drawPlates(); });
    };
    T.beat_jam = function (events, at) {
        var that = this;
        at(0, function () { that.call(events[0].text); that.applied(events[0]); that.drawPlates(); });
    };
    T.beat_raced = T.beat_swap = T.beat_remove = function (events, at) {
        var that = this, e = events[0], card = L.cardsOf(e)[0], node = card && this.root.querySelector(".pr-chip[data-card='" + Number(card.cardId) + "']");
        at(0, function () { if (e.type !== "raced") that.call(e.text); if (node && e.type === "remove") node.classList.add("pr-chip-gone"); });
        at(0.45, function () {
            var before = that.view.racers.map(function (r) { return that.shown[r.seat].total; });
            that.applied(e);
            that.drawPlates();
            that.drawStacks();
            that.drawRail();
            that.both(function (r, i) { if (that.shown[r.seat].total > before[i]) that.scene.surge(i, that.shown[r.seat].total - before[i]); });
        });
    };
    T.beat_lap = function (events, at) {
        var that = this;
        at(0, function () { that.call(events[0].text); that.sound.play("go"); that.applied(events[0]); that.drawPlates(); });
    };
    T.beat_pitCard = function (events, at) {
        var that = this, mine = this.indexOf(events[0].seat) === 0 && this.view.role === "racer";
        at(0, function () { if (mine) that.call("You take a pit card."); that.drawHand(); });
    };
    T.beat_peek = T.beatOther;
    T.beat_say = function (events, at) {
        var that = this;
        at(0, function () { that.say(events[0]); });
    };
    T.beat_finish = function (events, at) {
        var that = this, e = events[0], i = this.indexOf(e.seat);
        at(0, function () {
            that.finished = "playing";
            that.root.classList.add("pr-finishing");
            clear(that.q(".pr-stage"));
            that.scene.go(0.5);
            that.scene.finish(Math.max(0, i), function () {
                that.replay(that.q(".pr-flash"), "pr-flash-on");
                that.sound.play("win");
                that.root.classList.add("pr-photo");
            });
        });
        at(1, function () { that.scene.release(); });
    };

    T.say = function (e) {
        var i = this.indexOf(e.seat);
        if (i < 0 || !e.text) return;
        var bubble = clear(this.q(".pr-say-" + i));
        bubble.appendChild(el("span", "pr-say-text", e.text));
        if (e.means) bubble.appendChild(el("span", "pr-say-means", e.means));
        bubble.setAttribute("data-mood", e.mood || "neutral");
        this.replay(bubble, "pr-say-on");
        clearTimeout(this["sayTimer" + i]);
        this["sayTimer" + i] = setTimeout(function () { bubble.classList.remove("pr-say-on"); }, 5000);
    };

    T.call = function (text) {
        if (this.skipping) return;
        var node = this.q(".pr-call");
        node.textContent = text || "";
        if (text) this.replay(node, "pr-call-on");
    };

    /** Move a thing between its own place and another's: "in" from there to here, "out" from here to there. */
    T.fly = function (node, other, done, share, way) {
        if (this.skipping || this.reduced || !node.animate || !other) return;
        var a = node.getBoundingClientRect(), b = other.getBoundingClientRect();
        var away = "translate(" + (b.left + b.width / 2 - a.left - a.width / 2) + "px," + (b.top + b.height / 2 - a.top - a.height / 2) + "px) scale(" + (way === "in" ? 0.25 : 0.7) + ")";
        var frames = way === "in" ? [{ transform: away, opacity: 0.2 }, { transform: "none", opacity: 1 }] : [{ transform: "none" }, { transform: away }];
        node.animate(frames, { duration: L.time("race", this.fast) * share, easing: way === "in" ? "cubic-bezier(.2,.8,.3,1)" : "cubic-bezier(.6,0,.9,.6)", fill: way === "in" ? "none" : "forwards" });
    };

    // ---- cards
    T.face = function (blueprintId, large) {
        var box = el("div", "pr-face"), img = el("img"), url = blueprintId ? Card.getImageUrl(blueprintId) : null;
        img.alt = "";
        img.draggable = false;
        // Site cards are printed sideways: on the table they lie turned, like any card drawn from a deck
        img.onload = function () { box.classList.toggle("pr-sideways", img.naturalWidth > img.naturalHeight); };
        if (url && large) img.src = Card.resUrl(url);
        else if (url) Card.setFaceSrc(img, url);
        box.appendChild(img);
        return box;
    };
    T.flipCard = function (card, side) {
        var flip = el("div", "pr-flip"), turn = el("div", "pr-turn");
        turn.appendChild(this.face(side === "LIGHT" ? "-1_1" : "-1_2", true));
        turn.appendChild(this.face(card.blueprintId, true));
        turn.children[0].classList.add("pr-back");
        turn.children[1].classList.add("pr-front");
        flip.appendChild(turn);
        return flip;
    };

    /** Hover shows the card large; a click or tap opens it, with what can be done with it. */
    T.inspectable = function (node, card, options) {
        var that = this;
        node.addEventListener("pointerenter", function (e) {
            if (e.pointerType === "touch") return;
            clearTimeout(that.zoomTimer);
            that.zoomTimer = setTimeout(function () { that.zoom(card, node); }, 220);
        });
        node.addEventListener("pointerleave", function () { clearTimeout(that.zoomTimer); that.zoom(null); });
        node.addEventListener("click", function (e) { e.stopPropagation(); that.openCard(card, options ? options() : []); });
    };
    T.zoom = function (card, node) {
        var box = clear(this.q(".pr-zoom"));
        clearTimeout(this.zoomTimer);
        box.hidden = !card;
        if (!card || !document.contains(node)) { box.hidden = true; return; }
        var face = this.face(card.blueprintId, true), spot = node.getBoundingClientRect();
        face.classList.add("pr-upright");
        box.appendChild(face);
        if (card.short) box.appendChild(el("p", null, card.short));
        box.style[spot.left + spot.width / 2 < window.innerWidth / 2 ? "right" : "left"] = "auto";
        var left = spot.right + 14;
        if (left + 340 > window.innerWidth) left = Math.max(8, spot.left - 354);
        box.style.left = left + "px";
        box.style.top = Math.max(8, Math.min(window.innerHeight - (card.short ? 566 : 484), spot.top + spot.height / 2 - 238)) + "px";
    };
    T.openCard = function (card, options) {
        var that = this, box = clear(this.q(".pr-dialog")), inner = el("div", "pr-dialog-in"), side = el("div", "pr-dialog-side");
        this.zoom(null);
        this.focusBack = document.activeElement;
        var face = this.face(card.blueprintId, true);
        face.classList.add("pr-upright");
        inner.appendChild(face);
        side.appendChild(el("h2", null, card.title || "Card"));
        if (card.short) side.appendChild(el("p", null, card.short));
        else if (card.value != null) side.appendChild(el("p", null, "Race destiny " + number(card.value) + (card.bonus ? ": destiny " + number(card.printed) + ", " + (card.bonus > 0 ? "+" : "") + number(card.bonus) + " from the Podracer" : "")));
        (options || []).forEach(function (o) { side.appendChild(that.optionButton(o, "pr-btn-main")); });
        var close = el("button", "pr-btn", "Close");
        close.addEventListener("click", function () { that.closeDialog(); });
        side.appendChild(close);
        inner.appendChild(side);
        box.appendChild(inner);
        box.setAttribute("aria-label", card.title || "Card");
        box.hidden = false;
        side.querySelector("button").focus();
    };
    T.closeDialog = function () {
        var box = this.q(".pr-dialog");
        if (box.hidden) return;
        box.hidden = true;
        clear(box);
        if (this.focusBack && document.contains(this.focusBack)) this.focusBack.focus();
    };

    // ---- drawing what stands
    T.dress = function () {
        var that = this, v = this.view;
        this.racing = v.role === "racer";
        this.people = ForTwo.people(v.racers);
        this.root.classList.toggle("pr-watching", !this.racing);
        if (this.people && this.racing) {
            ForTwo.chat(this.root, "pr", v.racers[1].seat, function () { that.panel("chat", true); });
            ForTwo.clock(function () { return that.view; }, v.racers[1].seat);
        }
        document.title = "Podrace: " + v.racers.map(function (r) { return r.name; }).join(" against ");
        this.scene.setCourse(((v.info && v.info.course) || []).map(function (c) { return c.image; }));
        this.scene.setRacers(v.racers.map(function (r) { return { racerId: r.racerId, sprite: r.sprite, pod: r.pod, colour: that.paint(r).base, paint: that.coat(r) }; }));
        this.q(".pr-help-goal").textContent = "The first race total over " + v.target + " that is also the higher one wins.";
        this.both(this.buildPlate);
        // The backs are on every card that is drawn: have them ready
        this.backs = v.racers.map(function (r) { return that.face(r.side === "LIGHT" ? "-1_1" : "-1_2", true); });
        this.buildRail();
        this.buildMap();
        this.helpDue = this.racing && stored("podraceHelp") !== "seen";
        // Where the help and the bet do not fit side by side, the bet comes first
        if (this.helpDue && !((v.decision || {}).bet && (window.innerWidth < 1000 || window.innerHeight < 560))) this.showHelp();
    };
    T.showHelp = function () { this.helpDue = false; this.q(".pr-help").hidden = false; };
    /** What the player painted their Podracer with (#2003); mine is always shown. */
    T.coat = function (r) { return r.you || this.looks !== false ? r.paint : null; };
    T.paint = function (r) { return PAINT[r.racerId] || PAINT.sebulba; };

    T.buildPlate = function (r, i) {
        var plate = clear(this.q(".pr-plate-" + i)), paint = this.paint(r), root = this.root;
        ["base", "edge", "mark", "ink"].forEach(function (k) { root.style.setProperty("--p" + i + "-" + k, paint[k]); });
        plate.setAttribute("aria-label", (r.you ? "Your Podracer: " : "") + r.name);
        var cam = el("button", "pr-cam"), img = el("img");
        img.src = r.pilot || r.pod || "";
        img.alt = "";
        cam.setAttribute("aria-label", "Show " + ((r.podracer || {}).title || "the Podracer"));
        cam.appendChild(img);
        if (r.podracer) this.inspectable(cam, { blueprintId: r.podracer.blueprintId, title: r.podracer.title, short: r.bonusText });
        plate.appendChild(cam);
        var body = el("div", "pr-id");
        body.appendChild(el("div", "pr-name", r.name));
        var who = r.you ? "You" : r.ai ? "" : r.seat, bonus = String(r.bonusText || "").split(";")[0];
        body.appendChild(el("div", "pr-seat", who + (who && bonus ? ": " : "") + bonus));
        body.appendChild(el("div", "pr-fuel"));
        body.appendChild(el("div", "pr-flags"));
        plate.appendChild(body);
        var total = el("div", "pr-score");
        total.appendChild(el("span", "pr-total", "0"));
        total.appendChild(el("span", "pr-lap", "Lap 1"));
        plate.appendChild(total);
    };

    T.drawPlates = function () {
        this.both(function (r, i) {
            var s = this.shown[r.seat] || {}, plate = this.q(".pr-plate-" + i), total = plate.querySelector(".pr-total"), text = number(s.total || 0);
            if (total.textContent !== text) {
                total.textContent = text;
                if (!this.skipping) this.replay(total, "pr-bump");
            }
            plate.querySelector(".pr-lap").textContent = "Lap " + L.lap(s.total, this.view.target) + " of 3";
            var fuel = clear(plate.querySelector(".pr-fuel")), n = s.force || 0;
            fuel.setAttribute("aria-label", "Force " + n);
            fuel.appendChild(el("span", null, "Force " + n));
            var cells = fuel.appendChild(el("i", "pr-cells"));
            cells.style.setProperty("--n", Math.min(8, n));
            var flags = clear(plate.querySelector(".pr-flags"));
            if (s.damaged) flags.appendChild(el("span", "pr-flag pr-flag-damaged", "Damaged"));
            if (s.noDraw) flags.appendChild(el("span", "pr-flag", "Jammed")).title = "Draws no race destiny next leg";
            plate.classList.toggle("pr-hurt", !!s.damaged);
        });
    };

    T.drawStacks = function () {
        var that = this;
        this.both(function (r, i) {
            var stack = this.q(".pr-stack-" + i), cards = (this.shown[r.seat] || {}).destinies || [];
            var key = cards.map(function (c) { return c.cardId + ":" + c.value; }).join() + "|" + stack.clientWidth;
            if (stack.dataset.key === key) return;
            stack.dataset.key = key;
            var had = {};
            stack.querySelectorAll(".pr-chip").forEach(function (n) { had[n.dataset.card] = true; });
            var first = !stack.childNodes.length && !this.playing;
            clear(stack);
            if (!cards.length) return;
            var wide = parseFloat(getComputedStyle(stack).getPropertyValue("--chip")) || 48;
            var step = Math.min(wide + 5, cards.length > 1 ? (stack.clientWidth - wide) / (cards.length - 1) : wide);
            cards.forEach(function (c, n) {
                var chip = el("button", "pr-chip" + (had[c.cardId] || first ? "" : " pr-chip-new"));
                chip.dataset.card = c.cardId;
                chip.style[i ? "right" : "left"] = Math.round(n * step) + "px";
                chip.style.zIndex = n + 1;
                chip.setAttribute("aria-label", c.title + ", race destiny " + number(c.value));
                chip.appendChild(that.face(c.blueprintId, false));
                chip.appendChild(el("b", null, number(c.value)));
                that.inspectable(chip, c);
                stack.appendChild(chip);
            });
        });
    };

    // The whole race as one bar: a cell for each point up to the one that wins
    T.buildRail = function () {
        var rail = clear(this.q(".pr-rail")), goal = this.view.target + 1, that = this;
        var head = el("div", "pr-rail-head");
        head.appendChild(el("span", "pr-leg"));
        head.appendChild(el("span", "pr-goal", "Over " + this.view.target + " wins"));
        rail.appendChild(head);
        var bars = el("div", "pr-bars");
        bars.style.setProperty("--cells", goal);
        this.both(function (r, i) {
            var bar = el("div", "pr-bar pr-bar-" + i);
            bar.appendChild(el("i"));
            bar.setAttribute("role", "progressbar");
            bar.setAttribute("aria-label", r.name + "'s race total");
            bar.setAttribute("aria-valuemin", 0);
            bar.setAttribute("aria-valuemax", goal);
            bars.appendChild(bar);
        });
        [1, 2].forEach(function (k) {
            var gate = el("span", "pr-lapgate", "Lap " + (k + 1));
            gate.style.left = k * 100 / L.LAPS + "%";
            bars.appendChild(gate);
        });
        bars.appendChild(el("span", "pr-lapgate pr-lapgate-end", "Finish"));
        rail.appendChild(bars);
        that.railBars = rail.querySelectorAll(".pr-bar");
    };

    T.buildMap = function () {
        var ns = "http://www.w3.org/2000/svg", svg = document.createElementNS(ns, "svg"), W = 220, H = 140, n = 240, i, p, d = "", course = (this.view.info && this.view.info.course) || [];
        function make(tag, attrs) { var e = document.createElementNS(ns, tag); for (var k in attrs) e.setAttribute(k, attrs[k]); svg.appendChild(e); return e; }
        svg.setAttribute("viewBox", "0 0 " + W + " " + H);
        for (i = 0; i <= n; i++) {
            p = L.trackPoint(i / n);
            d += (i ? "L" : "M") + (p.x * W).toFixed(1) + " " + (p.y * H).toFixed(1);
        }
        make("path", { d: d, "class": "pr-track" });
        make("path", { d: d, "class": "pr-track-line" });
        this.trackLength = null;
        this.marks = course.map(function (c, k) {
            var at = L.trackPoint(k / course.length), mark = make("circle", { cx: at.x * W, cy: at.y * H, r: 2.6, "class": "pr-mark" });
            var title = document.createElementNS(ns, "title");
            title.textContent = c.title;
            mark.appendChild(title);
            return mark;
        });
        this.tokens = this.view.racers.map(function (r, k) { return k; }).reverse().map(function (k) { return make("circle", { r: 6.5, "class": "pr-token pr-token-" + k }); }).reverse();
        this.mapSize = [W, H];
        clear(this.q(".pr-map")).appendChild(svg);
    };

    T.drawRail = function () {
        var v = this.view, that = this;
        this.q(".pr-leg").textContent = v.finished ? "Finished" : v.leg ? "Leg " + v.leg : "On the grid";
        this.both(function (r, i) {
            var total = (this.shown[r.seat] || {}).total || 0, done = L.progress(total, v.target), p = L.trackPoint(done);
            this.railBars[i].firstChild.style.transform = "scaleX(" + done + ")";
            this.railBars[i].setAttribute("aria-valuenow", total);
            this.tokens[i].style.transform = "translate(" + (p.x * this.mapSize[0] + (i ? 2 : -2)) + "px," + (p.y * this.mapSize[1]) + "px)";
        });
        this.marks.forEach(function (m, k) { m.setAttribute("class", "pr-mark" + (k === that.sector ? " pr-mark-on" : "")); });
        this.q(".pr-map").setAttribute("aria-label", "Course map: " + v.racers.map(function (r) { return r.name + ", lap " + L.lap((that.shown[r.seat] || {}).total, v.target); }).join("; "));
    };

    T.drawAll = function () {
        this.drawPlates();
        this.drawStacks();
        this.drawRail();
        this.drawHand();
        this.drawChoices();
    };

    /** The question to answer now, or null: none, answered already, or its pictures are still playing. */
    T.open = function () {
        var d = this.view && this.view.decision;
        return d && this.racing && !this.view.finished && d.id !== this.answered && !this.playing ? d : null;
    };

    T.optionButton = function (o, cls) {
        var that = this, button = el("button", "pr-btn " + (cls || ""));
        button.appendChild(el("span", "pr-btn-label", o.label || "Choose"));
        if (o.detail) button.appendChild(el("span", "pr-btn-detail", o.detail));
        if (o.cost) button.appendChild(el("span", "pr-btn-cost", o.cost));
        button.addEventListener("click", function (e) { e.stopPropagation(); that.decide(o); });
        return button;
    };

    T.drawHand = function () {
        var that = this, box = this.q(".pr-hand"), me = this.view.racers[0], hand = me.hand;
        var open = this.open(), places = L.places(open, hand || []);
        // Drawn again only when it changes: a button must not be replaced between a finger's touch and its lift
        var key = [open && open.id, this.racing].concat((hand || []).map(function (c) { return c.cardId; })).join();
        if (this.handKey === key) return;
        this.handKey = key;
        clear(box);
        box.hidden = !this.racing;
        if (!this.racing || !hand) return;
        box.style.setProperty("--count", hand.length);
        hand.forEach(function (c) {
            var options = places.hand[c.cardId] || [], card = el("div", "pr-pit" + (options.length ? " pr-can" : ""));
            var look = el("button", "pr-pit-card");
            look.setAttribute("aria-label", c.title + ". " + (c.short || "") + (c.cost ? " " + c.cost + "." : ""));
            look.appendChild(that.face(c.blueprintId, true));
            that.inspectable(look, c, function () { return (L.places(that.open(), hand).hand[c.cardId]) || []; });
            card.appendChild(look);
            card.appendChild(el("p", "pr-pit-text", c.short || ""));
            var foot = el("div", "pr-pit-foot");
            options.forEach(function (o) {
                var b = el("button", "pr-pit-play");
                b.appendChild(el("span", null, L.shortLabel(o)));
                if (o.cost) b.appendChild(el("small", null, o.cost.replace(/ Force$/, "")));
                b.setAttribute("aria-label", c.title + ": " + o.label + (o.cost ? ", " + o.cost : ""));
                b.title = o.label + (o.detail ? ": " + o.detail : "");
                b.addEventListener("click", function (e) { e.stopPropagation(); that.decide(o); });
                foot.appendChild(b);
            });
            if (!options.length) foot.appendChild(el("span", "pr-pit-cost", c.cost || ""));
            card.appendChild(foot);
            box.appendChild(card);
        });
        if (!hand.length) box.appendChild(el("p", "pr-empty", "No pit cards. You get one at each new lap."));
        this.fitHand();
    };

    /** The whole card is always in sight; what it does here stands beside it where there is room, else under it. */
    T.fitHand = function () {
        var box = this.q(".pr-hand"), n = box.querySelectorAll(".pr-pit").length;
        box.classList.toggle("pr-beside", n > 0 && window.innerHeight > 520 && box.clientWidth / n >= 230);
    };

    T.drawChoices = function () {
        var that = this, box = this.q(".pr-actions"), v = this.view, d = this.open(), places = L.places(d, v.racers[0].hand || []);
        var key = [d && d.id, !!this.playing, v.finished, this.answered, (v.decision || {}).id].join();
        if (this.choicesKey === key) return;
        this.choicesKey = key;
        clear(box);
        this.drawTray(d, places);
        this.root.classList.toggle("pr-asked", !!d);
        // Buttons on the cards go as soon as the question is answered
        if (!d) {
            this.handKey = null;
            this.root.querySelectorAll(".pr-pit-play").forEach(function (b) { b.disabled = true; });
            this.root.querySelectorAll(".pr-can").forEach(function (b) { b.classList.remove("pr-can"); });
        }
        if (v.finished) return;
        if (!this.racing) {
            box.appendChild(el("p", "pr-prompt", "You are watching this race."));
            return;
        }
        if (!d) {
            if (!this.playing) box.appendChild(el("p", "pr-prompt", this.answered != null && this.answered === (v.decision || {}).id ? "Racing…" : this.who(v.racers[1]) + " is choosing…"));
            return;
        }
        if (places.pick.length || d.bet) return;
        if (this.helpDue) this.showHelp();
        box.appendChild(el("p", "pr-prompt", (d.text || "").replace(/<[^>]*>/g, "")));
        if (places.draw) {
            var draw = this.optionButton(places.draw, "pr-btn-draw");
            draw.setAttribute("aria-keyshortcuts", "Space");
            draw.title = "Space or Enter";
            box.appendChild(draw);
        }
        places.ability.forEach(function (o) { box.appendChild(that.optionButton(o, "pr-btn-ability")); });
        places.buttons.forEach(function (o) { box.appendChild(that.optionButton(o, o.kind === "cancel" ? "pr-btn-main" : "")); });
        if (places.done) box.appendChild(this.optionButton(places.done, Object.keys(places.hand).length || places.ability.length ? "pr-btn-done" : "pr-btn-draw"));
    };

    /** A choice between cards that lie nowhere on the page yet: they are held up in the middle. */
    T.drawTray = function (d, places) {
        var that = this, tray = clear(this.q(".pr-tray"));
        tray.classList.toggle("pr-bet", !!(d && d.bet));
        if (d && d.bet) { this.drawBet(d, tray); return; }
        tray.hidden = !places.pick.length;
        if (tray.hidden) return;
        clear(this.q(".pr-stage"));
        tray.appendChild(el("h2", null, d.text));
        var row = tray.appendChild(el("div", "pr-tray-row"));
        places.pick.forEach(function (o) {
            var item = el("button", "pr-choice"), face = that.face(o.card.blueprintId, true);
            item.setAttribute("aria-label", o.label + (o.detail ? ". " + o.detail : ""));
            item.appendChild(face);
            if (o.card.value != null || o.card.printed != null) face.appendChild(el("b", "pr-pop", number(o.card.value != null ? o.card.value : o.card.printed)));
            item.appendChild(el("span", "pr-choice-label", o.label));
            if (o.detail) item.appendChild(el("span", "pr-choice-detail", o.detail));
            item.addEventListener("click", function () { that.decide(o); });
            row.appendChild(item);
        });
        places.buttons.concat(places.done || []).forEach(function (o) { tray.appendChild(that.optionButton(o)); });
    };

    /** The bet before the first leg, as at a sabacc table: the last bet is there already, one tap starts the race. */
    T.drawBet = function (d, tray) {
        var that = this, bet = d.bet, input = el("input", "pr-bet-box"), chips = el("div", "pr-bet-quick"), start = el("button", "pr-btn pr-btn-draw"), win = el("p", "pr-bet-win");
        var place = function () {
            var amount = Number(input.value);
            if (Math.floor(amount) !== amount || amount < bet.min || amount > bet.max) { win.textContent = "Bet from " + bet.min + " to " + bet.max + "."; return; }
            LastBet.set("podrace", amount);
            that.decide({ index: amount, kind: "bet" });
        };
        var show = function () {
            var amount = Number(input.value) || 0;
            clear(start).appendChild(el("span", "pr-btn-label", "Race for " + credits(amount)));
            win.textContent = "A win pays " + credits(LastBet.winnings(amount, bet.pays)) + ".";
            chips.childNodes.forEach(function (c) { c.setAttribute("aria-pressed", Number(c.dataset.amount) === amount ? "true" : "false"); });
        };
        tray.hidden = false;
        tray.appendChild(el("h2", null, "Your bet"));
        tray.appendChild(el("p", "pr-bet-balance", "You have " + credits(bet.balance)));
        LastBet.amounts(bet.min, bet.max, bet.balance).forEach(function (a) {
            var chip = el("button", "pr-btn pr-bet-chip", a.label);
            chip.dataset.amount = a.amount;
            chip.addEventListener("click", function () { input.value = a.amount; show(); });
            chips.appendChild(chip);
        });
        tray.appendChild(chips);
        input.type = "number";
        input.min = bet.min;
        input.max = bet.max;
        input.value = LastBet.get("podrace", bet.min, bet.max);
        input.setAttribute("aria-label", "Bet in credits");
        input.addEventListener("input", show);
        input.addEventListener("keydown", function (e) { if (e.key === "Enter") { e.preventDefault(); place(); } });
        start.addEventListener("click", place);
        var row = tray.appendChild(el("div", "pr-bet-row"));
        row.appendChild(input);
        row.appendChild(start);
        win.setAttribute("role", "status");
        tray.appendChild(win);
        show();
        start.focus({ preventScroll: true });
    };

    // ---- the finish
    T.showFinish = function () {
        this.sound.mood("over");
        if (this.over) return;
        this.over = true;
        var that = this, v = this.view, won = v.racers.filter(function (r) { return r.seat === v.winner; })[0], box = clear(this.q(".pr-finish"));
        this.root.classList.add("pr-ended");
        this.scene.release();
        this.scene.go(0.08);
        var title = !won ? "The race is over" : won.you ? "You win the Podrace" : this.who(won) + " wins the Podrace";
        box.appendChild(el("h2", null, title));
        if (won) {
            box.style.setProperty("--win", this.paint(won).base);
            box.style.setProperty("--win-ink", this.paint(won).ink);
        }
        var totals = v.racers.map(function (r) { return r.total || 0; }), legs = ", in " + v.leg + (v.leg === 1 ? " leg." : " legs.");
        if (v.left) box.appendChild(el("p", "pr-finish-line", v.left + " left the race."));
        else if (won && Math.abs(totals[0] - totals[1]) <= 3) box.appendChild(el("p", "pr-finish-line", "A photo finish: " + number(Math.max.apply(null, totals)) + " to " + number(Math.min.apply(null, totals)) + legs));
        else if (v.summary) box.appendChild(el("p", "pr-finish-line", / legs?\b/.test(v.summary) ? v.summary : v.summary.replace(/\.$/, "") + legs));
        var table = el("table"), head = table.createTHead().insertRow(), body = table.createTBody();
        ["", "Race total", "Race destinies", "Biggest race destiny"].forEach(function (t) { var th = el("th", null, t); th.scope = "col"; head.appendChild(th); });
        v.racers.forEach(function (r) {
            var s = L.summary(r), row = body.insertRow(), name = el("th", null, r.name + (that.people && !r.you ? " (" + r.seat + ")" : "")), best = el("td");
            name.scope = "row";
            row.appendChild(name);
            row.appendChild(el("td", "pr-finish-total", number(s.total)));
            row.appendChild(el("td", null, String(s.count)));
            if (s.best) {
                var show = el("button", "pr-best");
                show.appendChild(that.face(s.best.blueprintId, false));
                show.appendChild(el("span", null, number(s.best.value) + ", " + s.best.title));
                that.inspectable(show, s.best);
                best.appendChild(show);
            } else
                best.textContent = "None";
            row.appendChild(best);
        });
        box.appendChild(table);
        var stakes = v.stakes || {};
        if (this.racing && stakes.change != null && stakes.bet)
            box.appendChild(el("p", "pr-finish-stakes", (stakes.change < 0 ? "You lose " : "You win ") + credits(Math.abs(stakes.change)) + ". You have " + credits(stakes.balance) + "."));
        var links = el("div", "pr-finish-links"), again = el("a", "pr-btn pr-btn-draw", "Race again"), hall = el("a", "pr-btn", "Back to the Hall");
        again.href = this.people && this.racing ? ForTwo.again("podrace", this.gameId) : "hall.html?podrace=1";
        hall.href = "hall.html";
        if (!this.racing) again.textContent = "Start a race";
        links.appendChild(again);
        links.appendChild(hall);
        box.appendChild(links);
        if (window.Visitor) Visitor.ending(box, "podrace");
        box.hidden = false;
        this.q(".pr-help").hidden = true;
        again.focus({ preventScroll: true });
    };

    T.fatal = function (text) {
        // The server closes a finished race while its finish is still being played: the result is coming
        if (this.over || (this.view && this.view.finished)) return;
        this.over = true;
        this.root.classList.remove("pr-loading");
        this.root.classList.add("pr-ended");
        var box = clear(this.q(".pr-finish")), hall = el("a", "pr-btn pr-btn-draw", "Back to the Hall");
        box.appendChild(el("h2", null, text));
        hall.href = "hall.html";
        box.appendChild(hall);
        box.hidden = false;
        hall.focus();
    };

    // ---- chat, race log, players, menu
    T.startChat = function () {
        var that = this;
        this.chatBox = new ChatBoxUI("Game" + this.gameId, $("#chatBox"), GEMP_SERVER, false, function (players) {
            var box = clear(that.q(".pr-pane-players"));
            players.forEach(function (p) { box.appendChild(el("div", "pr-player", p)); });
            that.q(".pr-tab[data-tab='players']").textContent = "Players (" + players.length + ")";
        }, false, false, [], false);
        this.chatBox.chatUpdateInterval = 3000;
        this.chatBox.beginGameChat();
        var input = this.root.querySelector("#chatBox .chatTalk");
        if (input) { input.setAttribute("aria-label", "Write in the chat"); input.setAttribute("placeholder", "Write in the chat"); }
    };

    T.log = function (events) {
        var list = this.q(".pr-pane-log");
        events.forEach(function (e) {
            if (!e.text || e.type === "raced" || e.type === "force") return;
            list.appendChild(el("li", e.type === "leg" ? "pr-log-leg" : e.type === "say" ? "pr-log-say" : "", e.text));
        });
        list.scrollTop = list.scrollHeight;
    };

    T.panel = function (name, open) {
        var that = this;
        ["chat", "menu"].forEach(function (n) {
            var show = n === name && open;
            that.q(".pr-" + n).hidden = !show;
            that.q(".pr-tool-" + n).setAttribute("aria-expanded", show ? "true" : "false");
        });
        if (name === "chat" && open) {
            var log = this.q(".pr-pane-log"), lines = this.q(".chatMessages");
            log.scrollTop = log.scrollHeight;
            if (lines) lines.scrollTop = lines.scrollHeight;
        }
    };

    T.bindChrome = function () {
        var that = this, sound = this.sound, soundButton = this.q(".pr-tool-sound"), volume = this.q(".pr-volume");
        this.q(".pr-tool-chat").innerHTML = ICON.chat;
        this.q(".pr-tool-menu").innerHTML = ICON.menu;
        function showSound() {
            soundButton.innerHTML = sound.on() ? ICON.on : ICON.off;
            soundButton.setAttribute("aria-label", sound.on() ? "Mute the sound" : "Turn the sound on");
            volume.value = sound.muted ? 0 : sound.volume;
        }
        function wake() { sound.wake(); }
        document.addEventListener("pointerdown", wake);
        document.addEventListener("keydown", wake);
        soundButton.addEventListener("click", function () {
            sound.muted = sound.on();
            if (!sound.muted && !sound.volume) sound.volume = 40;
            sound.save();
            showSound();
        });
        volume.addEventListener("input", function () { sound.volume = Number(volume.value) || 0; sound.muted = false; sound.save(); showSound(); });
        showSound();
        var music = this.q(".pr-music");
        music.checked = sound.musicOn;
        music.addEventListener("change", function () { sound.musicOn = music.checked; sound.save(); });

        this.q(".pr-tool-chat").addEventListener("click", function () { that.panel("chat", that.q(".pr-chat").hidden); });
        this.q(".pr-tool-menu").addEventListener("click", function () { that.panel("menu", that.q(".pr-menu").hidden); });
        this.q(".pr-close").addEventListener("click", function () { that.panel("chat", false); that.q(".pr-tool-chat").focus(); });
        var tabs = this.root.querySelectorAll(".pr-tab");
        tabs.forEach(function (tab) {
            tab.addEventListener("click", function () {
                tabs.forEach(function (t) {
                    t.setAttribute("aria-selected", t === tab ? "true" : "false");
                    that.q(".pr-pane-" + t.dataset.tab).hidden = t !== tab;
                });
                that.panel("chat", true);
            });
        });

        var paces = this.root.querySelectorAll(".pr-pace button");
        function showPace() { paces.forEach(function (b) { b.setAttribute("aria-pressed", (b.dataset.pace === "fast") === that.fast ? "true" : "false"); }); that.root.classList.toggle("pr-fast", that.fast); }
        paces.forEach(function (b) { b.addEventListener("click", function () { that.fast = b.dataset.pace === "fast"; stored("podracePace", b.dataset.pace); showPace(); }); });
        showPace();
        var looks = this.q(".pr-looks");
        this.looks = looks.checked = PodraceScene.othersLooks();
        looks.addEventListener("change", function () {
            that.looks = PodraceScene.othersLooks(looks.checked);
            that.both(function (r, i) { that.scene.repaint(i, that.coat(r)); });
        });
        this.q(".pr-show-help").addEventListener("click", function () { that.panel("menu", false); that.q(".pr-help").hidden = false; });
        this.q(".pr-help-ok").addEventListener("click", function () { that.q(".pr-help").hidden = true; stored("podraceHelp", "seen"); });
        this.q(".pr-leave").addEventListener("click", function () { that.leave(); });

        // The help closes with a tap anywhere beside it
        document.addEventListener("pointerdown", function (e) {
            var help = that.q(".pr-help");
            if (help.hidden || help.contains(e.target)) return;
            help.hidden = true;
            stored("podraceHelp", "seen");
        });
        // Clicking the race skips ahead to where things stand
        this.root.addEventListener("click", function (e) {
            if (e.target.closest(".pr-dialog") && !e.target.closest(".pr-dialog-in")) { that.closeDialog(); return; }
            if (e.target.closest("button, a, input, .pr-panel, .pr-dialog, .pr-finish")) return;
            if (that.playing && that.view) that.skip();
            that.panel("", false);
        });
        document.addEventListener("keydown", function (e) { that.key(e); });
        document.addEventListener("visibilitychange", function () {
            sound.hush(document.hidden);
            if (document.hidden) { that.scene.stop(); if (that.playing) that.skip(); } else that.scene.start();
        });
    };

    T.key = function (e) {
        var on = document.activeElement, dialog = this.q(".pr-dialog");
        if (e.key === "Escape") {
            if (!dialog.hidden) this.closeDialog();
            else this.panel("", false);
            return;
        }
        if (!dialog.hidden && e.key === "Tab") { // stay inside the open card
            var stops = dialog.querySelectorAll("button"), last = stops[stops.length - 1];
            if (e.shiftKey && on === stops[0]) { last.focus(); e.preventDefault(); }
            else if (!e.shiftKey && on === last) { stops[0].focus(); e.preventDefault(); }
            return;
        }
        if ((e.key !== " " && e.key !== "Enter") || e.repeat || e.ctrlKey || e.altKey || e.metaKey || !dialog.hidden || !this.view) return;
        if (on && on !== document.body && /^(INPUT|TEXTAREA|SELECT|BUTTON|A)$/.test(on.tagName)) return;
        e.preventDefault();
        if (this.playing) { this.skip(); this.skippedAt = Date.now(); return; }
        var d = this.open(), draw = d && L.places(d, []).draw;
        // not straight after a skip: that key was for the pictures, not for the question behind them
        if (draw && Date.now() - (this.skippedAt || 0) > 350) this.decide(draw);
    };

    T.leave = function () {
        var that = this;
        if (!this.racing || !this.view || this.view.finished) { window.location.href = window.Visitor ? Visitor.hall() : "hall.html"; return; }
        var box = clear(this.q(".pr-dialog")), inner = el("div", "pr-dialog-in"), side = el("div", "pr-dialog-side");
        this.panel("", false);
        side.appendChild(el("h2", null, "Leave the race?"));
        side.appendChild(el("p", null, this.who(this.view.racers[1]) + " wins if you leave now" + ((this.view.stakes || {}).bet ? ", and you lose your bet of " + credits(this.view.stakes.bet) : "") + "."));
        var go = el("button", "pr-btn pr-btn-main", "Leave race"), stay = el("button", "pr-btn", "Stay");
        go.addEventListener("click", function () {
            go.disabled = true;
            that.over = true;
            var hall = function () { window.location.href = window.Visitor ? Visitor.hall() : "hall.html"; };
            that.comm.concede({ "0": hall, "403": hall, "404": hall, "410": hall }, hall);
            setTimeout(hall, 4000);
        });
        stay.addEventListener("click", function () { that.closeDialog(); });
        side.appendChild(go);
        side.appendChild(stay);
        inner.appendChild(side);
        box.appendChild(inner);
        box.setAttribute("aria-label", "Leave the race?");
        box.hidden = false;
        stay.focus();
    };

    PodraceTablePage.tools = { el: el, clear: clear, number: number, stored: stored };
    return PodraceTablePage;
})();

$(document).ready(function () {
    if (window.PodraceEight) return; // the race for up to eight builds on this page (podraceEight.js)
    window.podracePage = new PodraceTablePage();
    window.podracePage.start();
});
