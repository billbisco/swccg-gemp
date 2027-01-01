package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Disabled (disabled), Ships and places, 1 point, Generic.
 * Catalog wording: "Your starship is hit by an Ion Cannon."
 * The mirror of Ion Control: the owner of the ionized starship earns it.
 */
public class Achievement_disabled_Tests {
    private static final String ID = "disabled";

    @Test
    public void DisabledCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Disabled", row.name());
        assertEquals("Your starship is hit by an Ion Cannon.", row.description());
        assertEquals(1, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightCorvetteHitByTheIonCannonEarnsItForLightOnly() {
        var scn = StarshipWeaponsHarness.ready();
        var awards = AchievementRecorder.attach(scn);
        var ion = scn.GetDSCard("ion");
        var corvette = scn.GetLSCard("corvette");
        StarshipWeaponsHarness.place(scn, scn.GetDSCard("devastator"), ion, corvette);

        // 5 + 2 = 7, more than armor 4.
        StarshipWeaponsHarness.darkFires(scn, ion, corvette, 5);

        assertTrue(scn.IsIonized(corvette));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkDevastatorHitByTheSW4IonCannonEarnsItForDarkOnly() {
        var scn = StarshipWeaponsHarness.ready();
        var awards = AchievementRecorder.attach(scn);
        var sw4 = scn.GetLSCard("sw4");
        var devastator = scn.GetDSCard("devastator");
        StarshipWeaponsHarness.place(scn, scn.GetLSCard("ywing"), sw4, devastator);

        // Destiny 7, more than armor 6.
        StarshipWeaponsHarness.lightFires(scn, sw4, devastator, 7);

        assertTrue(scn.IsIonized(devastator));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AnIonCannonShotThatMissesEarnsNothing() {
        var scn = StarshipWeaponsHarness.ready();
        var awards = AchievementRecorder.attach(scn);
        var sw4 = scn.GetLSCard("sw4");
        var devastator = scn.GetDSCard("devastator");
        StarshipWeaponsHarness.place(scn, scn.GetLSCard("ywing"), sw4, devastator);

        // Destiny 6, not more than armor 6.
        StarshipWeaponsHarness.lightFires(scn, sw4, devastator, 6);

        assertFalse(scn.IsIonized(devastator));
        awards.AssertNobodyEarned(ID);
    }
}
