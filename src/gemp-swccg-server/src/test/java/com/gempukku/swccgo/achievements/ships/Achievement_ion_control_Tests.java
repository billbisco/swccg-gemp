package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Ion Control (ion-control), Ships and places, 3 points, Generic.
 * Catalog wording: "Your Ion Cannon hits a starship."
 * Dark: Ion Cannon on Devastator hits when destiny + 2 is more than the Corvette's armor 4.
 * Light: SW-4 Ion Cannon on a Y-wing hits when destiny is more than Devastator's armor 6.
 */
public class Achievement_ion_control_Tests {
    private static final String ID = "ion-control";

    @Test
    public void IonControlCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Ion Control", row.name());
        assertEquals("Your Ion Cannon hits a starship.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkIonCannonHittingTheCorvetteEarnsItForDarkOnly() {
        var scn = StarshipWeaponsHarness.ready();
        var awards = AchievementRecorder.attach(scn);
        var ion = scn.GetDSCard("ion");
        var corvette = scn.GetLSCard("corvette");
        StarshipWeaponsHarness.place(scn, scn.GetDSCard("devastator"), ion, corvette);

        // 5 + 2 = 7, more than armor 4.
        StarshipWeaponsHarness.darkFires(scn, ion, corvette, 5);

        assertTrue(scn.IsIonized(corvette));
        assertEquals(0, scn.GetArmor(corvette), scn.epsilon);
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightSW4IonCannonHittingDevastatorEarnsItForLightOnly() {
        var scn = StarshipWeaponsHarness.ready();
        var awards = AchievementRecorder.attach(scn);
        var sw4 = scn.GetLSCard("sw4");
        var devastator = scn.GetDSCard("devastator");
        StarshipWeaponsHarness.place(scn, scn.GetLSCard("ywing"), sw4, devastator);

        // Destiny 7, more than armor 6.
        StarshipWeaponsHarness.lightFires(scn, sw4, devastator, 7);

        assertTrue(scn.IsIonized(devastator));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AnIonCannonShotThatMissesEarnsNothing() {
        var scn = StarshipWeaponsHarness.ready();
        var awards = AchievementRecorder.attach(scn);
        var ion = scn.GetDSCard("ion");
        var corvette = scn.GetLSCard("corvette");
        StarshipWeaponsHarness.place(scn, scn.GetDSCard("devastator"), ion, corvette);

        // 2 + 2 = 4, not more than armor 4.
        StarshipWeaponsHarness.darkFires(scn, ion, corvette, 2);

        assertFalse(scn.IsIonized(corvette));
        assertEquals(4, scn.GetArmor(corvette), scn.epsilon);
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ALaserCannonHitIsNotAnIonCannonHit() {
        var scn = StarshipWeaponsHarness.ready();
        var awards = AchievementRecorder.attach(scn);
        var tieCannon = scn.GetDSCard("tieCannon");
        var corvette = scn.GetLSCard("corvette");
        StarshipWeaponsHarness.place(scn, scn.GetDSCard("tie"), tieCannon, corvette);

        // Enhanced TIE Laser Cannon: 7 - 2 against a capital = 5, more than armor 4. A hit, but not an ion hit.
        StarshipWeaponsHarness.darkFires(scn, tieCannon, corvette, 7);

        assertTrue(corvette.isHit());
        assertFalse(scn.IsIonized(corvette));
        awards.AssertNobodyEarned(ID);
    }
}
