package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.LandspeedModifier;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Rebel Scout (3_16o; docs/legacy-versions.md "Text states").
 * As printed it may 'react' only to a battle at an adjacent site, not to any site it can reach.
 */
public class Card_3_016_TextStates_Tests extends TextStateTestBase {
    @Test
    public void RebelScoutPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "3_16o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "3_16", "Printed",
                "May 'react' (for free) to a battle at an adjacent site where you have a Rebel with ability > 2 or a leader.",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.RESTRICTED_3, blueprint.getUniqueness());
        assertEquals(2, blueprint.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, blueprint.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(2, blueprint.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, blueprint.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(3, blueprint.getForfeit(), VirtualTableScenario.epsilon);
    }

    /** Luke is battled at the Marketplace; the Rebel Scout (landspeed 3) is at an adjacent site or farther away. */
    private static VirtualTableScenario battleNear(String id, boolean adjacent) {
        var scn = ground(Map.of("scout", id, "luke", "1_19"), Map.of("cantina", "1_290", "bay", "1_291", "farm", "1_294"));
        var scout = scn.GetLSCard("scout");
        var battle = scn.GetDSStartingLocation();
        scn.StartGame();
        for (String name : List.of("cantina", "bay", "farm")) {
            scn.MoveLocationToTable(scn.GetDSCard(name));
        }
        for (String name : List.of("cantina", "bay", "farm")) {
            if (scn.IsAdjacentTo(scn.GetDSCard(name), battle) == adjacent) {
                scn.MoveCardsToLocation(scn.GetDSCard(name), scout);
            }
        }
        scn.ApplyAdHocModifier(new LandspeedModifier(scout, 2));
        scn.MoveCardsToLocation(battle, scn.GetLSCard("luke"), scn.GetDSFiller(1));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(battle, "Initiate battle");
        scn.PassForceUseResponses();
        return scn;
    }

    @Test
    public void RebelScoutPrintedReactsToAnAdjacentSiteOnly() {
        var scn = battleNear("3_16o", true);
        var scout = scn.GetLSCard("scout");
        assertTrue(passResponsesUntil(scn, () -> lightMay(scn, scout, "react")));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scout, "react");
        passResponsesUntil(scn, () -> scn.IsParticipatingInBattle(scout));
        if (scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation())) {
            scn.LSChooseCard(scn.GetDSStartingLocation());
            passResponsesUntil(scn, () -> scn.IsParticipatingInBattle(scout));
        }
        assertAtLocation(scn.GetDSStartingLocation(), scout);
        assertEquals(force, scn.GetLSForcePileCount());

        var far = battleNear("3_16o", false);
        assertFalse(passResponsesUntil(far, () -> lightMay(far, far.GetLSCard("scout"), "react")));
    }

    @Test
    public void RebelScoutReactsToAnySiteItCanReach() {
        var scn = battleNear("3_16", false);
        assertTrue(passResponsesUntil(scn, () -> lightMay(scn, scn.GetLSCard("scout"), "react")));
    }
}
