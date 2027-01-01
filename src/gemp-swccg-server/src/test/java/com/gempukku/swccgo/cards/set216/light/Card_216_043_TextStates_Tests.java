package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 216_43 against the current card. */
public class Card_216_043_TextStates_Tests {
    @Test
    public void TatooineObiWansHutPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "216_43o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "216_43", "Printed", LocalDate.of(2021, 9, 3),
                null);
        assertEquals("If Obi-Wan 'communing,' once per turn, may subtract 2 from a just drawn [Permanent Weapon] weapon destiny.", card.getLocationLightSideGameText());
        assertEquals("While Obi-Wan 'communing,' no Force drains here.", card.getLocationDarkSideGameText());
        assertEquals(0, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
        assertTrue(card.hasVirtualSuffix());
    }

    private static VirtualTableScenario communing(String id, String canceledSide) {
        var scn = started(cards("site", id, "communing", "216_24", "kenobi", "216_36", "generator", "13_31", "generator2", "220_8"), cards("trooper", "1_194"));
        var site = scn.GetLSCard("site");
        scn.MoveLocationToTable(site);
        scn.MoveCardsToSideOfTable(scn.GetLSCard("communing"));
        scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("kenobi"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        if (canceledSide != null)
            cancelSide(scn, site, canceledSide);
        return scn;
    }

    @Test
    public void TatooineObiWansHutPrintedPutsNoForceDrainsHereOnTheDarkSide() {
        //printed: Dark Side text; current: Light Side text. Canceling the text of that side allows Force drains again
        for (String id : new String[]{"216_43o", "216_43"}) {
            String sideWithText = id.equals("216_43o") ? DS : LS;
            for (String canceled : new String[]{null, DS, LS}) {
                var scn = communing(id, canceled);
                stepTo(scn, LS, Phase.CONTROL);
                stepTo(scn, DS, Phase.CONTROL);
                assertEquals(id + " " + canceled, sideWithText.equals(canceled), scn.DSForceDrainAvailable(scn.GetLSCard("site")));
            }
        }
    }
}
