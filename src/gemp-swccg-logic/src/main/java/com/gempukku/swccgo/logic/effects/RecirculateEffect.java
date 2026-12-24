package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.timing.AbstractStandardEffect;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.results.RecirculateResult;

public class RecirculateEffect extends AbstractStandardEffect {
    private String _player;
    private boolean _respondable;

    public RecirculateEffect(Action action, String player) {
        super(action);
        _player = player;
    }

    /**
     * Sets whether players get to respond before the re-circulation ("if you are about to re-circulate ...").
     * @param respondable true if players may respond, otherwise false
     */
    public void setRespondable(boolean respondable) {
        _respondable = respondable;
    }

    @Override
    public Type getType() {
        return _respondable ? Type.RESPONDABLE_EFFECT : null;
    }

    @Override
    public String getText(SwccgGame game) {
        return "About to re-circulate";
    }

    @Override
    public boolean isPlayableInFull(SwccgGame game) {
        return true;
    }

    @Override
    protected FullEffectResult playEffectReturningResult(SwccgGame game) {
        GameState gameState = game.getGameState();
        if (!gameState.getUsedPile(_player).isEmpty()) {
            gameState.sendMessage(_player + " re-circulates");
            gameState.recirculate(_player);
            game.getActionsEnvironment().emitEffectResult(new RecirculateResult(_action.getPerformingPlayer()));
            // Achievements (report only): a card made this player re-circulate (the end-of-turn re-circulation is a
            // game process with no source card). Reported for the card's owner, the player who made it happen.
            PhysicalCard source = _action.getActionSource();
            AchievementListener listener = game.getAchievementListener();
            if (listener != null && source != null && source.getOwner() != null)
                listener.onCardFact(game, source.getOwner(), "recirculated-by-card", source);
            return new FullEffectResult(true);
        }
        return new FullEffectResult(false);
    }
}
