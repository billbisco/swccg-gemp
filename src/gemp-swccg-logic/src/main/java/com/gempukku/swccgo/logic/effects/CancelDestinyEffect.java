package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.common.DestinyType;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.DrawDestinyState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TriggerAction;
import com.gempukku.swccgo.logic.timing.AbstractSuccessfulEffect;
import com.gempukku.swccgo.logic.timing.Action;

/**
 * An effect that cancels the just drawn destiny.
 */
public class CancelDestinyEffect extends AbstractSuccessfulEffect {

    /**
     * Creates an effect that cancels the just drawn destiny.
     * @param action the action performing this effect
     */
    public CancelDestinyEffect(Action action) {
        super(action);
    }

    @Override
    protected void doPlayEffect(SwccgGame game) {
        GameState gameState = game.getGameState();
        DrawDestinyState drawDestinyState = gameState.getTopDrawDestinyState();
        if (drawDestinyState != null) {
            DrawDestinyEffect drawDestinyEffect = drawDestinyState.getDrawDestinyEffect();
            if (!drawDestinyEffect.isDestinyCanceled()
                    && drawDestinyEffect.getDrawnDestinyCard() != null
                    && !drawDestinyEffect.mayNotBeCanceledByPlayer(_action.getPerformingPlayer())) {

                // This effect has no type (so no response windows), but required triggers may still react to the cancel
                for (TriggerAction requiredTrigger : game.getActionsEnvironment().getRequiredBeforeTriggers(this)) {
                    game.getActionsEnvironment().addActionToStack(requiredTrigger);
                }

                gameState.sendMessage(_action.getPerformingPlayer() + " cancels " + drawDestinyEffect.getPlayerDrawingDestiny() + "'s "
                        + drawDestinyEffect.getDestinyType().getHumanReadable() + " draw of " + GameUtils.getCardLink(drawDestinyEffect.getDrawnDestinyCard()));
                drawDestinyEffect.cancelDestiny(_action.getPerformingPlayer(), false);
                // Just-drawn battle destinies never enter the recorded draw list; still count
                // them toward draw-number checks. Attrition gates use uncanceled remaining draws.
                if (drawDestinyEffect.getDestinyType() == DestinyType.BATTLE_DESTINY) {
                    BattleState battleState = gameState.getBattleState();
                    if (battleState != null) {
                        battleState.incrementNumBattleDestinyDrawn(drawDestinyEffect.getPlayerDrawingDestiny());
                    }
                }
            }
        }
    }
}
