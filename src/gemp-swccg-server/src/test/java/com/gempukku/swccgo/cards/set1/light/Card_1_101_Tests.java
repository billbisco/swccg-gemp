package com.gempukku.swccgo.cards.set1.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** On The Edge */
public class Card_1_101_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_101"); // On The Edge
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OnTheEdgeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("On The Edge", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side targets Luke, chooses 3 and draws the given destiny, with six cards in the Lost Pile. */
    private void ChooseThreeAndDraw(VirtualTableScenario scn, int destiny) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSFiller(10));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(6));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSFiller(10)));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.LSDecided(3);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void OnTheEdgeRetrievesChosenNumberWhenDestinyIsGreater() {
        var scn = GetScenario();
        scn.StartGame();
        ChooseThreeAndDraw(scn, 4);
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(6 + 1 - 3, scn.GetLSLostPileCount());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
    }

    @Test
    public void OnTheEdgeMayDeclineRetrievalAndKeepRebel() {
        var scn = GetScenario();
        scn.StartGame();
        ChooseThreeAndDraw(scn, 4);
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertEquals(6 + 1, scn.GetLSLostPileCount());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
    }

    @Test
    public void OnTheEdgeLosesRebelWhenDestinyEqualsChosenNumber() {
        var scn = GetScenario();
        scn.StartGame();
        ChooseThreeAndDraw(scn, 3);
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("luke")));
        assertEquals(6 + 1 + 1, scn.GetLSLostPileCount());
    }
}
