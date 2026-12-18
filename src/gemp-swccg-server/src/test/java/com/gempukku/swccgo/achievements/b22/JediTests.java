package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.common.JediTestStatus;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

/**
 * Jedi Tests #1 to #4 (Dagobah), attempted and completed through their own text.
 * <p>
 * The Dagobah system and five Dagobah sites are on table (Bog Clearing, Jungle, Swamp, Training Area, Yoda's Hut).
 * Each test is on its site as if just deployed, targeting Yoda (ability 7) as mentor and an apprentice, both present
 * there; for #2 to #4 the apprentice is taken to have completed the earlier tests. Each test draws one training
 * destiny, and each test's text lets Light "Add 1 to destiny for each Dagobah site": + 5. Yoda: "When the mentor, 1 to
 * training destiny I add." The test is completed when destiny + bonuses + the apprentice's ability beats its number:
 * <ul>
 *   <li>#1 Great Warrior (any Dagobah site, start of control phase): &gt; 12</li>
 *   <li>#2 A Jedi's Strength (an unoccupied Dagobah site, start of control phase): &gt; 13</li>
 *   <li>#3 Domain Of Evil (Jungle or Cave, end of turn, no battles, drains or tests that turn): &gt; 14</li>
 *   <li>#4 Size Matters Not (Swamp or Bog Clearing, start of control phase): &gt; 15</li>
 * </ul>
 * Apprentices: Luke Skywalker (ability 4) and Han Solo (ability 3, Light's non-Luke, non-Leia character).
 */
final class JediTests {
    static final List<String> SITES = List.of("bog", "jungle", "swamp", "training", "hut");

    private JediTests() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dagobah", "4_84"); // Dagobah (system)
                    put("bog", "4_85"); // Dagobah: Bog Clearing
                    put("jungle", "4_86"); // Dagobah: Jungle
                    put("swamp", "4_87"); // Dagobah: Swamp
                    put("training", "4_88"); // Dagobah: Training Area
                    put("hut", "4_89"); // Dagobah: Yoda's Hut
                    put("yoda", "4_2"); // Yoda (ability 7)
                    put("luke", "1_19"); // Luke Skywalker (ability 4)
                    put("han", "1_11"); // Han Solo (ability 3)
                    put("test1", "4_77"); // Great Warrior (Jedi Test #1)
                    put("test2", "4_75"); // A Jedi's Strength (Jedi Test #2)
                    put("test3", "4_76"); // Domain Of Evil (Jedi Test #3)
                    put("test4", "4_79"); // Size Matters Not (Jedi Test #4)
                }},
                new HashMap<>(),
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

    /** Dagobah and its five sites on table; Yoda and {@code apprentice} at {@code site}; {@code test} there targeting them. */
    static void setUp(VirtualTableScenario scn, String test, String site, String apprentice) {
        scn.MoveLocationToTable(scn.GetLSCard("dagobah"));
        for (String name : SITES)
            scn.MoveLocationToTable(scn.GetLSCard(name));
        var location = scn.GetLSCard(site);
        var yoda = scn.GetLSCard("yoda");
        var student = scn.GetLSCard(apprentice);
        scn.MoveCardsToLocation(location, yoda, student);
        var jediTest = scn.GetLSCard(test);
        scn.AttachCardsTo(location, jediTest);
        jediTest.setTargetedCard(TargetId.JEDI_TEST_MENTOR, null, yoda, Filters.sameCardId(yoda));
        jediTest.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, student, Filters.sameCardId(student));
    }

    /** Light reaches the start of its control phase with {@code destiny} on top of its Reserve Deck. */
    static void reachControlPhase(VirtualTableScenario scn, int destiny) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.LSExpectDecision("Start of Control phase - Optional responses");
    }

    /** Light attempts test {@code number}, adds 1 for each of the five Dagobah sites and lets the test resolve. */
    static void attempt(VirtualTableScenario scn, int number) {
        scn.LSChooseAction("Attempt Jedi Test #" + number);
        // Both pass the cost and about-to-draw windows; Dark passes the just-drawn window first.
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSExpectDecision("for training destiny");
        scn.LSChooseAction("Add 1 to destiny for each Dagobah site");
        scn.PassAllResponses();
    }

    /** Jedi Test #3 is attempted at the end of Light's turn: Light passes its draw phase to get there. */
    static void reachEndOfTurn(VirtualTableScenario scn, int destiny) {
        scn.SkipToLSTurn(Phase.DRAW);
        scn.PrepareLSDestiny(destiny);
        scn.PassDrawActions();
        scn.LSExpectDecision("End of turn - Optional responses");
    }

    static void assertCompleted(VirtualTableScenario scn, String test) {
        assertEquals(JediTestStatus.COMPLETED, scn.GetLSCard(test).getJediTestStatus());
    }

    static void assertNotCompleted(VirtualTableScenario scn, String test) {
        assertNotEquals(JediTestStatus.COMPLETED, scn.GetLSCard(test).getJediTestStatus());
    }
}
