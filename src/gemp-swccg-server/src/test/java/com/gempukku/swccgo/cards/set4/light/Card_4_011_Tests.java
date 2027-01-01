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

public class Card_4_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("claw", "4_11");
                    put("xwing", "1_146");
                    put("corvette", "1_140");
                    put("roche", "7_124");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("tie", "1_304");
                    put("dantooine", "1_282");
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
    public void LandingClawStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("claw").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

        private void AttachToDestroyer(VirtualTableScenario scn) {
            scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
            scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("xwing"), scn.GetDSCard("destroyer"));
            scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("claw"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSUseCardAction(scn.GetLSCard("claw"), "Attach");
            scn.LSChooseCard(scn.GetDSCard("destroyer"));
            scn.PassAllResponses();
        }

    @Test
    public void LandingClawDeploysOnlyOnYourStarfighter() {
        var scn = GetScenario();
        var claw = scn.GetLSCard("claw");
        var xwing = scn.GetLSCard("xwing");
        var corvette = scn.GetLSCard("corvette");
        var dantooine = scn.GetDSCard("dantooine");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, xwing, corvette, tie);
        scn.MoveCardsToLSHand(claw);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(claw);
        assertTrue(scn.LSHasCardChoiceAvailable(xwing));
        assertTrue(scn.LSHasCardChoicesNotAvailable(corvette, tie));
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(xwing, claw));
    }

    @Test
    public void LandingClawAttachesStarfighterToOpponentsCapitalStarshipPresentAndConcealsIt() {
        var scn = GetScenario();
        //test1: only opponent's capital starships may be targeted
        //test2: attached to the target and 'concealed'
        var claw = scn.GetLSCard("claw");
        var xwing = scn.GetLSCard("xwing");
        var corvette = scn.GetLSCard("corvette");
        var dantooine = scn.GetDSCard("dantooine");
        var destroyer = scn.GetDSCard("destroyer");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, xwing, corvette, destroyer, tie);
        scn.AttachCardsTo(xwing, claw);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(claw, "Attach");
        assertTrue(scn.LSHasCardChoiceAvailable(destroyer));
        assertTrue(scn.LSHasCardChoicesNotAvailable(corvette, tie)); //test1
        scn.LSChooseCard(destroyer);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(destroyer, xwing)); //test2
        assertTrue(xwing.isConcealed());
    }

    @Test
    public void LandingClawMayAttachDuringOpponentsControlPhaseButNotInOtherPhases() {
        var scn = GetScenario();
        var claw = scn.GetLSCard("claw");
        var xwing = scn.GetLSCard("xwing");
        var dantooine = scn.GetDSCard("dantooine");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, xwing, destroyer);
        scn.AttachCardsTo(xwing, claw);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(claw));

        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertTrue(scn.LSCardActionAvailable(claw, "Attach"));
    }

    @Test
    public void LandingClawCannotAttachWithoutOpponentsCapitalStarshipPresent() {
        var scn = GetScenario();
        var claw = scn.GetLSCard("claw");
        var xwing = scn.GetLSCard("xwing");
        var roche = scn.GetLSCard("roche");
        var dantooine = scn.GetDSCard("dantooine");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveLocationToTable(roche);
        scn.MoveCardsToLocation(dantooine, xwing);
        scn.MoveCardsToLocation(roche, destroyer);
        scn.AttachCardsTo(xwing, claw);
        scn.SkipToLSTurn(Phase.CONTROL);

        assertFalse(scn.LSCardActionAvailable(claw));
    }

    @Test
    public void LandingClawMovesStarfighterAutomaticallyWithTheTarget() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var roche = scn.GetLSCard("roche");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveLocationToTable(roche);
        AttachToDestroyer(scn);
        scn.SkipToDSTurn(Phase.MOVE);
        scn.EnsureDSForcePile(1);
        scn.DSMoveCard(destroyer, roche);
        scn.PassAllResponses();

        assertAtLocation(roche, destroyer);
        assertTrue(scn.IsAttachedTo(destroyer, xwing));
        assertTrue(xwing.isConcealed());
    }

    @Test
    public void LandingClawMayDetachAsTheTargetBeginsToMove() {
        var scn = GetScenario();
        var claw = scn.GetLSCard("claw");
        var xwing = scn.GetLSCard("xwing");
        var roche = scn.GetLSCard("roche");
        var destroyer = scn.GetDSCard("destroyer");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(roche);
        AttachToDestroyer(scn);
        scn.SkipToDSTurn(Phase.MOVE);
        scn.EnsureDSForcePile(1);
        scn.DSMoveCard(destroyer, roche);
        scn.PassForceUseResponses();
        scn.LSUseCardAction(claw, "Detach");
        scn.PassAllResponses();

        assertAtLocation(roche, destroyer);
        assertAtLocation(dantooine, xwing);
        assertFalse(xwing.isConcealed());
    }

    @Test
    public void LandingClawMayDetachAtAnyTime() {
        var scn = GetScenario();
        var claw = scn.GetLSCard("claw");
        var xwing = scn.GetLSCard("xwing");
        var dantooine = scn.GetDSCard("dantooine");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        AttachToDestroyer(scn);
        scn.SkipToPhase(Phase.DRAW);
        scn.LSUseCardAction(claw, "Detach");
        scn.PassAllResponses();

        assertAtLocation(dantooine, xwing, destroyer);
        assertFalse(xwing.isConcealed());
    }

    @Test
    public void LandingClawPreventsOpponentsForceDrainWhereAttached() {
        var scn = GetScenario();
        //test1: opponent may Force drain there before the starfighter attaches
        //test2: while attached, opponent may not Force drain there
        var claw = scn.GetLSCard("claw");
        var xwing = scn.GetLSCard("xwing");
        var dantooine = scn.GetDSCard("dantooine");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, destroyer);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSForceDrainAvailable(dantooine)); //test1

        AttachToDestroyer(scn);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(xwing.isConcealed());
        assertFalse(scn.DSForceDrainAvailable(dantooine)); //test2
    }
}
