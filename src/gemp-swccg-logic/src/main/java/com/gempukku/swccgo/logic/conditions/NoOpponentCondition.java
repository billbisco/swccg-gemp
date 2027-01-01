package com.gempukku.swccgo.logic.conditions;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * A condition for "unless opponent..." and "if opponent does not...": fulfilled when the included condition is not
 * fulfilled for any opponent who is in the game.
 */
public class NoOpponentCondition implements Condition {
    private Map<String, Condition> _conditionOfOpponent = new LinkedHashMap<String, Condition>();
    private String _playerId;

    /**
     * Creates a condition that is fulfilled when a condition is not fulfilled for any opponent.
     * @param game the game
     * @param playerId the player whose opponents are meant
     * @param conditionOfOpponent makes the condition for an opponent
     */
    public NoOpponentCondition(SwccgGame game, String playerId, Function<String, Condition> conditionOfOpponent) {
        _playerId = playerId;
        for (String opponent : game.getGameState().getOpponents(playerId))
            _conditionOfOpponent.put(opponent, conditionOfOpponent.apply(opponent));
    }

    @Override
    public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
        for (String opponent : gameState.getOpponents(_playerId)) {
            Condition condition = _conditionOfOpponent.get(opponent);
            if (condition != null && condition.isFulfilled(gameState, modifiersQuerying))
                return false;
        }
        return true;
    }
}
