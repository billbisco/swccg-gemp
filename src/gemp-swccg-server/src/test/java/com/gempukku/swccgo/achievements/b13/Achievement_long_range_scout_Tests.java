package com.gempukku.swccgo.achievements.b13;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Long-Range Scout (long-range-scout), Ships and places, 3 points, Dark Side.
 * Dark has two TIE Scouts (1_305) at Kashyyyk (2_64) and deploys a third there.
 * Near miss: Dark deploys a TIE Fighter (1_304) instead, so it has only two TIE Scouts.
 */
public class Achievement_long_range_scout_Tests {
    private static final String ID = "long-range-scout";

    private static VirtualTableScenario ready() {
        var scn = TieHarness.scenario(
                Map.of("kashyyyk", "2_64"),
                Map.of("scout1", "1_305", "scout2", "1_305", "scout3", "1_305", "tie", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("scout1"), scn.GetDSCard("scout2"));
        return scn;
    }

    @Test
    public void LongRangeScoutCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Long-Range Scout", row.name());
        assertEquals("You have 3 or more TIE Scouts on table at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }
    @Test
    public void DeployingAThirdTieScoutEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // TIE Scout deploys for 2.
        TieHarness.darkDeploys(scn, scn.GetDSCard("scout3"), scn.GetLSCard("kashyyyk"), 2);

        assertEquals(scn.GetLSCard("kashyyyk"), scn.GetDSCard("scout3").getAtLocation());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeployingATieFighterBesideTwoTieScoutsEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // TIE Fighter deploys for 1.
        TieHarness.darkDeploys(scn, scn.GetDSCard("tie"), scn.GetLSCard("kashyyyk"), 1);

        assertEquals(scn.GetLSCard("kashyyyk"), scn.GetDSCard("tie").getAtLocation());
        awards.AssertNobodyEarned(ID);
    }
}
