package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("grounded", "4_24");
                    put("xwing", "1_146");
                    put("bay", "1_129");
                    put("training", "4_88");
                    put("bog", "4_85");
                    put("dagobah", "4_84");
                    put("tatooine", "1_127");
                    put("speeder", "3_69");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void GroundedStarfighterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("grounded").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void GroundedStarfighterDeploysOnStarshipLandedAtSiteButNotAtDockingBayOrInSpace() {
        var scn = GetScenario();
        //test1: the X-wing at a site may be chosen; those at a docking bay and at a system may not
        var grounded = scn.GetLSCard("grounded");
        var xwing = scn.GetLSCard("xwing");
        var bay = scn.GetLSCard("bay");
        var tatooine = scn.GetLSCard("tatooine");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), xwing);
        scn.MoveCardsToLocation(bay, tie);
        scn.MoveCardsToLSHand(grounded);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(grounded);
        assertTrue(scn.LSHasCardChoiceAvailable(xwing)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(tie));
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(xwing, grounded));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void GroundedStarfighterCannotDeployOnStarshipAtDockingBayOrSystemOrVehicleAwayFromDagobah() {
        var scn = GetScenario();
        var grounded = scn.GetLSCard("grounded");
        var xwing = scn.GetLSCard("xwing");
        var bay = scn.GetLSCard("bay");
        var tatooine = scn.GetLSCard("tatooine");
        var speeder = scn.GetLSCard("speeder");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, xwing);
        scn.MoveCardsToLocation(tatooine, tie);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), speeder);
        scn.MoveCardsToLSHand(grounded);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(grounded));
    }

    @Test
    public void GroundedStarfighterStopsLandedStarshipFromMovingAndDoesNotMakeItSink() {
        var scn = GetScenario();
        //test1: the starship may move before the Effect is there
        //test2: not with the Effect on it
        //test3: it stays there after your next control phase starts
        var grounded = scn.GetLSCard("grounded");
        var xwing = scn.GetLSCard("xwing");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(site, xwing);
        scn.MoveCardsToLSHand(grounded);
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSCardActionAvailable(xwing)); //test1
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(grounded);
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        scn.EnsureLSForcePile(2);
        assertFalse(scn.LSCardActionAvailable(xwing)); //test2
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertAtLocation(site, xwing); //test3
        assertTrue(scn.IsAttachedTo(xwing, grounded));
    }

    /** Deploys the second option on the target at the Training Area. */
    private void DeployOnDagobah(VirtualTableScenario scn, PhysicalCardImpl target) {
        var grounded = scn.GetLSCard("grounded");
        var training = scn.GetLSCard("training");
        var bog = scn.GetLSCard("bog");
        var dagobah = scn.GetLSCard("dagobah");
        scn.MoveLocationToTable(dagobah);
        scn.MoveLocationToTable(training);
        scn.MoveLocationToTable(bog);
        scn.MoveCardsToLocation(training, target);
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSCardActionAvailable(target));
        scn.MoveCardsToLSHand(grounded);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(grounded, "on Dagobah");
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(target, grounded));
        scn.SkipToPhase(Phase.MOVE);
        scn.EnsureLSForcePile(2);
        assertFalse(scn.LSCardActionAvailable(target));
    }

    @Test
    public void GroundedStarfighterVehicleOnDagobahSinksToBottomOfLostPileAtStartOfYourNextControlPhase() {
        var scn = GetScenario();
        //test1: still there after the opponent's control phase
        //test2: at the start of your control phase it goes under the cards already in Lost Pile
        var grounded = scn.GetLSCard("grounded");
        var training = scn.GetLSCard("training");
        var speeder = scn.GetLSCard("speeder");

        scn.StartGame();
        DeployOnDagobah(scn, speeder);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertAtLocation(training, speeder); //test1
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PassAllResponses();
        scn.LSChooseCard(speeder);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, speeder, grounded); //test2
        assertSame(scn.GetLSFiller(1), scn.GetTopOfLSLostPile());
    }

    @Test
    public void GroundedStarfighterStarshipOnDagobahSinksAtStartOfYourNextControlPhase() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var training = scn.GetLSCard("training");

        scn.StartGame();
        DeployOnDagobah(scn, xwing);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertAtLocation(training, xwing);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PassAllResponses();
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, xwing);
    }
}
