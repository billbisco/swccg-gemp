package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.cards.AbstractLostInterrupt;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.RevealUsedPileEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import com.gempukku.swccgo.logic.effects.DrawDestinyEffect;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.PutCardsFromUsedPileInLostPileEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.StealCardsIntoUsedPileFromUsedPileEffect;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.GuiUtils;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Set: Premiere
 * Type: Interrupt
 * Subtype: Lost
 * Title: Tusken Scavengers
 */
public class Card1_275 extends AbstractLostInterrupt {
    public Card1_275() {
        super(Side.DARK, 5, Title.Tusken_Scavengers, Uniqueness.UNRESTRICTED, ExpansionSet.PREMIERE, Rarity.C2);
        setLore("'Sand People always ride single file to hide their numbers.' They frequently attack strangers as they scavenge for useful equipment. Looted Luke's landspeeder.");
        setGameText("Use 1 Force to draw destiny. If destiny < the number of Tusken Raiders on table, you may scavenge (search through) the opponent's Used Pile. All vehicles, weapons or devices you find there are lost.");
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self) {
        final String opponent = game.getOpponent(playerId);

        // Check condition(s)
        if (GameConditions.hasUsedPile(game, opponent)
                && GameConditions.canUseForceToPlayInterrupt(game, playerId, self, 1)
                && GameConditions.canSpot(game, self, Filters.Tusken_Raider)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            action.setText("Scavenge opponent's Used Pile");
            // Pay cost(s)
            action.appendCost(
                    new UseForceEffect(action, playerId, 1));
            // Allow response(s)
            action.allowResponses(
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            // Perform result(s)
                            action.appendEffect(
                                    new DrawDestinyEffect(action, playerId) {
                                        @Override
                                        protected void destinyDraws(final SwccgGame game, List<PhysicalCard> destinyCardDraws, List<Float> destinyDrawValues, Float totalDestiny) {
                                            final GameState gameState = game.getGameState();
                                            if (totalDestiny == null) {
                                                gameState.sendMessage("Result: Failed due to failed destiny draw");
                                                return;
                                            }

                                            int numberOfTuskenRaiders = Filters.countActive(game, self, Filters.Tusken_Raider);
                                            gameState.sendMessage("Destiny: " + GuiUtils.formatAsString(totalDestiny));
                                            gameState.sendMessage("Number of tusken raiders: " + numberOfTuskenRaiders);

                                            if (totalDestiny < numberOfTuskenRaiders) {
                                                gameState.sendMessage("Result: Succeeded");
                                                // Perform result(s)
                                                action.appendEffect(
                                                        new RevealUsedPileEffect(action, opponent) {
                                                            @Override
                                                            protected void cardsRevealed(List<PhysicalCard> revealedCards) {
                                                                final Collection<PhysicalCard> cardsFound = Filters.filter(revealedCards, game, Filters.or(Filters.vehicle, Filters.weapon, Filters.device));
                                                                if (!cardsFound.isEmpty()) {
                                                                    if (GameConditions.hasGameTextModification(game, self, ModifyGameTextType.TUSKEN_SCAVENGERS__MAY_STEAL_CARDS_FOUND)) {
                                                                        action.appendEffect(
                                                                                new PlayoutDecisionEffect(action, playerId,
                                                                                        new YesNoDecision("Do you want to steal vehicles, weapons, and devices found?") {
                                                                                            @Override
                                                                                            protected void yes() {
                                                                                                gameState.sendMessage(playerId + " chooses to steal vehicles, weapons, and devices found");
                                                                                                action.appendEffect(
                                                                                                        new StealCardsIntoUsedPileFromUsedPileEffect(action, playerId, Filters.in(cardsFound)));
                                                                                                action.appendEffect(
                                                                                                        reportScavenged(action, playerId, opponent, cardsFound));
                                                                                            }

                                                                                            @Override
                                                                                            protected void no() {
                                                                                                gameState.sendMessage(playerId + " chooses to not steal vehicles, weapons, and devices found");
                                                                                                action.appendEffect(
                                                                                                        new PutCardsFromUsedPileInLostPileEffect(action, opponent, Filters.in(cardsFound)));
                                                                                                action.appendEffect(
                                                                                                        reportScavenged(action, playerId, opponent, cardsFound));
                                                                                            }
                                                                                        }
                                                                                )
                                                                        );
                                                                    }
                                                                    else {
                                                                        action.appendEffect(
                                                                                new PutCardsFromUsedPileInLostPileEffect(action, opponent, Filters.in(cardsFound)));
                                                                        action.appendEffect(
                                                                                reportScavenged(action, playerId, opponent, cardsFound));
                                                                    }
                                                                }
                                                            }
                                                        }
                                                );
                                            }
                                            else {
                                                gameState.sendMessage("Result: Failed");
                                            }
                                        }
                                    }
                            );
                        }
                    }
            );
            return Collections.singletonList(action);
        }
        return null;
    }

    /**
     * Report only (achievements): after the cards found are made lost or stolen, tells the achievement listener how
     * many of them ended up in the opponent's Lost Pile or the player's Used Pile ("scavenged|n").
     */
    private static PassthruEffect reportScavenged(Action action, final String playerId, final String opponent, final Collection<PhysicalCard> cardsFound) {
        return new PassthruEffect(action) {
            @Override
            protected void doPlayEffect(SwccgGame game) {
                AchievementListener listener = game.getAchievementListener();
                if (listener == null)
                    return;
                int count = 0;
                for (PhysicalCard card : cardsFound) {
                    Zone zone = card.getZone();
                    if (((zone == Zone.LOST_PILE || zone == Zone.TOP_OF_LOST_PILE) && opponent.equals(card.getZoneOwner()))
                            || ((zone == Zone.USED_PILE || zone == Zone.TOP_OF_USED_PILE) && playerId.equals(card.getZoneOwner())))
                        count++;
                }
                listener.onCardFact(game, playerId, "scavenged|" + count, action.getActionSource());
            }
        };
    }
}
