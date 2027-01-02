// What the page of an Asteroid Dogfight works out, apart from the page itself. Tested by node (asteroidLogicTests.js).
var AsteroidLogic = (function () {
    function number(n) { return n == null ? "" : n === Math.round(n) ? String(Math.round(n)) : String(n); }

    /** The events after the last one seen, in order. */
    function pending(events, last) {
        return (events || []).filter(function (e) { return e.id > last; }).sort(function (a, b) { return a.id - b.id; });
    }
    function newestId(events) {
        return (events || []).reduce(function (max, e) { return Math.max(max, e.id); }, 0);
    }

    /** The numbers that events change, as a view has them; "opening" is before the first event. */
    function standing(view, opening) {
        var now = { hull: {}, force: {}, maneuver: {}, arrived: {}, base: {}, sectors: (view.sectors || []).length, active: view.active, phase: view.phase, gone: null };
        view.sides.forEach(function (s) {
            now.hull[s.seat] = s.hull;
            now.force[s.seat] = opening ? 0 : s.force;
            now.maneuver[s.seat] = s.maneuver;
            now.base[s.seat] = s.baseManeuver;
            now.arrived[s.seat] = !opening && s.arrived;
            if (view.finished && view.winner && view.winner !== s.seat && view.cause !== "time" && s.hull <= 0) now.gone = s.seat;
        });
        return now;
    }
    /** One event changes the numbers. */
    function apply(now, e) {
        Object.keys(e.hull || {}).forEach(function (seat) { now.hull[seat] = e.hull[seat]; });
        Object.keys(e.force || {}).forEach(function (seat) { now.force[seat] = e.force[seat]; });
        if (e.sectorCount) now.sectors = e.sectorCount;
        if (e.phase) now.phase = e.phase;
        if (e.type === "turn") now.active = e.seat;
        if (e.type === "arrive") now.arrived[e.seat] = true;
        if (e.type === "maneuver" && e.value != null) now.maneuver[e.seat] = e.value;
        if (e.type === "endTurn") Object.keys(now.base).forEach(function (seat) { now.maneuver[seat] = now.base[seat]; });
        return now;
    }

    /** How long an event is shown, in milliseconds. */
    function time(e) {
        switch (e.type) {
            case "asteroidDestiny": return e.sector ? 2300 : 2000;
            case "weaponDestiny": return 1900;
            case "destroyed": return 2600;
            case "damage": return 1300;
            case "say": return 2000;
            case "play": case "deploy": return 1200;
            case "sector": case "tallonRoll": case "canceled": case "modified": return 1500;
            case "slug": case "slugFight": case "slugAttacked": case "slugShooed": return 1800;
            case "slugAttack": return 1500;
            case "slugDestiny": return 2200;
            case "slugDefense": return 1700;
            case "slugMissed": case "slugLost": return 1100;
            case "fire": return 800;
            case "nearMiss": case "missed": return 1000;
            case "turn": return 900;
            case "arrive": return 700;
            case "activate": case "drawCard": case "returned": case "swapped": case "taken": case "concentrate": case "maneuver": case "evasive": case "targeted": case "aim": case "redraw": return 800;
            default: return 0;
        }
    }

    /** What a just drawn destiny comes to, in steps: [{text, value}], with "total" and "against" for the last line. */
    function sum(e) {
        // a Space Slug: two destiny against the power
        if (e && e.drawn) return { drawn: e.drawn.map(number).join(" + ") || "0", extra: "", total: number(e.total), maneuver: number(e.power), what: "Power", over: number(Math.max(0, e.total - e.power)) };
        if (!e || e.sector || e.value == null) return null;
        var extra = e.total - e.value;
        return { drawn: number(e.value), extra: extra ? (extra > 0 ? "+" : "\u2212") + number(Math.abs(extra)) : "", total: number(e.total), maneuver: number(e.maneuver),
            over: number(Math.max(0, e.total - e.maneuver)) };
    }

    /** The choices of a question by where the page shows them. */
    function sort(decision) {
        var found = { cards: {}, fire: [], ability: [], activate: [], phase: [], draw: null, end: null, pass: null, prompt: false };
        ((decision || {}).options || []).forEach(function (o) {
            if (o.kind === "card" && o.card) (found.cards[o.card.cardId] = found.cards[o.card.cardId] || []).push(o);
            else if (o.kind === "fire" || o.kind === "ability" || o.kind === "activate" || o.kind === "phase") found[o.kind].push(o);
            else if (o.kind === "draw" || o.kind === "end" || o.kind === "pass") found[o.kind] = o;
        });
        // a question in the middle of something, not the player's own turn
        found.prompt = !!decision && !/^(turn|activate|bet)$/.test(decision.ask);
        return found;
    }

    /** The phases of a turn for the bar: [{id, name, state}], where the turn is "now" in one, and "open" are later ones that can be gone to. */
    var PHASES = ["activate", "control", "deploy", "battle", "move", "draw"];
    function phases(phase, options) {
        var at = PHASES.indexOf(phase);
        return PHASES.map(function (id, i) {
            // the server counts from the control phase
            var go = (options || []).filter(function (o) { return o.value === i - 1; })[0] || null;
            return { id: id, name: id.charAt(0).toUpperCase() + id.slice(1), state: i === at ? "now" : go ? "open" : i < at ? "done" : "later", option: go };
        });
    }

    /** Whether a card in hand does something useful now, other than going back to the Used Pile. */
    function canPlay(options) {
        return (options || []).some(function (o) { return o.action !== "return"; });
    }

    /** The cards of a deck to come, as the tracker shows them: numbers, a rock for an asteroid sector, a hand for one put back unseen. */
    function track(next, most) {
        return (next || []).slice(0, most).map(function (c, i) {
            return { place: i + 1, kind: c.sector ? "sector" : c.destiny != null ? "known" : c.returned ? "returned" : "unknown", text: c.sector ? "" : c.destiny != null ? number(c.destiny) : "?", title: c.title, blueprintId: c.blueprintId, used: c.used };
        });
    }

    /** The nearest asteroid sector the player knows of in the own deck, in words; null without one. */
    function sectorAhead(next) {
        for (var i = 0; i < (next || []).length; i++)
            if (next[i].sector)
                return i === 0 ? "Asteroid Field is on top of your deck!" : "Asteroid Field: " + i + " above it";
        return null;
    }

    /** The same of the other deck, where only the place of a card put back is known. */
    function returnedAhead(next) {
        for (var i = 0; i < (next || []).length; i++)
            if (next[i].returned && !next[i].sector && next[i].destiny == null)
                return i === 0 ? "Card put back: on top!" : "Card put back: " + i + " above it";
        return null;
    }

    /** The end in words, without the name of the winner, who stands above it. */
    function why(summary) {
        var text = String(summary || "").replace(/^.*? wins: /, "");
        return text.charAt(0).toUpperCase() + text.slice(1);
    }

    function validBet(text, bet) {
        var n = Number(text);
        return String(text).trim() !== "" && n === Math.floor(n) && n >= bet.min && n <= bet.max ? n : null;
    }
    function startBet(saved, bet) {
        var n = validBet(saved == null ? "" : saved, bet);
        return n != null ? n : saved != null && Number(saved) > bet.max ? bet.max : Math.min(10, bet.max);
    }
    function known(v) { return v != null; }
    function quickBets(bet) {
        var seen = {};
        return [[5, "5"], [10, "10"], [25, "25"], [50, "50"], [Math.floor(Math.min(bet.max, bet.balance || bet.max) / 2), "Half"], [bet.max, known(bet.balance) && bet.max >= bet.balance ? "All" : "Max"]].filter(function (q) {
            if (q[0] < bet.min || q[0] > bet.max || seen[q[0]]) return false;
            return seen[q[0]] = true;
        }).map(function (q) { return { amount: q[0], label: q[1] }; });
    }
    function wins(bet, pays) { return Math.max(1, Math.round(bet * pays)); }

    /** What happened in the game, for the table at the end. */
    function summary(events, seat) {
        var s = { hits: 0, dealt: 0, bites: 0, rocks: 0, rockDamage: 0, cards: 0, best: 0 };
        (events || []).forEach(function (e) {
            if (e.type === "damage" && e.seat !== seat && e.cause === "weapon") { s.hits++; s.dealt += e.amount; }
            if (e.type === "damage" && e.seat === seat && e.cause === "asteroid") { s.rocks++; s.rockDamage += e.amount; }
            if (e.type === "damage" && e.seat === seat && e.cause === "slug") s.bites += e.amount;
            if ((e.type === "play" || e.type === "deploy") && e.seat === seat) s.cards++;
            if (e.type === "weaponDestiny" && e.seat === seat) s.best = Math.max(s.best, e.total);
        });
        return s;
    }

    /** How many rocks drift over the page for this many asteroid sectors. */
    function rocks(sectors, width) { return Math.round((6 + 9 * sectors) * Math.max(0.55, Math.min(1.2, width / 1200))); }

    return { number: number, phases: phases, standing: standing, apply: apply, quickBets: quickBets, pending: pending, newestId: newestId, time: time, sum: sum, sort: sort, canPlay: canPlay, track: track, sectorAhead: sectorAhead, returnedAhead: returnedAhead,
        why: why, validBet: validBet, startBet: startBet, wins: wins, summary: summary, rocks: rocks };
})();
if (typeof module !== "undefined") module.exports = AsteroidLogic;
