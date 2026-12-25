package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.Icon;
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

/** Endor */
public class Card_8_068_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rp", "7_123"); // Rendezvous Point
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                    put("sullust", "9_60"); // Sullust
                    put("forest", "8_74"); // Endor: Great Forest
                    put("kessel", "1_126"); // Kessel
                    put("card", "8_68"); // Endor
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("boba", "5_91"); // Boba Fett
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EndorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Endor", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.ENDOR);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void EndorReducesForceDrains() {
        var scn = GetScenario();
        scn.StartGame();
        var endor = scn.GetLSCard("card");
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        var querying = scn.game().getModifiersQuerying();
        assertEquals(1, querying.getForceDrainAmount(scn.gameState(), endor, scn.LS), VirtualTableScenario.epsilon);
        assertEquals(1, querying.getForceDrainAmount(scn.gameState(), endor, scn.DS), VirtualTableScenario.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetDSCard("boba"));
        assertEquals(1, querying.getForceDrainAmount(scn.gameState(), endor, scn.DS), VirtualTableScenario.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetDSCard("trooper"));
        assertEquals(2, querying.getForceDrainAmount(scn.gameState(), endor, scn.DS), VirtualTableScenario.epsilon);
    }

    private int GetMoveCost(String from) {
        var scn = GetScenario();
        scn.StartGame();
        var ship = scn.GetLSCard("xwing");
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard(from));
        scn.MoveCardsToLocation(scn.GetLSCard(from), ship);
        scn.BoardAsPilot(ship, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(ship, scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("card"), ship);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void EndorMovingYourStarshipHereFromSullustIsFree() {
        assertEquals(0, GetMoveCost("sullust"));
    }
}
