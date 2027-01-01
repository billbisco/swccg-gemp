package com.gempukku.swccgo.logic.modifiers;

import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

/**
 * A modifier that allows a specified artillery weapon to fire by itself: without a warrior present, and also when no
 * character is able to fire it (e.g. each one has already fired another weapon this battle).
 */
public class ArtilleryWeaponMayFireByItselfModifier extends AbstractModifier {

    /**
     * Creates a modifier that allows artillery weapons accepted by the filter to fire by themselves.
     * @param source the source of the modifier
     * @param affectFilter the filter
     */
    public ArtilleryWeaponMayFireByItselfModifier(PhysicalCard source, Filterable affectFilter) {
        super(source, null, Filters.and(Filters.artillery_weapon, affectFilter), null, ModifierType.ARTILLERY_WEAPON_MAY_FIRE_BY_ITSELF, true);
    }

    @Override
    public String getText(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard self) {
        return "May fire without a warrior";
    }
}
