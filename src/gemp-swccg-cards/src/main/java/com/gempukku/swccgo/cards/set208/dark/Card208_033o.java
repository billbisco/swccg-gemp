package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.PayRelocateBetweenLocationsCostEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.RelocateBetweenLocationsEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.UnrespondableEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.timing.Action;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 8
 * Text state: 208_33o (docs/legacy-versions.md "Text states")
 * <p>
 * Lieutenant Dopheld Mitaka as first published: may relocate Kylo to same site as any Resistance character, not only a
 * Resistance Agent.
 */
public class Card208_033o extends Card208_033o1 {
    public Card208_033o() {
        setGameText("[Pilot] 2. When drawn for destiny, use 1 Force or this card is lost. During your deploy phase, may use 3 Force to relocate Kylo from here to same site as a Resistance character.");
        setTextState(new TextState("208_33", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 8 released 30 November 2017",
                LocalDate.of(2017, 11, 30), LocalDate.of(2022, 7, 1)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_2;

        // Check condition(s)
        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, gameTextActionId, Phase.DEPLOY)) {
            final Filter sameSiteAsResistanceCharacter = Filters.sameSiteAs(self, Filters.Resistance_character);
            Filter kyloFilter = Filters.and(Filters.Kylo, Filters.here(self), Filters.canBeRelocatedToLocation(sameSiteAsResistanceCharacter, 3));
            if (GameConditions.canSpot(game, self, kyloFilter)) {

                final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
                action.setText("Relocate Kylo to another site");
                // Update usage limit(s)
                action.appendUsage(
                        new OncePerPhaseEffect(action));
                // Choose target(s)
                action.appendTargeting(
                        new TargetCardOnTableEffect(action, playerId, "Choose Kylo", kyloFilter) {
                            @Override
                            protected void cardTargeted(int targetGroupId, final PhysicalCard kyloTargeted) {
                                Filter siteToRelocateKylo = Filters.and(sameSiteAsResistanceCharacter, Filters.locationCanBeRelocatedTo(kyloTargeted, 3));
                                action.appendTargeting(
                                        new ChooseCardOnTableEffect(action, playerId, "Choose site to relocate " + GameUtils.getCardLink(kyloTargeted) + " to", siteToRelocateKylo) {
                                            @Override
                                            protected void cardSelected(final PhysicalCard siteSelected) {
                                                action.addAnimationGroup(kyloTargeted);
                                                action.addAnimationGroup(siteSelected);
                                                // Pay cost(s)
                                                action.appendCost(
                                                        new PayRelocateBetweenLocationsCostEffect(action, playerId, kyloTargeted, siteSelected, 3));
                                                // Allow response(s)
                                                action.allowResponses("Relocate " + GameUtils.getCardLink(kyloTargeted) + " to " + GameUtils.getCardLink(siteSelected),
                                                        new UnrespondableEffect(action) {
                                                            @Override
                                                            protected void performActionResults(Action targetingAction) {
                                                                // Perform result(s)
                                                                action.appendEffect(
                                                                        new RelocateBetweenLocationsEffect(action, kyloTargeted, siteSelected));
                                                            }
                                                        });
                                            }
                                        });
                            }
                        }
                );
                return Collections.singletonList(action);
            }
        }
        return null;
    }
}
