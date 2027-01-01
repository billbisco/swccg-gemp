package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Alternatives To Fighting (2_44o; docs/legacy-versions.md "Text states").
 * As printed it cancels "any starship battle" (a battle at a system or sector), so it may also be played later in the battle
 * (weapons segment), not only when the battle was just initiated.
 */
public class Card_2_044_TextStates_Tests extends TextStateTestBase {
    @Test
    public void AlternativesToFightingPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "2_44o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "2_44", "Printed",
                "Use 3 Force to cancel any starship battle. OR Cancel Besieged. OR Release (move for free) all your characters from a captured starship to your side of any docking bay site.",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(3, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    /** Dark Side battles at a system (or a site); both pass their responses to the battle being initiated. */
    private static VirtualTableScenario weaponsSegment(String id, boolean system) {
        var scn = space(Map.of("alternatives", id, "xwing", "1_146"), Map.of("tie", "1_304", "site", "1_290"));
        scn.StartGame();
        var place = scn.GetDSStartingLocation();
        if (system) {
            scn.MoveCardsToLocation(place, scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        }
        else {
            place = scn.GetDSCard("site");
            scn.MoveLocationToTable(place);
            scn.MoveCardsToLocation(place, scn.GetLSFiller(1), scn.GetDSFiller(1));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("alternatives"));
        scn.LSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(place);
        scn.DSPass();
        return scn;
    }

    @Test
    public void AlternativesToFightingPrintedCancelsAStarshipBattleDuringTheWeaponsSegment() {
        var scn = weaponsSegment("2_44o", true);
        int force = scn.GetLSForcePileCount();
        assertTrue(lightMay(scn, scn.GetLSCard("alternatives"), "Cancel battle"));
        scn.LSPlayCard(scn.GetLSCard("alternatives"), "Cancel battle");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertTrue(lost(scn.GetLSCard("alternatives")));
    }

    @Test
    public void AlternativesToFightingPrintedDoesNotCancelABattleAtASite() {
        var scn = weaponsSegment("2_44o", false);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(lightMay(scn, scn.GetLSCard("alternatives"), "Cancel battle"));
    }

    @Test
    public void AlternativesToFightingCancelsOnlyABattleJustInitiated() {
        var scn = weaponsSegment("2_44", true);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(lightMay(scn, scn.GetLSCard("alternatives"), "Cancel battle"));
    }
}
