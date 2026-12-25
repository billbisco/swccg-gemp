package com.gempukku.swccgo.logic.timing.results;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.EffectResult;

/**
 * The effect result that is emitted once after a player retrieved Force, when all cards of that retrieval were retrieved.
 */
public class ForceRetrievalCompletedResult extends EffectResult {
    private final int _amount;

    /**
     * Creates an effect result that is emitted once after a player retrieved Force.
     * @param playerId the player
     * @param amount the number of cards retrieved
     */
    public ForceRetrievalCompletedResult(String playerId, int amount) {
        super(Type.FORCE_RETRIEVAL_COMPLETED, playerId);
        _amount = amount;
    }

    /**
     * Gets the number of cards retrieved.
     * @return the number of cards
     */
    public int getAmountOfForceRetrieved() {
        return _amount;
    }

    /**
     * Gets the text to show to describe the effect result.
     * @param game the game
     * @return the text
     */
    @Override
    public String getText(SwccgGame game) {
        return "Just retrieved " + _amount + " Force";
    }
}
