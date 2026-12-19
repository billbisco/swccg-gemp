package com.gempukku.swccgo.achievements.b07;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Prepare The Chamber (prepare-the-chamber), People, 3 points, Dark Side.
 * Catalog wording: "You freeze a character in carbonite while 2 or more of your Ugnaughts are at the Carbonite Chamber."
 * <p>
 * Dark's Carbon-Freezing freezes Light's Han Solo at the Carbonite Chamber. See {@link ChamberHarness}.
 */
public class Achievement_prepare_the_chamber_Tests {
    private static final String ID = "prepare-the-chamber";

    @Test
    public void PrepareTheChamberCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Prepare The Chamber", row.name());
        assertEquals("You freeze a character in carbonite while 2 or more of your Ugnaughts are at the Carbonite Chamber.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void FreezingHanWithTwoUgnaughtsAtTheChamberEarnsItForDarkOnly() {
        var scn = ChamberHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 4 + Console 3 + Carbonite Chamber 2 + two Ugnaughts 1 + 1 = 11 > 10: Han is frozen, and Light loses 8 Force.
        ChamberHarness.carbonFreezeHan(scn, 2, 4);
        assertTrue(scn.GetLSCard("han").isFrozen());
        int lostBefore = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(8, scn.GetLSLostPileCount() - lostBefore);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FreezingHanWithOneUgnaughtAtTheChamberDoesNotEarnIt() {
        var scn = ChamberHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // The second Ugnaught is at the Marketplace. 5 + 3 + 2 + 1 = 11 > 10: Han is still frozen.
        ChamberHarness.carbonFreezeHan(scn, 1, 5);
        assertTrue(scn.GetLSCard("han").isFrozen());
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
    }
}
