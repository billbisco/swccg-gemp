package com.gempukku.swccgo.cards.set207.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.forceUsed;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.isInZone;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.step;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Ghost (Virtual Set 7): 207_17o, the first printing (13 July 2017 to 30 December 2024).
 */
public class Card_207_017_TextStates_Tests {
    @Test
    public void GhostPrintedText() {
        assertTextState("207_17o", "May add 2 pilots, 3 passengers, and Phantom. Has ship-docking capability. May deploy Phantom here from Reserve Deck; reshuffle. While Hera piloting, immune to attrition < 5 (may not be canceled).",
                "Printed", "2017-07-13", "2024-12-30");
    }

    /** Force used to deploy Ghost with Hera piloting to Lothal. */
    private static int costToLothal(String id) {
        var scn = start(Map.of("ghost", id, "hera", "204_3", "lothal", "219_38"), Map.of());
        var ghost = scn.GetLSCard("ghost");
        var hera = scn.GetLSCard("hera");
        var lothal = scn.GetLSCard("lothal");
        scn.MoveLocationToTable(lothal);
        scn.MoveCardsToLSHand(ghost, hera);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int used = forceUsed(scn, scn.LS, () -> {
            scn.LSDeployCard(ghost);
            for (int i = 0; i < 20 && !isInZone(ghost, Zone.AT_LOCATION); ++i) {
                if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(hera))
                    scn.LSChooseCard(hera);
                else if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(lothal))
                    scn.LSChooseCard(lothal);
                else
                    step(scn);
            }
        });
        assertAtLocation(lothal, ghost);
        assertTrue(scn.IsAboardAsPilot(ghost, hera));
        return used;
    }

    @Test
    public void GhostPrintedDoesNotDeployForLessToLothal() {
        assertEquals(costToLothal("207_17") + 2, costToLothal("207_17o"));
    }
}
