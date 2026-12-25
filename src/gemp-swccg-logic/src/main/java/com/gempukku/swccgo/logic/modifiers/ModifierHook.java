package com.gempukku.swccgo.logic.modifiers;

import com.gempukku.swccgo.logic.timing.Snapshotable;

public interface ModifierHook extends Snapshotable<ModifierHook> {
    void stop();

    /** The modifier that this hook keeps in the game. */
    Modifier getModifier();

    /** Puts this modifier, made of the same line of the same card, in the place of the one there was. */
    void replaceWith(Modifier modifier);
}
