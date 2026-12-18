package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Into The Pit (into-the-pit), Objectives group, 5 points, Dark Side.
 * Catalog wording: "Your I Shall Enjoy Watching You Die flips back to Court Of The Vile Gangster after your Rancor or
 * Sarlacc has eaten an opponent's character."
 * <p>
 * Played by {@link CourtPit}: captive Luke flips Court Of The Vile Gangster; Trap Door drops him into the Rancor Pit
 * (released); the Rancor eats him. With no captives left and no Light character with the Rancor, I Shall Enjoy
 * Watching You Die flips back.
 */
public class Achievement_into_the_pit_Tests {
    private static final String ID = "into-the-pit";

    @Test
    public void IntoThePitCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Into The Pit", row.name());
        assertEquals("Your I Shall Enjoy Watching You Die flips back to Court Of The Vile Gangster after your Rancor or Sarlacc has eaten an opponent's character.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void RancorEatingLukeThenTheFlipBackEarnsItForDarkOnly() {
        var scn = CourtPit.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CourtPit.setUp(scn, true, false);
        CourtPit.trapDoor(scn);
        // Luke is with the Rancor: the objective stays on I Shall Enjoy Watching You Die.
        assertTrue(CourtPit.objective(scn).isFlipped());
        int lifeBefore = scn.GetLSLifeForceRemaining();

        CourtPit.rancorEatsLuke(scn);

        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("luke").getZone());
        assertEquals(lifeBefore - 7, scn.GetLSLifeForceRemaining());
        assertFalse(CourtPit.objective(scn).isFlipped());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    /**
     * No Rancor on table: once Trap Door releases Luke there are no captives and no Rancor, so the objective flips
     * back at once, with nothing eaten.
     */
    @Test
    public void FlippingBackWithNothingEatenDoesNotEarnIt() {
        var scn = CourtPit.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CourtPit.setUp(scn, false, false);

        CourtPit.trapDoor(scn);

        assertFalse(CourtPit.objective(scn).isFlipped());
        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("luke").getZone());
        awards.AssertNobodyEarned(ID);
    }

    /** A Rebel Trooper is still a captive in the Audience Chamber after the Rancor eats Luke: no flip back. */
    @Test
    public void EatingLukeWithACaptiveStillHeldDoesNotEarnIt() {
        var scn = CourtPit.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CourtPit.setUp(scn, true, true);
        CourtPit.trapDoor(scn);

        CourtPit.rancorEatsLuke(scn);

        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("luke").getZone());
        assertTrue(scn.GetLSFiller(1).isCaptive());
        assertTrue(CourtPit.objective(scn).isFlipped());
        awards.AssertNobodyEarned(ID);
    }
}
