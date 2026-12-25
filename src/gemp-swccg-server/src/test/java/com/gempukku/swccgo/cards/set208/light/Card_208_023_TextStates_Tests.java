package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertLocationTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Endor: Ewok Village (V) (Virtual Set 8): 208_23o, the first printing (30 November 2017 to 12 December 2022).
 */
public class Card_208_023_TextStates_Tests {
    @Test
    public void EndorEwokVillagePrintedText() {
        var card = assertLocationTextState("208_23o", "No starships or vehicles here.", "While a Skywalker here, Prophecy Of The Force may not relocate from here.",
                "Printed", "2017-11-30", "2022-12-12");
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
    }

    private static VirtualTableScenario table(String id) {
        var scn = start(Map.of("village", id, "prophecy", "208_14", "leia", "1_17", "han", "1_11"), Map.of("vader", "1_168", "st1", "1_194"));
        scn.MoveLocationToTable(scn.GetLSCard("village"));
        return scn;
    }

    private static boolean prophecyStays(String id, String companion) {
        var scn = table(id);
        scn.AttachCardsTo(scn.GetLSCard("village"), scn.GetLSCard("prophecy"));
        scn.MoveCardsToLocation(scn.GetLSCard("village"), scn.GetLSCard(companion));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        stepUntil(scn, scn::AwaitingLSControlPhaseActions);
        return scn.IsAttachedTo(scn.GetLSCard("village"), scn.GetLSCard("prophecy"));
    }

    @Test
    public void EndorEwokVillagePrintedKeepsProphecyOfTheForceForAnySkywalker() {
        assertTrue(prophecyStays("208_23o", "leia"));
        assertFalse(prophecyStays("208_23", "leia"));
        assertFalse(prophecyStays("208_23o", "han"));
    }

    @Test
    public void EndorEwokVillagePrintedDoesNotReduceDarkSideForceDrains() {
        for (String id : new String[]{"208_23o", "208_23"}) {
            var scn = table(id);
            scn.MoveCardsToLocation(scn.GetLSCard("village"), scn.GetDSCard("st1"));
            assertEquals(id, 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("village"), scn.DS), 0.001);
            assertEquals(id, id.equals("208_23o") ? 1 : 2, scn.GetLSIconsOnLocation(scn.GetLSCard("village")));
        }
    }
}
