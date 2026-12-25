package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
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
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromUsedPileEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardsIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.timing.Action;

import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Twi'lek Advisor (V)
 * Text state: o (Original Virtual Set 8 slip (24 November 2004); docs/legacy-versions.md "Text states")
 * <p>
 * The alien costs 1 Force; starts with up to four Effects.
 */
public class Card1108_045o extends Card1108_045 {
    public Card1108_045o() {
        super();
        setGameText("USED: Use 1 Force to deploy a unique (•) alien for free from hand or Used Pile. STARTING: [upload] and/or [download] up to four Effects of any kind with \"Jabba\" in lore or game text. Place Interrupt in Reserve Deck.");
        setTextState(new TextState("1108_45", "Printed",
                "Original Virtual Set 8 slip (24 November 2004)",
                LocalDate.of(2004, 11, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self) {
        List<PlayInterruptAction> actions = new LinkedList<>();

        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__TWILEK_ADVISOR_V__DEPLOY_ALIEN;

        // Check condition(s)
        if (GameConditions.isDuringYourPhase(game, playerId, Phase.DEPLOY)
                && GameConditions.canUseForceToPlayInterrupt(game, playerId, self, 1)) {

            if (GameConditions.hasInHand(game, playerId, Filters.and(Filters.unique, Filters.alien, Filters.deployable(self, null, true, 0)))) {

                final PlayInterruptAction action = new PlayInterruptAction(game, self, gameTextActionId, CardSubtype.USED);
                action.setText("Deploy a unique alien from hand");
                // Pay cost(s)
                action.appendCost(
                        new UseForceEffect(action, playerId, 1));
                // Allow response(s)
                action.allowResponses("Deploy a unique alien from hand for free",
                        new RespondablePlayCardEffect(action) {
                            @Override
                            protected void performActionResults(Action targetingAction) {
                                // Perform result(s)
                                action.appendEffect(
                                        new DeployCardFromHandEffect(action, playerId, Filters.and(Filters.unique, Filters.alien), true));
                            }
                        }
                );
                actions.add(action);
            }

            if (GameConditions.canSearchUsedPile(game, playerId, self, gameTextActionId)) {

                final PlayInterruptAction action = new PlayInterruptAction(game, self, gameTextActionId, CardSubtype.USED);
                action.setText("Deploy a unique alien from Used Pile");
                // Pay cost(s)
                action.appendCost(
                        new UseForceEffect(action, playerId, 1));
                // Allow response(s)
                action.allowResponses("Deploy a unique alien from Used Pile for free",
                        new RespondablePlayCardEffect(action) {
                            @Override
                            protected void performActionResults(Action targetingAction) {
                                // Perform result(s)
                                action.appendEffect(
                                        new DeployCardFromUsedPileEffect(action, Filters.and(Filters.unique, Filters.alien), true, true));
                            }
                        }
                );
                actions.add(action);
            }
        }
        return actions;
    }

    @Override
    protected PlayInterruptAction getGameTextStartingAction(final String playerId, final SwccgGame game, final PhysicalCard self) {
        final PlayInterruptAction action = new PlayInterruptAction(game, self, CardSubtype.STARTING);
        action.setText("Take Effects into hand or deploy from Reserve Deck");
        // Allow response(s)
        action.allowResponses("Take into hand and/or deploy from Reserve Deck up to four Effects of any kind with 'Jabba' in lore or game text",
                new RespondablePlayCardEffect(action) {
                    @Override
                    protected void performActionResults(Action targetingAction) {
                        Filter jabbaInLoreOrGameText = Filters.or(Filters.loreContains("Jabba"), Filters.loreContains("Jabbas"), Filters.gameTextContains("Jabba"), Filters.gameTextContains("Jabbas"));
                        // Perform result(s)
                        action.appendEffect(
                                new TakeCardsIntoHandFromReserveDeckEffect(action, playerId, 0, 1, Filters.and(Filters.Effect_of_any_Kind, jabbaInLoreOrGameText), false) {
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
                                new TakeCardsIntoHandFromReserveDeckEffect(action, playerId, 0, 1, Filters.and(Filters.Effect_of_any_Kind, jabbaInLoreOrGameText), false) {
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
                                new TakeCardsIntoHandFromReserveDeckEffect(action, playerId, 0, 1, Filters.and(Filters.Effect_of_any_Kind, jabbaInLoreOrGameText), false) {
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
                                new TakeCardsIntoHandFromReserveDeckEffect(action, playerId, 0, 1, Filters.and(Filters.Effect_of_any_Kind, jabbaInLoreOrGameText), false) {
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
