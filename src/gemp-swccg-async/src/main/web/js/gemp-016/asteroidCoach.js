// What the tutorial of Asteroid Dogfight says, when, and what it points at; each tip once. Tested by node (asteroidCoachTests.js).
var AsteroidCoach = (function () {
    function has(options, test) { return (options || []).filter(test)[0] || null; }

    /**
     * @param decision what the player is asked, @param now {me, them, sectors}, @param seen ids of the tips shown so far
     * @return {id, title, text, at, next} or null. "at" is a selector, or a list of them: the first is what the arrow points at.
     *         With next the player goes on by a button, not by a choice in the game.
     */
    function forAsk(decision, now, seen) {
        var tips = [], me = now.me, them = now.them, options = (decision || {}).options || [];
        function tip(id, title, text, at, next) { tips.push({ id: id, title: title, text: text, at: [].concat(at), next: !!next }); }
        switch ((decision || {}).ask) {
            case "activate":
                tip("activate", "Activate Force", "Force pays for what you do. Each Force is a card from the top of your deck. Take as much as you can for now.", ".as-activate");
                break;
            case "turn": {
                if (has(options, function (o) { return o.kind === "phase"; }))
                    tip("phases", "A turn has six phases", "Activate, control, deploy, battle, move, draw: the same as in the full game. The bar shows where you are. Phases in which you have nothing to do are skipped.", ".as-phases", true);
                var field = has(options, function (o) { return o.card && /^Asteroid Field/.test(o.card.title) && o.action === "return"; });
                var fire = has(options, function (o) { return o.action === "fire"; });
                if (field)
                    tip("field", "Your most important card", "Asteroid Field. In your control phase, Traffic Control lets you return it to your deck. When you draw it for asteroid destiny, " + them.shipName + " is destroyed at once. Or keep it and deploy it in your deploy phase: then every asteroid destiny is 1 higher, for both ships.", ".as-hand [data-card='" + field.card.cardId + "']");
                if (has(options, function (o) { return o.card && o.card.title === "Space Slug" && o.action === "deploy"; }))
                    tip("slug", "Something lives in the Big One", "Deploy your Space Slug. In each of your battle phases it attacks " + them.shipName + ": two cards, and more than its power, " + them.power + ", is a hit.", ".as-hand .as-can");
                if (has(options, function (o) { return o.action === "attackSlug"; }))
                    tip("attackSlug", "Get rid of it", "Attack the Space Slug instead of firing, and it is gone.", ".as-ability");
                if (fire)
                    tip("fire", "Fire!", "You draw a card. If its number and what your weapon adds are more than " + them.maneuver + ", the maneuver of " + them.shipName + ", it is a hit.", ".as-fire");
                if (me.next && me.next.some(function (c) { return c.sector; }))
                    tip("track", "Keep count", "This is your deck. The rock is your Asteroid Field. You want it on top when your turn ends: activate more or less Force to bring it there.", ".as-side-0 .as-track", true);
                if (seen.fire && them.next && them.next.slice(0, 10).some(function (c) { return c.returned && !c.sector; }))
                    tip("watch", "Watch out", them.pilot + " has put a card back face down. It may be an Asteroid Field. The hand marks where it is in that deck.", ".as-side-1 .as-chip-returned", true);
                if (has(options, function (o) { return o.kind === "draw"; }))
                    tip("draw", "Draw cards", "Force that you don't need can become cards in your hand. Keep 1 or 2.", ".as-draw");
                if (has(options, function (o) { return o.kind === "end"; })) tip("end", "Finished? Click here", "Then it is the turn of " + them.pilot + ", and you draw asteroid destiny against " + them.shipName + ".", ".as-end");
                break;
            }
            case "before":
                tip("before", "Before the asteroids come", "You have a card that can change what is drawn. Play it, or go on.", ".as-prompt");
                break;
            case "dodge":
                tip("dodge", "Dodge it!", "A maneuver card works even now, after the draw: +2 to your maneuver for this turn.", ".as-prompt");
                break;
            case "aim":
                tip("aim", "Aim first?", "Add 2 and keep the card in your deck, or add 4 and lose it for good.", ".as-prompt");
                break;
            case "shot":
                tip("shot", "Change this number?", "You can still add to the number you have drawn.", ".as-prompt");
                break;
        }
        return tips.filter(function (t) { return !seen[t.id]; })[0] || null;
    }

    /** Something has happened that deserves a pause. */
    function forEvent(e, now, seen) {
        var me = now.me, them = now.them, tip = null;
        if (e.type === "turn" && !seen.goal)
            tip = { id: "goal", title: "You are the ship on the left", text: "Destroy " + them.shipName + " before the asteroids or its weapon destroy you. Each hit takes 1 hull, and at 0 your ship is lost.", at: [".as-side-0 .as-hull"] };
        else if (e.type === "asteroidDestiny" && e.target === me.seat)
            tip = { id: "asteroids", title: "The asteroids come for you", text: "In each of your turns, " + them.pilot + " draws a card: asteroid destiny." + (now.sectors > 1 ? " Each further asteroid sector adds 1." : "")
                + " If it is more than your maneuver, " + e.maneuver + ", your ship is hit.", at: [".as-draw-card"] };
        else if (e.type === "asteroidDestiny" && e.target === them.seat)
            tip = { id: "theirs", title: "Now it is their turn to dodge", text: "You draw asteroid destiny against " + them.shipName + ". This is the draw you want your Asteroid Field for.", at: [".as-draw-card"] };
        else if (e.type === "slugAttack" && e.target === me.seat)
            tip = { id: "bitten", title: "This is no cave!", text: "A Space Slug. It comes for you in each turn of " + them.pilot + ": two cards against your power, " + me.power + ".", at: [".as-field"] };
        if (!tip || seen[tip.id]) return null;
        tip.next = true;
        return tip;
    }

    /** Where the bubble goes: above what it points at if there is room, else below, else beside it. As in Senate Politics. */
    function place(target, wide, tall, width, height) {
        var GAP = 30, EDGE = 8, x = (target.left + target.right) / 2, y = (target.top + target.bottom) / 2;
        function fit(at, size, room) { return Math.max(EDGE, Math.min(room - size - EDGE, at)); }
        var left = fit(x - wide / 2, wide, width), top = fit(y - tall / 2, tall, height);
        if (target.top - GAP - tall >= EDGE) return { left: left, top: target.top - GAP - tall, arrow: "down", x: x, y: target.top - 4 };
        if (target.bottom + GAP + tall <= height - EDGE) return { left: left, top: target.bottom + GAP, arrow: "up", x: x, y: target.bottom + 4 };
        if (target.right + GAP + wide <= width - EDGE) return { left: target.right + GAP, top: top, arrow: "left", x: target.right + 4, y: y };
        if (target.left - GAP - wide >= EDGE) return { left: target.left - GAP - wide, top: top, arrow: "right", x: target.left - 4, y: y };
        return { left: fit((width - wide) / 2, wide, width), top: EDGE, arrow: null };
    }

    return { forAsk: forAsk, forEvent: forEvent, place: place,
        LAST: "Asteroid destiny works like this in the full game, with one difference: there, a ship has no hull. Any total above its maneuver destroys it." };
})();
if (typeof module !== "undefined") module.exports = AsteroidCoach;
