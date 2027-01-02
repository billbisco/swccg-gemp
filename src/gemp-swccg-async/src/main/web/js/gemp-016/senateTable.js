// The Senate Politics page. A debate is a GEMP game: this page keeps the normal game connection (decisions, spectators,
// chat) and draws the debate from /senate/view, which says what this viewer may see and everything that has happened. It
// shows the debate as a live broadcast: two monitors with whoever speaks, the seats of the chamber between them, and the
// rancor. What happened is played one event after the other; a click goes on to the next.
var SenateTablePage = (function () {
    var L = SenateLogic;
    var ICON = {
        chat: "<svg viewBox='0 0 24 24' aria-hidden='true'><path d='M4 5h16v11H10l-5 4v-4H4z'/></svg>",
        menu: "<svg viewBox='0 0 24 24' aria-hidden='true'><path d='M4 7h16M4 12h16M4 17h16'/></svg>",
        on: "<svg viewBox='0 0 24 24' aria-hidden='true'><path d='M4 9h4l5-4v14l-5-4H4z M16 9a4 4 0 0 1 0 6M18.5 6.5a7.5 7.5 0 0 1 0 11'/></svg>",
        off: "<svg viewBox='0 0 24 24' aria-hidden='true'><path d='M4 9h4l5-4v14l-5-4H4z M16.5 9.5l5 5M21.5 9.5l-5 5'/></svg>"
    };
    var TONE = { "case": "Makes the case", thunder: "Thunders", accuse: "Accuses" };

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
    function credits(n) { return n + (n === 1 ? " credit" : " credits"); }
    function plain(text) { return String(text || "").replace(/<[^>]*>/g, ""); }

    function SenateTablePage() {
        this.gameId = getUrlParam("gameId");
        this.comm = new GempSwccgCommunication(GEMP_SERVER, function () { });
        this.root = document.getElementById("senate");
        this.view = null;
        this.shown = null;
        this.lastEvent = null;      // id of the newest event played or queued; null before the first view
        this.queue = [];
        this.playing = null;
        this.answered = null;
        this.past = [];             // the last things that happened, in words
        this.speaker = {};          // seat: the card id of whoever is on that side's monitor
        this.fast = stored("senatePace") === "fast";
        this.sound = new SenateSound();
    }
    var T = SenateTablePage.prototype;

    T.q = function (sel) { return this.root.querySelector(sel); };
    T.indexOf = function (seat) { return this.view.sides.findIndex(function (s) { return s.seat === seat; }); };
    T.sideOf = function (i) { return this.root.querySelector(".se-side-" + i); };

    T.start = function () {
        var that = this;
        this.bindChrome();
        this.buildChart();
        this.ticker();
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
            "401": function () { that.fatal("Your sign-in has ended. Sign in again, then reopen the debate from the Hall."); },
            "403": function () { that.fatal("This debate is private."); },
            "404": function () { that.fatal("This debate is over."); },
            "409": function () { that.fatal("This debate is open in another window."); },
            "410": function () { that.fatal("You were away too long and the debate let you go. Reopen it from the Hall."); }
        };
    };
    T.refresh = function () {
        var that = this;
        if (this.refreshing) { this.refreshAgain = true; return; }
        this.refreshing = true;
        $.ajax({
            type: "GET",
            url: GEMP_SERVER + "/senate/view/" + encodeURIComponent(this.gameId),
            cache: false,
            timeout: 20000,
            data: { participantId: getUrlParam("participantId") },
            dataType: "json",
            success: function (view) {
                that.refreshing = false;
                if (that.lost) { that.lost = false; that.call("Back in the chamber."); }
                if (view && view.sides && view.sides.length) that.take(view);
                if (that.refreshAgain) { that.refreshAgain = false; that.refresh(); }
            },
            error: function (xhr) {
                that.refreshing = false;
                if (xhr && xhr.status === 403) that.fatal("This debate is private.");
                else if (xhr && xhr.status === 404 && !that.over) that.fatal("This debate is over.");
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
        this.sound.play("tick");
        this.closeDialog();
        this.zoom(null);
        this.accusing = false;
        this.drawDesk();
        this.comm.gameDecisionMade(decision.id, value, this.channelNumber, function (xml) {
            that.readChannel(xml);
            that.refresh();
        }, this.gameErrorMap(function () {
            // Not heard: ask again, unless the answer did arrive and the debate has gone on
            setTimeout(function () { that.answered = null; that.refresh(); }, 1500);
        }));
    };

    // ---- a new view: play what is new, end at what it says
    T.take = function (view) {
        var first = this.lastEvent === null, news;
        this.view = view;
        news = L.pending(view.events, this.lastEvent || 0);
        if (first) {
            // A debate that has just begun is played from its opening; whoever comes later sees where it stands
            var opening = view.number <= 1 && !document.hidden && news.length < 30;
            this.shown = opening ? L.shownAtStart(view) : L.shownFrom(view);
            this.queue = opening ? news : [];
            this.dress();
            this.root.classList.remove("se-loading");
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
        var that = this, e;
        if (this.playing) return;
        e = this.queue.shift();
        if (!e) { this.settle(); return; }
        this.playing = e;
        this.applyEvent(e);
        try { this.show(e); } catch (x) { if (window.console) console.warn(x); }
        this.drawAll();
        clearTimeout(this.timer);
        this.timer = setTimeout(function () { that.playing = null; that.next(); }, L.time(e, this.fast));
    };
    T.applyEvent = function (e) {
        if (e.seat && e.actor && /^(speech|accuse|comeback|join|say)$/.test(e.type)) this.speaker[e.seat] = e.actor;
        L.apply(this.shown, e, this.view);
        if (e.text && !/^(session|say)$/.test(e.type)) { this.past.push(plain(e.text)); if (this.past.length > 5) this.past.shift(); }
        if (e.type === "session") this.speaker = {};
    };
    /** A click or a key: on to the next event. */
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
    T.settle = function () {
        if (!this.view) return;
        this.shown = L.shownFrom(this.view);
        this.big(null);
        this.q(".se-uproar").hidden = true;
        this.root.classList.remove("se-shakes");
        this.drawAll();
        if (this.view.finished) this.showFinish();
    };
    T.replay = function (node, cls) { node.classList.remove(cls); void node.offsetWidth; node.classList.add(cls); };

    // ---- how each event looks
    T.show = function (e) {
        var i = e.seat ? Math.max(0, this.indexOf(e.seat)) : -1, handler = this["on_" + e.type];
        if (!/^(answer|calm|verdict|votes|destiny|sense|repeal|assassin|effect)$/.test(e.type)) this.big(null);
        if (e.type !== "uproar" && e.type !== "say") this.q(".se-uproar").hidden = true;
        if (handler) handler.call(this, e, i);
        else this.call(e.text);
    };
    T.on_bet = T.on_draw = T.on_look = T.on_took = function () { };
    T.on_session = function () { this.caption(0, null); this.caption(1, null); this.call(""); };
    T.on_say = function (e, i) {
        if (i < 0) { this.call(e.line, "The Chair"); if (/ORDER|Order!/.test(e.line)) this.sound.play("gavel"); return; }
        this.caption(i, e.line);
        this.sound.play("step");
    };
    T.on_initiative = function (e) {
        this.big(e.cards, { text: e.text });
        this.sound.play("card");
    };
    T.on_motion = function (e) {
        this.call("");
        this.big([e.card], { title: e.card.title, text: "\u201c" + e.resolution + "\u201d", large: true });
        this.replay(this.q(".se-motion"), "se-new");
        this.sound.play("gavel");
    };
    T.on_join = function (e) { this.call(e.text); this.sound.play("step"); };
    T.on_leave = function (e) { this.call(e.text); this.sound.play("gasp"); };
    T.on_speech = function (e, i) {
        this.caption(1 - i, null);
        this.caption(i, e.line || "\u2026", e.tone, TONE[e.tone]);
        this.call("");
        this.sound.play(e.tone === "thunder" ? "thunder" : "step");
        if (e.tone === "thunder") this.replay(this.sideOf(i).querySelector(".se-screen"), "se-quakes");
    };
    T.on_accuse = function (e, i) {
        var whom = L.find(this.shown, e.target);
        if (whom) this.speaker[whom.seat] = e.target;
        this.caption(1 - i, null);
        this.caption(i, e.line, "accuse", "Accuses " + (whom ? whom.delegate.name : ""));
        this.call("");
        this.sound.play("gasp");
        this.replay(this.sideOf(i).querySelector(".se-screen"), "se-quakes");
    };
    T.on_comeback = function (e, i) {
        this.caption(i, e.line, e.success ? "good" : "poor", e.success ? "A good comeback" : "Answers");
        this.sound.play(e.success ? "applause" : "step");
    };
    T.on_destiny = function (e) {
        this.big(e.card ? [e.card] : [], { pop: number(e.value), text: e.uproar ? "Too much!" : e.text, bad: e.uproar });
        this.sound.play("card");
    };
    T.on_votes = function (e, i) {
        this.big(null);
        this.sum(i, e);
        this.call(e.text);
        this.sound.play(e.value >= 7 ? "applause" : e.value ? "tick" : "boo");
    };
    T.on_verdict = function (e) {
        this.big(e.card ? [e.card] : [], { pop: number(e.value), text: e.text, bad: !e.success });
        this.sound.play(e.success ? "gasp" : e.good ? "applause" : "boo");
    };
    T.on_play = function (e) {
        this.big([e.card], { title: e.card.title, text: e["short"] });
        this.call(e.text);
        this.sound.play("card");
    };
    T.on_answer = T.on_calm = T.on_sense = T.on_repeal = T.on_assassin = T.on_effect = function (e) {
        this.call(e.text);
        if (e.card) this.big([e.card], { pop: number(e.card.destiny), text: e.text });
        this.sound.play(e.type === "assassin" ? "gasp" : "tick");
    };
    T.on_ability = function (e) {
        this.call(e.text);
        if (e.card) this.big([e.card], { text: e.text });
        this.sound.play("card");
    };
    T.on_voteNow = function (e) { this.call(e.text); this.sound.play("gavel"); };
    T.on_rollCall = function (e, i) {
        this.caption(0, null);
        this.caption(1, null);
        this.big(e.cards, { text: e.text + (e.bonus ? " (" + e.bonus + " of them by law or by charm.)" : "") });
        this.sum(i, { value: e.value, parts: null });
        this.sound.play("card");
    };
    T.on_uproar = function (e) {
        var box = this.q(".se-uproar");
        box.hidden = false;
        this.replay(box, "se-roars");
        this.replay(this.root, "se-shakes");
        this.call(e.text);
        this.sound.play("roar");
    };
    T.on_result = function (e, i) {
        this.caption(0, null);
        this.caption(1, null);
        this.big([e.card], { title: e.carried ? "Carried" : "Defeated", text: e.text, large: true, stamp: e.carried ? "Carried" : "Defeated", side: i });
        this.sound.play("gavel");
    };
    T.on_finish = function (e, i) { this.sound.play(this.view.sides[0].you && i !== 0 ? "lose" : "win"); };

    /** Words on a monitor; null takes them off. */
    T.caption = function (i, line, tone, how) {
        var box = this.sideOf(i).querySelector(".se-caption");
        clear(box);
        box.className = "se-caption" + (tone ? " se-tone-" + tone : "") + (line ? " se-says" : "");
        if (!line) return;
        if (how) box.appendChild(el("b", null, how));
        box.appendChild(el("p", line.length > 80 ? "se-long" : null, "\u201c" + line + "\u201d"));
    };
    /** The votes a speech has won, with where they come from. */
    T.sum = function (i, e) {
        var box = clear(this.sideOf(i).querySelector(".se-sum"));
        (e.parts || []).forEach(function (p) {
            var part = el("span", p.value < 0 ? "se-less" : null, p.label + " ");
            part.appendChild(el("b", null, signed(p.value)));
            box.appendChild(part);
        });
        box.appendChild(el("strong", null, "+" + e.value + (e.value === 1 ? " vote" : " votes")));
        this.replay(box, "se-shows");
    };
    T.call = function (text, who) {
        var box = clear(this.q(".se-call"));
        if (!text) return;
        if (who) box.appendChild(el("b", null, who));
        box.appendChild(el("span", null, who ? "\u201c" + text + "\u201d" : plain(text)));
        this.replay(box, "se-calls");
    };
    /** One or two cards held up in the middle, with words; null puts them down. */
    T.big = function (cards, about) {
        var box = clear(this.q(".se-big")), that = this, row, words;
        box.className = "se-big";
        if (!cards) return;
        about = about || {};
        row = box.appendChild(el("div", "se-big-cards"));
        cards.forEach(function (c) { if (c) row.appendChild(that.face(c.blueprintId, true)); });
        if (about.pop) row.appendChild(el("b", "se-pop", about.pop));
        if (about.stamp) row.appendChild(el("b", "se-stamp", about.stamp));
        words = box.appendChild(el("div", "se-big-words"));
        if (about.title) words.appendChild(el("h2", null, about.title));
        if (about.text) words.appendChild(el("p", null, plain(about.text)));
        box.classList.add("se-up");
        box.classList.toggle("se-large", !!about.large);
        box.classList.toggle("se-bad", !!about.bad);
        if (about.side != null) box.dataset.side = this.view.sides[about.side].side;
    };

    // ---- cards
    T.face = function (blueprintId, large) {
        var box = el("div", "se-face"), img = el("img"), url = blueprintId ? Card.getImageUrl(blueprintId) : null;
        img.alt = "";
        img.draggable = false;
        if (url && large) img.src = Card.resUrl(url);
        else if (url) Card.setFaceSrc(img, url);
        box.appendChild(img);
        return box;
    };
    /** Hover shows a card large, with what it does here. */
    T.inspectable = function (node, card, lines) {
        var that = this;
        node.addEventListener("pointerenter", function (e) {
            if (e.pointerType === "touch") return;
            clearTimeout(that.zoomTimer);
            that.zoomTimer = setTimeout(function () { that.zoom(card, node, lines); }, 260);
        });
        node.addEventListener("pointerleave", function () { clearTimeout(that.zoomTimer); that.zoom(null); });
    };
    T.zoom = function (card, node, lines) {
        var box = clear(this.q(".se-zoom")), spot, left;
        clearTimeout(this.zoomTimer);
        box.hidden = true;
        if (!card || !document.contains(node)) return;
        box.hidden = false;
        box.appendChild(this.face(card.blueprintId, true));
        (lines || []).forEach(function (line) { if (line) box.appendChild(el("p", null, line)); });
        spot = node.getBoundingClientRect();
        left = spot.right + 12;
        if (left + 320 > window.innerWidth) left = Math.max(8, spot.left - 332);
        box.style.left = left + "px";
        box.style.top = Math.max(8, Math.min(window.innerHeight - box.offsetHeight - 8, spot.top + spot.height / 2 - box.offsetHeight / 2)) + "px";
    };
    T.openCard = function (card, title, lines, option) {
        var that = this, box = clear(this.q(".se-dialog")), inner = box.appendChild(el("div", "se-dialog-in")), side = el("div", "se-dialog-side"), close = el("button", "se-btn", "Close");
        this.zoom(null);
        this.focusBack = document.activeElement;
        if (card) inner.appendChild(this.face(card.blueprintId, true));
        inner.appendChild(side);
        side.appendChild(el("h2", null, title));
        lines.forEach(function (line) { if (line) side.appendChild(el("p", null, line)); });
        if (option) side.appendChild(this.button(option, "se-btn-main"));
        close.addEventListener("click", function () { that.closeDialog(); });
        side.appendChild(close);
        box.setAttribute("aria-label", title);
        box.hidden = false;
        side.querySelector("button").focus({ preventScroll: true });
        return side;
    };
    T.closeDialog = function () {
        var box = this.q(".se-dialog");
        if (box.hidden) return;
        box.hidden = true;
        clear(box);
        if (this.focusBack && document.contains(this.focusBack)) this.focusBack.focus();
    };

    // ---- what stands
    T.dress = function () {
        var that = this, v = this.view;
        this.playingSeat = v.role === "player";
        this.root.classList.toggle("se-watching", !this.playingSeat);
        document.title = "Senate: " + v.sides.map(function (s) { return s.name; }).join(" against ");
        this.root.dataset.you = v.sides[0].side;
        v.sides.forEach(function (s, i) {
            var box = clear(that.sideOf(i)), screen = box.appendChild(el("div", "se-screen")), third;
            box.dataset.side = s.side;
            box.setAttribute("aria-label", (s.you ? "Your side: " : "The other side: ") + s.name);
            screen.appendChild(el("img", "se-face-now")).alt = "";
            screen.appendChild(el("div", "se-scan"));
            screen.appendChild(el("div", "se-sum"));
            var caption = el("div", "se-caption");
            caption.setAttribute("role", "status");
            screen.appendChild(caption);
            third = screen.appendChild(el("button", "se-third"));
            third.appendChild(el("b"));
            third.appendChild(el("span"));
            third.addEventListener("click", function (e) { e.stopPropagation(); that.openSide(i); });
            screen.appendChild(el("div", "se-cam"));
            box.appendChild(el("div", "se-state"));
            box.appendChild(el("div", "se-floor"));
        });
        this.q(".se-help-goal").textContent = "The first to have " + v.target + " motions go their way wins.";
        this.helpDue = this.playingSeat && stored("senateHelp") !== "seen";
        if (this.helpDue && !((v.decision || {}).ask === "bet" && window.innerWidth < 1000)) this.showHelp();
    };
    T.showHelp = function () { this.helpDue = false; this.q(".se-help").hidden = false; };

    T.drawAll = function () {
        if (!this.view || !this.shown) return;
        this.drawMotion();
        this.drawSides();
        this.drawChart();
        this.drawRancor();
        this.drawDesk();
    };

    T.drawMotion = function () {
        var box = this.q(".se-motion"), m = this.shown.motion, that = this, key = m ? m.title + m.agenda : "none" + this.shown.number, words, facts;
        if (box.dataset.key === key) return;
        box.dataset.key = key;
        clear(box);
        if (!m) { box.appendChild(el("p", "se-resolution", this.shown.number ? "Motion " + this.shown.number + ": the floor is open for proposals" : "The Galactic Senate is in session")); return; }
        var card = el("button", "se-motion-card");
        card.appendChild(this.face(m.blueprintId, false));
        card.setAttribute("aria-label", m.title);
        this.inspectable(card, m, [m.law ? "If carried: " + m.law : null]);
        card.addEventListener("click", function (e) { e.stopPropagation(); that.openCard(m, m.title, [m.resolution, m.agenda ? "Agenda: " + m.agenda.toLowerCase() + "." : null, m.ruleText ? m.rule + ": " + m.ruleText : null, m.law ? "If carried: " + m.law : null]); });
        box.appendChild(card);
        words = box.appendChild(el("div", "se-motion-words"));
        words.appendChild(el("p", "se-resolution", m.resolution));
        facts = words.appendChild(el("p", "se-facts"));
        facts.appendChild(el("span", null, "Motion " + this.shown.number + ": " + m.title));
        if (m.agenda) facts.appendChild(el("span", "se-agenda", "Agenda: " + m.agenda.toLowerCase()));
        if (m.rule) { var rule = facts.appendChild(el("span", "se-rule", m.rule)); rule.title = m.ruleText; }
    };

    T.drawSides = function () {
        var that = this, decision = this.open(), places = L.places(decision);
        this.chosen = L.speakerOf(places, this.chosen);
        this.view.sides.forEach(function (s, i) {
            var box = that.sideOf(i), now = that.shown.seats[s.seat], id = i === 0 && decision && decision.ask === "turn" && that.chosen ? that.chosen : that.speaker[s.seat], on = null;
            now.floor.forEach(function (d) { if (d.cardId === id) on = d; });
            on = on || now.floor[0];
            if (!on) return;
            var img = box.querySelector(".se-face-now"), url = on.portrait || "";
            if (img.getAttribute("src") !== url) { img.setAttribute("src", url); that.replay(img, "se-cuts"); }
            box.querySelector(".se-third b").textContent = on.name;
            box.querySelector(".se-third span").textContent = on.leader ? s.world : on.agendas ? "For " + on.agendas.join(", ") : "";
            box.querySelector(".se-screen").classList.toggle("se-off", !!on.shamed);
            box.classList.toggle("se-turn", that.view.turn === s.seat && !that.playing);
            that.drawState(box.querySelector(".se-state"), s, now);
            that.drawFloor(box.querySelector(".se-floor"), s, now, i, places);
            box.querySelector(".se-cam").classList.toggle("se-on", !!s.hovercam);
        });
    };
    T.drawState = function (box, s, now) {
        var that = this, key = JSON.stringify([now.wins, now.force, s.handCount, s.nextBonus, s.nextRancor, s.hushed, s.laws.length]);
        if (box.dataset.key === key) return;
        box.dataset.key = key;
        clear(box);
        var wins = box.appendChild(el("span", "se-wins"));
        wins.setAttribute("role", "img");
        wins.setAttribute("aria-label", now.wins + " of " + this.view.target + " motions");
        for (var k = 0; k < this.view.target; k++) wins.appendChild(el("i", k < now.wins ? "se-won" : null));
        function fact(name, value) { var f = box.appendChild(el("span", "se-fact", name + " ")); f.appendChild(el("b", null, number(value))); }
        fact("Force", now.force);
        fact("Hand", s.handCount);
        if (s.nextBonus) box.appendChild(el("span", "se-note", "Next speech " + signed(s.nextBonus)));
        if (s.nextRancor) box.appendChild(el("span", "se-note se-less", "Next rancor " + signed(s.nextRancor)));
        if (s.hushed) box.appendChild(el("span", "se-note se-less", "No thunder"));
        s.laws.forEach(function (law) {
            var chip = box.appendChild(el("button", "se-law"));
            chip.appendChild(that.face(law.blueprintId, false));
            chip.setAttribute("aria-label", "Law: " + law.title + ". " + law.law);
            that.inspectable(chip, law, ["Law: " + law.law]);
            chip.addEventListener("click", function (e) { e.stopPropagation(); that.openCard(law, law.title, ["Law: " + law.law]); });
        });
    };
    T.drawFloor = function (box, s, now, i, places) {
        var that = this, turn = Object.keys(places.speakers).length > 0;
        var key = JSON.stringify([now.floor.map(function (d) { return [d.cardId, d.spoken, d.shamed, d.politics, d.onTopic]; }), turn && i === 0 ? Object.keys(places.speakers) : 0, this.chosen, this.accusing && this.targets(places)]);
        if (box.dataset.key === key) return;
        box.dataset.key = key;
        var had = {};
        box.querySelectorAll("[data-card]").forEach(function (n) { had[n.dataset.card] = true; });
        clear(box);
        now.floor.forEach(function (d) {
            var pod = el("button", "se-pod" + (d.spoken ? " se-spoken" : "") + (d.shamed ? " se-shamed" : "") + (had[d.cardId] ? "" : " se-arrives")), can = i === 0 && places.speakers[d.cardId], target = that.accusing && i === 1 && that.targets(places)[d.cardId];
            var img = pod.appendChild(el("img"));
            img.src = d.portrait || "";
            img.alt = "";
            pod.dataset.card = d.cardId;
            pod.appendChild(el("b", null, number(d.politics)));
            if (d.onTopic) pod.appendChild(el("i", "se-star", "\u2605")).title = "On the agenda";
            pod.appendChild(el("span", null, d.name));
            if (can) pod.classList.add("se-can");
            if (can && d.cardId === that.chosen) pod.classList.add("se-chosen");
            if (target) pod.classList.add("se-aim");
            pod.setAttribute("aria-label", d.name + ", politics " + number(d.politics) + (d.onTopic ? ", on the agenda" : "") + (d.shamed ? ", silenced" : d.spoken ? ", has spoken" : ""));
            that.inspectable(pod, d, [d.perk, d.agendas ? "Agenda: " + d.agendas.join(", ") + "." : null]);
            pod.addEventListener("click", function (e) {
                e.stopPropagation();
                if (target) { that.decide(target); return; }
                if (can) { that.chosen = d.cardId; that.accusing = false; that.sound.play("tick"); that.drawAll(); return; }
                that.openCard(d, d.name, ["Politics " + number(d.politics) + ".", d.agendas ? "Agenda: " + d.agendas.join(", ") + "." : null, d.perk, d.shamed ? "Silenced until the next motion." : d.spoken ? "Has spoken on this motion." : null]);
            });
            box.appendChild(pod);
        });
        for (var k = now.floor.length; k < 4; k++) box.appendChild(el("div", "se-pod se-empty"));
    };
    /** Whom the chosen delegate may accuse: card id to option. */
    T.targets = function (places) {
        var out = {};
        (places.speakers[this.chosen] || []).forEach(function (o) { if (o.action === "accuse") out[o.target] = o; });
        return out;
    };
    T.openSide = function (i) {
        var s = this.view.sides[i], d = s.floor[0];
        this.openCard(d, s.name, [s.ability + (s.abilityUsed ? " (Used.)" : ""), d && d.perk ? d.perk : null].concat(s.laws.map(function (law) { return "Law: " + law.law; })));
    };

    // ---- the chamber: seats and rancor
    T.buildChart = function () {
        var ns = "http://www.w3.org/2000/svg", svg = document.createElementNS(ns, "svg");
        svg.setAttribute("viewBox", "0 0 200 104");
        this.seats = L.seats().map(function (p) {
            var c = document.createElementNS(ns, "ellipse");
            c.setAttribute("cx", p.x.toFixed(1));
            c.setAttribute("cy", p.y.toFixed(1));
            c.setAttribute("rx", "4.1");
            c.setAttribute("ry", "2.9");
            c.setAttribute("transform", "rotate(" + (p.turn * 180 / Math.PI - 90).toFixed(0) + " " + p.x.toFixed(1) + " " + p.y.toFixed(1) + ")");
            svg.appendChild(c);
            return c;
        });
        var box = this.q(".se-chart"), words = el("div", "se-count");
        box.appendChild(svg);
        words.appendChild(el("b", "se-count-0", "0"));
        words.appendChild(el("span", null, "votes"));
        words.appendChild(el("b", "se-count-1", "0"));
        box.appendChild(words);
    };
    T.drawChart = function () {
        var v = this.view, left = this.shown.seats[v.sides[0].seat].votes, right = this.shown.seats[v.sides[1].seat].votes, held = L.held(left, right), n = this.seats.length, that = this;
        this.seats.forEach(function (c, k) {
            var side = k < held[0] ? v.sides[0].side : k >= n - held[1] ? v.sides[1].side : "";
            if (c.dataset.side !== side) c.dataset.side = side;
        });
        [left, right].forEach(function (votes, i) {
            var b = that.q(".se-count-" + i);
            b.dataset.side = v.sides[i].side;
            b.classList.toggle("se-ahead", i ? right > left : left > right);
            if (b.textContent !== String(votes)) { b.textContent = votes; that.replay(b, "se-bump"); }
        });
        this.q(".se-chart").setAttribute("aria-label", v.sides[0].name + " " + left + " votes, " + v.sides[1].name + " " + right);
    };
    T.drawRancor = function (extra) {
        var box = this.q(".se-rancor"), m = this.shown.motion, patience = m && m.patience ? m.patience : 0, r = Math.min(this.shown.rancor, patience || 99), mood = L.mood(this.shown.rancor, patience), k;
        this.root.dataset.mood = mood;
        this.sound.murmur(patience ? Math.min(1, 0.15 + 0.85 * this.shown.rancor / patience) : 0.12);
        var key = [r, patience, extra || 0].join();
        if (box.dataset.key === key) return;
        box.dataset.key = key;
        clear(box);
        var beast = box.appendChild(el("img", "se-beast"));
        beast.src = "images/senate/rancor.webp";
        beast.alt = "";
        var bar = box.appendChild(el("div", "se-bar"));
        for (k = 0; k < (patience || 12); k++) bar.appendChild(el("i", k < r ? "se-lit" : k < r + (extra || 0) ? "se-would" : null)).style.setProperty("--heat", patience ? k / patience : 0);
        var words = box.appendChild(el("span", null, "Rancor "));
        words.appendChild(el("b", null, String(this.shown.rancor)));
        if (patience) words.appendChild(document.createTextNode(" of " + patience + (extra && r + extra >= patience ? ": uproar!" : "")));
        box.setAttribute("aria-label", "Rancor " + this.shown.rancor + (patience ? " of " + patience : ""));
    };

    // ---- the desk: hand and choices
    T.open = function () {
        var d = this.view && this.view.decision;
        return d && this.playingSeat && !this.view.finished && d.id !== this.answered && !this.playing && !this.queue.length ? d : null;
    };
    T.button = function (o, cls, label) {
        var that = this, b = el("button", "se-btn " + (cls || ""));
        b.appendChild(el("span", "se-btn-label", label || o.label));
        if (o.cost) b.appendChild(el("span", "se-btn-cost", o.cost));
        b.addEventListener("click", function (e) { e.stopPropagation(); that.decide(o); });
        return b;
    };
    T.drawDesk = function () {
        var d = this.open(), key = [d && d.id, this.playing ? this.playing.id : 0, this.answered, this.chosen, this.accusing, this.view.finished].join();
        if (this.deskKey === key) return;
        this.deskKey = key;
        var places = L.places(d);
        this.root.classList.toggle("se-asked", !!d);
        if (this.helpDue && d && d.ask !== "bet") this.showHelp();
        this.drawHand(places);
        this.drawTray(d, places);
        this.drawBet(d);
        this.drawActions(d, places);
    };
    T.drawHand = function (places) {
        var that = this, me = this.view.sides[0], box = clear(this.q(".se-hand")), hand = me.hand || [];
        box.hidden = !this.playingSeat;
        hand.forEach(function (c) {
            var o = places.hand[c.cardId] || same(c), card = el("div", "se-card" + (o ? " se-can" : "")), look = card.appendChild(el("button", "se-card-face"));
            // a second copy of a card is asked about once
            function same(c) { return Object.keys(places.hand).map(function (id) { return places.hand[id]; }).filter(function (x) { return x.card.blueprintId === c.blueprintId; })[0]; }
            var lines = [c["short"], c.when ? c.when + (c.cost ? ", " + c.cost + " Force." : ".") : c.cost != null ? c.cost + " Force to join." : null];
            look.appendChild(that.face(c.blueprintId, false));
            look.setAttribute("aria-label", c.title + ". " + lines.join(" "));
            that.inspectable(look, c, lines);
            look.addEventListener("click", function (e) { e.stopPropagation(); that.openCard(c, c.title, lines, o); });
            var foot = card.appendChild(el("div", "se-card-foot"));
            if (o) {
                var b = el("button", "se-card-play", o.kind === "join" ? "Call" : o.kind === "cancel" ? "Cancel it" : "Play");
                b.setAttribute("aria-label", o.label + (o.cost ? ", " + o.cost : ""));
                if (o.cost) b.appendChild(el("small", null, o.cost.replace("Use ", "").replace(" Force", "") + " Force"));
                b.addEventListener("click", function (e) { e.stopPropagation(); that.decide(o); });
                foot.appendChild(b);
            } else foot.appendChild(el("span", "se-card-title", c.title));
            box.appendChild(card);
        });
        if (!hand.length) box.appendChild(el("p", "se-none", "Your hand is empty."));
    };

    T.drawActions = function (d, places) {
        var that = this, v = this.view, box = clear(this.q(".se-actions")), me = v.sides[0];
        this.drawRancor();
        if (v.finished) return;
        if (!this.playingSeat) { box.appendChild(el("p", "se-prompt", "You are watching this debate.")); return; }
        if (!d) {
            if (this.playing || this.queue.length) {
                var on = box.appendChild(el("button", "se-btn se-onward", "Continue"));
                on.title = "Space";
                on.addEventListener("click", function (e) { e.stopPropagation(); that.hurry(); });
                this.drawMinutes(box);
            } else box.appendChild(el("p", "se-prompt", this.answered ? "\u2026" : v.sides[1].name + " is thinking\u2026"));
            if (!this.playing && !this.queue.length) this.drawMinutes(box);
            return;
        }
        if (d.ask === "bet" || places.motions.length || places.picks.length || places.comebacks.length) return;
        box.appendChild(el("p", "se-prompt", plain(d.text)));
        if (d.ask === "turn") {
            this.drawSpeeches(box, places);
            var more = box.appendChild(el("div", "se-more"));
            places.abilities.forEach(function (o) { var b = that.button(o, "se-btn-small"); b.title = o.detail; more.appendChild(b); });
            if (places.yield) { var y = this.button(places.yield, "se-btn-small se-yield"); y.title = places.yield.detail; more.appendChild(y); }
            if (me.next && me.next.length) {
                var next = box.appendChild(el("p", "se-next", "Your next destinies: "));
                me.next.forEach(function (n) { next.appendChild(el("i", n === null ? "se-unknown" : null, n === null ? "?" : number(n))); });
                next.title = "You know the cards you have seen: your deck is not shuffled after the start.";
            }
            return;
        }
        // something to say against a speech, about a destiny, or against a card
        places.abilities.forEach(function (o) { var b = that.button(o, "se-btn-main"); b.appendChild(el("span", "se-btn-detail", o.detail)); box.appendChild(b); });
        Object.keys(places.hand).forEach(function (id) { var o = places.hand[id], b = that.button(o, "se-btn-main"); b.appendChild(el("span", "se-btn-detail", o.detail)); box.appendChild(b); });
        if (places.pass) { var p = this.button(places.pass, ""); if (places.pass.detail) p.appendChild(el("span", "se-btn-detail", places.pass.detail)); box.appendChild(p); }
    };
    /** What has just happened, the newest first. */
    T.drawMinutes = function (box) {
        var list = box.appendChild(el("ul", "se-minutes"));
        this.past.slice(-5).reverse().forEach(function (text) { list.appendChild(el("li", null, text)); });
    };
    /** The three ways to speak, for the delegate who is chosen above. */
    T.drawSpeeches = function (box, places) {
        var that = this, options = places.speakers[this.chosen], floor = this.view.sides[0].floor, who, row, targets, next = (this.view.sides[0].next || [])[0];
        if (!options) { box.appendChild(el("p", "se-hint", "Nobody on your side can speak now. Call a delegate, play a card, or yield.")); return; }
        who = floor.filter(function (d) { return d.cardId === that.chosen; })[0] || {};
        box.appendChild(el("p", "se-hint", who.name + " takes the floor" + (Object.keys(places.speakers).length > 1 ? ". Choose another delegate above." : ".")));
        row = box.appendChild(el("div", "se-speeches"));
        targets = this.targets(places);
        function speech(name, value, note, option, extra, cls) {
            var b = el("button", "se-speech " + cls);
            b.appendChild(el("b", null, name));
            b.appendChild(el("strong", null, value));
            b.appendChild(el("span", null, note));
            b.disabled = !option;
            function would() { that.drawRancor(extra); }
            b.addEventListener("pointerenter", would);
            b.addEventListener("focus", would);
            b.addEventListener("pointerleave", function () { that.drawRancor(); });
            b.addEventListener("blur", function () { that.drawRancor(); });
            row.appendChild(b);
            return b;
        }
        var plainCase = options.filter(function (o) { return o.action === "case"; })[0], thunder = options.filter(function (o) { return o.action === "thunder"; })[0];
        var rise = plainCase ? /Rancor ([+\u2212])(\d+)/.exec(plainCase.detail) : null, up = rise && rise[1] === "+" ? Number(rise[2]) : 0;
        var c = speech("Make the case", plainCase ? plainCase.value + (plainCase.value === 1 ? " vote" : " votes") : "\u2013", plainCase ? (rise ? "Rancor " + rise[1] + rise[2] : "No rancor") : "It would cause an uproar", plainCase, up, "se-do-case");
        if (plainCase) c.addEventListener("click", function (e) { e.stopPropagation(); that.decide(plainCase); });
        var seen = next !== null && next !== undefined;
        var t = speech("Thunder", thunder ? thunder.value + (seen ? next : 0) + (seen ? " votes" : " + destiny") : "\u2013", thunder ? "Rancor +" + (seen ? number(next + this.view.sides[0].nextRancor) : "destiny" + (this.view.sides[0].nextRancor ? " +" + this.view.sides[0].nextRancor : "")) : "Not now", thunder, seen ? next + this.view.sides[0].nextRancor : 0, "se-do-thunder");
        if (thunder) t.addEventListener("click", function (e) { e.stopPropagation(); that.decide(thunder); });
        var can = Object.keys(targets).length;
        var a = speech("Accuse", can ? "Take 3 votes" : "\u2013", can ? (this.accusing ? "Choose whom, above or below" : "Rancor +" + (2 + this.view.sides[0].nextRancor) + ", silences one") : "Nobody to accuse", can, 2 + this.view.sides[0].nextRancor, "se-do-accuse" + (this.accusing ? " se-open" : ""));
        if (can) a.addEventListener("click", function (e) { e.stopPropagation(); that.accusing = !that.accusing; that.sound.play("tick"); that.drawAll(); });
        if (!this.accusing) return;
        var list = box.appendChild(el("div", "se-targets"));
        Object.keys(targets).forEach(function (id) {
            var o = targets[id], b = el("button", "se-btn se-btn-small", o.label.split("accuse ")[1]);
            b.appendChild(el("span", "se-btn-detail", "needs a destiny above " + Math.max(0, o.value) + ", or " + Math.max(0, o.value + 4) + " after a good comeback"));
            b.addEventListener("click", function (e) { e.stopPropagation(); that.decide(o); });
            list.appendChild(b);
        });
    };

    /** Questions with their own place in the middle: which motion, which comeback, which delegate or destiny. */
    T.drawTray = function (d, places) {
        var that = this, tray = clear(this.q(".se-tray")), row;
        tray.hidden = !(places.motions.length || places.picks.length || places.comebacks.length);
        tray.className = "se-tray" + (places.comebacks.length ? " se-tray-comeback" : places.motions.length ? " se-tray-motions" : "");
        if (tray.hidden) return;
        if (places.comebacks.length) {
            tray.appendChild(el("h2", null, "Your comeback?"));
            tray.appendChild(el("p", "se-accusation", d.text));
            places.comebacks.forEach(function (o, k) {
                var b = that.button(o, "se-retort");
                b.dataset.key = k + 1;
                tray.appendChild(b);
            });
            Object.keys(places.hand).forEach(function (id) { var o = places.hand[id], b = that.button(o, "se-btn-main", "Play " + o.label); b.appendChild(el("span", "se-btn-detail", o.detail)); tray.appendChild(b); });
            return;
        }
        tray.appendChild(el("h2", null, plain(d.text)));
        row = tray.appendChild(el("div", "se-tray-row"));
        places.motions.forEach(function (o) {
            var m = o.motion, b = el("button", "se-choice"), words = el("div");
            b.appendChild(that.face(m.blueprintId, true));
            words.appendChild(el("b", null, m.title));
            words.appendChild(el("p", "se-quote", m.resolution));
            words.appendChild(el("p", null, "Agenda: " + m.agenda.toLowerCase() + friends(m) + ". Patience: " + m.patience + "."));
            if (m.rule) words.appendChild(el("p", "se-rule", m.rule + ": " + m.ruleText));
            words.appendChild(el("p", "se-gain", "If carried: " + m.law));
            b.appendChild(words);
            b.addEventListener("click", function (e) { e.stopPropagation(); that.decide(o); });
            row.appendChild(b);
        });
        /** How many of yours are for it. */
        function friends(m) {
            var me = that.view.sides[0], a = m.agenda.toLowerCase(), n = 0;
            me.floor.forEach(function (x) { if (x.agendas.indexOf(a) >= 0) n++; });
            (me.hand || []).forEach(function (x) { if (x.politician && x.politician.agendas.indexOf(a) >= 0) n++; });
            return n ? " (" + n + " of yours)" : " (none of yours)";
        }
        places.picks.forEach(function (o) {
            var b = el("button", "se-pick");
            if (o.card) b.appendChild(that.face(o.card.blueprintId, true));
            b.appendChild(el("b", null, o.label + (o.cost ? " (" + o.cost + ")" : "")));
            if (o.detail) b.appendChild(el("span", null, o.detail));
            b.addEventListener("click", function (e) { e.stopPropagation(); that.decide(o); });
            row.appendChild(b);
        });
        if (places.pass) tray.appendChild(this.button(places.pass, ""));
    };

    // ---- the bet
    T.drawBet = function (d) {
        var that = this, box = clear(this.q(".se-bet")), bet = d && d.ask === "bet" ? d.bet || { min: 1, max: 100 } : null;
        box.hidden = !bet;
        this.submitBet = null;
        if (!bet) return;
        var amount = L.startBet(stored("gempLastBet.senate"), bet), pays = bet.pays != null ? bet.pays : (this.view.stakes || {}).pays;
        box.appendChild(el("h2", null, "What do you bet on yourself?"));
        if (bet.balance != null) box.appendChild(el("p", null, "You have " + credits(bet.balance) + "."));
        var quick = box.appendChild(el("div", "se-quick")), row = box.appendChild(el("div", "se-bet-row")), input = row.appendChild(el("input")), go = row.appendChild(el("button", "se-btn se-btn-main")), win = box.appendChild(el("p", "se-win"));
        input.type = "number";
        input.inputMode = "numeric";
        input.min = bet.min;
        input.max = bet.max;
        input.value = amount;
        input.setAttribute("aria-label", "Your bet, " + bet.min + " to " + bet.max);
        L.quickBets(bet).forEach(function (q) {
            var b = quick.appendChild(el("button", "se-btn se-btn-small", q.label));
            b.setAttribute("aria-label", credits(q.amount));
            b.addEventListener("click", function (e) { e.stopPropagation(); input.value = q.amount; show(); });
        });
        function show() {
            var n = L.validBet(input.value, bet);
            go.textContent = n === null ? "Debate" : "Debate for " + n;
            go.disabled = n === null;
            win.textContent = n === null ? "Bet from " + bet.min + " to " + bet.max + "." : "Win and you get " + credits(L.wins(n, pays)) + ". Lose, and your bet is gone.";
        }
        function submit() {
            var n = L.validBet(input.value, bet);
            if (n === null) { input.focus(); return; }
            stored("gempLastBet.senate", String(n));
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
        var v = this.view, won = v.sides.filter(function (s) { return s.seat === v.winner; })[0], box = clear(this.q(".se-finish")), stakes = v.stakes || {}, that = this;
        if (won) box.dataset.side = won.side;
        if (won) { var img = box.appendChild(el("img")); img.src = won.floor[0] ? won.floor[0].portrait : ""; img.alt = ""; }
        var words = box.appendChild(el("div"));
        words.appendChild(el("h2", null, !won ? "The debate is over" : won.you ? "You win the debate" : won.name + " wins the debate"));
        words.appendChild(el("p", "se-finish-score", v.sides.map(function (s) { return s.name + " " + s.wins; }).join(", ")));
        var table = words.appendChild(el("table")), head = table.appendChild(el("tr"));
        head.appendChild(el("td"));
        v.sides.forEach(function (s) { head.appendChild(el("th", null, s.name)); });
        var sums = v.sides.map(function (s) { return L.summary(v, s.seat); });
        [["Speeches", "speeches"], ["Accusations", "accusations"], ["Delegates silenced", "shamed"], ["Good comebacks", "comebacks"], ["Uproars caused", "uproars"], ["Cards played", "cards"]].forEach(function (line) {
            var tr = table.appendChild(el("tr"));
            tr.appendChild(el("td", null, line[0]));
            sums.forEach(function (s) { tr.appendChild(el("td", null, String(s[line[1]]))); });
        });
        if (!stakes.forFun && stakes.change && this.playingSeat)
            words.appendChild(el("p", "se-money", (stakes.change > 0 ? "You win " : "You lose ") + credits(Math.abs(stakes.change)) + "." + (stakes.balance != null ? " You have " + credits(stakes.balance) + "." : "")));
        var links = words.appendChild(el("div", "se-finish-links")), again = links.appendChild(el("a", "se-btn se-btn-main", this.playingSeat ? "Debate again" : "Start a debate")), hall = links.appendChild(el("a", "se-btn", "Back to the Hall"));
        again.href = "hall.html?senate=1";
        hall.href = "hall.html";
        if (window.Visitor) Visitor.ending(box, "senate");
        box.hidden = false;
        that.q(".se-help").hidden = true;
        box.tabIndex = -1;
        box.focus({ preventScroll: true });
    };
    T.fatal = function (text) {
        // The server closes a finished debate while its end is still being played: the result is coming
        if (this.over || (this.view && this.view.finished)) return;
        this.over = true;
        this.root.classList.remove("se-loading");
        var box = clear(this.q(".se-finish")), words = box.appendChild(el("div")), hall = el("a", "se-btn se-btn-main", "Back to the Hall");
        words.appendChild(el("h2", null, text));
        hall.href = "hall.html";
        words.appendChild(hall);
        box.hidden = false;
        hall.focus();
    };

    // ---- the news, chat, minutes, players, menu
    T.ticker = function () {
        var line = this.q(".se-ticker p"), news = L.NEWS.slice(), i;
        for (i = news.length - 1; i > 0; i--) { var j = Math.floor(Math.random() * (i + 1)), x = news[i]; news[i] = news[j]; news[j] = x; }
        news.forEach(function (n) { line.appendChild(el("span", null, n)); });
    };
    T.startChat = function () {
        var that = this;
        this.chatBox = new ChatBoxUI("Game" + this.gameId, $("#chatBox"), GEMP_SERVER, false, function (players) {
            var box = clear(that.q(".se-pane-players"));
            players.forEach(function (p) { box.appendChild(el("div", "se-player", p)); });
            that.q(".se-tab[data-tab='players']").textContent = "Players (" + players.length + ")";
        }, false, false, [], false);
        this.chatBox.chatUpdateInterval = 3000;
        this.chatBox.beginGameChat();
        var input = this.root.querySelector("#chatBox .chatTalk");
        if (input) { input.setAttribute("aria-label", "Write in the chat"); input.setAttribute("placeholder", "Write in the chat"); }
    };
    T.log = function (events) {
        var list = this.q(".se-pane-log");
        events.forEach(function (e) {
            if (e.text) list.appendChild(el("li", e.type === "motion" || e.type === "session" ? "se-log-motion" : e.type === "result" || e.type === "finish" || e.type === "uproar" ? "se-log-result" : "", plain(e.text)));
        });
        list.scrollTop = list.scrollHeight;
    };
    T.panel = function (name, open) {
        var that = this;
        ["chat", "menu"].forEach(function (n) {
            var show = n === name && open;
            that.q(".se-" + n).hidden = !show;
            that.q(".se-tool-" + n).setAttribute("aria-expanded", show ? "true" : "false");
        });
        if (name === "chat" && open) {
            var log = this.q(".se-pane-log");
            log.scrollTop = log.scrollHeight;
        }
    };
    T.bindChrome = function () {
        var that = this, sound = this.sound, soundButton = this.q(".se-tool-sound"), volume = this.q(".se-volume");
        this.q(".se-tool-chat").innerHTML = ICON.chat;
        this.q(".se-tool-menu").innerHTML = ICON.menu;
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
        this.q(".se-tool-chat").addEventListener("click", function () { that.panel("chat", that.q(".se-chat").hidden); });
        this.q(".se-tool-menu").addEventListener("click", function () { that.panel("menu", that.q(".se-menu").hidden); });
        this.q(".se-close").addEventListener("click", function () { that.panel("chat", false); that.q(".se-tool-chat").focus(); });
        var tabs = this.root.querySelectorAll(".se-tab");
        tabs.forEach(function (tab) {
            tab.addEventListener("click", function () {
                tabs.forEach(function (t) {
                    t.setAttribute("aria-selected", t === tab ? "true" : "false");
                    that.q(".se-pane-" + t.dataset.tab).hidden = t !== tab;
                });
                that.panel("chat", true);
            });
        });
        var paces = this.root.querySelectorAll(".se-pace button");
        function showPace() { paces.forEach(function (b) { b.setAttribute("aria-pressed", (b.dataset.pace === "fast") === that.fast ? "true" : "false"); }); }
        paces.forEach(function (b) { b.addEventListener("click", function () { that.fast = b.dataset.pace === "fast"; stored("senatePace", b.dataset.pace); showPace(); }); });
        showPace();
        function helpSeen() { that.q(".se-help").hidden = true; stored("senateHelp", "seen"); }
        this.q(".se-tool-help").addEventListener("click", function () { var h = that.q(".se-help"); if (h.hidden) h.hidden = false; else helpSeen(); });
        this.q(".se-help-ok").addEventListener("click", helpSeen);
        this.q(".se-leave").addEventListener("click", function () { that.leave(); });
        document.addEventListener("pointerdown", function (e) {
            var help = that.q(".se-help");
            if (!help.hidden && !help.contains(e.target) && !e.target.closest(".se-tool-help")) helpSeen();
        });
        this.root.addEventListener("click", function (e) {
            if (e.target.closest(".se-dialog") && !e.target.closest(".se-dialog-in")) { that.closeDialog(); return; }
            if (e.target.closest("button, a, input, .se-panel, .se-dialog, .se-finish, .se-bet, .se-tray")) return;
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
        var on = document.activeElement, dialog = this.q(".se-dialog"), d;
        if (e.key === "Escape") {
            if (!dialog.hidden) this.closeDialog();
            else this.panel("", false);
            return;
        }
        if (e.repeat || e.ctrlKey || e.altKey || e.metaKey || !dialog.hidden || !this.view) return;
        if (on && /^(INPUT|TEXTAREA|SELECT)$/.test(on.tagName)) return;
        d = this.open();
        if (d && d.ask === "comeback" && /^[123]$/.test(e.key)) {
            var o = L.places(d).comebacks[Number(e.key) - 1];
            if (o) this.decide(o);
            return;
        }
        if ((e.key !== " " && e.key !== "Enter") || (on && on !== document.body && /^(BUTTON|A)$/.test(on.tagName) && !on.classList.contains("se-onward"))) return;
        e.preventDefault();
        if (this.playing) this.hurry();
        else if (d && d.ask === "bet" && this.submitBet) this.submitBet();
    };
    T.leave = function () {
        var that = this, v = this.view, bet = v && v.stakes && !v.stakes.forFun && v.stakes.bet;
        if (!this.playingSeat || !v || v.finished) { window.location.href = window.Visitor ? Visitor.hall() : "hall.html"; return; }
        this.panel("", false);
        var side = this.openCard(null, "Leave the debate?", [v.sides[1].name + " wins if you leave now" + (bet ? ", and you lose your bet of " + credits(bet) + "." : ".")]), go = el("button", "se-btn se-btn-danger", "Leave the debate");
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

    return SenateTablePage;
})();

$(document).ready(function () {
    window.senatePage = new SenateTablePage();
    window.senatePage.start();
});
