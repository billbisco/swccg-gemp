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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_084_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("attack", "7_84");
                    put("xwing", "1_146");
                    put("ywing", "1_147");
                    put("redLeader", "103_2");
                    put("falcon", "109_2");
                    put("ackbar", "9_6");
                    put("trooperL", "1_28");
                }},
                new HashMap<>() {{
                    put("executor", "4_167");
                    put("tatooine", "1_289");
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
    public void BalancedAttackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("attack").getBlueprint();

        assertEquals("Balanced Attack", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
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
    public void BalancedAttackAddsOneToAttritionForEachDifferentClassOfSnubFighter() {
        var scn = GetScenario();
        var attack = scn.GetLSCard("attack");
        var xwing = scn.GetLSCard("xwing");
        var ywing = scn.GetLSCard("ywing");
        var redLeader = scn.GetLSCard("redLeader");
        var executor = scn.GetDSCard("executor");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        //test1: X-wing twice and Y-wing once are two classes; destiny 5 + 2
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, executor, xwing, redLeader, ywing);
        scn.MoveCardsToLSHand(attack);
        scn.LSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.PrepareLSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);
        scn.DSPass();
        scn.LSPlayCard(attack, "attrition");
        scn.PassAllResponses();
        assertEquals(7, scn.GetUnpaidDSAttrition()); //test1
    }

    @Test
    public void BalancedAttackAddsTwoMoreWithFalconPresent() {
        var scn = GetScenario();
        var attack = scn.GetLSCard("attack");
        var ywing = scn.GetLSCard("ywing");
        var redLeader = scn.GetLSCard("redLeader");
        var falcon = scn.GetLSCard("falcon");
        var executor = scn.GetDSCard("executor");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, executor, falcon, redLeader, ywing);
        scn.MoveCardsToLSHand(attack);
        scn.LSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.PrepareLSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);
        scn.DSPass();
        scn.LSPlayCard(attack, "attrition");
        scn.PassAllResponses();
        assertEquals(9, scn.GetUnpaidDSAttrition());
    }

    @Test
    public void BalancedAttackMayNotAddToAttritionWithOnlyOneClassOfSnubFighter() {
        var scn = GetScenario();
        var attack = scn.GetLSCard("attack");
        var xwing = scn.GetLSCard("xwing");
        var redLeader = scn.GetLSCard("redLeader");
        var falcon = scn.GetLSCard("falcon");
        var executor = scn.GetDSCard("executor");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, executor, falcon, xwing, redLeader);
        scn.MoveCardsToLSHand(attack);
        scn.LSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.PrepareLSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);
        scn.DSPass();
        scn.LSExpectDecision("INITIAL_ATTRITION_CALCULATED");
        assertFalse(scn.LSCardPlayAvailable(attack));
    }

    @Test
    public void BalancedAttackTakesAdmiralIntoHandFromReserveDeck() {
        var scn = GetScenario();
        var attack = scn.GetLSCard("attack");
        var ackbar = scn.GetLSCard("ackbar");
        var trooperL = scn.GetLSCard("trooperL");

        scn.StartGame();
        scn.MoveCardsToLSHand(attack);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(ackbar, trooperL);
        scn.LSPlayCard(attack, "Take card");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(ackbar);
        scn.PassAllResponses();
        assertInHand(ackbar);
        assertTrue(scn.GetLSUsedPile().contains(attack));
    }
}
