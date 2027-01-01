package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.ForceLossState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.timing.AbstractSuccessfulEffect;
import com.gempukku.swccgo.logic.timing.Action;

/**
 * An effect that makes a card just lost satisfy an additional amount of the current Force loss. The Force loss itself is
 * not reduced, so this also works if the Force loss may not be reduced.
 */
public class SatisfyAdditionalForceLossEffect extends AbstractSuccessfulEffect {
    private final String _playerId;
    private final int _amount;

    /**
     * Creates an effect that satisfies an additional amount of the current Force loss.
     * @param action the action performing this effect
     * @param playerId the player losing Force
     * @param amount the additional amount satisfied
     */
    public SatisfyAdditionalForceLossEffect(Action action, String playerId, int amount) {
        super(action);
        _playerId = playerId;
        _amount = amount;
    }

    @Override
    protected void doPlayEffect(SwccgGame game) {
        GameState gameState = game.getGameState();
        ForceLossState forceLossState = gameState.getTopForceLossState();
        if (forceLossState != null) {
            forceLossState.getLoseForceEffect().satisfyAdditional(game, _amount);
            gameState.sendMessage(_playerId + " satisfies an additional " + _amount + " Force loss");
            return;
        }
        BattleState battleState = gameState.getBattleState();
        if (battleState != null && battleState.isReachedDamageSegment()) {
            battleState.increaseBattleDamageSatisfied(_playerId, _amount);
            gameState.sendMessage(_playerId + " satisfies an additional " + _amount + " battle damage");
        }
    }
}
