package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Vote Of No Confidence: the first published text (200_99o) against today's card (200_99). */
public class Card_200_099_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String id) {
        var scn = table(cards("looter=2_49", "light=12_43", "remover=1_28"), cards("shield=" + id, "dark=12_138"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        return scn;
    }

    @Test
    public void VoteOfNoConfidenceOriginalText() {
        var card = identity("200_99o", "Printed", "Plays on table. While you have 12 or fewer cards in hand, opponent may not remove cards from your hand (except with Grimtaash). Once per turn (even at start of turn), target a [Coruscant] Political Effect; it is suspended for the remainder of the turn.",
                Icon.DEFENSIVE_SHIELD, Icon.REFLECTIONS_III, Icon.VIRTUAL_DEFENSIVE_SHIELD);
        assertNull(card.getLore());
    }

    @Test
    public void VoteOfNoConfidenceOriginalDoesNotStopGrimtaash() {
        //test1: Grimtaash removes all but 8 of 14 cards; test2: today's card protects 14; test3: only today's card has a card for Used Pile
        for (String id : new String[]{"200_99o", "200_99"}) {
            boolean old = id.endsWith("o");
            var scn = start(id);
            scn.MoveCardsToHand(scn.GetLSCard("looter"));
            scn.DrawCardsFromReserve(DS, 14 - scn.GetDSHandCount());
            stepTo(scn, LS, Phase.CONTROL);
            assertEquals(14, scn.GetDSHandCount());
            scn.LSUseCardAction(scn.GetLSCard("looter"), "Place random cards");
            boolean offered = offeredUntil(scn, DS, scn.GetDSCard("shield"), "Place card", () -> scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass"));
            assertEquals(!old, offered); //test3
            if (offered) scn.DSPass();
            settle(scn);
            assertEquals(old ? 8 : 14, scn.GetDSHandCount()); //test1 //test2
        }
    }

    private boolean mayRemove(String id, int cards) {
        var scn = start(id);
        scn.DrawCardsFromReserve(DS, cards - scn.GetDSHandCount());
        stepTo(scn, DS, Phase.CONTROL);
        return !querying(scn).mayNotRemoveCardsFromOpponentsHand(scn.gameState(), scn.GetLSCard("remover"), LS);
    }

    @Test
    public void VoteOfNoConfidenceOriginalProtectsTwelveCardsInHandNotFourteen() {
        assertFalse(mayRemove("200_99o", 12));
        assertTrue(mayRemove("200_99o", 13));
        assertFalse(mayRemove("200_99", 14));
        assertTrue(mayRemove("200_99", 15));
    }

    @Test
    public void VoteOfNoConfidenceOriginalSuspendsCoruscantPoliticalEffectForRemainderOfTurnOncePerTurn() {
        var scn = start("200_99o");
        scn.MoveCardsToSideOfTable(scn.GetLSCard("light"), scn.GetDSCard("dark"));
        stepTo(scn, DS, Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("shield"), "Suspend");
        pick(scn, DS, scn.GetLSCard("light"));
        settle(scn);
        assertTrue(scn.GetLSCard("light").isSuspended());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("shield"), "Suspend"));
        stepTo(scn, LS, Phase.CONTROL);
        assertFalse(scn.GetLSCard("light").isSuspended());
    }
}
