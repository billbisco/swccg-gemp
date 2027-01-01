package com.gempukku.swccgo.cards.set1107.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.PeekAtAndReorderTopCardsOForcePileEffect;
import com.gempukku.swccgo.cards.effects.PeekAtAndReorderTopCardsOfReserveDeckEffect;
import com.gempukku.swccgo.cards.effects.PeekAtAndReorderTopCardsOfUsedPileEffect;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfBattleModifierEffect;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.choose.DrawCardIntoHandFromBottomOfLostPileEffect;
import com.gempukku.swccgo.logic.effects.choose.DrawCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.DrawCardIntoHandFromUsedPileEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromTopOfForcePileEffect;
import com.gempukku.swccgo.logic.modifiers.TotalBattleDestinyModifier;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.LookedAtCardsInCardPileResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Frustration (V)
 * Text state: o (Original Virtual Set 7 slip (16 July 2004); docs/legacy-versions.md "Text states")
 * <p>
 * The Used function needs Vengeance Of The Dark Prince on table; the Lost function takes the bottom card of your Lost Pile into hand.
 */
public class Card1107_015o extends Card1107_015 {
    public Card1107_015o() {
        super();
        setGameText("USED: If Vengeance Of The Dark Prince on table and you just peeked at or revealed cards in your Life Force, reorder the top 3 cards however you wish (you may then take the top card into hand). LOST: If Xizor and Guri are in a battle together, add 5 to your total battle destiny and retrieve the bottom card of your Lost Pile into your hand.");
        setTextState(new TextState("1107_15", "Printed",
                "Original Virtual Set 7 slip (16 July 2004)",
                LocalDate.of(2004, 7, 16), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, final SwccgGame game, EffectResult effectResult, final PhysicalCard self) {
        if (TriggerConditions.justLookedAtCardsInOwnCardPile(game, effectResult, playerId)
                && GameConditions.canSpot(game, self, Filters.Vengeance_Of_The_Dark_Prince)) {
            final Zone cardPile = ((LookedAtCardsInCardPileResult) effectResult).getCardPile();
            if ((cardPile == Zone.RESERVE_DECK || cardPile == Zone.FORCE_PILE || cardPile == Zone.USED_PILE)
                    && game.getGameState().getCardPileSize(playerId, cardPile) > 0) {

                final PlayInterruptAction action = new PlayInterruptAction(game, self, CardSubtype.USED);
                action.setText("Peek at and reorder top 3 of " + cardPile.getHumanReadable());
                action.allowResponses("Peek at and reorder the top 3 cards of " + cardPile.getHumanReadable(),
                        new RespondablePlayCardEffect(action) {
                            @Override
                            protected void performActionResults(Action targetingAction) {
                                if (cardPile == Zone.RESERVE_DECK) {
                                    action.appendEffect(new PeekAtAndReorderTopCardsOfReserveDeckEffect(action, playerId, 3));
                                }
                                else if (cardPile == Zone.FORCE_PILE) {
                                    action.appendEffect(new PeekAtAndReorderTopCardsOForcePileEffect(action, playerId, 3));
                                }
                                else {
                                    action.appendEffect(new PeekAtAndReorderTopCardsOfUsedPileEffect(action, playerId, 3));
                                }
                                action.appendEffect(
                                        new PlayoutDecisionEffect(action, playerId,
                                                new YesNoDecision("Take one of those cards into hand?") {
                                                    @Override
                                                    protected void yes() {
                                                        if (cardPile == Zone.RESERVE_DECK) {
                                                            action.appendEffect(new DrawCardIntoHandFromReserveDeckEffect(action, playerId));
                                                        }
                                                        else if (cardPile == Zone.FORCE_PILE) {
                                                            action.appendEffect(new TakeCardIntoHandFromTopOfForcePileEffect(action, playerId));
                                                        }
                                                        else {
                                                            action.appendEffect(new DrawCardIntoHandFromUsedPileEffect(action, playerId));
                                                        }
                                                    }
                                                    @Override
                                                    protected void no() {
                                                        game.getGameState().sendMessage(playerId + " chooses to not take a card into hand");
                                                    }
                                                }
                                        )
                                );
                            }
                        }
                );
                return Collections.singletonList(action);
            }
        }
        return null;
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self) {
        List<PlayInterruptAction> actions = new LinkedList<PlayInterruptAction>();

        if (GameConditions.isDuringBattle(game)
                && GameConditions.isDuringBattleWithParticipant(game, Filters.Xizor)
                && GameConditions.isDuringBattleWithParticipant(game, Filters.Guri)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self, CardSubtype.LOST);
            action.setText("Add 5 to total battle destiny");
            action.allowResponses("Make your total battle destiny +5 and retrieve the bottom card of Lost Pile into hand",
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            action.appendEffect(
                                    new AddUntilEndOfBattleModifierEffect(action,
                                            new TotalBattleDestinyModifier(self, 5, playerId, true),
                                            "Total battle destiny is +5"));
                            action.appendEffect(
                                    new PlayoutDecisionEffect(action, playerId,
                                            new YesNoDecision("Retrieve the bottom card of Lost Pile into hand?") {
                                                @Override
                                                protected void yes() {
                                                    action.appendEffect(new DrawCardIntoHandFromBottomOfLostPileEffect(action, playerId));
                                                }
                                                @Override
                                                protected void no() {
                                                    game.getGameState().sendMessage(playerId + " chooses to not retrieve Force");
                                                }
                                            }
                                    )
                            );
                        }
                    }
            );
            actions.add(action);
        }
        return actions;
    }
}
