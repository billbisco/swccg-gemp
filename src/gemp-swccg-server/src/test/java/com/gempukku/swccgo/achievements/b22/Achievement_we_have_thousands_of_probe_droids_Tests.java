package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * We Have Thousands Of Probe Droids (we-have-thousands-of-probe-droids), Objectives group, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more probe droids on table at once."
 * <p>
 * Played on {@link ProbeDroids}: Stalker (a Star Destroyer) is on table, so Probe Droids may deploy. The count is
 * checked each time a probe droid is deployed.
 */
public class Achievement_we_have_thousands_of_probe_droids_Tests {
    private static final String ID = "we-have-thousands-of-probe-droids";

    @Test
    public void WeHaveThousandsOfProbeDroidsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("We Have Thousands Of Probe Droids", row.name());
        assertEquals("You have 3 or more probe droids on table at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** Two Probe Droids on Hoth; Dark deploys a third from hand. */
    @Test
    public void DeployingAThirdProbeDroidEarnsItForDarkOnly() {
        var scn = ProbeDroids.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ProbeDroids.setUp(scn);
        var perimeter = scn.GetDSCard("perimeter");
        scn.MoveCardsToLocation(perimeter, scn.GetDSCard("probe1"), scn.GetDSCard("probe2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("probe3"));
        scn.SkipToPhase(Phase.DEPLOY);

        scn.DSDeployCard(scn.GetDSCard("probe3"));
        scn.DSChooseCard(perimeter);
        scn.PassAllResponses();

        assertEquals(3, Filters.countActive(scn.game(), null, Filters.probe_droid));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    /** One Probe Droid on Hoth; Dark deploys a second: 2 on table. */
    @Test
    public void DeployingASecondProbeDroidDoesNotEarnIt() {
        var scn = ProbeDroids.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ProbeDroids.setUp(scn);
        var perimeter = scn.GetDSCard("perimeter");
        scn.MoveCardsToLocation(perimeter, scn.GetDSCard("probe1"));
        scn.MoveCardsToDSHand(scn.GetDSCard("probe2"));
        scn.SkipToPhase(Phase.DEPLOY);

        scn.DSDeployCard(scn.GetDSCard("probe2"));
        scn.DSChooseCard(perimeter);
        scn.PassAllResponses();

        assertEquals(2, Filters.countActive(scn.game(), null, Filters.probe_droid));
        awards.AssertNobodyEarned(ID);
    }
}
