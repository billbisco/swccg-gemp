package com.gempukku.swccgo.cards.evaluators;

import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.evaluators.BaseEvaluator;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

/**
 * An evaluator that returns the number of cards out of play accepted by the specified filter: anybody's cards, also those
 * that are considered out of play ('communing' Jedi). "Your" and "opponent's" are for the filter to say.
 */
public class OutOfPlayEvaluator extends BaseEvaluator {
    private final Filter _filters;

    /**
     * Creates an evaluator that returns the number of cards out of play accepted by the specified filter.
     *
     * @param source  the card that is creating this evaluator
     * @param filters the filter
     */
    public OutOfPlayEvaluator(PhysicalCard source, Filterable filters) {
        _filters = Filters.and(filters);
    }

    @Override
    public float evaluateExpression(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard self) {
        Filter filterToUse = Filters.or(_filters, Filters.hasPermanentAboard(_filters), Filters.hasPermanentWeapon(_filters));
        return Filters.count(gameState.getAllOutOfPlayCards(), gameState.getGame(), filterToUse);
    }
}
