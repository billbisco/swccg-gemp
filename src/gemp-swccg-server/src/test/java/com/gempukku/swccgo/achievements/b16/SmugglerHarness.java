package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.Map;

import static org.junit.Assert.assertTrue;

/**
 * Shared setup for No Questions Asked (10_14). Dash Rendar (10_6) pilots the Outrider (10_17, an [Independent] freighter)
 * at Tatooine (1_289). Han Solo (1_11, a smuggler) with Han's Heavy Blaster Pistol (1_154) is at Tatooine: Mos Eisley
 * (1_133), next to Tatooine: Docking Bay 94 (1_129); Dark's Admiral Motti (1_164, defense value 3) is at Mos Eisley too.
 */
final class SmugglerHarness {
    private SmugglerHarness() {
    }

    static VirtualTableScenario ready() {
        var scn = OrdersHarness.scenario(
                Map.of("questions", "10_14", "dash", "10_6", "outrider", "10_17", "han", "1_11", "pistol", "1_154",
                        "mosEisley", "1_133", "db94", "1_129"),
                Map.of("tatooine", "1_289", "motti", "1_164"));
        scn.StartGame();
        var tatooine = scn.GetDSCard("tatooine");
        var mosEisley = scn.GetLSCard("mosEisley");
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(mosEisley);
        scn.MoveLocationToTable(scn.GetLSCard("db94"));
        assertTrue(scn.IsAdjacentTo(mosEisley, scn.GetLSCard("db94")));
        scn.MoveCardsToLocation(tatooine, scn.GetLSCard("outrider"));
        scn.BoardAsPilot(scn.GetLSCard("outrider"), scn.GetLSCard("dash"));
        scn.MoveCardsToLocation(mosEisley, scn.GetLSCard("han"), scn.GetDSCard("motti"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("pistol"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("questions"));
        return scn;
    }

    /** In Light's control phase, No Questions Asked lets Han fire his pistol at Motti with weapon destiny {@code destiny}. */
    static void hanFiresInControlPhase(VirtualTableScenario scn, int destiny) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(3);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("questions"), "Fire a blaster");
        scn.LSChooseCard(scn.GetLSCard("pistol"));
        // Motti is the only target, so the game picks him.
        scn.PassAllResponses();
    }
}
