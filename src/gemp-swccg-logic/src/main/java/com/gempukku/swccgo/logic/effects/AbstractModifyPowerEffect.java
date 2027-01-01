package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.SubAction;
import com.gempukku.swccgo.logic.timing.AbstractSubActionEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.timing.results.AboutToModifyPowerResult;

import java.util.Collections;

/**
 * An abstract effect for an action that modifies the power of a card. Before the power is modified, cards may respond to
 * the attempt (and prevent it).
 */
public abstract class AbstractModifyPowerEffect extends AbstractSubActionEffect implements PreventableCardEffect {
    protected final PhysicalCard _cardToModify;
    private boolean _prevented;

    /**
     * Creates an effect that modifies the power of a card.
     * @param action the action performing this effect
     * @param cardToModify the card whose power is modified
     */
    protected AbstractModifyPowerEffect(Action action, PhysicalCard cardToModify) {
        super(action);
        _cardToModify = cardToModify;
    }

    /**
     * Modifies the power. Only called if the attempt was not prevented.
     * @param game the game
     */
    protected abstract void doPlayEffect(SwccgGame game);

    @Override
    public boolean isPlayableInFull(SwccgGame game) {
        return true;
    }

    @Override
    protected SubAction getSubAction(SwccgGame game) {
        final SubAction subAction = new SubAction(_action);
        subAction.appendEffect(
                new TriggeringResultsEffect(subAction, Collections.singletonList(
                        new AboutToModifyPowerResult(subAction, _cardToModify, this))));
        subAction.appendEffect(
                new PassthruEffect(subAction) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        if (!_prevented) {
                            AbstractModifyPowerEffect.this.doPlayEffect(game);
                        }
                    }
                });
        return subAction;
    }

    @Override
    protected boolean wasActionCarriedOut() {
        return !_prevented;
    }

    @Override
    public void preventEffectOnCard(PhysicalCard card) {
        if (card != null && card.getCardId() == _cardToModify.getCardId()) {
            _prevented = true;
        }
    }

    @Override
    public boolean isEffectOnCardPrevented(PhysicalCard card) {
        return _prevented && card != null && card.getCardId() == _cardToModify.getCardId();
    }
}
