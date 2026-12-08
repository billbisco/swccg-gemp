package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.List;

/**
 * Death Star and Death Star II system blow-aways.
 * Yee-haaa! is only the That Thing's Operational blow-away, not every Death Star II loss.
 */
public final class DeathStarAwards {
    public static final String GREAT_SHOT = "great-shot-kid";
    public static final String OUR_MOMENT = "our-moment-of-triumph";
    public static final String YEE_HAAA = "yee-haaa";
    public static final String FULLY_ARMED = "fully-armed-and-operational";
    public static final String THAT_THINGS_OPERATIONAL = "That Thing's Operational";

    private DeathStarAwards() {
    }

    public static List<EarnedAchievement> from(String performer, String owner, boolean deathStar, boolean deathStarII, String sourceTitle) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (deathStar) {
            if (performer != null)
                awards.add(new EarnedAchievement(performer, GREAT_SHOT, null));
            if (owner != null)
                awards.add(new EarnedAchievement(owner, OUR_MOMENT, null));
        }
        if (deathStarII) {
            if (owner != null)
                awards.add(new EarnedAchievement(owner, FULLY_ARMED, null));
            if (performer != null && THAT_THINGS_OPERATIONAL.equals(sourceTitle))
                awards.add(new EarnedAchievement(performer, YEE_HAAA, null));
        }
        return awards;
    }
}
