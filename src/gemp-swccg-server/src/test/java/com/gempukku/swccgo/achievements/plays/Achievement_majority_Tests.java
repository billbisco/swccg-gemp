package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Majority (majority), Plays group, 3 points.
 * Catalog wording: "You are in a senate majority."
 * <p>
 * Light deploys Senator Leia Organa (politics 1) to the Galactic Senate, where Dark has no senator. With Dark's
 * Orn Free Taa (politics 2) already there, Light is outvoted and Dark has the majority instead.
 */
public class Achievement_majority_Tests {
    private static final String ID = "majority";

    @Test
    public void MajorityCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Majority", row.name());
        assertEquals("You are in a senate majority.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LeiaAloneAtTheSenateEarnsItForLightOnly() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.senatorLeiaToTheSenate(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LeiaOutvotedByOrnFreeTaaEarnsItForDarkNotLight() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.senatorLeiaOutvoted(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
