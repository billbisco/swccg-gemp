package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Move! Move! Move! (move-move-move), Ships and places, 5 points, Light Side.
 * Catalog wording: "Your Deactivate The Shield Generator blows away Endor: Bunker."
 * Two destiny totaling more than 12 blow away Endor: Bunker.
 */
public class Achievement_move_move_move_Tests {
    private static final String ID = "move-move-move";

    @Test
    public void MoveMoveMoveCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Move! Move! Move!", row.name());
        assertEquals("Your Deactivate The Shield Generator blows away Endor: Bunker.", row.description());
        assertEquals(5, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void BlowingAwayDarksBunkerEarnsItForLightOnly() {
        var scn = BunkerHarness.ready(false);
        var awards = AchievementRecorder.attach(scn);

        // 7 + 6 = 13, more than 12.
        BunkerHarness.blowAway(scn, scn.GetDSCard("bunker"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BlowingAwayLightsOwnBunkerStillEarnsIt() {
        var scn = BunkerHarness.ready(true);
        var awards = AchievementRecorder.attach(scn);

        BunkerHarness.blowAway(scn, scn.GetLSCard("bunker"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AnAttemptThatTotalsTwelveEarnsNothing() {
        var scn = BunkerHarness.ready(false);
        var awards = AchievementRecorder.attach(scn);

        // 6 + 6 = 12, not more than 12.
        BunkerHarness.miss(scn, scn.GetDSCard("bunker"));

        awards.AssertNobodyEarned(ID);
    }
}
