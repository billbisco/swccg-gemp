package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Three Utinnis (three-utinnis), Plays group, 5 points, Generic.
 * Catalog wording: "You complete 3 Utinni Effects in one game."
 * <p>
 * Light completes three Kessel Runs in turn over six of its turns; Dark completes three Spice Mines Of Kessel over three
 * of its turns (see UtinniTable). The count is per game.
 */
public class Achievement_three_utinnis_Tests {
    private static final String ID = "three-utinnis";

    @Test
    public void ThreeUtinnisCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Three Utinnis", row.name());
        assertEquals("You complete 3 Utinni Effects in one game.", row.description());
        assertEquals(5, row.points());
        assertEquals("Plays", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThreeSpiceMinesOfKesselEarnItForDarkOnly() {
        var scn = UtinniTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        UtinniTable.darkReady(scn);

        UtinniTable.darkCompletesSpiceMines(scn, 1);
        UtinniTable.darkNextDeployPhase(scn);
        UtinniTable.darkCompletesSpiceMines(scn, 2);
        awards.AssertNotEarned(scn.DS, ID);
        UtinniTable.darkNextDeployPhase(scn);
        UtinniTable.darkCompletesSpiceMines(scn, 3);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("3", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThreeKesselRunsOverSixTurnsEarnItForLightOnly() {
        var scn = UtinniTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        UtinniTable.lightReady(scn);

        UtinniTable.lightCompletesKesselRun(scn, "kesselRun1", true);
        UtinniTable.lightCompletesKesselRun(scn, "kesselRun2", false);
        awards.AssertNotEarned(scn.LS, ID);
        UtinniTable.lightCompletesKesselRun(scn, "kesselRun3", false);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoCompletedUtinniEffectsDoNotEarnIt() {
        var scn = UtinniTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        UtinniTable.darkReady(scn);

        UtinniTable.darkCompletesSpiceMines(scn, 1);
        UtinniTable.darkNextDeployPhase(scn);
        UtinniTable.darkCompletesSpiceMines(scn, 2);

        assertEquals(1, awards.Count(scn.DS, "exactly-as-planned"));
        awards.AssertNobodyEarned(ID);
    }
}
