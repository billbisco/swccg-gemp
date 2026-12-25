package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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
import static org.junit.Assert.assertTrue;

/** He's The Best Smuggler Around */
public class Card_213_051_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "213_51");
                    put("run", "1_52");
                    put("elthree", "213_38");
                    put("lando", "5_5");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("kessel", "1_126");
                    put("newrun", "213_46");
                    put("coaxium", "1_28");
                }},
                new HashMap<>() {{
                    put("gesture", "223_7");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HesTheBestSmugglerAroundStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("He's The Best Smuggler Around", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void HesTheBestSmugglerAroundUsedTakesKesselRunL337OrLandoIntoHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetLSCard("run"), scn.GetLSCard("elthree"), scn.GetLSCard("lando"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("run"), scn.GetLSCard("elthree"), scn.GetLSCard("lando"), scn.GetLSCard("luke"));
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(4, scn.LSGetSelectableCount()); //both versions of Kessel Run
        scn.LSChooseCard(scn.GetLSCard("elthree"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("elthree"));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("card")));
    }

    @Test
    public void HesTheBestSmugglerAroundLostPlacesCardStackedOnSetDUselessGestureInYourLostPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("gesture"));
        scn.StackCardsOn(scn.GetDSCard("gesture"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("card"), "Useless Gesture");
        scn.PassAllResponses();
        if (scn.LSDecisionAvailable("Choose"))
            scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("luke")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("card")));
    }

    @Test
    public void HesTheBestSmugglerAroundUsedRetrievesOneForceWhenCoaxiumCardMovedToUsedPile() {
        //Han, a smuggler, moves a 'coaxium' card from Kessel Run to the Used Pile in the move phase
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.AttachCardsTo(scn.GetLSCard("kessel"), scn.GetLSCard("newrun"));
        scn.StackCardsOn(scn.GetLSCard("newrun"), scn.GetLSCard("coaxium"));
        scn.GetLSCard("coaxium").setCoaxiumCard(true);
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.MOVE);
        for (int i = 0; i < 10 && !(scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSCardPlayAvailable(scn.GetLSCard("card"), "retrieve")); i++) {
            if (scn.LSDecisionAvailable("Choose card to"))
                scn.LSChooseCard(scn.GetLSCard("coaxium"));
            else if (scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSDecisionAvailable("Required"))
                scn.LSDecided("0");
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSPlayCard(scn.GetLSCard("card"), "retrieve");
        scn.PassAllResponses();
        assertFalse(scn.GetLSLostPile().contains(scn.GetLSCard("luke")));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("coaxium")));
    }
}
