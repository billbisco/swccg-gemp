package com.gempukku.swccgo.cards.effects.usage;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.asking.AskHint;
import com.gempukku.swccgo.logic.actions.GameTextAction;
import com.gempukku.swccgo.logic.timing.Action;

/**
 * The limit "once per turn" of a card that activates or retrieves Force, or makes somebody lose Force. With more than two
 * players it is once in the player's own turn and once between two own turns, as in a game for two
 * ({@link ForceInOpponentsTurnEffect}). Goes with GameConditions.isOncePerTurnForForce.
 */
public class ForcePerTurnEffect extends NumTimesPerTurnEffect {
    private final GameTextAction _gameTextAction;

    public ForcePerTurnEffect(GameTextAction action) {
        this(action, 1);
    }

    /** "Twice per turn" */
    public ForcePerTurnEffect(GameTextAction action, int times) {
        super(action, times);
        _gameTextAction = action;
        if (action.getType() == Action.Type.GAME_TEXT_TOP_LEVEL)
            action.setAskHint(AskHint.ONCE_A_ROUND);
    }

    @Override
    public FullEffectResult playEffectReturningResult(SwccgGame game) {
        FullEffectResult result = super.playEffectReturningResult(game);
        if (result.isCarriedOut())
            ForceInOpponentsTurnEffect.note(game, _gameTextAction, _gameTextAction.getPerformingPlayer());
        return result;
    }
}
