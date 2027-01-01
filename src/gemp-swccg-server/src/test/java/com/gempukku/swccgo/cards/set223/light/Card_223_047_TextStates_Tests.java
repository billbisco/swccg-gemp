package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Scomp Link Access (V) (223_47): older texts.  */
public class Card_223_047_TextStates_Tests extends ModernTextStateTestBase {
    @Test
    public void ScompLinkAccessPrintedText() {
        var scn = game(cards("access", "223_47o"), cards());
        assertTextState(scn.GetLSCard("access"), "223_47", "Printed", LocalDate.of(2024, 7, 20));
        assertGameText("Once per game, 'BEEP-BOOP' (a [Grabber] card stacks a just played opponent's Interrupt; this does not count towards any [Grabber] card's once per game limit). OR Once per game, 'WHAAOW!' (lose your droid at a Scomp link to cancel a battle just initiated at same or related interior site).", scn.GetLSCard("access"));
    }

    @Test
    public void ScompLinkAccessPrintedStacksOnOpponentsGrabberToo() {
        for (String id : List.of("223_47o", "223_47")) {
            var scn = game(cards("access", id, "han", "1_11", "bait", "1_28"), cards("allegations", "12_128", "crew", "1_266"));
            scn.StartGame();
            var crew = scn.GetDSCard("crew");
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("allegations"));
            scn.MoveCardsToDSHand(crew);
            scn.MoveCardsToLSHand(scn.GetLSCard("access"), scn.GetLSCard("bait"));
            ready(scn, DS, Phase.CONTROL, 3);
            scn.DSPlayCard(crew);
            boolean offered = offeredBefore(scn, LS, scn.GetLSCard("access"), "BEEP-BOOP", () -> !scn.GetCurrentDecision().getText().contains("ptional"));
            assertEquals(id.equals("223_47o"), offered);
            if (!offered) continue;
            scn.LSPlayCard(scn.GetLSCard("access"), "BEEP-BOOP");
            if (mayChoose(scn, LS, scn.GetDSCard("allegations"))) scn.LSChooseCard(scn.GetDSCard("allegations"));
            scn.PassAllResponses();
            assertTrue(scn.IsStackedOn(scn.GetDSCard("allegations"), crew));
        }
    }
}
