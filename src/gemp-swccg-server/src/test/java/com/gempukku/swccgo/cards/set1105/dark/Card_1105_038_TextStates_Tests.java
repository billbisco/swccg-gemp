package com.gempukku.swccgo.cards.set1105.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Flagship (V), printed text of the slip: also takes Field Promotion into hand. */
public class Card_1105_038_TextStates_Tests {
    @Test
    public void FlagshipPrintedTextTakesFieldPromotionIntoHand() {
        for (String id : new String[]{"1105_38o", "1105_38"}) {
            var scn = scenario("D:flagship=" + id, "D:devastator=1_301", "D:tatooine=1_289", "D:promotion=4_121", "D:recall=1_231", "D:piett=215_22", "L:x=1_28");
            var flagship = scn.GetDSCard("flagship");
            var promotion = scn.GetDSCard("promotion");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("devastator"));
            scn.AttachCardsTo(scn.GetDSCard("devastator"), flagship);
            toPhase(scn, scn.DS, Phase.DEPLOY, 4);
            scn.MoveCardsToTopOfDSReserveDeck(promotion, scn.GetDSCard("recall"), scn.GetDSCard("piett"));
            scn.DSUseCardAction(flagship, "into hand");
            stepUntil(scn, () -> selectable(scn, scn.DS, scn.GetDSCard("piett")));
            boolean original = id.endsWith("o");
            assertEquals(id, original, selectable(scn, scn.DS, promotion));
            assertEquals(id, original, selectable(scn, scn.DS, scn.GetDSCard("recall")));
            scn.DSChooseCard(original ? promotion : scn.GetDSCard("piett"));
            again(scn, scn.DS);
            assertEquals(original ? Zone.HAND : Zone.RESERVE_DECK, zone(promotion));
            assertFalse(scn.DSCardActionAvailable(flagship, "into hand"));
        }
    }
}
