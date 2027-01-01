package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Bad Track (bad-track), Ships and places, 1 point, Generic. The inverse row of You Won't Walk Away From
 * This One, Slave Scum.
 * Catalog wording: "Your Podracer is damaged by an opponent's card."
 * <p>
 * Played with real cards in {@link DamageTable}: Pit Crews (Dark) or Losing Track (Light) during Boonta Eve Podrace.
 * Both Podracers are destiny 3, so a destiny of 4 damages the target and a 3 does not.
 */
public class Achievement_bad_track_Tests {
    private static final String ID = "bad-track";

    @Test
    public void BadTrackCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Bad Track", row.name());
        assertEquals("Your Podracer is damaged by an opponent's card.", row.description());
        assertEquals(1, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void PitCrewsDamagingAnakinsPodracerEarnsItForLightOnly() {
        var scn = DamageTable.ready();
        var awards = AchievementRecorder.attach(scn);
        var anakins = scn.GetLSCard("anakins");

        // Destiny 4 > Anakin's Podracer's destiny 3.
        DamageTable.darkPlaysPitCrews(scn, anakins, 4);

        assertTrue(anakins.isDamaged());
        awards.AssertEarned(scn.LS, ID);
        assertEquals("Anakin's Podracer", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LosingTrackDamagingSebulbasPodracerEarnsItForDarkOnly() {
        var scn = DamageTable.ready();
        var awards = AchievementRecorder.attach(scn);
        var sebulbas = scn.GetDSCard("sebulbas");

        // Destiny 4 > Sebulba's Podracer's destiny 3.
        DamageTable.lightPlaysLosingTrack(scn, sebulbas, 4);

        assertTrue(sebulbas.isDamaged());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void PitCrewsDamagingDarksOwnPodracerEarnsNothing() {
        var scn = DamageTable.ready();
        var awards = AchievementRecorder.attach(scn);
        var sebulbas = scn.GetDSCard("sebulbas");

        // Pit Crews may target any Podracer: destiny 4 > 3 damages Dark's own.
        DamageTable.darkPlaysPitCrews(scn, sebulbas, 4);

        assertTrue(sebulbas.isDamaged());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void PitCrewsMissingEarnsNothing() {
        var scn = DamageTable.ready();
        var awards = AchievementRecorder.attach(scn);
        var anakins = scn.GetLSCard("anakins");

        // Destiny 3, not more than Anakin's Podracer's destiny 3.
        DamageTable.darkPlaysPitCrews(scn, anakins, 3);

        assertFalse(anakins.isDamaged());
        awards.AssertNobodyEarned(ID);
    }
}
