package com.gempukku.swccgo.cards.set3.light;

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
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfPlayersNextTurnActionProxyEffect;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfPlayersNextTurnModifierEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.ReturnCardsToHandFromTableSimultaneouslyEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromHandEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToLocationFromHandEffect;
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
 * Title: It Can Wait
 * Text state: o (as printed, November 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[It Can Wait]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed it returns any deployed card (also Effects and other cards; not a location), and on the opponent's next turn that card
 * must be deployed, if possible, to same location for free: the opponent may do so during the turn, otherwise it is
 * deployed at the end of the deploy phase. The current text: only a character, starship, vehicle, weapon or device, and
 * it may deploy for free, anywhere.
 */
public class Card3_044o extends Card3_044 {
    public Card3_044o() {
        super();
        setGameText("If opponent just deployed a card, use 3 Force to return it to opponent's hand. Any Force used to deploy that card remains used. On opponent's next turn, that card must be deployed (if possible) to same location (for free).");
        setTextState(new TextState("3_44", "Printed",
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
                            for (PhysicalCard card : cardsToReturn) {
                                PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
                                requireRedeploy(action, game, self, opponent, card.getPermanentCardId(), location != null ? location.getPermanentCardId() : null);
                            }
                            action.insertEffect(
                                    new ReturnCardsToHandFromTableSimultaneouslyEffect(action, cardsToReturn, true));
                        }
                    }
            );
            return Collections.singletonList(action);
        }
        return null;
    }

    /** During the opponent's next turn the card deploys for free, only to that location; at the end of the deploy phase it must. */
    private void requireRedeploy(PlayInterruptAction action, SwccgGame game, final PhysicalCard self, final String opponent, final int permCardId, final Integer permLocationId) {
        final Condition nextTurn = new PlayersNextTurnCondition(opponent, game);
        final Filter theCard = hasPermanentCardId(permCardId);
        final Filter sameLocation = permLocationId != null ? hasPermanentCardId(permLocationId) : Filters.any;

        action.appendEffect(
                new AddUntilEndOfPlayersNextTurnModifierEffect(action, opponent,
                        new MayDeployFreeModifier(self, theCard, nextTurn), null));
        if (permLocationId != null) {
            action.appendEffect(
                    new AddUntilEndOfPlayersNextTurnModifierEffect(action, opponent,
                            new MayNotDeployToLocationModifier(self, theCard, nextTurn, Filters.not(sameLocation)), null));
        }
        action.appendEffect(
                new AddUntilEndOfPlayersNextTurnActionProxyEffect(action,
                        new AbstractActionProxy() {
                            @Override
                            public List<TriggerAction> getRequiredAfterTriggers(SwccgGame game, EffectResult effectResult) {
                                PhysicalCard card = game.findCardByPermanentId(permCardId);
                                // Check condition(s)
                                if (TriggerConditions.isEndOfYourPhase(game, effectResult, Phase.DEPLOY, opponent)
                                        && nextTurn.isFulfilled(game.getGameState(), game.getModifiersQuerying())
                                        && card != null && card.getZone() == Zone.HAND
                                        && (permLocationId != null
                                                ? Filters.deployableToLocation(self, sameLocation, true, 0).accepts(game, card)
                                                : Filters.deployable(self, null, true, 0).accepts(game, card))) {

                                    RequiredGameTextTriggerAction redeploy = new RequiredGameTextTriggerAction(self, self.getCardId());
                                    redeploy.setPerformingPlayer(opponent);
                                    redeploy.setText("Deploy " + GameUtils.getFullName(card) + " for free");
                                    redeploy.setActionMsg("Deploy " + GameUtils.getCardLink(card) + " for free");
                                    // Perform result(s)
                                    redeploy.appendEffect(permLocationId != null
                                            ? new DeployCardToLocationFromHandEffect(redeploy, card, sameLocation, true, false)
                                            : new DeployCardFromHandEffect(redeploy, card, true));
                                    return Collections.<TriggerAction>singletonList(redeploy);
                                }
                                return null;
                            }
                        }, opponent));
    }

    private static Filter hasPermanentCardId(final int permCardId) {
        return new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return physicalCard.getPermanentCardId() == permCardId;
            }
        };
    }
}
