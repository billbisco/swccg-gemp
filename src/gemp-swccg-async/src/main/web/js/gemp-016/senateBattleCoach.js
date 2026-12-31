// What the tutorial of Senate Politics says, and when: a tip for a question or for something that has just happened, each
// one once. senateBattleTable.js shows it between the chamber and the hand. Tested by node (senateBattleCoachTests.js).
var SenateBattleCoach = (function () {
    function count(n, one, many) { return n + " " + (n === 1 ? one : many || one + "s"); }

    /**
     * @param now  {me, them: {name, politics, force, damage, ability, seats, attrition, battleDamage}, number, target}
     * @param seen the ids of the tips shown so far
     * @return {id, title, text, next} or null. With next the player goes on by a button, not by a choice in the game.
     */
    function forAsk(decision, places, now, seen) {
        var me = now.me, them = now.them, options = (decision || {}).options || [], tips = [];
        function tip(id, title, text, next) { tips.push({ id: id, title: title, text: text, next: !!next }); }
        switch ((decision || {}).ask) {
            case "position":
                tip("goal", "How you win", "There are " + count(now.target, "motion") + ", and each one is a battle. The higher total wins it, and the loser takes damage. Whoever has less damage at the end wins.", true);
                tip("position", "Choose a side", "Politics is your power here. Senators who are on message get politics +2. Torn ones walk over to " + them.name + ". Take the side with more of yours on message.");
                break;
            case "turn": {
                var deploys = options.filter(function (o) { return o.kind === "deploy"; }), cards = options.filter(function (o) { return o.kind === "card"; });
                var best = deploys.reduce(function (a, o) { return !a || (o.value || 0) > (a.value || 0) ? o : a; }, null);
                if (best && me.seats <= 1)
                    tip("deploy", "Bring in your senators", "You have " + me.force + " Force to spend. Press Deploy under a card. " + best.label.replace(/^Deploy /, "") + " brings the most politics: " + best.value + ".");
                if (places.whips.length)
                    tip("whip", "Someone is about to leave you", places.whips[0].label.replace(/^Whip /, "") + " is torn and will count for " + them.name + " in the battle. A whip costs a little Force and stops that.");
                if (best)
                    tip("more", "Add more politics", "It is " + me.politics + " to " + them.politics + " now. You have " + me.force + " Force left and room for " + count(4 - me.seats, "more senator") + ".");
                if (cards.length)
                    tip("cards", "Your other cards", "The outlined cards that are not senators can be played too. Click one to read what it does. An Interrupt works once, an Effect stays on the table.");
                if (places.lobby.length)
                    tip("lobby", "Win over one of theirs", "Lobby draws a card. If its destiny number is higher than the senator's politics, that senator crosses the floor to you.");
                tip("end", "Finished?", "End your turn when you like. Force you do not spend can pay for cards during the battle.");
                break;
            }
            case "battle":
                tip("battle", "Last chance before the draw", "Outlined cards can still change this battle. If you have nothing to play, press Pass. When both sides pass, battle destiny is drawn.");
                break;
            case "drawn":
                tip("drawn", "React to a battle destiny", "Some cards change a number that has just been drawn. You can always leave it as it is.");
                break;
            case "response":
                tip("response", "You can answer", "They have done something that one of your cards can stop. Use it, or let it happen.");
                break;
            case "forfeit":
                if (me.attrition > 0)
                    tip("attrition", "Pay with senators", "Attrition has to be paid with senators, up to the forfeit number of each. It is easiest to lose one you have another copy of.");
                else
                    tip("forfeit", "Senators or damage?", "Forfeit a senator to pay battle damage, or keep your senators and take it on your score. You will need politics for the next motion too.");
                break;
        }
        return tips.filter(function (t) { return !seen[t.id]; })[0] || null;
    }

    /** Something has happened that deserves a pause. */
    function forEvent(e, now, seen) {
        var me = now.me, them = now.them, tip = null;
        switch (e.type) {
            case "rollcall":
                tip = { id: "rollcall", title: "The battle begins", text: "The politics of both sides are counted. Now torn senators cross the floor, unless they were whipped." };
                break;
            case "destiny":
                if (e.seat === me.seat)
                    tip = { id: "destiny", title: "Your battle destiny", text: "Every card has a destiny number. With a total ability of 4 or more you draw your top card and add its number to your politics: " + e.value + "." };
                break;
            case "totals": {
                var mine = e[me.seat], theirs = e[them.seat];
                if (!e.winner)
                    tip = { id: "totals", title: "A tie", text: "Nobody wins this battle, so there is no battle damage. Each side still pays attrition: the battle destiny that the other side drew." };
                else
                    tip = { id: "totals", title: e.winner === me.seat ? "You win the battle" : them.name + " wins the battle", text: (e.winner === me.seat ? mine + " to " + theirs + ". " + them.name + " has to" : theirs + " to " + mine + ". You have to") + " pay " + e.damage + " battle damage. Each side also pays attrition: the battle destiny that the other side drew." };
                break;
            }
            case "result":
                if (now.number < now.target)
                    tip = { id: "result", title: "On to the next motion", text: "Damage so far: you " + me.damage + ", " + them.name + " " + them.damage + ". Forfeited senators are gone. All others stay with you." };
                break;
            case "position":
                if (now.number > 1 && e.seat === them.seat)
                    tip = { id: "theirs", title: "This time they choose", text: "The sides take turns to propose. " + them.name + " picks a position and plays first, and you get the other position." };
                break;
        }
        if (!tip || seen[tip.id]) return null;
        tip.next = true;
        return tip;
    }

    return {
        forAsk: forAsk, forEvent: forEvent,
        IDLE: { id: "idle", title: "Tutorial", text: "Click anywhere to go on faster. A tip appears here whenever there is something new." },
        LAST: "You know now how a Star Wars CCG battle works. At a location, power takes the place of politics; destiny, attrition and forfeiting are the same."
    };
})();
if (typeof module !== "undefined") module.exports = SenateBattleCoach;
