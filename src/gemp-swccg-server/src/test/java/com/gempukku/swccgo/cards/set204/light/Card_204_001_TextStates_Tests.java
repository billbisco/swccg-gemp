package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** BB-8 (Beebee-Ate): original text (2018). */
public class Card_204_001_TextStates_Tests {
    @Test
    public void BB8OriginalText() {
        info("204_1o", "Printed", LocalDate.of(2018, 7, 8),
                "If just forfeited from a site, opponent may capture BB-8. While a captive, adds 1 to Force drains at same site. During your control phase, if at a battleground site and present with a Resistance character, opponent loses 1 Force.");
    }

    @Test
    public void BB8JustForfeitedFromASiteMayBeCapturedAndAddsToForceDrainsWhileCaptive() {
        var scn = scenario("L:bb8=204_1o", "L:rey=204_9", "D:vader=1_168", "D:trooper=1_194");
        var bb8 = scn.GetLSCard("bb8");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, bb8, scn.GetLSCard("rey"), scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        scn.LSPayBattleDamageFromCardInPlay(bb8);
        stepUntil(scn, () -> offered(scn, scn.DS, bb8, "Capture"));
        scn.DSUseCardAction(bb8, "Capture");
        scn.PassAllResponses();
        scn.DSChoose("Seize");
        scn.DSChooseCard(scn.GetDSCard("vader"));
        assertTrue(bb8.isCaptive());
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("vader"), bb8));
        assertEquals(2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, scn.DS), 0.001);
    }

    @Test
    public void BB8PresentWithAResistanceCharacterMakesOpponentLoseOneForceDuringYourControlPhase() {
        for (String id : new String[]{"204_1o", "204_1"}) {
            var scn = scenario("L:bb8=" + id, "L:rey=204_9", "D:trooper=1_194");
            var bb8 = scn.GetLSCard("bb8");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), bb8, scn.GetLSCard("rey"));
            scn.SkipToLSTurn(Phase.CONTROL);
            boolean original = id.endsWith("o");
            assertEquals(id, original, scn.LSCardActionAvailable(bb8, "Make opponent lose 1 Force"));
            if (original) {
                int life = scn.GetDSLifeForceRemaining();
                scn.LSUseCardAction(bb8, "Make opponent lose 1 Force");
                for (int i = 0; i < 6 && !scn.AwaitingDSForceLossPayment(); ++i)
                    scn.PlayerPass(scn.GetDecidingPlayer());
                scn.DSPayForceLossFromReserveDeck();
                again(scn, scn.LS);
                assertEquals(life - 1, scn.GetDSLifeForceRemaining());
                assertFalse(scn.LSCardActionAvailable(bb8, "Make opponent lose 1 Force"));
            }
        }
    }
}
