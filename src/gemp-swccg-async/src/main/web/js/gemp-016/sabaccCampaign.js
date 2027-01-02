// The Sabacc Campaign journey page (ticket 1802, #1803). Lando strands you on Tatooine with a few pity
// credits; you win your way from the Dune Sea to Jabba's Palace, the Death Star, Echo Base and Cloud City.
// The server keeps the purse, the banks and the story (GET /sabacc/campaign); this page draws the route, the
// chapter you're looking at, its opponents, and the story pages as a full-screen overlay. The page stays loaded for the
// whole campaign: the tables (sabacc.html) run inside it through campaignHost.js, and it owns the music
// (SabaccScenes.music), which the tables ask to change track (ticket 1849).
var SabaccCampaignPage = (function () {
    // Bill's lair art, in route order, for chapters that don't name their own
    var FALLBACK_ART = ["images/sabacc/bg-dune-ls.png", "images/sabacc/bg-palace-ds.png", "images/sabacc/bg-trooper-ds.png",
        "images/sabacc/bg-trooper-ls.png", "images/sabacc/bg-cloud-ls.png"];
    var PURSE_KEY = "sabaccCampaignPurse";
    var TABLE_PAGE = "sabacc.html";
    var MAP_MUSIC = "audio/sabacc-song.m4a"; // the campaign tables' track, so sitting down doesn't change it

    /** Calls back once the pictures are here, or after a moment: nothing is uncovered before its picture can be drawn. */
    function whenLoaded(images, done) {
        var left = 0, called = false;
        var one = function () {
            if (--left <= 0 && !called) {
                called = true;
                done();
            }
        };
        images = $.grep(images, function (src) { return !!src; });
        left = images.length || 1;
        if (!images.length)
            one();
        $.each(images, function (i, src) {
            var img = new Image();
            img.onload = img.onerror = one;
            img.src = src;
        });
        setTimeout(function () { left = 0; one(); }, 2000);
    }

    /** The pictures of a scene's beats, in order. */
    function sceneBackgrounds(item) {
        return $.map((item && item.beats) || [], function (beat) { return beat.bg ? SabaccScenes.resolve(beat.bg) : null; });
    }

    function SabaccCampaignPage() {
        this.demo = getUrlParam("demo") === "1";
        this.state = null;
        this.picked = null;      // chapter id the player is looking at
        this.story = [];         // pages being shown
        this.storyAt = 0;
        this.busy = false;
        this.ahead = null;       // the prologue's next step, fetched during the last line of a scene
        this.visited = false;    // the map has been drawn since the page loaded
        this.received = {};      // dealerId -> true: has received the player on this visit (AUDIENCES)
        this.marking = [];       // answers awaited from /seen
        this.unmarked = {};      // story pages the server could not mark as seen
    }

    SabaccCampaignPage.prototype.url = function (path) {
        var url = GEMP_SERVER + path;
        var participantId = getUrlParam("participantId");
        if (participantId != null)
            url += (url.indexOf("?") < 0 ? "?" : "&") + "participantId=" + encodeURIComponent(participantId);
        return url;
    };

    // The gamblers who receive you before their first match: dealerId -> the scene
    var AUDIENCES = {
        "jabba": { beats: [
            { bg: "images/sabacc/campaign/palace-entrance.jpg", speaker: "Bib Fortuna", portrait: "images/sabacc/people/bib.png", text: "Jabba has summoned you to the Audience Chamber." },
            { bg: "images/sabacc/campaign/palace-audience.jpg", transition: "fade", speaker: "Bib Fortuna", portrait: "images/sabacc/people/bib.png", text: "Cheespa Jabba. (His Eminence, Jabba the Hutt.)" },
            { speaker: "Jabba the Hutt", portrait: "images/sabacc/campaign/jabba.png", text: "Kee chai chai cun kuta? (What do you want?)" },
            { speaker: "You", text: "A ship, and safe passage out of this system." },
            { speaker: "Jabba the Hutt", portrait: "images/sabacc/campaign/jabba.png", text: "Safe passage is not always possible. Imperial starships love to impound ships for inspection." },
            { speaker: "Jabba the Hutt", portrait: "images/sabacc/campaign/jabba.png", text: "I will consider it. First I want to see how good this legendary sabacc player really is." }
        ] }
    };

    SabaccCampaignPage.prototype.start = function () {
        var that = this;
        $(".cp-restart").click(function () { that.restart(); });
        $(".cp-story-again").click(function () { that.storySoFar(); });
        $(".cp-prologue-again").click(function () { that.replayPrologue(); });
        $(".cp-sound").click(function () {
            SabaccScenes.music.toggle();
            that.drawSound();
        });
        CampaignHost.setMusic(SabaccScenes.music);
        // The Hall link, while a match of this campaign is running: leaving for the Hall ends the match
        $("a.cp-back").click(function (e) {
            var state = that.state || {};
            if (!(state.activeGameId || (state.prologue && state.prologue.gameId)))
                return;
            e.preventDefault();
            var href = $(this).attr("href");
            that.post("/sabacc/campaign/leave", {}, function () { window.location.href = href; });
        });
        $(document).keydown(function (e) {
            if ($(".cp-story").is(":visible") && (e.which === 13 || e.which === 32 || e.which === 39)) {
                e.preventDefault();
                that.nextPage();
            }
        });
        this.load();
    };

    /** Reads the campaign and shows it; {@code got}, if given, takes the answer instead (null: it could not be read). */
    SabaccCampaignPage.prototype.load = function (got) {
        var that = this;
        if (this.demo) {
            this.show(SabaccCampaignDemo.state());
            return;
        }
        $.ajax({
            type: "GET", url: this.url("/sabacc/campaign"), cache: false, dataType: "json", timeout: 30000,
            success: function (body) {
                if (got)
                    got(body);
                else
                    that.show(body);
            },
            error: function (xhr) {
                if (xhr && xhr.status === 401 && window.Visitor && !that.visitorAsked) {
                    // Nobody signed in, and no guest id yet: get one, and play as a visitor
                    that.visitorAsked = true;
                    Visitor.visit(function () { that.load(got); });
                    return;
                }
                $("body").removeClass("cp-in-prologue");
                CampaignHost.uncover();
                if (xhr && xhr.status === 401)
                    that.fatal("Log in to play the campaign.", "hall.html", "Go to the Hall");
                else
                    that.fatal("The campaign could not be loaded.", "hall.html", "Back to the Hall");
                if (got)
                    got(null);
            }
        });
    };

    SabaccCampaignPage.prototype.post = function (path, data, done) {
        var that = this;
        if (this.demo) {
            done(SabaccCampaignDemo.post(path, data));
            return;
        }
        var participantId = getUrlParam("participantId");
        if (participantId != null)
            data.participantId = participantId;
        $.ajax({
            type: "POST", url: GEMP_SERVER + path, data: data, dataType: "json", timeout: 30000,
            success: function (body) { done(body); },
            error: function (xhr) {
                var msg = null;
                try { msg = JSON.parse(xhr.responseText).error; } catch (e) { /* not JSON */ }
                that.busy = false;
                that.toast(msg || "That didn't work. Try again in a moment.");
                done(null);
            }
        });
    };

    // ---- drawing
    SabaccCampaignPage.prototype.show = function (state) {
        var that = this;
        if (!state)
            return;
        // Chapters the server keeps out of sight until they open (Bill, 25 Dec 2026: show the way to Jabba's Palace
        // only) are left off the map altogether
        if (state.chapters)
            state.chapters = $.grep(state.chapters, function (ch) { return !ch.hidden; });
        if (state.pendingStory)
            state.pendingStory = $.grep(state.pendingStory, function (page) { return !that.unmarked[page.id]; });
        this.state = state;
        this.drawPurse();
        if (!state.started) {
            $("body").removeClass("cp-in-prologue");
            CampaignHost.uncover();
            this.drawStart();
            return;
        }
        if (state.prologue && !this.demo) {
            this.playPrologue(state);
            return;
        }
        $("body").removeClass("cp-in-prologue");
        if (!this.demo)
            SabaccScenes.music.play(MAP_MUSIC);
        this.drawSound();
        $(".cp-prologue-again").toggle(!!state.prologueAvailable);
        var chapters = state.chapters || [];
        if (this.advanceAfterBoss) {
            this.picked = this.currentChapterId();
            this.advanceAfterBoss = false;
        }
        if (!this.picked || !this.chapter(this.picked) || this.chapter(this.picked).state === "locked")
            this.picked = this.currentChapterId();
        this.drawRoute();
        this.drawChapter();
        if (state.pendingStory && state.pendingStory.length && !$(".cp-story").is(":visible"))
            this.openStory(state.pendingStory, true);
        $(".cp-story-again, .cp-dot").toggle(!!(state.storySoFar && state.storySoFar.length));
        $(".cp-restart").show();
        if (!chapters.length)
            $(".cp-chapter").html("<p class='cp-chapter-locked'>The campaign has no chapters yet.</p>");
        // Opened (or refreshed) while a table is running: straight back to it. Later the map offers it as a button.
        var first = !this.visited;
        this.visited = true;
        if (first && state.activeGameId)
            this.openTable(state.activeGameId);
        else
            CampaignHost.uncover();
        if (!(state.pendingStory && state.pendingStory.length))
            this.showRewards();
        if (this.bossBeaten && !(state.pendingStory && state.pendingStory.length)) {
            var boss = this.bossBeaten;
            this.bossBeaten = null;
            if (window.Visitor && Visitor.guest())
                Visitor.afterBoss(boss, null, (state.credits || {}).chapter);
        }
    };

    /** "200 credits": of the account, not of the purse. */
    function accountCredits(amount) {
        return Number(amount || 0).toLocaleString("en-US") + (amount === 1 ? " credit" : " credits");
    }

    /**
     * What was finished, once its story has been told: the achievements and the credits for the account, on one screen. The
     * server keeps them until they were seen.
     */
    SabaccCampaignPage.prototype.showRewards = function () {
        var that = this, state = this.state, news = state.rewards || [], credits = state.credits || {};
        if (!news.length || $(".cp-reward").length)
            return;
        var finished = $.grep(news, function (n) { return n.what === "campaign"; }).length > 0;
        var last = news[news.length - 1], total = 0, list = $("<ul></ul>");
        $.each(news, function (i, n) {
            total += n.credits;
            var chapter = n.chapter ? (state.chapters || [])[n.chapter - 1] : null;
            var name = n.what === "campaign" ? "The whole campaign" : n.what === "prologue" ? "The prologue" : "Chapter " + n.chapter + (chapter && chapter.title ? ": " + chapter.title : "");
            var row = $("<li></li>").append($("<span class='cp-reward-what'></span>").text(name),
                $("<span class='cp-reward-credits'></span>").text(n.credits ? "+" + accountCredits(n.credits) : "paid before"));
            if (n.achievement)
                row.append($("<span class='cp-reward-achievement'></span>").text("Achievement: " + n.achievement));
            list.append(row);
        });
        var title = finished ? "You finished the Sabacc Campaign" : last.what === "prologue" ? "You finished the prologue" : "You finished chapter " + last.chapter;
        var box = $("<div class='cp-reward-box'></div>").append($("<h2 id='cp-reward-title'></h2>").text(title), list);
        if (total > 0) {
            var foils = credits.foil > 0 ? Math.floor(total / credits.foil) : 0;
            box.append($("<p class='cp-reward-total'></p>").text(accountCredits(total) + " are on your account."));
            if (foils > 0)
                box.append($("<p></p>").text("That pays the Merchant's fee for " + (foils === 1 ? "a foil" : foils + " foils") + ". Each also takes four copies of the card."));
        } else
            box.append($("<p></p>").text("The credits for this are paid once, and you have had them."));
        var layer = $("<div class='cp-reward' role='dialog' aria-modal='true' aria-labelledby='cp-reward-title'></div>");
        var close = function () {
            layer.remove();
            state.rewards = [];
            that.post("/sabacc/campaign/rewards/seen", {}, function () { });
        };
        box.append($("<button type='button' class='cp-btn cp-btn-primary'>Continue</button>").click(close));
        layer.append(box).keydown(function (e) {
            if (e.which === 27)
                close();
            e.stopPropagation();
        });
        $("body").append(layer);
        layer.find("button").focus();
    };

    /** What finishing this chapter, or the campaign, still pays; null when it was paid. */
    SabaccCampaignPage.prototype.stillPays = function (chapterNumber, chapters) {
        var c = this.state.credits;
        if (!c || !(c.chapter > 0) || $.inArray(chapterNumber, c.paidChapters || []) >= 0)
            return null;
        var all = chapterNumber === chapters && !c.paidCampaign && c.campaign > 0 ? " and the whole campaign " + accountCredits(c.campaign) + " more" : "";
        return c.visitor ? "With a free account, finishing this chapter pays " + accountCredits(c.chapter) + all + "."
            : "Finishing this chapter pays " + accountCredits(c.chapter) + " to your account" + all + ".";
    };

    SabaccCampaignPage.prototype.drawSound = function () {
        $(".cp-sound").show().text(SabaccScenes.music.level() > 0 ? "Sound on" : "Sound off");
    };

    SabaccCampaignPage.prototype.chapter = function (id) {
        var list = (this.state && this.state.chapters) || [];
        for (var i = 0; i < list.length; i++)
            if (list[i].id === id)
                return list[i];
        return null;
    };

    SabaccCampaignPage.prototype.chapterIndex = function (id) {
        var list = (this.state && this.state.chapters) || [];
        for (var i = 0; i < list.length; i++)
            if (list[i].id === id)
                return i;
        return 0;
    };

    SabaccCampaignPage.prototype.currentChapterId = function () {
        var list = (this.state && this.state.chapters) || [];
        if (this.state.chapter && this.chapter(this.state.chapter))
            return this.state.chapter;
        var last = null;
        for (var i = 0; i < list.length; i++) {
            if (list[i].state === "open")
                return list[i].id;
            if (list[i].state === "done")
                last = list[i].id;
        }
        return last || (list[0] && list[0].id);
    };

    SabaccCampaignPage.prototype.artFor = function (chapter) {
        if (chapter && chapter.art)
            return chapter.art;
        return FALLBACK_ART[Math.min(this.chapterIndex(chapter && chapter.id), FALLBACK_ART.length - 1)];
    };

    SabaccCampaignPage.prototype.money = function (amount) {
        return typeof formatPrice === "function" ? formatPrice(amount) : String(amount) + " credits";
    };

    SabaccCampaignPage.prototype.drawPurse = function () {
        // Before Begin there is no purse yet (Lando's pity money comes with the prologue): don't show a 0
        $(".cp-purse").toggle(!!this.state.started);
        var purse = this.state.purse || 0;
        var el = $(".cp-purse-amount").html(this.money(purse));
        var before = null;
        try { before = window.localStorage.getItem(PURSE_KEY); } catch (e) { /* storage off */ }
        if (before != null && String(before) !== String(purse)) {
            el.removeClass("cp-purse-bump");
            setTimeout(function () { el.addClass("cp-purse-bump"); }, 30);
        }
        try { window.localStorage.setItem(PURSE_KEY, String(purse)); } catch (e) { /* storage off */ }
    };

    SabaccCampaignPage.prototype.drawStart = function () {
        var that = this;
        $(".cp-route").empty();
        $(".cp-scene").css("background-image", "url('" + FALLBACK_ART[4] + "')");
        $(".cp-story-again, .cp-restart, .cp-dot").hide();
        var box = $("<div class='cp-start'></div>");
        box.append($("<p></p>").text("Lando Calrissian took everything you had at his table, then left you on Tatooine with a handful of credits. Play your way off the planet, find him, and win it all back."));
        var c = this.state.credits;
        if (c && c.chapter > 0 && !c.paidCampaign)
            box.append($("<p class='cp-start-pays'></p>").text((c.visitor ? "With a free account, each chapter pays " : "Each chapter pays ") + accountCredits(c.chapter)
                + (c.visitor ? "" : " to your account") + " the first time you finish it, and the whole campaign " + accountCredits(c.campaign) + " more."));
        var go = $("<button type='button' class='cp-btn cp-btn-primary'>Begin</button>");
        go.click(function () {
            if (that.busy)
                return;
            that.busy = true;
            that.post("/sabacc/campaign/start", {}, function (body) {
                that.busy = false;
                if (body)
                    that.show(body);
            });
        });
        box.append(go);
        $(".cp-chapter").empty().append(box);
    };

    SabaccCampaignPage.prototype.drawRoute = function () {
        var that = this;
        var route = $(".cp-route").empty();
        var list = this.state.chapters || [];
        var reached = 0;
        $.each(list, function (i, ch) {
            if (ch.state !== "locked")
                reached = i;
            var stop = $("<button type='button' class='cp-stop'></button>").addClass("cp-stop-" + (ch.state || "locked"));
            if (ch.id === that.picked)
                stop.addClass("cp-stop-picked");
            var disc = $("<div class='cp-stop-disc'></div>");
            if (ch.state !== "locked")
                disc.css("background-image", "url('" + that.artFor(ch) + "')");
            stop.append(disc);
            stop.append($("<div class='cp-stop-name'></div>").text(ch.title || ""));
            stop.append($("<div class='cp-stop-place'></div>").text(ch.location || ""));
            stop.attr("aria-label", (ch.title || "Chapter " + (i + 1)) + ", " + (ch.state === "done" ? "done" : ch.state === "open" ? "open" : "locked"));
            if (ch.state === "locked")
                stop.attr("disabled", "disabled");
            else
                stop.click(function () { that.picked = ch.id; that.drawRoute(); that.drawChapter(); });
            route.append(stop);
        });
        // The prologue stays on the map as its own first stop: replay it any time (Bill, 25 Dec 2026)
        if (this.state.prologueAvailable) {
            var pro = $("<button type='button' class='cp-stop cp-stop-done cp-stop-prologue'></button>");
            pro.append($("<div class='cp-stop-disc'></div>").css("background-image", "url('" + FALLBACK_ART[4] + "')"));
            pro.append($("<div class='cp-stop-name'></div>").text("Prologue"));
            pro.append($("<div class='cp-stop-place'></div>").text("Cloud City"));
            pro.attr("aria-label", "Prologue, replay it");
            pro.click(function () { that.replayPrologue(); });
            route.prepend(pro);
        }
        // the travelled part of the line
        var share = list.length > 1 ? reached / (list.length - 1) : 0;
        route.append($("<div class='cp-route-done'></div>").css("width", (88 * share) + "%"));
    };

    SabaccCampaignPage.prototype.drawChapter = function () {
        var that = this;
        var ch = this.chapter(this.picked);
        var host = $(".cp-chapter").empty();
        if (!ch)
            return;
        $(".cp-scene").css("background-image", "url('" + this.artFor(ch) + "')");
        var i = this.chapterIndex(ch.id);
        var head = $("<div class='cp-chapter-head'></div>");
        head.append($("<div class='cp-chapter-num'></div>").text("Chapter " + (i + 1)));
        head.append($("<h2 class='cp-chapter-title'></h2>").text(ch.title || ""));
        head.append($("<div class='cp-chapter-place'></div>").text((ch.location || "") + (ch.variant ? " · " + this.variantName(ch.variant) + " Sabacc" : "")));
        var pays = this.stillPays(i + 1, (this.state.chapters || []).length);
        if (pays)
            head.append($("<div class='cp-chapter-pays'></div>").text(pays));
        if (ch.state === "done" && ch.prize && ch.prize.title)
            head.append($("<div class='cp-chapter-prize'></div>").text("Won: " + ch.prize.title));
        if (ch.arrival && ch.arrival.length) {
            var arrival = $("<button type='button' class='cp-btn cp-chapter-arrival'>How you got here</button>");
            arrival.click(function () { that.openStory(ch.arrival, false); });
            head.append(arrival);
        }
        host.append(head);
        if (this.state.finished && i === (this.state.chapters || []).length - 1)
            host.append($("<div class='cp-finished'></div>").text("You got your revenge. The tables are still open if you want more."));
        else if (this.state.badEnding && i === (this.state.chapters || []).length - 1)
            host.append($("<div class='cp-finished'></div>").text("Lando got away with it. Sit down with him again if you want another try."));

        var row = $("<div class='cp-opponents'></div>");
        var names = {};
        var shown = (ch.opponents || []).slice(0);
        $.each(shown, function (j, o) { names[o.dealerId] = o.name || o.dealerId; });
        // The boss keeps their place at the end, locked or not: nobody has to look for them (Bill, 31 Dec 2026)
        $.each(shown, function (j, o) { row.append(that.opponentCard(ch, o, names)); });
        host.append(row);
    };

    SabaccCampaignPage.prototype.variantName = function (v) {
        return { DUNE_SEA: "Dune Sea", JABBAS_PALACE: "Jabba's Palace", TROOPER: "Trooper", CLOUD_CITY: "Cloud City" }[v] || v;
    };

    SabaccCampaignPage.prototype.opponentCard = function (ch, o, names) {
        var that = this;
        var state = o.state || "locked";
        var card = $("<div class='cp-opp'></div>").addClass("cp-opp-" + state);
        var art = $("<div class='cp-opp-art'></div>").css("background-image", "url('" + (o.portrait || "images/sabacc/" + o.dealerId + ".png") + "')");
        if (o.side)
            art.append($("<span class='cp-opp-side'></span>").addClass(o.side === "DARK" ? "cp-side-dark" : "cp-side-light").text(o.side === "DARK" ? "Dark" : "Light"));
        if (o.role === "boss")
            art.append($("<span class='cp-opp-boss'>Boss</span>"));
        card.append(art);
        var body = $("<div class='cp-opp-body'></div>");
        body.append($("<div class='cp-opp-name'></div>").text(o.name || o.dealerId));
        if (o.blurb)
            body.append($("<div class='cp-opp-blurb'></div>").text(o.blurb));
        if (o.minBet || o.maxBet)
            body.append($("<div class='cp-opp-stakes'></div>").html("Bets " + this.money(o.minBet || 1) + " to " + this.money(o.maxBet || o.minBet || 1)));
        body.append(this.bankMeter(o));
        if (state === "locked")
            body.append(o.why ? $("<div class='cp-opp-need'></div>").text(o.why) : this.needs(o, names));
        else if (o.canSit === false && o.why && !this.state.activeGameId)
            // Open but out of reach (e.g. "You need 15 credits"): say why the button is greyed out
            body.append($("<div class='cp-opp-need'></div>").text(o.why));
        var sit = $("<button type='button' class='cp-btn'></button>");
        if (state === "beaten")
            sit.text("Play again");
        else if (state === "open")
            sit.addClass("cp-btn-primary").text(o.role === "boss" ? "Face " + this.firstName(o.name) : "Sit down");
        else
            sit.text("Locked").attr("disabled", "disabled");
        if (state !== "locked" && (o.canSit === false || (this.state.purse || 0) < (o.minBet || 1)))
            sit.attr("disabled", "disabled").attr("title", o.why || "Your purse can't cover the minimum bet");
        if (this.state.activeGameId && state !== "locked") {
            sit.removeAttr("disabled").removeClass("cp-btn-primary").text("Back to your table");
            sit.unbind("click").click(function () { that.openTable(that.state.activeGameId); });
            card.append(body.append(sit));
            return card;
        }
        sit.click(function () { that.sit(o, sit); });
        body.append(sit);
        card.append(body);
        return card;
    };

    SabaccCampaignPage.prototype.firstName = function (name) {
        if (!name)
            return "them";
        var clean = String(name || "").replace(/^[•\s]+/, "").replace(/\s*\(.*$/, "");
        var words = clean.split(/[\s,]+/).filter(function (w) { return w; });
        // A rank is not a name: "Corporal Grenwick" is Grenwick, "Lt. Pol Treidum" is Treidum (not "Lt.")
        if (words.length > 1 && /^(Lieutenant|Lt\.?|Corporal|Cpl\.?|Major|Trooper|Sergeant|Sgt\.?|Captain|Capt\.?|General|Commander|Admiral|Officer|Private)$/i.test(words[0]))
            return words[words.length - 1];
        return words[0] || clean;
    };

    SabaccCampaignPage.prototype.bankMeter = function (o) {
        var bank = o.bank || 0, left = o.bankLeft == null ? bank : o.bankLeft;
        var share = bank > 0 ? Math.max(0, Math.min(1, left / bank)) : 0;
        var box = $("<div class='cp-bank'></div>");
        if (share < 0.25 && o.state !== "beaten")
            box.addClass("cp-bank-low");
        box.append($("<div class='cp-bank-label'></div>").append($("<span>Their bank</span>"))
            .append($("<span class='cp-money'></span>").html(o.state === "beaten" ? "broken" : this.money(left) + " / " + this.money(bank))));
        box.append($("<div class='cp-bank-bar'></div>").append($("<div class='cp-bank-fill'></div>").css("width", (o.state === "beaten" ? 0 : share * 100) + "%")));
        return box;
    };

    SabaccCampaignPage.prototype.needs = function (o, names) {
        var req = o.requires || {};
        if (req.any)
            return $("<div class='cp-opp-need'></div>").text("Beat any " + req.any + " gamblers here first" + (req.purse ? ", and have " + this.money(req.purse) + " in your purse." : "."));
        var parts = [];
        var beat = $.map(req.beaten || [], function (id) { return names[id] || id; });
        if (beat.length)
            parts.push("break " + beat.join(" and ") + (beat.length > 1 ? "'s banks" : "'s bank"));
        var need = $("<div class='cp-opp-need'></div>");
        var html = parts.length ? "To sit here, " + $("<span></span>").text(parts.join("")).html() : "Not yet";
        if (req.purse)
            html += (parts.length ? " and have " : ": have ") + "<b>" + this.money(req.purse) + "</b> in your purse";
        return need.html(html + ".");
    };

    // ---- actions
    /**
     * Sits down with a gambler. One who receives you first (AUDIENCES) has his scene before the first match of this visit;
     * both ways out of it, Skip and its last line, lead to takeSeat(), never back here: that would play it again, for ever.
     * tools/campaign-skip-check.py sits down with every gambler of campaign.json both ways.
     */
    SabaccCampaignPage.prototype.sit = function (o, button) {
        var that = this, scene = AUDIENCES[o.dealerId];
        if (this.busy)
            return;
        if (!scene || this.received[o.dealerId] || o.state === "locked" || !window.SabaccScenes) {
            this.takeSeat(o, button);
            return;
        }
        this.received[o.dealerId] = true;
        var play = function () { that.takeSeat(o, button); };
        SabaccScenes.play(scene, { skipLabel: "Skip", onSkip: play, onDone: play });
    };

    /** Asks the server for the match, and opens its table. */
    SabaccCampaignPage.prototype.takeSeat = function (o, button) {
        var that = this;
        this.busy = true;
        button.attr("disabled", "disabled").text("Shuffling…");
        this.post("/sabacc/campaign/sit", { dealerId: o.dealerId }, function (body) {
            that.busy = false;
            if (body && body.gameId) {
                that.openTable(body.gameId);
                return;
            }
            if (body && body.error)
                that.toast(body.error);
            that.drawChapter();
        });
    };

    /**
     * Opens a table inside this page. opts: prologue (a step of the prologue: Back leaves the page, not the table);
     * hold (load it out of sight; CampaignHost.current().show() brings it on).
     */
    SabaccCampaignPage.prototype.openTable = function (gameId, opts) {
        var that = this;
        opts = opts || {};
        return CampaignHost.play({
            page: TABLE_PAGE, gameId: gameId, title: "Sabacc table",
            params: { campaign: 1, participantId: getUrlParam("participantId") },
            hold: opts.hold, back: !opts.prologue,
            cover: opts.prologue ? null : this.artFor(this.chapter(this.picked)),
            onFinished: function (result, done) { that.tableOver(gameId, result, done, 0); }
        });
    };

    /** The table is over (or left): what comes next is drawn behind its last picture, which then fades. */
    SabaccCampaignPage.prototype.tableOver = function (gameId, result, done, tries) {
        var that = this;
        this.load(function (state) {
            if (state && result && tries < 6 && (state.activeGameId === gameId || (state.prologue && state.prologue.gameId === gameId))) {
                // the server is still closing the table
                setTimeout(function () { that.tableOver(gameId, result, done, tries + 1); }, 400);
                return;
            }
            if (!state) {
                done();
                return;
            }
            if (result && result.boss && result.beaten) {
                that.advanceAfterBoss = true;
                that.bossBeaten = result.name || "the boss";
            }
            var next = state.prologue && state.prologue.item;
            if (state.prologue && (state.prologue.gameId || (next && next.type === "table"))) {
                // From one table straight to the next: this one stays in sight until that one is there
                that.show(state);
                return;
            }
            whenLoaded(state.prologue ? sceneBackgrounds(next).slice(0, 1) : [], function () {
                that.show(state);
                done();
            });
        });
    };

    SabaccCampaignPage.prototype.restart = function () {
        var that = this;
        if (!window.confirm("Start the campaign over? Your purse and progress go back to the beginning."))
            return;
        this.post("/sabacc/campaign/start", { restart: "true" }, function (body) {
            if (body) {
                that.picked = null;
                that.show(body);
            }
        });
    };

    SabaccCampaignPage.prototype.storySoFar = function () {
        if (this.state && this.state.storySoFar && this.state.storySoFar.length)
            this.openStory(this.state.storySoFar, false);
    };

    // ---- story pages
    SabaccCampaignPage.prototype.openStory = function (pages, markSeen) {
        this.story = pages.slice(0);
        this.storyAt = 0;
        this.storyMarks = !!markSeen;
        this.drawPage();
    };

    SabaccCampaignPage.prototype.drawPage = function () {
        var that = this;
        var page = this.story[this.storyAt];
        var box = $(".cp-story").empty();
        if (!page) {
            box.hide();
            return;
        }
        if (page.beats && page.beats.length && window.SabaccScenes) {
            box.hide();
            SabaccScenes.play({ beats: page.beats, flights: page.flights }, {
                skipLabel: "Skip",
                // New on the way: Skip leaves all of it for the map. Looking back at the story, it goes on to the next scene.
                onSkip: function () { that.storyMarks ? that.finishStory() : that.nextPage(); },
                onDone: function () { that.nextPage(); }
            });
            return;
        }
        var ch = this.chapter(this.picked);
        box.append($("<div class='cp-story-art'></div>").css("background-image", "url('" + (page.art || this.artFor(ch)) + "')"));
        box.append("<div class='cp-story-shade'></div>");
        var skip = $("<button type='button' class='cp-link cp-story-skip'>Skip</button>");
        skip.click(function () { that.finishStory(); });
        box.append(skip);
        var inner = $("<div class='cp-story-box'></div>");
        if (page.kicker || page.chapter)
            inner.append($("<div class='cp-story-kicker'></div>").text(page.kicker || page.chapter));
        inner.append($("<div class='cp-story-title'></div>").text(page.title || ""));
        inner.append($("<div class='cp-story-text'></div>").text(page.text || ""));
        var nav = $("<div class='cp-story-nav'></div>");
        if (this.story.length > 1)
            nav.append($("<span class='cp-story-count'></span>").text((this.storyAt + 1) + " / " + this.story.length));
        var last = this.storyAt === this.story.length - 1;
        var next = $("<button type='button' class='cp-btn cp-btn-primary'></button>").text(last ? "Continue" : "Next");
        next.click(function () { that.nextPage(); });
        nav.append(next);
        inner.append(nav);
        box.append(inner).show();
        next.focus();
    };

    SabaccCampaignPage.prototype.nextPage = function () {
        var page = this.story[this.storyAt];
        if (page && this.storyMarks)
            this.markSeen(page);
        this.storyAt++;
        if (this.storyAt >= this.story.length)
            this.finishStory();
        else
            this.drawPage();
    };

    /** Tells the server that a page was seen. One it could not take is not shown again on this visit: the map comes first. */
    SabaccCampaignPage.prototype.markSeen = function (page) {
        var that = this;
        if (!page || !page.id)
            return;
        var answered = $.Deferred();
        this.marking.push(answered.promise());
        this.post("/sabacc/campaign/seen", { pageId: page.id }, function (body) {
            if (!body)
                that.unmarked[page.id] = true;
            answered.resolve();
        });
    };

    SabaccCampaignPage.prototype.finishStory = function () {
        var that = this;
        if (this.storyMarks) {
            for (var i = this.storyAt; i < this.story.length; i++)
                this.markSeen(this.story[i]);
        }
        this.story = [];
        $(".cp-story").hide().empty();
        if (this.storyMarks && !this.demo)
            // Only once the server has them all as seen: asked earlier, it would send the same story again
            $.when.apply($, this.marking).done(function () {
                that.marking = [];
                that.load();
            });
        else if (this.storyMarks && this.demo)
            this.show(SabaccCampaignDemo.state());
    };

    // ---- the playable prologue (prologue.json; sabaccScenes.js plays its scenes, sabacc.html its tables)
    SabaccCampaignPage.prototype.playPrologue = function (state) {
        var that = this;
        var pr = state.prologue || {};
        var item = pr.item;
        var arriving = !$("body").hasClass("cp-in-prologue");
        $("body").addClass("cp-in-prologue");
        if (!item) {
            this.post("/sabacc/campaign/prologue/skip", {}, function (body) { that.leavePrologue(body); });
            return;
        }
        if (pr.gameId || item.type === "table") {
            // The scripted table: straight to it (sitting again returns the same table)
            if (pr.gameId) {
                this.showPrologueTable(pr.gameId);
                return;
            }
            this.post("/sabacc/campaign/prologue/sit", {}, function (body) {
                if (body && body.gameId)
                    that.showPrologueTable(body.gameId);
                else {
                    if (body && body.error)
                        that.toast(body.error);
                    that.leavePrologue(null);
                }
            });
            return;
        }
        if (this.playingScene === pr.step)
            return;
        this.playingScene = pr.step;
        var pictures = sceneBackgrounds(item);
        whenLoaded(pictures, function () { }); // the scene's places, before they are needed
        SabaccScenes.play(item, {
            // On the way through, the track goes on from the step before; a scene that wants another names it
            music: arriving ? pr.music : null,
            vars: { ship: (pr.ship || {}).name },
            onBeat: function (at, count) {
                // (the last scene of all counts as watched only once it is over)
                if (at === count - 1 && pr.step + 1 < pr.steps)
                    that.fetchAhead(pr);
            },
            onDone: function () {
                // The scene fades out over its own last place, which stays until the next step is on the screen
                CampaignHost.cover(pictures[pictures.length - 1]);
                that.fetchAhead(pr).done(function (body) {
                    that.ahead = null;
                    that.playingScene = null;
                    if (body && body.prologue)
                        that.show(body);
                    else
                        that.leavePrologue(body);
                });
            },
            onSkip: function () {
                CampaignHost.cover(pictures[pictures.length - 1]);
                that.skipPrologue();
            }
        });
        CampaignHost.uncover();
    };

    /**
     * The step after a scene: asked for as the scene's last line comes up, so that a table is loaded, out of sight, by the
     * time the player has read it. Answers a promise of the campaign as it is then.
     */
    SabaccCampaignPage.prototype.fetchAhead = function (pr) {
        var that = this;
        if (this.ahead && this.ahead.step === pr.step)
            return this.ahead.promise;
        var answer = $.Deferred();
        this.ahead = { step: pr.step, promise: answer.promise() };
        this.post("/sabacc/campaign/prologue/next", { step: pr.step }, function (body) {
            var item = body && body.prologue && body.prologue.item;
            if (!item || item.type !== "table" || body.prologue.gameId) {
                answer.resolve(body);
                return;
            }
            that.post("/sabacc/campaign/prologue/sit", {}, function (sat) {
                if (sat && sat.gameId) {
                    body.prologue.gameId = sat.gameId;
                    that.openTable(sat.gameId, { prologue: true, hold: true });
                }
                answer.resolve(body);
            });
        });
        return this.ahead.promise;
    };

    SabaccCampaignPage.prototype.showPrologueTable = function (gameId) {
        var game = CampaignHost.current();
        if (!game || game.gameId !== gameId || game.isOver())
            game = this.openTable(gameId, { prologue: true, hold: true });
        game.show();
    };

    SabaccCampaignPage.prototype.skipPrologue = function () {
        var that = this;
        var skip = function () {
            that.ahead = null;
            if (CampaignHost.current())
                CampaignHost.current().remove();
            that.post("/sabacc/campaign/prologue/skip", {}, function (body) { that.leavePrologue(body); });
        };
        // a table that is just being opened must be there before the skip lets go of it
        if (this.ahead)
            this.ahead.promise.done(skip);
        else
            skip();
    };

    SabaccCampaignPage.prototype.leavePrologue = function (body) {
        this.playingScene = null;
        this.ahead = null;
        if (body && !body.error)
            this.show(body);
        else
            this.load();
    };

    SabaccCampaignPage.prototype.replayPrologue = function () {
        var that = this;
        if (this.busy)
            return;
        this.busy = true;
        this.post("/sabacc/campaign/prologue/replay", {}, function (body) {
            that.busy = false;
            if (body && body.error)
                that.toast(body.error);
            else if (body)
                that.show(body);
        });
    };

    SabaccCampaignPage.prototype.toast = function (text) {
        var t = $(".cp-toast").text(text).stop(true, true).fadeIn(150);
        clearTimeout(this.toastTimer);
        this.toastTimer = setTimeout(function () { t.fadeOut(400); }, 3500);
    };

    SabaccCampaignPage.prototype.fatal = function (text, href, label) {
        // Logged out or broken: nothing to reread or restart, and no purse to show
        $(".cp-story-again, .cp-restart, .cp-dot, .cp-purse").hide();
        $(".cp-route").empty();
        $(".cp-chapter").empty().append($("<div class='cp-start'></div>").append($("<p></p>").text(text))
            .append($("<a class='cp-btn cp-btn-primary'></a>").attr("href", href).text(label)));
    };

    return SabaccCampaignPage;
})();

// A worked example of the server's answer, so the page can be looked at with ?demo=1 before the campaign has
// content (and in screenshots). Nothing here is sent to the server.
var SabaccCampaignDemo = (function () {
    var s = null;
    function opp(id, name, side, role, bank, left, min, max, state, blurb, requires) {
        return { dealerId: id, name: name, portrait: "images/sabacc/" + (id.indexOf("jawa") === 0 ? "iasa" : id) + ".png", side: side, role: role,
            bank: bank, bankLeft: left, minBet: min, maxBet: max, state: state, blurb: blurb, requires: requires || {} };
    }
    function fresh() {
        return {
            started: true, finished: false, purse: 50, currency: "credits", chapter: "tatooine",
            pendingStory: [
                { id: "prologue-1", kicker: "Prologue", title: "A perfect sabacc", text: "Cloud City, one bad night ago. Lando Calrissian turned over a perfect sabacc and smiled like he'd known all along." },
                { id: "prologue-2", kicker: "Prologue", title: "The cargo hold", text: "You woke up in a freighter's cargo hold, bound for Tatooine. Everything you owned now belongs to Lando." },
                { id: "prologue-3", kicker: "Prologue", title: "Fifty credits", text: "A transfer arrives: 50 credits. \"For the road, friend. No hard feelings.\" Plenty of hard feelings." }
            ],
            storySoFar: [],
            chapters: [
                { id: "tatooine", title: "Stranded", location: "Tatooine: Dune Sea", variant: "DUNE_SEA", art: "images/sabacc/bg-dune-ls.png", state: "open",
                    prize: { title: "Passage to Jabba's Palace" },
                    opponents: [
                        opp("jawa-light", "Jawa scavenger", "LIGHT", "regular", 100, 62, 1, 20, "open", "Trades in droids, scrap and very bad odds."),
                        opp("jawa-dark", "Jawa trader", "DARK", "regular", 100, 100, 1, 20, "open", "Swears every card in his deck is genuine."),
                        opp("rkik", "R'kik D'nec", "LIGHT", "boss", 400, 400, 5, 60, "locked", "Wins double, and never lets you forget it.",
                            { beaten: ["jawa-light", "jawa-dark"], purse: 100 })
                    ] },
                { id: "palace", title: "The Hutt's Table", location: "Jabba's Palace: Audience Chamber", variant: "JABBAS_PALACE", state: "locked", opponents: [] },
                { id: "deathstar", title: "Tractor Beam", location: "Death Star", variant: "TROOPER", state: "locked", opponents: [] },
                { id: "echobase", title: "The Massassi outpost", location: "Yavin 4: Docking Bay", variant: "TROOPER", state: "locked", opponents: [] },
                { id: "cloudcity", title: "Revenge", location: "Cloud City: Casino", variant: "CLOUD_CITY", state: "locked", opponents: [] }
            ]
        };
    }
    return {
        state: function () {
            if (!s)
                s = { started: false, purse: 0, chapters: [] };
            return s;
        },
        post: function (path, data) {
            if (path === "/sabacc/campaign/start") {
                s = fresh();
                return s;
            }
            if (path === "/sabacc/campaign/seen" && s) {
                s.storySoFar.push.apply(s.storySoFar, $.grep(s.pendingStory, function (p) { return p.id === data.pageId; }));
                s.pendingStory = $.grep(s.pendingStory, function (p) { return p.id !== data.pageId; });
                return s;
            }
            return { error: "This is the demo page: sitting down needs the real campaign." };
        }
    };
})();

$(document).ready(function () {
    new SabaccCampaignPage().start();
});
