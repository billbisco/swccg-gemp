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
    private SwccgGame _respondableInGame;
    private Type _type;

    public RecirculateEffect(Action action, String player) {
        super(action);
        _player = player;
    }

    /**
     * Creates an effect that causes the player to re-circulate at the end of a turn. Unlike a re-circulation caused by a
     * card, that player may respond when "about to re-circulate", if able.
     * @param action the action performing this effect
     * @param player the player
     * @param game the game
     */
    public RecirculateEffect(Action action, String player, SwccgGame game) {
        this(action, player);
        _respondableInGame = game;
    }

    /**
     * The responses are only played out when the player has one, so that ordinary turns do not get another decision.
     */
    @Override
    public Type getType() {
        if (_respondableInGame != null) {
            SwccgGame game = _respondableInGame;
            _respondableInGame = null;
            if (!game.getActionsEnvironment().getOptionalBeforeActions(_player, this).isEmpty()) {
                _type = Type.BEFORE_RECIRCULATE;
            }
        }
        return _type;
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
