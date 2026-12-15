package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.common.JediTestStatus;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Jedi Test #5 (It Is The Future You See), played through its own text, with Mind What You Have Learned on table.
 * <p>
 * The test is on Dagobah: Yoda's Hut targeting Luke Skywalker (present there), as if just deployed. At the start of
 * Light's control phase Light attempts it ("Attempt Jedi Test #5"), Luke is turned upside down, and at the end of
 * Light's next turn the test completes. Mind What You Have Learned then flips ("Flip this card when Luke completes
 * Jedi Test #5").
 */
final class JediTestFive {
    private JediTestFive() {
    }

    static VirtualTableScenario scenario() {
        return ObjectiveTable.scenario(
                new HashMap<>() {{
                    put("hut", "4_89"); // Dagobah: Yoda's Hut
                    put("luke", "1_19"); // Luke Skywalker
                    put("test5", "4_78"); // It Is The Future You See (Jedi Test #5)
                }},
                new HashMap<>(),
                "7_138", // Mind What You Have Learned / Save You It Can
                null);
    }

    /** Mind What You Have Learned on table; Jedi Test #5 on Yoda's Hut targeting Luke, who is there. */
    static void setUp(VirtualTableScenario scn) {
        ObjectiveTable.placeObjective(scn, scn.GetLSCard("objective"));
        var hut = scn.GetLSCard("hut");
        var luke = scn.GetLSCard("luke");
        var test5 = scn.GetLSCard("test5");
        scn.MoveLocationToTable(hut);
        scn.MoveCardsToLocation(hut, luke);
        scn.AttachCardsTo(hut, test5);
        test5.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, luke, Filters.sameCardId(luke));
    }

    /** Light attempts the test at the start of its first control phase. */
    static void attempt(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSExpectDecision("Start of Control phase - Optional responses");
        scn.LSChooseAction("Attempt Jedi Test #5");
        scn.PassAllResponses();
        assertEquals(JediTestStatus.ATTEMPTING, scn.GetLSCard("test5").getJediTestStatus());
    }

    /** Plays on to the end of Light's next turn: the test completes and Mind What You Have Learned flips. */
    static void completeAtEndOfNextTurn(VirtualTableScenario scn) {
        reachNextTurnsDrawPhase(scn);
        // Both players pass the draw phase; Light's turn ends.
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.LSExpectDecision("just completed - Required responses");
        scn.LSChooseAction("Flip");
        scn.PassAllResponses();
        assertEquals(JediTestStatus.COMPLETED, scn.GetLSCard("test5").getJediTestStatus());
    }

    /** Plays on to the draw phase of Light's next turn: one step (the end of that turn) short of completing. */
    static void reachNextTurnsDrawPhase(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSExpectDecision("Choose Draw action or Pass");
        assertEquals(JediTestStatus.ATTEMPTING, scn.GetLSCard("test5").getJediTestStatus());
    }
}
