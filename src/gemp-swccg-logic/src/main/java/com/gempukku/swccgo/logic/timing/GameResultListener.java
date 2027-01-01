package com.gempukku.swccgo.logic.timing;

import com.gempukku.swccgo.game.seats.SeatPlan;

import java.util.List;
import java.util.Map;

/**
 * The interface that defines the methods that game results listeners much implement.
 */
public interface GameResultListener {

    /**
     * This method is called when the game is finished.
     * @param winnerPlayerId the winning player
     * @param winReason the winning reason
     * @param loserPlayerIdsWithReasons losing players
     * @param winnerSide the side of the Force that won
     * @param loserSide the side of the Force that lost
     */
    void gameFinished(String winnerPlayerId, String winReason, Map<String, String> loserPlayerIdsWithReasons, String winnerSide, String loserSide);

    /**
     * This method is called instead of gameFinished when a game for more than two players is finished.
     * @param seatPlan who sat where
     * @param winners everyone on the winning team, players still in the game first
     * @param winReason the winning reason
     * @param losersWithReasons everyone else, in the order they went out
     */
    default void gameFinishedForSeats(SeatPlan seatPlan, List<String> winners, String winReason, Map<String, String> losersWithReasons) {
    }

    /**
     * This method is called when the game is canceled.
     */
    void gameCancelled();
}
