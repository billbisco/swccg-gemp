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
import com.gempukku.swccgo.logic.effects.choose.DeployCardToTargetFromHandEffect;
import com.gempukku.swccgo.logic.modifiers.DeploysFreeToTargetModifier;
import com.gempukku.swccgo.logic.modifiers.MayDeployFreeModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployToTargetModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * The older texts of It Can Wait and I'd Just As Soon Kiss A Wookiee, which are twins and play alike
 * (docs/legacy-versions.md, "Text states"): "If opponent just deployed a card, use 3 Force to return it to opponent's
 * hand. ... On opponent's next turn, that card must be deployed (if possible) to same location (for free)."
 * <p>
 * How the words are played:
 * <ul>
 * <li>"A card" is any card, but not a location: a location has no "same location" to be deployed to.</li>
 * <li>"Must be deployed": opponent may do it at any time in that turn's deploy phase; a card that is still in hand at the
 * end of the phase is then deployed.</li>
 * <li>"To same location (for free)": free there, and not anywhere else.</li>
 * <li>"If possible": while the card cannot deploy there, there is nothing it must do, so it may deploy elsewhere as usual
 * (at its normal cost).</li>
 * <li>A card that was not at a location (e.g. an Effect on a side of the table) is just deployed again for free.</li>
 * </ul>
 * The Revised Hoth reprints (October 1998) say "a card (except an Immediate Effect)" and "using same target(s)": a card
 * that was attached to another card must be deployed on that same card, not just at the same location.
 */
public final class ReturnToHandAndRedeploy {
    private ReturnToHandAndRedeploy() {
    }

