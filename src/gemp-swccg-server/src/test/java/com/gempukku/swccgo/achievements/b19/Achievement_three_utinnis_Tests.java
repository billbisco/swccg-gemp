package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Three Utinnis (three-utinnis), Plays group, 3 points, Generic.
 * Catalog wording: "You play 3 Utinni Effects in one game."
 * <p>
 * Bill, 18 Dec 2026: "completed" means resolved, so each Utinni Effect played counts. Kessel Run is unique, so Light
 * plays the next copy only after the last one is done: three Kessel Runs over six of its turns. Dark plays three Spice
 * Mines Of Kessel over three of its turns (see UtinniTable). The count is per game.
 */
public class Achievement_three_utinnis_Tests {
    private static final String ID = "three-utinnis";

    @Test
    public void ThreeUtinnisCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Three Utinnis", row.name());
        assertEquals("You play 3 Utinni Effects in one game.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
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
    public void TwoUtinniEffectsPlayedDoNotEarnIt() {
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
