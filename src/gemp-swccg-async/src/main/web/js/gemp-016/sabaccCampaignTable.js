// The Sabacc Campaign at the table (swccg-guild/work#1802, #1803). Loaded after sabaccTable.js: when the view
// carries `campaign` (a campaign table), the table shows the chapter, the opponent's bank meter and your purse,
// and every way out leads back to campaign.html instead of the Hall. Inside the campaign's page (campaignHost.js,
// swccg-guild/work#1849) a way out tells that page the table is over, and the music plays there.
(function () {
    if (typeof SabaccTablePage === "undefined")
        return;
    var P = SabaccTablePage.prototype;

    function campaignUrl() {
        var url = "campaign.html";
        var participantId = getUrlParam("participantId");
        if (participantId != null)
            url += "?participantId=" + encodeURIComponent(participantId);
        return url;
    }

    var Host = CampaignHost.game;

    function postLeave(done) {
        var data = {};
        var participantId = getUrlParam("participantId");
        if (participantId != null)
            data.participantId = participantId;
        $.ajax({
            type: "POST", url: GEMP_SERVER + "/sabacc/campaign/leave", data: data, dataType: "json",
            complete: done
        });
    }

    /**
     * Ends a match the player deliberately walks away from before it is over (swccg-guild/work#1963): the server takes
     * the table off, so nothing of it is left. A table that is over, or skipped (the skip ended it), needs nothing.
     * Then runs next.
     */
    P.endIfLeftUnfinished = function (skipped, next) {
        var v = this.view || {};
        if (skipped || v.finished || this.closedForGood || !(v.campaign || v.prologue || getUrlParam("campaign") === "1")) {
            next();
            return;
        }
        this.closedForGood = true;
        postLeave(next);
    };

    /** Back to the campaign: the page around this one, or its address when the table was opened by itself. */
    P.leaveForCampaign = function (skipped) {
        if (!Host.hosted) {
            window.location.href = campaignUrl();
            return;
        }
        this.closedForGood = true;
        var v = this.view || {}, c = v.campaign || this.campaignFacts || {};
        // What the table came to. Without a finished table the game is only left: the campaign offers it again
        Host.finish(v.finished || skipped ? { gameId: this.gameId, beaten: !!c.beaten, boss: c.role === "boss", name: c.name, purse: c.purse, skipped: !!skipped } : null);
    };

    if (Host.hosted) {
        var page = null;
        $("body").addClass("sb-hosted");
        $(document).delegate("a[href]", "click", function (e) {
            var href = $(this).attr("href");
            if (href.indexOf("campaign.html") === 0) {
                e.preventDefault();
                page.leaveForCampaign();
            } else if (!$(this).attr("target") && href.charAt(0) !== "#") {
                $(this).attr("target", "_top");
                if (href.indexOf("hall.html") === 0 && page) {
                    // Back to the Hall in the middle of a match ends the match
                    e.preventDefault();
                    page.endIfLeftUnfinished(false, function () { window.top.location.href = href; });
                }
            }
        });

        var start = P.start;
        P.start = function () {
            page = this;
            // What the dealer says and the scenes wait until the player sees the table
            Host.whenShown(function () {
                if (page.view)
                    page.draw();
            });
            return start.apply(this, arguments);
        };

        var drawSay = P.drawSay;
        P.drawSay = function (v) {
            if (!Host.isShown())
                return;
            if (!this.heardFirst) {
                // said while the table was loading: still news to the player
                this.heardFirst = true;
                var says = v.says || [];
                if (says.length && !v.handInProgress)
                    says[says.length - 1].ageMs = 0;
            }
            return drawSay.apply(this, arguments);
        };

        // One player for the whole campaign, in the page around this one; the button and the slider here work on it
        var startMusic = P.startMusic;
        P.startMusic = function () {
            var real = window.Audio;
            var script = (this.view || {}).prologue;
            window.Audio = function (src) { return new Host.Audio(script && script.music ? script.music : src); };
            try {
                return startMusic.apply(this, arguments);
            } finally {
                window.Audio = real;
            }
        };
    }

    /** Tells the campaign's page that the table can be shown, once its pictures are here. */
    P.readyForHost = function () {
        if (this.toldReady)
            return;
        this.toldReady = true;
        var v = this.view || {}, t = v.table || {}, pr = v.prologue || {};
        var left = 0, told = false;
        var one = function () {
            if (--left <= 0 && !told) {
                told = true;
                Host.ready();
            }
        };
        $.each([pr.background || t.background, pr.portrait || t.portrait], function (i, src) {
            if (!src)
                return;
            left++;
            var img = new Image();
            img.onload = img.onerror = one;
            img.src = src;
        });
        if (!left)
            one();
        setTimeout(function () { left = 0; one(); }, 2500);
    };


    /** The campaign scenes show these people from the taller scene portraits. The table used a wider crop of the same art. */
    var SCENE_PORTRAIT = {
        "images/sabacc/campaign/rystall.png": "images/sabacc/people/rystall.jpg",
        "images/sabacc/campaign/cc-technician.png": "images/sabacc/people/technician.jpg",
        "images/sabacc/lando-light.png": "images/sabacc/people/lando-light.jpg",
        "images/sabacc/lando-dark.png": "images/sabacc/people/lando-dark.jpg"
    };

    P.scenePortrait = function (src) {
        if (!src)
            return src;
        var key = String(src).replace(/^\.?\//, "");
        var q = key.indexOf("?");
        if (q >= 0)
            key = key.substring(0, q);
        return SCENE_PORTRAIT[key] || src;
    };

    P.useScenePortrait = function () {
        var img = this.$(".sb-portrait");
        var src = img.attr("src");
        var next = this.scenePortrait(src);
        if (next && next !== src)
            img.attr("src", next);
    };

    var draw = P.draw;
    P.draw = function () {
        draw.apply(this, arguments);
        var v = this.view;
        if (v && v.campaign) {
            this.campaignFacts = v.campaign;
            this.drawCampaign(v);
        }
        if (v && (v.campaign || v.prologue)) {
            this.useScenePortrait();
            var img = this.$(".sb-portrait")[0];
            var that = this;
            if (img && !img.getAttribute("data-face-fit")) {
                img.setAttribute("data-face-fit", "1");
                $(img).bind("load", function () { that.fit(); });
            }
            this.fit();
        }
        if (v && Host.hosted)
            this.readyForHost();
    };

    P.drawCampaign = function (v) {
        var c = v.campaign;
        var t = v.table || {};
        var that = this;
        if (!this.campaignDressed) {
            this.campaignDressed = true;
            $("body").addClass("sb-campaign");
            var title = this.titleText(c.chapterTitle || "Sabacc Campaign");
            if (c.role === "boss")
                title.append($("<span class='sb-camp-boss'>Boss</span>"));
            this.$(".sb-place").text((t.lair || "") + (t.variant ? " · " + t.variant + " Sabacc" : "") + " · Campaign");
            // every way out goes back to the journey
            this.$(".sb-leave").unbind("click").bind("click", function () {
                var cur = that.view || {};
                if (cur.role !== "punter" || cur.finished) {
                    that.leaveForCampaign();
                    return;
                }
                if (cur.handInProgress)
                    return;
                if (that.leaveHandler)
                    that.leaveHandler();
            });
            this.$(".sb-pane-options").find("a[href='hall.html']").attr("href", campaignUrl()).text("Back to the campaign");
            this.$(".sb-opponent-name").after("<div class='sb-camp-bank'><div class='sb-camp-bank-label'><span class='sb-camp-bank-who'></span><span class='sb-camp-bank-amount'></span></div><div class='sb-camp-bank-bar'><div class='sb-camp-bank-fill'></div></div></div>");
        }
        if (v.role === "spectator")
            this.$(".sb-leave").text("Back to the campaign");
        // the bank meter, under the dealer's name
        var bank = c.bank || 0, left = c.bankLeft == null ? bank : Math.max(0, c.bankLeft);
        var share = bank > 0 ? Math.max(0, Math.min(1, left / bank)) : 0;
        var meter = this.$(".sb-camp-bank");
        var who = t.dealer ? this.shortName(t.dealer) + "'s" : "Their";
        meter.find(".sb-camp-bank-who").text(who.charAt(0).toUpperCase() + who.slice(1) + " bank");
        var amount = meter.find(".sb-camp-bank-amount").empty();
        if (c.beaten) {
            amount.text("broken!").removeAttr("title");
        } else {
            var fullAmount = this.money(left, v.currency) + " / " + this.money(bank, v.currency);
            amount.attr("title", fullAmount)
                .append($("<span class='sb-camp-bank-full'></span>").text(fullAmount))
                .append($("<span class='sb-camp-bank-short'></span>").text(Number(left || 0).toLocaleString() + " / " + Number(bank || 0).toLocaleString()));
        }
        meter.find(".sb-camp-bank-fill").css("width", (c.beaten ? 0 : share * 100) + "%");
        meter.toggleClass("sb-camp-bank-low", share < 0.25 && !c.beaten);
        if (this.lastBankLeft != null && left < this.lastBankLeft) {
            meter.removeClass("sb-camp-hit");
            setTimeout(function () { meter.addClass("sb-camp-hit"); }, 20);
        }
        this.lastBankLeft = left;
        // your money here is the campaign purse
        var balance = this.$(".sb-balance");
        if (v.role === "punter" && balance.length && !balance.find(".sb-camp-purse").length)
            balance.prepend($("<span class='sb-camp-purse'>Purse </span>"));
    };

    P.shortName = function (name) {
        var clean = String(name || "").replace(/^[•\s]+/, "").replace(/\s*\(.*$/, "");
        var words = clean.split(/[\s,]+/).filter(function (w) { return w; });
        // A card title that isn't a person's name ("Yavin 4 Trooper", "Rebel Guard"): the trooper, the guard
        if (/^(Yavin 4 Trooper|Rebel Guard|Rebel Trooper|Echo Base Trooper|Cloud City (Trooper|Technician|Engineer)|Stormtrooper|Moisture Farmer|Jawa)$/i.test(clean))
            return "the " + words[words.length - 1].toLowerCase();
        // A rank is not a name: "Corporal Grenwick" is Grenwick, "Lt. Pol Treidum" is Treidum (not "Lt.")
        if (words.length > 1 && /^(Lieutenant|Lt\.?|Corporal|Cpl\.?|Major|Trooper|Sergeant|Sgt\.?|Captain|Capt\.?|General|Commander|Admiral|Officer|Private)$/i.test(words[0]))
            return words[words.length - 1];
        return words[0] || clean;
    };

    var showClosed = P.showClosed;
    P.showClosed = function (v) {
        var c = (v && v.campaign) || this.campaignFacts;
        if (!c && getUrlParam("campaign") !== "1") {
            showClosed.apply(this, arguments);
            return;
        }
        if (this.closedShown)
            return;
        this.closedShown = true;
        this.closedForGood = true;
        c = c || {};
        var who = this.shortName((v.table || {}).dealer) || "the dealer";
        var net = (v.balance || 0) - (v.startingBalance || 0);
        var overlay = this.$(".sb-overlay").empty().show();
        var card = $("<div class='sb-closed sb-camp-result'></div>");
        var bossBeaten = !!c.beaten && c.role === "boss";
        if (c.beaten) {
            card.addClass("sb-camp-won");
            card.append($("<div class='sb-camp-result-kicker'></div>").text(bossBeaten ? "Boss beaten" : "Bank broken"));
            card.append($("<div class='sb-closed-title'></div>").text("You broke " + who + "'s bank!"));
            if (bossBeaten)
                card.append($("<div class='sb-closed-line'></div>").text("What happens next is about to play."));
        } else {
            card.append($("<div class='sb-closed-title'></div>").text("You leave the table"));
            if (c.bankLeft != null)
                card.append($("<div class='sb-closed-line'></div>").text(who + " still has " + this.plain(c.bankLeft, v.currency) + " in the bank."));
        }
        if (v.role === "punter")
            card.append($("<div class='sb-closed-line'></div>").text(net > 0 ? "You're up " + this.plain(net, v.currency) + "." : net < 0 ? "You're down " + this.plain(-net, v.currency) + "." : "You broke even."));
        if (c.purse != null || v.balance != null)
            card.append($("<div class='sb-closed-line sb-camp-purse-line'></div>").text("Purse: " + this.money(c.purse != null ? c.purse : v.balance, v.currency)));
        var that = this;
        var go = $("<button type='button' class='sb-btn sb-btn-primary'></button>").text(bossBeaten ? "Continue" : "Back to the chapter");
        go.bind("click", function () { that.leaveOnce(); });
        card.append(go);
        overlay.append(card);
        // A boss win goes straight into the chapter's outro and the next chapter. The button only skips the short pause.
        if (bossBeaten)
            setTimeout(function () { that.leaveOnce(); }, 1400);
    };

    P.leaveOnce = function () {
        if (this.leftOnce)
            return;
        this.leftOnce = true;
        this.leaveForCampaign();
    };

    P.plain = function (amount, currency) {
        var n = Math.round(amount || 0);
        return n.toLocaleString("en-US") + (currency === "points" ? (n === 1 ? " point" : " points") : (n === 1 ? " credit" : " credits"));
    };

    var fatal = P.fatal;
    P.fatal = function (text) {
        fatal.apply(this, arguments);
        if (getUrlParam("campaign") === "1")
            this.$(".sb-overlay a[href='hall.html']").attr("href", campaignUrl()).text("Back to the campaign");
        if (Host.hosted)
            this.readyForHost();
    };
})();
