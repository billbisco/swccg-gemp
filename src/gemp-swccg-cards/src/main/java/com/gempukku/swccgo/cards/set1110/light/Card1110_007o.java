package com.gempukku.swccgo.cards.set1110.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TextState;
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
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.PutCardToHandFromOffTableResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Title: Shocking Information (V)
 * Text state: o (Original Virtual Set 10 slip (17 July 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Any card drawn from Reserve Deck triggers it (except with a Starting Effect), not only one drawn using a character's game text.
 */
public class Card1110_007o extends Card1110_007 {
    public Card1110_007o() {
        super();
        setGameText("If you do not have senate majority and opponent just [upload] or [download] a character (except with an Effect with \"matching\" in its game text) or drew a card into hand from the top of their Reserve deck (except with a Starting Effect), they must place 2 other cards from hand in their Used Pile (if possible).");
        setTextState(new TextState("1110_7", "Printed",
                "Original Virtual Set 10 slip (17 July 2005)",
                LocalDate.of(2005, 7, 17), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self) {
        final String opponent = game.getOpponent(playerId);
        if (GameConditions.hasSenateMajority(game, playerId)) {
            return null;
        }

        if (TriggerConditions.justDeployed(game, effectResult, opponent, Filters.character)
                && effectResult instanceof PlayCardResult
                && ((PlayCardResult) effectResult).getPlayedCardFrom() == Zone.RESERVE_DECK
                && !deployedWithMatchingEffect(game)
                && GameConditions.hasHand(game, opponent)) {
            return Collections.singletonList(placeTwoCardsAction(game, opponent, self, Filters.any));
        }

        if (effectResult.getType() == EffectResult.Type.PUT_TO_HAND_FROM_OFF_TABLE
                && opponent.equals(effectResult.getPerformingPlayerId())) {
            PutCardToHandFromOffTableResult result = (PutCardToHandFromOffTableResult) effectResult;
            PhysicalCard card = result.getCard();
            PhysicalCard source = result.getAction().getActionSource();
            if (card == null || source == null || result.getFromZone() != Zone.RESERVE_DECK) {
                return null;
            }
            boolean tookCharacter = !result.isDrawn() && Filters.character.accepts(game, card)
                    && !Filters.and(Filters.Effect, Filters.gameTextContains("matching")).accepts(game, source);
            boolean drewWithCharacter = result.isDrawn() && !Filters.Starting_Effect.accepts(game, source);
            if ((tookCharacter || drewWithCharacter)
                    && !Filters.filter(game.getGameState().getHand(opponent), game, Filters.not(card)).isEmpty()) {
                return Collections.singletonList(placeTwoCardsAction(game, opponent, self, Filters.not(card)));
            }
        }
        return null;
    }

    private boolean deployedWithMatchingEffect(SwccgGame game) {
        for (PlayCardState state : game.getGameState().getPlayCardStates()) {
            if (state.getPlayCardAction() == null) {
                continue;
            }
            PhysicalCard source = state.getPlayCardAction().getActionSource();
            if (source != null && Filters.and(Filters.Effect, Filters.gameTextContains("matching")).accepts(game, source)) {
                return true;
            }
        }
        return false;
    }

    private PlayInterruptAction placeTwoCardsAction(SwccgGame game, final String opponent, final PhysicalCard self, final Filter excludeFilter) {
        final PlayInterruptAction action = new PlayInterruptAction(game, self);
        action.setText("Place 2 cards from hand on Used Pile");
        action.allowResponses("Opponent places 2 other cards from hand on Used Pile",
                new RespondablePlayCardEffect(action) {
                    @Override
                    protected void performActionResults(Action targetingAction) {
                        action.appendEffect(
                                new PutCardsFromHandOnUsedPileEffect(action, opponent, 2, 2, excludeFilter, false));
                    }
                }
        );
        return action;
    }
}
