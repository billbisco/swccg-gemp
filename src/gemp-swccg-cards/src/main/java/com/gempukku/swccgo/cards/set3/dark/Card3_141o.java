package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.DrawDestinyEffect;
import com.gempukku.swccgo.logic.effects.LoseCardsFromTableEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.TargetCardsOnTableEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.GuiUtils;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Set: Hoth
 * Title: Wall Of Fire
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed it targets either player's troopers "together at same or adjacent exterior site" (all at one site,
 * present or not) from an AT-AT "at a site". Decipher Glossary 2.0 (November 1998) changed it to any number of
 * opponent's troopers present at the same or an adjacent exterior site and an AT-AT present at a site (the current
 * card, Card3_141).
 */
public class Card3_141o extends Card3_141 {
    public Card3_141o() {
        super();
        setGameText("If you have a piloted AT-AT at a site, target as many troopers together at same or adjacent exterior site as desired. Draw destiny. If destiny > the number of troopers you targeted, they are immediately lost.");
        setTextState(new TextState("3_141", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self) {
        final TargetingReason targetingReason = TargetingReason.TO_BE_LOST;
        final Filter siteWithTroopers = Filters.and(Filters.exterior_site, Filters.sameSiteAs(self, Filters.and(Filters.trooper, Filters.canBeTargetedBy(self, targetingReason))));
        Filter atatFilter = Filters.and(Filters.your(self), Filters.piloted, Filters.AT_AT, Filters.at(Filters.and(Filters.site, Filters.sameOrAdjacentSiteAs(self, Filters.and(Filters.trooper,
                Filters.canBeTargetedBy(self, targetingReason), Filters.at(Filters.exterior_site))))));

        // Check condition(s)
        if (GameConditions.canSpot(game, self, atatFilter)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            action.setText("Target troopers together at a site");
            // Choose target(s)
            action.appendTargeting(
                    new ChooseCardOnTableEffect(action, playerId, "Choose AT-AT", atatFilter) {
                        @Override
                        protected void cardSelected(PhysicalCard atat) {
                            action.appendTargeting(
                                    new ChooseCardOnTableEffect(action, playerId, "Choose site where troopers are", Filters.and(siteWithTroopers, Filters.sameOrAdjacentSite(atat))) {
                                        @Override
                                        protected void cardSelected(PhysicalCard site) {
                                            action.appendTargeting(
                                                    new TargetCardsOnTableEffect(action, playerId, "Choose troopers", 1, Integer.MAX_VALUE, targetingReason,
                                                            Filters.and(Filters.trooper, Filters.at(Filters.sameCardId(site)))) {
                                                        @Override
                                                        protected void cardsTargeted(final int targetGroupId, Collection<PhysicalCard> targetedCards) {
                                                            action.addAnimationGroup(targetedCards);
                                                            // Allow response(s)
                                                            action.allowResponses("Make " + GameUtils.getAppendedNames(targetedCards) + " lost",
                                                                    new RespondablePlayCardEffect(action) {
                                                                        @Override
                                                                        protected void performActionResults(Action targetingAction) {
                                                                            // Get the targeted card(s) from the action using the targetGroupId.
                                                                            final Collection<PhysicalCard> finalTargets = action.getPrimaryTargetCards(targetGroupId);

                                                                            // Perform result(s)
                                                                            action.appendEffect(
                                                                                    new DrawDestinyEffect(action, playerId) {
                                                                                        @Override
                                                                                        protected void destinyDraws(SwccgGame game, List<PhysicalCard> destinyCardDraws, List<Float> destinyDrawValues, Float totalDestiny) {
                                                                                            GameState gameState = game.getGameState();
                                                                                            if (totalDestiny == null) {
                                                                                                gameState.sendMessage("Result: Failed due to failed destiny draw");
                                                                                                return;
                                                                                            }
                                                                                            gameState.sendMessage("Destiny: " + GuiUtils.formatAsString(totalDestiny));
                                                                                            gameState.sendMessage("Number of troopers targeted: " + finalTargets.size());
                                                                                            if (totalDestiny > finalTargets.size()) {
                                                                                                gameState.sendMessage("Result: Succeeded");
                                                                                                action.appendEffect(
                                                                                                        new LoseCardsFromTableEffect(action, finalTargets));
                                                                                            }
                                                                                            else {
                                                                                                gameState.sendMessage("Result: Failed");
                                                                                            }
                                                                                        }
                                                                                    });
                                                                        }
                                                                    }
                                                            );
                                                        }
                                                    }
                                            );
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
}
