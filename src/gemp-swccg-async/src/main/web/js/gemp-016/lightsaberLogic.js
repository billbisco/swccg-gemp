// The rules of what the Lightsaber Combat page shows: which events are still to be played and in what groups, what
// is on screen after each one, who is ahead and by how much, and where each option of a question belongs. No page and
// no pictures in here, so it runs under node (src/test/js/lightsaberTableTests.js).
var LightsaberLogic = (function () {
    var KINDS = ["strike", "combat", "duel"];
    var KIND_NAME = { strike: "Strike", combat: "Lightsaber combat", duel: "Duel" };

    function clamp(n, low, high) { return Math.max(low, Math.min(high, n)); }
    function known(n) { return n !== null && n !== undefined; }

    /** The events after lastId, oldest first. */
    function pending(events, lastId) {
        return (events || []).filter(function (e) { return e && e.id > lastId; })
            .sort(function (a, b) { return a.id - b.id; });
    }
    function newestId(events) {
        return (events || []).reduce(function (most, e) { return Math.max(most, e.id || 0); }, 0);
    }
    function cardsOf(e) { return e.cards && e.cards.length ? e.cards : (e.card ? [e.card] : []); }

    function seatIn(group, e) { return group.events.some(function (o) { return o.type === e.type && o.seat === e.seat; }); }

    /**
     * Events in groups that are played together: [{kind, events}]. Both duelists' destinies are shown at once, with
     * the power, ability and bonuses that belong to them; so are both combat cards. An answer without a card is only a
     * note on the one before it, and a bonus with a card is a destiny drawn for it. An event type nobody knows is a group
     * of its own.
     */
    function beats(events) {
        var out = [], last = null;
        (events || []).forEach(function (e) {
            var joins = false;
            if (last && last.kind === "draw")
                joins = e.type === "draw" ? !seatIn(last, e) : e.type === "base" || (e.type === "bonus" && !e.card && !known(e.need));
            else if (last && last.kind === "combatCard")
                joins = e.type === "combatCard" && !seatIn(last, e);
            if (joins)
                last.events.push(e);
            else
                out.push(last = { kind: e.type === "answer" && !e.card ? "note" : e.type === "bonus" && e.card ? "bonusCard" : e.type, events: [e] });
        });
        return out;
    }

    var OPENING = { bet: 1, initiative: 1, round: 1, exchange: 1, combatCard: 1, tookCard: 1, say: 1 };
    /** Events a page that has just been opened still plays: only the opening of a duel nobody has attacked in yet. */
    function firstBeats(view) {
        var events = (view && view.events) || [];
        var fresh = !view.finished && events.length > 0 && events.every(function (e) { return OPENING[e.type]; });
        return fresh ? beats(pending(events, 0)) : [];
    }

    // What ends an exchange, and what starts a fight (again)
    var ENDS = { miss: 1, tie: 1, saved: 1, canceledAttack: 1, score: 1 }, STARTS = { attack: 1, draw: 1, exchange: 1, round: 1 };

    /** The site of a round: every round has the next one, and the view says which one the newest round is at. */
    function siteOf(view, round) {
        var n = ((view.info && view.info.sites) || []).length, at = (view.site || 0) - ((view.round || 1) - round);
        return n ? ((at % n) + n) % n : 0;
    }

    /** What is on screen, copied from a view: the attack, the round and the site, and for each seat its own things. */
    function shownFrom(view) {
        var shown = { attack: view.attack || null, round: view.round || 1, exchange: view.exchange || 0, site: siteOf(view, view.round || 1), ended: null, seats: {} };
        (view.events || []).forEach(function (e) {
            if (ENDS[e.type]) shown.ended = { type: e.type, seat: e.seat };
            else if (STARTS[e.type]) shown.ended = null;
        });
        (view.duelists || []).forEach(function (d) {
            shown.seats[d.seat] = {
                total: known(d.total) ? d.total : null, force: d.force || 0, rounds: d.rounds || 0, handCount: d.handCount || 0,
                combatCards: d.combatCards || 0, destinies: (d.destinies || []).slice(), extras: (d.extras || []).slice()
            };
        });
        return shown;
    }

    /** What is on screen before the first event. */
    function shownAtStart(view) {
        var shown = shownFrom(view);
        shown.attack = shown.ended = null;
        shown.round = 1;
        shown.exchange = 0;
        shown.site = siteOf(view, 1);
        Object.keys(shown.seats).forEach(function (seat) {
            var s = shown.seats[seat];
            s.total = null;
            s.rounds = s.combatCards = 0;
            s.destinies = [];
            s.extras = [];
        });
        return shown;
    }

    function clearFight(shown) {
        shown.attack = null;
        Object.keys(shown.seats).forEach(function (seat) {
            shown.seats[seat].destinies = [];
            shown.seats[seat].extras = [];
            shown.seats[seat].total = null;
        });
    }

    /** The words for a number added to a total: the view's own label where it is known, else read from the event. */
    function extraLabel(e, view, at) {
        if (e.label) return e.label;
        var d = ((view && view.duelists) || []).filter(function (x) { return x.seat === e.seat; })[0];
        var there = d && (d.extras || [])[at];
        if (there && there.value === e.value && there.label) return there.label;
        if (e.type === "base") return /ability/i.test(e.text || "") ? "Ability" : /power/i.test(e.text || "") ? "Power" : "Adds";
        return "Bonus";
    }

    /** What is on screen after one event. The view that came with the event corrects anything this cannot know. */
    function apply(shown, e, view) {
        var seats = shown.seats, own = seats[e.seat], ids = cardsOf(e).map(function (c) { return c.cardId; });
        if (ENDS[e.type]) shown.ended = { type: e.type, seat: e.seat };
        else if (STARTS[e.type]) shown.ended = null;
        if (e.type === "round" || e.type === "exchange" || e.type === "attack") {
            clearFight(shown);
            if (known(e.round)) shown.round = e.round;
            if (known(e.exchange)) shown.exchange = e.exchange;
            if (e.type === "round" && view) shown.site = siteOf(view, shown.round);
            if (e.type === "attack") shown.attack = { kind: e.kind, attacker: e.seat, defender: e.target, need: e.need };
        } else if (e.type === "draw" && own) {
            var fresh = (e.cards || []).filter(function (c) { return !own.destinies.some(function (d) { return d.cardId === c.cardId; }); });
            if (fresh.length && fresh.length === (e.cards || []).length && own.destinies.length) { // a second strike
                own.destinies = [];
                own.extras = [];
            }
            own.destinies = own.destinies.concat(fresh);
            own.combatCards = Math.max(0, own.combatCards - fresh.filter(function (c) { return c.source === "combat"; }).length);
        } else if (e.type === "added" && own)
            own.destinies = own.destinies.concat(cardsOf(e).filter(function (c) { return !own.destinies.some(function (d) { return d.cardId === c.cardId; }); }));
        else if (e.type === "removed")
            Object.keys(seats).forEach(function (seat) {
                seats[seat].destinies = seats[seat].destinies.map(function (d) { return ids.indexOf(d.cardId) < 0 ? d : Object.assign({}, d, { canceled: true }); });
            });
        else if (e.type === "redraw" && own) {
            // card: the one that leaves; cards: the new one
            var news = e.cards || [], gone = e.card && !news.some(function (c) { return c.cardId === e.card.cardId; }) ? e.card.cardId : null;
            own.destinies = own.destinies.filter(function (d) { return d.cardId !== gone; }).concat(news.filter(function (c) { return !own.destinies.some(function (d) { return d.cardId === c.cardId; }); }));
        } else if (e.type === "bonus" && known(e.need)) { // the defense value of a strike changes
            if (shown.attack) shown.attack = Object.assign({}, shown.attack, { need: e.need });
        } else if ((e.type === "base" || e.type === "bonus") && own)
            own.extras = own.extras.concat([{ label: extraLabel(e, view, own.extras.length), value: e.value || 0 }]);
        else if (e.type === "combatCard" && own) {
            own.combatCards += e.count || 1;
            own.handCount = Math.max(0, own.handCount - (e.count || 1));
        } else if (e.type === "blocked" && own && e.success !== false)
            own.combatCards = Math.max(0, own.combatCards - 1);
        else if ((e.type === "play" || e.type === "answer") && e.card && own)
            own.handCount = Math.max(0, own.handCount - 1);
        else if (e.type === "tookCard" && own)
            own.handCount += e.count || 1;
        ["force", "rounds"].forEach(function (key) {
            for (var seat in e[key] || {}) if (seats[seat]) seats[seat][key] = e[key][seat];
        });
        for (var seat in e.totals || {})
            if (seats[seat]) seats[seat].total = known(e.totals[seat]) ? e.totals[seat] : null;
        return shown;
    }

    /**
     * Who is ahead, for the seats left and right: the two numbers on the blades, how far the crossing is pushed to the
     * right (-1 to 1; it moves toward whoever is behind) and by how much. In a strike the defender's number is the
     * defense value, and a total that only reaches it still misses.
     */
    function standing(shown, left, right) {
        var a = shown.attack, L = shown.seats[left] || {}, R = shown.seats[right] || {};
        var out = { left: known(L.total) ? L.total : null, right: known(R.total) ? R.total : null, leftIs: "total", rightIs: "total", push: 0, gap: 0, ahead: null, behind: null };
        if (!a) return out;
        if (a.kind === "strike") {
            if (a.attacker === left) { out.right = known(a.need) ? a.need : null; out.rightIs = "defense"; }
            else { out.left = known(a.need) ? a.need : null; out.leftIs = "defense"; }
        }
        if (out.left === null || out.right === null) return out;
        var by = out.left - out.right;
        out.gap = Math.abs(by);
        if (by === 0 && a.kind !== "strike") return out;
        out.ahead = by > 0 ? left : by < 0 ? right : a.defender;
        out.behind = out.ahead === left ? right : left;
        out.push = (out.ahead === left ? 1 : -1) * clamp(0.22 + 0.78 * Math.pow(out.gap / 12, 0.75), 0, 1);
        return out;
    }

    /** A name for tight places: "Mara Jade, The Emperor's Hand" is Mara Jade. */
    function shortName(d) { return String((d && d.name) || "").split(",")[0]; }

    var CALLED = { luke: "Luke", ben: "Ben", quigon: "Qui-Gon", mace: "Mace", vader: "Vader", maul: "Maul", emperor: "The Emperor", mara: "Mara" };
    /** Shorter still, and "You" for yourself. */
    function called(d) { return d && d.you ? "You" : (d && CALLED[d.duelistId]) || shortName(d); }

    /** The words under the crossing: what kind of fight it is, and who is ahead and who must answer. */
    function verdict(shown, view) {
        var a = shown.attack, L = view.duelists[0], R = view.duelists[1] || {}, out = { title: "", line: "", seat: null };
        if (!a) return out;
        var who = function (seat) { return seat === L.seat ? L : R; }, name = function (seat) { return called(who(seat)); }, s = function (seat) { return who(seat).you ? "" : "s"; }, st = standing(shown, L.seat, R.seat);
        out.title = a.kind === "strike" ? name(a.attacker) + " strike" + s(a.attacker) : KIND_NAME[a.kind] || "";
        if (shown.ended) {
            var how = shown.ended.type;
            out.line = how === "score" ? name(shown.ended.seat) + " win" + s(shown.ended.seat) + " the round" : how === "miss" ? "Miss" : how === "tie" ? "A tie: nobody scores" : how === "saved" ? "Nobody scores" : "Attack canceled";
            out.seat = how === "score" ? shown.ended.seat : null;
        } else if (st.ahead) {
            out.seat = st.ahead;
            out.line = (a.kind === "strike" ? (st.ahead === a.attacker ? "Hits by " + st.gap : "Needs " + (Math.floor(st.gap) + 1) + " more") : name(st.ahead) + " lead" + s(st.ahead) + " by " + st.gap);
            if (!view.finished) out.must = name(st.behind) + " must answer";
        } else if (st.left !== null && st.right !== null && a.kind !== "strike") out.line = "Level";
        else if (a.kind === "strike") out.line = "Must be more than " + a.need;
        return out;
    }

    /** Whether a duelist has a lightsaber in hand: Lord Vader may have thrown his. */
    function armed(d) { return !!d.lightsaber && known(d.blade); }

    /** The three attacks of the attacker, each with its option or with the reason why there is none this time. */
    function attackChoices(view, decision) {
        var me = view.duelists[0], them = view.duelists[1] || {}, last = null;
        (view.events || []).forEach(function (e) {
            if (e.type === "round") last = null; // every round starts afresh
            else if (e.type === "attack" && e.seat === me.seat) last = e.kind;
        });
        var best = function (d) { return d.ability > d.power ? { label: "ability", value: d.ability } : { label: "power", value: d.power }; };
        return KINDS.map(function (kind) {
            var o = ((decision && decision.options) || []).filter(function (x) { return x.action === kind; })[0] || null;
            var why = null;
            if (!o) why = kind === last ? "You used this last time" : kind === "duel" && (me.force || 0) < 1 ? "Needs 1 Force" :
                kind === "strike" && !armed(me) ? "You have no lightsaber" : "Not possible now";
            return { kind: kind, option: o, why: why, label: kind === "strike" && me.duelistId === "emperor" ? "Force lightning" : (o && o.label) || KIND_NAME[kind], cost: (o && o.cost) || (kind === "duel" ? "Use 1 Force" : null),
                defense: them.defense, mine: best(me), theirs: best(them) };
        });
    }

    /**
     * Where each option of a question goes: on the hand card it uses, on the big button, on the quiet one, on a tray of
     * cards to choose from, or on a button of its own. Nothing is ever dropped.
     */
    function places(decision, hand) {
        var out = { attack: [], hand: {}, main: null, done: null, pick: [], buttons: [], count: 0 }, inHand = {}, ask = decision && decision.ask;
        (hand || []).forEach(function (c) { inHand[c.cardId] = true; });
        ((decision && decision.options) || []).forEach(function (o) {
            out.count++;
            var id = o.card && o.card.cardId;
            if (o.kind === "attack" && KINDS.indexOf(o.action) >= 0 && !out.attack.some(function (x) { return x.action === o.action; })) out.attack.push(o);
            else if (o.kind === "draw" && o.action !== "useBoth" && !out.main) out.main = o;
            else if (!(o.kind === "keep" && o.cost) && (o.kind === "yield" || o.kind === "pass" || o.kind === "keep") && !o.card && !out.done) out.done = o;
            else if (o.card && inHand[id] && ask !== "pick" && o.kind !== "pick") (out.hand[id] = out.hand[id] || []).push(o);
            else if (o.card && (ask === "pick" || o.kind === "pick")) out.pick.push(o);
            else out.buttons.push(o);
        });
        return out;
    }

    /** A question without the page's options (any other question the game may ask): plain buttons from its results. */
    function withOptions(decision) {
        if (!decision || decision.ask === "bet" || (decision.options && decision.options.length)) return decision;
        var results = decision.results || (decision.params && decision.params.results) || [];
        decision.options = results.map(function (text, i) { return { index: i, kind: "other", label: String(text) }; });
        return decision;
    }

    /** The card a "cancel it?" question is about: the newest one played by somebody else. */
    function askedAbout(view) {
        var me = view.duelists[0].seat, found = null;
        (view.events || []).forEach(function (e) {
            if ((e.type === "play" || e.type === "answer") && e.seat !== me && e.card) found = e.card;
        });
        return found;
    }

    // ---- the bet
    /** The bet to start with: the last one, inside what is allowed now; 10 the first time. */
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

    /** One duelist's match in numbers, for the finish: rounds won and how, highest total. */
    function summary(view, seat) {
        var out = { rounds: 0, how: [], best: null, played: 0 }, kind = null;
        (view.events || []).forEach(function (e) {
            if (e.type === "attack") kind = e.kind;
            if (e.type === "score" && e.seat === seat) out.how.push(KIND_NAME[kind] || "Round");
            if ((e.type === "play" || e.type === "answer") && e.seat === seat) out.played++;
            if (e.totals && known(e.totals[seat])) out.best = Math.max(out.best || 0, e.totals[seat]);
        });
        (view.duelists || []).forEach(function (d) { if (d.seat === seat) out.rounds = d.rounds || 0; });
        return out;
    }

    /** What drifts through the air of a site, from its name. */
    function airOf(title) {
        var t = String(title || "").toLowerCase();
        if (/carbon|core tunnel|incinerat|furnace|reactor|gantry|engine|mustafar|lava|vent|platform/.test(t)) return "steam";
        if (/dagobah|swamp|yoda|cave|forest|endor|jungle|yavin|marsh|swale/.test(t)) return "mist";
        if (/hoth|ice|snow|echo/.test(t)) return "snow";
        if (/tatooine|desert|canyon|wastes|dune|jundland|arena/.test(t)) return "dust";
        if (/throne|generator|theed|death star|emperor/.test(t)) return "embers";
        return "dust";
    }

    /** Milliseconds a group takes at normal pace. Everything has an end, also what nobody knows. */
    var TIME = { bet: 700, initiative: 2400, round: 1500, exchange: 350, combatCard: 600, attack: 1150, answer: 1700, canceledAttack: 1000, draw: 2300,
        blocked: 900, base: 700, play: 1600, sense: 1500, cancel: 1000, added: 1100, removed: 950, redraw: 1200, bonus: 750, ability: 1400, tookCard: 800,
        yield: 450, miss: 1250, tie: 1500, saved: 1300, score: 2000, note: 900, bonusCard: 1500, say: 0, finish: 1700 };
    function time(kind, fast) {
        var ms = TIME.hasOwnProperty(kind) ? TIME[kind] : 300;
        return Math.round(ms * (fast ? 0.55 : 1));
    }

    var api = { KIND_NAME: KIND_NAME, pending: pending, newestId: newestId, beats: beats, firstBeats: firstBeats, shownFrom: shownFrom, shownAtStart: shownAtStart,
        apply: apply, cardsOf: cardsOf, standing: standing, attackChoices: attackChoices, places: places, withOptions: withOptions, askedAbout: askedAbout, verdict: verdict, called: called, armed: armed, shortName: shortName,
        startBet: startBet, validBet: validBet, quickBets: quickBets, wins: wins, summary: summary, airOf: airOf, time: time };
    if (typeof module !== "undefined" && module.exports)
        module.exports = api;
    return api;
})();
