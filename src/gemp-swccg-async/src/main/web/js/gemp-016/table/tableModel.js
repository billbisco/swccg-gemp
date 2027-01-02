/**
 * What is on the table, as plain data (ticket 1458, seats: #25).
 *
 * The original page keeps the game in its card elements. This is the only file that reads them: the new table draws
 * from what read() returns and nothing else, so when the page gets a proper game state, only this file changes. It
 * never writes to the original.
 *
 * Every card the original holds ends up in exactly one place here. A card in a zone this file does not know goes to
 * `other`, so it is still drawn: a card must never disappear because the new table is behind the rules.
 *
 * Nothing here counts on two players. The original's own numbers know only two sides, so with more seats they come
 * from the server's last game statistics (see seatStats); with two seats they come from the original's elements.
 */
const TableModel = {
    PILES: {TOP_OF_RESERVE_DECK: "reserve", TOP_OF_FORCE_PILE: "force", TOP_OF_USED_PILE: "used", TOP_OF_LOST_PILE: "lost",
        TOP_OF_UNRESOLVED_DESTINY_DRAW: "destiny"},
    // Lies beside its Force Pile with the frozen Force under it (5_23); other frozen Force stays hidden, as on the original
    FROZEN_ASSETS: "5_23",
    PILE_COUNTS: {frozen: "FROZEN_PILE", reserve: "RESERVE_DECK", force: "FORCE_PILE", used: "USED_PILE", lost: "LOST_PILE"},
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

        const states = TableModel.cardStates(ui);
        cards.forEach((entry) => { entry.states = states && states[entry.card.cardId]; entry.known = states !== null; });

        const stats = TableModel.seatStats(ui);
        const players = TableModel.players(ui, stats);
        const model = {
            players: players,
            locations: ui.locationDivs.map((div, index) => TableModel.location(ui, div, index, players, stats)),
            hand: [], otherHand: [], extra: [], sabacc: [], other: [],
            // Two choices of the original's Settings: the background, and how foil cards look
            background: TableModel.background(),
            foil: TableModel.foil(),
            phase: $(".phase").first().text(),
            question: TableModel.clock("#clock-1"),
            last: TableModel.lastLine(ui),
            asked: TableModel.asked(ui),
            boxed: TableModel.boxed(ui),
            tableRules: ui.tableRules || "",
            choice: TableModel.playerChoice(ui),
            choiceText: TableModel.choiceText(ui),
            battleChoice: TableModel.battleChoice(ui),
            spectator: ui.spectatorMode === true,
            result: TableModel.result(ui),
            fight: null
        };
        model.boxed = model.boxed && !model.choice && !model.battleChoice;
        model.passing = TableModel.passing(ui, model);
        model.waits = TableModel.waits(ui, model);
        players.forEach((p) => p.choosing = model.waits ? model.waits.find((w) => w.id === p.id) || null : null);
        const playerOf = (card) => model.players.find((p) => p.id === card.owner);

        cards.forEach((entry) => {
            const card = entry.card;
            if (under[card.cardId] || TableModel.isHidden(card))
                return;
            const player = playerOf(card);
            const location = card.locationIndex != null ? model.locations[card.locationIndex] : null;
            if ((card.zone === "LOCATIONS" || card.zone === "BETWEEN_SITES") && location)
                location.cards.push(unit(entry));
            else if (card.zone === "AT_LOCATION" && location && player)
                location.groups.find((g) => g.player === player).cards.push(unit(entry));
            else if (/^SIDE_OF_TABLE/.test(card.zone) && player)
                player.side.push(unit(entry));
            else if (card.zone === "TOP_OF_FROZEN_PILE" && player)
                player.piles.frozen = Object.assign(TableModel.card(entry), {count: player.frozen || "0"});
            else if (TableModel.PILES[card.zone] && player && !player.piles[TableModel.PILES[card.zone]])
                player.piles[TableModel.PILES[card.zone]] = Object.assign(TableModel.card(entry), {count: TableModel.pileCount(entry, player, stats, ui)});
            else if (card.zone === "HAND" && ui.allHandsMode && card.owner !== ui.bottomPlayerId)
                model.otherHand.push(TableModel.card(entry));
            else if (card.zone === "HAND")
                model.hand.push(TableModel.card(entry));
            else if (card.zone === "EXTRA")
                model.extra.push(TableModel.card(entry));
            else if (card.zone === "SABACC_HAND" || card.zone === "REVEALED_SABACC_HAND")
                model.sabacc.push(TableModel.card(entry));
            else
                model.other.push(unit(entry));
        });
        model.fight = TableModel.fight(ui, model, stats);
        model.race = players.length > 2 ? TableModel.race(ui, players) : null;
        return model;
    },

    /** What the server says happened to cards: {card id: [one or two words]}, or null in an old recording. */
    cardStates: function (ui) {
        const sent = ui.lastGameStats ? ui.lastGameStats.getAttribute("cardStates") : null;
        if (sent === null || sent === undefined)
            return null;
        const states = {};
        sent.split(" ").filter(Boolean).forEach((state) => { const at = state.indexOf(":"); states[state.slice(0, at)] = state.slice(at + 1).split(","); });
        return states;
    },

    /** Whose place at the table this is. Somebody who only watches can choose it (ui.watchFrom). */
    viewer: (ui) => ui.spectatorMode === true && ui.watchFrom && ui.allPlayerIds.indexOf(ui.watchFrom) >= 0 ? ui.watchFrom : ui.bottomPlayerId,

    /** The end of the game as the log tells it: {winners: [player ids], reason}, or null while it goes on. */
    result: function (ui) {
        const lines = TableModel.logLines(ui, 12).map((line) => line.textContent.trim());
        for (let i = lines.length - 1; i >= 0; i--) {
            const said = /^(.*?) (?:is the winner|are the winners) due to: (.*)$/.exec(lines[i]);
            const winners = said ? said[1].split(" and ") : [];
            if (winners.length && winners.every((id) => ui.allPlayerIds.indexOf(id) >= 0))
                return {winners: winners, reason: said[2], order: TableModel.order(lines.slice(i + 1), ui.allPlayerIds)};
        }
        return null;
    },

    /** Why a game for two ended, said to one of the two: the server writes "Opponent conceded" to both. Other reasons stay as they are. */
    why: function (reason, won) {
        const said = {"Opponent conceded": ["you conceded", "your opponent conceded"], "Opponent decision timeout": ["you took too long to answer", "your opponent took too long to answer"],
            "Depleted opponent's Life Force": ["you have no Life Force left", "your opponent has no Life Force left"], "Opponent ran out of time": ["you ran out of time", "your opponent ran out of time"]}[reason];
        return said ? said[won ? 1 : 0] : reason.charAt(0).toLowerCase() + reason.slice(1);
    },

    /** "Order of finish: 1. A; 2. B (out in round 3: Conceded) and C" as [[{id, out}], ...], best place first; [] without it. */
    order: function (lines, players) {
        const line = lines.find((text) => text.indexOf("Order of finish: 1. ") === 0);
        if (!line)
            return [];
        const places = line.slice(17).split("; ").map((place) => place.replace(/^\d+\. /, "").split(" and ").map((text) => {
            const said = /^(.*?)(?: \((out in round .*)\))?$/.exec(text);
            return {id: said[1], out: said[2] || ""};
        }));
        return places.every((place) => place.every((p) => players.indexOf(p.id) >= 0)) ? places : [];
    },

    background: () => $("#gameBackgroundSetting").val() || "darkHive",
    foil: () => $("body").hasClass("foil-none") ? "" : new URL(Card.getFoilOverlaySrc(), document.baseURI).href,

    isHidden: (card) => TableModel.HIDDEN.indexOf(card.zone) >= 0 || (card.zone === "TOP_OF_FROZEN_PILE" && card.bareBlueprint !== TableModel.FROZEN_ASSETS),

    /**
     * Whom the table waits for, [{id, clock}] in seat order, or null. With more than two players the server says it, after half
     * a second. With two it is the other one whenever I am not asked (GameViews waits a second before it shows that).
     */
    waits: function (ui, model) {
        if (ui.replayMode || model.result)
            return null;
        const me = (model.players.find((p) => p.mine) || {}).id;
        if (model.players.length === 2)
            return model.spectator || ui.ownDecisionPending !== false || model.asked ? null : model.players.filter((p) => !p.mine).map((p) => ({id: p.id, clock: "", guess: true}));
        const sent = ui.waitsFor, seconds = sent && sent.seconds ? sent.seconds.split(",").map(Number) : [];
        const waits = (sent && sent.players ? sent.players.split(",") : []).map((id, i) => {
            const left = ui.decisionLimit > 0 ? Math.max(0, ui.decisionLimit - seconds[i] - Math.floor((Date.now() - sent.at) / 1000)) : null;
            return {id: id, clock: left === null || ui.playNowMode ? "" : ui.parseTime(left)};
        }).filter((w) => (model.spectator || w.id !== me) && model.players.some((p) => p.id === w.id));
        return waits.length ? waits : null;
    },

    /** A running clock: its text, and how urgent the original says it is ("", "warn", "danger" or "expired"). */
    clock: function (selector) {
        const element = $(selector)[0], classes = element ? element.classList : null;
        return {text: $(selector).text(), level: classes ? ["expired", "danger", "warn"].find((level) => classes.contains("timer-" + level)) || "" : ""};
    },

    /** The question box asks only when it says something or has a button; a question in a dialog leaves it empty. */
    asked: (ui) => (ui.alertText != null && ui.alertText.text().trim() !== "") || (ui.alertButtons != null && ui.alertButtons.children().length > 0),

    /** A folded series of the log says it all in its first line. */
    lastLine: function (ui) {
        const line = TableModel.logLines(ui, 1)[0], folded = line ? line.querySelector("summary") : null;
        return line ? (folded || line).textContent : "";
    },

    /** The last lines of the game's log, the newest last. The log grows all game long, so it is read from its end. */
    logLines: function (ui, most) {
        const found = [], log = ui.chatBox ? ui.chatBox.chatMessagesDiv[0] : null;
        for (let line = log ? log.lastElementChild : null; line && found.length < most; line = line.previousElementSibling)
            if (line.classList.contains("gameMessage"))
                found.unshift(line);
        return found;
    },

    /**
     * A Podrace with more than two players: everybody's total, the highest first; whose control phase brings the next race
     * destiny, the winner and who loses to them, as far as the server says it (docs/multiplayer.md). Null without a race.
     */
    race: function (ui, players) {
        if (!players.some((p) => p.race !== ""))
            return null;
        const sent = ui.lastGameStats ? ui.lastGameStats.getElementsByTagName("podrace")[0] : null;
        const list = (name) => ((sent && sent.getAttribute(name)) || "").split(",").filter(Boolean);
        const racers = list("racers"), named = (name) => players.filter((p) => list(name).indexOf(p.id) >= 0);
        return {
            racers: players.filter((p) => racers.length ? racers.indexOf(p.id) >= 0 : Number(p.race) > 0).sort((a, b) => Number(b.race) - Number(a.race) || a.index - b.index),
            next: named("controlOf"), winners: named("winner"), losers: named("losers")
        };
    },

    /** When the game asks me (passing.js), as plain values; null where the server has said nothing, and once I am out. */
    passing: function (ui, model) {
        const passing = ui.passing, state = passing && passing.state, me = model.players.find((p) => p.mine);
        if (!state || ui.replayMode || model.spectator || model.result || !me || me.gone)
            return null;
        return {
            words: passing.words(me.turn), preset: state.preset, presets: passing.PRESETS, until: passing.isPassing() ? state.until : "NONE", next: state.next === true, on: passing.isOn(),
            count: state.passedCount || 0, passed: passing.passed(), cards: state.cards || [], marks: (state.cards || []).reduce((all, c) => { all[c.card] = c.value; return all; }, {})
        };
    },

    /** The original's small window (yes or no, a number, a list) is open. It stands where the question box is. */
    boxed: (ui) => !!ui.smallDialog && ui.smallDialog.dialog("isOpen") === true,

    /**
     * The players to choose from while the original's dialog asks which player (which opponent to battle, to drain, ...),
     * or null. Any question whose every answer is a player of this game is one.
     */
    playerChoice: function (ui) {
        const answers = TableModel.playerAnswers(ui).map((answer) => answer.player);
        return answers.length > 1 && answers.every((id) => ui.allPlayerIds.indexOf(id) >= 0) ? answers : null;
    },

    /**
     * The two questions about a battle with several players (docs/multiplayer.md), or null:
     * kind "battle": whom to battle, one, some or all; options [{players: [ids]}], an empty one is Cancel;
     * kind "join": whether to help somebody; options [{label, side}], attackers and defenders are the sides so far.
     */
    battleChoice: function (ui) {
        const answers = TableModel.playerAnswers(ui), decision = answers.length ? ui.smallDialog.data("decision") : null;
        if (!decision)
            return null;
        const values = {};
        Array.from(decision.getElementsByTagName("parameter")).forEach((p) => (values[p.getAttribute("name")] = values[p.getAttribute("name")] || []).push(p.getAttribute("value")));
        const results = values.results || [], kind = (values.choose || [])[0], list = (text) => (text || "").split(",").filter(Boolean);
        // The dialog may show another question by now
        if ((kind !== "battle" && kind !== "join") || results.length !== answers.length || results.some((r, i) => r.trim() !== answers[i].player))
            return null;
        return {
            key: decision.getAttribute("id") + " " + decision.getAttribute("text"), kind: kind, locationIndex: Number((values.locationIndex || [])[0]),
            attackers: list((values.attackers || [])[0]), defenders: list((values.defenders || [])[0]),
            options: results.map((label, i) => ({label: label, players: list((values.players || [])[i]), side: (values.side || [])[i] || ""}))
        };
    },

    /** What that dialog asks, as its own nodes in html: the words and the links to cards before its answers. */
    choiceText: function (ui) {
        const dialog = ui.smallDialog && ui.smallDialog[0];
        if (!dialog || !dialog.childNodes)
            return "";
        const html = [];
        for (const node of Array.from(dialog.childNodes)) {
            if (/^(SELECT|BUTTON|BR)$/.test(node.nodeName))
                break;
            html.push(node.nodeType === 1 ? node.outerHTML : $("<i></i>").text(node.textContent).html());
        }
        return html.join("");
    },

    /** The answers in that dialog: options of its list, or its buttons. */
    playerAnswers: function (ui) {
        const dialog = ui.smallDialog && ui.smallDialog[0];
        if (!dialog || ui.allPlayerIds.length <= 2 || !ui.smallDialog.dialog("isOpen"))
            return [];
        const options = Array.from(dialog.querySelectorAll("#multipleChoiceDecision option"));
        return (options.length ? options : Array.from(dialog.querySelectorAll("button"))).map((element) => ({player: element.textContent.trim(), element: element}));
    },

    card: function (entry) {
        const card = entry.card, classes = entry.element.classList;
        return {
            id: card.cardId, blueprintId: card.bareBlueprint, owner: card.owner, zone: card.zone,
            image: card.getTableImageUrl(), foil: card.foil === true, large: card.large === true, text: card.testingText,
            faceDown: /^-1_/.test(card.bareBlueprint) || card.zone === "STACKED_FACE_DOWN",
            horizontal: card.horizontal === true || card.horizontal === "true",
            state: classes.contains("selectedCard") ? "picked"
                : classes.contains("selectableCard") || classes.contains("actionableCard") ? "can"
                : classes.contains("actionableCardSilent") ? "quiet" : "",
            // The original flashes the border of a card whose text is used now
            lit: entry.element.querySelector != null && entry.element.querySelector(".highlightBorderOverlay") != null,
            sideways: card.onSide === true, inverted: card.upsideDown === true,
            // A game recorded before the server sent the words has only these three marks
            notes: entry.known ? entry.states || [] : [card.frozen === true && "Frozen", card.suspended === true && "Suspended", card.collapsed === true && "Collapsed"].filter(Boolean),
            inBattle: card.inBattle === true, attacking: card.attackingInAttack === true, defending: card.defendingInAttack === true,
            inDuel: card.inDuelOrLightsaberCombat === true
        };
    },

    // ---- seats

    /**
     * What the server says about each seat, with more than two players: every <playerZones name="..."> of the last GS
     * event carries that player's numbers, and every <powerAtLocations name="..."> their power at each location.
     * With two players this is null and the original's elements are read instead.
     */
    seatStats: function (ui) {
        if (ui.allPlayerIds.length <= 2)
            return null;
        const event = ui.lastGameStats;
        return event ? {players: TableModel.zones(event), power: TableModel.zones(event, "powerAtLocations")} : {players: {}, power: {}};
    },

    /** A number the server sends as -1 (or not at all) does not apply now. */
    number: (value) => value == null || value === "" || Number(value) === -1 ? "" : value,

    /** As number, for the counts where nothing left is 0. */
    count: (value) => value == null || Number(value) <= 0 ? "" : value,

    /**
     * Players in seat order. `near` is my side of the table: me and my team. Without teams from the server everybody
     * plays for themselves.
     */
    players: function (ui, stats) {
        const teams = (ui.playerTeams || "").split(",");
        const known = teams.length === ui.allPlayerIds.length;
        const sides = (ui.playerSides || "").split(",");
        const players = ui.allPlayerIds.map((id, index) => {
            const player = TableModel.player(ui, id, index, stats);
            player.team = known ? teams[index] : String(index);
            player.deck = {DARK: "Dark", LIGHT: "Light"}[sides[index]] || "";
            return player;
        });
        const me = players.find((p) => p.mine);
        players.forEach((p) => p.near = p.mine || (me != null && p.team === me.team));
        // With teams of several: the name the hall gives them; mine is mine
        const teamed = players.length > 2 && players.some((p) => players.some((q) => q !== p && q.team === p.team));
        players.forEach((p) => p.teamName = !teamed ? "" : p.near && ui.spectatorMode !== true ? "Your team" : "Team " + (Number(p.team) + 1));
        return players;
    },

    player: function (ui, id, index, stats) {
        const text = (name) => $("#" + name + index).text();
        const own = stats && (stats.players[id] || {});
        return {
            id: id, index: index, number: index + 1, name: playerNameText(id), title: (ui.playerTitles || {})[id] || "", mat: (ui.playerMats || {})[id] || "", shelf: (ui.playerShelves || {})[id] || "", mine: id === TableModel.viewer(ui), turn: id === ui.currentPlayerId,
            handSize: own ? own.HAND || "0" : text("hand"),
            generation: own ? TableModel.number(own.forceGeneration) : text("forceGeneration"),
            outOfPlay: own ? own.OUT_OF_PLAY || "0" : text("outOfPlay"),
            race: own ? TableModel.number(own.raceTotal) : TableModel.styled("raceTotal", index),
            politics: own ? TableModel.number(own.politicsTotal) : TableModel.styled("politicsTotal", index),
            sabaccHand: own ? own.SABACC_HAND || "0" : text("sabaccHand"),
            clock: ui.playNowMode ? {text: "", level: ""} : TableModel.clock("#clock" + index),
            frozen: (own || (ui.lastGameStats ? TableModel.zones(ui.lastGameStats)[id] : null) || {}).FROZEN_PILE || "", gone: own ? own.outOfGame === "true" : false,
            side: [], piles: {}
        };
    },

    // Race and politics totals: the original shows their box only while they count
    styled: function (name, index) {
        const box = $("#" + name + index);
        return box[0] && box[0].style.display && box[0].style.display !== "none" ? box.text() : "";
    },

    pileCount: function (entry, player, stats, ui) {
        const zone = TableModel.PILE_COUNTS[TableModel.PILES[entry.card.zone]];
        if (stats)
            return zone ? (stats.players[player.id] || {})[zone] || "" : "";
        // The original writes the number on a new top card only with the next statistics; until then the last ones count
        return $("> .cardPileCount", entry.element).text() || (zone && ui.lastGameStats ? (TableModel.zones(ui.lastGameStats)[player.id] || {})[zone] || "" : "");
    },

    /** The attributes of every element with this name in a statistics event, by the player they are of. */
    zones: function (event, tag) {
        const all = {};
        Array.from(event.getElementsByTagName(tag || "playerZones")).forEach((element) => {
            const values = all[element.getAttribute("name")] = {};
            Array.from(element.attributes).forEach((a) => values[a.name] = a.value);
        });
        return all;
    },

    shown: (div) => div != null && div[0] != null && div[0].style.visibility !== "hidden" ? div.text() : "",

    /** The original names its two sides dark (first seat) and light (second seat), whatever the players play. */
    sideOf: (player) => player.index === 0 ? "dark" : "light",

    // ---- locations and fights

    location: function (ui, div, index, players, stats) {
        const power = (player) => stats ? TableModel.number((stats.power[player.id] || {})["locationIndex" + index])
            : TableModel.shown(ui[TableModel.sideOf(player) + "PowerAtLocationDivs"][index]);
        const at = (value) => value != null && Number(value) === index;
        return {
            index: index, system: div.data("systemName") || "", cards: [],
            groups: TableModel.seated(players).map((player) => ({player: player, near: player.near, cards: [], power: power(player)})),
            fight: at(ui.duelOrLightsaberCombatLocationIndex) ? TableModel.duelName(ui) : at(ui.battleLocationIndex) ? "Battle" : at(ui.attackLocationIndex) ? "Attack" : ""
        };
    },

    /** Me, my team, then the opponents, team by team, each in seat order. */
    seated: (players) => players.filter((p) => p.mine).concat(players.filter((p) => p.near && !p.mine), players.filter((p) => !p.near).sort((a, b) => Number(a.team) - Number(b.team) || a.index - b.index)),

    // The original marks lightsaber combat only by the color of its frame.
    duelName: function (ui) {
        const frame = ui.duelOrLightsaberCombatGroupDiv, color = frame && frame[0] ? frame[0].style.borderColor || "" : "";
        return /7200ff|114, 0, 255/i.test(color) ? "Lightsaber combat" : "Duel";
    },

    /**
     * The fight on now, or null: {kind, index, sides: [far, near]}. A side has the player, their numbers, the cards that
     * take part and the ones at the location that do not. A duel during a battle is the fight; the battle waits.
     */
    fight: function (ui, model, stats) {
        const has = (index) => index != null && model.locations[Number(index)] != null;
        const side = (player, values) => Object.assign({player: player, cards: [], aside: []}, values);
        const own = (player) => stats && (stats.players[player.id] || {});
        const div = (player, name) => TableModel.shown(ui[TableModel.sideOf(player) + name]);
        const plain = (text) => String(text || "").replace(/^\+/, "");

        if (ui.showSabaccHand || ui.showRevealedSabaccHands) {
            const revealed = ui.showRevealedSabaccHands === true;
            const total = (player) => stats ? (own(player).sabaccTotal === "-2" ? "?" : TableModel.number(own(player).sabaccTotal))
                : TableModel.shown(ui[TableModel.sideOf(player) + (revealed ? "Revealed" : "") + "SabaccHandTotal"]);
            const sides = TableModel.seated(model.players).reverse().map((p) => side(p, {total: total(p), held: p.sabaccHand}));
            model.sabacc.forEach((card) => (sides.find((s) => s.player.id === card.owner) || sides[0]).cards.push(card));
            // Both players stay on the panel from the start; with more than two, those who have a hand
            const holding = sides.filter((s) => s.cards.length || Number(s.held) > 0 || (s.total !== "" && s.total !== "0"));
            const playing = !stats ? sides : holding.length ? holding : sides.filter((s) => s.total !== "");
            model.sabacc = [];
            return {kind: "Sabacc", index: null, revealed: revealed, sides: playing};
        }

        let kind, index, takesPart, values;
        if (has(ui.duelOrLightsaberCombatLocationIndex)) {
            index = Number(ui.duelOrLightsaberCombatLocationIndex);
            kind = TableModel.duelName(ui);
            takesPart = (card) => card.inDuel;
            values = (p) => stats ? {total: TableModel.number(own(p).duelOrLightsaberCombatTotal), draws: TableModel.count(own(p).duelOrLightsaberCombatNumDestiny)}
                : {total: div(p, "DuelOrLightsaberCombatTotalDiv"), draws: plain(div(p, "DuelOrLightsaberCombatNumDestinyDiv"))};
        } else if (has(ui.battleLocationIndex)) {
            index = Number(ui.battleLocationIndex);
            kind = "Battle";
            takesPart = (card) => card.inBattle;
            values = (p) => stats ? {
                role: {attacker: "Attacker", defender: "Defender"}[own(p).battleRole] || "",
                total: TableModel.number(own(p).battlePower), draws: TableModel.count(own(p).battleNumBattleDestiny), toPower: TableModel.count(own(p).battleNumDestinyToPower),
                toAttrition: TableModel.count(own(p).battleNumDestinyToAttrition), damage: TableModel.count(own(p).battleDamageRemaining),
                attrition: TableModel.count(own(p).battleAttritionRemaining), immune: own(p).immuneToRemainingAttrition === "true"
            } : {
                total: div(p, "BattlePowerDiv"), draws: plain(div(p, "BattleNumBattleDestinyDiv")), toPower: plain(div(p, "BattleNumDestinyToPowerDiv")),
                toAttrition: plain(div(p, "BattleNumDestinyToAttritionDiv")), damage: div(p, "BattleDamageRemainingDiv"), attrition: div(p, "BattleAttritionRemainingDiv"),
                immune: TableModel.immune(ui[TableModel.sideOf(p) + "BattleAttritionRemainingDiv"])
            };
        } else if (has(ui.attackLocationIndex)) {
            index = Number(ui.attackLocationIndex);
            return TableModel.attack(ui, model, index);
        } else
            return null;

        const groups = model.locations[index].groups;
        const battle = kind === "Battle" && stats ? TableModel.battleSides(ui) : null;
        if (battle)
            return TableModel.sidesOfSeveral(model, groups, battle, own, takesPart, index);

        // In a game of more than two the fight is between the players with cards or numbers in it
        const sides = groups.map((g) => {
            const s = side(g.player, values(g.player));
            g.cards.forEach((card) => (takesPart(card) ? s.cards : s.aside).push(card));
            return s;
        });
        const inIt = (s) => s.cards.length > 0 || s.total !== "" || model.players.length <= 2;
        const fighting = sides.filter(inIt);
        const rest = sides.filter((s) => !inIt(s) && s.aside.length > 0);
        return {kind: kind, index: index, sides: fighting.reverse(), rest: rest};
    },

    /** The sides of a battle with several players: [{side, players, joined, ...}] as sent, or null. */
    battleSides: function (ui) {
        const sides = Array.from(ui.lastGameStats.getElementsByTagName("battleSide")).map((element) => {
            const side = {};
            Array.from(element.attributes).forEach((a) => side[a.name] = a.value);
            ["players", "joined", "acted", "passed"].forEach((name) => side[name] = (side[name] || "").split(",").filter(Boolean));
            return side;
        });
        return sides.length === 2 ? sides : null;
    },

    /** Each side has its totals and its players, `parties`, with their cards, their part of the power and their own share to settle. */
    sidesOfSeveral: function (model, groups, battle, own, takesPart, index) {
        const sides = battle.map((sent) => {
            const parties = sent.players.map((id) => model.players.find((p) => p.id === id)).filter(Boolean).map((player) => {
                const party = {
                    player: player, cards: [], aside: [], joined: sent.joined.indexOf(player.id) >= 0,
                    turn: sent.turn === player.id ? "turn" : sent.acted.indexOf(player.id) >= 0 ? "acted" : sent.passed.indexOf(player.id) >= 0 ? "passed" : "",
                    power: TableModel.number(own(player).battlePower), added: TableModel.count(own(player).addedBattleDestiny)
                };
                (groups.find((g) => g.player === player) || {cards: []}).cards.forEach((card) => (takesPart(card) ? party.cards : party.aside).push(card));
                if (!party.cards.length && party.power === "") party.power = "0"; // all lost: no empty box
                return party;
            });
            return {
                player: null, role: sent.side === "attackers" ? "Attackers" : "Defenders", parties: parties, go: sent.go === "true",
                cards: [].concat(...parties.map((p) => p.cards)), aside: [].concat(...parties.map((p) => p.aside)),
                damage: TableModel.count(sent.battleDamageRemaining), attrition: TableModel.count(sent.battleAttritionRemaining), immune: sent.immuneToRemainingAttrition === "true",
                total: TableModel.number(sent.power), draws: TableModel.count(sent.numBattleDestiny), toPower: TableModel.count(sent.numDestinyToPower), toAttrition: TableModel.count(sent.numDestinyToAttrition)
            };
        });
        sides.forEach((side) => { if (!side.cards.length && side.total === "") side.total = "0"; });
        const has = (side, test) => side.parties.some((p) => test(p.player));
        // My side is the last; somebody who is in neither sees the attackers there
        const mine = sides.find((s) => has(s, (p) => p.mine)) || sides.find((s) => has(s, (p) => p.near)) || sides[0];
        const rest = groups.filter((g) => g.cards.length && !sides.some((s) => has(s, (p) => p === g.player))).map((g) => ({player: g.player, cards: [], aside: g.cards}));
        return {kind: "Battle", index: index, several: true, sides: [sides.find((s) => s !== mine), mine], rest: rest};
    },

    immune: (div) => div != null && div[0] != null && /ffcc00|255, 204, 0/i.test(div[0].style.backgroundColor || ""),

    /** Creatures attack and are attacked, so a side can have no player's cards of its own; both can be one player's. */
    attack: function (ui, model, index) {
        const sideFor = (id, name, takesPart) => ({
            player: model.players.find((p) => p.id === id) || null, role: name === "attacking" ? "Attacking" : "Defending",
            total: TableModel.shown(ui[name + "PowerOrFerocityInAttackDiv"]), draws: TableModel.shown(ui[name + "NumDestinyInAttackDiv"]).replace(/^\+/, ""),
            cards: [], aside: [], takesPart: takesPart
        });
        const attacking = sideFor(ui.playerIdAttacking, "attacking", (c) => c.attacking);
        const defending = sideFor(ui.playerIdDefending, "defending", (c) => c.defending);
        const rest = [];
        model.locations[index].groups.forEach((g) => g.cards.forEach((card) => {
            const side = attacking.takesPart(card) ? attacking : defending.takesPart(card) ? defending : null;
            if (side)
                side.cards.push(card);
            else {
                let aside = rest.find((s) => s.player === g.player);
                if (!aside) rest.push(aside = {player: g.player, cards: [], aside: []});
                aside.aside.push(card);
            }
        }));
        const meLast = attacking.player && attacking.player.near ? [defending, attacking] : [attacking, defending];
        meLast.forEach((s) => delete s.takesPart);
        return {kind: "Attack", index: index, sides: meLast, rest: rest};
    },

    /** Ids of every card in the model, once per place it is drawn: the tests check it against the original. */
    everyCard: function (model) {
        const result = [];
        const add = (card) => { result.push(card); (card.attached || []).forEach((a) => result.push(a)); };
        model.players.forEach((p) => { p.side.forEach(add); Object.keys(p.piles).forEach((k) => add(p.piles[k])); });
        model.locations.forEach((l) => { l.cards.forEach(add); l.groups.forEach((g) => g.cards.forEach(add)); });
        if (model.fight && model.fight.kind === "Sabacc")
            model.fight.sides.forEach((s) => s.cards.forEach(add));
        [model.hand, model.otherHand || [], model.extra, model.sabacc, model.other].forEach((list) => list.forEach(add));
        return result;
    },

    ids: (model) => TableModel.everyCard(model).map((c) => c.id)
};
