package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Do They Have A Code Clearance? */
public class Card_601_034_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("win", "11_32"); // Either Way, You Win
                    put("win2", "11_32"); // Either Way, You Win
                }},
                new HashMap<>() {{
                    put("card", "601_34"); // Do They Have A Code Clearance
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void DoTheyHaveACodeClearanceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Do They Have A Code Clearance?", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.GRABBER);
            add(Icon.LEGACY_BLOCK_D);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int GetForceRetrieved(VirtualTableScenario scn, String interrupt, boolean stack) {
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(scn.GetLSCard(interrupt));
        while (scn.DSGetMultipleChoices() == null || !scn.DSGetMultipleChoices().contains("Retrieve 1 Force"))
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSChoose("Retrieve 1 Force");
        if (stack) {
            while (!(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"))))
                scn.PlayerPass(scn.GetDecidingPlayer());
            scn.DSUseCardAction(scn.GetDSCard("card"), "Stack");
        }
        scn.PassAllResponses();
        return lost - scn.GetLSLostPileCount();
    }

    @Test
    public void DoTheyHaveACodeClearanceStacksInterruptThatRetrievedForceAndReducesLaterRetrievalByNumberOfCardsHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("win"), scn.GetLSCard("win2"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(8));
        GetForceRetrieved(scn, "win", true);
        assertTrue(scn.IsStackedOn(scn.GetDSCard("card"), scn.GetLSCard("win")));
        scn.SkipToDSTurn();
        assertEquals(3 - 1 - 1, GetForceRetrieved(scn, "win2", false)); //the second copy is itself lost
    }
}
