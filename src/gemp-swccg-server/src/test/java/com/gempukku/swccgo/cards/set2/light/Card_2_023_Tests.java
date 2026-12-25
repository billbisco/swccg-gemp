package com.gempukku.swccgo.cards.set2.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;

/** Wedge Antilles */
public class Card_2_023_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("red2", "2_70"); // Red 2
                    put("ywing", "1_147"); // Y-wing
                    put("slip", "2_47"); // Corellian Slip
                    put("card", "2_23"); // Wedge Antilles
                }},
                new HashMap<>() {{
                    put("isd", "1_302"); // Imperial-Class Star Destroyer
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WedgeAntillesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Wedge Antilles", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(6, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.PILOT);
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    private VirtualTableScenario GetPiloting(String ship) {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(system, scn.GetLSCard(ship), scn.GetDSCard("isd"));
        scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("card"));
        return scn;
    }

    /** Red 2 has power 3, maneuver 4; the Y-wing power 2, maneuver 3. */
    @Test
    public void WedgeAntillesAddsThreeToPowerAndForRed2AlsoTwoToManeuverAndABattleDestiny() {
        var red = GetPiloting("red2");
        assertEquals(6, red.GetPower(red.GetLSCard("red2")));
        assertEquals(6, red.GetManeuver(red.GetLSCard("red2")));
        var yellow = GetPiloting("ywing");
        assertEquals(5, yellow.GetPower(yellow.GetLSCard("ywing")));
        assertEquals(3, yellow.GetManeuver(yellow.GetLSCard("ywing")));
        for (var scn : new VirtualTableScenario[]{red, yellow}) {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(scn.GetLSStartingLocation());
            scn.PassAllResponses();
        }
        assertEquals(1, red.GetLSBattleDestinyCount());
        assertEquals(0, yellow.GetLSBattleDestinyCount());
    }

    @Test
    public void WedgeAntillesTakesCorellianSlipIntoHandForOneForce() {
        var scn = GetPiloting("red2");
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("slip"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("slip"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }
}
