package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Tibrin */
public class Card_6_087_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_87"); // Tibrin
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("trooper2", "1_28"); // Rebel Trooper
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TibrinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tibrin", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.JABBAS_PALACE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetSetUp(boolean occupied) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        if (occupied)
            scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("xwing"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("trooper"), scn.GetLSCard("trooper2"), scn.GetLSCard("leia"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void TibrinExchangesThreeCardsInHandForOneCardInLostPileWhileYouOccupy() {
        var scn = GetSetUp(true);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Exchange");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        scn.LSChooseCard(scn.GetLSCard("trooper2"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("luke"));
        assertEquals(1, scn.GetLSHandCount());
        assertEquals(3, scn.GetLSLostPileCount());
    }

    @Test
    public void TibrinDoesNotAllowExchangeUnlessYouOccupy() {
        var scn = GetSetUp(false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Exchange"));
    }

    @Test
    public void TibrinAddsOneToDarkSideForceDrainIfTheyControl() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("card"));
        scn.PassForceDrainStartResponses();
        assertEquals(1 + 1, scn.GetForceDrainTotal());
    }
}
