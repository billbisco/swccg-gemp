package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.DS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.inReserveDeck;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.passUntil;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Jabba's Space Cruiser (V) as first printed (210_34o): the alien leader is deployed aboard for free.
 */
public class Card_210_034_TextStates_Tests {
    private static int forceUsed(String cruiser) {
        var scn = start("", "cruiser=" + cruiser + " dantooine=1_282 jabba=7_182");
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToDSHand(scn.GetDSCard("cruiser"));
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        inReserveDeck(scn, scn.GetDSCard("jabba"));
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("cruiser"));
        scn.DSChooseCard(scn.GetDSCard("dantooine"));
        assertTrue(passUntil(scn, DS, scn.GetDSCard("cruiser"), "alien leader"));
        scn.DSUseCardAction(scn.GetDSCard("cruiser"), "alien leader");
        for (int i = 0; i < 20 && !scn.AwaitingLSDeployPhaseActions(); i++) {
            if (mayChoose(scn, DS, scn.GetDSCard("jabba")))
                scn.DSChooseCard(scn.GetDSCard("jabba"));
            else
                step(scn);
        }
        assertTrue(scn.IsAboard(scn.GetDSCard("cruiser"), scn.GetDSCard("jabba")));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void JabbasSpaceCruiserPrintedTextDeploysTheAlienLeaderForFree() {
        //the cruiser costs 4 and Jabba 3
        assertEquals(4, forceUsed("210_34o"));
        assertEquals(7, forceUsed("210_34"));
    }

    @Test
    public void JabbasSpaceCruiserPrintedTextState() {
        var scn = start("", "cruiser=210_34o");
        assertState(scn.GetDSCard("cruiser").getBlueprint(), "210_34", "Printed", LocalDate.of(2019, 1, 7), "May add 1 alien pilot and 6 passengers. Permanent pilot provides ability of 2. When deployed, you may [download] an alien leader aboard for free. Immune to attrition < 5.");
    }
}
