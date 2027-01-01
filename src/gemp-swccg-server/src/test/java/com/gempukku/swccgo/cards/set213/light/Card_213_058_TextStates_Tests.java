package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.*;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 213_58 against the current card. */
public class Card_213_058_TextStates_Tests {
    @Test
    public void LeiasResistanceTransportPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "213_58o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "213_58", "Printed", LocalDate.of(2020, 11, 9),
                "May add 2 pilots and 5 passengers. Permanent pilot provides ability of 2. Deploys and moves like a starfighter. When deployed, may [download] a female Resistance character aboard for free.");
        assertEquals(3, card.getDestiny(), 0.01);
        assertEquals(3, card.getDeployCost(), 0.01);
        assertEquals(3, card.getPower(), 0.01);
        assertEquals(4, card.getArmor(), 0.01);
        assertEquals(3, card.getHyperspeed(), 0.01);
        assertEquals(5, card.getForfeit(), 0.01);
    }

    @Test
    public void LeiasResistanceTransportPrintedDeploysAFemaleResistanceCharacterAboardForFree() {
        // Rey's deploy cost is 4
        assertEquals(forceUsed("213_58") - 4, forceUsed("213_58o"));
    }

    private static int forceUsed(String id) {
            var scn = started(cards("transport", id, "rey", "204_9", "finn", "204_6", "tibrin", "6_87"), cards());
            var transport = scn.GetLSCard("transport");
            var rey = scn.GetLSCard("rey");
            scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
            scn.MoveCardsToHand(transport);
            ready(scn, LS, 10, Phase.DEPLOY);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCard(transport);
            choose(scn, LS, scn.GetLSCard("tibrin"));
            for (int i = 0; i < 20 && !offered(scn, LS, transport, "Deploy Resistance female"); i++)
                step(scn);
            scn.MoveCardsToTopOfLSReserveDeck(rey, scn.GetLSCard("finn"));
            scn.LSUseCardAction(transport, "Deploy Resistance female");
            for (int i = 0; i < 20 && !mayChoose(scn, LS, rey); i++)
                step(scn);
            assertFalse(mayChoose(scn, LS, scn.GetLSCard("finn")));
            scn.LSChooseCard(rey);
            settle(scn);
            assertTrue(scn.IsAboard(transport, rey));
            return force - scn.GetLSForcePileCount();
    }
}
