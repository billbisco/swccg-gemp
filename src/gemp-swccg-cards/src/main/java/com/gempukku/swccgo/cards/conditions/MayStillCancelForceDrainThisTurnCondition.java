package com.gempukku.swccgo.cards.conditions;

import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

/**
 * A condition that is fulfilled until an Interrupt was played this turn to cancel a Force drain as the card allows
 * ("once per turn, you may play ... to cancel a Force drain"). Other uses of that Interrupt do not count.
 */
public class MayStillCancelForceDrainThisTurnCondition implements Condition {
    private final Integer _permSourceCardId;

    /**
     * Creates the condition.
     * @param source the card that allows the Interrupt to be played to cancel a Force drain
     */
    public MayStillCancelForceDrainThisTurnCondition(PhysicalCard source) {
        _permSourceCardId = source.getPermanentCardId();
    }

    @Override
    public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
        PhysicalCard source = gameState.findCardByPermanentId(_permSourceCardId);
        return modifiersQuerying.getUntilEndOfTurnLimitCounter(source, source.getOwner(), source.getCardId(), GameTextActionId.PLAY_INTERRUPT_TO_CANCEL_FORCE_DRAIN).getUsedLimit() < 1;
    }
}
