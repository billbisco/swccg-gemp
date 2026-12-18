package com.gempukku.swccgo.cards.effects;


import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfBattleModifierEffect;
import com.gempukku.swccgo.logic.modifiers.AddsBattleDestinyModifier;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.Action;

/**
 * An effect to "Add X battle destiny".
 */
public class AddBattleDestinyEffect extends AddUntilEndOfBattleModifierEffect {
    private final String _playerId;

    /**
     * Creates an effect to "Add X battle destiny".
     * @param action the action performing this effect
     * @param modifierAmount the number of destiny to add
     */
    public AddBattleDestinyEffect(Action action, int modifierAmount) {
        this(action, modifierAmount, action.getPerformingPlayer());
    }

    /**
     * Creates an effect to "Add X battle destiny".
     * @param action the action performing this effect
     * @param modifierAmount the number of destiny to add
     * @param playerId the player with added destiny
     */
    public AddBattleDestinyEffect(Action action, int modifierAmount, String playerId) {
        super(action, new AddsBattleDestinyModifier(action.getActionSource(), modifierAmount, playerId, true),
                "Adds " + modifierAmount + " battle destiny");
        _playerId = playerId;
    }

    /** Achievements: the card behind this action added battle destiny for the player. Report only. */
    @Override
    protected void afterModifierAdded(SwccgGame game) {
        AchievementListener listener = game.getAchievementListener();
        if (listener != null && _playerId != null && _action.getActionSource() != null)
            listener.onCardFact(game, _playerId, "battle-destiny-added", _action.getActionSource());
    }
}