    /**
     * Gets the Interrupt's action, if it may be played in response to the effect result.
     * @param cardFilter the filter for the just deployed cards that may be returned
     * @param sameTarget true if the card must be deployed to the same target (Revised), false if to the same location (printed)
     */
    public static List<PlayInterruptAction> getActions(String playerId, SwccgGame game, EffectResult effectResult, PhysicalCard self, Filter cardFilter, boolean sameTarget) {
        String opponent = game.getOpponent(playerId);
        Filter filter = Filters.and(Filters.opponents(self), Filters.not(Filters.location), cardFilter, Filters.canBeTargetedBy(self));

        // Check condition(s)
        if (!TriggerConditions.justDeployed(game, effectResult, filter)
                || !GameConditions.canUseForceToPlayInterrupt(game, playerId, self, 3)) {
            return null;
        }

        PlayCardResult playCardResult = (PlayCardResult) effectResult;
        List<PhysicalCard> cardsToReturn = new LinkedList<PhysicalCard>();
        cardsToReturn.add(playCardResult.getPlayedCard());
        PhysicalCard otherPlayedCard = playCardResult.getOtherPlayedCard();
        if (otherPlayedCard != null && filter.accepts(game, otherPlayedCard)) {
            cardsToReturn.add(otherPlayedCard);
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
                    protected void performActionResults(com.gempukku.swccgo.logic.timing.Action targetingAction) {
                        // Where each card is, before it returns to hand
                        List<PhysicalCard> targets = new LinkedList<PhysicalCard>();
                        for (PhysicalCard card : cardsToReturn) {
                            PhysicalCard attachedTo = card.getAttachedTo();
                            targets.add(sameTarget && attachedTo != null ? attachedTo
                                    : game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card));
                        }
                        // Perform result(s)
                        action.appendEffect(
                                new ReturnCardsToHandFromTableSimultaneouslyEffect(action, cardsToReturn, true));
                        for (int i = 0; i < cardsToReturn.size(); i++) {
                            appendMustDeployOnNextTurn(action, game, self, opponent, cardsToReturn.get(i), targets.get(i), sameTarget);
                        }
                    }
                }
        );
        return Collections.singletonList(action);
    }

    private static void appendMustDeployOnNextTurn(PlayInterruptAction action, SwccgGame game, final PhysicalCard self, final String opponent,
                                                   PhysicalCard cardReturned, PhysicalCard target, boolean sameTarget) {
        final int permCardId = cardReturned.getPermanentCardId();
        final Filter thatCard = Filters.samePermanentCardId(cardReturned);
        final Condition nextTurn = new PlayersNextTurnCondition(opponent, game);
        final Filter targetFilter;
        if (target == null) {
            targetFilter = null;
            action.appendEffect(
                    new AddUntilEndOfPlayersNextTurnModifierEffect(action, opponent,
                            new MayDeployFreeModifier(self, thatCard, nextTurn), null));
        }
        else {
            Filter sameCard = Filters.samePermanentCardId(target);
            targetFilter = sameTarget ? sameCard : Filters.locationAndCardsAtLocation(sameCard);
            // A card that deploys on another card is also checked against the location it would be at
            Filter otherTargets = sameTarget && !Filters.location.accepts(game, target)
                    ? Filters.not(Filters.or(sameCard, Filters.location)) : Filters.not(targetFilter);
            action.appendEffect(
                    new AddUntilEndOfPlayersNextTurnModifierEffect(action, opponent,
                            new DeploysFreeToTargetModifier(self, thatCard, nextTurn, targetFilter), null));
            action.appendEffect(
                    new AddUntilEndOfPlayersNextTurnModifierEffect(action, opponent,
                            new MayNotDeployToTargetModifier(self, thatCard,
                                    new AndCondition(nextTurn, new CanDeployToTargetCondition(permCardId, targetFilter)), otherTargets), null));
        }

        final int nextTurnNumber = game.getGameState().getPlayersLatestTurnNumber(opponent) + 1;
        action.appendEffect(
                new AddUntilEndOfPlayersNextTurnActionProxyEffect(action, new AbstractActionProxy() {
                    @Override
                    public List<TriggerAction> getRequiredAfterTriggers(SwccgGame game, EffectResult effectResult) {
                        if (TriggerConditions.isEndOfPlayersPhase(game, effectResult, Phase.DEPLOY, opponent)
                                && game.getGameState().getPlayersLatestTurnNumber(opponent) == nextTurnNumber) {
                            PhysicalCard card = game.findCardByPermanentId(permCardId);
                            if (card != null && GameUtils.getZoneFromZoneTop(card.getZone()) == Zone.HAND
                                    && opponent.equals(card.getOwner())
                                    && (targetFilter == null
                                    ? Filters.deployable(null, null, true, 0).accepts(game, card)
                                    : Filters.deployableToTarget(null, targetFilter, true, 0).accepts(game, card))) {
                                RequiredGameTextTriggerAction mustDeploy = new RequiredGameTextTriggerAction(self, self.getCardId());
                                mustDeploy.setPerformingPlayer(opponent);
                                mustDeploy.setText("Deploy " + GameUtils.getFullName(card));
                                mustDeploy.setActionMsg("Make " + opponent + " deploy " + GameUtils.getCardLink(card));
                                // Perform result(s)
                                mustDeploy.appendEffect(targetFilter == null
                                        ? new DeployCardFromHandEffect(mustDeploy, card, true)
                                        : new DeployCardToTargetFromHandEffect(mustDeploy, card, targetFilter, true, false));
                                return Collections.singletonList((TriggerAction) mustDeploy);
                            }
                        }
                        return null;
                    }
                }, opponent));
    }

    /**
     * Fulfilled while the returned card can deploy (for free) to the target it must be deployed to.
     */
    private static class CanDeployToTargetCondition implements Condition {
        private final int _permCardId;
        private final Filter _targetFilter;
        private boolean _checking;

        private CanDeployToTargetCondition(int permCardId, Filter targetFilter) {
            _permCardId = permCardId;
            _targetFilter = targetFilter;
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
                return card != null && Filters.deployableToTarget(null, _targetFilter, true, 0).accepts(gameState, modifiersQuerying, card);
            } finally {
                _checking = false;
            }
        }
    }
}
