package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Leia Seeker (2_160o; docs/legacy-versions.md "Text states").
 * As printed it also makes Leia lost whatever her ability ("Leia or warrior of ability < 3"; the current text: ability < 3 for both),
 * and "when at same location", also aboard a vehicle or starship there (the current text: "present with"). It moves during
 * your control phase, not in the opponent's move phase as an Undercover spy does.
 */
public class Card_2_160_TextStates_Tests extends TextStateTestBase {
    @Test
    public void LeiaSeekerPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of(), Map.of("card", "2_160o"));
        var card = scn.GetDSCard("card");
        assertTextState(card, "2_160", "Printed",
                "Use 1 Force to deploy on opponent's side at any unoccupied site. Moves during your control phase, like a character, at normal use of the Force. When at same location as Leia or warrior of ability < 3, choose one to be immediately lost. Seeker also lost.",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(3, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    /** A character comes to the Seeker's site (as a passenger in an enclosed vehicle if aboard); returns whether it is lost. */
    private static boolean lostToSeeker(String id, String target, boolean aboard) {
        var scn = ground(Map.of("target", target, "vehicle", "1_150"), Map.of("seeker", id, "farm", "1_294"));
        var site = scn.GetDSStartingLocation();
        var seeker = scn.GetDSCard("seeker");
        scn.StartGame();
        scn.SkipToPhase(Phase.CONTROL);
        if (aboard) {
            scn.MoveCardsToLocation(site, scn.GetLSCard("vehicle"));
            scn.BoardAsPassenger(scn.GetLSCard("vehicle"), scn.GetLSCard("target"));
        }
        else {
            scn.MoveCardsToLocation(site, scn.GetLSCard("target"));
        }
        scn.MoveCardsToOpponentLocation(site, seeker);
        // The Seeker looks when the table changes
        for (int i = 0; i < 12 && !lost(seeker); ++i) {
            if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("target"))) {
                scn.DSChooseCard(scn.GetLSCard("target"));
            }
            else if (scn.DecisionAvailable(scn.GetDecidingPlayer(), "Choose card to be lost")) {
                settle(scn);
            }
            else if (scn.GetCurrentPhase() == Phase.DEPLOY) {
                break;
            }
            else {
                pass(scn);
            }
        }
        assertEquals(lost(scn.GetLSCard("target")), lost(seeker));
        return lost(seeker);
    }

    @Test
    public void LeiaSeekerPrintedMakesLeiaOfAnyAbilityLost() {
        assertTrue(lostToSeeker("2_160o", "1_17", false));
        assertFalse(lostToSeeker("2_160", "1_17", false));
        assertTrue(lostToSeeker("2_160o", "1_28", false));
        assertTrue(lostToSeeker("2_160", "1_28", false));
    }

    @Test
    public void LeiaSeekerPrintedReachesCharactersAboardAVehicleAtSameLocation() {
        assertTrue(lostToSeeker("2_160o", "1_28", true));
        assertFalse(lostToSeeker("2_160", "1_28", true));
    }

    @Test
    public void LeiaSeekerPrintedMovesDuringYourControlPhaseForOneForce() {
        for (String id : List.of("2_160o", "2_160")) {
            boolean printed = id.equals("2_160o");
            var scn = ground(Map.of(), Map.of("seeker", id, "farm", "1_294"));
            var seeker = scn.GetDSCard("seeker");
            var farm = scn.GetDSCard("farm");
            scn.StartGame();
            scn.MoveLocationToTable(farm);
            scn.MoveCardsToOpponentLocation(scn.GetDSStartingLocation(), seeker);
            scn.SkipToLSTurn(Phase.MOVE);
            scn.LSPass();
            assertEquals(!printed, darkMay(scn, seeker, "Move"));
            scn.SkipToDSTurn(Phase.CONTROL);
            assertEquals(printed, darkMay(scn, seeker, "Move"));
            if (printed) {
                int force = scn.GetDSForcePileCount();
                scn.DSMoveCard(seeker, farm);
                scn.PassAllResponses();
                assertAtLocation(farm, seeker);
                assertEquals(force - 1, scn.GetDSForcePileCount());
            }
        }
    }
}
