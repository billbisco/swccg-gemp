package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

public class Card_1_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pops", "1_23");
                    put("gold5", "1_142");
                    put("red6", "2_72");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void PopsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("pops").getBlueprint();

        assertEquals("Pops", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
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
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GOLD_SQUADRON);
        }});
    }

    @Test
    public void PopsAddsTwoToPowerAndDrawsNoBattleDestinyPilotingAnotherStarfighter() {
        var scn = GetScenario();
        var pops = scn.GetLSCard("pops");
        var red6 = scn.GetLSCard("red6");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, red6, tie);
        scn.BoardAsPilot(red6, pops);
        assertEquals(5, scn.GetPower(red6));
        assertEquals(4, scn.GetManeuver(red6));

        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void PopsAddsManeuverAndDrawsBattleDestinyPilotingGold5() {
        var scn = GetScenario();
        var pops = scn.GetLSCard("pops");
        var gold5 = scn.GetLSCard("gold5");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, gold5, tie);
        scn.BoardAsPilot(gold5, pops);
        assertEquals(4, scn.GetPower(gold5));
        assertEquals(4, scn.GetManeuver(gold5));

        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        assertEquals(1, scn.GetLSBattleDestinyCount());
        scn.PrepareLSDestiny(4);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(4, scn.GetLSTotalDestiny());
    }

    @Test
    public void PopsDrawsOnlyOneBattleDestinyWhenAlreadyAbleToOtherwise() {
        var scn = GetScenario();
        var pops = scn.GetLSCard("pops");
        var gold5 = scn.GetLSCard("gold5");
        var obi = scn.GetLSCard("obi");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, gold5, tie);
        scn.BoardAsPilot(gold5, pops);
        scn.BoardAsPassenger(gold5, obi);

        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }
}
