// The sabacc table page (swccg-guild/work#89). A sabacc table is a GEMP game: this page keeps the normal game
// connection (decisions, spectators, chat) and draws the table from /sabacc/view, which says what this viewer
// may see. You sit across from the dealer in their lair; the centre of the table is where the hand happens.
var SabaccTablePage = (function () {
    var STAGE_W = 1440, STAGE_H = 900;
    var BET_TEXT = "choose your bet";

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
        this.$ = function (sel) { return $(sel, "#sabacc-stage"); };
    }

    SabaccTablePage.prototype.start = function () {
        var that = this;
        this.fit();
        $(window).bind("resize", function () { that.fit(); });
        this.bindChrome();
        this.comm.startGameSession(function (xml) {
            that.readChannel(xml);
            that.startChat();
            that.refresh();
            that.poll();
        }, this.gameErrorMap());
    };

    // ---- layout: the 1440x900 stage, scaled to the window
    SabaccTablePage.prototype.fit = function () {
        var w = $(window).width(), h = $(window).height();
        var scale = Math.min(w / STAGE_W, h / STAGE_H);
        $("#sabacc-stage").css({
            transform: "scale(" + scale + ")",
            left: Math.max(0, (w - STAGE_W * scale) / 2) + "px",
            top: Math.max(0, (h - STAGE_H * scale) / 2) + "px"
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
            if (/^Hand \d+:|wins sabacc game|\u00ab|is a draw|now has|Sabacc table|wins double|perfect sabacc|leaves the table|move a little too quickly|palmed/.test(text)
                    && !/initiates|draws a card|puts .* on Used Pile|choose/.test(text))
                pending.push(text);
        }
        this.pendingLines = pending;
        this.flushLines();
    };

    SabaccTablePage.prototype.flushLines = function () {
        if (!this.chatBox || !this.pendingLines)
            return;
        for (var i = 0; i < this.pendingLines.length; i++)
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
            "409": function () { that.fatal("This table is open in another window."); },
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
                that.view = view;
                that.draw();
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

    // ---- drawing
    SabaccTablePage.prototype.draw = function () {
        var v = this.view;
        if (!v)
            return;
        var t = v.table || {};
        if (!this.dressed)
            this.dress(t);
        var decision = v.decision && String(v.decision.id) !== String(this.answeredDecisionId) ? v.decision : null;
        if (decision && this.autoAnswer(decision))
            return;
        this.drawOpponent(v, decision);
        this.drawCentre(v, decision);
        this.drawMyHand(v, decision);
        this.drawControls(v, decision);
        this.drawSay(v);
        this.$(".sb-leave").attr("disabled", v.handInProgress ? "disabled" : null)
            .attr("title", v.handInProgress ? "You can leave after this hand" : "");
        if (v.role === "spectator")
            this.$(".sb-leave").text("Back to the Hall");
        if (v.finished)
            this.showClosed(v);
    };

    SabaccTablePage.prototype.dress = function (t) {
        this.dressed = true;
        document.title = (t.variant ? t.variant + " Sabacc" : "Sabacc") + (t.dealer ? " with " + t.dealer : "");
        if (t.background)
            this.$(".sb-scene").css("background-image", "url('" + t.background + "')");
        if (t.portrait)
            this.$(".sb-portrait").attr("src", t.portrait).attr("alt", t.dealer || "");
        this.$(".sb-name").text(t.dealer || "The dealer");
        this.$(".sb-game").text((t.variant || "") + " Sabacc").append($("<span class='sb-beta'></span>").text("Beta"));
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

    SabaccTablePage.prototype.drawOpponent = function (v, decision) {
        var t = v.table || {};
        var hand = v.dealerHand || {};
        var area = this.$(".sb-opponent-cards").empty();
        var status;
        if (v.finished)
            status = "The table is closed";
        else if (!v.handInProgress)
            status = v.phase === "bet" ? (v.role === "punter" ? "Waiting for your bet" : "Waiting for a bet") : "Shuffling";
        else if (hand.revealed)
            status = "Revealed";
        else
            status = "Holding " + (hand.count || 0) + " card" + (hand.count === 1 ? "" : "s");
        this.$(".sb-status").text(status);
        // Revealed (now, or the last hand's showdown): face up on the dealer's side of the table
        var showLast = !v.handInProgress && v.lastResult && v.lastResult.hand === v.hand;
        var revealCards = hand.revealed ? hand.cards : (showLast ? v.lastResult.dealerCards : null);
        if (revealCards && revealCards.length) {
            var shown = [];
            for (var r = 0; r < revealCards.length; r++)
                shown.push(this.cardBox(revealCards[r], 70, { rotate: (r - (revealCards.length - 1) / 2) * 5 }));
            var reveal = $("<div class='sb-reveal'></div>").append(this.fan(shown, -8));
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
            boxes.push(this.cardBox(null, 64, { back: this.backId(t.dealerSide), rotate: (i - (hand.count - 1) / 2) * 7 }));
        area.append(this.fan(boxes, 14));
    };

    SabaccTablePage.prototype.drawCentre = function (v, decision) {
        var t = v.table || {};
        var centre = this.$(".sb-centre").empty();
        var dealerHand = v.dealerHand || {};
        var showLast = !v.handInProgress && v.lastResult && v.lastResult.hand === v.hand;
        if (decision && this.isValuePrompt(decision)) {
            centre.append(this.valuePanel(v, decision));
            return;
        }
        if (showLast)
            centre.append(this.resultBanner(v));
        else {
            centre.append(this.rulesCard(v));
            if (v.bet && v.handInProgress)
                centre.append(this.pot(this.moneyIcon(v.bet, v.currency), true));
            else if (v.role === "punter" && decision && decision.text.indexOf(BET_TEXT) >= 0)
                centre.append(this.pot("Your bet: " + this.moneyIcon(this.betDraft || this.defaultBet(decision), v.currency), true));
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
        var you = v.role === "punter" ? "You" : (v.punter || "The player");
        var title, line;
        var change = r.change || 0;
        var tie = r.winner !== "draw" && r.dealerTotal != null && r.punterTotal != null && Math.round(r.dealerTotal) === Math.round(r.punterTotal);
        var why = function (winnerTotal, loserTotal) {
            return tie ? "Both " + that.totalText(Math.round(winnerTotal)) + ": fewer cards wins" : that.totalText(Math.round(winnerTotal)) + " beats " + that.totalText(Math.round(loserTotal));
        };
        if (r.winner === "draw") {
            title = "A draw";
            line = "The bet is returned";
        } else if (r.winner === "punter") {
            title = (v.role === "punter" ? "You win " : you + " wins ") + Math.abs(change) + " " + v.currency;
            line = r.perfect ? "A perfect sabacc pays double" : why(r.punterTotal, r.dealerTotal) + (r.winsDouble ? " \u00b7 wins double" : "");
        } else {
            title = (t.dealer || "The dealer") + " wins" + (change ? " " + Math.abs(change) + " " + v.currency : "");
            line = r.perfect ? "A perfect sabacc: wins double" : why(r.dealerTotal, r.punterTotal) + (r.winsDouble ? " \u00b7 wins double" : "");
        }
        return $("<div class='sb-result'></div>").addClass(r.winner === "punter" ? "sb-result-win" : r.winner === "dealer" ? "sb-result-lose" : "")
            .append($("<div class='sb-result-title'></div>").text(title))
            .append($("<div class='sb-result-line'></div>").text(line));
    };

    SabaccTablePage.prototype.rulesCard = function (v) {
        var t = v.table || {};
        var box = $("<div class='sb-rules'></div>");
        box.append($("<div class='sb-rules-title'></div>").text("House rules"));
        box.append($("<div class='sb-rules-text'></div>").text(t.fairDecks ? "No wild or clone cards: every card counts its destiny." : (t.rules || "")));
        box.append($("<div class='sb-rules-text sb-rules-goal'></div>").text("Closest to 11 without going over wins. Same total: fewer cards wins."));
        var odds = this.oddsText(t.housePays);
        var limits = [];
        if (odds)
            limits.push(odds);
        if (t.maxBet)
            limits.push("Bets up to " + t.maxBet);
        if (limits.length)
            box.append($("<div class='sb-rules-text sb-rules-odds'></div>").text(limits.join(" \u00b7 ")));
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

    SabaccTablePage.prototype.pot = function (label, asHtml) {
        var pot = $("<div class='sb-pot'><div class='sb-chips'></div></div>");
        var chips = pot.find(".sb-chips");
        var stacks = [4, 6, 3];
        for (var s = 0; s < stacks.length; s++) {
            var stack = $("<div class='sb-stack'></div>").css("height", (14 + 6 * stacks[s]) + "px");
            for (var c = 0; c < stacks[s]; c++)
                stack.append($("<div class='sb-chip'></div>").css("bottom", (c * 6) + "px").addClass(s === 1 ? "sb-chip-silver" : ""));
            chips.append(stack);
        }
        var lab = $("<div class='sb-pot-label'></div>");
        if (asHtml)
            lab.html(label);
        else
            lab.text(label);
        pot.append(lab);
        return pot;
    };

    SabaccTablePage.prototype.shoe = function (v) {
        var t = v.table || {};
        var shoe = $("<div class='sb-shoe'><div class='sb-shoe-stack'></div></div>");
        var stack = shoe.find(".sb-shoe-stack");
        for (var i = 0; i < 4; i++)
            stack.append(this.cardImg(this.backId(t.dealerSide), 60).css({ position: "absolute", left: (i * 2) + "px", top: (12 - i * 4) + "px" }));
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
                note = "Best you can make: " + hand.best;
        } else if (showLast && v.lastResult.punterTotal != null) {
            total = String(Math.round(v.lastResult.punterTotal));
        } else if (v.role === "spectator" && hand.count) {
            total = "?";
        }
        this.$(".sb-medallion-total").text(total);
        this.$(".sb-medallion-label").text(v.role === "punter" ? "YOUR HAND" : ((v.punter || "PLAYER").toUpperCase()));
        this.$(".sb-medallion-note").text(note);
        if (!cards || !cards.length) {
            if (v.role === "spectator" && hand.count) {
                var backs = [];
                for (var b = 0; b < hand.count; b++)
                    backs.push(this.cardBox(null, 104, { back: "-1_1", rotate: (b - (hand.count - 1) / 2) * 8 }));
                area.append(this.fan(backs, 22));
            } else if (!v.finished && v.role === "punter" && !v.handInProgress)
                area.append($("<div class='sb-hint'></div>").text("Place your bet. Your cards are dealt when you bet."));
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
                boxes.push(that.cardBox(card, 118, {
                    rotate: (i - (cards.length - 1) / 2) * 6,
                    lift: Math.abs(i - (cards.length - 1) / 2) < 1 ? 8 : 0,
                    range: range,
                    selectable: sel,
                    ring: ring || (sel ? "pick" : null),
                    onSelect: function () { that.pickCard(decision, card); }
                }));
            })(cards[i], i);
        }
        area.append(this.fan(boxes, 22));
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
        var actions = $("<div class='sb-panel-actions'></div>");
        if (text.indexOf("Choose card to set sabacc value") === 0) {
            title.text("Set your wild and clone cards");
            body.append($("<div class='sb-panel-line'></div>").text("Click a glowing card in your hand to set its value, or let the table pick the best values."));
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
            title.text("Copy the value of which card?");
            var choices = decision.choices || [];
            var crow = $("<div class='sb-clone-row'></div>");
            for (var c = 0; c < choices.length; c++) {
                (function (card) {
                    var box = that.cardBox(card, 70, { selectable: true, onSelect: function () { that.decide(decision.id, String(card.cardId)); } });
                    crow.append(box);
                })(choices[c]);
            }
            body.append(crow);
        } else {
            // "Do you want use X as a wild card?" / "Do you want use N as the clone card value?"
            title.text(text.replace("Do you want use", "Use").replace(/<[^>]*>/g, ""));
            var results = decision.params.results || ["Yes", "No"];
            for (var i = 0; i < results.length; i++) {
                (function (i) {
                    actions.append($("<button type='button' class='sb-btn" + (i === 0 ? " sb-btn-primary" : "") + "'></button>").text(results[i]).bind("click", function () { that.decide(decision.id, String(i)); }));
                })(i);
            }
        }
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
    SabaccTablePage.prototype.defaultBet = function (decision) {
        var p = decision.params || {};
        var max = parseInt((p.max || ["1"])[0], 10);
        var min = 1;
        var m = /\((\d+) to (\d+)/.exec(decision.text || "");
        if (m)
            min = parseInt(m[1], 10);
        var last = this.view && this.view.bet ? this.view.bet : min;
        return Math.max(min, Math.min(max, last));
    };

    SabaccTablePage.prototype.drawControls = function (v, decision) {
        var that = this;
        var box = this.$(".sb-controls").empty();
        var balance = $("<div class='sb-balance'></div>");
        if (v.role === "punter")
            balance.html(this.moneyIcon(v.balance, v.currency));
        else if (v.role === "spectator")
            balance.text("You are watching " + (v.punter || "the player") + (v.bet ? " · bet " + this.money(v.bet, v.currency) : ""));
        box.append(balance);
        if (v.finished || v.role !== "punter")
            return;
        var showLast = !v.handInProgress && v.lastResult && v.lastResult.hand === v.hand;
        if (showLast && v.lastResult.change)
            balance.prepend($("<span class='sb-change'></span>").addClass(v.lastResult.change > 0 ? "sb-up" : "sb-down")
                .text((v.lastResult.change > 0 ? "+" : "−") + Math.abs(v.lastResult.change) + " this hand · "));
        if (!decision) {
            box.append($("<div class='sb-wait'></div>").text(v.handInProgress ? ((v.table && v.table.dealer) || "The dealer") + " is playing…" : ""));
            return;
        }
        var text = decision.text || "";
        if (text.indexOf(BET_TEXT) >= 0) {
            var p = decision.params, max = parseInt(p.max[0], 10);
            var m = /\((\d+) to (\d+)/.exec(text), min = m ? parseInt(m[1], 10) : 1;
            var current = this.betDraft || this.defaultBet(decision);
            var input = $("<input type='number' class='sb-bet-box' aria-label='Bet'>").attr({ min: min, max: max }).val(current);
            input.bind("input change", function () { that.betDraft = parseInt(input.val(), 10) || null; that.drawCentre(that.view, decision); });
            var chips = $("<div class='sb-quick'></div>");
            var limit = v.table && v.table.maxBet;
            var amounts = [[5, "5"], [10, "10"], [25, "25"], [50, "50"], [Math.floor(max / 2), "Half"], [max, limit && max === limit ? "Max" : "All"]];
            var seen = {};
            for (var i = 0; i < amounts.length; i++) {
                (function (amount, label) {
                    if (amount < min || amount > max || seen[amount])
                        return;
                    seen[amount] = true;
                    chips.append($("<button type='button' class='sb-chip-btn'></button>").text(label).toggleClass("sb-chip-on", amount === current)
                        .bind("click", function () { that.betDraft = amount; input.val(amount); that.drawControls(that.view, decision); that.drawCentre(that.view, decision); }));
                })(amounts[i][0], amounts[i][1]);
            }
            box.append(chips);
            var row = $("<div class='sb-row'></div>").append(input);
            var lastBet = showLast && v.bet ? v.bet : null;
            var deal = $("<button type='button' class='sb-btn sb-btn-primary sb-btn-wide'></button>")
                .text(lastBet && lastBet === current ? "Same bet (" + lastBet + ")" : "Deal")
                .bind("click", function () {
                    var bet = parseInt(input.val(), 10);
                    if (isNaN(bet) || bet < min || bet > max) {
                        that.toast("Bet from " + min + " to " + max + ".");
                        return;
                    }
                    that.betDraft = bet;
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
        if (this.isValuePrompt(decision))
            return;
        // Anything else the engine asks: a plain prompt with its choices
        box.append(this.genericPrompt(decision));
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

    // Numeric displays use the icon. Sentences keep the word from money().
    SabaccTablePage.prototype.moneyIcon = function (amount, currency) {
        var n = Number(amount || 0);
        var unit = String(currency || "credits").toLowerCase();
        if ((unit === "credit" || unit === "credits") && typeof creditIconHtml === "function")
            return n.toLocaleString() + creditIconHtml();
        return this.money(amount, currency);
    };

    // ---- the dealer's lines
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
        var bubble = this.$(".sb-bubble");
        var mood = latest.mood || "neutral";
        var moods = "sb-mood-happy sb-mood-angry sb-mood-neutral sb-mood-smug sb-mood-bored sb-mood-surprised";
        bubble.removeClass(moods).addClass("sb-mood-" + mood);
        // The dealer's face moves with the line: an angry shake, a happy bounce, a smug lean, a bored sag, a start
        var face = this.$(".sb-opponent");
        face.removeClass(moods);
        if (face.length && face[0].offsetWidth >= 0) // restart the animation
            face.addClass("sb-mood-" + mood);
        bubble.find(".sb-bubble-text").text("«" + latest.text + "»");
        bubble.find(".sb-bubble-means").text(latest.translation ? "“" + latest.translation + "”" : "");
        bubble.stop(true, true).fadeIn(200);
        clearTimeout(this.sayTimer);
        this.sayTimer = setTimeout(function () { bubble.fadeOut(400); }, 5500);
    };

    // ---- music: on unless turned off (kept in this browser); starts on the first click if the browser blocks it
    SabaccTablePage.prototype.startMusic = function () {
        var that = this;
        var button = this.$(".sb-music");
        var audio = new Audio("audio/sabacc-song.m4a");
        audio.loop = true;
        this.audio = audio;
        var wants = true;
        try { wants = window.localStorage.getItem("sabaccMusic") !== "off"; } catch (e) { }
        var label = function () { button.text(audio.paused ? (wants ? "Music: on (click to start)" : "Music: off") : "Music: on"); };
        var play = function () {
            var p = audio.play();
            if (p && p.then)
                p.then(label, function () {
                    label();
                    $(document).one("click keydown", function () { if (wants && audio.paused) audio.play().then(label, label); });
                });
            label();
        };
        button.bind("click", function (e) {
            e.stopPropagation();
            if (audio.paused) { wants = true; play(); } else { wants = false; audio.pause(); label(); }
            try { window.localStorage.setItem("sabaccMusic", wants ? "on" : "off"); } catch (err) { }
            that.drawOptions();
        });
        this.musicWanted = function () { return wants; };
        if (wants) play(); else label();
    };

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
        this.flushLines();
    };

    SabaccTablePage.prototype.drawOptions = function () {
        var that = this;
        var pane = this.$(".sb-pane-options").empty();
        var musicOn = this.audio && !this.audio.paused;
        pane.append($("<label class='sb-option'></label>")
            .append($("<input type='checkbox'>").attr("checked", musicOn ? "checked" : null).bind("change", function () { that.$(".sb-music").click(); }))
            .append(" Music"));
        pane.append($("<div class='sb-option-note'></div>").text("Turning music off is remembered for every table in this browser."));
        pane.append($("<a class='sb-option-link' href='hall.html'>Back to the Hall</a>"));
    };

    SabaccTablePage.prototype.bindChrome = function () {
        var that = this;
        this.$(".sb-tab[data-tab]").bind("click", function () {
            var tab = $(this).attr("data-tab");
            that.$(".sb-tab[data-tab]").removeClass("sb-tab-on");
            $(this).addClass("sb-tab-on");
            that.$(".sb-pane").hide();
            that.$(".sb-pane-" + tab).show();
            if (that.chatHidden) that.toggleChat();
        });
        this.$(".sb-chat-min").bind("click", function () { that.toggleChat(); });
        this.$(".sb-leave").bind("click", function () {
            var v = that.view || {};
            if (v.role !== "punter" || v.finished) {
                window.location.href = "hall.html";
                return;
            }
            if (v.handInProgress)
                return;
            if (that.leaveHandler)
                that.leaveHandler();
        });
    };

    SabaccTablePage.prototype.toggleChat = function () {
        this.chatHidden = !this.chatHidden;
        this.$(".sb-chat").toggleClass("sb-chat-hidden", this.chatHidden);
        this.$(".sb-chat-min").text(this.chatHidden ? "+" : "–").attr("aria-label", this.chatHidden ? "Show chat" : "Hide chat");
    };

    SabaccTablePage.prototype.toast = function (text) {
        var t = $("<div class='sb-toast'></div>").text(text);
        $("#sabacc-stage").append(t);
        setTimeout(function () { t.fadeOut(400, function () { t.remove(); }); }, 2500);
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
        card.append($("<a class='sb-btn sb-btn-primary' href='hall.html'>Back to the Hall</a>"));
        overlay.append(card);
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
