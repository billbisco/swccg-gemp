package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;

/**
 * "You may not 'peek' at cards", as printed on Watch Your Step (V) of Virtual Set 9.
 */
public final class LegacyPeekProhibited {
    private LegacyPeekProhibited() {
    }

    /**
     * Determines if the player may not 'peek' at cards, and tells so if that is the case.
     * @param game the game
     * @param playerId the player
     * @return true or false
     */
    public static boolean check(SwccgGame game, String playerId) {
        if (!game.getModifiersQuerying().hasFlagActive(game.getGameState(), ModifierFlag.LEGACY__MAY_NOT_PEEK, playerId))
            return false;
        game.getGameState().sendMessage(playerId + " may not 'peek' at cards");
        return true;
    }
}
