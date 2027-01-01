package com.gempukku.swccgo.cards.set1102.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Send A Detachment Down (V), printed text of the slip: retrieves the destiny number of the stolen target. */
public class Card_1102_044_TextStates_Tests {
    @Test
    public void SendADetachmentDownPrintedTextRetrievesDestinyNumberOfTheStolenCard() {
        // R2-D2 (destiny 1) is lower than 3, C-3PO (3) or the blaster rifle with its own destiny number
        for (String target : new String[]{"1_24", "1_152"}) {
            var scn = scenario("D:detachment=1102_44o", "D:trooper=1_194", "D:l1=1_168", "D:l2=1_171", "D:l3=1_172", "D:l4=1_177", "D:l5=1_179", "D:l6=1_180", "D:l7=1_181",
                    "L:target=" + target, "L:luke=1_19");
            var detachment = scn.GetDSCard("detachment");
            var trooper = scn.GetDSCard("trooper");
            var card = scn.GetLSCard("target");
            var luke = scn.GetLSCard("luke");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, luke);
            if (target.equals("1_24")) scn.MoveCardsToLocation(site, card);
            else scn.AttachCardsTo(luke, card);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
            scn.MoveCardsToDSHand(detachment);
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("l1"), scn.GetDSCard("l2"), scn.GetDSCard("l3"), scn.GetDSCard("l4"), scn.GetDSCard("l5"), scn.GetDSCard("l6"), scn.GetDSCard("l7"));
            toPhase(scn, scn.DS, Phase.DEPLOY, 6);
            scn.DSPlayCard(detachment);
            stepUntil(scn, () -> selectable(scn, scn.DS, card));
            scn.DSChooseCard(card);
            stepUntil(scn, () -> selectable(scn, scn.DS, trooper));
            scn.DSChooseCard(trooper);
            stepUntil(scn, () -> detachment.getAttachedTo() == card);
            int destiny = Math.round(card.getBlueprint().getDestiny());
            scn.MoveCardsToLocation(site, trooper);
            // no choice is offered: "you retrieve Force"
            stepUntil(scn, () -> scn.GetDSLostPileCount() == 7 - destiny);
            assertTrue(scn.IsAttachedTo(trooper, detachment));
            assertEquals(3, scn.GetPower(trooper));
            assertEquals(scn.DS, card.getOwner());
        }
    }
}
