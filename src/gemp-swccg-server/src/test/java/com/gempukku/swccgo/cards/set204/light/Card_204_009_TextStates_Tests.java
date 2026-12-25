package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static org.junit.Assert.assertEquals;

/** Rey: original text (2018). */
public class Card_204_009_TextStates_Tests {
    @Test
    public void ReyOriginalText() {
        info("204_9o", "Printed", LocalDate.of(2018, 7, 8),
                "[Pilot] 3. When deployed, may take any card from Used Pile into hand; reshuffle. Your total battle destiny here is +1. Once per turn, may draw bottom card of your Force Pile. Immune to attrition < 3 (< 6 if on Jakku).");
    }

    @Test
    public void ReyTakesACardFromUsedPileEachTimeSheIsDeployed() {
        for (String id : new String[]{"204_9o", "204_9"}) {
            var scn = scenario("L:rey=" + id, "L:a=1_28", "L:b=1_28", "D:x=1_194");
            var rey = scn.GetLSCard("rey");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            for (String card : new String[]{"a", "b"}) {
                scn.MoveCardsToLSHand(rey);
                toPhase(scn, scn.LS, Phase.DEPLOY, 8);
                scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard(card));
                scn.LSDeployCard(rey);
                scn.LSChooseCard(site);
                stepUntil(scn, () -> offered(scn, scn.LS, rey, "Take card into hand") || scn.AwaitingDSDeployPhaseActions());
                boolean offered = offered(scn, scn.LS, rey, "Take card into hand");
                assertEquals(id + " " + card, id.endsWith("o") || card.equals("a"), offered);
                if (offered) {
                    scn.LSUseCardAction(rey);
                    stepUntil(scn, () -> scn.LSHasCardChoiceAvailable(scn.GetLSCard(card)) && !scn.LSGetDecision().getDecisionParameters().containsKey("actionId"));
                    scn.LSChooseCard(scn.GetLSCard(card));
                    again(scn, scn.LS);
                    assertEquals(id + " " + card, Zone.HAND, scn.GetLSCard(card).getZone());
                }
            }
        }
    }
}
