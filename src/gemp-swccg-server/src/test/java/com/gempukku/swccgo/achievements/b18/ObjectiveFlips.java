package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Objectives that flip through their own game text, for the objective game-result rows.
 * <ul>
 *   <li>Light: Watch Your Step (10_26): "Flip this card if you occupy two battlegrounds with smugglers ..." Han Solo
 *   (1_11) and a Corellian (2_6), both smugglers, at the two starting sites (both battlegrounds). It flips to This
 *   Place Can Be A Little Rough.</li>
 *   <li>Dark: Let Them Make The First Move (13_73): "Flip this card if an opponent's Jedi present at an interior Naboo
 *   battleground site." Qui-Gon Jinn (11_10) at Naboo: Theed Palace Generator Core (13_77). It flips to At Last We Will
 *   Have Revenge.</li>
 * </ul>
 * The objectives start outside the decks and are put on the table with their deploy text done (as the Objectives
 * group's ObjectiveTable does); the flip itself happens through the objective's own text at the next phase change.
 */
final class ObjectiveFlips {
    private ObjectiveFlips() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("corellian", "2_6");
                    put("quigon", "11_10");
                }},
                new HashMap<>() {{
                    put("core", "13_77");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                outside("10_26"), outside("13_73"), VirtualTableScenario.Open);
    }

    private static StartingSetup outside(String objective) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                var cards = new HashMap<String, String>();
                cards.put("objective", objective);
                return cards;
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
    }

    private static void place(VirtualTableScenario scn, PhysicalCardImpl objective) {
        objective.setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(objective);
        assertFalse(objective.isFlipped());
    }

    /** Dark's Let Them Make The First Move goes on the table; {@code flip}: Qui-Gon is at the Generator Core. */
    static PhysicalCardImpl darkObjective(VirtualTableScenario scn, boolean flip) {
        var objective = scn.GetDSCard("objective");
        place(scn, objective);
        var core = scn.GetDSCard("core");
        scn.MoveLocationToTable(core);
        if (flip)
            scn.MoveCardsToLocation(core, scn.GetLSCard("quigon"));
        // The next phase change is a table change, so the objective checks its flip condition.
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(flip, objective.isFlipped());
        return objective;
    }

    /** Light's Watch Your Step goes on the table; {@code flip}: smugglers occupy both starting sites (else one). */
    static PhysicalCardImpl lightObjective(VirtualTableScenario scn, boolean flip) {
        var objective = scn.GetLSCard("objective");
        place(scn, objective);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        if (flip)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("corellian"));
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(flip, objective.isFlipped());
        return objective;
    }
}
