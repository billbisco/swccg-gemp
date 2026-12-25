package com.gempukku.swccgo.cards.conditions;

import com.gempukku.swccgo.game.state.DrawDestinyState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.DrawDestinyEffect;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

/**
 * A condition that is fulfilled while the same draw of the destiny draws is being made as when the condition was created
 * (a redraw takes the place of the draw that was canceled), and not during the next draws.
 */
public class DestinyDrawNumberCondition implements Condition {
    private final DrawDestinyEffect _drawDestinyEffect;
    private final int _drawNumber;

    /**
     * Creates a condition that is fulfilled during the current draw, or the redraw that replaces it.
     * @param drawDestinyEffect the effect making the destiny draws
     */
    public DestinyDrawNumberCondition(DrawDestinyEffect drawDestinyEffect) {
        _drawDestinyEffect = drawDestinyEffect;
        _drawNumber = drawDestinyEffect.getNumDestinyDrawnSoFar();
    }

    @Override
    public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
        DrawDestinyState drawDestinyState = gameState.getTopDrawDestinyState();
        return drawDestinyState != null && drawDestinyState.getDrawDestinyEffect() == _drawDestinyEffect
                && _drawDestinyEffect.getNumDestinyDrawnSoFar() == _drawNumber;
    }
}
