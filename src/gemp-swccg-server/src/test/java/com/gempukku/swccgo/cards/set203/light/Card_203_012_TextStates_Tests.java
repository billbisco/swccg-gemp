package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.offered;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.offeredBefore;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.step;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Toryn Farr (V) (Virtual Set 3): 203_12o, the first printing (4 December 2015 to 18 March 2021).
 */
public class Card_203_012_TextStates_Tests {
    @Test
    public void TorynFarrPrintedText() {
        assertTextState("203_12o", "[Pilot] 2. Your total battle destiny here is +1 (+2 if piloting a transport). Once per turn, if a battle just ended, may 'rescue' (retrieve from Lost Pile OR stack on [Set 0] Evacuation Control) a Rebel of ability < 3 forfeited from same location this turn.",
                "Printed", "2015-12-04", "2021-03-18");
    }

    /** Light Side forfeits a Rebel of ability 1 from Toryn's site in Dark Side's battle. */
    private static VirtualTableScenario forfeited(String torynId) {
        var scn = start(Map.of("toryn", torynId, "gunner", "3_17", "control", "701_39", "other", "1_28"), Map.of("motti", "1_164", "st1", "1_194", "vader", "1_168"));
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("control"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("gunner"), scn.GetLSCard("toryn"), scn.GetDSCard("motti"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("other"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PrepareDSDestiny(0);
        for (int i = 0; i < 60 && !scn.LSDecisionAvailable("Choose Force to lose or a card from battle") && !scn.LSDecisionAvailable("to forfeit"); i++)
            step(scn);
        scn.LSChooseCard(scn.GetLSCard("gunner"));
        return scn;
    }

    @Test
    public void TorynFarrPrintedMayStackTheRebelOnEvacuationControl() {
        var scn = forfeited("203_12o");
        var toryn = scn.GetLSCard("toryn");
        assertTrue(offeredBefore(scn, scn.LS, toryn, "Stack forfeited Rebel", () -> !scn.IsActiveBattle()));
        assertTrue(offered(scn, scn.LS, toryn, "Retrieve forfeited Rebel"));
        scn.LSUseCardAction(toryn, "Stack forfeited Rebel");
        stepUntil(scn, () -> scn.GetLSCard("gunner").getZone() != Zone.LOST_PILE);
        assertTrue(scn.IsStackedOn(scn.GetLSCard("control"), scn.GetLSCard("gunner")));
        assertInZone(Zone.STACKED, scn.GetLSCard("gunner"));

        var current = forfeited("203_12");
        assertFalse(offeredBefore(current, current.LS, current.GetLSCard("toryn"), "Stack", () -> !current.IsActiveBattle()));
    }

    @Test
    public void TorynFarrPrintedWorksAfterABattleElsewhere() {
        //the Rebel was forfeited from Toryn's site; she may wait until a battle at another site just ended
        for (String id : new String[]{"203_12o", "203_12"}) {
            var scn = forfeited(id);
            var toryn = scn.GetLSCard("toryn");
            stepUntil(scn, scn::AwaitingDSBattlePhaseActions); // declined after the first battle
            assertInZone(Zone.LOST_PILE, scn.GetLSCard("gunner"));
            scn.DSInitiateBattle(scn.GetLSStartingLocation());
            assertEquals(id, id.equals("203_12o"), offeredBefore(scn, scn.LS, toryn, "Retrieve", scn::AwaitingDSBattlePhaseActions));
        }
    }
}
