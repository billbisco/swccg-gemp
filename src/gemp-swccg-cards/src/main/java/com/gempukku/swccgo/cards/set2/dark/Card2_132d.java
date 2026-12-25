package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.SatisfyAllBattleDamageEffect;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Title: Ghhhk
 * Text state: d (Revised A New Hope, white border (Decipher, September 1998); docs/legacy-versions.md "Text states")
 * <p>
 * You must have forfeited a card, and every card of yours in the battle must be gone; the current card only asks that none is left that can be forfeited.
 */
public class Card2_132d extends Card2_132 {
    public Card2_132d() {
        super();
        setGameText("If you just forfeited all your cards that participated in a battle you lost, cancel all remaining battle damage. (Immune to Sense.) OR Cancel Nightfall.");
        setTextState(new TextState("2_132", "D-E1",
                "Revised A New Hope, white border (Decipher, September 1998)",
                LocalDate.of(1998, 9, 1), LocalDate.of(2023, 8, 16)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, SwccgGame game, EffectResult effectResult, PhysicalCard self) {
        // Check condition(s)
        if (TriggerConditions.isResolvingBattleDamageAndAttrition(game, effectResult, playerId)
                && GameConditions.isDuringBattleLostBy(game, playerId)
                && GameConditions.isBattleDamageRemaining(game, playerId)
                && forfeitedAll(game, self)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            action.setText("Cancel all remaining battle damage");
            action.setImmuneTo(Title.Sense);
            // Allow response(s)
            action.allowResponses(
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            // Perform result(s)
                            action.appendEffect(
                                    new SatisfyAllBattleDamageEffect(action, playerId));
                        }
                    }
            );
            return Collections.singletonList(action);
        }
        return null;
    }

    /**
     * "If you just forfeited all your cards that participated in a battle you lost": at least one card forfeited
     * and none of your characters, starships or vehicles left in the battle, also none that may not be forfeited.
     */
    private static boolean forfeitedAll(SwccgGame game, PhysicalCard self) {
        Set<PhysicalCard> forfeited = game.getModifiersQuerying().getForfeitedFromLocationsThisTurn().get(game.getGameState().getBattleLocation());
        return forfeited != null && Filters.canSpot(forfeited, game, Filters.your(self))
                && !GameConditions.canSpot(game, self, Filters.and(Filters.your(self), Filters.participatingInBattle, Filters.or(Filters.character, Filters.starship, Filters.vehicle)));
    }
}
