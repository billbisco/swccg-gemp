package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_1_029d_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leader", "1_29d");
                    put("red1", "1_144");
                    put("red3", "1_145");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("biggs", "1_3");
                    put("bay", "1_129");
                    put("other", "1_136");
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
                "anything_goes"
        );
    }

    @Test
    public void RedLeaderGlossaryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leader").getBlueprint();

        assertEquals("Red Leader", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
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
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void RedLeaderGlossaryAddsTwoToPowerOfAnythingHePilotsAndOneToManeuverOfRed1() {
        var scn = GetScenario();
        //test1: Red 1: power +2, maneuver +1
        //test2: another X-wing: power +2 only
        var leader = scn.GetLSCard("leader");
        var red1 = scn.GetLSCard("red1");
        var red3 = scn.GetLSCard("red3");
        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, red1, red3);
        scn.BoardAsPilot(red1, leader);
        assertEquals(3 + 2, scn.GetPower(red1)); //test1
        assertEquals(4 + 1, scn.GetManeuver(red1)); //test1
        scn.MoveOutOfPlay(leader);
        scn.BoardAsPilot(red3, leader);
        assertEquals(3 + 2, scn.GetPower(red3)); //test2
        assertEquals(4, scn.GetManeuver(red3)); //test2
    }

    @Test
    public void RedLeaderGlossaryDrawsOneBattleDestinyIfNotAbleToOtherwiseWhenPilotingRed1Only() {
        var scn = GetScenario();
        for (var name : new String[] {"red1", "red3"}) {
            scn = GetScenario();
            var ship = scn.GetLSCard(name);
            var system = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(system, ship, scn.GetDSCard("tie"));
            scn.BoardAsPilot(ship, scn.GetLSCard("leader"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(system);
            scn.SkipToPowerSegment();
            assertEquals(name.equals("red1") ? 1 : 0, scn.GetLSBattleDestinyCount());
        }
    }

    @Test
    public void RedLeaderGlossaryAddsOneToForfeitOfEachOtherRedSquadronPilotAtSameLocation() {
        var scn = GetScenario();
        //test1: Luke and Biggs, not Han
        //test2: not himself
        //test3: not at another location
        var leader = scn.GetLSCard("leader");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var biggs = scn.GetLSCard("biggs");
        var bay = scn.GetLSCard("bay");
        var other = scn.GetLSCard("other");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(other);
        scn.MoveCardsToLocation(bay, luke, han, biggs);
        int lukeForfeit = scn.GetForfeit(luke);
        int hanForfeit = scn.GetForfeit(han);
        int biggsForfeit = scn.GetForfeit(biggs);
        scn.MoveCardsToLocation(bay, leader);
        assertEquals(lukeForfeit + 1, scn.GetForfeit(luke)); //test1
        assertEquals(biggsForfeit + 1, scn.GetForfeit(biggs)); //test1
        assertEquals(hanForfeit, scn.GetForfeit(han)); //test1
        assertEquals(5, scn.GetForfeit(leader)); //test2
        scn.MoveCardsToLocation(other, leader);
        assertEquals(lukeForfeit, scn.GetForfeit(luke)); //test3
    }
}
