package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Hypo (2_112): "Deploy on your IT-O. Once during your control phase, if present with a captive (or with an imprisoned
 * captive): You may ask one yes-or-no question about cards in opponent's hand. Opponent must answer truthfully or lose
 * 1 Force." IT-O (2_93) with Hypo and a Stormtrooper escorting Luke (1_19) at Dark's Tatooine: Marketplace. Light holds
 * one card. The table is put in place; the question is asked through Hypo's own action in Dark's control phase.
 */
final class HypoTable {
    private HypoTable() {
    }

    static VirtualTableScenario table() {
        return B19Table.open(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("ito", "2_93");
                    put("hypo", "2_112");
                    put("escort", "1_194");
                }});
    }

    /** IT-O with Hypo and Luke escorted by a Stormtrooper at the Marketplace (or no captive); Dark's control phase. */
    static void darkControlPhase(VirtualTableScenario scn, boolean withCaptive) {
        var marketplace = scn.GetDSStartingLocation();
        var ito = scn.GetDSCard("ito");
        var escort = scn.GetDSCard("escort");
        scn.MoveCardsToLocation(marketplace, ito, escort);
        scn.AttachCardsTo(ito, scn.GetDSCard("hypo"));
        if (withCaptive) {
            scn.MoveCardsToLocation(marketplace, scn.GetLSCard("luke"));
            scn.CaptureCardWith(escort, scn.GetLSCard("luke"));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("rebel"));
        scn.SkipToPhase(Phase.CONTROL);
    }

    /** Dark asks its question (typed in chat); Light answers {@code answer} ("Yes", "No" or "Refuse"). */
    static void askAndAnswer(VirtualTableScenario scn, String answer) {
        scn.DSUseCardAction(scn.GetDSCard("hypo"), "Ask yes-or-no question");
        scn.PassAllResponses();
        scn.DSExpectDecision("Select OK after typing yes-or-no question");
        scn.DSChoose("OK");
        scn.LSExpectDecision("Choose answer to yes-or-no question");
        scn.LSChoose(answer);
        scn.PassAllResponses();
    }

    /** Light refuses: it loses 1 Force from its Reserve Deck. */
    static void askAndRefuse(VirtualTableScenario scn) {
        int reserve = scn.GetLSReserveDeckCount();
        askAndAnswer(scn, "Refuse");
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(reserve - 1, scn.GetLSReserveDeckCount());
    }
}
