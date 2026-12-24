package com.gempukku.swccgo.cards.evaluators;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.evaluators.BaseEvaluator;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

/**
 * An evaluator that returns the number of cards in the specified player's hand.
 */
public class HandSizeEvaluator extends BaseEvaluator {
    private String _playerId;
    private Side _side;

    /**
     * Creates an evaluator that returns the number of cards in the specified player's hand.
     * @param playerId the player
     */
    public HandSizeEvaluator(String playerId) {
        _playerId = playerId;
    }

    /**
     * Creates an evaluator that returns the number of cards in the hands of all players of a side.
     * @param side the side of the players' decks
     */
    public HandSizeEvaluator(Side side) {
        _side = side;
    }

    @Override
    public float evaluateExpression(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard self) {
        if (_side != null)
            return gameState.getCardsInHandsOfSide(_side);
        return gameState.getHand(_playerId).size();
    }
}
