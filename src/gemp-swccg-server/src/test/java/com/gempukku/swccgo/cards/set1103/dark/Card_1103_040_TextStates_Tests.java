package com.gempukku.swccgo.cards.set1103.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;

/** Motti (V), printed text of the slip: deploy 1. */
public class Card_1103_040_TextStates_Tests {
    @Test
    public void MottiPrintedTextDeploysForOne() {
        for (String id : new String[]{"1103_40o", "1103_40"}) {
            var scn = scenario("D:motti=" + id, "L:x=1_28");
            var motti = scn.GetDSCard("motti");
            scn.StartGame();
            scn.MoveCardsToDSHand(motti);
            toPhase(scn, scn.DS, Phase.DEPLOY, 5);
            scn.DSPlayCard(motti);
            stepUntil(scn, () -> selectable(scn, scn.DS, scn.GetDSStartingLocation()));
            scn.DSChooseCard(scn.GetDSStartingLocation());
            again(scn, scn.DS);
            assertEquals(scn.GetDSStartingLocation(), motti.getAtLocation());
            assertEquals(id, id.endsWith("o") ? 4 : 2, scn.GetDSForcePileCount());
        }
    }
}
