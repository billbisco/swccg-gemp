package com.gempukku.swccgo.cards.set12.dark;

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
public class Card_12_131_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("might", "12_61"); // Might Of The Republic
                    put("might2", "12_61"); // Might Of The Republic
                    put("senate", "12_75"); // Coruscant: Galactic Senate
                    put("senator", "12_29"); // Senator Palpatine
                    put("senator2", "12_11"); // Liana Merian
                }},
                new HashMap<>() {{
                    put("card", "12_131"); // Do They Have A Code Clearance?
                    put("jerjerrod", "9_117"); // Moff Jerjerrod
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DoTheyHaveACodeClearanceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Do They Have A Code Clearance?", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CORUSCANT);
            add(Icon.GRABBER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DoTheyHaveACodeClearanceAddsThreeToForfeitOfUniqueImperialsOfAbilityThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jerjerrod"), scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
        int jerjerrod = scn.GetForfeit(scn.GetDSCard("jerjerrod"));
        int vader = scn.GetForfeit(scn.GetDSCard("vader"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        assertEquals(3, scn.GetAbility(scn.GetDSCard("jerjerrod")));
        assertEquals(jerjerrod + 3, scn.GetForfeit(scn.GetDSCard("jerjerrod")));
        assertEquals(vader, scn.GetForfeit(scn.GetDSCard("vader")));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("trooper")));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetDSCard("card"), "Alter"));
    }

    /** Light Side plays Might Of The Republic with a senator at the Galactic Senate. */
    private VirtualTableScenario GetRetrieval(boolean cardStacked) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        if (cardStacked) scn.StackCardsOn(scn.GetDSCard("card"), scn.GetLSCard("might2"));
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard("senator"), scn.GetLSCard("senator2"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        scn.MoveCardsToLSHand(scn.GetLSCard("might"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("might"), "etrieve");
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses") && !IsStackOffered(scn); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    private boolean IsStackOffered(VirtualTableScenario scn) {
        return scn.DSDecisionAvailable("esponses") && scn.DSCardActionAvailable(scn.GetDSCard("card"), "Stack");
    }
    @Test
    public void DoTheyHaveACodeClearanceMayStackInterruptOpponentJustRetrievedForceWith() {
        var scn = GetRetrieval(false);
        assertEquals(3 - 1, scn.GetLSLostPileCount()); // offered after the first card
        scn.DSUseCardAction(scn.GetDSCard("card"), "Stack");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetDSCard("card"), scn.GetLSCard("might")));
    }
    @Test
    public void DoTheyHaveACodeClearanceReducesOpponentsRetrievalByNumberOfCardsHere() {
        var scn = GetRetrieval(true);
        assertEquals(3 - (2 - 1), scn.GetLSLostPileCount());
    }
}
