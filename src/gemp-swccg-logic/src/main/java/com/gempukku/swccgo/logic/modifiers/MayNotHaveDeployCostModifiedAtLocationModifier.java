package com.gempukku.swccgo.logic.modifiers;

import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

/**
 * A modifier that causes specified cards to not have their deploy cost modified (by either player) when they deploy to
 * specified locations or to cards there.
 */
public class MayNotHaveDeployCostModifiedAtLocationModifier extends AbstractModifier {
    private final Filter _locationFilter;

    /**
     * Creates the modifier.
     * @param source the source of the modifier
     * @param affectFilter the filter for cards being deployed
     * @param locationFilter the filter for the locations deployed to
     */
    public MayNotHaveDeployCostModifiedAtLocationModifier(PhysicalCard source, Filterable affectFilter, Filterable locationFilter) {
        super(source, "May not have deploy cost modified here", affectFilter, ModifierType.MAY_NOT_HAVE_DEPLOY_COST_MODIFIED_AT_LOCATION, true);
        _locationFilter = Filters.and(locationFilter);
    }

    /**
     * Determines if the modifier applies when deploying to the specified location.
     * @param gameState the game state
     * @param modifiersQuerying the modifiers querying
     * @param location the location deployed to
     * @return true or false
     */
    public boolean appliesToDeployLocation(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard location) {
        return _locationFilter.accepts(gameState, modifiersQuerying, location);
    }
}
