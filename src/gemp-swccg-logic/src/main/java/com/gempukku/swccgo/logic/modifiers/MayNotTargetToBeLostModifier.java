package com.gempukku.swccgo.logic.modifiers;

import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

/**
 * A modifier that prevents affected cards from being targeted to be lost.
 */
public class MayNotTargetToBeLostModifier extends AbstractModifier {
    private final Filter _targetedByFilter;

    /**
     * Creates a modifier that prevents affected cards from being targeted to be lost.
     * @param source the source of the modifier
     * @param affectFilter the filter for affected cards
     */
    public MayNotTargetToBeLostModifier(PhysicalCard source, Filterable affectFilter) {
        super(source, "May not target to be lost", affectFilter, ModifierType.MAY_NOT_TARGET_TO_BE_LOST);
        _targetedByFilter = Filters.any;
    }

    /**
     * Creates a modifier that prevents affected cards from being targeted to be lost.
     * @param source the source of the modifier
     * @param affectFilter the filter for affected cards
     * @param condition the condition for the modifier to take effect
     */
    public MayNotTargetToBeLostModifier(PhysicalCard source, Filterable affectFilter, Condition condition) {
        super(source, "May not target to be lost", affectFilter, condition, ModifierType.MAY_NOT_TARGET_TO_BE_LOST);
        _targetedByFilter = Filters.any;
    }

    /**
     * Creates a modifier that prevents affected cards from being targeted to be lost by specified cards.
     * @param source the source of the modifier
     * @param affectFilter the filter for affected cards
     * @param targetedByFilter the filter for cards that may not target the affected cards to be lost
     */
    public MayNotTargetToBeLostModifier(PhysicalCard source, Filterable affectFilter, Filterable targetedByFilter) {
        super(source, "May not target to be lost", affectFilter, null, ModifierType.MAY_NOT_TARGET_TO_BE_LOST, true);
        _targetedByFilter = Filters.and(targetedByFilter);
    }

    @Override
    public boolean isAffectedTarget(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard targetCard) {
        return targetCard == null || _targetedByFilter.accepts(gameState, modifiersQuerying, targetCard);
    }
}
