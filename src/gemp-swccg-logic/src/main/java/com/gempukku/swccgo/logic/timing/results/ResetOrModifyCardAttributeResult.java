package com.gempukku.swccgo.logic.timing.results;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.timing.EffectResult;

/**
 * The effect result that is emitted when an attribute value (power, forfeit, hyperspeed, etc.) of a card is reset or modified by an action.
 */
public class ResetOrModifyCardAttributeResult extends EffectResult {
    private PhysicalCard _card;
    private boolean _powerReduced;

    /**
     * Creates an effect result that is emitted when an attribute value (power, forfeit, hyperspeed, etc.) of a card is
     * reset or modified by an action.
     * @param performingPlayer the player that performed the action
     * @param card the card whose attribute value was reset or modified
     */
    public ResetOrModifyCardAttributeResult(String performingPlayer, PhysicalCard card) {
        super(Type.ATTRIBUTE_RESET_OR_MODIFIED, performingPlayer);
        _card = card;
    }

    /**
     * Gets the card whose attribute was reset or modified.
     * @return the card
     */
    public PhysicalCard getCard() {
        return _card;
    }

    /**
     * Marks that the attribute, or one of the attributes, is the power of the card, and that it was reduced or reset.
     * @return this result
     */
    public ResetOrModifyCardAttributeResult ofReducedPower() {
        _powerReduced = true;
        return this;
    }

    /**
     * Determines if the power of the card was reduced or reset (other attributes may have changed with it).
     * @return true or false
     */
    public boolean isOfReducedPower() {
        return _powerReduced;
    }
}
