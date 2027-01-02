/*
 * The minigames (ticket 1988): one list, in the order they are shown, and how one click starts each. A new
 * minigame is one more entry here. The list should follow what people play the most (the minigame_start statistics);
 * Sabacc stands first.
 */
var Minigames = {
    /** start: what the server needs for a good first game, always for fun. page: where the game is played. more: its choices in the Game Hall. */
    LIST: [
        { id: "sabacc", name: "Sabacc", image: "images/sabacc/people/lando-light.jpg", focus: "50% 30%",
            line: "Lando took everything you own. Win your way back to Cloud City, one table at a time.",
            teaches: "sabacc, wild cards, clone cards and how to win back your credits",
            url: "/sabacc/table", start: { dealer: "rkik", deckChoice: "sabacc", stakes: "fun" }, page: "sabacc.html", more: "hall.html", friend: "friend.html" },
        { id: "podrace", name: "Podracing", image: "images/podrace/race-anakin.webp", focus: "50% 50%",
            line: "Win the most race destiny, turn after turn, and cross the line first.",
            teaches: "Podracing, damaged Podracers and not to anger a Dug",
            url: "/podrace/race", start: { racer: "anakin", opponent: "sebulba", stakes: "fun" }, page: "podrace.html", more: "hall.html?podrace=1", friend: "friend.html?game=podrace" },
        { id: "lightsaber", name: "Lightsaber Combat", image: "images/lightsaber/maul-with-lightsaber.webp", focus: "45% 50%",
            line: "Track your destinies and defeat your opponent.",
            teaches: "tracking destiny, lightsaber combat, dueling and weapon targeting",
            url: "/lightsaber/duel", start: { duelist: "luke", opponent: "vader", quick: "true", stakes: "fun" }, page: "lightsaber.html", more: "hall.html?lightsaber=1", friend: "friend.html?game=lightsaber" },
        { id: "asteroids", name: "Asteroid Dogfight", image: "images/asteroids/card.webp", focus: "50% 50%",
            line: "Two ships, one asteroid field. Shoot them down, or let the rocks do it.",
            teaches: "asteroid destiny, weapon destiny, maneuver and tracking",
            url: "/asteroids/start", start: { ship: "han", opponent: "fel", tutorial: "true", stakes: "fun" }, page: "asteroids.html", more: "hall.html?asteroids=1", friend: "friend.html?game=asteroids" },
        { id: "odds", name: "Never Tell Me The Odds", image: "images/odds/card.webp", focus: "50% 40%",
            line: "An insert ticks inside your deck. Droids have the numbers, but only the others can Force drain.",
            teaches: "insert cards, destiny numbers, presence and Force drains",
            url: "/odds/start", start: { side: "light", tutorial: "true", stakes: "fun" }, page: "odds.html", more: "odds.html", friend: "friend.html?game=odds", open: "/odds/setup" },
        { id: "womphunt", name: "Womp Hunt", image: "images/womphunt/t-16.jpg", focus: "50% 50%",
            line: "Take a T-16 through Beggar's Canyon and get the womp rats before they get the farmers.",
            teaches: "creatures don't attack vehicles, and ferocity destiny draws",
            url: "/wompHunt/open", start: { seats: "1" }, page: "wompHunt.html", more: "hall.html" },
        { id: "senate", name: "Senate Politics", image: "images/senate/palpatine.webp", focus: "50% 20%",
            line: "Win the vote. Bribes are part of the game.",
            teaches: "politics, Senate battles, attrition and battle damage",
            url: "/senatebattle/start", start: { leader: "amidala", opponent: "lottdod", quick: "true", tutorial: "true", stakes: "fun" }, page: "senate-battle.html", more: "hall.html?senate=1", friend: "friend.html?game=senate" }
    ],

    byId: function (id) {
        for (var i = 0; i < Minigames.LIST.length; i++)
            if (Minigames.LIST[i].id === id)
                return Minigames.LIST[i];
        return null;
    },

    /** The page of a started game, from the server's answer; null when it did not start. */
    gamePage: function (game, body) {
        if (body && body.matchId)
            return game.page + "?matchId=" + encodeURIComponent(body.matchId);
        return body && body.gameId ? game.page + "?gameId=" + encodeURIComponent(body.gameId) : null;
    },

    /** Starts a game and opens its page; failed(text) when that did not work. */
    play: function (game, failed) {
        $.ajax({
            type: "POST", url: GEMP_SERVER + game.url, data: game.start, dataType: "json", timeout: 30000,
            success: function (body) {
                var page = Minigames.gamePage(game, body);
                if (page)
                    window.location.href = page;
                else
                    failed(body && body.error || game.name + " could not be started.");
            },
            error: function () { failed(game.name + " could not be started. Try again in a moment."); }
        });
    },

    // ---- minigames.html

    /** Draws the list and reads what the address asks for: ?play=podrace starts one at once, ?welcome=1 greets a new account. */
    show: function (box) {
        var wanted = Minigames.byId(getUrlParam("play"));
        if (getUrlParam("welcome") != null)
            $("h1").text("You're in. What do you want to play?");
        for (var i = 0; i < Minigames.LIST.length; i++)
            Minigames.place(box, Minigames.LIST[i], i === 0);
        Visitor.visit(function (who) {
            var guest = who == null || who.guest;
            $(".mg-guest").prop("hidden", !guest);
            $(".mg-member").prop("hidden", guest);
            $(".mg-days").text(who && who.days || 15);
            if (who == null) {
                Minigames.say("The server could not be reached. Try again in a moment.");
                return;
            }
            if (!who.guest && !who.loggedIn)
                $(".mg-list button, .mg-story").prop("disabled", true);
            var back = who.loggedIn ? Visitor.comingBack() : null;
            if (back) {
                window.location.replace(back);
                return;
            }
            if (wanted)
                $("#mg-" + wanted.id + " .mg-play").trigger("click");
            Minigames.story();
            Minigames.seats();
        });
    },

    /** Puts a game's tile in the list; a game with "open" is shown only once the server answers there (it may be closed on this server). */
    place: function (box, game, first) {
        var tile = Minigames.tile(game, first);
        box.append(tile);
        if (!game.open)
            return;
        tile.hide();
        $.ajax({ url: GEMP_SERVER + game.open, dataType: "json", timeout: 20000, success: function () { tile.show(); } });
    },

    /** People who wait for somebody at a table right now. */
    seats: function () {
        $.ajax({
            url: GEMP_SERVER + "/fullTable", dataType: "json", timeout: 20000,
            success: function (body) {
                var box = $(".mg-tables").not(".mg-races").empty();
                $.each((body && body.tables || []).slice(0, 4), function (i, table) {
                    box.append($("<a class='mg-seat'></a>").attr("href", "sabacc-full.html?code=" + encodeURIComponent(table.code))
                        .append($("<img alt=''>").attr("src", table.portrait))
                        .append($("<span></span>").append($("<b></b>").text(table.host)).append(document.createTextNode(" has a seat free at a " + table.name + " table" + (table.people > 1 ? " (" + table.people + " are there)" : ""))))
                        .append("<em>Sit down</em>"));
                });
            }
        });
        $.ajax({
            url: GEMP_SERVER + "/freeTable", dataType: "json", timeout: 20000,
            success: function (body) {
                var box = $(".mg-free").nextAll(".mg-free-tables").remove().end();
                $.each((body && body.tables || []).slice(0, 4), function (i, table) {
                    box.after($("<a class='mg-seat mg-free-tables'></a>").attr("href", "freetable.html?code=" + encodeURIComponent(table.code))
                        .append($("<span></span>").append($("<b></b>").text(table.host)).append(document.createTextNode(" has a seat free at a free table" + (table.people.length > 1 ? " (" + table.people.length + " are there)" : ""))))
                        .append("<em>Sit down</em>"));
                });
            },
            error: function (xhr) { if (xhr.status === 404) $(".mg-free").remove(); }
        });
        $.ajax({
            url: GEMP_SERVER + "/raceTable", dataType: "json", timeout: 20000,
            success: function (body) {
                var box = $(".mg-races").empty();
                $.each((body && body.tables || []).slice(0, 4), function (i, race) {
                    box.append($("<a class='mg-seat'></a>").attr("href", "podrace-eight.html?code=" + encodeURIComponent(race.code))
                        .append($("<img alt=''>").attr("src", race.portrait))
                        .append($("<span></span>").append($("<b></b>").text(race.host)).append(document.createTextNode(" has a Podracer free" + (race.people > 1 ? " (" + race.people + " are there)" : ""))))
                        .append("<em>Race</em>"));
                });
            }
        });
        $.ajax({
            url: GEMP_SERVER + "/friend", dataType: "json", timeout: 20000,
            success: function (body) {
                var box = $(".mg-seats").empty();
                $.each((body && body.seats || []).slice(0, 6), function (i, seat) {
                    box.append($("<a class='mg-seat'></a>").attr("href", "friend.html?code=" + encodeURIComponent(seat.code))
                        .append($("<img alt=''>").attr("src", seat.portrait))
                        .append($("<span></span>").append($("<b></b>").text(seat.host)).append(document.createTextNode(" " + seat.waits)))
                        .append("<em>Sit down</em>"));
                });
            },
            complete: function () { setTimeout(Minigames.seats, 15000); }
        });
    },

    /** A story that has begun goes on. */
    story: function () {
        $.ajax({
            url: GEMP_SERVER + "/sabacc/campaign", dataType: "json", timeout: 20000,
            success: function (state) {
                if (state && state.started)
                    $(".mg-story").text("Continue the story");
            }
        });
    },

    tile: function (game, first) {
        var tile = $("<section class='mg-tile'></section>").attr("id", "mg-" + game.id).toggleClass("mg-first", first);
        tile.append($("<div class='mg-art' role='presentation'></div>").css({ backgroundImage: "url('" + game.image + "')", backgroundPosition: game.focus }));
        var words = $("<div class='mg-words'></div>").appendTo(tile);
        words.append($("<h2></h2>").text(game.name)).append($("<p></p>").text(game.line));
        words.append($("<p class='mg-teaches'></p>").append("<b>Teaches:</b> ").append(document.createTextNode(game.teaches)));
        var go = $("<div class='mg-go'></div>").appendTo(words);
        if (game.id === "sabacc")
            go.append("<a class='mg-btn mg-story' href='campaign.html'>Start the story</a>");
        go.append($("<button type='button' class='mg-btn mg-play'></button>").text(game.id === "sabacc" ? "Just one table" : "Play")
            .toggleClass("mg-second", game.id === "sabacc").on("click", function () {
                var button = $(this).prop("disabled", true);
                Minigames.say("");
                Minigames.play(game, function (text) {
                    button.prop("disabled", false);
                    Minigames.say(text);
                });
            }));
        if (game.friend)
            words.append($("<a class='mg-friend'></a>").attr("href", game.friend).text("Play a friend"));
        return tile;
    },

    say: function (text) {
        $(".mg-say").text(text);
    }
};

if (typeof module !== "undefined")
    module.exports = Minigames;
