/*
 * A sabacc table for up to eight (#91). The server keeps the table (FullTable.java) and says what this person may see of
 * it; this page asks every second or so, draws it, and sends what the person does. Who opens the link without a seat
 * stands at the door first: with an account they sit down, without one they make one and come straight back.
 *
 * The room is that of the one-on-one tables (sabacc.css): the dealer at the head of the table, the others around it, your
 * cards in front of you. On a computer everything stands where layout() puts it, on a stage that is scaled to the window;
 * on a phone whoever is up sits across from you, large, and the others in a row under them (sabacc-full.css). When a hand
 * is over the cards turn one by one, and the two best hands last, face to face (showdown).
 *
 * With ?replay=<id>&view=<name> it shows a table that is over, as that player saw it or as anybody may (watch).
 */
var SabaccFull = {
    EVERY: 1100,
    ROOMS: { "rkik": "room-dune.jpg", "doallyn": "room-palace.jpg", "hollis": "room-trooper.jpg", "lando-light": "room-cloud.jpg" },

    start: function () {
        var that = this;
        this.code = (getUrlParam("code") || "").toUpperCase();
        this.door = $(".sf-door");
        this.root = document.getElementById("sabaccFull");
        if (getUrlParam("replay")) {
            this.watch(getUrlParam("replay"), getUrlParam("view"));
            return;
        }
        Visitor.visit(function (who) {
            that.who = who || {};
            that.look();
        });
    },

    q: function (sel) { return this.root.querySelector(sel); },
    url: function (what) { return GEMP_SERVER + "/fullTable/" + encodeURIComponent(this.code) + (what ? "/" + what : ""); },

    look: function () {
        var that = this;
        clearTimeout(this.timer);
        this.asking = $.ajax({
            url: this.url(), cache: false, dataType: "json", timeout: 15000,
            success: function (view) {
                that.take(view);
                that.again();
            },
            error: function (xhr, why) {
                if (why === "abort")
                    return;
                if (xhr && xhr.status === 404)
                    that.gone();
                else
                    that.again(4000);
            }
        });
    },

    again: function (wait) {
        var that = this;
        clearTimeout(this.timer);
        if (!this.left)
            this.timer = setTimeout(function () { that.look(); }, wait || this.EVERY);
    },

    send: function (what, data) {
        var that = this;
        clearTimeout(this.timer);
        if (this.asking)
            this.asking.abort(); // what it would say is older than what the person does now
        $(this.root).find(".sb-controls button").prop("disabled", true);
        $.ajax({
            type: "POST", url: this.url(what), data: data || {}, dataType: "json", timeout: 15000,
            success: function (view) {
                if (view && view.error)
                    that.error(view.error);
                else if (view && view.seats)
                    that.take(view, true);
                that.again();
            },
            error: function () {
                that.controlsKey = that.version = null;
                if (!that.sat)
                    that.error("That did not work. Try again.");
                that.again(300);
            }
        });
    },

    take: function (view, answer) {
        if (view.stopped) {
            this.up(view.stopped);
            return;
        }
        if (!view.seats) {
            if (this.sat)
                this.up("You were away too long, and your seat is free again.", true);
            else
                this.atTheDoor(view);
            return;
        }
        if (!this.sat)
            this.sitDown(view);
        else if (view.version < this.view.version)
            return;
        this.view = view;
        if (this.mine().leaving && !this.stayed) {
            this.stayed = true; // got up in the middle of the hand, and is back before it is over
            this.send("sit");
            return;
        }
        this.stayed = this.mine().leaving;
        this.askedAt = Date.now();
        this.listen(view);
        if (answer)
            this.controlsKey = null;
        if (!this.showing && (answer || view.version !== this.version))
            this.next();
        this.clock();
    },

    // ---- the door
    head: function (title, lead) {
        this.door.empty().append($("<h1></h1>").text(title));
        if (lead)
            this.door.append($("<p class='fr-lead'></p>").text(lead));
    },

    atTheDoor: function (row) {
        var that = this, key = [row.people, row.room, row.host, !!row.viewer].join();
        if (this.doorKey === key)
            return;
        this.doorKey = key;
        this.head(row.room ? "A seat is free" : "Every seat is taken", (row.host ? row.host + " keeps a " : "A ") + row.name + " table. " + (row.people === 1 ? "1 person is" : row.people + " people are") + " at it, " + (row.room ? "and there is room for you." : "and this page tells you when somebody gets up."));
        this.door.find("h1").before($("<img class='fr-face' alt=''>").attr("src", row.portrait));
        if (row.viewer) {
            if (row.room)
                this.door.append($("<button type='button' class='mg-btn fr-big'>Sit down</button>").on("click", function () { $(this).prop("disabled", true); that.send("sit"); }));
        } else {
            var login = GEMP_SERVER + "/oidc/start?return=" + encodeURIComponent(window.location.pathname + window.location.search);
            this.door.append($("<a class='mg-btn fr-big'>Create free account</a>").attr("href", Visitor.accountUrl()).on("click", function () { Visitor.comeBackTo("sabacc-full.html?code=" + that.code); }))
                .append($("<p class='fr-more'></p>").append($("<a>I have an account</a>").attr("href", login)));
        }
        this.door.append("<p class='fr-error' role='alert'></p>");
    },

    error: function (text) {
        this.door.find(".fr-error").text(text || "");
        this.door.find("button").prop("disabled", false);
    },

    gone: function () {
        this.left = true;
        this.quiet();
        this.head("This table is gone", "Everybody has left.");
        this.door.append("<a class='mg-btn fr-big' href='friend.html'>Open a new table</a>").append("<p class='fr-more'><a href='minigames.html'>More minigames</a></p>");
    },

    /** The table is left: its music and its chat end with it. */
    quiet: function () {
        $("body").removeClass("sf-at-table");
        this.root.hidden = true;
        $(".for-two-bubble").remove();
        if (this.music)
            this.music.audio.pause();
        if (this.chatBox)
            this.chatBox.updateChatMessages = function () {};
    },

    /** Out of the table, with a way back in. */
    up: function (text, back) {
        var that = this;
        this.left = true;
        clearTimeout(this.timer);
        this.quiet();
        this.head(text, "");
        if (back)
            this.door.append($("<button type='button' class='mg-btn fr-big'>Sit down again</button>").on("click", function () { window.location.href = "sabacc-full.html?code=" + that.code; }));
        this.door.append("<p class='fr-more'><a href='minigames.html'>More minigames</a></p>");
    },

    // ---- a replay
    /** Each frame has what is new in it (FullTableRecords.replay); put together they are views as a table sends them. */
    frames: function (replay) {
        var view = {}, seats = {};
        return replay.frames.map(function (frame) {
            view = Object.assign({}, view, frame.set);
            seats = Object.assign({}, seats);
            Object.keys(frame.seats).forEach(function (n) {
                if (frame.seats[n]) seats[n] = frame.seats[n];
                else delete seats[n];
            });
            view.seats = Object.keys(seats).map(function (n) { return seats[n]; });
            view.at = frame.at;
            return view;
        });
    },

    watch: function (id, name) {
        var that = this;
        $.ajax({
            url: GEMP_SERVER + "/fullTable/replay/" + encodeURIComponent(id), data: name ? { view: name } : {}, dataType: "json", timeout: 30000,
            success: function (replay) {
                var first = !that.replay;
                that.replay = replay;
                that.list = that.frames(replay);
                that.me = replay.view === "~public" ? "" : replay.view;
                if (first) {
                    that.sitDown(that.list[0]);
                    that.replayBar(id);
                    that.playing = true;
                }
                that.show(that.now || 0);
            },
            error: function () {
                that.head("This replay is not here", "The link may be wrong, or the game is still going on.");
                that.door.append("<p class='fr-more'><a href='minigames.html'>More minigames</a></p>");
            }
        });
    },

    replayBar: function (id) {
        var that = this, button = function (text, label, f) { return $("<button type='button' class='sf-tool'></button>").text(text).attr("aria-label", label).on("click", f); };
        var select = $("<select class='sf-tool' aria-label='Whose view'></select>").on("change", function () { that.watch(id, select.val()); });
        select.append($("<option value=''></option>").text("Spectator"));
        this.replay.views.forEach(function (name) { select.append($("<option></option>").val(name).text(name)); });
        select.val(this.me);
        this.playButton = button("Pause", "Play or pause", function () {
            that.playing = !that.playing;
            that.show(that.playing && that.now === that.list.length - 1 ? 0 : that.now);
        });
        $(this.root).addClass("sf-replay").find(".sf-tool-invite, .sf-tool-chat, .sf-tool-leave, .sf-more").remove();
        $(this.root).find(".sf-top nav").prepend(button("\u2039 Hand", "The hand before", function () { that.toHand(-1); }), this.playButton, button("Hand \u203a", "The next hand", function () { that.toHand(1); }), select);
    },

    /** To where the hand before or the next one is dealt. */
    toHand: function (step) {
        var hand = this.list[this.now].hand + step, to = step < 0 ? 0 : this.list.length - 1;
        for (var i = 0; i < this.list.length; i++)
            if (this.list[i].hand === hand) { to = i; break; }
        this.show(to);
    },

    /** Shows this moment at once, and goes on from there. */
    show: function (at) {
        clearTimeout(this.timer);
        (this.steps || []).forEach(clearTimeout); // of a showdown that is on
        this.steps = [];
        this.showing = false;
        this.q(".sf-duel").hidden = true;
        $(this.root).removeClass("sf-dueling");
        this.now = at;
        this.view = this.list[at];
        this.drawn = null;
        this.listen(this.view);
        this.next();
        this.goOn();
    },

    goOn: function () {
        var that = this, next = this.list[this.now + 1];
        clearTimeout(this.timer);
        if (!next)
            this.playing = false;
        this.playButton.text(this.playing ? "Pause" : next ? "Play" : "Play again");
        if (!next && this.replay.cancelled)
            $(this.q(".sf-status")).text("The table stopped here. After an update its game no longer played the same way.");
        if (this.playing)
            this.timer = setTimeout(function () { that.step(); }, Math.max(350, Math.min(2500, next.at - this.view.at)));
    },

    step: function () {
        var that = this;
        if (this.showing) { // the cards are still being turned over
            this.timer = setTimeout(function () { that.step(); }, 300);
            return;
        }
        this.view = this.list[++this.now];
        this.listen(this.view);
        this.next();
        this.goOn();
    },

    // ---- at the table
    sitDown: function (view) {
        var that = this;
        this.sat = true;
        if (!this.replay)
            this.me = view.seats.filter(function (s) { return s.seat === view.me; })[0].name;
        this.nodes = {};
        this.said = {};
        this.bubbles = {};
        $("body").addClass("sf-at-table");
        this.root.hidden = false;
        $(this.q("h1")).text(view.name.replace(/ Sabacc$/, "")).append("<span> Sabacc</span>");
        this.q(".sf-room").style.backgroundImage = "url('images/sabacc/" + (this.ROOMS[view.house] || "room-dune.jpg") + "')";
        this.q(".sf-wild").textContent = view.wild + ".";
        this.q(".sf-clone").textContent = view.clone + ".";
        this.q(".sf-perk").textContent = view.perk + ".";
        $(".sf-tool-invite").on("click", function () { that.invite(); });
        $(".sf-tool-chat").on("click", function () { that.panel("chat"); });
        $(".sf-tool-rules").on("click", function () { that.panel("rules"); });
        $(".sf-tool-leave, .sf-leave-btn").on("click", function () { that.panel(null); that.leave(); });
        if (!this.replay)
            $(".sf-you, .sf-face-btn").on("click", function () { that.panel(null); that.faces(); });
        $(".sf-close").on("click", function () { that.panel(null); });
        $(".sf-duel").on("click", function () { that.finish(); });
        $(".sf-sheet").on("click", function (e) { if (e.target === this) that.sheet(null); });
        $(document).on("keydown", function (e) { if (e.key === "Escape") { that.sheet(null); that.panel(null); } });
        $(window).on("resize", function () { that.layout(); });
        setInterval(function () { that.clock(); }, 500);
        this.music = SabaccMusic.start($(this.root).find(".sb-music"));
        if (this.replay)
            return;
        this.chatBox = new ChatBoxUI("Sabacc " + this.code, $("#chatBox"), GEMP_SERVER, false, null, false, false, [], false);
        this.chatBox.chatUpdateInterval = 3000;
        this.chatBox.beginGameChat();
        $("#chatBox .chatTalk").attr({ "aria-label": "Write in the chat", placeholder: "Write in the chat" });
        var me = this.me;
        ForTwo.chat(this.root, "sf", function (line) { return /^System:/.test(line) || line.indexOf(me + ":") === 0 || !/^[^:]{1,40}: ./.test(line) ? null : line; }, function () { that.panel("chat", true); }, "");
    },

    panel: function (name, keep) {
        var that = this;
        (this.replay ? ["rules"] : ["chat", "rules"]).forEach(function (n) {
            var panel = that.q(".sf-" + n), show = n === name && (keep || panel.hidden);
            panel.hidden = !show;
            that.q(".sf-tool-" + n).setAttribute("aria-expanded", show ? "true" : "false");
        });
        var lines = this.q(".chatMessages");
        if (lines) lines.scrollTop = lines.scrollHeight;
    },

    sheet: function (inner) {
        var sheet = $(this.q(".sf-sheet")).empty();
        sheet.prop("hidden", !inner);
        if (inner)
            sheet.append(inner).find("button, input").first().trigger("focus");
    },

    link: function () { return window.location.origin + window.location.pathname + "?code=" + this.code; },

    invite: function () {
        var that = this, url = this.link(), box = $("<div class='sf-sheet-in'></div>"), host = this.view.host === this.me, room = this.view.seats.length < 8;
        box.append("<h2>Bring your friends</h2>").append($("<p></p>").text("Up to eight can sit here. Whoever opens this link gets a seat" + (this.view.open ? "; the table is on the minigames page too." : ".")));
        box.append($("<div class='fr-link'></div>").append($("<input type='text' readonly aria-label='The link to this table'>").val(url).on("focus", function () { this.select(); }))
            .append($("<button type='button' class='mg-btn'></button>").text(window.navigator.share ? "Send" : "Copy").on("click", function () {
                var button = $(this);
                if (window.navigator.share)
                    window.navigator.share({ title: that.view.name, text: "A seat is free at my sabacc table:", url: url })["catch"](function () {});
                else if (window.navigator.clipboard)
                    window.navigator.clipboard.writeText(url).then(function () { button.text("Copied"); }, function () { box.find("input").trigger("focus"); });
            })));
        var row = $("<div class='sf-row'></div>").appendTo(box);
        if (host && room)
            row.append($("<button type='button' class='sf-btn'>Call in a gambler</button>").on("click", function () { that.sheet(null); that.send("gambler", { come: true }); }));
        if (host && this.view.seats.some(function (s) { return s.house; }))
            row.append($("<button type='button' class='sf-btn'>Send one away</button>").on("click", function () { that.sheet(null); that.send("gambler", { come: false }); }));
        row.append($("<button type='button' class='sf-btn'>Close</button>").on("click", function () { that.sheet(null); }));
        this.sheet(box);
    },

    leave: function () {
        var that = this, mine = this.mine(), box = $("<div class='sf-sheet-in'><h2>Leave the table?</h2></div>");
        if (mine.in)
            box.append("<p>Your bet stays on the table.</p>");
        box.append($("<div class='sf-row'></div>").append($("<button type='button' class='sf-btn'>Stay</button>").on("click", function () { that.sheet(null); }))
            .append($("<button type='button' class='sf-btn sf-main'>Leave</button>").on("click", function () {
                var net = mine.net;
                that.left = true;
                $.ajax({ type: "POST", url: that.url("leave"), complete: function () {
                    that.up(net > 0 ? "You leave " + net + " points ahead" : net < 0 ? "You leave " + -net + " points behind" : "You leave as you came", true);
                } });
            })));
        this.sheet(box);
    },

    /** The faces to choose from: everybody of the sabacc tables who has no seat here. */
    faces: function () {
        var that = this;
        $.ajax({ url: this.url("faces"), cache: false, dataType: "json", timeout: 15000, success: function (body) {
            var box = $("<div class='sf-sheet-in sf-sheet-wide'><h2>Choose your face</h2></div>"), grid = $("<div class='sf-faces'></div>").appendTo(box);
            (body.faces || []).forEach(function (f) {
                grid.append($("<button type='button' class='sf-pick'></button>").prop("disabled", f.taken).append($("<img alt=''>").attr("src", f.portrait)).append($("<span></span>").text(f.name))
                    .on("click", function () { that.sheet(null); that.send("face", { id: f.id }); }));
            });
            box.append($("<div class='sf-row'></div>").append($("<button type='button' class='sf-btn'>Close</button>").on("click", function () { that.sheet(null); })));
            that.sheet(box);
        } });
    },

    mine: function () {
        var me = this.view.me;
        return this.view.seats.filter(function (s) { return s.seat === me; })[0];
    },

    /** The others, clockwise from one's own left. */
    others: function (view) {
        return view.seats.filter(function (s) { return s.seat !== view.me; })
            .sort(function (a, b) { return (a.seat - view.me + 8) % 8 - (b.seat - view.me + 8) % 8; });
    },

    /** One line that says what the table waits for. */
    status: function (view) {
        var turn = view.seats.filter(function (s) { return s.seat === view.turn; })[0], mine = turn && turn.seat === view.me;
        if (view.phase === "waiting") {
            var out = view.seats.filter(function (s) { return !s.house && !s.points && s.seat !== view.me; })[0], broke = view.seats.some(function (s) { return s.seat === view.me && !s.points; });
            return (view.result ? view.result + " " : "") + (broke ? "You are out of points." : out ? out.name + " is out of points, and can come back in." : "Waiting for somebody to play with.");
        }
        if (view.phase === "bet")
            return (view.result ? view.result + " " : "") + (mine ? "You name the next bet." : turn ? turn.name + " names the next bet." : "");
        return mine ? "Another card?" : this.thinking(view).length > 1 ? "The computers are thinking\u2026" : turn ? turn.name + " is thinking\u2026" : "";
    },

    /** Who thinks about a card now: a person alone, the computers all together up to the next person. */
    thinking: function (view) {
        var out = [], first = view.seats.filter(function (s) { return s.seat === view.turn; })[0];
        if (view.phase !== "draw" || !first)
            return out;
        for (var i = 0; i < 8; i++) {
            var s = view.seats.filter(function (o) { return o.seat === (view.turn + i) % 8; })[0];
            if (!s || !s["in"] || s.passed)
                continue;
            if (i && (!s.house || !first.house))
                break;
            out.push(s.seat);
        }
        return out;
    },

    /** What stands on a seat after the hand, and while somebody does not play. */
    note: function (s, view) {
        if (s.shown) {
            var change = s.shown.change;
            return (s.shown.perfect ? "Perfect! " : s.shown.total + ": ") + (change > 0 ? "+" + change : change < 0 ? "\u2212" + -change : "0");
        }
        if (s.leaving) return "Leaving";
        if (!s.in) return !s.points ? "Out of points" : view.phase === "draw" ? "Next hand" : "";
        return s.passed ? "Passes" : this.thinking(view).indexOf(s.seat) >= 0 ? "Thinking\u2026" : "";
    },

    /** The house's gamblers go by their name without rank, so that it fits: Doallyn, Jabba, Lando. */
    short: function (s) {
        return s.house ? s.name.replace(/^(Sergeant|Corporal|Lieutenant|Lt\.|Commander|Death Star) /, "").replace(/^Trooper (?=\w)/, "").replace(/ (the Hutt|Calrissian)$/, "").replace(/^(Vanden|Davin|Pol) /, "") : s.name;
    },

    // ---- what happens: from the view drawn last to the one that came in
    next: function () {
        var view = this.view, was = this.drawn;
        this.version = view.version;
        this.drawn = view;
        // (a page that slept through the end of a hand sees the next one, not half of both)
        if (was && view.last && view.last.hand !== (was.last || {}).hand && view.last.hand === view.hand)
            this.showdown(view, was);
        else
            this.paint(view, { fresh: !!was && view.hand !== was.hand });
    },

    /** Runs f after ms, unless the showdown is skipped before that. */
    later: function (ms, f) {
        this.steps = this.steps || [];
        this.steps.push(setTimeout(f, this.still() ? ms / 3 : ms));
    },

    still: function () { return !!(window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches); },

    /**
     * The hand is over. The cards turn from the worst hand to the best, all but the last two; these two meet over the
     * table. Which of them turns first has nothing to do with who wins. A click ends it at once.
     */
    showdown: function (view, was) {
        var that = this, last = view.last, all = last.seats, pair = all.slice(-2), rest = all.slice(0, -2), at = 900, closed = {};
        this.showing = true;
        all.forEach(function (s) { closed[s.seat] = true; });
        var o = { show: last, closed: closed, fresh: last.hand !== was.hand };
        if (o.fresh)
            at += 900 + all.length * 160; // dealt and over at once: a perfect sabacc
        this.paint(view, o);
        rest.forEach(function (s) {
            that.later(at, function () { delete closed[s.seat]; that.paint(view, { show: last, closed: closed }); });
            at += 480;
        });
        if (pair.length < 2) {
            this.later(at + 600, function () { that.finish(); });
            return;
        }
        this.later(at + 250, function () { that.duel(view, pair); });
    },

    /** The two best hands, face to face, with the dealer between them. */
    duel: function (view, pair) {
        var that = this, last = view.last, box = $(this.q(".sf-duel")), sides = box.find(".sf-duel-side").empty().removeClass("sf-won sf-lost"), mid = box.find(".sf-duel-mid").empty();
        if (pair[1].seat === view.me || pair[0].seat !== view.me && last.hand % 2)
            pair = [pair[1], pair[0]];
        pair.forEach(function (s, i) {
            var hand = $("<div class='sf-hand'></div>"), me = s.seat === view.me;
            hand[0].style.setProperty("--n", s.cards.length);
            s.cards.forEach(function () { hand.append(that.card(null)); });
            sides.eq(i).append($("<div class='sf-face'></div>").append($("<img alt=''>").attr("src", s.portrait || "")))
                .append($("<b class='sf-duel-name'></b>").text(me ? "You" : that.short({ name: s.name, house: that.isHouse(view, s) })))
                .append(hand).append($("<div class='sf-duel-total'></div>"));
        });
        mid.append($("<div class='sf-duel-word'></div>").text(last.seats.length > 2 ? "The last two" : "Turn them over")).append(this.chips(last.pot)).append($("<div class='sf-duel-sum'></div>").text(last.pot));
        box.prop("hidden", false);
        $(this.root).addClass("sf-dueling");
        var turn = function (i) {
            var s = pair[i], hand = sides.eq(i).find(".sf-hand").empty();
            s.cards.forEach(function (c, k) { that.flip(hand.append(that.card(c)).children().last(), k * 130); });
            sides.eq(i).find(".sf-duel-total").text(that.total(s.total)).addClass("sf-on").toggleClass("sf-over", s.total > 11).toggleClass("sf-eleven", s.total === 11);
        };
        this.later(750, function () { turn(0); });
        this.later(2000, function () { turn(1); });
        this.later(3100, function () {
            pair.forEach(function (s, i) { sides.eq(i).addClass(s.won ? "sf-won" : "sf-lost"); });
            mid.empty().append($("<div class='sf-duel-word sf-duel-end'></div>").text(that.verdict(view, pair)));
        });
        this.later(5200, function () { that.finish(); });
    },

    isHouse: function (view, s) { return view.seats.some(function (o) { return o.seat === s.seat && o.name === s.name && o.house; }); },

    /** 14 is "14, over". */
    total: function (n) { return n > 11 ? n + ", over" : String(n); },

    /** Why the hand ended as it did, for the two who are left. */
    verdict: function (view, pair) {
        var that = this, won = pair.filter(function (s) { return s.won; }), name = function (s) { return s.seat === view.me ? "You" : that.short({ name: s.name, house: that.isHouse(view, s) }); };
        if (won.length !== 1)
            return won.length ? "Shared!" : "Nobody wins";
        var other = pair[0] === won[0] ? pair[1] : pair[0], who = name(won[0]);
        return who + (who === "You" ? " win" : " wins") + (won[0].perfect ? ": perfect sabacc!" : won[0].total === other.total ? ": fewer cards" : "");
    },

    /** The end of the showdown, or the click that skips it: everything lies open, the points are paid. */
    finish: function () {
        if (!this.showing)
            return;
        (this.steps || []).forEach(clearTimeout);
        this.steps = [];
        this.showing = false;
        this.q(".sf-duel").hidden = true;
        $(this.root).removeClass("sf-dueling");
        var that = this, view = this.drawn;
        this.paint(view, { paid: true });
        if ($(this.q(".sf-sheet")).find(".sf-sheet-card").length)
            this.sheet(null);
        view.last.seats.forEach(function (s) {
            if (s.won)
                that.toss(that.q(".sf-status"), that.spot(s.seat), 7);
        });
        this.talk();
        if (this.view.version !== view.version)
            setTimeout(function () { if (!that.showing && that.view.version !== that.version) that.next(); }, 900);
    },

    // ---- drawing
    /**
     * Draws the view. o.fresh: the hand was just dealt. o.show: the hand that is being turned over, with o.closed the seats
     * whose cards still lie face down.
     */
    paint: function (view, o) {
        var that = this, others = this.others(view), me = view.seats.filter(function (s) { return s.seat === view.me; })[0], seats = $(this.q(".sf-seats")), keep = {}, n = 0;
        this.painted = { view: view, o: o };
        $(this.root).toggleClass("sf-nobody", !me);
        me = me || { points: 0, portrait: "" }; // a replay as anybody may see it
        var open = function (s) { return o.show && o.closed[s.seat] && s.shown ? $.extend({}, s, { shown: null, closed: s.shown, in: true, count: s.shown.cards.length, points: s.points - s.shown.change - that.stakeOf(o.show, s) }) : s; };
        this.q(".sf-hand-no").textContent = view.hand ? "Hand " + view.hand : "";
        this.turn = o.show ? null : view.turn;
        var list = others.map(function (s) {
            var key = s.seat + ":" + s.name;
            keep[key] = true;
            if (!that.nodes[key])
                that.nodes[key] = that.seat(s).appendTo(seats);
            that.fill(that.nodes[key], open(s), view, o, n++);
            return that.nodes[key];
        });
        for (var key in this.nodes)
            if (!keep[key]) {
                this.nodes[key].remove();
                delete this.nodes[key];
            }
        var chair = this.chair(view, seats);
        this.order = chair ? list.concat(chair) : list;
        list.concat(chair || []).forEach(function (node) { seats.append(node); });
        this.drawDealer(view);
        this.drawMe(open(me), view, o);
        this.layout();
        this.drawMiddle(view, o);
        this.drawControls(me, view, o);
        this.drawSpot();
        if (o.fresh && !this.still())
            view.seats.forEach(function (s) { if (s.in || s.shown) that.toss(that.spot(s.seat), that.q(".sf-pot"), 3); });
        this.land(o);
        this.talk();
    },

    /** What somebody had put in for the hand that is turned over. */
    stakeOf: function (last, s) { return Math.min(last.bet, s.points - s.shown.change); },

    /** The free place at the table: a chair that asks for a friend. */
    chair: function (view, seats) {
        var that = this, free = !this.replay && (view.seats.length < 8 || view.seats.some(function (s) { return s.house; }));
        if (!free) {
            if (this.chairNode) this.chairNode.remove();
            this.chairNode = null;
        } else if (!this.chairNode)
            this.chairNode = $("<button type='button' class='sf-seat sf-chair'><span>+</span>Invite</button>").on("click", function () { that.invite(); }).appendTo(seats);
        return this.chairNode;
    },

    seat: function (s) {
        var that = this, node = $("<div class='sf-seat'><div class='sf-face'><img alt=''><i class='sf-streak' hidden></i></div><div class='sf-plate'><b></b><span></span></div><div class='sf-hand'></div><div class='sf-note'></div><div class='sf-time'><i></i></div></div>");
        node.attr("data-seat", s.seat).find(".sf-face").on("click", function () {
            that.looked = { seat: s.seat, turn: that.turn };
            that.drawSpot();
        });
        return node;
    },

    fill: function (node, s, view, o, i) {
        var turn = !o.show && view.phase !== "waiting" && (view.turn === s.seat || this.thinking(view).indexOf(s.seat) >= 0);
        this.src(node.find(".sf-face img"), s.portrait);
        node.toggleClass("sf-house", s.house).toggleClass("sf-turn", turn).toggleClass("sf-out", !s.in && !s.shown && view.phase !== "waiting" && view.hand > 0)
            .toggleClass("sf-won", !!(s.shown && s.shown.won && !o.show)).toggleClass("sf-lost", !!(s.shown && !s.shown.won)).toggleClass("sf-passed", !!s.passed && !s.shown);
        node.find(".sf-plate b").text(this.short(s)).attr("title", s.name).toggleClass("sf-long", this.short(s).length > 12);
        node.find(".sf-plate span").text(s.points);
        node.find(".sf-streak").prop("hidden", !(s.streak > 1)).text(s.streak > 1 ? s.streak + " in a row" : "");
        node.find(".sf-note").text(s.closed ? "" : o.show && s.shown ? this.total(s.shown.total) : turn && view.phase === "bet" && !s.shown ? "Names the bet" : this.note(s, view));
        this.hand(node.find(".sf-hand"), s, o, i);
        node.data("s", s);
    },

    src: function (img, src) { if (img.attr("src") !== src) img.attr("src", src || ""); },

    /** The cards of somebody else: backs while the hand is on, then what they were. New ones fly in, turned ones turn. */
    hand: function (box, s, o, i) {
        var that = this, had = box.data("had") || { n: 0 }, shown = s.shown ? s.shown.cards : null, n = shown ? shown.length : s.count;
        var key = shown ? shown.map(function (c) { return c.blueprintId + c.value; }).join() : "backs" + n;
        if (had.key === key && !o.fresh)
            return;
        box[0].style.setProperty("--n", Math.max(n, 2));
        box.empty();
        for (var k = 0; k < n; k++) {
            var card = this.card(shown ? shown[k] : null).appendTo(box);
            if (shown && had.key && had.key.indexOf("backs") === 0)
                this.flip(card, k * 90);
            else if (!shown && (o.fresh || k >= had.n))
                this.coming(card, o.fresh ? 500 + (i + k * 8) * 75 : 0);
        }
        box.data("had", { key: key, n: shown ? 0 : n });
    },

    /** A card as it counts, or the back of one. */
    card: function (c) {
        var that = this, node = $(c ? "<button type='button' class='sf-card'></button>" : "<div class='sf-card'></div>"), img = $("<img alt='' draggable='false'>");
        img.on("load", function () { node.toggleClass("sf-sideways", this.naturalWidth > this.naturalHeight); });
        Card.setFaceSrc(img[0], Card.getImageUrl(c ? c.blueprintId : "-1_1"));
        node.append(img);
        if (c)
            node.attr("aria-label", c.title + ", counts " + c.value).append($("<b></b>").addClass(c.kind === "wild" ? "sf-wild" : c.kind === "clone" ? "sf-clone" : "").text(c.value)).on("click", function (e) {
                if (that.showing)
                    return; // a tap skips the showdown
                e.stopPropagation();
                that.sheet($("<img class='sf-sheet-card'>").attr({ src: Card.resUrl(Card.getImageUrl(c.blueprintId)), alt: c.title }).on("click", function () { that.sheet(null); }));
            });
        return node;
    },

    drawDealer: function (view) {
        var d = view.dealer, node = $(this.q(".sf-dealer"));
        node.toggle(!!d);
        if (!d)
            return;
        this.src(node.find("img"), d.portrait);
        node.find("b").text(d.name);
    },

    drawMe: function (me, view, o) {
        var that = this, cards = me.cards || (me.shown || me.closed || {}).cards || [], total = me.cards ? me.total : (me.shown || me.closed || {}).total, box = $(this.q(".sf-mine .sf-hand")), you = $(this.q(".sf-you")), had = o.fresh ? 0 : this.had || 0;
        var key = cards.map(function (c) { return c.blueprintId + "=" + c.value; }).join() + !!me.cards;
        this.src(you.find("img"), me.portrait);
        you.find("b").text(me.name);
        you.find(".sf-plate span").text(me.points + (me.points === 1 ? " point" : " points"));
        you.toggleClass("sf-won", !!(me.shown && me.shown.won && !o.show));
        var count = function () {
            $(that.q(".sb-medallion-total")).text(cards.length ? total : "\u2013");
            $(that.q(".sb-medallion")).toggleClass("sf-over", cards.length > 0 && total > 11).toggleClass("sf-eleven", total === 11).toggleClass("sf-none", !cards.length);
        };
        if (key !== this.mineKey || o.fresh) {
            clearTimeout(this.counting);
            if (me.cards && !this.still())
                this.counting = setTimeout(count, o.fresh ? 1750 + this.others(view).length * 75 : 650); // not before the card lies there
            else
                count();
        }
        if (key !== this.mineKey || o.fresh) {
            box.empty()[0].style.setProperty("--n", Math.max(cards.length, 1));
            cards.forEach(function (c, i) {
                var card = that.card(c).appendTo(box);
                card.css("--t", (cards.length < 2 ? 0 : (i - (cards.length - 1) / 2) * Math.min(6, 18 / (cards.length - 1))) + "deg");
                if ((me.cards || o.fresh) && i >= had)
                    that.coming(card, o.fresh ? 500 + (that.order ? that.order.length : 3) * 75 + i * 600 : 0, true);
            });
            this.mineKey = key;
        }
        this.had = me.cards ? cards.length : 0;
        $(this.q(".sf-mine")).toggleClass("sf-turn", !o.show && view.turn === view.me && view.phase === "draw").toggleClass("sf-empty", !cards.length);
    },

    drawMiddle: function (view, o) {
        var pot = o.show ? o.show.pot : view.seats.reduce(function (sum, s) { return sum + s.stake; }, 0), box = $(this.q(".sf-pot")), key = String(pot);
        if (box.data("key") !== key)
            box.data("key", key).empty().append(pot ? [this.chips(pot), $("<div class='sf-pot-sum'></div>").text(pot + " on the table")] : []);
        var result = !o.show && view.phase !== "draw" ? view.result : null, words = o.show ? "Turn them over." : this.status(view);
        $(this.q(".sf-status")).text(result || words).append(result ? $("<small></small>").text(words.substring(result.length + 1)) : []);
        $(this.q(".sf-middle")).toggleClass("sf-result", !!result).toggleClass("sf-my-turn", !o.show && view.turn === view.me);
        var deck = this.q(".sf-shoe");
        if (!deck.firstChild)
            for (var i = 0; i < 4; i++) $(deck).append(this.card(null).css({ left: i * 2 + "px", top: -i * 3 + "px" }));
    },

    /** Chips for so many points: 25 gold, 5 red, 1 silver. */
    chips: function (points) {
        var box = $("<div class='sb-chips'></div>"), left = points;
        [[25, ""], [5, "sf-chip-red"], [1, "sb-chip-silver"]].forEach(function (kind) {
            var n = Math.floor(left / kind[0]);
            left -= n * kind[0];
            for (var s = 0; n > 0 && s < 3; s++, n -= 8) {
                var high = Math.min(n, 8), stack = $("<div class='sb-stack'></div>").css("height", 14 + 6 * high + "px").appendTo(box);
                for (var c = 0; c < high; c++) stack.append($("<div class='sb-chip'></div>").addClass(kind[1]).css("bottom", c * 6 + "px"));
            }
        });
        return box;
    },

    drawControls: function (mine, view, o) {
        var that = this, box = $(this.q(".sb-controls")), key = [!!o.show, view.phase, view.hand, view.turn, mine.points, (mine.cards || []).length, view.most, view.seats.length > 1].join();
        if (key === this.controlsKey)
            return;
        this.controlsKey = key;
        box.empty();
        var button = function (text, main, f) { return $("<button type='button' class='sb-btn'></button>").toggleClass("sb-btn-primary", !!main).text(text).on("click", f); };
        var change = mine.shown && !o.show ? mine.shown.change : 0;
        if (change)
            box.append($("<div class='sb-balance'></div>").append($("<span class='sb-change'></span>").addClass(change > 0 ? "sb-up" : "sb-down").text((change > 0 ? "+" + change : "\u2212" + -change) + " this hand")));
        if (o.show || this.replay)
            return;
        if (!mine.points && !mine.in) {
            box.append(button("Back in with 100 points", true, function () { that.send("buyBack"); }));
            return;
        }
        if (view.phase === "waiting") {
            box.append(button("Invite friends", true, function () { that.invite(); }));
            return;
        }
        if (view.turn !== view.me)
            return;
        if (view.phase === "draw") {
            box.append("<div class='sb-ask'>Draw another card?</div>").append($("<div class='sb-row'></div>")
                .append(button("Draw", true, function () { that.send("draw", { another: true }); }).addClass("sb-btn-mid"))
                .append(button("Stand", false, function () { that.send("draw", { another: false }); }).addClass("sb-btn-mid")));
            return;
        }
        var most = view.most, amount = Math.min(most, LastBet.get("sabaccFull", 1, most, 5)), quick = $("<div class='sb-quick'></div>"), input = $("<input type='number' class='sb-bet-box' aria-label='Bet' min='1'>").attr("max", most);
        var show = function (typing) { if (!typing) input.val(amount); quick.children().each(function () { $(this).toggleClass("sb-chip-on", $(this).data("n") === amount); }); };
        this.bets(most).forEach(function (n) { quick.append($("<button type='button' class='sb-chip-btn'></button>").text(n === most ? "Most (" + n + ")" : n).data("n", n).on("click", function () { amount = n; show(); })); });
        input.on("input", function () { amount = Math.max(1, Math.min(most, parseInt(input.val(), 10) || 1)); show(true); }).on("change", function () { show(); }).on("keydown", function (e) { if (e.key === "Enter") box.find(".sb-btn-wide").trigger("click"); });
        box.append("<div class='sb-ask'>Your bet, for everybody</div>").append(quick).append($("<div class='sb-row'></div>").append(input).append(button("Deal", true, function () { LastBet.set("sabaccFull", amount); that.send("bet", { amount: amount }); }).addClass("sb-btn-wide")));
        show();
    },

    /** The bets to choose from: round numbers, and everything one may bet. */
    bets: function (most) {
        var bets = [1, 5, 10, 25, 50].filter(function (n) { return n < most; });
        return bets.slice(-4).concat(most);
    },

    // ---- on a phone: whoever is up sits across from you, large
    drawSpot: function () {
        if (!this.small || !this.painted)
            return;
        var view = this.painted.view, o = this.painted.o, now = Date.now(), turn = this.turn, seat = null, that = this, box = $(this.q(".sf-spot"));
        if (this.looked && this.looked.turn !== turn)
            this.looked = null; // a face one tapped stays until the next one is up
        if (this.looked)
            seat = this.looked.seat;
        else if (this.speaker && now < this.speaker.until)
            seat = this.speaker.seat;
        else if (turn != null && turn !== view.me && (o.show || this.thinking(view).length < 2))
            seat = turn; // when several computers think at once, the dealer stands there
        var node = seat == null ? null : this.nodeOf(seat), s = node ? node.data("s") : null, d = view.dealer || {};
        this.src(box.find(".sf-face img"), s ? s.portrait : d.portrait);
        box.find(".sf-plate b").text(s ? this.short(s) : d.name || "");
        box.find(".sf-plate span").text(s ? [s.points + " points", this.note(s, view)].filter(Boolean).join(" \u00b7 ") : "deals");
        box.toggleClass("sf-won", !!(s && s.shown && s.shown.won && !o.show));
        var hand = box.find(".sf-hand").empty(), cards = s ? s.shown ? s.shown.cards : new Array(s.count) : [];
        hand[0].style.setProperty("--n", Math.max(cards.length, 2));
        for (var i = 0; i < cards.length; i++) hand.append(that.card(cards[i] || null));
        this.q(".sf-seats").querySelectorAll(".sf-seat").forEach(function (n) { n.classList.toggle("sf-spotted", s != null && n.getAttribute("data-seat") === String(seat)); });
    },

    nodeOf: function (seat) {
        for (var key in this.nodes)
            if (key.indexOf(seat + ":") === 0) return this.nodes[key];
        return null;
    },

    /** Where somebody's things lie. */
    spot: function (seat) {
        var node = this.nodeOf(seat);
        return node ? node.find(".sf-face")[0] : this.small ? this.q(".sb-medallion") : this.q(".sf-you");
    },

    // ---- where everything stands
    /** For so many on one side: how wide they are, how wide their cards, and where (middle, top), from your end of the table upwards. */
    SIDES: {
        1: { w: 330, card: 84, at: [[262, 210]] },
        2: { w: 266, card: 66, at: [[166, 372], [396, 112]] },
        3: { w: 222, card: 58, at: [[132, 452], [190, 224], [446, 88]] },
        4: { w: 190, card: 50, at: [[112, 500], [112, 302], [276, 122], [478, 84]] }
    },

    /** The places of n at a stage of w x h: up your left side, past the dealer, down your right side. */
    places: function (n, w, h) {
        var left = Math.ceil(n / 2), size = this.SIDES[Math.max(1, Math.min(4, left))], list = [], that = this, wide = (w - 1440) / 2, high = h / 900;
        var side = function (k, right) {
            var at = k ? that.SIDES[k].at : [], out = at.map(function (p) {
                var x = p[0] + wide * (p[0] > 300 ? 0.55 : 0.3);
                return { x: Math.round((right ? w - x : x) - size.w / 2), y: Math.round(p[1] * high), w: size.w, card: size.card, right: !!right };
            });
            return right ? out.reverse() : out;
        };
        return list.concat(side(left, false), side(n - left, true));
    },

    layout: function () {
        var root = this.root, w = root.clientWidth, h = root.clientHeight, stage = this.q(".sf-stage"), that = this;
        if (!w || !h)
            return;
        var small = w <= 640 || h <= 520 && w <= 960 || h > w * 1.1, was = this.small;
        this.small = small;
        root.classList.toggle("sf-small", small);
        root.classList.toggle("sf-lying", small && w > h);
        if (was !== undefined && was !== small)
            $(this.q(".sf-talk")).empty();
        if (small) {
            this.scale = 1;
            stage.style.cssText = "";
            (this.order || []).forEach(function (node) { node.attr("style", ""); });
            if (!was) this.drawSpot();
            return;
        }
        var scale = this.scale = Math.min(w / 1440, h / 900), sw = Math.round(w / scale), sh = Math.round(h / scale);
        stage.style.cssText = "width:" + sw + "px;height:" + sh + "px;transform:scale(" + scale + ")";
        var order = this.order || [], places = this.places(order.length, sw, sh);
        order.forEach(function (node, i) {
            var p = places[i];
            node.css({ left: p.x + "px", top: p.y + "px", width: p.w + "px", "--cw": p.card + "px", "--z": 10 - Math.round(p.y / 100) }).toggleClass("sf-right", p.right);
        });
    },

    // ---- motion
    from: function (a, b) {
        var ra = a.getBoundingClientRect(), rb = b.getBoundingClientRect();
        return { x: (ra.left + ra.width / 2 - rb.left - rb.width / 2) / this.scale, y: (ra.top + ra.height / 2 - rb.top - rb.height / 2) / this.scale };
    },

    /** Marks a card that comes from the dealer: it flies once everything stands where it belongs (land). */
    coming: function (card, wait, mine) { card.data("fly", { wait: wait, mine: mine }); },

    land: function () {
        var that = this, deck = this.q(".sf-shoe");
        if (!deck.offsetWidth)
            deck = this.q(".sf-spot");
        $(this.root).find(".sf-card").each(function () {
            var card = $(this), fly = card.data("fly"), d;
            if (!fly)
                return;
            card.removeData("fly");
            if (that.still() || !this.animate)
                return;
            d = that.from(deck, this);
            this.animate([{ transform: "translate(" + d.x + "px," + d.y + "px) rotate(-50deg) scale(0.6)", opacity: 0 }, { opacity: 1, offset: 0.2 }, { transform: getComputedStyle(this).transform === "none" ? "none" : getComputedStyle(this).transform, opacity: 1 }],
                { duration: 420, delay: fly.wait, easing: "cubic-bezier(0.2, 0.7, 0.3, 1)", fill: "backwards" });
            if (fly.mine)
                that.flip(card.find("img"), fly.wait + 300);
        });
    },

    flip: function (card, wait) {
        if (!this.still() && card[0] && card[0].animate)
            card[0].animate([{ transform: "perspective(600px) rotateY(88deg)" }, { transform: "perspective(600px) rotateY(0)" }], { duration: 300, delay: wait, easing: "ease-out", fill: "backwards" });
    },

    /** Chips from one place to another. */
    toss: function (a, b, n) {
        var air = this.q(".sf-air"), box = air.getBoundingClientRect(), that = this;
        if (this.still() || !a || !b || !air.animate)
            return;
        var ra = a.getBoundingClientRect(), rb = b.getBoundingClientRect(), k = this.scale;
        for (var i = 0; i < n; i++)
            (function (i) {
                var chip = $("<div class='sb-chip'></div>").addClass(["", "sf-chip-red", "sb-chip-silver"][i % 3]).appendTo(air), dx = Math.sin(i * 2.4) * 26, dy = Math.cos(i * 2.4) * 12;
                var p = function (r) { return "translate(" + ((r.left + r.width / 2 - box.left) / k + dx - 28) + "px," + ((r.top + r.height / 2 - box.top) / k + dy) + "px)"; };
                chip[0].animate([{ transform: p(ra), opacity: 0 }, { opacity: 1, offset: 0.15 }, { opacity: 1, offset: 0.85 }, { transform: p(rb), opacity: 0 }], { duration: 620, delay: i * 55, easing: "cubic-bezier(0.3, 0, 0.3, 1)", fill: "both" })
                    .onfinish = function () { chip.remove(); };
            })(i);
    },

    // ---- what they say
    /** Keeps new lines; those of the end of a hand wait until the cards lie open. */
    listen: function (view) {
        var that = this;
        view.seats.map(function (s) { return { key: s.seat, says: s.says }; }).concat({ key: "dealer", says: (view.dealer || {}).says }).forEach(function (one) {
            var text = one.says ? one.says.say : null;
            if (text && that.said[one.key] !== text)
                (that.lines = that.lines || {})[one.key] = one.says;
            that.said[one.key] = text;
        });
    },

    talk: function () {
        var lines = this.lines || {};
        if (this.showing && !(this.painted.o || {}).fresh)
            return;
        this.lines = {};
        for (var key in lines) this.say(key, lines[key]);
    },

    say: function (key, line) {
        var that = this, dealer = key === "dealer", node = dealer ? $(this.q(".sf-dealer")) : this.nodeOf(key), old = this.bubbles[key];
        if (!node || !node.length)
            return;
        if (old)
            old.remove();
        var bubble = this.bubbles[key] = $("<div class='sf-says'></div>").addClass("sb-mood-" + (line.mood || "neutral"));
        bubble.append($("<div></div>").text(line.say));
        if (line.means)
            bubble.append($("<i></i>").text(line.means));
        var moved = node.find(".sf-face");
        if (this.small) {
            this.speaker = { seat: dealer ? null : Number(key), until: Date.now() + 3800 };
            this.looked = null;
            this.drawSpot();
            moved = $(this.q(".sf-spot .sf-face"));
            $(this.q(".sf-talk")).empty().append(bubble);
        } else {
            var x = node[0].offsetLeft, y = node[0].offsetTop, w = node[0].offsetWidth, right = node.hasClass("sf-right");
            bubble.appendTo(this.q(".sf-talk")).addClass(right ? "sf-says-left" : "");
            y += dealer ? 14 : Math.round(w * 9 / 16) - 22; // the gamblers' lie over the table, not over a neighbour's face
            bubble.css(right ? { right: this.q(".sf-stage").offsetWidth - x - 14 + "px", top: y + "px" } : { left: x + w - 14 + "px", top: y + "px" });
        }
        moved.removeClass(function (i, c) { return (c.match(/sf-mood-\w+/g) || []).join(" "); });
        void moved[0].offsetWidth;
        moved.addClass("sf-mood-" + line.mood);
        setTimeout(function () {
            if (that.bubbles[key] === bubble) { bubble.remove(); delete that.bubbles[key]; }
            that.drawSpot();
        }, 6000);
    },

    clock: function () {
        var view = this.view, left = view && view.seconds != null ? Math.ceil(view.seconds - (Date.now() - this.askedAt) / 1000) : null, mine = view && view.turn === view.me, on = left != null && left >= 0 && !this.showing;
        $(this.root).find(".sf-time").removeClass("sf-on");
        if (on && left <= 45) {
            var bar = mine ? $(this.q(".sb-controls")) : this.nodeOf(view.turn);
            if (bar && mine && !bar.find(".sf-time").length)
                bar.append("<div class='sf-time'><i></i><span></span></div>");
            if (bar) {
                bar.find(".sf-time").addClass("sf-on").toggleClass("sf-late", left <= 15).find("i").css("width", left / 45 * 100 + "%");
                bar.find(".sf-time span").text(left <= 15 ? left + (left === 1 ? " second" : " seconds") : "");
            }
        }
        var title = (view ? view.name : "Sabacc") + " - Star Wars CCG";
        document.title = mine && document.hidden ? "Your turn! " + title : title;
    }
};

if (typeof $ !== "undefined" && typeof document !== "undefined")
    $(function () { SabaccFull.start(); });

if (typeof module !== "undefined")
    module.exports = SabaccFull;
