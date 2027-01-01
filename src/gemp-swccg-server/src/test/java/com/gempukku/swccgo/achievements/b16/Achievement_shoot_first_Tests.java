package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Shoot First (shoot-first), Plays, 3 points, Light Side.
 * Catalog wording: "Your smuggler hits a character with a blaster fired during your control phase through No Questions
 * Asked."
 * Setup in {@link SmugglerHarness}. In Light's control phase, No Questions Asked (10_14) lets Han Solo fire Han's Heavy
 * Blaster Pistol at Admiral Motti (defense value 3): destiny 3 + 1 = 4 > 3, hit (and Motti is lost).
 * Near miss: the same shot with destiny 0: 0 + 1 = 1, miss.
 * Hook: No Questions Asked reports the card fact no-questions-asked-fire with the blaster before it fires; a hit by that
 * blaster before its firing ends earns the row.
 */
public class Achievement_shoot_first_Tests {
    private static final String ID = "shoot-first";

    @Test
    public void HanHittingMottiThroughNoQuestionsAskedEarnsItForLightOnly() {
        var scn = SmugglerHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3 + 1 = 4 > Motti's defense value 3: hit.
        SmugglerHarness.hanFiresInControlPhase(scn, 3);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("motti").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void HanMissingEarnsNothing() {
        var scn = SmugglerHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 0 + 1 = 1, not more than 3: miss.
        SmugglerHarness.hanFiresInControlPhase(scn, 0);

        assertEquals(Zone.AT_LOCATION, scn.GetDSCard("motti").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ShootFirstCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Shoot First", row.name());
        assertEquals("Your smuggler hits a character with a blaster fired during your control phase through No Questions Asked.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Light Side", row.side());
    }
}
