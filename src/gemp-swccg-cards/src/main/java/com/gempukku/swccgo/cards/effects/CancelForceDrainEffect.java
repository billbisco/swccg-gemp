package com.gempukku.swccgo.cards.effects;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.ForceDrainState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.timing.AbstractStandardEffect;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.Action;

/**
 * An effect that cancels the current Force drain.
 */
public class CancelForceDrainEffect extends AbstractStandardEffect {

    /**
     * Creates an effect that cancels the current Force drain.
     * @param action the action performing this effect
     */
    public CancelForceDrainEffect(Action action) {
        super(action);
    }

    @Override
    public boolean isPlayableInFull(SwccgGame game) {
        return canPerformingPlayerCancelForceDrain(game);
    }

    @Override
    protected FullEffectResult playEffectReturningResult(SwccgGame game) {
        if (!canPerformingPlayerCancelForceDrain(game))
            return new FullEffectResult(false);

        ForceDrainState forceDrainState = game.getGameState().getForceDrainState();
        forceDrainState.cancel();
        if (_action.getPerformingPlayer() != null)
            game.getGameState().sendMessage(_action.getPerformingPlayer() + " cancels Force drain at " + GameUtils.getCardLink(forceDrainState.getLocation()) + " using " + GameUtils.getCardLink(_action.getActionSource()));
        else
            game.getGameState().sendMessage(GameUtils.getCardLink(_action.getActionSource()) + " cancels Force drain at " + GameUtils.getCardLink(forceDrainState.getLocation()));

        String playerCanceling = _action.getPerformingPlayer();
        if (playerCanceling == null && _action.getActionSource() != null)
            playerCanceling = _action.getActionSource().getOwner();
        AchievementListener listener = game.getAchievementListener();
        if (listener != null && playerCanceling != null) {
            listener.onFact(game, playerCanceling, "drain-canceled");
            // Same moment with the card that canceled it (Counter Surprise Assault, Surprise Counter Assault, ...).
            if (_action.getActionSource() != null)
                listener.onCardFact(game, playerCanceling, "drain-canceled-with", _action.getActionSource());
        }

        return new FullEffectResult(true);
    }

    /**
     * Private method to determine if current Force drain can be canceled performing player.
     * @param game the game
     * @return true or false
     */
    private boolean canPerformingPlayerCancelForceDrain(SwccgGame game) {
        ForceDrainState forceDrainState = game.getGameState().getForceDrainState();
        // Required game text triggers have no performing player; the card's owner is then the one canceling, so a
        // "may not cancel" restriction on that player still applies.
        String playerCanceling = _action.getPerformingPlayer();
        if (playerCanceling == null && _action.getActionSource() != null)
            playerCanceling = _action.getActionSource().getOwner();
        return forceDrainState != null && forceDrainState.canContinue()
                && !game.getModifiersQuerying().cantCancelForceDrainAtLocation(game.getGameState(), forceDrainState.getLocation(), _action.getActionSource(), playerCanceling, forceDrainState.getPlayerId());
    }
}
