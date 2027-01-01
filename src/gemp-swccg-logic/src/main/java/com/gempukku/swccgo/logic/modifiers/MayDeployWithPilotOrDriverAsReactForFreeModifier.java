package com.gempukku.swccgo.logic.modifiers;

import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.conditions.Condition;

/**
 * A modifier which allows the source card to deploy for free as a 'react' with a pilot or driver.
 */
public class MayDeployWithPilotOrDriverAsReactForFreeModifier extends MayDeployWithPilotOrDriverAsReactToTargetModifier {

    /**
     * Creates a modifier which allows the source card to deploy for free as a 'react' with a pilot or driver accepted by
     * the pilot or driver filter.
     * @param source the source of the modifier
     * @param condition the condition that must be fulfilled for the modifier to be in effect
     * @param pilotOrDriverFilter the pilot or driver filter
     */
    public MayDeployWithPilotOrDriverAsReactForFreeModifier(PhysicalCard source, Condition condition, Filterable pilotOrDriverFilter) {
        super(source, condition, pilotOrDriverFilter, Filters.any, 0);
    }

    @Override
    public boolean isReactForFree() {
        return true;
    }
}
