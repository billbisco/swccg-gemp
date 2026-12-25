package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.passUntil;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Lightmaker as first printed (209_30o): adds 2 to attempts to 'blow away' Shield Gate while at Scarif, and
 * nothing to attrition.
 */
public class Card_209_030_TextStates_Tests {
    private static VirtualTableScenario atScarif(String lightmaker) {
        var scn = start("lightmaker=" + lightmaker + " scarif=209_23", "gate=216_18 destroyer=1_302 destroyer2=1_302");
        scn.MoveLocationToTable(scn.GetLSCard("scarif"));
        scn.MoveCardsToLocation(scn.GetLSCard("scarif"), scn.GetLSCard("lightmaker"));
        return scn;
    }

    private static boolean blowsAwayShieldGateWithDestiny(String lightmaker, int destiny) {
        var scn = atScarif(lightmaker);
        var gate = scn.GetDSCard("gate");
        scn.AttachCardsTo(scn.GetLSCard("scarif"), gate);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard("scarif"));
        assertTrue(passUntil(scn, LS, gate, "blow away"));
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(gate, "blow away");
        for (int i = 0; i < 20 && !scn.AwaitingLSControlPhaseActions() && !scn.AwaitingDSControlPhaseActions(); i++)
            step(scn);
        return gate.getZone() == Zone.OUT_OF_PLAY;
    }

    @Test
    public void LightmakerPrintedTextAddsTwoToAttemptsToBlowAwayShieldGate() {
        //destiny + 1 for Scarif, which you occupy, must be more than 8
        assertTrue(blowsAwayShieldGateWithDestiny("209_30o", 6));
        assertFalse(blowsAwayShieldGateWithDestiny("209_30o", 5));
        assertFalse(blowsAwayShieldGateWithDestiny("209_30", 6));
    }

    private static int attritionWithDestinyFour(String lightmaker) {
        var scn = start("lightmaker=" + lightmaker + " corvette=1_140 corvette2=1_140 dantooine=1_122 pilot=1_19", "destroyer=1_302 destroyer2=1_302");
        var system = scn.GetLSCard("dantooine");
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetLSCard("lightmaker"), scn.GetLSCard("corvette"), scn.GetDSCard("destroyer"), scn.GetDSCard("destroyer2"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("pilot"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(4);
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment(); i++)
            step(scn);
        return scn.GetUnpaidDSAttrition();
    }

    @Test
    public void LightmakerPrintedTextDoesNotAddToAttrition() {
        assertEquals(attritionWithDestinyFour("209_30") - 2, attritionWithDestinyFour("209_30o"));
    }

    @Test
    public void LightmakerPrintedTextState() {
        assertState(atScarif("209_30o").GetLSCard("lightmaker").getBlueprint(), "209_30", "Printed", LocalDate.of(2018, 7, 6), "Permanent pilot provides ability of 2. Cancels opponent's immunity to attrition here. While at Scarif, adds 2 to attempts to 'blow away' Shield Gate.");
    }
}
