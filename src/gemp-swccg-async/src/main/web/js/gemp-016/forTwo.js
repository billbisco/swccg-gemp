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

    /**
     * The chat: what the other one says stands in a bubble beside its button for a while, and the button keeps a mark.
     * A click on either opens the chat. It begins with a word about whom you play. them: the other one's name, or at a
     * table of more a function (line) that answers the line to show, or null; hello: the word to begin with, else as said.
     */
    chat: function (root, prefix, them, open, hello) {
        var panel = root.querySelector("." + prefix + "-chat"), button = root.querySelector("." + prefix + "-tool-chat"), timer, watch;
        var mark = document.createElement("i"), bubble = document.createElement("button");
        mark.className = "for-two-news";
        mark.hidden = true;
        mark.style.cssText = "position:absolute;top:5px;right:5px;width:12px;height:12px;border-radius:50%;background:#ffd54a";
        button.style.position = "relative";
        button.appendChild(mark);
        bubble.type = "button";
        bubble.className = "for-two-bubble";
        bubble.hidden = true;
        bubble.style.cssText = "position:fixed;z-index:40;width:max-content;max-width:min(280px,calc(100vw - 90px));padding:10px 14px;border:0;border-radius:12px;background:#fff8e4;color:#1d1509;"
            + "font:600 15px/1.35 Inter,system-ui,sans-serif;text-align:left;overflow-wrap:anywhere;box-shadow:0 6px 24px rgba(0,0,0,.5);cursor:pointer";
        bubble.setAttribute("role", "status");
        document.body.appendChild(bubble);
        var seen = function () { mark.hidden = true; bubble.hidden = true; };
        var say = function (text, ms) {
            var spot = button.getBoundingClientRect(), w = window.innerWidth, h = window.innerHeight;
            bubble.textContent = text.length > 140 ? text.substring(0, 139) + "\u2026" : text;
            // beside the button at the left edge, under it at the top
            // (on a phone with the button at the bottom: near the top, away from the cards and the choices)
            if (w <= 640 && spot.top > 100) { bubble.style.left = "8px"; bubble.style.right = "auto"; }
            else if (spot.left < w / 2) { bubble.style.left = spot.right + 8 + "px"; bubble.style.right = "auto"; }
            else { bubble.style.right = Math.max(8, w - spot.right) + "px"; bubble.style.left = "auto"; }
            if (w <= 640 && spot.top > 100) { bubble.style.bottom = spot.top > h / 2 ? "auto" : h - spot.top + 8 + "px"; bubble.style.top = spot.top > h / 2 ? "132px" : "auto"; }
            else if (spot.left < w / 2 || spot.top > h / 2) { bubble.style.top = "auto"; bubble.style.bottom = h - spot.bottom + "px"; }
            else { bubble.style.bottom = "auto"; bubble.style.top = spot.bottom + 8 + "px"; }
            bubble.hidden = false;
            clearTimeout(timer);
            timer = setTimeout(function () { bubble.hidden = true; }, ms);
        };
        button.addEventListener("click", seen);
        bubble.addEventListener("click", function (e) { e.stopPropagation(); seen(); open(); });
        watch = function () {
            var lines = root.querySelector(".chatMessages");
            if (!lines) {
                setTimeout(watch, 500);
                return;
            }
            new MutationObserver(function (changes) {
                changes.forEach(function (c) {
                    [].forEach.call(c.addedNodes, function (n) {
                        var text = typeof them === "function" ? them(String(n.textContent || "").replace(/\s+/g, " ").trim()) : ForTwo.said(n.textContent, them);
                        if (!text || !panel.hidden)
                            return;
                        mark.hidden = false;
                        say(text, 7000);
                    });
                });
            }).observe(lines, { childList: true });
        };
        if (window.MutationObserver)
            watch();
        if (hello !== "")
            say(hello || "You play " + them + ". Say hello!", 7000);
    },

    /** The line, if the other one said it; else null (the game's own messages, and one's own). */
    said: function (line, them) {
        var text = String(line || "").replace(/\s+/g, " ").trim();
        return text.indexOf(them + ":") === 0 ? text : null;
    },

    /**
     * The time there is for one decision. view(): the page's view. In the last minute it counts down; a tab in the
     * background says in its title that it is your turn.
     */
    clock: function (view, them) {
        var asked = null, since = 0, title = null, box = document.createElement("div");
        box.hidden = true;
        box.className = "for-two-clock";
        box.style.cssText = "position:fixed;z-index:41;left:50%;transform:translateX(-50%);box-sizing:border-box;width:max-content;max-width:calc(100vw - 16px);padding:10px 18px;border-radius:10px;background:#8f1d14;color:#fff;font:700 16px/1.3 Inter,system-ui,sans-serif;text-align:center;box-shadow:0 6px 24px rgba(0,0,0,.5);pointer-events:none";
        document.body.appendChild(box);
        setInterval(function () {
            var v = view(), d = v && !v.finished && v.decision, limit = ((v && (v.info || v.table)) || {}).seconds, text;
            if (d && d.id !== asked) {
                asked = d.id;
                since = Date.now();
            }
            if (d && document.hidden && title === null) {
                title = document.title;
                document.title = "Your turn! " + title;
            } else if (title !== null && (!d || !document.hidden)) {
                document.title = title;
                title = null;
            }
            text = d && limit ? ForTwo.countdown(limit - Math.floor((Date.now() - since) / 1000), them) : null;
            box.hidden = !text;
            if (text) {
                box.textContent = text;
                box.style.top = window.innerWidth <= 640 ? "62px" : "8px"; // the buttons of a phone stay free
            }
        }, 1000);
    },

    /** What to say with this many seconds left for a decision; null while there is plenty. */
    countdown: function (left, them) {
        return left > 60 ? null : left > 0 ? "Your turn. In " + left + (left === 1 ? " second " : " seconds ") + them + " wins." : "Time is up.";
    },

    /** Where "again" leads: to the seat where the same two meet. */
    again: function (game, gameId) {
        return "friend.html?game=" + game + "&again=" + encodeURIComponent(gameId);
    }
};

if (typeof module !== "undefined")
    module.exports = ForTwo;
