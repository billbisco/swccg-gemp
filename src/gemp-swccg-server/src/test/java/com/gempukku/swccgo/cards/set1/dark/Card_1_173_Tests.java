package com.gempukku.swccgo.cards.set1.dark;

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

public class Card_1_173_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("mauler", "1_173");
                    put("black2", "1_299");
                    put("black3", "1_300");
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
    public void Ds612StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("mauler").getBlueprint();

        assertEquals("DS-61-2", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLACK_SQUADRON);
        }});
    }

    @Test
    public void Ds612AddsThreeToPowerAndDrawsNoBattleDestinyPilotingAnotherStarfighter() {
        var scn = GetScenario();
        var mauler = scn.GetDSCard("mauler");
        var black3 = scn.GetDSCard("black3");
        var xwing = scn.GetLSCard("xwing");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, black3, xwing);
        scn.BoardAsPilot(black3, mauler);
        assertEquals(4, scn.GetPower(black3));
        assertEquals(3, scn.GetManeuver(black3));

        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        assertEquals(0, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void Ds612AddsManeuverAndDrawsBattleDestinyPilotingBlack2() {
        var scn = GetScenario();
        var mauler = scn.GetDSCard("mauler");
        var black2 = scn.GetDSCard("black2");
        var xwing = scn.GetLSCard("xwing");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, black2, xwing);
        scn.BoardAsPilot(black2, mauler);
        assertEquals(4, scn.GetPower(black2));
        assertEquals(5, scn.GetManeuver(black2));

        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        assertEquals(1, scn.GetDSBattleDestinyCount());
        scn.PrepareDSDestiny(4);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(4, scn.GetDSTotalDestiny());
    }
}
