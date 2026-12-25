package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Sniper (2_139o; docs/legacy-versions.md "Text states").
 * As printed 2 is always added ("add 2", not "may add 2"), once ("to destiny draw"), not to each weapon destiny draw.
 * "Maneuver of 4" is a seeker's defense value of 4.
 */
public class Card_2_139_TextStates_Tests extends TextStateTestBase {
    @Test
    public void SniperPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of(), Map.of("card", "2_139o"));
        var card = scn.GetDSCard("card");
        assertTextState(card, "2_139", "Printed",
                "During your control phase, fire one of your weapons (at normal use of the Force). If URoRRuR'R'R firing, add 2 to destiny draw. (A seeker may be targeted by a character weapon as if it has maneuver of 4.) Hit target is immediately lost.",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNIQUE, blueprint.getUniqueness());
        assertEquals(3, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    /** URoRRuR'R'R fires his hunting rifle at Luke (defense value 4) in the control phase; destiny 4 - 1. */
    private static VirtualTableScenario snipe(String id) {
        var scn = ground(Map.of("luke", "1_19"), Map.of("sniper", id, "tusken", "2_108", "blaster", "2_162"));
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("tusken"));
        scn.AttachCardsTo(scn.GetDSCard("tusken"), scn.GetDSCard("blaster"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sniper"));
        scn.DSActivateForceCheat(3);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(4);
        scn.DSPlayCard(scn.GetDSCard("sniper"));
        scn.DSChooseCard(scn.GetDSCard("blaster"));
        passResponsesUntil(scn, () -> scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke")) || darkMay(scn, scn.GetDSCard("sniper"), "Add 2 to weapon destiny"));
        if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke"))) {
            scn.DSChooseCard(scn.GetLSCard("luke"));
        }
        return scn;
    }

    @Test
    public void SniperPrintedAlwaysAddsTwo() {
        var scn = snipe("2_139o");
        // Never offered: 4 + 2 - 1 > 4 without a choice
        assertFalse(passResponsesUntil(scn, () -> darkMay(scn, scn.GetDSCard("sniper"), "Add 2 to weapon destiny")));
        assertTrue(lost(scn.GetLSCard("luke")));
    }

    @Test
    public void SniperMayAddTwo() {
        var scn = snipe("2_139");
        assertTrue(passResponsesUntil(scn, () -> darkMay(scn, scn.GetDSCard("sniper"), "Add 2 to weapon destiny")));
        scn.DSPass();
        scn.PassAllResponses();
        assertFalse(lost(scn.GetLSCard("luke")));
    }
}
