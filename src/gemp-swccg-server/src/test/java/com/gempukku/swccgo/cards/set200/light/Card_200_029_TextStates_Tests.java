package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** The Republic No Longer Functions: the first published text (200_29o) against today's card (200_29). */
public class Card_200_029_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String id) {
        var scn = table(cards("shield=" + id, "light=12_43"), cards("looter=2_135", "dark=12_138", "remover=1_194"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        return scn;
    }

    @Test
    public void TheRepublicNoLongerFunctionsOriginalText() {
        var card = identity("200_29o", "Printed", "Plays on table. While you have 12 or fewer cards in hand, opponent may not remove cards from your hand (except with Monnok). Once per turn (even at start of turn), target a [Coruscant] Political Effect; it is suspended for the remainder of the turn.",
                Icon.DEFENSIVE_SHIELD, Icon.REFLECTIONS_III, Icon.VIRTUAL_DEFENSIVE_SHIELD);
        assertNull(card.getLore());
    }

    @Test
    public void TheRepublicNoLongerFunctionsOriginalDoesNotStopMonnok() {
        //test1: Monnok removes all but 8 of 14 cards; test2: today's card protects 14; test3: only today's card has a card for Used Pile
        for (String id : new String[]{"200_29o", "200_29"}) {
            boolean old = id.endsWith("o");
            var scn = start(id);
            scn.MoveCardsToHand(scn.GetDSCard("looter"));
            scn.DrawCardsFromReserve(LS, 14 - scn.GetLSHandCount());
            stepTo(scn, DS, Phase.CONTROL);
            assertEquals(14, scn.GetLSHandCount());
            scn.DSUseCardAction(scn.GetDSCard("looter"), "Place random cards");
            boolean offered = offeredUntil(scn, LS, scn.GetLSCard("shield"), "Place card", () -> scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass"));
            assertEquals(!old, offered); //test3
            if (offered) scn.LSPass();
            settle(scn);
            assertEquals(old ? 8 : 14, scn.GetLSHandCount()); //test1 //test2
        }
    }

    private boolean mayRemove(String id, int cards) {
        var scn = start(id);
        scn.DrawCardsFromReserve(LS, cards - scn.GetLSHandCount());
        stepTo(scn, DS, Phase.CONTROL);
        return !querying(scn).mayNotRemoveCardsFromOpponentsHand(scn.gameState(), scn.GetDSCard("remover"), DS);
    }

    @Test
    public void TheRepublicNoLongerFunctionsOriginalProtectsTwelveCardsInHandNotFourteen() {
        assertFalse(mayRemove("200_29o", 12));
        assertTrue(mayRemove("200_29o", 13));
        assertFalse(mayRemove("200_29", 14));
        assertTrue(mayRemove("200_29", 15));
    }

    @Test
    public void TheRepublicNoLongerFunctionsOriginalSuspendsCoruscantPoliticalEffectForRemainderOfTurnOncePerTurn() {
        var scn = start("200_29o");
        scn.MoveCardsToSideOfTable(scn.GetLSCard("light"), scn.GetDSCard("dark"));
        stepTo(scn, LS, Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("shield"), "Suspend");
        pick(scn, LS, scn.GetDSCard("dark"));
        settle(scn);
        assertTrue(scn.GetDSCard("dark").isSuspended());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("shield"), "Suspend"));
        stepTo(scn, DS, Phase.CONTROL);
        assertFalse(scn.GetDSCard("dark").isSuspended());
    }
}
