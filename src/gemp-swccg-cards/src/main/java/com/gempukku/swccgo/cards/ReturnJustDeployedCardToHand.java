package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.cards.conditions.PlayersNextTurnCondition;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.AbstractActionProxy;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TriggerAction;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfPlayersNextTurnActionProxyEffect;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfPlayersNextTurnModifierEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.ReturnCardsToHandFromTableSimultaneouslyEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromHandEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToLocationFromHandEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToTargetFromHandEffect;
import com.gempukku.swccgo.logic.modifiers.DeploysFreeToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.DeploysFreeToTargetModifier;
import com.gempukku.swccgo.logic.modifiers.MayDeployFreeModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployToTargetModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * The older texts of It Can Wait and I'd Just As Soon Kiss A Wookiee (docs/legacy-versions.md "Text states"): use 3 Force
 * to return a card opponent just deployed to hand; on opponent's next turn that card must be deployed, if possible, to the
 * same location (as printed) or using the same target (Decipher Glossary 2.0), for free. During that turn the card deploys
 * free there and, while it can deploy there, nowhere else; if it is still in hand at the end of the deploy phase, it is then
 * deployed there. A card that was not at a location (e.g. an Effect on a side of the table) just deploys for free again. A
 * location is not returned.
 */
public final class ReturnJustDeployedCardToHand {
    private ReturnJustDeployedCardToHand() {
    }

