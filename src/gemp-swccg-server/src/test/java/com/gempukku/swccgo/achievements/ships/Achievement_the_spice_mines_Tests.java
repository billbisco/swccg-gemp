package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The Spice Mines (the-spice-mines), Ships and places, 1 point, Generic.
 * Catalog wording: "Your starship is lost on a Kessel Run."
 * When the target reaches Kessel the opponent draws destiny; 0 makes the starship lost. Kessel Run is a Light Side
 * card, so the starship is always Light's.
 */
public class Achievement_the_spice_mines_Tests {
    private static final String ID = "the-spice-mines";

    @Test
    public void TheSpiceMinesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Spice Mines", row.name());
        assertEquals("Your starship is lost on a Kessel Run.", row.description());
        assertEquals(1, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LuminousLostAtKesselOnDestinyZeroEarnsItOnceForLightOnly() {
        var scn = KesselRunHarness.ready();
        var awards = AchievementRecorder.attach(scn);
        KesselRunHarness.deployRun(scn);

        KesselRunHarness.loseTheShipAtKessel(scn);

        // Han is lost with the ship, but he is not a starship.
        assertEquals(Zone.LOST_PILE, scn.GetLSCard("han").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DestinyOneAtKesselEarnsNothing() {
        var scn = KesselRunHarness.ready();
        var awards = AchievementRecorder.attach(scn);
        KesselRunHarness.deployRun(scn);

        KesselRunHarness.reachKesselSafely(scn);

        awards.AssertNobodyEarned(ID);
    }
}
