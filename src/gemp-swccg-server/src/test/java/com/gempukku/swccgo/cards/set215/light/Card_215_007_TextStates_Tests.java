package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.effects.ReturnCardToHandFromTableEffect;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.siteInfo;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** Death Star: Detention Block Corridor (V): the June 2021 and December 2022 texts. */
public class Card_215_007_TextStates_Tests {
    @Test
    public void DetentionBlockCorridorOlderTexts() {
        siteInfo("215_7o", "Printed", LocalDate.of(2021, 6, 23),
                "If you control with a spy, may use 2 Force to release Leia here (retrieve 1 Force).",
                "If Leia is about to be lost from a Death Star site, imprison her here instead (even if inactive).");
        siteInfo("215_7o1", "PC-E2", LocalDate.of(2022, 12, 12),
                "If you control with a spy, may use 2 Force to release Leia here (retrieve 1 Force).",
                "If [Set 20] Leia is about to leave table (for any reason, even if inactive), imprison her here instead.");
    }

    /** Dark Side makes Leia leave the table from the War Room; is she imprisoned in the corridor? */
    private static boolean imprisoned(String id, String leiaId, boolean lost, boolean atDeathStar) {
        var scn = scenario("L:corridor=" + id, "L:leia=" + leiaId, "D:warroom=1_287", "D:vader=1_168");
        var leia = scn.GetLSCard("leia");
        var corridor = scn.GetLSCard("corridor");
        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(scn.GetDSCard("warroom"));
        scn.MoveCardsToLocation(atDeathStar ? scn.GetDSCard("warroom") : scn.GetLSStartingLocation(), leia);
        scn.SkipToDSTurn(Phase.CONTROL);
        var vader = scn.GetDSCard("vader");
        var action = new TopLevelGameTextAction(vader, vader.getCardId());
        scn.DSExecuteAdHocEffect(vader, lost ? new LoseCardFromTableEffect(action, leia) : new ReturnCardToHandFromTableEffect(action, leia));
        stepUntil(scn, () -> !leia.getZone().isInPlay() || leia.isImprisoned() || scn.AwaitingLSControlPhaseActions());
        if (leia.isImprisoned()) {
            assertEquals(corridor, leia.getAtLocation() != null ? leia.getAtLocation() : leia.getAttachedTo());
            return true;
        }
        assertEquals(lost ? Zone.LOST_PILE : Zone.HAND, zone(leia));
        return false;
    }

    @Test
    public void DetentionBlockCorridorOriginalImprisonsAnyLeiaAboutToBeLostFromADeathStarSite() {
        assertTrue(imprisoned("215_7o", "1_17", true, true));
        assertFalse(imprisoned("215_7o", "1_17", true, false));
        assertFalse(imprisoned("215_7o", "1_17", false, true));
        assertFalse(imprisoned("215_7", "1_17", true, true));
    }

    @Test
    public void DetentionBlockCorridorDecember2022ImprisonsSet20LeiaLeavingTheTableFromAnywhere() {
        assertTrue(imprisoned("215_7o1", "220_9", true, false));
        assertTrue(imprisoned("215_7o1", "220_9", false, true));
        assertFalse(imprisoned("215_7o1", "1_17", true, true));
    }
}
