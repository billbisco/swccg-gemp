// The staged showdown at a sabacc table (ticket 1802): the dealer had one card, and then he has another.
// When a finished hand's lastResult carries `swap` {index, from, to, totalBefore, totalAfter, tell}, the table first
// shows the hands as they truly were ("10 against 10"), then the tell, then that one card turning into the other, and
// only then the result, the money, the chat lines and the script's next scene. Called rightly, it plays backwards.
// Loaded right after sabaccTable.js. Until the staging ends the page draws a view made here (stagedView), so nothing
// on the table, in the chat or in a scene can give the swap away; this.showdownBusy says that it is on.
var SabaccShowdown = (function () {
    function copy(o, more) {
        var out = {}, k;
        for (k in o) if (o.hasOwnProperty(k)) out[k] = o[k];
        for (k in more || {}) if (more.hasOwnProperty(k)) out[k] = more[k];
        return out;
    }

    /** The punter called the cheat and was right: the swapped card goes back. */
    function caught(result) {
        return !!result.swap && !result.callPending && result.winner === "punter";
    }

    /** What to play for a view: "swap", "back" or null. seen(hand, what) says what this window already showed of a hand. */
    function toPlay(view, seen) {
        var r = view && view.lastResult;
        if (!r || !r.swap || (view.handInProgress && r.hand !== view.hand))
            return null;
        if (caught(r))
            return seen(r.hand, "back") ? null : "back";
        // A result already on the table can't be taken back to the hands before it
        return seen(r.hand, "swap") || seen(r.hand, "result") ? null : "swap";
    }

    function withCard(result, card, total) {
        var cards = (result.dealerCards || []).slice();
        cards[result.swap.index] = card;
        return copy(result, { dealerCards: cards, dealerTotal: total });
    }

    /** The view as it stays: a cheat who was caught holds his own card again. */
    function settled(view) {
        var r = view && view.lastResult;
        return r && caught(r) ? copy(view, { lastResult: withCard(r, r.swap.from, r.swap.totalBefore) }) : view;
    }

    /** The view to draw while the staging runs: the cards before the swap (or before the turn back), and no outcome. */
    function stagedView(view, what, before) {
        var r = view.lastResult, back = what === "back";
        var dressed = !!(before && before.prologue);
        // Only a view of this same hand knows the money before it
        if (before && before.hand !== r.hand)
            before = null;
        var shown = withCard(r, back ? r.swap.to : r.swap.from, back ? r.swap.totalAfter : r.swap.totalBefore);
        shown = copy(shown, { swap: null, winner: "draw", change: 0, callPending: false, perfect: false, staged: what });
        var held = {
            hand: r.hand, handInProgress: false, phase: "showdown", finished: false, decision: null, says: [], lastResult: shown,
            dealerHand: { count: 0, revealed: false }, punterHand: { count: 0, revealed: false },
            balance: before ? before.balance : view.balance - (r.change || 0),
            campaign: view.campaign && before && before.campaign || view.campaign
        };
        if (view.prologue) {
            held.prologue = copy(view.prologue, { coach: null, step: null, refused: null, sceneBefore: null, sceneAfter: null,
                debt: before && before.prologue && before.prologue.debt || null, putDown: null, lent: null });
            // Already for the next hand, perhaps: the room and the dealer's face stay as they are
            if (dressed)
                held.prologue.portrait = held.prologue.background = held.prologue.music = null;
        }
        return copy(view, held);
    }

    /** What the centre says while the staging runs. */
    function headline(result) {
        if (result.staged === "back")
            return { title: "Caught!", line: "" };
        var dealer = Math.round(result.dealerTotal), punter = Math.round(result.punterTotal);
        return { title: dealer + " against " + punter, line: dealer === punter ? "A tie" : "" };
    }

    return { caught: caught, toPlay: toPlay, settled: settled, stagedView: stagedView, headline: headline };
})();

if (typeof module !== "undefined" && module.exports)
    module.exports = SabaccShowdown;

