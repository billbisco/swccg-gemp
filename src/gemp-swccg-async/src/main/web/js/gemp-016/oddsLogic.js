// What the page of Never Tell Me The Odds works out, apart from the page itself. Tested by node (oddsLogicTests.js).
var OddsLogic = (function () {
    /** The events after the last one seen, in order. */
    function pending(events, last) {
        return (events || []).filter(function (e) { return e.id > last; }).sort(function (a, b) { return a.id - b.id; });
    }
    function newestId(events) {
        return (events || []).reduce(function (max, e) { return Math.max(max, e.id); }, 0);
    }

    /** The numbers that events change, as a view has them. */
    function standing(view) {
        var now = { life: {}, force: {}, totals: {}, active: view.active };
        view.sides.forEach(function (s) {
            now.life[s.seat] = s.life;
            now.force[s.seat] = s.force;
            now.totals[s.seat] = s.total;
        });
        return now;
    }
    /** One event changes the numbers. */
    function apply(now, e) {
        ["life", "force", "totals"].forEach(function (key) {
            Object.keys(e[key] || {}).forEach(function (seat) { now[key][seat] = e[key][seat]; });
        });
        if (e.type === "turn") now.active = e.seat;
        return now;
    }

    /** How long an event is shown, in milliseconds; 0 for one that is only in the log. */
    function time(e) {
        switch (e.type) {
            case "insert": return 7200;
            case "insertIn": return 3000;
            case "explode": return 2200;
            case "start": return 1800;
            case "destiny": case "grenade": return 1500;
            case "hit": case "missed": case "missing": case "characterLost": return 1300;
            case "play": case "deploy": case "drain": case "drainCanceled": case "found": case "transportFailed": case "weaponLost": case "noDestiny": case "defuse": return 1100;
            case "fire": case "move": case "turn": case "activate": return 800;
            case "lose": return 650;
            default: return 0;
        }
    }

    /** What an insert would do now, in words for the player with the first total. */
    function oddsLine(mine, theirs) {
        var words = "You " + mine + ", them " + theirs + ": ";
        return words + (mine < theirs ? "you would lose " + (theirs - mine) : mine > theirs ? "they would lose " + (mine - theirs) : "a tie, nobody would lose");
    }
    /** The same for somebody who watches. */
    function oddsLineOf(a, b) {
        var words = a.name + " " + a.total + ", " + b.name + " " + b.total + ": ";
        return words + (a.total === b.total ? "a tie" : (a.total < b.total ? a.name : b.name) + " would lose " + Math.abs(a.total - b.total));
    }

    /**
     * What Threepio says about the insert in a deck. @param places the number of places it may be in (0: no insert), as
     * everybody can work it out: the cards of the deck under its top one.
     */
    function fuse(places) {
        if (!places) return { level: "none", text: "No insert in your deck.", odds: "" };
        var level = places <= 4 ? "now" : places <= 9 ? "close" : "far";
        return { level: level, odds: "1 in " + places, text: (level === "now" ? "Sir, it is almost on top of us! " : "An insert is in your deck. ")
            + (places === 1 ? "It is the next card." : "Each card off the top: 1 in " + places + ".") };
    }
    /** How bad a chance in percent is: "none", "low", "mid" or "high". */
    function risk(percent) {
        return !percent ? "none" : percent >= 50 ? "high" : percent >= 25 ? "mid" : "low";
    }
    /** Where a card in hand may go: its choices by site and by the character it goes on; null when there is only one way, with no place to choose. */
    function placing(options) {
        var sites = {}, pieces = {}, any = false;
        (options || []).forEach(function (o) {
            if (o.action !== "deploy") return;
            if (o.target) { pieces[o.target] = o; any = true; }
            else if (o.site >= 0) { sites[o.site] = o; any = true; }
        });
        return any ? { sites: sites, pieces: pieces } : null;
    }

    /** The choices of a question by where the page shows them. */
    function sort(decision) {
        var found = { cards: {}, pieces: {}, sites: [], defuse: [], activate: [], draw: null, end: null, prompt: false };
        ((decision || {}).options || []).forEach(function (o) {
            if (o.kind === "activate") found.activate.push(o);
            else if (o.kind === "draw" || o.kind === "end") found[o.kind] = o;
            else if (o.kind === "site") found.sites.push(o);
            else if (o.kind === "piece" && o.by) { (found.pieces[o.by] = found.pieces[o.by] || []).push(o); if (o.action === "defuse") found.defuse.push(o); }
            else if (o.kind === "card" && o.card) (found.cards[o.card.cardId] = found.cards[o.card.cardId] || []).push(o);
        });
        // a question in the middle of something, not the player's own turn
        found.prompt = !!decision && !/^(turn|activate|bet)$/.test(decision.ask);
        return found;
    }

    /** What a character on table is, in a few words under its card. */
    function pieceLine(p) {
        return (p.droid ? "Droid" : "Ability " + p.ability) + (p.missing ? ", missing" : "");
    }

    /** What happened in the game, for the table at the end. */
    function summary(view) {
        return view.sides.map(function (s) {
            return { name: s.name, you: s.you, life: Math.max(0, s.life), drains: s.lostToDrains || 0, inserts: s.lostToInserts || 0, total: s.total };
        });
    }

    /** The end in words, without the name of the winner, who stands above it. */
    function why(summary) {
        var text = String(summary || "").replace(/^.*? wins: /, "").replace(/^.*? wins /, "");
        return text.charAt(0).toUpperCase() + text.slice(1);
    }

    return { pending: pending, newestId: newestId, standing: standing, apply: apply, time: time, oddsLine: oddsLine, oddsLineOf: oddsLineOf, fuse: fuse, risk: risk, placing: placing, sort: sort,
        pieceLine: pieceLine, summary: summary, why: why };
})();
if (typeof module !== "undefined") module.exports = OddsLogic;
