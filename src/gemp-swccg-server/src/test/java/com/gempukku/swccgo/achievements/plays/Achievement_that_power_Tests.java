package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * That Power (that-power), Plays group, 1 point.
 * Catalog wording: "An opponent's Rennek's power is 6 or more."
 * <p>
 * Light's Rennek reaches power 6 through his own text plus a Remote (see {@link Rennek}). The other player earns it.
 */
public class Achievement_that_power_Tests {
    private static final String ID = "that-power";

    @Test
    public void ThatPowerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("That Power", row.name());
        assertEquals("An opponent's Rennek's power is 6 or more.", row.description());
        assertEquals(1, row.points());
        assertEquals("Plays", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void RennekAtPowerSixEarnsItForDarkOnly() {
        var scn = Rennek.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Rennek.powerSix(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("6", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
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
