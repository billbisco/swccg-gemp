package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.logic.timing.results.AboutToLoseCardFromTableResult;
import com.gempukku.swccgo.logic.timing.StandardEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.ForfeitCardFromTableEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.UnrespondableEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: A New Hope
 * Title: Gold 2
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Gold 2]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed Gold 2 only takes the place of the 'hit' starfighter: that starfighter is no longer 'hit', but it is not restored
 * to normal (e.g. ion damage stays), which the errata added.
 */
public class Card2_069o extends Card2_069 {
    public Card2_069o() {
        super();
        setGameText("May add 2 pilots or passengers. May forfeit in place of any other starfighter hit by a weapon in Death Star: Trench. Must have pilot aboard to use power, maneuver or hyperspeed.");
        setTextState(new TextState("2_69", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        Filter targetFilter = Filters.and(Filters.your(self), Filters.other(self), Filters.hit, Filters.starfighter, Filters.here(self));

        // Check condition(s)
        // Outside battle a 'hit' starfighter is lost at once, so in an Attack Run this responds to it being about to be lost
        if (GameConditions.isAtLocation(game, self, Filters.Death_Star_Trench)
                && game.getGameState().isDuringAttackRun()
                && TriggerConditions.isAboutToBeLost(game, effectResult, targetFilter)) {
            final AboutToLoseCardFromTableResult result = (AboutToLoseCardFromTableResult) effectResult;
            final PhysicalCard hitStarfighter = result.getCardToBeLost();

            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Forfeit in place of " + GameUtils.getFullName(hitStarfighter));
            action.addAnimationGroup(hitStarfighter);
            // Pay cost(s)
            action.appendCost(
                    new ForfeitCardFromTableEffect(action, self));
            // Allow response(s)
            action.allowResponses("Forfeit in place of " + GameUtils.getCardLink(hitStarfighter),
                    new UnrespondableEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            // Perform result(s)
                            result.getPreventableCardEffect().preventEffectOnCard(hitStarfighter);
                            action.appendEffect(
                                    getSaveStarfighterEffect(action, self, hitStarfighter));
                        }
                    });
            return Collections.singletonList(action);
        }
        // Check condition(s)
        if (TriggerConditions.isResolvingBattleDamageAndAttrition(game, effectResult, playerId)
                && GameConditions.isAtLocation(game, self, Filters.Death_Star_Trench)
                && GameConditions.canTarget(game, self, targetFilter)) {

            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Forfeit in place of other 'hit' starfighter");
            // Choose target(s)
            action.appendTargeting(
                    new TargetCardOnTableEffect(action, playerId, "Choose 'hit' starfighter", targetFilter) {
                        @Override
                        protected void cardTargeted(final int targetGroupId, final PhysicalCard cardTargeted) {
                            action.addAnimationGroup(cardTargeted);
                            // Pay cost(s)
                            action.appendCost(
                                    new ForfeitCardFromTableEffect(action, self));
                            // Allow response(s)
                            action.allowResponses("Forfeit in place of " + GameUtils.getCardLink(cardTargeted),
                                    new UnrespondableEffect(action) {
                                        @Override
                                        protected void performActionResults(Action targetingAction) {
                                            // Perform result(s)
                                            action.appendEffect(
                                                    getSaveStarfighterEffect(action, self, cardTargeted));
                                        }
                                    });
                        }
                    }
            );
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected StandardEffect getSaveStarfighterEffect(Action action, final PhysicalCard self, final PhysicalCard hitStarfighter) {
        return new PassthruEffect(action) {
            @Override
            protected void doPlayEffect(SwccgGame game) {
                game.getGameState().sendMessage(GameUtils.getCardLink(self) + " is forfeited in place of " + GameUtils.getCardLink(hitStarfighter) + ", which is no longer 'hit'");
                hitStarfighter.setHit(false);
                if (hitStarfighter.isSideways()) {
                    game.getGameState().turnCardSideways(game, hitStarfighter, true);
                }
                game.getModifiersQuerying().clearHitOrMadeLostByWeapon(hitStarfighter);
            }
        };
    }
}
