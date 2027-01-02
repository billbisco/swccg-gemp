// The sabacc table page (ticket 89). A sabacc table is a GEMP game: this page keeps the normal game
// connection (decisions, spectators, chat) and draws the table from /sabacc/view, which says what this viewer
// may see. You sit across from the dealer in their lair; the centre of the table is where the hand happens.
var SabaccTablePage = (function () {
    var STAGE_W = 1440, STAGE_H = 900;
    // Mobile view in a computer's window: as wide as this, in the middle
    var COLUMN_W = 560;
    var BET_TEXT = "choose your bet";
    // The two hands are drawn at the same size: the dealer's cards are as readable as your own
    var HAND_CARD = 118;
    // Your cards stand in the middle of the table, but never left of this (your hand's total) or wider than this (the controls)
    var HAND_LEFT = 518, HAND_WIDTH = 544;
    // The table drawn large and scaled to the window, as on a computer
    var WIDE = { hand: HAND_CARD, dealer: HAND_CARD, back: 80, handWidth: HAND_WIDTH, dealerWidth: 580, pickWidth: 520, shoe: 60 };

    function SabaccTablePage() {
        this.gameId = getUrlParam("gameId");
        this.comm = new GempSwccgCommunication(GEMP_SERVER, this.connectionError.bind(this));
        this.channelNumber = null;
        this.view = null;
        this.answeredDecisionId = null;
        this.valuing = null;          // card being valued (from "Choose card to set sabacc value")
        this.lastSayId = 0;
        this.sayTimer = null;
        this.refreshing = false;
        this.refreshAgain = false;
        this.betDraft = null;
        this.chatHidden = false;
        this.phone = null;            // in Mobile view: "upright" or "side"; in Desktop view: null
        this.sizes = WIDE;
        this.sheetOpen = null;        // "rules", "chat", "menu", or null
        this.viewState = { choice: "auto", active: "desktop", orientation: null, autoDefault: "desktop" };
        this.$ = function (sel) { return $(sel, "#sabacc-stage"); };
    }

    SabaccTablePage.prototype.start = function () {
        var that = this;
        this.fit();
        $(window).bind("resize", function () { that.fit(); });
        this.bindChrome();
        this.bindBigCard();
        this.comm.startGameSession(function (xml) {
            that.readChannel(xml);
            that.startChat();
            that.refresh();
            that.poll();
        }, this.gameErrorMap());
    };

    // ---- layout: the 1440x900 desktop stage, or the native mobile layout (ticket 1961, #1962)
    /** Resolve Mobile ("upright" / "side") vs Desktop (null) for Sabacc on this device. */
    SabaccTablePage.prototype.phoneLayout = function (w, h, opts) {
        if (typeof ViewMode !== "undefined" && ViewMode.resolve) {
            var state = ViewMode.resolve("sabacc", w, h, opts || { win: typeof window !== "undefined" ? window : null });
            this.viewState = state;
            return state.orientation;
        }
        var orient = (w > h && w >= 500) ? (h <= 520 && w <= 960 ? "side" : null) : (w <= 640 ? "upright" : null);
        this.viewState = { choice: "auto", active: orient ? "mobile" : "desktop", orientation: orient, autoDefault: orient ? "mobile" : "desktop" };
        return orient;
    };

    /** Card widths and row widths in Mobile view, upright or sideways. */
    SabaccTablePage.prototype.phoneSizes = function (phone, w, h) {
        var side = phone === "side";
        var hand = Math.round(side
            ? Math.max(64, Math.min(92, h * 0.225))
            : Math.max(72, Math.min(114, w * 0.23, h * 0.145)));
        var dealer = Math.round(hand * (side ? 0.65 : 0.62));
        var middle = side ? Math.max(200, w - Math.round(w * 0.34) - 256 - 24) : w;
        return {
            hand: hand,
            dealer: dealer,
            back: dealer,
            shoe: side ? 34 : 40,
            handWidth: Math.max(140, Math.floor(side ? middle - 82 : Math.min(w - 104, 560))),
            dealerWidth: Math.max(120, Math.floor(side ? middle - 16 : Math.min(w * 0.48, 320))),
            pickWidth: side ? 228 : Math.floor(Math.min(w - 44, 460))
        };
    };

    /** Switch between Automatic, Mobile, and Desktop in place without reloading the table. */
    SabaccTablePage.prototype.setViewMode = function (mode) {
        if (typeof ViewMode !== "undefined" && ViewMode.set)
            ViewMode.set("sabacc", mode);
        this.sheet(null);
        this.fit();
        if (this.view && !this.showdownBusy)
            this.draw();
    };

    /** Clear inline positions that the desktop campaign layout sets so Mobile view starts clean. */
    SabaccTablePage.prototype.clearCampaignDesktopLayout = function () {
        this.$(".sb-opponent").css({ width: "", height: "", marginLeft: "", left: "" });
        this.$(".sb-portrait").css({ width: "", height: "", objectFit: "" });
        this.$(".sb-opponent-name").css({ top: "", width: "", marginLeft: "", left: "" });
        this.$(".sb-camp-bank").css({ top: "", left: "", marginLeft: "", width: "" });
        this.$(".sb-bubble").css({ left: "", top: "", marginLeft: "", maxWidth: "" });
        this.$(".sb-table, .sb-opponent-cards, .sb-centre, .sb-my-cards, .sb-medallion, .sb-medallion-note, .sb-chat").css("top", "");
        this.$(".sb-controls").css("bottom", "");
        $("#sabacc-stage").css({ height: "", position: "" });
        $("#sabacc-viewport").css({ overflow: "", overflowX: "" });
        $("html, body").css({ overflow: "" });
        this.campaignStageH = STAGE_H;
    };

    SabaccTablePage.prototype.fit = function () {
        var w = $(window).width(), h = $(window).height();
        if (typeof w !== "number" || typeof h !== "number")
            return;
        var phone = this.phoneLayout(w, h), was = this.phone;
        // Mobile view chosen on a computer: the upright phone's table in the middle of the window, not a sideways phone's
        // stretched over all of it (the same table a player on a phone sees)
        var column = phone === "side" && this.viewState.autoDefault === "desktop" && h >= 560;
        if (column) {
            phone = "upright";
            this.viewState.orientation = phone;
            w = Math.min(w, COLUMN_W);
        }
        // An opening on-screen keyboard must not flip Automatic mode out of Mobile
        if (was && !phone && this.viewState && this.viewState.choice === "auto"
                && typeof document !== "undefined" && document.activeElement && $(document.activeElement).is("input")) {
            phone = was;
            this.viewState.active = "mobile";
            this.viewState.orientation = was;
        }
        this.phone = phone;
        var campaign = $("body").hasClass("sb-campaign") || $("body").hasClass("sb-prologue");
        $("body").toggleClass("sb-column", !!(phone && column)).toggleClass("sb-phone", !!phone).toggleClass("sb-side", phone === "side").toggleClass("sb-view-desktop", !phone);

        // Persistent full-size Mobile return button outside the scaled stage when a phone/tablet uses Desktop view
        var showReturn = !phone && this.viewState && (this.viewState.autoDefault === "mobile" || this.viewState.choice === "desktop");
        $(".sb-mobile-return").toggle(!!showReturn);
        this.$(".sb-open-chat").text(campaign ? "Log" : "Chat");

        var sizes = phone ? this.phoneSizes(phone, w, h) : WIDE;
        var changed = phone !== was || JSON.stringify(sizes) !== JSON.stringify(this.sizes);
        var stage = $("#sabacc-stage");
        if (phone) {
            this.clearCampaignDesktopLayout();
            stage.css({ transform: "", left: "", top: "" });
        } else {
            if (campaign)
                this.layoutCampaignPortrait();
            else
                this.clearCampaignDesktopLayout();
            var stageH = this.campaignStageH || STAGE_H;
            var scale = Math.min(w / STAGE_W, h / stageH);
            stage.css({
                transform: "scale(" + scale + ")",
                left: Math.max(0, (w - STAGE_W * scale) / 2) + "px",
                top: Math.max(0, (h - stageH * scale) / 2) + "px"
            });
            $("#sabacc-viewport").css({ overflow: "hidden" });
        }
        this.syncViewControls();
        if (!changed || (phone === was && typeof document !== "undefined" && document.activeElement && $(document.activeElement).is("input")))
            return;
        this.sizes = sizes;
        if (phone !== was)
            this.sheet(null);
        if (this.view && !this.showdownBusy)
            this.draw();
    };

    /** Desktop campaign portrait: keep the image's natural aspect ratio (ticket 1957) while keeping the
     *  whole 1440x900 table and its controls visible without vertical scrolling (ticket 1961). */
    SabaccTablePage.prototype.layoutCampaignPortrait = function () {
        var img = this.$(".sb-portrait")[0];
        if (!img)
            return;
        var nw = typeof img.naturalWidth === "number" && img.naturalWidth > 0 ? img.naturalWidth : 3;
        var nh = typeof img.naturalHeight === "number" && img.naturalHeight > 0 ? img.naturalHeight : 2;
        var ratio = nw / nh;
        var maxH = 264, maxW = 580;
        var portraitH = maxH;
        var portraitW = portraitH * ratio;
        if (portraitW > maxW) {
            portraitW = maxW;
            portraitH = portraitW / ratio;
        }
        portraitW = Math.round(portraitW);
        portraitH = Math.round(portraitH);
        var box = this.$(".sb-opponent");
        box.css({ width: portraitW + "px", height: portraitH + "px", marginLeft: (-portraitW / 2) + "px", left: "50%" });
        this.$(".sb-portrait").css({ width: "100%", height: "100%", objectFit: "contain" });
        var nameTop = 12 + portraitH + 4;
        this.$(".sb-opponent-name").css({ top: nameTop + "px", width: Math.max(portraitW, 440) + "px", marginLeft: (-Math.max(portraitW, 440) / 2) + "px", left: "50%" });
        var bank = this.$(".sb-camp-bank");
        if (bank.length)
            bank.css({ top: (nameTop + 44) + "px", left: "50%", marginLeft: "-220px", width: "440px" });
        var bubble = this.$(".sb-bubble");
        var portraitRight = STAGE_W / 2 + portraitW / 2;
        if (bubble.length) {
            bubble.css({ left: (portraitRight + 18) + "px", top: "78px", marginLeft: "", maxWidth: Math.min(320, STAGE_W - portraitRight - 36) + "px" });
        }
        this.$(".sb-table").css("top", "384px");
        this.$(".sb-opponent-cards").css("top", "364px");
        this.$(".sb-centre").css("top", "530px");
        this.$(".sb-my-cards").css("top", "706px");
        this.$(".sb-medallion").css("top", "742px");
        this.$(".sb-medallion-note").css("top", "874px");
        this.$(".sb-chat").css("top", "600px");
        this.$(".sb-controls").css("bottom", "26px");
        $("#sabacc-stage").css("height", STAGE_H + "px");
        this.campaignStageH = STAGE_H;
    };

    /** On a phone/tablet, Rules, Chat/Log, and Menu open as sheets over the table without changing game state. */
    SabaccTablePage.prototype.sheet = function (name) {
        var that = this, was = this.sheetOpen;
        this.sheetOpen = name || null;
        this.$(".sb-chat").toggleClass("sb-sheet-open", name === "chat");
        this.$(".sb-rules-panel").toggleClass("sb-sheet-open", name === "rules");
        var menu = this.$(".sb-menu-sheet");
        menu.toggleClass("sb-sheet-open", name === "menu").toggle(name === "menu");
        $.each(["rules", "chat", "menu"], function (i, one) {
            that.$(".sb-open-" + one).attr("aria-expanded", name === one ? "true" : "false");
        });
        if (name === "chat") {
            this.$(".sb-open-chat").removeClass("sb-unread");
            this.$(".sb-chat .chatMessages").each(function () { this.scrollTop = this.scrollHeight; });
        }
        if (name === "rules") {
            this.$(".sb-rules-place").text(this.$(".sb-place").text());
            this.updateRulesDeck();
        }
        if (name === "menu")
            this.drawMenuSheet();
        if (!name && was && this.phone)
            this.$(".sb-open-" + was).trigger("focus");
    };

    SabaccTablePage.prototype.updateRulesDeck = function () {
        var v = this.view;
        var left = v && v.shoe ? (v.role === "punter" ? v.shoe.punter : v.shoe.dealer) : null;
        this.$(".sb-rules-deck").text(left != null && v && v.role === "punter" ? "Your deck: " + left + " cards left" : "");
    };

    SabaccTablePage.prototype.syncViewControls = function () {
        var choice = (this.viewState && this.viewState.choice) || "auto";
        this.$(".sb-view-opt").each(function () {
            var val = $(this).attr("data-view-mode");
            $(this).toggleClass("sb-view-opt-on", val === choice).attr("aria-pressed", val === choice ? "true" : "false");
        });
    };

    // ---- the game connection
    SabaccTablePage.prototype.readChannel = function (xml) {
        var root = xml && xml.documentElement;
        if (root && root.getAttribute("cn"))
            this.channelNumber = root.getAttribute("cn");
        if (root)
            this.tableLines(root);
    };

    // The table's own lines (hands, results, what the dealer says) come with the game, not the chat: put the
    // ones that matter into the chat box, so everyone at the table and watching reads them there
    SabaccTablePage.prototype.tableLines = function (root) {
        var events = root.getElementsByTagName("ge");
        var pending = this.pendingLines || [];
        for (var i = 0; i < events.length; i++) {
            if (events[i].getAttribute("type") !== "M")
                continue;
            var text = $("<div></div>").html(events[i].getAttribute("message") || "").text();
            // ... including Lando's tell and, after the showdown, what came out of his sleeve
            if (!/initiates|draws a card|puts .* on Used Pile|choose/.test(text))
                pending.push(text);
        }
        this.pendingLines = pending; // into the chat with the next view (showView)
    };

    /** A table line worth the chat: hands, results, what the dealer says ("R'kik: ..."), Lando's tell and reveal. */
    SabaccTablePage.prototype.isTableLine = function (text) {
        var dealer = ((this.view || {}).table || {}).dealer;
        if (dealer && text.indexOf(dealer + ": ") === 0)
            return true;
        return /^Hand \d+:|wins sabacc game|is a draw|now has|Sabacc table|wins double|perfect sabacc|leaves the table|move a little too quickly|palmed/.test(text);
    };

    SabaccTablePage.prototype.flushLines = function () {
        // Wait for the chat and for the table (the dealer's name decides which lines are the dealer's)
        if (!this.chatBox || !this.pendingLines || !this.view)
            return;
        for (var i = 0; i < this.pendingLines.length; i++)
            if (this.isTableLine(this.pendingLines[i]))
                this.chatBox.appendMessage($("<span class='sb-table-line'></span>").text(this.pendingLines[i]).wrap("<div></div>").parent().html(), "sbTableMessage");
        this.pendingLines = [];
    };

    SabaccTablePage.prototype.poll = function () {
        var that = this;
        if (this.closedForGood)
            return;
        this.comm.updateGameState(this.channelNumber, function (xml) {
            that.readChannel(xml);
            that.refresh();
            setTimeout(function () { that.poll(); }, 150);
        }, this.gameErrorMap(function () {
            setTimeout(function () { that.poll(); }, 2000);
        }));
    };

    SabaccTablePage.prototype.gameErrorMap = function (retry) {
        var that = this;
        return {
            "0": function () { if (retry) retry(); },
            "401": function () { that.fatal("Your sign-in has ended. Sign in again, then reopen the table from the Hall."); },
            "403": function () { that.fatal("This table is private."); },
            "404": function () { that.fatal("This table has closed."); },
            // 409: this player's table was opened again (another tab, the campaign's "Back to your table", a second
            // device), and the server now talks to that window. Offer to take it back here rather than a dead end.
            "409": function () { that.openElsewhere(); },
            "410": function () { that.fatal("You were away too long and the table let you go. Reopen it from the Hall."); }
        };
    };

    SabaccTablePage.prototype.connectionError = function () {
        // GempSwccgCommunication's catch-all: the error maps above handle what matters
    };

    SabaccTablePage.prototype.decide = function (decisionId, value) {
        var that = this;
        if (this.answeredDecisionId === decisionId)
            return;
        this.answeredDecisionId = decisionId;
        clearTimeout(this.cheatTapTimer);
        this.$(".sb-controls button, .sb-centre button").attr("disabled", "disabled");
        this.comm.gameDecisionMade(decisionId, value, this.channelNumber, function (xml) {
            that.readChannel(xml);
            that.refresh();
        }, this.gameErrorMap());
    };

    // ---- the table view
    SabaccTablePage.prototype.refresh = function () {
        var that = this;
        if (this.refreshing) {
            this.refreshAgain = true;
            return;
        }
        this.refreshing = true;
        $.ajax({
            type: "GET",
            url: GEMP_SERVER + "/sabacc/view/" + encodeURIComponent(this.gameId),
            cache: false,
            data: { participantId: getUrlParam("participantId") },
            dataType: "json",
            success: function (view) {
                that.refreshing = false;
                that.showView(view);
                if (that.refreshAgain) {
                    that.refreshAgain = false;
                    that.refresh();
                }
            },
            error: function (xhr) {
                that.refreshing = false;
                if (xhr && xhr.status === 403)
                    that.fatal("This table is private.");
                else if (xhr && xhr.status === 404)
                    that.fatal("This table has closed.");
            }
        });
    };

    /** A new view from the server. sabaccShowdown.js stages a showdown first when a card was swapped in it. */
    SabaccTablePage.prototype.showView = function (view) {
        this.view = view;
        this.draw();
        // Lines newer than this view wait for the next one: they would tell a result the table hasn't shown yet
        if (!this.refreshAgain)
            this.flushLines();
    };

    // ---- drawing
    SabaccTablePage.prototype.draw = function () {
        var v = this.view;
        if (!v)
            return;
        var t = v.table || {};
        if (!this.dressed)
            this.dress(t);
        this.drawRules(v);
        var decision = v.decision && String(v.decision.id) !== String(this.answeredDecisionId) ? v.decision : null;
        if (decision && this.autoAnswer(decision))
            return;
        if (t.people)
            this.dressPeople(v, t);
        this.drawOpponent(v, decision);
        this.drawCentre(v, decision);
        this.drawMyHand(v, decision);
        this.drawControls(v, decision);
        this.drawSay(v);
        this.$(".sb-leave").attr("disabled", v.handInProgress && !t.people ? "disabled" : null)
            .attr("title", v.handInProgress && !t.people ? "You can leave after this hand" : "");
        if (v.role === "spectator")
            this.$(".sb-leave").text("Back to the Hall");
        if (v.finished)
            this.showClosed(v);
    };

    /** Upright phones show a shorter title ("Cloud City"); the full title stays available in the other views. */
    SabaccTablePage.prototype.titleText = function (text) {
        var el = this.$(".sb-game").empty(), full = String(text || "").trim();
        var m = /^(.+?)\s+Sabacc$/i.exec(full);
        el.attr("title", full);
        if (m)
            el.append($("<span></span>").text(m[1])).append($("<span class='sb-game-suffix'></span>").text(" Sabacc"));
        else
            el.text(full);
        return el;
    };

    SabaccTablePage.prototype.dress = function (t) {
        this.dressed = true;
        document.title = (t.variant ? t.variant + " Sabacc" : "Sabacc") + (t.dealer ? " with " + t.dealer : "");
        if (t.background)
            this.$(".sb-scene").css("background-image", "url('" + t.background + "')");
        if (t.portrait)
            this.$(".sb-portrait").attr("src", t.portrait).attr("alt", t.dealer || "");
        this.$(".sb-name").text(t.dealer || "The dealer");
        this.titleText((t.variant || "") + " Sabacc").append($("<span class='sb-beta'></span>").text("Beta"));
        var place = t.lair || "";
        if (t.stakes === "credits")
            place += (place ? " · " : "") + "Stakes: credits";
        else
            place += (place ? " · " : "") + "For fun";
        if (t.fairDecks)
            place += " · no wild or clone cards";
        if (t["private"])
            place += " · private";
        this.$(".sb-place").text(place);
        this.$(".sb-table").toggleClass("sb-table-dark", t.dealerSide === "DARK");
        this.startMusic();
        this.drawOptions();
    };

    SabaccTablePage.prototype.cardImg = function (blueprintId, width, extraClass) {
        var url = blueprintId ? Card.getImageUrl(blueprintId) : null;
        var img = $("<img class='sb-card " + (extraClass || "") + "' alt=''>");
        if (url)
            Card.setFaceSrc(img, url);
        img.css({ width: width + "px", height: Math.round(width * 1.4) + "px" });
        return img;
    };

    SabaccTablePage.prototype.backId = function (side) {
        return side === "DARK" ? "-1_2" : "-1_1";
    };

    SabaccTablePage.prototype.cardBox = function (card, width, opts) {
        opts = opts || {};
        var box = $("<div class='sb-card-box'></div>").css({ width: width + "px", height: Math.round(width * 1.4) + "px" });
        if (opts.rotate)
            box.css("transform", "rotate(" + opts.rotate + "deg) translateY(" + (-(opts.lift || 0)) + "px)");
        box.append(this.cardImg(card ? card.blueprintId : opts.back, width));
        // Only a card this player sees face up can be opened large (bindBigCard); a face-down card carries no id
        if (card && card.blueprintId)
            box.attr({ "data-big-card": card.blueprintId, "data-big-title": card.title || "" });
        if (card && card.title)
            box.attr("title", card.title + (card.clones ? " (copies " + card.clones + ")" : ""));
        if (card) {
            var badge = null, kind = card.kind || "fixed";
            if (card.value != null)
                badge = String(card.value);
            else if (kind === "wild" || kind === "optionalWild")
                badge = opts.range || "wild";
            else if (kind === "clone")
                badge = "clone";
            if (badge != null)
                box.append($("<div class='sb-badge sb-badge-" + kind + "'></div>").text(badge));
        }
        if (opts.selectable) {
            box.addClass("sb-selectable").attr("tabindex", "0").attr("role", "button")
                .attr("aria-label", (card && card.title ? card.title : "Card") + ": choose");
            box.bind("click", opts.onSelect);
            box.bind("keydown", function (e) { if (e.keyCode === 13 || e.keyCode === 32) { e.preventDefault(); opts.onSelect(); } });
        }
        if (opts.ring)
            box.addClass("sb-ring-" + opts.ring);
        return box;
    };

    SabaccTablePage.prototype.fan = function (boxes, overlap) {
        var row = $("<div class='sb-fan'></div>");
        for (var i = 0; i < boxes.length; i++) {
            if (i > 0)
                boxes[i].css("margin-left", (-overlap) + "px");
            row.append(boxes[i]);
        }
        return row;
    };

    /** How much the cards of a row overlap so that the row is no wider than maxWidth; usual is the overlap when there is room. */
    SabaccTablePage.prototype.overlapFor = function (count, width, usual, maxWidth) {
        return count < 2 ? usual : Math.max(usual, Math.ceil(width - (maxWidth - width) / (count - 1)));
    };

    /** The tilt of card i in a hand of count cards: the outermost never leans more than most degrees. */
    SabaccTablePage.prototype.tilt = function (i, count, each, most) {
        return count < 2 ? 0 : (i - (count - 1) / 2) * Math.min(each, 2 * most / (count - 1));
    };

    /** The dealer's cards lie face up on the table (now, or at the last hand's showdown): the cards, else null. */
    SabaccTablePage.prototype.dealerFaceUp = function (v) {
        var hand = v.dealerHand || {};
        var showLast = !v.handInProgress && v.lastResult && v.lastResult.hand === v.hand;
        var cards = hand.revealed ? hand.cards : (showLast ? v.lastResult.dealerCards : null);
        return cards && cards.length ? cards : null;
    };

    /** Two people (ticket 1989): the other one's points under their name, and a way to get up at any time. */
    SabaccTablePage.prototype.dressPeople = function (v, t) {
        var points = this.$(".sb-their-points");
        if (!points.length)
            points = ($("#sabacc-stage").addClass("sb-people"), $("<div class='sb-their-points'></div>").insertAfter(this.$(".sb-status")));
        if (!this.clockOn && v.role === "punter") {
            var that = this;
            this.clockOn = true;
            ForTwo.clock(function () { return that.view; }, t.dealer);
        }
        points.text((t.seat ? "Plays as " + t.seat + " · " : "") + this.money(v.theirBalance || 0, v.currency));
    };

    SabaccTablePage.prototype.drawOpponent = function (v, decision) {
        var t = v.table || {};
        var hand = v.dealerHand || {};
        var area = this.$(".sb-opponent-cards").empty(), size = this.sizes || WIDE;
        var status;
        if (v.finished)
            status = "The table is closed";
        else if (!v.handInProgress)
            status = v.phase === "bet" ? (t.people ? (decision ? "Waiting for your bet" : v.role === "punter" ? "Choosing a bet" : "Waiting for a bet") : v.role === "punter" ? "Waiting for your bet" : "Waiting for a bet") : "Shuffling";
        else if (hand.revealed)
            status = "Revealed";
        else
            status = "Holding " + (hand.count || 0) + " card" + (hand.count === 1 ? "" : "s");
        if (v.lastResult && (v.lastResult.staged || v.lastResult.callPending))
            status = "Revealed";
        this.$(".sb-status").text(status);
        // Revealed (now, or the last hand's showdown): face up on the dealer's side of the table
        var showLast = !v.handInProgress && v.lastResult && v.lastResult.hand === v.hand;
        var revealCards = this.dealerFaceUp(v);
        if (revealCards) {
            var shown = [];
            for (var r = 0; r < revealCards.length; r++) {
                var boxCard = this.cardBox(revealCards[r], size.dealer, { rotate: this.tilt(r, revealCards.length, 3, 5) });
                boxCard.attr("data-dealer-card", String(r));
                shown.push(boxCard);
            }
            var reveal = $("<div class='sb-reveal'></div>").append(this.fan(shown, this.overlapFor(shown.length, size.dealer, -8, size.dealerWidth)));
            // No total when a perfect sabacc ended the hand before their wild or clone card got a value
            var dt = showLast ? v.lastResult.dealerTotal : null;
            if (dt != null)
                reveal.append($("<div class='sb-reveal-total'></div>").text(this.totalText(Math.round(dt))));
            area.append(reveal);
            return;
        }
        if (!v.handInProgress || !hand.count)
            return;
        var boxes = [];
        for (var i = 0; i < hand.count; i++)
            boxes.push(this.cardBox(null, size.back, { back: this.backId(t.dealerSide), rotate: this.tilt(i, hand.count, 6, 9) }));
        area.append(this.fan(boxes, this.overlapFor(boxes.length, size.back, 16, size.dealerWidth)));
    };

    SabaccTablePage.prototype.drawCentre = function (v, decision) {
        var t = v.table || {};
        // Under a face-down hand there is more room than under the dealer's cards face up
        var centre = this.$(".sb-centre").empty().toggleClass("sb-centre-roomy", !this.dealerFaceUp(v));
        var dealerHand = v.dealerHand || {};
        var showLast = !v.handInProgress && v.lastResult && v.lastResult.hand === v.hand;
        // The panel needs the room on a phone: the portrait gives way (sabacc.css)
        $("#sabacc-stage").toggleClass("sb-choosing", !!decision && this.isValuePrompt(decision));
        if (decision && this.isValuePrompt(decision)) {
            centre.append(this.valuePanel(v, decision));
            return;
        }
        if (showLast)
            centre.append(this.resultBanner(v));
        else {
            if (v.bet && v.handInProgress)
                centre.append(this.pot("", this.moneyIcon(v.bet, v.currency)));
            else if (v.role === "punter" && decision && decision.text.indexOf(BET_TEXT) >= 0)
                centre.append(this.pot("Your bet: ", this.moneyIcon(this.exactBet(v, decision) || this.betDraft || this.defaultBet(decision), v.currency)));
            centre.append(this.shoe(v));
        }
    };

    SabaccTablePage.prototype.totalText = function (total) {
        if (total == null)
            return "";
        if (total < 0)
            return "no total";
        return total > 11 ? total + ", over!" : String(total);
    };

    SabaccTablePage.prototype.resultBanner = function (v) {
        var that = this;
        var r = v.lastResult, t = v.table || {};
        var you = v.role === "punter" ? "You" : this.playerName(v, "The player").replace(/^a visitor$/, "The visitor");
        var title, line;
        var words = function (t, l, cls) {
            return $("<div class='sb-result'></div>").addClass(cls).append($("<div class='sb-result-title'></div>").text(t))
                .append(l ? $("<div class='sb-result-line'></div>").text(l) : null);
        };
        if (r.staged) {
            var says = SabaccShowdown.headline(r);
            return words(says.title, says.line, "sb-result-staged");
        }
        if (r.swap && r.winner === "dealer") {
            // The table has just shown one of the dealer's cards become another
            var total = Math.round(r.swap.totalAfter);
            return words((this.shortName ? this.shortName(t.dealer) : t.dealer || "The dealer") + ": " + total + "." + (total === 11 ? " Sabacc." : ""),
                r.callPending ? "The hand is lost, unless you call the cheat" : v.role === "punter" ? "You lose" + (r.change ? " " + this.money(Math.abs(r.change), v.currency) : "") : you + " loses", "sb-result-lose");
        }
        var change = r.change || 0;
        var tie = r.winner !== "draw" && r.dealerTotal != null && r.punterTotal != null && Math.round(r.dealerTotal) === Math.round(r.punterTotal);
        var why = function (winnerTotal, loserTotal) {
            return tie ? "Both " + that.totalText(Math.round(winnerTotal)) + ": fewer cards wins" : that.totalText(Math.round(winnerTotal)) + " beats " + that.totalText(Math.round(loserTotal));
        };
        if (r.callPending) {
            // Lando won after a tell: the hand isn't settled until the punter calls it or lets it go (#1828)
            title = (t.dealer || "The dealer") + " takes the hand…";
            line = why(r.dealerTotal, r.punterTotal) + " · unless you call the cheat";
        } else if (r.winner === "draw") {
            title = "A draw";
            line = "The bet is returned";
        } else if (r.winner === "punter") {
            title = (v.role === "punter" ? "You win " : you + " wins ") + Math.abs(change).toLocaleString() + " " + v.currency;
            line = r.swap ? "Caught! That " + r.swap.to.value + " was a " + r.swap.from.value : r.perfect ? "A perfect sabacc pays double" : why(r.punterTotal, r.dealerTotal) + (r.winsDouble ? " \u00b7 wins double" : "");
        } else {
            title = (t.dealer || "The dealer") + " wins" + (change ? " " + Math.abs(change).toLocaleString() + " " + v.currency : "");
            line = r.perfect ? "A perfect sabacc: wins double" : why(r.dealerTotal, r.punterTotal) + (r.winsDouble ? " \u00b7 wins double" : "");
        }
        return $("<div class='sb-result'></div>").addClass(r.winner === "punter" ? "sb-result-win" : r.winner === "dealer" ? "sb-result-lose" : "")
            .append($("<div class='sb-result-title'></div>").text(title))
            .append($("<div class='sb-result-line'></div>").text(line));
    };

    /** The house rules stay on the table, in a panel the player may fold away (remembered in this browser). */
    SabaccTablePage.prototype.drawRules = function (v) {
        var that = this, panel = this.$(".sb-rules-panel");
        if (!panel.length || panel.data("drawn"))
            return;
        panel.data("drawn", true);
        var folded = false;
        try { folded = window.localStorage.getItem("sabaccRules") === "min"; } catch (e) { }
        var head = $("<button type='button' class='sb-rules-head'></button>");
        var body = this.rulesCard(v);
        var show = function () {
            panel.toggleClass("sb-rules-min", folded);
            body.toggle(!folded);
            head.empty().append($("<span class='sb-rules-title'></span>").text("House rules"))
                .append($("<span class='sb-rules-fold'></span>").text(folded ? "Show \u25B8" : "Hide \u25BE"))
                .attr("aria-expanded", folded ? "false" : "true");
        };
        head.bind("click", function () {
            if (that.phone) {
                that.sheet(null);
                return;
            }
            folded = !folded;
            try { window.localStorage.setItem("sabaccRules", folded ? "min" : "open"); } catch (e) { }
            show();
        });
        panel.empty().append(head).append(body);
        show();
    };

    // The house rules, short (Bill, 24 Dec 2026): the variant's own Sabacc card, then a line each for wild cards,
    // clone cards, the gambler perk, the goal, the odds and limit, and the Best values aid.
    SabaccTablePage.prototype.rulesCard = function (v) {
        var t = v.table || {};
        var box = $("<div class='sb-rules'></div>");
        box.append($("<div class='sb-rules-text sb-rules-place'></div>"));
        if (t.card) {
            var card = this.cardImg(t.card, 150, "sb-rules-card");
            card.css("height", "auto").attr({ alt: (t.variant || "") + " Sabacc", "data-big-card": t.card, "data-big-title": (t.variant || "") + " Sabacc" });
            box.append($("<div class='sb-rules-card-wrap'></div>").append(card));
        }
        var line = function (text, cls) {
            if (text)
                box.append($("<div class='sb-rules-text'></div>").addClass(cls || "").text(text));
        };
        if (t.fairDecks)
            line("No wild or clone cards: every card counts its destiny");
        else {
            line(t.wild || t.rules);
            line(t.clone);
            line(t.perk || t.tablePerks, "sb-rules-perks");
        }
        line("Closest to 11 wins. A tie: fewer cards wins.", "sb-rules-goal");
        var odds = this.oddsText(t.housePays);
        var limits = [];
        if (odds)
            limits.push(odds);
        if (t.maxBet && !t.prologue)
            limits.push(t.minBet > 1 ? "Bets " + t.minBet + " to " + t.maxBet : "Bets up to " + t.maxBet);
        line(limits.join(" \u00b7 "), "sb-rules-odds");
        line("Best values: " + (t.bestValuesAid ? "on" : "off"), "sb-rules-aid");
        box.append($("<div class='sb-rules-text sb-rules-deck'></div>"));
        return box;
    };

    /** The house odds in words: "Wins pay 7 to 5", or nothing at even money. */
    SabaccTablePage.prototype.oddsText = function (pays) {
        if (!pays || Math.abs(pays - 1) < 0.001)
            return "";
        for (var d = 1; d <= 20; d++) {
            var n = Math.round(pays * d);
            if (Math.abs(n / d - pays) < 0.001)
                return "Wins pay " + n + " to " + d;
        }
        return "Wins pay \u00d7" + pays;
    };

    SabaccTablePage.prototype.pot = function (words, amount) {
        var pot = $("<div class='sb-pot'><div class='sb-chips'></div></div>");
        var chips = pot.find(".sb-chips");
        var stacks = [4, 6, 3];
        for (var s = 0; s < stacks.length; s++) {
            var stack = $("<div class='sb-stack'></div>").css("height", (14 + 6 * stacks[s]) + "px");
            for (var c = 0; c < stacks[s]; c++)
                stack.append($("<div class='sb-chip'></div>").css("bottom", (c * 6) + "px").addClass(s === 1 ? "sb-chip-silver" : ""));
            chips.append(stack);
        }
        pot.append($("<div class='sb-pot-label'></div>").text(words).append(amount));
        return pot;
    };

    SabaccTablePage.prototype.shoe = function (v) {
        var t = v.table || {};
        var shoe = $("<div class='sb-shoe'><div class='sb-shoe-stack'></div></div>");
        var stack = shoe.find(".sb-shoe-stack");
        var shoeW = (this.sizes || WIDE).shoe;
        for (var i = 0; i < 4; i++)
            stack.append(this.cardImg(this.backId(t.dealerSide), shoeW).css({ position: "absolute", left: (i * 2) + "px", top: (12 - i * 4) + "px" }));
        var left = v.shoe ? (v.role === "punter" ? v.shoe.punter : v.shoe.dealer) : null;
        shoe.append($("<div class='sb-shoe-label'></div>").text(left != null ? "Your deck: " + left + " cards" : ""));
        if (v.role !== "punter")
            shoe.find(".sb-shoe-label").text("");
        return shoe;
    };

    SabaccTablePage.prototype.drawMyHand = function (v, decision) {
        var that = this;
        var area = this.$(".sb-my-cards").empty();
        var hand = v.punterHand || {};
        var cards = hand.cards;
        var showLast = !v.handInProgress && v.lastResult && v.lastResult.hand === v.hand;
        if ((!cards || !cards.length) && showLast)
            cards = v.lastResult.punterCards;
        var total = "–", note = "";
        if (v.handInProgress && hand.cards) {
            if (hand.low != null && hand.high != null && hand.low !== hand.high)
                total = hand.low + "–" + hand.high;
            else if (hand.best != null)
                total = String(hand.best);
            if (hand.low !== hand.high && hand.best != null)
                note = "Best: " + hand.best;
        } else if (showLast && v.lastResult.punterTotal != null) {
            total = String(Math.round(v.lastResult.punterTotal));
        } else if (v.role === "spectator" && hand.count) {
            total = "?";
        }
        this.$(".sb-medallion-total").text(total);
        this.$(".sb-medallion-label").text(v.role === "punter" ? "YOUR HAND" : this.playerName(v, "Player").replace(/^a /, "").toUpperCase());
        this.$(".sb-medallion-note").text(note);
        if (!cards || !cards.length) {
            if (v.role === "spectator" && hand.count) {
                var backs = [];
                for (var b = 0; b < hand.count; b++)
                    backs.push(this.cardBox(null, (this.sizes || WIDE).hand, { back: "-1_1", rotate: this.tilt(b, hand.count, 6, 9) }));
                this.placeHand(area, backs);
            } else if (!v.finished && v.role === "spectator" && !v.handInProgress)
                area.append($("<div class='sb-hint'></div>").text(this.watchingHint(v)));
            else if (!v.finished && v.role === "punter" && !v.handInProgress)
                area.append($("<div class='sb-hint'></div>").text(v.table && v.table.people && !decision ? "You take turns betting. " + v.table.dealer + " bets this time." : "Place your bet. Your cards are dealt when you bet."));
            return;
        }
        var selectable = {};
        if (decision && decision.type === "CARD_SELECTION" && v.role === "punter") {
            var ids = decision.params.cardId || [];
            for (var k = 0; k < ids.length; k++)
                selectable[ids[k]] = true;
        }
        var range = this.wildRange(v);
        var boxes = [];
        for (var i = 0; i < cards.length; i++) {
            (function (card, i) {
                var sel = card.cardId != null && selectable[String(card.cardId)];
                var ring = null;
                if (that.valuing === card.cardId && decision && that.isValuePrompt(decision))
                    ring = "on";
                boxes.push(that.cardBox(card, (that.sizes || WIDE).hand, {
                    rotate: that.tilt(i, cards.length, 6, 9),
                    lift: Math.abs(i - (cards.length - 1) / 2) < 1 ? 8 : 0,
                    range: range,
                    selectable: sel,
                    ring: ring || (sel ? "pick" : null),
                    onSelect: function () { that.pickCard(decision, card); }
                }));
            })(cards[i], i);
        }
        this.placeHand(area, boxes);
    };

    /** The player's name for somebody watching; a visitor has no name of their own, only a long id. */
    SabaccTablePage.prototype.playerName = function (v, none) {
        var name = v.punter || none || "the player";
        return /^guest-/.test(name) ? "a visitor" : name;
    };

    /** An empty table, before a hand: what somebody watching is waiting for. */
    SabaccTablePage.prototype.watchingHint = function (v) {
        if (v.phase !== "bet")
            return "The cards are being shuffled.";
        if (v.table && v.table.people)
            return "Waiting for a bet. The cards are dealt after it.";
        return "Waiting for " + this.playerName(v).replace(/^a visitor$/, "the visitor") + " to bet. The cards are dealt after the bet.";
    };

    /** Your cards: in the middle of the table; a hand of many cards grows to the right, away from its total. */
    SabaccTablePage.prototype.placeHand = function (area, boxes) {
        var size = this.sizes || WIDE;
        var overlap = this.overlapFor(boxes.length, size.hand, this.phone ? 14 : 22, size.handWidth);
        if (this.phone) {
            area.append(this.fan(boxes, overlap));
            return;
        }
        var width = HAND_CARD + (boxes.length - 1) * (HAND_CARD - overlap);
        area.append(this.fan(boxes, overlap).css({ position: "absolute", left: Math.max(HAND_LEFT, (STAGE_W - width) / 2) + "px" }));
    };

    SabaccTablePage.prototype.wildRange = function (v) {
        var rules = (v.table && v.table.rules) || "";
        var m = /value (\d+)–(\d+)/.exec(rules);
        return m ? m[1] + "–" + m[2] : "wild";
    };

    // ---- wild and clone values
    SabaccTablePage.prototype.isValuePrompt = function (d) {
        var text = d.text || "";
        return text.indexOf("Choose card to set sabacc value") === 0 || text.indexOf("Choose wild card value") === 0
            || text.indexOf("Choose card to clone value") === 0 || text.indexOf("Do you want use") === 0;
    };

    SabaccTablePage.prototype.pickCard = function (decision, card) {
        if (!decision || decision.type !== "CARD_SELECTION")
            return;
        if ((decision.text || "").indexOf("Choose card to set sabacc value") === 0)
            this.valuing = card.cardId;
        this.decide(decision.id, String(card.cardId));
    };

    SabaccTablePage.prototype.valuePanel = function (v, decision) {
        var that = this;
        var text = decision.text || "";
        var panel = $("<div class='sb-panel'></div>");
        var title = $("<div class='sb-panel-title'></div>");
        var body = $("<div class='sb-panel-body'></div>");
        panel.append(title).append(body);
        var actions = $("<div class='sb-panel-actions'></div>"), tap = this.phone ? "Tap" : "Click";
        if (text.indexOf("Choose card to set sabacc value") === 0) {
            title.text("Set your wild and clone cards");
            body.append($("<div class='sb-panel-line'></div>").text(((v.table || {}).bestValuesAid)
                ? tap + " a glowing card in your hand to set its value, or let the table pick the best values."
                : tap + " a glowing card in your hand to set its value."));
            // Wild cards are valued before clone cards, so a clone can copy a wild card's value
            body.append($("<div class='sb-panel-line sb-panel-hint'></div>").text("Wild cards come first. Then each clone card copies the value of a card you choose."));
        } else if (text.indexOf("Choose wild card value") === 0) {
            title.text("Choose this wild card's value");
            var p = decision.params, min = parseInt(p.min[0], 10), max = parseInt(p.max[0], 10);
            var row = $("<div class='sb-picker'></div>");
            for (var n = min; n <= max; n++) {
                (function (n) {
                    row.append($("<button type='button' class='sb-pick'></button>").text(n).bind("click", function () { that.decide(decision.id, String(n)); }));
                })(n);
            }
            body.append(row);
        } else if (text.indexOf("Choose card to clone value") === 0) {
            if (this.pendingClone != null) {
                var pending = this.pendingClone;
                this.pendingClone = null;
                this.decide(decision.id, String(pending));
                return panel;
            }
            title.text("Copy the value of which card?");
            var choices = decision.choices || [];
            var boxes = [], size = this.dealerFaceUp(v) || this.phone ? 60 : 70;
            panel.addClass("sb-panel-clone");
            for (var c = 0; c < choices.length; c++) {
                (function (card) {
                    var box = that.cardBox(card, size, { selectable: true, onSelect: function () { that.decide(decision.id, String(card.cardId)); } });
                    boxes.push(box);
                })(choices[c]);
            }
            body.append(this.fan(boxes, this.overlapFor(boxes.length, size, -14, (this.sizes || WIDE).pickWidth)).addClass("sb-clone-row"));
        } else {
            // "Do you want use X as a wild card?" / "Do you want use N as the clone card value?"
            var cloneAs = /^Do you want use (\S+) as the clone card value/.exec(text);
            var cloneChoices = [];
            if (cloneAs) {
                var handCards = ((v.punterHand || {}).cards) || [];
                var cloneSize = this.dealerFaceUp(v) || this.phone ? 60 : 70;
                for (var h = 0; h < handCards.length; h++) {
                    if (handCards[h].kind === "clone")
                        continue;
                    (function (card) {
                        cloneChoices.push(that.cardBox(card, cloneSize, { selectable: true, onSelect: function () {
                            that.pendingClone = card.cardId;
                            that.decide(decision.id, "1");
                        } }));
                    })(handCards[h]);
                }
            }
            if (cloneChoices.length) {
                // One click for either: the variant's own value, or a card to copy. No Yes or No to work out.
                title.text("This clone card counts as…");
                panel.addClass("sb-panel-clone sb-panel-clone-as");
                body.append($("<button type='button' class='sb-pick sb-clone-as'></button>").text(cloneAs[1]).attr("title", "Count it as " + cloneAs[1])
                    .bind("click", function () { that.decide(decision.id, "0"); }));
                body.append($("<div class='sb-clone-or'></div>").text("or the same as"));
                body.append(this.fan(cloneChoices, this.overlapFor(cloneChoices.length, cloneSize, -14, this.phone ? 190 : 400)).addClass("sb-clone-row"));
            } else {
                title.text(text.replace("Do you want use", "Use").replace(/<[^>]*>/g, ""));
                var results = decision.params.results || ["Yes", "No"];
                for (var i = 0; i < results.length; i++) {
                    (function (i) {
                        actions.append($("<button type='button' class='sb-btn" + (i === 0 ? " sb-btn-primary" : "") + "'></button>").text(results[i]).bind("click", function () { that.decide(decision.id, String(i)); }));
                    })(i);
                }
            }
        }
        // "Aid: Best values" is a table option (off by default): the table sets your values only if you chose it
        if ((v.table || {}).bestValuesAid)
            actions.append($("<button type='button' class='sb-btn'></button>").text("Best values").bind("click", function () { that.bestValues(); }));
        panel.append(actions);
        return panel;
    };

    SabaccTablePage.prototype.bestValues = function () {
        var that = this;
        this.$(".sb-centre button").attr("disabled", "disabled");
        $.ajax({
            type: "POST",
            url: GEMP_SERVER + "/sabacc/view/" + encodeURIComponent(this.gameId) + "/best",
            data: { participantId: getUrlParam("participantId") },
            dataType: "json",
            complete: function () { that.refresh(); }
        });
    };

    // ---- controls (bottom right)
    /** The one bet a scripted hand takes (the prologue's coach asks for it, the server refuses any other), or null: bet as you like. */
    SabaccTablePage.prototype.exactBet = function (v, decision) {
        var step = v && v.prologue && v.prologue.step;
        if (!step || step["do"] !== "bet" || step.answer == null || !decision || (decision.text || "").indexOf(BET_TEXT) < 0)
            return null;
        var answer = step.answer === "all" ? ((decision.params || {}).max || [])[0] : step.answer;
        var amount = parseInt(answer, 10);
        return amount > 0 ? amount : null;
    };

    SabaccTablePage.prototype.defaultBet = function (decision) {
        var p = decision.params || {};
        var max = parseInt((p.max || ["1"])[0], 10);
        var min = 1;
        var m = /\((\d+) to (\d+)/.exec(decision.text || "");
        if (m)
            min = parseInt(m[1], 10);
        // the last bet: at this table, else at the one before
        return this.view && this.view.bet ? Math.max(min, Math.min(max, this.view.bet)) : LastBet.get(this.betGame(), min, max);
    };

    /** Credits and for-fun points are remembered apart. */
    SabaccTablePage.prototype.betGame = function () {
        return this.view && this.view.currency === "points" ? "sabacc.fun" : "sabacc";
    };

    SabaccTablePage.prototype.drawControls = function (v, decision) {
        var that = this;
        var box = this.$(".sb-controls").empty();
        var balance = $("<div class='sb-balance'></div>");
        if (v.role === "punter")
            balance.append(this.moneyIcon(v.balance, v.currency));
        else if (v.role === "spectator")
            balance.attr("title", v.punter || "").append($("<div></div>").text("You are watching " + this.playerName(v)))
                .append($("<div class='sb-watch-money'></div>").text((v.campaign ? "Purse: " : "Has ") + this.money(v.balance || 0, v.currency)
                    + (v.bet && v.handInProgress ? " · this bet: " + this.money(v.bet, v.currency) : "")));
        box.append(balance);
        if (v.finished || v.role !== "punter")
            return;
        var showLast = !v.handInProgress && v.lastResult && v.lastResult.hand === v.hand;
        if (showLast && v.lastResult.change)
            balance.prepend($("<span class='sb-change'></span>").addClass(v.lastResult.change > 0 ? "sb-up" : "sb-down")
                .text((v.lastResult.change > 0 ? "+" : "−") + Math.abs(v.lastResult.change).toLocaleString() + " this hand · "));
        if (!decision) {
            box.append($("<div class='sb-wait'></div>").text(v.handInProgress ? ((v.table && v.table.dealer) || "The dealer") + " is playing…" : v.table && v.table.people && v.phase === "bet" ? v.table.dealer + " bets this time…" : ""));
            this.leaveHandler = null;
            return;
        }
        var text = decision.text || "";
        if (text.indexOf(BET_TEXT) >= 0) {
            var p = decision.params, max = parseInt(p.max[0], 10);
            var m = /\((\d+) to (\d+)/.exec(text), min = m ? parseInt(m[1], 10) : 1;
            var exact = this.exactBet(v, decision);
            if (exact)
                this.betDraft = null;
            // A bet kept from the hand before never stands over what this hand allows (a dealer's last credits)
            if (this.betDraft)
                this.betDraft = Math.max(min, Math.min(max, this.betDraft));
            var current = exact || this.betDraft || this.defaultBet(decision);
            // One exact bet: a plain read-only box, which has no arrows and takes no wheel, keys or typing
            var input = exact ? $("<input type='text' class='sb-bet-box sb-bet-locked' readonly='readonly' tabindex='-1' aria-label='Bet'>").val(exact.toLocaleString())
                : $("<input type='number' class='sb-bet-box' aria-label='Bet'>").attr({ min: min }).val(current);
            // Too much is put right at once, and the dealer (or the table) says why. No max on the box, so its arrow
            // can ask for one credit too many
            if (!exact) input.bind("input change", function (e) {
                var typed = parseInt(input.val(), 10);
                if (typed > max) {
                    typed = max;
                    input.val(max);
                    that.tooMuch(max);
                } else if (e.type === "change" && !(typed >= min)) {
                    typed = min;
                    input.val(min);
                }
                that.betDraft = typed || null;
                that.drawCentre(that.view, decision);
            });
            var chips = $("<div class='sb-quick'></div>");
            var limit = v.table && v.table.maxBet;
            var amounts = [[5, "5"], [10, "10"], [25, "25"], [50, "50"], [Math.floor(max / 2), "Half"], [max, limit && max === limit ? "Max" : "All"]];
            var seen = {};
            for (var i = 0; i < amounts.length; i++) {
                (function (amount, label) {
                    if (amount < min || amount > max || seen[amount])
                        return;
                    seen[amount] = true;
                    chips.append($("<button type='button' class='sb-chip-btn'></button>").text(label).attr("disabled", exact ? "disabled" : null)
                        .toggleClass("sb-chip-on", !exact && amount === current)
                        .bind("click", function () { that.betDraft = amount; input.val(amount); that.drawControls(that.view, decision); that.drawCentre(that.view, decision); }));
                })(amounts[i][0], amounts[i][1]);
            }
            box.append(chips);
            var row = $("<div class='sb-row'></div>").append(input);
            var lastBet = showLast && v.bet ? v.bet : null;
            var deal = $("<button type='button' class='sb-btn sb-btn-primary sb-btn-wide'></button>")
                .text(!exact && lastBet && lastBet === current ? "Same bet (" + lastBet + ")" : "Deal")
                .bind("click", function () {
                    if (exact) { // a scripted bet is not what this player likes to bet: LastBet doesn't keep it
                        that.decide(decision.id, String(exact));
                        return;
                    }
                    var bet = parseInt(input.val(), 10);
                    bet = isNaN(bet) ? min : Math.max(min, Math.min(max, bet));
                    that.betDraft = bet;
                    LastBet.set(that.betGame(), bet);
                    that.decide(decision.id, String(bet));
                });
            row.append(deal);
            box.append(row);
            this.leaveHandler = function () { that.decide(decision.id, "0"); };
            return;
        }
        if (text.indexOf("Do you want to draw another sabacc card") === 0) {
            var results = decision.params.results || ["Yes", "No"];
            var yes = 0, no = 1;
            for (var r = 0; r < results.length; r++) {
                if (/^yes$/i.test(results[r])) yes = r;
                if (/^no$/i.test(results[r])) no = r;
            }
            box.append($("<div class='sb-ask'></div>").text("Draw another card?"));
            box.append($("<div class='sb-row'></div>")
                .append($("<button type='button' class='sb-btn sb-btn-primary sb-btn-mid'>Draw</button>").bind("click", function () { that.decide(decision.id, String(yes)); }))
                .append($("<button type='button' class='sb-btn sb-btn-mid'>Stand</button>").bind("click", function () { that.decide(decision.id, String(no)); })));
            return;
        }
        if (text.indexOf("Call the cheat?") === 0) {
            // Close any open sheet so the dealer's cards are immediately visible and tappable (#1961)
            if (this.sheetOpen)
                this.sheet(null);
            // Tap the card that just switched, in a short window (Bill, 28 Dec 2026); the button does the same
            var dealerName = (v.table && v.table.dealer) || "The dealer";
            var swap = v.lastResult && v.lastResult.swap;
            if (swap) {
                var left = that.armCheatTap(decision, swap.index);
                box.append(this.cheatPrompt(decision));
                box.find(".sb-call-clock > div").css({ animationDuration: SabaccTablePage.CHEAT_MS + "ms",
                    animationDelay: (left - SabaccTablePage.CHEAT_MS) + "ms", animationPlayState: "running" });
            } else {
                box.append($("<div class='sb-ask sb-call-ask'></div>").text(dealerName + "'s hands moved a little too quickly…"));
                box.append($("<div class='sb-call-note'></div>").text("Right: the hand is yours. Wrong: you lose your bet again."));
                box.append($("<div class='sb-row'></div>")
                    .append($("<button type='button' class='sb-btn sb-btn-primary sb-btn-mid sb-call-btn'>Call the cheat!</button>").bind("click", function () { that.decide(decision.id, "0"); }))
                    .append($("<button type='button' class='sb-btn sb-btn-mid'>Let it go</button>").bind("click", function () { that.decide(decision.id, "1"); })));
            }
            return;
        }
        if (this.isValuePrompt(decision))
            return;
        // Anything else the engine asks: a plain prompt with its choices
        box.append(this.genericPrompt(decision));
    };

    /** How long the punter has to call the cheat once the card has changed in front of them. */
    SabaccTablePage.CHEAT_MS = 8000;

    /**
     * The punter taps the switched card (or the button), or the seconds run out and the hand is lost. The seconds belong
     * to the question, not to the drawing: the table drawing itself again neither restarts nor stretches them.
     */
    SabaccTablePage.prototype.armCheatTap = function (decision, index) {
        var that = this;
        var now = new Date().getTime();
        if (!this.cheatCall || this.cheatCall.id !== decision.id)
            this.cheatCall = { id: decision.id, until: now + SabaccTablePage.CHEAT_MS };
        this.markCheatCards(decision, index);
        clearTimeout(this.cheatTapTimer);
        this.cheatTapTimer = setTimeout(function () { that.decide(decision.id, "1"); }, Math.max(0, this.cheatCall.until - now));
        return this.cheatCall.until - now;
    };

    /** What to do about the card that changed, the seconds left (still until the table asks) and the button. */
    SabaccTablePage.prototype.cheatPrompt = function (decision) {
        var that = this;
        return $("<div class='sb-call-prompt'></div>")
            .append("<div class='sb-ask sb-call-ask sb-call-now' role='alert'>He cheated! Tap the card that changed!</div>")
            .append("<div class='sb-call-clock' aria-hidden='true'><div></div></div>")
            .append($("<div class='sb-row'></div>").append($("<button type='button' class='sb-btn sb-btn-primary sb-btn-mid sb-call-btn'>Call the cheat!</button>")
                .bind("click", function () { that.decide(decision.id, "0"); })));
    };

    /**
     * Makes the changed card the one thing to touch. It answers as the finger lands: a tap that waits for the finger to
     * lift again is lost when the table draws itself in between. Another card only shakes its head.
     */
    SabaccTablePage.prototype.markCheatCards = function (decision, index) {
        var that = this;
        this.$(".sb-opponent-cards [data-dealer-card]").each(function () {
            var box = $(this), changed = Number(box.attr("data-dealer-card")) === index;
            box.addClass("sb-cheat-target").toggleClass("sb-cheat-changed", changed).removeAttr("data-big-card");
            if (changed && !box.children(".sb-cheat-tap").length)
                box.append("<div class='sb-cheat-tap' aria-hidden='true'>TAP!</div>");
            box.unbind(".cheat").bind("pointerdown.cheat click.cheat", function (e) {
                e.preventDefault();
                e.stopPropagation();
                if (changed)
                    that.decide(decision.id, "0");
                else {
                    box.removeClass("sb-cheat-wrong");
                    setTimeout(function () { box.addClass("sb-cheat-wrong"); }, 20);
                }
            });
        });
    };

    SabaccTablePage.prototype.genericPrompt = function (decision) {
        var that = this;
        var wrap = $("<div class='sb-generic'></div>").append($("<div class='sb-ask'></div>").text((decision.text || "").replace(/<[^>]*>/g, "")));
        var p = decision.params || {};
        if (decision.type === "MULTIPLE_CHOICE") {
            var results = p.results || [];
            for (var i = 0; i < results.length; i++)
                (function (i) { wrap.append($("<button type='button' class='sb-btn'></button>").text(results[i]).bind("click", function () { that.decide(decision.id, String(i)); })); })(i);
        } else if (decision.type === "INTEGER") {
            var input = $("<input type='number' class='sb-bet-box'>").val((p.defaultValue || p.min || ["0"])[0]);
            wrap.append(input).append($("<button type='button' class='sb-btn sb-btn-primary'>OK</button>").bind("click", function () { that.decide(decision.id, String(input.val())); }));
        } else {
            wrap.append($("<button type='button' class='sb-btn'>Done</button>").bind("click", function () { that.decide(decision.id, ""); }));
        }
        return wrap;
    };

    // Prompts that mean nothing at a sabacc table are answered here, so the table never stalls on them
    SabaccTablePage.prototype.autoAnswer = function (d) {
        if (this.view.role !== "punter")
            return false;
        var p = d.params || {};
        if (d.type === "CARD_ACTION_CHOICE") {
            this.decide(d.id, "");
            return true;
        }
        if (d.type === "ACTION_CHOICE" && p.actionId && p.actionId.length) {
            this.decide(d.id, p.actionId[0]);
            return true;
        }
        if ((d.type === "ARBITRARY_CARDS" || d.type === "CARD_SELECTION") && !this.isValuePrompt(d)
                && parseInt((p.min || ["0"])[0], 10) === 0) {
            this.decide(d.id, "");
            return true;
        }
        return false;
    };

    SabaccTablePage.prototype.money = function (amount, currency) {
        var n = Number(amount || 0);
        var unit = currency || "credits";
        if (Math.abs(n) === 1)
            unit = unit.replace(/s$/, "");
        return n.toLocaleString() + " " + unit;
    };

    // An amount on its own is shown with the coin; sentences keep the word from money().
    SabaccTablePage.prototype.moneyIcon = function (amount, currency) {
        var shown = $("<span></span>");
        if (/^credits?$/i.test(currency || "credits") && typeof creditIconHtml === "function")
            return shown.text(Number(amount || 0).toLocaleString()).append(creditIconHtml());
        return shown.text(this.money(amount, currency));
    };

    // ---- the dealer's lines
    /** The player asks to bet more than this hand allows: the dealer minds if it's their last credits, else the table says so. */
    SabaccTablePage.prototype.tooMuch = function (max) {
        var v = this.view || {}, c = v.campaign || {};
        var lines = c.overBank || [];
        if (c.bankLeft === max && lines.length) {
            // A different line each time, starting anywhere
            this.overBankAt = this.overBankAt == null ? Math.floor(Math.random() * lines.length) : this.overBankAt + 1;
            var line = lines[this.overBankAt % lines.length];
            this.showSay(line.say, line.means, line.mood);
            return;
        }
        this.toast(v.balance != null && max >= v.balance ? "That's all you have: " + this.money(max, v.currency) + "."
            : "The most you can bet here is " + this.money(max, v.currency) + ".");
    };

    SabaccTablePage.prototype.drawSay = function (v) {
        var says = v.says || [];
        if (!says.length)
            return;
        var latest = says[says.length - 1];
        if (latest.id <= this.lastSayId)
            return;
        this.lastSayId = latest.id;
        if (latest.ageMs > 8000)
            return;
        this.showSay(latest.text, latest.translation, latest.mood);
    };

    /** The dealer's words in the bubble, with the face to match. */
    SabaccTablePage.prototype.showSay = function (text, translation, mood) {
        var bubble = this.$(".sb-bubble");
        mood = mood || "neutral";
        var moods = "sb-mood-happy sb-mood-angry sb-mood-neutral sb-mood-smug sb-mood-bored sb-mood-surprised";
        bubble.removeClass(moods).addClass("sb-mood-" + mood);
        // The dealer's face moves with the line: an angry shake, a happy bounce, a smug lean, a bored sag, a start
        var face = this.$(".sb-opponent");
        face.removeClass(moods);
        if (face.length && face[0].offsetWidth >= 0) // restart the animation
            face.addClass("sb-mood-" + mood);
        bubble.find(".sb-bubble-text").text(text);
        bubble.find(".sb-bubble-means").text(translation || "");
        bubble.stop(true, true).fadeIn(200);
        clearTimeout(this.sayTimer);
        this.sayTimer = setTimeout(function () { bubble.fadeOut(400); }, 5500);
    };

    // ---- music: a speaker button and a volume slider (0 is off). The volume and the mute are kept in this browser
    // for every table; the first visit plays at full volume. If the browser blocks sound until the page is used,
    // the music starts on the first click or key.
    SabaccTablePage.prototype.startMusic = function () {
        var that = this;
        var box = this.$(".sb-music");
        var button = box.find(".sb-music-btn");
        var slider = box.find(".sb-volume");
        var audio = new Audio("audio/sabacc-song.m4a");
        audio.loop = true;
        this.audio = audio;
        var volume = 100, muted = false;
        try {
            var saved = window.localStorage.getItem("sabaccVolume");
            if (saved !== null && !isNaN(parseInt(saved, 10)))
                volume = Math.max(0, Math.min(100, parseInt(saved, 10)));
            muted = window.localStorage.getItem("sabaccMuted") === "1" || (saved === null && window.localStorage.getItem("sabaccMusic") === "off");
        } catch (e) { }
        var save = function () {
            try {
                window.localStorage.setItem("sabaccVolume", String(volume));
                window.localStorage.setItem("sabaccMuted", muted ? "1" : "0");
            } catch (err) { }
        };
        var level = function () { return muted ? 0 : volume; };
        var waitingForClick = false;
        var show = function () {
            var on = level() > 0;
            box.toggleClass("sb-music-off", !on);
            button.html(on ? SPEAKER_ON : SPEAKER_OFF)
                .attr("aria-label", on ? "Mute the music" : "Play the music")
                .attr("title", on ? (audio.paused ? "Music: click anywhere to start" : "Music: " + volume + "%") : "Music: off");
            slider.val(level());
        };
        var play = function () {
            audio.volume = level() / 100;
            if (level() === 0) {
                audio.pause();
                show();
                return;
            }
            var p = audio.play();
            if (p && p.then)
                p.then(show, function () {
                    show();
                    if (waitingForClick)
                        return;
                    waitingForClick = true;
                    $(document).one("click keydown", function () {
                        waitingForClick = false;
                        if (level() > 0 && audio.paused)
                            audio.play().then(show, show);
                    });
                });
            show();
        };
        button.bind("click", function (e) {
            e.stopPropagation();
            if (level() > 0)
                muted = true;
            else {
                muted = false;
                if (volume === 0)
                    volume = 100;
            }
            save();
            play();
        });
        slider.bind("input change", function (e) {
            e.stopPropagation();
            volume = parseInt(slider.val(), 10) || 0;
            muted = false;
            save();
            play();
        });
        slider.bind("click", function (e) { e.stopPropagation(); });
        this.musicLevel = level;
        play();
    };

    var SPEAKER_ON = "<svg width='18' height='18' viewBox='0 0 24 24' aria-hidden='true'><path fill='currentColor' d='M4 9h4l5-4v14l-5-4H4z'/>"
        + "<path fill='none' stroke='currentColor' stroke-width='2' stroke-linecap='round' d='M16 9a4 4 0 0 1 0 6M18.5 6.5a7.5 7.5 0 0 1 0 11'/></svg>";
    var SPEAKER_OFF = "<svg width='18' height='18' viewBox='0 0 24 24' aria-hidden='true'><path fill='currentColor' d='M4 9h4l5-4v14l-5-4H4z'/>"
        + "<path fill='none' stroke='currentColor' stroke-width='2' stroke-linecap='round' d='M16.5 9.5l5 5M21.5 9.5l-5 5'/></svg>";

    // ---- chat, players, options
    SabaccTablePage.prototype.startChat = function () {
        var that = this;
        var playerListener = function (players) {
            var box = $("#playersInRoomBox").empty();
            for (var i = 0; i < players.length; i++)
                box.append($("<div class='sb-player'></div>").text(players[i]));
            that.$(".sb-tab[data-tab='players']").text("Players (" + players.length + ")");
        };
        this.chatBox = new ChatBoxUI("Game" + this.gameId, $("#chatBox"), GEMP_SERVER, false, playerListener, false, false, [], false);
        this.chatBox.chatUpdateInterval = 3000;
        this.chatBox.beginGameChat();
        var append = this.chatBox.appendMessage;
        this.chatBox.appendMessage = function (message, kind) {
            if (that.phone && that.sheetOpen !== "chat" && /^chatMessage/.test(kind))
                that.$(".sb-open-chat").addClass("sb-unread");
            return append.apply(this, arguments);
        };
        this.flushLines();
    };

    SabaccTablePage.prototype.viewModeGroup = function () {
        var that = this;
        var wrap = $("<div class='sb-view-group' role='group' aria-label='Table view'></div>");
        var choices = [["auto", "Automatic"], ["mobile", "Mobile"], ["desktop", "Desktop"]];
        for (var i = 0; i < choices.length; i++) {
            (function (id, label) {
                wrap.append($("<button type='button' class='sb-view-opt'></button>")
                    .attr("data-view-mode", id).text(label)
                    .bind("click", function () { that.setViewMode(id); }));
            })(choices[i][0], choices[i][1]);
        }
        return wrap;
    };

    SabaccTablePage.prototype.drawOptions = function () {
        var pane = this.$(".sb-pane-options").empty();
        pane.append($("<div class='sb-option-label'></div>").text("View (saved for Sabacc on this device)"));
        pane.append(this.viewModeGroup());
        pane.append($("<div class='sb-option-note sb-not-phone'></div>").text("Music: use the speaker and the slider at the top right. Slide to 0 for no music. Your volume is remembered for every table in this browser."));
        pane.append($("<div class='sb-option-note sb-only-phone'></div>").text("Music and table controls are in Menu at the top right."));
        pane.append($("<a class='sb-option-link' href='hall.html'>Back to the Hall</a>"));
        this.syncViewControls();
    };

    SabaccTablePage.prototype.drawMenuSheet = function () {
        var that = this;
        var menu = this.$(".sb-menu-sheet").empty();
        var head = $("<div class='sb-menu-head'></div>")
            .append($("<span class='sb-menu-title'>Table menu</span>"))
            .append($("<button type='button' class='sb-menu-close' aria-label='Close menu'>Close</button>").bind("click", function () { that.sheet(null); }));
        menu.append(head);

        var body = $("<div class='sb-menu-body'></div>");
        body.append($("<div class='sb-menu-sec-title'>View (Sabacc on this device)</div>"));
        body.append(this.viewModeGroup());

        body.append($("<div class='sb-menu-sec-title'>Music</div>"));
        var musicRow = $("<div class='sb-menu-music'></div>");
        var isMuted = this.audio ? (this.audio.muted || this.audio.volume === 0 || this.audio.paused) : false;
        var muteBtn = $("<button type='button' class='sb-btn sb-menu-btn'></button>")
            .text(isMuted ? "Play music" : "Mute music")
            .bind("click", function () {
                that.$(".sb-music-btn").trigger("click");
                that.drawMenuSheet();
            });
        var volVal = this.$(".sb-volume").val() || "100";
        var volSlider = $("<input type='range' class='sb-menu-volume' min='0' max='100' step='5' aria-label='Music volume'>").val(volVal)
            .bind("input change", function () {
                that.$(".sb-volume").val($(this).val()).trigger("input");
            });
        musicRow.append(muteBtn).append(volSlider);
        body.append(musicRow);

        var actions = $("<div class='sb-menu-actions'></div>");
        var v = this.view || {};
        var isPrologue = !!(v.prologue && !v.prologue.lastStand);
        if (isPrologue && typeof this.skipPrologue === "function") {
            actions.append($("<button type='button' class='sb-btn sb-menu-btn'>Skip prologue</button>").bind("click", function () {
                that.sheet(null);
                that.skipPrologue();
            }));
        } else {
            var leaveText = this.$(".sb-leave").text() || "Leave table";
            var leaveBtn = $("<button type='button' class='sb-btn sb-menu-btn'></button>").text(leaveText)
                .attr("disabled", v.handInProgress && v.role === "punter" && !v.finished && !(v.table || {}).people ? "disabled" : null)
                .bind("click", function () {
                    that.sheet(null);
                    that.$(".sb-leave").trigger("click");
                });
            actions.append(leaveBtn);
            if (v.handInProgress && v.role === "punter" && !v.finished && !(v.table || {}).people)
                actions.append($("<div class='sb-menu-note'>You can leave after this hand.</div>"));
        }
        body.append(actions);
        menu.append(body);
        this.syncViewControls();
    };

    SabaccTablePage.prototype.bindChrome = function () {
        var that = this;
        this.$(".sb-tab[data-tab]").bind("click", function () {
            var tab = $(this).attr("data-tab");
            that.$(".sb-tab[data-tab]").removeClass("sb-tab-on");
            $(this).addClass("sb-tab-on");
            that.$(".sb-pane").hide();
            that.$(".sb-pane-" + tab).show();
            if (that.chatHidden && !that.phone) that.toggleChat();
        });
        this.$(".sb-chat-min").bind("click", function () { that.toggleChat(); });
        this.$(".sb-open-rules").bind("click", function () { that.sheet(that.sheetOpen === "rules" ? null : "rules"); });
        this.$(".sb-open-chat").bind("click", function () { that.sheet(that.sheetOpen === "chat" ? null : "chat"); });
        this.$(".sb-open-menu").bind("click", function () { that.sheet(that.sheetOpen === "menu" ? null : "menu"); });
        this.$(".sb-view-switch").bind("click", function () { that.setViewMode("desktop"); });
        $(".sb-mobile-return").unbind("click.viewmode").bind("click.viewmode", function () { that.setViewMode("mobile"); });
        this.$(".sb-opponent").bind("click", function () { that.openPortraitZoom(); })
            .bind("keydown", function (e) { if (e.keyCode === 13 || e.keyCode === 32) { e.preventDefault(); that.openPortraitZoom(); } });
        $(".sb-portrait-zoom").unbind("click.zoom").bind("click.zoom", function () { that.closePortraitZoom(); });
        $(".sb-portrait-zoom-close").unbind("click.zoom").bind("click.zoom", function (e) { e.stopPropagation(); that.closePortraitZoom(); });
        document.addEventListener("keydown", function (e) {
            if (e.keyCode === 27) {
                if ($(".sb-portrait-zoom").is(":visible"))
                    that.closePortraitZoom();
                else if (that.phone && that.sheetOpen)
                    that.sheet(null);
            }
        });
        this.$(".sb-leave").bind("click", function () {
            var v = that.view || {};
            if (v.role !== "punter" || v.finished) {
                window.location.href = window.Visitor ? Visitor.hall() : "hall.html";
                return;
            }
            if (v.table && v.table.people && (v.handInProgress || !that.leaveHandler)) {
                // The other one is thinking, or has gone: nobody has to wait for them
                if (window.confirm("Leave the table now? " + v.table.dealer + " wins it."))
                    $.ajax({ type: "POST", url: GEMP_SERVER + "/game/" + encodeURIComponent(that.gameId) + "/concede", data: { participantId: getUrlParam("participantId") } });
                return;
            }
            if (v.handInProgress)
                return;
            if (that.leaveHandler)
                that.leaveHandler();
        });
    };

    // ---- a card seen large, as in GEMP's other games (CardInfoDialog): right-click it, or hold a finger on it
    SabaccTablePage.prototype.bindBigCard = function () {
        var that = this;
        var stage = document.getElementById("sabacc-stage");
        // First: it keeps the phone's own menu for a held picture from the listener below
        CardAccess.installHold(stage, "[data-big-card]", function (card) { that.openBigCard(card); });
        stage.addEventListener("contextmenu", function (e) {
            var card = $(e.target).closest("[data-big-card], .sb-card-box, .sb-shoe-stack");
            if (!card.length)
                return;
            // Also on a face-down card: nothing opens there, not even the browser's menu, which could name the picture
            e.preventDefault();
            if (card.is("[data-big-card]"))
                that.openBigCard(card);
        });
        // Open: the next click, right-click or Escape closes it, and does nothing else on the table
        var isOpen = function () { return that.bigCard && that.bigCard.isOpen(); };
        var swallow = function (e) {
            e.preventDefault();
            e.stopPropagation();
        };
        // The dialog's swipes take the taps on it, so no click comes of them: a tap closes it here. The finger that
        // opened it went down before it was open, and letting that one go closes nothing.
        var tap = null;
        document.addEventListener("touchstart", function (e) {
            tap = isOpen() && e.touches.length === 1 && !$(e.target).closest(".card-info-footer a").length ? e.touches[0] : null;
            // Closing is all this tap does: a card under it must not count it as the start of a hold
            if (tap && $(e.target).closest("#sabacc-stage").length)
                e.stopPropagation();
        }, true);
        document.addEventListener("touchend", function (e) {
            var end = e.changedTouches[0];
            if (!tap || !isOpen() || Math.abs(end.clientX - tap.clientX) + Math.abs(end.clientY - tap.clientY) > 15)
                return;
            swallow(e);
            that.bigCard.close();
        }, { capture: true, passive: false });
        document.addEventListener("click", function (e) {
            if (!isOpen() || $(e.target).closest("#card-info-slider, .card-info-footer a").length)
                return;
            swallow(e);
            that.bigCard.mouseUp(); // closes, unless the size slider was being dragged
        }, true);
        document.addEventListener("contextmenu", function (e) {
            if (!isOpen())
                return;
            swallow(e);
            // A held finger opened it, and the browser's menu event for that same finger comes after
            if (e.pointerType !== "touch" && new Date().getTime() - that.bigCardAt > 300)
                that.bigCard.close();
        }, true);
        document.addEventListener("keydown", function (e) {
            if (isOpen() && e.keyCode === 27) {
                swallow(e);
                that.bigCard.close();
            }
        }, true);
        $(window).bind("resize", function () { if (isOpen()) that.placeBigCard(); });
    };

    SabaccTablePage.prototype.openBigCard = function (elem) {
        var that = this;
        var card = new Card(elem.attr("data-big-card"));
        if (!card.imageUrl)
            return;
        if (!this.bigCard)
            this.bigCard = new CardInfoDialog(window.innerWidth, window.innerHeight);
        this.bigCardAt = new Date().getTime();
        this.bigCard.infoDialog.dialog("option", "title", elem.attr("data-big-title") || "Card");
        this.placeBigCard();
        this.bigCard.showCard(card);
        // The view doesn't say which cards lie on their side (locations); their picture does
        var picture = new Image();
        picture.onload = function () {
            if (picture.naturalWidth > picture.naturalHeight && that.bigCard.card === card) {
                card.blueprintHorizontal = true;
                that.bigCard.resize();
            }
        };
        picture.src = card.imageUrl;
    };

    /** In the middle of the window; on a narrow one as wide as it. */
    SabaccTablePage.prototype.placeBigCard = function () {
        this.bigCard.area = { left: 0, top: 0, width: window.innerWidth, height: window.innerHeight };
        this.bigCard.infoDialog.addClass("card-info-placed"); // cardDetails.css leaves its place to area
        this.bigCard.stack(window.innerWidth < 700);
    };

    SabaccTablePage.prototype.openPortraitZoom = function () {
        // Not over a cheat being played or called: a quick tap beside the card must not cover it
        if (this.showdownBusy || this.$(".sb-cheat-changed").length)
            return;
        var src = this.$(".sb-portrait").attr("src");
        if (!src)
            return;
        var name = this.$(".sb-name").text() || "";
        $(".sb-portrait-zoom-img").attr({ src: src, alt: name });
        $(".sb-portrait-zoom-name").text(name);
        $(".sb-portrait-zoom").fadeIn(140);
    };

    SabaccTablePage.prototype.closePortraitZoom = function () {
        $(".sb-portrait-zoom").fadeOut(120);
    };

    SabaccTablePage.prototype.toggleChat = function () {
        if (this.phone) {
            this.sheet(null);
            return;
        }
        this.chatHidden = !this.chatHidden;
        this.$(".sb-chat").toggleClass("sb-chat-hidden", this.chatHidden);
        this.$(".sb-chat-min").text(this.chatHidden ? "+" : "–").attr("aria-label", this.chatHidden ? "Show chat" : "Hide chat");
    };

    SabaccTablePage.prototype.toast = function (text) {
        var t = $("<div class='sb-toast'></div>").text(text);
        $("#sabacc-stage").append(t);
        setTimeout(function () { t.fadeOut(400, function () { t.remove(); }); }, 2500);
    };

    /** How a table of two people ended. Who got up early gives it to the other, whatever the points say. */
    SabaccTablePage.prototype.peopleEnd = function (v, net) {
        var mine = v.won === v.punter, them = v.table.dealer;
        var left = mine ? net <= 0 : net >= 0;
        return { title: v.role !== "punter" ? v.won + " wins the table" : mine ? "You win the table" : them + " wins the table",
            line: left && v.role === "punter" ? (mine ? them + " left the table." : "You left the table.") : null };
    };

    SabaccTablePage.prototype.showClosed = function (v) {
        if (this.closedShown)
            return;
        this.closedShown = true;
        this.closedForGood = true;
        var net = (v.balance || 0) - (v.startingBalance || 0);
        var overlay = this.$(".sb-overlay").empty().show();
        var card = $("<div class='sb-closed'></div>");
        card.append($("<div class='sb-closed-title'></div>").text("The table is closed"));
        if (v.role === "punter")
            card.append($("<div class='sb-closed-line'></div>").text(net > 0 ? "You leave " + this.money(net, v.currency) + " up." : net < 0 ? "You leave " + this.money(-net, v.currency) + " down." : "You leave even."));
        else if (v.closedReason)
            card.append($("<div class='sb-closed-line'></div>").text(v.closedReason));
        if ((v.table || {}).people) {
            var says = this.peopleEnd(v, net);
            card.find(".sb-closed-title").text(says.title);
            if (says.line)
                card.find(".sb-closed-line").text(says.line);
            if (v.role === "punter")
                card.append($("<a class='sb-btn sb-btn-primary'>Play again</a>").attr("href", "friend.html?again=" + encodeURIComponent(this.gameId)));
            card.append(" <a class='sb-btn' href='minigames.html'>More minigames</a>");
        } else
            card.append($("<a class='sb-btn sb-btn-primary' href='hall.html'>Back to the Hall</a>"));
        if (window.Visitor && !v.campaign && !v.prologue)
            Visitor.ending(card, "sabacc");
        overlay.append(card);
    };

    SabaccTablePage.prototype.openElsewhere = function () {
        if (this.closedForGood)
            return;
        this.fatal("This table is open in another window.");
        var back = this.$(".sb-overlay .sb-closed a").removeClass("sb-btn-primary");
        var here = $("<button type='button' class='sb-btn sb-btn-primary sb-play-here'>Play here instead</button>");
        // Reopening the page opens a fresh session for this window; the other window is the one let go then
        here.bind("click", function () { window.location.reload(); });
        back.before(here);
    };

    SabaccTablePage.prototype.fatal = function (text) {
        this.closedForGood = true;
        var overlay = this.$(".sb-overlay").empty().show();
        overlay.append($("<div class='sb-closed'></div>").append($("<div class='sb-closed-title'></div>").text(text))
            .append($("<a class='sb-btn sb-btn-primary' href='hall.html'>Back to the Hall</a>")));
    };

    return SabaccTablePage;
})();

$(document).ready(function () {
    new SabaccTablePage().start();
});
