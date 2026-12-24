package com.gempukku.swccgo.cards.conditions;

import com.gempukku.swccgo.common.DestinyType;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.DrawDestinyState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.DrawDestinyEffect;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

/**
 * A condition that is fulfilled while a player's first battle destiny of the current battle is being drawn.
 */
public class FirstBattleDestinyBeingDrawnCondition implements Condition {
    private final boolean _alsoBeforeAnyDraw;

    /**
     * Creates a condition that is fulfilled only while the first battle destiny is being drawn.
     */
    public FirstBattleDestinyBeingDrawnCondition() {
        this(false);
    }

    /**
     * Creates a condition that is fulfilled while the first battle destiny is being drawn.
     * @param alsoBeforeAnyDraw true if also fulfilled between draws while a player has not drawn battle destiny yet
     */
    public FirstBattleDestinyBeingDrawnCondition(boolean alsoBeforeAnyDraw) {
        _alsoBeforeAnyDraw = alsoBeforeAnyDraw;
    }

    @Override
    public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
        BattleState battleState = gameState.getBattleState();
        if (battleState == null) {
            return false;
        }
        DrawDestinyState drawDestinyState = gameState.getTopDrawDestinyState();
        if (drawDestinyState == null) {
            return _alsoBeforeAnyDraw
                    && (battleState.getNumBattleDestinyDrawn(gameState.getDarkPlayer()) == 0
                    || battleState.getNumBattleDestinyDrawn(gameState.getLightPlayer()) == 0);
        }
        // The draw being made is counted already; earlier separate draws are counted by the battle
        DrawDestinyEffect effect = drawDestinyState.getDrawDestinyEffect();
        return effect.getDestinyType() == DestinyType.BATTLE_DESTINY
                && effect.getNumDestinyDrawnSoFar() <= 1
                && battleState.getNumBattleDestinyDrawn(effect.getPlayerDrawingDestiny()) == 0;
    }
}
