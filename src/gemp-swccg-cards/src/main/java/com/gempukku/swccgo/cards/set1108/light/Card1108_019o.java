package com.gempukku.swccgo.cards.set1108.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.PutCardFromVoidInReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromHandEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardsIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.timing.Action;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Title: The Signal (V)
 * Text state: o (Original Virtual Set 8 slip (24 November 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Takes any weapon; starts with up to four Effects.
 */
public class Card1108_019o extends Card1108_019 {
    public Card1108_019o() {
        super();
        setGameText("USED: Use 1 Force to [upload] a weapon. STARTING: [upload] and/or [download] up to four Effects of any kind with \"Jedi\" in the lore or game text. Place Interrupt in Reserve Deck.");
        setTextState(new TextState("1108_19", "Printed",
                "Original Virtual Set 8 slip (24 November 2004)",
                LocalDate.of(2004, 11, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__THE_SIGNAL_V__UPLOAD_CHARACTER_WEAPON;

        // Check condition(s)
        if (GameConditions.canTakeCardsIntoHandFromReserveDeck(game, playerId, self, gameTextActionId)
                && GameConditions.canUseForceToPlayInterrupt(game, playerId, self, 1)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self, gameTextActionId, CardSubtype.USED);
            action.setText("Take weapon into hand from Reserve Deck");
            // Pay cost(s)
            action.appendCost(
                    new UseForceEffect(action, playerId, 1));
            // Allow response(s)
            action.allowResponses("Take a weapon into hand from Reserve Deck",
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            // Perform result(s)
                            action.appendEffect(
                                    new TakeCardIntoHandFromReserveDeckEffect(action, playerId, Filters.weapon, true));
                        }
                    }
            );
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected PlayInterruptAction getGameTextStartingAction(final String playerId, final SwccgGame game, final PhysicalCard self) {
        final PlayInterruptAction action = new PlayInterruptAction(game, self, CardSubtype.STARTING);
        action.setText("Take Effects into hand or deploy from Reserve Deck");
        // Allow response(s)
        action.allowResponses("Take into hand and/or deploy from Reserve Deck up to four Effects of any kind with 'Jedi' in lore or game text",
                new RespondablePlayCardEffect(action) {
                    @Override
                    protected void performActionResults(Action targetingAction) {
                        Filter jediInLoreOrGameText = Filters.or(Filters.loreContains("Jedi"), Filters.gameTextContains("Jedi"));
                        // Perform result(s)
                        action.appendEffect(
                                new TakeCardIntoHandFromReserveDeckEffect(action, playerId, Filters.and(Filters.Effect_of_any_Kind, jediInLoreOrGameText), false) {
                                    @Override
                                    protected void cardTakenIntoHand(final PhysicalCard card) {
                                        if (Filters.deployable(self, null, true, 0).accepts(game, card)) {
                                            action.insertEffect(new PlayoutDecisionEffect(action, playerId, new YesNoDecision("Deploy " + GameUtils.getCardLink(card) + "?") {
                                                @Override
                                                protected void yes() {
                                                    action.insertEffect(new DeployCardFromHandEffect(action, card, true));
                                                }
                                            }));
                                        }
                                    }
                                });
                        action.appendEffect(
                                new TakeCardsIntoHandFromReserveDeckEffect(action, playerId, 0, 1, Filters.and(Filters.Effect_of_any_Kind, jediInLoreOrGameText), false) {
                                    @Override
                                    protected void cardsTakenIntoHand(Collection<PhysicalCard> cards) {
                                        if (!cards.isEmpty()) {
                                            final PhysicalCard card = cards.iterator().next();
                                            if (Filters.deployable(self, null, true, 0).accepts(game, card)) {
                                                action.insertEffect(new PlayoutDecisionEffect(action, playerId, new YesNoDecision("Deploy " + GameUtils.getCardLink(card) + "?") {
                                                    @Override
                                                    protected void yes() {
                                                        action.insertEffect(new DeployCardFromHandEffect(action, card, true));
                                                    }
                                                }));
                                            }
                                        }
                                    }
                                });
                        action.appendEffect(
                                new TakeCardsIntoHandFromReserveDeckEffect(action, playerId, 0, 1, Filters.and(Filters.Effect_of_any_Kind, jediInLoreOrGameText), false) {
                                    @Override
                                    protected void cardsTakenIntoHand(Collection<PhysicalCard> cards) {
                                        if (!cards.isEmpty()) {
                                            final PhysicalCard card = cards.iterator().next();
                                            if (Filters.deployable(self, null, true, 0).accepts(game, card)) {
                                                action.insertEffect(new PlayoutDecisionEffect(action, playerId, new YesNoDecision("Deploy " + GameUtils.getCardLink(card) + "?") {
                                                    @Override
                                                    protected void yes() {
                                                        action.insertEffect(new DeployCardFromHandEffect(action, card, true));
                                                    }
                                                }));
                                            }
                                        }
                                    }
                                });

                        action.appendEffect(
                                new TakeCardsIntoHandFromReserveDeckEffect(action, playerId, 0, 1, Filters.and(Filters.Effect_of_any_Kind, jediInLoreOrGameText), false) {
                                    @Override
                                    protected void cardsTakenIntoHand(Collection<PhysicalCard> cards) {
                                        if (!cards.isEmpty()) {
                                            final PhysicalCard card = cards.iterator().next();
                                            if (Filters.deployable(self, null, true, 0).accepts(game, card)) {
                                                action.insertEffect(new PlayoutDecisionEffect(action, playerId, new YesNoDecision("Deploy " + GameUtils.getCardLink(card) + "?") {
                                                    @Override
                                                    protected void yes() {
                                                        action.insertEffect(new DeployCardFromHandEffect(action, card, true));
                                                    }
                                                }));
                                            }
                                        }
                                    }
                                });

                        action.appendEffect(
                                new PutCardFromVoidInReserveDeckEffect(action, playerId, self));
                    }
                }
        );
        return action;
    }
}
