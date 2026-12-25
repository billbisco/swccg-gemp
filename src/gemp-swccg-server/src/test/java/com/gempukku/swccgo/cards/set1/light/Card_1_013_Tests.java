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

public class Card_1_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jek", "1_13");
                    put("red6", "2_72");
                    put("gold5", "1_142");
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
    public void JekPorkinsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("jek").getBlueprint();

        assertEquals("Jek Porkins", card.getTitle());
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
            add(Keyword.RED_SQUADRON);
        }});
    }

    @Test
    public void JekPorkinsAddsTwoToPowerAndDrawsNoBattleDestinyPilotingAnotherStarfighter() {
        var scn = GetScenario();
        var jek = scn.GetLSCard("jek");
        var gold5 = scn.GetLSCard("gold5");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, gold5, tie);
        scn.BoardAsPilot(gold5, jek);
        assertEquals(4, scn.GetPower(gold5));
        assertEquals(3, scn.GetManeuver(gold5));

        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void JekPorkinsAddsManeuverAndDrawsBattleDestinyPilotingRed6() {
        var scn = GetScenario();
        var jek = scn.GetLSCard("jek");
        var red6 = scn.GetLSCard("red6");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, red6, tie);
        scn.BoardAsPilot(red6, jek);
        assertEquals(5, scn.GetPower(red6));
        assertEquals(5, scn.GetManeuver(red6));

        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        assertEquals(1, scn.GetLSBattleDestinyCount());
        scn.PrepareLSDestiny(4);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(4, scn.GetLSTotalDestiny());
    }
}
