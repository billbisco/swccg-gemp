package com.gempukku.swccgo.logic.modifiers;

import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.GuiUtils;

/**
 * A modifier for "Your cards add no more than X to the destiny, power, and forfeit of ...": the cards of the owner of the
 * source together increase each of these three values by at most X. Increases by the opponent's cards are not limited.
 */
public class IncreasesByYourCardsLimitModifier extends AbstractModifier {
    private final float _limit;

    /**
     * Creates the modifier.
     * @param source the source of the modifier
     * @param affectFilter the filter for cards whose destiny, power and forfeit increases are limited
     * @param limit the most that the cards of the source's owner add
     */
    public IncreasesByYourCardsLimitModifier(PhysicalCard source, Filterable affectFilter, float limit) {
        super(source, null, affectFilter, ModifierType.STAT_INCREASES_BY_YOUR_CARDS_LIMITED_TO, false);
        _limit = limit;
    }

    @Override
    public String getText(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard self) {
        return "Destiny, power, and forfeit increased by no more than " + GuiUtils.formatAsString(_limit) + " by owner's cards";
    }

    @Override
    public float getValue(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
        return _limit;
    }
}
