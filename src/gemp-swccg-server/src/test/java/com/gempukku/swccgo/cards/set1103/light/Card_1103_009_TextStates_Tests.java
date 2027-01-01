package com.gempukku.swccgo.cards.set1103.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** For Luck (V), printed text of the slip: exchanges a Lost Pile card with one on the Colo Claw Fish. */
public class Card_1103_009_TextStates_Tests {
    @Test
    public void ForLuckPrintedTextExchangesOpponentsLostPileCardWithTheCardOnTheirColoClawFishOncePerGame() {
        for (String id : new String[]{"1103_9o", "1103_9"}) {
            var scn = scenario("L:luck=" + id, "D:fish=13_60", "D:stacked=1_168", "D:lost=1_194", "L:x=1_28");
            var luck = scn.GetLSCard("luck");
            var fish = scn.GetDSCard("fish");
            var stacked = scn.GetDSCard("stacked");
            var lost = scn.GetDSCard("lost");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(luck);
            scn.MoveCardsToDSSideOfTable(fish);
            scn.StackCardsOn(fish, stacked);
            scn.MoveCardsToTopOfDSLostPile(lost);
            scn.SkipToLSTurn(Phase.CONTROL);
            boolean original = id.endsWith("o");
            assertEquals(id, original, scn.LSCardActionAvailable(luck, "Exchange"));
            if (original) {
                scn.LSUseCardAction(luck, "Exchange");
                again(scn, scn.LS);
                assertTrue(scn.IsStackedOn(fish, lost));
                assertEquals(Zone.LOST_PILE, zone(stacked));
                assertFalse(scn.LSCardActionAvailable(luck, "Exchange"));
                scn.SkipToDSTurn();
                scn.SkipToLSTurn(Phase.CONTROL);
                assertFalse(scn.LSCardActionAvailable(luck, "Exchange"));
            }
        }
    }
}
