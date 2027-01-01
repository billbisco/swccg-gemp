/*
 * Sabacc with a friend (swccg-guild/work#1989). Without a code this page opens a table and gives the link to send; while
 * nobody has sat down yet, the host can play the house at the same table. With a code it says who waits, and sits you
 * down. Playing with people needs an account: a visitor makes one and comes straight back here.
 */
var Friend = {
    /** The four kinds of sabacc, each by the house whose table it is. */
    TABLES: [
        { id: "rkik", name: "Dune Sea", image: "images/sabacc/rkik.png" },
        { id: "doallyn", name: "Jabba's Palace", image: "images/sabacc/doallyn.png" },
        { id: "hollis", name: "Trooper", image: "images/sabacc/hollis.png" },
        { id: "lando-light", name: "Cloud City", image: "images/sabacc/lando-light.png" }
    ],
    EVERY: 3000,

    /** The link to send: this page with the code, whatever the address looked like before. */
    link: function (place, code) {
        return place.origin + place.pathname + "?code=" + encodeURIComponent(code);
    },

    start: function () {
        this.box = $(".fr");
        this.code = getUrlParam("code");
        var that = this;
        Visitor.visit(function (who) {
            that.who = who || {};
            if (that.code)
                that.look();
            else if (that.who.loggedIn)
                that.choose();
            else
                that.needAccount("Play sabacc with a friend", "You send a link, your friend sits down, and the two of you play and talk. It takes a free account, so your friend knows who is at the table.", "friend.html");
        });
    },

    head: function (title, lead) {
        this.box.empty().removeClass("fr-playing").append($("<h1></h1>").text(title));
        if (lead)
            this.box.append($("<p class='fr-lead'></p>").text(lead));
    },

    needAccount: function (title, lead, page, face) {
        this.head(title, lead);
        if (face)
            this.box.find("h1").before($("<img class='fr-face' alt=''>").attr("src", face));
        var login = GEMP_SERVER + "/oidc/start?return=" + encodeURIComponent(window.location.pathname + window.location.search);
        this.box.append($("<a class='mg-btn fr-big'>Create free account</a>").attr("href", Visitor.accountUrl()).on("click", function () { Visitor.comeBackTo(page); }))
            .append($("<p class='fr-more'></p>").append($("<a>I have an account</a>").attr("href", login)));
    },

    // ---- the host
    choose: function () {
        var that = this, tables = $("<fieldset class='fr-tables'><legend class='visitor-hidden'>Table</legend></fieldset>");
        this.head("Play sabacc with a friend", "Pick a table. You get a link to send.");
        $.each(this.TABLES, function (i, table) {
            tables.append($("<label class='fr-table'></label>").append($("<input type='radio' name='table'>").val(table.id).prop("checked", i === 0))
                .append($("<span></span>").append($("<img alt=''>").attr("src", table.image)).append($("<b></b>").text(table.name))));
        });
        this.box.append(tables).append("<label class='fr-open'><input type='checkbox'> Anybody may sit down, not just my friend</label>")
            .append($("<button type='button' class='mg-btn fr-big'>Get my link</button>").on("click", function () {
                var button = $(this).prop("disabled", true);
                $.ajax({
                    type: "POST", url: GEMP_SERVER + "/friend/open", dataType: "json", timeout: 20000,
                    data: { table: tables.find("input:checked").val(), open: that.box.find(".fr-open input").prop("checked") ? "true" : "false" },
                    success: function (body) {
                        that.code = body.code;
                        window.history.replaceState(null, "", "?code=" + encodeURIComponent(body.code));
                        that.look();
                    },
                    error: function () {
                        button.prop("disabled", false);
                        that.error("The table could not be opened. Try again in a moment.");
                    }
                });
            })).append("<p class='fr-error' role='alert'></p>");
    },

    error: function (text) {
        this.box.find(".fr-error").text(text || "");
    },

    /** Asks about the seat, and again every few seconds. */
    look: function () {
        var that = this;
        clearTimeout(this.timer);
        $.ajax({
            url: GEMP_SERVER + "/friend/" + encodeURIComponent(this.code), cache: false, dataType: "json", timeout: 20000,
            success: function (seat) {
                that.seat = seat;
                if (that.draw(seat))
                    that.timer = setTimeout(function () { that.look(); }, that.EVERY);
            },
            error: function (xhr) {
                if (xhr && xhr.status === 404) {
                    that.stopWaitingGame();
                    that.head("This table is gone", "The one who opened it has left.");
                    that.box.append("<a class='mg-btn fr-big' href='minigames.html'>More minigames</a>");
                } else
                    that.timer = setTimeout(function () { that.look(); }, 5000);
            }
        });
    },

    /** Shows where the seat stands; true while there is something to wait for. */
    draw: function (seat) {
        if (seat.gameId && !seat.over) {
            if (seat.mine && this.waitingGame)
                this.friendIsHere(seat);
            else
                this.goTo(seat);
            return false;
        }
        if (seat.taken) {
            this.head("This table is over", seat.gameId ? "You have played this one." : "Somebody else sat down.");
            this.box.append("<a class='mg-btn fr-big' href='friend.html'>Open a new table</a>");
            return false;
        }
        var look = (seat.mine ? "host" : seat.me ? "guest" : "visitor") + seat.hostThere;
        if (look !== this.shown) {
            this.shown = look;
            if (seat.mine)
                this.drawHost(seat);
            else if (!seat.me)
                this.needAccount(seat.host + " is waiting for you", "A " + seat.name + " table, 100 points each, and the chat is open. It takes a free account, so " + seat.host + " knows who sits down. Then you land right here.",
                    "friend.html?code=" + seat.code, seat.portrait);
            else
                this.drawGuest(seat);
        }
        return true;
    },

    goTo: function (seat) {
        window.location.replace("sabacc.html?gameId=" + encodeURIComponent(seat.gameId));
    },

    drawGuest: function (seat) {
        var that = this;
        this.head(seat.hostThere ? seat.host + " is waiting for you" : seat.host + " has stepped away",
            seat.hostThere ? "A " + seat.name + " table, 100 points each. You take turns betting, and the chat is open." : "You can sit down as soon as " + seat.host + " is back. This page keeps looking.");
        this.box.find("h1").before($("<img class='fr-face' alt=''>").attr("src", seat.portrait));
        if (seat.hostThere)
            this.box.append($("<button type='button' class='mg-btn fr-big'>Sit down</button>").on("click", function () {
                var button = $(this).prop("disabled", true);
                $.ajax({
                    type: "POST", url: GEMP_SERVER + "/friend/" + encodeURIComponent(seat.code) + "/join", dataType: "json", timeout: 30000,
                    success: function (body) {
                        if (body.gameId)
                            that.goTo(body);
                        else {
                            button.prop("disabled", false);
                            that.error(body.error);
                        }
                    },
                    error: function () {
                        button.prop("disabled", false);
                        that.error("That did not work. Try again in a moment.");
                    }
                });
            })).append("<p class='fr-error' role='alert'></p>");
    },

    linkRow: function (seat) {
        var url = this.link(window.location, seat.code), row = $("<div class='fr-link'></div>"), that = this;
        row.append($("<input type='text' readonly aria-label='Your link'>").val(url).on("focus", function () { this.select(); }));
        row.append($("<button type='button' class='mg-btn'></button>").text(window.navigator.share ? "Send" : "Copy").on("click", function () {
            var button = $(this), copied = function () { button.text("Copied"); };
            if (window.navigator.share)
                window.navigator.share({ title: "Sabacc", text: "Sit down at my sabacc table:", url: url })["catch"](function () {});
            else if (window.navigator.clipboard)
                window.navigator.clipboard.writeText(url).then(copied, function () { that.box.find(".fr-link input").trigger("focus"); });
            else
                that.box.find(".fr-link input").trigger("focus");
        }));
        return row;
    },

    drawHost: function (seat) {
        var that = this;
        this.head("Send this link", "Whoever opens it takes the other seat at your " + seat.name + " table.");
        this.box.append(this.linkRow(seat))
            .append($("<p class='fr-note'></p>").text(seat.open ? "Your table is on the minigames page too. Keep this page open." : "Keep this page open. It tells you when your friend is here."))
            .append($("<button type='button' class='mg-btn mg-second fr-big'>Play the house while you wait</button>").on("click", function () { that.playTheHouse(seat); }))
            .append($("<p class='fr-more'></p>").append($("<button type='button'>Close this table</button>").on("click", function () {
                $.ajax({ type: "POST", url: GEMP_SERVER + "/friend/" + encodeURIComponent(seat.code) + "/close", complete: function () { window.location.href = "minigames.html"; } });
            }))).append("<p class='fr-error' role='alert'></p>");
    },

    /** The same table against the house, in this page, so that the seat keeps waiting. */
    playTheHouse: function (seat) {
        var that = this;
        $.ajax({
            type: "POST", url: GEMP_SERVER + "/sabacc/table", dataType: "json", timeout: 30000,
            data: { dealer: seat.table, deckChoice: "sabacc", stakes: "fun", isPrivate: "true" },
            success: function (body) {
                if (!body.gameId) {
                    that.error(body.error);
                    return;
                }
                that.waitingGame = body.gameId;
                that.box.empty().addClass("fr-playing").append(that.linkRow(seat).prepend("<span class='fr-status'>Nobody has sat down yet. Your link:</span>"));
                $(".fr-wait").prop("hidden", false).empty().append($("<iframe title='Sabacc against the house'></iframe>").attr("src", "sabacc.html?gameId=" + encodeURIComponent(body.gameId)));
            },
            error: function () { that.error("The house could not deal. Try again in a moment."); }
        });
    },

    stopWaitingGame: function () {
        if (this.waitingGame)
            $.ajax({ type: "POST", url: GEMP_SERVER + "/game/" + encodeURIComponent(this.waitingGame) + "/concede", data: { ok: 1 } });
        this.waitingGame = null;
        $(".fr-wait").prop("hidden", true).empty();
    },

    /** The friend sat down in the middle of a hand against the house: finish the thought, then over to the friend. */
    friendIsHere: function (seat) {
        var that = this, left = 20, go = function () {
            clearInterval(tick);
            that.stopWaitingGame();
            that.goTo(seat);
        };
        var button = $("<button type='button' class='mg-btn'></button>").on("click", go);
        var say = function () { button.text("Go to your table (" + left + ")"); };
        this.box.empty().addClass("fr-playing").append($("<div class='fr-here' role='alert'></div>").append($("<b></b>").text(seat.guest + " is here.")).append(button));
        say();
        var tick = setInterval(function () {
            left--;
            say();
            if (left <= 0)
                go();
        }, 1000);
    }
};

if (typeof $ !== "undefined" && typeof document !== "undefined")
    $(function () { Friend.start(); });

if (typeof module !== "undefined")
    module.exports = Friend;
