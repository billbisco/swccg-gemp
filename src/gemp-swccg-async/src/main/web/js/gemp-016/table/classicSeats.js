/**
 * The classic table for games with 3 to 8 players (ticket 1806).
 *
 * The original page has two places: mine below, the opponent's above. With more players this class takes over the upper
 * place and the locations: every other player gets a cell of their own above, and at a location everybody's cards lie
 * apart, mine and my team's below. Hand, my piles, my side of the table, chat and question box stay the original's.
 * With two players no object of this class exists (see begin), so nothing changes there.
 *
 * Battles, attacks, duels, lightsaber combat and sabacc are drawn by ClassicFights (below).
 */
class ClassicSeats {
    static TAG = 15;          // height of the line with number and power over a player's cards at a location
    static HEAD = 22;         // height of a player's line of numbers
    static MIN_CELL = 265;    // narrower than this in one row: two rows
    static ROOMY = 150;       // locations at least this wide all have the same width
    static NARROWEST = 30;    // an empty location is no narrower
    static MIN_PLACE = 46;    // so wide is one player's place at a location at least, if there is room for another row
    static SMALL_CARD = 45;   // a card to choose that is narrower than this enlarges its player's cell
    static PILES = {lost: "TOP_OF_LOST_PILE", reserve: "TOP_OF_RESERVE_DECK", force: "TOP_OF_FORCE_PILE", used: "TOP_OF_USED_PILE",
        destiny: "TOP_OF_UNRESOLVED_DESTINY_DRAW", frozen: "TOP_OF_FROZEN_PILE"};
    // The original's groups for "the opponent", which would hold everybody else's cards in one heap
    static OPPONENT_GROUPS = ["topOfReserveDeckOpponent", "topOfForcePileOpponent", "frozenAssetsOpponent", "topOfUsedPileOpponent",
        "topOfLostPileOpponent", "topOfDrawnDestinyOpponent", "sideOfTableOpponent", "revealedSabaccHandOpponent", "extraActionsGroupOpponent"];
    static OWN_PILES = {topOfReserveDeckPlayer: "reserve", topOfForcePilePlayer: "force", frozenAssetsPlayer: "frozen", topOfUsedPilePlayer: "used",
        topOfLostPilePlayer: "lost", topOfDrawnDestinyPlayer: "destiny"};

    /** Called by the original each time it has built its page: at the start and after every revert. */
    static begin(ui) {
        const many = ui.allPlayerIds.length > 2, before = ui.classicSeats;
        $("body").toggleClass("cs-on", many);
        ui.classicSeats = many ? new ClassicSeats(ui) : null;
        if (many && before && ui.allPlayerIds.indexOf(before.zoomed) >= 0)
            ui.classicSeats.zoomed = before.zoomed;
    }

    constructor(ui) {
        this.ui = ui;
        this.zoomed = null; // the player whose cell the user enlarged
        this.asked = null;  // the player whose cell is enlarged because a card there can be chosen
        this.pass = null;
        this.teams = (ui.playerTeams || "").split(",");
        this.sides = (ui.playerSides || "").split(",");
        this.places = [];
        this.takeOver();
        this.seats = {};
        this.lines = $(".player", ui.gameStateElem).get();
        this.order().forEach((id) => this.seats[id] = this.seat(id));
        this.fights = typeof ClassicFights === "undefined" ? null : new ClassicFights(this);
        if (this.fights)
            this.fights.reset();
    }

    // ---- players

    /** Everybody in turn order, from the player below. */
    order() {
        const ids = this.ui.allPlayerIds, first = Math.max(0, ids.indexOf(this.ui.bottomPlayerId));
        return ids.slice(first).concat(ids.slice(0, first));
    }

