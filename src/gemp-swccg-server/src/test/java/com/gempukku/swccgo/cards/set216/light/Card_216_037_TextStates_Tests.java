package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 216_37 against the current card. */
public class Card_216_037_TextStates_Tests {
    @Test
    public void MasterQuiGonJinnAnOldFriendPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "216_37o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "216_37", "Printed", LocalDate.of(2021, 9, 3),
                "While 'communing': You may not deploy Rebels; Jedi Council members are destiny +1; your total power in battles is +1 for each Jedi 'communing'; once per turn, may place a card from hand on Used Pile to draw top card of Force Pile.");
        assertEquals(1, card.getDestiny(), 0.01);
        assertEquals(7, card.getDeployCost(), 0.01);
        assertEquals(6, card.getPower(), 0.01);
        assertEquals(7, card.getAbility(), 0.01);
        assertEquals(8, card.getForfeit(), 0.01);
        scn.BlueprintIconCheck(card, List.of(Icon.JEDI_MASTER, Icon.WARRIOR, Icon.EPISODE_I, Icon.VIRTUAL_SET_16));
    }

    @Test
    public void MasterQuiGonJinnAnOldFriendPrintedAllowsJediAndAddsDestinyOnlyToJediCouncilMembers() {
        for (String id : new String[]{"216_37o", "216_37"}) {
            // Avar Kriss is a Jedi but no Jedi Council member; Depa Billaba is one
            var scn = started(cards("quigon", id, "communing", "216_24", "avar", "224_18", "depa", "12_4", "trooper", "1_28"), cards());
            scn.MoveCardsToSideOfTable(scn.GetLSCard("communing"));
            float avar = scn.GetDestiny(scn.GetLSCard("avar"));
            float depa = scn.GetDestiny(scn.GetLSCard("depa"));
            scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("quigon"));
            assertEquals(avar + (id.equals("216_37o") ? 0 : 1), scn.GetDestiny(scn.GetLSCard("avar")), 0.01);
            assertEquals(depa + 1, scn.GetDestiny(scn.GetLSCard("depa")), 0.01);
            scn.MoveCardsToHand(scn.GetLSCard("avar"), scn.GetLSCard("trooper"));
            ready(scn, LS, 10, Phase.DEPLOY);
            assertEquals(id.equals("216_37o"), scn.LSDeployAvailable(scn.GetLSCard("avar")));
            assertFalse(scn.LSDeployAvailable(scn.GetLSCard("trooper")));
        }
    }
}
