package com.gempukku.swccgo.cards.set2.light;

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
 * Text states of Motti Seeker (2_80o; docs/legacy-versions.md "Text states").
 * As printed it also makes Motti lost whatever his ability ("Motti or pilot of ability < 3"; the current text: ability < 3 for both),
 * and "when at same location", also aboard a vehicle or starship there (the current text: "present with"). It moves during
 * your control phase, not in the opponent's move phase as an Undercover spy does.
 */
public class Card_2_080_TextStates_Tests extends TextStateTestBase {
    @Test
    public void MottiSeekerPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "2_80o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "2_80", "Printed",
                "Use 1 Force to deploy on opponent's side at any unoccupied site. Moves during your control phase (like a character) at normal use of the Force. When at same location as Motti or pilot of ability < 3, choose one to be immediately lost. Seeker also lost.",
                LocalDate.of(1996, 7, 1), LocalDate.of(2013, 4, 16));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(3, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    /** A character comes to the Seeker's site (as a passenger in an enclosed vehicle if aboard); returns whether it is lost. */
    private static boolean lostToSeeker(String id, String target, boolean aboard) {
        var scn = ground(Map.of("seeker", id, "farm", "1_132"), Map.of("target", target, "vehicle", "1_309"));
        var site = scn.GetDSStartingLocation();
        var seeker = scn.GetLSCard("seeker");
        scn.StartGame();
        scn.SkipToPhase(Phase.CONTROL);
        if (aboard) {
            scn.MoveCardsToLocation(site, scn.GetDSCard("vehicle"));
            scn.BoardAsPassenger(scn.GetDSCard("vehicle"), scn.GetDSCard("target"));
        }
        else {
            scn.MoveCardsToLocation(site, scn.GetDSCard("target"));
        }
        scn.MoveCardsToOpponentLocation(site, seeker);
        // The Seeker looks when the table changes
        for (int i = 0; i < 12 && !lost(seeker); ++i) {
            if (scn.LSHasCardChoiceAvailable(scn.GetDSCard("target"))) {
                scn.LSChooseCard(scn.GetDSCard("target"));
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
        assertEquals(lost(scn.GetDSCard("target")), lost(seeker));
        return lost(seeker);
    }

    @Test
    public void MottiSeekerPrintedMakesMottiOfAnyAbilityLost() {
        assertTrue(lostToSeeker("2_80o", "1_164", false));
        assertFalse(lostToSeeker("2_80", "1_164", false));
        assertTrue(lostToSeeker("2_80o", "1_180", false));
        assertTrue(lostToSeeker("2_80", "1_180", false));
    }

    @Test
    public void MottiSeekerPrintedReachesCharactersAboardAVehicleAtSameLocation() {
        assertTrue(lostToSeeker("2_80o", "1_180", true));
        assertFalse(lostToSeeker("2_80", "1_180", true));
    }

    @Test
    public void MottiSeekerPrintedMovesDuringYourControlPhaseForOneForce() {
        for (String id : List.of("2_80o", "2_80")) {
            boolean printed = id.equals("2_80o");
            var scn = ground(Map.of("seeker", id, "farm", "1_132"), Map.of());
            var seeker = scn.GetLSCard("seeker");
            var farm = scn.GetLSCard("farm");
            scn.StartGame();
            scn.MoveLocationToTable(farm);
            scn.MoveCardsToOpponentLocation(scn.GetDSStartingLocation(), seeker);
            scn.SkipToDSTurn(Phase.MOVE);
            scn.DSPass();
            assertEquals(!printed, lightMay(scn, seeker, "Move"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(printed, lightMay(scn, seeker, "Move"));
            if (printed) {
                int force = scn.GetLSForcePileCount();
                scn.LSMoveCard(seeker, farm);
                scn.PassAllResponses();
                assertAtLocation(farm, seeker);
                assertEquals(force - 1, scn.GetLSForcePileCount());
            }
        }
    }
}
