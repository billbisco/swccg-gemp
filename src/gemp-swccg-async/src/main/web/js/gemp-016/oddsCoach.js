// What the tutorial of Never Tell Me The Odds says, when, and what it points at; each tip once. Tested by node (oddsCoachTests.js).
var OddsCoach = (function () {
    function has(options, test) { return (options || []).filter(test)[0] || null; }

    /**
     * @param decision what the player is asked, @param now {me, them}: the two sides of the view, @param seen ids of the tips shown so far
     * @return {id, title, text, at, next} or null. "at" is a list of selectors: the first is what the arrow points at.
     *         With next the player goes on by a button, not by a choice in the game.
     */
    function forAsk(decision, now, seen) {
        var tips = [], me = now.me, them = now.them, options = (decision || {}).options || [];
        function tip(id, title, text, at, next) { tips.push({ id: id, title: title, text: text, at: [].concat(at), next: !!next }); }
        switch ((decision || {}).ask) {
            case "activate":
                tip("goal", "Get your numbers up, and insert your card", "Nobody is on table yet. You will insert a card in their deck. When it reaches the top, your three lowest destiny numbers are added up, and theirs. The lower total loses the difference in Force. You win when they have no Life Force left.", ".od-odds", true);
                if (me.places > 0)
                    tip("odds", "An insert is in your deck", "It is one of the " + me.places + " cards under the top one. Each Force you activate is a card off the top, and each button shows the chance that the insert comes up. "
                        + (me.atStake > 0 ? "You would lose " + me.atStake + " Force now: take less, or take it and get your total up." : "Your total is not the lower one, so let it come."), [".od-activate", ".od-fuse-mine"]);
                tip("activate", "Activate Force", "Force pays for what you do. Each Force is a card off the top of your deck. Take all of it for now.", ".od-activate");
                break;
            case "turn": {
                var droid = has(options, function (o) { return o.action === "deploy" && o.card && /^(R[45]-|8D8|CZ-)/.test(o.card.title); });
                var insert = has(options, function (o) { return o.action === "insert"; });
                var drain = has(options, function (o) { return o.action === "drain"; });
                var fire = has(options, function (o) { return o.action === "fire"; });
                var mine = has(options, function (o) { return o.action === "deploy" && o.card && /Timer Mine/.test(o.card.title); });
                var lin = has(options, function (o) { return o.action === "deploy" && o.card && /^LIN-/.test(o.card.title); });
                var weapon = has(options, function (o) { return o.action === "deploy" && o.card && /Rifle/.test(o.card.title); });
                var scout = has(options, function (o) { return o.action === "deploy" && o.card && /Trooper|Janse|Greeve|Drazin|Tarl/.test(o.card.title); });
                tip("phases", "Your turn goes in this order", "Control: fire a weapon, Force drain. Then deploy. Then move. Then draw. After you deploy, you can't Force drain any more this turn.", ".od-phase", true);
                if (fire)
                    tip("fire", "Fire!", "A character with a rifle fires once in your control phase. You draw destiny: over the target's ability, and it is lost. A droid has no ability, so a droid is always hit.", ".od-piece.od-can");
                if (drain)
                    tip("drain", "Force drain", "You have a character with ability here and they have none. They lose Force for each of their Force icons at this site. It costs 3 Force: Battle Plan and Battle Order are on table.", ".od-site-do");
                if (droid)
                    tip("droid", "Droids have the high numbers", droid.card.title + " is a " + (droid.card.title === "8D8" ? 5 : 4) + ". Tap it, then tap the site it goes to. Your first three characters each add to your total.", ".od-hand [data-card='" + droid.card.cardId + "']");
                if (insert && seen.droid && me.total > 0)
                    tip("insert", "Now insert your card", "It goes into their deck, and the deck is shuffled. Nobody knows where it is. When it comes to the top, it is your " + me.total + " against their " + them.total + ".", ".od-hand [data-card='" + insert.card.cardId + "']");
                if (scout && seen.droid)
                    tip("scout", "Characters with ability Force drain", scout.card.title + " is only a 3, but it has ability: alone at a site it can Force drain, and at their site it stops their drain. Mind your total: once you have three characters out, a low number pulls it down.", ".od-hand [data-card='" + scout.card.cardId + "']");
                if (mine)
                    tip("mine", "Timer Mine", "It goes on their side of the site where your mining droid is. At the beginning of your next turn you draw destiny, and that many of their characters there are lost.", ".od-hand [data-card='" + mine.card.cardId + "']");
                else if (lin && seen.droid)
                    tip("lin", "A mining droid lays Timer Mines", lin.card.title + " is a 3. Put it at a site where their characters are: your Timer Mine goes where it is.", ".od-hand [data-card='" + lin.card.cardId + "']");
                if (weapon)
                    tip("weapon", "A rifle reaches the next site", "Deploy it on a trooper now. In your next control phase it fires at one of their characters, at its site or the next one.", ".od-hand [data-card='" + weapon.card.cardId + "']");
                if (has(options, function (o) { return o.kind === "draw"; }) && seen.droid)
                    tip("draw", "Draw cards", "Force that you don't need can become cards in your hand: one card for each Force. Your droids and inserts come from there.", ".od-draw");
                tip("end", "Finished? Click here", "Then it is their turn.", ".od-end");
                break;
            }
            case "lose":
                tip("lose", "You lose Force", "Each Force is a card: from your hand, or the top of a pile. From your Reserve Deck the next card comes up, and an insert in it may be that card.", ".od-prompt");
                break;
            case "cancel":
                tip("cancel", "Cancel their Force drain?", "Then you draw destiny. If it is higher than the number of their characters at that site, you choose one to be missing: no presence, and its number no longer counts.", ".od-prompt");
                break;
            case "missing":
                tip("missing", "Who goes missing?", "A character with ability: their drain stops. A droid: their total drops. If they have four or more characters out, taking their lowest number makes their total go up.", ".od-prompt");
                break;
            case "mine":
                tip("mineHit", "Their Timer Mine went off", "You choose who is lost. Keep your high numbers, unless you need the ability there.", ".od-prompt");
                break;
        }
        return tips.filter(function (t) { return !seen[t.id]; })[0] || null;
    }

    /** Something has happened that deserves a pause. */
    function forEvent(e, now, seen) {
        var tip = null;
        if (e.type === "insert")
            tip = { id: "insert", title: "The insert came up", text: "Up to the three lowest destiny numbers of each side were added up. " + (e.amount ? "The lower total loses the difference: " + e.amount + " Force." : "A tie: nobody loses Force.")
                + " It is lost; the next one has to be inserted again.", at: [".od-show"] };
        else if (e.type === "explode")
            tip = e.mine ? { id: "explodeMine", title: "Timer Mine", text: "Destiny " + e.number + ": that many of the characters on the other side of that site are lost. Their owner chooses which.", at: [".od-show"] }
                : { id: "explode", title: "Program Trap", text: "The destiny drawn matched the number of characters at the droid's site. Everybody there is lost.", at: [".od-show"] };
        else if (e.type === "insertIn" && e.into === now.me.seat)
            tip = { id: "insertIn", title: "They inserted a card in your deck", text: "Your deck was shuffled: nobody knows where it is. From now on every card off the top of your deck may bring it up. Threepio tells you the odds.", at: [".od-show"] };
        if (!tip || seen[tip.id]) return null;
        tip.next = true;
        return tip;
    }

    var LAST = "In the full game nobody shows you the totals or tells you the odds: you keep count of your deck yourself.";

    return { forAsk: forAsk, forEvent: forEvent, LAST: LAST, place: typeof AsteroidCoach !== "undefined" ? AsteroidCoach.place : null };
})();
if (typeof module !== "undefined") module.exports = OddsCoach;
