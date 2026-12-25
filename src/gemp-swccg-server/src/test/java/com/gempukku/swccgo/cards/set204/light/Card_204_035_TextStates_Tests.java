package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * The Falcon, Junkyard Garbage (Virtual Set 4): 204_35o, the first printing (29 June 2016 to 14 April 2017).
 */
public class Card_204_035_TextStates_Tests {
    @Test
    public void TheFalconJunkyardGarbagePrintedText() {
        assertTextState("204_35o", "May not be placed in Reserve Deck. If Falcon about to leave table, place it out of play. May add 2 pilots and 2 passengers. Has ship-docking capability. While [Episode VII] Han or Rey piloting, maneuver +2 and immune to attrition < 4 (< 6 if both). Once during your move phase, if at a site, may flip this card (even if unpiloted).",
                "Printed", "2016-06-29", "2017-04-14");
        var back = assertTextState("204_35o_BACK", "May not be placed in Reserve Deck. If Falcon about to leave table, place it out of play. May add 2 pilots and 2 passengers. Immune to Trample and Unsalvageable. While Finn or Rey aboard, immune to attrition < 4 (< 6 if both). Once during your move phase, if piloted, may flip this card.",
                "Printed", "2016-06-29", "2017-04-14");
        assertEquals("Han's 'special modifications' for Millennium Falcon included security mechanisms, deflector shields, hull plating, faster hyperdrive and enhanced weapons. Enclosed.", back.getLore());
        assertTrue(back.hasKeyword(Keyword.ENCLOSED));
    }

    /** Is the Falcon (as a vehicle) immune to the card? */
    private static VirtualTableScenario landed(String id) {
        var scn = start(Map.of("falcon", id, "rey", "204_9"), Map.of("unsalvageable", "13_94"));
        var falcon = scn.GetLSCard("falcon");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), falcon);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(falcon, "Flip");
        stepUntil(scn, falcon::isFlipped);
        return scn;
    }

    @Test
    public void TheFalconJunkyardGarbagePrintedIsImmuneToTrampleAndUnsalvageableOnlyWhilePiloted() {
        for (String id : new String[]{"204_35o", "204_35"}) {
            var scn = landed(id);
            var falcon = scn.GetLSCard("falcon");
            for (String title : new String[]{"Trample", "Unsalvageable"})
                assertEquals(id, id.equals("204_35"), scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), falcon, title));
            scn.MoveCardsToDSHand(scn.GetDSCard("unsalvageable"));
            scn.SkipToDSTurn(Phase.CONTROL);
            assertEquals(id, id.equals("204_35o"), scn.DSCardPlayAvailable(scn.GetDSCard("unsalvageable")));
            scn.BoardAsPilot(falcon, scn.GetLSCard("rey"));
            for (String title : new String[]{"Trample", "Unsalvageable"})
                assertTrue(id, scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), falcon, title));
        }
    }
}
