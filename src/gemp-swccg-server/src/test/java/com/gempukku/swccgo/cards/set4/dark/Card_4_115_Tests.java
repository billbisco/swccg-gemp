package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_115_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("bay", "1_129");
                    put("speeder", "1_151");
                    put("training", "4_88");
                    put("dagobah", "4_84");
                    put("bog", "4_85");
                    put("speeder2", "1_151");
                    put("tatooine", "1_127");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("awwww", "4_115");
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
    public void AwwwwCannotGetYourShipOutStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("awwww").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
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
    public void AwwwwCannotGetYourShipOutDeploysOnLandedStarshipNotAtADockingBay() {
        var scn = GetScenario();
        //test1: not one at a docking bay
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var bay = scn.GetLSCard("bay");
        var speeder = scn.GetLSCard("speeder");
        var awwww = scn.GetDSCard("awwww");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(site, xwing, speeder);
        scn.MoveCardsToLocation(bay, xwing2);
        scn.MoveCardsToDSHand(awwww);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(awwww);
        assertTrue(scn.DSHasCardChoiceAvailable(xwing));
        assertTrue(scn.DSHasCardChoicesNotAvailable(xwing2, speeder)); //test1
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(xwing, awwww));
    }

    /** Dark Side deploys the Effect on the card there in their first turn. */
    private void AwwwwOn(VirtualTableScenario scn, PhysicalCardImpl where, PhysicalCardImpl card) {
        var awwww = scn.GetDSCard("awwww");
        scn.MoveCardsToLocation(where, card);
        scn.MoveCardsToDSHand(awwww);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(awwww);
        scn.DSChooseCard(card);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(card, awwww));
    }

    @Test
    public void AwwwwCannotGetYourShipOutKeepsLandedStarshipFromTakingOff() {
        var scn = GetScenario();
        //test1: another X-wing at the same site may take off
        //test2: it does not 'sink' at Dark Side's next control phase
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(site, xwing2);
        AwwwwOn(scn, site, xwing);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(xwing));
        assertTrue(scn.LSCardActionAvailable(xwing2)); //test1
        scn.SkipToDSTurn(Phase.CONTROL);
        assertAtLocation(site, xwing); //test2
    }

    private void Dagobah(VirtualTableScenario scn) {
        var training = scn.GetLSCard("training");
        var dagobah = scn.GetLSCard("dagobah");
        var bog = scn.GetLSCard("bog");
        scn.MoveLocationToTable(dagobah);
        scn.MoveLocationToTable(training);
        scn.MoveLocationToTable(bog);
    }

    @Test
    public void AwwwwCannotGetYourShipOutKeepsVehicleOnDagobahFromMovingAndSinksItInYourNextControlPhase() {
        var scn = GetScenario();
        //test1: it may not move in Light Side's turn, unlike another one
        //test2: gone to Used Pile at the start of Dark Side's next control phase, not before
        var speeder = scn.GetLSCard("speeder");
        var training = scn.GetLSCard("training");
        var speeder2 = scn.GetLSCard("speeder2");
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();
        Dagobah(scn);
        scn.MoveCardsToLocation(training, speeder2);
        scn.BoardAsPilot(speeder2, rebel);
        scn.BoardAsPilot(speeder, luke);
        AwwwwOn(scn, training, speeder);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSMoveAvailable(speeder)); //test1
        assertTrue(scn.LSMoveAvailable(speeder2));
        scn.SkipToDSTurn();
        assertAtLocation(training, speeder); //test2
        scn.SkipToPhase(Phase.CONTROL);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, speeder);
    }
}
