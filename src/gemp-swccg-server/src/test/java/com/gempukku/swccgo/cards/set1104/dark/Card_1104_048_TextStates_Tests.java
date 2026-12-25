package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Stalker (V), printed text of the slip: any Probe Droid, once per turn. */
public class Card_1104_048_TextStates_Tests {
    @Test
    public void StalkerPrintedTextDeploysAnyProbeDroidToARelatedSite() {
        for (String id : new String[]{"1104_48o", "1104_48"}) {
            // ID9 Probe Droid: a probe droid without [Hoth]
            var scn = scenario("D:stalker=" + id, "D:probe=213_8", "D:hoth=3_143", "D:ice=3_148", "L:x=1_28");
            var stalker = scn.GetDSCard("stalker");
            var probe = scn.GetDSCard("probe");
            var ice = scn.GetDSCard("ice");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("hoth"));
            scn.MoveLocationToTable(ice);
            scn.MoveCardsToLocation(scn.GetDSCard("hoth"), stalker);
            toPhase(scn, scn.DS, Phase.DEPLOY, 6);
            scn.MoveCardsToTopOfDSReserveDeck(probe);
            scn.DSUseCardAction(stalker, "Probe Droid");
            for (int i = 0; i < 10 && !selectable(scn, scn.DS, probe) && scn.GetAwaitingDecision(scn.DS) != null && !scn.DSDecisionAvailable("Choose Deploy action"); ++i) {
                if (scn.GetDecidingPlayer().equals(scn.DS) && scn.GetAwaitingDecision(scn.DS).getDecisionParameters().containsKey("selectable"))
                    break;
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
            assertEquals(id, id.endsWith("o"), selectable(scn, scn.DS, probe));
            if (id.endsWith("o")) {
                scn.DSChooseCard(probe);
                for (int i = 0; i < 20 && probe.getAtLocation() == null; ++i) {
                    if (selectable(scn, scn.DS, ice)) scn.DSChooseCard(ice);
                    else scn.PlayerPass(scn.GetDecidingPlayer());
                }
                again(scn, scn.DS);
                assertEquals(ice, probe.getAtLocation());
                assertFalse(scn.DSCardActionAvailable(stalker, "Probe Droid"));
            }
        }
    }
}
