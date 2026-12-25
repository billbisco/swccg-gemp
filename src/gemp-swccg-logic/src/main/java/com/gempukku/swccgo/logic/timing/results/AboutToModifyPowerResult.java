package com.gempukku.swccgo.logic.timing.results;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.effects.PreventableCardEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;

/**
 * The effect result that is emitted when an action is about to modify (add to, subtract from, etc.) the power of a card.
 * It is not emitted when power is reset, since resetting a value is not modifying it, or for continuous modifiers.
 */
public class AboutToModifyPowerResult extends EffectResult {
    private PhysicalCard _card;
    private PreventableCardEffect _effect;

    /**
     * Creates an effect result that is emitted when an action is about to modify the power of a card.
     * @param action the action
     * @param card the card whose power is to be modified
     * @param effect the effect that can be used to prevent the power of the card from being modified
     */
    public AboutToModifyPowerResult(Action action, PhysicalCard card, PreventableCardEffect effect) {
        // A required trigger has no performing player, so the attempt is by the owner of its source card
        super(Type.ABOUT_TO_MODIFY_POWER, action.getPerformingPlayer() != null ? action.getPerformingPlayer() : action.getActionSource().getOwner());
        _card = card;
        _effect = effect;
    }

    /**
     * Gets the card whose power is to be modified.
     * @return the card
     */
    public PhysicalCard getCard() {
        return _card;
    }

    /**
     * Gets the interface that can be used to prevent the power of the card from being modified.
     * @return the interface
     */
    public PreventableCardEffect getPreventableCardEffect() {
        return _effect;
    }

    /**
     * Gets the text to show to describe the effect result.
     * @param game the game
     * @return the text
     */
    @Override
    public String getText(SwccgGame game) {
        return "About to modify power of " + GameUtils.getCardLink(_card);
    }
}
