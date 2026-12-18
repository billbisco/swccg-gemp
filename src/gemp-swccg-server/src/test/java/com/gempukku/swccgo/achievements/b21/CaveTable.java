package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

/**
 * Jedi Test #1, Great Warrior (4_77, Light): "Deploy on a Dagobah site. Target a mentor here. Also, target ... an
 * apprentice here. Attempt when targets are present at the beginning of your control phase. Draw training destiny.
 * If destiny + apprentice's ability &gt; 12, test completed." Light's Obi-Wan Kenobi (1_21, ability 5) is the mentor and
 * Luke Skywalker (1_19, ability 4) the apprentice, both at Dark's Dagobah: Cave (4_158).
 * <ul>
 *   <li>Failure At The Cave (4_120, Dark Utinni Effect): "Deploy on Dagobah: Cave. Target an apprentice on Dagobah.
 *   All Jedi Test game text is suspended. ..."</li>
 *   <li>Broken Concentration (4_118, Dark Effect): "Apprentices subtract X from training destiny, where X = ability -
 *   Jedi Test number (minimum zero)." For Luke on Jedi Test #1, X = 4 - 1 = 3.</li>
 * </ul>
 */
final class CaveTable {
    private CaveTable() {
    }

    static VirtualTableScenario table() {
        return B21Table.open(
                new HashMap<>() {{
                    put("obiwan", "1_21");
                    put("luke", "1_19");
                    put("warrior", "4_77");
                }},
                new HashMap<>() {{
                    put("cave", "4_158");
                    put("failure", "4_120");
                    put("broken", "4_118");
                }});
    }

    /** Light's deploy phase: Great Warrior on the Cave, mentor Obi-Wan, apprentice Luke. */
    static void greatWarriorOnTheCave(VirtualTableScenario scn) {
        var cave = scn.GetDSCard("cave");
        scn.MoveLocationToTable(cave);
        scn.MoveCardsToLocation(cave, scn.GetLSCard("obiwan"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("warrior"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.LSDeployCard(scn.GetLSCard("warrior"));
        scn.LSChooseCard(cave);
        scn.LSChooseCard(scn.GetLSCard("obiwan"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
    }

    /** Dark's next deploy phase: Failure At The Cave on the Cave, targeting Luke. */
    static void failureAtTheCaveOnLuke(VirtualTableScenario scn) {
        scn.MoveCardsToDSHand(scn.GetDSCard("failure"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(4);
        scn.DSDeployCard(scn.GetDSCard("failure"));
        scn.DSChooseCard(scn.GetDSCard("cave"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
    }

    /**
     * Light's next turn: at the start of its control phase Light attempts Great Warrior and draws training destiny 1
     * (declining the +1 per Dagobah site). 1 + 4 (minus 3 under Broken Concentration) is not &gt; 12: the attempt fails.
     */
    static void lukeFailsJediTestOne(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.LSPass();
        // "You have not activated Force. Do you want to Pass?"
        scn.LSChooseYes();
        scn.DSPass();
        scn.LSExpectDecision("Start of Control phase");
        scn.PrepareLSDestiny(1);
        scn.LSUseCardAction(scn.GetLSCard("warrior"), "Attempt Jedi Test #1");
        scn.PassAllResponsesUntil("Choose Control action");
    }
}
