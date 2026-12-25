package com.gempukku.swccgo.cards.set13.dark;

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

public class Card_13_066_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("edge", "5_59");
                    put("edge2", "5_59");
                }},
                new HashMap<>() {{
                    put("clearance", "13_66");
                }},
                20,
                20,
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
    public void DoTheyHaveACodeClearanceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("clearance").getBlueprint();

        assertEquals("Do They Have A Code Clearance?", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.GRABBER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario LightSideRetrievesFour(int cardsOnShield) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("clearance"));
        if (cardsOnShield > 0) {
            scn.StackCardsOn(scn.GetDSCard("clearance"), scn.GetLSCard("edge2"));
        }
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(8));
        scn.MoveCardsToLSHand(scn.GetLSCard("edge"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(5);
        scn.LSPlayCard(scn.GetLSCard("edge"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        return scn;
    }

    @Test
    public void DoTheyHaveACodeClearancePlacesInterruptThatRetrievedForceHere() {
        var scn = LightSideRetrievesFour(0);
        var edge = scn.GetLSCard("edge");
        var clearance = scn.GetDSCard("clearance");
        scn.PassResponses("Playing");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("DESTINY_DRAWN");
        scn.PassResponses("COMPLETE_DESTINY_DRAW");
        scn.PassResponses("DRAWING_DESTINY_COMPLETE");
        scn.PassResponses("FORCE_RETRIEVAL_INITIATED");
        scn.PassResponses("FORCE_RETRIEVAL_ABOUT_TO_RETRIEVE");
        scn.DSUseCardAction(clearance);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(clearance, edge));
    }

    @Test
    public void DoTheyHaveACodeClearanceReducesForceRetrievalByNumberOfCardsHere() {
        //test1: no card here; test2: one card here
        var scn = LightSideRetrievesFour(0);
        int lost = scn.GetLSLostPileCount();
        scn.PassAllResponses();
        int retrieved = lost - scn.GetLSLostPileCount();
        scn = LightSideRetrievesFour(1);
        lost = scn.GetLSLostPileCount();
        scn.PassAllResponses();
        assertEquals(retrieved - 1, lost - scn.GetLSLostPileCount());
    }
}
