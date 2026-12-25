package com.gempukku.swccgo.cards.effects;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.AbstractGameTextAction;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;

/**
 * Scrambled Transmission (V): "Once per turn, may ... peek at a card placed face down by You're A Slave?".
 * Called from You're A Slave? (12_180 back) between placing the card and its opponent's choice, the only time the card
 * lies face down.
 */
public class ScrambledTransmissionPeek {

    private ScrambledTransmissionPeek() {
    }

    public static void offer(final AbstractGameTextAction action, final SwccgGame game, final PhysicalCard youreASlave, final String opponent, final PhysicalCard card) {
        if (!GameConditions.hasGameTextModification(game, youreASlave, ModifyGameTextType.SCRAMBLED_TRANSMISSION_V__MAY_PEEK_AT_CARD_PLACED_BY_YOURE_A_SLAVE))
            return;
        final GameTextActionId actionId = GameTextActionId.OVS__SCRAMBLED_TRANSMISSION__ONCE_PER_TURN;
        final PhysicalCard transmission = Filters.findFirstActive(game, null, Filters.and(Filters.owner(opponent), Filters.title(Title.Scrambled_Transmission)));
        if (transmission == null || !GameConditions.isOncePerTurn(game, transmission, opponent, transmission.getCardId(), actionId))
            return;

        action.appendEffect(
                new PlayoutDecisionEffect(action, opponent,
                        new YesNoDecision("Use " + GameUtils.getCardLink(transmission) + " to peek at the card placed face down?") {
                            @Override
                            protected void yes() {
                                game.getModifiersQuerying().getUntilEndOfTurnLimitCounter(transmission, opponent, transmission.getCardId(), actionId).incrementToLimit(1, 1);
                                action.insertEffect(
                                        new PeekAtCardEffect(action, opponent, card));
                            }
                        }));
    }
}
