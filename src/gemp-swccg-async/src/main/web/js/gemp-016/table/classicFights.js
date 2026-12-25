/**
 * Fights on the classic table with 3 to 8 players (swccg-guild/work#1806): battles with several players on a side, attacks,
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
        const counts = fight.sides.map((side) => Math.max(1, side.parties.reduce((sum, p) => sum + Math.max(1, p.cards.length), 0)));
        const above = Math.floor(room * Math.min(0.62, Math.max(0.38, counts[0] / (counts[0] + counts[1]))));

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
        return best || [];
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
