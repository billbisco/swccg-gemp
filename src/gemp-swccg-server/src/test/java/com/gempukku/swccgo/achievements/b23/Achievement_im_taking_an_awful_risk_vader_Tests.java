package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * I'm Taking An Awful Risk, Vader (im-taking-an-awful-risk-vader), Ships and places, 3 points, Dark Side.
 * Catalog wording: "Your starship moves as a react to your Homing Beacon."
 * <p>
 * Homing Beacon (7_217, Dark, on an opponent's starship): "Your starships may move for free (and may move as a 'react')
 * to this location." The Beacon is on Light's X-wing at Tibrin (parsec 2) with a Dark TIE Fighter there; Dark's
 * Imperial-Class Star Destroyer (hyperspeed 3) waits at Dantooine (parsec 5). See {@link SpaceTable}.
 */
public class Achievement_im_taking_an_awful_risk_vader_Tests {
    private static final String ID = "im-taking-an-awful-risk-vader";

    @Test
    public void ImTakingAnAwfulRiskVaderCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I'm Taking An Awful Risk, Vader", row.name());
        assertEquals("Your starship moves as a react to your Homing Beacon.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** The X-wing (Beacon on it) and a TIE at Tibrin, the Star Destroyer at Dantooine. */
    private static void beaconTable(VirtualTableScenario scn) {
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), xwing, tie);
        scn.BoardAsPilot(xwing, scn.GetLSCard("pilot"));
        scn.BoardAsPilot(tie, scn.GetDSCard("tiepilot"));
        scn.AttachCardsTo(xwing, scn.GetDSCard("beacon"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("isd"));
    }

    @Test
    public void StarDestroyerReactsToTheBeaconAndEarnsItForDarkOnly() {
        var scn = SpaceTable.table();
        var system = scn.GetLSStartingLocation();
        var isd = scn.GetDSCard("isd");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        beaconTable(scn);
        scn.SkipToLSTurn(Phase.BATTLE);

        // Light starts a battle at Tibrin; Dark answers with the Beacon's react.
        scn.LSUseCardAction(system, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSUseCardAction(scn.GetDSCard("beacon"), "Move starship as a 'react'");
        scn.DSChooseCard(isd);
        scn.PassAllResponses();
        assertEquals(system, isd.getAtLocation());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void MovingToTheBeaconInTheMovePhaseIsNotAReact() {
        var scn = SpaceTable.table();
        var system = scn.GetLSStartingLocation();
        var isd = scn.GetDSCard("isd");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        beaconTable(scn);
        scn.SkipToPhase(Phase.MOVE);

        // "Your starships may move for free ... to this location": a normal move, not a 'react'.
        scn.DSMoveCard(isd, system);
        scn.PassAllResponses();
        assertEquals(system, isd.getAtLocation());

        awards.AssertNobodyEarned(ID);
    }
}
