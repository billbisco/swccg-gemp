package com.gempukku.swccgo.achievements.b08;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Prepare For A Surface Attack (prepare-for-a-surface-attack), Plays, 3 points, Dark Side.
 * Catalog wording: "Your Prepare For A Surface Attack deploys a Star Destroyer to the Hoth system or an AT-AT to a
 * Hoth site."
 * <p>
 * Prepare For A Surface Attack (13_082): "Once per turn, if you just deployed an AT-AT to a Hoth site, you may deploy
 * (at -2) a Star Destroyer to the Hoth system (or vice versa) from Reserve Deck; reshuffle." Dark deploys Blizzard
 * Walker (3_157) to Hoth: North Ridge (4th Marker) (3_149); Stalker (3_152) waits in the Reserve Deck, with the Hoth
 * system (3_143) on table.
 */
public class Achievement_prepare_for_a_surface_attack_Tests {
    private static final String ID = "prepare-for-a-surface-attack";

    @Test
    public void PrepareForASurfaceAttackCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Prepare For A Surface Attack", row.name());
        assertEquals("Your Prepare For A Surface Attack deploys a Star Destroyer to the Hoth system or an AT-AT to a Hoth site.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void DeployingStalkerFromReserveDeckEarnsItForDarkOnly() {
        var scn = scenario();
        var awards = setUp(scn);
        var stalker = scn.GetDSCard("stalker");

        darkDeploysTheWalker(scn);
        scn.DSUseCardAction(scn.GetDSCard("surface"), "Deploy Star Destroyer");
        scn.DSChooseCard(stalker);
        scn.PassAllResponses();

        assertEquals(scn.GetDSCard("hoth"), stalker.getAtLocation());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DecliningTheDeployEarnsNothing() {
        var scn = scenario();
        var awards = setUp(scn);

        darkDeploysTheWalker(scn);
        scn.DSPass();
        scn.PassAllResponses();

        assertEquals(null, scn.GetDSCard("stalker").getAtLocation());
        awards.AssertNobodyEarned(ID);
    }

    private static AchievementRecorder setUp(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(scn.GetDSCard("ridge"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("surface"));
        return AchievementRecorder.attach(scn);
    }

    /** Dark deploys Blizzard Walker (6 Force) to North Ridge; the Effect's trigger is then offered to Dark. */
    private static void darkDeploysTheWalker(VirtualTableScenario scn) {
        var walker = scn.GetDSCard("walker");
        scn.MoveCardsToDSHand(walker);
        // Past Dark's activate phase first, so Stalker stays in the Reserve Deck: 6 Force for the walker, 8 - 2 for Stalker.
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(12);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("stalker"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(walker);
        scn.DSChooseCard(scn.GetDSCard("ridge"));
        scn.PassForceUseResponses();
        assertEquals(scn.GetDSCard("ridge"), walker.getAtLocation());
        // Responses to the deploy: Light passes, then Dark is offered the Effect's trigger.
        scn.LSExpectDecision("PLAY - Optional responses");
        scn.LSPass();
        scn.DSExpectDecision("just deployed - Optional responses");
    }

    private static VirtualTableScenario scenario() {
        return GroundWar.table(
                new HashMap<>(),
                new HashMap<>() {{
                    put("hoth", "3_143");
                    put("ridge", "3_149");
                    put("surface", "13_82");
                    put("walker", "3_157");
                    put("stalker", "3_152");
                }});
    }
}
