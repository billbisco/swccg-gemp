package com.gempukku.swccgo.cards.set1106.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerForceLossEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.ForceLossState;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnModifierEffect;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.ReduceForceLossEffect;
import com.gempukku.swccgo.logic.modifiers.ForceLossMinimumModifier;
import com.gempukku.swccgo.logic.modifiers.UseOpponentsForceIconsWhenActivatingModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Imperial Decree (V)
 * Text state: o (Original Virtual Set 6 slip (by 12 January 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Also reduces a Force drain at a non-battleground location.
 */
public class Card1106_038o extends Card1106_038 {
    public Card1106_038o() {
        super();
        setGameText("Deploy on table. While you occupy X battlegrounds, whenever you are about to lose Force (except from Force drains at a battleground, battle damage, or your card) you may reduce that loss by X to a minimum of 1 (may not be further reduced). At the beginning of your turn, you may lose 1 Force to activate based on opponent's Force icons rather than your own. [Immune to Alter]");
        setTextState(new TextState("1106_38", "Printed",
                "Original Virtual Set 6 slip (by 12 January 2004)",
                LocalDate.of(2004, 1, 12), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();

        GameTextActionId activateActionId = GameTextActionId.LEGACY__IMPERIAL_DECREE_V__ACTIVATE_USING_LIGHT_ICONS;
        if (TriggerConditions.isStartOfYourTurn(game, effectResult, playerId)
                && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, activateActionId)) {
            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, playerId, gameTextSourceCardId, activateActionId);
            action.setText("Activate using Light Side icons");
            action.setActionMsg("Lose 1 Force to activate this turn using opponent's Force icons");
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendCost(
                    new LoseForceEffect(action, playerId, 1, true));
            action.appendEffect(
                    new AddUntilEndOfTurnModifierEffect(action,
                            new UseOpponentsForceIconsWhenActivatingModifier(self, playerId),
                            "uses opponent's Force icons when activating Force"));
            actions.add(action);
        }

        GameTextActionId reduceActionId = GameTextActionId.OTHER_CARD_ACTION_1;
        if (TriggerConditions.isAboutToLoseForceMoreThan(game, effectResult, playerId, 1)
                && !TriggerConditions.isAboutToLoseForceFromCard(game, effectResult, playerId, Filters.your(self))
                && !TriggerConditions.isAboutToLoseForceFromBattleDamage(game, effectResult, playerId)
                && !TriggerConditions.isAboutToLoseForceFromForceDrainAt(game, effectResult, playerId, Filters.battleground)
                && GameConditions.canReduceForceLoss(game)
                && GameConditions.isOncePerForceLoss(game, self, playerId, gameTextSourceCardId, reduceActionId)) {
            int numToReduce = Filters.countTopLocationsOnTable(game, Filters.and(Filters.battleground, Filters.occupies(playerId)));
            if (numToReduce > 0) {
                final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, reduceActionId);
                action.setText("Reduce Force loss by " + numToReduce);
                action.setActionMsg("Reduce Force loss by " + numToReduce + " (to a minimum of 1)");
                action.appendUsage(
                        new OncePerForceLossEffect(action));
                action.appendEffect(
                        new ReduceForceLossEffect(action, playerId, numToReduce, 1));
                // "may not be further reduced"
                action.appendEffect(
                        new PassthruEffect(action) {
                            @Override
                            protected void doPlayEffect(SwccgGame game) {
                                ForceLossState forceLossState = game.getGameState().getTopForceLossState();
                                if (forceLossState != null) {
                                    int remaining = (int) forceLossState.getLoseForceEffect().getForceLossRemaining(game);
                                    game.getModifiersEnvironment().addUntilEndOfForceLossModifier(
                                            new ForceLossMinimumModifier(self, remaining, playerId, forceLossState.getId()));
                                }
                            }
                        });
                actions.add(action);
            }
        }

        return actions.isEmpty() ? null : actions;
    }
}
