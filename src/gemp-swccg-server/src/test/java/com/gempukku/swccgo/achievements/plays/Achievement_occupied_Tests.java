package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Occupied (occupied), Plays group, 1 point.
 * Catalog wording: "An opponent deploys an occupation."
 * <p>
 * Dark deploys Tatooine Occupation; Light earns it. Presence Of The Force, another Effect, is the near miss.
 */
public class Achievement_occupied_Tests {
    private static final String ID = "occupied";

    @Test
    public void OccupiedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Occupied", row.name());
        assertEquals("An opponent deploys an occupation.", row.description());
        assertEquals(1, row.points());
        assertEquals("Plays", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkDeployingTatooineOccupationEarnsItForLightOnly() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.darkDeploysTatooineOccupation(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkDeployingAnotherEffectDoesNotEarnIt() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.darkDeploys(scn, scn.GetDSCard("presence"), scn.GetDSStartingLocation(), 2);

        awards.AssertNobodyEarned(ID);
    }
}
