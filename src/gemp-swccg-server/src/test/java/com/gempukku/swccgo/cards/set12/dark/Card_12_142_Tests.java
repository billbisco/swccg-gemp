package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_142_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("outrageous", "12_142");
                    put("lott", "12_110");
                    put("aks", "12_97");
                    put("yeb", "12_126");
                    put("vader", "1_168");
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
    public void ThisIsOutrageousStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("outrageous").getBlueprint();

        assertEquals("This Is Outrageous!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ThisIsOutrageousDeploysOnTable() {
        var scn = GetScenario();
        var outrageous = scn.GetDSCard("outrageous");

        scn.StartGame();
        scn.MoveCardsToDSHand(outrageous);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(outrageous);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, outrageous);
    }

    /** Luke Force drains at the Marketplace. */
    private void ForceDrain(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dsLocation);
        scn.PassForceUseResponses();
    }

    @Test
    public void ThisIsOutrageousMayPlaceSenatorHereFromHandToCancelOpponentsForceDrain() {
        var scn = GetScenario();
        //test1: only a senator may be placed
        //test2: the drain is canceled and nothing is lost
        var outrageous = scn.GetDSCard("outrageous");
        var lott = scn.GetDSCard("lott");
        var aks = scn.GetDSCard("aks");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(outrageous);
        scn.MoveCardsToDSHand(lott, aks, vader);
        ForceDrain(scn);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(outrageous, "Cancel Force drain");
        assertTrue(scn.DSHasCardChoicesAvailable(lott, aks)); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(vader));
        scn.DSChooseCard(aks);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(outrageous, aks)); //test2
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(lost, scn.GetDSLostPileCount());
    }

    @Test
    public void ThisIsOutrageousMayNotPlaceSecondSenatorHere() {
        var scn = GetScenario();
        var outrageous = scn.GetDSCard("outrageous");
        var lott = scn.GetDSCard("lott");
        var aks = scn.GetDSCard("aks");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(outrageous);
        scn.StackCardsOn(outrageous, lott);
        scn.MoveCardsToDSHand(aks);
        ForceDrain(scn);
        scn.DSExpectDecision("FORCE_DRAIN_INITIATED");
        assertFalse(scn.DSCardActionAvailable(outrageous));
    }

    @Test
    public void ThisIsOutrageousMayNotCancelForceDrainWithoutSenatorInHand() {
        var scn = GetScenario();
        var outrageous = scn.GetDSCard("outrageous");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(outrageous);
        scn.MoveCardsToDSHand(vader);
        ForceDrain(scn);
        assertFalse(scn.DSCardActionAvailable(outrageous));
    }

    @Test
    public void ThisIsOutrageousTradesCardFromHandWithTopCardOfShuffledLostPileOnceDuringYourTurn() {
        var scn = GetScenario();
        //test1: with the only card in the Lost Pile and the one placed there, one comes back and one stays
        //test2: once per turn, and not during opponent's turn
        var outrageous = scn.GetDSCard("outrageous");
        var lott = scn.GetDSCard("lott");
        var aks = scn.GetDSCard("aks");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(outrageous);
        scn.StackCardsOn(outrageous, lott);
        scn.MoveCardsToDSHand(vader);
        scn.MoveCardsToTopOfDSLostPile(aks);
        scn.SkipToPhase(Phase.CONTROL);
        int hand = scn.GetDSHandCount();
        scn.DSUseCardAction(outrageous);
        scn.PassAllResponses();
        assertEquals(hand, scn.GetDSHandCount()); //test1
        assertEquals(1, scn.GetDSLostPileCount());
        assertTrue(vader.getZone() != aks.getZone());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(outrageous)); //test2
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(outrageous));
    }

    @Test
    public void ThisIsOutrageousMayNotTradeCardWithoutTradeAgendaHere() {
        var scn = GetScenario();
        var outrageous = scn.GetDSCard("outrageous");
        var aks = scn.GetDSCard("aks");
        var yeb = scn.GetDSCard("yeb");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(outrageous);
        scn.StackCardsOn(outrageous, aks);
        scn.MoveCardsToDSHand(vader);
        scn.MoveCardsToTopOfDSLostPile(yeb);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(outrageous));
    }
}
