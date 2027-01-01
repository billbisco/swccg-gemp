package com.gempukku.swccgo.cards.set207.light;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_207_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kian", "207_6");
                    put("red6", "2_72");
                    put("falcon", "206_8");
                    put("corvette", "1_140");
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
    public void KinKianStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("kian").getBlueprint();

        assertEquals("Kin Kian", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_7, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_7);
            add(Icon.REBEL);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROGUE_SQUADRON);
            add(Keyword.GUNNER);
            add(Keyword.GRAY_SQUADRON);
        }});
    }

    private VirtualTableScenario Battle(String name) {
        var scn = GetScenario();
        var kian = scn.GetLSCard("kian");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetLSCard(name), tie);
        scn.BoardAsPilot(scn.GetLSCard(name), kian);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        return scn;
    }

    @Test
    public void KinKianAddsTwoToPowerAndDrawsBattleDestinyPilotingSnubFighter() {
        var scn = Battle("red6");
        assertEquals(5, scn.GetPower(scn.GetLSCard("red6")));
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void KinKianDrawsNoBattleDestinyPilotingAnotherStarship() {
        var scn = Battle("falcon");
        assertEquals(5, scn.GetPower(scn.GetLSCard("falcon")));
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void KinKianIsMatchingPilotForAnySnubFighter() {
        var scn = GetScenario();
        var kian = scn.GetLSCard("kian");
        var red6 = scn.GetLSCard("red6");
        var corvette = scn.GetLSCard("corvette");
        scn.StartGame();
        assertTrue(scn.IsMatchingPilot(red6, kian));
        assertFalse(scn.IsMatchingPilot(corvette, kian));
    }
}
