package com.gempukku.swccgo.logic.modifiers;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgBuiltInCardBlueprint;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;

/**
 * Adjusts a weapon forfeit reset when Sudden Impact / Ineffective Maneuver text is in play:
 * those weapons may not reset forfeit to 0; hit characters are forfeit = printed forfeit - 3.
 * The first printing of both cards (May 2003) made them forfeit -3 instead, which may not be modified.
 */
public final class PermanentWeaponForfeitReset {
    private PermanentWeaponForfeitReset() {
    }

    public static float adjustResetValue(SwccgGame game, GameState gameState, SwccgBuiltInCardBlueprint permanentWeapon,
                                         float requestedReset, PhysicalCard target) {
        return adjustResetValue(game, gameState, permanentWeapon, null, requestedReset, target);
    }

    public static float adjustResetValue(SwccgGame game, GameState gameState, SwccgBuiltInCardBlueprint permanentWeapon,
                                         PhysicalCard weaponCard, float requestedReset, PhysicalCard target) {
        if (requestedReset != 0 || !target.getBlueprint().hasForfeitAttribute()) {
            return requestedReset;
        }
        Float printed = target.getBlueprint().getForfeit();
        if (printed == null) {
            return 0;
        }
        if (permanentWeapon != null
                && game.getModifiersQuerying().hasFlagActive(gameState, ModifierFlag.PERMANENT_WEAPONS_SUBTRACT_THREE_FROM_FORFEIT)) {
            return Math.max(0, game.getModifiersQuerying().getForfeit(gameState, target) - 3);
        }
        if (permanentWeapon != null
                && game.getModifiersQuerying().hasFlagActive(gameState, ModifierFlag.PERMANENT_WEAPONS_MAY_NOT_RESET_FORFEIT_TO_ZERO)) {
            return Math.max(0, printed - 3);
        }
        return requestedReset;
    }
}
