package com.gempukku.swccgo.ai.models.rando.strategy;

import com.gempukku.swccgo.ai.models.rando.RandoConfig;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

/**
 * What a battle is likely to end with. A player needs ability of 4 or more to draw a battle destiny, and draws one however
 * much more they have; a destiny adds about 3.
 */
public final class BattleOdds {
    /** What a card drawn for battle destiny adds on average. */
    public static final float DESTINY = 3;

    private BattleOdds() {
    }

    /** @return how far the first total is likely to end above the second */
    public static float margin(float power, float ability, float theirPower, float theirAbility) {
        return power + destiny(ability) - theirPower - destiny(theirAbility);
    }

    /** @return how far the player's total is likely to end above the opponent's in a battle at the location now */
    public static float margin(SwccgGame game, PhysicalCard location, String player, String opponent) {
        var state = game.getGameState();
        var modifiers = game.getModifiersQuerying();
        return margin(modifiers.getTotalPowerAtLocation(state, location, player, false, false),
                modifiers.getTotalAbilityAtLocation(state, player, location),
                modifiers.getTotalPowerAtLocation(state, location, opponent, false, false),
                modifiers.getTotalAbilityAtLocation(state, opponent, location));
    }

    private static float destiny(float ability) {
        return ability >= RandoConfig.ABILITY_THRESHOLD ? DESTINY : 0;
    }
}
