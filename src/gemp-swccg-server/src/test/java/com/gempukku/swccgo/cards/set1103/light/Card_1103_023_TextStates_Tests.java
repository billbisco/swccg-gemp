package com.gempukku.swccgo.cards.set1103.light;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Traffic Control (V), printed text of the slip: Watto's Box suspended unless opponent occupies more battlegrounds. */
public class Card_1103_023_TextStates_Tests {
    @Test
    public void TrafficControlPrintedTextSuspendsWattosBoxUnlessOpponentOccupiesMoreBattlegrounds() {
        for (String id : new String[]{"1103_23o", "1103_23"}) {
            var scn = scenario("L:traffic=" + id, "L:luke=1_19", "D:wattos=11_75", "D:t1=1_194", "D:t2=1_194", "L:cantina=1_128", "L:farm=1_132");
            var wattos = scn.GetDSCard("wattos");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("cantina"));
            scn.MoveLocationToTable(scn.GetLSCard("farm"));
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("traffic"));
            scn.MoveCardsToDSSideOfTable(wattos);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
            scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetDSCard("t1"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(id + ", one battleground each", id.endsWith("o"), wattos.isSuspended());
            scn.MoveCardsToLocation(scn.GetLSCard("farm"), scn.GetDSCard("t2"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertFalse(id + ", opponent occupies more", wattos.isSuspended());
        }
    }
}
