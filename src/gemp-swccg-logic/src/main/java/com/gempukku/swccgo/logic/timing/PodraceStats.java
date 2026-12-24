package com.gempukku.swccgo.logic.timing;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A Podrace with more than two players, for the game page (docs/multiplayer.md); the totals are in {@link SeatStats}.
 *
 * @param racers who has a Podracer or race destiny
 * @param controlOf in whose control phase everybody draws race destiny; null when the race is being finished
 * @param winner null until the race is being finished
 * @param losers nobody until they are known
 */
public record PodraceStats(List<String> racers, String controlOf, String winner, List<String> losers) {

    /** Null without a Podrace, and in a game for two players. */
    static PodraceStats of(SwccgGame game) {
        GameState gameState = game.getGameState();
        PhysicalCard card = gameState.getPodraceInitiatedByCard();
        if (gameState.getSeatsInPlay() == null || card == null)
            return null;
        List<String> racers = new ArrayList<>();
        for (String player : gameState.getSeatsInPlay().getPlayersIn())
            if (!Filters.filterStacked(game, Filters.and(Filters.raceDestiny, Filters.owner(player))).isEmpty()
                    || !Filters.filterAllOnTable(game, Filters.and(Filters.Podracer, Filters.owner(player))).isEmpty())
                racers.add(player);
        if (gameState.isPodraceFinishing()) {
            String winner = gameState.getPodraceWinner();
            List<String> losers = !gameState.isPodraceLoserKnown() || gameState.getPodraceLoser() == null ? Collections.emptyList()
                    : gameState.getSeatsInPlay().isEverybodyElseLosesPodrace() ? new ArrayList<>(gameState.getOpponents(winner)) : Collections.singletonList(gameState.getPodraceLoser());
            return new PodraceStats(racers, null, winner, losers);
        }
        // "Your control phase" on the Dark card, "opponent's" on the Light one: the next opponent after its owner
        List<String> opponents = gameState.getOpponents(card.getOwner());
        return new PodraceStats(racers, card.getBlueprint().getSide() == Side.DARK || opponents.isEmpty() ? card.getOwner() : opponents.get(0), null, Collections.emptyList());
    }
}
