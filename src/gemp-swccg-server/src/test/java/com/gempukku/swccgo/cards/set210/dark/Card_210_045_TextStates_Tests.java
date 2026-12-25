package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.DS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.inLostPile;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.inReserveDeck;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Silence Is Golden (V) as first printed (210_45o): Forced Servitude may be taken from Reserve Deck and is not
 * canceled; Levitation cancels this Effect.
 */
public class Card_210_045_TextStates_Tests {
    private static VirtualTableScenario onTable(String silence) {
        var scn = start("levitation=4_54", "silence=" + silence + " servitude=106_14 wuher=1_201 st1=1_194");
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("silence"));
        return scn;
    }

    @Test
    public void SilenceIsGoldenPrintedTextTakesForcedServitudeFromReserveDeckAndLeavesItOnTable() {
        var scn = onTable("210_45o");
        var servitude = scn.GetDSCard("servitude");
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        inReserveDeck(scn, servitude);
        scn.DSUseCardAction(scn.GetDSCard("silence"), "from Reserve Deck");
        for (int i = 0; i < 6 && !mayChoose(scn, DS, servitude); i++)
            step(scn);
        scn.DSChooseCard(servitude);
        for (int i = 0; i < 12 && servitude.getZone() != Zone.ATTACHED; i++) {
            if (scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation()))
                scn.DSChooseCard(scn.GetLSStartingLocation());
            else
                step(scn);
        }
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), servitude));
    }

    @Test
    public void SilenceIsGoldenPrintedTextDoesNotCancelForcedServitude() {
        for (String silence : new String[]{"210_45", "210_45o"}) {
            var scn = onTable(silence);
            scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetDSCard("servitude"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(silence, silence.equals("210_45o"), scn.IsAttachedTo(scn.GetLSStartingLocation(), scn.GetDSCard("servitude")));
        }
    }

    @Test
    public void SilenceIsGoldenPrintedTextIsCanceledByLevitation() {
        for (String silence : new String[]{"210_45", "210_45o"}) {
            var scn = onTable(silence);
            scn.MoveCardsToLSHand(scn.GetLSCard("levitation"));
            scn.SkipToLSTurn(Phase.CONTROL);
            boolean may = scn.LSCardPlayAvailable(scn.GetLSCard("levitation"), "Cancel Silence Is Golden");
            assertEquals(silence, silence.equals("210_45o"), may);
            if (may) {
                scn.LSPlayCard(scn.GetLSCard("levitation"), "Cancel Silence Is Golden");
                if (scn.LSHasCardChoiceAvailable(scn.GetDSCard("silence")))
                    scn.LSChooseCard(scn.GetDSCard("silence"));
                scn.PassAllResponses();
                assertTrue(inLostPile(scn.GetDSCard("silence")));
            }
        }
    }

    @Test
    public void SilenceIsGoldenPrintedTextState() {
        assertState(onTable("210_45o").GetDSCard("silence").getBlueprint(), "210_45", "Printed", LocalDate.of(2019, 1, 7), "Deploy on table. Your droids are destiny +1. Once per turn, if you just drew a non-[Presence] droid for destiny, may take that droid into hand. Once per turn, may [download] Droid Workshop, Forced Servitude, Incinerator, or Wuher. [Immune to Alter.]");
    }
}
