package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Kal'Falnl C'ndros (as printed) */
public class Card_1_015o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("cruiser", "9_74"); // Home One
                    put("ywing", "1_147"); // Y-wing
                    put("hopper", "102_4"); // Luke's T-16 Skyhopper
                    put("tibrin", "6_87"); // Tibrin
                    put("card", "1_15o"); // Kal'Falnl C'ndros
                }},
                new HashMap<>() {{
                    put("djas", "1_171"); // Djas Puhr
                }},
                20, 20,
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
    public void KalFalnlCndrosStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Kal'Falnl C'ndros", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(0, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(Species.QUORSAV, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }
    private VirtualTableScenario BattleDestinies(int own, int opponents) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("obi"), scn.GetDSCard("djas"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(own);
        scn.PrepareDSDestiny(opponents);
        scn.SkipToEndOfPowerSegment(true);
        scn.PassAllResponses();
        return scn;
    }
    @Test
    public void KalFalnlCndrosReducesOpponentsLowerBattleDestinyToZero() {
        var scn = BattleDestinies(5, 4);
        assertEquals(0, scn.GetUnpaidLSAttrition());
        assertEquals(5, scn.GetUnpaidDSAttrition());
    }
    @Test
    public void KalFalnlCndrosDoesNotReduceEqualBattleDestiny() {
        assertEquals(4, BattleDestinies(4, 4).GetUnpaidLSAttrition());
    }

    @Test
    public void KalFalnlCndrosHasLandspeedThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(3, scn.GetLandspeed(scn.GetLSCard("card")));
    }

    @Test
    public void KalFalnlCndrosAddsTwoToPowerOfCapitalStarshipShePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("cruiser"));
        int power = scn.GetPower(scn.GetLSCard("cruiser"));
        scn.BoardAsPilot(scn.GetLSCard("cruiser"), scn.GetLSCard("card"));
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("cruiser")));
    }

    @Test
    public void KalFalnlCndrosMayNotBoardStarfightersOrEnclosedVehicles() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("cruiser"), scn.GetLSCard("ywing"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("hopper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("cruiser"), scn.GetDSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("ywing")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("hopper")));
    }
}
