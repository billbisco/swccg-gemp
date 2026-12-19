package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Keep Firing (keep-firing), Plays group, 3 points.
 * Catalog wording: "You play the same Interrupt 3 times in one turn."
 * <p>
 * Dark plays Scanning Crew (Used Interrupt: use 1 Force to look at Light's hand). Light's hand holds Figrin D'an,
 * who is not a Rebel, so each play ends after the look.
 */
public class Achievement_keep_firing_Tests {
    private static final String ID = "keep-firing";

    private VirtualTableScenario scenario() {
        return PlaysTable.open(
                new HashMap<>() {{
                    put("figrin", "1_009");
                }},
                new HashMap<>() {{
                    put("crew1", "1_266");
                    put("crew2", "1_266");
                    put("crew3", "1_266");
                    put("fear", "4_141");
                }});
    }

    @Test
    public void KeepFiringCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Keep Firing", row.name());
        assertEquals("You play the same Interrupt 3 times in one turn.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThreeScanningCrewsInOneTurnEarnItForDarkOnly() {
        var scn = scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn);

        playScanningCrew(scn, scn.GetDSCard("crew1"));
        playScanningCrew(scn, scn.GetDSCard("crew2"));
        playScanningCrew(scn, scn.GetDSCard("crew3"));
        assertTrue(scn.GetDSUsedPile().containsAll(List.of(scn.GetDSCard("crew1"), scn.GetDSCard("crew2"), scn.GetDSCard("crew3"))));

        awards.AssertEarned(scn.DS, ID);
        assertEquals("3", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoScanningCrewsAndAFearDoNotEarnIt() {
        var scn = scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn);

        playScanningCrew(scn, scn.GetDSCard("crew1"));
        playScanningCrew(scn, scn.GetDSCard("crew2"));
        // A different Interrupt is the third play.
        scn.DSPlayCard(scn.GetDSCard("fear"));
        scn.PassAllResponses();
        scn.LSChoose("Lose 1 Force from Reserve Deck");
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TheCountStartsAgainNextTurn() {
        var scn = scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn);

        playScanningCrew(scn, scn.GetDSCard("crew1"));
        playScanningCrew(scn, scn.GetDSCard("crew2"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(1);
        playScanningCrew(scn, scn.GetDSCard("crew3"));

        // Two in the first turn and one in the next: never three in one turn.
        awards.AssertNobodyEarned(ID);
    }

    private static void setUp(VirtualTableScenario scn) {
        scn.MoveCardsToLSHand(scn.GetLSCard("figrin"));
        scn.MoveCardsToHand(scn.GetDSCard("crew1"), scn.GetDSCard("crew2"), scn.GetDSCard("crew3"), scn.GetDSCard("fear"));
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    /** Dark uses 1 Force, looks at Light's hand (no Rebel there) and the Interrupt goes to the Used Pile. */
    private static void playScanningCrew(VirtualTableScenario scn, PhysicalCardImpl crew) {
        scn.DSPlayCard(crew);
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        // Light may act after each of Dark's actions in Dark's deploy phase.
        scn.LSPass();
    }
}
