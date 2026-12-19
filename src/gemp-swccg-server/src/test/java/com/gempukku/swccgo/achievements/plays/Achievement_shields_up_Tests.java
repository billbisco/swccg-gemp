package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Shields Up (shields-up), Plays group, 1 point.
 * Catalog wording: "You play a defensive shield."
 * <p>
 * Light plays a Defensive Shield from under its Starting Effect, An Unusual Amount Of Fear. Deploying an Effect
 * (Naboo Celebration) is not playing a shield.
 */
public class Achievement_shields_up_Tests {
    private static final String ID = "shields-up";

    @Test
    public void ShieldsUpCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Shields Up", row.name());
        assertEquals("You play a defensive shield.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void PlayingADefensiveShieldEarnsItForLightOnly() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.lightPlaysAShield(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DeployingAnEffectDoesNotEarnIt() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.lightDeploys(scn, scn.GetLSCard("nabooCelebration"), null, 5);

        awards.AssertNobodyEarned(ID);
    }
}
