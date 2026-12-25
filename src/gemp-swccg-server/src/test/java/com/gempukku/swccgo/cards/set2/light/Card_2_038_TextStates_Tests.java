package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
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
 * Text states of Solomahal (2_38o; docs/legacy-versions.md "Text states").
 * As printed the warrior may 'react' only to an adjacent site, not to any site it could reach. "Any warrior" is read as
 * your own, as for Swilla Corey (2_126o).
 */
public class Card_2_038_TextStates_Tests extends TextStateTestBase {
    @Test
    public void SolomahalPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "2_38o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "2_38", "Printed",
                "Deploy on any warrior to give that warrior scout skill. That warrior may now move to an adjacent site as a 'react.' OR Deploy on any scout. That scout is power +2 when 'reacting.' (Immune to Alter.)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(4, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    /** Luke (landspeed 3) with Solomahal; Dark Side battles at the Marketplace, he is at an adjacent site or farther away. */
    private static VirtualTableScenario battleNear(String id, boolean adjacent) {
        var scn = ground(Map.of("solomahal", id, "luke", "1_19"), Map.of("cantina", "1_290", "bay", "1_291", "farm", "1_294"));
        var luke = scn.GetLSCard("luke");
        var solomahal = scn.GetLSCard("solomahal");
        var battle = scn.GetDSStartingLocation();
        scn.StartGame();
        PhysicalCardImpl place = null;
        for (String name : List.of("cantina", "bay", "farm")) {
            scn.MoveLocationToTable(scn.GetDSCard(name));
        }
        for (String name : List.of("cantina", "bay", "farm")) {
            if (scn.IsAdjacentTo(scn.GetDSCard(name), battle) == adjacent) {
                place = scn.GetDSCard(name);
            }
        }
        scn.MoveCardsToLocation(place, luke);
        scn.AttachCardsTo(luke, solomahal);
        solomahal.setPlayCardOptionId(PlayCardOptionId.PLAY_CARD_OPTION_1);
        scn.ApplyAdHocModifier(new LandspeedModifier(luke, 2));
        scn.MoveCardsToLocation(battle, scn.GetLSFiller(1), scn.GetDSFiller(1));
        scn.LSActivateForceCheat(6);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(battle, "Initiate battle");
        scn.PassForceUseResponses();
        return scn;
    }

    @Test
    public void SolomahalPrintedLetsWarriorReactToAnAdjacentSiteOnly() {
        var scn = battleNear("2_38o", true);
        var solomahal = scn.GetLSCard("solomahal");
        assertTrue(passResponsesUntil(scn, () -> lightMay(scn, solomahal, "Move as 'react'")));
        scn.LSUseCardAction(solomahal, "Move as 'react'");
        if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke"))) {
            scn.LSChooseCard(scn.GetLSCard("luke"));
        }
        passResponsesUntil(scn, () -> scn.IsParticipatingInBattle(scn.GetLSCard("luke")));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));

        var far = battleNear("2_38o", false);
        assertFalse(passResponsesUntil(far, () -> lightMay(far, far.GetLSCard("solomahal"), "Move as 'react'")));
    }

    @Test
    public void SolomahalLetsWarriorReactToAnySiteHeCanReach() {
        var scn = battleNear("2_38", false);
        assertTrue(passResponsesUntil(scn, () -> lightMay(scn, scn.GetLSCard("solomahal"), "Move as 'react'")));
    }
}
