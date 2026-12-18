package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.Action;

/**
 * An effect that adds a modifier until the end of battle.
 */
public class AddUntilEndOfBattleModifierEffect extends AddModifierWithDurationEffect {

    /**
     * Creates an effect that adds a modifier until the end of battle.
     * @param action the action adding the modifier
     * @param modifier the modifier
     * @param actionMsg the action message
     */
    public AddUntilEndOfBattleModifierEffect(Action action, Modifier modifier, String actionMsg) {
        super(action, modifier, actionMsg);
    }

    @Override
    public final void doPlayEffect(SwccgGame game) {
        sendMsg(game);
        game.getModifiersEnvironment().addUntilEndOfBattleModifier(_modifier);
        afterModifierAdded(game);
    }

    /**
     * Called once the modifier is in place. Subclasses use it only to report to the achievement listener; it must not
     * change the game.
     * @param game the game
     */
    protected void afterModifierAdded(SwccgGame game) {
    }
}
