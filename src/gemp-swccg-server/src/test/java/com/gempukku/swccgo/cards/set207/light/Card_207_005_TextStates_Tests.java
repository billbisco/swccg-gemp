package com.gempukku.swccgo.cards.set207.light;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** General Leia Organa: original text and lore (2018). */
public class Card_207_005_TextStates_Tests {
    @Test
    public void GeneralLeiaOrganaOriginalTextAndLore() {
        var card = info("207_5o", "Printed", LocalDate.of(2018, 7, 8),
                "While at a war room or battleground, game text of Admiral's Orders is suspended and whenever you initiate a battle with a Resistance character, retrieve 1 Force (2 if initiating against a First Order character). Immune to attrition < 4.");
        assertEquals("Leader.", card.getLore());
        assertTrue(card.hasKeyword(Keyword.LEADER));
        assertFalse(card.hasKeyword(Keyword.FEMALE));
    }

    @Test
    public void GeneralLeiaOrganaSuspendsAdmiralsOrders() {
        for (String id : new String[]{"207_5o", "207_5"}) {
            var scn = scenario("L:leia=" + id, "D:order=9_92", "D:x=1_194");
            var order = scn.GetDSCard("order");
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(order);
            scn.MoveCardsToLSHand(scn.GetLSCard("leia"));
            toPhase(scn, scn.LS, Phase.DEPLOY, 8);
            assertFalse(order.isSuspended() || order.isGameTextCanceled());
            scn.LSDeployCard(scn.GetLSCard("leia"));
            scn.LSChooseCard(scn.GetLSStartingLocation());
            settle(scn);
            assertEquals(id, id.endsWith("o"), order.isSuspended());
            assertEquals(id, !id.endsWith("o"), order.isGameTextCanceled());
        }
    }
}
