package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Power Of The Hutt (V) (221_27): older texts.  */
public class Card_221_027_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start(String id, boolean nalHutta) {
        var scn = game(cards("leia", "13_29", "han", "1_11"), cards("power", id, "influence", "221_21", "jabba", "112_14", "nalhutta", "6_168", "chamber", "6_162", "fett", "105_4"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        if (nalHutta) scn.MoveLocationToTable(scn.GetDSCard("nalhutta"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("power"));
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("jabba"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"), scn.GetDSCard("fett"));
        return scn;
    }

    @Test
    public void PowerOfTheHuttPrintedText() {
        var power = start("221_27o", true).GetDSCard("power");
        assertTextState(power, "221_27", "Printed", LocalDate.of(2023, 6, 18));
        assertGameText("Deploy on table. While Nal Hutta on table and your alien at Audience Chamber, [Reflections III] Leia's game text is canceled and, once during opponent's turn, may activate 1 Force. Once per turn, may [download] Hutt Influence, Bib, or a barge. [Immune to Alter.]", power);
    }

    @Test
    public void PowerOfTheHuttPrintedCancelsAllOfLeiasGameText() {
        for (String id : List.of("221_27o", "221_27")) {
            var scn = start(id, true);
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(id.equals("221_27o"), scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), scn.GetLSCard("leia")));
        }
        var scn = start("221_27o", false);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), scn.GetLSCard("leia")));
    }

    @Test
    public void PowerOfTheHuttPrintedActivatesOneForceDuringOpponentsTurn() {
        var scn = start("221_27o", true);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("power"), "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetDSForcePileCount());
    }
}
