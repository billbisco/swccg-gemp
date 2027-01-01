package com.gempukku.swccgo.logic.modifiers;

import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.game.PhysicalCard;

/**
 * A modifier that lets the affected cards move using landspeed regardless of game text that prevents movement.
 */
public class IgnoresGameTextPreventingMovementModifier extends AbstractModifier {
    public IgnoresGameTextPreventingMovementModifier(PhysicalCard source, Filterable affectFilter) {
        super(source, "May move regardless of game text preventing movement", affectFilter, ModifierType.IGNORES_GAME_TEXT_PREVENTING_MOVEMENT);
    }
}
