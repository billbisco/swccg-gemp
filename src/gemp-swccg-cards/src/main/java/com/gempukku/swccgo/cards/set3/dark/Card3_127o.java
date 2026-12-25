package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.PlayersNextTurnCondition;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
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
import com.gempukku.swccgo.logic.modifiers.DeploysFreeToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.MayDeployFreeModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Hoth
 * Title: I'd Just As Soon Kiss A Wookiee
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed it returns any card opponent just deployed (the current card, Card3_127, names characters, starships,
 * vehicles, weapons and devices), and on opponent's next turn that same card must be deployed, if possible, to the
 * same location for free; the current card only lets it, or a card of the same title, deploy for free. Played here
 * as: during that turn the card deploys free to that location and, while it can deploy there, not to another; if
 * it is still in hand at the end of the deploy phase, it is then deployed there. A card that was not at a location
 * (e.g. an Effect on a side of the table) just deploys for free again. A location is not returned (it has no "same
 * location" to be deployed to).
 */
public class Card3_127o extends Card3_127 {
    public Card3_127o() {
        super();
        setGameText("If opponent just deployed a card, use 3 Force to return it to opponent's hand. Any Force used to deploy that card remains used. On opponent's next turn, that card must be deployed (if possible) to same location (for free).");
        setTextState(new TextState("3_127", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, final SwccgGame game, EffectResult effectResult, final PhysicalCard self) {
        final String opponent = game.getOpponent(playerId);
        final Filter filter = Filters.and(Filters.opponents(self), Filters.not(Filters.location), Filters.canBeTargetedBy(self));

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
            final PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), playCardResult.getPlayedCard());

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
                                appendMustDeployOnNextTurn(action, game, self, opponent, cardReturned, location);
                            }
                        }
                    }
            );
            return Collections.singletonList(action);
        }
        return null;
    }

    /**
     * Appends that the card must be deployed (if possible) to the same location (for free) on opponent's next turn.
     */
    private void appendMustDeployOnNextTurn(Action action, SwccgGame game, final PhysicalCard self, final String opponent, PhysicalCard cardReturned, PhysicalCard fromLocation) {
        final int permCardId = cardReturned.getPermanentCardId();
        final Integer permLocationId = fromLocation != null ? fromLocation.getPermanentCardId() : null;
        Filter thatCard = Filters.samePermanentCardId(cardReturned);
        Condition nextTurn = new PlayersNextTurnCondition(opponent, game);
        if (permLocationId == null) {
            action.appendEffect(
                    new AddUntilEndOfPlayersNextTurnModifierEffect(action, opponent,
                            new MayDeployFreeModifier(self, thatCard, nextTurn), null));
        }
        else {
            Filter sameLocation = Filters.samePermanentCardId(fromLocation);
            action.appendEffect(
                    new AddUntilEndOfPlayersNextTurnModifierEffect(action, opponent,
                            new DeploysFreeToLocationModifier(self, thatCard, nextTurn, sameLocation), null));
            action.appendEffect(
                    new AddUntilEndOfPlayersNextTurnModifierEffect(action, opponent,
                            new MayNotDeployToLocationModifier(self, thatCard,
                                    new AndCondition(nextTurn, new CanDeployToSameLocationCondition(permCardId, sameLocation)),
                                    Filters.and(Filters.location, Filters.not(sameLocation))), null));
        }

        final int nextTurnNumber = game.getGameState().getPlayersLatestTurnNumber(opponent) + 1;
        action.appendEffect(
                new AddUntilEndOfPlayersNextTurnActionProxyEffect(action, new AbstractActionProxy() {
                    @Override
                    public List<TriggerAction> getRequiredAfterTriggers(SwccgGame game, EffectResult effectResult) {
                        if (TriggerConditions.isEndOfPlayersPhase(game, effectResult, Phase.DEPLOY, opponent)
                                && game.getGameState().getPlayersLatestTurnNumber(opponent) == nextTurnNumber) {
                            PhysicalCard card = game.findCardByPermanentId(permCardId);
                            PhysicalCard location = permLocationId != null ? game.findCardByPermanentId(permLocationId) : null;
                            if (card != null && GameUtils.getZoneFromZoneTop(card.getZone()) == Zone.HAND
                                    && opponent.equals(card.getOwner())
                                    && (permLocationId == null
                                    ? Filters.deployable(null, null, true, 0).accepts(game, card)
                                    : location != null && Filters.deployableToLocation(null, Filters.sameCardId(location), true, 0).accepts(game, card))) {
                                RequiredGameTextTriggerAction mustDeploy = new RequiredGameTextTriggerAction(self, self.getCardId());
                                mustDeploy.setPerformingPlayer(opponent);
                                mustDeploy.setText("Deploy " + GameUtils.getFullName(card));
                                mustDeploy.setActionMsg("Make " + opponent + " deploy " + GameUtils.getCardLink(card) + (location != null ? " to " + GameUtils.getCardLink(location) : ""));
                                // Perform result(s)
                                if (location != null) {
                                    mustDeploy.appendEffect(
                                            new DeployCardToLocationFromHandEffect(mustDeploy, card, Filters.sameCardId(location), true, false));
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

    /**
     * Fulfilled while the returned card can deploy to the location it was returned from.
     */
    private static class CanDeployToSameLocationCondition implements Condition {
        private final int _permCardId;
        private final Filter _sameLocation;
        private boolean _checking;

        private CanDeployToSameLocationCondition(int permCardId, Filter sameLocation) {
            _permCardId = permCardId;
            _sameLocation = sameLocation;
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
                return card != null && Filters.deployableToLocation(null, _sameLocation, true, 0).accepts(gameState, modifiersQuerying, card);
            } finally {
                _checking = false;
            }
        }
    }
}
