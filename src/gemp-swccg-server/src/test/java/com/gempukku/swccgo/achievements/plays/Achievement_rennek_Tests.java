package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Rennek (rennek), Plays group, 3 points.
 * Catalog wording: "Your Rennek's power is 6 or more."
 * <p>
 * Light's Rennek reaches power 6 through his own text plus a Remote (see {@link Rennek}). Rennek's owner earns it.
 */
public class Achievement_rennek_Tests {
    private static final String ID = "rennek";

    @Test
    public void RennekCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Rennek", row.name());
        assertEquals("Your Rennek's power is 6 or more.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void RennekAtPowerSixEarnsItForLightOnly() {
        var scn = Rennek.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Rennek.powerSix(scn);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("6", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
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
