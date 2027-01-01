/*
 * Play now: helpers shared by guest.html and game.html (Play now mode).
 * The pure functions at the top have no jQuery or DOM use, so tests can run them under node.
 */
var PlayNow = {
    SERVER: (typeof window !== "undefined" && window.location.pathname.indexOf("/play/") === 0) ? "/play/gemp-swccg-server" : "/gemp-swccg-server",
    SIDES: {light: "Light Side", dark: "Dark Side"},
    BOTS: {ozzel: "OzzelBot (beginner)", yoda: "YodaBot (advanced)"},

    /** side and bot from a query string such as "?side=dark&bot=yoda"; unknown values come back null. */
    parseChoice: function (search) {
        var result = {side: null, bot: null};
        var query = (search || "").replace(/^\?/, "");
        var parts = query.length > 0 ? query.split("&") : [];
        for (var i = 0; i < parts.length; i++) {
            var kv = parts[i].split("=");
            var key = kv[0];
            var value = (kv[1] || "").toLowerCase();
            if (key == "side" && PlayNow.SIDES.hasOwnProperty(value))
                result.side = value;
            if (key == "bot" && PlayNow.BOTS.hasOwnProperty(value))
                result.bot = value;
            if (key == "difficulty" && result.bot == null) {
                if (value == "beginner")
                    result.bot = "ozzel";
                if (value == "harder" || value == "hard" || value == "advanced")
                    result.bot = "yoda";
            }
        }
        return result;
    },

    /** The game page for a Play now game. */
    gameUrl: function (gameId, participantId, guest) {
        return ((typeof window !== "undefined" && window.location.pathname.indexOf("/play/") === 0) ? "/play/" : "/gemp-swccg/") + "game.html?gameId=" + encodeURIComponent(gameId)
            + "&participantId=" + encodeURIComponent(participantId)
            + "&playNow=1" + (guest ? "&guest=1" : "");
    },

    /** Where a guest makes an account: swccg.com's sign-up page, which signs them in here (and brings their game along); the Test server has only its start page. */
    accountUrl: function () {
        return PlayNow.SERVER.indexOf("/play/") === 0 ? "https://swccg.com/login/signup" : "index.html";
    },

    /** What to tell the player when a Play now request failed. */
    errorText: function (status, code, message) {
        if (message)
            return message;
        if (code == "disabled")
            return "Play now is not available right now.";
        if (code == "busy")
            return "All Play now tables are in use right now. Please try again in a few minutes.";
        if (status == 429)
            return "Too many games started. Please wait a little and try again.";
        if (status == 0)
            return "Can't reach the server. Check your connection and try again.";
        return "Something went wrong (" + status + "). Please try again.";
    },

    /** One line about an unfinished game, e.g. "Light Side vs YodaBot, turn 7". */
    describeGame: function (game) {
        var side = PlayNow.SIDES.hasOwnProperty(game.side) ? PlayNow.SIDES[game.side] : "Your side";
        var bot = game.bot == "yoda" ? "YodaBot" : (game.bot == "ozzel" ? "OzzelBot" : "the bot");
        var text = side + " vs " + bot;
        if (game.saved && game.turn > 0)
            text += ", turn " + game.turn;
        if (!game.saved)
            text += " (in progress)";
        return text;
    },

    /** Puts an unfinished game back in play; calls done(json) or failed(text). */
    resume: function (gameId, done, failed) {
        $.ajax({
            type: "POST",
            url: PlayNow.SERVER + "/guest/resume",
            cache: false,
            data: {gameId: gameId},
            dataType: "json",
            success: done,
            error: function (xhr) {
                failed(PlayNow.errorText(xhr.status, xhr.getResponseHeader("X-Guest-Error"), xhr.getResponseHeader("message")));
            }
        });
    },

    /** Starts a game; calls done(json) or failed(text). */
    start: function (side, bot, done, failed) {
        $.ajax({
            type: "POST",
            url: PlayNow.SERVER + "/guest/start",
            cache: false,
            data: {side: side, bot: bot},
            dataType: "json",
            success: done,
            error: function (xhr) {
                failed(PlayNow.errorText(xhr.status, xhr.getResponseHeader("X-Guest-Error"), xhr.getResponseHeader("message")));
            }
        });
    },

    status: function (done, failed) {
        $.ajax({
            type: "GET",
            url: PlayNow.SERVER + "/guest/status",
            cache: false,
            dataType: "json",
            success: done,
            error: function (xhr) {
                failed(PlayNow.errorText(xhr.status, xhr.getResponseHeader("X-Guest-Error"), xhr.getResponseHeader("message")));
            }
        });
    },

    /** Tells the server to hide (or show again) spectators' messages for the player. */
    mute: function (gameId, muted) {
        $.ajax({
            type: "POST",
            url: PlayNow.SERVER + "/guest/mute",
            cache: false,
            data: {gameId: gameId, muted: muted ? "true" : "false"},
            dataType: "json"
        });
    }
};

if (typeof module !== "undefined")
    module.exports = PlayNow;