    others() { return this.order().slice(1); }
    index(id) { return this.ui.allPlayerIds.indexOf(id); }
    number(id) { return this.index(id) + 1; }
    /** The same number of a color for everybody, as on the new table; css: cs-s0 to cs-s7. */
    color(id) { return Math.max(0, this.index(id)) % 8; }
    team(id) { return this.teams[this.index(id)] || String(this.index(id)); }
    /** Me or a partner of mine. */
    isMine(id) { return id === this.ui.bottomPlayerId || this.team(id) === this.team(this.ui.bottomPlayerId); }
    teamed() { return new Set(this.ui.allPlayerIds.map((id) => this.team(id))).size < this.ui.allPlayerIds.length; }
    teamName(id) { return !this.teamed() ? "" : this.isMine(id) && !this.ui.spectatorMode ? "Your team" : "Team " + (Number(this.team(id)) + 1); }
    deckSide(id) { return this.sides[this.index(id)] === "DARK" ? "dark" : "light"; }
    badge(id) { return "<i class='cs-num cs-s" + this.color(id) + "'>" + this.number(id) + "</i>"; }
    static esc(text) { return $("<div/>").text(text).html().replace(/'/g, "&#39;").replace(/"/g, "&quot;"); }

    /** This player's numbers from the server's last statistics, as the new table reads them. */
    numbers(id) {
        return TableModel.player(this.ui, id, this.index(id), TableModel.seatStats(this.ui));
    }

    power(id, locationIndex) {
        return TableModel.number((TableModel.seatStats(this.ui).power[id] || {})["locationIndex" + locationIndex]);
    }

    // ---- groups of cards

    /** Every card on the page. Read once while a layout runs, since each group asks for it. */
    cards() {
        if (this.pass)
            return this.pass;
        return Array.from($("#main")[0].querySelectorAll(".card")).map((element) => ({elem: $(element), data: $.data(element, "card")})).filter((c) => c.data);
    }

    during(work) {
        const outer = this.pass;
        this.pass = outer || this.cards();
        try { return work(); } finally { this.pass = outer; }
    }

    /**
     * A group for the cards for which belongs(card) is true, in #main. By default cards lie side by side (as beside the
     * table); how.table piles them as at a location, how.pile is one pile, how.box draws the original's frame around it.
     */
    group(belongs, how) {
        const kind = how && how.table ? TableCardGroup : how && how.pile ? CardPileGroup : NormalCardGroup;
        const group = new kind($("#main"), belongs, how != null && how.box === true, undefined, null);
        group.getCardElems = () => this.cards().filter((c) => belongs(c.data, c.elem)).map((c) => c.elem);
        const bounds = group.setBounds;
        group.setBounds = function (x, y, width, height) { bounds.call(this, x, y, Math.max(24, width), Math.max(24, height)); };
        return group;
    }

    /** Whether a card can be put on the screen now: only while this table is the one shown. */
    canShow(card) {
        return card != null && !TableModel.isHidden(card) && !(window.gameViews && window.gameViews.hidesTable());
    }

    static nothing() {
        return {x: 0, y: 0, width: 0, height: 0, setBounds() {}, layoutCards() {}, hide() {}, cardBelongs: () => false, getCardElems: () => []};
    }

    static isSide(zone) { return /^SIDE_OF_TABLE/.test(zone); }

    /** The original's boxes for the opponent go; my own piles count from the seats' statistics instead of "the light side's". */
    takeOver() {
        const ui = this.ui, drop = (name) => { if (ui[name] && ui[name].descDiv) ui[name].descDiv.remove(); };
        ClassicSeats.OPPONENT_GROUPS.forEach((name) => { drop(name); ui[name] = ClassicSeats.nothing(); });
        Object.keys(ClassicSeats.OWN_PILES).forEach((name) => {
            drop(name);
            ui[name] = this.pile(ui.bottomPlayerId, ClassicSeats.OWN_PILES[name]);
        });
        // Two boxes for sabacc totals are not enough; ClassicFights shows them
        ["darkRevealedSabaccHandTotal", "lightRevealedSabaccHandTotal", "darkSabaccHandTotal", "lightSabaccHandTotal"].forEach((name) => {
            if (ui[name]) ui[name].remove();
            ui[name] = $("<div></div>");
        });
        ui.gameStateElem.hide();
    }

    pile(id, name) {
        const zone = ClassicSeats.PILES[name], frozen = name === "frozen";
        const group = this.group((card) => card.zone === zone && card.owner === id && (!frozen || card.bareBlueprint === TableModel.FROZEN_ASSETS), {pile: true, box: !frozen});
        const layout = group.layoutCards;
        group.layoutCards = () => {
            layout.call(group);
            const count = this.numbersOf(id)[TableModel.PILE_COUNTS[name]];
            group.getCardElems().forEach((elem) => {
                if (frozen) elem.show();
                elem.children("div.cardPileCount").addClass("cs-count").text(count == null ? "" : count);
            });
        };
        return group;
    }

    numbersOf(id) { return TableModel.seatStats(this.ui).players[id] || {}; }

    // ---- a player's line of numbers and cell

    seat(id) {
        const index = this.index(id), line = $(this.lines[index]), dark = this.deckSide(id) === "dark";
        const name = ClassicSeats.esc(playerNameText(id)), team = this.teamName(id);
        line.contents().filter(function () { return this.nodeType === 3; }).remove();
        line.prepend(this.badge(id) + "<b class='cs-name' title='" + name + "'>" + name + "</b>" + (team ? "<span class='cs-team'>" + team + "</span><span class='cs-team-short' title='" + team + "'>" + (team === "Your team" ? "Ally" : "T" + team.slice(5)) + "</span>" : "") + "<span class='cs-state'></span>");
        // The icons are the first player's dark and everybody else's light ones; here the deck decides
        [["hand", "Handsize", "Cards in hand"], ["sabaccHand", "SabaccHandsize", "Sabacc hand"], ["outOfPlay", "OutOfPlayPileSize", "Out of play"], ["forceGeneration", "ForceGeneration", "Force generation"],
            ["politicsTotal", "PoliticsTotal", "Politics"], ["raceTotal", "RaceTotal", "Race total"]].forEach(([box, type, title]) =>
            $("#" + box + index, line).removeClass("dark" + type + " light" + type).addClass((dark ? "dark" : "light") + type).attr("title", title));
        const mine = id === this.ui.bottomPlayerId;
        const head = $("<div class='ui-widget-content cs-head cs-s" + this.color(id) + (mine ? " cs-me" : "") + "'></div>").append(line);
        if (mine)
            head.append($("#clock-1", this.ui.gameStateElem));
        else
            head.click((event) => {
                if ($(event.target).closest(".clickable").length || this.ui.clickToZoomLocationDisabled) return;
                this.zoomed = this.enlarged() === id ? null : id;
                this.asked = null;
                this.ui.layoutUI(false);
            }).attr("title", "Click to enlarge or shrink " + name);
        $("#main").append(head);
        const seat = {id: id, head: head, line: line, piles: {}, side: null};
        if (!mine) {
            seat.side = this.group((card) => ClassicSeats.isSide(card.zone) && card.owner === id, {box: true});
            Object.keys(ClassicSeats.PILES).forEach((name) => seat.piles[name] = this.pile(id, name));
        }
        return seat;
    }

    /** The numbers, marks and powers that change without a card moving. */
    update() {
        const ui = this.ui;
        this.safely(() => this.during(() => {
            const waits = TableModel.waits(ui, {players: ui.allPlayerIds.map((id) => ({id: id, mine: id === ui.bottomPlayerId})), spectator: ui.spectatorMode === true, result: null}) || [];
            this.order().forEach((id) => {
                const seat = this.seats[id], index = this.index(id), own = this.numbers(id), choosing = waits.some((w) => w.id === id);
                $("#hand" + index).text(own.handSize);
                $("#outOfPlay" + index).text(own.outOfPlay);
                $("#forceGeneration" + index).text(own.generation === "" ? "0" : own.generation);
                $("#raceTotal" + index).text(own.race).css({display: own.race === "" ? "none" : "block"});
                $("#politicsTotal" + index).text(own.politics).css({display: own.politics === "" ? "none" : "block"});
                seat.line.toggleClass("current", id === ui.currentPlayerId);
                seat.head.toggleClass("cs-gone", own.gone).toggleClass("cs-waits", choosing);
                $(".cs-state", seat.line).text(own.gone ? "Out" : choosing ? "Choosing" : "");
                const piles = id === ui.bottomPlayerId ? Object.keys(ClassicSeats.OWN_PILES).map((name) => ui[name]) : Object.values(seat.piles);
                piles.forEach((pile) => { if (pile.width) pile.layoutCards(); });
            });
            this.places.forEach((place) => $(".cs-power", place.tag).text(this.power(place.id, place.locationIndex)));
            if (this.fights) this.fights.update();
        }));
    }

    // ---- choosing cards

    /** Cards that can be chosen have changed: a player's cell with small ones is enlarged, or marked if there are several. */
    choicesChanged() {
        clearTimeout(this.choiceTimer);
        this.choiceTimer = setTimeout(() => {
            if (this.ui.classicSeats === this) this.safely(() => this.markChoices());
        }, 0);
    }

    markChoices() {
        const before = this.asked;
        const found = this.during(() => this.others().map((id) => ({id: id, cards: this.toChoose(id)})));
        found.forEach((f) => this.seats[f.id].head.toggleClass("cs-choose", f.cards.length > 0 || this.pileToChoose(f.id)));
        const withCards = found.filter((f) => f.cards.length > 0);
        this.asked = withCards.length !== 1 ? null
            : withCards[0].id === before || withCards[0].cards.some((elem) => elem.width() < ClassicSeats.SMALL_CARD) ? withCards[0].id : null;
        if (this.asked !== before)
            this.ui.layoutUI(false);
    }

    static canChoose(elem) { return elem.is(".selectableCard, .selectedCard, .actionableCard, .actionableCardSilent"); }

    toChoose(id) {
        const found = [], walk = (elem) => {
            if (ClassicSeats.canChoose(elem)) found.push(elem);
            elem.data("card").attachedCards.forEach((under) => walk($(under)));
        };
        this.seats[id].side.getCardElems().forEach(walk);
        return found;
    }

    pileToChoose(id) { return Object.values(this.seats[id].piles).some((pile) => pile.getCardElems().some(ClassicSeats.canChoose)); }

    enlarged() { return this.asked || this.zoomed; }

    // ---- layout, called by the original's layoutUI

    rows(width) {
        const others = this.others(), first = others.length * ClassicSeats.MIN_CELL <= width ? others.length : Math.ceil(others.length / 2);
        return [others.slice(0, first), others.slice(first)].filter((row) => row.length);
    }

    /** The height of the upper place, given what the original would use for one opponent. */
    areaHeight(width, height, usual) {
        const rows = this.rows(width), extra = this.enlarged() ? 45 : 0;
        this.rowHeight = rows.length === 1 ? usual : Math.min(124, Math.max(96, Math.floor(height * 0.115)));
        this.extraHeight = extra;
        return rows.length * this.rowHeight + extra;
    }

    layoutTop(width) {
        this.safely(() => this.during(() => {
            $(".cs-count").each(function () {
                const card = $(this).parent().data("card");
                if (card && !/^TOP_OF_/.test(card.zone)) $(this).removeClass("cs-count").text("");
            });
            let y = 0;
            this.rows(width).forEach((row) => {
                const big = row.indexOf(this.enlarged()), height = this.rowHeight + (big >= 0 ? this.extraHeight : 0);
                const wide = big < 0 || row.length === 1 ? 0 : Math.floor(width * Math.max(0.42, 1.25 / row.length));
                let x = 0;
                row.forEach((id, i) => {
                    const last = i === row.length - 1;
                    const cell = last ? width - x : i === big ? wide : Math.floor((width - wide) / (row.length - (wide ? 1 : 0)));
                    this.layoutSeat(this.seats[id], x, y, cell - 2, height - 2);
                    x += cell;
                });
                y += height;
            });
        }));
        this.update();
    }

    /**
     * Runs a layout only while this table is the one shown. If it fails, the game goes on in the new table, and nothing
     * here is tried again until the page is built anew.
     */
    safely(work) {
        if (this.failed || (window.gameViews && window.gameViews.hidesTable()))
            return;
        try {
            work();
        } catch (error) {
            this.failed = true;
            if (window.gameViews) window.gameViews.classicFailed(error);
            else throw error;
        }
    }

    layoutSeat(seat, x, y, width, height) {
        const HEAD = ClassicSeats.HEAD, top = y + HEAD, room = height - HEAD, piles = seat.piles;
        seat.head.css({left: x, top: y, width: width, height: HEAD}).toggleClass("cs-narrow", width < 330).toggleClass("cs-short", width < 430).toggleClass("cs-tiny", width < 235);
        const frozen = piles.frozen.getCardElems().length > 0;
        let pilesWidth;
        if (room < 100 || width < 235) { // one line of piles, so that their cards can still be told apart
            const names = ["lost", "reserve", "force", "used", "destiny"], column = width < 235 ? 27 : 36, extra = frozen ? Math.round(column * 0.6) : 0;
            let left = x;
            names.forEach((name) => {
                const own = column + (name === "force" ? extra : 0);
                if (name === "force" && frozen) piles.frozen.setBounds(left, top, column, room);
                piles[name].setBounds(left + (name === "force" ? extra : 0), top, column, room);
                left += own;
            });
            pilesWidth = left - x;
        } else {
            const column = 47, half = Math.floor(room / 2), extra = frozen ? Math.round(column * 0.6) : 0;
            piles.lost.setBounds(x, top, column, half);
            piles.reserve.setBounds(x + column, top, column, half);
            piles.frozen.setBounds(x + 2 * column, top, column, half);
            piles.force.setBounds(x + 2 * column + extra, top, column, half);
            piles.used.setBounds(x + column, top + half, column, room - half);
            piles.destiny.setBounds(x + 2 * column, top + half, column + extra, room - half);
            pilesWidth = 3 * column + extra;
        }
        seat.side.setBounds(x + pilesWidth, top, width - pilesWidth, room);
    }

    /** My line of numbers over the chat. Returns its height, which the chat gives up. */
    layoutMe(x, y, width) {
        this.seats[this.ui.bottomPlayerId].head.css({left: x, top: y, width: width, height: ClassicSeats.HEAD}).removeClass("cs-narrow cs-short cs-tiny");
        return ClassicSeats.HEAD + 1;
    }

    // ---- locations

    ownersAt(locationIndex) {
        const counts = {};
        this.cards().forEach((c) => {
            if (this.isAt(c.data, locationIndex) && this.index(c.data.owner) >= 0)
                counts[c.data.owner] = (counts[c.data.owner] || 0) + 1;
        });
        // Below: me first, then my team; above in turn order, so that the next player is always left
        const owners = this.order().filter((id) => counts[id]).map((id) => ({id: id, count: counts[id]}));
        return {above: owners.filter((o) => !this.isMine(o.id)), below: owners.filter((o) => this.isMine(o.id))};
    }

    isAt(card, locationIndex) {
        return card.zone === "AT_LOCATION" && Number(card.locationIndex) === locationIndex
            || card.battlesFromAboard === true && this.ui.battleLocationIndex != null && Number(this.ui.battleLocationIndex) === locationIndex;
    }

    /** How much room the cards at a location ask for, in a few steps, so that not every card moves the whole table. */
    demand(locationIndex) {
        const owners = this.ownersAt(locationIndex), most = Math.max(0, ...owners.above.concat(owners.below).map((o) => o.count));
        return most === 0 ? 0 : most <= 2 ? 1 : most <= 5 ? 1.35 : 1.7;
    }

    demands() { return this.ui.locationDivs.map((div, i) => this.demand(i)); }

    /**
     * How wide each location is, 1 being the usual width: with many locations the empty ones are narrow, and the room is for
     * those with cards. null while there is room for all. isWide says which have a width of their own (a fight, an enlarged one).
     */
    shares(isWide, usual) {
        this.demanded = this.during(() => this.demands());
        const open = this.demanded.map((d, i) => i).filter((i) => !isWide(i)), busy = open.filter((i) => this.demanded[i] > 0);
        if (usual >= ClassicSeats.ROOMY || !busy.length || busy.length === open.length)
            return null;
        const empty = Math.min(1, Math.max(0.35, ClassicSeats.NARROWEST / usual)), total = busy.reduce((sum, i) => sum + this.demanded[i], 0);
        const each = (open.length - empty * (open.length - busy.length)) / total;
        return this.demanded.map((d, i) => isWide(i) ? 1 : d > 0 ? d * each : empty);
    }

    /** One height for the upper half everywhere, so that the locations stay in one line. */
    split() {
        const fight = this.fights && this.fights.at(), width = (div) => div && div.width && div.width() || 100;
        const places = this.ui.locationDivs.map((div, i) => i === fight ? null : Object.assign(this.ownersAt(i), {width: width(div)})).filter(Boolean);
        const height = this.bounds && this.bounds[0] ? this.bounds[0][4] : 350;
        const size = (owners, width, share) => !owners.length ? Infinity : ClassicSeats.sizeOf(owners, width, 0.8 * share * height);
        const share = ClassicSeats.fairest([0.5, 0.4, 0.6, 0.3, 0.7], (share) => Math.min(...places.map((o) => Math.min(size(o.above, o.width, share), size(o.below, o.width, 1 - share)))));
        return {above: 0.8 * share, location: 0.2, below: 0.8 * (1 - share)};
    }

    /** The share of the height that shows the smallest card largest; an earlier one unless a later one is clearly better. */
    static fairest(shares, smallest) {
        let best = shares[0], most = smallest(best);
        shares.slice(1).forEach((share) => {
            const size = smallest(share);
            if (size > most * 1.08) { most = size; best = share; }
        });
        return best;
    }

    /** About how wide the smallest card of these players is in this space. */
    static sizeOf(owners, width, height) {
        const rows = ClassicSeats.bestRows(owners, width, height);
        const cell = {width: width / Math.ceil(owners.length / rows) - 6, height: height / rows - ClassicSeats.TAG - 4};
        return Math.min(...owners.map((owner) => ClassicSeats.cardWidth(owner.count, cell.width, cell.height)));
    }

    /** The line under the locations for sabacc hands or a Podrace; 0 without one. */
    handsHeight(tableHeight) {
        let height = 0;
        if (this.fights) this.safely(() => height = this.fights.bandHeight(tableHeight));
        return height;
    }

    layoutLocations(locations, hands) {
        this.safely(() => this.during(() => {
            this.places.forEach((place) => place.tag.remove());
            this.places = [];
            this.heights = this.split();
            this.bounds = locations;
            locations.forEach((place) => this.layoutLocation(...place));
            if (this.fights) this.fights.layoutHands(hands);
        }));
    }

    layoutLocation(locationIndex, x, y, width, height) {
        this.during(() => {
            const old = this.places.filter((place) => place.locationIndex === locationIndex);
            old.forEach((place) => place.tag.remove());
            this.places = this.places.filter((place) => place.locationIndex !== locationIndex);
            if (this.fights && this.fights.layout(locationIndex, x, y, width, height))
                return;
            const heights = this.heights || this.split(), owners = this.ownersAt(locationIndex);
            const above = Math.floor(height * heights.above), middle = Math.floor(height * heights.location);
            this.layoutOwners(owners.above, locationIndex, {x: x, y: y}, {x: x, y: y, width: width, height: above});
            this.ui.locationCardGroups[locationIndex].setBounds(x, y + above, width, middle);
            this.layoutOwners(owners.below, locationIndex, {x: x, y: y}, {x: x, y: y + above + middle, width: width, height: height - above - middle});
        });
    }

    /** How many rows show the cards of these players largest. */
    static bestRows(owners, width, height) {
        let best = owners.length, most = -1;
        for (let rows = 1; rows <= owners.length; rows++) {
            // Number and power have to be readable in the line over the cards
            if (rows < owners.length && width / Math.ceil(owners.length / rows) < ClassicSeats.MIN_PLACE && height / (rows + 1) > 2 * ClassicSeats.TAG)
                continue;
            const cell = {width: width / Math.ceil(owners.length / rows) - 6, height: height / rows - ClassicSeats.TAG - 4};
            const size = Math.min(...owners.map((owner) => ClassicSeats.cardWidth(owner.count, cell.width, cell.height)));
            if (size > most) { most = size; best = rows; }
        }
        return best;
    }

    /** About how wide each of `count` cards can be in this space: columns wide enough for a card on its side, each card covering half of the one above. */
    static cardWidth(count, width, height) {
        let best = 0;
        for (let columns = 1; columns <= count; columns++)
            best = Math.max(best, Math.min(width / columns * 0.71, height / (1 + (Math.ceil(count / columns) - 1) / 2) / 1.4));
        return best;
    }

    layoutOwners(owners, locationIndex, origin, area) {
        if (!owners.length)
            return;
        const rows = ClassicSeats.bestRows(owners, area.width, area.height), columns = Math.ceil(owners.length / rows), TAG = ClassicSeats.TAG;
        const height = Math.floor(area.height / rows);
        owners.forEach((owner, i) => {
            const row = Math.floor(i / columns), inRow = Math.min(columns, owners.length - row * columns), width = Math.floor(area.width / inRow);
            const x = area.x + (i % columns) * width, y = area.y + row * height;
            // In the location's own div, so that a click there still enlarges the location
            const tag = $("<div class='cs-at cs-s" + this.color(owner.id) + "'><div>" + this.badge(owner.id) + "<b class='cs-power' title='Total power'></b>"
                + (width >= 120 ? "<span class='cs-who'>" + ClassicSeats.esc(playerNameText(owner.id)) + "</span>" : "") + "</div></div>");
            tag.css({left: x - origin.x, top: y - origin.y, width: width - 5, height: height - 2});
            $(".cs-power", tag).text(this.power(owner.id, locationIndex));
            this.ui.locationDivs[locationIndex].append(tag);
            const group = this.group((card) => this.isAt(card, locationIndex) && card.owner === owner.id, {table: true});
            group.setBounds(x, y + TAG, width - 4, height - TAG - 2);
            this.places.push({id: owner.id, locationIndex: locationIndex, tag: tag, group: group});
        });
    }

    // ---- one card has moved

    /** The group a card lies in, or null if it is not one of these. */
    groupOf(card) {
        const all = [].concat(...this.others().map((id) => [this.seats[id].side].concat(Object.values(this.seats[id].piles))), this.places.map((place) => place.group), this.fights ? this.fights.groups() : []);
        return all.find((group) => group.cardBelongs(card)) || null;
    }

    /** True if this table has laid out what the card belongs to; otherwise the original does. */
    layoutWith(card) {
        if (window.gameViews && window.gameViews.hidesTable())
            return true; // laid out at once when this table is shown
        if (!/^TOP_OF_/.test(card.zone))
            $(".card:cardId(" + card.cardId + ") > .cs-count").removeClass("cs-count").text("");
        if (card.zone === "AT_LOCATION" || card.zone === "LOCATIONS" || card.zone === "BETWEEN_SITES") {
            const bounds = (this.bounds || []).find((place) => place[0] === Number(card.locationIndex));
            this.safely(() => this.during(() => {
                // A player who is new at a location can need more room there, and then all locations move
                if (bounds && this.split().above === this.heights.above && String(this.demands()) === String(this.demanded)) this.layoutLocation(...bounds);
                else this.ui.layoutUI(false);
            }));
            return true;
        }
        if (card.owner === this.ui.bottomPlayerId)
            return false;
        const group = this.during(() => this.groupOf(card));
        if (group)
            group.layoutCards();
        return group != null;
    }
}

/**
 * Fights on the classic table with 3 to 8 players (ticket 1806): battles with several players on a side, attacks,
 * duels, lightsaber combat, sabacc and the totals of a Podrace.
 *
 * What is going on is read by TableModel.fight, as on the new table; this class only puts it into the classic location
 * column: the other side above the location, mine below, for each player taking part a cell with number, name and cards,
 * and along the outer edges the cards there that do not take part. The original's own frame has numbers for two players
 * and stays hidden. ClassicSeats calls layout() for every location and update() when only numbers have changed.
 */
class ClassicFights {
    static HEAD = 27;   // a side's line of numbers
    static LABEL = 15;  // a player's line over their cards
    static RACE = 24;   // the line of a Podrace
    static FRAMES = ["battleGroupDiv", "attackGroupDiv", "duelOrLightsaberCombatGroupDiv"];
    static STATES = {turn: "to act", acted: "has acted", passed: "passed"};

    constructor(seats) {
        this.seats = seats;
        this.ui = seats.ui;
        this.reset();
        // Both revealed hands are part of the band; my hidden one stays beside my hand, where the original has it
        const own = this.ui.revealedSabaccHandPlayer;
        if (own) {
            if (own.descDiv) own.descDiv.remove();
            this.ui.revealedSabaccHandPlayer = ClassicSeats.nothing();
        }
    }

    reset() {
        this.clearFight();
        this.clearHands();
    }

    clearFight() {
        if (this.frame) this.frame.remove();
        this.frame = null;
        this.placed = [];
        this.key = null;
        this.rect = null;
    }

    clearHands() {
        if (this.band) this.band.remove();
        this.band = null;
        this.hands = [];
        this.handsKey = null;
    }

    groups() { return this.placed.concat(this.hands); }

    /** The location of a fight, which divides its height itself, or null. */
    at() {
        const fight = this.fight();
        return fight ? fight.index : null;
    }

    // ---- what is going on

    players() { return TableModel.players(this.ui, TableModel.seatStats(this.ui)); }

    /** The fight at a location, or null: {kind, index, color, sides: [above, below], strips: [above, below]}. */
    fight() {
        const ui = this.ui, set = (value) => value != null && value !== "";
        const at = [ui.duelOrLightsaberCombatLocationIndex, ui.battleLocationIndex, ui.attackLocationIndex].find(set);
        if (!set(at) || !ui.locationDivs[Number(at)])
            return null;
        const index = Number(at), players = this.players(), locations = [];
        const cards = this.seats.cards().filter((c) => this.seats.isAt(c.data, index)).map((c) => c.data);
        locations[index] = {groups: TableModel.seated(players).map((player) => ({player: player, cards: cards.filter((c) => c.owner === player.id).map(ClassicFights.card)}))};
        const sabacc = {showSabaccHand: false, showRevealedSabaccHands: false}; // it has its own place, also during a battle
        const fight = TableModel.fight(Object.assign(Object.create(ui), sabacc), {players: players, locations: locations, sabacc: []}, TableModel.seatStats(ui));
        if (!fight || !fight.sides.length)
            return null;
        const parties = (side) => side.parties ? side.parties
            : side.player && fight.kind !== "Attack" ? [side]
            // The cards of an attack: by owner, since creatures attack for nobody
            : ClassicFights.byOwner(side.cards, players, side.player);
        const sides = fight.sides.map((side) => Object.assign({}, side, {parties: parties(side)}));
        if (sides.length === 1)
            sides.unshift({role: "", parties: [], cards: []});
        // More than two with cards in it, and the server names no sides: mine below, everybody else above
        while (sides.length > 2) {
            const second = sides.splice(1, 1)[0], near = second.parties.some((p) => this.seats.isMine(p.player.id));
            const into = sides[near ? sides.length - 1 : 0];
            into.parties = into.parties.concat(second.parties);
        }
        const mine = (side) => side.parties.some((p) => p.player && this.seats.isMine(p.player.id));
        if (mine(sides[0]) && !mine(sides[1]) || !mine(sides[0]) && !mine(sides[1]) && /^Attack/.test(sides[0].role || ""))
            sides.reverse();
        const taking = (card) => sides.findIndex((side) => side.parties.some((p) => p.cards.some((c) => c.id === card.cardId)));
        const strips = [[], []];
        players.forEach((player) => {
            const count = cards.filter((c) => c.owner === player.id && taking(c) < 0).length;
            if (!count) return;
            const side = sides.findIndex((s) => s.parties.some((p) => p.player === player));
            strips[side >= 0 ? side : this.seats.isMine(player.id) ? 1 : 0].push({player: player, count: count});
        });
        const frame = ui.duelOrLightsaberCombatGroupDiv;
        return {kind: fight.kind, index: index, sides: sides, strips: strips,
            color: /^Battle|^Attack/.test(fight.kind) ? "#ff0000" : frame && frame[0] && frame[0].style.borderColor || "#00ffff"};
    }

    static card(card) {
        return {id: card.cardId, owner: card.owner, inBattle: card.inBattle === true, attacking: card.attackingInAttack === true, defending: card.defendingInAttack === true, inDuel: card.inDuelOrLightsaberCombat === true};
    }

    static byOwner(cards, players, player) {
        const owners = players.filter((p) => p === player || cards.some((c) => c.owner === p.id));
        return owners.map((p) => ({player: p, cards: cards.filter((c) => c.owner === p.id)}));
    }

    /** What decides where everything lies; numbers are not in it. */
    static keyOf(fight) {
        return JSON.stringify([fight.kind, fight.index, fight.sides.map((s) => s.parties.map((p) => [p.player.id, p.cards.map((c) => c.id)])),
            fight.strips.map((strip) => strip.map((s) => [s.player.id, s.count]))]);
    }

    // ---- layout

    /** Lays out the location if a fight is there, and says whether it did. */
    layout(locationIndex, x, y, width, height) {
        const fight = this.fight();
        this.hideOriginals();
        if (!fight) {
            this.clearFight();
            return false;
        }
        if (fight.index !== Number(locationIndex))
            return false;
        this.clearFight();
        this.rect = [locationIndex, x, y, width, height];
        this.key = ClassicFights.keyOf(fight);

        const HEAD = ClassicFights.HEAD, inner = height - 4;
        const strip = Math.max(38, Math.floor(height * 0.1)), top = fight.strips[0].length ? strip : 0, bottom = fight.strips[1].length ? strip : 0;
        const middle = Math.max(56, Math.floor((inner - top - bottom) * 0.17));
        const room = inner - top - bottom - middle - 2 * HEAD;
        const size = (side, share) => fight.sides[side].parties.length ? ClassicFights.rows(fight.sides[side].parties, width - 10, room * share).size : Infinity;
        const above = Math.floor(room * ClassicSeats.fairest([0.5, 0.4, 0.6, 0.3, 0.7], (share) => Math.min(size(0, share), size(1, 1 - share))));

        this.frame = $("<div class='cf-fight'></div>").css({left: 0, top: 0, width: width - 4, height: height - 4});
        this.box = $("<div class='cf-frame'></div>").css({left: 0, top: top, width: width - 8, height: inner - top - bottom - 4, "border-color": fight.color});
        this.frame.append(this.box);
        this.ui.locationDivs[locationIndex].append(this.frame);
        const at = {x: x, y: y, width: width};
        this.strip(fight.strips[0], fight, at, 0, top);
        this.head(0, top + 2, width);
        this.cells(fight, 0, at, top + HEAD, above);
        this.ui.locationCardGroups[locationIndex].setBounds(x, y + top + HEAD + above, width, middle);
        this.cells(fight, 1, at, top + HEAD + above + middle, room - above);
        this.head(1, inner - bottom - HEAD, width);
        this.strip(fight.strips[1], fight, at, inner - bottom, bottom);
        this.fill(fight);
        return true;
    }

    hideOriginals() {
        ClassicFights.FRAMES.forEach((name) => { if (this.ui[name]) this.ui[name].css({display: "none"}); });
    }

    head(side, top, width) {
        this.frame.append($("<div class='cf-head' data-side='" + side + "'></div>").css({left: 4, top: top, width: width - 16, height: ClassicFights.HEAD - 2}));
    }

    /** In rows that show the cards largest; within a row a player with more cards has more width. */
    static rows(parties, width, height) {
        const LABEL = ClassicFights.LABEL, count = (p) => Math.max(1, p.cards.length);
        let best = null, most = -1;
        for (let n = 1; n <= parties.length; n++) {
            const columns = Math.ceil(parties.length / n), rows = [];
            for (let i = 0; i < parties.length; i += columns) rows.push(parties.slice(i, i + columns));
            const tall = height / rows.length, least = Math.min(62, width / columns);
            const placed = rows.map((row) => {
                const total = row.reduce((sum, p) => sum + Math.sqrt(count(p)), 0), spare = width - least * row.length;
                return row.map((p) => ({party: p, width: least + spare * Math.sqrt(count(p)) / total}));
            });
            const size = Math.min(...[].concat(...placed).map((c) => ClassicSeats.cardWidth(count(c.party), c.width - 8, tall - LABEL - 6)));
            if (size > most) { most = size; best = placed; }
        }
        return Object.assign(best || [], {size: most});
    }

    cells(fight, sideIndex, at, top, height) {
        const LABEL = ClassicFights.LABEL, side = fight.sides[sideIndex], width = at.width - 10;
        const rows = ClassicFights.rows(side.parties, width, height), tall = Math.floor(height / Math.max(1, rows.length));
        rows.forEach((row, r) => {
            let left = 3;
            row.forEach((cell) => {
                const player = cell.party.player, wide = Math.floor(cell.width), y = top + r * tall;
                this.frame.append($("<div class='cf-cell cs-s" + this.seats.color(player.id) + "' data-side='" + sideIndex + "' data-player='" + this.seats.index(player.id) + "'></div>")
                    .css({left: left, top: y, width: wide - 4, height: tall - 3}).append("<div class='cf-label'></div>"));
                const takes = this.takes(fight, sideIndex), belongs = (card) => card.owner === player.id && this.seats.isAt(card, fight.index) && takes(card);
                // Side by side they are larger than in columns; columns show best what is attached, which looks out above
                const cards = this.seats.cards().filter((c) => belongs(c.data)).map((c) => c.data), plain = cards.every((c) => !c.onSide && c.getCardsDrawnWithThis().length === 0);
                const room = {width: wide - 3, height: tall - LABEL - 3};
                const taken = !plain ? 0 : cards.reduce((sum, c) => sum + c.getWidthForMaxDimension(Math.min(210, room.height - 6)) + 4, 6);
                const spare = plain ? Math.max(0, Math.floor((room.width - taken) / 2)) : 0; // in the middle, as at any location
                this.place(belongs, {table: !plain}, at.x + left + spare, at.y + y + LABEL, room.width - spare, room.height);
                left += wide;
            });
        });
    }

    /** Which cards take part on this side. In an attack one player's cards can be on both. */
    takes(fight, sideIndex) {
        if (fight.kind === "Battle") return (card) => card.inBattle === true;
        if (fight.kind !== "Attack") return (card) => card.inDuelOrLightsaberCombat === true;
        return fight.sides[sideIndex].role === "Attacking" ? (card) => card.attackingInAttack === true : (card) => card.defendingInAttack === true;
    }

    strip(list, fight, at, top, height) {
        const total = list.reduce((sum, s) => sum + s.count + 1, 0), ids = fight.sides.map((side) => side.parties.map((p) => p.player.id));
        let left = 2;
        list.forEach((entry) => {
            const wide = Math.floor((at.width - 8) * (entry.count + 1) / total), id = entry.player.id;
            this.frame.append($("<div class='cf-aside cs-s" + this.seats.color(id) + "'>" + this.seats.badge(id) + "</div>")
                .css({left: left, top: top + 1, width: wide - 4, height: height - 4}).attr("title", playerNameText(id) + ": not in this " + fight.kind.toLowerCase()));
            const part = [0, 1].filter((i) => ids[i].indexOf(id) >= 0).map((i) => this.takes(fight, i));
            this.place((card) => card.owner === id && this.seats.isAt(card, fight.index) && !part.some((takes) => takes(card)), null, at.x + left + 15, at.y + top, wide - 17, height);
            left += wide;
        });
    }

    place(belongs, how, x, y, width, height) {
        const group = this.seats.group(belongs, how);
        this.placed.push(group);
        group.setBounds(x, y, width, height);
    }

    // ---- numbers

    /** Numbers and states have changed, and perhaps who takes part. */
    update() {
        this.hideOriginals();
        this.updateHands();
        if (!this.rect)
            return;
        const fight = this.fight();
        if (fight && ClassicFights.keyOf(fight) === this.key)
            this.fill(fight);
        else if (fight && fight.index === Number(this.rect[0]))
            this.seats.layoutLocation(...this.rect);
        // Over, or somewhere else: the original lays everything out itself then
    }

    static stat(kind, size, value, title) {
        return value == null || value === "" ? "" : "<span class='" + kind + " cf-stat cf-" + size + "' title='" + title + "'>" + ClassicSeats.esc(String(value)) + "</span>";
    }

    /** A side's line: total and destinies on the left, its name, what it still has to satisfy on the right. */
    static headHtml(side, kind) {
        const stat = ClassicFights.stat, plus = (value) => value ? "+" + value : "", totals = side.total !== "" && side.total != null;
        const what = kind === "Battle" ? "Total power" : kind === "Attack" ? "Total power or ferocity" : "Total";
        const words = [side.role || (kind === "Battle" || kind === "Attack" ? "" : kind), side.go ? "to act" : ""].filter(Boolean).join(", ");
        return (totals ? stat("battlePowerDiv", "large", side.total, what) : "")
            + stat("battleNumDestinyDiv", "small", plus(side.toPower), "Destinies to total power")
            + stat("battleNumDestinyDiv", "small", plus(side.draws), kind === "Battle" ? "Battle destinies" : "Destinies")
            + stat("battleNumDestinyDiv", "small", plus(side.toAttrition), "Destinies to attrition")
            + "<span class='cf-role" + (side.go ? " cf-go" : "") + "'>" + ClassicSeats.esc(words) + "</span>"
            + stat("battleAttritionRemainingDiv" + (side.immune ? " cf-immune" : ""), "large", side.attrition, "Attrition remaining" + (side.immune ? " (immune)" : ""))
            + stat("battleDamageRemainingDiv", "large", side.damage, "Battle damage remaining");
    }

    labelHtml(party) {
        const state = [party.joined ? "joined" : "", ClassicFights.STATES[party.turn] || ""].filter(Boolean).join(", ");
        return this.seats.badge(party.player.id)
            + (party.power !== undefined && party.power !== "" ? "<b title='Power'>" + ClassicSeats.esc(String(party.power)) + "</b>" : "")
            + (party.added ? "<b class='cf-added' title='Battle destinies this player adds'>+" + ClassicSeats.esc(String(party.added)) + "</b>" : "")
            + "<span class='cf-name'>" + ClassicSeats.esc(playerNameText(party.player.id)) + "</span>"
            + (state ? "<em>" + state + "</em>" : "");
    }

    fill(fight) {
        const frame = this.frame;
        fight.sides.forEach((side, i) => {
            $(".cf-head", frame).filter("[data-side='" + i + "']").html(ClassicFights.headHtml(side, fight.kind));
            side.parties.forEach((party) => {
                const cell = $(".cf-cell", frame).filter("[data-side='" + i + "'][data-player='" + this.seats.index(party.player.id) + "']");
                cell.toggleClass("cf-turn", party.turn === "turn").attr("title", playerNameText(party.player.id));
                $(".cf-label", cell).html(this.labelHtml(party));
            });
        });
        this.box.attr("title", fight.kind);
    }

    // ---- sabacc and Podraces, in a band across the table

    sabacc() {
        if (!this.ui.showSabaccHand && !this.ui.showRevealedSabaccHands)
            return null;
        const cards = this.seats.cards().filter((c) => /SABACC_HAND$/.test(c.data.zone)).map((c) => ClassicFights.sabaccCard(c.data));
        const fight = TableModel.fight(this.ui, {players: this.players(), locations: [], sabacc: cards}, TableModel.seatStats(this.ui));
        return fight && fight.sides.length ? {revealed: fight.revealed, sides: fight.sides.slice().reverse()} : null;
    }

    static sabaccCard(card) { return {id: card.cardId, owner: card.owner}; }

    race() { return TableModel.race(this.ui, this.players()); }

    /** How much of the table's height the band needs now: 0 without sabacc and without a Podrace. */
    bandHeight(tableHeight) {
        const hands = this.sabacc();
        return (this.race() ? ClassicFights.RACE : 0) + (!hands ? 0 : hands.revealed ? Math.max(90, Math.min(190, Math.floor(tableHeight * 0.34))) : 28);
    }

    layoutHands(area) {
        this.clearHands();
        const hands = this.sabacc(), race = this.race();
        if (!hands && !race)
            return false;
        this.area = area;
        this.handsKey = this.handsKeyOf(hands, race);
        this.band = $("<div class='cf-band'></div>").css({left: area.x, top: area.y, width: area.width, height: area.height});
        $("#main").append(this.band);
        let top = 0;
        if (race) {
            this.band.append($("<div class='cf-race'></div>").css({left: 0, top: 0, width: area.width - 4, height: ClassicFights.RACE - 3}));
            top = ClassicFights.RACE;
        }
        if (hands) {
            const TITLE = 62, wide = (area.width - TITLE) / hands.sides.length, tall = area.height - top - 4;
            this.band.append($("<div class='cf-title'>Sabacc</div>").css({left: 4, top: top + 4, width: TITLE - 8}));
            hands.sides.forEach((side, i) => {
                const left = Math.floor(TITLE + i * wide), id = side.player.id;
                this.band.append($("<div class='cf-hand cs-s" + this.seats.color(id) + "' data-player='" + this.seats.index(id) + "'><div class='cf-label'></div></div>")
                    .css({left: left, top: top, width: Math.floor(wide) - 5, height: tall}));
                if (!hands.revealed) return;
                const group = this.seats.group((card) => card.zone === "REVEALED_SABACC_HAND" && card.owner === id);
                this.hands.push(group);
                group.setBounds(area.x + left, area.y + top + 20, Math.floor(wide) - 4, tall - 20);
            });
        }
        this.fillHands(hands, race);
        return true;
    }

    handsKeyOf(hands, race) {
        return JSON.stringify([hands && [hands.revealed, hands.sides.map((s) => [s.player.id, hands.revealed ? s.cards.map((c) => c.id) : ""])], race !== null]);
    }

    updateHands() {
        const hands = this.sabacc(), race = this.race(), key = this.handsKeyOf(hands, race);
        const shown = this.handsKey || this.handsKeyOf(null, null);
        if (key === shown) {
            if (this.band) this.fillHands(hands, race);
        } else if (!this.asking) { // the table has to make room, or gets it back
            this.asking = setTimeout(() => {
                this.asking = null;
                if (this.ui.classicSeats === this.seats) this.ui.layoutUI(false);
            }, 0);
        }
    }

    fillHands(hands, race) {
        if (race)
            $(".cf-race", this.band).html(this.raceHtml(race));
        (hands ? hands.sides : []).forEach((side) => {
            const held = Number(side.held) || side.cards.length;
            $(".cf-hand", this.band).filter("[data-player='" + this.seats.index(side.player.id) + "']").children(".cf-label").html(this.seats.badge(side.player.id)
                + "<b class='cf-total' title='Sabacc total'>" + (side.total === "" ? "?" : ClassicSeats.esc(String(side.total))) + "</b>"
                + "<span class='cf-name'>" + ClassicSeats.esc(playerNameText(side.player.id)) + "</span>"
                + (hands.revealed ? "" : "<em>" + held + (held === 1 ? " card" : " cards") + "</em>"));
        });
    }

    raceHtml(race) {
        const names = (list) => list.map((p) => ClassicSeats.esc(playerNameText(p.id))).join(", ");
        const racers = race.racers.map((p) => "<span class='cf-racer" + (race.winners.indexOf(p) >= 0 ? " cf-won" : "") + "'>" + this.seats.badge(p.id) + "<b>" + ClassicSeats.esc(String(p.race === "" ? 0 : p.race)) + "</b><span class='cf-name'>"
            + ClassicSeats.esc(playerNameText(p.id)) + "</span></span>").join("");
        const note = race.winners.length ? names(race.winners) + (race.winners.length > 1 ? " win" : " wins") + (race.losers.length ? ", " + names(race.losers) + (race.losers.length > 1 ? " lose" : " loses") : "")
            : race.next.length ? "Next race destiny: " + names(race.next) + "'s control phase" : "";
        return "<b class='cf-title'>Podrace</b>" + (racers || "<em>nobody is racing yet</em>") + (note ? "<em>" + note + "</em>" : "");
    }
}
