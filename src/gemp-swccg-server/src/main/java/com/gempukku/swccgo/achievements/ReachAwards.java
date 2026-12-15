package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.List;

/** Reach rows and Eight Drains. The watcher decides when the moment happened. */
public final class ReachAwards {
    public static final String EIGHT_DRAINS = "eight-drains";
    public static final String NOT_MY_FAULT = "its-not-my-fault";
    public static final String TWENTY_POWER = "twenty-power";
    public static final String LANDSPEED = "landspeed-3";
    public static final String TOURIST = "tourist";
    public static final String TALLON = "tallon-roll";
    public static final String RIGHT_BEHIND = "right-behind-you";
    public static final String TRAMPLE = "super-trample";
    public static final String TRAMPLED = "imperial-walkers-on-the-north-ridge";
    public static final String OBI_WAN = "only-a-master-of-evil";

    private ReachAwards() {
    }

    /** {@code count} is Force drains that player has canceled in this game. More than 8 earns it. */
    public static List<EarnedAchievement> drainsCanceled(String player, int count) {
        return drainsCanceled(player, null, count);
    }

    /** {@code drainer} is the player whose drains were canceled. They earn It's Not My Fault! at the same count. */
    public static List<EarnedAchievement> drainsCanceled(String player, String drainer, int count) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null && count >= 8)
            awards.add(new EarnedAchievement(player, EIGHT_DRAINS, null));
        if (drainer != null && !drainer.equals(player) && count >= 8)
            awards.add(new EarnedAchievement(drainer, NOT_MY_FAULT, null));
        return awards;
    }

    public static List<EarnedAchievement> twentyPower(String player) {
        return one(player, TWENTY_POWER);
    }

    public static List<EarnedAchievement> landspeed(String player) {
        return one(player, LANDSPEED);
    }

    public static List<EarnedAchievement> tourist(String player) {
        return one(player, TOURIST);
    }

    /** {@code player} succeeded with Tallon Roll. {@code opponent} is the player it succeeded against. */
    public static List<EarnedAchievement> tallon(String player, String opponent) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null)
            awards.add(new EarnedAchievement(player, TALLON, null));
        if (opponent != null && !opponent.equals(player))
            awards.add(new EarnedAchievement(opponent, RIGHT_BEHIND, null));
        return awards;
    }

    public static List<EarnedAchievement> trample(String player) {
        return trample(player, null);
    }

    /** {@code player} Trampled a Jedi owned by {@code victim}. */
    public static List<EarnedAchievement> trample(String player, String victim) {
        List<EarnedAchievement> awards = one(player, TRAMPLE);
        if (victim != null && !victim.equals(player))
            awards.add(new EarnedAchievement(victim, TRAMPLED, null));
        return awards;
    }

    public static List<EarnedAchievement> obiWan(String player) {
        return one(player, OBI_WAN);
    }

    private static List<EarnedAchievement> one(String player, String id) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null)
            awards.add(new EarnedAchievement(player, id, null));
        return awards;
    }
}
