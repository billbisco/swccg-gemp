package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Squadron (squadron), Ships and places, 3 points, Generic.
 * Catalog wording: "You replace starfighters with a squadron, or you deploy a squadron."
 * Light: Y-wing Assault Squadron (2_074) replaces 3 Y-wings at Tatooine. Dark: The Emperor's Shield (9_172), a
 * squadron with a deploy cost, deploys to Tatooine for 5 Force. Near miss: one more Y-wing deployed on its own.
 */
public class Achievement_squadron_Tests {
    private static final String ID = "squadron";

    private VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("squadron", "2_074", "y1", "1_147", "y2", "1_147", "y3", "1_147", "y4", "1_147")),
                new HashMap<>(Map.of("tatooine", "1_289", "shield", "9_172")),
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        scn.StartGame();
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetLSCard("y1"), scn.GetLSCard("y2"), scn.GetLSCard("y3"));
        scn.MoveCardsToLSHand(scn.GetLSCard("squadron"), scn.GetLSCard("y4"));
        scn.MoveCardsToDSHand(scn.GetDSCard("shield"));
        return scn;
    }

    @Test
    public void SquadronCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Squadron", row.name());
        assertEquals("You replace starfighters with a squadron, or you deploy a squadron.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ReplacingThreeYwingsWithTheAssaultSquadronEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var tatooine = scn.GetDSCard("tatooine");
        scn.SkipToLSTurn(Phase.DEPLOY);

        scn.LSUseCardAction(scn.GetLSCard("squadron"), "Replace cards");
        scn.LSExpectDecision("Choose location with cards to replace");
        scn.LSChooseCard(tatooine);
        scn.LSExpectDecision("Choose cards to replace");
        scn.LSChooseCards(scn.GetLSCard("y1"), scn.GetLSCard("y2"), scn.GetLSCard("y3"));
        // The three Y-wings go to the Used Pile: Light picks their order twice.
        scn.LSExpectDecision("Used Pile");
        scn.PlayerDecided(scn.LS, scn.GetADParam(scn.LS, "cardId")[0]);
        scn.LSExpectDecision("Used Pile");
        scn.PlayerDecided(scn.LS, scn.GetADParam(scn.LS, "cardId")[0]);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Deploy action");

        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("squadron").getZone());
        assertEquals(tatooine, scn.GetLSCard("squadron").getAtLocation());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DeployingTheEmperorsShieldEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var tatooine = scn.GetDSCard("tatooine");
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(5);

        scn.DSDeployCard(scn.GetDSCard("shield"));
        scn.DSExpectDecision("Choose where to deploy");
        scn.DSChooseCard(tatooine);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose Deploy action");

        assertEquals(tatooine, scn.GetDSCard("shield").getAtLocation());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeployingOneYwingEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var tatooine = scn.GetDSCard("tatooine");
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(2);

        scn.LSDeployCard(scn.GetLSCard("y4"));
        scn.LSExpectDecision("Choose where to deploy");
        scn.LSChooseCard(tatooine);
        scn.PassAllResponses();

        assertEquals(tatooine, scn.GetLSCard("y4").getAtLocation());
        awards.AssertNobodyEarned(ID);
    }
}
