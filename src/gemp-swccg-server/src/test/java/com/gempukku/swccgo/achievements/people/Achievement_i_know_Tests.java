package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * I Know (i-know), People, 1 point, Light Side.
 * Catalog wording: "One of your characters is frozen in carbonite."
 * <p>
 * Carbon-Freezing (5_114, Dark) at the Carbonite Chamber freezes Light's Han Solo, a captive. See {@link CaptiveHarness}.
 */
public class Achievement_i_know_Tests {
    private static final String ID = "i-know";

    @Test
    public void IKnowCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I Know", row.name());
        assertEquals("One of your characters is frozen in carbonite.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void HanFrozenEarnsItForLightOnly() {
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

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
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
