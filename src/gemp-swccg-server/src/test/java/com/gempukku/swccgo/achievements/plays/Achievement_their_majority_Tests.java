package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/**
 * Their Majority (their-majority), Plays group, 1 point.
 * Catalog wording: "An opponent is in a senate majority."
 * <p>
 * <b>Retired</b> (Bill, 18 Dec 2026): dropped as an inverse row with no signature card. The catalog keeps the row
 * flagged {@code "retired": true} so awards stored before then still show; these tests prove the moment no longer earns it.
 * <p>
 * Light deploys Senator Leia Organa (politics 1) to the Galactic Senate, where Dark has no senator: Dark used to earn it.
 * With Dark's Orn Free Taa (politics 2) there, Dark has the majority, so Light used to earn it instead.
 */
public class Achievement_their_majority_Tests {
    private static final String ACHIEVER = "majority";
    private static final String ID = "their-majority";

    @Test
    public void TheirMajorityCatalogRowIsRetired() {
        var row = AchievementCatalog.allEntries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Their Majority", row.name());
        assertEquals("An opponent is in a senate majority.", row.description());
        assertEquals(1, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
        assertTrue(row.retired());
        assertFalse(AchievementCatalog.ids().contains(ID));
        assertTrue(AchievementCatalog.entries().stream().noneMatch(e -> e.id().equals(ID)));
    }

    @Test
    public void LeiaAloneAtTheSenateNoLongerEarnsItForDark() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.senatorLeiaToTheSenate(scn);

        awards.AssertNobodyEarned(ID);
        // The achiever row it mirrored is unchanged.
        awards.AssertEarned(scn.LS, ACHIEVER);
    }

    @Test
    public void OrnFreeTaaOutvotingLeiaNoLongerEarnsItForLight() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.senatorLeiaOutvoted(scn);

        awards.AssertNobodyEarned(ID);
        // The achiever row it mirrored is unchanged.
        awards.AssertEarned(scn.DS, ACHIEVER);
    }
}
