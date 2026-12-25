package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Blue Squadron 1: original text (2019). */
public class Card_210_005_TextStates_Tests {
    @Test
    public void BlueSquadron1OriginalText() {
        info("210_5o", "Printed", LocalDate.of(2019, 1, 7),
                "May add 1 pilot. Snap deploys free aboard. While Snap piloting, immune to attrition < 5 and, once per turn, may use 1 Force to cancel a Force drain at another system within 1 parsec of Snap.");
    }

    @Test
    public void BlueSquadron1CancelsForceDrainAtAnySystemWithinOneParsec() {
        for (String id : new String[]{"210_5o", "210_5"}) {
            // Yavin 4 (parsec 4) and your own Hoth (parsec 5)
            var scn = scenario("L:blue1=" + id, "L:snap=208_11", "L:yavin=1_135", "L:hoth=3_55", "D:destroyer=1_302");
            var blue1 = scn.GetLSCard("blue1");
            var hoth = scn.GetLSCard("hoth");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("yavin"));
            scn.MoveLocationToTable(hoth);
            scn.MoveCardsToLocation(scn.GetLSCard("yavin"), blue1);
            scn.BoardAsPilot(blue1, scn.GetLSCard("snap"));
            scn.MoveCardsToLocation(hoth, scn.GetDSCard("destroyer"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureLSForcePile(2);
            scn.DSForceDrainAt(hoth);
            stepUntil(scn, () -> offered(scn, scn.LS, blue1, "Cancel Force drain") || scn.AwaitingLSForceLossPayment());
            assertEquals(id, id.endsWith("o"), offered(scn, scn.LS, blue1, "Cancel Force drain"));
            if (id.endsWith("o")) {
                scn.LSUseCardAction(blue1, "Cancel Force drain");
                settle(scn);
                assertFalse(scn.IsActiveForceDrain());
                assertEquals(0, scn.GetLSLostPileCount());
            }
        }
    }
}
