package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Dark Force (dark-force), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You have 2 or more Dreadnaught-Class Heavy Cruisers at the same system."
 * Dark has a Dreadnaught-Class Heavy Cruiser (106_13) at Kessel (1_288) and deploys a second one there.
 * Near miss: the first Dreadnaught is at Kashyyyk (2_146) instead, so the two are at different systems.
 */
public class Achievement_dark_force_Tests {
    private static final String ID = "dark-force";

    private static VirtualTableScenario ready() {
        var scn = B29Harness.scenario(
                Map.of(),
                Map.of("kessel", "1_288", "kashyyyk", "2_146", "dread1", "106_13", "dread2", "106_13"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveLocationToTable(scn.GetDSCard("kashyyyk"));
        return scn;
    }

    @Test
    public void TwoDreadnaughtsAtKesselEarnItForDarkOnly() {
        var scn = ready();
        var kessel = scn.GetDSCard("kessel");
        scn.MoveCardsToLocation(kessel, scn.GetDSCard("dread1"));
        var awards = AchievementRecorder.attach(scn);

        B29Harness.darkDeploys(scn, scn.GetDSCard("dread2"), kessel, 10);

        assertEquals(kessel, scn.GetDSCard("dread2").getAtLocation());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoDreadnaughtsAtDifferentSystemsEarnNothing() {
        var scn = ready();
        scn.MoveCardsToLocation(scn.GetDSCard("kashyyyk"), scn.GetDSCard("dread1"));
        var awards = AchievementRecorder.attach(scn);

        B29Harness.darkDeploys(scn, scn.GetDSCard("dread2"), scn.GetDSCard("kessel"), 10);

        assertEquals(scn.GetDSCard("kessel"), scn.GetDSCard("dread2").getAtLocation());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void DarkForceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Dark Force", row.name());
        assertEquals("You have 2 or more Dreadnaught-Class Heavy Cruisers at the same system.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }
}
