package com.gempukku.swccgo.logic.modifiers;

import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.timing.GuiUtils;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

/**
 * A modifier for immunity to weapon destiny less than a specified value (Plastoid Armor as printed in 1995): a weapon
 * whose total weapon destiny is less than the value has no effect on the card.
 */
public class ImmuneToWeaponDestinyLessThanModifier extends AbstractModifier {
    private float _value;

    /**
     * Creates a modifier for immunity to weapon destiny less than a specified value.
     * @param source the source of the modifier
     * @param affectFilter the filter for cards that are immune
     * @param value the value
     */
    public ImmuneToWeaponDestinyLessThanModifier(PhysicalCard source, Filterable affectFilter, float value) {
        super(source, null, affectFilter, ModifierType.IMMUNE_TO_WEAPON_DESTINY_LESS_THAN, true);
        _value = value;
    }

    @Override
    public String getText(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard self) {
        return "Immune to weapon destiny < " + GuiUtils.formatAsString(_value);
    }

    /**
     * Determines if the immunity covers the specified total weapon destiny.
     * @param totalWeaponDestiny the total weapon destiny
     * @return true or false
     */
    public boolean isImmuneTo(float totalWeaponDestiny) {
        return totalWeaponDestiny < _value;
    }
}
