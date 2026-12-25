package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.ForceRetrievalModifier;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.asked;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static org.junit.Assert.assertEquals;

/** Flash Of Insight (V), printed text of the slip: top card of Lost Pile to Used Pile. */
public class Card_1105_006_TextStates_Tests {
    @Test
    public void FlashOfInsightPrintedTextPlacesTopCardOfLostPileInUsedPileWithoutRetrieving() {
        for (boolean byAction : new boolean[]{true, false}) {
            var scn = scenario("L:flash=1105_6o", "L:top=1_17", "L:under=1_19", "D:x=1_194");
            var flash = scn.GetLSCard("flash");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(flash);
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("under"), scn.GetLSCard("top"));
            // Force retrieval is no part of this text
            scn.ApplyAdHocModifier(new ForceRetrievalModifier(scn.GetLSStartingLocation(), -10, scn.LS));
            PhysicalCardImpl top = scn.GetTopOfLSLostPile();
            scn.SkipToLSTurn(Phase.DRAW);
            if (byAction)
                scn.LSUseCardAction(flash, "Place in Used Pile");
            else
                scn.LSPass();
            stepUntil(scn, () -> zone(top) != Zone.LOST_PILE);
            assertEquals(Zone.USED_PILE, zone(top));
            assertEquals(Zone.USED_PILE, zone(flash));
            assertEquals(1, scn.GetLSLostPileCount());
        }
    }

    @Test
    public void FlashOfInsightCurrentTextRetrievesSoLessRetrievalKeepsTheCardLost() {
        var scn = scenario("L:flash=1105_6", "L:top=1_17", "D:x=1_194");
        var flash = scn.GetLSCard("flash");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(flash);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("top"));
        scn.ApplyAdHocModifier(new ForceRetrievalModifier(scn.GetLSStartingLocation(), -10, scn.LS));
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSUseCardAction(flash, "Place in Used Pile");
        stepUntil(scn, () -> asked(scn, scn.LS, "Yes"));
        scn.LSChooseYes();
        settle(scn);
        assertEquals(Zone.LOST_PILE, zone(scn.GetLSCard("top")));
    }
}
