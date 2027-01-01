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

public class Card_1_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("biggs", "1_3");
                    put("red3", "1_145");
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
    public void BiggsDarklighterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("biggs").getBlueprint();

        assertEquals("Biggs Darklighter", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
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
    public void BiggsDarklighterAddsTwoToPowerAndDrawsNoBattleDestinyPilotingAnotherStarfighter() {
        var scn = GetScenario();
        var biggs = scn.GetLSCard("biggs");
        var gold5 = scn.GetLSCard("gold5");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, gold5, tie);
        scn.BoardAsPilot(gold5, biggs);
        assertEquals(4, scn.GetPower(gold5));
        assertEquals(3, scn.GetManeuver(gold5));

        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void BiggsDarklighterAddsManeuverAndDrawsBattleDestinyPilotingRed3() {
        var scn = GetScenario();
        var biggs = scn.GetLSCard("biggs");
        var red3 = scn.GetLSCard("red3");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, red3, tie);
        scn.BoardAsPilot(red3, biggs);
        assertEquals(5, scn.GetPower(red3));
        assertEquals(5, scn.GetManeuver(red3));

        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        assertEquals(1, scn.GetLSBattleDestinyCount());
        scn.PrepareLSDestiny(4);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(4, scn.GetLSTotalDestiny());
    }
}
