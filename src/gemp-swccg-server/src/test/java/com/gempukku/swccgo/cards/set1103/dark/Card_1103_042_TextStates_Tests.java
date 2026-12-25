package com.gempukku.swccgo.cards.set1103.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Reactor Terminal (V), printed text of the slip: I Did It! suspended unless opponent occupies more battlegrounds. */
public class Card_1103_042_TextStates_Tests {
    @Test
    public void ReactorTerminalPrintedTextSuspendsIDidItUnlessOpponentOccupiesMoreBattlegrounds() {
        for (String id : new String[]{"1103_42o", "1103_42"}) {
            var scn = scenario("D:terminal=" + id, "D:t1=1_194", "L:didit=11_25", "L:luke=1_19", "L:leia=1_17", "L:cantina=1_128", "L:farm=1_132");
            var didit = scn.GetLSCard("didit");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("cantina"));
            scn.MoveLocationToTable(scn.GetLSCard("farm"));
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("terminal"));
            scn.MoveCardsToLSSideOfTable(didit);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
            scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetDSCard("t1"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(id + ", one battleground each", id.endsWith("o"), didit.isSuspended());
            scn.MoveCardsToLocation(scn.GetLSCard("farm"), scn.GetLSCard("leia"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertFalse(id + ", opponent occupies more", didit.isSuspended());
        }
    }
}
