package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertLocationTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.isInZone;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Hoth: Ice Plains (5th Marker) (V) (Virtual Set 8): 208_49o, the first printing (30 November 2017 to 30 August 2022), and the
 * current card image, which prints the Ice Storm sentence on the Dark Side.
 */
public class Card_208_049_TextStates_Tests {
    @Test
    public void HothIcePlainsPrintedText() {
        assertLocationTextState("208_49o", "Once per game, may exchange an Interrupt from hand with bottom card of your Reserve Deck.", "Ice Storm is canceled at Hoth sites.",
                "Printed", "2017-11-30", "2022-08-30");
    }

    /** Is an Ice Storm at a Hoth site canceled with the game text of one side of Ice Plains canceled? */
    private static boolean cancelsIceStorm(String id, String canceledSideOf) {
        var scn = start(Map.of(), Map.of("plains", id, "docking", "3_147", "storm", "3_104"));
        scn.MoveLocationToTable(scn.GetDSCard("docking"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        if (canceledSideOf != null)
            scn.ApplyAdHocModifier(new com.gempukku.swccgo.logic.modifiers.CancelsGameTextOnSideOfLocationModifier(scn.GetDSCard("docking"), Filters.sameCardId(scn.GetDSCard("plains")), canceledSideOf));
        scn.SkipToPhase(Phase.CONTROL);
        scn.AttachCardsTo(scn.GetDSCard("docking"), scn.GetDSCard("storm"));
        stepUntil(scn, () -> scn.GetCurrentPhase() == Phase.BATTLE);
        return isInZone(scn.GetDSCard("storm"), Zone.LOST_PILE);
    }

    @Test
    public void HothIcePlainsCancelsIceStormWithTheSidePrinted() {
        //test1: both cancel it; test2: the first printing with its Light Side text, the current card with its Dark Side text
        assertTrue(cancelsIceStorm("208_49o", null)); //test1
        assertTrue(cancelsIceStorm("208_49", null));
        assertFalse(cancelsIceStorm("208_49o", VirtualTableScenario.LS)); //test2
        assertTrue(cancelsIceStorm("208_49o", VirtualTableScenario.DS));
        assertFalse(cancelsIceStorm("208_49", VirtualTableScenario.DS));
        assertTrue(cancelsIceStorm("208_49", VirtualTableScenario.LS));
    }

    @Test
    public void HothIcePlainsPrintedExchangesAnInterruptOncePerGame() {
        for (String id : new String[]{"208_49o", "208_49"}) {
            var scn = start(Map.of(), Map.of("plains", id, "interrupt", "1_267", "bottom", "1_194"));
            scn.MoveLocationToTable(scn.GetDSCard("plains"));
            scn.MoveCardsToDSHand(scn.GetDSCard("interrupt"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("bottom"));
            scn.DSUseCardAction(scn.GetDSCard("plains"), "Exchange");
            stepUntil(scn, () -> isInZone(scn.GetDSCard("bottom"), Zone.HAND));
            assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("interrupt"));
        }
    }
}
