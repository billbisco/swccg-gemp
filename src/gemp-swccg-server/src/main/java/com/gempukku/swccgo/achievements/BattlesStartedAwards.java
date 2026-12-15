package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.List;

/**
 * Battles the player started this turn. Four also earns three: {@link #from} lists every row a count
 * qualifies for. The watcher reports each row once, on the start that first reaches it.
 */
public final class BattlesStartedAwards {
    public static final String THREE = "three-battles";
    public static final String FOUR = "four-battles";

    private BattlesStartedAwards() {
    }

    public static List<EarnedAchievement> from(String player, int started) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player == null)
            return awards;
        if (started >= 3)
            awards.add(new EarnedAchievement(player, THREE, Integer.toString(started)));
        if (started >= 4)
            awards.add(new EarnedAchievement(player, FOUR, Integer.toString(started)));
        return awards;
    }
}
