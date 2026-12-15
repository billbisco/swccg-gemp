package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.List;

/** Lightsaber combat totals. A tie awards nothing. A margin of 5 earns the blowout only when the losing character was lost. */
public final class LightsaberAwards {
    public static final String HIGHER = "higher-total";
    public static final String LOWEST = "lowest-total";
    public static final String DIFFERENCE_IS_5 = "the-difference-is-5";

    private LightsaberAwards() {
    }

    public static List<EarnedAchievement> from(String winner, String loser, float winnerTotal, float loserTotal, boolean losingCharacterLost) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (winner == null || loser == null)
            return awards;
        awards.add(new EarnedAchievement(winner, HIGHER, null));
        awards.add(new EarnedAchievement(loser, LOWEST, null));
        if (losingCharacterLost && winnerTotal - loserTotal >= 5f)
            awards.add(new EarnedAchievement(winner, DIFFERENCE_IS_5, null));
        return awards;
    }
}
