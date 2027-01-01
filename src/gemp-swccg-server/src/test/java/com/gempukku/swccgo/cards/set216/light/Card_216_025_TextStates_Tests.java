package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 216_25 against the current card. */
public class Card_216_025_TextStates_Tests {
    @Test
    public void CoruscantJediTempleMeditationRoomPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "216_25o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "216_25", "Printed", LocalDate.of(2021, 9, 3),
                null);
        assertEquals("If Qui-Gon 'communing,' may [download] Theed Palace Generator.", card.getLocationLightSideGameText());
        assertEquals("While Qui-Gon 'communing,' no Force drains here.", card.getLocationDarkSideGameText());
        assertEquals(0, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
    }

    private static VirtualTableScenario communing(String id, String canceledSide) {
        var scn = started(cards("site", id, "communing", "216_24", "quigon", "216_37", "generator", "13_31", "generator2", "220_8"), cards("trooper", "1_194"));
        var site = scn.GetLSCard("site");
        scn.MoveLocationToTable(site);
        scn.MoveCardsToSideOfTable(scn.GetLSCard("communing"));
        scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("quigon"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        if (canceledSide != null)
            cancelSide(scn, site, canceledSide);
        return scn;
    }

    @Test
    public void CoruscantJediTempleMeditationRoomPrintedPutsNoForceDrainsHereOnTheDarkSide() {
        //printed: Dark Side text; current: Light Side text. Canceling the text of that side allows Force drains again
        for (String id : new String[]{"216_25o", "216_25"}) {
            String sideWithText = id.equals("216_25o") ? DS : LS;
            for (String canceled : new String[]{null, DS, LS}) {
                var scn = communing(id, canceled);
                stepTo(scn, LS, Phase.CONTROL);
                stepTo(scn, DS, Phase.CONTROL);
                assertEquals(id + " " + canceled, sideWithText.equals(canceled), scn.DSForceDrainAvailable(scn.GetLSCard("site")));
            }
        }
    }

    @Test
    public void CoruscantJediTempleMeditationRoomPrintedDownloadHasNoLimitPerTurn() {
        for (String id : new String[]{"216_25o", "216_25"}) {
            var scn = communing(id, null);
            var site = scn.GetLSCard("site");
            stepTo(scn, LS, Phase.DEPLOY);
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("generator"));
            scn.LSUseCardAction(site, "Deploy Theed Palace Generator");
            choose(scn, LS, scn.GetLSCard("generator"));
            settle(scn);
            assertInZone(Zone.LOCATIONS, scn.GetLSCard("generator"));
            // It leaves the table again in the same turn
            scn.MoveOutOfPlay(scn.GetLSCard("generator"));
            if (scn.DSDecisionAvailable("Deploy action"))
                scn.DSPass();
            assertTrue(scn.LSDecisionAvailable("Deploy action"));
            assertEquals(id.equals("216_25o"), scn.LSCardActionAvailable(site, "Deploy Theed Palace Generator"));
        }
    }
}
