package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * No One On Board (no-one-on-board), Plays group, 3 points.
 * Catalog wording: "Your Scanning Crew moves a Rebel from an opponent's hand to that player's Used Pile."
 * <p>
 * Dark plays Scanning Crew (use 1 Force to look at Light's hand; may move one Rebel found there to the top of Light's
 * Used Pile). Light's hand is one Rebel Trooper.
 */
public class Achievement_no_one_on_board_Tests {
    private static final String ID = "no-one-on-board";

    private VirtualTableScenario scenario() {
        return PlaysTable.open(new HashMap<>(), new HashMap<>() {{
            put("crew", "1_266");
        }});
    }

    @Test
    public void NoOneOnBoardCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("No One On Board", row.name());
        assertEquals("Your Scanning Crew moves a Rebel from an opponent's hand to that player's Used Pile.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ScanningCrewMovingARebelTrooperEarnsItForDarkOnly() {
        var scn = scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var trooper = scn.GetLSFiller(1);

        lookAtLightsHand(scn);
        scn.DSChooseYes();
        // The only Rebel in the hand.
        scn.DSDecided("temp0");
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(trooper));
        assertEquals(0, scn.GetLSHandCount());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LookingAndLeavingTheRebelInHandDoesNotEarnIt() {
        var scn = scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        lookAtLightsHand(scn);
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSHandCount());

        awards.AssertNobodyEarned(ID);
    }

    /** Dark plays Scanning Crew and looks at Light's hand of one Rebel Trooper. */
    private static void lookAtLightsHand(VirtualTableScenario scn) {
        scn.MoveCardsToLSHand(scn.GetLSFiller(1));
        scn.MoveCardsToHand(scn.GetDSCard("crew"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("crew"));
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.DSExpectDecision("Do you want to place a Rebel from opponent's hand in Used Pile?");
    }
}
