package com.gempukku.swccgo.cards.actions;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.actions.PlayCardState;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.PutCardsFromHandOnUsedPileEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.PutCardToHandFromOffTableResult;

import java.util.Collections;
import java.util.List;

/**
 * Builds the action shared by the virtual versions of Shocking Information and Shocking Revelation: "Unless you have a
 * senate majority, if opponent just [upload] or [download] a character (except with an Effect with 'matching' in game
 * text) or just drew a card from Reserve Deck using a character's game text, they must place 2 other cards from hand on
 * Used Pile (if possible)."
 */
public class PlaceTwoOtherCardsFromHandActionBuilder {

    /**
     * Gets the action the Interrupt may be played for in response to the effect result.
     * @param playerId the player playing the Interrupt
     * @param game the game
     * @param effectResult the effect result
     * @param self the Interrupt
     * @return the action, or null if it may not be played
     */
    public static List<PlayInterruptAction> getActions(String playerId, SwccgGame game, EffectResult effectResult, PhysicalCard self) {
        String opponent = game.getOpponent(playerId);
        if (GameConditions.hasSenateMajority(game, playerId)) {
            return null;
        }

        if (TriggerConditions.justDeployed(game, effectResult, opponent, Filters.character)
                && effectResult instanceof PlayCardResult
                && ((PlayCardResult) effectResult).getPlayedCardFrom() == Zone.RESERVE_DECK
                && !isDeployedWithMatchingEffect(game)
                && GameConditions.hasHand(game, opponent)) {
            return Collections.singletonList(buildAction(game, opponent, self, Filters.any));
        }

        if (effectResult.getType() == EffectResult.Type.PUT_TO_HAND_FROM_OFF_TABLE
                && opponent.equals(effectResult.getPerformingPlayerId())) {
            PutCardToHandFromOffTableResult result = (PutCardToHandFromOffTableResult) effectResult;
            PhysicalCard source = result.getAction().getActionSource();
            if (result.getFromZone() == Zone.RESERVE_DECK && source != null
                    && (result.isDrawn()
                            ? result.getAction().isFromGameText() && Filters.character.accepts(game, source)
                            : Filters.character.accepts(game, result.getCard()) && !isMatchingEffect(game, source))
                    && Filters.canSpot(game.getGameState().getHand(opponent), game, Filters.not(result.getCard()))) {
                return Collections.singletonList(buildAction(game, opponent, self, Filters.not(result.getCard())));
            }
        }
        return null;
    }

    private static boolean isMatchingEffect(SwccgGame game, PhysicalCard source) {
        return Filters.and(Filters.Effect, Filters.gameTextContains("matching")).accepts(game, source);
    }

    private static boolean isDeployedWithMatchingEffect(SwccgGame game) {
        for (PlayCardState state : game.getGameState().getPlayCardStates()) {
            PhysicalCard source = state.getPlayCardAction() != null ? state.getPlayCardAction().getActionSource() : null;
            if (source != null && isMatchingEffect(game, source)) {
                return true;
            }
        }
        return false;
    }

    private static PlayInterruptAction buildAction(SwccgGame game, final String opponent, PhysicalCard self, final Filter otherCards) {
        final PlayInterruptAction action = new PlayInterruptAction(game, self);
        action.setText("Place 2 cards from hand on Used Pile");
        action.allowResponses("Opponent places 2 other cards from hand on Used Pile",
                new RespondablePlayCardEffect(action) {
                    @Override
                    protected void performActionResults(Action targetingAction) {
                        action.appendEffect(
                                new PutCardsFromHandOnUsedPileEffect(action, opponent, 2, 2, otherCards, false));
                    }
                }
        );
        return action;
    }
}
