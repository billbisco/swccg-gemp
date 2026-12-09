package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.List;

/** Missing, eaten, Disarm, and Gravel Storm. */
public final class PeopleGroupAwards {
    public static final String SURVIVAL = "survival-training";
    public static final String NOBODY_KNOWS = "nobody-knows-where-he-is";
    public static final String NO_WARNING = "no-warning";
    public static final String CAUGHT_IN_THE_ROCKS = "caught-in-the-rocks";
    public static final String SEE_YOU_IN_HELL = "ill-see-you-in-hell";
    public static final String LEFT_OUT = "left-out-in-the-cold";
    public static final String TEETH = "teeth-of-the-wind";
    public static final String JUNDLAND = "lost-in-the-jundland";
    public static final String EATEN_BY_SNAKE = "eaten-by-the-snake";
    public static final String THE_HOST = "the-host";
    public static final String SWALLOWED = "swallowed";
    public static final String EATEN = "eaten";
    public static final String DISARMED = "disarmed";
    public static final String NEGOLA = "negola-dewaghi-wooldugger";

    public static final String GRAVEL_STORM = "Gravel Storm";
    public static final String ICE_STORM = "Ice Storm";
    public static final String SANDWHIRL = "Sandwhirl";
    public static final String VINE_SNAKE = "Vine Snake";

    private PeopleGroupAwards() {
    }

    public static List<EarnedAchievement> missing(String causer, String owner, String sourceTitle, boolean sandwhirlLegal) {
        List<EarnedAchievement> awards = new ArrayList<>();
        boolean opponent = causer != null && owner != null && !causer.equals(owner);
        if (owner != null)
            awards.add(new EarnedAchievement(owner, NOBODY_KNOWS, null));
        if (opponent)
            awards.add(new EarnedAchievement(causer, SURVIVAL, null));
        if (ICE_STORM.equals(sourceTitle)) {
            if (owner != null)
                awards.add(new EarnedAchievement(owner, LEFT_OUT, null));
            if (opponent)
                awards.add(new EarnedAchievement(causer, SEE_YOU_IN_HELL, null));
        }
        if (sandwhirlLegal && SANDWHIRL.equals(sourceTitle)) {
            if (owner != null)
                awards.add(new EarnedAchievement(owner, JUNDLAND, null));
            if (opponent)
                awards.add(new EarnedAchievement(causer, TEETH, null));
        }
        return awards;
    }

    public static List<EarnedAchievement> gravel(String causer, String owner) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (owner != null)
            awards.add(new EarnedAchievement(owner, CAUGHT_IN_THE_ROCKS, null));
        if (causer != null && owner != null && !causer.equals(owner))
            awards.add(new EarnedAchievement(causer, NO_WARNING, null));
        return awards;
    }

    public static List<EarnedAchievement> eaten(String eaterOwner, String victimOwner, String eaterTitle) {
        List<EarnedAchievement> awards = new ArrayList<>();
        boolean opponent = eaterOwner != null && victimOwner != null && !eaterOwner.equals(victimOwner);
        if (victimOwner != null)
            awards.add(new EarnedAchievement(victimOwner, EATEN, null));
        if (opponent)
            awards.add(new EarnedAchievement(eaterOwner, SWALLOWED, null));
        if (VINE_SNAKE.equals(eaterTitle)) {
            if (victimOwner != null)
                awards.add(new EarnedAchievement(victimOwner, THE_HOST, null));
            if (opponent)
                awards.add(new EarnedAchievement(eaterOwner, EATEN_BY_SNAKE, null));
        }
        return awards;
    }

    public static List<EarnedAchievement> disarm(String performer, String victimOwner) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (performer != null)
            awards.add(new EarnedAchievement(performer, DISARMED, null));
        if (victimOwner != null)
            awards.add(new EarnedAchievement(victimOwner, NEGOLA, null));
        return awards;
    }
}
