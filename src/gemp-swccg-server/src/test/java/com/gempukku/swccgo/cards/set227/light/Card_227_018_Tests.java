package com.gempukku.swccgo.cards.set227.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_227_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hauler", "227_18");
                    put("beckett", "213_42");
                    put("rio", "213_41");
                    put("yavin", "1_135");
                    put("biggs", "1_3");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("vader", "1_168");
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
    public void BeckettsStolenATHaulerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hauler").getBlueprint();

        assertEquals("Beckett's Stolen AT-Hauler", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_27);
            add(Icon.STARSHIP);
            add(Icon.SCOMP_LINK);
            add(Icon.INDEPENDENT);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.Y_45_ARMORED_TRANSPORT);
        }});
    }

    @Test
    public void BeckettsStolenATHaulerPowerPlusThreeWhileBeckettOnTableOrOutOfPlay() {
        var scn = GetScenario();
        var hauler = scn.GetLSCard("hauler");
        var beckett = scn.GetLSCard("beckett");
        var yavin = scn.GetLSCard("yavin");
        var lsSite = scn.GetLSStartingLocation();

        //test1: neither; test2: on table; test3: out of play
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, hauler);
        assertEquals(4, scn.GetPower(hauler)); //test1
        assertEquals(2, scn.GetLSAbilityAtLocation(yavin));
        scn.MoveCardsToLocation(lsSite, beckett);
        assertEquals(7, scn.GetPower(hauler)); //test2
        scn.MoveOutOfPlay(beckett);
        assertEquals(7, scn.GetPower(hauler)); //test3
    }

    @Test
    public void BeckettsStolenATHaulerPlayersMayNotDrawMoreThanTwoBattleDestinyHereOrOneIfPilotedByRio() {
        var scn = GetScenario();
        var hauler = scn.GetLSCard("hauler");
        var rio = scn.GetLSCard("rio");
        var yavin = scn.GetLSCard("yavin");
        var destroyer = scn.GetDSCard("destroyer");

        //test1: limit of two; test2: limit of one with Rio
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, hauler, destroyer);
        scn.DSStartBattleAndSkipToWeaponsSegment(yavin);
        assertEquals(2, scn.GetLSBattleDestinyLimit()); //test1
        assertEquals(2, scn.GetDSBattleDestinyLimit()); //test1
        scn.BoardAsPilot(hauler, rio);
        assertEquals(1, scn.GetLSBattleDestinyLimit()); //test2
        assertEquals(1, scn.GetDSBattleDestinyLimit()); //test2
    }
}
