package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Laser Cannon (laser-cannon), Ships and places, 1 point, Generic.
 * Catalog wording: "You fire a laser cannon."
 * Any weapon with the Laser Cannon keyword counts, hit or miss. Quad Laser Cannon (Light) and Enhanced TIE Laser
 * Cannon (Dark) have it. Ion Cannon is a starship weapon without it.
 */
public class Achievement_laser_cannon_Tests {
    private static final String ID = "laser-cannon";

    @Test
    public void LaserCannonCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Laser Cannon", row.name());
        assertEquals("You fire a laser cannon.", row.description());
        assertEquals(1, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void FiringTheFalconsQuadLaserCannonEarnsItForLightOnlyEvenOnAMiss() {
        var scn = StarshipWeaponsHarness.ready();
        var awards = AchievementRecorder.attach(scn);
        var falcon = scn.GetLSCard("falcon");
        var quad = scn.GetLSCard("quad");
        var tie = scn.GetDSCard("tie");
        StarshipWeaponsHarness.place(scn, falcon, quad, tie);
        scn.BoardAsPilot(falcon, scn.GetLSCard("han"));

        // 0 + 1 against a starfighter = 1, not more than the TIE's maneuver 2: a miss.
        StarshipWeaponsHarness.lightFires(scn, quad, tie, 0);

        assertFalse(tie.isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FiringTheEnhancedTIELaserCannonEarnsItForDarkOnly() {
        var scn = StarshipWeaponsHarness.ready();
        var awards = AchievementRecorder.attach(scn);
        var tieCannon = scn.GetDSCard("tieCannon");
        var corvette = scn.GetLSCard("corvette");
        StarshipWeaponsHarness.place(scn, scn.GetDSCard("tie"), tieCannon, corvette);

        StarshipWeaponsHarness.darkFires(scn, tieCannon, corvette, 0);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FiringAnIonCannonEarnsNothing() {
        var scn = StarshipWeaponsHarness.ready();
        var awards = AchievementRecorder.attach(scn);
        var ion = scn.GetDSCard("ion");
        var corvette = scn.GetLSCard("corvette");
        StarshipWeaponsHarness.place(scn, scn.GetDSCard("devastator"), ion, corvette);

        // Ion Cannon fires and hits (5 + 2 = 7, more than armor 4), but it is not a laser cannon.
        StarshipWeaponsHarness.darkFires(scn, ion, corvette, 5);

        awards.AssertEarned(scn.DS, "ion-control");
        awards.AssertNobodyEarned(ID);
    }
}
