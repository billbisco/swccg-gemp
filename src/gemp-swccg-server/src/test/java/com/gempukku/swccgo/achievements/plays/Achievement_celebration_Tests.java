package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Celebration (celebration), Plays group, 3 points.
 * Catalog wording: "You deploy a celebration."
 * <p>
 * Light deploys Naboo Celebration (an Effect: Deploy on table). Yarna d'al' Gargan, another Effect, is the near miss.
 */
public class Achievement_celebration_Tests {
    private static final String ID = "celebration";

    @Test
    public void CelebrationCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Celebration", row.name());
        assertEquals("You deploy a celebration.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DeployingNabooCelebrationEarnsItForLightOnly() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.lightDeploys(scn, scn.GetLSCard("nabooCelebration"), null, 5);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DeployingAnotherEffectDoesNotEarnIt() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.lightDeploys(scn, scn.GetLSCard("yarna"), null, 6);

        awards.AssertNobodyEarned(ID);
    }
}
