package com.gempukku.swccgo.cards.set205.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.offeredBefore;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.step;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Dengar (V) (Virtual Set 5): 205_23o, the first printing (23 November 2016 to 30 December 2024).
 */
public class Card_205_023_TextStates_Tests {
    @Test
    public void DengarPrintedText() {
        assertTextState("205_23o", "[Pilot] 2. Characters about to be 'hit' by Dengar may be captured instead. If Dengar is about to be 'hit' while escorting a captive, captive is hit instead. If Dengar just seized a Rebel or a smuggler, opponent loses 1 Force (2 if Han).",
                "Printed", "2016-11-23", "2024-12-30");
    }

    /** Force Light Side loses when Dengar hits and seizes the character. */
    private static int forceLostWhenSeized(String id, String target) {
        var scn = start(Map.of("rebel", target), Map.of("dengar", id, "blaster", "1_317"));
        var site = scn.GetDSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        scn.MoveCardsToLocation(site, rebel, scn.GetDSCard("dengar"));
        scn.AttachCardsTo(scn.GetDSCard("dengar"), scn.GetDSCard("blaster"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(rebel);
        assertTrue(offeredBefore(scn, scn.DS, scn.GetDSCard("dengar"), "Capture", scn::AwaitingLSWeaponsSegmentActions));
        scn.DSUseCardAction(scn.GetDSCard("dengar"), "Capture");
        scn.DSChooseCard(rebel);
        int lost = 0;
        for (int i = 0; i < 40 && !scn.AwaitingLSWeaponsSegmentActions() && !scn.AwaitingLSControlPhaseActions() && scn.IsActiveBattle(); ++i) {
            if (scn.DSAnyDecisionsAvailable() && scn.DSChoiceAvailable("Seize"))
                scn.DSChooseSeizeCaptive();
            else {
                if (scn.AwaitingLSForceLossPayment())
                    lost++;
                step(scn);
            }
        }
        assertEquals(scn.GetDSCard("dengar"), rebel.getEscort());
        return lost;
    }

    @Test
    public void DengarPrintedMakesOpponentLoseForceForSeizingARebelOrSmuggler() {
        assertEquals(1, forceLostWhenSeized("205_23o", "1_19")); // Luke
        assertEquals(2, forceLostWhenSeized("205_23o", "1_11")); // Han
        assertEquals(0, forceLostWhenSeized("205_23", "1_19"));
    }

    @Test
    public void DengarPrintedHasHisCaptiveHitInstead() {
        for (String id : new String[]{"205_23o", "205_23"}) {
            var scn = start(Map.of("luke", "1_19", "han", "1_11", "blaster", "1_152"), Map.of("dengar", id));
            var site = scn.GetDSStartingLocation();
            var dengar = scn.GetDSCard("dengar");
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("han"), dengar);
            scn.CaptureCardWith(dengar, scn.GetLSCard("luke"));
            scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("blaster"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSActivateForceCheat(4);
            scn.SkipToPhase(Phase.BATTLE);
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
            scn.PrepareLSDestiny(7);
            scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
            scn.LSChooseCard(dengar);
            stepUntil(scn, () -> dengar.isHit() || scn.GetLSCard("luke").isHit());
            assertEquals(id, id.equals("205_23o"), scn.GetLSCard("luke").isHit());
            assertEquals(id, id.equals("205_23"), dengar.isHit());
        }
    }

    @Test
    public void DengarPrintedDoesNotTakeBountyOrABlaster() {
        for (String id : new String[]{"205_23o", "205_23"}) {
            var scn = start(Map.of(), Map.of("dengar", id, "blaster", "1_317"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dengar"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(id, id.equals("205_23"), scn.DSCardActionAvailable(scn.GetDSCard("dengar"), "Take"));
        }
    }
}
