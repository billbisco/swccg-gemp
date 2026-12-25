package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Luke's Bionic Hand: the first published text (200_33o) against today's card (200_33). */
public class Card_200_033_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario battle(String id, String site) {
        var scn = table(cards("hand=" + id, "luke=208_8", "jess=6_21", "leia=1_17", "sense=1_109", "clash=5_38", "blaster=1_152", "plaza=5_84"), cards("storm=1_194", "storm2=1_194"));
        if (site != null) scn.MoveLocationToTable(scn.GetLSCard(site));
        var at = site == null ? scn.GetDSStartingLocation() : scn.GetLSCard(site);
        scn.MoveCardsToLocation(at, scn.GetLSCard("luke"), scn.GetDSCard("storm"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("hand"));
        scn.MoveCardsToLSHand(scn.GetLSCard("jess"), scn.GetLSCard("leia"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("sense"), scn.GetLSCard("clash"));
        stepTo(scn, LS, Phase.BATTLE);
        scn.LSInitiateBattle(at);
        return scn;
    }

    @Test
    public void LukesBionicHandOriginalText() {
        identity("200_33o", "Printed", "Deploy on Luke. Luke's power and immunity to attrition are +2. During battle at a battleground, may exchange a card in hand with an Interrupt in Lost Pile. This device lost if Luke Disarmed.",
                Icon.DEVICE, Icon.CLOUD_CITY, Icon.VIRTUAL_SET_0);
    }

    private boolean mayExchange(VirtualTableScenario scn) {
        return offeredUntil(scn, LS, scn.GetLSCard("hand"), "Exchange", () -> !scn.IsActiveBattle() || scn.IsReachedDamageSegment());
    }

    @Test
    public void LukesBionicHandOriginalExchangesInEveryBattleNotOncePerGame() {
        for (String id : List.of("200_33o", "200_33")) {
            var scn = battle(id, null);
            assertTrue(mayExchange(scn));
            scn.LSUseCardAction(scn.GetLSCard("hand"), "Exchange");
            for (int i = 0; i < 20 && !scn.GetLSHand().contains(scn.GetLSCard("sense")); i++) {
                if (mayChoose(scn, LS, scn.GetLSCard("jess"))) scn.LSChooseCard(scn.GetLSCard("jess"));
                else if (mayChoose(scn, LS, scn.GetLSCard("sense"))) scn.LSChooseCard(scn.GetLSCard("sense"));
                else step(scn);
            }
            assertInHand(scn.GetLSCard("sense"));
            stepTo(scn, DS, Phase.CONTROL);
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("clash"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm2"), scn.GetLSCard("luke"));
            stepTo(scn, LS, Phase.BATTLE);
            scn.LSInitiateBattle(scn.GetDSStartingLocation());
            assertEquals(id.endsWith("o"), mayExchange(scn));
        }
    }

    @Test
    public void LukesBionicHandOriginalNeedsABattleground() {
        assertFalse(mayExchange(battle("200_33o", "plaza")));
        assertTrue(mayExchange(battle("200_33", "plaza")));
    }
}
