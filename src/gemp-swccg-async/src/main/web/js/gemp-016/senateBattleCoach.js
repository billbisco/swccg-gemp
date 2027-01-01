// What the tutorial of Senate Politics says, when, and what it points at: a tip for a question or for something that has just
// happened, each one once. senateBattleTable.js shows it beside the thing and dims the rest. Tested by node (senateBattleCoachTests.js).
var SenateBattleCoach = (function () {
    function count(n, one, many) { return n + " " + (n === 1 ? one : many || one + "s"); }
    function after(label, word) { return String(label || "").replace(new RegExp("^" + word + " "), ""); }
    function idOf(card) { return card && typeof card === "object" ? card.cardId : card; }

    /**
     * @param now  {me, them: {name, politics, force, damage, seats, attrition, battleDamage}, number, target, agree: {for, against}}
     * @param seen the ids of the tips shown so far
     * @return {id, title, text, at, next} or null. "at" are selectors, the first is what the arrow points at; all are lit.
     *         With next the player goes on by a button, not by a choice in the game.
     */
    function forAsk(decision, places, now, seen) {
        var me = now.me, them = now.them, options = (decision || {}).options || [], tips = [];
        function tip(id, title, text, at, next) { tips.push({ id: id, title: title, text: text, at: at, next: !!next }); }
        switch ((decision || {}).ask) {
            case "position": {
                tip("goal", "How you win", "There are " + count(now.target, "motion") + ". Each one is a battle, and the loser takes damage. The least damage at the end wins.", [".sb-score"], true);
                var a = now.agree || { "for": 0, against: 0 }, best = a.against > a["for"] ? "against" : "for", worse = best === "for" ? "against" : "for";
                function named(p) { return p === "for" ? "For" : "Against"; }
                if (a["for"] === a.against)
                    tip("position", "Click For or Against", "As many of your senators agree with one as with the other. Each one who agrees gives you +2 politics.", [".sb-position-for", ".sb-position-against"]);
                else
                    tip("position", "Click " + named(best), a[best] + " of your senators agree with " + named(best) + ", and " + (a[worse] || "none") + " with " + named(worse) + ". Each one who agrees gives you +2 politics.", [".sb-position-" + best]);
                break;
            }
            case "turn": {
                var deploys = options.filter(function (o) { return o.kind === "deploy"; }), cards = options.filter(function (o) { return o.kind === "card"; });
                var top = deploys.reduce(function (x, o) { return !x || (o.value || 0) > (x.value || 0) ? o : x; }, null), it = top && ".sb-hand [data-hand='" + idOf(top.card) + "']";
                if (top && me.seats <= 1)
                    tip("deploy", "Bring in a senator", "You have " + me.force + " Force. Each card shows its price and the politics it gives you. " + after(top.label, "Deploy") + " gives the most: " + top.value + ".", [it, ".sb-purse"]);
                if (now.barred)
                    tip("unique", "The dot \u2022 means unique", {
                        played: "You have played " + now.barred.title + " already. In Star Wars CCG, a unique Interrupt can be played only once each turn. Here, a motion is a turn.",
                        table: "You have " + now.barred.title + " on the table. In Star Wars CCG, you can have only one copy of a unique card there.",
                        here: now.barred.title + " is at the Senate already. In Star Wars CCG, you can have only one copy of a unique character on the table."
                    }[now.barred.barred], [".sb-hand [data-hand='" + now.barred.cardId + "']"], true);
                if (places.whips.length)
                    tip("whip", "Keep " + after(places.whips[0].label, "Whip"), "This senator disagrees and will leave you for " + them.name + ". Whip the senator, and nobody leaves.", [".sb-do-whip"]);
                if (top)
                    tip("more", "Bring in another", "It is " + me.politics + " to " + them.politics + ". You have " + me.force + " Force left, and room for " + count(4 - me.seats, "more senator") + ".", [it, ".sb-purse"]);
                // one new thing at a time: the rest comes with the second motion
                if (now.number > 1 && cards.length)
                    tip("cards", "Not only senators", "This card can be played too. Click the picture to read what it does.", [".sb-hand [data-hand='" + idOf(cards[0].card) + "']"]);
                if (now.number > 1 && places.lobby.length)
                    tip("lobby", "Win over one of theirs", "Lobby " + after(places.lobby[0].label, "Lobby") + ": pay the Force and draw a card. If its number is higher than " + places.lobby[0].value + ", this senator joins you. If not, the Force is spent for nothing.", [".sb-do-lobby"]);
                tip("end", "Finished? Click here", "Force that you keep can still pay for cards in the battle.", [".sb-end"]);
                break;
            }
            case "battle":
                tip("battle", "Anything to add?", "Cards in a gold frame can still change this battle. If you want none of them, click Pass.", [".sb-end"].concat(options.some(function (o) { return o.kind === "card"; }) ? [".sb-hand .sb-can"] : []));
                break;
            case "drawn":
                tip("drawn", "Change this number?", "You have a card that changes the number just drawn. Use it, or leave the number as it is.", [".sb-row-answers"]);
                break;
            case "response":
                tip("response", "Your answer", "One of your cards can stop what they have just done. Use it, or let it happen.", [".sb-row-answers"]);
                break;
            case "forfeit":
                if (me.attrition > 0)
                    tip("attrition", "Give up a senator", "You have to pay " + me.attrition + " attrition. Each button shows how much that senator pays. Click the one you can best do without.", [".sb-row-answers"]);
                else
                    tip("forfeit", "A senator, or damage?", "Give up a senator to pay the battle damage, or keep them all and take it on your score.", [".sb-row-answers"]);
                break;
        }
        return tips.filter(function (t) { return !seen[t.id]; })[0] || null;
    }

    /** Something has happened that deserves a pause. */
    function forEvent(e, now, seen) {
        var me = now.me, them = now.them, tip = null;
        switch (e.type) {
            case "rollcall":
                tip = { id: "rollcall", title: "The battle begins", text: "Your politics against theirs: " + me.politics + " to " + them.politics + ". Senators who disagree change sides now.", at: [".sb-chart"] };
                break;
            case "destiny":
                if (e.seat === me.seat)
                    tip = { id: "destiny", title: "You draw a card", text: "Its number is added to your politics: +" + e.value + ". This is your battle destiny.", at: [".sb-big-cards"] };
                break;
            case "totals": {
                var mine = e[me.seat], theirs = e[them.seat];
                if (!e.winner)
                    tip = { id: "totals", title: "A tie", text: "No battle damage. But each side pays attrition: the number that the other side drew." };
                else if (e.winner === me.seat)
                    tip = { id: "totals", title: "You win this battle", text: mine + " to " + theirs + ". " + them.name + " has to pay the difference. Each side also pays attrition: the number that the other side drew." };
                else
                    tip = { id: "totals", title: them.name + " wins this battle", text: theirs + " to " + mine + ". You have to pay the difference. Each side also pays attrition: the number that the other side drew." };
                tip.at = [".sb-big-words"];
                break;
            }
            case "result":
                if (now.number < now.target)
                    tip = { id: "result", title: "On to motion " + (now.number + 1), text: "Damage so far: you " + me.damage + ", " + them.name + " " + them.damage + ". The senators you still have stay with you.", at: [".sb-score"] };
                break;
            case "position":
                if (now.number > 1 && e.seat === them.seat)
                    tip = { id: "theirs", title: "Now they choose", text: "The sides take turns. " + them.name + " has picked a side, so you get the other one.", at: [".sb-stands"] };
                break;
        }
        if (!tip || seen[tip.id]) return null;
        tip.next = true;
        return tip;
    }

    /**
     * Where the bubble goes: above what it points at if there is room, else below, else beside it, else in the middle.
     * @param target {left, top, right, bottom} of everything that is lit, @param point the same of what the arrow points at
     * @return {left, top, arrow: "down", "up", "left", "right" or null, x, y}: the bubble's corner, and the tip of the arrow
     */
    function place(target, point, wide, tall, width, height) {
        var GAP = 34, EDGE = 8, x = (point.left + point.right) / 2, y = (point.top + point.bottom) / 2;
        function fit(at, size, room) { return Math.max(EDGE, Math.min(room - size - EDGE, at)); }
        var left = fit(x - wide / 2, wide, width), top = fit(y - tall / 2, tall, height);
        if (target.top - GAP - tall >= EDGE) return { left: left, top: target.top - GAP - tall, arrow: "down", x: x, y: target.top - 6 };
        if (target.bottom + GAP + tall <= height - EDGE) return { left: left, top: target.bottom + GAP, arrow: "up", x: x, y: target.bottom + 6 };
        if (target.left - GAP - wide >= EDGE) return { left: target.left - GAP - wide, top: top, arrow: "right", x: target.left - 6, y: y };
        if (target.right + GAP + wide <= width - EDGE) return { left: target.right + GAP, top: top, arrow: "left", x: target.right + 6, y: y };
        return { left: fit((width - wide) / 2, wide, width), top: EDGE, arrow: null };
    }

    return {
        forAsk: forAsk, forEvent: forEvent, place: place,
        LAST: "This is how a Star Wars CCG battle works. At a location, power takes the place of politics. Destiny, attrition and forfeiting are the same."
    };
})();
if (typeof module !== "undefined") module.exports = SenateBattleCoach;
