package com.gempukku.swccgo.cards.conditions;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

/** With more than two players: fulfilled during the one control phase of a round in which everybody draws race destiny. */
public class PodraceControlPhaseCondition implements Condition {
    @Override
    public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
        return gameState.getCurrentPhase() == Phase.CONTROL && gameState.getCurrentPlayerId().equals(gameState.getPodraceControlOf());
    }
}
