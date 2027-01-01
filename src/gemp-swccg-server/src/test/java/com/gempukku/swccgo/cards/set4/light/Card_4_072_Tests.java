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

public class Card_4_072_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("stew", "4_72");
                    put("card1", "1_19");
                    put("card2", "1_28");
                    put("card3", "1_12");
                    put("card4", "1_152");
                    put("card5", "1_146");
                }},
                new HashMap<>() {{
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
    public void YodaStewStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("stew").getBlueprint();

        assertEquals("Yoda Stew", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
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

    @Test
    public void YodaStewPlacesUpToFourCardsFromHandOnForcePileDuringOpponentsTurn() {
        var scn = GetScenario();
        var stew = scn.GetLSCard("stew");
        var card1 = scn.GetLSCard("card1");
        var card2 = scn.GetLSCard("card2");
        var card3 = scn.GetLSCard("card3");
        var card4 = scn.GetLSCard("card4");
        var card5 = scn.GetLSCard("card5");
        //test1: four, not five
        //test2: on top of the Force Pile
        scn.StartGame();
        scn.MoveCardsToLSHand(stew, card1, card2, card3, card4, card5);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(stew);
        scn.PassAllResponses();
        for (PhysicalCardImpl card : new PhysicalCardImpl[]{card1, card2, card3, card4}) {
            scn.LSExpectDecision("Choose card to put on Force Pile");
            scn.LSChooseCard(card);
            scn.PassAllResponses();
        }
        assertEquals(force + 4, scn.GetLSForcePileCount()); //test1
        assertEquals(card4, scn.GetTopOfLSForcePile()); //test2
        assertInHand(card5);
    }

    @Test
    public void YodaStewMayPlaceFewerThanFourCards() {
        var scn = GetScenario();
        var stew = scn.GetLSCard("stew");
        var card1 = scn.GetLSCard("card1");
        var card2 = scn.GetLSCard("card2");
        var card3 = scn.GetLSCard("card3");
        var card4 = scn.GetLSCard("card4");
        var card5 = scn.GetLSCard("card5");

        scn.StartGame();
        scn.MoveCardsToLSHand(stew, card1, card2, card3, card4, card5);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(stew);
        scn.PassAllResponses();
        scn.LSChooseCard(card1);
        scn.PassAllResponses();
        scn.LSPass();
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount());
        assertInHand(card2, card3, card4, card5);
    }

    @Test
    public void YodaStewIsNotPlayableDuringYourTurn() {
        var scn = GetScenario();
        var stew = scn.GetLSCard("stew");
        var card1 = scn.GetLSCard("card1");

        scn.StartGame();
        scn.MoveCardsToLSHand(stew, card1);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(stew));
    }
}
