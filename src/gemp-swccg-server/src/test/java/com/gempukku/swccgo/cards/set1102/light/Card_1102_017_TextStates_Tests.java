package com.gempukku.swccgo.cards.set1102.light;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Panic (V), printed text of the slip: any unpiloted Rebel starship may 'react'. */
public class Card_1102_017_TextStates_Tests {
    @Test
    public void PanicPrintedTextDeploysAnUnpilotedStarshipAndPilotAsReact() {
        for (String id : new String[]{"1102_17o", "1102_17"}) {
            // GEMP has no Rebel capital starship without permanent pilot, so only a starfighter can come this way
            var scn = scenario("L:panic=" + id, "L:red2=2_70", "L:wedge=2_23", "L:other=1_146", "L:tatooine=1_127", "D:tie=1_304");
            var panic = scn.GetLSCard("panic");
            var red2 = scn.GetLSCard("red2");
            var wedge = scn.GetLSCard("wedge");
            var system = scn.GetLSCard("tatooine");
            scn.StartGame();
            scn.MoveLocationToTable(system);
            scn.MoveCardsToLSHand(panic);
            scn.MoveCardsToLocation(system, scn.GetLSCard("other"), scn.GetDSCard("tie"));
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(8);
            scn.SkipToPhase(Phase.BATTLE);
            scn.MoveCardsToTopOfLSReserveDeck(red2, wedge);
            scn.DSInitiateBattle(system);
            stepUntil(scn, () -> offered(scn, scn.LS, "Deploy Rebel"));
            scn.LSChooseAction("Deploy Rebel");
            stepUntil(scn, () -> selectable(scn, scn.LS, wedge));
            scn.LSChooseCard(wedge);
            for (int i = 0; i < 20 && red2.getAtLocation() == null && scn.IsActiveBattle() && !scn.AwaitingLSWeaponsSegmentActions() && !scn.AwaitingDSWeaponsSegmentActions(); ++i) {
                if (selectable(scn, scn.LS, red2)) scn.LSChooseCard(red2);
                else if (selectable(scn, scn.LS, system)) scn.LSChooseCard(system);
                else scn.PlayerPass(scn.GetDecidingPlayer());
            }
            assertEquals(id, system, red2.getAtLocation());
            assertTrue(scn.IsAboardAsPilot(red2, wedge));
            assertTrue(scn.IsParticipatingInBattle(red2));
        }
    }
}
