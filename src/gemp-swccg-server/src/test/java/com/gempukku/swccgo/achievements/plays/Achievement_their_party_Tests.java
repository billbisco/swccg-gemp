package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Their Party (their-party), Plays group, 1 point.
 * Catalog wording: "An opponent deploys a celebration."
 * <p>
 * Light deploys Naboo Celebration; Dark earns it. Yarna d'al' Gargan, another Effect, is the near miss.
 */
public class Achievement_their_party_Tests {
    private static final String ID = "their-party";

    @Test
    public void TheirPartyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Their Party", row.name());
        assertEquals("An opponent deploys a celebration.", row.description());
        assertEquals(1, row.points());
        assertEquals("Plays", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightDeployingNabooCelebrationEarnsItForDarkOnly() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.lightDeploys(scn, scn.GetLSCard("nabooCelebration"), null, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightDeployingAnotherEffectDoesNotEarnIt() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.lightDeploys(scn, scn.GetLSCard("yarna"), null, 6);

        awards.AssertNobodyEarned(ID);
    }
}
