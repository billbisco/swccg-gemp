// What the Senate page works out without a page: which events are new, how they change what is shown, how long they take,
// the seats of the chamber, what a player may do with whom, and bets. Tested by node (senateTableTests.js).
var SenateLogic = (function () {
    /** The news under the pictures, in no order. */
    var NEWS = [
        "Traffic on Coruscant: yes", "Senate cafeteria apologizes for the soup, and for last week's soup", "Poll: 4 in 10 citizens believe that the Senate is a restaurant",
        "Trade Federation denies the blockade, and the sun", "Weather on Coruscant: scheduled", "Kamino tourist board reports a record dry minute",
        "Podracing: safety inspector retires early, in several places", "Moisture prices fall. Farmers damp with joy", "Missing: one thermal detonator, section twelve. Please do not press anything",
        "Study finds that studies take too long", "Hutt gives to charity. Charity gives it back", "Jedi Council has a bad feeling, declines to say about what",
        "Lost and found: three hats, one treaty, one senator", "Gungan boss offers advice to the Senate: \u201cLouder\u201d", "Naboo handmaidens deny being each other",
        "Protocol droids vote to strike, politely", "Outer Rim still there, say scouts", "Senate lift stuck since the last Chancellor. Occupants have formed a government",
        "Sabacc: man wins a cloud city, loses it before lunch", "Exchange: spice up, hopes down", "Blue milk recalled. It was the wrong blue", "Commission on commissions seeks commissioners"
    ];
    var SEATS = 96;

    function known(n) { return n !== null && n !== undefined; }
    function pending(events, last) {
        return (events || []).filter(function (e) { return e.id > last; }).sort(function (a, b) { return a.id - b.id; });
    }
    function newestId(events) { return (events || []).reduce(function (n, e) { return Math.max(n, e.id); }, 0); }

    /** How long an event is on, in milliseconds: long enough to read what is said. */
    function time(e, fast) {
        var read = e.line ? 900 + 46 * e.line.length : 0, ms;
        switch (e.type) {
            case "say": ms = Math.min(4600, read); break;
            case "speech": case "accuse": ms = Math.min(5600, 700 + read); break;
            case "comeback": ms = Math.min(5200, 500 + read); break;
            case "destiny": ms = 1700; break;
            case "votes": ms = 1900; break;
            case "verdict": ms = 2600; break;
            case "play": ms = 2100; break;
            case "motion": ms = 3400; break;
            case "initiative": ms = 2200; break;
            case "rollCall": ms = 2000; break;
            case "uproar": ms = 3400; break;
            case "result": ms = 3600; break;
            case "voteNow": ms = 1500; break;
            case "finish": ms = 900; break;
            case "session": case "bet": case "draw": case "look": case "took": ms = 250; break;
            case "yield": ms = 900; break;
            default: ms = 1500;
        }
        return fast ? Math.round(ms * 0.5) : ms;
    }

    /** What is on screen: the numbers, and who is on the floor. */
    function shownFrom(view) {
        var shown = { rancor: view.rancor || 0, motion: view.motion, number: view.number, seats: {} };
        (view.sides || []).forEach(function (s) {
            shown.seats[s.seat] = { votes: s.votes || 0, force: s.force || 0, wins: s.wins || 0, floor: (s.floor || []).map(copy) };
        });
        return shown;
    }
    function copy(d) { return Object.assign({}, d); }

    /** Before the first event of a debate that has just begun. */
    function shownAtStart(view) {
        var shown = shownFrom(view);
        shown.rancor = 0;
        shown.motion = null;
        shown.number = 0;
        Object.keys(shown.seats).forEach(function (seat) {
            var s = shown.seats[seat];
            s.votes = 0;
            s.wins = 0;
            s.floor = s.floor.filter(function (d) { return d.leader; });
        });
        return shown;
    }

    function find(shown, cardId) {
        var found = null;
        Object.keys(shown.seats).forEach(function (seat) {
            shown.seats[seat].floor.forEach(function (d) { if (d.cardId === cardId) found = { seat: seat, delegate: d }; });
        });
        return found;
    }

    /** What an event does to what is on screen. */
    function apply(shown, e, view) {
        shown.rancor = known(e.rancor) ? e.rancor : shown.rancor;
        Object.keys(shown.seats).forEach(function (seat) {
            var s = shown.seats[seat];
            if (e.votes && known(e.votes[seat])) s.votes = e.votes[seat];
            if (e.force && known(e.force[seat])) s.force = e.force[seat];
            if (e.wins && known(e.wins[seat])) s.wins = e.wins[seat];
        });
        var who = find(shown, e.actor), whom = find(shown, e.target), mine = shown.seats[e.seat];
        switch (e.type) {
            case "session":
                shown.number = e.motion;
                shown.motion = null;
                Object.keys(shown.seats).forEach(function (seat) { shown.seats[seat].floor.forEach(function (d) { d.spoken = d.shamed = false; }); });
                break;
            case "motion":
                shown.motion = e.motion === view.number && view.motion ? view.motion : { title: (e.card || {}).title, blueprintId: (e.card || {}).blueprintId, resolution: e.resolution, patience: shown.patience || 13 };
                break;
            case "join": {
                if (!mine || who) break;
                var now = null;
                view.sides.forEach(function (s) { (s.floor || []).forEach(function (d) { if (d.cardId === e.actor) now = d; }); });
                mine.floor.push(Object.assign({}, now || { cardId: e.actor, blueprintId: (e.card || {}).blueprintId, name: (e.card || {}).title }, { spoken: false, shamed: false }));
                break;
            }
            case "leave":
                if (who) shown.seats[who.seat].floor = shown.seats[who.seat].floor.filter(function (d) { return d !== who.delegate; });
                break;
            case "speech": case "accuse":
                if (who) who.delegate.spoken = true;
                break;
            case "again":
                if (who) who.delegate.spoken = who.delegate.shamed = false;
                break;
            case "verdict":
                if (whom && e.success) whom.delegate.shamed = true;
                break;
            case "effect":
                if (whom) whom.delegate.shamed = true;
                break;
        }
        return shown;
    }

    /**
     * The seats of the chamber, a half circle: each {x, y, from} in a box of 200 by 104, in the order in which they are won
     * from the left. The first side fills them from the left, the second from the right.
     */
    function seats() {
        var rows = [[52, 13], [62, 16], [72, 19], [82, 23], [92, 25]], all = [];
        rows.forEach(function (row) {
            for (var i = 0; i < row[1]; i++) {
                var turn = Math.PI * (i + 0.5) / row[1];
                all.push({ x: 100 - row[0] * Math.cos(turn), y: 98 - row[0] * Math.sin(turn), turn: turn });
            }
        });
        all.sort(function (a, b) { return a.turn - b.turn || a.x - b.x; });
        return all;
    }
    /** How many seats each side holds: one for each vote, or in proportion once there are more votes than seats. */
    function held(left, right) {
        var most = SEATS - 6;
        if (left + right <= most) return [left, right];
        var first = Math.round(most * left / (left + right));
        return [first, most - first];
    }

    /** What the player asked may do, sorted by where the page shows it. */
    function places(decision) {
        var out = { speakers: {}, hand: {}, abilities: [], comebacks: [], motions: [], picks: [], yield: null, pass: null };
        ((decision || {}).options || []).forEach(function (o) {
            if (o.kind === "speech") (out.speakers[o.actor] = out.speakers[o.actor] || []).push(o);
            else if ((o.kind === "card" || o.kind === "join" || o.kind === "cancel") && o.card) out.hand[o.card.cardId] = o;
            else if (o.kind === "ability") out.abilities.push(o);
            else if (o.kind === "comeback") out.comebacks.push(o);
            else if (o.kind === "motion") out.motions.push(o);
            else if (o.kind === "pick") out.picks.push(o);
            else if (o.kind === "yield") out.yield = o;
            else if (o.kind === "pass") out.pass = o;
        });
        return out;
    }

    /** The delegate chosen to speak: the one chosen before if there still is a choice, or the one worth most. */
    function speakerOf(places, chosen) {
        if (chosen && places.speakers[chosen]) return Number(chosen);
        var best = 0, most = -99;
        Object.keys(places.speakers).forEach(function (id) {
            places.speakers[id].forEach(function (o) { if (o.action !== "accuse" && o.value > most) { most = o.value; best = Number(id); } });
        });
        return best || Number(Object.keys(places.speakers)[0]) || 0;
    }

    /** How loud the chamber is: 0 calm, 1 restless, 2 heated, 3 about to break. */
    function mood(rancor, patience) {
        if (!patience) return 0;
        var room = patience - rancor;
        return room <= 3 ? 3 : rancor >= patience * 0.55 ? 2 : rancor >= patience * 0.25 ? 1 : 0;
    }

    function startBet(last, bet) {
        var n = parseInt(last, 10);
        if (isNaN(n) || n < 1) n = 10;
        return Math.max(bet.min, Math.min(bet.max, n));
    }
    function validBet(text, bet) {
        var s = String(text).trim(), n = Number(s);
        return s !== "" && n === Math.floor(n) && n >= bet.min && n <= bet.max ? n : null;
    }
    function quickBets(bet) {
        var seen = {};
        return [[5, "5"], [10, "10"], [25, "25"], [50, "50"], [Math.floor(Math.min(bet.max, bet.balance || bet.max) / 2), "Half"], [bet.max, known(bet.balance) && bet.max >= bet.balance ? "All" : "Max"]].filter(function (q) {
            if (q[0] < bet.min || q[0] > bet.max || seen[q[0]]) return false;
            return seen[q[0]] = true;
        }).map(function (q) { return { amount: q[0], label: q[1] }; });
    }
    function wins(amount, pays) { return amount <= 0 ? 0 : Math.max(1, Math.round(amount * (known(pays) ? pays : 1))); }

    /** One side's debate in numbers, for the end. */
    function summary(view, seat) {
        var out = { speeches: 0, accusations: 0, shamed: 0, comebacks: 0, uproars: 0, cards: 0 };
        (view.events || []).forEach(function (e) {
            if (e.type === "comeback" && e.seat === seat && e.success) out.comebacks++;
            if (e.seat !== seat) return;
            if (e.type === "speech") out.speeches++;
            if (e.type === "accuse") out.accusations++;
            if (e.type === "verdict" && e.success) out.shamed++;
            if (e.type === "uproar") out.uproars++;
            if (e.type === "play") out.cards++;
        });
        return out;
    }

    var api = { NEWS: NEWS, SEATS: SEATS, pending: pending, newestId: newestId, time: time, shownFrom: shownFrom, shownAtStart: shownAtStart, find: find, apply: apply, seats: seats, held: held,
        places: places, speakerOf: speakerOf, mood: mood, startBet: startBet, validBet: validBet, quickBets: quickBets, wins: wins, summary: summary };
    if (typeof module !== "undefined" && module.exports)
        module.exports = api;
    return api;
})();