    /**
     * Gets the action to return a card opponent just deployed to hand.
     * @param cardFilter the cards that may be returned
     * @param usingSameTarget true if the card must be deployed on the same target (a card it was deployed on), false if
     *                        only to the same location
     */
    public static List<PlayInterruptAction> getActions(final String playerId, final SwccgGame game, EffectResult effectResult, final PhysicalCard self, Filter cardFilter, final boolean usingSameTarget) {
        final String opponent = game.getOpponent(playerId);
        final Filter filter = Filters.and(Filters.opponents(self), Filters.not(Filters.location), cardFilter, Filters.canBeTargetedBy(self));

        // Check condition(s)
        if (TriggerConditions.justDeployed(game, effectResult, filter)
                && GameConditions.canUseForceToPlayInterrupt(game, playerId, self, 3)) {
            final PlayCardResult playCardResult = (PlayCardResult) effectResult;
            final List<PhysicalCard> cardsToReturn = new LinkedList<PhysicalCard>();
            cardsToReturn.add(playCardResult.getPlayedCard());
            PhysicalCard otherPlayedCard = playCardResult.getOtherPlayedCard();
            if (otherPlayedCard != null && filter.accepts(game, otherPlayedCard)) {
                cardsToReturn.add(otherPlayedCard);
            }
            final Map<PhysicalCard, PhysicalCard> targets = new HashMap<PhysicalCard, PhysicalCard>();
            for (PhysicalCard card : cardsToReturn) {
                // A pilot deployed simultaneously with a starship goes back to the location, as the starship does
                boolean toCard = usingSameTarget && card.getAttachedTo() != null && !cardsToReturn.contains(card.getAttachedTo());
                targets.put(card, toCard ? card.getAttachedTo() : game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card));
            }

            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            action.setText("Return " + GameUtils.getFullName(playCardResult.getPlayedCard()) + " to hand");
            action.addAnimationGroup(cardsToReturn);
            // Pay cost(s)
            action.appendCost(
                    new UseForceEffect(action, playerId, 3));
            // Allow response(s)
            action.allowResponses("Return " + GameUtils.getAppendedNames(cardsToReturn) + " to opponent's hand",
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            // Perform result(s)
                            action.appendEffect(
                                    new ReturnCardsToHandFromTableSimultaneouslyEffect(action, cardsToReturn, true));
                            for (PhysicalCard cardReturned : cardsToReturn) {
                                appendMustDeployOnNextTurn(action, game, self, opponent, cardReturned, targets.get(cardReturned));
                            }
                        }
                    }
            );
            return Collections.singletonList(action);
        }
        return null;
    }

    /**
     * Appends that the card must be deployed (if possible) to the same location or target (for free) on opponent's next turn.
     */
    private static void appendMustDeployOnNextTurn(Action action, SwccgGame game, final PhysicalCard self, final String opponent, PhysicalCard cardReturned, PhysicalCard fromTarget) {
        final int permCardId = cardReturned.getPermanentCardId();
        final Integer permTargetId = fromTarget != null ? fromTarget.getPermanentCardId() : null;
        final boolean toLocation = fromTarget != null && Filters.location.accepts(game, fromTarget);
        Filter thatCard = Filters.samePermanentCardId(cardReturned);
        Condition nextTurn = new PlayersNextTurnCondition(opponent, game);
        if (permTargetId == null) {
            action.appendEffect(
                    new AddUntilEndOfPlayersNextTurnModifierEffect(action, opponent,
                            new MayDeployFreeModifier(self, thatCard, nextTurn), null));
        }
        else {
            Filter sameTarget = Filters.samePermanentCardId(fromTarget);
            Condition whilePossible = new AndCondition(nextTurn, new CanDeployToSameTargetCondition(permCardId, sameTarget, toLocation));
            action.appendEffect(
                    new AddUntilEndOfPlayersNextTurnModifierEffect(action, opponent,
                            toLocation ? new DeploysFreeToLocationModifier(self, thatCard, nextTurn, sameTarget)
                                    : new DeploysFreeToTargetModifier(self, thatCard, nextTurn, sameTarget), null));
            action.appendEffect(
                    new AddUntilEndOfPlayersNextTurnModifierEffect(action, opponent,
                            toLocation ? new MayNotDeployToLocationModifier(self, thatCard, whilePossible, Filters.and(Filters.location, Filters.not(sameTarget)))
                                    : new MayNotDeployToTargetModifier(self, thatCard, whilePossible, Filters.not(sameTarget)), null));
        }

        final int nextTurnNumber = game.getGameState().getPlayersLatestTurnNumber(opponent) + 1;
        action.appendEffect(
                new AddUntilEndOfPlayersNextTurnActionProxyEffect(action, new AbstractActionProxy() {
                    @Override
                    public List<TriggerAction> getRequiredAfterTriggers(SwccgGame game, EffectResult effectResult) {
                        if (TriggerConditions.isEndOfPlayersPhase(game, effectResult, Phase.DEPLOY, opponent)
                                && game.getGameState().getPlayersLatestTurnNumber(opponent) == nextTurnNumber) {
                            PhysicalCard card = game.findCardByPermanentId(permCardId);
                            PhysicalCard target = permTargetId != null ? game.findCardByPermanentId(permTargetId) : null;
                            if (card != null && GameUtils.getZoneFromZoneTop(card.getZone()) == Zone.HAND
                                    && opponent.equals(card.getOwner())
                                    && (permTargetId == null
                                    ? Filters.deployable(null, null, true, 0).accepts(game, card)
                                    : target != null && canDeployTo(game.getGameState(), game.getModifiersQuerying(), card, Filters.sameCardId(target), toLocation))) {
                                RequiredGameTextTriggerAction mustDeploy = new RequiredGameTextTriggerAction(self, self.getCardId());
                                mustDeploy.setPerformingPlayer(opponent);
                                mustDeploy.setText("Deploy " + GameUtils.getFullName(card));
                                mustDeploy.setActionMsg("Make " + opponent + " deploy " + GameUtils.getCardLink(card) + (target != null ? " to " + GameUtils.getCardLink(target) : ""));
                                // Perform result(s)
                                if (target != null) {
                                    mustDeploy.appendEffect(toLocation
                                            ? new DeployCardToLocationFromHandEffect(mustDeploy, card, Filters.sameCardId(target), true, false)
                                            : new DeployCardToTargetFromHandEffect(mustDeploy, card, Filters.sameCardId(target), true, false));
                                }
                                else {
                                    mustDeploy.appendEffect(
                                            new DeployCardFromHandEffect(mustDeploy, card, true));
                                }
                                return Collections.singletonList((TriggerAction) mustDeploy);
                            }
                        }
                        return null;
                    }
                }, opponent));
    }

    private static boolean canDeployTo(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard card, Filter target, boolean toLocation) {
        return (toLocation ? Filters.deployableToLocation(null, target, true, 0) : Filters.deployableToTarget(null, target, true, 0))
                .accepts(gameState, modifiersQuerying, card);
    }

    /**
     * Fulfilled while the returned card can deploy to the location or target it was returned from.
     */
    private static class CanDeployToSameTargetCondition implements Condition {
        private final int _permCardId;
        private final Filter _sameTarget;
        private final boolean _toLocation;
        private boolean _checking;

        private CanDeployToSameTargetCondition(int permCardId, Filter sameTarget, boolean toLocation) {
            _permCardId = permCardId;
            _sameTarget = sameTarget;
            _toLocation = toLocation;
        }

        @Override
        public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
            // Checking if the card is deployable asks for this restriction again
            if (_checking) {
                return false;
            }
            _checking = true;
            try {
                PhysicalCard card = gameState.findCardByPermanentId(_permCardId);
                return card != null && canDeployTo(gameState, modifiersQuerying, card, _sameTarget, _toLocation);
            } finally {
                _checking = false;
            }
        }
    }
}
