package com.gempukku.swccgo.cards.actions;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.DestinyType;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.DrawDestinyState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfBattleModifierEffect;
import com.gempukku.swccgo.logic.effects.CancelDestinyAndCauseRedrawEffect;
import com.gempukku.swccgo.logic.effects.DrawDestinyEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.SetDestinyEvenIfCanceledEffect;
import com.gempukku.swccgo.logic.modifiers.MayNotModifyBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.DestinyDrawnResult;

import java.util.Collections;
import java.util.List;

/**
 * Darklighter Spin (V) and Watch Your Back! (V): "If opponent just modified your battle destiny draw, cancel and redraw
 * it (it may not be modified). OR If opponent just canceled your battle destiny draw, make that destiny = X instead,
 * where X is the number of battlegrounds you occupy."
 */
public class RescueBattleDestinyActionBuilder {
    private RescueBattleDestinyActionBuilder() {
    }

    public static List<PlayInterruptAction> build(final String playerId, final SwccgGame game, EffectResult effectResult, final PhysicalCard self) {
        // isBattleDestinyJustDrawnBy excludes canceled destinies, so the "just canceled" clause
        // has to match DESTINY_DRAWN directly after opponent cancels in this same window.
        if (effectResult.getType() != EffectResult.Type.DESTINY_DRAWN
                || ((DestinyDrawnResult) effectResult).getDestinyType() != DestinyType.BATTLE_DESTINY
                || !playerId.equals(effectResult.getPerformingPlayerId()))
            return Collections.emptyList();
        DrawDestinyState drawDestinyState = game.getGameState().getTopDrawDestinyState();
        if (drawDestinyState == null)
            return Collections.emptyList();
        final DrawDestinyEffect draw = drawDestinyState.getDrawDestinyEffect();
        if (draw.getDestinyType() != DestinyType.BATTLE_DESTINY || !playerId.equals(draw.getPlayerDrawingDestiny()))
            return Collections.emptyList();
        String opponent = game.getOpponent(playerId);

        if (draw.isDestinyCanceled()) {
            if (!opponent.equals(draw.getCanceledByPlayer()))
                return Collections.emptyList();
            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            action.setText("Set canceled battle destiny to " + battlegroundsOccupied(game, playerId));
            action.allowResponses("Make that destiny = " + battlegroundsOccupied(game, playerId),
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            action.appendEffect(
                                    new SetDestinyEvenIfCanceledEffect(action, battlegroundsOccupied(game, playerId)));
                        }
                    }
            );
            return Collections.singletonList(action);
        }

        if (!opponent.equals(draw.getLastModifiedByPlayer())
                || Math.abs(draw.getDestinyDrawValueModification()) <= 0.001f
                || !GameConditions.canCancelDestinyAndCauseRedraw(game, playerId))
            return Collections.emptyList();
        final PlayInterruptAction action = new PlayInterruptAction(game, self);
        action.setText("Cancel and redraw battle destiny");
        action.allowResponses("Cancel and redraw battle destiny (it may not be modified)",
                new RespondablePlayCardEffect(action) {
                    @Override
                    protected void performActionResults(Action targetingAction) {
                        action.appendEffect(
                                new CancelDestinyAndCauseRedrawEffect(action));
                        // only the redraw, not later battle destiny draws
                        final int numDrawn = draw.getNumDrawnSoFar();
                        Condition isTheRedraw = new Condition() {
                            @Override
                            public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
                                DrawDestinyState current = gameState.getTopDrawDestinyState();
                                return current != null && current.getDrawDestinyEffect() == draw && draw.getNumDrawnSoFar() <= numDrawn;
                            }
                        };
                        action.appendEffect(
                                new AddUntilEndOfBattleModifierEffect(action,
                                        new MayNotModifyBattleDestinyModifier(self, playerId, isTheRedraw),
                                        "Redrawn battle destiny may not be modified"));
                    }
                }
        );
        return Collections.singletonList(action);
    }

    private static int battlegroundsOccupied(SwccgGame game, String playerId) {
        return Filters.filterTopLocationsOnTable(game, Filters.and(Filters.battleground, Filters.occupies(playerId))).size();
    }
}
