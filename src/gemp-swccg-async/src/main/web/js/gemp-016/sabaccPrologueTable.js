// The Sabacc campaign's playable prologue at the table (swccg-guild/work#1802; Bill, 25 Dec 2026). Loaded after
// sabaccTable.js and sabaccScenes.js. When the view carries `prologue` (a scripted tutorial table), the page:
//   - shows the coach's line for the move to make, glows that one control and dims the others (the server refuses
//     any other move anyway, and says what to do);
//   - follows the script's dealer portrait, background and music (Lando turning to the Dark side mid-table);
//   - plays the scenes the script puts before or after a hand (the ship going onto the table, the cheat);
//   - keeps a Skip button on screen, straight to the campaign map;
//   - goes back to the campaign page when the table closes, where the prologue carries on.
(function () {
    if (typeof SabaccTablePage === "undefined")
        return;
    var P = SabaccTablePage.prototype;

    var Host = CampaignHost.game; // the campaign's page around this one, if there is one (campaignHost.js)

    if (Host.hosted) {
        // The scenes here ask that page for their music too; its player goes on when a scene ends
        var sceneAudio = new Host.Audio();
        SabaccScenes.music.play = function (src) {
            if (!src)
                return;
            sceneAudio.src = src;
            sceneAudio.play();
        };
        SabaccScenes.music.stop = function () { };
        var toggle = SabaccScenes.music.toggle;
        SabaccScenes.music.toggle = function () {
            var on = toggle.apply(this, arguments);
            Host.musicLevelChanged();
            return on;
        };
    }

    function played(key) {
        try { return window.sessionStorage.getItem("sabaccScene:" + key) === "1"; } catch (e) { return false; }
    }

    function markPlayed(key) {
        try { window.sessionStorage.setItem("sabaccScene:" + key, "1"); } catch (e) { /* storage off */ }
    }

    var draw = P.draw;
    P.draw = function () {
        var v = this.view;
        // A refused move: the server asks the same decision again (same id), so it isn't "answered" any more
        if (v && v.prologue && v.prologue.refused && v.decision && String(v.decision.id) === String(this.answeredDecisionId))
            this.answeredDecisionId = null;
        if (v && v.prologue && this.prologueBusy) {
            // A scene is playing over the table: draw underneath, but nothing to coach yet
            draw.apply(this, arguments);
            return;
        }
        draw.apply(this, arguments);
        if (v && v.prologue) {
            this.drawPrologue(v);
            // The prologue class is added while drawing, after the campaign layout ran
            this.fit();
        }
    };

    P.drawPrologue = function (v) {
        var that = this;
        var pr = v.prologue;
        if (!this.prologueDressed) {
            this.prologueDressed = true;
            $("body").addClass("sb-prologue");
            this.$(".sb-leave").hide();
            if (pr.lastStand) {
                // Lando's last stand in the finale (swccg-guild/work#1828): no way round the hand, this is the story's end
                $("body").addClass("sb-last-stand");
                this.$(".sb-place").text(((v.table || {}).lair || "") + " · Last stand");
            } else {
                var skip = $("<button type='button' class='sb-prologue-skip'>Skip prologue</button>");
                skip.bind("click", function () { that.skipPrologue(); });
                $("#sabacc-stage").append(skip);
                // On a phone it stands in the top bar, in sight at any moment; the view switch is in the Menu too
                this.$(".sb-view-switch").hide().after($("<button type='button' class='sb-pill sb-only-phone sb-skip-pill'>Skip</button>")
                    .attr("aria-label", "Skip the prologue").bind("click", function () { that.skipPrologue(); }));
                this.$(".sb-place").text(((v.table || {}).lair || "") + " · Prologue");
            }
        }
        // The script's dealer and room (Lando turns to the Dark side mid-table)
        if (pr.background && pr.background !== this.prologueBg) {
            this.prologueBg = pr.background;
            this.$(".sb-scene").css("background-image", "url('" + pr.background + "')");
        }
        if (pr.portrait && pr.portrait !== this.prologuePortrait) {
            this.prologuePortrait = pr.portrait;
            this.$(".sb-portrait").attr("src", this.scenePortrait ? this.scenePortrait(pr.portrait) : pr.portrait);
        }
        if (pr.music && this.audio && this.audio.src.indexOf(pr.music) < 0) {
            var wasPlaying = !this.audio.paused;
            this.audio.src = pr.music;
            if (wasPlaying)
                this.playQuietly(this.audio);
        }
        // The table is still showing how the hand came out (Lando's card turning): no scene, and no leaving, before it is over
        // (the table draws again as it ends: the last hand's scene and the way back follow from that)
        if (this.showdownBusy)
            return;
        // Scenes after the last hand, then before the next one
        if (pr.sceneAfter && pr.sceneAfterKey && !played(this.gameId + "/" + pr.sceneAfterKey)) {
            this.playPrologueScene(pr.sceneAfter, pr.sceneAfterKey, 2600);
            return;
        }
        if (v.finished) {
            this.backToCampaign();
            return;
        }
        if (pr.sceneBefore && pr.sceneKey && !played(this.gameId + "/" + pr.sceneKey)) {
            this.playPrologueScene(pr.sceneBefore, pr.sceneKey, 0);
            return;
        }
        this.drawCoach(v);
    };

    P.playPrologueScene = function (scene, key, delay) {
        var that = this;
        this.prologueBusy = true;
        this.$(".sb-coach").remove();
        markPlayed(this.gameId + "/" + key);
        setTimeout(function () { Host.whenShown(function () {
            if (that.audio && !Host.hosted)
                that.audio.pause();
            var goOn = function () {
                that.prologueBusy = false;
                if (Host.hosted && that.view && that.view.finished) {
                    // Over: the scene fades out over its own last place, not over the table once more
                    that.coverTable(scene);
                    that.backToCampaign(0);
                    return;
                }
                if (that.audio && that.musicLevel && that.musicLevel() > 0)
                    that.playQuietly(that.audio);
                SabaccScenes.music.stop();
                that.draw();
            };
            var lastStand = that.view && that.view.prologue && that.view.prologue.lastStand;
            SabaccScenes.play(scene, {
                vars: { ship: ((that.view && that.view.prologue && that.view.prologue.ship) || {}).name },
                onDone: goOn,
                // The finale's last stand has no way round its hand (#1828), but its talk can be skipped: Skip goes to the hand
                skipLabel: lastStand ? "Skip" : null,
                onSkip: lastStand ? goOn : function () { that.skipPrologue(); }
            });
        }); }, delay || 0);
    };

    P.coverTable = function (scene) {
        var last = null;
        $.each(scene.beats || [], function (i, beat) { last = beat.bg || last; });
        last = last ? SabaccScenes.resolve(last) : this.prologueBg;
        $("#sabacc-stage").css("visibility", "hidden");
        $("#sabacc-viewport").css({ background: "#000 center/cover no-repeat", backgroundImage: last ? "url('" + last + "')" : "none" });
    };

    P.drawCoach = function (v) {
        var pr = v.prologue;
        var box = this.$(".sb-coach");
        var step = pr.step;
        var decision = v.decision && String(v.decision.id) !== String(this.answeredDecisionId) ? v.decision : null;
        if (!pr.coach || v.finished || !decision) {
            box.remove();
            return;
        }
        if (!box.length) {
            box = $("<div class='sb-coach' role='status' aria-live='polite'></div>");
            $("#sabacc-stage").append(box);
        }
        box.empty().append($("<span class='sb-coach-hand'></span>").text("Hand " + pr.hand + " of " + pr.hands))
            .append(document.createTextNode(SabaccScenes.fill(pr.coach, { ship: (pr.ship || {}).name })));
        if (pr.refused && pr.refused !== this.lastRefused) {
            box.removeClass("sb-coach-refused");
            setTimeout(function () { box.addClass("sb-coach-refused"); }, 20);
        }
        this.lastRefused = pr.refused || null;
        if (step)
            this.coachControls(v, step, decision);
        this.placeCoach(box);
    };

    /**
     * The coach stands beside what the player should use, never on the cards: right of the value picker, right of the
     * hand when a card in it is to be picked, else above the bet, Draw and Stand controls.
     */
    P.placeCoach = function (box) {
        if (this.phone) {
            box.removeClass("sb-coach-beside").css({ left: "", right: "", top: "", bottom: "" });
            return;
        }
        var GAP = 20, RIGHT = 28, STAGE_W = 1440, STAGE_H = 900;
        var centre = this.$(".sb-centre"), hand = this.$(".sb-my-cards");
        var beside = null, parent = centre[0];
        if (centre.find(".sb-panel .sb-coached").length)
            beside = centre.find(".sb-panel")[0];
        else if (hand.find(".sb-coached").length) {
            beside = hand.find(".sb-fan")[0];
            parent = hand[0];
        }
        box.toggleClass("sb-coach-beside", !!beside);
        if (beside) {
            var left = parent.offsetLeft + beside.offsetLeft + beside.offsetWidth + GAP;
            var middle = parent.offsetTop + beside.offsetTop + beside.offsetHeight / 2;
            box.css({ left: Math.min(left, STAGE_W - RIGHT - box.outerWidth()) + "px", right: "auto", bottom: "auto",
                top: Math.min(middle - box.outerHeight() / 2, STAGE_H - 20 - box.outerHeight()) + "px" });
            return;
        }
        var controls = this.$(".sb-controls")[0];
        box.css({ left: "auto", right: RIGHT + "px", top: "auto", bottom: (STAGE_H - controls.offsetTop + GAP) + "px" });
    };

    /** Not the card the coach asks for: it can't be chosen, but it can still be opened large. */
    function notThisCard(box) {
        box.unbind("click").unbind("keydown").removeClass("sb-selectable sb-ring-pick").removeAttr("tabindex").removeAttr("role");
    }

    /** Glows the control for the coached move and dims the rest. */
    P.coachControls = function (v, step, decision) {
        var kind = step["do"];
        var controls = this.$(".sb-controls");
        controls.find(".sb-coached").removeClass("sb-coached");
        if (kind === "bet") {
            // The bet itself is locked by the table (exactBet in sabaccTable.js)
            controls.find(".sb-quick").addClass("sb-uncoached");
            controls.find(".sb-btn-primary").addClass("sb-coached");
            return;
        }
        if (kind === "draw" || kind === "stand") {
            var buttons = controls.find(".sb-btn-mid");
            buttons.each(function () {
                var isDraw = /^draw$/i.test($(this).text());
                $(this).toggleClass("sb-coached", isDraw === (kind === "draw")).toggleClass("sb-uncoached", isDraw !== (kind === "draw"));
            });
            return;
        }
        if (kind === "callCheat") {
            controls.find(".sb-btn-mid").each(function () {
                var on = $(this).hasClass("sb-call-btn");
                $(this).toggleClass("sb-coached", on).toggleClass("sb-uncoached", !on);
            });
            return;
        }
        var centre = this.$(".sb-centre");
        if (kind === "wild") {
            centre.find(".sb-pick").each(function () {
                var on = String($(this).text()) === String(step.answer);
                $(this).toggleClass("sb-coached", on).toggleClass("sb-uncoached", !on);
            });
            return;
        }
        if (kind === "useWild" || kind === "cloneValue") {
            var yes = /^y/i.test(String(step.answer || "yes"));
            centre.find(".sb-clone-as").toggleClass("sb-coached", yes).toggleClass("sb-uncoached", !yes);
            centre.find(".sb-panel-clone-as .sb-card-box").toggleClass("sb-coached", !yes).toggleClass("sb-uncoached", yes);
            var want = /^y/i.test(String(step.answer || "yes")) ? "yes" : "no";
            centre.find(".sb-panel-actions .sb-btn").each(function () {
                var on = String($(this).text()).toLowerCase() === want;
                $(this).toggleClass("sb-coached", on).toggleClass("sb-uncoached", !on);
            });
            return;
        }
        if (kind === "cloneOf") {
            var choices = (decision && decision.choices) || [];
            var options = centre.find(".sb-clone-row .sb-card-box");
            for (var k = 0; k < choices.length && k < options.length; k++) {
                var hit = String(choices[k].blueprintId || "").replace("*", "") === String(step.answer).replace("*", "");
                $(options[k]).toggleClass("sb-coached", hit).toggleClass("sb-uncoached", !hit);
                if (!hit)
                    notThisCard($(options[k]));
            }
            return;
        }
        if (kind === "pick") {
            var cards = ((v.punterHand || {}).cards) || [];
            var boxes = this.$(".sb-my-cards .sb-card-box");
            for (var i = 0; i < cards.length && i < boxes.length; i++) {
                var on = String(cards[i].blueprintId).replace("*", "") === String(step.answer).replace("*", "");
                $(boxes[i]).toggleClass("sb-coached", on).toggleClass("sb-uncoached", !on && $(boxes[i]).hasClass("sb-selectable"));
                if (!on)
                    notThisCard($(boxes[i]));
            }
        }
    };

    /** Plays a track, staying silent if its file isn't there yet or the browser blocks autoplay. */
    P.playQuietly = function (audio) {
        try {
            var p = audio.play();
            if (p && p.catch)
                p.catch(function () { /* missing file or autoplay blocked: silence */ });
        } catch (e) { /* silence */ }
    };

    P.skipPrologue = function () {
        var that = this;
        if (this.skipping)
            return;
        this.skipping = true;
        this.$(".sb-prologue-skip, .sb-skip-pill").attr("disabled", "disabled");
        var data = {};
        var participantId = getUrlParam("participantId");
        if (participantId != null)
            data.participantId = participantId;
        $.ajax({
            type: "POST", url: GEMP_SERVER + "/sabacc/campaign/prologue/skip", data: data, dataType: "json",
            complete: function () { that.leaveForCampaign(true); }
        });
    };

    P.backToCampaign = function (delay) {
        var that = this;
        if (this.leavingForCampaign)
            return;
        this.leavingForCampaign = true;
        this.closedForGood = true;
        setTimeout(function () { that.leaveForCampaign(); }, delay == null ? 2600 : delay); // the result stays in sight for a moment
    };

    // The money beside the controls: what the player owes Lando, and credits put down for the next hand (a marker, the
    // ship) kept back until the scene that offers them has played
    var drawWithMoney = P.draw;
    P.draw = function () {
        drawWithMoney.apply(this, arguments);
        var v = this.view, pr = v && v.prologue;
        this.$(".sb-debt").remove();
        if (!pr || v.role !== "punter")
            return;
        var balance = this.$(".sb-balance");
        var waiting = this.prologueBusy;
        if (waiting && pr.putDown) {
            var change = balance.find(".sb-change").detach();
            balance.text(this.money(v.balance - pr.putDown, v.currency)).prepend(change);
        }
        // While a showdown is being staged (sabaccShowdown.js), what is owed stays as it was before the hand
        var debt = this.showdownBusy ? this.debtShown : (pr.debt || 0) - (waiting ? pr.lent || 0 : 0);
        this.debtShown = debt;
        if (debt > 0)
            balance.after($("<div class='sb-debt'></div>").text("You owe Lando " + this.money(debt, v.currency)));
        // The controls are a line higher now
        var coach = this.$(".sb-coach");
        if (coach.length)
            this.placeCoach(coach);
    };

    var showClosed = P.showClosed;
    P.showClosed = function (v) {
        if (v && v.prologue)
            return; // drawPrologue plays the closing scene, then goes back to the campaign
        if (this.prologueDressed) {
            // The last stand: the server has let go of its script by the time the table closes
            this.backToCampaign();
            return;
        }
        showClosed.apply(this, arguments);
    };
})();
