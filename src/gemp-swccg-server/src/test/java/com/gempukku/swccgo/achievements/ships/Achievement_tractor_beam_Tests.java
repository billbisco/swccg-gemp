package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Tractor Beam (tractor-beam), Ships and places, 5 points, Generic.
 * Catalog wording: "Your tractor beam captures a starship."
 * Tractor beams are Dark Side cards, so only Dark can earn it.
 */
public class Achievement_tractor_beam_Tests {
    private static final String ID = "tractor-beam";

    @Test
    public void TractorBeamCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Tractor Beam", row.name());
        assertEquals("Your tractor beam captures a starship.", row.description());
        assertEquals(5, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DevastatorsTractorBeamCapturingTheCorvetteEarnsItForDarkOnly() {
        var scn = TractorBeamHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 5, more than the Corvette's armor 4.
        TractorBeamHarness.battleAndUseTheTractorBeam(scn, 5);

        // Captured by Tractor Beam is seized: the Corvette is now Dark's.
        assertTrue(scn.GetLSCard("corvette").isStolen());
        assertEquals(scn.DS, scn.GetLSCard("corvette").getOwner());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ATractorBeamDestinyOfFourEarnsNothing() {
        var scn = TractorBeamHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 4, not more than armor 4.
        TractorBeamHarness.battleAndUseTheTractorBeam(scn, 4);

        assertFalse(scn.GetLSCard("corvette").isStolen());
        assertEquals(scn.LS, scn.GetLSCard("corvette").getOwner());
        awards.AssertNobodyEarned(ID);
    }
}
