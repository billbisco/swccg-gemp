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
            else if (last && last.kind === "press") { // the Force used, and the destiny it draws
                joins = last.events.length === 1 && (e.type === "added" || e.type === "bonus" || e.type === "feint");
                if (joins && e.type === "feint") last.kind = "feint";
            } else if (last && last.kind === "feint") // and the destiny a feint cancels
                joins = last.events[last.events.length - 1].type === "feint" && e.type === "removed";
            else if (last && (last.kind === "combatCard" || last.kind === "activate"))
                joins = e.type === last.kind && !seatIn(last, e);
            else if (last && e.type === "look" && (last.kind === "look" || last.kind === "lookAway")) {
                joins = true;
                if (cardsOf(e).length) last.kind = "look"; // your own cards, whoever looked first
            } else if (last && last.kind === "recirculate")
                joins = e.type === "recirculate";
            if (joins)
                last.events.push(e);
            else
                out.push(last = { kind: e.type === "answer" && !e.card ? "note" : e.type === "bonus" && e.card ? "bonusCard" : e.type === "attack" && e.riposte ? "riposte" : (e.type === "look" || e.type === "peek") && !cardsOf(e).length ? "lookAway" : e.type, events: [e] });
        });
        return out;
    }

    var OPENING = { bet: 1, initiative: 1, round: 1, exchange: 1, combatCard: 1, tookCard: 1, scheme: 1, activate: 1, stacked: 1, recirculate: 1, look: 1, say: 1 };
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

    // ---- the Reserve Deck, as far as it is known
    /** The cards of a pile, top first: {blueprintId, printed...} or null for one that is not known. */
    function pile(list) {
        return (list || []).map(function (c) { return !c ? null : c.card !== undefined ? c.card : c; });
    }
    function deckOf(d) {
        if (!d.deck) return null;
        return { reserve: pile(d.deck.reserve), force: pile(d.deck.force), unseen: d.deck.unseen ? d.deck.unseen.slice() : null, average: known(d.deck.average) ? d.deck.average : null };
    }
    function destinyOf(card) { return card ? (known(card.printed) ? card.printed : known(card.value) ? card.value : 0) : null; }

    /** Whether a card in hand has no text here: only its destiny number counts. */
    function isPlain(card) { return !!card && (known(card.plain) ? !!card.plain : !card.short); }

    // A low destiny drawn as the extra one is a feint: it is not added, but cancels the highest destiny of the other
    // duelist, or lowers the defense value they have against a strike
    var FEINT = 2, FEINT_NEED = 4, SENSE = 3;
    function isLow(n) { return known(n) && n <= FEINT; }
    /** What the extra destiny does in this fight when this number is on the card: {by, feint: null | {cancels, card} | {need}}. */
    function extraDoes(view, printed, plus) {
        var a = view.attack || {}, me = view.duelists[0], them = view.duelists[1] || {}, top = null;
        var plain = { by: Math.max(0, printed + (plus || 0)), feint: null };
        if (!isLow(printed)) return plain;
        if (a.kind === "strike" && a.attacker === me.seat) return { by: FEINT_NEED, feint: { need: FEINT_NEED } };
        // when the lower total wins, the number to be rid of is your own
        ((a.lowerWins ? me : them).destinies || []).forEach(function (d) { if (!d.canceled && (!top || d.value > top.value)) top = d; });
        return !top || top.value <= 0 || printed > top.value ? plain : { by: top.value, feint: { cancels: top.value, card: top } };
    }

    /** The next two destinies when n cards are activated first: numbers, or null for unknown ones. */
    function nextDestinies(deck, n) {
        return [n, n + 1].map(function (i) { return deck && i < deck.reserve.length ? destinyOf(deck.reserve[i]) : null; });
    }

    /** How many of the cards never seen would do, for a destiny of at least "need" or for a test of the number: {good, of}, or null when all are known. */
    function odds(deck, need) {
        var good = 0, of = 0;
        ((deck && deck.unseen) || []).forEach(function (u) {
            of += u.count;
            if (typeof need === "function" ? need(u.destiny) : u.destiny >= need) good += u.count;
        });
        return of ? { good: good, of: of } : null;
    }

    /** The unseen destiny numbers as bars from 0 to 7 (all above 7 in the last one): [{destiny, count, share}]. */
    function bars(deck) {
        var out = [], most = 1;
        for (var n = 0; n <= 7; n++) out.push({ destiny: n, count: 0 });
        ((deck && deck.unseen) || []).forEach(function (u) { out[clamp(Math.round(u.destiny), 0, 7)].count += u.count; });
        out.forEach(function (b) { most = Math.max(most, b.count); });
        out.forEach(function (b) { b.share = b.count / most; });
        return out;
    }

    /** Which cards of the strip a question is about: {from, count, label}, or null. */
    function bracket(decision, chosen) {
        var ask = decision && decision.ask;
        if (ask === "activate") return { from: chosen || 0, count: 2, press: true, label: "2 draws, then 1 more" };
        if (ask === "attack") return { from: 0, count: 2, press: true, label: "2 draws, then 1 more" };
        if (ask === "draws") return { from: 0, count: 2, label: "Your next destinies" };
        var press = ((decision && decision.options) || []).filter(function (o) { return o.kind === "press"; })[0];
        if (press) return { from: 0, count: 1, label: "1 more destiny draws this" };
        return null;
    }

    // Cards that leave the top of a Reserve Deck with an event: [seat, how many]
    function taken(shown, e) {
        var a = shown.attack;
        if (e.type === "activate") return [e.seat, e.amount || 0];
        if (e.type === "draw") return [e.seat, (e.cards || []).filter(function (c) { return c.source !== "combat"; }).length];
        if (e.type === "added" || e.type === "sense" || e.type === "feint") return [e.seat, 1];
        if (e.type === "under") return [e.seat, e.amount || e.count || 1];
        if (e.type === "rattle") return [e.target, 1];
        if (e.type === "redraw") return [e.seat, (e.cards || []).length || 1];
        // a parry, or a card that subtracts a destiny, is drawn by the other one
        if (e.type === "bonus" && e.card && a && a.attacker === e.seat) return [a.defender, 1];
        return null;
    }

    /** Keeps who has drawn the one extra destiny of this fight; new destinies (a strike again) bring it back. */
    function pressedBy(pressed, e) {
        if (e.type === "attack" || e.type === "exchange" || e.type === "round") Object.keys(pressed).forEach(function (seat) { pressed[seat] = false; });
        else if (e.type === "draw") pressed[e.seat] = false;
        else if (e.type === "press") pressed[e.seat] = true;
    }

    /** What is on screen, copied from a view: the attack, the round and the site, and for each seat its own things. */
    function shownFrom(view) {
        var shown = { attack: view.attack || null, round: view.round || 1, exchange: view.exchange || 0, site: siteOf(view, view.round || 1), ended: null, seats: {} };
        (view.events || []).forEach(function (e) {
            if (ENDS[e.type]) shown.ended = { type: e.type, seat: e.seat };
            else if (STARTS[e.type]) shown.ended = null;
        });
        var pressed = {};
        (view.events || []).forEach(function (e) { pressedBy(pressed, e); });
        (view.duelists || []).forEach(function (d) {
            shown.seats[d.seat] = {
                pressed: !!pressed[d.seat], total: known(d.total) ? d.total : null, force: d.force || 0, rounds: d.rounds || 0, handCount: d.handCount || 0,
                combatCards: d.combatCards || 0, destinies: (d.destinies || []).slice(), extras: (d.extras || []).slice(), deck: deckOf(d)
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
            // nothing is known before the look at the first cards, and the first draw is still to come
            if (s.deck) s.deck.reserve = s.deck.reserve.concat((view.events || []).some(function (e) { return e.type === "initiative"; }) ? [null] : []).map(function () { return null; });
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

    /** A Reserve Deck after a card was put on top: one from hand, or one of the top cards its owner looked at. */
    function putOnTop(reserve, e) {
        var card = cardsOf(e)[0] || null;
        if (e.type === "onTop") return [card].concat(reserve);
        if (cardsOf(e).length > 1) return cardsOf(e).concat(reserve.slice(cardsOf(e).length)); // all it looked at, in their new order
        var n = Math.min(e.count || 1, reserve.length), at = card ? reserve.findIndex(function (c) { return c && c.cardId === card.cardId; }) : -1;
        if (at >= 0) return [card].concat(reserve.slice(0, at), reserve.slice(at + 1));
        return reserve.map(function (c, i) { return i ? (i < n ? null : c) : card; });
    }

    /** What is on screen after one event. The view that came with the event corrects anything this cannot know. */
    function apply(shown, e, view) {
        var seats = shown.seats, own = seats[e.seat], ids = cardsOf(e).map(function (c) { return c.cardId; });
        if (e.type === "initiative")
            Object.keys(seats).forEach(function (seat) { var d = seats[seat].deck; if (d) seats[seat].deck = Object.assign({}, d, { reserve: d.reserve.slice(1) }); });
        if (e.type === "look" && own && own.deck && cardsOf(e).length)
            own.deck = Object.assign({}, own.deck, { reserve: cardsOf(e).concat(own.deck.reserve.slice(cardsOf(e).length)) });
        if (e.type === "peek" && seats[e.target] && seats[e.target].deck && cardsOf(e).length)
            seats[e.target].deck = Object.assign({}, seats[e.target].deck, { reserve: cardsOf(e).concat(seats[e.target].deck.reserve.slice(cardsOf(e).length)) });
        if ((e.type === "arranged" || e.type === "onTop") && own && own.deck) own.deck = Object.assign({}, own.deck, { reserve: putOnTop(own.deck.reserve, e) });
        var off = taken(shown, e), from = off && seats[off[0]];
        if (from && from.deck) from.deck = Object.assign({}, from.deck, { reserve: from.deck.reserve.slice(off[1]) });
        var pressed = {};
        Object.keys(seats).forEach(function (seat) { pressed[seat] = seats[seat].pressed; });
        pressedBy(pressed, e);
        Object.keys(seats).forEach(function (seat) { seats[seat].pressed = !!pressed[seat]; });
        if (ENDS[e.type]) shown.ended = { type: e.type, seat: e.seat };
        else if (STARTS[e.type]) shown.ended = null;
        if (e.type === "round" || e.type === "exchange" || e.type === "attack") {
            clearFight(shown);
            if (known(e.round)) shown.round = e.round;
            if (known(e.exchange)) shown.exchange = e.exchange;
            if (e.type === "round" && view) shown.site = siteOf(view, shown.round);
            if (e.type === "attack") shown.attack = { kind: e.kind, attacker: e.seat, defender: e.target, need: e.need, riposte: !!e.riposte, lowerWins: !!e.lowerWins };
        } else if (e.type === "lowerWins") {
            if (shown.attack) shown.attack = Object.assign({}, shown.attack, { lowerWins: true });
        } else if (e.type === "feint") {
            var a = shown.attack; // in a strike the defense value is less
            if (a && a.kind === "strike" && a.attacker === e.seat) shown.attack = Object.assign({}, a, { need: known(e.need) ? e.need : (a.need || 0) - (e.value || FEINT_NEED) });
        } else if (e.type === "draw" && own) {
            var drawn = (e.cards || []).filter(function (c) { return c.source !== "left"; }); // the third of three is not used
            var fresh = drawn.filter(function (c) { return !own.destinies.some(function (d) { return d.cardId === c.cardId; }); });
            if (fresh.length && fresh.length === drawn.length && own.destinies.length) { // a second strike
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
        else if ((e.type === "stacked" || e.type === "onTop" || ((e.type === "play" || e.type === "answer") && e.card)) && own)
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
        if (a.lowerWins) by = -by;
        out.ahead = by > 0 ? left : by < 0 ? right : a.defender;
        out.behind = out.ahead === left ? right : left;
        out.push = (out.ahead === left ? 1 : -1) * clamp(0.22 + 0.78 * Math.pow(out.gap / 12, 0.75), 0, 1);
        return out;
    }

    /** A name for tight places: "Mara Jade, The Emperor's Hand" is Mara Jade. */
    function shortName(d) { return String((d && d.name) || "").split(",")[0]; }

    var CALLED = { luke: "Luke", ben: "Ben", quigon: "Qui-Gon", mace: "Mace", vader: "Vader", maul: "Maul", emperor: "The Emperor", mara: "Mara", yoda: "Yoda", sidious: "Sidious" };
    /** Shorter still, and "You" for yourself. */
    function called(d) { return d && d.you ? "You" : (d && CALLED[d.duelistId]) || shortName(d); }

    /** The words under the crossing: what kind of fight it is, and who is ahead and who must answer. */
    function verdict(shown, view) {
        var a = shown.attack, L = view.duelists[0], R = view.duelists[1] || {}, out = { title: "", line: "", seat: null };
        if (!a) return out;
        var who = function (seat) { return seat === L.seat ? L : R; }, name = function (seat) { return called(who(seat)); }, s = function (seat) { return who(seat).you ? "" : "s"; }, st = standing(shown, L.seat, R.seat);
        out.title = a.kind === "strike" ? name(a.attacker) + " strike" + s(a.attacker) + (a.riposte ? " back" : "") : KIND_NAME[a.kind] || "";
        if (a.lowerWins && !shown.ended) out.rule = "The lower total wins";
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

    var BARE_HANDED = { emperor: "lightning", sidious: "lightning", yoda: "force" };
    /** How a duelist fights without a lightsaber: with lightning, or by bending the air with the Force. */
    function powerOf(d) { return BARE_HANDED[d.duelistId] || "force"; }
    function canStrike(d) { return armed(d) || !!BARE_HANDED[d.duelistId]; }

    var CHALLENGE = 2; // what the attacker adds in a duel
    // What tells the three attacks apart, in one line each
    function howItWorks(kind, them) {
        return kind === "strike" ? "A gamble. 2 destiny must beat their defense." + (canStrike(them) ? " Miss, and they strike back." : "") :
            kind === "combat" ? "The only attack where combat cards count. The higher total wins." : "The challenger adds " + CHALLENGE + ", and 1 more destiny costs only 1 Force. The higher total wins.";
    }

    /** The three attacks of the attacker, each with its option or with the reason why there is none this time. */
    function attackChoices(view, decision) {
        var me = view.duelists[0], them = view.duelists[1] || {}, last = null;
        (view.events || []).forEach(function (e) {
            if (e.type === "round") last = null; // every round starts afresh
            else if (e.type === "attack" && e.seat === me.seat && !e.riposte) last = e.kind;
        });
        var best = function (d) { return Math.max(d.ability || 0, d.power || 0); };
        return KINDS.map(function (kind) {
            var o = ((decision && decision.options) || []).filter(function (x) { return x.action === kind; })[0] || null;
            var why = null;
            if (!o) why = kind === last ? "You used this last time" : kind === "strike" && !canStrike(me) ? "You have no lightsaber" :
                kind !== "combat" && (me.force || 0) < 1 ? "Needs 1 Force" : "Not possible now";
            // the engine's own sum has every bonus in it
            var sums = kind === "duel" && /add (\d+), they add (\d+)/.exec((o && o.detail) || "");
            return { kind: kind, option: o, why: why, how: howItWorks(kind, them), label: kind === "strike" && powerOf(me) === "lightning" && !armed(me) ? "Force lightning" : (o && o.label) || KIND_NAME[kind], cost: (o && o.cost) || (kind !== "combat" ? "Use 1 Force" : null),
                defense: them.defense, mine: sums ? Number(sums[1]) : best(me) + CHALLENGE, theirs: sums ? Number(sums[2]) : best(them) };
        });
    }

    /**
     * Where each option of a question goes: on the hand card it uses, on the big button, on the quiet one, on a tray of
     * cards to choose from, or on a button of its own. Nothing is ever dropped.
     */
    function places(decision, hand) {
        var out = { attack: [], activate: [], hand: {}, main: null, done: null, pick: [], buttons: [], count: 0 }, inHand = {}, ask = decision && decision.ask;
        (hand || []).forEach(function (c) { inHand[c.cardId] = true; });
        ((decision && decision.options) || []).forEach(function (o) {
            out.count++;
            var id = o.card && o.card.cardId;
            if (o.kind === "attack" && KINDS.indexOf(o.action) >= 0 && !out.attack.some(function (x) { return x.action === o.action; })) out.attack.push(o);
            else if (o.kind === "activate") out.activate.push(o);
            else if ((o.kind === "press" || (o.kind === "draw" && o.action !== "useBoth")) && !out.main) out.main = o;
            else if (!(o.kind === "keep" && o.cost) && (o.kind === "yield" || o.kind === "pass" || o.kind === "keep") && !o.card && !out.done) out.done = o;
            else if (o.card && inHand[id] && ask !== "pick" && o.kind !== "pick") (out.hand[id] = out.hand[id] || []).push(o);
            else if (o.card && (ask === "pick" || ask === "scheme" || o.kind === "pick")) out.pick.push(o);
            else out.buttons.push(o);
        });
        return out;
    }

    // ---- pressing: whoever is behind draws 1 more destiny, once a fight
    /** What the extra destiny costs. */
    function pressPrice(kind) { return kind === "duel" ? 1 : 2; }

    /**
     * A question with the extra destiny in it, in numbers: what it costs, what is still missing and what the next
     * card would do. Null when nobody can draw one.
     */
    function pressInfo(view, decision) {
        var o = ((decision && decision.options) || []).filter(function (x) { return x.kind === "press"; })[0];
        if (!o) return null;
        var me = view.duelists[0], a = view.attack || {}, st = standing(shownFrom(view), me.seat, (view.duelists[1] || {}).seat);
        var cost = Number((/\d+/.exec(o.cost || "") || [pressPrice(a.kind)])[0]);
        var parry = a.kind === "strike" && a.attacker !== me.seat, gap = Math.ceil(st.gap);
        var need = !st.ahead ? "Level" : a.kind !== "strike" ? (a.lowerWins ? "Too high by " : "Behind by ") + st.gap : parry ? "It hits by " + st.gap : "Short by " + (Math.floor(st.gap) + 1);
        var enough = !st.ahead ? 1 : parry ? gap : a.kind === "strike" ? Math.floor(st.gap) + 1 : gap + 1;
        // what is added to each destiny now shows on the ones that are there; the Emperor's extra destiny counts 1 more
        var there = (me.destinies || []).filter(function (d) { return !d.canceled && d.value > 0 && known(d.printed); })[0];
        var plus = (there && !parry && !a.lowerWins ? there.value - there.printed : 0) + (me.duelistId === "emperor" ? 1 : 0);
        // what the next card would do, as far as it is known
        var deck = deckOf(me), printed = deck && deck.reserve.length ? destinyOf(deck.reserve[0]) : null, does = known(printed) ? extraDoes(view, printed, plus) : null, told = me.pressOutcome;
        if (does && told) does = { by: told.value, feint: !told.feint ? null : does.feint || (a.kind === "strike" && !parry ? { need: told.value } : { cancels: told.value }) }; // the game's own sum
        var helps = function (n) { return extraDoes(view, n, plus).by >= enough; };
        return { option: o, cost: cost, parry: parry, need: need, enough: enough, printed: printed, next: does ? (does.feint ? printed : does.by) : null, nextCard: does ? deck.reserve[0] : null, feint: does ? does.feint : null,
            lowToo: helps(1), numberToo: enough - plus <= 7, lowest: Math.max(0, enough - plus), does: !!does && does.by >= enough, odds: does ? null : odds(deck, helps), lowerWins: !!a.lowerWins };
    }
    /** What the extra destiny would do, in words: known beforehand, or what is needed. */
    function pressWords(press, tips) {
        if (tips && press.next !== null) {
            var f = press.feint;
            if (f) return "Your next card is " + aNumber(press.printed) + ": a feint, " + (f.need ? "their defense is " + f.need + " less" : "it cancels " + (press.lowerWins ? "your own " : "their ") + f.cancels) + (press.does ? ". That does it." : ". You need " + press.enough + ".");
            if (press.lowerWins) return "Your next card is " + aNumber(press.printed) + ": " + press.next + " off your total" + (press.does ? ". That does it." : ". You need " + press.enough + ".");
            return (press.next === press.printed ? "Your next card is " + aNumber(press.next) : "Your next card counts " + press.next) + (press.does ? ": that does it." : ", you need " + press.enough + ".");
        }
        var words = press.numberToo ? "You need a " + press.lowest + " or more" + (press.lowToo && press.lowest > FEINT ? ", or a feint (1 or 2)" : "") : press.lowToo ? "Only a feint (1 or 2) can do it" : "One destiny is not enough";
        if (press.lowerWins) words = "It comes off your total. " + words;
        return words.replace("a 8", "an 8") + (tips && press.odds ? ": " + press.odds.good + " of " + press.odds.of + " unseen." : ".");
    }
    /** Why a clash question has no extra destiny in it: a word for the player, or null. */
    function whyNoPress(view, decision) {
        if (!decision || decision.ask !== "clash" || pressInfo(view, decision)) return null;
        var me = view.duelists[0], price = pressPrice((view.attack || {}).kind);
        return (shownFrom(view).seats[me.seat] || {}).pressed ? "You have drawn your 1 more destiny." : (me.force || 0) < price ? "1 more destiny needs " + price + " Force." : null;
    }
    /** How heated an exchange is: the extra destinies of both so far. */
    function heat(view, upTo) {
        var n = 0;
        (view.events || []).forEach(function (e) {
            if (known(upTo) && e.id > upTo) return;
            if (e.type === "exchange" || e.type === "round") n = 0;
            else if (e.type === "press") n++;
        });
        return n;
    }

    // ---- tracking in words: one short tip for the question that is asked
    var HIGH = 5, LOW = 3;
    function aNumber(n) { return (n === 8 || n === 11 || n === 18 ? "an " : "a ") + n; }
    function down(i) { return i === 0 ? "on top" : i + (i === 1 ? " card down" : " cards down"); }
    function activate(n) { return n ? "Activate " + n : "Activate none"; }

    /** The best line-up for two destinies, and an extra one after them (where a 1 or 2 is a feint), among the amounts of Force that may be activated. */
    function lineUp(deck, amounts) {
        var all = deck.reserve.map(destinyOf), many = 0, sum = 0, best = null, i;
        (deck.unseen || []).forEach(function (u) { many += u.count; sum += u.count * u.destiny; });
        var guess = many ? sum / many : 4;
        amounts.forEach(function (n) {
            if (n >= all.length) return;
            var worth = [all[n], all[n + 1]].reduce(function (t, x) { return t + (known(x) ? x : guess - 0.75); }, 0);
            // the extra destiny is not always drawn; low it cancels their best, which is often a 5
            var third = known(all[n + 2]) ? (isLow(all[n + 2]) ? 5 : all[n + 2]) : guess - 0.75;
            worth += third * 0.4;
            if (!best || worth >= best.worth) best = { n: n, worth: worth }; // as good, and more Force; what is known counts more than a hope
        });
        if (!best) return null;
        var n = best.n, a = all[n], b = known(all[n + 1]) ? all[n + 1] : null, c = known(all[n + 2]) && isLow(all[n + 2]) ? all[n + 2] : null, most = Math.max.apply(null, amounts);
        if (a !== null && b !== null && Math.max(a, b) > LOW) return activate(n) + ": your next destinies are " + aNumber(a) + " and " + aNumber(b) + (c !== null ? ", then " + aNumber(c) + " for a feint." : ".");
        if (a !== null && a >= HIGH) return "Your " + a + " is " + down(n) + ". " + activate(n) + " and it is your next destiny.";
        if (b !== null && b >= HIGH) return "Your " + b + " is " + down(n + 1) + ". " + activate(n) + " and it is your second destiny.";
        for (i = 0; i < Math.min(2, most); i++)
            if (all[i] !== null && all[i] <= LOW) return "Your " + all[i] + " is " + down(i) + ". Activate " + (i + 1) + " and it becomes Force, not destiny.";
        for (i = most + 2; i < Math.min(all.length, most + 7); i++)
            if (all[i] !== null && all[i] >= HIGH) return "Your " + all[i] + " is " + down(i) + ", out of reach this time.";
        return null;
    }

    /** Before the first attack of a match, and when nothing useful is known: what Force is for, or what the odds are. */
    function forceTip(view, deck) {
        var me = view.duelists[0], begun = (view.events || []).some(function (e) { return e.type === "attack"; }), chance = odds(deck, HIGH);
        if (!begun) return "Force pays for a strike or duel (1) and for 1 more destiny (2). It comes off the top of your deck.";
        if ((me.force || 0) < 3) return "You have " + (me.force || "no") + " Force. A strike or duel uses 1, 1 more destiny 2.";
        return deck.reserve[0] === null && chance ? "Your next card is not seen yet: " + chance.good + " of " + chance.of + " unseen cards are a " + HIGH + " or more." : null;
    }

    function tip(view, decision) {
        var me = view.duelists[0], deck = deckOf(me), ask = decision && decision.ask, options = (decision && decision.options) || [];
        if (!deck || !deck.reserve.length) return null;
        if (ask === "combatCard")
            return (view.events || []).some(function (e) { return e.type === "attack" || (e.type === "combatCard" && e.seat === me.seat); }) ? null :
                "It lies face down until lightsaber combat. There it is a destiny you can count on.";
        if (ask === "activate") {
            var amounts = options.filter(function (o) { return o.kind === "activate"; }).map(function (o) { return Number((/\d+$/.exec(o.action) || [0])[0]); });
            var best = amounts.length ? lineUp(deck, amounts) : null;
            if (!best) return amounts.length ? forceTip(view, deck) : null;
            return best + ((view.events || []).some(function (e) { return e.type === "attack"; }) || /feint/.test(best) ? "" : " Force pays for a strike, a duel and 1 more destiny.");
        }
        if (ask === "pick" && options.some(function (o) { return o.action === "top"; }))
            return "The top card is Force if you activate, else your first destiny. A 1 or 2 is best third: a feint.";
        var next = nextDestinies(deck, 0), a = next[0], b = next[1], c = deck.reserve.length > 2 ? destinyOf(deck.reserve[2]) : null;
        if (ask === "answer" && a !== null && (view.attack || {}).kind === "strike") // the defender draws only the extra one
            return "Your next card is " + aNumber(a) + (isLow(a) ? ": drawn against the strike, a feint." : ", if you draw against the strike.");
        if (ask === "answer") ask = "draws";
        if (a === null) return null;
        if (ask === "attack" || ask === "draws") {
            if (b === null) return "Your next destiny is " + aNumber(a) + ". You have not seen the one after it.";
            var after = isLow(c) ? " After them " + aNumber(c) + ": a feint." : "", words = "Your next destinies are " + aNumber(a) + " and " + aNumber(b), foe = view.duelists[1] || {};
            if (!options.some(function (o) { return o.action === "strike"; }) || !known(foe.defense)) return words + "." + after;
            var plus = me.duelistId === "vader" ? 2 : 0;
            return words + ": " + (a + b + plus) + (plus ? " with your bonus," : "") + " against their defense of " + foe.defense + "." + after;
        }
        if (ask === "clash") return options.some(function (o) { return o.card || o.kind === "press"; }) ? "Your next destiny is " + aNumber(a) + "." : null;
        if (ask === "cancel" && options.some(function (o) { return o.action === "sense"; }))
return "Your next destiny is " + aNumber(a) + (a <= senseDestiny(options) ? ": Sense works." : ", more than " + senseDestiny(options) + ": Sense fails.");
        return null;
    }
    /** The highest destiny Sense works with, as its own text says it. */
    function senseDestiny(options) {
        var found = SENSE;
        options.forEach(function (o) { var n = o.action === "sense" && /(\d+) or less/.exec([o.detail, o.label, (o.card || {}).short].join(" ")); if (n) found = Number(n[1]); });
        return found;
    }
    /** Where a card comes back that its owner has just returned to the Used Pile; the view is the one after it. */
    function comesBack(view, e) {
        var card = cardsOf(e)[0], deck = deckOf(view.duelists[0]), n = card ? destinyOf(card) : null;
        if (!card || !deck || e.seat !== view.duelists[0].seat) return null;
        return "Your " + n + " comes back under your Reserve Deck, about " + down(Math.max(1, deck.reserve.length)) + ".";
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
        var out = { rounds: 0, how: [], best: null, played: 0, presses: 0, feints: 0 }, kind = null;
        (view.events || []).forEach(function (e) {
            if (e.type === "attack") kind = e.kind;
            if (e.type === "score" && e.seat === seat) out.how.push(KIND_NAME[kind] || "Round");
            if ((e.type === "play" || e.type === "answer") && e.seat === seat) out.played++;
            if (e.type === "press" && e.seat === seat) out.presses++;
            if (e.type === "feint" && e.seat === seat) out.feints++;
            if (e.totals && known(e.totals[seat])) out.best = Math.max(out.best || 0, e.totals[seat]);
        });
        (view.duelists || []).forEach(function (d) { if (d.seat === seat) out.rounds = d.rounds || 0; });
        return out;
    }

    /** Two duelists of nearly the same colour could not be told apart. */
    function alike(a, b) {
        return [1, 3, 5].reduce(function (sum, i) { return sum + Math.abs(parseInt(a.substr(i, 2), 16) - parseInt(b.substr(i, 2), 16)); }, 0) < 150;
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
        yield: 450, press: 1800, feint: 3100, lowerWins: 1900, arranged: 700, onTop: 700, under: 800, rattle: 1700, peek: 2600, paid: 700, riposte: 1300, scheme: 1100, activate: 650, stacked: 350, recirculate: 450, look: 2800, lookAway: 700, miss: 1250, tie: 1500, saved: 1300, score: 2000, note: 900, bonusCard: 1500, say: 0, finish: 1700 };
    function time(kind, fast) {
        var ms = TIME.hasOwnProperty(kind) ? TIME[kind] : 300;
        return Math.round(ms * (fast ? 0.55 : 1));
    }

    var api = { KIND_NAME: KIND_NAME, pending: pending, newestId: newestId, beats: beats, firstBeats: firstBeats, shownFrom: shownFrom, shownAtStart: shownAtStart,
        apply: apply, cardsOf: cardsOf, standing: standing, attackChoices: attackChoices, places: places, withOptions: withOptions, askedAbout: askedAbout, verdict: verdict, called: called, armed: armed, shortName: shortName,
        startBet: startBet, validBet: validBet, quickBets: quickBets, wins: wins, summary: summary, airOf: airOf, powerOf: powerOf, canStrike: canStrike, pressPrice: pressPrice, pressInfo: pressInfo, pressWords: pressWords, isPlain: isPlain, isLow: isLow, whyNoPress: whyNoPress, deckOf: deckOf, destinyOf: destinyOf, nextDestinies: nextDestinies, odds: odds, bars: bars, bracket: bracket, tip: tip, lineUp: lineUp, comesBack: comesBack, heat: heat, alike: alike, time: time };
    if (typeof module !== "undefined" && module.exports)
        module.exports = api;
    return api;
})();
