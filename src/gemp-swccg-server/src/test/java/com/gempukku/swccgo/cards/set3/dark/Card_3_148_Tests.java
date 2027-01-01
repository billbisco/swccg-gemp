package com.gempukku.swccgo.cards.set3.dark;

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

/** Hoth: Ice Plains (5th Marker) */
public class Card_3_148_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("generators", "3_61"); // Hoth: Main Power Generators (1st Marker)
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("mountains", "104_4"); // Hoth: Mountains (6th Marker)
                    put("trooper", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
                    put("card", "3_148"); // Hoth: Ice Plains (5th Marker)
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HothIcePlains5thMarkerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Hoth: Ice Plains (5th Marker)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.HOTH);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MARKER_5);
        }});
    }

    private VirtualTableScenario GetHoth() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("mountains"));
        return scn;
    }

    @Test
    public void HothIcePlains5thMarkerDarkSideMovesFreeToMountainsAndBack() {
        for (boolean fromHere : new boolean[]{true, false}) {
            var scn = GetHoth();
            var from = scn.GetDSCard(fromHere ? "card" : "mountains");
            var to = scn.GetDSCard(fromHere ? "mountains" : "card");
            scn.MoveCardsToLocation(from, scn.GetDSCard("trooper"));
            scn.SkipToPhase(Phase.CONTROL);
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Mountains"));
            scn.SkipToPhase(Phase.MOVE);
            int force = scn.GetDSForcePileCount();
            scn.DSUseCardAction(scn.GetDSCard("card"), fromHere ? "Move from here to Mountains" : "Move from Mountains to here");
            scn.DSChooseCard(from);
            scn.DSChooseCard(to);
            scn.DSChooseCard(scn.GetDSCard("trooper"));
            scn.PassAllResponses();
            assertAtLocation(to, scn.GetDSCard("trooper"));
            assertEquals(force, scn.GetDSForcePileCount());
        }
    }

    @Test
    public void HothIcePlains5thMarkerLightForceDrainIsReducedWithMainPowerGeneratorsOnTable() {
        var scn = GetHoth();
        var site = scn.GetDSCard("card");
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        var querying = scn.game().getModifiersQuerying();
        assertEquals(2, querying.getForceDrainAmount(scn.gameState(), site, scn.LS), VirtualTableScenario.epsilon);
        scn.MoveLocationToTable(scn.GetLSCard("generators"));
        assertEquals(1, querying.getForceDrainAmount(scn.gameState(), site, scn.LS), VirtualTableScenario.epsilon);
    }
}
