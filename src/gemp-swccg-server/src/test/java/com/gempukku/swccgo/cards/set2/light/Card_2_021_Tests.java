package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_2_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tiree", "2_21");
                    put("gold2", "2_69");
                    put("gold1", "1_141");
                    put("trench", "2_62");
                    put("attackRun", "2_42");
                    put("deathStar", "7_117");
                    put("yavin", "1_135");
                }},
                new HashMap<>(),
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
    public void TireeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tiree").getBlueprint();

        assertEquals("Tiree", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GOLD_SQUADRON);
        }});
    }

    @Test
    public void TireeAddsTwoToPowerOfAnythingPilotedAndOneToManeuverOfGoldTwoOnly() {
        var scn = GetScenario();
        var tiree = scn.GetLSCard("tiree");
        var gold2 = scn.GetLSCard("gold2");
        var gold1 = scn.GetLSCard("gold1");
        var yavin = scn.GetLSCard("yavin");

        //test1: Gold 1; test2: Gold 2
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, gold1, gold2);
        scn.BoardAsPilot(gold1, tiree);
        assertEquals(2 + 2, scn.GetPower(gold1)); //test1
        assertEquals(3, scn.GetManeuver(gold1)); //test1

        scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("gold2"));
        scn.BoardAsPilot(scn.GetLSCard("gold2"), scn.GetLSCard("tiree"));
        assertEquals(2 + 2, scn.GetPower(scn.GetLSCard("gold2"))); //test2
        assertEquals(4 + 1, scn.GetManeuver(scn.GetLSCard("gold2"))); //test2
    }

    private int AttackRunBonus(String shipName, boolean inTrench) {
        var scn = GetScenario();
        var trench = scn.GetLSCard("trench");
        var deathStar = scn.GetLSCard("deathStar");
        var attackRun = scn.GetLSCard("attackRun");
        scn.StartGame();
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(trench);
        scn.AttachCardsTo(trench, attackRun);
        scn.MoveCardsToLocation(inTrench ? trench : deathStar, scn.GetLSCard(shipName));
        scn.BoardAsPilot(scn.GetLSCard(shipName), scn.GetLSCard("tiree"));
        return (int) scn.game().getModifiersQuerying().getEpicEventCalculationTotal(scn.gameState(), attackRun, 0);
    }

    @Test
    public void TireeAddsOneToAttackRunTotalWhenPilotingGoldTwoInTrench() {
        //test1: Gold 2 in the Trench; test2: Gold 2 at the Death Star system; test3: Gold 1 in the Trench
        assertEquals(1, AttackRunBonus("gold2", true)); //test1
        assertEquals(0, AttackRunBonus("gold2", false)); //test2
        assertEquals(0, AttackRunBonus("gold1", true)); //test3
    }
}
