package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.List;

/** Battle-damage steps. The amount is what that player owes. The other player dealt it. */
public final class BattleDamageAwards {
    public static final String GOT_HIM = "got-him";
    public static final String I_HAVE_YOU_NOW = "i-have-you-now";
    public static final String INTENSIFY = "intensify-forward-firepower";
    public static final String IM_HIT = "im-hit";
    public static final String CANT_SHAKE = "i-cant-shake-him";
    public static final String PROBLEM = "ive-got-a-problem-here";

    private BattleDamageAwards() {
    }

    public static List<EarnedAchievement> from(String darkPlayer, String lightPlayer, float darkOwes, float lightOwes) {
        List<EarnedAchievement> awards = new ArrayList<>();
        dealt(awards, darkPlayer, lightOwes);
        dealt(awards, lightPlayer, darkOwes);
        taken(awards, darkPlayer, darkOwes);
        taken(awards, lightPlayer, lightOwes);
        return awards;
    }

    private static void dealt(List<EarnedAchievement> awards, String player, float amount) {
        if (player == null)
            return;
        add(awards, player, amount, 10, GOT_HIM);
        add(awards, player, amount, 20, I_HAVE_YOU_NOW);
        add(awards, player, amount, 30, INTENSIFY);
    }

    private static void taken(List<EarnedAchievement> awards, String player, float amount) {
        if (player == null)
            return;
        add(awards, player, amount, 10, IM_HIT);
        add(awards, player, amount, 20, CANT_SHAKE);
        add(awards, player, amount, 30, PROBLEM);
    }

    private static void add(List<EarnedAchievement> awards, String player, float amount, int step, String id) {
        if (amount >= step)
            awards.add(new EarnedAchievement(player, id, Integer.toString((int) amount)));
    }
}
