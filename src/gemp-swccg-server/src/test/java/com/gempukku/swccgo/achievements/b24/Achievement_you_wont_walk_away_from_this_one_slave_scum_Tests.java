package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * You Won't Walk Away From This One, Slave Scum (you-wont-walk-away-from-this-one-slave-scum), Ships and places, 3 points, Generic.
 * Catalog wording: "You damage an opponent's Podracer."
 * <p>
 * Played with real cards in {@link DamageTable}: Pit Crews (Dark) or Losing Track (Light) during Boonta Eve Podrace.
 * Both Podracers are destiny 3, so a destiny of 4 damages the target and a 3 does not.
 */
public class Achievement_you_wont_walk_away_from_this_one_slave_scum_Tests {
    private static final String ID = "you-wont-walk-away-from-this-one-slave-scum";

    @Test
    public void YouWontWalkAwayCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("You Won't Walk Away From This One, Slave Scum", row.name());
        assertEquals("You damage an opponent's Podracer.", row.description());
        assertEquals(3, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void PitCrewsDamagingAnakinsPodracerEarnsItForDarkOnly() {
        var scn = DamageTable.ready();
        var awards = AchievementRecorder.attach(scn);
        var anakins = scn.GetLSCard("anakins");

        // Destiny 4 > Anakin's Podracer's destiny 3.
        DamageTable.darkPlaysPitCrews(scn, anakins, 4);

        assertTrue(anakins.isDamaged());
        awards.AssertEarned(scn.DS, ID);
        assertEquals("Anakin's Podracer", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LosingTrackDamagingSebulbasPodracerEarnsItForLightOnly() {
        var scn = DamageTable.ready();
        var awards = AchievementRecorder.attach(scn);
        var sebulbas = scn.GetDSCard("sebulbas");

        // Destiny 4 > Sebulba's Podracer's destiny 3.
        DamageTable.lightPlaysLosingTrack(scn, sebulbas, 4);

        assertTrue(sebulbas.isDamaged());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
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
