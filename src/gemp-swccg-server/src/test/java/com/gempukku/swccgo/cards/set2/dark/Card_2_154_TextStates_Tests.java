package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Text states of TIE Vanguard (2_154o; docs/legacy-versions.md "Text states").
 * As printed cards may be deployed as a 'react' only to a battle at same system, not at a sector (or to a Force drain).
 */
public class Card_2_154_TextStates_Tests extends TextStateTestBase {
    @Test
    public void TIEVanguardPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of(), Map.of("card", "2_154o"));
        var card = scn.GetDSCard("card");
        assertTextState(card, "2_154", "Printed",
                "Permanent pilot aboard provides ability of 1. If opponent just initiated a battle at same system, you may 'react' by deploying cards (at normal use of the Force) to that system.",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(3, blueprint.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, blueprint.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(1, blueprint.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, blueprint.getForfeit(), VirtualTableScenario.epsilon);
        assertEquals(2, blueprint.getManeuver(), VirtualTableScenario.epsilon);
    }

    private static VirtualTableScenario vanguard(String id) {
        var scn = space(Map.of("xwing", "1_146"), Map.of("vanguard", id, "tie", "1_304"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vanguard"), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(scn.GetDSCard("tie"));
        scn.DSActivateForceCheat(4);
        scn.LSActivateForceCheat(4);
        return scn;
    }

    private static boolean mayReact(VirtualTableScenario scn) {
        return darkMay(scn, scn.GetDSCard("vanguard"), "Deploy a card as a 'react'");
    }

    @Test
    public void TIEVanguardPrintedDeploysCardsAsAReactToABattle() {
        var scn = vanguard("2_154o");
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        assertTrue(passResponsesUntil(scn, () -> mayReact(scn)));
        scn.DSUseCardAction(scn.GetDSCard("vanguard"), "Deploy a card as a 'react'");
        passResponsesUntil(scn, () -> scn.DSHasCardChoiceAvailable(scn.GetDSCard("tie")));
        if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("tie"))) {
            scn.DSChooseCard(scn.GetDSCard("tie"));
        }
        passResponsesUntil(scn, () -> scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        if (scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation())) {
            scn.DSChooseCard(scn.GetDSStartingLocation());
        }
        passResponsesUntil(scn, () -> scn.IsParticipatingInBattle(scn.GetDSCard("tie")));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("tie")));
    }

    @Test
    public void TIEVanguardPrintedDoesNotReactToABattleAtASector() {
        for (String id : List.of("2_154o", "2_154")) {
            var scn = space(Map.of("xwing", "1_146", "bespin", "5_76", "clouds", "5_85"), Map.of("vanguard", id, "tie", "1_304"));
            var clouds = scn.GetLSCard("clouds");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("bespin"));
            scn.MoveLocationToTable(clouds);
            scn.MoveCardsToLocation(clouds, scn.GetDSCard("vanguard"), scn.GetLSCard("xwing"));
            scn.MoveCardsToDSHand(scn.GetDSCard("tie"));
            scn.DSActivateForceCheat(4);
            scn.LSActivateForceCheat(4);
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSUseCardAction(clouds, "Initiate battle");
            scn.PassForceUseResponses();
            assertEquals(id.equals("2_154"), passResponsesUntil(scn, () -> mayReact(scn)));
        }
    }
}
