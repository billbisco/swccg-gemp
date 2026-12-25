package com.gempukku.swccgo.cards.effects;

import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.timing.AbstractSuccessfulEffect;
import com.gempukku.swccgo.logic.timing.Action;

/**
 * An effect that satisfies all remaining battle damage and attrition against the specified player.
 */
public class SatisfyAllBattleDamageAndAttritionEffect extends AbstractSuccessfulEffect {
    private String _playerId;

    /**
     * Creates an effect that satisfies all remaining battle damage and attrition against the specified player.
     * @param action the action performing this effect
     * @param playerId the player whose battle damage and attrition are satisfied
     */
    public SatisfyAllBattleDamageAndAttritionEffect(Action action, String playerId) {
        super(action);
        _playerId = playerId;
    }

    @Override
    protected void doPlayEffect(SwccgGame game) {
        GameState gameState = game.getGameState();
        BattleState battleState = gameState.getBattleState();

        gameState.sendMessage(_playerId + "'s remaining battle damage and attrition is satisfied");
        // Achievements: the card whose action satisfied it (Klaatu forfeiting a transport vehicle). Report only.
        AchievementListener listener = game.getAchievementListener();
        if (listener != null && _action.getActionSource() != null)
            listener.onCardFact(game, _playerId, "damage-and-attrition-satisfied", _action.getActionSource());
        if (!game.getModifiersQuerying().mayNotIgnoreBattleDamageUsingCard(gameState, _playerId, _action.getActionSource()))
            battleState.satisfyAllBattleDamage(_playerId);
        battleState.satisfyAllAttrition(_playerId);
    }
}
