package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.*;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 213_35 against the current card. */
public class Card_213_035_TextStates_Tests {
    @Test
    public void CaptainLandoCalrissianPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "213_35o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "213_35", "Printed", LocalDate.of(2020, 11, 9),
                "[Pilot] 2. If a battle was just initiated here, may exchange a card in hand with an Interrupt of destiny = 4 from Reserve Deck; reshuffle. Once per game, if you have completed a Kessel Run, may return Lando to hand.");
        assertEquals(3, card.getDestiny(), 0.01);
        assertEquals(2, card.getDeployCost(), 0.01);
        assertEquals(2, card.getPower(), 0.01);
        assertEquals(3, card.getAbility(), 0.01);
        assertEquals(4, card.getForfeit(), 0.01);
    }

    @Test
    public void CaptainLandoCalrissianPrintedMayReturnOpponentsLandoToHand() {
        for (String id : new String[]{"213_35o", "213_35"}) {
            var scn = started(cards("lando", id, "run", "1_52"), cards("brokerLando", "217_13"));
            var lando = scn.GetLSCard("lando");
            var darkLando = scn.GetDSCard("brokerLando");
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), lando);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), darkLando);
            stepTo(scn, LS, Phase.CONTROL);
            assertFalse(scn.LSCardActionAvailable(lando, "Return"));
            scn.game().getModifiersQuerying().completedUtinniEffect(LS, scn.GetLSCard("run"));
            stepTo(scn, LS, Phase.DEPLOY);
            scn.LSUseCardAction(lando, "Return");
            if (id.equals("213_35o")) {
                assertTrue(mayChoose(scn, LS, lando));
                scn.LSChooseCard(darkLando);
                settle(scn);
                assertEquals(Zone.HAND, darkLando.getZone());
                assertAtLocation(scn.GetLSStartingLocation(), lando);
                stepTo(scn, LS, Phase.DEPLOY);
                assertFalse(scn.LSCardActionAvailable(lando, "Return"));
            }
            else {
                settle(scn);
                assertInHand(lando);
                assertAtLocation(scn.GetDSStartingLocation(), darkLando);
            }
        }
    }
}
