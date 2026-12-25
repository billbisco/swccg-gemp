package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.SubAction;
import com.gempukku.swccgo.logic.timing.AbstractSubActionEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

/**
 * An effect that uses a card from hand instead of the destiny that is about to be drawn. The card becomes an unresolved
 * destiny draw (it is neither a substituted destiny nor "just drawn").
 */
public class UseCardFromHandInsteadOfDrawingDestinyEffect extends AbstractSubActionEffect {
    private PhysicalCard _card;
    private DrawDestinyEffect _drawDestinyEffect;

    /**
     * Creates an effect that uses a card from hand instead of the destiny that is about to be drawn.
     * @param action the action performing this effect
     * @param card the card from hand
     * @param drawDestinyEffect the draw destiny effect that is about to draw
     */
    public UseCardFromHandInsteadOfDrawingDestinyEffect(Action action, PhysicalCard card, DrawDestinyEffect drawDestinyEffect) {
        super(action);
        _card = card;
        _drawDestinyEffect = drawDestinyEffect;
    }

    @Override
    public boolean isPlayableInFull(SwccgGame game) {
        return true;
    }

    @Override
    protected SubAction getSubAction(SwccgGame game) {
        final SubAction subAction = new SubAction(_action);
        subAction.appendEffect(
                new PassthruEffect(subAction) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        if (_card.getZone() != Zone.HAND)
                            return;

                        GameState gameState = game.getGameState();
                        gameState.sendMessage(_action.getPerformingPlayer() + " uses " + GameUtils.getCardLink(_card) + " from hand instead of drawing "
                                + _drawDestinyEffect.getDestinyType().getHumanReadable());
                        gameState.removeCardFromZone(_card);
                        gameState.addCardToTopOfZone(_card, Zone.UNRESOLVED_DESTINY_DRAW, _drawDestinyEffect.getPlayerDrawingDestiny());
                        _drawDestinyEffect.useCardInsteadOfDraw(_card);

                        // Ask the owner to choose the destiny value (if multiple exist)
                        subAction.appendEffect(
                                new RefreshPrintedDestinyValuesEffect(subAction, _card) {
                                    @Override
                                    protected void refreshedPrintedDestinyValues() {
                                    }
                                });
                    }
                }
        );
        return subAction;
    }

    @Override
    protected boolean wasActionCarriedOut() {
        return _drawDestinyEffect.isCardUsedInsteadOfDraw();
    }
}
