package com.gempukku.swccgo.logic.timing.rules;

import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.AbstractActionProxy;
import com.gempukku.swccgo.game.ActionsEnvironment;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredRuleTriggerAction;
import com.gempukku.swccgo.logic.actions.TriggerAction;
import com.gempukku.swccgo.logic.effects.PlaceCardInLostPileFromTableEffect;
import com.gempukku.swccgo.logic.effects.PutStackedCardInLostPileEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

/**
 * Enforces the game rules if a player has more than one copy of a persona on table at a time.
 */
public class LoseExtraCopyIfMultipleVersionsOfPersonaRule implements Rule {
    private ActionsEnvironment _actionsEnvironment;
    private Rule _that;

    /**
     * Creates the game rules to have a player place extra copies of a persona in lost pile.
     * @param actionsEnvironment the actions environment
     */
    public LoseExtraCopyIfMultipleVersionsOfPersonaRule(ActionsEnvironment actionsEnvironment) {
        _actionsEnvironment = actionsEnvironment;
        _that = this;
    }

    public void applyRule() {
        _actionsEnvironment.addUntilEndOfGameActionProxy(
                new AbstractActionProxy() {
                    @Override
                    public List<TriggerAction> getRequiredAfterTriggers(final SwccgGame game, EffectResult effectResult) {
                        // Check condition(s)
                        SeatsInPlay seats = game.getGameState().getSeatsInPlay();
                        boolean unlimited = seats != null && seats.getUniqueCards() == SeatsInPlay.UniqueCards.UNLIMITED;
                        if (!unlimited && TriggerConditions.isTableChanged(game, effectResult)) {

                            List<TriggerAction> triggerActions = new LinkedList<TriggerAction>();

                            // Check all the cards in play to see if there are overlapping personas in one player's cards
                            for (final String playerId : game.getGameState().getSeatedPlayers()) {
                                Filter filter = Filters.and(Filters.owner(playerId), Filters.hasPersona);
                                Collection<PhysicalCard> cards = Filters.filterForUniquenessChecking(game, filter);
                                Collection<PhysicalCard> toBeLost = new LinkedList<>();
                                for(PhysicalCard card: cards) {
                                    Set<Persona> personas = game.getModifiersQuerying().getPersonas(game.getGameState(), card);
                                    for(Persona persona:personas) {
                                        if (Filters.filter(cards, game, Filters.persona(persona)).size()>1) {
                                            toBeLost.add(card);
                                        }
                                    }
                                }
                                if (!toBeLost.isEmpty()) {

                                    final RequiredRuleTriggerAction action = new RequiredRuleTriggerAction(_that);
                                    action.setText(playerId + "'s duplicated persona lost");
                                    action.setMessage(playerId + " must choose a duplicated persona to be lost");

                                    action.appendEffect(
                                            new ChooseCardEffect(action, playerId, "Choose a card with a duplicated persona to be placed in lost pile", toBeLost) {
                                                @Override
                                                protected void cardSelected(PhysicalCard selectedCard) {
                                                    if (selectedCard.getZone().isInPlay())
                                                        action.appendEffect(new PlaceCardInLostPileFromTableEffect(action, selectedCard, false, Zone.LOST_PILE, true, true));
                                                    else if (selectedCard.getZone()==Zone.STACKED)
                                                        action.appendEffect(new PutStackedCardInLostPileEffect(action, playerId, selectedCard, false));
                                                }
                                            }
                                    );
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
