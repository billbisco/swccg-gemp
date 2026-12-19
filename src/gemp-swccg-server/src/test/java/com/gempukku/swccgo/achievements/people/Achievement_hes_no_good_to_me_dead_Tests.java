package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * He's No Good to Me Dead (hes-no-good-to-me-dead), People, 3 points, Dark Side.
 * Catalog wording: "You freeze a character in carbonite."
 * <p>
 * Carbon-Freezing (5_114, Dark) at the Carbonite Chamber freezes Light's Han Solo, a captive. See {@link CaptiveHarness}.
 */
public class Achievement_hes_no_good_to_me_dead_Tests {
    private static final String ID = "hes-no-good-to-me-dead";

    @Test
    public void HesNoGoodToMeDeadCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("He's No Good to Me Dead", row.name());
        assertEquals("You freeze a character in carbonite.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void FreezingHanEarnsItForDarkOnly() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 4 + Console 3 + Carbonite Chamber 2 (Dark controls it) + two Ugnaughts 1 + 1 = 11 > 10: Han is frozen,
        // and Light loses 8 Force.
        CaptiveHarness.carbonFreezeHan(scn, 4);
        assertTrue(scn.GetLSCard("han").isFrozen());
        int lostBefore = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(8, scn.GetLSLostPileCount() - lostBefore);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DestinyOneShortFreezesNobody() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 3 + 3 + 2 + 1 + 1 = 10 is not > 10: no result, Han stays an unfrozen captive.
        CaptiveHarness.carbonFreezeHan(scn, 3);
        assertFalse(scn.GetLSCard("han").isFrozen());
        assertTrue(scn.GetLSCard("han").isCaptive());

        awards.AssertNobodyEarned(ID);
    }
}
