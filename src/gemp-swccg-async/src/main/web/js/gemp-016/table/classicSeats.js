/**
 * The classic table for games with 3 to 8 players (swccg-guild/work#1806).
 *
 * The original page has two places: mine below, the opponent's above. With more players this class takes over the upper
 * place and the locations: every other player gets a cell of their own above, and at a location everybody's cards lie
 * apart, mine and my team's below. Hand, my piles, my side of the table, chat and question box stay the original's.
 * With two players no object of this class exists (see begin), so nothing changes there.
 *
 * Battles, attacks, duels, lightsaber combat and sabacc are drawn by ClassicFights (classicFights.js).
 */
class ClassicSeats {
    static TAG = 15;          // height of the line with number and power over a player's cards at a location
    static HEAD = 22;         // height of a player's line of numbers
    static MIN_CELL = 265;    // narrower than this in one row: two rows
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
        seat.head.css({left: x, top: y, width: width, height: HEAD}).toggleClass("cs-narrow", width < 330).toggleClass("cs-tiny", width < 235);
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
        this.seats[this.ui.bottomPlayerId].head.css({left: x, top: y, width: width, height: ClassicSeats.HEAD}).removeClass("cs-narrow cs-tiny");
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

    /** One height for the upper half everywhere, so that the locations stay in one line. */
    split() {
        let above = 0, below = 0;
        this.ui.locationDivs.forEach((div, i) => {
            const owners = this.ownersAt(i);
            above = Math.max(above, owners.above.length);
            below = Math.max(below, owners.below.length);
        });
        const share = above + below === 0 ? 0.5 : Math.min(0.6, Math.max(0.4, above / (above + below)));
        return {above: 0.8 * share, location: 0.2, below: 0.8 * (1 - share)};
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
                if (bounds && this.split().above === this.heights.above) this.layoutLocation(...bounds);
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
