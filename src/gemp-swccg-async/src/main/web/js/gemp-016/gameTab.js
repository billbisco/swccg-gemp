/**
 * One tab a game. A game's page holds a browser lock for as long as it is open, so the Hall can tell whether a running
 * game already has a tab, and does not open it again when the Hall is refreshed or opened a second time. The browser
 * gives the lock back by itself when the page is closed, so a game whose tab was lost is still opened again.
 */
var GameTab = {
    /** How long a page that the Hall just opened has to load before another Hall may open the game. */
    LOADING: 15000,
    LOOK_AGAIN: 500,
    /** How long the answer may take when a game's page starts the next game itself. */
    STARTING: 6000,

    /** An admin who plays both seats (participantId) has one tab a seat. */
    key: function (gameId, participantId) {
        return "gemp.game." + gameId + (participantId != null ? "." + participantId : "");
    },

    /** Called by a game's page: this tab shows the game. */
    hold: function (gameId, participantId) {
        if (gameId == null || gameId === "")
            return;
        try {
            // Shared, as a player may open the same game twice on purpose
            navigator.locks.request(GameTab.key(gameId, participantId), {mode: "shared"}, function () {
                return new Promise(function () {});
            })["catch"](function () {});
        } catch (e) {
        }
    },

    /** Called by the Hall as it opens a game: its page takes a moment to load. */
    opening: function (gameId, participantId) {
        try {
            localStorage.setItem("gemp.gameOpening", JSON.stringify({key: GameTab.key(gameId, participantId), at: Date.now()}));
        } catch (e) {
        }
    },

    /** Called by a game's page that starts another game in its own tab: the Hall may hear of that game first. */
    starting: function (yes) {
        try {
            if (yes)
                localStorage.setItem("gemp.gameStarting", String(Date.now()));
            else
                localStorage.removeItem("gemp.gameStarting");
        } catch (e) {
        }
    },

    isStarting: function () {
        try {
            var age = Date.now() - Number(localStorage.getItem("gemp.gameStarting") || NaN);
            return age >= 0 && age < GameTab.STARTING;
        } catch (e) {
            return false;
        }
    },

    isLoading: function (key) {
        try {
            var note = JSON.parse(localStorage.getItem("gemp.gameOpening"));
            var age = note != null && note.key === key ? Date.now() - note.at : -1;
            return age >= 0 && age < GameTab.LOADING;
        } catch (e) {
            return false;
        }
    },

    /** Calls open unless a tab shows the game already. A browser without locks opens it, as before. */
    openUnlessShown: function (gameId, participantId, open) {
        var key = GameTab.key(gameId, participantId);
        // one Hall at a time looks and opens, as a player may have several open
        var look = function () {
            var again = false, looked;
            try {
                looked = navigator.locks.request("gemp.hallOpens", {mode: "exclusive"}, function () {
                    return navigator.locks.query().then(function (locks) {
                        for (var i = 0; i < locks.held.length; i++)
                            if (locks.held[i].name === key)
                                return;
                        if (GameTab.isStarting() || GameTab.isLoading(key))
                            again = true;
                        else
                            open();
                    }, open);
                });
            } catch (e) {
                open();
                return;
            }
            looked.then(function () {
                if (again)
                    setTimeout(look, GameTab.LOOK_AGAIN);
            });
        };
        look();
    }
};

// On a game's own page (not the Hall, and not a replay, which has no gameId)
if (/\/(game|sabacc|podrace|lightsaber|senate|senate-battle|asteroids|odds)\.html$/.test(window.location.pathname))
    GameTab.hold(getUrlParam("gameId"), getUrlParam("participantId"));

// A story campaign's game inside the campaign's page (campaignHost.js): only then is there more to load
if (/\/game\.html$/.test(window.location.pathname) && window.parent !== window && getUrlParam("hosted") == "1") {
    var storyGame = document.createElement("script");
    storyGame.src = "js/gemp-016/storyGame.js";
    document.head.appendChild(storyGame);
}
