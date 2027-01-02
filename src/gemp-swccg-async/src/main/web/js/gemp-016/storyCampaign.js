// The Light Side Campaign's page (docs/story-campaign.md). The server plays the story; this page shows where it stands
// ("step") and sends what the player does. Every answer is the whole campaign as it stands then, so show() can draw any
// step at any time: after a reload, a game, or a server restart. Scenes are played by sabaccScenes.js, the overworld is
// storyMap.js, and the SWCCG games run inside the page through campaignHost.js.
var StoryCampaignPage = (function () {
    function el(tag, cls, text) {
        var node = $("<" + tag + "></" + tag + ">").addClass(cls || "");
        return text == null ? node : node.text(text);
    }

    function button(label, cls, click) {
        return $("<button type='button'></button>").addClass("st-button " + (cls || "")).text(label).click(click);
    }

    function picture(name) {
        var url = StoryArt.url(name);
        return url ? "url('" + url + "')" : "none";
    }

    function StoryCampaignPage() {
        this.root = $("#story");
        this.now = null;      // the campaign as the server last told it
        this.map = null;      // the map's data, once loaded
        this.world = null;    // the StoryMap on the screen
        this.place = null;    // {id, spot} while the player is inside a place
        this.busy = false;
        this.scene = null;
    }

    StoryCampaignPage.prototype.start = function () {
        var that = this;
        CampaignHost.setMusic(SabaccScenes.music);
        $(document).keydown(function (e) {
            if (e.which === 27 && $(".st-panel").length)
                $(".st-panel").remove();
            else if (e.which === 27 && that.place)
                that.leavePlace();
        });
        var id = decodeURIComponent((window.location.hash || "").substring(1));
        if (id)
            this.get("/story/" + encodeURIComponent(id), function (body) { that.show(body); }, function () { that.home(); });
        else
            this.home();
    };

    // ---- talking to the server

    StoryCampaignPage.prototype.get = function (path, done, failed) {
        var that = this, participantId = getUrlParam("participantId");
        $.ajax({
            type: "GET", url: GEMP_SERVER + path, cache: false, dataType: "json", timeout: 30000,
            data: participantId != null ? { participantId: participantId } : {},
            success: function (body) {
                document.title = "SWCCG: The Greater Cause";
                if (body && body.error && failed)
                    failed();
                else
                    done(body);
            },
            error: function (xhr) {
                if (xhr && xhr.status === 401)
                    that.fatal("Sign in first.", "Go to the Hall");
                else if (xhr && xhr.status === 404)
                    that.fatal("There is no such page.", "Go to the Hall");
                else if (failed)
                    failed();
                else
                    that.fatal("The campaign could not be loaded.", "Back to the Hall");
            }
        });
    };

    /** Sends one thing the player does. While it is on its way nothing else is sent. */
    StoryCampaignPage.prototype.send = function (what, data, done) {
        var that = this, participantId = getUrlParam("participantId");
        if (this.busy)
            return;
        this.busy = true;
        data = $.extend({}, data);
        if (participantId != null)
            data.participantId = participantId;
        $.ajax({
            type: "POST", url: GEMP_SERVER + "/story/" + (what === "new" ? "new" : encodeURIComponent(this.now.id) + "/" + what), data: data, dataType: "json", timeout: 30000,
            success: function (body) {
                that.busy = false;
                if (body && body.error) {
                    that.toast(body.error);
                    if (that.now && what !== "deck")
                        that.again();
                } else {
                    (done || function (b) { that.show(b); })(body);
                }
            },
            error: function () {
                that.busy = false;
                that.toast("The server did not answer. Your campaign is saved; try again in a moment.");
                if (that.now)
                    that.again();
            }
        });
    };

    /** Shows the campaign as the server has it. */
    StoryCampaignPage.prototype.again = function () {
        var that = this;
        this.get("/story/" + encodeURIComponent(this.now.id), function (body) { that.show(body); }, function () { that.home(); });
    };

    StoryCampaignPage.prototype.toast = function (text) {
        clearTimeout(this.toastTimer);
        $(".st-toast").text(text).addClass("st-toast-on");
        this.toastTimer = setTimeout(function () { $(".st-toast").removeClass("st-toast-on"); }, 4200);
    };

    StoryCampaignPage.prototype.fatal = function (text, label) {
        this.clear();
        this.root.append(el("div", "st-card st-middle").append(el("p", "", text)).append($("<a class='st-button st-main'></a>").attr("href", this.hall()).text(label)));
    };

    StoryCampaignPage.prototype.hall = function () {
        var participantId = getUrlParam("participantId");
        return "hall.html" + (participantId != null ? "?participantId=" + encodeURIComponent(participantId) : "");
    };

    // ---- the campaigns

    StoryCampaignPage.prototype.clear = function (keepWorld) {
        if (this.world && !keepWorld) {
            this.world.remove();
            this.world = null;
        }
        if (this.scene) {
            this.scene.stop();
            this.scene = null;
        }
        if (!keepWorld)
            this.root.empty();
    };

    StoryCampaignPage.prototype.home = function () {
        var that = this;
        this.now = null;
        window.history.replaceState(null, "", window.location.pathname + window.location.search);
        this.get("/story", function (body) { that.showHome(body); });
    };

    StoryCampaignPage.prototype.showHome = function (body) {
        var that = this;
        this.clear();
        var page = el("div", "st-home").css("background-image", picture("dune-sea"));
        var box = el("div", "st-card");
        box.append(el("div", "st-kicker", body.campaign)).append(el("h1", "", body.title));
        box.append(el("p", "st-lead", "A small-time broker, an honest cargo, and the worst possible day to land on Tatooine."));
        $.each(body.campaigns, function (i, one) {
            var row = el("div", "st-save");
            row.append(el("div", "st-face").css("background-image", picture(one.species)));
            row.append(el("div", "st-save-text").append(el("div", "st-save-name", one.name)).append(el("div", "st-small", one.rank + ". " + one.objective)));
            row.append(button("Continue", i === 0 ? "st-main" : "", function () {
                that.get("/story/" + encodeURIComponent(one.id), function (state) { that.show(state); });
            }).attr("aria-label", "Continue with " + one.name));
            row.append(button("Delete", "st-quiet", function () {
                that.ask("Delete the campaign of " + one.name + "? This can't be undone.", "Delete it", function () {
                    that.now = { id: one.id };
                    that.send("delete", {}, function (left) { that.now = null; that.showHome(left); });
                });
            }).attr("aria-label", "Delete the campaign of " + one.name));
            box.append(row);
        });
        var row = el("div", "st-row");
        if (body.campaigns.length < body.most)
            row.append(button("New campaign", body.campaigns.length ? "" : "st-main", function () { that.create(body); }));
        row.append($("<a class='st-button st-quiet'></a>").attr("href", this.hall()).text("Back to the Hall"));
        box.append(row);
        this.root.append(page.append(box));
    };

    /**
     * Who the player is: species, then profession, then a name. Each choice shows at once the cards it starts with.
     * picked keeps what was chosen while going back and forth.
     */
    StoryCampaignPage.prototype.create = function (body, at, picked) {
        var that = this, step = at || 0;
        picked = picked || { species: body.species[0].id, profession: body.professions[0].id, name: "" };
        var STEPS = [
            { key: "species", all: body.species, title: "Who are you?", lead: "Your people give you your first five cards, and some of them have a home you will see again." },
            { key: "profession", all: body.professions, title: "What do you really do?", lead: "You tell the Empire you are a broker. This is the truth, and five more cards." },
            { title: "What is your name?" }
        ], now = STEPS[step];
        function find(key) {
            return $.grep(body[key === "species" ? "species" : "professions"], function (one) { return one.id === picked[key]; })[0];
        }
        function go(to) { that.create(body, to, picked); }
        this.clear();
        var page = el("div", "st-home st-create").css("background-image", picture("docking-bay-94")), box = el("form", "st-card st-sheet");
        box.append(el("div", "st-kicker", body.campaign + ". Step " + (step + 1) + " of 3")).append(el("h1", "", now.title));
        if (now.lead)
            box.append(el("p", "st-lead", now.lead));
        var columns = el("div", "st-columns-two"), list = el("div", "st-pick"), detail = el("div", "st-detail").attr("aria-live", "polite"), peek = el("div", "st-peek");
        function describe() {
            var one = find(now.key);
            detail.empty();
            if (now.key === "species")
                detail.append(el("div", "st-portrait").css("background-image", picture(one.id)));
            detail.append(el("h2", "", one.name)).append(el("p", "", one.text));
            if (one.home)
                detail.append(el("p", "st-small", "Home: " + one.home));
            detail.append(el("h3", "", "You start with")).append(that.cards(one.cards));
            peek.empty().append(el("div", "st-peek-text").append(el("b", "", one.name)).append(el("span", "", " starts with"))).append(that.cards(one.cards));
        }
        function choose(id) {
            picked[now.key] = id;
            list.find("input").filter(function () { return this.value === id; }).prop("checked", true);
            list.find(".st-person").each(function () { $(this).toggleClass("st-chosen", $(this).find("input").prop("checked")); });
            describe();
        }
        if (now.key) {
            var group = null, people = null;
            list.attr("role", "radiogroup").attr("aria-label", now.title);
            $.each(now.all, function (i, one) {
                if (!people || one.group !== group) {
                    group = one.group;
                    if (group)
                        list.append(el("h3", "", group));
                    people = el("div", "st-people" + (now.key === "species" ? "" : " st-people-plain"));
                    list.append(people);
                }
                var radio = $("<input type='radio'>").attr("name", now.key).val(one.id).change(function () { choose(one.id); });
                var label = $("<label class='st-person'></label>").append(radio);
                if (now.key === "species")
                    label.append(el("span", "st-person-art").css("background-image", picture(one.id)));
                people.append(label.append(el("span", "st-person-name", one.name)));
            });
            columns.append(list).append(detail);
            box.append(columns);
            choose(picked[now.key]);
        } else {
            var people1 = find("species"), trade = find("profession");
            box.append(el("p", "st-lead", people1.name + " " + trade.name.toLowerCase() + ". On the form it says broker."));
            var name = $("<input type='text' id='st-name' autocomplete='off' spellcheck='false'>").attr("maxlength", 60).val(picked.name).on("input", function () { picked.name = this.value; });
            box.append($("<label class='st-label' for='st-name'></label>").text("Your name (up to " + body.longestName + " characters)")).append(name);
            box.append(el("h3", "", "Your first ten cards")).append(this.cards(people1.cards.concat(trade.cards)));
        }
        var row = el("div", "st-row").append($("<button type='submit' class='st-button st-main'></button>").text(now.key ? "Next" : "Begin"));
        if (now.key)
            row.append(button("Surprise me", "", function () { choose(now.all[Math.floor(Math.random() * now.all.length)].id); }));
        row.append(button("Back", "st-quiet", function () { if (step) go(step - 1); else that.home(); }));
        box.append(now.key ? el("div", "st-foot").append(peek).append(row) : el("div", "st-foot").append(row));
        box.submit(function (e) {
            e.preventDefault();
            if (now.key)
                go(step + 1);
            else
                that.send("new", { name: picked.name, species: picked.species, profession: picked.profession });
        });
        this.root.append(page.append(box));
        if (now.key)
            list.find("input:checked").focus();
        else
            box.find("#st-name").focus();
    };

    /** Card pictures with their names; pressing one shows it large. */
    StoryCampaignPage.prototype.cards = function (cards) {
        var that = this, row = el("div", "st-hand");
        $.each(cards, function (i, one) {
            var url = Card.getImageUrl(one.card);
            var card = $("<button type='button' class='st-handcard'></button>").attr("aria-label", one.title + (one.copies > 1 ? ", " + one.copies + " copies" : "") + ". Show it large").click(function () {
                that.large(one);
            });
            card.append($("<img alt='' loading='lazy'>").attr("src", url)).append(el("span", "st-handname", (one.copies > 1 ? one.copies + "× " : "") + one.title));
            row.append(card);
        });
        return row;
    };

    /** Cards that have just joined the player's, before the story goes on. */
    StoryCampaignPage.prototype.joined = function (cards, done) {
        var box = this.stage("tosche-station", true);
        box.append(el("div", "st-kicker", "New cards")).append(el("h2", "", cards.length > 10 ? "Your first deck: 25 cards" : cards.length > 1 ? "These are yours now" : "This is yours now"));
        if (cards.length > 10)
            box.append(el("p", "", "With the cards you have, these make your first deck. Change it with Decks whenever you like."));
        box.append(this.cards(cards).addClass("st-hand-big")).append(el("div", "st-row").append(button("Continue", "st-main", done)));
        box.find(".st-main").focus();
    };

    /** The opening words, rolling up over the stars. With reduced motion they stand still. */
    StoryCampaignPage.prototype.crawl = function (crawl, done) {
        var page = el("div", "st-crawl"), text = el("div", "st-crawl-text"), over = false;
        function end() {
            if (over)
                return;
            over = true;
            $(document).off("keydown.crawl");
            done();
        }
        text.append($("<img class='st-crawl-logo' alt='Star Wars Customizable Card Game'>").attr("src", "https://swccg.com/swccg_gold64.png").on("error", function () { $(this).remove(); }));
        text.append(el("h1", "", crawl.title));
        $.each(crawl.lines, function (i, line) { text.append(el("p", "", line)); });
        page.append(el("div", "st-crawl-view").append(text)).append(button("Skip", "st-crawl-skip", end));
        text.on("animationend", end);
        $(document).on("keydown.crawl", function (e) {
            if (e.which === 27 || e.which === 13 || e.which === 32) {
                e.preventDefault();
                end();
            }
        });
        this.root.append(page);
        this.scene = { stop: function () { over = true; $(document).off("keydown.crawl"); } };
        page.find("button").focus();
    };

    /** A question in the page's own look. */
    StoryCampaignPage.prototype.ask = function (text, yes, done) {
        $(".st-panel").remove();
        var panel = el("div", "st-panel").attr("role", "dialog").attr("aria-modal", "true");
        panel.append(el("div", "st-card").append(el("p", "", text)).append(el("div", "st-row")
            .append(button(yes, "st-main", function () { panel.remove(); done(); }))
            .append(button("Cancel", "st-quiet", function () { panel.remove(); }))));
        $("body").append(panel);
        panel.find("button").last().focus();
    };

    // ---- one step of the story

    StoryCampaignPage.prototype.show = function (now) {
        var that = this, step = now.step.split(":")[0], news = now.news || [];
        this.now = now;
        window.history.replaceState(null, "", window.location.pathname + window.location.search + "#" + encodeURIComponent(now.id));
        if (step !== "map")
            this.place = null;
        // Cards given by a scene are shown before the next one starts; on the map the line at the bottom tells of them
        // (a whole deck is shown there as well)
        if ((step === "scene" && !now.scene.beat || step === "galaxy" || step === "map" && (now.newCards || []).length > 5) && (now.newCards || []).length && this.shownCards !== now.id + now.step) {
            this.shownCards = now.id + now.step;
            this.clear();
            this.joined(now.newCards, function () { that.show(now); });
            CampaignHost.uncover();
            return;
        }
        if (step === "map" && this.world && this.root.children(".st-map").length) {
            this.drawMap();
        } else {
            this.clear();
            switch (step) {
                case "scene": this.showScene(now.scene); break;
                case "choose": this.showChoice(now.choice); break;
                case "game": this.showGame(now.game); break;
                case "brief": this.showBriefing(now.briefing); break;
                case "sneak": this.showSneak(now.sneak); break;
                case "terminal": this.showTerminal(now.terminal); break;
                case "galaxy": this.showGalaxy(now.galaxy); break;
                case "map": this.showMap(); break;
            }
        }
        if (step !== "scene")
            CampaignHost.uncover();
        var shown = [];
        if ((now.newAchievements || []).length)
            shown.push("Achievement earned: " + now.newAchievements.join(", "));
        if (now.lost)
            shown.push("You lost " + now.lost + " credits");
        if (news.length && step === "map" && this.shownCards !== now.id + now.step)
            shown.push("You got: " + news.join(", "));
        if (shown.length)
            this.toast(shown.join(". "));
        if (step === "map" || step === "galaxy")
            this.shownCards = null;
    };

    StoryCampaignPage.prototype.showScene = function (scene) {
        var that = this, me = this.now.species, bg = null;
        if (scene.crawl && !scene.beat && this.crawled !== this.now.id) {
            CampaignHost.uncover();
            this.crawl(scene.crawl, function () {
                that.crawled = that.now.id;
                that.show(that.now);
            });
            return;
        }
        var beats = $.map(scene.beats, function (beat, i) {
            var one = $.extend({}, beat);
            one.bg = beat.bg ? StoryArt.url(beat.bg) : undefined;
            one.cut = beat.cut ? StoryArt.url(beat.cut) : undefined;
            one.portrait = beat.portrait ? StoryArt.url(beat.portrait === "me" ? me : beat.portrait === "family" ? "holo-" + me : beat.portrait) : undefined;
            if (i < scene.beat) {
                bg = one.bg || bg;
                return null;
            }
            // picked up in the middle of a scene: in the place where the scene is by now
            if (i === scene.beat) {
                one.bg = one.bg || bg;
                one.transition = "cut";
            }
            return one;
        });
        var over = false;
        function done() {
            if (over)
                return;
            over = true;
            that.scene = null;
            var last = null;
            $.each(beats, function () { last = this.bg || last; });
            CampaignHost.cover(last); // the place stays on the screen until the next step is drawn
            that.send("read", { scene: scene.id, done: true });
        }
        var player = SabaccScenes.play({ beats: beats }, {
            vars: { name: this.now.name },
            skipLabel: "Skip scene",
            onSkip: done,
            onDone: done,
            onBeat: function (at) {
                if (at > 0 && !over)
                    that.remember(scene.id, scene.beat + at);
            }
        });
        this.scene = { stop: function () { over = true; player.finish(false); } };
    };

    /** Saves the line the player has got to, without waiting for the answer. */
    StoryCampaignPage.prototype.remember = function (scene, beat) {
        var participantId = getUrlParam("participantId"), data = { scene: scene, beat: beat };
        if (participantId != null)
            data.participantId = participantId;
        $.ajax({ type: "POST", url: GEMP_SERVER + "/story/" + encodeURIComponent(this.now.id) + "/read", data: data, dataType: "json" });
    };

    StoryCampaignPage.prototype.stage = function (bg, wide) {
        var page = el("div", "st-stage").css("background-image", picture(bg)), box = el("div", "st-card" + (wide ? " st-wide" : ""));
        this.root.append(page.append(box));
        return box;
    };

    StoryCampaignPage.prototype.showChoice = function (choice) {
        var that = this, box = this.stage(choice.bg), since = Date.now();
        if (choice.portrait)
            box.append(el("div", "st-portrait").css("background-image", picture(choice.portrait)));
        box.append(el("h2", "", choice.text));
        var list = el("div", "st-options");
        $.each(choice.options, function (i, option) {
            list.append(button(option.label + (option.cost ? " (" + option.cost + " credits)" : ""), i === 0 ? "st-main" : "", function () {
                // a press meant for the last line of the scene before is not an answer
                if (Date.now() - since > 600)
                    that.send("choose", { option: option.id });
            }));
        });
        box.append(list);
        list.find("button").first().focus();
    };

    // ---- games

    StoryCampaignPage.prototype.showGame = function (game) {
        var that = this, box = this.stage("mos-eisley");
        box.append(el("div", "st-kicker", "SWCCG game against " + game.opponent)).append(el("h2", "", game.title)).append(el("p", "", game.goal));
        box.append(el("div", "st-row").append(button("Play", "st-main", function () { that.play(game); }))
            .append(button("Campaigns", "st-quiet", function () { that.home(); })));
        box.find("button").first().focus();
    };

    StoryCampaignPage.prototype.play = function (game) {
        var that = this;
        this.send("play", {}, function (body) {
            var params = { goal: game.goal };
            if (getUrlParam("participantId") != null)
                params.participantId = decodeURIComponent(getUrlParam("participantId"));
            CampaignHost.play({
                page: "game.html", gameId: body.gameId, title: game.title, params: params, back: true, cover: StoryArt.url("mos-eisley"),
                onFinished: function (result, done) {
                    // The server knows how the game ended, or that it has not
                    that.get("/story/" + encodeURIComponent(that.now.id), function (now) {
                        that.show(now);
                        done();
                    }, function () {
                        that.home();
                        done();
                    });
                }
            });
        });
    };

    StoryCampaignPage.prototype.showBriefing = function (briefing) {
        var that = this, box = this.stage("hidden-landing-site", true);
        box.append(el("div", "st-kicker", "Briefing")).append(el("h2", "", briefing.title)).append(el("p", "", briefing.goal));
        box.append(el("p", "st-small", briefing.intel));
        var where = el("ul", "st-list");
        $.each(briefing.enemies, function () { where.append(el("li", "", this.site + ": " + this.cards.join(", "))); });
        box.append(where);
        if (briefing.loans.length) {
            box.append(el("p", "st-small", "Lent to you for this battle, on top of your deck:"));
            var loans = el("ul", "st-list st-columns");
            $.each(briefing.loans, function () { loans.append(el("li", "", (this.copies > 1 ? this.copies + "× " : "") + this.title)); });
            box.append(loans);
        }
        box.append(el("div", "st-row").append(button("Start", "st-main", function () { that.send("briefing", { start: true }, function (now) { that.show(now); that.play(now.game); }); }))
            .append(button("Your decks", "", function () { that.deckBuilder(function () { that.show(that.now); }); }))
            .append(button("Not yet", "st-quiet", function () { that.send("briefing", { start: false }); })));
        box.append(el("p", "st-small", "You use deck " + (this.now.deck + 1) + ". Both sides have " + briefing.cards + " cards."));
    };

    /**
     * The player's decks. Every card owned is listed with how many are in the deck; a press on its name shows it large.
     * @param back what to draw afterwards
     */
    StoryCampaignPage.prototype.deckBuilder = function (back, slot) {
        var that = this, now = this.now, at = slot == null ? now.deck : slot, count = $.extend({}, now.decks[at] || now.decks[now.deck]);
        var box = this.panel("Your decks").addClass("st-builder"), tabs = el("div", "st-tabs").attr("role", "tablist"), sum = el("p", "st-sum").attr("aria-live", "polite");
        for (var i = 0; i < Math.min(now.slots, now.decks.length + 1); i++) {
            (function (i) {
                tabs.append(button(i < now.decks.length ? "Deck " + (i + 1) + (i === now.deck ? " (in use)" : "") : "New deck", i === at ? "st-main" : "", function () { that.deckBuilder(back, i); })
                    .attr("role", "tab").attr("aria-selected", String(i === at)));
            })(i);
        }
        box.append(tabs).append(sum);
        var list = el("div", "st-cards"), save, room = now.largest;
        function add() {
            var total = 0;
            $.each(count, function (card, copies) { total += copies; });
            sum.text(total + " cards. Your deck can have " + (room > now.smallest ? now.smallest + " to " + room : room) + "." + (room < 60 ? " Each Force Link makes room for one more." : ""));
            save.prop("disabled", total < now.smallest || total > room);
        }
        $.each(now.collection.slice().sort(function (a, b) { return a.title < b.title ? -1 : a.title > b.title ? 1 : 0; }), function (i, own) {
            count[own.card] = Math.min(count[own.card] || 0, own.copies);
            var number = el("span", "st-number", count[own.card] + " / " + own.copies), row = el("div", "st-cardrow").toggleClass("st-in", count[own.card] > 0);
            function change(by) {
                count[own.card] = Math.max(0, Math.min(own.copies, count[own.card] + by));
                number.text(count[own.card] + " / " + own.copies);
                row.toggleClass("st-in", count[own.card] > 0);
                add();
            }
            list.append(row.append($("<button type='button' class='st-cardname'></button>").text(own.title).click(function () { that.large(own); }))
                .append(button("\u2212", "st-step", function () { change(-1); }).attr("aria-label", "One fewer " + own.title))
                .append(number)
                .append(button("+", "st-step", function () { change(1); }).attr("aria-label", "One more " + own.title)));
        });
        function done(now) {
            $(".st-panel").remove();
            that.now = now;
            back();
        }
        save = button("Save and use this deck", "st-main", function () {
            var cards = {};
            $.each(count, function (card, copies) { if (copies > 0) cards[card] = copies; });
            that.send("deck", { slot: at, cards: JSON.stringify(cards) }, done);
        });
        var row = el("div", "st-row").append(save);
        if (at !== now.deck && at < now.decks.length)
            row.append(button("Use it as it is", "", function () { that.send("use-deck", { slot: at }, done); }));
        box.append(list).append(row.append(button("Close", "st-quiet", function () { $(".st-panel").remove(); })));
        add();
    };

    /** One card, large, over whatever is open. */
    StoryCampaignPage.prototype.large = function (one) {
        var panel = el("div", "st-panel st-over-panel").attr("role", "dialog").attr("aria-modal", "true").attr("aria-label", one.title);
        function close() { panel.remove(); }
        panel.append(el("div", "st-card").append($("<img class='st-large'>").attr("src", Card.getImageUrl(one.card)).attr("alt", one.title))
            .append(el("div", "st-row").append(button("Close", "", close)))).click(function (e) { if (e.target === panel[0]) close(); });
        $("body").append(panel);
        panel.find("button").focus();
    };

    // ---- shops

    StoryCampaignPage.prototype.openShop = function () {
        var that = this;
        this.send("shop", { place: this.place.id, spot: this.place.spot, "do": "look" }, function (now) { that.showShop(now); });
    };

    StoryCampaignPage.prototype.showShop = function (now) {
        var that = this, shop = now.shop, box;
        this.now = now;
        this.drawMap();
        box = this.panel("Cards for sale");
        function trade(what, card) {
            that.send("shop", { place: shop.place, spot: shop.spot, "do": what, card: card }, function (then) {
                that.showShop(then);
                if ((then.newCards || []).length > 1)
                    that.opened(then.newCards);
            });
        }
        box.append(el("p", "", shop.keeper)).append(el("p", "st-sum", "You have " + now.credits + " credits."));
        var row = el("div", "st-hand st-hand-shop");
        $.each(shop.buy, function (i, one) {
            row.append(el("div", "st-ware").append(that.cards([one]).children()).append(button(one.price + " credits", "st-main", function () { trade("buy", one.card); })
                .prop("disabled", one.price > now.credits).attr("aria-label", "Buy " + one.title + " for " + one.price + " credits")));
        });
        if (!shop.buy.length)
            row.append(el("p", "", "Sold out."));
        box.append(row);
        if (shop.pack)
            box.append(el("div", "st-row").append(button("Booster pack, Light Side cards only: " + shop.pack.price + " credits", "", function () { trade("pack"); }).prop("disabled", shop.pack.price > now.credits)));
        box.append(el("p", "st-small", "New cards come in after " + (shop.restock === 1 ? "one more battle." : shop.restock + " more battles.")));
        if (shop.sell.length) {
            var mine = $("<details></details>").append($("<summary></summary>").text("Sell cards that are in none of your decks (" + shop.sell.length + ")")), list = el("div", "st-cards");
            $.each(shop.sell, function (i, one) {
                list.append(el("div", "st-cardrow").append($("<button type='button' class='st-cardname'></button>").text((one.copies > 1 ? one.copies + "× " : "") + one.title).click(function () { that.large(one); }))
                    .append(button("Sell for " + one.price, "", function () { trade("sell", one.card); }).attr("aria-label", "Sell " + one.title + " for " + one.price + " credits")));
            });
            box.append(mine.append(list));
            mine.prop("open", !!this.selling).on("toggle", function () { that.selling = this.open; });
        }
        this.close(box);
    };

    /** What was in a booster pack. */
    StoryCampaignPage.prototype.opened = function (cards) {
        var panel = el("div", "st-panel st-over-panel").attr("role", "dialog").attr("aria-modal", "true"), box = el("div", "st-card st-wide");
        box.append(el("h2", "", "In the pack")).append(this.cards(cards).addClass("st-hand-big")).append(el("div", "st-row").append(button("Continue", "st-main", function () { panel.remove(); })));
        $("body").append(panel.append(box));
        box.find(".st-main").focus();
    };

    // ---- the prefect's office

    StoryCampaignPage.prototype.showSneak = function (sneak) {
        var that = this, now = sneak.now, box = this.stage(sneak.bg, true), guards = el("div", "st-guards");
        $.each(sneak.guards, function (i, guard) {
            var past = i < now.guard, here = i === now.guard, watching = now.looks.charAt(i) === "w";
            var one = el("div", "st-guard" + (past ? " st-past" : here ? " st-here" : ""));
            one.append(el("div", "st-guard-art" + (watching ? "" : " st-away")).css("background-image", picture(guard.portrait)));
            one.append(el("div", "", past ? "Behind you" : here && now.spotted ? "He saw you!" : watching ? "Watching" : "Looking away"));
            guards.append(one);
        });
        box.append(el("h2", "", now.spotted ? "Halt!" : "Guard " + (now.guard + 1) + " of 3")).append(guards);
        function move(label, what, main) {
            return button(label, main ? "st-main" : "", function () { that.send("sneak", { move: what }); });
        }
        var row = el("div", "st-row"), seen = now.looks.charAt(now.guard) === "w";
        if (now.spotted) {
            if (!now.dodgeUsed)
                row.append(move("Dodge out of sight", "dodge", true));
            row.append(move("Fight", "fight", now.dodgeUsed));
        } else {
            row.append(move("Cross", "cross", !seen)).append(move("Wait", "wait", seen));
            if (!now.crateUsed)
                row.append(move("Use the crate delivery as cover", "crate"));
        }
        box.append(row);
        row.find(".st-main").first().focus();
    };

    StoryCampaignPage.prototype.showTerminal = function (terminal) {
        var that = this, box = this.stage(terminal.bg, true).addClass("st-terminal"), screen = el("div", "st-screen");
        $.each(terminal.lines, function (i, line) { screen.append(el("div", i === 0 ? "st-big" : "", SabaccScenes.fill(line, { name: that.now.name }))); });
        screen.append(el("div", "st-gap", "Added this morning, signed " + terminal.signed + ":"));
        $.each(terminal.charges, function (i, charge) { screen.append(el("div", "", "+ " + charge)); });
        screen.append(el("div", "st-gap", "Also awaiting processing:"));
        $.each(terminal.others, function () { screen.append(el("div", "", this.name + ": " + this.charge)); });
        screen.append(el("div", "st-gap st-dim", "READ ONLY"));
        box.append(screen).append(el("div", "st-row").append(button("Copy files", "st-main", function () { that.send("copy-files", {}); })));
        box.find("button").focus();
    };

    // ---- the overworld

    StoryCampaignPage.prototype.showMap = function () {
        var that = this;
        if (!this.map) {
            this.root.append(el("div", "st-middle", "Loading the map…"));
            this.get("/story/map", function (map) {
                that.map = map;
                if (that.now && that.now.step === "map") {
                    that.root.empty();
                    that.showMap();
                }
            });
            return;
        }
        var page = el("div", "st-map");
        this.root.append(page);
        this.world = new StoryMap(page[0], this.map, this.now.map, {
            onEnter: function (id) {
                that.place = { id: id, spot: null };
                var out = that.map.places[id].exitPoint || that.map.places[id];
                that.send("walk", { place: id, x: out.x, y: out.y });
            },
            onStop: function (x, y) { that.send("walk", { x: x, y: y }); },
            onPatrol: function (near, x, y, enemy) { that.send("patrol", { near: near, x: x, y: y, enemy: enemy }); }
        });
        page.append(el("div", "st-hud")).append(el("div", "st-over"));
        this.drawMap();
    };

    StoryCampaignPage.prototype.drawMap = function () {
        var that = this, now = this.now, hud = this.root.find(".st-hud").empty(), over = this.root.find(".st-over").empty();
        this.world.update(now.map);
        this.world.target = now.objective.place;
        var goal = el("div", "st-goal").append(el("div", "st-goal-text", now.objective.text));
        if (now.map.carrying)
            goal.append(el("div", "st-small", "You carry a package from " + now.map.carrying + "."));
        goal.append(el("div", "st-purse", now.credits + " credits, " + now.links + (now.links === 1 ? " Force Link" : " Force Links")));
        hud.append(goal);
        hud.append(el("div", "st-tools")
            .append(button("Places", "", function () { that.places(); }))
            .append(button("Decks", "", function () { that.deckBuilder(function () { that.drawMap(); }); }))
            .append(button("Journal", "", function () { that.journal(); }))
            .append(button("Overview", "", function () { that.overview(); }))
            .append(button("Campaigns", "", function () { that.home(); })));
        if (now.map.patrol)
            this.drawPatrol(over, now.map.patrol);
        else if (this.place)
            this.drawPlace(over);
        else
            this.world.wake();
    };

    StoryCampaignPage.prototype.drawPatrol = function (over, met) {
        var that = this, box = el("div", "st-card");
        this.world.asleep = true;
        box.append(el("div", "st-portrait").css("background-image", picture(met.portrait))).append(el("h2", "", met.greeting));
        box.append(el("p", "", met.name + ", near " + met.site + "."));
        box.append(el("p", "st-small", "If you win: " + met.credits + " credits and a card. If you lose: " + (met.fee ? met.fee + " credits." : "nothing; you have nothing left to take.")));
        box.append(el("div", "st-row").append(button("Fight", "st-main", function () {
            that.send("patrol-answer", { fight: true }, function (now) { that.show(now); that.play(now.game); });
        })).append(button("Run", "", function () { that.send("patrol-answer", { fight: false }); })));
        over.append(el("div", "st-dim-all").append(box));
        box.find("button").first().focus();
    };

    /** Inside a place: its picture, what there is to do, and in a town its spots to choose from. */
    StoryCampaignPage.prototype.drawPlace = function (over) {
        var that = this, id = this.place.id, place = this.now.map.places[id], spot = place && this.place.spot ? place.spots[this.place.spot] : null;
        var shown = spot || place || { name: this.map.places[id].name, text: "Nobody here has anything for you today.", bg: "dune-sea", actions: [] };
        this.world.asleep = true;
        var page = el("div", "st-place").css("background-image", picture(shown.town && !spot ? shown.town : shown.bg));
        var box = el("div", "st-card st-side" + (shown.town && !spot ? " st-side-town" : "")).append(el("h2", "", shown.name));
        if (shown.text)
            box.append(el("p", "", shown.text));
        function act(action) {
            that.send("act", { place: id, spot: that.place.spot, action: action.id });
        }
        var list = el("div", "st-options");
        if (shown.shop)
            list.append(button("Look at the cards for sale", "", function () { that.openShop(); }));
        $.each(shown.actions, function (i, action) {
            var one = button(action.label + (action.cost ? " (" + action.cost + " credits)" : ""), action.story ? "st-main" : "", function () { act(action); });
            if (action.hint)
                one.append(el("span", "st-hint", action.hint));
            list.append(one);
        });
        $.each(!spot && shown.spots || {}, function (key, there) {
            function open() {
                that.place.spot = key;
                over.empty();
                that.drawPlace(over);
            }
            var todo = there.actions.length || there.shop, story = there.actions.some(function (a) { return a.story; });
            list.append(button(there.name, story ? "st-main" : "", open).append(todo ? el("span", "st-hint", story ? "Your way on" : there.actions.length ? "Somebody wants to talk" : "Cards for sale") : ""));
            page.append(button(there.name, "st-spot" + (todo ? " st-spot-busy" : ""), open).css({ left: there.x + "%", top: there.y + "%" }).attr("tabindex", "-1").attr("aria-hidden", "true"));
        });
        box.append(list);
        box.append(el("div", "st-row").append(button(spot ? "Back to " + place.name : "Leave", "st-quiet", function () { that.leavePlace(); })));
        over.append(page.append(box));
        box.find("button").first().focus();
    };

    StoryCampaignPage.prototype.leavePlace = function () {
        var over = this.root.find(".st-over").empty();
        if (this.place && this.place.spot) {
            this.place.spot = null;
            this.drawPlace(over);
            return;
        }
        this.place = null;
        this.world.wake();
    };

    StoryCampaignPage.prototype.panel = function (title) {
        $(".st-panel").remove();
        var panel = el("div", "st-panel").attr("role", "dialog").attr("aria-modal", "true"), box = el("div", "st-card st-wide");
        box.append(el("h2", "", title));
        panel.append(box).click(function (e) { if (e.target === panel[0]) panel.remove(); });
        $("body").append(panel);
        return box;
    };

    StoryCampaignPage.prototype.close = function (box) {
        box.append(el("div", "st-row").append(button("Close", "st-quiet", function () { $(".st-panel").remove(); })));
        box.find("button").first().focus();
    };

    /** Where to go, as a list: for the keyboard, and for a phone. */
    StoryCampaignPage.prototype.places = function () {
        var that = this, box = this.panel("Walk to"), list = el("div", "st-options");
        $.each(this.now.map.places, function (id, place) {
            list.append(button(place.name, that.now.objective.place === id ? "st-main" : "", function () {
                $(".st-panel").remove();
                if (!that.place)
                    that.world.walkTo(id);
            }));
        });
        this.close(box.append(list));
    };

    /** The Galactic State: what the story remembers, and the cards. */
    StoryCampaignPage.prototype.journal = function () {
        var that = this, now = this.now, box = this.panel("Galactic State");
        box.append(el("div", "st-save").append(el("div", "st-face").css("background-image", picture(now.species)))
            .append(el("div", "st-save-text").append(el("div", "st-save-name", now.name)).append(el("div", "st-small", (now.who ? now.who + ", " : "") + now.rank))));
        var list = el("ul", "st-list");
        $.each(now.galacticState, function (i, line) { list.append(el("li", "", line)); });
        box.append(list);
        if (now.achievements.length)
            box.append(el("p", "", "Achievements: " + now.achievements.join(", ")));
        var all = 0;
        $.each(now.collection, function () { all += this.copies; });
        var cards = $("<details></details>").append($("<summary></summary>").text("Your cards (" + all + ")")), names = el("ul", "st-list st-columns");
        $.each(now.collection, function () { names.append(el("li", "", this.copies + "× " + this.title)); });
        box.append(cards.append(names));
        if (now.canGoBack)
            box.append(el("div", "st-row").append(button("Go back to Biggs's question", "", function () {
                that.ask("Go back to the moment before you answered Biggs? What you did since then is lost.", "Go back", function () { that.send("go-back", {}); });
            })));
        this.close(box);
    };

    /** The part of the planet that the campaign knows, with every place it knows and the player. */
    StoryCampaignPage.prototype.overview = function () {
        var that = this, grid = this.map.grid, world = { x: grid.cols * grid.tileWidth, y: grid.rows * grid.tileHeight };
        var box = this.panel("Tatooine"), chart = el("div", "st-overview"), marks = [];
        $.each(this.now.map.places, function (id, place) {
            marks.push({ x: that.map.places[id].x, y: that.map.places[id].y, name: place.name, cls: that.now.objective.place === id ? "st-target" : "" });
        });
        marks.push({ x: this.world.x, y: this.world.y, name: "", cls: "st-me" });
        // the window: all the marks with room around them, in the shape of the chart
        var shape = window.innerWidth <= 720 ? 1 : 2, room = 1400;
        function span(axis) {
            var all = marks.map(function (m) { return m[axis]; }), low = Math.min.apply(null, all) - room, high = Math.max.apply(null, all) + room;
            return { middle: (low + high) / 2, size: high - low };
        }
        var across = span("x"), down = span("y");
        var tall = Math.min(world.y, Math.max(down.size, across.size / shape)), wide = tall * shape;
        var left = Math.max(0, Math.min(world.x - wide, across.middle - wide / 2)), top = Math.max(0, Math.min(world.y - tall, down.middle - tall / 2));
        chart.css({
            "aspect-ratio": String(shape),
            "background-image": "url('" + this.map.art.overview + "')",
            "background-size": world.x / wide * 100 + "% " + world.y / tall * 100 + "%",
            "background-position": left / (world.x - wide) * 100 + "% " + (world.y > tall ? top / (world.y - tall) * 100 : 0) + "%"
        });
        $.each(marks, function () {
            chart.append(el("span", "st-mark " + this.cls, this.name).css({ left: (this.x - left) / wide * 100 + "%", top: (this.y - top) / tall * 100 + "%" }));
        });
        this.close(box.append(chart));
    };

    // ---- the end of the prologue

    StoryCampaignPage.prototype.showGalaxy = function (planets) {
        var that = this, now = this.now, page = el("div", "st-galaxy"), before = null;
        $.each(planets, function (id, planet) {
            var story = planet.actions.some(function (action) { return action.story; });
            if (before)
                page.append("<svg class='st-galaxy-line' aria-hidden='true'><line x1='" + before.x + "%' y1='" + before.y + "%' x2='" + planet.x + "%' y2='" + planet.y + "%'/></svg>");
            before = planet;
            page.append(button(planet.name, "st-planet st-planet-" + id + (story ? " st-planet-story" : ""), function () {
                var box = that.panel(planet.name), list = el("div", "st-actions");
                box.append(el("div", "st-portrait").css("background-image", picture(planet.bg))).append(el("p", "", planet.text));
                $.each(planet.actions, function (i, action) {
                    list.append(button(action.label, action.story ? "st-main" : "", function () {
                        $(".st-panel").remove();
                        that.send("travel", { planet: id, action: action.id });
                    }));
                    if (action.hint)
                        list.append(el("div", "st-small", action.hint));
                });
                that.close(box.append(list));
            }).css({ left: planet.x + "%", top: planet.y + "%" }));
        });
        var goal = el("div", "st-goal").append(el("div", "st-goal-text", now.objective.text)).append(el("div", "st-small", now.name + ", " + now.rank))
            .append(el("div", "st-purse", now.credits + " credits, " + now.links + (now.links === 1 ? " Force Link" : " Force Links")));
        page.append(el("div", "st-hud").append(goal)
            .append(el("div", "st-tools").append(button("Decks", "", function () { that.deckBuilder(function () { that.show(that.now); }); }))
                .append(button("Journal", "", function () { that.journal(); })).append(button("Campaigns", "", function () { that.home(); }))));
        this.root.append(page);
    };

    return StoryCampaignPage;
})();

$(document).ready(function () {
    window.storyPage = new StoryCampaignPage();
    window.storyPage.start();
});
