package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.DS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.offered;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.passUntil;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.responds;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Quite A Mercenary (V) as first printed (210_24o): cancels Elis Helrot, not Stunning Leader.
 */
public class Card_210_024_TextStates_Tests {
    private static boolean cancelsStunningLeader(String mercenary) {
        var scn = start("mercenary=" + mercenary + " luke=1_19 trooper=1_28", "stunning=2_140 cantina=1_290 st1=1_194 st2=1_194");
        var site = scn.GetDSCard("cantina");
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("trooper"), scn.GetDSCard("st1"), scn.GetDSCard("st2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("mercenary"));
        scn.MoveCardsToDSHand(scn.GetDSCard("stunning"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertTrue(passUntil(scn, DS, scn.GetDSCard("stunning"), ""));
        scn.DSPlayCard(scn.GetDSCard("stunning"));
        return responds(scn, LS, scn.GetLSCard("mercenary"), "Cancel Stunning Leader");
    }

    @Test
    public void QuiteAMercenaryPrintedTextDoesNotCancelStunningLeader() {
        assertTrue(cancelsStunningLeader("210_24"));
        assertFalse(cancelsStunningLeader("210_24o"));
    }

    @Test
    public void QuiteAMercenaryPrintedTextCancelsElisHelrot() {
        var scn = start("mercenary=210_24o", "elis=1_243 st1=1_194 cantina=1_290");
        assertState(scn.GetLSCard("mercenary").getBlueprint(), "210_24", "Printed", LocalDate.of(2019, 1, 7), "USED: Cancel Elis Helrot. [Immune to Sense.] OR Cancel a smuggler's game text for remainder of turn. OR [upload] [Reflections II] Chewie or Mercenary Armor. LOST: During your move phase, 'break cover' of an Undercover spy.");
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("st1"));
        scn.MoveCardsToLSHand(scn.GetLSCard("mercenary"));
        scn.MoveCardsToDSHand(scn.GetDSCard("elis"));
        scn.DSActivateForceCheat(7);
        scn.SkipToPhase(Phase.MOVE);
        scn.PrepareDSDestiny(1);
        scn.DSPlayCard(scn.GetDSCard("elis"));
        for (int i = 0; i < 40 && !offered(scn, LS, scn.GetLSCard("mercenary"), "Cancel"); i++) {
            step(scn);
        }
        assertTrue(offered(scn, LS, scn.GetLSCard("mercenary"), "Cancel"));
        scn.LSPlayCard(scn.GetLSCard("mercenary"), "Cancel");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("cantina"), scn.GetDSCard("st1"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("mercenary"));
    }
}
