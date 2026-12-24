package com.gempukku.swccgo.logic.timing;

import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.DuelState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.game.state.LightsaberCombatState;
import com.gempukku.swccgo.game.state.SabaccState;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * One player's numbers for the game page in a game with more than two players (docs/multiplayer.md). A game for two
 * players has none: its numbers are the dark and light ones of {@link GameStats}.
 *
 * @param battle only while this player is in a battle, otherwise null
 * @param duel only while this player is in a duel or lightsaber combat, otherwise null
 * @param powerAtLocations by location index; -1 where the player has nobody
 */
public record SeatStats(float forceGeneration, float raceTotal, float politicsTotal, float sabaccTotal, boolean outOfGame,
                        Battle battle, Duel duel, Map<Integer, Float> powerAtLocations) {

    /**
     * @param attacker on the side that started the battle
     * @param power with several players on a side the player's own part of it; the side's numbers are in {@link BattleSideStats}
     * @param addedBattleDestiny battle destinies that the player's own cards add to the side's, still to be drawn
     */
    public record Battle(boolean attacker, float power, int addedBattleDestiny, int numBattleDestiny, int numDestinyToPower, int numDestinyToAttrition,
                         float damageRemaining, float attritionRemaining, boolean immuneToRemainingAttrition) {
    }

    public record Duel(float total, int numDestiny) {
    }

    /** Every seat in turn order, or nothing in a game for two players. */
    static Map<String, SeatStats> ofEverySeat(SwccgGame game) {
        GameState gameState = game.getGameState();
        SeatsInPlay seats = gameState.getSeatsInPlay();
        if (seats == null)
            return Collections.emptyMap();

        Set<String> inBattle = new HashSet<>(), inDuel = new HashSet<>();
        BattleState battle = gameState.getBattleState();
        if (battle != null)
            inBattle.addAll(battle.getSides().getPlayers());
        DuelState duel = gameState.getDuelState();
        if (duel != null)
            Collections.addAll(inDuel, duel.getDarkPlayer(), duel.getLightPlayer());
        LightsaberCombatState combat = gameState.getLightsaberCombatState();
        if (combat != null)
            Collections.addAll(inDuel, combat.getDarkPlayer(), combat.getLightPlayer());

        Set<String> inSabacc = new HashSet<>();
        SabaccState sabacc = gameState.getSabaccState();
        if (sabacc != null)
            Collections.addAll(inSabacc, sabacc.getDarkPlayer(), sabacc.getLightPlayer());

        // One look at the cards in play tells who has somebody where; only those need a total
        Map<String, Set<Integer>> locationsWithCards = new HashMap<>();
        for (PhysicalCard card : Filters.filterActive(game, null, Filters.or(Filters.character, Filters.starship, Filters.vehicle))) {
            PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(gameState, card);
            if (location != null)
                locationsWithCards.computeIfAbsent(card.getOwner(), player -> new HashSet<>()).add(location.getCardId());
        }

        List<PhysicalCard> locations = gameState.getTopLocations();
        Map<String, SeatStats> all = new LinkedHashMap<>();
        for (String player : seats.getPlan().getPlayers()) {
            Set<Integer> own = locationsWithCards.getOrDefault(player, Collections.emptySet());
            Map<Integer, Float> power = new LinkedHashMap<>();
            for (PhysicalCard location : locations)
                power.put(location.getLocationZoneIndex(), own.contains(location.getCardId())
                        ? game.getModifiersQuerying().getTotalPowerAtLocation(gameState, location, player, false, false) : -1f);
            all.put(player, new SeatStats(GuiUtils.calculateForceGeneration(game, player), GuiUtils.getHighestRaceTotal(game, player),
                    GuiUtils.getPoliticsTotal(game, player), inSabacc.contains(player) ? GuiUtils.getSabaccTotal(game, player) : -1, !seats.isIn(player),
                    inBattle.contains(player) ? battleOf(game, player) : null,
                    inDuel.contains(player) ? new Duel(GuiUtils.getDuelOrLightsaberCombatTotal(game, player), GuiUtils.getNumDuelOrLightsaberCombatDestinyLeftToDraw(game, player)) : null,
                    power));
        }
        return all;
    }

    private static Battle battleOf(SwccgGame game, String player) {
        BattleState battle = game.getGameState().getBattleState();
        float power = GuiUtils.getBattleTotalPower(game, player);
        int added = 0;
        if (BattleSideStats.isWithSeveral(battle)) {
            if (power >= 0) {
                power = 0;
                for (PhysicalCard card : battle.getCardsParticipating(player))
                    power += game.getModifiersQuerying().getPower(game.getGameState(), card);
            }
            if (!battle.isBaseAttritionCalculated())
                added = Math.max(0, game.getModifiersQuerying().getNumBattleDestinyAddedBy(game.getGameState(), player));
        }
        return new Battle(battle.getSides().getAttackers().contains(player), power, added, GuiUtils.getNumBattleDestinyLeftToDraw(game, player),
                GuiUtils.getNumDestinyToTotalPowerLeftToDraw(game, player), GuiUtils.getNumDestinyToAttritionLeftToDraw(game, player),
                GuiUtils.getBattleDamageRemaining(game, player), GuiUtils.getBattleAttritionRemaining(game, player), GuiUtils.isImmuneToRemainingAttrition(game, player));
    }

    /** What somebody who may not see this player's sabacc hand gets. */
    SeatStats withoutSabaccTotal() {
        return sabaccTotal == -1 ? this
                : new SeatStats(forceGeneration, raceTotal, politicsTotal, -1, outOfGame, battle, duel, powerAtLocations);
    }
}