(function () {
    if (typeof SabaccTablePage === "undefined")
        return;
    var P = SabaccTablePage.prototype;
    // Each hold: how long, and the least a click leaves of it
    var REVEAL = [2900, 1500], TELL = [1900, 900], CHANGED = [1900, 1200], CAUGHT = [1100, 600];
    var HALF_TURN = 230;

    function still() {
        return !!(window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches);
    }

    P.seenShowdown = function (hand, what) {
        var key = "sabaccShowdown:" + this.gameId + "/" + hand + "/" + what;
        try { return !!(this.showdowns || {})[key] || window.sessionStorage.getItem(key) === "1"; } catch (e) { return !!(this.showdowns || {})[key]; }
    };
    P.markShowdown = function (hand, what) {
        var key = "sabaccShowdown:" + this.gameId + "/" + hand + "/" + what;
        this.showdowns = this.showdowns || {};
        this.showdowns[key] = true;
        try { window.sessionStorage.setItem(key, "1"); } catch (e) { /* storage off: this window remembers */ }
    };

    var showView = P.showView;
    P.showView = function (view) {
        var that = this;
        if (this.showdownBusy) {
            this.showdownView = view; // drawn when the staging is over
            return;
        }
        var what = SabaccShowdown.toPlay(view, function (hand, w) { return that.seenShowdown(hand, w); });
        if (what) {
            this.playShowdown(view, what);
            return;
        }
        var r = view && view.lastResult;
        if (r && !r.swap)
            this.markShowdown(r.hand, "result");
        showView.call(this, SabaccShowdown.settled(view));
    };

    var flushLines = P.flushLines;
    P.flushLines = function () {
        if (!this.showdownBusy)
            flushLines.apply(this, arguments);
    };

    P.playShowdown = function (view, what) {
        var that = this;
        var swap = view.lastResult.swap, back = what === "back";
        var from = back ? swap.to : swap.from, to = back ? swap.from : swap.to;
        this.showdownBusy = true;
        this.showdownView = view;
        this.markShowdown(view.lastResult.hand, what);
        [from.blueprintId, to.blueprintId].forEach(function (id) {
            var url = Card.getImageUrl(id);
            if (url)
                new Image().src = Card.thumbnailUrl(url); // the turned card must not come back empty
        });
        var before = this.view;
        clearTimeout(this.sayTimer);
        this.$(".sb-bubble").stop(true, true).hide();
        this.view = SabaccShowdown.stagedView(view, what, before);
        this.draw();
        this.$(".sb-leave").attr("disabled", "disabled");
        this.$(".sb-coach").remove(); // the last move's
        var stage = $("#sabacc-stage").addClass("sb-showdown sb-showdown-" + what);
        var box = this.$(".sb-opponent-cards .sb-card-box").eq(swap.index).addClass("sb-swapped");
        box.children("img.sb-card").wrap("<div class='sb-turn'></div>");

        // Its place is kept from the start: the card must not move away from under a finger when the words come
        var asked = !back && view.lastResult.callPending && view.role === "punter" && view.decision;
        var prompt = asked ? this.cheatPrompt(asked).css("visibility", "hidden").appendTo(this.$(".sb-controls")) : null;

        var change = function () {
            // The player who is asked to call this cheat can do it from the moment the card turns
            if (asked) {
                that.markCheatCards(asked, swap.index);
                prompt.css("visibility", "");
            }
            stage.removeClass("sb-showdown-tell").addClass("sb-showdown-change");
            that.turnCard(box, to, function () {
                stage.addClass("sb-showdown-changed");
                that.countTotal(Math.round(back ? swap.totalAfter : swap.totalBefore), Math.round(back ? swap.totalBefore : swap.totalAfter));
                that.showdownHold(CHANGED, function () { that.endShowdown(); });
            });
        };
        if (back) {
            this.showdownHold(CAUGHT, change);
            return;
        }
        this.showdownHold(REVEAL, function () {
            stage.addClass("sb-showdown-tell");
            box.find(".sb-turn").append("<div class='sb-sleight'></div>");
            if (swap.tell) {
                var bubble = that.$(".sb-bubble").removeClass("sb-mood-happy sb-mood-angry sb-mood-neutral sb-mood-smug sb-mood-bored sb-mood-surprised").addClass("sb-bubble-tell");
                bubble.find(".sb-bubble-text").text(swap.tell);
                bubble.find(".sb-bubble-means").text("");
                bubble.stop(true, true).fadeIn(200);
            }
            that.showdownHold(TELL, change);
        });
    };

    /** Waits, then goes on; a click shortens the wait, never below its least. */
    P.showdownHold = function (hold, next) {
        var started = new Date().getTime(), timer = null, stage = document.getElementById("sabacc-stage");
        var go = function () {
            clearTimeout(timer);
            stage.removeEventListener("click", hurry);
            next();
        };
        var hurry = function () {
            clearTimeout(timer);
            timer = setTimeout(go, Math.max(0, hold[1] - (new Date().getTime() - started)));
        };
        stage.addEventListener("click", hurry);
        timer = setTimeout(go, hold[0]);
    };

    /** The card turns over in its place, shows its back, and comes round as another card. */
    P.turnCard = function (box, card, done) {
        var that = this;
        var turn = box.find(".sb-turn"), img = turn.children("img.sb-card");
        var face = function (id) {
            var url = Card.getImageUrl(id);
            if (url)
                Card.setFaceSrc(img, url);
        };
        var arrive = function () {
            face(card.blueprintId);
            box.attr({ title: card.title || "", "data-big-card": card.blueprintId, "data-big-title": card.title || "" });
            box.children(".sb-badge").text(card.value != null ? String(card.value) : "").addClass("sb-badge-changed");
        };
        turn.children(".sb-sleight").remove();
        if (still()) {
            face(this.backId((this.view.table || {}).dealerSide));
            setTimeout(function () { arrive(); done(); }, HALF_TURN * 3);
            return;
        }
        var edge = function (then) {
            turn.addClass("sb-turn-edge");
            setTimeout(function () {
                then();
                turn.removeClass("sb-turn-edge");
            }, HALF_TURN);
        };
        edge(function () { face(that.backId((that.view.table || {}).dealerSide)); });
        setTimeout(function () { edge(arrive); }, HALF_TURN * 2 + 120);
        setTimeout(done, HALF_TURN * 4 + 120);
    };

    P.countTotal = function (from, to) {
        var that = this, total = this.$(".sb-reveal-total").addClass("sb-total-changed");
        var step = function (n) {
            total.text(that.totalText(n));
            if (n !== to)
                setTimeout(function () { step(n + (to > n ? 1 : -1)); }, 260);
        };
        step(from);
    };

    P.endShowdown = function () {
        $("#sabacc-stage").removeClass("sb-showdown sb-showdown-swap sb-showdown-back sb-showdown-tell sb-showdown-change sb-showdown-changed");
        this.$(".sb-bubble").stop(true, true).hide().removeClass("sb-bubble-tell");
        this.showdownBusy = false;
        var view = this.showdownView;
        this.showdownView = null;
        // What the dealer said about the result waited for this: it is new now
        var says = view.says || [];
        for (var i = 0; i < says.length; i++)
            if (says[i].id > this.lastSayId)
                says[i].ageMs = 0;
        this.showView(view); // a call decided meanwhile plays its own turn back
    };
})();
