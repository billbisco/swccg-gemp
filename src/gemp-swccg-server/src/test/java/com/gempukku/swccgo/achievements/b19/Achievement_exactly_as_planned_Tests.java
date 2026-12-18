package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Exactly As Planned (exactly-as-planned), Plays group, 3 points, Generic.
 * Catalog wording: "One of your Utinni Effects is completed."
 * <p>
 * Light completes Kessel Run; Dark completes Spice Mines Of Kessel (see UtinniTable). A Kessel Run deployed and
 * reached but not yet brought home is not completed.
 */
public class Achievement_exactly_as_planned_Tests {
    private static final String ID = "exactly-as-planned";

    @Test
    public void ExactlyAsPlannedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Exactly As Planned", row.name());
        assertEquals("One of your Utinni Effects is completed.", row.description());
        assertEquals(3, row.points());
        assertEquals("Plays", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ACompletedKesselRunEarnsItForLightOnly() {
        var scn = UtinniTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        UtinniTable.lightReady(scn);

        UtinniTable.lightCompletesKesselRun(scn, "kesselRun1", true);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Kessel Run", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ACompletedSpiceMinesOfKesselEarnsItForDarkOnly() {
        var scn = UtinniTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        UtinniTable.darkReady(scn);

        UtinniTable.darkCompletesSpiceMines(scn, 1);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Spice Mines Of Kessel", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AKesselRunOnlyReachedDoesNotEarnIt() {
        var scn = UtinniTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        UtinniTable.lightReady(scn);

        UtinniTable.lightDeploysKesselRun(scn, "kesselRun1", true);
        UtinniTable.lightReachesKessel(scn);
        scn.SkipToPhase(Phase.DRAW);

        assertTrue(scn.GetLSCard("kesselRun1").getZone().isInPlay());
        awards.AssertNobodyEarned(ID);
    }
}
