/**
 * What is on the table, as plain data (swccg-guild/work#1458).
 *
 * The original page keeps the game in its card elements. This is the only file that reads them: the new table draws
 * from what read() returns and nothing else, so when the page gets a proper game state, only this file changes. It
 * never writes to the original.
 *
 * Every card the original holds ends up in exactly one place here. A card in a zone this file does not know goes to
 * `other`, so it is still drawn: a card must never disappear because the new table is behind the rules.
 */
const TableModel = {
    PILES: {TOP_OF_RESERVE_DECK: "reserve", TOP_OF_FORCE_PILE: "force", TOP_OF_USED_PILE: "used", TOP_OF_LOST_PILE: "lost",
        TOP_OF_UNRESOLVED_DESTINY_DRAW: "destiny"},
    // Counted by the server, not shown as cards on the table (the original hides them too)
    HIDDEN: ["RESERVE_DECK", "FORCE_PILE", "USED_PILE", "LOST_PILE", "FROZEN_PILE", "UNRESOLVED_DESTINY_DRAW", "OUT_OF_PLAY",
        "ANIMATION", "DESTINY_ANIMATION", "SPECIAL", "VOID", "DISCARD"],

    read: function (ui) {
        const cards = [];
        $(".card").each(function () {
            const card = $(this).data("card");
            if (card)
                cards.push({card: card, element: this});
        });
        const byId = {};
        cards.forEach((entry) => byId[entry.card.cardId] = entry);

        const under = {};
        const markUnder = (card) => (card.attachedCards || []).forEach((div) => {
            const child = $(div).data("card");
            if (child && byId[child.cardId] && !under[child.cardId]) {
                under[child.cardId] = true;
                markUnder(child);
            }
        });
        cards.forEach((entry) => markUnder(entry.card));

        const unit = (entry) => {
            const attached = [];
            const walk = (card) => (card.attachedCards || []).forEach((div) => {
                const child = $(div).data("card");
                if (child && byId[child.cardId] && attached.every((a) => a.id !== child.cardId)) {
                    attached.push(TableModel.card(byId[child.cardId]));
                    walk(child);
                }
            });
            walk(entry.card);
            return Object.assign(TableModel.card(entry), {attached: attached});
        };

        const model = {
            players: ui.allPlayerIds.map((id, index) => TableModel.player(ui, id, index)),
            locations: ui.locationDivs.map((div, index) => TableModel.location(ui, div, index)),
            hand: [], extra: [], other: [],
            phase: $(".phase").first().text(),
            question: ui.alertText ? ui.alertText.text() : "",
            asked: ui.selectionFunction != null || (ui.alertButtons != null && ui.alertButtons.children().length > 0),
            spectator: ui.spectatorMode === true,
            battle: TableModel.battle(ui)
        };
        const playerOf = (card) => model.players.find((p) => p.id === card.owner);

        cards.forEach((entry) => {
            const card = entry.card;
            if (under[card.cardId] || TableModel.HIDDEN.indexOf(card.zone) >= 0)
                return;
            const player = playerOf(card);
            const location = card.locationIndex != null ? model.locations[card.locationIndex] : null;
            if (card.zone === "LOCATIONS" && location)
                location.cards.push(unit(entry));
            else if (card.zone === "AT_LOCATION" && location && player)
                location[player.mine ? "mine" : "theirs"].push(unit(entry));
            else if (/^SIDE_OF_TABLE/.test(card.zone) && player)
                player.side.push(unit(entry));
            else if (TableModel.PILES[card.zone] && player)
                player.piles[TableModel.PILES[card.zone]] = Object.assign(TableModel.card(entry),
                    {count: $("> .cardPileCount", entry.element).text()});
            else if (card.zone === "HAND")
                model.hand.push(TableModel.card(entry));
            else if (card.zone === "EXTRA")
                model.extra.push(TableModel.card(entry));
            else
                model.other.push(unit(entry));
        });
        return model;
    },

    card: function (entry) {
        const card = entry.card, classes = entry.element.classList;
        return {
            id: card.cardId, blueprintId: card.bareBlueprint, owner: card.owner, zone: card.zone,
            image: card.getTableImageUrl(), text: card.testingText,
            faceDown: /^-1_/.test(card.bareBlueprint) || card.zone === "STACKED_FACE_DOWN",
            horizontal: card.horizontal === true,
            state: classes.contains("selectedCard") ? "picked"
                : classes.contains("selectableCard") || classes.contains("actionableCard") ? "can"
                : classes.contains("actionableCardSilent") ? "quiet" : "",
            sideways: card.sideways === true || card.onSide === true, inverted: card.inverted === true || card.upsideDown === true,
            notes: [card.frozen === true && "Frozen", card.suspended === true && "Suspended", card.collapsed === true && "Collapsed"].filter(Boolean),
            fighting: card.inBattle === true || card.attackingInAttack === true || card.defendingInAttack === true
                || card.inDuelOrLightsaberCombat === true
        };
    },

    player: function (ui, id, index) {
        const text = (name) => $("#" + name + index).text();
        return {
            id: id, index: index, name: playerNameText(id), mine: id === ui.bottomPlayerId, turn: id === ui.currentPlayerId,
            handSize: text("hand"), generation: text("forceGeneration"), outOfPlay: text("outOfPlay"), clock: ui.playNowMode ? "" : text("clock"),
            side: [], piles: {}
        };
    },

    shown: (div) => div != null && div[0] != null && div[0].style.visibility !== "hidden" ? div.text() : "",

    // The original keeps two totals per location, first player and second player.
    location: function (ui, div, index) {
        const totals = [TableModel.shown(ui.darkPowerAtLocationDivs[index]), TableModel.shown(ui.lightPowerAtLocationDivs[index])];
        return {
            index: index, system: div.data("systemName") || "", cards: [], mine: [], theirs: [],
            myPower: totals[ui.bottomPlayerIndex], theirPower: totals[1 - ui.bottomPlayerIndex],
            fight: ui.battleLocationIndex != null && Number(ui.battleLocationIndex) === index ? "Battle"
                : ui.attackLocationIndex != null && Number(ui.attackLocationIndex) === index ? "Attack"
                : ui.duelOrLightsaberCombatLocationIndex != null && Number(ui.duelOrLightsaberCombatLocationIndex) === index ? "Duel" : ""
        };
    },

    battle: function (ui) {
        if (ui.battleLocationIndex == null)
            return null;
        const side = (name) => ({
            power: TableModel.shown(ui[name + "BattlePowerDiv"]),
            destiny: TableModel.shown(ui[name + "BattleNumBattleDestinyDiv"]),
            toPower: TableModel.shown(ui[name + "BattleNumDestinyToPowerDiv"]),
            toAttrition: TableModel.shown(ui[name + "BattleNumDestinyToAttritionDiv"]),
            damage: TableModel.shown(ui[name + "BattleDamageRemainingDiv"]),
            attrition: TableModel.shown(ui[name + "BattleAttritionRemainingDiv"])
        });
        const sides = [side("dark"), side("light")];
        return {mine: sides[ui.bottomPlayerIndex], theirs: sides[1 - ui.bottomPlayerIndex]};
    },

    /** Ids of every card in the model, once per place it is drawn: the tests check it against the original. */
    ids: function (model) {
        const result = [];
        const add = (card) => { result.push(card.id); (card.attached || []).forEach((a) => result.push(a.id)); };
        model.players.forEach((p) => { p.side.forEach(add); Object.keys(p.piles).forEach((k) => add(p.piles[k])); });
        model.locations.forEach((l) => { l.cards.forEach(add); l.mine.forEach(add); l.theirs.forEach(add); });
        [model.hand, model.extra, model.other].forEach((list) => list.forEach(add));
        return result;
    }
};
