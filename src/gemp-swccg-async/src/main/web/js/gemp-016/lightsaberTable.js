// The Lightsaber Combat page. A duel is a GEMP game: this page keeps the normal game connection (decisions, spectators,
// chat) and draws the duel from /lightsaber/view, which says what this viewer may see and everything that has happened.
// What happened is played in order (lightsaberLogic.js groups it); the numbers on screen follow the playing, and the
// state of the view is what they end at. The moving picture is lightsaberScene.js, the sounds lightsaberSound.js.
var LightsaberTablePage = (function () {
    var L = LightsaberLogic;
    // Those who fight without a lightsaber: the light of their power, and another one where the opponent's is nearly the same
    var TINT = { emperor: ["#a78bff", "#7fd6ff"], sidious: ["#6f9dff", "#d98bff"], yoda: ["#c8f59a", "#c8f59a"], vader: ["#ff2a2a", "#ff2a2a"] }, BARE = "#cfd8e6";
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
    function signed(n) { return (n < 0 ? "\u2212" : "+") + number(Math.abs(n)); }
    function plain(text) { return String(text || "").replace(/<[^>]*>/g, "").replace(/(^|[\s(])~(?=\w)/g, "$1"); }
    function credits(n) { return n + (n === 1 ? " credit" : " credits"); }

    function LightsaberTablePage() {
        this.gameId = getUrlParam("gameId");
        this.comm = new GempSwccgCommunication(GEMP_SERVER, function () { });
        this.root = document.getElementById("lightsaber");
        this.view = null;
        this.shown = null;
        this.lastEvent = null;      // id of the newest event played or skipped; null before the first view
        this.queue = [];
        this.playing = null;
        this.answered = null;
        this.fast = stored("lightsaberPace") === "fast";
        this.tracking = stored("lightsaberTracker") !== "off";
        this.tips = stored("lightsaberTips") !== "off";
        this.reduced = !!(window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches);
        this.sound = new LightsaberSound();
    }
    var T = LightsaberTablePage.prototype;

    T.q = function (sel) { return this.root.querySelector(sel); };
    T.both = function (fn) { for (var i = 0; i < 2; i++) if (this.view.duelists[i]) fn.call(this, this.view.duelists[i], i); };
    T.indexOf = function (seat) { return this.view.duelists.findIndex(function (d) { return d.seat === seat; }); };
    T.at = function (seat) { return this.shown.seats[seat] || {}; };
    T.colour = function (d) {
        var tint = TINT[d.duelistId], other = this.view.duelists[1 - this.indexOf(d.seat)] || {};
        if (d.blade || this.blades[d.seat]) return d.blade || this.blades[d.seat];
        return !tint ? BARE : other.blade && L.alike(other.blade, tint[0]) ? tint[1] : tint[0];
    };
    /** The sound of a duelist's attack. */
    T.swingOf = function (d) { return !L.armed(d) && L.powerOf(d) === "lightning" ? "lightning" : "swing"; };

    T.start = function () {
        var that = this, sound = this.sound;
        this.scene = new LightsaberScene(this.q(".ls-canvas"), { reduced: this.reduced,
            onFrame: function (x, y, long) { that.follow(x, y, long); }, onStrain: function (lit, tension) { sound.strain(lit, tension); } });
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

    /** Where the duel stands between the panels: the stylesheet moves the panels, this moves the duel. */
    T.layout = function () {
        var w = window.innerWidth, h = window.innerHeight, scene = this.scene;
        this.phone = w <= 640 && h > w;
        this.flat = h <= 520;
        if (this.phone) scene.setView({ x: 0.5, y: 0.295, blade: 0.4, wide: 0.62, body: 0.3, feet: 0.55, side: 0.13, swing: 0.11 });
        else if (this.flat) scene.setView({ x: 0.5, y: 0.33, blade: 0.6, wide: 0.3, body: 0.74, feet: 0.84, side: 0.2, swing: 0.1 });
        else scene.setView({ x: 0.5, y: w < 1100 ? 0.33 : 0.375, blade: 0.52, wide: 0.4, body: w < 1100 ? 0.5 : 0.62, feet: w < 1100 ? 0.7 : 0.79, side: w < 1100 ? 0.19 : 0.2, swing: 0.12 });
        scene.resize();
        if (this.view) { this.fitHand(); if (this.flat) this.liftRow(); }
    };

    /** The two numbers and the words under them ride on the crossing. */
    T.follow = function (x, y, long) {
        var w = window.innerWidth, off = Math.max(this.phone ? 62 : 84, long * 0.33), edge = this.phone ? 40 : 90;
        var put = function (node, a, b) { node.style.transform = "translate(" + a.toFixed(1) + "px," + b.toFixed(1) + "px)"; };
        this.nums = this.nums || [this.q(".ls-num-0"), this.q(".ls-num-1"), this.q(".ls-verdict")];
        put(this.nums[0], Math.max(edge, x - off), y);
        put(this.nums[1], Math.min(w - edge, x + off), y);
        put(this.nums[2], x + (w / 2 - x) * 0.4, y + long * 0.24);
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
            "401": function () { that.fatal("Your sign-in has ended. Sign in again, then reopen the duel from the Hall."); },
            "403": function () { that.fatal("This duel is private."); },
            "404": function () { that.fatal("This duel is over."); },
            "409": function () { that.fatal("This duel is open in another window."); },
            "410": function () { that.fatal("You were away too long and the duel let you go. Reopen it from the Hall."); }
        };
    };
    T.refresh = function () {
        var that = this;
        if (this.refreshing) { this.refreshAgain = true; return; }
        this.refreshing = true;
        $.ajax({
            type: "GET",
            url: GEMP_SERVER + "/lightsaber/view/" + encodeURIComponent(this.gameId),
            cache: false,
            timeout: 20000,
            data: { participantId: getUrlParam("participantId") },
            dataType: "json",
            success: function (view) {
                that.refreshing = false;
                if (that.lost) { that.lost = false; that.call("Back in the duel."); }
                if (view && view.duelists && view.duelists.length) that.take(view);
                if (that.refreshAgain) { that.refreshAgain = false; that.refresh(); }
            },
            error: function (xhr) {
                that.refreshing = false;
                if (xhr && xhr.status === 403) that.fatal("This duel is private.");
                else if (xhr && xhr.status === 404 && !that.over) that.fatal("This duel is over.");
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
        this.stacking = option.kind === "stack";
        if (this.stacking) this.returnCard(option);
        this.answer(String(option.index));
    };
    /** A card on its way from hand to the Used Pile, over the card on table that allows it. */
    T.returnCard = function (option) {
        var hand = this.q(".ls-card[data-card='" + Number((option.card || {}).cardId) + "'] .ls-face"), to = this.q(".ls-row-0 .ls-terminal") || this.q(".ls-use");
        if (!hand || !to || this.reduced || !hand.animate) return;
        var a = hand.getBoundingClientRect(), b = to.getBoundingClientRect(), ghost = hand.cloneNode(true);
        ghost.classList.add("ls-ghost");
        ghost.style.left = a.left + "px"; ghost.style.top = a.top + "px"; ghost.style.width = a.width + "px";
        this.root.appendChild(ghost);
        hand.closest(".ls-card").style.visibility = "hidden";
        ghost.animate([{ transform: "none" }, { transform: "translate(" + (b.left + b.width / 2 - a.left - a.width / 2) + "px," + (b.top + b.height / 2 - a.top - a.height / 2) + "px) scale(0.5)", opacity: 0.3 }], { duration: 320, easing: "cubic-bezier(.4,0,.7,1)", fill: "forwards" });
        setTimeout(function () { ghost.remove(); }, 330);
    };
    T.answer = function (value) {
        var that = this, decision = this.view.decision;
        if (!decision || this.answered === decision.id) return;
        this.answered = decision.id;
        this.sound.play("tick");
        this.closeDialog();
        this.zoom(null);
        this.q(".ls-help").hidden = true; // out of the way of the duel; the menu has it
        this.drawChoices();
        this.comm.gameDecisionMade(decision.id, value, this.channelNumber, function (xml) {
            that.readChannel(xml);
            that.refresh();
        }, this.gameErrorMap(function () {
            // Not heard: ask again, unless the answer did arrive and the duel has gone on
            setTimeout(function () { that.answered = null; that.refresh(); }, 1500);
        }));
    };

    // ---- a new view: play what is new, end at what it says
    T.take = function (view) {
        var first = this.lastEvent === null, that = this;
        L.withOptions(view.decision);
        this.view = view;
        if (first) {
            this.dress();
            this.queue = document.hidden ? [] : L.firstBeats(view);
            this.shown = this.queue.length ? L.shownAtStart(view) : L.shownFrom(view);
            this.root.classList.remove("ls-loading");
            this.reach(true);
            if (!this.queue.length && view.phase !== "start") this.scene.ignite(true, true);
        } else
            this.queue = this.queue.concat(L.beats(L.pending(view.events, this.lastEvent)));
        this.log(L.pending(view.events, this.lastEvent || 0));
        this.lastEvent = Math.max(L.newestId(view.events), this.lastEvent || 0);
        if (view.decision && view.decision.id !== this.asked) {
            this.asked = view.decision.id;
            // A question never waits long behind the pictures
            clearTimeout(this.askTimer);
            this.askTimer = setTimeout(function () { if (that.playing) that.skip(); }, this.fast ? 5000 : 9000);
        }
        if (document.hidden || this.queue.length > 24) this.skip();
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
        at(1, function () { beat.events.forEach(function (e) { that.applied(e); }); });
        steps.sort(function (a, b) { return a.at - b.at; }); // two duelists' steps run through each other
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

    /** A click on the duel, or a key: straight to where things stand. */
    T.skip = function () {
        var that = this;
        clearTimeout(this.timer);
        this.skipping = true;
        if (this.playing) this.playing.steps.forEach(function (s) { that.runStep(s); });
        this.playing = null;
        this.queue.forEach(function (beat) {
            beat.events.forEach(function (e) { that.applied(e); });
        });
        this.queue = [];
        this.skipping = false;
        clear(this.q(".ls-stage"));
        this.settle();
    };

    /** The numbers on screen after one event; every event counts once. */
    T.applied = function (e) {
        if (e.done) return;
        e.done = true;
        this.heatAt = e.id;
        L.apply(this.shown, e, this.view);
        if (this.skipping) return;
        this.reach(false);
        this.drawPlates();
        this.drawNumbers();
        this.drawTrackers();
    };

    /** Nothing left to play: what is on screen is what the view says. */
    T.settle = function () {
        if (!this.view) return;
        clearTimeout(this.askTimer);
        this.shown = L.shownFrom(this.view);
        this.scene.rest();
        this.reach(false);
        if (this.view.phase !== "start") this.scene.ignite(true);
        this.both(function (d, i) { if (!L.armed(d)) this.scene.disarm(i, "force", false); });
        this.drawAll();
        if (this.view.finished) this.showFinish();
    };

    /** The crossing and the site of the scene, from what is on screen. */
    T.reach = function (now) {
        var v = this.view, s = this.shown, st = L.standing(s, v.duelists[0].seat, (v.duelists[1] || {}).seat), sites = (v.info && v.info.sites) || [];
        this.scene.setPush(st.push, now);
        this.scene.setHeat(s.attack && !s.ended ? Math.min(1, L.heat(v, this.queue.length || this.playing ? this.heatAt : null) / 2) : 0);
        this.scene.cross(!!s.attack && !s.ended);
        if (!sites.length || s.site === this.site) return;
        this.site = s.site;
        if (this.scene.setSite(s.site, now, this.wipeColour) && !now) this.sound.play("sweep");
        this.drawPlace();
    };

    T.replay = function (node, cls) { node.classList.remove(cls); void node.offsetWidth; node.classList.add(cls); };

    // ---- how each group plays. The moments are shares of its length.
    T.beatOther = function (events, at) { var that = this; at(0, function () { if (events[0].text && !/^\w+$/.test(events[0].text)) that.call(events[0].text); }); };

    T.beat_bet = function (events, at) {
        var that = this;
        at(0, function () { that.lightUp(); that.applied(events[0]); });
    };
    T.lightUp = function () {
        if (this.burning) return;
        this.burning = true;
        this.scene.ignite(true);
        this.sound.play("ignite");
    };

    T.beat_initiative = function (events, at) {
        var that = this, e = events[0], flips = [], best = Math.max.apply(null, L.cardsOf(e).map(function (c) { return c.value != null ? c.value : c.printed; }));
        at(0, function () {
            that.lightUp();
            clear(that.q(".ls-stage"));
            L.cardsOf(e).slice(0, 2).forEach(function (card, k) {
                var i = card.seat ? that.indexOf(card.seat) : k;
                flips.push(that.lay(Math.max(0, i), [card])[0]);
            });
            that.sound.play("flip");
        });
        at(0.22, function () { flips.forEach(function (f) { f.classList.add("ls-up"); }); that.sound.play("flip"); });
        at(0.4, function () {
            L.cardsOf(e).slice(0, 2).forEach(function (card, k) {
                var n = card.value != null ? card.value : card.printed;
                flips[k].appendChild(el("b", "ls-pop", number(n)));
                if (n < best) flips[k].classList.add("ls-out");
            });
            that.call(e.text);
            that.sound.play("tick");
        });
        at(1, function () { clear(that.q(".ls-stage")); });
    };

    /** The first cards of your Reserve Deck, in the order they come: turned up one by one, then off into the tracker. */
    T.beat_look = T.beat_peek = function (events, at) {
        var that = this, e = events.filter(function (x) { return L.cardsOf(x).length; })[0], cards = L.cardsOf(e), theirs = e.type === "peek", i = Math.max(0, this.indexOf(theirs ? e.target : e.seat)), flips = [], look;
        at(0, function () {
            that.zoom(null);
            that.call("");
            look = el("div", "ls-look ls-side-" + i);
            look.appendChild(el("p", "ls-look-name", theirs ? L.called(that.view.duelists[i]) + "'s next cards" : "Remember these: they come in this order"));
            var fan = look.appendChild(el("div", "ls-fan"));
            fan.style.setProperty("--count", cards.length);
            cards.forEach(function (c, k) {
                var f = that.flipCard(c, that.view.duelists[i].side), away = k - (cards.length - 1) / 2;
                f.style.setProperty("--away", away);
                f.style.setProperty("--drop", away * away);
                fan.appendChild(f);
                flips.push(f);
            });
            clear(that.q(".ls-stage")).appendChild(look);
            that.sound.play("flip");
        });
        cards.forEach(function (c, k) {
            at(0.07 + 0.3 * k / cards.length, function () {
                flips[k].classList.add("ls-up");
                flips[k].appendChild(el("b", "ls-pop", number(L.destinyOf(c))));
                that.sound.play("flip");
            });
        });
        at(0.8, function () {
            var strip = that.root.querySelectorAll(theirs ? ".ls-peek .ls-tile" : ".ls-tracker .ls-next"), to = strip.length ? null : that.q(theirs ? ".ls-plate-1" : ".ls-actions");
            look.classList.add("ls-look-gone");
            that.sound.play("sweep");
            if (that.skipping || that.reduced) return;
            flips.forEach(function (f, k) {
                var a = f.getBoundingClientRect(), b = (to || strip[Math.min(k, strip.length - 1)]).getBoundingClientRect();
                if (f.animate) f.animate([{ translate: "0 0", scale: 1, opacity: 1 }, { translate: (b.left + b.width / 2 - a.left - a.width / 2) + "px " + (b.top + b.height / 2 - a.top - a.height / 2) + "px", scale: to ? 0.2 : b.width / a.width, opacity: to || k >= strip.length ? 0 : 1 }],
                    { duration: L.time(e.type, that.fast) * 0.15, delay: k * 12, easing: "cubic-bezier(.5,0,.4,1)", fill: "forwards" });
            });
        });
        at(0.98, function () { events.forEach(function (x) { that.applied(x); }); });
        at(1, function () {
            clear(that.q(".ls-stage"));
            // what was said just before was hidden behind the cards
            if (that.lastSaid && Date.now() - that.lastSaid.at < 6000) that.say(that.lastSaid.e);
        });
    };
    T.beat_lookAway = function (events, at) {
        var that = this;
        at(0, function () {
            var n = events[0].count || 8;
            that.call(events.length > 1 ? "Both look at the top " + n + " cards of their Reserve Decks." : events[0].text);
            events.forEach(function (e) { that.applied(e); });
        });
    };

    T.beat_round = function (events, at) {
        var that = this, e = events[0];
        at(0, function () {
            clear(that.q(".ls-stage"));
            that.lightUp();
            that.applied(e);
            that.scene.rest();
            that.drawRows();
            that.replay(that.q(".ls-place"), "ls-place-in");
            if (e.text && !/^round \d+\.?$/i.test(e.text)) that.call(e.text.replace(/^round \d+\.\s*/i, ""));
        });
    };
    T.beat_exchange = function (events, at) {
        var that = this;
        at(0, function () { that.scene.rest(); that.applied(events[0]); that.drawRows(); that.drawPlace(); });
    };
    T.beat_combatCard = function (events, at) {
        var that = this;
        events.forEach(function (e, k) {
            at(0.35 * k, function () { that.applied(e); that.drawRows(); that.drawHand(); that.sound.play("flip"); });
        });
    };
    T.beat_tookCard = function (events, at) {
        var that = this;
        at(0, function () { that.call(events[0].text); that.applied(events[0]); that.sound.play("flip"); });
    };

    T.beat_attack = function (events, at) {
        var that = this, e = events[0], i = this.indexOf(e.seat);
        at(0, function () {
            that.applied(e);
            that.drawRows();
            that.scene.attack(i);
            that.sound.play(that.swingOf(that.view.duelists[i]));
            that.kindBanner(e, i);
        });
        at(0.3, function () { that.scene.clang(0.8); that.sound.play("clash"); });
        at(0.96, function () { clear(that.q(".ls-stage")); });
    };
    T.beat_riposte = function (events, at) {
        var that = this, e = events[0], i = Math.max(0, this.indexOf(e.seat)), d = this.view.duelists[i];
        at(0, function () {
            that.applied(e);
            that.drawRows();
            that.call("");
            that.scene.riposte(i);
            that.sound.play(that.swingOf(d));
            var box = el("div", "ls-banner ls-back-at ls-side-" + i);
            clear(that.q(".ls-stage"));
            box.appendChild(el("b", null, L.called(d) + (d.you ? " strike back" : " strikes back")));
            that.q(".ls-stage").appendChild(box);
        });
        at(0.42, function () { that.scene.clang(1); that.sound.play("clash"); });
        at(0.96, function () { clear(that.q(".ls-stage")); });
    };

    /**
     * The extra destiny: Force leaves the gauge and runs into the blade, the destiny it draws turns up and is driven
     * into the total, and the crossing swings. Drawn against a strike it goes to the attacker's total, which it lowers.
     */
    T.beat_press = function (events, at) {
        var that = this, e = events[0], more = events[1], i = Math.max(0, this.indexOf(e.seat)), card = more && L.cardsOf(more)[0], parry = !!more && more.type === "bonus" && more.seat !== e.seat;
        var into = parry ? 1 - i : i, value = more ? more.value : null, flip = null;
        at(0, function () {
            clear(that.q(".ls-stage"));
            that.call("");
            var gauge = that.q(".ls-plate-" + i + " .ls-pips").getBoundingClientRect();
            that.spend(i, e.amount || 0);
            that.applied(e);
            that.scene.setHeat(Math.min(1, L.heat(that.view, e.id) / 2));
            that.scene.charge(i, gauge.left + gauge.width / 2, gauge.top + gauge.height / 2, Math.min(4, e.amount || 1));
            that.sound.play("charge");
            var slot = el("div", "ls-press ls-side-" + i);
            slot.appendChild(el("p", "ls-press-name", that.drawsMore(i, parry)));
            if (card) slot.appendChild(flip = that.flipCard(card, that.view.duelists[i].side));
            that.q(".ls-stage").appendChild(slot);
            if (flip) that.fly(flip, that.topOf(i, 0), 240, "in");
        });
        at(0.34, function () { if (flip) flip.classList.add("ls-up"); that.sound.play("flip"); });
        if (value != null) at(0.47, function () {
            if (!flip) return;
            flip.appendChild(el("b", "ls-pop", signed(value)));
            if (card.printed != null && Math.abs(value) !== card.printed) flip.appendChild(el("span", "ls-note", "Destiny " + number(card.printed) + " " + signed(Math.abs(value) - card.printed)));
        });
        at(0.68, function () { if (flip) that.fly(flip.querySelector(".ls-pop"), that.q(".ls-num-" + into), 170, "out"); });
        at(0.78, function () {
            if (more) that.applied(more);
            that.scene.impulse(i, 700);
            that.scene.impulse(1 - i, -520);
            that.scene.clang(1);
            that.sound.play("drive");
            that.drawRows();
            if (flip) flip.classList.add("ls-away");
        });
        at(1, function () { clear(that.q(".ls-stage")); });
    };
    T.drawsMore = function (i, against) {
        var d = this.view.duelists[i];
        return L.called(d) + (d.you ? " draw" : " draws") + (against ? " against the strike" : " 1 more destiny");
    };
    /**
     * A feint: the extra destiny is a low one. It flashes, their highest destiny is struck out (or, in a strike, their
     * defense value drops), and it is said in words what it did.
     */
    T.beat_feint = function (events, at) {
        // the view may come between two of these events: then the first or the last one is not here
        var find = function (type) { return events.filter(function (x) { return x.type === type; })[0]; };
        var that = this, e = find("press"), f = find("feint"), gone = find("removed"), i = Math.max(0, this.indexOf(f.seat)), card = L.cardsOf(f)[0], strike = f.need != null, flip = null, slot;
        var j = gone ? Math.max(0, this.indexOf(gone.seat)) : (this.shown.attack || {}).lowerWins ? i : 1 - i, n = f.value;
        var lost = gone ? L.cardsOf(gone)[0] : (this.at(this.view.duelists[j].seat).destinies || []).filter(function (d) { return !strike && !d.canceled && d.value === n; })[0];
        at(0, function () {
            clear(that.q(".ls-stage"));
            that.call("");
            var gauge = that.q(".ls-plate-" + i + " .ls-pips").getBoundingClientRect();
            if (e) {
                that.spend(i, e.amount || 0);
                that.applied(e);
                that.scene.charge(i, gauge.left + gauge.width / 2, gauge.top + gauge.height / 2, Math.min(4, e.amount || 1));
                that.sound.play("charge");
            }
            slot = el("div", "ls-press ls-feint ls-side-" + i);
            slot.appendChild(el("p", "ls-press-name", that.drawsMore(i, ((that.shown.attack || {}).kind === "strike") && !strike)));
            if (card) slot.appendChild(flip = that.flipCard(card, that.view.duelists[i].side));
            that.q(".ls-stage").appendChild(slot);
            if (flip) that.fly(flip, that.topOf(i, 0), 240, "in");
        });
        at(0.17, function () { if (flip) flip.classList.add("ls-up"); that.sound.play("flip"); });
        at(0.25, function () { if (flip) flip.appendChild(el("b", "ls-pop", number(card.printed != null ? card.printed : card.value))); });
        at(0.36, function () {
            if (flip) flip.classList.add("ls-flash");
            slot.appendChild(el("p", "ls-feint-word", "Feint!"));
            var whose = that.view.duelists[j].you ? "your" : "their";
            slot.appendChild(el("p", "ls-feint-does", strike ? (whose === "your" ? "Your" : "Their") + " defense is " + number(n) + " less" : "Cancels " + whose + " " + number(n)));
            that.sound.play("feint");
        });
        at(0.5, function () {
            var chip = lost && that.chip(lost.cardId);
            if (chip) chip.classList.add("ls-slashed", "ls-struck");
            if (!strike) { that.sound.play("cut"); return; }
            var drop = el("span", "ls-gain ls-drop", signed(-n));
            that.q(".ls-num-" + j).appendChild(drop);
            setTimeout(function () { drop.remove(); }, 1100);
        });
        at(0.6, function () {
            that.applied(f);
            if (gone) that.applied(gone);
            that.scene.impulse(i, 700);
            that.scene.impulse(1 - i, -520);
            that.scene.clang(1);
            that.sound.play("drive");
        });
        at(0.93, function () { that.drawRows(); if (flip) flip.classList.add("ls-away"); });
        at(1, function () { clear(that.q(".ls-stage")); });
    };
    /** From now on the lower total wins this attack: said large, and it stays under the crossing. */
    T.beat_lowerWins = function (events, at) {
        var that = this, e = events[0], i = Math.max(0, this.indexOf(e.seat));
        at(0, function () {
            that.call("");
            that.applied(e);
            var box = el("div", "ls-banner ls-lower-banner ls-side-" + i);
            clear(that.q(".ls-stage"));
            box.appendChild(el("b", null, "The lower total wins"));
            box.appendChild(el("span", null, "in this lightsaber combat"));
            that.q(".ls-stage").appendChild(box);
            that.scene.impulse(0, -420);
            that.scene.impulse(1, -420);
            that.sound.play("feint");
        });
        at(0.97, function () { clear(that.q(".ls-stage")); });
    };
    // Cards moved in or between the piles
    T.beat_arranged = T.beat_onTop = T.beat_under = T.beat_paid = function (events, at) {
        var that = this, e = events[0], strip = this.indexOf(e.seat) ? ".ls-peek" : ".ls-strip";
        at(0, function () {
            that.call(e.text);
            that.applied(e);
            that.sound.play("flip");
            var n = that.q(strip);
            if (n) that.replay(n, "ls-cycles");
        });
    };
    /** The top card of a Reserve Deck goes to the Used Pile: whatever was lined up is broken. */
    T.beat_rattle = function (events, at) {
        var that = this, e = events[0];
        if (L.cardsOf(e).length) this.showCard(e, at); else at(0, function () { that.call(e.text); that.sound.play("flip"); });
        at(0.45, function () { that.applied(e); that.sound.play("cut"); });
    };
    /** Force on its way out of the gauge. */
    T.spend = function (i, n) {
        if (this.skipping || !n) return;
        var box = this.q(".ls-plate-" + i + " .ls-fuel"), note = el("span", "ls-spent", "\u2212" + n);
        this.q(".ls-plate-" + i).appendChild(note);
        note.style.top = box.offsetTop + "px";
        setTimeout(function () { note.remove(); }, 1000);
    };
    T.beat_activate = function (events, at) {
        var that = this;
        at(0, function () {
            that.sound.play("flip");
            events.forEach(function (e) {
                that.applied(e);
                var i = Math.max(0, that.indexOf(e.seat));
                that.replay(that.q(".ls-plate-" + i + " .ls-pips"), "ls-fills");
            });
            var other = events.filter(function (e) { return that.indexOf(e.seat) === 1; })[0];
            if (other && other.amount) that.call(other.text);
        });
    };
    T.beat_stacked = function (events, at) {
        var that = this;
        at(0, function () {
            var back = that.tips && L.comesBack(that.view, events[0]);
            that.call(back || events[0].text, !!back);
            that.applied(events[0]);
            that.sound.play("flip");
        });
    };
    T.beat_recirculate = function (events, at) {
        var that = this;
        at(0, function () {
            events.forEach(function (e) { that.applied(e); });
            that.sound.play("flip");
            [that.q(".ls-strip"), that.q(".ls-peek")].forEach(function (n) { if (n) that.replay(n, "ls-cycles"); });
        });
    };
    T.beat_scheme = function (events, at) {
        var that = this, e = events[0];
        at(0, function () { that.call(e.text); that.sound.play("flip"); that.applied(e); that.drawRows(); });
    };
    T.kindBanner = function (e, i) {
        var d = this.view.duelists[i], box = el("div", "ls-banner ls-side-" + i), lightning = e.kind === "strike" && this.swingOf(d) === "lightning";
        clear(this.q(".ls-stage"));
        box.appendChild(el("b", null, lightning ? "Force lightning" : L.KIND_NAME[e.kind] || "Attack"));
        box.appendChild(el("span", null, L.called(d) + (e.kind === "strike" ? " strike" : " attack") + (d.you ? "" : "s")));
        this.q(".ls-stage").appendChild(box);
    };

    T.beat_canceledAttack = function (events, at) {
        var that = this, e = events[0];
        at(0, function () {
            that.call(e.text);
            that.applied(e);
            that.scene.partBoth();
            that.sound.play("clash");
        });
    };

    /** Lays cards face down by a duelist; they are turned with the class ls-up. */
    T.lay = function (i, cards) {
        var that = this, slot = el("div", "ls-slot ls-slot-" + i), side = this.view.duelists[i].side;
        slot.dataset.cards = Math.min(4, cards.length);
        var flips = cards.map(function (card) { var f = that.flipCard(card, side); slot.appendChild(f); return f; });
        this.q(".ls-stage").appendChild(slot);
        flips.forEach(function (f, k) {
            var spots = that.root.querySelectorAll(".ls-row-" + i + " .ls-down");
            that.fly(f, cards[k].source === "combat" && spots[k] ? spots[k] : that.topOf(i, k), 330, "in");
        });
        return flips;
    };

    /** Where the next card of a duelist's Reserve Deck is on the page. */
    T.topOf = function (i, k) {
        var next = this.deckOf(i) && (i ? this.root.querySelectorAll(".ls-peek .ls-tile") : this.root.querySelectorAll(".ls-tracker .ls-next"));
        return (next && next[k || 0]) || this.q(".ls-plate-" + i);
    };

    T.beat_draw = function (events, at) {
        var that = this, draws = events.filter(function (e) { return e.type === "draw"; }), rest = events.filter(function (e) { return e.type !== "draw"; });
        var laid = draws.map(function (e) { return { e: e, i: Math.max(0, that.indexOf(e.seat)), flips: [] }; });
        at(0, function () {
            clear(that.q(".ls-stage"));
            laid.forEach(function (d) { d.flips = that.lay(d.i, d.e.cards || []); });
            that.sound.play("flip");
        });
        [0, 1, 2, 3].forEach(function (k) {
            if (!laid.some(function (d) { return (d.e.cards || [])[k]; })) return;
            at(0.17 + 0.09 * k, function () { laid.forEach(function (d) { if (d.flips[k]) d.flips[k].classList.add("ls-up"); }); that.sound.play("flip"); });
            at(0.25 + 0.09 * k, function () {
                laid.forEach(function (d) {
                    if (!d.flips[k]) return;
                    var c = d.e.cards[k], more = c.value - c.printed;
                    d.flips[k].appendChild(el("b", "ls-pop", number(c.source === "left" ? c.printed : c.value)));
                    if (c.canceled) { d.flips[k].classList.add("ls-out"); d.flips[k].appendChild(el("span", "ls-note", "Not used")); }
                    else if (more) d.flips[k].appendChild(el("span", "ls-note", "Destiny " + number(c.printed) + " " + signed(more)));
                    else if (c.source === "combat") d.flips[k].appendChild(el("span", "ls-note", "Combat card"));
                });
            });
        });
        at(0.47, function () {
            laid.forEach(function (d) {
                d.flips.forEach(function (f) { var pop = f.querySelector(".ls-pop"); if (pop && !f.classList.contains("ls-out")) that.fly(pop, that.q(".ls-num-" + d.i), 250, "out"); });
            });
        });
        at(0.58, function () {
            draws.forEach(function (e) { that.applied(e); });
            that.root.querySelectorAll(".ls-stage .ls-pop").forEach(function (p) { p.remove(); });
            that.scene.clang(0.7);
            that.sound.play("clash");
        });
        rest.forEach(function (e, k) {
            at(0.68 + 0.14 * k / Math.max(1, rest.length - 1), function () { that.extraPop(e); that.applied(e); });
        });
        at(0.88, function () { laid.forEach(function (d) { d.flips.forEach(function (f) { f.classList.add("ls-away"); }); }); that.drawRows(); });
        at(1, function () { clear(that.q(".ls-stage")); });
    };

    /** A number that joins a total from elsewhere: power, ability, a bonus. */
    T.extraPop = function (e) {
        if (this.skipping) return;
        var i = Math.max(0, this.indexOf(e.seat)), at = (this.at(e.seat).extras || []).length;
        var name = e.label || ((this.view.duelists[i].extras || [])[at] || {}).label;
        if (!name || !e.label && (this.view.duelists[i].extras[at] || {}).value !== e.value) name = e.type === "base" ? (/ability/i.test(e.text || "") ? "Ability" : "Power") : "Bonus";
        var node = el("span", "ls-gain ls-gain-" + i, name + " " + (e.type === "base" ? number(e.value) : signed(e.value || 0)));
        this.q(".ls-num-" + i).appendChild(node);
        setTimeout(function () { node.remove(); }, 1100);
        this.sound.play("tick");
    };
    T.beat_base = T.beat_bonus = function (events, at) {
        var that = this, e = events[0];
        at(0, function () { if (e.type === "bonus") that.call(e.text); if (e.value != null) that.extraPop(e); });
        at(0.3, function () { that.applied(e); that.drawRows(); that.scene.clang(0.6); that.sound.play("clash"); });
    };
    T.beat_note = function (events, at) {
        var that = this;
        at(0, function () { that.call(events[0].text); that.applied(events[0]); });
    };
    T.beat_bonusCard = function (events, at) {
        var that = this, e = events[0];
        this.showCard(e, at, function (big) { big.appendChild(el("b", "ls-pop", number(Math.abs(e.value)))); that.sound.play("tick"); });
        at(0.8, function () { that.extraPop(e); that.applied(e); that.drawRows(); that.scene.clang(0.7); that.sound.play("clash"); });
    };
    T.beat_added = function (events, at) {
        var that = this, e = events[0], i = Math.max(0, this.indexOf(e.seat)), cards = L.cardsOf(e), flips = [];
        at(0, function () { clear(that.q(".ls-stage")); that.call(e.text); flips = that.lay(i, cards); that.sound.play("flip"); });
        at(0.25, function () { flips.forEach(function (f, k) { f.classList.add("ls-up"); f.appendChild(el("b", "ls-pop", number(cards[k].value != null ? cards[k].value : e.value))); }); });
        at(0.62, function () { flips.forEach(function (f) { that.fly(f.querySelector(".ls-pop"), that.q(".ls-num-" + i), 200, "out"); }); });
        at(0.8, function () { that.applied(e); that.scene.clang(0.9); that.sound.play("clash"); that.drawRows(); });
        at(1, function () { clear(that.q(".ls-stage")); });
    };
    T.beat_redraw = function (events, at) {
        var that = this, e = events[0], i = Math.max(0, this.indexOf(e.seat)), old = e.card && this.chip(e.card.cardId), news = e.cards || [], flips = [];
        at(0, function () { clear(that.q(".ls-stage")); that.call(e.text); if (old) old.classList.add("ls-falls"); if (news.length) flips = that.lay(i, news); that.sound.play("flip"); });
        at(0.3, function () { flips.forEach(function (f, k) { f.classList.add("ls-up"); f.appendChild(el("b", "ls-pop", number(news[k].value))); }); });
        at(0.75, function () { that.applied(e); that.drawRows(); that.scene.clang(0.7); that.sound.play("clash"); });
        at(1, function () { clear(that.q(".ls-stage")); });
    };
    T.chip = function (cardId) { return this.root.querySelector(".ls-chip[data-card='" + Number(cardId) + "']"); };
    T.beat_removed = function (events, at) {
        var that = this, e = events[0], chips = L.cardsOf(e).map(function (c) { return that.chip(c.cardId); }).filter(Boolean);
        at(0, function () { that.call(e.text); chips.forEach(function (c) { c.classList.add("ls-slashed"); }); that.sound.play("cut"); });
        at(0.5, function () { that.applied(e); that.scene.clang(0.6); });
        at(1, function () { that.drawRows(); });
    };
    /** A combat card that may not be used: it is turned up, slashed and gone. */
    T.beat_blocked = function (events, at) {
        var that = this, e = events[0];
        this.showCard(e, at);
        if (e.success !== false) at(0.35, function () { that.cutCard(); });
        at(0.6, function () { that.applied(e); that.drawRows(); });
    };

    /** One card held up in the middle with the words for it: an Interrupt, an ability, a drawn destiny. */
    T.showCard = function (e, at, note) {
        var that = this, i = Math.max(0, this.indexOf(e.seat)), card = L.cardsOf(e)[0], show;
        at(0, function () {
            that.zoom(null);
            that.call("");
            var stage = clear(that.q(".ls-stage"));
            show = el("div", "ls-show ls-side-" + i);
            if (card) {
                var big = el("div", "ls-big");
                big.appendChild(that.face(card.blueprintId, true));
                show.appendChild(big);
            }
            var words = el("p", "ls-words", plain(e.text));
            if (e.short) words.appendChild(el("span", null, e.short));
            show.appendChild(words);
            stage.appendChild(show);
            that.fly(show, that.q(".ls-plate-" + i), 260, "in");
            that.sound.play("flip");
        });
        if (note) at(0.3, function () { if (show) note(show.querySelector(".ls-big") || show, show); });
        at(1, function () { clear(that.q(".ls-stage")); });
    };
    T.beat_play = T.beat_answer = function (events, at) {
        var that = this, e = events[0];
        this.showCard(e, at);
        at(0.1, function () { that.applied(e); });
        at(0.5, function () { that.scene.impulse(Math.max(0, that.indexOf(e.seat)), 420); });
    };
    T.beat_ability = function (events, at) {
        var that = this, e = events[0], i = Math.max(0, this.indexOf(e.seat));
        this.showCard(e, at);
        at(0.35, function () {
            if (L.armed(that.view.duelists[i]) || !that.scene.duelists[i].saber) return;
            that.scene.disarm(i, "force", true);
            that.sound.play("swing");
        });
    };
    T.beat_sense = function (events, at) {
        var that = this, e = events[0];
        this.showCard(e, at, function (big) {
            big.appendChild(el("b", "ls-pop", number(e.value)));
            big.appendChild(el("span", "ls-note " + (e.success ? "ls-good" : "ls-bad"), (e.success ? number(e.need) + " or less" : "More than " + number(e.need))));
            that.sound.play("tick");
        });
    };
    /** The card in the middle is cut in two and falls apart. */
    T.cutCard = function () {
        var big = this.q(".ls-stage .ls-big");
        if (!big) return;
        [0, 1].forEach(function (k) {
            var half = big.firstChild.cloneNode(true);
            half.classList.add("ls-half", "ls-half-" + k);
            big.appendChild(half);
        });
        big.firstChild.style.visibility = "hidden";
        big.appendChild(el("i", "ls-slash"));
        this.sound.play("cut");
    };
    T.beat_cancel = function (events, at) {
        var that = this;
        this.showCard(events[0], at);
        at(0.2, function () { that.cutCard(); });
    };

    T.beat_yield = function (events, at) { var that = this; at(0, function () { that.call(events[0].text); }); };
    T.beat_miss = function (events, at) {
        var that = this, e = events[0], i = Math.max(0, this.indexOf(e.seat));
        at(0, function () { that.scene.miss(i); that.sound.play(that.swingOf(that.view.duelists[i])); that.call(e.text); that.applied(e); });
    };
    T.beat_tie = T.beat_saved = function (events, at) {
        var that = this, e = events[0];
        at(0, function () { that.scene.clang(1); that.sound.play("clash"); that.call(e.text); });
        at(0.4, function () { that.scene.partBoth(); that.sound.play("clash"); that.applied(e); });
    };
    T.beat_score = function (events, at) {
        var that = this, e = events[0], winner = Math.max(0, this.indexOf(e.seat)), last = (e.rounds || {})[e.seat] >= this.view.target;
        at(0, function () {
            that.wipeColour = that.colour(that.view.duelists[winner]);
            that.scene.attack(winner);
            that.sound.play(that.swingOf(that.view.duelists[winner]));
        });
        at(0.16, function () {
            clear(that.q(".ls-stage"));
            that.scene.hit(1 - winner, last);
            that.sound.play(last ? "final" : "hit");
            var box = el("div", "ls-banner ls-hitline ls-side-" + winner);
            box.appendChild(el("b", null, L.called(that.view.duelists[winner]) + (that.view.duelists[winner].you ? " win" : " wins") + (last ? "" : " the round")));
            box.appendChild(el("span", null, plain(e.text)));
            that.q(".ls-stage").appendChild(box);
            that.applied(e);
        });
        at(0.97, function () { if (!last) clear(that.q(".ls-stage")); });
    };
    T.beat_say = function (events, at) { var that = this; at(0, function () { that.say(events[0]); }); };
    T.beat_finish = function (events, at) {
        var that = this, e = events[0], me = this.view.duelists[0];
        at(0, function () { that.root.classList.add("ls-finishing"); that.sound.play(me.you && e.seat !== me.seat ? "lose" : "win"); });
        at(0.85, function () { clear(that.q(".ls-stage")); });
    };

    T.say = function (e) {
        var i = this.indexOf(e.seat);
        if (i < 0 || !e.text) return;
        var bubble = clear(this.q(".ls-say-" + i));
        bubble.appendChild(el("span", "ls-say-text", plain(e.text)));
        if (e.means) bubble.appendChild(el("span", "ls-say-means", e.means));
        this.lastSaid = { e: e, at: Date.now() };
        bubble.setAttribute("data-mood", e.mood || "neutral");
        this.replay(bubble, "ls-say-on");
        clearTimeout(this["sayTimer" + i]);
        this["sayTimer" + i] = setTimeout(function () { bubble.classList.remove("ls-say-on"); }, 4800);
    };
    T.call = function (text, long) {
        if (this.skipping) return;
        var node = this.q(".ls-call");
        node.textContent = plain(text);
        node.classList.toggle("ls-call-long", !!long);
        if (text) this.replay(node, "ls-call-on"); else node.classList.remove("ls-call-on");
    };

    /** Move a thing between its own place and another's: "in" from there to here, "out" from here to there. */
    T.fly = function (node, other, ms, way) {
        if (this.skipping || this.reduced || !node || !node.animate || !other) return;
        var a = node.getBoundingClientRect(), b = other.getBoundingClientRect();
        if (!b.width && !b.height && !b.left) return;
        var away = "translate(" + (b.left + b.width / 2 - a.left - a.width / 2) + "px," + (b.top + b.height / 2 - a.top - a.height / 2) + "px) scale(" + (way === "in" ? 0.25 : 0.7) + ")";
        var frames = way === "in" ? [{ transform: away, opacity: 0.1 }, { transform: "none", opacity: 1 }] : [{ transform: "translate(-50%,-50%)" }, { transform: "translate(-50%,-50%) " + away }];
        node.animate(frames, { duration: ms * (this.fast ? 0.6 : 1), easing: way === "in" ? "cubic-bezier(.2,.8,.3,1)" : "cubic-bezier(.6,0,.9,.6)", fill: way === "in" ? "none" : "forwards" });
    };

    // ---- cards
    T.face = function (blueprintId, large) {
        var box = el("div", "ls-face"), img = el("img"), url = blueprintId ? Card.getImageUrl(blueprintId) : null;
        img.alt = "";
        img.draggable = false;
        img.onload = function () { box.classList.toggle("ls-sideways", img.naturalWidth > img.naturalHeight); };
        if (url && large) img.src = Card.resUrl(url);
        else if (url) Card.setFaceSrc(img, url);
        box.appendChild(img);
        return box;
    };
    T.back = function (side) { return this.face(side === "LIGHT" ? "-1_1" : "-1_2", true); };
    T.flipCard = function (card, side) {
        var flip = el("div", "ls-flip"), turn = el("div", "ls-turn");
        turn.appendChild(this.back(side));
        turn.appendChild(this.face(card.blueprintId, true));
        turn.children[0].classList.add("ls-back");
        turn.children[1].classList.add("ls-front");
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
        var box = clear(this.q(".ls-zoom"));
        clearTimeout(this.zoomTimer);
        box.hidden = true;
        if (!card || !document.contains(node)) return;
        box.hidden = false;
        var face = this.face(card.blueprintId, true), spot = node.getBoundingClientRect();
        face.classList.add("ls-upright");
        box.appendChild(face);
        this.about(card).forEach(function (line) { box.appendChild(el("p", null, line)); });
        var left = spot.right + 14;
        if (left + 340 > window.innerWidth) left = Math.max(8, spot.left - 354);
        box.style.left = left + "px";
        box.style.top = Math.max(8, Math.min(window.innerHeight - box.offsetHeight - 8, spot.top + spot.height / 2 - 238)) + "px";
    };
    /** What a card does here, in lines. */
    T.about = function (card) {
        var lines = [];
        if (card.plain) lines.push("Destiny only: it has no text here. Use it for its number: as a combat card, as a destiny you line up, or in your Used Pile to come back later.");
        if (card.short) lines.push(card.short + (card.cost ? " " + card.cost + "." : "") + (card.when ? " " + card.when + "." : "") + (card.lost ? " It goes to your Lost Pile." : ""));
        if (card.value != null) lines.push("Destiny " + number(card.value) + (card.value !== card.printed && card.printed != null ? " (" + number(card.printed) + " on the card)" : "") + (card.canceled ? ", canceled" : card.source === "combat" ? ", from a combat card" : card.source === "added" ? ", added" : ""));
        else if (card.printed != null && !card.sheet && !card.plain) lines.push("As a combat card: destiny " + number(card.printed) + ".");
        return lines;
    };
    T.openCard = function (card, options) {
        var that = this, box = clear(this.q(".ls-dialog")), inner = el("div", "ls-dialog-in"), side = el("div", "ls-dialog-side");
        this.zoom(null);
        this.focusBack = document.activeElement;
        var face = this.face(card.blueprintId, true);
        face.classList.add("ls-upright");
        inner.appendChild(face);
        side.appendChild(el("h2", null, card.title || "Card"));
        if (card.plain) side.appendChild(el("p", "ls-tag", "Destiny " + number(card.printed)));
        this.about(card).forEach(function (line) { side.appendChild(el("p", null, line)); });
        (options || []).forEach(function (o) { side.appendChild(that.optionButton(o, "ls-btn-main")); });
        this.openDialog(box, inner, side, card.title || "Card", "Close");
    };
    T.openDialog = function (box, inner, side, title, closing) {
        var that = this, close = el("button", "ls-btn", closing);
        close.addEventListener("click", function () { that.closeDialog(); });
        side.appendChild(close);
        inner.appendChild(side);
        box.appendChild(inner);
        box.setAttribute("aria-label", title);
        box.hidden = false;
        box.scrollTop = 0;
        side.querySelector("button").focus({ preventScroll: true });
    };
    /** Everything about a duelist: both cards, the numbers, the ability and the piles. */
    T.openSheet = function (seat) {
        var d = this.view.duelists[this.indexOf(seat)], s = this.at(seat), box = clear(this.q(".ls-dialog")), inner = el("div", "ls-dialog-in ls-sheet"), side = el("div", "ls-dialog-side"), that = this;
        this.focusBack = document.activeElement;
        [d.character, L.armed(d) ? d.lightsaber : null].forEach(function (c) { if (c) { var f = that.face(c.blueprintId, true); f.classList.add("ls-upright"); inner.appendChild(f); } });
        side.appendChild(el("h2", null, d.name));
        side.appendChild(el("p", null, d.perk + (d.perkUsed ? " Used." : "")));
        var list = el("dl");
        [["Power", d.power], ["Ability", d.ability], ["Defense", d.defense], ["Force", s.force], ["Cards in hand", s.handCount], ["Reserve Deck", d.reserve], ["Used Pile", d.used], ["Lost Pile", d.lost]].forEach(function (row) {
            if (row[1] == null) return;
            list.appendChild(el("dt", null, row[0]));
            list.appendChild(el("dd", null, number(row[1])));
        });
        side.appendChild(list);
        this.openDialog(box, inner, side, d.name, "Close");
    };
    T.closeDialog = function () {
        var box = this.q(".ls-dialog");
        if (box.hidden) return;
        box.hidden = true;
        clear(box);
        if (this.focusBack && document.contains(this.focusBack)) this.focusBack.focus();
    };

    // ---- tracking: the next cards of each Reserve Deck, as far as they are known
    T.deckOf = function (i) { var d = this.view.duelists[i], s = d && this.at(d.seat); return this.tracking && s ? s.deck : null; };

    /** The strip of the next cards with the bracket over those a question is about, and the bars of what is unseen. */
    T.drawTrackers = function () {
        if (!this.shown) return;
        var that = this, box = this.q(".ls-tracker"), deck = this.deckOf(0), d = this.view.duelists[0];
        box.hidden = !deck;
        this.root.classList.toggle("ls-tracking", !!deck);
        this.drawPeek();
        if (!deck) return;
        var key = JSON.stringify([deck.reserve.map(function (c) { return c && c.cardId; }), deck.unseen]);
        if (box.dataset.key !== key) {
            box.dataset.key = key;
            var gone = (this.deckSize || 0) - deck.reserve.length, first = !box.childNodes.length;
            this.deckSize = deck.reserve.length;
            clear(box);
            var head = box.appendChild(el("button", "ls-tracker-head")), count = deck.reserve.length;
            head.appendChild(el("b", null, d.you ? "Your next cards" : "Next cards"));
            head.appendChild(el("span", null, count + (count === 1 ? " card left" : " cards left")));
            head.title = "Show the whole deck";
            head.addEventListener("click", function (e) { e.stopPropagation(); that.openDeck(d.seat); });
            var strip = box.appendChild(el("div", "ls-strip"));
            deck.reserve.slice(0, 6).forEach(function (c, k) {
                var card = el(c ? "button" : "div", "ls-next" + (c ? "" : " ls-unknown"));
                card.appendChild(c ? that.face(c.blueprintId, false) : that.back(d.side));
                card.appendChild(el("b", null, c ? number(L.destinyOf(c)) : "?"));
                card.setAttribute("aria-label", "Card " + (k + 1) + ": " + (c ? c.title + ", destiny " + number(L.destinyOf(c)) : "not seen yet"));
                if (c) that.inspectable(card, c);
                strip.appendChild(card);
            });
            if (!count) strip.appendChild(el("p", "ls-empty", "Empty: the Used Pile comes back."));
            strip.appendChild(el("i", "ls-bracket"));
            if (deck.unseen) box.appendChild(this.barsOf(deck, false));
            if (!first && gone > 0 && gone < 7 && !this.skipping && !this.reduced && strip.animate) {
                var step = strip.children[0] ? strip.children[0].offsetWidth + 4 : 40;
                strip.animate([{ transform: "translateX(" + gone * step + "px)" }, { transform: "none" }], { duration: 260, easing: "cubic-bezier(.2,.8,.3,1)" });
            }
        }
        var open = this.open(), mark = L.bracket(open, this.activating || 0), line = box.querySelector(".ls-bracket");
        line.hidden = !mark || mark.from >= deck.reserve.length;
        if (mark) {
            line.style.setProperty("--from", mark.from);
            line.style.setProperty("--n", Math.min(mark.count, Math.max(1, deck.reserve.length - mark.from)));
        }
        box.querySelector(".ls-tracker-head b").textContent = mark ? mark.label : d.you ? "Your next cards" : "Next cards";
        box.querySelectorAll(".ls-next").forEach(function (c, k) {
            c.classList.toggle("ls-to-force", !!open && open.ask === "activate" && k < mark.from);
            c.classList.toggle("ls-for-press", !!mark && !!mark.press && k === mark.from + mark.count);
            c.classList.toggle("ls-marked", !!mark && k >= mark.from && k < mark.from + mark.count);
        });
    };
    /** The destiny numbers not seen yet: how many cards of each. */
    T.barsOf = function (deck, large) {
        var chart = el("div", large ? "ls-bars ls-bars-large" : "ls-bars"), all = L.bars(deck), total = all.reduce(function (n, b) { return n + b.count; }, 0);
        all.forEach(function (b) {
            if (!large && b.destiny === 0 && !b.count) return;
            var bar = el("span", b.count ? "" : "ls-none"), fill = bar.appendChild(el("i"));
            fill.style.setProperty("--share", b.share);
            if (large) fill.appendChild(el("em", null, b.count ? String(b.count) : ""));
            bar.appendChild(el("b", null, b.destiny + (b.destiny === 7 && large ? "+" : "")));
            chart.appendChild(bar);
        });
        chart.setAttribute("role", "img");
        chart.setAttribute("aria-label", total + " cards not seen yet: " + all.filter(function (b) { return b.count; }).map(function (b) { return b.count + " of destiny " + b.destiny; }).join(", "));
        chart.title = "Destiny numbers not seen yet";
        return chart;
    };
    /** The opponent's next cards, small: only what everybody has seen go by. */
    T.drawPeek = function () {
        var peek = this.q(".ls-peek"), deck = this.deckOf(1);
        if (!peek) return;
        peek.hidden = !deck || !deck.reserve.length;
        if (peek.hidden) return;
        var key = deck.reserve.map(function (c) { return c ? c.cardId : 0; }).join();
        if (peek.dataset.key === key) return;
        peek.dataset.key = key;
        clear(peek);
        peek.appendChild(el("span", null, "Next"));
        deck.reserve.slice(0, 6).forEach(function (c) { peek.appendChild(el("i", c ? "ls-tile" : "ls-tile ls-tile-no", c ? number(L.destinyOf(c)) : "?")); });
        peek.title = "What you have seen of their deck";
        peek.setAttribute("aria-label", L.shortName(this.view.duelists[1]) + "'s next destinies: " + deck.reserve.slice(0, 6).map(function (c) { return c ? L.destinyOf(c) : "unknown"; }).join(", "));
    };
    /** The whole deck in order, the Force Pile, and what is still unseen. */
    T.openDeck = function (seat) {
        var that = this, d = this.view.duelists[this.indexOf(seat)], deck = L.deckOf(d), box = clear(this.q(".ls-dialog")), inner = el("div", "ls-dialog-in ls-deck"), side = el("div", "ls-dialog-side");
        if (!deck) return;
        this.focusBack = document.activeElement;
        this.zoom(null);
        function pile(title, cards, note) {
            if (!cards.length) return;
            var part = el("section"), row = el("ol");
            part.appendChild(el("h3", null, title));
            if (note) part.appendChild(el("p", null, note));
            cards.forEach(function (c) {
                var item = el("li", c ? "" : "ls-unknown");
                item.appendChild(c ? that.face(c.blueprintId, false) : that.back(d.side));
                item.appendChild(el("b", null, c ? number(L.destinyOf(c)) : "?"));
                item.setAttribute("aria-label", c ? c.title + ", destiny " + number(L.destinyOf(c)) : "Not seen yet");
                if (c) item.title = c.title;
                row.appendChild(item);
            });
            part.appendChild(row);
            side.appendChild(part);
        }
        side.appendChild(el("h2", null, d.you ? "Your deck" : L.shortName(d) + "'s deck"));
        pile("Reserve Deck: " + deck.reserve.length + (deck.reserve.length === 1 ? " card" : " cards"), deck.reserve, "The next card first." + (deck.average != null ? " Average destiny: about " + number(deck.average) + "." : ""));
        pile("Force Pile: " + deck.force.length, deck.force, "The next Force you use goes to the Used Pile first.");
        if (deck.unseen && deck.unseen.length) {
            var part = side.appendChild(el("section"));
            part.appendChild(el("h3", null, "Not seen yet, by destiny"));
            part.appendChild(this.barsOf(deck, true));
        }
        var how = side.appendChild(el("section", "ls-how"));
        how.appendChild(el("h3", null, "How tracking works"));
        this.root.querySelectorAll(".ls-help-tracking li").forEach(function (li) { how.appendChild(el("p", null, li.textContent)); });
        this.openDialog(box, inner, side, "Deck", "Close");
    };
    /** How much Force to activate: each choice says what it does to the next two destinies. */
    T.drawActivate = function (box, places) {
        var that = this, deck = this.deckOf(0), row = el("div", "ls-acts");
        places.activate.forEach(function (o) {
            var n = Number((/\d+$/.exec(o.action) || [0])[0]), b = el("button", "ls-act"), next = deck && L.nextDestinies(deck, n), third = deck && n + 2 < deck.reserve.length ? L.destinyOf(deck.reserve[n + 2]) : null;
            b.appendChild(el("b", null, String(n)));
            b.appendChild(el("span", null, "Force"));
            if (next) {
                var then = b.appendChild(el("span", "ls-then"));
                next.forEach(function (x, k) { if (n + k < deck.reserve.length) then.appendChild(el("i", x === null ? "ls-tile ls-tile-no" : "ls-tile", x === null ? "?" : number(x))); });
                // the third one would be the extra destiny, where a low one is a feint
                if (n + 2 < deck.reserve.length) then.appendChild(el("i", "ls-tile ls-tile-more" + (third === null ? " ls-tile-no" : L.isLow(third) ? " ls-tile-low" : ""), third === null ? "?" : number(third)));
            }
            b.setAttribute("aria-label", o.label + (next ? ". Your next destinies are then " + next.map(function (x) { return x === null ? "unknown" : x; }).join(" and ") + (third !== null ? ", and 1 more would be " + third : "") : ""));
            b.title = "Key " + n;
            function show() { that.activating = n; that.drawTrackers(); }
            b.addEventListener("pointerenter", show);
            b.addEventListener("focus", show);
            b.addEventListener("click", function (e) { e.stopPropagation(); that.decide(o); });
            row.appendChild(b);
        });
        box.appendChild(row);
        var terminal = this.view.duelists[0].terminal;
        if (!terminal || !Object.keys(places.hand).some(function (id) { return places.hand[id].some(function (o) { return o.kind === "stack"; }); })) return;
        // the card on table that lets cards be returned from hand
        var use = el("button", "ls-use");
        use.appendChild(this.face(terminal.blueprintId, true));
        var words = use.appendChild(el("span", null, terminal.title + ": "));
        words.appendChild(el("span", null, "return any cards from your hand to your Used Pile. They come back under your Reserve Deck."));
        this.inspectable(use, Object.assign({ sheet: true }, terminal));
        box.appendChild(use);
    };

    // ---- drawing what stands
    /** What to call who plays this duelist: a person by their own name. */
    T.who = function (d) { return ForTwo.who(d, L.shortName(d)); };
    T.dress = function () {
        var that = this, v = this.view, root = this.root;
        this.playingSeat = v.role === "duelist";
        this.blades = {};
        v.duelists.forEach(function (d) { that.blades[d.seat] = d.blade; });
        this.people = ForTwo.people(v.duelists);
        root.classList.toggle("ls-watching", !this.playingSeat);
        if (this.people && this.playingSeat) {
            ForTwo.chat(this.root, "ls", v.duelists[1].seat, function () { that.panel("chat", true); });
            ForTwo.clock(function () { return that.view; }, v.duelists[1].seat);
        }
        document.title = "Lightsaber Combat: " + v.duelists.map(L.shortName).join(" against ");
        this.scene.setSites(((v.info && v.info.sites) || []).map(function (s) { return { url: s.image, air: L.airOf(s.title) }; }));
        this.scene.setDuelists(v.duelists.map(function (d, i) {
            // Light cut-outs face right and Dark ones left; whoever stands at the left has to face right
            return { id: d.duelistId, sprite: d.sprite, portrait: d.portrait, mirror: (i === 0) !== (d.side === "LIGHT"), blade: L.armed(d) ? d.blade : null,
                power: L.powerOf(d), tint: that.colour(d), double: /double/i.test((d.lightsaber || {}).title || "") };
        }));
        this.both(function (d, i) { root.style.setProperty("--b" + i, that.colour(d)); this.buildPlate(d, i); });
        this.q(".ls-help-goal").textContent = "The first to win " + v.target + " rounds wins the duel.";
        this.backs = v.duelists.map(function (d) { return that.back(d.side); }); // ready before the first card is drawn
        this.helpDue = this.playingSeat && stored("lightsaberHelp") !== "seen"; // comes with the first question after the bet
        this.drawPlace();
    };

    T.buildPlate = function (d, i) {
        var that = this, plate = clear(this.q(".ls-plate-" + i)), open = el("button", "ls-name", L.shortName(d)), hilts = el("div", "ls-hilts");
        plate.setAttribute("aria-label", (d.you ? "Your duelist: " : "") + d.name);
        open.title = "Show the cards";
        open.addEventListener("click", function (e) { e.stopPropagation(); that.openSheet(d.seat); });
        if (this.people && !d.you) open.appendChild(el("small", "ls-person", d.seat));
        plate.appendChild(open);
        for (var k = 0; k < this.view.target; k++) hilts.appendChild(el("i", "ls-hilt"));
        hilts.setAttribute("role", "img");
        plate.appendChild(hilts);
        plate.appendChild(el("div", "ls-stats"));
        plate.appendChild(el("div", "ls-fuel"));
        if (!i) return;
        var peek = el("button", "ls-peek");
        peek.addEventListener("click", function (e) { e.stopPropagation(); that.openDeck(d.seat); });
        plate.appendChild(peek);
    };
    T.drawPlates = function () {
        this.both(function (d, i) {
            var s = this.at(d.seat), plate = this.q(".ls-plate-" + i);
            var hilts = plate.querySelector(".ls-hilts");
            hilts.setAttribute("aria-label", (s.rounds || 0) + " of " + this.view.target + " rounds won");
            hilts.querySelectorAll(".ls-hilt").forEach(function (h, k) { h.classList.toggle("ls-lit", k < s.rounds); });
            var stats = clear(plate.querySelector(".ls-stats"));
            [["Power", d.power], ["Ability", d.ability], ["Defense", d.defense]].forEach(function (x) {
                var one = el("span", null, x[0] + " ");
                one.appendChild(el("b", null, number(x[1])));
                stats.appendChild(one);
            });
            var fuel = clear(plate.querySelector(".ls-fuel")), force = el("span", "ls-force", "Force "), hand = el("span", null, "Hand "), have = s.force || 0;
            var ask = i === 0 && this.open(), press = ask && L.pressInfo(this.view, ask), cost = press ? press.cost : 0, pips = el("i", "ls-pips");
            force.appendChild(el("b", null, number(have)));
            hand.appendChild(el("b", null, number(s.handCount || 0)));
            // one light for each Force; the ones the next press would use stand out
            for (var k = 0; k < Math.min(12, have); k++) pips.appendChild(el("i", k >= Math.min(12, have) - cost ? "ls-pip ls-pip-next" : "ls-pip"));
            fuel.appendChild(force);
            fuel.appendChild(pips);
            fuel.appendChild(hand);
        });
    };
    T.drawPlace = function () {
        var v = this.view, s = this.shown || L.shownFrom(v), sites = (v.info && v.info.sites) || [], stakes = v.stakes || {};
        this.q(".ls-round").textContent = v.phase === "start" ? "First to " + v.target : "Round " + s.round;
        this.q(".ls-site").textContent = String((sites[s.site] || {}).title || "").replace(/^[<>•]+/, "");
        this.q(".ls-stake").textContent = v.phase === "start" ? "" : "First to " + v.target + (stakes.forFun || !stakes.bet ? "" : ". Bet: " + credits(stakes.bet));
    };

    T.drawNumbers = function () {
        var v = this.view, st = L.standing(this.shown, v.duelists[0].seat, (v.duelists[1] || {}).seat), that = this;
        [[st.left, st.leftIs], [st.right, st.rightIs]].forEach(function (n, i) {
            var box = that.q(".ls-num-" + i), text = number(n[0]), b = box.querySelector("b"), seat = v.duelists[i] && v.duelists[i].seat;
            box.hidden = n[0] === null;
            box.classList.toggle("ls-ahead", !!st.ahead && st.ahead === seat);
            box.classList.toggle("ls-behind", !!st.ahead && st.ahead !== seat);
            box.classList.toggle("ls-target", n[1] === "defense");
            box.querySelector("span").textContent = (n[1] === "defense" ? "Defense" : "Total") + ((that.at(seat) || {}).pressed ? ", extra drawn" : "");
            if (b.textContent !== text) {
                b.textContent = text;
                if (!that.skipping) that.replay(b, "ls-bump");
            }
        });
        var words = L.verdict(this.shown, v), box = this.q(".ls-verdict"), key = [words.title, words.line, words.must, words.seat, words.rule].join("|");
        if (box.dataset.key === key) return;
        box.dataset.key = key;
        clear(box);
        box.hidden = !words.title;
        box.dataset.side = words.seat ? this.indexOf(words.seat) : "";
        if (words.rule) box.appendChild(el("em", "ls-rule", words.rule));
        this.root.classList.toggle("ls-lower-wins", !!words.rule);
        if (!words.rule || !words.line) box.appendChild(el("span", "ls-verdict-kind", words.title));
        if (words.line) box.appendChild(el("b", null, words.line));
        if (words.must) box.appendChild(el("span", null, words.must));
    };

    /** Each duelist's cards on the table: combat cards face down, destinies with their numbers, and what was added. */
    T.drawRows = function () {
        var that = this;
        this.both(function (d, i) {
            var row = this.q(".ls-row-" + i), s = this.at(d.seat), mine = d.myCombatCards || d.seenCombatCards || [], seen = !d.myCombatCards && !!d.seenCombatCards, down = s.combatCards || 0;
            var terminal = d.terminal && (!(s.destinies || []).length || (window.innerWidth > 1360 && !this.flat)) ? d.terminal : null;
            var key = JSON.stringify([!!terminal, down, mine.map(function (c) { return c.cardId; }), (s.destinies || []).map(function (c) { return [c.cardId, c.value, c.canceled]; }), s.extras]);
            if (row.dataset.key === key) return;
            row.dataset.key = key;
            var had = {}, first = !row.childNodes.length && !this.playing;
            row.querySelectorAll("[data-card]").forEach(function (n) { had[n.dataset.card] = true; });
            clear(row);
            row.style.setProperty("--n", Math.max(1, (s.destinies || []).length));
            if (terminal) {
                var table = el("button", "ls-chip ls-terminal");
                table.appendChild(that.face(terminal.blueprintId, true));
                table.appendChild(el("span", "ls-row-label", terminal.title));
                table.setAttribute("aria-label", terminal.title + ", on table");
                that.inspectable(table, Object.assign({ sheet: true }, terminal));
                row.appendChild(table);
            }
            if (down) {
                var pile = el("div", "ls-pile");
                for (var k = 0; k < down; k++) (function (k) {
                    // your own can be looked at; everybody else sees two backs
                    var own = mine[k], card = el(own ? "button" : "div", "ls-down");
                    card.dataset.card = own ? own.cardId : "down" + k;
                    if (!had[card.dataset.card] && !first) card.classList.add("ls-new");
                    card.appendChild(own && seen ? that.face(own.blueprintId, false) : that.back(d.side));
                    if (own && seen) card.classList.add("ls-seen");
                    if (own) {
                        card.appendChild(el("b", null, number(own.printed)));
                        card.setAttribute("aria-label", (seen ? "Their combat card, seen only by you: " : "Your combat card: ") + own.title + ", destiny " + number(own.printed));
                        that.inspectable(card, own);
                    }
                    pile.appendChild(card);
                })(k);
                pile.appendChild(el("span", "ls-row-label", seen && mine.length ? "Only you see these" : down === 1 ? "Combat card" : "Combat cards"));
                row.appendChild(pile);
            }
            (s.destinies || []).forEach(function (c) {
                var chip = el("button", "ls-chip" + (c.canceled ? " ls-gone" : "") + (had[c.cardId] || first ? "" : " ls-new"));
                chip.dataset.card = c.cardId;
                chip.setAttribute("aria-label", c.title + ", destiny " + number(c.value) + (c.canceled ? ", canceled" : ""));
                chip.appendChild(that.face(c.blueprintId, false));
                chip.appendChild(el("b", null, number(c.value)));
                that.inspectable(chip, c);
                row.appendChild(chip);
            });
            if ((s.extras || []).length) {
                var list = el("div", "ls-extras");
                s.extras.forEach(function (x) { var one = el("span", null, x.label + " "); one.appendChild(el("b", null, signed(x.value))); list.appendChild(one); });
                row.appendChild(list);
            }
        });
    };

    T.drawAll = function () {
        this.drawPlace();
        this.drawPlates();
        this.drawNumbers();
        this.drawRows();
        this.drawHand();
        this.drawChoices();
    };

    /** The question to answer now, or null: none, answered already, or its pictures are still playing. */
    T.showHelp = function () { this.helpDue = false; this.q(".ls-help").hidden = false; };

    T.open = function () {
        var d = this.view && this.view.decision;
        return d && this.playingSeat && !this.view.finished && d.id !== this.answered && !this.playing ? d : null;
    };
    T.optionButton = function (o, cls) {
        var that = this, button = el("button", "ls-btn " + (cls || ""));
        button.appendChild(el("span", "ls-btn-label", o.label || "Choose"));
        if (o.detail) button.appendChild(el("span", "ls-btn-detail", o.detail));
        if (o.cost) button.appendChild(el("span", "ls-btn-cost", o.cost));
        button.addEventListener("click", function (e) { e.stopPropagation(); that.decide(o); });
        return button;
    };

    T.drawHand = function () {
        var that = this, box = this.q(".ls-hand"), hand = this.view.duelists[0].hand, open = this.open(), places = L.places(open, hand || []);
        // Drawn again only when it changes: a button must not be replaced between a finger's touch and its lift
        var key = [open && open.id, this.playingSeat].concat((hand || []).map(function (c) { return c.cardId; })).join();
        if (this.handKey === key) return;
        this.handKey = key;
        clear(box);
        box.hidden = !this.playingSeat || !hand;
        if (box.hidden) return;
        box.style.setProperty("--count", Math.max(4, hand.length));
        var placing = open && open.ask === "combatCard", firstCan = null;
        hand.forEach(function (c) {
            var options = places.hand[c.cardId] || [], plain = L.isPlain(c), ready = options.some(function (o) { return o.kind !== "stack"; });
            var card = el("div", "ls-card" + (options.length ? " ls-can" : "") + (plain ? " ls-plain" : "") + (ready && open.ask === "activate" ? " ls-ready-card" : "") + (ready && !plain && !placing ? " ls-wide" : "")), look = el("button", "ls-card-face");
            look.setAttribute("aria-label", c.title + ", destiny " + number(c.printed) + ". " + (plain ? "Destiny only." : c.short || "") + (c.cost ? " " + c.cost + "." : ""));
            card.dataset.card = c.cardId;
            look.appendChild(that.face(c.blueprintId, true));
            look.appendChild(el("b", "ls-worth", number(c.printed)));
            that.inspectable(look, plain ? Object.assign({}, c, { plain: true }) : c, function () { return (L.places(that.open(), hand).hand[c.cardId] || []); });
            card.appendChild(look);
            // what a card does is on it all the time; one that does nothing says so
            var text = el("p", plain ? "ls-card-text ls-tag" : "ls-card-text", plain ? "Destiny only" : c.short);
            if (!plain && c.cost && !ready) text.appendChild(el("span", "ls-card-cost", " " + c.cost + "."));
            card.appendChild(text);
            var foot = el("div", "ls-card-foot");
            options.slice().sort(function (a, b) { return (a.kind === "stack") - (b.kind === "stack"); }).forEach(function (o) {
                var b = el("button", "ls-card-play" + (o.kind === "stack" ? " ls-card-return" : ""));
                b.appendChild(el("span", null, placing ? "Place" : o.kind === "stack" ? "Return" : open.ask === "cancel" ? "Cancel it" : options.length > 1 && open.ask !== "activate" ? o.label : "Play"));
                if (o.cost) b.appendChild(el("small", null, options.length > 1 ? o.cost.replace(/^Use /, "") : o.cost));
                b.setAttribute("aria-label", c.title + ": " + o.label + (o.cost ? ", " + o.cost : ""));
                b.addEventListener("click", function (e) { e.stopPropagation(); that.decide(o); });
                foot.appendChild(b);
            });
            card.appendChild(foot);
            box.appendChild(card);
            if (options.length && (!firstCan || ready && !firstCan.classList.contains("ls-ready-card") && open.ask === "activate")) firstCan = card;
        });
        if (!hand.length) box.appendChild(el("p", "ls-empty", "Your hand is empty. You get a card each exchange."));
        this.fitHand();
        if (firstCan && box.scrollWidth > box.clientWidth) box.scrollLeft = firstCan.offsetLeft - 12;
    };
    /** Tells the rows and the menu how high the hand stands. */
    T.fitHand = function () {
        var box = this.q(".ls-hand");
        box.classList.toggle("ls-scrolls", box.scrollWidth > box.clientWidth + 2);
    };

    T.drawChoices = function () {
        this.fillChoices(this.q(".ls-actions"));
        this.drawTrackers();
        if (this.shown) this.drawPlates(); // the Force the next press would use
        this.liftRow();
    };
    /** Many choices stand taller than the hand: the opponent's cards move up for them. */
    T.liftRow = function () {
        var box = this.q(".ls-actions"), row = this.q(".ls-row-1"), high = window.innerHeight - box.getBoundingClientRect().top + 30;
        row.style.bottom = !this.phone && box.offsetHeight && high > (parseFloat(getComputedStyle(this.root).getPropertyValue("--row")) || 0) ? high + "px" : "";
    };
    T.fillChoices = function (box) {
        var that = this, v = this.view, d = this.open(), places = L.places(d, v.duelists[0].hand || []);
        var waiting = this.answered != null && this.answered === (v.decision || {}).id;
        var key = [d && d.id, !!this.playing, v.finished, this.answered, (v.decision || {}).id].join();
        if (this.choicesKey === key) return;
        // While cards are returned one after the other, the panel stays where it is
        var staying = !d && this.stacking && !v.finished && (waiting || this.playing);
        if (!staying) this.stacking = false;
        box.classList.toggle("ls-staying", staying);
        if (staying) return;
        this.choicesKey = key;
        clear(box);
        this.root.classList.remove("ls-pressing");
        var ask = d && d.ask;
        this.root.dataset.ask = ask || "";
        this.root.classList.toggle("ls-asked", !!d);
        this.root.querySelectorAll(".ls-held").forEach(function (n) { n.remove(); });
        this.drawTray(d, places);
        this.drawAttack(d, places);
        this.drawBet(d);
        // Buttons on the cards go as soon as the question is answered
        if (!d) {
            this.handKey = null;
            this.root.querySelectorAll(".ls-card-play").forEach(function (b) { b.disabled = true; });
            this.root.querySelectorAll(".ls-can").forEach(function (b) { b.classList.remove("ls-can"); });
        }
        if (places.attack.length) this.drawTip(box, d);
        if (v.finished || ask === "bet" || (d && (places.pick.length || places.attack.length))) return;
        if (!this.playingSeat) {
            box.appendChild(el("p", "ls-prompt", "You are watching this duel."));
            return;
        }
        if (!d) {
            if (!this.playing) box.appendChild(el("p", "ls-prompt", waiting ? "…" : this.who(v.duelists[1]) + " is choosing…"));
            return;
        }
        if (ask === "cancel" || ask === "pick") this.holdUp(L.askedAbout(v));
        var press = L.pressInfo(v, d);
        this.root.classList.toggle("ls-pressing", !!press);
        if (press) box.appendChild(this.pressHead(press));
        else box.appendChild(el("p", "ls-prompt", plain(d.text)));
        var none = L.whyNoPress(v, d);
        if (none) box.appendChild(el("p", "ls-nopress", none));
        if (!press) this.drawTip(box, d);
        if (places.activate.length) { this.activating = 0; this.drawActivate(box, places); }
        if (press) {
            box.appendChild(this.pressButton(press));
        } else if (places.main) {
            var draw = this.optionButton(places.main, "ls-btn-main");
            draw.title = "Space or Enter";
            draw.setAttribute("aria-keyshortcuts", "Space");
            box.appendChild(draw);
        }
        places.buttons.forEach(function (o) {
            var b = that.optionButton(o, o.kind === "ability" ? "ls-btn-ability" : "");
            if (o.card) { b.classList.add("ls-btn-card"); b.insertBefore(that.face(o.card.blueprintId, false), b.firstChild); }
            box.appendChild(b);
        });
        if (places.done) box.appendChild(this.optionButton(places.done, places.count === 1 ? "ls-btn-main" : "ls-btn-done"));
    };
    /** The game tracks along: one sentence about the cards that come. */
    T.drawTip = function (box, d) {
        var text = this.tips && L.tip(this.view, d);
        if (text) box.appendChild(el("p", "ls-tip", text));
    };

    /** What is missing, and what the next card would do about it. */
    T.pressHead = function (press) {
        var head = el("div", "ls-bid"), words = el("div", "ls-bid-words");
        words.appendChild(el("b", null, press.need));
        words.appendChild(el("span", press.feint && this.tips ? "ls-feint-tip" : null, L.pressWords(press, this.tips)));
        head.appendChild(words);
        return head;
    };
    T.pressButton = function (press) {
        var that = this, o = press.option, b = el("button", "ls-btn ls-btn-main ls-btn-press");
        b.appendChild(el("span", "ls-btn-label", o.label));
        var cost = b.appendChild(el("span", "ls-btn-cost"));
        cost.appendChild(el("span", "ls-one", "Once a fight. "));
        cost.appendChild(document.createTextNode(o.cost || "Use " + press.cost + " Force"));
        if (this.deckOf(0)) { // the card it draws, when it is known
            var next = b.appendChild(el("span", "ls-draws"));
            next.appendChild(press.nextCard ? this.face(press.nextCard.blueprintId, false) : this.back(this.view.duelists[0].side));
            next.appendChild(el("b", null, press.next !== null ? number(press.next) : "?"));
            if (press.feint) next.appendChild(el("em", null, "Feint"));
            b.classList.toggle("ls-hot", press.does);
        }
        b.title = (o.detail || "Draw one more destiny.") + " Space or Enter";
        b.setAttribute("aria-keyshortcuts", "Space");
        b.addEventListener("click", function (e) { e.stopPropagation(); that.decide(o); });
        return b;
    };

    /** The card a question is about stays up in the middle until it is answered. */
    T.holdUp = function (card) {
        if (!card) return;
        var show = el("div", "ls-show ls-side-1 ls-held"), big = el("div", "ls-big");
        big.appendChild(this.face(card.blueprintId, true));
        show.appendChild(big);
        clear(this.q(".ls-stage")).appendChild(show);
    };

    /** A choice between cards that are held up in the middle. */
    T.drawTray = function (d, places) {
        var that = this, tray = clear(this.q(".ls-tray"));
        tray.hidden = !places.pick.length;
        if (tray.hidden) return;
        clear(this.q(".ls-stage"));
        tray.appendChild(el("h2", null, plain(d.text)));
        if (this.tips && L.tip(this.view, d)) this.drawTip(tray, d);
        var row = tray.appendChild(el("div", "ls-tray-row"));
        places.pick.forEach(function (o) {
            var item = el("button", "ls-pick"), face = that.face(o.card.blueprintId, true), n = o.card.value != null ? o.card.value : o.card.printed;
            item.setAttribute("aria-label", o.label + (o.detail ? ". " + o.detail : ""));
            item.appendChild(face);
            if (n != null) face.appendChild(el("b", "ls-pop", number(n)));
            item.appendChild(el("span", "ls-pick-label", o.label));
            if (o.detail) item.appendChild(el("span", "ls-pick-detail", o.detail));
            item.addEventListener("click", function () { that.decide(o); });
            row.appendChild(item);
        });
        places.buttons.concat(places.main || [], places.done || []).forEach(function (o) { tray.appendChild(that.optionButton(o)); });
    };

    // ---- the attack: one band across the scene, cut in three
    var GLYPH = { strike: "<path d='M8 40 40 8'/><path class='ls-faint' d='M26 40a16 16 0 0 0 14-14'/>", combat: "<path d='M8 40 40 8'/><path class='ls-other' d='M40 40 8 8'/>",
        duel: "<path d='M8 40 22 8'/><path class='ls-other' d='M40 40 26 8'/>" };
    T.drawAttack = function (d, places) {
        var that = this, box = clear(this.q(".ls-attack")), v = this.view;
        box.hidden = !places.attack.length;
        if (box.hidden) return;
        clear(this.q(".ls-stage"));
        var me = v.duelists[0], them = v.duelists[1];
        box.appendChild(el("h2", null, "Choose your attack"));
        var band = box.appendChild(el("div", "ls-band"));
        L.attackChoices(v, d).forEach(function (c, k) {
            var b = el("button", "ls-choice ls-choice-" + c.kind), nums = el("span", "ls-nums");
            var fig = function (n, label, foeSide) { var f = el("span", foeSide ? "ls-fig ls-foe" : "ls-fig"); f.appendChild(el("b", null, n)); f.appendChild(el("small", null, label)); nums.appendChild(f); };
            var icon = el("span", "ls-glyph");
            icon.innerHTML = "<svg viewBox='0 0 48 48' aria-hidden='true'>" + GLYPH[c.kind] + "</svg>";
            b.appendChild(icon);
            b.appendChild(el("span", "ls-choice-name", c.label));
            var how = c.how;
            b.appendChild(el("span", "ls-choice-how", how));
            if (c.kind === "strike") { fig(number(c.defense), "to beat", true); }
            else if (c.kind === "combat") { fig(String((me.myCombatCards || []).length), "your combat cards"); fig(String(them.combatCards || 0), "theirs", true); }
            else { fig(signed(c.mine), "you add"); fig(signed(c.theirs), "they add", true); }
            b.appendChild(nums);
            b.appendChild(el("span", "ls-choice-cost", c.option ? c.cost || "Free" : c.why));
            b.setAttribute("aria-label", c.label + ". " + (c.option ? (how || "") + " " + (c.cost || "") : c.why));
            if (c.option) {
                b.title = "Key " + (k + 1);
                b.addEventListener("click", function (e) { e.stopPropagation(); that.decide(c.option); });
            } else { b.disabled = true; b.classList.add("ls-no"); }
            band.appendChild(b);
        });
        // what a duelist can do besides, or before: an ability, a card
        var more = places.buttons.concat(places.done || []);
        if (!more.length) return;
        var row = box.appendChild(el("div", "ls-more"));
        more.forEach(function (o) {
            var b = that.optionButton(o, "ls-btn-ability");
            if (o.card) { b.classList.add("ls-btn-card"); b.insertBefore(that.face(o.card.blueprintId, false), b.firstChild); }
            row.appendChild(b);
        });
    };

    // ---- the bet
    T.drawBet = function (d) {
        var that = this, box = this.q(".ls-bet"), bet = d && d.ask === "bet" ? d.bet || { min: 1, max: 100 } : null;
        if (this.helpDue && d && !bet) this.showHelp();
        box.hidden = !bet;
        this.root.classList.toggle("ls-betting", !!bet);
        clear(box);
        this.submitBet = null;
        if (!bet) return;
        var amount = L.startBet(stored("gempLastBet.lightsaber"), bet), pays = bet.pays != null ? bet.pays : (this.view.stakes || {}).pays;
        box.appendChild(el("h2", null, "What do you bet?"));
        if (bet.balance != null) box.appendChild(el("p", "ls-balance", "You have " + credits(bet.balance)));
        var quick = box.appendChild(el("div", "ls-quick")), row = box.appendChild(el("div", "ls-bet-row"));
        var input = el("input", "ls-bet-box"), go = el("button", "ls-btn ls-btn-main ls-bet-go"), label = el("span", "ls-btn-label"), win = el("p", "ls-win");
        input.type = "number";
        input.inputMode = "numeric";
        input.min = bet.min;
        input.max = bet.max;
        input.value = amount;
        input.setAttribute("aria-label", "Your bet, " + bet.min + " to " + bet.max);
        go.appendChild(label);
        var chips = L.quickBets(bet).map(function (q) {
            var b = quick.appendChild(el("button", "ls-quick-btn", q.label));
            if (q.label !== String(q.amount)) b.setAttribute("aria-label", q.label + ", " + credits(q.amount));
            b.addEventListener("click", function () { input.value = q.amount; show(); });
            return { b: b, amount: q.amount };
        });
        function show() {
            var n = L.validBet(input.value, bet);
            label.textContent = n === null ? "Duel" : "Duel for " + n;
            win.textContent = n === null ? "Bet from " + bet.min + " to " + bet.max + "." : "Win and you get " + credits(L.wins(n, pays)) + ". Lose, and your bet is gone.";
            win.classList.toggle("ls-wrong", n === null);
            go.disabled = n === null;
            chips.forEach(function (c) { c.b.setAttribute("aria-pressed", c.amount === n ? "true" : "false"); });
        }
        function submit() {
            var n = L.validBet(input.value, bet);
            if (n === null) { input.focus(); return; }
            stored("gempLastBet.lightsaber", String(n));
            that.lightUp();
            that.answer(String(n));
        }
        input.addEventListener("input", show);
        input.addEventListener("keydown", function (e) { if (e.key === "Enter") { e.preventDefault(); e.stopPropagation(); submit(); } });
        go.addEventListener("click", function (e) { e.stopPropagation(); submit(); });
        row.appendChild(input);
        row.appendChild(go);
        box.appendChild(win);
        this.submitBet = submit;
        show();
    };

    // ---- the finish
    T.showFinish = function () {
        if (this.over) return;
        this.over = true;
        var that = this, v = this.view, won = v.duelists.filter(function (d) { return d.seat === v.winner; })[0], box = clear(this.q(".ls-finish")), stakes = v.stakes || {};
        this.root.classList.add("ls-ended");
        this.scene.rest();
        this.scene.cross(false);
        if (won) this.scene.fell(1 - this.indexOf(won.seat));
        box.dataset.side = won ? this.indexOf(won.seat) : "";
        box.appendChild(el("h2", null, !won ? "The duel is over" : won.you ? "You win the duel" : this.who(won) + " wins the duel"));
        if (v.left) box.appendChild(el("p", "ls-left", v.left + " left the duel."));
        var score = box.appendChild(el("div", "ls-score"));
        v.duelists.forEach(function (d, i) {
            var s = L.summary(v, d.seat), col = el("div", "ls-score-" + i);
            col.appendChild(el("span", "ls-score-name", L.shortName(d) + (that.people && !d.you ? " (" + d.seat + ")" : "")));
            col.appendChild(el("b", null, String(s.rounds)));
            col.appendChild(el("span", null, s.how.length ? s.how.join(", ") : "No rounds won"));
            [s.best != null ? "Highest total: " + number(s.best) : "", "Extra destiny drawn: " + s.presses + (s.feints ? " (" + s.feints + (s.feints === 1 ? " feint)" : " feints)") : ""), "Cards played: " + s.played].forEach(function (line) { if (line) col.appendChild(el("span", null, line)); });
            score.appendChild(col);
        });
        if (!stakes.forFun && stakes.change && this.playingSeat) {
            var money = box.appendChild(el("p", "ls-money " + (stakes.change > 0 ? "ls-up" : "ls-lost")));
            money.appendChild(el("b", null, (stakes.change > 0 ? "You win " : "You lose ") + credits(Math.abs(stakes.change)) + "."));
            if (stakes.balance != null) money.appendChild(el("span", null, " You have " + credits(stakes.balance) + "."));
        }
        var links = el("div", "ls-finish-links"), again = el("a", "ls-btn ls-btn-main", this.playingSeat ? "Duel again" : "Start a duel"), hall = el("a", "ls-btn", "Back to the Hall");
        again.href = this.people && this.playingSeat ? ForTwo.again("lightsaber", this.gameId) : "hall.html?lightsaber=1";
        hall.href = "hall.html";
        links.appendChild(again);
        links.appendChild(hall);
        box.appendChild(links);
        if (window.Visitor) Visitor.ending(box, "lightsaber");
        box.hidden = false;
        this.q(".ls-help").hidden = true;
        box.tabIndex = -1;
        box.focus({ preventScroll: true });
    };
    T.fatal = function (text) {
        // The server closes a finished duel while its finish is still being played: the result is coming
        if (this.over || (this.view && this.view.finished)) return;
        this.over = true;
        this.root.classList.remove("ls-loading");
        this.root.classList.add("ls-ended", "ls-fatal");
        var box = clear(this.q(".ls-finish")), hall = el("a", "ls-btn ls-btn-main", "Back to the Hall");
        box.appendChild(el("h2", null, text));
        hall.href = "hall.html";
        box.appendChild(hall);
        box.hidden = false;
        hall.focus();
    };

    // ---- chat, duel log, players, menu
    T.startChat = function () {
        var that = this;
        this.chatBox = new ChatBoxUI("Game" + this.gameId, $("#chatBox"), GEMP_SERVER, false, function (players) {
            var box = clear(that.q(".ls-pane-players"));
            players.forEach(function (p) { box.appendChild(el("div", "ls-player", p)); });
            that.q(".ls-tab[data-tab='players']").textContent = "Players (" + players.length + ")";
        }, false, false, [], false);
        this.chatBox.chatUpdateInterval = 3000;
        this.chatBox.beginGameChat();
        var input = this.root.querySelector("#chatBox .chatTalk");
        if (input) { input.setAttribute("aria-label", "Write in the chat"); input.setAttribute("placeholder", "Write in the chat"); }
    };
    T.log = function (events) {
        var list = this.q(".ls-pane-log");
        events.forEach(function (e) {
            if (!e.text) return;
            list.appendChild(el("li", e.type === "round" ? "ls-log-round" : e.type === "score" || e.type === "finish" ? "ls-log-score" : e.type === "say" ? "ls-log-say" : "", plain(e.text)));
        });
        list.scrollTop = list.scrollHeight;
    };
    T.panel = function (name, open) {
        var that = this;
        ["chat", "menu"].forEach(function (n) {
            var show = n === name && open;
            that.q(".ls-" + n).hidden = !show;
            that.q(".ls-tool-" + n).setAttribute("aria-expanded", show ? "true" : "false");
        });
        if (name === "chat" && open) {
            var log = this.q(".ls-pane-log"), lines = this.q(".chatMessages");
            log.scrollTop = log.scrollHeight;
            if (lines) lines.scrollTop = lines.scrollHeight;
        }
    };

    T.bindChrome = function () {
        var that = this, sound = this.sound, soundButton = this.q(".ls-tool-sound"), volume = this.q(".ls-volume");
        this.q(".ls-tool-chat").innerHTML = ICON.chat;
        this.q(".ls-tool-menu").innerHTML = ICON.menu;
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
            if (!sound.muted && !sound.volume) sound.volume = 35;
            sound.save();
            showSound();
        });
        volume.addEventListener("input", function () { sound.volume = Number(volume.value) || 0; sound.muted = false; sound.save(); showSound(); });
        showSound();

        this.q(".ls-tool-chat").addEventListener("click", function () { that.panel("chat", that.q(".ls-chat").hidden); });
        this.q(".ls-tool-menu").addEventListener("click", function () { that.panel("menu", that.q(".ls-menu").hidden); });
        this.q(".ls-close").addEventListener("click", function () { that.panel("chat", false); that.q(".ls-tool-chat").focus(); });
        var tabs = this.root.querySelectorAll(".ls-tab");
        tabs.forEach(function (tab) {
            tab.addEventListener("click", function () {
                tabs.forEach(function (t) {
                    t.setAttribute("aria-selected", t === tab ? "true" : "false");
                    that.q(".ls-pane-" + t.dataset.tab).hidden = t !== tab;
                });
                that.panel("chat", true);
            });
        });

        var paces = this.root.querySelectorAll(".ls-pace button[data-pace]");
        function showPace() { paces.forEach(function (b) { b.setAttribute("aria-pressed", (b.dataset.pace === "fast") === that.fast ? "true" : "false"); }); }
        paces.forEach(function (b) { b.addEventListener("click", function () { that.fast = b.dataset.pace === "fast"; stored("lightsaberPace", b.dataset.pace); showPace(); }); });
        showPace();
        var switches = this.root.querySelectorAll(".ls-track button");
        function showTracking() { switches.forEach(function (b) { b.setAttribute("aria-pressed", (b.dataset.track === "on") === that.tracking ? "true" : "false"); }); }
        switches.forEach(function (b) {
            b.addEventListener("click", function () {
                that.tracking = b.dataset.track === "on";
                stored("lightsaberTracker", b.dataset.track);
                showTracking();
                that.q(".ls-tracker").dataset.key = "";
                that.choicesKey = null;
                if (that.view) that.drawChoices();
            });
        });
        showTracking();
        var tips = this.root.querySelectorAll(".ls-tips button");
        function showTips() { tips.forEach(function (b) { b.setAttribute("aria-pressed", (b.dataset.tips === "on") === that.tips ? "true" : "false"); }); }
        tips.forEach(function (b) {
            b.addEventListener("click", function () {
                that.tips = b.dataset.tips === "on";
                stored("lightsaberTips", b.dataset.tips);
                showTips();
                that.choicesKey = null;
                if (that.view) that.drawChoices();
            });
        });
        showTips();
        function helpSeen() { that.q(".ls-help").hidden = true; stored("lightsaberHelp", "seen"); }
        this.q(".ls-show-help").addEventListener("click", function () { that.panel("menu", false); that.q(".ls-help").hidden = false; });
        this.q(".ls-help-ok").addEventListener("click", helpSeen);
        this.q(".ls-leave").addEventListener("click", function () { that.leave(); });

        // The help closes with a tap anywhere beside it
        document.addEventListener("pointerdown", function (e) {
            var help = that.q(".ls-help");
            if (!help.hidden && !help.contains(e.target)) helpSeen();
        });
        // Clicking the duel skips ahead to where things stand
        this.root.addEventListener("click", function (e) {
            if (e.target.closest(".ls-dialog") && !e.target.closest(".ls-dialog-in")) { that.closeDialog(); return; }
            if (e.target.closest("button, a, input, .ls-panel, .ls-dialog, .ls-finish, .ls-bet, .ls-attack, .ls-tray")) return;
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
        var on = document.activeElement, dialog = this.q(".ls-dialog");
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
        if (e.repeat || e.ctrlKey || e.altKey || e.metaKey || !dialog.hidden || !this.view) return;
        if (on && /^(INPUT|TEXTAREA|SELECT)$/.test(on.tagName)) return;
        var d = this.open();
        if (d && d.ask === "attack" && /^[123]$/.test(e.key)) {
            var choice = L.attackChoices(this.view, d)[Number(e.key) - 1];
            if (choice && choice.option) this.decide(choice.option);
            return;
        }
        if (d && d.ask === "activate" && /^[0-3]$/.test(e.key)) {
            var force = L.places(d, []).activate.filter(function (o) { return o.action === "activate" + e.key; })[0];
            if (force) this.decide(force);
            return;
        }
        if ((e.key !== " " && e.key !== "Enter") || (on && on !== document.body && /^(BUTTON|A)$/.test(on.tagName))) return;
        e.preventDefault();
        if (this.playing) { this.skip(); this.skippedAt = Date.now(); return; }
        // not straight after a skip: that key was for the pictures, not for the question behind them
        if (!d || Date.now() - (this.skippedAt || 0) <= (L.pressInfo(this.view, d) ? 700 : 350)) return;
        if (d.ask === "bet") { if (this.submitBet) this.submitBet(); return; }
        var main = L.places(d, []).main;
        if (main) this.decide(main);
    };

    T.leave = function () {
        var that = this, v = this.view, bet = v && v.stakes && !v.stakes.forFun && v.stakes.bet;
        if (!this.playingSeat || !v || v.finished) { window.location.href = window.Visitor ? Visitor.hall() : "hall.html"; return; }
        var box = clear(this.q(".ls-dialog")), inner = el("div", "ls-dialog-in"), side = el("div", "ls-dialog-side"), go = el("button", "ls-btn ls-btn-danger", "Leave the duel");
        this.panel("", false);
        this.focusBack = null;
        side.appendChild(el("h2", null, "Leave the duel?"));
        side.appendChild(el("p", null, this.who(v.duelists[1]) + " wins if you leave now" + (bet ? ", and you lose your bet of " + credits(bet) + "." : ".")));
        go.addEventListener("click", function () {
            go.disabled = true;
            that.over = true;
            var hall = function () { window.location.href = window.Visitor ? Visitor.hall() : "hall.html"; };
            that.comm.concede({ "0": hall, "403": hall, "404": hall, "410": hall }, hall);
            setTimeout(hall, 4000);
        });
        side.appendChild(go);
        this.openDialog(box, inner, side, "Leave the duel?", "Stay");
        side.lastChild.focus();
    };

    return LightsaberTablePage;
})();

$(document).ready(function () {
    window.lightsaberPage = new LightsaberTablePage();
    window.lightsaberPage.start();
});
