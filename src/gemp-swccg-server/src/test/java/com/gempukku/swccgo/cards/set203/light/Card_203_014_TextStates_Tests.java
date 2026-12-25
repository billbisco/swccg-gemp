package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.isInZone;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Stolen Data Tapes (Virtual Set 3): 203_14o, the first printing (4 December 2015 to 8 October 2022).
 */
public class Card_203_014_TextStates_Tests {
    @Test
    public void StolenDataTapesPrintedText() {
        assertTextState("203_14o", "Deploy on R2-D2. If about to leave table (even from Overwhelmed), relocate to Dune Sea (if possible). If at Dune Sea, may relocate to your character there. If at Alderaan (or a 'blown away' system), tapes 'delivered;' relocate this Effect to table and may [upload] any card. [Immune to Alter.]",
                "Printed", "2015-12-04", "2022-10-08");
    }

    /** Zone of the tapes after R2-D2 (missing or not) is lost from table. */
    private static VirtualTableScenario loseR2(String tapesId, boolean missing) {
        var scn = start(Map.of("tapes", tapesId, "r2", "2_14", "dune", "1_130"), Map.of("st1", "1_194"));
        scn.MoveLocationToTable(scn.GetLSCard("dune"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("r2"));
        scn.AttachCardsTo(scn.GetLSCard("r2"), scn.GetLSCard("tapes"));
        scn.SkipToPhase(Phase.CONTROL);
        if (missing)
            scn.MakeCardGoMissing(scn.GetLSCard("r2"));
        var st1 = scn.GetDSCard("st1");
        scn.DSExecuteAdHocEffect(st1, new LoseCardFromTableEffect(new TopLevelGameTextAction(st1, st1.getCardId()), scn.GetLSCard("r2")));
        stepUntil(scn, () -> isInZone(scn.GetLSCard("r2"), Zone.LOST_PILE));
        return scn;
    }

    @Test
    public void StolenDataTapesPrintedDoNotRelocateWhileInactive() {
        //test1: from an active R2-D2 they go to Dune Sea; test2: with R2-D2 missing only the current card does
        for (String id : new String[]{"203_14o", "203_14"}) {
            var scn = loseR2(id, false);
            assertTrue(id, scn.IsAttachedTo(scn.GetLSCard("dune"), scn.GetLSCard("tapes"))); //test1
            scn = loseR2(id, true);
            assertEquals(id, id.equals("203_14o"), isInZone(scn.GetLSCard("tapes"), Zone.LOST_PILE)); //test2
        }
    }
}
