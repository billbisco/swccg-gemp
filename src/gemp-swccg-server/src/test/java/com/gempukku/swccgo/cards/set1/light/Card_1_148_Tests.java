package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Lift Tube */
public class Card_1_148_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_148"); // Lift Tube
                    put("plaza", "5_84"); // Cloud City: Upper Plaza Corridor
                    put("casino", "7_111"); // Cloud City: Casino
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LiftTubeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Lift Tube", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(1, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getLandspeed(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.TRANSPORT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
        assertEquals(4, card.getPassengerCapacity());
        assertEquals(0, card.getPilotCapacity());
    }

    @Test
    public void LiftTubeDeploysOnlyAtInteriorMobileSites() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("casino"));
        scn.MoveLocationToTable(scn.GetLSCard("plaza"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("plaza"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(2);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSStartingLocation(), scn.GetLSCard("plaza")));
        assertEquals(2, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
    }

    @Test
    public void LiftTubeMovesWithoutPresenceAboardToInteriorMobileSitesOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("casino"));
        scn.MoveLocationToTable(scn.GetLSCard("plaza"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureLSForcePile(3);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Move");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("plaza")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("casino")));
        scn.LSChooseCard(scn.GetLSCard("plaza"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("plaza"), scn.GetLSCard("card"));
    }

    private VirtualTableScenario GetReactSetup() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("plaza"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("plaza"), scn.GetLSStartingLocation()));
        scn.MoveCardsToLocation(scn.GetLSCard("plaza"), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        return scn;
    }

    @Test
    public void LiftTubeMovesAsReactToBattle() {
        var scn = GetReactSetup();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        scn.LSUseCardAction(scn.GetLSCard("card"), "react");
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
    }

    @Test
    public void LiftTubeMovesAsReactToForceDrain() {
        var scn = GetReactSetup();
        scn.DSForceDrainAt(scn.GetLSStartingLocation());
        scn.LSUseCardAction(scn.GetLSCard("card"), "react");
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
    }
}
