package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Sorry About The Mess (2_57o; docs/legacy-versions.md "Text states").
 * As printed 1 is added once ("add 1 to destiny draw"), not to each weapon destiny draw. "Maneuver of 4" is a seeker's
 * defense value of 4.
 */
public class Card_2_057_TextStates_Tests extends TextStateTestBase {
    @Test
    public void SorryAboutTheMessPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "2_57o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "2_57", "Printed",
                "During your control phase, fire one of your weapons (at normal use of the Force). If Han firing, may add 1 to destiny draw. (A seeker may be targeted by a character weapon as if it has maneuver of 4.) Hit target is immediately lost.",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNIQUE, blueprint.getUniqueness());
        assertEquals(4, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    /** Han fires a Medium Repeating Blaster Cannon (two weapon destiny draws) with Sorry About The Mess; +1 for each draw where offered. */
    private static int timesOneWasAdded(String id) {
        var scn = ground(Map.of("mess", id, "han", "1_11", "cannon", "3_77", "eg4", "3_8"), Map.of());
        var site = scn.GetDSStartingLocation();
        var mess = scn.GetLSCard("mess");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetLSCard("eg4"), scn.GetDSFiller(1));
        scn.AttachCardsTo(site, scn.GetLSCard("cannon"));
        scn.MoveCardsToLSHand(mess);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(mess);
        scn.LSChooseCard(scn.GetLSCard("cannon"));
        int added = 0;
        for (int i = 0; i < 80 && !scn.AwaitingDSControlPhaseActions(); ++i) {
            if (lightMay(scn, mess, "Add 1 to weapon destiny")) {
                scn.LSUseCardAction(mess, "Add 1 to weapon destiny");
                added++;
            }
            else if (scn.LSHasCardChoiceAvailable(scn.GetDSFiller(1))) {
                scn.LSChooseCard(scn.GetDSFiller(1));
            }
            else if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("han"))) {
                scn.LSChooseCard(scn.GetLSCard("han"));
            }
            else {
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
        }
        assertTrue(lost(mess));
        return added;
    }

    @Test
    public void SorryAboutTheMessPrintedAddsOneOnceForAWeaponThatDrawsTwoDestiny() {
        assertEquals(1, timesOneWasAdded("2_57o"));
        assertEquals(2, timesOneWasAdded("2_57"));
    }
}
