/*
 * A minigame with a friend (ticket 1989). Without a code this page opens a table (?game=podrace, else sabacc)
 * and gives the link to send; while nobody has sat down yet, the host can play the computer. With a code it says who
 * waits, and sits you down. ?again=<game id> brings the two people of a game that is over together once more. Playing
 * with people needs an account: a visitor makes one and comes straight back here.
 */
var Friend = {
    /**
     * The games, by the server's id. choices: what the host chooses from. long: a second choice, added to the first.
     * both: the guest chooses too, something else than the host. house: how the host passes the time. open: where the
     * server answers only while it has the game open.
     */
    GAMES: {
        sabacc: {
            title: "Play sabacc with friends", lead: "Pick a table. You get a link to send.", legend: "Table", crowd: true,
            about: "You send a link, your friends sit down, and you play and talk.",
            choices: [
                { id: "rkik", name: "Dune Sea", image: "images/sabacc/rkik.png" },
                { id: "doallyn", name: "Jabba's Palace", image: "images/sabacc/doallyn.png" },
                { id: "hollis", name: "Trooper", image: "images/sabacc/hollis.png" },
                { id: "lando-light", name: "Cloud City", image: "images/sabacc/lando-light.png" }
            ],
            page: "sabacc.html", share: "Sit down at my sabacc table:", sit: "Sit down",
            invite: function (seat) { return "A " + seat.name + " table, 100 points each."; },
            detail: " You take turns betting, and the chat is open.",
            opened: function (seat) { return "Whoever opens it takes the other seat at your " + seat.name + " table."; },
            meanwhile: "Play the house while you wait",
            house: function (seat) { return { url: "/sabacc/table", data: { dealer: seat.table, deckChoice: "sabacc", stakes: "fun", isPrivate: "true" } }; }
        },
        podrace: {
            title: "Race your friends", lead: "Pick your Podracer. You get a link to send.", legend: "Your Podracer", crowd: true,
            about: "You send a link, your friends pick a Podracer, and you race and talk.",
            choices: [
                { id: "anakin", name: "Anakin", image: "images/podrace/pod-anakin.webp", line: "Draws 2. Behind, he draws 3 and keeps 2" },
                { id: "sebulba", name: "Sebulba", image: "images/podrace/pod-sebulba.webp", line: "+3 to each race destiny" },
                { id: "teemto", name: "Teemto", image: "images/podrace/pod-teemto.webp", line: "+2, and can replace a bad one" },
                { id: "dud", name: "Dud Bolt", image: "images/podrace/pod-dud.webp", line: "+1, and steady cards" },
                { id: "ben", name: "Ben", image: "images/podrace/pod-ben.webp", line: "+1, and can swap with you" }
            ],
            long: "Long race: over 49 instead of over 24", both: true,
            page: "podrace.html", share: "Race me:", sit: "Race",
            invite: function (seat) { return "The first race total over " + seat.over + " wins."; },
            detail: " Pick your Podracer. The chat is open.",
            opened: function () { return "Whoever opens it lines up next to you."; },
            meanwhile: "Race the computer while you wait",
            house: function (seat) { return { url: "/podrace/race", data: { racer: seat.choice, opponent: "random", stakes: "fun", isPrivate: "true" } }; }
        },
        lightsaber: {
            title: "Duel a friend", lead: "Pick your duelist. You get a link to send.", legend: "Your duelist",
            about: "You send a link, your friend takes the other side of the Force, and the two of you duel and talk.",
            choices: [
                { id: "luke", name: "Luke", side: "LIGHT", image: "images/lightsaber/duelist-luke.webp", line: "Best when he is behind" },
                { id: "ben", name: "Ben Kenobi", side: "LIGHT", image: "images/lightsaber/duelist-ben.webp", line: "Waits, then wins the duel" },
                { id: "quigon", name: "Qui-Gon", side: "LIGHT", image: "images/lightsaber/duelist-quigon.webp", line: "A second chance each round" },
                { id: "mace", name: "Mace Windu", side: "LIGHT", image: "images/lightsaber/duelist-mace.webp", line: "Strikes back harder" },
                { id: "yoda", name: "Yoda", side: "LIGHT", image: "images/lightsaber/duelist-yoda.webp", line: "Sees his next destiny" },
                { id: "vader", name: "Vader", side: "DARK", image: "images/lightsaber/duelist-vader.webp", line: "Strikes first, strikes hard" },
                { id: "maul", name: "Maul", side: "DARK", image: "images/lightsaber/duelist-maul.webp", line: "Never stops attacking" },
                { id: "emperor", name: "The Emperor", side: "DARK", image: "images/lightsaber/duelist-emperor.webp", line: "Tricks, then lightning" },
                { id: "mara", name: "Mara Jade", side: "DARK", image: "images/lightsaber/duelist-mara.webp", line: "More cards than you" },
                { id: "sidious", name: "Sidious", side: "DARK", image: "images/lightsaber/duelist-sidious.webp", line: "Sees your combat cards" }
            ],
            long: "Full match: first to 3 rounds instead of 2", both: true,
            page: "lightsaber.html", share: "Duel me:", sit: "Duel",
            invite: function (seat) { return "The first to win " + seat.over + " rounds wins."; },
            detail: " Pick your duelist. The chat is open.",
            opened: function () { return "Whoever opens it takes the other side of the Force."; },
            meanwhile: "Duel the computer while you wait",
            house: function (seat) { return { url: "/lightsaber/duel", data: { duelist: seat.choice, opponent: "random", quick: "true", stakes: "fun", isPrivate: "true" } }; }
        },
        senate: {
            title: "Debate a friend", lead: "Pick who speaks for you. You get a link to send.", legend: "Your senator",
            about: "You send a link, your friend takes the other side, and the two of you argue it out.",
            choices: [
                { id: "amidala", name: "Amidala", side: "LIGHT", image: "images/senate/amidala.webp", line: "She takes it back" },
                { id: "palpatine", name: "Palpatine", side: "LIGHT", image: "images/senate/palpatine.webp", line: "Only a humble senator" },
                { id: "valorum", name: "Valorum", side: "LIGHT", image: "images/senate/valorum.webp", line: "There is a form for that" },
                { id: "yarua", name: "Yarua", side: "LIGHT", image: "images/senate/yarua.webp", line: "Nobody asks him to repeat it" },
                { id: "horox", name: "Horox Ryyder", side: "LIGHT", image: "images/senate/horox-ryyder.webp", line: "Bring a chair" },
                { id: "lottdod", name: "Lott Dod", side: "DARK", image: "images/senate/lott-dod.webp", line: "He objects" },
                { id: "orn", name: "Orn Free Taa", side: "DARK", image: "images/senate/orn-free-taa.webp", line: "Nothing is wasted" },
                { id: "aksmoe", name: "Aks Moe", side: "DARK", image: "images/senate/aks-moe.webp", line: "Demands a commission" },
                { id: "passel", name: "Passel Argente", side: "DARK", image: "images/senate/passel-argente.webp", line: "Bills by the head" },
                { id: "toonbuck", name: "Toonbuck Toora", side: "DARK", image: "images/senate/toonbuck-toora.webp", line: "Brings ambitious friends" }
            ],
            long: "Full session: 4 motions instead of 2", both: true,
            page: "senate-battle.html", share: "I have the floor. Come and object:", sit: "Take the floor",
            invite: function (seat) { return seat.over + " motions. Whoever takes the least damage wins."; },
            detail: " Pick who speaks for you. The chat is open.",
            opened: function () { return "Whoever opens it speaks for the other side."; },
            meanwhile: "Debate the computer while you wait",
            house: function (seat) { return { url: "/senatebattle/start", data: { leader: seat.choice, opponent: "random", quick: "true", stakes: "fun", isPrivate: "true" } }; }
        },
        asteroids: {
            title: "Dogfight a friend", lead: "Pick your ship. You get a link to send.", legend: "Your ship",
            about: "You send a link, your friend takes the other side, and the two of you meet among the asteroids.",
            choices: [
                { id: "han", name: "Han Solo", side: "LIGHT", image: "images/asteroids/pilot-han.webp", line: "Shoots badly? Shoots again" },
                { id: "lando", name: "Lando", side: "LIGHT", image: "images/asteroids/pilot-lando.webp", line: "Promises: not a scratch" },
                { id: "dash", name: "Dash Rendar", side: "LIGHT", image: "images/asteroids/pilot-dash.webp", line: "His missiles are free" },
                { id: "mirax", name: "Mirax Terrik", side: "LIGHT", image: "images/asteroids/pilot-mirax.webp", line: "Smuggles cards, too" },
                { id: "luke", name: "Luke", side: "LIGHT", image: "images/asteroids/pilot-luke.webp", line: "More Force than anybody" },
                { id: "wedge", name: "Wedge", side: "LIGHT", image: "images/asteroids/pilot-wedge.webp", line: "He always comes home" },
                { id: "fel", name: "Baron Fel", side: "DARK", image: "images/asteroids/pilot-fel.webp", line: "The Empire's best shot" },
                { id: "fett", name: "Boba Fett", side: "DARK", image: "images/asteroids/pilot-fett.webp", line: "Patient. Free missiles" },
                { id: "vader", name: "Vader", side: "DARK", image: "images/asteroids/pilot-vader.webp", line: "Asteroids don't concern him" },
                { id: "ig88", name: "IG-88", side: "DARK", image: "images/asteroids/pilot-ig88.webp", line: "Nerves of steel, really" },
                { id: "mianda", name: "Major Mianda", side: "DARK", image: "images/asteroids/pilot-mianda.webp", line: "Easy to hit, fires twice" },
                { id: "rhymer", name: "Major Rhymer", side: "DARK", image: "images/asteroids/pilot-rhymer.webp", line: "Brought a bomber. Brave" }
            ],
            both: true,
            page: "asteroids.html", share: "Meet me in the asteroid field:", sit: "Launch",
            invite: function (seat) { return seat.over + " hits destroy a ship. So does one Asteroid Field."; },
            detail: " Pick your ship. The chat is open.",
            opened: function () { return "Whoever opens it flies for the other side."; },
            meanwhile: "Fight the computer while you wait",
            house: function (seat) { return { url: "/asteroids/start", data: { ship: seat.choice, opponent: "random", stakes: "fun", isPrivate: "true" } }; }
        },
        odds: {
            title: "Never tell a friend the odds", lead: "Pick your side. You get a link to send.", legend: "Your side",
            about: "You send a link, your friend takes the other side, and you slip inserts into each other's decks.",
            choices: [
                { id: "light", name: "Light Side", image: "images/asteroids/pilot-han.webp", line: "Luke, Artoo and mines" },
                { id: "dark", name: "Dark Side", image: "images/senate/tarkin.webp", line: "The Emperor and a trap" }
            ],
            open: "/odds/setup",
            page: "odds.html", share: "I have an insert for your deck:", sit: "Sit down",
            invite: function (seat) { return "You take the " + (seat.choice === "light" ? "Dark" : "Light") + " Side. You slip inserts into each other's decks, and low numbers lose Force."; },
            detail: " The chat is open.",
            opened: function () { return "Whoever opens it takes the other side."; },
            meanwhile: "Play the computer while you wait",
            house: function (seat) { return { url: "/odds/start", data: { side: seat.choice, stakes: "fun", isPrivate: "true" } }; }
        }
    },
    EVERY: 3000,

    /** The link to send: this page with the code, whatever the address looked like before. */
    link: function (place, code) {
        return place.origin + place.pathname + "?code=" + encodeURIComponent(code);
    },

    start: function () {
        this.box = $(".fr");
        this.code = getUrlParam("code");
        this.gameId = this.GAMES[getUrlParam("game")] ? getUrlParam("game") : "sabacc";
        this.game = this.GAMES[this.gameId];
        var that = this;
        Visitor.visit(function (who) {
            that.who = who || {};
            if (getUrlParam("again") && that.who.loggedIn)
                that.again(getUrlParam("again"));
            else if (that.code)
                that.look();
            else
                that.ifOpen(function () {
                    if (that.who.loggedIn)
                        that.choose();
                    else
                        that.needAccount(that.game.title, that.game.about + " It takes a free account, so your friend knows who it is.", that.gameId === "sabacc" ? "friend.html" : "friend.html?game=" + that.gameId + (getUrlParam("many") === "8" ? "&many=8" : ""));
                });
        });
    },

    /** Goes on when this server has the game open; else says so. */
    ifOpen: function (then) {
        var that = this;
        if (!this.game.open) {
            then();
            return;
        }
        $.ajax({
            url: GEMP_SERVER + this.game.open, dataType: "json", timeout: 20000, success: then,
            error: function () {
                that.head("This game is closed", "Nobody here will tell you the odds just now. Try another one.");
                that.box.append("<a class='mg-btn fr-big' href='minigames.html'>More minigames</a>");
            }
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

    /** The same two once more: whoever comes first waits, the other one is led to that seat. */
    again: function (played) {
        var that = this;
        $.ajax({
            type: "POST", url: GEMP_SERVER + "/friend/again", dataType: "json", timeout: 20000, data: { gameId: played },
            success: function (body) { that.opened(body.code); },
            error: function () { that.ifOpen(function () { that.choose(); }); }
        });
    },

    opened: function (code) {
        this.code = code;
        window.history.replaceState(null, "", "?code=" + encodeURIComponent(code));
        this.look();
    },

    /** The pictures to choose from; without: one that is taken. */
    choices: function (game, without) {
        var box = $("<fieldset class='fr-tables'></fieldset>").append($("<legend class='visitor-hidden'></legend>").text(game.legend)), first = true;
        var before = this.last(), taken = $.grep(game.choices, function (one) { return one.id === without; })[0];
        $.each(game.choices, function (i, one) {
            // (with sides, the guest takes the other one)
            if (taken && (one === taken || (one.side && one.side === taken.side)))
                return;
            var words = $("<b></b>").text(one.name);
            if (one.line)
                words.append($("<small></small>").text(one.line));
            box.append($("<label class='fr-table'></label>").append($("<input type='radio' name='table'>").val(one.id).prop("checked", first))
                .append($("<span></span>").append($("<img alt=''>").attr("src", one.image)).append(words)));
            first = false;
        });
        if (before)
            box.find("input").filter(function () { return this.value === before; }).prop("checked", true);
        return box.addClass("fr-of-" + box.children("label").length);
    },

    /** What was chosen the last time at this game, kept in this browser. */
    last: function (choice) {
        try {
            if (choice)
                window.localStorage.setItem("friendChoice." + this.gameId, choice);
            return window.localStorage.getItem("friendChoice." + this.gameId);
        } catch (e) {
            return null; // storage is blocked: the first one is chosen
        }
    },

    // ---- the host
    choose: function () {
        var that = this, game = this.game, tables = this.choices(game);
        this.head(game.title, game.lead);
        if (game.crowd)
            this.box.append("<fieldset class='fr-many'><legend class='visitor-hidden'>How many play</legend>"
                + "<label><input type='radio' name='many' value='2' checked><span>Two of you</span></label><label><input type='radio' name='many' value='8'" + (getUrlParam("many") === "8" ? " checked" : "") + "><span>Up to eight</span></label></fieldset>");
        this.box.append(tables);
        if (game.long)
            this.box.append($("<label class='fr-open fr-long'></label>").append("<input type='checkbox'>").append($("<span></span>").text(game.long)));
        this.box.append("<label class='fr-open fr-anybody'><input type='checkbox'> Anybody may sit down, not just my friend</label>")
            .append($("<button type='button' class='mg-btn fr-big'>Get my link</button>").on("click", function () {
                var button = $(this).prop("disabled", true);
                that.last(tables.find("input:checked").val());
                if (that.box.find(".fr-many input:checked").val() === "8") {
                    that.openFullTable(tables.find("input:checked").val(), button);
                    return;
                }
                $.ajax({
                    type: "POST", url: GEMP_SERVER + "/friend/open", dataType: "json", timeout: 20000,
                    data: { game: that.gameId, table: tables.find("input:checked").val() + (that.box.find(".fr-long input").prop("checked") ? "-long" : ""), open: that.box.find(".fr-anybody input").prop("checked") ? "true" : "false" },
                    success: function (body) {
                        that.opened(body.code);
                    },
                    error: function () {
                        button.prop("disabled", false);
                        that.error("The table could not be opened. Try again in a moment.");
                    }
                });
            })).append("<p class='fr-error' role='alert'></p>");
    },

    /** A table for up to eight is a page of its own (sabaccFull.js, podraceEight.js): the house keeps its seats warm. */
    openFullTable: function (choice, button) {
        var that = this, race = this.gameId === "podrace";
        $.ajax({
            type: "POST", url: GEMP_SERVER + (race ? "/raceTable/open" : "/fullTable/open"), dataType: "json", timeout: 20000,
            data: $.extend({ open: this.box.find(".fr-anybody input").prop("checked") ? "true" : "false" },
                race ? { racer: choice, house: 7, longRace: this.box.find(".fr-long input").prop("checked") ? "true" : "false" } : { house: choice, gamblers: 3 }),
            success: function (body) { window.location.href = (race ? "podrace-eight.html" : "sabacc-full.html") + "?code=" + encodeURIComponent(body.code); },
            error: function () {
                button.prop("disabled", false);
                that.error("The table could not be opened. Try again in a moment.");
            }
        });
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
                that.gameId = seat.game;
                that.game = that.GAMES[seat.game];
                document.title = seat.name + " for two - Star Wars CCG";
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
            this.box.append($("<a class='mg-btn fr-big'>Invite a friend</a>").attr("href", "friend.html?game=" + this.gameId));
            return false;
        }
        var look = (seat.mine ? "host" : seat.me ? "guest" : "visitor") + seat.hostThere;
        if (look !== this.shown) {
            this.shown = look;
            if (seat.mine)
                this.drawHost(seat);
            else if (!seat.me)
                this.needAccount(seat.host + " is waiting for you", this.game.invite(seat) + " The chat is open. It takes a free account, so " + seat.host + " knows who sits down. Then you land right here.",
                    "friend.html?code=" + seat.code, seat.portrait);
            else
                this.drawGuest(seat);
        }
        return true;
    },

    goTo: function (seat) {
        window.location.replace(this.game.page + "?gameId=" + encodeURIComponent(seat.gameId));
    },

    drawGuest: function (seat) {
        var that = this, game = this.game, mine = game.both ? this.choices(game, seat.choice) : null;
        this.head(seat.hostThere ? seat.host + " is waiting for you" : seat.host + " has stepped away",
            seat.hostThere ? game.invite(seat) + game.detail : "You can sit down as soon as " + seat.host + " is back. This page keeps looking.");
        if (!mine || !seat.hostThere)
            this.box.find("h1").before($("<img class='fr-face' alt=''>").attr("src", seat.portrait));
        else
            this.box.append(mine);
        if (seat.hostThere)
            this.box.append($("<button type='button' class='mg-btn fr-big'></button>").text(game.sit).on("click", function () {
                var button = $(this).prop("disabled", true);
                if (mine)
                    that.last(mine.find("input:checked").val());
                $.ajax({
                    type: "POST", url: GEMP_SERVER + "/friend/" + encodeURIComponent(seat.code) + "/join", dataType: "json", timeout: 30000,
                    data: { choice: mine ? mine.find("input:checked").val() : "" },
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
                window.navigator.share({ title: that.seat.name, text: that.game.share, url: url })["catch"](function () {});
            else if (window.navigator.clipboard)
                window.navigator.clipboard.writeText(url).then(copied, function () { that.box.find(".fr-link input").trigger("focus"); });
            else
                that.box.find(".fr-link input").trigger("focus");
        }));
        return row;
    },

    drawHost: function (seat) {
        var that = this;
        if (seat.expects)
            this.head("Waiting for " + seat.expects, "As soon as " + seat.expects + " wants another one too, you can start.");
        else
            this.head("Send this link", this.game.opened(seat));
        this.box.append(this.linkRow(seat))
            .append($("<p class='fr-note'></p>").text(seat.expects ? "Or send this link. Keep this page open." : seat.open ? "It is on the minigames page too. Keep this page open." : "Keep this page open. It tells you when your friend is here."))
            .append($("<button type='button' class='mg-btn mg-second fr-big'></button>").text(this.game.meanwhile).on("click", function () { that.playTheHouse(seat); }))
            .append($("<p class='fr-more'></p>").append($("<button type='button'>Call it off</button>").on("click", function () {
                $.ajax({ type: "POST", url: GEMP_SERVER + "/friend/" + encodeURIComponent(seat.code) + "/close", complete: function () { window.location.href = "minigames.html"; } });
            }))).append("<p class='fr-error' role='alert'></p>");
    },

    /** The same table against the house, in this page, so that the seat keeps waiting. */
    playTheHouse: function (seat) {
        var that = this, page = this.game.page, house = this.game.house(seat);
        $.ajax({
            type: "POST", url: GEMP_SERVER + house.url, dataType: "json", timeout: 30000, data: house.data,
            success: function (body) {
                if (!body.gameId) {
                    that.error(body.error);
                    return;
                }
                that.waitingGame = body.gameId;
                that.box.empty().addClass("fr-playing").append(that.linkRow(seat).prepend("<span class='fr-status'>Nobody has sat down yet. Your link:</span>"));
                $(".fr-wait").prop("hidden", false).empty().append($("<iframe title='A game against the computer'></iframe>").attr("src", page + "?gameId=" + encodeURIComponent(body.gameId)));
            },
            error: function () { that.error("The game could not be started. Try again in a moment."); }
        });
    },

    stopWaitingGame: function () {
        if (this.waitingGame)
            $.ajax({ type: "POST", url: GEMP_SERVER + "/game/" + encodeURIComponent(this.waitingGame) + "/concede", data: { ok: 1 } });
        this.waitingGame = null;
        $(".fr-wait").prop("hidden", true).empty();
    },

    /** The friend sat down in the middle of a game against the computer: finish the thought, then over to the friend. */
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
