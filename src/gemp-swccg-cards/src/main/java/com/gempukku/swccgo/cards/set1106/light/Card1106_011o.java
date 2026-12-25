package com.gempukku.swccgo.cards.set1106.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.SetWhileInPlayDataEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerForceLossEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.ForceLossState;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.ReduceForceLossEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Imperial Atrocity (V)
 * Text state: o (Original Virtual Set 6 slip (by 12 January 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Also reduces the Force your own cards make you lose.
 */
public class Card1106_011o extends Card1106_011 {
    public Card1106_011o() {
        super();
        setGameText("If you are about to lose Force during opponent's control phase, deploy on table to reduce that loss by 2. Whenever you are about to lose Force during opponent's control phase (except from a Force drain at a battleground) cumulatively reduce that Force loss by 1 (once per copy of this card, to a minimum of 1).");
        setTextState(new TextState("1106_11", "Printed",
                "Original Virtual Set 6 slip (by 12 January 2004)",
                LocalDate.of(2004, 1, 12), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(final SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = new LinkedList<>();
        String playerId = self.getOwner();

        GameTextActionId gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_1;
        if (TriggerConditions.justDeployed(game, effectResult, self)
                && self.getWhileInPlayData() != null) {

            //first reduce it by 2
            if (GameConditions.canReduceForceLoss(game)
                    && self.getWhileInPlayData().getForceLossState() != null) {

                ForceLossState forceLossState = self.getWhileInPlayData().getForceLossState();

                final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
                action.setPerformingPlayer(playerId);
                action.setText("Reduce Force loss by 2");

                action.appendUsage(
                        new OncePerForceLossEffect(action));
                action.appendCost(
                        new SetWhileInPlayDataEffect(action, self, null));
                // Perform result(s)
                action.appendEffect(
                        new ReduceForceLossEffect(action, playerId, 2, 0, false, forceLossState));
                actions.add(action);
            }
        }

        // Whenever you lose Force during opponent's control phase (except from a Force drain at a battleground or your card),
        // that loss is cumulatively -1 (to a minimum of 1).
        gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_2;
        if (TriggerConditions.isAboutToLoseForce(game, effectResult, playerId)
                && GameConditions.isDuringOpponentsPhase(game, playerId, Phase.CONTROL)
                && !TriggerConditions.isAboutToLoseForceFromCard(game, effectResult, playerId, Filters.immuneToCardTitle(self.getTitle()))
                && !TriggerConditions.isAboutToLoseForceFromForceDrainAt(game, effectResult, playerId, Filters.battleground)
                && GameConditions.canReduceForceLoss(game)
                && GameConditions.isOncePerForceLoss(game, self, gameTextSourceCardId, gameTextActionId)) {

            final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setPerformingPlayer(playerId);
            action.setText("Cumulatively reduce Force loss by 1");
            action.setActionMsg("Cumulatively reduce Force loss by 1 (to a minimum of 1)");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerForceLossEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new ReduceForceLossEffect(action, playerId, 1, 1).cumulatively());
            actions.add(action);
        }

        return actions;
    }
}
