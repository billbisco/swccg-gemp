package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.common.JediTestStatus;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

/**
 * You Must Confront Vader (Jedi Test #6), attempted through its own text.
 * <p>
 * The test is on Light's side of the table targeting Luke Skywalker, as if just deployed. Luke and Darth Vader,
 * Dark Lord Of The Sith are both at Cloud City: Chasm Walkway. During Light's move phase Light attempts it:
 * "Vader and target duel: Each player draws destiny. Add ability. Highest total wins. If target wins, test
 * completed." Luke is ability 4, Vader ability 6; the destiny draws are stacked.
 */
final class ConfrontVader {
    private ConfrontVader() {
    }

    static VirtualTableScenario scenario() {
        return ObjectiveTable.scenario(
                new HashMap<>() {{
                    put("test6", "9_55"); // You Must Confront Vader
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "7_175"); // Darth Vader, Dark Lord Of The Sith
                }},
                null,
                null);
    }

    static void setUp(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var test6 = scn.GetLSCard("test6");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, scn.GetDSCard("vader"));
        scn.MoveCardsToLSSideOfTable(test6);
        test6.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, luke, Filters.sameCardId(luke));
    }

    /** Light attempts the test in its move phase; the duel resolves with the given destiny draws. */
    static void attempt(VirtualTableScenario scn, int lightDestiny, int darkDestiny) {
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(lightDestiny);
        scn.PrepareDSDestiny(darkDestiny);
        scn.LSUseCardAction(scn.GetLSCard("test6"), "Attempt Jedi Test");
        scn.PassAllResponsesUntil("Choose Move action or Pass");
    }

    /** Luke 7 + 4 = 11 beats Vader 1 + 6 = 7: the test is completed. */
    static void lukeWins(VirtualTableScenario scn) {
        attempt(scn, 7, 1);
        assertEquals(JediTestStatus.COMPLETED, scn.GetLSCard("test6").getJediTestStatus());
    }

    /** Luke 1 + 4 = 5 loses to Vader 7 + 6 = 13: the test is not completed. */
    static void vaderWins(VirtualTableScenario scn) {
        attempt(scn, 1, 7);
        assertNotEquals(JediTestStatus.COMPLETED, scn.GetLSCard("test6").getJediTestStatus());
    }
}
