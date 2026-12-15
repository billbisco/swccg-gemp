package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Pull Up (pull-up), Ships and places, 1 point, Generic.
 * Catalog wording: "Your starfighter is lost in the trench during an Attack Run."
 * Attack Run is a Light Side Epic Event and only Dark Side weapons fire in it, so only Light starfighters can be
 * lost this way. A TIE in the trench shoots down Luke's X-wing during Provide Cover.
 */
public class Achievement_pull_up_Tests {
    private static final String ID = "pull-up";

    @Test
    public void PullUpCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Pull Up", row.name());
        assertEquals("Your starfighter is lost in the trench during an Attack Run.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TheLeadXwingShotDownInTheTrenchEarnsItForLightOnly() {
        var scn = TrenchHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Enhanced TIE Laser Cannon: destiny 3, more than the X-wing's maneuver 2 in the trench.
        TrenchHarness.tieShootsDownTheLead(scn);

        // Only the X-wing is a starfighter: Luke and the torpedoes lost with it do not count again.
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheTIEMissingTheXwingEarnsNothing() {
        var scn = TrenchHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2, not more than maneuver 2.
        TrenchHarness.tieMissesTheLead(scn);

        awards.AssertNobodyEarned(ID);
    }
}
