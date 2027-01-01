package com.gempukku.swccgo.cards.effects;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.timing.AbstractSuccessfulEffect;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.Action;

/**
 * An effect that satisfies all remaining battle damage against the specified player.
 */
public class SatisfyAllBattleDamageEffect extends AbstractSuccessfulEffect {
    private String _playerId;

    /**
     * Creates an effect that satisfies all remaining battle damage against the specified player.
     * @param action the action performing this effect
     * @param playerId the player whose battle damage is satisfied
     */
    public SatisfyAllBattleDamageEffect(Action action, String playerId) {
        super(action);
        _playerId = playerId;
    }

    @Override
    protected void doPlayEffect(SwccgGame game) {
        GameState gameState = game.getGameState();
        BattleState battleState = gameState.getBattleState();
        if (game.getModifiersQuerying().mayNotIgnoreBattleDamageUsingCard(gameState, _playerId, _action.getActionSource())) {
            gameState.sendMessage(_playerId + " may not use an Effect's game text to ignore battle damage");
            return;
        }

        gameState.sendMessage(_playerId + "'s remaining battle damage is satisfied");
        // Achievements: how much battle damage the card canceled (Houjix, Ghhhk).
        AchievementListener listener = game.getAchievementListener();
        if (listener != null && _action.getActionSource() != null)
            listener.onCardFact(game, _playerId, "battle-damage-canceled|" + Math.round(battleState.getBattleDamageRemaining(game, _playerId)), _action.getActionSource());
        battleState.satisfyAllBattleDamage(_playerId);
    }
}
