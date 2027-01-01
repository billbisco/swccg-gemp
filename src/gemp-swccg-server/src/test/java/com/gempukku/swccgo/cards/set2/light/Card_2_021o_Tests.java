package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Tiree */
public class Card_2_021o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_21o");
                    put("gold2", "2_69");
                    put("xwing", "1_146");
                    put("speeder", "1_149");
                    put("yavin", "1_135");
                    put("deathstar", "7_117");
                    put("trench", "2_62");
                    put("run", "2_42");
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void TireePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tiree", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.A_NEW_HOPE);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GOLD_SQUADRON);
        }});
    }

    @Test
    public void TireePrintedAddsTwoToPowerOfStarshipHePilotsAndOneToManeuverOfGoldTwo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("xwing"), scn.GetLSCard("gold2"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("card"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("xwing")));
        assertEquals(4, scn.GetManeuver(scn.GetLSCard("xwing")));
        scn.BoardAsPilot(scn.GetLSCard("gold2"), scn.GetLSCard("card"));
        assertEquals(2 + 2, scn.GetPower(scn.GetLSCard("gold2")));
        assertEquals(4 + 1, scn.GetManeuver(scn.GetLSCard("gold2")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("speeder"));
        scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("card"));
        assertEquals(1, scn.GetPower(scn.GetLSCard("speeder")));
    }

    @Test
    public void TireePrintedAddsOneToTotalOfAttackRunOnGoldTwoInTrench() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("deathstar"));
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.AttachCardsTo(scn.GetLSCard("trench"), scn.GetLSCard("run"));
        scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetLSCard("gold2"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("card"));
        assertEquals(0, scn.game().getModifiersQuerying().getEpicEventCalculationTotal(scn.game().getGameState(), scn.GetLSCard("run"), 0), scn.epsilon);
        scn.BoardAsPilot(scn.GetLSCard("gold2"), scn.GetLSCard("card"));
        assertEquals(1, scn.game().getModifiersQuerying().getEpicEventCalculationTotal(scn.game().getGameState(), scn.GetLSCard("run"), 0), scn.epsilon);
    }
}
