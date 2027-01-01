package com.gempukku.swccgo.cards.set205.light;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** Leia Of Alderaan (V): original text (2018). */
public class Card_205_005_TextStates_Tests {
    @Test
    public void LeiaOfAlderaanOriginalText() {
        info("205_5o", "Printed", LocalDate.of(2018, 7, 8),
                "Deploy on a Rebel leader. Opponent may not cancel or reduce Force drains at same battleground. If on Leia, she is a general, power +2, and, once per turn, may cancel the immunity to attrition of a character (or game text of a [Jabba's Palace] alien) here for remainder of turn.");
    }

    @Test
    public void LeiaOfAlderaanDeploysOnAnyRebelLeader() {
        for (String id : new String[]{"205_5o", "205_5"}) {
            var scn = scenario("L:effect=" + id, "L:leader=1_10", "L:trooper=1_28", "D:x=1_194");
            var leader = scn.GetLSCard("leader");
            scn.StartGame();
            scn.MoveCardsToLSHand(scn.GetLSCard("effect"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leader, scn.GetLSCard("trooper"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertTrue(leader.getBlueprint().hasKeyword(Keyword.LEADER));
            assertEquals(id, id.endsWith("o"), scn.LSDeployAvailable(scn.GetLSCard("effect")));
        }
    }

    @Test
    public void LeiaOfAlderaanOnLeiaMakesHerAGeneralAndCancelsImmunityToAttrition() {
        var scn = scenario("L:effect=205_5o", "L:leia=1_17", "D:vader=1_168");
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia, vader);
        int power = scn.GetPower(leia);
        assertFalse(scn.HasKeyword(leia, Keyword.GENERAL));
        scn.AttachCardsTo(leia, scn.GetLSCard("effect"));
        assertTrue(scn.HasKeyword(leia, Keyword.GENERAL));
        assertEquals(power + 2, scn.GetPower(leia));
        assertTrue(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), vader));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("effect"), "Cancel a character's immunity");
        scn.LSChooseCard(vader);
        settle(scn);
        assertFalse(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), vader));
        again(scn, scn.LS);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("effect"), "Cancel a character's immunity"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), vader));
    }

    @Test
    public void LeiaOfAlderaanOnLeiaCancelsAJabbasPalaceAliensGameText() {
        var scn = scenario("L:effect=205_5o", "L:leia=1_17", "D:alien=6_113", "D:other=1_194");
        var alien = scn.GetDSCard("alien");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"), alien, scn.GetDSCard("other"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("effect"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("effect"), "Cancel a [Jabba's Palace] alien");
        if (scn.LSHasCardChoiceAvailable(alien)) {
            assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("other")));
            scn.LSChooseCard(alien);
        }
        settle(scn);
        assertTrue(alien.isGameTextCanceled());
    }
}
