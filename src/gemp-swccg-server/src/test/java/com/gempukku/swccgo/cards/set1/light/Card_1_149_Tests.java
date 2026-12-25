package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Luke's X-34 Landspeeder */
public class Card_1_149_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("han", "1_11"); // Han Solo
                    put("trooper", "1_28"); // Rebel Trooper
                    put("card", "1_149"); // Luke's X-34 Landspeeder
                }},
                new HashMap<>() {{
                    put("eisley", "1_295"); // Tatooine: Mos Eisley
                    put("storm", "1_194"); // Stormtrooper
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
    public void LukesX34LandspeederStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Luke's X-34 Landspeeder", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(CardSubtype.TRANSPORT, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getLandspeed(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LANDSPEEDER);
        }});
    }
    @Test
    public void LukesX34LandspeederHoldsOneDriverAndTwoPassengers() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetLSCard("han"), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(15);
        scn.SkipToPhase(Phase.DEPLOY);
        for (var passenger : new PhysicalCardImpl[]{scn.GetLSCard("leia"), scn.GetLSCard("han")}) {
            scn.LSDeployCard(passenger);
            scn.LSChooseCard(scn.GetLSCard("card"));
            scn.LSChoose("Passenger");
            scn.PassAllResponses();
            assertTrue(scn.IsAboardAsPassenger(scn.GetLSCard("card"), passenger));
            scn.DSPass();
        }
        scn.LSDeployCard(scn.GetLSCard("luke"));
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("luke")));
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("trooper"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("card")));
    }
    private int CostToMove(String driver) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard(driver));
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(scn.GetLSCard("card"), scn.GetDSCard("eisley"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("eisley"), scn.GetLSCard("card"));
        return force - scn.GetLSForcePileCount();
    }
    @Test
    public void LukesX34LandspeederMovesFreeOnlyIfLukeAboard() {
        assertEquals(0, CostToMove("luke"));
        assertEquals(1, CostToMove("leia"));
    }

    @Test
    public void LukesX34LandspeederMovesAsReact() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetLSCard("trooper"), scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSCard("eisley"), "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSUseCardAction(scn.GetLSCard("card"), "react");
        scn.LSChooseCard(scn.GetDSCard("eisley"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("eisley"), scn.GetLSCard("card"));
    }
}
