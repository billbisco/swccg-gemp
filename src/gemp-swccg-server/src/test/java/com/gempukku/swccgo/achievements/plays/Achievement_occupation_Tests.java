package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Occupation (occupation), Plays group, 3 points.
 * Catalog wording: "You deploy an occupation."
 * <p>
 * Dark deploys Tatooine Occupation on Tatooine, where its Stormtroopers occupy two battleground sites. Presence Of The Force, another Effect, is the near miss.
 */
public class Achievement_occupation_Tests {
    private static final String ID = "occupation";

    @Test
    public void OccupationCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Occupation", row.name());
        assertEquals("You deploy an occupation.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DeployingTatooineOccupationEarnsItForDarkOnly() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.darkDeploysTatooineOccupation(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeployingAnotherEffectDoesNotEarnIt() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.darkDeploys(scn, scn.GetDSCard("presence"), scn.GetDSStartingLocation(), 2);

        awards.AssertNobodyEarned(ID);
    }
}
