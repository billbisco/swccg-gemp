package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.ShutDownDeathStarPowerEffect;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.siteInfo;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Death Star: Central Core: original text (2021). */
public class Card_215_006_TextStates_Tests {
    @Test
    public void CentralCoreOriginalText() {
        siteInfo("215_6o", "Printed", LocalDate.of(2021, 6, 23),
                "If A Power Loss 'shut down' this game, Force drain +1 here and Death Star Tractor Beam lost.",
                "If you occupy, opponent must first use 1 Force to move a character from here.");
    }

    @Test
    public void CentralCoreAfterShutDownAddsToForceDrainAndMakesTractorBeamLost() {
        var scn = scenario("L:core=215_6o", "L:luke=1_19", "D:bay=1_285", "D:beam=2_111", "D:x=1_194");
        var core = scn.GetLSCard("core");
        var beam = scn.GetDSCard("beam");
        scn.StartGame();
        scn.MoveLocationToTable(core);
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(core, scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("bay"), beam);
        scn.SkipToLSTurn(Phase.CONTROL);
        var query = scn.game().getModifiersQuerying();
        float drain = query.getForceDrainAmount(scn.gameState(), core, scn.LS);
        assertTrue(beam.getZone().isInPlay());
        scn.LSExecuteAdHocEffect(core, new ShutDownDeathStarPowerEffect(new TopLevelGameTextAction(core, scn.LS, core.getCardId())));
        stepUntil(scn, () -> !beam.getZone().isInPlay());
        assertEquals(Zone.LOST_PILE, zone(beam));
        assertEquals(drain + 1, query.getForceDrainAmount(scn.gameState(), core, scn.LS), 0.001);
    }

    @Test
    public void CentralCoreYouOccupyMakesOpponentUseOneMoreForceToMoveFromHere() {
        for (String id : new String[]{"215_6o", "215_6"}) {
            var scn = scenario("L:core=" + id, "L:corridor=215_7", "L:luke=1_19", "D:trooper=1_194");
            var core = scn.GetLSCard("core");
            var luke = scn.GetLSCard("luke");
            scn.StartGame();
            scn.MoveLocationToTable(core);
            scn.MoveLocationToTable(scn.GetLSCard("corridor"));
            scn.MoveCardsToLocation(core, luke);
            toPhase(scn, scn.LS, Phase.MOVE, 1);
            assertTrue(id, scn.LSMoveAvailable(luke));
            scn.MoveCardsToLocation(core, scn.GetDSCard("trooper"));
            toPhase(scn, scn.LS, Phase.MOVE, 1);
            assertEquals(id, !id.endsWith("o"), scn.LSMoveAvailable(luke));
            toPhase(scn, scn.LS, Phase.MOVE, 2);
            assertTrue(id, scn.LSMoveAvailable(luke));
        }
    }
}
