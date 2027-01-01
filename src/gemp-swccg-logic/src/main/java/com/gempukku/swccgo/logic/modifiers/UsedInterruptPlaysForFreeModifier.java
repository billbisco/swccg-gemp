package com.gempukku.swccgo.logic.modifiers;

import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.conditions.Condition;

/**
 * A modifier that causes Interrupts to play for free when they are played as Used Interrupts.
 */
public class UsedInterruptPlaysForFreeModifier extends AbstractModifier {
    public UsedInterruptPlaysForFreeModifier(PhysicalCard source, Filterable affectFilter, Condition condition) {
        super(source, "Plays for free as a Used Interrupt", Filters.and(Filters.Interrupt, affectFilter), condition, ModifierType.USED_INTERRUPT_PLAYS_FOR_FREE, true);
    }
}
