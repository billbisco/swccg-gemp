package com.gempukku.swccgo.achievements.duels;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Higher Total (higher-total), Duels and Lightsaber Combat, 3 points.
 * Catalog wording: "You win lightsaber combat."
 */
public class Achievement_higher_total_Tests {
    private static final String ID = "higher-total";

    @Test
    public void HigherTotalCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Higher Total", row.name());
        assertEquals("You win lightsaber combat.", row.description());
        assertEquals(3, row.points());
        assertEquals("Duels and Lightsaber Combat", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkSideWinningLightsaberCombatEarnsItForDarkSideOnly() {
        var scn = LightsaberHarness.openTable();
        var maul = scn.GetDSCard("maul");
        var obi = scn.GetLSCard("obi");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = LightsaberHarness.darkReady(scn, maul, obi);
        // Dark draws 4 then 2 (6). Light draws 3 then 2 (5).
        LightsaberHarness.stack(scn, 4, 2, 3, 2);

        LightsaberHarness.darkStarts(scn, objective, maul, obi);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayForceLossFromForcePile();
        scn.LSPayForceLossFromForcePile();
        scn.PassAllResponsesUntil("Choose Move action or Pass");
        assertEquals(Zone.AT_LOCATION, obi.getZone());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightSideWinningLightsaberCombatEarnsItForLightSideOnly() {
        var scn = LightsaberHarness.openTable();
        var vader = scn.GetDSCard("vader");
        var obi = scn.GetLSCard("obi");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = LightsaberHarness.lightReady(scn, vader, obi);
        // Light draws 4 then 2 (6). Dark draws 3 then 2 (5).
        LightsaberHarness.stack(scn, 3, 2, 4, 2);

        LightsaberHarness.lightStarts(scn, objective, obi, vader);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayForceLossFromForcePile();
        scn.DSPayForceLossFromForcePile();
        scn.PassAllResponsesUntil("Choose Move action or Pass");
        assertEquals(Zone.AT_LOCATION, vader.getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ATieEarnsItForNobody() {
        var scn = LightsaberHarness.openTable();
        var maul = scn.GetDSCard("maul");
        var obi = scn.GetLSCard("obi");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = LightsaberHarness.darkReady(scn, maul, obi);
        // Both draw 3 then 2 (5).
        LightsaberHarness.stack(scn, 3, 2, 3, 2);

        LightsaberHarness.darkStarts(scn, objective, maul, obi);
        scn.PassAllResponsesUntil("Choose Move action or Pass");
        assertEquals(Zone.AT_LOCATION, maul.getZone());
        assertEquals(Zone.AT_LOCATION, obi.getZone());

        awards.AssertNobodyEarned(ID);
    }
}
