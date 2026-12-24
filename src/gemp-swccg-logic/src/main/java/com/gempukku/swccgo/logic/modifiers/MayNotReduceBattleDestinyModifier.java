package com.gempukku.swccgo.logic.modifiers;

import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.conditions.Condition;

/**
 * A modifier that prevents just drawn battle destinies from being reduced (they may still be increased).
 */
public class MayNotReduceBattleDestinyModifier extends AbstractModifier {

    /**
     * Creates a modifier that prevents battle destiny draws of either player from being reduced.
     * @param source the source of the modifier
     * @param locationFilter the filter for battle locations
     * @param condition the condition that must be fulfilled for the modifier to be in effect
     */
    public MayNotReduceBattleDestinyModifier(PhysicalCard source, Filterable locationFilter, Condition condition) {
        super(source, null, Filters.and(locationFilter, Filters.battleLocation), condition, ModifierType.MAY_NOT_REDUCE_BATTLE_DESTINY, true);
    }
}
