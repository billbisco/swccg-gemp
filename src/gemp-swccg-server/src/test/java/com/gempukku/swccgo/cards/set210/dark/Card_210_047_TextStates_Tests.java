package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static org.junit.Assert.assertEquals;

/**
 * Insignificant Rebellion (V) as first published (210_47o): Do They Have A Code Clearance? does not modify forfeit
 * values, and your Lost Interrupts go to Lost Pile.
 */
public class Card_210_047_TextStates_Tests {
    private static VirtualTableScenario onTable(String rebellion) {
        var scn = start("trooper=1_28", "rebellion=" + rebellion + " clearance=12_131 piett=215_22 emperor=9_109 lightning=9_136");
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("rebellion"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("piett"));
        return scn;
    }

    @Test
    public void InsignificantRebellionPrintedTextStopsCodeClearanceFromModifyingForfeit() {
        for (String rebellion : new String[]{"210_47", "210_47o"}) {
            var scn = onTable(rebellion);
            int forfeit = scn.GetForfeit(scn.GetDSCard("piett"));
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("clearance"));
            assertEquals(rebellion, rebellion.equals("210_47") ? forfeit + 3 : forfeit, scn.GetForfeit(scn.GetDSCard("piett")));
        }
    }

    @Test
    public void InsignificantRebellionPrintedTextLeavesLostInterruptsInLostPile() {
        for (String rebellion : new String[]{"210_47", "210_47o"}) {
            var scn = onTable(rebellion);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("emperor"), scn.GetLSCard("trooper"));
            scn.MoveCardsToDSHand(scn.GetDSCard("lightning"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.PrepareDSDestiny(6);
            scn.DSPlayCard(scn.GetDSCard("lightning"), "LOST");
            if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("emperor")))
                scn.DSChooseCard(scn.GetDSCard("emperor"));
            if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("trooper")))
                scn.DSChooseCard(scn.GetLSCard("trooper"));
            for (int i = 0; i < 30 && !scn.AwaitingLSControlPhaseActions(); i++)
                step(scn);
            assertEquals(rebellion, rebellion.equals("210_47") ? "OUT_OF_PLAY" : "LOST_PILE", scn.GetDSCard("lightning").getZone().name().replace("TOP_OF_", ""));
        }
    }

    @Test
    public void InsignificantRebellionPrintedTextState() {
        assertState(onTable("210_47o").GetDSCard("rebellion").getBlueprint(), "210_47", "Printed", LocalDate.of(2021, 1, 1), "If Ralltiir Operations on table, deploy on table. Forfeit values are not modified by Do They Have A Code Clearance?. Once per battle, when you draw battle destiny, may exchange a card in hand with a card of same card type in Lost Pile. [Immune to Alter.]");
    }
}
