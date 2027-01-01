// What the Senate battle page works out without a page: which events are new, what they do to what is shown, how long they
// take, what is said about them, the seats of the chamber, where each senator stands, what a player may do with which card,
// and bets. Tested by node (senateBattleTableTests.js).
var SenateBattleLogic = (function () {
    /** The news at the bottom, in no order. */
    var NEWS = [
        "Traffic on Coruscant: yes",
        "Senate cafeteria apologizes for the soup, and for last week's soup",
        "Poll: 4 in 10 citizens believe that the Senate is a restaurant",
        "Trade Federation denies the blockade, and the sun",
        "Weather on Coruscant: scheduled",
        "Kamino tourist board reports a record dry minute",
        "Podracing: safety inspector retires early, in several places",
        "Moisture prices fall. Farmers damp with joy",
        "Missing: one thermal detonator, section twelve. Please do not press anything",
        "Study finds that studies take too long",
        "Hutt gives to charity. Charity gives it back",
        "Jedi Council has a bad feeling, declines to say about what",
        "Lost and found: three hats, one treaty, one senator",
        "Naboo handmaidens deny being each other",
        "Protocol droids vote to strike, politely",
        "Outer Rim still there, say scouts",
        "Sabacc: man wins a cloud city, loses it before lunch",
        "Blue milk recalled. It was the wrong blue",
        "Senator caught reading the bill. Colleagues shaken",
        "Senator denies owning a moon. Moon declines to comment",
        "Lobbyists demand a bigger lobby",
        "Ethics committee cannot meet: nobody qualifies",
        "Transparency act passed behind closed doors",
        "Correction: yesterday's bribe was larger than reported. We regret the insult",
        "Tax on taxes passes. Tax on that one expected by spring",
        "Bantha wins local election, keeps most of its promises",
        "Forest moon elects a chief, eats the runner-up",
        "Cantina band learns a second song. Order restored by dawn",
        "Dagobah: luxury resort opens. Dagobah: luxury resort sinks",
        "Kessel Run organizers still arguing over what it measures",
        "Garbage masher closed for feeding",
        "Tauntaun rentals: please return them empty",
        "Sarlacc finishes thousand-year meal, asks to see the dessert menu",
        "Jawas deny selling the Senate its own doors",
        "Hoth property boom: eleven huts sold, nine found again",
        "Tusken Raiders open a visitor center. Visitors wanted",
        "Poll: asteroids more trusted than senators. Asteroids flattered",
        "Nerf herders' union objects to the tone",
        "Mynocks in your cables? Read more, if the screen still works",
        "Bacta shortage: doctors recommend not being hit",
        "Escape pod lands empty. Nobody looks into it",
        "Party whip retires with sore wrist",
        "Bounty hunters' picnic ends early. Nobody was told who had paid",
        "Holonet down. Citizens forced to meet their families",
        "Tatooine: second sunset cancelled after complaints about the first"
    ];
    /** Who is on which card: for a senator who came and went between two looks at the table. */
    var FACES = {
        "12_22": "amidala", "12_28": "palpatine", "12_30": "valorum", "12_34": "yarua", "12_8": "horox-ryyder", "12_15": "mas-amedda", "12_27": "sei-taria", "12_32": "tendau-bendon",
        "12_11": "liana-merian", "13_42": "sio-bibble", "1_17": "leia", "12_110": "lott-dod", "12_113": "orn-free-taa", "12_97": "aks-moe", "12_116": "passel-argente", "12_123": "toonbuck-toora",
        "12_98": "baskol-yeesrim", "12_105": "edcel-bar-gane", "12_122": "tikkes", "12_126": "yeb-yeb-ademthorn", "12_117": "rune-haako",
        "8_22": "mon-mothma", "12_3": "guard-light", "1_179": "tarkin", "1_164": "motti", "12_100": "guard-dark"
    };
    /** The Objectives of the printed rules, front and back. */
    var OBJECTIVES = { "12_88": ["Plead My Case To The Senate", "Sanity And Compassion"], "12_179": ["My Lord, Is That Legal?", "I Will Make It Legal"] };
    /** What the server may have changed of a side by an event. */
    var NUMBERS = ["damage", "force", "politics", "ability", "destiny", "attrition", "battleDamage"];
    var ROWS = [[50, 10], [62, 13], [74, 16], [86, 19]];
    var SEATS = ROWS.reduce(function (n, row) { return n + row[1]; }, 0);

    function known(n) { return n !== null && n !== undefined; }
    function number(n) { return known(n) ? String(Math.round(n * 10) / 10) : ""; }
    function signed(n) { return (n < 0 ? "\u2212" : "+") + number(Math.abs(n)); }
    function count(n, one, many) { return number(n) + " " + (n === 1 ? one : many || one + "s"); }
    function pending(events, last) {
        return (events || []).filter(function (e) { return e.id > last; }).sort(function (a, b) { return a.id - b.id; });
    }
    function newestId(events) { return (events || []).reduce(function (n, e) { return Math.max(n, e.id); }, 0); }
    function portraitOf(blueprintId) { return FACES[blueprintId] ? "images/senate/" + FACES[blueprintId] + ".webp" : ""; }

    /** The words that all of these begin with: "Weaken Valorum" of "Weaken Valorum by 1" and "Weaken Valorum by 2". */
    function shared(labels) {
        var words = labels[0].split(" "), n = 0;
        while (n < words.length && labels.every(function (l) { return l.split(" ")[n] === words[n]; })) n++;
        return words.slice(0, n).join(" ").replace(/( by|:)$/, "");
    }
    /** A senator's name without the title, where there is little room. */
    function shortName(name) { return String(name || "").replace(/^(Queen|Senator|Chancellor|Supreme Chancellor|Grand Moff|Admiral) /, ""); }

    /** How long an event is on, in milliseconds: long enough to read what is said. */
    function time(e) {
        var read = e.line ? 900 + 44 * e.line.length : 0, ms;
        switch (e.type) {
            case "banter": ms = Math.min(6200, read); break;
            case "opening": case "say": case "tie": case "deploy": case "whip": case "forfeit": ms = Math.max(1300, Math.min(5600, read)); break;
            case "cross": case "bribe": ms = 1900 + Math.min(5600, read); break;
            case "lobby": ms = Math.max(2600, Math.min(5800, 700 + read)); break;
            case "rollcall": ms = Math.max(2600, Math.min(5600, read)); break;
            case "chair": ms = Math.max(1200, Math.min(5000, read)); break;
            case "motion": ms = 4200; break;
            case "position": ms = 1900; break;
            case "card": ms = 2700; break;
            case "flip": ms = 3600; break;
            case "text": case "effect": case "sense": case "look": case "initiative": ms = 2600; break;
            case "destiny": ms = 2100; break;
            case "change": case "cancelled": case "note": ms = 1700; break;
            case "totals": ms = 3200; break;
            case "eaten": ms = 3200; break;
            case "result": ms = Math.max(4200, Math.min(6400, 1500 + read)); break;
            case "session": ms = 1100; break;
            case "activate": case "draw": ms = 650; break;
            case "finish": ms = 900; break;
            case "bet": ms = 200; break;
            default: ms = 1300;
        }
        return ms;
    }

    // ---- what is on screen
    function copy(d) { return Object.assign({}, d); }
    function shownFrom(view) {
        var shown = { number: view.number || 0, motion: view.motion, next: view.next, phase: view.phase, seats: {}, results: results(view.events) };
        (view.sides || []).forEach(function (s) {
            var now = shown.seats[s.seat] = { position: s.position || null, majority: !!s.majority, total: s.total, draws: s.battleDestinies, drawn: [], floor: (s.floor || []).map(copy) };
            NUMBERS.forEach(function (n) { now[n] = s[n] || 0; });
            if (s.objective) now.objective = objective(s.objective.blueprintId, !!s.objective.flipped, s.objective);
        });
        // the destinies of this battle, from what has happened
        var since = 0;
        (view.events || []).forEach(function (e, i) { if (e.type === "session" || e.type === "rollcall") since = i; });
        (view.events || []).slice(since).forEach(function (e) { drew(shown, e); });
        (view.sides || []).forEach(function (s) { var x = shown.seats[s.seat]; if (x.waiting && x.waiting.before !== s.destiny) x.waiting = null; });
        if (/^(position|turn)$/.test(view.phase)) Object.keys(shown.seats).forEach(function (seat) { shown.seats[seat].drawn = []; shown.seats[seat].waiting = null; });
        return shown;
    }
    /** An Objective with this side up; its text is known only for the side that is up at the server. */
    function objective(blueprintId, flipped, known) {
        var front = String(blueprintId).replace("_BACK", "");
        return { front: front, blueprintId: front + (flipped ? "_BACK" : ""), flipped: flipped, title: (OBJECTIVES[front] || [])[flipped ? 1 : 0] || "", text: known && !!known.flipped === flipped ? known.text : "" };
    }
    /** Who counts for the Objective of a side: the senators on its side of the floor. */
    function senators(shown, seat) { return standing(shown, seat).filter(function (x) { return x.senator.senator; }).length; }
    function results(events) {
        var out = {};
        (events || []).forEach(function (e) { if (e.type === "result") out[e.motion] = { winner: e.winner || null, carried: !!e.carried, headline: e.headline }; });
        return out;
    }
    /** Before the first event of a game that has just begun. */
    function shownAtStart(view) {
        var shown = shownFrom(view);
        shown.motion = shown.next = null;
        shown.number = 0;
        shown.phase = "position";
        shown.results = {};
        Object.keys(shown.seats).forEach(function (seat) {
            var s = shown.seats[seat];
            NUMBERS.forEach(function (n) { s[n] = 0; });
            s.position = null;
            s.majority = false;
            s.drawn = [];
            s.floor = s.floor.filter(function (d) { return d.leader; });
            if (s.objective) s.objective = objective(s.objective.front, false, ((view.sides || []).filter(function (x) { return x.seat === seat; })[0] || {}).objective);
        });
        return shown;
    }
    function find(shown, cardId) {
        var found = null;
        if (!cardId) return null;
        Object.keys(shown.seats).forEach(function (seat) {
            shown.seats[seat].floor.forEach(function (d) { if (d.cardId === cardId) found = { seat: seat, senator: d }; });
        });
        return found;
    }
    function other(shown, seat) { return Object.keys(shown.seats).filter(function (s) { return s !== seat; })[0]; }
    /** Who stands on a side of the floor now: its own, and those of the other side who have crossed. */
    function standing(shown, seat) {
        var them = other(shown, seat);
        return shown.seats[seat].floor.filter(function (d) { return !d.crossed; }).map(function (d) { return { senator: d, home: seat }; })
            .concat(them ? shown.seats[them].floor.filter(function (d) { return d.crossed; }).map(function (d) { return { senator: d, home: them }; }) : []);
    }

    /**
     * Where a senator stands on a motion if the side takes this position: "message", "torn" or "plain". A conscience is for
     * or against an issue, and motion.pro is the position that serves the issue.
     */
    function stance(senator, motion, position) {
        if (!motion || !position || !senator) return "plain";
        var issue = (motion.issue || "").toString().toLowerCase(), agrees = false, torn = false;
        (senator.conscience || []).forEach(function (c) {
            if ((c.issue || "").toString().toLowerCase() !== issue) return;
            if ((c.stance === "for") === (position === (motion.pro || "for"))) agrees = true;
            else torn = true;
        });
        if (torn) return senator.leader ? "plain" : "torn";
        var wanted = (motion[position] || []).map(function (a) { return a.toLowerCase(); });
        return agrees || (senator.agendas || []).some(function (a) { return wanted.indexOf(a.toLowerCase()) >= 0; }) ? "message" : "plain";
    }
    /** The politics a senator in hand would bring now. */
    function brings(p, standing) { return (known(p.printedPolitics) ? p.printedPolitics : p.politics) + (standing === "message" ? 2 : 0); }
    /** What a card costs, in words. */
    function price(cost) { return cost ? number(cost) + " Force" : "Free"; }

    /** Why a card in hand cannot be played in a turn now: {title, text} or null. Price is another matter. */
    var BARRED = {
        played: { title: "One each turn", text: "Unique (\u2022): you have played a copy on this motion. A unique Interrupt can be played once each turn, and here a motion is a turn." },
        table: { title: "One on table", text: "Unique (\u2022): a copy of yours is on the table, and there can be only one." },
        here: { title: "Already here", text: "Unique (\u2022): this senator is already at the Senate, and there can be only one." }
    };
    function barred(card) {
        if (BARRED[card.barred]) return BARRED[card.barred];
        var when = card.politician ? "" : String(card.when || "");
        if (!when || /your turn/i.test(when)) return null;
        return { title: /drawn/.test(when) ? "For destiny" : /damage/.test(when) ? "After the battle" : /they play/.test(when) ? "As an answer" : "In the battle", text: null };
    }

    /** What each position would mean for a side: who agrees and who would leave, at the Senate and in hand. */
    function outlook(side, motion, position) {
        var out = { message: [], torn: [], plain: [] };
        (side.floor || []).forEach(function (d) { out[stance(d, motion, position)].push({ senator: d, hand: false }); });
        (side.hand || []).forEach(function (c) {
            if (c.politician) out[stance(c.politician, motion, position)].push({ senator: Object.assign({ blueprintId: c.blueprintId, name: c.title, portrait: portraitOf(c.blueprintId) }, c.politician), hand: true });
        });
        return out;
    }

    /** A battle destiny goes on the table of its side; a changed or cancelled one is marked. */
    function drew(shown, e) {
        var s = shown.seats[e.seat];
        if (e.type === "rollcall" || e.type === "session") Object.keys(shown.seats).forEach(function (seat) { shown.seats[seat].drawn = []; shown.seats[seat].waiting = null; });
        // a battle destiny counts at once here, though the server adds it only when nobody has anything more to say about it
        Object.keys(e.state || {}).forEach(function (seat) {
            var x = shown.seats[seat];
            if (x && x.waiting && e.state[seat].destiny !== x.waiting.before) x.waiting = null;
        });
        if (!s) return;
        if (e.type === "destiny") {
            s.drawn.push({ card: e.card, value: e.value });
            s.waiting = { value: e.value || 0, before: ((e.state || {})[e.seat] || {}).destiny };
        }
        if (s.waiting && e.type === "change" && e.destiny) s.waiting.value = e.value || 0;
        if (s.waiting && e.type === "cancelled") s.waiting.value = 0;
    }
    /** The battle destiny of a side, with the one that is still being talked about. */
    function destinyOf(s) { return (s.destiny || 0) + (s.waiting ? s.waiting.value : 0); }

    /** What an event does to what is on screen. */
    function apply(shown, e, view, motions) {
        var who = find(shown, e.actor), whom = find(shown, e.target), mine = shown.seats[e.seat], them = other(shown, e.seat);
        Object.keys(e.state || {}).forEach(function (seat) {
            var s = shown.seats[seat];
            if (s) NUMBERS.concat("draws").forEach(function (n) { if (known(e.state[seat][n])) s[n] = e.state[seat][n]; });
        });
        function all(change) { Object.keys(shown.seats).forEach(function (seat) { shown.seats[seat].floor.forEach(function (d) { change(d, shown.seats[seat]); }); }); }
        function gone(w) { if (w) shown.seats[w.seat].floor = shown.seats[w.seat].floor.filter(function (d) { return d !== w.senator; }); }
        drew(shown, e);
        switch (e.type) {
            case "session":
                shown.number = e.number || e.motion;
                shown.motion = null;
                shown.phase = "position";
                all(function (d, s) { s.position = null; d.standing = "plain"; d.whipped = d.crossed = d.discredited = false; d.politics = known(d.printedPolitics) ? d.printedPolitics : d.politics; });
                break;
            case "motion": {
                var card = e.card || {};
                shown.motion = (motions || {})[card.blueprintId] || (view.motion && view.motion.blueprintId === card.blueprintId ? view.motion : { blueprintId: card.blueprintId, title: card.title, resolution: e.resolution, "for": [], against: [] });
                shown.next = e.motion === view.number ? view.next : null;
                break;
            }
            case "position":
                if (mine) mine.position = e.position;
                if (them) shown.seats[them].position = e.position === "for" ? "against" : "for";
                all(function (d, s) {
                    d.standing = stance(d, shown.motion, s.position);
                    var now = e.motion === view.number ? inView(view, d.cardId) : null;
                    if (now && !now.crossed) d.politics = now.politics;
                    else if (d.standing === "message" && known(d.printedPolitics)) d.politics = d.printedPolitics + 2;
                });
                break;
            case "turn": shown.phase = "turn"; break;
            case "flip":
                if (mine && mine.objective) mine.objective = objective(mine.objective.front, !!e.flipped, ((view.sides || []).filter(function (x) { return x.seat === e.seat; })[0] || {}).objective);
                break;
            case "deploy":
                if (mine && !who) {
                    var made = inView(view, e.actor), blueprintId = (e.card || {}).blueprintId;
                    mine.floor.push(Object.assign({ cardId: e.actor, blueprintId: blueprintId, name: (e.card || {}).title, portrait: portraitOf(blueprintId), agendas: [] }, made, { crossed: false, whipped: false, discredited: false }));
                }
                break;
            case "whip": if (who) who.senator.whipped = true; break;
            case "cross": if (who) { who.senator.crossed = true; who.senator.whipped = false; } break;
            case "home": if (who) who.senator.crossed = false; break;
            case "leave": case "forfeit": case "eaten": gone(who); break;
            case "rollcall": shown.phase = "battle"; break;
            case "destiny": if (shown.phase === "battle") shown.phase = "destiny"; break;
            case "totals": shown.phase = "damage"; break;
            case "result": shown.results[e.motion] = { winner: e.winner || null, carried: !!e.carried, headline: e.headline }; break;
            case "finish": shown.phase = "finished"; break;
        }
        return shown;
    }
    function inView(view, cardId) {
        var now = null;
        (view.sides || []).forEach(function (s) { (s.floor || []).forEach(function (d) { if (d.cardId === cardId) now = d; }); });
        return now;
    }

    /** What happened, in a sentence. Of cards that only the other side may see, just how many there are. */
    function words(e, name) {
        if (e.text) return e.text;
        return known(e.count) && e.count > 0 ? name(e.seat) + (e.type === "draw" ? " draws " : " looks at ") + count(e.count, "card") + "." : "";
    }

    // ---- the seats of the chamber, a half circle in a box of 200 by 98, in the order in which they fill from the left
    function seats() {
        var all = [];
        ROWS.forEach(function (row) {
            for (var i = 0; i < row[1]; i++) {
                var turn = Math.PI * (i + 0.5) / row[1];
                all.push({ x: 100 - row[0] * Math.cos(turn), y: 92 - row[0] * Math.sin(turn), turn: turn });
            }
        });
        all.sort(function (a, b) { return a.turn - b.turn || a.x - b.x; });
        return all;
    }
    /** How many seats each side holds: one for each politics, or in proportion once there is more politics than seats. */
    function held(left, right) {
        var most = SEATS - 4;
        left = Math.max(0, Math.round(left));
        right = Math.max(0, Math.round(right));
        if (left + right <= most) return [left, right];
        var first = Math.round(most * left / (left + right));
        return [first, most - first];
    }

    // ---- what the player asked may do, sorted by where the page shows it
    /** The id of a card or a card id; 0 means none. */
    function cardId(c) { return (known(c) && typeof c === "object" ? c.cardId : c) || null; }
    function places(decision) {
        var out = { hand: {}, senators: {}, positions: {}, whips: [], lobby: [], texts: [], picks: [], forfeits: [], take: null, draw: null, end: null, pass: null };
        function at(id, o) { if (known(id)) (out.senators[id] = out.senators[id] || []).push(o); }
        ((decision || {}).options || []).forEach(function (o) {
            var actor = cardId(o.actor), target = cardId(o.target), card = cardId(o.card);
            switch (o.kind) {
                case "position": out.positions[o.action] = o; break;
                case "deploy": case "card": if (known(card)) (out.hand[card] = out.hand[card] || []).push(o); else out.picks.push(o); break;
                case "text": out.texts.push(o); at(actor, o); break;
                case "whip": out.whips.push(o); at(known(actor) ? actor : target, o); break;
                case "lobby": out.lobby.push(o); at(target, o); break;
                case "forfeit": out.forfeits.push(o); at(known(actor) ? actor : known(target) ? target : card, o); break;
                case "take": out.take = o; break;
                case "draw": out.draw = o; break;
                case "end": out.end = o; break;
                case "pass": out.pass = o; break;
                default: out.picks.push(o); at(known(target) ? target : actor, o);
            }
        });
        return out;
    }

    // ---- bets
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

    /** One side's game in numbers, for the end. */
    function summary(view, seat) {
        var out = { won: 0, dealt: 0, forfeited: 0, crossed: 0, cards: 0, best: 0 };
        (view.events || []).forEach(function (e) {
            if (e.type === "result" && e.winner === seat) out.won++;
            if (e.type === "totals" && e.winner === seat) out.dealt += e.damage || 0;
            if (e.type === "cross" && e.to === seat) out.crossed++;
            if (e.seat !== seat) return;
            if (e.type === "forfeit") out.forfeited++;
            if (e.type === "card") out.cards++;
            if (e.type === "destiny") out.best = Math.max(out.best, e.value || 0);
        });
        return out;
    }

    var api = { NEWS: NEWS, SEATS: SEATS, number: number, signed: signed, count: count, pending: pending, newestId: newestId, shortName: shortName, shared: shared, destinyOf: destinyOf, portraitOf: portraitOf, time: time, shownFrom: shownFrom, shownAtStart: shownAtStart,
        find: find, other: other, senators: senators, standing: standing, stance: stance, outlook: outlook, apply: apply, words: words, seats: seats, held: held, places: places, cardId: cardId,
        barred: barred, brings: brings, price: price, startBet: startBet, validBet: validBet, quickBets: quickBets, wins: wins, summary: summary };
    if (typeof module !== "undefined" && module.exports)
        module.exports = api;
    return api;
})();
