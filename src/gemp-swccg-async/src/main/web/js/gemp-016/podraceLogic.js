// The rules of what the Podrace page shows: which events are still to be played and in what groups, what the
// numbers on screen are after each one, where on the course the race is, and which card or button each option of a
// question belongs to. No page and no pictures in here, so it runs under node (src/test/js/podraceTableTests.js).
var PodraceLogic = (function () {
    var LAPS = 3;

    function clamp(n, low, high) { return Math.max(low, Math.min(high, n)); }

    /** The events after lastId, oldest first. */
    function pending(events, lastId) {
        return (events || []).filter(function (e) { return e && e.id > lastId; })
            .sort(function (a, b) { return a.id - b.id; });
    }

    function newestId(events) {
        return (events || []).reduce(function (most, e) { return Math.max(most, e.id || 0); }, 0);
    }

    // The two draws of a leg are seen side by side, and what comes with them (paying for a 'damaged' Podracer) goes along
    var RACING = { draw: true, prep: true, raced: true, noDraw: true, damagePaid: true, damageLost: true, pitstop: true, repaired: true };
    var STARTS_RACING = { draw: true, prep: true, noDraw: true, pitstop: true };

    function drawsFor(group, seat) {
        return group.events.some(function (o) { return o.seat === seat && STARTS_RACING[o.type]; });
    }

    /** Events in groups that are played together: [{kind, events}]. An event type nobody knows is a group of its own. */
    function beats(events) {
        var out = [], last = null;
        (events || []).forEach(function (e) {
            var joins = false;
            if (last && e.type === "force" && (last.kind === "leg" || last.kind === "force"))
                joins = true;
            else if (last && last.kind === "race" && RACING[e.type])
                joins = STARTS_RACING[e.type] ? !drawsFor(last, e.seat) : drawsFor(last, e.seat);
            if (joins) {
                last.events.push(e);
                return;
            }
            last = { kind: STARTS_RACING[e.type] ? "race" : e.type, events: [e] };
            out.push(last);
        });
        return out;
    }

    /** Events a page that has just been opened still plays: only the start lights of a race nobody has raced in yet. */
    function firstBeats(view) {
        var events = (view && view.events) || [];
        // The lights wait for the bet
        if (view.decision && view.decision.ask === "bet")
            return [];
        if (events.some(function (e) { return e.type === "bet"; }))
            events = events.filter(function (e) { return e.type !== "grid"; });
        var fresh = !view.finished && events.length > 0 && events.every(function (e) {
            return e.type === "grid" || e.type === "bet" || e.type === "leg" || e.type === "force" || e.type === "pitCard" || e.type === "say";
        });
        return fresh ? beats(pending(events, 0)) : [];
    }

    /** What is on screen for each seat, copied from the racers of a view. */
    function shownFrom(view) {
        var shown = {};
        ((view && view.racers) || []).forEach(function (r) {
            shown[r.seat] = {
                total: r.total || 0, force: r.force || 0, damaged: !!r.damaged, noDraw: !!r.noDraw,
                destinies: (r.destinies || []).slice()
            };
        });
        return shown;
    }

    /** The empty grid: what is on screen before the first event. */
    function shownAtStart(view) {
        var shown = shownFrom(view);
        Object.keys(shown).forEach(function (seat) {
            shown[seat].total = 0;
            shown[seat].destinies = [];
            shown[seat].damaged = shown[seat].noDraw = false;
        });
        return shown;
    }

    function without(cards, card) { return cards.filter(function (c) { return c.cardId !== card.cardId; }); }

    function cardsOf(e) { return e.cards && e.cards.length ? e.cards : (e.card ? [e.card] : []); }

    /** What is on screen after one event. The view that came with the event corrects anything this cannot know. */
    function apply(shown, e) {
        var seat;
        for (seat in e.totals || {})
            if (shown[seat]) shown[seat].total = e.totals[seat];
        for (seat in e.force || {})
            if (shown[seat]) shown[seat].force = e.force[seat];
        var hit = shown[e.target] || shown[e.seat], own = shown[e.seat];
        if ((e.type === "draw" || e.type === "prep") && own) {
            (e.cards || []).forEach(function (card) {
                if (card.kept === false || own.destinies.some(function (d) { return d.cardId === card.cardId; }))
                    return;
                own.destinies.push(card);
            });
        } else if (e.type === "remove" || e.type === "damageLost") {
            var gone = cardsOf(e).map(function (c) { return c.cardId; });
            Object.keys(shown).forEach(function (s) {
                shown[s].destinies = shown[s].destinies.filter(function (d) { return gone.indexOf(d.cardId) < 0; });
            });
        } else if (e.type === "swap" && own && (e.cards || []).length === 2) {
            // cards: the one gained, then the one given; Ben Quadinaros' exchange goes to the other Podracer
            var other = shown[e.target];
            own.destinies = without(own.destinies, e.cards[1]).concat([e.cards[0]]);
            if (other)
                other.destinies = without(other.destinies, e.cards[0]).concat([e.cards[1]]);
        } else if (e.type === "damaged" && hit)
            hit.damaged = true;
        else if ((e.type === "repaired" || e.type === "pitstop") && own)
            (e.type === "repaired" ? hit : own).damaged = false;
        else if (e.type === "jam" && hit)
            hit.noDraw = true;
        else if (e.type === "noDraw" && own)
            own.noDraw = false;
        return shown;
    }

    function progress(total, target) { return clamp((total || 0) / ((target || 24) + 1), 0, 1); }

    function lap(total, target) { return Math.min(LAPS, Math.floor(progress(total, target) * LAPS + 1e-9) + 1); }

    /** Which of the course's sites the race is at: the leader decides, the last one is the finish at the Arena. */
    function sector(totals, target, sectors) {
        var best = Math.max.apply(null, [0].concat(totals));
        return Math.min(sectors - 1, Math.floor(progress(best, target) * sectors + 1e-9));
    }

    /**
     * Where each option of a question goes: on the hand card it uses, on the Podracer (ability), on the big draw
     * button, on the quiet done button, or on a tray of cards to choose from. Nothing is ever dropped: an option that
     * fits nowhere becomes a plain button.
     */
    function places(decision, hand) {
        var out = { hand: {}, draw: null, done: null, ability: [], pick: [], buttons: [], count: 0 };
        var inHand = {};
        (hand || []).forEach(function (c) { inHand[c.cardId] = true; });
        ((decision && decision.options) || []).forEach(function (o) {
            out.count++;
            var id = o.card && o.card.cardId;
            if (o.kind === "draw" && !out.draw)
                out.draw = o;
            else if (o.kind === "done" && !out.done)
                out.done = o;
            else if (o.kind === "ability")
                out.ability.push(o);
            else if ((o.kind === "keep" || o.kind === "pick") && o.card)
                out.pick.push(o);
            else if (o.kind !== "cancel" && o.card && inHand[id])
                (out.hand[id] = out.hand[id] || []).push(o);
            else
                out.buttons.push(o);
        });
        return out;
    }

    /** A question without the page's options (any other question the game may ask): plain buttons from its results. */
    function withOptions(decision) {
        if (!decision || decision.ask === "bet" || (decision.options && decision.options.length))
            return decision;
        var results = decision.results || (decision.params && decision.params.results) || [];
        decision.options = results.map(function (text, i) { return { index: i, kind: "other", label: String(text) }; });
        return decision;
    }

    // On a card in hand there is room for a word or two; the whole label is read out and shown with the big card
    var SHORT = { redraw: "Redraw", repair: "Repair", attempt: "Damage", hit: "Hit Racer", collision: "Collide", peek: "Look at 3", shoot: "Shoot",
        stepBack: "Step back", neck: "Jam them", trade: "Trade", bay: "Exchange", prep: "Race this card" };
    function shortLabel(option) { return SHORT[option.action] || option.label || "Play"; }

    /** One racer's race in numbers, for the finish: total, race destinies and the biggest one. */
    function summary(racer) {
        var best = null;
        (racer.destinies || []).forEach(function (d) { if (!best || d.value > best.value) best = d; });
        return { total: racer.total || 0, count: (racer.destinies || []).length, best: best };
    }

    /**
     * A point of the course seen from above, for t from 0 (start) to 1 (finish): the canyon loop driven three times,
     * each lap a lane further in so the laps can be told apart. x and y run from 0 to 1.
     */
    function trackPoint(t) {
        var turns = clamp(t, 0, 1) * LAPS;
        var a = Math.PI / 2 + turns * Math.PI * 2;
        var lane = 1 - 0.19 * turns;
        var r = 0.42 + 0.03 * Math.sin(2 * a + 0.5) + 0.045 * Math.cos(3 * a - 0.7);
        return { x: 0.5 + 1.08 * r * lane * Math.cos(a), y: 0.5 + 1.05 * r * lane * Math.sin(a) };
    }

    /** Milliseconds a group takes at normal pace. Everything has an end, also what nobody knows. */
    var TIME = { grid: 2300, bet: 2300, leg: 250, force: 0, race: 2100, raced: 500, repaired: 800, play: 1300, ability: 1100,
        cancel: 1000, destiny: 1300, damaged: 1000, jam: 800, remove: 900, swap: 900, peek: 700, lap: 900, pitCard: 700, say: 0, finish: 2800,
        draws: 3000, pit: 1550, late: 950 }; // of a race for up to eight (podraceEight.js)
    function time(kind, fast) {
        var ms = TIME.hasOwnProperty(kind) ? TIME[kind] : 300;
        return Math.round(ms * (fast ? 0.5 : 1));
    }

    var api = { LAPS: LAPS, pending: pending, newestId: newestId, beats: beats, firstBeats: firstBeats, shownFrom: shownFrom,
        shownAtStart: shownAtStart, apply: apply, cardsOf: cardsOf, progress: progress, lap: lap, sector: sector, places: places, withOptions: withOptions, shortLabel: shortLabel,
        summary: summary, trackPoint: trackPoint, time: time };
    if (typeof module !== "undefined" && module.exports)
        module.exports = api;
    return api;
})();
