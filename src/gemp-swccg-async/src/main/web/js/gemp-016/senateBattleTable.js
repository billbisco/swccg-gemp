// The Senate battle page. A game is a GEMP game: this page keeps the normal game connection (decisions, spectators, chat)
// and draws the Senate from /senatebattle/view, which says what this viewer may see and everything that has happened. It
// looks like a live broadcast: two monitors with whoever speaks, and between them the motion, the seats of the chamber and
// the sum of the battle. What happened is played one event after the other; a click or Space goes on to the next.
var SenateBattlePage = (function () {
    var L = SenateBattleLogic, number = L.number;
    var ICON = {
        chat: "<svg viewBox='0 0 24 24' aria-hidden='true'><path d='M4 5h16v11H10l-5 4v-4H4z'/></svg>",
        menu: "<svg viewBox='0 0 24 24' aria-hidden='true'><path d='M4 7h16M4 12h16M4 17h16'/></svg>",
        on: "<svg viewBox='0 0 24 24' aria-hidden='true'><path d='M4 9h4l5-4v14l-5-4H4z M16 9a4 4 0 0 1 0 6M18.5 6.5a7.5 7.5 0 0 1 0 11'/></svg>",
        off: "<svg viewBox='0 0 24 24' aria-hidden='true'><path d='M4 9h4l5-4v14l-5-4H4z M16.5 9.5l5 5M21.5 9.5l-5 5'/></svg>"
    };
    /** What a player can do at each question, in a line. */
    var HINT = {
        battle: "Play a card or pass. When both sides pass, battle destiny is drawn.",
        forfeit: "Click a senator to forfeit, or choose below."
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
    function low(list) { return (list || []).map(function (a) { return a.toLowerCase(); }).join(", "); }
    function sentence(text) { text = String(text || ""); return text.charAt(0).toUpperCase() + text.slice(1).toLowerCase(); }
    function still() { return window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches; }

    function SenateBattlePage() {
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
        this.motions = {};          // blueprint id: a motion seen before
        this.names = {};            // card id: name
        this.faces = {};            // card id: a senator seen on the floor
        this.texts = {};            // blueprint id: what the card does here
        this.tips = {};             // the tips of the tutorial that have been shown
        this.sound = new SenateMusic("audio/senate/intrigue.mp3");
    }
    var T = SenateBattlePage.prototype;

    T.q = function (sel) { return this.root.querySelector(sel); };
    T.indexOf = function (seat) { return this.view.sides.findIndex(function (s) { return s.seat === seat; }); };
    T.sideOf = function (i) { return this.root.querySelector(".sb-side-" + i); };
    T.nameOf = function (seat) { var i = this.indexOf(seat); return i < 0 ? "" : this.view.sides[i].name; };
    T.words = function (e) {
        var that = this;
        return plain(L.words(e, function (seat) { return that.nameOf(seat); }));
    };

    T.start = function () {
        var that = this;
        this.bindChrome();
        this.buildChart();
        this.ticker();
        this.learnCards();
        this.comm.startGameSession(function (xml) {
            that.readChannel(xml);
            that.startChat();
            that.refresh();
            that.poll();
        }, this.gameErrorMap());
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
            setTimeout(function () { that.poll(); }, 2500);
        }));
    };
    T.gameErrorMap = function (retry) {
        var that = this;
        return {
            "0": function () { if (retry) retry(); },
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
            url: GEMP_SERVER + "/senatebattle/view/" + encodeURIComponent(this.gameId),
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
        this.drawSides();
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
    T.learn = function (view) {
        var that = this;
        [view.motion, view.next].forEach(function (m) { if (m) that.motions[m.blueprintId] = m; });
        view.sides.forEach(function (s) {
            (s.floor || []).forEach(function (d) { that.names[d.cardId] = d.name; });
            (s.hand || []).forEach(function (c) { that.texts[c.blueprintId] = c["short"]; if (c.politician) that.names[c.cardId] = c.politician.name || c.title; });
        });
        (view.events || []).forEach(function (e) { if (e.type === "deploy" && e.card && !that.names[e.actor]) that.names[e.actor] = e.card.title; });
    };
    T.take = function (view) {
        var first = this.lastEvent === null, news;
        this.view = view;
        this.printed = !!view.printed;
        if (first) this.learnDecks();
        this.learn(view);
        news = L.pending(view.events, this.lastEvent || 0);
        if (first) {
            // A game that has just begun is played from its opening; whoever comes later sees where it stands
            var opening = view.number <= 1 && !document.hidden && news.length < 30;
            this.shown = opening ? L.shownAtStart(view) : L.shownFrom(view);
            this.queue = opening ? news : [];
            if (!opening) this.keepNews(news);
            this.dress();
            this.root.classList.remove("sb-loading");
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
        this.stopWalk();
        this.applyEvent(e);
        try { this.show(e); } catch (x) { if (window.console) console.warn(x); }
        this.drawAll();
        clearTimeout(this.timer);
        // a tip about what has just happened stays until the player goes on
        if (this.coachEvent(e)) return;
        this.timer = setTimeout(function () { that.playing = null; that.next(); }, L.time(e));
    };
    T.applyEvent = function (e) {
        var said = this.words(e), at = L.find(this.shown, e.actor);
        // whoever leaves the Senate has the last word on the monitor
        if (at) this.faces[at.senator.cardId] = at.senator;
        if (e.seat && e.actor && /^(say|banter|deploy|whip|text|forfeit)$/.test(e.type)) this.speaker[e.seat] = L.cardId(e.actor);
        L.apply(this.shown, e, this.view, this.motions);
        if (e.type === "session") this.speaker = {};
        if (e.type === "result") this.keepNews([e]);
        if (said && !/^(session|activate|banter|say|chair|opening|tie|rollcall)$/.test(e.type)) { this.past.push(said); if (this.past.length > 6) this.past.shift(); }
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
        this.stopWalk();
        this.queue.forEach(function (e) { that.applyEvent(e); });
        this.queue = [];
    };
    T.settle = function () {
        if (!this.view) return;
        this.stopWalk();
        this.shown = L.shownFrom(this.view);
        this.root.classList.remove("sb-reading");
        this.big(null);
        this.q(".sb-feeding").hidden = true;
        this.drawAll();
        if (this.view.finished) this.showFinish();
    };
    T.replay = function (node, cls) { node.classList.remove(cls); void node.offsetWidth; node.classList.add(cls); };

    // ---- how each event looks
    T.show = function (e) {
        var i = e.seat ? Math.max(0, this.indexOf(e.seat)) : -1, handler = this["on_" + e.type];
        if (!/^(change|cancelled|activate)$/.test(e.type)) this.big(null);
        this.q(".sb-feeding").hidden = true;
        this.root.classList.toggle("sb-reading", /^(motion|result)$/.test(e.type));
        if (handler) handler.call(this, e, i);
        else this.call(this.words(e));
    };
    /** What each card does here, for the cards that are played: from the decks of the ten leaders. */
    T.learnCards = function () {
        var that = this;
        $.ajax({ type: "GET", url: GEMP_SERVER + "/senatebattle/setup", data: getUrlParam("participantId") ? { participantId: getUrlParam("participantId") } : {}, dataType: "json", timeout: 20000, success: function (body) {
            that.leaders = (body || {}).leaders || [];
            that.learnDecks();
        } });
    };
    /** Once it is known by which rules this game is played. */
    T.learnDecks = function () {
        var that = this;
        if (this.view) (this.leaders || []).forEach(function (l) { ((that.printed ? l.printedDeck : l.deck) || []).forEach(function (c) { that.texts[c.blueprintId] = c.text; }); });
    };
    T.quiet = function () { this.caption(0, null); this.caption(1, null); };
    T.on_opening = function (e) { this.on_chair(e); };
    T.on_say = function (e, i) { this.caption(1 - i, null); this.caption(i, e.line); this.call(""); };
    T.on_bet = function () { };
    T.on_initiative = function (e, i) { this.quiet(); this.big(e.cards, { over: "Both sides draw destiny", text: e.text, side: i }); };
    T.on_session = function (e) {
        this.quiet();
        this.call("Motion " + this.shown.number + (this.shown.number <= this.view.target ? " of " + this.view.target : ", because of the tie"));
    };
    T.on_motion = function (e) {
        this.quiet();
        this.call("");
        this.big([e.card], { title: this.shown.motion.title, text: "\u201c" + (e.resolution || this.shown.motion.resolution) + "\u201d", large: true, over: "Motion " + this.shown.number });
    };
    T.on_position = function (e, i) {
        if (this.printed) {
            this.big([], { title: (this.view.sides[i].you ? "You propose" : this.nameOf(e.seat) + " proposes") + " this motion", text: (this.view.sides[i].you ? "You initiate" : "They initiate") + " the battle, after both turns.", side: i });
            this.call("");
            return;
        }
        this.big([], { title: this.nameOf(e.seat) + (e.position === "for" ? " is for it" : " is against it"), side: i });
        this.call(this.view.sides[1 - i].name + (e.position === "for" ? " is against it." : " is for it."));
    };
    T.on_activate = T.on_draw = function (e) { this.call(this.words(e)); };
    T.on_turn = function (e, i) { this.quiet(); this.call(this.view.sides[i].you ? "Your turn" : this.words(e)); };
    T.on_deploy = function (e, i) {
        this.caption(1 - i, null);
        this.caption(i, e.line, "good", "Joins the Senate");
        this.call(this.words(e));
    };
    T.on_card = function (e, i) {
        this.big([e.card], { over: this.nameOf(e.seat) + " plays", title: e.card.title, text: this.texts[e.card.blueprintId], side: i, target: this.names[L.cardId(e.target)] });
        this.call(this.words(e));
    };
    T.on_effect = function (e, i) {
        this.big([e.card], { over: this.nameOf(e.seat) + " deploys", title: e.card.title, text: this.texts[e.card.blueprintId], side: i });
        this.call("");
    };
    T.on_flip = function (e, i) {
        var o = this.shown.seats[e.seat].objective || {};
        this.quiet();
        this.big([e.card], { over: this.nameOf(e.seat) + (e.flipped ? " flips the Objective" : " loses the senators: it flips back"), title: o.title, large: true, side: i });
        this.call(e.flipped ? "Its other side does more. It stays while there are 2 senators." : "3 senators flip it again.");
    };
    T.on_sense = function (e, i) {
        this.big([e.card], { over: this.nameOf(e.seat) + " draws destiny", pop: number(e.value != null ? e.value : e.card && e.card.destiny), text: this.words(e), side: i });
        this.call("");
    };
    T.on_look = function (e, i) { if (e.cards) this.big(e.cards, { over: "The top card of their Reserve Deck", side: i }); this.call(this.words(e)); };
    T.on_text = function (e, i) {
        if (e.card) this.big([e.card], { pop: number(e.card.destiny), text: this.words(e), side: i });
        this.caption(i, null);
        this.call(this.words(e));
    };
    T.on_whip = function (e, i) {
        this.caption(1 - i, null);
        this.caption(i, e.line, "whip", "Whipped");
        this.call(this.words(e));
    };
    T.on_lobby = function (e, i) {
        var whom = L.find(this.shown, L.cardId(e.target));
        if (whom) this.speaker[whom.seat] = L.cardId(e.target);
        this.caption(i, null);
        this.caption(1 - i, e.line || null, e.success ? "bad" : "good", e.success ? "Lobbied" : "Not for sale");
        this.big(e.card ? [e.card] : [], { pop: number(e.destiny), over: "Lobbying " + (whom ? whom.senator.name : ""), text: "Needs a destiny above " + number(e.need), stamp: e.success ? "It works" : "It fails", side: e.success ? i : 1 - i });
        this.call(this.words(e));
    };
    T.on_bribe = function (e) { this.call(this.words(e)); };
    T.on_cross = function (e) {
        this.quiet();
        this.call(this.words(e));
        this.walk(e, true);
    };
    T.on_home = function (e) { this.walk(e, false); this.call(this.words(e)); };
    T.on_leave = function (e) { this.call(this.words(e)); };
    T.on_rollcall = function (e) {
        this.quiet();
        if (e.line) this.call(e.line, "The Chair"); else this.call(this.words(e));
        this.countAgain = true;
    };
    T.on_banter = function (e, i) {
        if (!e.reply) this.caption(1 - i, null);
        this.caption(i, e.line, e.reply ? "reply" : null, e.reply ? "Replies" : null);
        this.call("");
    };
    T.on_destiny = function (e, i) {
        var parts = (e.parts || []).filter(function (p) { return p.value; });
        this.big(e.card ? [e.card] : [], { over: this.nameOf(e.seat) + " draws battle destiny", pop: number(e.value), side: i, text: parts.length > 1 ? parts.map(function (p) { return p.label + " " + L.signed(p.value); }).join(", ") : "" });
        this.call(this.words(e));
        this.toTable = i;
    };
    T.on_change = function (e) { this.call(this.words(e)); };
    T.on_cancelled = function (e) { this.big([e.card], { text: e.label, stamp: "Canceled" }); this.call(this.words(e)); };
    T.on_totals = function (e) {
        var v = this.view, w = e.winner ? this.indexOf(e.winner) : -1, bonus = Object.keys(e.bonus || {}).map(function (k) { return k + " " + L.signed(e.bonus[k]); }), sums = v.sides.map(function (s) { return e[s.seat]; });
        this.quiet();
        this.big([], w < 0 ? { title: number(sums[0]) + " to " + number(sums[1]), text: "Nobody wins the battle. A tie defeats the motion." }
            : { title: number(sums[w]) + " to " + number(sums[1 - w]) + " for " + v.sides[w].name, text: "The difference is battle damage: " + number(sums[w] - sums[1 - w]) + (bonus.length ? ", " + bonus.join(", ") + ", makes " + number(e.damage) : "") + ".", side: w });
        this.call("");
    };
    T.on_tie = function (e) { this.call(e.line || this.words(e), e.line ? "The Chair" : null); };
    T.on_forfeit = function (e, i) {
        this.caption(1 - i, null);
        this.caption(i, e.line, "bad", "Forfeited" + (e.value != null ? " for " + number(e.value) : ""));
        this.call(this.words(e));
    };
    T.on_taken = function (e, i) { this.call(this.words(e)); this.replay(this.sideOf(i).querySelector(".sb-screen"), "sb-quakes"); };
    T.on_damage = function (e, i) { this.call(this.words(e)); };
    T.on_retrieve = function (e) { this.call(this.words(e)); };
    T.on_eaten = function (e) {
        var box = this.q(".sb-feeding");
        box.hidden = false;
        clear(box.querySelector("b")).appendChild(document.createTextNode("Feeding time"));
        box.querySelector("b").appendChild(el("small", null, this.words(e)));
        this.replay(box, "sb-roars");
        this.call(this.words(e));
    };
    T.on_result = function (e, i) {
        var m = this.shown.motion || {}, w = e.winner ? this.indexOf(e.winner) : -1;
        this.quiet();
        if (w >= 0 && e.line) {
            if (e.actor) this.speaker[e.winner] = L.cardId(e.actor);
            this.caption(w, e.line, "good");
        }
        this.big([{ blueprintId: m.blueprintId }], { over: "HoloNet news", news: true, title: e.headline, large: true, stamp: e.carried ? "Carried" : "Defeated", side: w >= 0 ? w : null });
        this.call("");
    };
    T.on_note = function (e) { this.call(e.text); };
    T.on_chair = function (e) { this.call(e.line, "The Chair"); };
    T.on_finish = function () { };

    /** Words on a monitor; null takes them off. */
    T.caption = function (i, line, tone, how) {
        var box = this.sideOf(i).querySelector(".sb-caption");
        clear(box);
        box.className = "sb-caption" + (tone ? " sb-tone-" + tone : "") + (line ? " sb-says" : "");
        if (!line) return;
        if (how) box.appendChild(el("b", null, how));
        box.appendChild(el("p", line.length > 110 ? "sb-longer" : line.length > 70 ? "sb-long" : null, "\u201c" + line + "\u201d"));
    };
    T.call = function (text, who) {
        var box = clear(this.q(".sb-call"));
        if (!text) return;
        if (who) box.appendChild(el("b", null, who));
        box.appendChild(el("span", text.length > 90 ? "sb-long" : null, who ? "\u201c" + text + "\u201d" : plain(text)));
        this.replay(box, "sb-calls");
    };
    /** Cards held up in the middle, with words; null puts them down. */
    T.big = function (cards, about) {
        var box = clear(this.q(".sb-big")), that = this, row, words;
        box.className = "sb-big";
        delete box.dataset.side;
        if (!cards) return;
        about = about || {};
        if (about.over) box.appendChild(el("p", "sb-over", about.over));
        row = box.appendChild(el("div", "sb-big-cards"));
        cards.forEach(function (c) { if (c && c.blueprintId) row.appendChild(that.face(c.blueprintId, true)); });
        if (about.pop) row.appendChild(el("b", "sb-pop", about.pop));
        if (about.stamp) row.appendChild(el("b", "sb-stamp", about.stamp));
        if (about.title || about.text || about.target) {
            words = box.appendChild(el("div", "sb-big-words"));
            if (about.title) words.appendChild(el("h2", null, about.title));
            if (about.text) words.appendChild(el("p", null, plain(about.text)));
            if (about.target) words.appendChild(el("p", "sb-big-target", "Target: " + about.target));
        }
        box.classList.add("sb-up");
        box.classList.toggle("sb-large", !!about.large);
        box.classList.toggle("sb-news", !!about.news);
        if (about.side != null) box.dataset.side = this.view.sides[about.side].side;
    };

    // ---- crossing the floor: up from the row, to the middle to say why, and over to the other side
    T.walk = function (e, speaks) {
        var that = this, id = L.cardId(e.actor), from = this.root.querySelector(".sb-floor [data-card='" + id + "']"), at = L.find(this.shown, id);
        this.walker = null;
        if (!from || !at) return;
        from = from.getBoundingClientRect();
        this.arriving = id;
        this.drawSides();
        var to = this.root.querySelector(".sb-floor [data-card='" + id + "']"), box = clear(this.q(".sb-walk"));
        if (!to) return;
        to.classList.add("sb-away");
        var goal = to.getBoundingClientRect(), stage = this.q(".sb-stage").getBoundingClientRect(), total = L.time(e);
        var man = box.appendChild(el("div", "sb-walker")), body = man.appendChild(el("div", "sb-walker-body")), img = body.appendChild(el("img"));
        img.src = at.senator.portrait || L.portraitOf(at.senator.blueprintId);
        img.alt = "";
        man.dataset.side = this.view.sides[this.indexOf(at.seat)].side;
        body.appendChild(el("b", null, at.senator.name));
        if (speaks) man.appendChild(el("p", "sb-walker-line", e.line ? "\u201c" + e.line + "\u201d" : "Crosses the floor"));
        var tall = speaks ? Math.min(230, stage.height * 0.5) : goal.height * 1.15, wide = speaks ? tall * 0.86 : goal.width * 1.1;
        man.style.width = wide + "px";
        body.style.height = tall + "px";
        function put(r, scale) { return "translate(" + (r.left + r.width / 2 - wide / 2) + "px," + (r.top + r.height / 2 - tall / 2) + "px) scale(" + scale + ")"; }
        var middle = { left: window.innerWidth / 2, width: 0, top: stage.top + stage.height * (speaks ? 0.66 : 0.8), height: 0 };
        var small = goal.height / tall, frames = speaks
            ? [{ transform: put(from, small), offset: 0, easing: "ease-in" }, { transform: put(middle, 1), offset: 0.2 }, { transform: put(middle, 1), offset: 0.8, easing: "ease-in-out" }, { transform: put(goal, small), offset: 1 }]
            : [{ transform: put(from, small) }, { transform: put(goal, small) }];
        this.walker = { to: to, box: box };
        if (still() || !man.animate) {
            man.style.transform = put(middle, 1);
            man.classList.add("sb-talks");
            return;
        }
        man.animate(frames, { duration: total * 0.96, fill: "forwards" }).onfinish = function () { that.stopWalk(); };
        // each step tips the body to one side
        var steps = Math.round(total * 0.2 / 130), lean = [], k;
        for (k = 0; k <= steps; k++) lean.push({ transform: "rotate(" + (k === steps ? 0 : k % 2 ? 9 : -9) + "deg) translateY(" + (k % 2 ? -10 : 0) + "px)" });
        body.animate(lean, { duration: total * 0.2 });
        if (speaks) body.animate(lean, { duration: total * 0.18, delay: total * 0.78 });
        if (speaks) man.querySelector("p").animate([{ opacity: 0, offset: 0 }, { opacity: 0, offset: 0.17 }, { opacity: 1, offset: 0.23 }, { opacity: 1, offset: 0.78 }, { opacity: 0, offset: 0.83 }, { opacity: 0, offset: 1 }], { duration: total, fill: "both" });
    };
    T.stopWalk = function () {
        clear(this.q(".sb-walk"));
        if (!this.walker) return;
        if (this.walker.to) this.walker.to.classList.remove("sb-away");
        this.walker = null;
    };

    // ---- cards
    T.face = function (blueprintId, large) {
        var box = el("div", "sb-face"), img = el("img"), url = blueprintId ? Card.getImageUrl(blueprintId) : null;
        img.alt = "";
        img.draggable = false;
        if (url && large) img.src = Card.resUrl(url);
        else if (url) Card.setFaceSrc(img, url);
        box.appendChild(img);
        return box;
    };
    /** Hover shows a card large, as at the game table, with what it does here beside it. */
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
    /** The size of a card pointed at, in percent of that at the game table; 0 shows none. */
    T.zoomSize = function () { var n = parseInt(stored("senateCardSize"), 10); return isNaN(n) ? 100 : Math.max(0, Math.min(100, n)); };
    T.zoom = function (card, node, lines) {
        var box = clear(this.q(".sb-zoom")), size = this.zoomSize(), wide = window.innerWidth, high = window.innerHeight, words, ratio = 745 / 1039;
        clearTimeout(this.zoomTimer);
        this.zoomTimer = 0;
        this.zoomed = null;
        box.hidden = true;
        if (!card || !document.contains(node) || !size) return;
        this.zoomed = node;
        box.hidden = false;
        var face = box.appendChild(this.face(card.blueprintId, true));
        words = box.appendChild(el("div", "sb-zoom-words"));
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
        box.classList.toggle("sb-zoom-left", place.left < spot.left);
    };
    T.openCard = function (card, title, lines, options) {
        var that = this, box = clear(this.q(".sb-dialog")), inner = box.appendChild(el("div", "sb-dialog-in")), side = el("div", "sb-dialog-side"), close = el("button", "sb-btn", "Close");
        this.zoom(null);
        this.focusBack = document.activeElement;
        if (card) inner.appendChild(this.face(card.blueprintId, true));
        inner.appendChild(side);
        side.appendChild(el("h2", null, title));
        lines.forEach(function (line) { if (line) side.appendChild(el("p", null, line)); });
        (options || []).forEach(function (o) {
            // of a card, what it would do; of a senator, the name of the choice too
            var same = o.detail && (o.label === title || (options.length > 1 && o.card && o.kind === "card"));
            side.appendChild(that.button(o, "sb-btn-main", same ? o.detail : null, !same));
        });
        close.addEventListener("click", function () { that.closeDialog(); });
        side.appendChild(close);
        box.setAttribute("aria-label", title);
        box.hidden = false;
        side.querySelector("button").focus({ preventScroll: true });
        return side;
    };
    T.closeDialog = function () {
        var box = this.q(".sb-dialog");
        if (box.hidden) return;
        box.hidden = true;
        clear(box);
        if (this.focusBack && document.contains(this.focusBack)) this.focusBack.focus();
    };

    // ---- what stands
    /** What to call who leads this side: a person by their own name. */
    T.who = function (s) { return ForTwo.who(s, s && s.name); };
    T.dress = function () {
        var that = this, v = this.view;
        this.playingSeat = v.role === "player";
        this.people = ForTwo.people(v.sides);
        this.root.classList.toggle("sb-watching", !this.playingSeat);
        if (this.people && this.playingSeat) {
            ForTwo.chat(this.root, "sb", v.sides[1].seat, function () { that.panel("chat", true); });
            ForTwo.clock(function () { return that.view; }, v.sides[1].seat);
        }
        document.title = "Senate: " + v.sides.map(function (s) { return s.name; }).join(" against ");
        this.root.dataset.you = v.sides[0].side;
        v.sides.forEach(function (s, i) {
            var box = clear(that.sideOf(i)), screen = box.appendChild(el("div", "sb-screen")), third, caption = el("div", "sb-caption");
            box.dataset.side = s.side;
            box.setAttribute("aria-label", (s.you ? "Your side: " : "The other side: ") + s.name);
            screen.appendChild(el("img", "sb-face-now")).alt = "";
            screen.appendChild(el("div", "sb-scan"));
            caption.setAttribute("role", "status");
            screen.appendChild(caption);
            third = screen.appendChild(el("div", "sb-third"));
            third.appendChild(el("b"));
            third.appendChild(el("span"));
            box.appendChild(el("div", "sb-state"));
            box.appendChild(el("div", "sb-floor"));
        });
        this.buildScore();
        this.buildSum();
        this.root.querySelectorAll(".sb-help-goal").forEach(function (goal) {
            goal.innerHTML = "<b></b> Damage you do not satisfy is your score.";
            goal.querySelector("b").textContent = "Least damage after " + v.target + " motions wins. If it is equal, the side that won more motions.";
        });
        this.coaching = this.playingSeat && !!v.tutorial && stored("senateTutorialSkipped") !== this.gameId;
        this.q(".sb-skip").hidden = !this.coaching;
        this.root.classList.toggle("sb-tutored", this.coaching);
        this.root.classList.toggle("sb-printed", this.printed);
        this.q(".sb-help-now").hidden = this.printed;
        this.q(".sb-help-printed").hidden = !this.printed;
        this.helpDue = this.playingSeat && !v.tutorial && stored(this.helpKey()) !== "seen";
        if (this.helpDue && !((v.decision || {}).ask === "bet" && window.innerWidth < 1000)) this.showHelp();
    };
    /** The printed rules are explained once too, also to somebody who knows the others. */
    T.helpKey = function () { return this.printed ? "senatePrintedHelp" : "senateBattleHelp"; };
    T.showHelp = function () { this.helpDue = false; this.q(".sb-help").hidden = false; };

    // ---- the tutorial: one tip at a time, beside what it speaks about; the rest is dimmed, but can still be clicked
    T.coachNow = function () {
        var that = this, v = this.view, m = this.shown.motion;
        function side(s) {
            var now = that.shown.seats[s.seat];
            return { seat: s.seat, name: s.name, politics: now.politics, force: now.force, damage: now.damage, attrition: now.attrition, battleDamage: now.battleDamage, seats: now.floor.length };
        }
        function agree(p) { return m ? L.outlook(v.sides[0], m, p).message.length : 0; }
        return { me: side(v.sides[0]), them: side(v.sides[1]), number: this.shown.number, target: v.target, agree: { "for": agree("for"), against: agree("against") },
            barred: (v.sides[0].hand || []).filter(function (c) { return c.barred; })[0] };
    };
    T.coachEvent = function (e) {
        var tip = this.coaching && !document.hidden ? SenateBattleCoach.forEvent(e, this.coachNow(), this.tips) : null;
        if (tip) this.tips[tip.id] = true;
        this.showTip(tip);
        return !!tip;
    };
    T.coachAsk = function (d, places) {
        if (!this.coaching) return;
        if (d) this.showTip(SenateBattleCoach.forAsk(d, places, this.coachNow(), this.tips));
        else if (!this.playing) this.showTip(null);
    };
    T.showTip = function (tip) {
        var box = this.q(".sb-coach"), that = this;
        if (!this.coaching || this.view.finished) tip = null;
        clearInterval(this.pointing);
        this.root.classList.toggle("sb-coached", !!tip);
        box.hidden = !tip;
        this.q(".sb-dim").toggleAttribute("hidden", !tip); // an svg has no property for it
        this.q(".sb-arrow").hidden = true;
        this.tip = tip;
        if (!tip) return;
        box.querySelector("h2").textContent = tip.title;
        box.querySelector("p").textContent = tip.text;
        box.querySelector(".sb-coach-next").hidden = !tip.next;
        this.replay(box, "sb-coach-new");
        this.pointed = null;
        var lit = tip.at && this.root.querySelector(tip.at[0]);
        if (lit && lit.closest(".sb-hand, .sb-actions")) lit.scrollIntoView({ block: "nearest", inline: "nearest" });
        this.point();
        // what it points at may move: pictures load, a card is held up, the window changes
        this.pointing = setInterval(function () { that.point(); }, 200);
    };
    /** Lights what the tip is about, and puts the bubble and its arrow beside it. */
    T.point = function () {
        var that = this, tip = this.tip, box = this.q(".sb-coach"), arrow = this.q(".sb-arrow"), all = [];
        if (!tip) return;
        (tip.at || []).forEach(function (sel) {
            that.root.querySelectorAll(sel).forEach(function (n) {
                var r = n.getBoundingClientRect(), pop = n.querySelector(".sb-pop"), p = pop && pop.getBoundingClientRect();
                if (p) r = { left: r.left, top: Math.min(r.top, p.top), right: Math.max(r.right, p.right), bottom: r.bottom, width: r.width, height: r.height };
                if (r.width && r.height && r.right > 0 && r.left < window.innerWidth) all.push({ left: Math.max(4, r.left - 5), top: Math.max(4, r.top - 5), right: Math.min(window.innerWidth - 4, r.right + 5), bottom: Math.min(window.innerHeight - 4, r.bottom + 5) });
            });
        });
        var key = JSON.stringify([all, window.innerWidth, window.innerHeight, box.offsetWidth, box.offsetHeight]);
        if (key === this.pointed) return;
        this.pointed = key;
        var ns = "http://www.w3.org/2000/svg", svg = this.q(".sb-dim"), mask;
        clear(svg);
        function shape(to, name, at) { var n = to.appendChild(document.createElementNS(ns, name)); Object.keys(at).forEach(function (k) { n.setAttribute(k, at[k]); }); return n; }
        function hole(r, more) { return Object.assign({ x: r.left, y: r.top, width: r.right - r.left, height: r.bottom - r.top, rx: 6 }, more); }
        // a mask, not a path with holes: two holes may overlap
        mask = shape(svg, "mask", { id: "sb-holes" });
        shape(mask, "rect", { width: "100%", height: "100%", fill: "#fff" });
        all.forEach(function (r) { shape(mask, "rect", hole(r, { fill: "#000" })); });
        shape(svg, "rect", { "class": "sb-dark", width: "100%", height: "100%", mask: "url(#sb-holes)" });
        all.forEach(function (r) { shape(svg, "rect", hole(r, { "class": "sb-lit" })); });
        if (!all.length) { box.style.left = (window.innerWidth - box.offsetWidth) / 2 + "px"; box.style.top = "80px"; arrow.hidden = true; return; }
        var whole = all.reduce(function (a, r) { return { left: Math.min(a.left, r.left), top: Math.min(a.top, r.top), right: Math.max(a.right, r.right), bottom: Math.max(a.bottom, r.bottom) }; });
        var at = SenateBattleCoach.place(whole, all[0], box.offsetWidth, box.offsetHeight, window.innerWidth, window.innerHeight);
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
        stored("senateTutorialSkipped", this.gameId);
        this.showTip(null);
        this.q(".sb-skip").hidden = true;
        this.root.classList.remove("sb-tutored", "sb-simple");
        if (this.playing) this.hurry();
        this.call("Tutorial skipped. You can start it again in the Hall, under Senate Politics.");
    };

    T.drawAll = function () {
        if (!this.view || !this.shown) return;
        this.root.dataset.phase = this.shown.phase || "";
        // in the first motion of a first game, only the numbers that matter then
        this.root.classList.toggle("sb-simple", !!this.coaching && this.shown.number <= 1);
        this.drawScore();
        this.drawMotion();
        this.drawSides();
        this.drawChart();
        this.drawSum();
        this.drawPurse();
        this.drawDesk();
        if (this.zoomed && !document.contains(this.zoomed)) this.zoom(null);
    };

    // ---- the score: damage taken, least wins, and who won each motion
    T.buildScore = function () {
        var box = clear(this.q(".sb-score")), v = this.view;
        function side(i) {
            var s = box.appendChild(el("div", "sb-score-side sb-score-" + i));
            s.dataset.side = v.sides[i].side;
            s.appendChild(el("span", null, v.sides[i].name));
            s.appendChild(el("b", null, "0"));
        }
        side(0);
        var mid = box.appendChild(el("div", "sb-score-mid"));
        mid.appendChild(el("div", "sb-pips"));
        mid.appendChild(el("span", null, "Damage taken. Least wins"));
        side(1);
    };
    T.drawScore = function () {
        var that = this, v = this.view, pips = this.q(".sb-pips"), n = Math.max(v.target, this.shown.number), k;
        v.sides.forEach(function (s, i) {
            var b = that.q(".sb-score-" + i + " b"), now = number(that.shown.seats[s.seat].damage || 0);
            if (b.textContent !== now) { b.textContent = now; that.replay(b, "sb-bump"); }
            that.q(".sb-score-" + i).setAttribute("aria-label", s.name + ": " + now + " damage taken");
        });
        var key = JSON.stringify([n, this.shown.number, this.shown.results]);
        if (pips.dataset.key === key) return;
        pips.dataset.key = key;
        clear(pips);
        for (k = 1; k <= n; k++) {
            var done = this.shown.results[k], pip = pips.appendChild(el("i", done ? "sb-done" : k === this.shown.number ? "sb-now" : null, String(k))), w = done && done.winner ? this.indexOf(done.winner) : -1;
            if (w >= 0) pip.dataset.side = v.sides[w].side;
            pip.title = "Motion " + k + (done ? (done.carried ? ": carried" : ": defeated") + (w >= 0 ? ", won by " + v.sides[w].name : ", a tie") : "");
        }
    };

    // ---- the motion, a card to read
    T.motionLines = function (m) {
        if (this.printed) return ["\u201c" + m.resolution + "\u201d", "The motion is what this battle is fought about. By the printed rules it changes no number."];
        return ["\u201c" + m.resolution + "\u201d", "Issue: " + String(m.issue || "").toLowerCase() + ".", "For: " + low(m["for"]) + ". Against: " + low(m.against) + ".", m.twist && m.twistText ? m.twist + ": " + m.twistText : null];
    };
    T.drawMotion = function () {
        var that = this, box = this.q(".sb-motion"), m = this.shown.motion, next = this.shown.next, positions = this.view.sides.map(function (s) { return that.shown.seats[s.seat].position; });
        var key = JSON.stringify([m && m.blueprintId, next && next.blueprintId, positions, this.shown.number, m && m.issue]);
        if (box.dataset.key === key) return;
        var fresh = !m || box.dataset.motion !== m.blueprintId;
        box.dataset.key = key;
        box.dataset.motion = m ? m.blueprintId : "";
        clear(box);
        box.classList.toggle("sb-no-motion", !m);
        if (!m) { box.appendChild(el("p", "sb-resolution", this.shown.number ? "The next motion is read" : "The Galactic Senate is in session")); return; }
        function opens(node, motion) {
            node.setAttribute("aria-label", motion.title + ". " + motion.resolution);
            that.inspectable(node, motion, that.motionLines(motion));
            node.addEventListener("click", function (e) { e.stopPropagation(); that.openCard(motion, motion.title, that.motionLines(motion)); });
        }
        var card = box.appendChild(el("button", "sb-motion-card"));
        card.appendChild(this.face(m.blueprintId, true));
        opens(card, m);
        var words = box.appendChild(el("div", "sb-motion-words"));
        words.appendChild(el("p", "sb-issue", sentence(m.issue)));
        words.appendChild(el("p", "sb-resolution", m.resolution));
        var stands = words.appendChild(el("div", "sb-stands"));
        if (this.printed) {
            var by = positions.indexOf("for"), line = by < 0 ? null : stands.appendChild(el("p"));
            if (line) {
                line.dataset.side = this.view.sides[by].side;
                line.appendChild(el("span", null, (this.view.sides[by].you ? "You propose it and initiate" : this.view.sides[by].name + " proposes it and initiates") + " the battle"));
            }
        } else ["for", "against"].forEach(function (p) {
            var i = positions.indexOf(p), row = stands.appendChild(el("p", null)), who;
            row.appendChild(el("b", null, p === "for" ? "For" : "Against"));
            row.appendChild(el("span", null, sentence(low(m[p]))));
            if (i >= 0) {
                row.dataset.side = that.view.sides[i].side;
                who = row.appendChild(el("i", null, that.view.sides[i].you ? "You" : that.playingSeat ? "They" : that.view.sides[i].name));
                who.title = that.view.sides[i].name;
            }
        });
        if (m.twist && m.twistText) {
            var twist = words.appendChild(el("p", "sb-twist"));
            twist.appendChild(el("b", null, m.twist));
            twist.appendChild(el("span", null, m.twistText));
        }
        if (next) {
            var small = box.appendChild(el("button", "sb-next-motion"));
            small.appendChild(el("span", null, "Next"));
            small.appendChild(this.face(next.blueprintId, false));
            opens(small, next);
        }
        if (fresh) this.replay(box, "sb-new");
    };

    // ---- the two sides
    T.drawSides = function () {
        var that = this, decision = this.open(), places = L.places(decision);
        this.view.sides.forEach(function (s, i) {
            var box = that.sideOf(i), now = that.shown.seats[s.seat], id = that.speaker[s.seat], on = L.find(that.shown, id), face;
            face = on ? on.senator : that.faces[id] || now.floor[0];
            if (face) {
                var img = box.querySelector(".sb-face-now"), url = face.portrait || L.portraitOf(face.blueprintId);
                if (img.getAttribute("src") !== url) { img.setAttribute("src", url); that.replay(img, "sb-cuts"); }
                box.querySelector(".sb-third b").textContent = face.name;
                box.querySelector(".sb-third span").textContent = face.leader ? (that.people && !s.you ? s.seat : s.world || "") : face.agendas && face.agendas.length ? "For " + low(face.agendas) : "";
            }
            box.classList.toggle("sb-turn", that.view.turn === s.seat && !that.playing && !that.view.finished);
            that.drawState(box.querySelector(".sb-state"), s, now, places);
            that.drawFloor(box.querySelector(".sb-floor"), s, i, places);
        });
    };
    T.drawState = function (box, s, now, places) {
        var that = this, majority = now.politics > this.shown.seats[L.other(this.shown, s.seat)].politics, held = now.objective ? L.senators(this.shown, s.seat) : 0, key = JSON.stringify([now.force, s.handCount, s.reserve, s.lost, majority, s.effects, now.objective, held]);
        if (box.dataset.key === key) return;
        box.dataset.key = key;
        clear(box);
        function fact(name, value, title) { var f = box.appendChild(el("span", "sb-fact", name + " ")); f.title = title; f.appendChild(el("b", null, number(value))); }
        if (now.objective) this.drawObjective(box, s, now.objective, held);
        fact("Force", now.force, "Force to use this motion");
        fact("Hand", s.handCount, "Cards in hand");
        fact("Reserve", s.reserve, "Cards in the Reserve Deck");
        fact("Lost", s.lost, "Cards in the Lost Pile");
        if (majority) {
            var most = box.appendChild(el("span", "sb-majority"));
            most.title = "More politics at the Senate than the other side";
            most.appendChild(el("i", null, "Senate "));
            most.appendChild(document.createTextNode("majority"));
        }
        (s.effects || []).forEach(function (f) {
            var chip = box.appendChild(el("button", "sb-effect" + (f.used ? " sb-used" : "")));
            chip.appendChild(that.face(f.blueprintId, false));
            chip.setAttribute("aria-label", f.title);
            if (f.senator) chip.classList.add("sb-taken");
            var lines = [f.text, f.senator ? (that.names[L.cardId(f.senator)] || f.senator.name || f.senator) + " is on it." : null, f.used ? "Used." : null];
            that.inspectable(chip, f, lines);
            chip.addEventListener("click", function (e) { e.stopPropagation(); that.openCard(f, f.title, lines); });
        });
    };
    /** The Objective of a side, and how near it is to flipping. */
    T.drawObjective = function (box, s, o, held) {
        var that = this, button = box.appendChild(el("button", "sb-objective" + (o.flipped ? " sb-flipped" : ""))), agenda = s.side === "LIGHT" ? "peace" : "blockade";
        var words = (o.flipped ? "Flipped, " + L.count(held, "senator") : held + " of 3 senators");
        var lines = [o.text, o.flipped ? "It flips back with fewer than 2 senators." : "Now: " + held + ". It flips with 3 senators, or with 2 if one of them has a " + agenda + " agenda."];
        button.appendChild(this.face(o.blueprintId, false));
        var text = button.appendChild(el("span"));
        text.appendChild(el("b", null, o.title));
        text.appendChild(el("i", null, words));
        button.setAttribute("aria-label", "Objective: " + o.title + ". " + words);
        this.inspectable(button, { blueprintId: o.blueprintId }, lines);
        button.addEventListener("click", function (e) { e.stopPropagation(); that.openCard({ blueprintId: o.blueprintId }, o.title, lines); });
    };
    /** What a senator's place on this motion is called: [class, word, short word, explanation]. */
    T.mark = function (d) {
        if (d.crossed) return ["crossed", "Crossed", "Over", "Has crossed the floor: its politics count for the other side."];
        if (d.discredited || d.silenced && d.politics === 0) return ["silent", "Discredited", "0", "Politics 0 and no game text this motion."];
        if (this.printed) return d.senator ? ["senator", "Senator", "Sen.", "A senator: counts for the Objective."] : null;
        if (d.standing === "torn" && d.leader) return null;
        if (d.standing === "torn" && d.whipped) return ["whipped", "Whipped", "Whip", "Disagrees, but was whipped: stays for this motion."];
        if (d.standing === "torn") return ["torn", "Will leave", "Leaves", "Disagrees: goes over to the other side when the battle begins, unless you whip this senator."];
        if (d.standing === "message") return ["message", "Agrees", "+2", "Agrees with your side: politics +2."];
        return null;
    };
    T.drawFloor = function (box, s, i, places) {
        var that = this, list = L.standing(this.shown, s.seat), asked = this.open(), forfeits = asked && asked.ask === "forfeit";
        var can = {};
        list.forEach(function (x) { var o = places.senators[x.senator.cardId]; if (o && (i === 0 || !o.every(function (y) { return y.kind === "lobby"; }))) can[x.senator.cardId] = o; });
        var key = JSON.stringify([list.map(function (x) { var d = x.senator; return [d.cardId, d.politics, d.forfeit, d.standing, d.whipped, d.crossed, d.discredited]; }), Object.keys(can), forfeits]);
        if (box.dataset.key === key) return;
        box.dataset.key = key;
        var had = {};
        box.querySelectorAll("[data-card]").forEach(function (n) { had[n.dataset.card] = n.querySelector(".sb-pol").textContent; });
        clear(box);
        box.classList.toggle("sb-crowded", list.length > 4);
        box.classList.toggle("sb-packed", this.printed && list.length > 4);
        list.forEach(function (x) {
            var d = x.senator, mark = that.mark(d), options = can[d.cardId], pod = el("button", "sb-pod" + (mark ? " sb-is-" + mark[0] : "") + (had[d.cardId] === undefined && that.arriving !== d.cardId ? " sb-arrives" : "") + (that.walker && that.walker.to && that.walker.to.dataset.card === String(d.cardId) ? " sb-away" : ""));
            var img = pod.appendChild(el("img")), printed = d.printedPolitics, pol, home = that.view.sides[that.indexOf(x.home)];
            pod.dataset.card = d.cardId;
            pod.dataset.side = home.side;
            img.src = d.portrait || L.portraitOf(d.blueprintId);
            img.alt = "";
            pol = pod.appendChild(el("b", "sb-pol" + (printed != null && d.politics > printed ? " sb-more" : printed != null && d.politics < printed ? " sb-less" : ""), number(d.politics)));
            pol.title = "Politics";
            if (had[d.cardId] !== undefined && had[d.cardId] !== pol.textContent) that.replay(pol, "sb-bump");
            if (d.forfeit != null) { var f = pod.appendChild(el("span", "sb-forfeit", "Forfeit ")); f.title = "Forfeit value"; f.appendChild(el("b", null, number(d.forfeit))); }
            pod.appendChild(el("span", "sb-name", L.shortName(d.name)));
            if (mark) { var m = pod.appendChild(el("span", "sb-mark", mark[1])); m.dataset["short"] = mark[2]; if (mark[0] === "message") m.appendChild(el("i", null, " +2")); }
            if (options) pod.classList.add("sb-can");
            pod.setAttribute("aria-label", d.name + ", politics " + number(d.politics) + (d.forfeit != null ? ", forfeit " + number(d.forfeit) : "") + (mark ? ". " + mark[3] : ""));
            var lines = function () {
                return ["Politics " + number(d.politics) + (printed != null && printed !== d.politics ? " (printed " + number(printed) + ")" : "") + ", ability " + number(d.ability) + ", forfeit " + number(d.forfeit) + ".", mark ? mark[3] : null, that.printed && !d.senator ? "Not a senator: does not count for the Objective." : null,
                    d.agendas && d.agendas.length ? "Agenda: " + low(d.agendas) + "." : null, that.beliefs(d), d.leader ? "The leader never leaves the Senate and is never forfeited." : null, d.text ? (d.textActive === false ? "Not active now: " : "") + d.text : null];
            };
            that.inspectable(pod, d, lines);
            pod.addEventListener("click", function (e) {
                e.stopPropagation();
                if (options && options.length === 1 && (forfeits || (asked && asked.ask === "pick"))) { that.decide(options[0]); return; }
                that.openCard(d, d.name, lines(), places.senators[d.cardId]);
            });
            box.appendChild(pod);
        });
        if (this.arriving && list.some(function (x) { return x.senator.cardId === that.arriving; })) this.arriving = null;
        var over = this.shown.seats[s.seat].floor.filter(function (d) { return d.crossed; });
        for (var k = list.length; k < 4; k++) { var gap = over.shift(); box.appendChild(el("div", "sb-pod sb-empty", gap ? gap.name + " has crossed" : null)); }
    };
    T.beliefs = function (d) {
        return (d.conscience || []).length ? "Conscience: " + d.conscience.map(function (c) { return c.stance + " " + c.issue.toLowerCase(); }).join(", ") + "." : null;
    };

    // ---- the chamber: a seat for each politics
    T.buildChart = function () {
        var ns = "http://www.w3.org/2000/svg", svg = document.createElementNS(ns, "svg"), box = this.q(".sb-chart"), n = L.SEATS;
        svg.setAttribute("viewBox", "0 0 200 98");
        svg.setAttribute("preserveAspectRatio", "none");
        this.seats = L.seats().map(function (p, k) {
            var c = document.createElementNS(ns, "ellipse");
            c.setAttribute("cx", p.x.toFixed(1));
            c.setAttribute("cy", p.y.toFixed(1));
            c.setAttribute("rx", "5.4");
            c.setAttribute("ry", "3.9");
            c.setAttribute("transform", "rotate(" + (p.turn * 180 / Math.PI - 90).toFixed(0) + " " + p.x.toFixed(1) + " " + p.y.toFixed(1) + ")");
            c.style.transitionDelay = Math.min(k, n - 1 - k) * 45 + "ms";
            svg.appendChild(c);
            return c;
        });
        box.appendChild(svg);
        [0, 1].forEach(function (i) { box.appendChild(el("b", "sb-votes sb-votes-" + i, "0")); });
        box.appendChild(el("span", "sb-votes-word", "Politics"));
    };
    T.drawChart = function () {
        var v = this.view, that = this, now = v.sides.map(function (s) { return that.shown.seats[s.seat]; }), left = now[0].politics, right = now[1].politics, held = L.held(left, right), n = this.seats.length;
        if (this.countAgain) {
            this.countAgain = false;
            this.root.classList.add("sb-recount");
            this.seats.forEach(function (c) { c.dataset.side = ""; });
            void this.root.offsetWidth;
            this.root.classList.remove("sb-recount");
        }
        this.seats.forEach(function (c, k) {
            var side = k < held[0] ? v.sides[0].side : k >= n - held[1] ? v.sides[1].side : "";
            if (c.dataset.side !== side) c.dataset.side = side;
        });
        [left, right].forEach(function (votes, i) {
            var b = that.q(".sb-votes-" + i);
            b.dataset.side = v.sides[i].side;
            b.classList.toggle("sb-ahead", i ? right > left : left > right);
            if (b.textContent !== number(votes)) { b.textContent = number(votes); that.replay(b, "sb-bump"); }
        });
        var ahead = left > right ? 0 : right > left ? 1 : -1;
        this.q(".sb-chart").setAttribute("aria-label", v.sides[0].name + " " + number(left) + " politics, " + v.sides[1].name + " " + number(right) + ". " + (ahead < 0 ? "No majority" : v.sides[ahead].name + " has the senate majority") + ".");
    };

    /** The Force to spend, large: it decides what you can bring. */
    T.drawPurse = function () {
        var box = this.q(".sb-purse"), force = number(this.shown.seats[this.view.sides[0].seat].force), value = box.querySelector("b");
        if (value.textContent === force) return;
        value.textContent = force;
        this.replay(value, "sb-bump");
    };

    // ---- the sum: politics and battle destiny, and what the loser has to pay for
    T.totalOf = function (seat) { var s = this.shown.seats[seat]; return (s.politics || 0) + L.destinyOf(s); };
    T.buildSum = function () {
        var box = clear(this.q(".sb-sum"));
        function row(name, label) {
            var r = box.appendChild(el("div", "sb-row sb-row-" + name));
            r.appendChild(el("div", "sb-cell sb-cell-0"));
            r.appendChild(el("span", "sb-row-word", label));
            r.appendChild(el("div", "sb-cell sb-cell-1"));
        }
        row("destiny", "Battle destiny");
        row("total", "Total");
        row("pay", "To satisfy");
    };
    T.drawSum = function () {
        var that = this, v = this.view, phase = this.shown.phase, battle = /^(battle|destiny|damage|finished|rollcall)$/.test(phase) && this.shown.number > 0, paying = phase === "damage";
        var totals = v.sides.map(function (s) { return that.totalOf(s.seat); });
        this.q(".sb-sum").classList.toggle("sb-paying", paying);
        this.q(".sb-sum").hidden = !this.shown.motion || !this.shown.seats[v.sides[0].seat].position;
        v.sides.forEach(function (s, i) {
            var now = that.shown.seats[s.seat], cell = that.q(".sb-row-destiny .sb-cell-" + i), key;
            cell.dataset.side = s.side;
            key = JSON.stringify([battle, now.drawn.map(function (d) { return [(d.card || {}).blueprintId, d.value]; }), L.destinyOf(now), now.draws, now.ability]);
            if (cell.dataset.key !== key) {
                cell.dataset.key = key;
                clear(cell);
                var fan = el("span", "sb-drawn"), value = el("b", null, battle && now.drawn.length ? "+" + number(L.destinyOf(now)) : "");
                now.drawn.forEach(function (d) { if (d.card && d.card.blueprintId) fan.appendChild(that.face(d.card.blueprintId, false)); });
                var note = el("small");
                if (now.draws != null && !(battle && now.drawn.length)) {
                    note.appendChild(el("i", "sb-ability", "ability " + number(now.ability) + ", "));
                    note.appendChild(document.createTextNode(now.draws ? "draws " + now.draws : "no draw"));
                }
                note.title = "Total ability " + number(now.ability) + (now.ability >= 4 ? "" : ": 4 is needed to draw");
                (i ? [value, note, fan] : [fan, note, value]).forEach(function (n) { cell.appendChild(n); });
                if (that.toTable === i && fan.lastChild) that.fly(fan.lastChild);
            }
            var sum = that.q(".sb-row-total .sb-cell-" + i), text = battle ? number(totals[i]) : "\u2013";
            sum.dataset.side = s.side;
            sum.classList.toggle("sb-ahead", battle && totals[i] > totals[1 - i]);
            if (sum.textContent !== text) { sum.textContent = text; that.replay(sum, "sb-bump"); }
            var pay = that.q(".sb-row-pay .sb-cell-" + i), parts = [];
            pay.dataset.side = s.side;
            if (now.attrition) parts.push("attrition " + number(now.attrition));
            if (now.battleDamage) parts.push("damage " + number(now.battleDamage));
            pay.textContent = parts.length ? parts.join(", ") : "nothing";
            pay.classList.toggle("sb-owes", parts.length > 0);
        });
        this.toTable = null;
    };
    /** The card held up in the middle goes to its place in the sum. */
    T.fly = function (node) {
        var from = this.q(".sb-big .sb-face"), total = this.playing ? L.time(this.playing) : 0;
        if (!from || !node.animate || still()) return;
        node.animate([{ opacity: 0 }, { opacity: 0, offset: 0.8 }, { opacity: 1 }], { duration: total });
        setTimeout(function () {
            if (!document.contains(from) || !document.contains(node)) return;
            var a = from.getBoundingClientRect(), b = node.getBoundingClientRect();
            if (!a.width || !b.width) return;
            from.style.transformOrigin = "0 0";
            from.animate([{ transform: "none" }, { transform: "translate(" + (b.left - a.left) + "px," + (b.top - a.top) + "px) scale(" + b.width / a.width + ")" }], { duration: total * 0.16, fill: "forwards", easing: "ease-in" });
        }, total * 0.8);
    };

    // ---- the desk: hand and choices
    T.open = function () {
        var d = this.view && this.view.decision;
        return d && this.playingSeat && !this.view.finished && d.id !== this.answered && !this.playing && !this.queue.length ? d : null;
    };
    T.button = function (o, cls, label, detail) {
        var that = this, b = el("button", "sb-btn " + (cls || ""));
        b.appendChild(el("span", "sb-btn-label", label || o.label));
        if (o.cost) b.appendChild(el("span", "sb-btn-cost", this.cost(o)));
        if (detail && o.detail) b.appendChild(el("span", "sb-btn-detail", o.detail));
        else if (o.detail) b.title = o.detail;
        b.addEventListener("click", function (e) { e.stopPropagation(); that.decide(o); });
        return b;
    };
    T.cost = function (o) { return typeof o.cost === "number" ? o.cost + " Force" : String(o.cost).replace(/^Use /, ""); };
    T.drawDesk = function () {
        var d = this.open(), key = [d && d.id, this.playing ? this.playing.id : 0, this.answered, this.view.finished, this.view.decision && this.view.decision.id].join();
        if (this.deskKey === key) return;
        this.deskKey = key;
        var places = L.places(d);
        this.root.classList.toggle("sb-asked", !!d);
        this.root.dataset.ask = d ? d.ask || "" : "";
        if (this.helpDue && d && d.ask !== "bet") this.showHelp();
        this.drawHand(places);
        this.drawTray(d, places);
        this.drawBet(d);
        this.drawActions(d, places);
        this.coachAsk(d, places);
    };
    T.handLines = function (c) {
        var p = c.politician, m = this.shown.motion, position = this.shown.seats[this.view.sides[0].seat].position, where = p && position ? L.stance(p, m, position) : "plain";
        // the text of a politician names politics, agendas and conscience already
        return [(L.barred(c) || {}).text, where === "message" ? "Agrees with your side of this motion: politics +2." : where === "torn" ? "Disagrees with your side of this motion: will leave you, unless you whip this senator." : null,
            c["short"],
            p ? "Ability " + number(p.ability) + ", forfeit " + number(p.forfeit) + "." : c.when ? sentence(c.when) + (c.cost ? ", " + c.cost + " Force" : "") + "." : null,
            p && this.printed ? p.senator ? "A senator: counts for your Objective." : "Not a senator: does not count for your Objective." : null,
            (p && c.cost != null ? "Deploy: " + c.cost + " Force. " : "") + (c.destiny != null ? "Destiny " + number(c.destiny) + "." : "")];
    };
    T.drawHand = function (places) {
        var that = this, me = this.view.sides[0], box = clear(this.q(".sb-hand")), hand = me.hand || [], position = this.shown.seats[me.seat].position;
        var asked = this.open();
        this.q(".sb-hold").hidden = !this.playingSeat;
        hand.forEach(function (c) {
            var options = places.hand[c.cardId], card = el("div", "sb-card" + (options ? " sb-can" : "")), look = card.appendChild(el("button", "sb-card-face")), lines = that.handLines(c);
            look.appendChild(that.face(c.blueprintId, false));
            look.setAttribute("aria-label", c.title + ". " + lines.filter(Boolean).join(" "));
            that.inspectable(look, c, lines);
            look.addEventListener("click", function (e) { e.stopPropagation(); that.openCard(c, c.title, lines, options); });
            card.dataset.hand = c.cardId;
            // always in sight: what a senator brings, and what each card costs
            var p = c.politician, where = p && position ? L.stance(p, that.shown.motion, position) : "plain", brings = p ? L.brings(p, where) : null;
            if (p) card.appendChild(el("span", "sb-card-mark sb-is-" + where, where === "torn" ? "Will leave" : "+" + number(brings) + (that.printed && p.senator ? " senator" : " politics")));
            card.appendChild(el("span", "sb-card-title", p ? L.shortName(p.name) : c.title));
            var foot = card.appendChild(el("div", "sb-card-foot")), price = L.price(c.cost);
            if (options) {
                var o = options[0], deploys = o.kind === "deploy", cost = o.cost ? that.cost(o) : price, b = el("button", "sb-card-play", deploys ? "Deploy" : "Play");
                b.setAttribute("aria-label", (deploys ? "Deploy " : "Play ") + c.title + ", " + cost);
                b.appendChild(el("b", null, cost));
                b.addEventListener("click", function (e) {
                    e.stopPropagation();
                    if (options.length > 1) that.openCard(c, c.title, [c["short"]], options); else that.decide(o);
                });
                foot.appendChild(b);
            } else {
                var dear = asked && asked.ask === "turn" && c.cost > that.shown.seats[me.seat].force;
                var why = L.barred(c), tag = foot.appendChild(el("span", "sb-card-price" + (dear ? " sb-dear" : ""), dear ? "Needs " + price : price));
                // why it cannot be played now
                if (c.barred) { card.classList.add("sb-barred"); tag.textContent = why.title; tag.insertBefore(el("i", "sb-dot", "\u2022"), tag.firstChild); }
                else if (why && !dear && asked && asked.ask === "turn") { tag.classList.add("sb-later"); tag.appendChild(el("small", null, why.title)); }
            }
            box.appendChild(card);
        });
        if (!hand.length) box.appendChild(el("p", "sb-none", "Your hand is empty."));
    };

    T.drawActions = function (d, places) {
        var that = this, v = this.view, box = clear(this.q(".sb-actions")), me = v.sides[0];
        box.classList.remove("sb-about");
        if (v.finished) return;
        if (!this.playingSeat) { box.appendChild(el("p", "sb-prompt", "You are watching this game.")); return; }
        if (!d) {
            if (this.playing || this.queue.length) {
                var on = box.appendChild(el("button", "sb-btn sb-onward", "Continue"));
                on.appendChild(el("span", "sb-btn-cost", "Space"));
                on.addEventListener("click", function (e) { e.stopPropagation(); that.hurry(); });
            } else box.appendChild(el("p", "sb-prompt", this.answered && v.decision && v.decision.id === this.answered ? "\u2026" : this.who(v.sides[1]) + " is thinking\u2026"));
            this.drawMinutes(box);
            return;
        }
        if (!this.q(".sb-tray").hidden || d.ask === "bet") return;
        var prompt = box.appendChild(el("p", "sb-prompt"));
        prompt.appendChild(el("b", "sb-your-move", "Your move"));
        var says = d.ask === "position" ? "Are you for or against this motion?" : plain(d.text).replace(/^Your turn\. /, "");
        if (this.root.classList.contains("sb-simple")) says = says.replace(/: [a-z ]*majority$/, "");
        prompt.appendChild(document.createTextNode(says));
        if (d.ask === "position") { this.drawPositions(box, places); return; }
        if (places.end || (places.pass && d.ask === "battle")) {
            // always in sight, however many choices there are
            var top = el("div", "sb-top");
            top.appendChild(box.lastChild);
            top.appendChild(this.button(places.end || places.pass, "sb-end" + (d.options.length === 1 ? " sb-only" : "")));
            box.appendChild(top);
        }
        if (d.ask === "forfeit") this.drawPaying(box);
        var hint = HINT[d.ask];
        if (d.ask === "turn") hint = d.options.length === 1 ? "Nothing more to do: end your turn." : "Click a card in a gold frame" + (places.whips.length ? ", whip" : "") + (places.lobby.length ? ", lobby" : "") + ", or end your turn.";
        if (hint) box.appendChild(el("p", "sb-hint", hint));
        var row = box.appendChild(el("div", "sb-row-of"));
        if (d.ask === "turn") {
            places.whips.forEach(function (o) { row.appendChild(that.button(o, "sb-do-whip")); });
            // one button for each senator to be won over: one click, and the card is drawn
            places.lobby.forEach(function (o) { row.appendChild(that.button(o, "sb-do-lobby", null, true)); });
            this.drawTexts(row, places.texts);
            // an Effect on the table
            Object.keys(places.hand).forEach(function (id) {
                if (!(me.hand || []).some(function (c) { return String(c.cardId) === id; })) places.hand[id].forEach(function (o) { row.appendChild(that.button(o, "sb-do-text", null, true)); });
            });
            if (places.draw) row.appendChild(this.button(places.draw));
            this.drawNext(box, me);
            return;
        }
        row.classList.add("sb-row-answers");
        // what the question is about
        if (d.ask === "response" && places.pass && places.pass.card) {
            box.classList.add("sb-about");
            box.appendChild(this.face(places.pass.card.blueprintId, true));
        }
        Object.keys(places.hand).forEach(function (id) {
            var options = places.hand[id], card = (me.hand || []).filter(function (c) { return String(c.cardId) === id; })[0], b;
            if (!card || options.length === 1) { options.forEach(function (o) { row.appendChild(that.button(o, "sb-btn-main", null, true)); }); return; }
            // one button for a card with several uses or targets
            b = row.appendChild(el("button", "sb-btn sb-btn-main", card.title));
            if (options[0].cost) b.appendChild(el("span", "sb-btn-cost", that.cost(options[0])));
            b.appendChild(el("span", "sb-btn-detail", "Choose one of " + options.length));
            b.addEventListener("click", function (e) { e.stopPropagation(); that.openCard(card, card.title, [card["short"]], options); });
        });
        places.texts.forEach(function (o) { row.appendChild(that.button(o, "sb-btn-main", null, true)); });
        places.forfeits.forEach(function (o) { row.appendChild(that.button(o, "sb-do-forfeit")).appendChild(el("span", "sb-btn-detail", "pays " + number(o.value) + (/another copy/.test(o.detail) ? ", and you have another copy" : ""))); });
        if (places.take) row.appendChild(this.button(places.take, "sb-do-take", null, true));
        if (places.pass && d.ask !== "battle") row.appendChild(this.button(places.pass, "", null, true));
    };
    /** The game texts to use; one that only differs in a number (weaken Valorum by 1, 2 or 3) is one button. */
    T.drawTexts = function (row, texts) {
        var that = this, groups = {};
        texts.forEach(function (o) { var k = [o.action, o.actor].join(); (groups[k] = groups[k] || []).push(o); });
        Object.keys(groups).forEach(function (k) {
            var g = groups[k], first = g[0], who, b;
            if (g.length === 1) { row.appendChild(that.button(first, "sb-do-text", null, true)); return; }
            who = L.shared(g.map(function (o) { return o.label; })) || that.names[L.cardId(first.actor)] || first.label;
            b = row.appendChild(el("button", "sb-btn sb-do-text", who));
            b.appendChild(el("span", "sb-btn-detail", "Choose one of " + g.length));
            b.addEventListener("click", function (e) { e.stopPropagation(); that.openCard(null, who, [], g); });
        });
    };
    T.drawNext = function (box, me) {
        if (!me.next || me.next.every(function (n) { return n === null; })) return;
        var next = box.appendChild(el("p", "sb-next", "Your next destinies: "));
        me.next.forEach(function (n) { next.appendChild(el("i", n === null ? "sb-unknown" : null, n === null ? "?" : number(n))); });
        next.title = "You know the cards you have seen: your deck is not shuffled after the start.";
    };
    /** What is left to satisfy. */
    T.drawPaying = function (box) {
        var now = this.shown.seats[this.view.sides[0].seat], row = box.appendChild(el("div", "sb-owed"));
        [["Attrition left", now.attrition], ["Battle damage left", now.battleDamage]].forEach(function (x) {
            var p = row.appendChild(el("p", x[1] ? null : "sb-paid", x[0] + " "));
            p.appendChild(el("b", null, number(x[1] || 0)));
        });
    };
    /** The two positions, and what each would mean for your senators. */
    T.drawPositions = function (box, places) {
        var that = this, row = box.appendChild(el("div", "sb-positions")), m = this.shown.motion || {}, me = this.view.sides[0];
        ["for", "against"].forEach(function (p) {
            var o = places.positions[p] || places.positions[p.toUpperCase()];
            if (!o) return;
            var b = row.appendChild(el("button", "sb-position sb-position-" + p)), look = L.outlook(me, m, p), head = b.appendChild(el("span", "sb-position-head"));
            head.appendChild(el("b", null, p === "for" ? "For" : "Against"));
            head.appendChild(el("span", null, sentence(low(m[p]))));
            [["message", "Agree: politics +2"], ["torn", "Disagree: would leave"]].forEach(function (g) {
                var group = b.appendChild(el("span", "sb-group sb-group-" + g[0])), faces;
                group.appendChild(el("span", "sb-group-word", look[g[0]].length ? g[1] : g[0] === "torn" ? "Nobody would leave" : "Nobody agrees"));
                faces = group.appendChild(el("span", "sb-group-faces"));
                look[g[0]].forEach(function (x) {
                    var f = faces.appendChild(el("span", "sb-mini" + (x.hand ? " sb-mini-hand" : ""))), img = f.appendChild(el("img"));
                    img.src = x.senator.portrait || L.portraitOf(x.senator.blueprintId);
                    img.alt = "";
                    f.appendChild(el("i", null, L.shortName(x.senator.name)));
                    f.title = x.senator.name + (x.hand ? " (in your hand)" : "");
                });
            });
            b.addEventListener("click", function (e) { e.stopPropagation(); that.decide(o); });
        });
        box.appendChild(el("p", "sb-hint sb-hand-key", "A dashed frame: still in your hand."));
    };
    /** What has just happened, the newest first. */
    T.drawMinutes = function (box) {
        var list = box.appendChild(el("ul", "sb-minutes"));
        this.past.slice(-6).reverse().forEach(function (text) { list.appendChild(el("li", null, text)); });
    };

    /** Questions with their own place in the middle: which senator, which card, which number. */
    T.drawTray = function (d, places) {
        var that = this, tray = clear(this.q(".sb-tray")), row, numbers = d && d.ask === "number";
        tray.hidden = !(d && (numbers || places.picks.length) && d.ask !== "bet" && d.ask !== "forfeit");
        tray.className = "sb-tray" + (numbers ? " sb-tray-numbers" : "");
        if (tray.hidden) return;
        tray.appendChild(el("h2", null, plain(d.text)));
        row = tray.appendChild(el("div", "sb-tray-row"));
        places.picks.forEach(function (o) {
            var b = el("button", numbers ? "sb-number" : "sb-pick"), card = [o.target, o.card, o.actor].filter(function (c) { return c && typeof c === "object" && c.blueprintId; })[0], id = L.cardId(o.target != null ? o.target : o.actor), on = L.find(that.shown, id);
            if (numbers) b.textContent = o.value != null ? number(o.value) : o.label;
            else {
                if (!card && on) card = on.senator;
                if (card) b.appendChild(that.face(card.blueprintId, true));
                b.appendChild(el("b", null, o.label + (o.cost ? " (" + that.cost(o) + ")" : "")));
                if (o.detail) b.appendChild(el("span", null, o.detail));
            }
            b.addEventListener("click", function (e) { e.stopPropagation(); that.decide(o); });
            row.appendChild(b);
        });
        if (places.pass) tray.appendChild(this.button(places.pass, "", null, true));
    };

    // ---- the bet
    T.drawBet = function (d) {
        var that = this, box = clear(this.q(".sb-bet")), bet = d && d.ask === "bet" ? d.bet || { min: 1, max: 100 } : null;
        box.hidden = !bet;
        this.submitBet = null;
        if (!bet) return;
        var amount = L.startBet(stored("gempLastBet.senatebattle"), bet), pays = bet.pays != null ? bet.pays : (this.view.stakes || {}).pays;
        box.appendChild(el("h2", null, "What do you bet on yourself?"));
        if (bet.balance != null) box.appendChild(el("p", null, "You have " + credits(bet.balance) + "."));
        var quick = box.appendChild(el("div", "sb-quick")), row = box.appendChild(el("div", "sb-bet-row")), input = row.appendChild(el("input")), go = row.appendChild(el("button", "sb-btn sb-btn-main")), win = box.appendChild(el("p", "sb-win"));
        input.type = "number";
        input.inputMode = "numeric";
        input.min = bet.min;
        input.max = bet.max;
        input.value = amount;
        input.setAttribute("aria-label", "Your bet, " + bet.min + " to " + bet.max);
        L.quickBets(bet).forEach(function (q) {
            var b = quick.appendChild(el("button", "sb-btn sb-btn-small", q.label));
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
            stored("gempLastBet.senatebattle", String(n));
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
        var v = this.view, won = v.sides.filter(function (s) { return s.seat === v.winner; })[0], box = clear(this.q(".sb-finish")), stakes = v.stakes || {}, lead;
        delete box.dataset.side;
        if (won) {
            box.dataset.side = won.side;
            lead = won.floor.filter(function (d) { return d.leader; })[0] || won.floor[0];
            var img = box.appendChild(el("img"));
            img.src = lead ? lead.portrait : "";
            img.alt = "";
        }
        var words = box.appendChild(el("div"));
        words.appendChild(el("h2", null, !won ? "The game is over" : won.you ? "You win the Senate" : this.who(won) + " wins the Senate"));
        if (v.left) words.appendChild(el("p", "sb-finish-score", v.left + " left the game."));
        words.appendChild(el("p", "sb-finish-score", "Damage taken: " + v.sides.map(function (s) { return s.name + " " + number(s.damage); }).join(", ") + (v.summary && v.sides[0].damage === v.sides[1].damage ? ". " + plain(v.summary) : "")));
        if (this.coaching) {
            this.showTip(null);
            this.q(".sb-skip").hidden = true;
            stored("senateBattleHelp", "seen");
            words.appendChild(el("p", "sb-finish-lesson", SenateBattleCoach.LAST));
        }
        var results = this.shown.results, laws = words.appendChild(el("ol", "sb-finish-motions"));
        Object.keys(results).forEach(function (k) { if (results[k].headline) laws.appendChild(el("li", null, results[k].headline)); });
        var table = words.appendChild(el("table")), head = table.appendChild(el("tr"));
        head.appendChild(el("td"));
        v.sides.forEach(function (s) { head.appendChild(el("th", null, s.name)); });
        var sums = v.sides.map(function (s) { return L.summary(v, s.seat); });
        [["Motions won", "won"], ["Battle damage dealt", "dealt"], ["Senators forfeited", "forfeited"], ["Senators won over", "crossed"], ["Best battle destiny", "best"], ["Cards played", "cards"]].forEach(function (line) {
            var tr = table.appendChild(el("tr"));
            tr.appendChild(el("td", null, line[0]));
            sums.forEach(function (s) { tr.appendChild(el("td", null, number(s[line[1]]))); });
        });
        if (!stakes.forFun && stakes.change && this.playingSeat)
            words.appendChild(el("p", "sb-money", (stakes.change > 0 ? "You win " : "You lose ") + credits(Math.abs(stakes.change)) + "." + (stakes.balance != null ? " You have " + credits(stakes.balance) + "." : "")));
        var links = words.appendChild(el("div", "sb-finish-links")), again = links.appendChild(el("a", "sb-btn sb-btn-main", v.tutorial && this.playingSeat ? "Play a full game" : this.playingSeat ? "Play again" : "Start a game")), hall = links.appendChild(el("a", "sb-btn", "Back to the Hall"));
        again.href = this.people && this.playingSeat ? ForTwo.again("senate", this.gameId) : "hall.html?senate=1";
        hall.href = "hall.html";
        if (window.Visitor) Visitor.ending(box, "senate");
        box.hidden = false;
        this.q(".sb-help").hidden = true;
        box.tabIndex = -1;
        box.focus({ preventScroll: true });
    };
    T.fatal = function (text) {
        // The server closes a finished game while its end is still being played: the result is coming
        if (this.over || (this.view && this.view.finished)) return;
        this.over = true;
        this.root.classList.remove("sb-loading");
        var box = clear(this.q(".sb-finish")), words = box.appendChild(el("div")), hall = el("a", "sb-btn sb-btn-main", "Back to the Hall");
        words.appendChild(el("h2", null, text));
        hall.href = "hall.html";
        words.appendChild(hall);
        box.hidden = false;
        hall.focus();
    };

    // ---- the news, chat, minutes, players, menu
    T.keepNews = function (events) {
        var that = this, fresh = false;
        events.forEach(function (e) { if (e.type === "result" && e.headline) { that.headlines.unshift(e.headline); fresh = true; } });
        if (fresh) this.runNews();
    };
    T.ticker = function () {
        var news = L.NEWS.slice(), i;
        for (i = news.length - 1; i > 0; i--) { var j = Math.floor(Math.random() * (i + 1)), x = news[i]; news[i] = news[j]; news[j] = x; }
        this.news = news;
        this.headlines = [];
        this.runNews();
    };
    /** The news from its start: the headlines of this game first, and again after every fourth line. */
    T.runNews = function () {
        var line = clear(this.q(".sb-ticker p")), that = this, k = 0;
        this.q(".sb-ticker b").textContent = this.headlines.length ? "Breaking" : "Coming up";
        function headline() { if (that.headlines.length) line.appendChild(el("span", "sb-breaking", that.headlines[k++ % that.headlines.length])); }
        this.news.forEach(function (n, i) { if (i % 4 === 0) headline(); line.appendChild(el("span", null, n)); });
        this.replay(line, "sb-runs");
    };
    T.startChat = function () {
        var that = this;
        this.chatBox = new ChatBoxUI("Game" + this.gameId, $("#chatBox"), GEMP_SERVER, false, function (players) {
            var box = clear(that.q(".sb-pane-players"));
            players.forEach(function (p) { box.appendChild(el("div", "sb-player", p)); });
            that.q(".sb-tab[data-tab='players']").textContent = "Players (" + players.length + ")";
        }, false, false, [], false);
        this.chatBox.chatUpdateInterval = 3000;
        this.chatBox.beginGameChat();
        var input = this.root.querySelector("#chatBox .chatTalk");
        if (input) { input.setAttribute("aria-label", "Write in the chat"); input.setAttribute("placeholder", "Write in the chat"); }
    };
    T.log = function (events) {
        var list = this.q(".sb-pane-log"), that = this;
        events.forEach(function (e) {
            var text = that.words(e);
            if (text) list.appendChild(el("li", e.type === "motion" ? "sb-log-motion" : /^(result|finish|totals)$/.test(e.type) ? "sb-log-result" : "", text));
        });
        list.scrollTop = list.scrollHeight;
    };
    T.panel = function (name, open) {
        var that = this;
        ["chat", "menu"].forEach(function (n) {
            var show = n === name && open;
            that.q(".sb-" + n).hidden = !show;
            that.q(".sb-tool-" + n).setAttribute("aria-expanded", show ? "true" : "false");
        });
        if (name === "chat" && open) {
            var log = this.q(".sb-pane-log");
            log.scrollTop = log.scrollHeight;
        }
    };
    T.bindChrome = function () {
        var that = this, sound = this.sound, soundButton = this.q(".sb-tool-sound"), volume = this.q(".sb-volume");
        this.q(".sb-tool-chat").innerHTML = ICON.chat;
        this.q(".sb-tool-menu").innerHTML = ICON.menu;
        function showSound() {
            soundButton.innerHTML = sound.on() ? ICON.on : ICON.off;
            soundButton.setAttribute("aria-label", sound.on() ? "Turn the music off" : "Turn the music on");
            volume.value = sound.muted ? 0 : sound.volume;
        }
        function wake() { sound.wake(); }
        document.addEventListener("pointerdown", wake);
        document.addEventListener("pointerdown", function (e) { that.pressed = { x: e.clientX, y: e.clientY }; }, true);
        var size = this.q(".sb-size");
        size.value = this.zoomSize();
        size.addEventListener("input", function () { stored("senateCardSize", size.value); });
        document.addEventListener("keydown", wake);
        soundButton.addEventListener("click", function () {
            sound.muted = sound.on();
            if (!sound.muted && !sound.volume) sound.volume = 35;
            sound.save();
            showSound();
        });
        volume.addEventListener("input", function () { sound.volume = Number(volume.value) || 0; sound.muted = false; sound.save(); showSound(); });
        showSound();
        this.q(".sb-tool-chat").addEventListener("click", function () { that.panel("chat", that.q(".sb-chat").hidden); });
        this.q(".sb-tool-menu").addEventListener("click", function () { that.panel("menu", that.q(".sb-menu").hidden); });
        this.q(".sb-close").addEventListener("click", function () { that.panel("chat", false); that.q(".sb-tool-chat").focus(); });
        var tabs = this.root.querySelectorAll(".sb-tab");
        tabs.forEach(function (tab) {
            tab.addEventListener("click", function () {
                tabs.forEach(function (t) {
                    t.setAttribute("aria-selected", t === tab ? "true" : "false");
                    that.q(".sb-pane-" + t.dataset.tab).hidden = t !== tab;
                });
                that.panel("chat", true);
            });
        });
        function helpSeen() { that.q(".sb-help").hidden = true; stored(that.helpKey(), "seen"); }
        this.q(".sb-tool-help").addEventListener("click", function () { var h = that.q(".sb-help"); if (h.hidden) h.hidden = false; else helpSeen(); });
        this.q(".sb-help-ok").addEventListener("click", helpSeen);
        this.q(".sb-coach-next").addEventListener("click", function (e) { e.stopPropagation(); that.coachNext(); });
        this.q(".sb-skip").addEventListener("click", function (e) { e.stopPropagation(); that.coachSkip(); });
        this.q(".sb-leave").addEventListener("click", function () { that.leave(); });
        document.addEventListener("pointerdown", function (e) {
            var help = that.q(".sb-help");
            if (!help.hidden && !help.contains(e.target) && !e.target.closest(".sb-tool-help")) helpSeen();
        });
        this.root.addEventListener("click", function (e) {
            if (e.target.closest(".sb-dialog") && !e.target.closest(".sb-dialog-in")) { that.closeDialog(); return; }
            if (e.target.closest("button, a, input, .sb-panel, .sb-dialog, .sb-finish, .sb-bet, .sb-tray")) return;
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
        var on = document.activeElement, dialog = this.q(".sb-dialog"), d;
        if (e.key === "Escape") {
            if (!dialog.hidden) this.closeDialog();
            else this.panel("", false);
            return;
        }
        if (e.repeat || e.ctrlKey || e.altKey || e.metaKey || !dialog.hidden || !this.view) return;
        if (on && /^(INPUT|TEXTAREA|SELECT)$/.test(on.tagName)) return;
        if ((e.key !== " " && e.key !== "Enter") || (on && on !== document.body && document.contains(on) && /^(BUTTON|A)$/.test(on.tagName) && !on.classList.contains("sb-onward"))) return;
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
        var side = this.openCard(null, "Leave the game?", [this.who(v.sides[1]) + " wins if you leave now" + (bet ? ", and you lose your bet of " + credits(bet) + "." : ".")]), go = el("button", "sb-btn sb-btn-danger", "Leave the game");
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

    return SenateBattlePage;
})();

$(document).ready(function () {
    window.senateBattlePage = new SenateBattlePage();
    window.senateBattlePage.start();
});
