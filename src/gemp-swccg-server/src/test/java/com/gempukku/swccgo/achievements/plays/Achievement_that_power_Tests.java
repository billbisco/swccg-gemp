package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/**
 * That Power (that-power), Plays group, 1 point.
 * Catalog wording: "An opponent's Rennek's power is 6 or more."
 * <p>
 * <b>Retired</b> (Bill, 18 Dec 2026): dropped as an inverse row with no signature card. The catalog keeps the row
 * flagged {@code "retired": true} so awards stored before then still show; these tests prove the moment no longer earns it.
 * <p>
 * Light's Rennek reaches power 6 through his own text plus a Remote (see {@link Rennek}). The other player used to earn it.
 */
public class Achievement_that_power_Tests {
    private static final String ACHIEVER = "rennek";
    private static final String ID = "that-power";

    @Test
    public void ThatPowerCatalogRowIsRetired() {
        var row = AchievementCatalog.allEntries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("That Power", row.name());
        assertEquals("An opponent's Rennek's power is 6 or more.", row.description());
        assertEquals(1, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
        assertTrue(row.retired());
        assertFalse(AchievementCatalog.ids().contains(ID));
        assertTrue(AchievementCatalog.entries().stream().noneMatch(e -> e.id().equals(ID)));
    }

    @Test
    public void RennekAtPowerSixNoLongerEarnsItForDark() {
        var scn = Rennek.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Rennek.powerSix(scn);

        awards.AssertNobodyEarned(ID);
        // The achiever row it mirrored is unchanged.
        awards.AssertEarned(scn.LS, ACHIEVER);
    }

    @Test
    public void RennekAtPowerFiveDoesNotEarnIt() {
        var scn = Rennek.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Rennek.powerFive(scn);

        awards.AssertNobodyEarned(ID);
    }
}
