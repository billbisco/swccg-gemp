package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_9_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blount", "9_21");
                    put("tala", "9_85");
                    put("ywing", "1_147");
                    put("falcon", "1_143");
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("yularen", "1_166");
                    put("raseven", "1_163");
                    put("vandolay", "4_99");
                    put("vesden", "8_110");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                DS_START,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void LieutenantBlountStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("blount").getBlueprint();

        assertEquals("Lieutenant Blount", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
            add(Keyword.SCOUT);
        }});
    }

    private static final StartingSetup DS_START = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("operations", "7_299");
                put("city", "7_277");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private int battleDestinyPiloting(VirtualTableScenario scn, String ship) {
        var blount = scn.GetLSCard("blount");
        var kessel = scn.GetLSCard("kessel");
        var tie = scn.GetDSCard("tie");
        var starfighter = scn.GetLSCard(ship);

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, starfighter, tie);
        scn.BoardAsPilot(starfighter, blount);
        assertEquals(starfighter.getBlueprint().getPower() + 2, scn.GetPower(starfighter), scn.epsilon);
        scn.StartBattleAndSkipToWeaponsSegment(kessel);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void LieutenantBlountAddsTwoToPowerAndDrawsBattleDestinyOnlyWhenPilotingTala2() {
        var scn = GetScenario();
        assertEquals(1, battleDestinyPiloting(scn, "tala"));
        assertEquals(0, battleDestinyPiloting(GetScenario(), "falcon"));
    }

    @Test
    public void LieutenantBlountFlipsEmpiresSinisterAgentsBackAndKeepsISBOperationsFromBeingFlippedWhileHeOccupiesCoruscantLocation() {
        var scn = GetScenario();
        var blount = scn.GetLSCard("blount");
        var operations = scn.GetDSCard("operations");
        var city = scn.GetDSCard("city");
        var yularen = scn.GetDSCard("yularen");
        var raseven = scn.GetDSCard("raseven");
        var vandolay = scn.GetDSCard("vandolay");
        var vesden = scn.GetDSCard("vesden");
        var walkway = scn.GetLSStartingLocation();

        //test1: four ISB agents flip ISB Operations
        scn.StartGame();
        scn.MoveCardsToLocation(walkway, blount, yularen, raseven, vandolay, vesden);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(operations.isFlipped()); //test1

        //test2: Blount occupies Coruscant: Imperial City
        scn.MoveCardsToLocation(city, blount);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(operations.isFlipped()); //test2

        //test3: he leaves it
        scn.MoveCardsToLocation(walkway, blount);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(operations.isFlipped()); //test3
    }
}
