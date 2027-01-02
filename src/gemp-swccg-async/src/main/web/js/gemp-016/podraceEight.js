/*
 * Podracing for up to eight (#2021). It is the race of podraceTable.js with a field instead of one opponent: the same
 * picture, sounds, cards, plates and player of events. What is different is here: the server keeps the race itself
 * (RaceTable.java) and this page asks it every second; seats have colors and numbers; everybody chooses for the pits at
 * the same time; and there is a starting grid to line up on and a podium.
 *
 * Who opens the link without a seat stands at the door first. With ?replay=<id>&view=<name> it shows a race that is over.
 */
var PodraceEight = (function () {
    var Base = PodraceTablePage, L = PodraceLogic, el = Base.tools.el, clear = Base.tools.clear, number = Base.tools.number;
    // One paint for each seat: plate, pennant, bar and mark on the map. The number tells them apart without the color too.
    var PAINT = [
        { base: "#1d5b9f", edge: "#123a68", mark: "#ffd54a", ink: "#ffffff" },
        { base: "#e07a1f", edge: "#a94d0c", mark: "#1d0f06", ink: "#1d0f06" },
        { base: "#1f7a52", edge: "#114730", mark: "#ffe08f", ink: "#ffffff" },
        { base: "#a8261f", edge: "#661310", mark: "#ffcf7a", ink: "#ffffff" },
        { base: "#6a42a3", edge: "#41256b", mark: "#ffe08f", ink: "#ffffff" },
        { base: "#efe2c0", edge: "#7a6636", mark: "#8d2a22", ink: "#24130a" },
        { base: "#c2417f", edge: "#7c2350", mark: "#ffffff", ink: "#ffffff" },
        { base: "#4fb3c6", edge: "#22707f", mark: "#0c2a31", ink: "#0c2a31" }
    ];
    var EVERY = 1000;
    var INVITE = "<svg viewBox='0 0 24 24' aria-hidden='true'><circle cx='10' cy='8' r='4'/><path d='M3 20c0-5 14-5 14 0M19 7v6M16 10h6'/></svg>";

    function PodraceEight() {
        Base.call(this);
        this.code = (getUrlParam("code") || "").toUpperCase();
        this.door = $(".pe-door");
        this.race = null;
        this.lastEvent = 0;
    }
    var T = PodraceEight.prototype = Object.create(Base.prototype);

    // ---- the server
    T.url = function (what) { return GEMP_SERVER + "/raceTable/" + encodeURIComponent(this.code) + (what ? "/" + what : ""); };

    T.start = function () {
        var that = this;
        if (getUrlParam("replay")) { this.watch(getUrlParam("replay"), getUrlParam("view")); return; }
        Visitor.visit(function () { that.look(); });
    };

    T.look = function () {
        var that = this;
        clearTimeout(this.lookTimer);
        this.asking = $.ajax({
            url: this.url(), cache: false, dataType: "json", timeout: 15000, data: { race: this.race || "", since: this.lastEvent },
            success: function (view) {
                if (that.lost) { that.lost = false; that.call("Back in the race."); }
                that.take(view);
                that.again();
            },
            error: function (xhr, why) {
                if (why === "abort") return;
                if (xhr && xhr.status === 404) { that.gone(); return; }
                if (that.view && !that.lost) { that.lost = true; that.call("No answer from the server. Trying again\u2026"); }
                that.again(3000);
            }
        });
    };
    T.again = function (wait) {
        var that = this;
        clearTimeout(this.lookTimer);
        if (!this.left) this.lookTimer = setTimeout(function () { that.look(); }, wait || EVERY);
    };
    T.send = function (what, data, done) {
        var that = this;
        if (this.record) return;
        clearTimeout(this.lookTimer);
        if (this.asking) this.asking.abort(); // what it would say is older than what the person does now
        $.ajax({
            type: "POST", url: this.url(what), dataType: "json", timeout: 15000, data: $.extend({ race: this.race || "", since: this.lastEvent }, data),
            success: function (view) {
                if (done) done(view);
                if (view && view.error) that.error(view.error);
                else that.take(view);
                that.again();
            },
            error: function () {
                that.sent = null;
                that.choicesKey = that.gridKey = null;
                if (that.view) { that.call("That did not get through. Try again."); that.drawAll(); } else that.error("That did not work. Try again.");
                that.again(300);
            }
        });
    };

    // ---- the door
    T.head = function (title, lead) {
        this.door.empty().append($("<h1></h1>").text(title));
        if (lead) this.door.append($("<p class='fr-lead'></p>").text(lead));
    };
    T.error = function (text) { this.door.find(".fr-error").text(text || ""); this.door.find("button").prop("disabled", false); };
    T.atTheDoor = function (row) {
        var that = this, key = [row.people, row.room, row.host, row.racing, !!row.viewer].join();
        if (this.doorKey === key) return;
        this.doorKey = key;
        this.head(row.room ? "A Podracer is free" : "Every Podracer is taken", !row.room ? "Eight people are racing already. This page tells you when somebody leaves."
            : (row.host || "Somebody") + (row.people > 1 ? " and " + (row.people - 1) + (row.people > 2 ? " others are" : " other are") : " is") + (row.racing ? " racing right now. You watch the rest, and you are in the next race." : " at the starting line. Hurry, the engines are warm."));
        this.door.find("h1").before($("<img class='fr-face' alt=''>").attr("src", row.portrait));
        if (row.viewer) {
            if (row.room) this.door.append($("<button type='button' class='mg-btn fr-big'>Race</button>").on("click", function () { $(this).prop("disabled", true); that.send("sit"); }));
        } else {
            var login = GEMP_SERVER + "/oidc/start?return=" + encodeURIComponent(window.location.pathname + window.location.search);
            this.door.append($("<a class='mg-btn fr-big'>Create free account</a>").attr("href", Visitor.accountUrl()).on("click", function () { Visitor.comeBackTo("podrace-eight.html?code=" + that.code); }))
                .append($("<p class='fr-more'></p>").append($("<a>I have an account</a>").attr("href", login)));
        }
        this.door.append("<p class='fr-error' role='alert'></p>");
    };
    T.gone = function () {
        this.up("This race is over", "Everybody has gone home.");
    };
    /** Out of the race, with a way on. */
    T.up = function (title, lead, back) {
        var that = this;
        this.left = this.over = true;
        clearTimeout(this.lookTimer);
        $("body").removeClass("pe-racing");
        this.root.hidden = true;
        $(".for-two-bubble").remove();
        if (this.scene) this.scene.stop();
        this.sound.hush(true);
        if (this.chatBox) this.chatBox.updateChatMessages = function () { };
        this.head(title, lead);
        if (back) this.door.append($("<button type='button' class='mg-btn fr-big'>Back to the race</button>").on("click", function () { window.location.href = "podrace-eight.html?code=" + that.code; }));
        else this.door.append("<a class='mg-btn fr-big' href='friend.html?game=podrace&amp;many=8'>Open a new race</a>");
        this.door.append("<p class='fr-more'><a href='minigames.html'>More minigames</a></p>");
    };

    // ---- a new view
    /** The seats as the base page knows its racers: one's own first, then the others by seat. */
    T.racersOf = function (view) {
        var mine = view.me != null ? view.me : this.first != null && view.seats.some(function (s) { return s.seat === this.first; }, this) ? this.first : view.seats[0].seat;
        this.first = mine;
        return view.seats.map(function (s) {
            return $.extend({}, s, { you: s.seat === view.me, ai: s.house, name: s.racer, who: s.name, destinies: s.destinies || [], hand: s.hand || (s.seat === view.me ? [] : undefined) });
        }).sort(function (a, b) { return (a.seat !== mine) - (b.seat !== mine) || a.seat - b.seat; });
    };

    /** What the base page calls a question: the options of the pits, on their cards, and the way past them. */
    T.question = function (view, me) {
        if (view.phase !== "pits" || !me || !me.you) return null;
        var options = (me.options || []).map(function (o) {
            var card = o.with || o.card;
            return $.extend({}, o, { card: card, kind: o.card ? "card" : o.action === "pitstop" ? "other" : "ability" });
        });
        options.push({ index: -1, kind: "draw", action: "none", label: "No pit stop", detail: "Race on" });
        return { id: view.race + ":" + view.leg, text: options.length > 1 ? "The pits are open: one choice, in secret" : "Nothing for you in the pits", options: options };
    };

    T.take = function (view) {
        if (this.left || !view) return;
        if (view.stopped) { this.up("This race can't go on", view.stopped); return; }
        if (view.left) return;
        if (!view.seats) {
            if (this.view) this.up("You were away too long", "The house has taken your Podracer over the line.", true);
            else this.atTheDoor(view);
            return;
        }
        var first = !this.view, fresh = this.race !== view.race;
        if (!fresh && view.version < this.view.version) return;
        if (fresh) {
            clearTimeout(this.timer);
            this.race = view.race;
            this.lastEvent = 0;
            this.queue = [];
            this.playing = null;
            this.shown = {};
            this.sector = null;
            this.finished = this.over = this.sent = this.lastWord = null;
            this.handKey = this.choicesKey = this.gridKey = this.seatsKey = null;
        }
        if (first) this.enter(view);
        view.finished = view.phase === "over";
        view.racers = this.racersOf(view);
        view.winner = view.finished ? view.racers.filter(function (r) { return r.place === 1; })[0].seat : null;
        view.decision = this.question(view, view.racers[0]);
        this.view = view;
        this.closesAt = view.seconds != null ? Date.now() + view.seconds * 1000 : null;
        var key = view.racers.map(function (r) { return r.seat + r.who + r.racerId + r.house; }).join();
        if (key !== this.seatsKey) { this.seatsKey = key; this.dress(); }
        var events = L.pending(view.events, this.lastEvent), newest = L.newestId(view.events);
        this.lastEvent = Math.max(newest, this.lastEvent);
        this.log(events);
        // A page that comes in the middle shows where things stand; the start lights everybody sees
        var late = fresh && view.leg > 0 && !this.record;
        if (!late) this.queue = this.queue.concat(events.map(function (e) { return { kind: e.type === "pit" && e.result === "late" ? "late" : e.type, events: [e] }; }));
        if (fresh) {
            this.shown = this.shownOf(late ? view : null);
            this.scene.go(view.phase === "grid" || this.queue.length ? 0 : 0.14);
            this.reach(true);
        }
        this.root.classList.toggle("pe-on-grid", view.phase === "grid");
        if (first || fresh || !!this.scene.view.grid !== (view.phase === "grid")) { this.layout(); this.reach(fresh); }
        if (document.hidden || this.queue.length > 12) this.skip();
        if (first || fresh || view.phase === "grid") this.drawAll();
        else { this.drawChoices(); this.drawField(); }
        this.talk(view);
        this.next();
    };

    T.shownOf = function (view) {
        var shown = {};
        (view || this.view).racers.forEach(function (r) {
            shown[r.seat] = view ? { total: r.total || 0, force: r.force || 0, damaged: !!r.damaged, noDraw: !!r.noDraw, destinies: r.destinies.slice() } : { total: 0, force: 0, damaged: false, noDraw: false, destinies: [] };
        });
        return shown;
    };

    /** From the door to the race. */
    T.enter = function (view) {
        var that = this, sound = this.sound;
        $("body").addClass("pe-racing");
        this.root.hidden = false;
        this.scene = new PodraceScene(this.q(".pr-canvas"), { reduced: this.reduced, onSpeed: function (v) { sound.speed(v); } });
        this.scene.setCourse(this.course());
        this.layout();
        window.addEventListener("resize", function () { that.layout(); });
        this.scene.start();
        this.bindChrome();
        this.q(".pe-tool-invite").innerHTML = INVITE;
        this.q(".pe-tool-invite").addEventListener("click", function () { that.invite(); });
        this.backs = ["-1_1", "-1_2"].map(function (id) { return that.face(id, true); });
        setInterval(function () { that.clock(); }, 250);
        if (!this.record) this.startChat(view);
    };

    // The sites of the course, from the start to the finish at the Arena (resources/podrace/racers.json)
    var COURSE = [["11_94", "Podrace Arena"], ["11_42", "City Outskirts"], ["7_130", "Beggar's Canyon"], ["6_169", "Desert"], ["7_294", "Krayt Dragon Pass"], ["1_130", "Dune Sea"],
        ["2_150", "Bluffs"], ["6_86", "Hutt Canyon"], ["1_293", "Jundland Wastes"], ["7_132", "Jawa Canyon"], ["7_293", "Jawa Canyon"], ["11_44", "Podrace Arena"]];
    T.course = function () { return COURSE.map(function (c) { return "images/podrace/course-" + c[0] + ".webp"; }); };

    T.startChat = function (view) {
        var that = this, me = view.viewer;
        this.chatBox = new ChatBoxUI("Podrace " + this.code, $("#chatBox"), GEMP_SERVER, false, null, false, false, [], false);
        this.chatBox.chatUpdateInterval = 3000;
        this.chatBox.beginGameChat();
        $("#chatBox .chatTalk").attr({ "aria-label": "Write in the chat", placeholder: "Write in the chat" });
        ForTwo.chat(this.root, "pr", function (line) { return /^System:/.test(line) || line.indexOf(me + ":") === 0 || !/^[^:]{1,40}: ./.test(line) ? null : line; }, function () { that.panel("chat", true); }, "");
    };

    // ---- the field on the page
    T.both = function (fn) { for (var i = 0; i < this.view.racers.length; i++) fn.call(this, this.view.racers[i], i); };
    T.paint = function (r) { return PAINT[r.seat % PAINT.length]; };
    /** A racer's player: a person by their own name, the house by its racer's. */
    T.who = function (r) { return r.you ? "You" : r.who; };
    T.place = function (seat) {
        var shown = this.shown, mine = (shown[seat] || {}).total || 0, r = this.racer(seat);
        if (this.view.finished && !this.playing && r && r.place) return r.place;
        return 1 + this.view.racers.filter(function (o) { return ((shown[o.seat] || {}).total || 0) > mine; }).length;
    };

    T.layout = function () {
        this.stance(false);
        this.scene.resize();
        if (this.view) { this.drawStacks(); this.fitHand(); }
    };
    /** Where the race runs. On a phone upright it gives way to the buttons while the pits are open, and has their room else. */
    T.stance = function (slow) {
        var w = this.root.clientWidth || window.innerWidth, h = this.root.clientHeight || window.innerHeight, scene = this.scene, view, low = h <= 700, pits = this.root.classList.contains("pe-pits");
        if (w <= 640 && h > w) view = pits ? { x: 0.36, y: low ? 0.485 : 0.48, lane: 0.045, size: 0.5, small: 0.5, spread: 0.3, ground: 0.34, top: low ? 0.385 : 0.365, bottom: low ? 0.475 : 0.47 }
            : { x: 0.36, y: low ? 0.655 : 0.64, lane: 0.05, size: 0.54, small: 0.5, spread: 0.32, ground: 0.5, top: low ? 0.57 : 0.53, bottom: low ? 0.645 : 0.635 };
        else if (h <= 520) view = ({ x: 0.4, y: 0.475, lane: 0.1, size: 0.24, small: 0.5, spread: 0.22, ground: 0.42, top: 0.36, bottom: 0.53, right: 0.77 });
        else view = ({ x: 0.36, y: 0.555, lane: 0.09, size: w < 1100 ? 0.3 : 0.25, small: 0.55, spread: 0.36, ground: 0.44, top: 0.335, bottom: 0.57, right: w < 1100 ? 0.74 : 0.78 });
        // On the grid nobody is ahead: they stand in rows over the whole width, above the panel
        if (this.view && this.view.phase === "grid") view = w <= 640 && h > w ? $.extend(view, { grid: true, y: low ? 0.455 : 0.5, top: low ? 0.35 : 0.34, bottom: low ? 0.44 : 0.48, ground: 0.34 }) : $.extend(view, { grid: true, y: view.y - (h <= 520 ? 0.1 : 0.14), top: view.top - 0.03, bottom: view.bottom - (h <= 520 ? 0.14 : 0.17) });
        scene.setView(view, slow);
    };

    /** What a card does stands beside it, all of it; where there is no room for that, it is one tap away. */
    T.fitHand = function () {
        var box = this.q(".pr-hand"), n = Math.max(1, box.querySelectorAll(".pr-pit").length), each = (box.clientWidth - 14 * (n - 1)) / n;
        box.classList.toggle("pr-beside", window.innerHeight > (window.innerWidth <= 640 ? 700 : 520) && each >= 196);
        box.classList.toggle("pe-narrow", each < 240);
    };
    /** The pits are open and there is something to say: the buttons have their place. */
    T.pits = function () {
        var on = !!this.view && this.view.phase === "pits" && !this.playing && !this.queue.length || !this.racing && !this.record;
        if (on === this.root.classList.contains("pe-pits")) return;
        this.root.classList.toggle("pe-pits", on);
        this.stance(true);
    };

    T.dress = function () {
        var v = this.view, that = this;
        this.racing = v.me != null;
        v.info = { course: COURSE.map(function (c) { return { image: "images/podrace/course-" + c[0] + ".webp", title: "Tatooine: " + c[1] }; }) };
        this.courseInfo = v.info;
        this.root.classList.toggle("pr-watching", !this.racing);
        this.root.dataset.racers = v.racers.length;
        document.title = "Podrace for " + v.racers.length + " - Star Wars CCG";
        this.scene.setRacers(v.racers.map(function (r) { return { racerId: r.racerId, sprite: r.sprite, pod: r.pod, colour: that.paint(r).base, ink: that.paint(r).ink, number: r.seat + 1, paint: that.coat(r) }; }));
        this.reach(true);
        this.q(".pr-help-goal").textContent = "The first race total over " + v.target + " that is also the highest wins.";
        this.buildPlate(v.racers[0], 0);
        this.q(".pr-plate-0 .pr-cam").appendChild(this.badge(v.racers[0]));
        this.q(".pr-plate-0 .pr-name").textContent = v.racers[0].who;
        this.q(".pr-plate-0 .pr-seat").textContent = v.racers[0].name + ": " + String(v.racers[0].bonusText || "").split(";")[0];
        this.q(".pr-plate-0 .pr-score").insertBefore(el("span", "pe-place"), this.q(".pr-plate-0 .pr-total"));
        this.buildField();
        this.buildRail();
        this.both(function (r, i) { this.railBars[i].style.setProperty("--base", this.paint(r).base); });
        this.buildMap();
        this.both(function (r, i) { this.tokens[i].style.fill = this.paint(r).base; });
    };

    T.plate = function (i) { return this.q(i > 0 ? ".pe-plate-" + i : ".pr-plate-0"); };

    T.badge = function (r) {
        var badge = el("b", "pe-badge", r.seat + 1);
        badge.style.background = this.paint(r).base;
        badge.style.color = this.paint(r).ink;
        return badge;
    };

    /** Everybody else, as small plates: on a computer one under the other, on a phone side by side, always first place first. */
    T.buildField = function () {
        var that = this, list = clear(this.q(".pe-field"));
        this.orderKey = null;
        this.rows = {};
        this.view.racers.forEach(function (r, i) {
            if (i === 0) return;
            var row = el("li", "pe-item"), plate = el("button", "pe-row pe-plate-" + i), paint = that.paint(r), cam = el("img", "pe-cam");
            ["base", "edge", "mark", "ink"].forEach(function (k) { row.style.setProperty("--" + k, paint[k]); });
            cam.src = r.pilot || r.pod || "";
            cam.alt = "";
            plate.appendChild(el("span", "pe-rank"));
            plate.appendChild(el("b", "pe-number", r.seat + 1));
            plate.appendChild(cam);
            var words = plate.appendChild(el("span", "pe-words"));
            words.appendChild(el("b", "pe-name", r.who));
            words.appendChild(el("span", "pe-state"));
            plate.appendChild(el("span", "pr-total", "0"));
            plate.addEventListener("click", function (e) { e.stopPropagation(); that.pressRow(r.seat); });
            plate.insertBefore(el("i", "pe-mark"), plate.lastChild);
            row.appendChild(plate);
            row.appendChild(el("span", "pe-draw"));
            list.appendChild(row);
            that.rows[r.seat] = row;
        });
    };

    T.drawField = function () {
        var that = this, v = this.view, grid = v.phase === "grid", targets = this.aiming ? this.aiming.targets : null, old = {}, rows = this.rows;
        if (!rows) return;
        this.both(function (r, i) {
            if (!i) return;
            var row = rows[r.seat], s = this.shown[r.seat] || {}, text = grid ? "" : number(s.total || 0), total = row.querySelector(".pr-total"), target = (targets || []).filter(function (t) { return t.seat === r.seat; })[0];
            if (total.textContent !== text) { total.textContent = text; if (!this.skipping && !grid) this.replay(total, "pr-bump"); }
            row.querySelector(".pe-rank").textContent = grid ? "" : this.place(r.seat);
            var state = clear(row.querySelector(".pe-state"));
            if (target) state.appendChild(el("span", null, target.hint || "Pick"));
            else {
                if (s.damaged) state.appendChild(el("span", "pr-flag pr-flag-damaged", "Damaged"));
                if (s.noDraw) state.appendChild(el("span", "pr-flag", "Jammed"));
                if (!s.damaged && !s.noDraw) state.appendChild(el("span", null, r.gone ? "Has left" : grid ? (r.house && r.who === r.name ? "House racer" : r.name.split(" ")[0] + "'s Podracer") : v.phase === "pits" && !this.playing && !r.house ? (r.ready ? "Has chosen" : r.asleep ? "Asleep" : "Choosing\u2026") : "Force " + (s.force || 0)));
            }
            // While the pits are open: who has chosen, and which person is still thinking
            var asked = v.phase === "pits" && !this.playing && !this.queue.length, thinks = asked && !r.ready && !r.asleep;
            row.classList.toggle("pe-ready", asked && !!r.ready);
            row.classList.toggle("pe-thinks", thinks);
            row.querySelector(".pe-mark").textContent = !asked ? "" : r.ready ? "\u2713" : r.asleep ? "z" : "?";
            row.classList.toggle("pe-target", !!target);
            row.classList.toggle("pr-hurt", !!s.damaged);
            row.firstChild.setAttribute("aria-label", "Number " + (r.seat + 1) + ", " + r.who + (r.who !== r.name ? " as " + r.name : "") + (grid ? "" : ", place " + this.place(r.seat) + ", race total " + number(s.total || 0) + (s.damaged ? ", damaged" : "") + (s.noDraw ? ", draws nothing next leg" : "") + (v.phase === "pits" ? r.ready ? ", has chosen" : ", is choosing" : "")) + (target ? ". Pick: " + target.hint : ""));
            old[r.seat] = row.getBoundingClientRect();
        });
        // First place first; who moves up slides there
        var order = v.racers.slice(1).sort(function (a, b) { return grid ? a.seat - b.seat : that.place(a.seat) - that.place(b.seat) || a.seat - b.seat; }), list = this.q(".pe-field"), key = order.map(function (r) { return r.seat; }).join();
        if (key === this.orderKey && list.childNodes.length === order.length) return;
        this.orderKey = key;
        order.forEach(function (r) { list.appendChild(rows[r.seat]); });
        if (this.reduced || this.skipping) return;
        order.forEach(function (r) {
            var now = rows[r.seat].getBoundingClientRect(), was = old[r.seat], dx = was.left - now.left, dy = was.top - now.top;
            if ((dx || dy) && rows[r.seat].animate) rows[r.seat].animate([{ transform: "translate(" + dx + "px," + dy + "px)" }, { transform: "none" }], { duration: 420, easing: "cubic-bezier(.3,.8,.3,1)" });
        });
    };

    T.drawPlates = function () {
        this.mine("drawPlates");
        var grid = this.view.phase === "grid", seat = this.view.racers[0].seat;
        this.q(".pr-plate-0 .pe-place").textContent = grid ? "" : nth(this.place(seat));
        if (grid) { this.q(".pr-plate-0 .pr-total").textContent = ""; this.q(".pr-plate-0 .pr-lap").textContent = ""; this.q(".pr-plate-0 .pr-fuel").textContent = ""; }
        this.drawField();
    };
    function nth(n) { return n + (n === 1 ? "st" : n === 2 ? "nd" : n === 3 ? "rd" : "th"); }

    T.drawStacks = function () { this.mine("drawStacks"); };
    /** What the base page draws for each racer, for the first one only. */
    T.mine = function (what) {
        this.both = function (fn) { fn.call(this, this.view.racers[0], 0); };
        try { Base.prototype[what].call(this); } finally { delete this.both; }
    };

    T.drawRail = function () {
        if (!this.view.info) this.view.info = this.courseInfo;
        Base.prototype.drawRail.call(this);
        var rail = this.q(".pr-rail");
        rail.classList.toggle("pe-quiet", this.view.phase === "grid");
    };

    /** Site, light, places on the road and damage of the scene, from the numbers on screen. */
    T.reach = function (now) {
        var v = this.view, shown = this.shown, totals = v.racers.map(function (r) { return (shown[r.seat] || {}).total || 0; });
        v.info = v.info || this.courseInfo;
        this.scene.setField(totals.map(function (t) { return t - totals[0]; }), now);
        if (v.racers.length < 3) this.scene.setGap(totals[0] - (totals[1] || 0));
        this.scene.setSun(L.lap(Math.max.apply(null, totals), v.target), now);
        this.sound.mood(v.finished && !this.playing && !this.queue.length ? "over" : v.phase === "grid" ? "grid" : L.lap(Math.max.apply(null, totals), v.target) > 2 ? "last" : "race");
        this.both(function (r, i) { this.scene.setDamaged(i, (shown[r.seat] || {}).damaged); });
        var at = v.phase === "grid" ? 0 : L.sector(totals, v.target, COURSE.length);
        if (at === this.sector) return;
        this.sector = at;
        if (this.scene.setSite(at, now) && !now) this.sound.play("whoosh");
        var place = clear(this.q(".pr-place"));
        place.appendChild(el("span", "pr-place-planet", "Tatooine"));
        place.appendChild(el("span", "pr-place-site", COURSE[at][1]));
        this.replay(place, "pr-place-in");
    };

    /** What is on screen after an event: the numbers come with it. */
    T.applied = function () {
        for (var i = 0; i < arguments.length; i++) this.afterEvent(arguments[i]);
        if (!this.skipping) this.reach(false);
    };
    T.afterEvent = function (e, only) {
        for (var seat in e.after || {}) {
            var s = this.shown[seat], a = e.after[seat];
            if (!s || only != null && Number(seat) !== only) continue;
            s.total = a[0];
            s.force = a[1];
            s.damaged = !!a[2];
            s.noDraw = !!a[3];
        }
    };

    T.settle = function () {
        if (!this.view) return;
        var v = this.view;
        this.shown = v.phase === "grid" ? this.shownOf(null) : this.shownOf(v);
        this.reach(false);
        this.drawAll();
        if (v.finished) this.showFinish();
        else if (v.phase !== "grid") this.scene.go(0.14);
        this.speak();
    };

    T.drawAll = function () {
        this.drawPlates();
        this.drawStacks();
        this.drawRail();
        this.drawHand();
        this.drawChoices();
        this.drawGrid();
    };

    // ---- how each kind of event is played
    T.beat_grid = function (events, at) {
        var that = this;
        Base.prototype.beat_grid.call(this, events, at);
        at(0, function () { that.q(".pr-finish").hidden = true; that.root.classList.remove("pr-finishing", "pr-photo", "pr-ended"); });
        at(0.05, function () { that.speak(); });
        at(0.76, function () { that.both(function (r, i) { if (i > 1) that.scene.surge(i, 4); }); });
    };

    // All draws of a leg at once: one's own cards large, as in a race for two; the others' beside their plates
    T.beat_draws = function (events, at) {
        var that = this, e = events[0], mine = null, tags = {};
        e.draws.forEach(function (d) {
            var i = that.indexOf(d.seat), r = that.view.racers[i], late = ((i * 0.37) % 1) * 0.08;
            if (i < 0) return;
            if (i === 0) { mine = d; return; }
            var row = that.rows[d.seat], box = row && row.querySelector(".pe-draw"), kept = d.cards.filter(function (c) { return c.kept; });
            at(0.06 + late, function () {
                clear(box);
                if (!d.cards.length) box.appendChild(el("span", "pe-tag pe-none", d.how === "pitstop" ? "Repairs" : "Jammed"));
                kept.slice(0, 2).forEach(function (c) { box.appendChild(that.face(c.blueprintId, false)); });
                box.classList.add("pe-shown");
            });
            at(0.34 + late, function () {
                if (!d.cards.length) return;
                tags[d.seat] = box.appendChild(el("b", "pe-tag", kept.length ? "+" + number(d.sum) : "Lost"));
            });
            at(0.66 + late, function () {
                that.afterEvent(e, d.seat);
                that.scene.surge(i, d.sum / 2);
                that.reach(false);
            });
            at(0.97, function () { box.classList.remove("pe-shown"); });
        });
        at(0, function () { clear(that.q(".pr-stage")); that.zoom(null); that.scene.rev(); that.q(".pr-say-1").classList.remove("pr-say-on"); that.q(".pr-leg").textContent = "Leg " + e.leg; });
        at(0.76, function () { that.sound.play("whoosh"); that.drawField(); that.drawRail(); });
        if (mine) this.myDraw(mine, e, at);
        at(1, function () { clear(that.q(".pr-stage")); });
    };

    T.myDraw = function (d, e, at) {
        var that = this, racer = this.view.racers[0], slot, flips = [];
        at(0, function () {
            slot = el("div", "pr-slot pr-slot-mid pe-mine");
            slot.dataset.cards = Math.max(1, d.cards.length);
            that.q(".pr-stage").appendChild(slot);
        });
        if (!d.cards.length) {
            at(0.05, function () {
                slot.appendChild(el("div", "pr-nodraw", d.how === "pitstop" ? "Repairs: no race destiny" : d.how === "none" ? "Jammed: no race destiny" : "No card left to draw"));
                if (d.how === "pitstop") that.sound.play("repair");
            });
            at(0.7, function () { that.afterEvent(e, d.seat); that.drawPlates(); });
            return;
        }
        at(0.02, function () {
            d.cards.forEach(function (c) {
                var flip = that.flipCard(c, racer.side);
                slot.appendChild(flip);
                flips.push(flip);
                that.fly(flip, that.q(".pr-plate-0"), null, 0.17, "in");
            });
        });
        at(0.15, function () { flips.forEach(function (f) { f.classList.add("pr-up"); }); that.sound.play("flip"); });
        at(0.29, function () {
            flips.forEach(function (f, n) {
                f.appendChild(el("b", "pr-pop", number(d.cards[n].printed)));
                if (!d.cards[n].kept) f.classList.add("pr-out");
            });
            that.sound.play("tick");
        });
        at(0.42, function () {
            flips.forEach(function (f, n) {
                var c = d.cards[n];
                if (c.bonus && c.kept) {
                    f.querySelector(".pr-pop").textContent = number(c.value);
                    f.appendChild(el("span", "pr-bonus", "+" + number(c.bonus) + (ForTwo.small() ? "" : " " + racer.podracer.title)));
                }
                if (c.unpaid) f.appendChild(el("span", "pr-bonus pr-bad", "Lost: no Force to pay"));
                else if (d.paid && c.kept && n === 0) f.appendChild(el("span", "pr-bonus pr-bad", "'Damaged': " + d.paid + " Force"));
                else if (!c.kept) f.appendChild(el("span", "pr-bonus", "Left out"));
            });
        });
        if (d.sum) at(0.6, function () {
            var ball = el("b", "pr-ball pr-paint-0", "+" + number(d.sum));
            slot.appendChild(ball);
            that.fly(ball, that.q(".pr-plate-0 .pr-total"), null, 0.12, "out");
        });
        at(0.72, function () {
            that.afterEvent(e, d.seat);
            that.scene.surge(0, d.sum);
            that.reach(false);
            that.drawPlates();
            that.sound.play("whoosh");
            flips.forEach(function (f) { f.classList.add("pr-away"); });
            slot.querySelectorAll(".pr-ball").forEach(function (b) { b.remove(); });
            that.shown[d.seat].destinies = racer.destinies.slice();
            that.drawStacks();
        });
    };

    /** What somebody chose for the pits: the card, whom it goes for, and how it ends. */
    T.beat_pit = function (events, at) {
        var that = this, e = events[0], i = this.indexOf(e.seat), by = this.view.racers[i] || {}, target = e.target == null ? -1 : this.indexOf(e.target), slot, flips = [];
        var second = e.canceledBy || e.destiny || (e.cards || [])[0];
        at(0, function () {
            that.zoom(null);
            clear(that.q(".pr-stage"));
            slot = el("div", "pr-slot pr-slot-mid pe-duel");
            slot.dataset.cards = second ? 2 : 1;
            that.q(".pr-say-1").classList.remove("pr-say-on");
            that.q(".pr-stage").appendChild(slot);
            var flip = that.flipCard(e.card, by.side);
            slot.appendChild(flip);
            flips.push(flip);
            that.fly(flip, that.plate(i), null, 0.3, "in");
            slot.appendChild(that.versus(by, that.view.racers[target]));
            if (target > 0) that.rows[e.target].classList.add("pe-aimed");
            if (target === 0) that.q(".pr-plate-0").classList.add("pe-aimed");
        });
        at(0.14, function () { flips[0].classList.add("pr-up"); that.sound.play("flip"); that.call(e.text); });
        if (second) at(0.3, function () {
            var flip = that.flipCard(second, e.canceledBy ? (that.view.racers[target] || {}).side : by.side);
            slot.insertBefore(flip, slot.lastChild);
            flips.push(flip);
            that.fly(flip, that.plate(e.canceledBy ? target : i), null, 0.2, "in");
            requestAnimationFrame(function () { flip.classList.add("pr-up"); });
            if (e.destiny) {
                flip.appendChild(el("b", "pr-pop", number(e.destiny.printed)));
                flip.appendChild(el("span", "pr-bonus" + (e.result === "hit" ? "" : " pr-bad"), e.result === "hit" ? "Beats " + number(e.need) : "Needed more than " + number(e.need)));
                that.sound.play("tick");
            } else if (second.value != null && !e.canceledBy)
                flip.appendChild(el("b", "pr-pop", number(second.value)));
        });
        at(0.58, function () {
            var before = that.view.racers.map(function (r) { return $.extend({}, that.shown[r.seat]); });
            that.applied(e);
            that.view.racers.forEach(function (r, k) {
                var now = that.shown[r.seat];
                if (now.damaged && !before[k].damaged) { that.scene.hit(k); that.sound.play("hit"); }
                else if (k === target && e.result !== "missed" && e.result !== "canceled" && e.action !== "ben") that.scene.sparks(that.scene.pods[k], 14);
                if (!now.damaged && before[k].damaged) that.sound.play("repair");
                if (now.total > before[k].total) that.scene.surge(k, (now.total - before[k].total) / 2);
            });
            that.drawPlates();
            that.drawRail();
        });
        at(1, function () { that.aimedOff(); clear(that.q(".pr-stage")); });
    };
    T.beat_late = function (events, at) {
        var that = this;
        at(0, function () { clear(that.q(".pr-stage")); that.call(events[0].text); that.applied(events[0]); });
    };
    T.aimedOff = function () { this.root.querySelectorAll(".pe-aimed").forEach(function (n) { n.classList.remove("pe-aimed"); }); };
    /** "4 on 1": the two numbers under a played card. */
    T.versus = function (by, on) {
        var box = el("div", "pe-versus");
        box.appendChild(this.badge(by));
        if (on) { box.appendChild(el("span", null, "on")); box.appendChild(this.badge(on)); }
        return box;
    };

    T.beat_finish = function (events, at) {
        var that = this;
        Base.prototype.beat_finish.call(this, events, at);
        at(0, function () { that.afterEvent(events[0]); });
    };

    T.skip = function () {
        Base.prototype.skip.call(this);
        this.aimedOff();
        this.root.querySelectorAll(".pe-shown").forEach(function (n) { n.classList.remove("pe-shown"); });
    };

    /** One racer of the house says something at a time (RaceTable.say). */
    T.talk = function (view) {
        var that = this, r = view.racers.filter(function (s) { return s.says; })[0], text = r && r.says.say;
        if (!r || text === this.said) return;
        this.said = text;
        this.lastWord = { r: r, says: r.says };
        if (view.finished) return; // it stands on the podium
        this.line = function () {
            var bubble = clear(that.q(".pr-say-1")), line = el("span", "pe-speaker");
            line.appendChild(that.badge(r));
            line.appendChild(el("b", null, r.who));
            bubble.appendChild(line);
            bubble.appendChild(el("span", "pr-say-text", r.says.say));
            if (r.says.means) bubble.appendChild(el("span", "pr-say-means", r.says.means));
            bubble.setAttribute("data-mood", r.says.mood || "neutral");
            that.replay(bubble, "pr-say-on");
            clearTimeout(that.sayTimer);
            that.sayTimer = setTimeout(function () { bubble.classList.remove("pr-say-on"); }, 4200);
        };
        if (!this.playing && !this.queue.length) this.speak();
    };
    /** Not before the cards it is about have been seen, and not over them. */
    T.speak = function () {
        var line = this.line;
        this.line = null;
        if (line && !this.skipping) line();
    };

    // ---- the pits
    /** The question to answer now: also after an answer, as long as the pits are open, for a second thought. */
    T.open = function () {
        var d = this.view && this.view.decision, me = d && this.view.racers[0];
        return d && this.racing && !this.playing && !this.queue.length && this.sent !== d.id && (me.choice == null || this.rethink === d.id) ? d : null;
    };

    T.decide = function (option) {
        var d = this.view.decision;
        if (!d || this.sent === d.id) return;
        this.closeDialog();
        this.zoom(null);
        this.q(".pr-help").hidden = true;
        if (option.targets && option.targets.length) { this.aim(option); return; }
        this.choose(option, null);
    };
    T.choose = function (option, target) {
        var that = this, d = this.view.decision;
        this.aim(null);
        if (!d) return;
        this.sent = d.id;
        this.rethink = null;
        this.sound.play("tick");
        if (option.index < 0) { this.scene.rev(); this.sound.play("whoosh"); }
        this.drawChoices();
        this.send("pit", { leg: this.view.leg, option: option.index, target: target == null ? "" : target }, function () { that.sent = null; });
    };

    /** A card for one other Podracer: whom? By their plates, or from the list in the middle. */
    T.aim = function (option) {
        var that = this, tray = clear(this.q(".pr-tray"));
        this.aiming = option;
        tray.hidden = !option;
        tray.classList.toggle("pe-aim", !!option);
        this.root.classList.toggle("pe-aiming", !!option);
        this.drawField();
        if (!option) return;
        tray.appendChild(el("h2", null, option.label));
        if (option.detail) tray.appendChild(el("p", null, option.detail));
        var list = tray.appendChild(el("div", "pe-targets"));
        option.targets.map(function (t) { return { t: t, r: that.racer(t.seat), place: that.place(t.seat) }; }).sort(function (a, b) { return a.place - b.place || a.t.seat - b.t.seat; }).forEach(function (one) {
            var b = el("button", "pe-pick"), paint = that.paint(one.r);
            ["base", "edge", "mark", "ink"].forEach(function (k) { b.style.setProperty("--" + k, paint[k]); });
            b.appendChild(el("b", "pe-number", one.r.seat + 1));
            b.appendChild(el("span", "pe-name", one.r.who));
            b.appendChild(el("span", "pe-hint", one.t.hint || nth(one.place)));
            b.appendChild(el("b", "pr-total", number(one.r.total)));
            b.addEventListener("click", function (e) { e.stopPropagation(); that.choose(option, one.t.seat); });
            list.appendChild(b);
        });
        var back = el("button", "pr-btn", "Something else");
        back.addEventListener("click", function (e) { e.stopPropagation(); that.aim(null); });
        tray.appendChild(back);
        list.querySelector("button").focus({ preventScroll: true });
    };

    T.pressRow = function (seat) {
        var option = this.aiming;
        if (option && option.targets.some(function (t) { return t.seat === seat; })) { this.choose(option, seat); return; }
        this.showRacer(seat);
    };

    /** Somebody's Podracer and the race destinies on it. */
    T.showRacer = function (seat) {
        var that = this, r = this.racer(seat);
        this.openCard({ blueprintId: r.podracer.blueprintId, title: r.who + (r.who.indexOf(r.name) === 0 ? "" : " as " + r.name), short: r.bonusText }, []);
        var side = this.q(".pr-dialog-side"), row = el("div", "pe-destinies");
        r.destinies.forEach(function (c) {
            var chip = el("span", "pr-chip");
            chip.appendChild(that.face(c.blueprintId, false));
            chip.appendChild(el("b", null, number(c.value)));
            row.appendChild(chip);
        });
        if (r.destinies.length) side.insertBefore(row, side.lastChild);
    };

    T.drawTray = function (d, places) {
        if (!this.aiming || !d) { if (this.aiming) this.aim(null); this.q(".pr-tray").hidden = true; }
    };

    T.drawChoices = function () {
        this.pits();
        var v = this.view, box = this.q(".pr-actions"), me = v.racers[0], that = this;
        if (!v || v.finished || v.phase === "grid") { clear(box); this.choicesKey = null; if (this.aiming) this.aim(null); return; }
        var open = this.open(), key = [open && open.id, !!this.playing || this.queue.length > 0, v.phase, me.choice, me.target, this.sent, v.waiting].join();
        if (key === this.choicesKey) return;
        if (open && !this.aiming) { // the cards and buttons of the base page
            this.answered = null;
            this.choicesKey = null;
            Base.prototype.drawChoices.call(this);
            this.choicesKey = key;
            if (me.note) box.insertBefore(el("p", "pe-note", me.note), box.firstChild);
            box.appendChild(el("div", "pe-clock"));
            this.drawHand();
            return;
        }
        this.choicesKey = key;
        if (open) return;
        clear(box);
        this.drawTray(null);
        this.root.classList.remove("pr-asked");
        this.handKey = null;
        this.root.querySelectorAll(".pr-pit-play").forEach(function (b) { b.disabled = true; });
        this.root.querySelectorAll(".pr-can").forEach(function (b) { b.classList.remove("pr-can"); });
        if (!this.racing) {
            box.appendChild(el("p", "pr-prompt", this.record ? "" : "You watch this one. You are in the next race."));
            if (!this.record) box.appendChild(this.podButton("Your Podracer for it"));
            return;
        }
        if (v.phase !== "pits" || this.playing || this.queue.length) return;
        var o = me.choice == null || me.choice < 0 ? null : me.options[me.choice], waits = v.racers.filter(function (r) { return !r.ready && !r.asleep && !r.you; }).map(function (r) { return r.who; });
        box.appendChild(el("p", "pr-prompt", "You: " + (o ? o.label + (me.target != null ? " on " + this.racer(me.target).who : "") : "no pit stop") + "."));
        box.appendChild(el("p", "pe-waits", waits.length ? "Waiting for " + (waits.length > 2 ? waits.length + " others" : waits.join(" and ")) + "\u2026" : "Here we go\u2026"));
        if (waits.length && me.options.length) {
            var change = el("button", "pr-btn", "Think again");
            change.addEventListener("click", function () { that.rethink = v.decision.id; that.choicesKey = that.handKey = null; that.drawChoices(); that.drawHand(); });
            box.appendChild(change);
        }
        box.appendChild(el("div", "pe-clock"));
    };

    T.clock = function () {
        var node = this.q(".pr-actions .pe-clock"), left = this.closesAt && this.view && this.view.phase === "pits" ? (this.closesAt - Date.now()) / 1000 : null;
        if (!node) return;
        node.hidden = left == null || left > 20;
        node.style.setProperty("--left", Math.max(0, Math.min(1, (left || 0) / 20)));
        node.classList.toggle("pe-hurry", left != null && left < 6);
        var text = left != null && left < 10 ? Math.max(0, Math.ceil(left)) + "" : "";
        if (node.textContent !== text) { node.textContent = text; }
        var mine = this.open() && document.hidden;
        if (mine !== this.calling) { this.calling = mine; document.title = (mine ? "The pits are open! " : "") + "Podrace for " + this.view.racers.length + " - Star Wars CCG"; }
    };

    // ---- the grid
    T.drawGrid = function () {
        var that = this, v = this.view, box = this.q(".pe-grid"), host = v.host === v.viewer, mine = v.racers[0], key = [v.version, v.phase].join();
        box.hidden = v.phase !== "grid" || !!this.record;
        if (box.hidden) { clear(box); this.gridKey = null; return; }
        if (key === this.gridKey) return;
        this.gridKey = key;
        var focus = document.activeElement && box.contains(document.activeElement) ? document.activeElement.getAttribute("data-key") : null;
        clear(box);
        box.appendChild(el("h2", null, "The starting grid"));
        box.appendChild(this.pods(mine.racerId));
        var row = box.appendChild(el("div", "pe-host"));
        if (host) {
            var length = el("div", "pr-pace pe-length");
            length.setAttribute("role", "group");
            length.setAttribute("aria-label", "Race length");
            [[false, "Over 24"], [true, "Over 49"]].forEach(function (one) {
                var b = length.appendChild(el("button", null, one[1]));
                b.dataset.key = "long" + one[0];
                b.title = one[0] ? "The long race" : "Boonta Eve Podrace";
                b.setAttribute("aria-pressed", (v.target > 24) === one[0] ? "true" : "false");
                b.addEventListener("click", function () { that.send("long", { on: one[0] }); });
            });
            row.appendChild(length);
            var house = el("div", "pe-count"), less = house.appendChild(el("button", "pr-btn", "\u2212"));
            house.appendChild(el("span", null, v.seats.length + " Podracers"));
            var more = house.appendChild(el("button", "pr-btn", "+"));
            less.dataset.key = "less";
            more.dataset.key = "more";
            less.setAttribute("aria-label", "One racer of the house less");
            more.setAttribute("aria-label", "One racer of the house more");
            less.disabled = v.seats.length <= 2 || !v.seats.some(function (s) { return s.house; });
            more.disabled = v.seats.length >= 8;
            less.addEventListener("click", function () { that.send("house", { come: false }); });
            more.addEventListener("click", function () { that.send("house", { come: true }); });
            row.appendChild(house);
        } else
            row.appendChild(el("p", null, "Over " + v.target + " wins. " + v.seats.length + " Podracers line up."));
        var go = box.appendChild(el("div", "pe-go"));
        if (host) {
            var invite = el("button", "pr-btn", "Invite friends"), start = el("button", "pr-btn pr-btn-draw", "Start your engines");
            invite.dataset.key = "invite";
            start.dataset.key = "start";
            invite.addEventListener("click", function () { that.invite(); });
            start.addEventListener("click", function () { start.disabled = true; that.sound.play("tick"); that.send("start"); });
            go.appendChild(invite);
            go.appendChild(start);
        } else
            go.appendChild(el("p", "pr-prompt", v.host + " starts the race."));
        var again = focus && box.querySelector("[data-key='" + focus + "']");
        if (again) again.focus({ preventScroll: true });
    };

    var PODS = [["anakin", "Anakin", "Draws 2"], ["sebulba", "Sebulba", "+3 each"], ["teemto", "Teemto", "+2, redraws"], ["dud", "Dud Bolt", "+1, steady"], ["ben", "Ben", "+1, swaps"]];
    /** The five Podracers to choose from. */
    T.pods = function (mine, done) {
        var that = this, box = el("div", "pe-pods");
        box.setAttribute("role", "group");
        box.setAttribute("aria-label", "Your Podracer");
        PODS.forEach(function (p) {
            var b = box.appendChild(el("button", "pe-pod")), img = b.appendChild(el("img")), words = el("span");
            img.src = "images/podrace/pod-" + p[0] + ".webp";
            img.alt = "";
            words.appendChild(el("b", null, p[1]));
            words.appendChild(el("small", null, p[2]));
            b.appendChild(words);
            b.dataset.key = p[0];
            b.setAttribute("aria-pressed", p[0] === mine ? "true" : "false");
            b.addEventListener("click", function () { that.sound.play("tick"); that.send("racer", { id: p[0] }); if (done) done(p); });
        });
        return box;
    };
    T.podButton = function (label) {
        var that = this, b = el("button", "pr-btn", label);
        b.addEventListener("click", function (e) { e.stopPropagation(); that.choosePod(); });
        return b;
    };
    T.choosePod = function () {
        var that = this, me = this.view.racers[0];
        this.sheet("Your Podracer for the next race", [this.pods(this.view.waiting || me.next, function () { that.closeDialog(); })]);
    };

    /** A few things on a card in the middle of the page. */
    T.sheet = function (title, things) {
        var that = this, box = clear(this.q(".pr-dialog")), inner = el("div", "pr-dialog-in"), side = el("div", "pr-dialog-side pe-sheet"), close = el("button", "pr-btn", "Close");
        this.panel("", false);
        this.focusBack = document.activeElement;
        side.appendChild(el("h2", null, title));
        things.forEach(function (t) { side.appendChild(t); });
        close.addEventListener("click", function () { that.closeDialog(); });
        side.appendChild(close);
        inner.appendChild(side);
        box.appendChild(inner);
        box.setAttribute("aria-label", title);
        box.hidden = false;
        side.querySelector("button, input").focus({ preventScroll: true });
    };

    T.invite = function () {
        var url = window.location.origin + window.location.pathname + "?code=" + this.code, row = el("div", "pe-link"), input = el("input"), send = el("button", "pr-btn pr-btn-main", window.navigator.share ? "Send" : "Copy");
        input.readOnly = true;
        input.value = url;
        input.setAttribute("aria-label", "The link to this race");
        input.addEventListener("focus", function () { input.select(); });
        send.addEventListener("click", function () {
            if (window.navigator.share) window.navigator.share({ title: "Podrace", text: "There is a Podracer with your number on it:", url: url })["catch"](function () { });
            else if (window.navigator.clipboard) window.navigator.clipboard.writeText(url).then(function () { send.textContent = "Copied"; }, function () { input.focus(); });
            else input.focus();
        });
        row.appendChild(input);
        row.appendChild(send);
        this.sheet("Bring your friends", [el("p", null, "Up to eight can race. Whoever opens this link takes the place of a racer of the house" + (this.view.phase === "grid" ? "." : ", from the next race on.")), row]);
    };

    T.leave = function () {
        var that = this, v = this.view, go = el("button", "pr-btn pr-btn-main", "Leave");
        go.addEventListener("click", function () {
            go.disabled = true;
            that.left = true;
            clearTimeout(that.lookTimer);
            $.ajax({ type: "POST", url: that.url("leave"), complete: function () { that.up("You have left the race", v.finished || v.phase === "grid" ? "" : "The house takes your Podracer over the line.", true); } });
        });
        if (this.record) { window.location.href = "minigames.html"; return; }
        this.sheet("Leave the race?", [el("p", null, v.finished || v.phase === "grid" || !this.racing ? "The link lets you back in." : "The house takes your Podracer over the line.")].concat(go));
    };

    // ---- the podium
    T.showFinish = function () {
        var that = this, v = this.view, order = v.racers.slice().sort(function (a, b) { return a.place - b.place; }), won = order[0], box = this.q(".pr-finish");
        this.sound.mood("over");
        var key = [v.race, v.mayGo, v.host, v.coming.length, v.racers[0].next, v.waiting, v.nextTarget, order.map(function (r) { return r.gone; }).join()].join();
        if (this.finishKey === key) return;
        this.finishKey = key;
        if (!this.over) { this.scene.release(); this.scene.go(0.08); }
        this.over = true;
        this.root.classList.add("pr-ended");
        clear(box);
        box.style.setProperty("--win", this.paint(won).base);
        box.style.setProperty("--win-ink", this.paint(won).ink);
        box.appendChild(el("h2", null, won.you ? "You win the Podrace" : won.who + " wins the Podrace"));
        var line = [won.total - order[1].total <= 2 ? "A photo finish, in " : "In ", v.leg, " legs."].join("");
        if (v.racers[0].you && !won.you) line += " You come in " + nth(v.racers[0].place) + (v.racers[0].place === order.length && order.length > 2 ? ". Somebody has to." : ".");
        box.appendChild(el("p", "pr-finish-line", line));
        var word = this.lastWord && v.racers.some(function (r) { return r.seat === that.lastWord.r.seat && r.who === that.lastWord.r.who; }) ? this.lastWord : null;
        if (word) {
            var quote = box.appendChild(el("p", "pe-quote"));
            quote.appendChild(this.badge(word.r));
            quote.appendChild(el("span", null, "\u201c" + word.says.say + "\u201d"));
            if (word.says.means) quote.appendChild(el("i", null, word.says.means));
        }
        var podium = box.appendChild(el("div", "pe-podium"));
        [1, 0, 2].forEach(function (k) {
            var r = order[k];
            if (!r) return;
            var step = podium.appendChild(el("div", "pe-step pe-step-" + (k + 1))), img = step.appendChild(el("img")), block = el("div", "pe-block");
            if (r.sprite) PodraceScene.coat(img, r.racerId, that.coat(r));
            img.src = r.sprite || r.pod;
            img.alt = "";
            ["base", "edge", "mark", "ink"].forEach(function (c) { step.style.setProperty("--" + c, that.paint(r)[c]); });
            step.appendChild(el("span", "pe-name", r.who));
            block.appendChild(el("b", null, k + 1));
            block.appendChild(el("span", "pr-total", number(r.total)));
            step.appendChild(block);
        });
        var rest = box.appendChild(el("ol", "pe-rest"));
        rest.start = 4;
        order.slice(3).forEach(function (r) {
            var li = rest.appendChild(el("li"));
            li.appendChild(el("span", "pe-rank", r.place));
            li.appendChild(that.badge(r));
            li.appendChild(el("span", "pe-name", r.who));
            li.appendChild(el("b", null, number(r.total)));
        });
        if (this.record) { box.hidden = false; return; }
        if (v.coming.length) box.appendChild(el("p", "pr-finish-line", v.coming.map(function (c) { return c.name; }).join(", ") + (v.coming.length > 1 ? " are" : " is") + " in the next race."));
        var links = box.appendChild(el("div", "pr-finish-links"));
        if (v.mayGo) {
            var again = el("button", "pr-btn pr-btn-draw", "Race again");
            again.addEventListener("click", function () { again.disabled = true; that.send("again"); });
            links.appendChild(again);
        } else
            box.insertBefore(el("p", "pr-prompt", v.host + " starts the next race."), links);
        links.appendChild(this.podButton("Change Podracer"));
        if (v.host === v.viewer) {
            var length = el("button", "pr-btn", v.nextTarget > 24 ? "Next race: over 49" : "Next race: over 24");
            length.title = "The length of the next race";
            length.addEventListener("click", function () { that.send("long", { on: v.nextTarget <= 24 }); });
            links.appendChild(length);
        }
        var out = el("button", "pr-btn", "Leave");
        out.addEventListener("click", function () { that.leave(); });
        links.appendChild(out);
        var was = box.hidden;
        box.hidden = false;
        this.q(".pr-help").hidden = true;
        if (was && v.mayGo) links.firstChild.focus({ preventScroll: true });
    };

    // ---- a replay
    /** Each frame has what is new in it (CrowdRecords.replay); put together they are views as a race sends them. */
    PodraceEight.frames = function (replay) {
        var view = {}, seats = {};
        return replay.frames.map(function (frame) {
            view = $.extend({}, view, { events: [] }, frame.set);
            seats = $.extend({}, seats);
            Object.keys(frame.seats).forEach(function (n) { if (frame.seats[n]) seats[n] = frame.seats[n]; else delete seats[n]; });
            view.seats = Object.keys(seats).map(function (n) { return seats[n]; });
            view.at = frame.at;
            return view;
        });
    };
    T.watch = function (id, name) {
        var that = this;
        $.ajax({
            url: GEMP_SERVER + "/raceTable/replay/" + encodeURIComponent(id), data: name ? { view: name } : {}, dataType: "json", timeout: 30000,
            success: function (replay) {
                var first = !that.record;
                that.record = replay;
                that.list = PodraceEight.frames(replay);
                that.now = that.now || 0;
                that.rolling = that.rolling == null ? true : that.rolling;
                that.show(that.now);
                if (first) that.replayBar(id);
                that.roll();
            },
            error: function () { that.up("This replay is not here", "The link may be wrong, or the race is still on."); }
        });
    };
    /** Puts this moment on the screen at once. */
    T.show = function (at) {
        this.now = at;
        this.race = null;
        this.q(".pr-finish").hidden = true;
        this.finishKey = null;
        this.root.classList.remove("pr-finishing", "pr-photo", "pr-ended");
        this.take($.extend({}, this.list[at], { events: [], version: at }));
        this.shown = this.shownOf(this.view);
        this.skip();
    };
    T.roll = function () {
        var that = this, next = this.list[this.now + 1];
        clearTimeout(this.rollTimer);
        this.playButton.textContent = this.rolling && next ? "Pause" : next ? "Play" : "Play again";
        if (!next || !this.rolling) return;
        this.rollTimer = setTimeout(function () {
            if (!that.playing && !that.queue.length) {
                that.now++;
                that.take($.extend({}, next, { version: that.now }));
            }
            that.roll();
        }, this.playing || this.queue.length ? 200 : Math.max(150, Math.min(this.view.phase === "grid" ? 400 : 1800, next.at - this.list[this.now].at)));
    };
    T.replayBar = function (id) {
        var that = this, bar = el("div", "pe-replay"), select = el("select"), leg = function (step) {
            var want = that.list[that.now].leg + step, to = step < 0 ? 0 : that.list.length - 1;
            for (var i = 0; i < that.list.length; i++) if (that.list[i].leg === want) { to = i; break; }
            that.show(to);
            that.roll();
        };
        var button = function (text, label, f) { var b = el("button", "pr-btn", text); b.setAttribute("aria-label", label); b.addEventListener("click", function (e) { e.stopPropagation(); f(); }); bar.appendChild(b); return b; };
        button("\u2039 Leg", "The leg before", function () { leg(-1); });
        this.playButton = button("Pause", "Play or pause", function () {
            if (that.now === that.list.length - 1) { that.rolling = true; that.show(0); } else that.rolling = !that.rolling;
            that.roll();
        });
        button("Leg \u203a", "The next leg", function () { leg(1); });
        select.setAttribute("aria-label", "Whose view");
        [""].concat(this.record.views).forEach(function (name) { var o = el("option", null, name || "Spectator"); o.value = name; select.appendChild(o); });
        select.value = this.record.view === "~public" ? "" : this.record.view;
        select.addEventListener("change", function () { that.first = null; that.watch(id, select.value); });
        bar.appendChild(select);
        this.root.classList.add("pe-replaying");
        this.root.appendChild(bar);
    };

    return PodraceEight;
})();

$(document).ready(function () {
    window.podracePage = new PodraceEight();
    window.podracePage.start();
});
