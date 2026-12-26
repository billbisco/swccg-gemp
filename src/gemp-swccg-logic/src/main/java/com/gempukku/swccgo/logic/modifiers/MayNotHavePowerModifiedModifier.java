package com.gempukku.swccgo.logic.modifiers;

import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.game.PhysicalCard;

/**
 * A modifier for not being able to have power modified, up or down. A reset is not a modifier (Advanced Rulebook, "Modifiers"
 * and "Reset") and still works.
 */
public class MayNotHavePowerModifiedModifier extends AbstractModifier {

    /**
     * Creates a modifier for not being able to have power modified.
     * @param source the source of the modifier
     * @param affectFilter the filter for cards that may not have power modified
     * @param playerId the player not allowed to modify power of affected cards
     */
    public MayNotHavePowerModifiedModifier(PhysicalCard source, Filterable affectFilter, String playerId) {
        super(source, "May not have power modified by " + playerId, affectFilter, null, ModifierType.MAY_NOT_HAVE_POWER_MODIFIED, true);
        _playerId = playerId;
    }
}
