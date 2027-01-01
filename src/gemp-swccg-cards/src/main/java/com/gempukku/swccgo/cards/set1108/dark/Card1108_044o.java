package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.decisions.IntegerAwaitingDecision;
import com.gempukku.swccgo.logic.effects.ActivateForceEffect;
import com.gempukku.swccgo.logic.effects.DrawDestinyEffect;
import com.gempukku.swccgo.logic.effects.PlaceCardInUsedPileFromTableEffect;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Title: Sacrifice (V)
 * Text state: o (Original Virtual Set 8 slip (24 November 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Any of your Effects may be targeted, and it stays on table if the draw fails.
 */
public class Card1108_044o extends Card1108_044 {
    public Card1108_044o() {
        super();
        setGameText("If opponent just initiated a battle against you, target one of your Effects on table. Draw destiny. If destiny < Effect's destiny number, place target in your Used Pile to activate Force up to target's destiny number.");
        setTextState(new TextState("1108_44", "Printed",
                "Original Virtual Set 8 slip (24 November 2004)",
                LocalDate.of(2004, 11, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, SwccgGame game, final EffectResult effectResult, final PhysicalCard self) {
        final String opponent = game.getOpponent(playerId);
        Filter targetFilter = Filters.and(Filters.your(self), Filters.Effect);
        if (TriggerConditions.battleInitiated(game, effectResult, opponent)
                && GameConditions.canTarget(game, self, targetFilter)) {
            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            action.setText("Target Effect and draw destiny");
            action.appendTargeting(
                    new TargetCardOnTableEffect(action, playerId, "Choose Effect", targetFilter) {
                        @Override
                        protected void cardTargeted(final int targetGroupId, PhysicalCard targetedCard) {
                            action.addAnimationGroup(targetedCard);
                            action.allowResponses(
                                    new RespondablePlayCardEffect(action) {
                                        @Override
                                        protected void performActionResults(Action targetingAction) {
                                            final PhysicalCard finalTarget = action.getPrimaryTargetCard(targetGroupId);
                                            action.appendEffect(
                                                    new DrawDestinyEffect(action, playerId) {
                                                        @Override
                                                        protected void destinyDraws(SwccgGame game, List<PhysicalCard> destinyCardDraws, List<Float> destinyDrawValues, Float totalDestiny) {
                                                            
                                                            final int x = (int) game.getModifiersQuerying().getDestiny(game.getGameState(), finalTarget);
                                                                if (totalDestiny == null || totalDestiny >= x)
                                                                    return;
                                                                action.appendEffect(
                                                                        new PlaceCardInUsedPileFromTableEffect(action, finalTarget));
                                                            if (totalDestiny != null && totalDestiny < x && x > 0 && GameConditions.canActivateForce(game, playerId)) {
                                                                action.appendEffect(
                                                                        new PlayoutDecisionEffect(action, playerId,
                                                                                new IntegerAwaitingDecision("Choose Force to activate", 0, x, x) {
                                                                                    @Override
                                                                                    public void decisionMade(int result) throws DecisionResultInvalidException {
                                                                                        action.appendEffect(
                                                                                                new ActivateForceEffect(action, playerId, result));
                                                                                    }
                                                                                }
                                                                        )
                                                                );
                                                            }
                                                        }
                                                    });
                                        }
                                    }
                            );
                        }
                    });
            return Collections.singletonList(action);
        }
        return null;
    }
}
