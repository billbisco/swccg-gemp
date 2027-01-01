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
                tip("goal", "An insert is hidden in your deck", "When it reaches the top, your three lowest destiny numbers are added up, and theirs. The lower total loses the difference in Force. You win when they have no Life Force left.", ".od-odds", true);
                tip("numbers", "These are the numbers that count", "The number on each character is its destiny number. Yours add up to " + me.total + " now, theirs to " + them.total + ".", ".od-piece.od-counts", true);
                tip("activate", "Activate Force", "Force pays for what you do. Each Force is a card off the top of your deck, and the insert comes one card nearer. Take all of it for now.", ".od-activate");
                if (me.warning === "close" || me.warning === "now")
                    tip("close", "Threepio: the insert is close", me.atStake > 0 ? "You would lose " + me.atStake + " Force. Activate less, or get your total up first: deploy a droid." : "Your total is not the lower one, so let it come.", ".od-warning", true);
                break;
            case "turn": {
                var droid = has(options, function (o) { return o.action === "deploy" && o.card && /^R[45]-/.test(o.card.title); });
                var drain = has(options, function (o) { return o.action === "drain"; });
                var fire = has(options, function (o) { return o.action === "fire"; });
                var weapon = has(options, function (o) { return o.action === "deploy" && o.card && /Rifle/.test(o.card.title); });
                var scout = has(options, function (o) { return o.action === "deploy" && o.card && /Trooper|Janse|Greeve|Drazin|Tarl/.test(o.card.title); });
                tip("phases", "Your turn goes in this order", "Control: fire a weapon, Force drain. Then deploy. Then move. Then draw. After you deploy, you can't Force drain any more this turn.", ".od-phase", true);
                if (fire)
                    tip("fire", "Fire!", "Sorry About The Mess and Sniper fire a weapon in your control phase. You draw destiny: over the target's ability, and it is lost. A droid has no ability, so a droid is always hit.", ".od-piece.od-can");
                if (drain)
                    tip("drain", "Force drain", "You have a character with ability here and they have none. They lose Force for each of their Force icons at this site.", ".od-site-do");
                if (droid)
                    tip("droid", "Droids have the high numbers", droid.card.title + " is a 4. Deploy it and your total goes up. But a droid has no ability: it can't Force drain and can't stop a drain.", ".od-hand [data-card='" + droid.card.cardId + "']");
                if (scout)
                    tip("scout", "Characters with ability Force drain", scout.card.title + " is only a 3, but it has ability. Alone at a site, it drains them every turn. At their site, it stops their drain.", ".od-hand [data-card='" + scout.card.cardId + "']");
                if (weapon)
                    tip("weapon", "A rifle reaches the next site", "Deploy it on a scout now. In a later control phase, fire it with Sorry About The Mess at one of their droids.", ".od-hand [data-card='" + weapon.card.cardId + "']");
                if (has(options, function (o) { return o.kind === "draw"; }) && seen.droid)
                    tip("draw", "Draw cards", "Force that you don't need can become cards in your hand: one card for each Force.", ".od-draw");
                tip("end", "Finished? Click here", "Then it is their turn.", ".od-end");
                break;
            }
            case "lose":
                tip("lose", "You lose Force", "Each Force is a card: from your hand, or the top of a pile. From your Reserve Deck the next card comes up, and the insert gets nearer.", ".od-prompt");
                break;
            case "cancel":
                tip("cancel", "Cancel their Force drain?", "Then you draw destiny. If it is higher than the number of their characters at that site, you choose one to be missing: no presence, and its number no longer counts.", ".od-prompt");
                break;
            case "missing":
                tip("missing", "Who goes missing?", "A character with ability: their drain stops. A droid: their total drops. If they have four or more characters out, taking their lowest number makes their total go up.", ".od-prompt");
                break;
            case "before":
                tip("before", "Relocate before they fire?", "Their control phase is about to begin. Nabrun Leids and Elis Helrot move your characters out of reach, if you can pay the destiny you draw.", ".od-prompt");
                break;
        }
        return tips.filter(function (t) { return !seen[t.id]; })[0] || null;
    }

    /** Something has happened that deserves a pause. */
    function forEvent(e, now, seen) {
        var tip = null;
        if (e.type === "insert")
            tip = { id: "insert", title: "The insert came up", text: "Up to the three lowest destiny numbers of each side were added up. " + (e.amount ? "The lower total loses the difference: " + e.amount + " Force." : "A tie: nobody loses Force.")
                + " The next insert has to be drawn and inserted again.", at: [".od-show"] };
        else if (e.type === "explode")
            tip = { id: "explode", title: "Program Trap", text: "The destiny drawn matched the number of characters at the droid's site. Everybody there is lost.", at: [".od-show"] };
        if (!tip || seen[tip.id]) return null;
        tip.next = true;
        return tip;
    }

    var LAST = "In the full game nobody shows you the totals or warns you: you keep count of your deck yourself.";

    return { forAsk: forAsk, forEvent: forEvent, LAST: LAST, place: typeof AsteroidCoach !== "undefined" ? AsteroidCoach.place : null };
})();
if (typeof module !== "undefined") module.exports = OddsCoach;
