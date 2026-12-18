package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * swccg-guild/work#1703: achievement tables saw no deploy action from hand for Wookiee (7_50), Chewbacca (2_3),
 * Chewbacca Of Kashyyyk (8_2), Mon Calamari Star Cruiser (9_79, 107_1) and Home One (9_74). None of them is a card
 * bug: those tables added Force with a Force cheat after the deploy-phase decision had already been built, and that
 * decision only lists what the Force Pile could pay for when it was built. With the Force in the pile before the
 * deploy phase begins, every one of them deploys as its card text says.
 * <ul>
 *   <li>Wookiee, Chewbacca, Chewbacca Of Kashyyyk: no deploy restriction in their game text (deploy 4, 4, 6).</li>
 *   <li>Mon Calamari Star Cruiser: "Deploys only at Mon Calamari or any Rebel Base." (deploy 8, -1 at Mon Calamari
 *   from the Mon Calamari system)</li>
 *   <li>Home One: no deploy restriction (deploy 12).</li>
 * </ul>
 */
public class DeployFromHandTicket1703Tests {

    private VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wookiee", "7_50");
                    put("chewie", "2_3");
                    put("chewk", "8_2");
                    put("cruiser", "9_79");
                    put("cruiser2", "107_1");
                    put("homeone", "9_74");
                    put("moncal", "9_59");
                    put("kashyyyk", "2_64");
                }},
                new HashMap<>() {{
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** Mon Calamari and Kashyyyk on table, the card in Light's hand, 25 more Force before Light's deploy phase. */
    private VirtualTableScenario ready(String card) {
        var scn = table();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("moncal"));
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(25);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        return scn;
    }

    @Test
    public void WookieeDeploysFromHand() {
        var scn = ready("wookiee");
        deployToLightSite(scn, scn.GetLSCard("wookiee"));
    }

    @Test
    public void ChewbaccaDeploysFromHand() {
        var scn = ready("chewie");
        deployToLightSite(scn, scn.GetLSCard("chewie"));
    }

    @Test
    public void ChewbaccaOfKashyyykDeploysFromHand() {
        var scn = ready("chewk");
        deployToLightSite(scn, scn.GetLSCard("chewk"));
    }

    @Test
    public void MonCalamariStarCruiserDeploysAtMonCalamariButNotAtKashyyyk() {
        for (String card : new String[]{"cruiser", "cruiser2"}) {
            var scn = ready(card);
            var cruiser = scn.GetLSCard(card);
            assertTrue(scn.LSDeployAvailable(cruiser));
            scn.LSDeployCard(cruiser);
            // "Deploys only at Mon Calamari or any Rebel Base": Kashyyyk is neither.
            assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("kashyyyk")));
            if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("moncal")))
                scn.LSChooseCard(scn.GetLSCard("moncal"));
            scn.PassAllResponses();
            assertTrue(cruiser.getZone().isInPlay());
        }
    }

    @Test
    public void HomeOneDeploysAtAnySystem() {
        var scn = ready("homeone");
        var homeOne = scn.GetLSCard("homeone");
        assertTrue(scn.LSDeployAvailable(homeOne));
        scn.LSDeployCard(homeOne);
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("moncal"), scn.GetLSCard("kashyyyk")));
        scn.LSChooseCard(scn.GetLSCard("kashyyyk"));
        scn.PassAllResponses();
        assertTrue(homeOne.getZone().isInPlay());
    }

    @Test
    public void ForceAddedAfterTheDeployDecisionIsBuiltDoesNotRefreshIt() {
        // The cause of the ticket: the deploy-phase decision is built with the Force Pile as it is then.
        var scn = table();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("moncal"));
        scn.MoveCardsToLSHand(scn.GetLSCard("homeone"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.GetLSForcePileCount() < 11);
        scn.LSActivateForceCheat(25);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("homeone")));
    }

    private void deployToLightSite(VirtualTableScenario scn, PhysicalCardImpl character) {
        assertTrue(scn.LSDeployAvailable(character));
        scn.LSDeployCard(character);
        if (scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()))
            scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertTrue(character.getZone().isInPlay());
    }
}
