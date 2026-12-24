package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_257_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("savrip", "1_55");
                    put("board", "2_63");
                    put("luke", "1_19");
                    put("strider2", "1_53");
                }},
                new HashMap<>() {{
                    put("move", "7_257");
                    put("help", "1_225");
                    put("monnok", "2_135");
                    put("visage", "4_135");
                    put("holotable", "2_145");
                    put("trooper", "1_194");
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
    public void MasterfulMoveStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("move").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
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

    @Test
    public void MasterfulMoveTakesHologramDejarikOrImperialHolotableIntoHandForOneForce() {
        var scn = GetScenario();
        //test1: each printed kind of card may be chosen, nothing else
        //test2: costs 1 Force and goes to Used Pile
        var move = scn.GetDSCard("move");
        var help = scn.GetDSCard("help");
        var monnok = scn.GetDSCard("monnok");
        var visage = scn.GetDSCard("visage");
        var holotable = scn.GetDSCard("holotable");

        scn.StartGame();
        scn.MoveCardsToDSHand(move);
        scn.MoveCardsToBottomOfDSReserveDeck(help, monnok, visage, holotable);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(move, "Take card into hand");
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(help, monnok, visage, holotable)); //test1
        assertEquals(4, scn.DSGetSelectableCount());
        scn.DSChooseCard(monnok);
        scn.PassAllResponses();
        assertInHand(monnok);
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test2
        assertInZone(Zone.USED_PILE, move);
    }

    @Test
    public void MasterfulMoveCannotTakeCardIntoHandWithoutForce() {
        var scn = GetScenario();
        var move = scn.GetDSCard("move");

        scn.StartGame();
        scn.MoveCardsToDSHand(move);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(1);
        scn.DSPass();
        scn.LSPass();
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(move));
        scn.DrainDSForcePileTo(0);
        scn.DSPass();
        scn.LSPass();
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.AwaitingDSBattlePhaseActions());
        assertFalse(scn.DSCardPlayAvailable(move));
    }

    @Test
    public void MasterfulMoveCancelsMantellianSavripOnTable() {
        var scn = GetScenario();
        var savrip = scn.GetLSCard("savrip");
        var strider2 = scn.GetLSCard("strider2");
        var move = scn.GetDSCard("move");

        scn.StartGame();
        scn.MoveCardsToDSHand(move);
        scn.MoveCardsToLSSideOfTable(savrip, strider2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(move, "Cancel");
        scn.DSChooseCard(savrip);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, savrip);
        assertInZone(Zone.USED_PILE, move);
        assertEquals(Zone.SIDE_OF_TABLE, strider2.getZone());
    }

    @Test
    public void MasterfulMoveCancelsMantellianSavripBeingPlayed() {
        var scn = GetScenario();
        var savrip = scn.GetLSCard("savrip");
        var move = scn.GetDSCard("move");

        scn.StartGame();
        scn.MoveCardsToDSHand(move);
        scn.MoveCardsToLSHand(savrip);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.LSDeployCard(savrip);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(move));
        scn.DSPlayCard(move);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, savrip);
    }

    private void LSDrainsAt(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl drainer) {
        var board = scn.GetLSCard("board");
        var move = scn.GetDSCard("move");
        scn.MoveLocationToTable(board);
        scn.MoveCardsToLocation(site, drainer);
        scn.MoveCardsToDSHand(move);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
    }

    @Test
    public void MasterfulMoveCancelsOpponentsForceDrainAtHolosite() {
        var scn = GetScenario();
        var board = scn.GetLSCard("board");
        var luke = scn.GetLSCard("luke");
        var move = scn.GetDSCard("move");

        scn.StartGame();
        LSDrainsAt(scn, board, luke);
        scn.DSPlayCard(move, "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(0, scn.GetDSLostPileCount());
        assertInZone(Zone.USED_PILE, move);
    }

    @Test
    public void MasterfulMoveCannotCancelOpponentsForceDrainAtOtherSite() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var move = scn.GetDSCard("move");

        scn.StartGame();
        LSDrainsAt(scn, scn.GetDSStartingLocation(), luke);
        assertTrue(scn.DSDecisionAvailable("FORCE_DRAIN_INITIATED"));
        assertFalse(scn.DSCardPlayAvailable(move));
    }

    @Test
    public void MasterfulMoveCannotCancelYourOwnForceDrainAtHolosite() {
        var scn = GetScenario();
        var board = scn.GetLSCard("board");
        var move = scn.GetDSCard("move");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(board);
        scn.MoveCardsToLocation(board, trooper);
        scn.MoveCardsToDSHand(move);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(board);
        scn.LSPass();
        assertTrue(scn.IsActiveForceDrain());
        assertTrue(scn.DSDecisionAvailable("FORCE_DRAIN_INITIATED"));
        assertFalse(scn.DSCardPlayAvailable(move));
    }
}
