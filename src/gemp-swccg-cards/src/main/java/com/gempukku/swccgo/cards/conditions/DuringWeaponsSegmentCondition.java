package com.gempukku.swccgo.cards.conditions;

import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

/**
 * A condition that is fulfilled during the weapons segment of a battle, wherever the battle is.
 */
public class DuringWeaponsSegmentCondition implements Condition {
    @Override
    public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
        return gameState.isDuringBattle() && !gameState.getBattleState().isReachedPowerSegment();
    }
}
