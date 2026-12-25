package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Death Star Tractor Beam (2_111o; docs/legacy-versions.md "Text states").
 * As printed it targets "a starship there", also one in the cargo bay of another starship at the Death Star system (the
 * errata: "present"). "Armor or maneuver" is a starship's defense value.
 */
public class Card_2_111_TextStates_Tests extends TextStateTestBase {
    @Test
    public void DeathStarTractorBeamPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of(), Map.of("card", "2_111o"));
        var card = scn.GetDSCard("card");
        assertTextState(card, "2_111", "Printed",
                "Use 2 Force to deploy on Docking Bay 327. At the end of a battle at Death Star system, may target a starship there (except Mon Calamari Star Cruiser) using 2 Force. Draw two destiny. Starship captured if total destiny > armor or maneuver.",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(3, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    /** An even battle at the Death Star ends; another X-wing is in the hangar of a Light Side capital starship there. */
    private static VirtualTableScenario battleEnds(String id) {
        var scn = space(Map.of("xwing", "1_146", "cruiser", "9_79"), Map.of("beam", id, "deathstar", "2_143", "bay327", "1_285", "destroyer", "1_301"));
        var deathStar = scn.GetDSCard("deathstar");
        scn.StartGame();
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(scn.GetDSCard("bay327"));
        scn.AttachCardsTo(scn.GetDSCard("bay327"), scn.GetDSCard("beam"));
        scn.MoveCardsToLocation(deathStar, scn.GetLSCard("cruiser"), scn.GetDSCard("destroyer"), scn.GetLSCard("xwing"));
        scn.gameState().moveCardToAttachedInStarfighterOrTIECapacitySlot(scn.GetLSCard("xwing"), scn.GetLSCard("cruiser"));
        scn.DSActivateForceCheat(6);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(deathStar);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        for (int i = 0; i < 40 && scn.IsActiveBattle() && !darkMay(scn, scn.GetDSCard("beam"), "tractor beam"); ++i) {
            if (scn.AwaitingLSBattleDamagePayment()) {
                scn.LSPayBattleDamageFromReserveDeck();
            }
            else if (scn.AwaitingDSBattleDamagePayment()) {
                scn.DSPayBattleDamageFromReserveDeck();
            }
            else {
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
        }
        return scn;
    }

    @Test
    public void DeathStarTractorBeamPrintedMayTargetAStarshipInACargoBay() {
        var scn = battleEnds("2_111o");
        var xwing = scn.GetLSCard("xwing");
        assertTrue(darkMay(scn, scn.GetDSCard("beam"), "tractor beam"));
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(scn.GetDSCard("beam"), "tractor beam");
        if (scn.DSHasCardChoiceAvailable(xwing)) {
            scn.DSChooseCard(xwing);
        }
        scn.PassAllResponses();
        // Captured without a character aboard, so Dark Side takes it over at once
        assertTrue(xwing.isStolen());
        assertAtLocation(scn.GetDSCard("deathstar"), scn.GetLSCard("cruiser"));
    }

    @Test
    public void DeathStarTractorBeamTargetsOnlyStarshipsPresent() {
        var scn = battleEnds("2_111");
        assertFalse(darkMay(scn, scn.GetDSCard("beam"), "tractor beam"));
        assertFalse(scn.IsActiveBattle());
    }
}
