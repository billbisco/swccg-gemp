package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Their Majority (their-majority), Plays group, 1 point.
 * Catalog wording: "An opponent is in a senate majority."
 * <p>
 * Light deploys Senator Leia Organa (politics 1) to the Galactic Senate, where Dark has no senator: Dark earns it.
 * With Dark's Orn Free Taa (politics 2) there, Dark has the majority, so Light earns it instead.
 */
public class Achievement_their_majority_Tests {
    private static final String ID = "their-majority";

    @Test
    public void TheirMajorityCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Their Majority", row.name());
        assertEquals("An opponent is in a senate majority.", row.description());
        assertEquals(1, row.points());
        assertEquals("Plays", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LeiaAloneAtTheSenateEarnsItForDarkOnly() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.senatorLeiaToTheSenate(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void OrnFreeTaaOutvotingLeiaEarnsItForLightNotDark() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.senatorLeiaOutvoted(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
