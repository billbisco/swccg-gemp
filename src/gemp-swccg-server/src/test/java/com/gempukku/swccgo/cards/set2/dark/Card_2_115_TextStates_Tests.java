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
 * Text states of Tractor Beam (2_115o; docs/legacy-versions.md "Text states").
 * As printed it may be used at the end of any battle ("at the end of a battle"), not only one at same system or sector.
 */
public class Card_2_115_TextStates_Tests extends TextStateTestBase {
    @Test
    public void TractorBeamPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of(), Map.of("card", "2_115o"));
        var card = scn.GetDSCard("card");
        assertTextState(card, "2_115", "Printed",
                "Use 2 Force to deploy on a Star Destroyer. At the end of a battle, may target a starship present (except Mon Calamari Star Cruiser) using 2 Force. Draw destiny. Starship captured if destiny > armor or maneuver.",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(3, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    /** A battle at a site ends without damage while a Star Destroyer with the Tractor Beam faces an X-wing at a system. */
    private static VirtualTableScenario battleElsewhereEnds(String id) {
        var scn = space(Map.of("xwing", "1_146"), Map.of("beam", id, "destroyer", "1_302", "site", "1_290"));
        var site = scn.GetDSCard("site");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("xwing"), scn.GetDSCard("destroyer"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("beam"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSFiller(3));
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1), scn.GetDSFiller(1));
        scn.DSActivateForceCheat(6);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        for (int i = 0; i < 40 && scn.IsActiveBattle() && !darkMay(scn, scn.GetDSCard("beam"), "tractor beam"); ++i) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn;
    }

    @Test
    public void TractorBeamPrintedMayBeUsedAtTheEndOfABattleElsewhere() {
        var scn = battleElsewhereEnds("2_115o");
        assertTrue(darkMay(scn, scn.GetDSCard("beam"), "tractor beam"));
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("beam"), "tractor beam");
        if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("xwing"))) {
            scn.DSChooseCard(scn.GetLSCard("xwing"));
        }
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("xwing").isStolen() || scn.GetLSCard("xwing").isCapturedStarship());
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void TractorBeamNeedsABattleAtSameLocation() {
        var scn = battleElsewhereEnds("2_115");
        assertFalse(darkMay(scn, scn.GetDSCard("beam"), "tractor beam"));
        assertFalse(scn.IsActiveBattle());
    }
}
