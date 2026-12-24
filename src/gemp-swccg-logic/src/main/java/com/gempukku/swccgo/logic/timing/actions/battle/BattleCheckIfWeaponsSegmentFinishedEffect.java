package com.gempukku.swccgo.logic.timing.actions.battle;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.AbstractSuccessfulEffect;

import java.util.Collections;

/**
 * An effect that checks if the battle can continue and schedules the next effect.
 */
class BattleCheckIfWeaponsSegmentFinishedEffect extends AbstractSuccessfulEffect {

    /**
     * Creates an effect that checks if the battle can continue and schedules the next effect.
     * @param action the action performing this effect
     */
    BattleCheckIfWeaponsSegmentFinishedEffect(BattleWeaponsSegmentAction action) {
        super(action);
    }

    @Override
    protected void doPlayEffect(SwccgGame game) {
        BattleWeaponsSegmentAction battleWeaponsSegmentAction = (BattleWeaponsSegmentAction) _action;

        if (battleWeaponsSegmentAction.getSideTurns() != null) {
            if (game.getGameState().getBattleState().canContinue(game)) {
                battleWeaponsSegmentAction.updateSides(game);
                if (battleWeaponsSegmentAction.getSideTurns().next() != null)
                    battleWeaponsSegmentAction.appendEffect(new BattlePlayerPlaysNextActionEffect(battleWeaponsSegmentAction));
                else
                    game.getGameState().getBattleState().setAsked(null, Collections.<String>emptySet(), Collections.<String>emptySet());
            }
        }
        else if (game.getGameState().getBattleState().canContinue(game) && (battleWeaponsSegmentAction.getConsecutivePasses() < battleWeaponsSegmentAction.getPlayOrder().getPlayerCount())) {
            battleWeaponsSegmentAction.appendEffect(
                    new BattlePlayerPlaysNextActionEffect(battleWeaponsSegmentAction));
        }
    }
}
