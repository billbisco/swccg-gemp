package com.gempukku.swccgo.logic.modifiers;

import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.game.PhysicalCard;

/**
 * A modifier that prevents the deploy cost of affected cards from being reduced below their printed deploy cost.
 * Reductions still offset increases.
 */
public class MayNotHaveDeployCostReducedBelowPrintedModifier extends AbstractModifier {

    /**
     * Creates a modifier that prevents the deploy cost of affected cards from being reduced below their printed deploy cost.
     * @param source the source of the modifier
     * @param affectFilter the filter for cards whose deploy cost may not be reduced below printed
     */
    public MayNotHaveDeployCostReducedBelowPrintedModifier(PhysicalCard source, Filterable affectFilter) {
        super(source, "Deploy cost may not be reduced below printed deploy cost", affectFilter, ModifierType.MAY_NOT_HAVE_DEPLOY_COST_REDUCED_BELOW_PRINTED, true);
    }
}
