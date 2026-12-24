package com.gempukku.swccgo.logic.timing.rules;

import com.gempukku.swccgo.game.AbstractActionProxy;
import com.gempukku.swccgo.game.ActionsEnvironment;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredRuleTriggerAction;
import com.gempukku.swccgo.logic.actions.TriggerAction;
import com.gempukku.swccgo.logic.effects.TurnOverLostPileEffect;
import com.gempukku.swccgo.logic.effects.TurnOverTopOfReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.TurnOverUsedPilesEffect;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.LinkedList;
import java.util.List;

/**
 * Enforces the effects of cards that turn over card piles.
 */
public class TurnOverCardPilesRule implements Rule {
    private ActionsEnvironment _actionsEnvironment;
    private Rule _that;

    /**
     * Creates a rule that enforces the effects of cards that turn over card piles.
     * @param actionsEnvironment the actions environment
     */
    public TurnOverCardPilesRule(ActionsEnvironment actionsEnvironment) {
        _actionsEnvironment = actionsEnvironment;
        _that = this;
    }

    public void applyRule() {
        _actionsEnvironment.addUntilEndOfGameActionProxy(
                new AbstractActionProxy() {
                    @Override
                    public List<TriggerAction> getRequiredAfterTriggers(SwccgGame game, EffectResult effectResult) {
                        // Check condition(s)
                        if (TriggerConditions.isTableChanged(game, effectResult)) {

                            List<TriggerAction> triggerActions = new LinkedList<TriggerAction>();

                            GameState gameState = game.getGameState();
                            ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();

                            // Used Piles (check if should be turned over)
                            boolean usedPilesShouldBeTurnedOver = modifiersQuerying.hasFlagActive(gameState, ModifierFlag.USED_PILES_FACE_UP);
                            if (usedPilesShouldBeTurnedOver != gameState.isUsedPilesTurnedOver()) {

                                RequiredRuleTriggerAction action = new RequiredRuleTriggerAction(_that, null);
                                action.setSingletonTrigger(true);
                                action.setText("Turn over Used Piles");
                                // Perform result(s)
                                action.appendEffect(
                                        new TurnOverUsedPilesEffect(action, usedPilesShouldBeTurnedOver));
                                triggerActions.add(action);
                            }

                            // Lose Piles (check if should be turned over)
                            for (String player : gameState.getSeatedPlayers()) {
                                boolean lostPileShouldBeTurnedOver = modifiersQuerying.hasFlagActive(gameState, ModifierFlag.LOST_PILE_FACE_DOWN, player);
                                if (lostPileShouldBeTurnedOver != gameState.isLostPileTurnedOver(player)) {

                                    RequiredRuleTriggerAction action = new RequiredRuleTriggerAction(_that, null);
                                    action.setSingletonTrigger(true);
                                    action.setText("Turn over " + player + "'s Lost Pile");
                                    // Perform result(s)
                                    action.appendEffect(
                                            new TurnOverLostPileEffect(action, player, lostPileShouldBeTurnedOver));
                                    triggerActions.add(action);
                                }
                            }

                            // Reserve Decks (check if top card should be revealed
                            for (String player : gameState.getSeatedPlayers()) {
                                boolean topOfReserveDeckShouldBeRevealed = modifiersQuerying.hasFlagActive(gameState, ModifierFlag.TOP_OF_RESERVE_DECK_REVEALED, player);
                                if (topOfReserveDeckShouldBeRevealed != gameState.isTopCardOfReserveDeckRevealed(player)) {

                                    RequiredRuleTriggerAction action = new RequiredRuleTriggerAction(_that, null);
                                    action.setSingletonTrigger(true);
                                    action.setText("Turn over top card of " + player + "'s Reserve Deck");
                                    // Perform result(s)
                                    action.appendEffect(
                                            new TurnOverTopOfReserveDeckEffect(action, player, topOfReserveDeckShouldBeRevealed));
                                    triggerActions.add(action);
                                }
                            }

                            return triggerActions;
                        }
                        return null;
                    }
                }
        );
    }
}
