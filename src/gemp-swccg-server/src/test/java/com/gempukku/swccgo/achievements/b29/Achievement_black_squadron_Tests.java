package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Black Squadron (black-squadron), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more piloted Black Squadron TIEs on table at once (Vader's Custom TIE counts; Death Star Assault Squadron counts as 3)."
 * Dark has Black 11 (9_153) and a Black Squadron TIE (106_10), each with a permanent pilot, at Kessel (1_288) and deploys
 * a second Black Squadron TIE there. Death Star Assault Squadron (7_303) deploying alone to Wakeelmui (7_295) counts as 3.
 * Near miss: the second ship is an unpiloted Black 2 (1_299), so only 2 piloted Black Squadron TIEs are on table.
 */
public class Achievement_black_squadron_Tests {
    private static final String ID = "black-squadron";

    private static VirtualTableScenario ready() {
        var scn = B29Harness.scenario(
                Map.of(),
                Map.of("kessel", "1_288", "black11", "9_153", "tie1", "106_10", "tie2", "106_10",
                        "black2", "1_299", "squadron", "7_303", "wakeelmui", "7_295"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        return scn;
    }

    @Test
    public void AThirdPilotedBlackSquadronTieEarnsItForDarkOnly() {
        var scn = ready();
        var kessel = scn.GetDSCard("kessel");
        scn.MoveCardsToLocation(kessel, scn.GetDSCard("black11"), scn.GetDSCard("tie1"));
        var awards = AchievementRecorder.attach(scn);

        B29Harness.darkDeploys(scn, scn.GetDSCard("tie2"), kessel, 10);

        assertEquals(kessel, scn.GetDSCard("tie2").getAtLocation());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeathStarAssaultSquadronCountsAsThree() {
        var scn = ready();
        var wakeelmui = scn.GetDSCard("wakeelmui");
        scn.MoveLocationToTable(wakeelmui);
        var awards = AchievementRecorder.attach(scn);

        // Death Star Assault Squadron deploys for 12 to Wakeelmui in Dark's first turn; alone it counts as 3.
        scn.MoveCardsToDSHand(scn.GetDSCard("squadron"));
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("squadron"));
        scn.DSChooseCard(wakeelmui);
        scn.PassAllResponses();

        assertEquals(wakeelmui, scn.GetDSCard("squadron").getAtLocation());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AnUnpilotedBlack2DoesNotCount() {
        var scn = ready();
        var kessel = scn.GetDSCard("kessel");
        scn.MoveCardsToLocation(kessel, scn.GetDSCard("black11"), scn.GetDSCard("black2"));
        var awards = AchievementRecorder.attach(scn);

        // Black 11 and the new Black Squadron TIE are piloted; Black 2 has no pilot aboard: 2.
        B29Harness.darkDeploys(scn, scn.GetDSCard("tie1"), kessel, 10);

        assertEquals(kessel, scn.GetDSCard("tie1").getAtLocation());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BlackSquadronCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Black Squadron", row.name());
        assertEquals("You have 3 or more piloted Black Squadron TIEs on table at once (Vader's Custom TIE counts; Death Star Assault Squadron counts as 3).", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }
}
