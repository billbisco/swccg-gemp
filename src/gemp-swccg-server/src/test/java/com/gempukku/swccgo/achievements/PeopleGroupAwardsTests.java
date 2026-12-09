package com.gempukku.swccgo.achievements;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PeopleGroupAwardsTests {
    @Test
    public void makingAnOpponentMissingEarnsBothGenericRowsAndIceStorm() {
        List<EarnedAchievement> awards = PeopleGroupAwards.missing("Vader", "Luke", PeopleGroupAwards.ICE_STORM, false);

        assertTrue(ids(awards, "Vader").contains(PeopleGroupAwards.SURVIVAL));
        assertTrue(ids(awards, "Vader").contains(PeopleGroupAwards.SEE_YOU_IN_HELL));
        assertTrue(ids(awards, "Luke").contains(PeopleGroupAwards.NOBODY_KNOWS));
        assertTrue(ids(awards, "Luke").contains(PeopleGroupAwards.LEFT_OUT));
        assertFalse(ids(awards, "Vader").contains(PeopleGroupAwards.TEETH));
    }

    @Test
    public void sandwhirlNeedsTheLaterPool() {
        List<EarnedAchievement> early = PeopleGroupAwards.missing("Luke", "Vader", PeopleGroupAwards.SANDWHIRL, false);
        assertFalse(ids(early, "Luke").contains(PeopleGroupAwards.TEETH));

        List<EarnedAchievement> later = PeopleGroupAwards.missing("Luke", "Vader", PeopleGroupAwards.SANDWHIRL, true);
        assertTrue(ids(later, "Luke").contains(PeopleGroupAwards.TEETH));
        assertTrue(ids(later, "Vader").contains(PeopleGroupAwards.JUNDLAND));
    }

    @Test
    public void aVineSnakeEatEarnsTheGenericAndTheSnakeRows() {
        List<EarnedAchievement> awards = PeopleGroupAwards.eaten("Luke", "Vader", PeopleGroupAwards.VINE_SNAKE);

        assertTrue(ids(awards, "Luke").contains(PeopleGroupAwards.SWALLOWED));
        assertTrue(ids(awards, "Luke").contains(PeopleGroupAwards.EATEN_BY_SNAKE));
        assertTrue(ids(awards, "Vader").contains(PeopleGroupAwards.EATEN));
        assertTrue(ids(awards, "Vader").contains(PeopleGroupAwards.THE_HOST));
    }

    @Test
    public void disarmAndGravelNameBothPlayers() {
        assertTrue(ids(PeopleGroupAwards.disarm("Luke", "Vader"), "Luke").contains(PeopleGroupAwards.DISARMED));
        assertTrue(ids(PeopleGroupAwards.disarm("Luke", "Vader"), "Vader").contains(PeopleGroupAwards.NEGOLA));
        assertTrue(ids(PeopleGroupAwards.gravel("Vader", "Luke"), "Vader").contains(PeopleGroupAwards.NO_WARNING));
        assertTrue(ids(PeopleGroupAwards.gravel("Vader", "Luke"), "Luke").contains(PeopleGroupAwards.CAUGHT_IN_THE_ROCKS));
    }

    private static List<String> ids(List<EarnedAchievement> awards, String player) {
        return awards.stream().filter(a -> player.equals(a.playerId())).map(EarnedAchievement::achievementId).toList();
    }
}
