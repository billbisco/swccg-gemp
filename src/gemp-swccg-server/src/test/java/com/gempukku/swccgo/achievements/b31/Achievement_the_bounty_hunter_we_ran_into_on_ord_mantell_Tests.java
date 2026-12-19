package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * The Bounty Hunter We Ran Into On Ord Mantell (the-bounty-hunter-we-ran-into-on-ord-mantell), Ships and places, 1 point,
 * Dark Side.
 * Catalog wording: "You have a bounty hunter at Ord Mantell."
 * <p>
 * Dark's Hound's Tooth ("May add 1 pilot (must be smuggler or bounty hunter)") is at Ord Mantell (Hoth, Dark Side text:
 * "Your Bounty Hunters are deploy -2 here.") and Bossk deploys aboard as its pilot. Aboard a starship at the system counts.
 * Moving there with Bossk aboard counts too. Near miss: the same deploy at Kessel.
 */
public class Achievement_the_bounty_hunter_we_ran_into_on_ord_mantell_Tests {
    private static final String ID = "the-bounty-hunter-we-ran-into-on-ord-mantell";

    private static VirtualTableScenario table() {
        return B31Table.open(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("ordmantell", "3_151");  // Ord Mantell (Dark)
                    put("kessel", "1_288");      // Kessel (Dark)
                    put("tooth", "4_168");       // Hound's Tooth
                    put("bossk", "4_92");        // Bossk, bounty hunter pilot
                }}, 30);
    }

    /** Hound's Tooth waits at {@code system}; Bossk deploys aboard it as its pilot. */
    private static void bosskDeploysAboard(VirtualTableScenario scn, String system) {
        var tooth = scn.GetDSCard("tooth");
        var bossk = scn.GetDSCard("bossk");
        scn.MoveLocationToTable(scn.GetDSCard(system));
        scn.MoveCardsToLocation(scn.GetDSCard(system), tooth);
        scn.MoveCardsToDSHand(bossk);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(bossk);
        scn.DSChooseCard(tooth);
        scn.DSExpectDecision("capacity slot");
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertEquals(tooth, bossk.getAttachedTo());
    }

    @Test
    public void TheBountyHunterWeRanIntoOnOrdMantellCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Bounty Hunter We Ran Into On Ord Mantell", row.name());
        assertEquals("You have a bounty hunter at Ord Mantell.", row.description());
        assertEquals(1, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void BosskAboardHoundsToothAtOrdMantellEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        bosskDeploysAboard(scn, "ordmantell");

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Bossk", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void BosskAboardHoundsToothAtKesselEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        bosskDeploysAboard(scn, "kessel");

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void HoundsToothFlyingBosskFromKesselToOrdMantellEarnsIt() {
        var scn = table();
        var ordMantell = scn.GetDSCard("ordmantell");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(ordMantell);
        bosskDeploysAboard(scn, "kessel");
        awards.AssertNobodyEarned(ID);

        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(scn.GetDSCard("tooth"), ordMantell);
        scn.PassAllResponses();

        assertEquals(ordMantell, scn.GetDSCard("tooth").getAtLocation());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
