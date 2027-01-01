package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * I Take Full Responsibility (i-take-full-responsibility), People group, 1 point, Dark Side.
 * Catalog wording: "Your Imperial is lost to an opponent's Report To Lord Vader." The inverse row of Apology Accepted,
 * Captain Needa, for its Report To Lord Vader half only. Cards and table: see {@link NeedaTable}.
 */
public class Achievement_i_take_full_responsibility_Tests {
    private static final String ID = "i-take-full-responsibility";

    @Test
    public void ITakeFullResponsibilityCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I Take Full Responsibility", row.name());
        assertEquals("Your Imperial is lost to an opponent's Report To Lord Vader.", row.description());
        assertEquals(1, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void StormtrooperLostToLightsReportEarnsItForDarkOnly() {
        var scn = NeedaTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        NeedaTable.lightBeatsDarthVader(scn);
        NeedaTable.reportOnTheStormtrooper(scn, 3);

        assertInZone(Zone.LOST_PILE, scn.GetDSCard("stormtrooper"));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ReportThatMissesEarnsNothing() {
        var scn = NeedaTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        NeedaTable.lightBeatsDarthVader(scn);
        NeedaTable.reportOnTheStormtrooper(scn, 2);

        assertTrue(scn.GetDSCard("stormtrooper").getZone().isInPlay());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LosingTheStormtrooperToYourOwnApologyAcceptedDoesNotEarnIt() {
        var scn = NeedaTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        NeedaTable.lightBeatsDarthVader(scn);
        NeedaTable.battleEnds(scn);
        NeedaTable.apologyAcceptedLosesTheStormtrooper(scn);

        assertInZone(Zone.LOST_PILE, scn.GetDSCard("stormtrooper"));
        awards.AssertNobodyEarned(ID);
    }
}
