package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_151_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("dune", "1_130");
                    put("incinerator", "5_81");
                }},
                new HashMap<>() {{
                    put("rite", "5_151");
                    put("warrior", "1_194");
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
    public void RiteOfPassageStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rite").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    /** Luke stands alone at Chasm Walkway next to Incinerator as Light Side's move phase begins. */
    private void PlayOnLuke(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var incinerator = scn.GetLSCard("incinerator");
        var rite = scn.GetDSCard("rite");
        scn.MoveLocationToTable(incinerator);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.MoveCardsToDSHand(rite);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSPass();
        scn.DSPass();
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(rite));
        assertEquals(Phase.MOVE, scn.GetCurrentPhase());
        scn.DSPlayCard(rite);
        scn.DSChooseCard(luke);
        scn.DSChooseCard(incinerator);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose an effect");
    }

    @Test
    public void RiteOfPassageMovesTargetFreeAndStopsItFromMovingAgain() {
        var scn = GetScenario();
        //test1: no Force used
        //test2: Luke may not move again this turn
        //test3: he may next turn
        var luke = scn.GetLSCard("luke");
        var incinerator = scn.GetLSCard("incinerator");
        var rite = scn.GetDSCard("rite");

        scn.StartGame();
        PlayOnLuke(scn);
        int force = scn.GetLSForcePileCount();
        scn.LSChoose("Move character");
        scn.PassAllResponses();
        assertAtLocation(incinerator, luke);
        assertEquals(force, scn.GetLSForcePileCount()); //test1
        assertInZone(Zone.USED_PILE, rite);
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertFalse(scn.LSMoveAvailable(luke)); //test2
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(luke)); //test3
    }

    @Test
    public void RiteOfPassageLosesTargetIfOpponentChooses() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        PlayOnLuke(scn);
        scn.LSChoose("Lose character");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, luke);
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void RiteOfPassageMakesOpponentLoseTwoForceIfTheyChoose() {
        var scn = GetScenario();
        //test1: Luke stays and may still move
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        PlayOnLuke(scn);
        scn.LSChoose("Lose 2 Force");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(2, scn.GetLSLostPileCount());
        assertAtLocation(scn.GetLSStartingLocation(), luke);
        scn.PassAllResponses();
        assertTrue(scn.LSMoveAvailable(luke)); //test1
    }

    /** Passes to the start of Light Side's move phase. */
    private void CheckNoTargetAtStartOfMovePhase(VirtualTableScenario scn) {
        var rite = scn.GetDSCard("rite");
        scn.MoveCardsToDSHand(rite);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSPass();
        scn.DSPass();
        while (!scn.AwaitingLSMovePhaseActions()) {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(rite));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(Phase.MOVE, scn.GetCurrentPhase());
        assertInHand(rite);
    }

    @Test
    public void RiteOfPassageCannotTargetCharacterThatIsNotAlone() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var incinerator = scn.GetLSCard("incinerator");

        scn.StartGame();
        scn.MoveLocationToTable(incinerator);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, trooper);
        CheckNoTargetAtStartOfMovePhase(scn);
    }

    @Test
    public void RiteOfPassageCannotTargetCharacterAtSiteThatIsNotMobile() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var dune = scn.GetLSCard("dune");
        var incinerator = scn.GetLSCard("incinerator");

        scn.StartGame();
        scn.MoveLocationToTable(incinerator);
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        CheckNoTargetAtStartOfMovePhase(scn);
    }

    @Test
    public void RiteOfPassageCannotTargetYourOwnCharacter() {
        var scn = GetScenario();
        var incinerator = scn.GetLSCard("incinerator");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveLocationToTable(incinerator);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), warrior);
        CheckNoTargetAtStartOfMovePhase(scn);
    }
}
