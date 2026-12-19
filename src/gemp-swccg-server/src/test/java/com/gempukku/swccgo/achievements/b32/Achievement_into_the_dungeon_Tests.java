package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Into The Dungeon (into-the-dungeon), People, 3 points, Dark Side.
 * Catalog wording: "You deliver a captive to a prison."
 * <p>
 * Played with real cards in {@link CaptureTable}: Boba Fett escorts Leia at Jabba's Palace: Dungeon (a prison) and, in
 * Dark's move phase, delivers her there.
 */
public class Achievement_into_the_dungeon_Tests {
    private static final String ID = "into-the-dungeon";

    @Test
    public void IntoTheDungeonCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Into The Dungeon", row.name());
        assertEquals("You deliver a captive to a prison.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void BobaDeliveringLeiaToTheDungeonEarnsItForDarkOnly() {
        var scn = CaptureTable.table();
        CaptureTable.bobaHoldsLeiaAtTheDungeon(scn);
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(scn.GetDSCard("boba"), "Deliver captive to prison");
        scn.PassAllResponses();

        assertTrue(scn.GetLSCard("leia").isImprisoned());
        awards.AssertEarned(scn.DS, ID);
        assertEquals("Leia Organa", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void HoldingLeiaAtTheDungeonWithoutDeliveringHerEarnsNothing() {
        var scn = CaptureTable.table();
        CaptureTable.bobaHoldsLeiaAtTheDungeon(scn);
        var awards = AchievementRecorder.attach(scn);

        // Dark's move phase passes with Leia still escorted by Boba.
        scn.SkipToPhase(Phase.MOVE);
        scn.SkipToPhase(Phase.BATTLE);

        assertTrue(scn.GetLSCard("leia").isCaptive());
        assertFalse(scn.GetLSCard("leia").isImprisoned());
        awards.AssertNobodyEarned(ID);
    }
}
