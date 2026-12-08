package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.List;

/** Battle-destiny count steps, and a single draw of 7. Count includes draws that were later canceled. */
public final class BattleDestinyAwards {
    public static final String DONT_GET_COCKY = "dont-get-cocky";
    public static final String FORCE_IS_STRONG = "the-force-is-strong-with-this-one";
    public static final String MOST_IMPRESSIVE = "most-impressive";
    public static final String SEVEN = "seven";
    public static final String THEIR_SEVEN = "their-seven";

    private BattleDestinyAwards() {
    }

    public static List<EarnedAchievement> from(String darkPlayer, String lightPlayer,
                                               int darkDrawn, List<Float> darkValues,
                                               int lightDrawn, List<Float> lightValues) {
        List<EarnedAchievement> awards = new ArrayList<>();
        onePlayer(awards, darkPlayer, lightPlayer, darkDrawn, darkValues);
        onePlayer(awards, lightPlayer, darkPlayer, lightDrawn, lightValues);
        return awards;
    }

    private static void onePlayer(List<EarnedAchievement> awards, String player, String opponent, int drawn, List<Float> values) {
        if (player == null)
            return;
        if (drawn >= 3)
            awards.add(new EarnedAchievement(player, DONT_GET_COCKY, Integer.toString(drawn)));
        if (drawn >= 4)
            awards.add(new EarnedAchievement(player, FORCE_IS_STRONG, Integer.toString(drawn)));
        if (drawn >= 5)
            awards.add(new EarnedAchievement(player, MOST_IMPRESSIVE, Integer.toString(drawn)));
        if (containsSeven(values)) {
            awards.add(new EarnedAchievement(player, SEVEN, "7"));
            if (opponent != null)
                awards.add(new EarnedAchievement(opponent, THEIR_SEVEN, "7"));
        }
    }

    private static boolean containsSeven(List<Float> values) {
        if (values == null)
            return false;
        for (Float value : values) {
            if (value != null && Math.abs(value - 7f) < 0.001f)
                return true;
        }
        return false;
    }
}
