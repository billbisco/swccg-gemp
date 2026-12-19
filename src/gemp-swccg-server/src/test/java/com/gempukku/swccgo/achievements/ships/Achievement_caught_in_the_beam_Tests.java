package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Caught In The Beam (caught-in-the-beam), Ships and places, 1 point, Generic.
 * Catalog wording: "Your starship is captured by a tractor beam."
 * The mirror of Tractor Beam. Tractor beams are Dark Side cards, so only Light's starships can be caught.
 */
public class Achievement_caught_in_the_beam_Tests {
    private static final String ID = "caught-in-the-beam";

    @Test
    public void CaughtInTheBeamCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Caught In The Beam", row.name());
        assertEquals("Your starship is captured by a tractor beam.", row.description());
        assertEquals(1, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightsCorvetteCapturedEarnsItForLightOnly() {
        var scn = TractorBeamHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 5, more than the Corvette's armor 4.
        TractorBeamHarness.battleAndUseTheTractorBeam(scn, 5);

        // Captured by Tractor Beam is seized: the Corvette is now Dark's.
        assertTrue(scn.GetLSCard("corvette").isStolen());
        assertEquals(scn.DS, scn.GetLSCard("corvette").getOwner());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ATractorBeamThatMissesEarnsNothing() {
        var scn = TractorBeamHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 4, not more than armor 4.
        TractorBeamHarness.battleAndUseTheTractorBeam(scn, 4);

        assertFalse(scn.GetLSCard("corvette").isStolen());
        assertEquals(scn.LS, scn.GetLSCard("corvette").getOwner());
        awards.AssertNobodyEarned(ID);
    }
}
