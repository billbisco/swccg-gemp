package com.gempukku.swccgo.cards.set1104.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.logic.modifiers.DockingBayTransitCostModifier;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;

/** Tamizander Rey (V), printed text of the slip: transit -3 also for those moving with him. */
public class Card_1104_018_TextStates_Tests {
    @Test
    public void TamizanderReyPrintedTextMakesDockingBayTransitCheaperForThoseMovingWithHim() {
        for (String id : new String[]{"1104_18o", "1104_18"}) {
            var scn = scenario("L:rey=" + id, "L:luke=1_19", "D:from=1_285", "L:to=3_59", "D:x=1_194");
            var from = scn.GetDSCard("from");
            var to = scn.GetLSCard("to");
            var luke = scn.GetLSCard("luke");
            scn.StartGame();
            scn.MoveLocationToTable(from);
            scn.MoveLocationToTable(to);
            scn.MoveCardsToLocation(from, scn.GetLSCard("rey"), luke);
            scn.ApplyAdHocModifier(new DockingBayTransitCostModifier(from, luke, 3));
            var mq = scn.game().getModifiersQuerying();
            // 2 Force from the site and 3 more
            assertEquals(id, id.endsWith("o") ? 2 : 5, mq.getDockingBayTransitCost(scn.gameState(), luke, from, to, 0), 0.001);
            toPhase(scn, scn.LS, Phase.MOVE, 6);
            int force = scn.GetLSForcePileCount();
            scn.LSUseCardAction(from, "transit");
            for (int i = 0; i < 20 && luke.getAtLocation() != to; ++i) {
                if (selectable(scn, scn.LS, to)) scn.LSChooseCard(to);
                else if (selectable(scn, scn.LS, luke)) scn.LSChooseCards(luke, scn.GetLSCard("rey"));
                else scn.PlayerPass(scn.GetDecidingPlayer());
            }
            assertEquals(to, luke.getAtLocation());
            assertEquals(to, scn.GetLSCard("rey").getAtLocation());
            assertEquals(id, id.endsWith("o") ? force - 2 : force - 5, scn.GetLSForcePileCount());
            // no longer with him
            scn.MoveCardsToLocation(from, luke);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rey"));
            assertEquals(5, mq.getDockingBayTransitCost(scn.gameState(), luke, from, to, 0), 0.001);
        }
    }
}
