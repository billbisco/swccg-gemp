/*
 * What a minigame's page does when two people play (swccg-guild/work#1989): the chat is part of it, and at the end the
 * same two can play again. Used by Podracing, Lightsaber Combat and Senate Politics, whose pages are built alike.
 */
var ForTwo = {
    /** Whether nobody at this table is the computer. */
    people: function (seats) {
        return seats.length > 1 && !seats.some(function (s) { return s.ai; });
    },

    /** What to call who sits there: a person by their own name, the computer by its character's. */
    who: function (seat, character) {
        return !seat ? "" : seat.ai ? character : seat.seat;
    },

    /** Opens the chat where it covers nothing; else its button gets a mark when somebody says something. */
    chat: function (root, prefix, open) {
        var panel = root.querySelector("." + prefix + "-chat"), button = root.querySelector("." + prefix + "-tool-chat"), lines, mark;
        if (window.innerWidth >= 1100 && window.innerHeight >= 700)
            open();
        mark = document.createElement("i");
        mark.className = "for-two-news";
        mark.hidden = true;
        mark.style.cssText = "position:absolute;top:5px;right:5px;width:12px;height:12px;border-radius:50%;background:#ffd54a";
        button.style.position = "relative";
        button.appendChild(mark);
        button.addEventListener("click", function () { mark.hidden = true; });
        var watch = function () {
            lines = root.querySelector(".chatMessages");
            if (!lines) {
                setTimeout(watch, 500);
                return;
            }
            new MutationObserver(function (changes) {
                var said = changes.some(function (c) { return [].some.call(c.addedNodes, function (n) { return n.nodeType === 1 && !/^\s*System:/.test(n.textContent); }); });
                if (said && panel.hidden)
                    mark.hidden = false;
            }).observe(lines, { childList: true });
        };
        if (window.MutationObserver)
            watch();
    },

    /** Where "again" leads: to the seat where the same two meet. */
    again: function (game, gameId) {
        return "friend.html?game=" + game + "&again=" + encodeURIComponent(gameId);
    }
};

if (typeof module !== "undefined")
    module.exports = ForTwo;
