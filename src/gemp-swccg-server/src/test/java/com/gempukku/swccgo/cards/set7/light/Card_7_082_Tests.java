package com.gempukku.swccgo.cards.set7.light;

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
import static org.junit.Assert.assertTrue;

public class Card_7_082_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wings", "7_82");
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("xwing3", "1_146");
                    put("ywing", "1_147");
                    put("redLeader", "103_2");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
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
    public void AllWingsReportInStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wings").getBlueprint();

        assertEquals("All Wings Report In", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AllWingsReportInRetrievesForceForCopiesOnTableWhenDestinyIsLess() {
        var scn = GetScenario();
        var wings = scn.GetLSCard("wings");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var xwing3 = scn.GetLSCard("xwing3");
        var ywing = scn.GetLSCard("ywing");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        //test1: destiny 2 is less than 3
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, xwing, xwing2, xwing3, ywing);
        scn.MoveCardsToLSHand(wings);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(scn.GetTopOfLSReserveDeck());
        scn.MoveCardsToTopOfLSLostPile(scn.GetTopOfLSReserveDeck());
        scn.MoveCardsToTopOfLSLostPile(scn.GetTopOfLSReserveDeck());
        scn.MoveCardsToTopOfLSLostPile(scn.GetTopOfLSReserveDeck());
        scn.PrepareLSDestiny(2);
        scn.LSPlayCard(wings, "Target");
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount()); //test1
    }

    @Test
    public void AllWingsReportInRetrievesNothingWhenDestinyEqualsNumberOfCopies() {
        var scn = GetScenario();
        var wings = scn.GetLSCard("wings");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var ywing = scn.GetLSCard("ywing");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, xwing, xwing2, ywing);
        scn.MoveCardsToLSHand(wings);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(scn.GetTopOfLSReserveDeck());
        scn.PrepareLSDestiny(2);
        scn.LSPlayCard(wings, "Target");
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void AllWingsReportInTakesNonUniqueStarfighterIntoHand() {
        var scn = GetScenario();
        var wings = scn.GetLSCard("wings");
        var ywing = scn.GetLSCard("ywing");
        var redLeader = scn.GetLSCard("redLeader");

        scn.StartGame();
        scn.MoveCardsToLSHand(wings);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(ywing, redLeader);
        scn.LSPlayCard(wings, "Take card");
        scn.PassAllResponses();
        assertEquals("false", scn.LSGetADParam("selectable")[scn.LSGetBPChoices().indexOf("103_2")]);
        scn.LSChooseCard(ywing);
        scn.PassAllResponses();
        assertInHand(ywing);
        assertTrue(scn.GetLSUsedPile().contains(wings));
    }
}
