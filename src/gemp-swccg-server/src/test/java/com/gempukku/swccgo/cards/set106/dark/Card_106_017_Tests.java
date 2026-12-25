package com.gempukku.swccgo.cards.set106.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_106_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("worse", "1_90");
                    put("nabrun", "1_97");
                    put("dune", "1_130");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("tatooine", "1_289");
                    put("tie", "1_304");
                    put("devastator", "1_301");
                    put("puhr", "1_171");
                    put("orders", "106_17");
                }},
                30, 30,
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
    public void TarkinsOrdersStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("orders").getBlueprint();

        assertEquals("Tarkin's Orders", bp.getTitle());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(4, bp.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED_OR_LOST, bp.getCardSubtype());
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<>());
    }

    @Test
    public void TarkinsOrdersUsedCancelsForceDrainAtSiteRelatedToSystemYouControl() {
        var scn = GetScenario();
        var dune = scn.GetLSCard("dune");
        var trooper = scn.GetLSCard("trooper");
        var tatooine = scn.GetDSCard("tatooine");
        var tie = scn.GetDSCard("tie");
        var orders = scn.GetDSCard("orders");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLocation(tatooine, tie);
        scn.MoveCardsToLocation(dune, trooper);
        scn.MoveCardsToDSHand(orders);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lostPile = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(dune);
        scn.DSPlayCard(orders, "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(lostPile, scn.GetDSLostPileCount());
        assertInZone(Zone.USED_PILE, orders);
    }

    @Test
    public void TarkinsOrdersCannotCancelForceDrainWithoutControllingRelatedSystem() {
        var scn = GetScenario();
        var dune = scn.GetLSCard("dune");
        var trooper = scn.GetLSCard("trooper");
        var tatooine = scn.GetDSCard("tatooine");
        var tie = scn.GetDSCard("tie");
        var orders = scn.GetDSCard("orders");

        scn.StartGame();
        //test1: the related system is not controlled; test2: the drain is at an unrelated site
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLocation(dune, trooper);
        scn.MoveCardsToDSHand(orders);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dune);
        assertFalse(scn.DSCardPlayAvailable(orders)); //test1

        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.MoveCardsToDSHand(orders);
        scn.MoveCardsToLocation(tatooine, tie);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        assertFalse(scn.DSCardPlayAvailable(orders)); //test2
    }

    @Test
    public void TarkinsOrdersLostCancelsNabrunLeids() {
        var scn = GetScenario();
        var nabrun = scn.GetLSCard("nabrun");
        var dune = scn.GetLSCard("dune");
        var trooper = scn.GetLSCard("trooper");
        var orders = scn.GetDSCard("orders");

        scn.StartGame();
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLocation(dune, trooper);
        scn.MoveCardsToDSHand(orders);
        scn.MoveCardsToLSHand(nabrun);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(nabrun);
        scn.LSChooseCard(dune);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.LSChooseCard(trooper);
        scn.PassDestinyDrawResponses();
        scn.LSChooseYes();
        scn.PassForceUseResponses();
        scn.DSPlayCard(orders);
        scn.PassAllResponses();
        assertAtLocation(dune, trooper);
        assertInZone(Zone.LOST_PILE, orders);
    }

    @Test
    public void TarkinsOrdersLostLosesOneForceToTakeNonUniqueStarfighterFromLostPile() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        var devastator = scn.GetDSCard("devastator");
        var puhr = scn.GetDSCard("puhr");
        var orders = scn.GetDSCard("orders");

        scn.StartGame();
        //test1: 1 Force is lost as the cost; test2: only non-unique starfighters may be taken; test3: goes to hand; test4: Lost Interrupt
        scn.MoveCardsToTopOfDSLostPile(devastator, tie, puhr);
        scn.MoveCardsToDSHand(orders);
        scn.SkipToPhase(Phase.CONTROL);
        int lifeForce = scn.GetDSLifeForceRemaining();
        scn.DSPlayCard(orders, "Take starfighter");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lifeForce - 1, scn.GetDSLifeForceRemaining()); //test1
        assertEquals(1, scn.DSGetSelectableCount()); //test2
        scn.DSChooseCard(tie);
        scn.PassAllResponses();
        assertInHand(tie); //test3
        assertInZone(Zone.LOST_PILE, orders); //test4
    }
}
