package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.inLostPile;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.stepTo;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Stardust as first printed (209_18o: opponent loses 2 Force) and PC-E1 (209_18o1: 1 Force): neither is relocated
 * to Data Vault when it leaves table while inactive.
 */
public class Card_209_018_TextStates_Tests {
    private static VirtualTableScenario onLeia(String stardust) {
        var scn = start("stardust=" + stardust + " vault=209_25 leia=1_17", "emperor=9_109 st1=1_194 lightning=9_136 vader=1_168");
        scn.MoveLocationToTable(scn.GetLSCard("vault"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("stardust"));
        return scn;
    }

    private static int forceLost(String stardust, boolean useAction) {
        var scn = onLeia(stardust);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        if (useAction)
            scn.LSUseCardAction(scn.GetLSCard("stardust"), "Make opponent lose");
        stepTo(scn, LS, Phase.DEPLOY);
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void StardustPrintedTextMakesOpponentLoseTwoForce() {
        //test1: by the action; test2: at the end of the control phase, as it is not optional
        assertEquals(2, forceLost("209_18o", true)); //test1
        assertEquals(2, forceLost("209_18o", false)); //test2
        assertEquals(1, forceLost("209_18o1", true));
        assertEquals(1, forceLost("209_18", true));
    }

    private static boolean backOnDataVault(String stardust, boolean captive) {
        var scn = onLeia(stardust);
        var site = scn.GetDSStartingLocation();
        var leia = scn.GetLSCard("leia");
        scn.MoveCardsToLocation(site, scn.GetDSCard("emperor"), scn.GetDSCard("st1"));
        if (captive) {
            scn.CaptureCardWith(scn.GetDSCard("st1"), leia);
            scn.AttachCardsTo(leia, scn.GetLSCard("stardust"));
            assertTrue(leia.isCaptive());
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("lightning"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(7);
        scn.DSPlayCard(scn.GetDSCard("lightning"), "LOST");
        if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("emperor")))
            scn.DSChooseCard(scn.GetDSCard("emperor"));
        scn.DSChooseCard(leia);
        for (int i = 0; i < 40 && !scn.AwaitingLSControlPhaseActions() && !scn.AwaitingDSControlPhaseActions(); i++)
            step(scn);
        assertTrue(inLostPile(leia));
        return scn.IsAttachedTo(scn.GetLSCard("vault"), scn.GetLSCard("stardust"));
    }

    @Test
    public void StardustOlderTextsAreNotRelocatedToDataVaultWhileInactive() {
        //test1: on a free spy; test2: on a captive the text is inactive; "even if inactive" is on the current card only
        for (String stardust : new String[]{"209_18o", "209_18o1", "209_18"}) {
            assertTrue(stardust, backOnDataVault(stardust, false)); //test1
            assertEquals(stardust, stardust.equals("209_18"), backOnDataVault(stardust, true)); //test2
        }
    }

    @Test
    public void StardustTextStates() {
        assertState(onLeia("209_18o").GetLSCard("stardust").getBlueprint(), "209_18", "Printed", LocalDate.of(2018, 7, 6), "Deploy on Data Vault. At any time, may relocate Stardust to your spy present. During your control phase, if on your spy at a battleground you occupy, opponent loses 2 Force. If about to leave table, relocate to Data Vault (if possible). [Immune to Alter.]");
        assertState(onLeia("209_18o1").GetLSCard("stardust").getBlueprint(), "209_18", "PC-E1", LocalDate.of(2020, 10, 15), "Deploy on Data Vault. At any time, may relocate Stardust to your spy present. During your control phase, if on your spy at a battleground you occupy, opponent loses 1 Force. If about to leave table, relocate to Data Vault (if possible). [Immune to Alter.]");
    }
}
