/*
 * A sabacc table for up to eight (#91). The server keeps the table (FullTable.java) and says what this person may see of
 * it; this page asks every second or so, draws it, and sends what the person does. Who opens the link without a seat
 * stands at the door first: with an account they sit down, without one they make one and come straight back.
 */
var SabaccFull = {
    EVERY: 1100,
    ROOMS: { "rkik": "bg-dune-ds.png", "doallyn": "bg-palace-ls.png", "hollis": "bg-trooper-ls.png", "lando-light": "bg-cloud-ls.png" },

    start: function () {
        var that = this;
        this.code = (getUrlParam("code") || "").toUpperCase();
        this.door = $(".sf-door");
        this.root = document.getElementById("sabaccFull");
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
        $.ajax({
            url: this.url(), cache: false, dataType: "json", timeout: 15000,
            success: function (view) {
                that.take(view);
                that.again();
            },
            error: function (xhr) {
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
        $(this.root).find(".sf-actions button").prop("disabled", true);
        $.ajax({
            type: "POST", url: this.url(what), data: data || {}, dataType: "json", timeout: 15000,
            success: function (view) {
                if (view && view.error)
                    that.error(view.error);
                else if (view && view.seats)
                    that.take(view, true);
                that.again();
            },
            error: function () { that.actionsKey = null; that.again(300); }
        });
    },

    take: function (view, answer) {
        if (!view.seats) {
            if (this.sat)
                this.up("You were away too long, and your seat is free again.", true);
            else
                this.atTheDoor(view);
            return;
        }
        if (!this.sat)
            this.sitDown(view);
        this.view = view;
        this.askedAt = Date.now();
        if (answer || view.version !== this.version) {
            this.version = view.version;
            this.draw();
        }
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
        $("body").removeClass("sf-at-table");
        this.root.hidden = true;
        this.head("This table is gone", "Everybody has left.");
        this.door.append("<a class='mg-btn fr-big' href='friend.html'>Open a new table</a>").append("<p class='fr-more'><a href='minigames.html'>More minigames</a></p>");
    },

    /** Out of the table, with a way back in. */
    up: function (text, back) {
        var that = this;
        this.left = true;
        clearTimeout(this.timer);
        $("body").removeClass("sf-at-table");
        this.root.hidden = true;
        this.head(text, "");
        if (back)
            this.door.append($("<button type='button' class='mg-btn fr-big'>Sit down again</button>").on("click", function () { window.location.href = "sabacc-full.html?code=" + that.code; }));
        this.door.append("<p class='fr-more'><a href='minigames.html'>More minigames</a></p>");
    },

    // ---- at the table
    sitDown: function (view) {
        var that = this;
        this.sat = true;
        this.me = view.seats.filter(function (s) { return s.seat === view.me; })[0].name;
        $("body").addClass("sf-at-table");
        this.root.hidden = false;
        document.title = view.name + " - Star Wars CCG";
        this.q("h1").textContent = view.name;
        this.q(".sf-room").style.backgroundImage = "url('images/sabacc/" + (this.ROOMS[view.house] || "bg-dune-ds.png") + "')";
        this.q(".sf-wild").textContent = view.wild + ".";
        this.q(".sf-clone").textContent = view.clone + ".";
        this.q(".sf-perk").textContent = view.perk + ".";
        $(".sf-tool-invite").on("click", function () { that.invite(); });
        $(".sf-tool-chat").on("click", function () { that.panel("chat"); });
        $(".sf-tool-rules").on("click", function () { that.panel("rules"); });
        $(".sf-tool-leave").on("click", function () { that.leave(); });
        $(".sf-close").on("click", function () { that.panel(null); });
        $(".sf-sheet").on("click", function (e) { if (e.target === this) that.sheet(null); });
        $(document).on("keydown", function (e) { if (e.key === "Escape") { that.sheet(null); that.panel(null); } });
        setInterval(function () { that.clock(); }, 500);
        this.chatBox = new ChatBoxUI("Sabacc " + this.code, $("#chatBox"), GEMP_SERVER, false, null, false, false, [], false);
        this.chatBox.chatUpdateInterval = 3000;
        this.chatBox.beginGameChat();
        $("#chatBox .chatTalk").attr({ "aria-label": "Write in the chat", placeholder: "Write in the chat" });
        var me = this.me;
        ForTwo.chat(this.root, "sf", function (line) { return /^System:/.test(line) || line.indexOf(me + ":") === 0 || !/^[^:]{1,40}: ./.test(line) ? null : line; }, function () { that.panel("chat", true); }, "");
    },

    panel: function (name, keep) {
        var that = this;
        ["chat", "rules"].forEach(function (n) {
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
        if (view.phase === "waiting")
            return "Waiting for somebody to play with.";
        if (view.phase === "bet")
            return (view.result ? view.result + " " : "") + (mine ? "You name the next bet." : turn ? turn.name + " names the next bet." : "");
        return mine ? "Another card?" : turn ? turn.name + " is thinking\u2026" : "";
    },

    note: function (s, view) {
        if (s.shown) {
            var change = s.shown.change;
            return (s.shown.perfect ? "Perfect! " : s.shown.total + ": ") + (change > 0 ? "+" + change : change < 0 ? "\u2212" + -change : "0");
        }
        if (s.leaving) return "Leaving";
        if (!s.in) return s.points ? "Next hand" : "Out of points";
        return s.passed ? "Passes" : view.turn === s.seat ? "Thinking\u2026" : "";
    },

    draw: function () {
        var that = this, view = this.view, box = $(this.q(".sf-others")).empty(), mine = this.mine();
        var fresh = view.hand + view.phase !== this.stage; // dealt or turned over just now
        this.stage = view.hand + view.phase;
        this.q(".sf-hand-no").textContent = view.hand ? "Hand " + view.hand : "";
        this.others(view).forEach(function (s, i) { box.append(that.seat(s, view, fresh, i)); });
        if (view.seats.length < 8 || view.seats.some(function (s) { return s.house; }))
            box.append($("<button type='button' class='sf-seat sf-empty'>+ Invite</button>").on("click", function () { that.invite(); }));
        var pot = view.seats.reduce(function (sum, s) { return sum + s.stake; }, 0);
        this.q(".sf-pot").textContent = pot ? "On the table: " + pot : "";
        this.q(".sf-status").textContent = this.status(view);
        $(this.q(".sf-mine")).empty().append(document.createTextNode("You have ")).append($("<b></b>").text(mine.points)).append(document.createTextNode(mine.points === 1 ? " point" : " points" + (mine.stake ? ", " + mine.stake + " on the table" : "")));
        this.drawMyCards(mine, fresh);
        this.drawActions(mine);
    },

    /** The house's gamblers go by one name, so that it fits: Doallyn, Lando. */
    short: function (s) { return s.house ? s.name.replace(/^(Sergeant|Trooper) /, "").split(" ")[0] : s.name; },

    seat: function (s, view, fresh, i) {
        var box = $("<div class='sf-seat'></div>").toggleClass("sf-house", s.house).toggleClass("sf-turn", view.turn === s.seat).toggleClass("sf-out", !s.in && !s.shown && view.phase !== "waiting" && view.hand > 0)
            .toggleClass("sf-won", !!(s.shown && s.shown.won)).toggleClass("sf-lost", !!(s.shown && s.shown.change < 0));
        box.append($("<div class='sf-who'></div>").append($("<img alt=''>").attr("src", s.portrait || "")).append($("<div></div>").append($("<b></b>").text(this.short(s)).attr("title", s.name)).append($("<span></span>").text(s.points + (s.stake ? " (" + s.stake + " in)" : "")))));
        var cards = $("<div class='sf-small'></div>"), n = s.shown ? s.shown.cards.length : s.count, that = this;
        cards[0].style.setProperty("--n", Math.max(n, 2));
        if (s.shown)
            s.shown.cards.forEach(function (c) { cards.append(that.card(c, fresh ? "sf-flip" : "", i * 90)); });
        else
            for (var k = 0; k < s.count; k++) cards.append(that.card(null, fresh || k >= (that.counts || {})[s.seat] ? "sf-deal" : "", fresh ? (i + k * 7) * 40 : 0));
        (this.counts = this.counts || {})[s.seat] = s.count;
        box.append(cards).append($("<div class='sf-note'></div>").text(this.note(s, view)));
        if (s.says)
            box.append($("<div class='sf-says'></div>").text(s.says.say).append(s.says.means ? $("<i></i>").text("(" + s.says.means + ")") : ""));
        return box;
    },

    /** A card as it counts, or the back of one. */
    card: function (c, motion, wait) {
        var that = this, node = $(c ? "<button type='button' class='sf-card'></button>" : "<div class='sf-card'></div>").addClass(motion).css("animation-delay", (wait || 0) + "ms"), img = $("<img alt='' draggable='false'>");
        img.on("load", function () { node.toggleClass("sf-sideways", this.naturalWidth > this.naturalHeight); });
        Card.setFaceSrc(img[0], Card.getImageUrl(c ? c.blueprintId : "-1_1"));
        node.append(img);
        if (c)
            node.attr("aria-label", c.title + ", counts " + c.value).append($("<b></b>").addClass(c.kind === "wild" ? "sf-wild" : c.kind === "clone" ? "sf-clone" : "").text(c.value)).on("click", function () {
                that.sheet($("<img class='sf-sheet-card'>").attr({ src: Card.resUrl(Card.getImageUrl(c.blueprintId)), alt: c.title }).on("click", function () { that.sheet(null); }));
            });
        return node;
    },

    drawMyCards: function (mine, fresh) {
        var that = this, hand = mine.cards || (mine.shown || {}).cards || [], total = mine.cards ? mine.total : (mine.shown || {}).total, box = $(this.q(".sf-cards")).empty(), had = fresh ? 0 : this.had || 0;
        box[0].style.setProperty("--n", Math.max(hand.length, 1));
        hand.forEach(function (c, i) { box.append(that.card(c, mine.cards && i >= had ? "sf-deal" : "", fresh ? i * 200 : 0)); });
        this.had = mine.cards ? hand.length : 0;
        if (hand.length)
            box.append($("<div class='sf-total'></div>").text(total).toggleClass("sf-over", total > 11).toggleClass("sf-eleven", total === 11).attr("aria-label", "Your total: " + total));
        $(this.q(".sf-me")).toggleClass("sf-won", !!(mine.shown && mine.shown.won));
        if (mine.shown && !mine.cards)
            $(this.q(".sf-mine")).append(document.createTextNode(mine.shown.change > 0 ? ". You won " + mine.shown.change + "." : mine.shown.change < 0 ? ". You lost " + -mine.shown.change + "." : "."));
    },

    drawActions: function (mine) {
        var that = this, view = this.view, box = $(this.q(".sf-actions")), key = [view.phase, view.hand, view.turn, mine.points === 0, (mine.cards || []).length, view.most].join();
        if (key === this.actionsKey)
            return;
        this.actionsKey = key;
        box.empty();
        if (!mine.points && !mine.in) {
            box.append($("<button type='button' class='sf-btn sf-main'>Back in with 100 points</button>").on("click", function () { that.send("buyBack"); }));
            return;
        }
        if (view.phase === "waiting") {
            box.append($("<button type='button' class='sf-btn sf-main'>Invite friends</button>").on("click", function () { that.invite(); }));
            return;
        }
        if (view.turn !== view.me)
            return;
        if (view.phase === "draw") {
            box.append($("<button type='button' class='sf-btn'>Pass</button>").on("click", function () { that.send("draw", { another: false }); }))
                .append($("<button type='button' class='sf-btn sf-main'>Draw a card</button>").on("click", function () { that.send("draw", { another: true }); }));
            return;
        }
        var amount = Math.min(view.most, LastBet.get("sabaccFull", 1, view.most, 5)), bet = $("<button type='button' class='sf-btn sf-main'></button>"), chips = [];
        var show = function () { bet.text("Bet " + amount); chips.forEach(function (c) { c.attr("aria-pressed", c.data("amount") === amount ? "true" : "false"); }); };
        this.bets(view.most).forEach(function (n) {
            chips.push($("<button type='button' class='sf-chip'></button>").text(n).data("amount", n).on("click", function () { amount = n; show(); }));
        });
        bet.on("click", function () { LastBet.set("sabaccFull", amount); that.send("bet", { amount: amount }); });
        box.append(chips).append(bet);
        show();
    },

    /** The bets to choose from: round numbers, and everything one may bet. */
    bets: function (most) {
        var bets = [1, 5, 10, 25, 50].filter(function (n) { return n < most; });
        return bets.slice(-4).concat(most);
    },

    clock: function () {
        var view = this.view, left = view && view.seconds != null ? Math.ceil(view.seconds - (Date.now() - this.askedAt) / 1000) : null, mine = view && view.turn === view.me;
        this.q(".sf-clock").textContent = left != null && left <= 15 && left >= 0 ? (mine ? "Your turn: " : "") + left + (left === 1 ? " second" : " seconds") : "";
        var title = (view ? view.name : "Sabacc") + " - Star Wars CCG";
        document.title = mine && document.hidden ? "Your turn! " + title : title;
    }
};

if (typeof $ !== "undefined" && typeof document !== "undefined")
    $(function () { SabaccFull.start(); });

if (typeof module !== "undefined")
    module.exports = SabaccFull;
