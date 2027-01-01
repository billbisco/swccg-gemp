/*
 * What a minigame's page does when two people play (ticket 1989): the chat is part of it, and at the end the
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

    /** Whether this is a phone, upright or on its side: there the page is full, and a note has to look for its place. */
    small: function () {
        return window.innerWidth <= 640 || window.innerHeight <= 520;
    },

    /** What only opens something large to look at: a note may lie on it for a moment, if there is no other place. */
    PICTURES: /chip|-down|mini|small|piece|-next\b|best|cam|-name|peek|tracker/,

    /**
     * Puts a note where it lies on no button and, if it can, on no words: as near to the top as that allows. One that
     * stands well already (stay) is left there.
     */
    freePlace: function (note, stay) {
        var w = window.innerWidth, h = window.innerHeight, taken = [], best = null, at = note.getBoundingClientRect(), x, y, cost, width, height;
        function over(r, left, top, right, bottom) {
            var across = Math.min(right, r.right) - Math.max(left, r.left), down = Math.min(bottom, r.bottom) - Math.max(top, r.top);
            return across > 0 && down > 0 ? across * down : 0;
        }
        document.querySelectorAll("button, a[href], input, [role='status'], [class$='-prompt'], [class*='-plate'], h2, .for-two-clock, .for-two-bubble").forEach(function (n) {
            var r = n.getBoundingClientRect(), s;
            if (n === note || !r.width || !r.height || r.bottom < 0 || r.top > h || r.right < 0 || r.left > w || n.contains(note))
                return;
            s = window.getComputedStyle(n);
            if (s.visibility === "hidden" || Number(s.opacity) < 0.1)
                return;
            // what goes on with the game must stay free; a card on the table may be hidden for a moment, if it has to be
            // (what has scrolled out of its row is not there)
            for (var p = n.parentElement; p && p !== document.body; p = p.parentElement)
                if (window.getComputedStyle(p).overflowX !== "visible") {
                    var b = p.getBoundingClientRect();
                    r = { left: Math.max(r.left, b.left), top: Math.max(r.top, b.top), right: Math.min(r.right, b.right), bottom: Math.min(r.bottom, b.bottom) };
                }
            if (r.right <= r.left || r.bottom <= r.top)
                return;
            taken.push({ r: r, weight: /^(BUTTON|A|INPUT)$/.test(n.tagName) ? (ForTwo.PICTURES.test(n.className) ? 3 : /for-two/.test(n.className) ? 40 : 20) : /for-two/.test(n.className) ? 40 : 1 });
        });
        if (stay && at.bottom <= h && at.right <= w && !taken.some(function (t) { return t.weight >= 20 && over(t.r, at.left, at.top, at.right, at.bottom); }))
            return;
        note.style.transform = "none";
        note.style.right = note.style.bottom = "auto";
        note.style.left = note.style.top = "0px";
        note.style.boxSizing = "border-box";
        note.style.maxWidth = Math.min(330, w - 16) + "px";
        width = note.offsetWidth;
        height = note.offsetHeight;
        for (y = 4; y + height <= h - 4; y += 6)
            for (x = 0; x < 3; x++) {
                var left = x === 0 ? 8 : x === 1 ? (w - width) / 2 : w - width - 8;
                cost = y / h * 40;
                taken.forEach(function (t) {
                    var area = over(t.r, left - 2, y - 2, left + width + 2, y + height + 2);
                    if (area)
                        cost += (200 + area) * t.weight;
                });
                if (!best || cost < best.cost)
                    best = { cost: cost, left: left, top: y };
            }
        if (best) {
            note.style.left = Math.round(best.left) + "px";
            note.style.top = best.top + "px";
        }
    },

    /**
     * The chat: what the other one says stands in a bubble beside its button for a while, and the button keeps a mark.
     * A click on either opens the chat. It begins with a word about whom you play. them: the other one's name, or at a
     * table of more a function (line) that answers the line to show, or null; hello: the word to begin with, else as said.
     */
    chat: function (root, prefix, them, open, hello) {
        var panel = root.querySelector("." + prefix + "-chat"), button = root.querySelector("." + prefix + "-tool-chat"), timer, watch;
        var mark = document.createElement("i"), bubble = document.createElement("button"), look, moving;
        mark.className = "for-two-news";
        mark.hidden = true;
        mark.style.cssText = "position:absolute;top:5px;right:5px;width:12px;height:12px;border-radius:50%;background:#ffd54a";
        button.style.position = "relative";
        button.appendChild(mark);
        bubble.type = "button";
        bubble.className = "for-two-bubble";
        bubble.hidden = true;
        look = "position:fixed;z-index:40;width:max-content;max-width:min(280px,calc(100vw - 90px));padding:10px 14px;border:0;border-radius:12px;background:#fff8e4;color:#1d1509;"
            + "font:600 15px/1.35 Inter,system-ui,sans-serif;text-align:left;overflow-wrap:anywhere;box-shadow:0 6px 24px rgba(0,0,0,.5);cursor:pointer";
        bubble.style.cssText = look;
        bubble.setAttribute("role", "status");
        document.body.appendChild(bubble);
        var seen = function () { mark.hidden = true; bubble.hidden = true; };
        var say = function (text, ms) {
            var spot = button.getBoundingClientRect(), w = window.innerWidth, h = window.innerHeight;
            var most = ForTwo.small() ? 60 : 140; // the whole of it is in the chat
            bubble.textContent = text.length > most ? text.substring(0, most - 1) + "\u2026" : text;
            bubble.hidden = false;
            clearInterval(moving);
            bubble.style.cssText = look;
            if (ForTwo.small()) {
                bubble.style.padding = "6px 12px";
                bubble.style.fontSize = "14px";
                ForTwo.freePlace(bubble);
                // the next question may bring buttons where it stands
                moving = setInterval(function () { if (bubble.hidden) clearInterval(moving); else ForTwo.freePlace(bubble, true); }, 400);
            } else {
                // beside the button at the left edge, under it at the top
                if (spot.left < w / 2) { bubble.style.left = spot.right + 8 + "px"; bubble.style.right = "auto"; }
                else { bubble.style.right = Math.max(8, w - spot.right) + "px"; bubble.style.left = "auto"; }
                if (spot.left < w / 2 || spot.top > h / 2) { bubble.style.top = "auto"; bubble.style.bottom = h - spot.bottom + "px"; }
                else { bubble.style.bottom = "auto"; bubble.style.top = spot.bottom + 8 + "px"; }
            }
            clearTimeout(timer);
            timer = setTimeout(function () { bubble.hidden = true; }, ms);
        };
        window.addEventListener("resize", function () { if (!bubble.hidden && ForTwo.small()) ForTwo.freePlace(bubble); });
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
        var asked = null, since = 0, title = null, placed = false, look, box = document.createElement("div");
        box.hidden = true;
        box.className = "for-two-clock";
        look = "position:fixed;z-index:41;left:50%;transform:translateX(-50%);box-sizing:border-box;width:max-content;max-width:calc(100vw - 16px);padding:10px 18px;border-radius:10px;background:#8f1d14;color:#fff;font:700 16px/1.3 Inter,system-ui,sans-serif;text-align:center;box-shadow:0 6px 24px rgba(0,0,0,.5);pointer-events:none";
        box.style.cssText = look;
        document.body.appendChild(box);
        window.addEventListener("resize", function () { if (!box.hidden && ForTwo.small()) ForTwo.freePlace(box); });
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
                box.textContent = ForTwo.small() ? text.replace(/ seconds? .* wins\.$/, function (all) { return all.replace(/^( seconds?) .*/, "$1 you lose."); }) : text;
                if (ForTwo.small()) {
                    box.style.padding = "6px 12px";
                    box.style.fontSize = "14px";
                    ForTwo.freePlace(box, placed); // the buttons of a phone stay free
                } else {
                    box.style.cssText = look;
                    box.style.top = "8px";
                }
                placed = true;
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
