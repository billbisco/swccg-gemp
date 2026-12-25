package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Mournful Roar (3_108; Players Committee errata: "If Han on table, Immediate Effect canceled") and its printed text 3_108o
 * ("canceled if Han is deployed again or found"; docs/legacy-versions.md "Text states").
 */
public class Card_3_108_TextStates_Tests extends TextStateTestBase {
    @Test
    public void MournfulRoarPrintedTextIsCorrect() {
        var scn = ground(Map.of(), Map.of("printed", "3_108o"));
        assertTextState(scn.GetDSCard("printed"), "3_108", "Printed",
                "Deploy on Chewie just after Han is lost or missing. Opponent cannot play Let The Wookiee Win or Wookiee Roar. Opponent must also lose 1 Force at end of every player's turn. Effect canceled if Han is deployed again or found.",
                LocalDate.of(1996, 11, 1), LocalDate.of(2013, 4, 16));
    }

    /** Mournful Roar is on Chewie; Han comes back to the table by deploying or by being placed there, or goes missing. */
    private static boolean canceled(String id, String how) {
        var scn = ground(Map.of("chewie", "2_3", "han", "1_11"), Map.of("roar", id));
        var han = scn.GetLSCard("han");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("chewie"));
        scn.MoveCardsToLSHand(han);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.AttachCardsTo(scn.GetLSCard("chewie"), scn.GetDSCard("roar"));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("chewie"), scn.GetDSCard("roar")));
        if (how.equals("deployed")) {
            scn.LSDeployCard(han);
            scn.LSChooseCard(site);
            scn.PassAllResponses();
        }
        else {
            scn.MoveCardsToLocation(site, han);
            han.setMissing(how.equals("missing"));
            scn.SkipToPhase(Phase.MOVE);
        }
        return lost(scn.GetDSCard("roar"));
    }

    @Test
    public void MournfulRoarIsCanceledWhenHanIsDeployed() {
        assertTrue(canceled("3_108", "deployed"));
        assertTrue(canceled("3_108o", "deployed"));
    }

    @Test
    public void MournfulRoarIsCanceledWheneverHanIsOnTableButThePrintedTextIsNot() {
        assertTrue(canceled("3_108", "placed"));
        assertFalse(canceled("3_108o", "placed"));
    }

    @Test
    public void MournfulRoarStaysWhileHanIsMissing() {
        assertFalse(canceled("3_108", "missing"));
    }
}
