package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.offered;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.passUntil;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * V-4X-D Ski Speeder as first printed (210_26o): the pilot may use its defense value when targeted by any
 * Interrupt, such as Set For Stun.
 */
public class Card_210_026_TextStates_Tests {
    private static VirtualTableScenario withPoeAboard(String speeder) {
        var scn = start("speeder=" + speeder + " poe=204_8 rey=204_9", "stun=1_268 vader=1_168 saber=1_324 st1=1_194");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("speeder"), scn.GetLSCard("rey"));
        scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("poe"));
        return scn;
    }

    /** Set For Stun against Poe (ability 2, the speeder's defense value is 5): "not offered", "stunned" or "safe". */
    private static String setForStun(String speeder, String target, int destiny) {
        var scn = withPoeAboard(speeder);
        scn.MoveCardsToDSHand(scn.GetDSCard("stun"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(2);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("stun"));
        scn.DSChooseCard(scn.GetLSCard(target));
        boolean used = false;
        for (int i = 0; i < 40 && !scn.AwaitingLSControlPhaseActions(); i++) {
            if (offered(scn, LS, scn.GetLSCard("speeder"), "defense value")) {
                scn.LSUseCardAction(scn.GetLSCard("speeder"), "defense value");
                used = true;
            }
            else
                step(scn);
        }
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertEquals(2, scn.GetLSCard("poe").getZone() == Zone.HAND ? 2 : scn.game().getModifiersQuerying().getAbility(scn.gameState(), scn.GetLSCard("poe")), scn.epsilon);
        return (used ? "" : "not offered, ") + (scn.GetLSCard(target).getZone() == Zone.HAND ? "stunned" : "safe");
    }

    @Test
    public void V4XDSkiSpeederPrintedTextProtectsItsPilotFromAnyInterrupt() {
        //test1: destiny 4 > 2 but not > 5; test2: 6 > 5; test3: only its pilot; test4: the current card names two Interrupts
        assertEquals("safe", setForStun("210_26o", "poe", 4)); //test1
        assertEquals("stunned", setForStun("210_26o", "poe", 6)); //test2
        assertEquals("not offered, stunned", setForStun("210_26o", "rey", 6)); //test3
        assertEquals("not offered, stunned", setForStun("210_26", "poe", 4)); //test4
    }

    @Test
    public void V4XDSkiSpeederPrintedTextProtectsItsPilotFromWeapons() {
        var scn = withPoeAboard("210_26o");
        assertState(scn.GetLSCard("speeder").getBlueprint(), "210_26", "Printed", LocalDate.of(2019, 1, 7), "May add 1 pilot. May move as a 'react'. Matching vehicle for any Resistance pilot. Pilot's power = 0, and when targeted by an Interrupt or weapon, may use this vehicle's defense value instead.");
        assertEquals(0, scn.GetPower(scn.GetLSCard("poe")));
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(4);
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("poe"));
        assertTrue(passUntil(scn, LS, scn.GetLSCard("speeder"), "defense value"));
        scn.LSUseCardAction(scn.GetLSCard("speeder"), "defense value");
        for (int i = 0; i < 30 && !scn.AwaitingLSWeaponsSegmentActions(); i++)
            step(scn);
        assertFalse(scn.GetLSCard("poe").isHit());
    }
}
