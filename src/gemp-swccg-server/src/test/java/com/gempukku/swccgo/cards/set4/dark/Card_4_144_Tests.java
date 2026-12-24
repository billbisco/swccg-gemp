package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_4_144_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("might", "12_61");
                    put("senator1", "12_32");
                    put("senator2", "12_34");
                    put("senator3", "12_8");
                }},
                new HashMap<>() {{
                    put("imbalance", "4_144");
                    put("vader", "1_168");
                    put("senate", "12_167");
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
    public void ImbalanceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("imbalance").getBlueprint();

        assertEquals("Imbalance", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side retrieves Force with Might Of The Republic and the given number of senators. Is the Interrupt offered? */
    private boolean OfferedAfterRetrieving(VirtualTableScenario scn, int senators) {
        var might = scn.GetLSCard("might");
        var imbalance = scn.GetDSCard("imbalance");
        var senate = scn.GetDSCard("senate");
        scn.StartGame();
        scn.MoveLocationToTable(senate);
        for (int i = 1; i <= senators; ++i) scn.MoveCardsToLocation(senate, scn.GetLSCard("senator" + i));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(6));
        scn.MoveCardsToLSHand(might);
        scn.MoveCardsToDSHand(imbalance);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(might, "Retrieve " + senators + " Force");
        return Offered(scn, VirtualTableScenario.DS, imbalance);
    }

    /** Force Light Side loses when Imbalance is played after the last card was retrieved. */
    private int LostToImbalance(VirtualTableScenario scn, int retrieved) {
        var imbalance = scn.GetDSCard("imbalance");
        assertTrue(OfferedAfterRetrieving(scn, retrieved));
        for (int i = 1; i < retrieved; ++i) {
            scn.DSPass();
            assertTrue(Offered(scn, VirtualTableScenario.DS, imbalance));
        }
        int lost = scn.GetLSLostPileCount();
        scn.DSPlayCard(imbalance);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void ImbalanceMakesOpponentLoseHalfTheForceJustRetrievedRoundedUp() {
        var scn = GetScenario();
        //test1: 3 retrieved, 2 lost
        //test2: 2 retrieved, 1 lost
        assertEquals(2, LostToImbalance(scn, 3)); //test1
        assertEquals(1, LostToImbalance(GetScenario(), 2)); //test2
    }

    @Test
    public void ImbalanceIsNotPlayableWhenYouRetrieveForce() {
        var scn = GetScenario();
        var imbalance = scn.GetDSCard("imbalance");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.MoveCardsToDSHand(imbalance);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Retrieve 1 Force");
        assertFalse(Offered(scn, VirtualTableScenario.DS, imbalance));
        assertEquals(1, scn.GetDSLostPileCount());
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
