package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Point Five Past Lightspeed (point-five-past-lightspeed), Capital Ships &amp; Space, 3 points, Generic.
 * Catalog wording: "Your starship moves to a system 6 or more parsecs away in one move."
 * <p>
 * Changed by Bill 21 Dec 2026 (it was "You win the game in your 10th turn or earlier", which most winners earned).
 * The distance is GEMP's own hyperspeed distance: the difference between the two systems' parsec numbers.
 * Alderaan is parsec 2, Tatooine 7 and Kessel 8 (Premiere systems, one set per side).
 * <ul>
 *   <li>Light: Millennium Falcon (1_143, hyperspeed 6) with Han Solo (1_11) piloting jumps Alderaan to Kessel (6
 *   parsecs); the near miss jumps Alderaan to Tatooine (5).</li>
 *   <li>Dark: Maul's Sith Infiltrator (12_182, hyperspeed 6) with Darth Maul (11_54) piloting jumps Alderaan to
 *   Kessel.</li>
 * </ul>
 */
public class Achievement_point_five_past_lightspeed_Tests {
    private static final String ID = "point-five-past-lightspeed";

    private static VirtualTableScenario table() {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143");
                    put("han", "1_11");
                    put("alderaan", "1_121");
                    put("kessel", "1_126");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("infiltrator", "12_182");
                    put("maul", "11_54");
                    put("alderaan", "1_281");
                    put("kessel", "1_288");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        scn.StartGame();
        return scn;
    }

    @Test
    public void PointFivePastLightspeedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Point Five Past Lightspeed", row.name());
        assertEquals("Your starship moves to a system 6 or more parsecs away in one move.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }

    /** In Light's move phase the Falcon, Han piloting, jumps from Alderaan to {@code to}. */
    private static void falconJumps(VirtualTableScenario scn, PhysicalCardImpl to) {
        var falcon = scn.GetLSCard("falcon");
        var alderaan = scn.GetLSCard("alderaan");
        scn.MoveLocationToTable(alderaan);
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(alderaan, falcon);
        scn.BoardAsPilot(falcon, scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSActivateForceCheat(2);
        scn.LSMoveCard(falcon, to);
        scn.PassAllResponses();
        assertEquals(to, falcon.getAtLocation());
    }

    @Test
    public void FalconJumpingSixParsecsEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        falconJumps(scn, scn.GetLSCard("kessel"));
        assertEquals(6, scn.GetLSCard("kessel").getParsec() - scn.GetLSCard("alderaan").getParsec());

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Millennium Falcon (6 parsecs)", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FalconJumpingFiveParsecsEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        falconJumps(scn, scn.GetLSCard("tatooine"));
        assertEquals(5, scn.GetLSCard("tatooine").getParsec() - scn.GetLSCard("alderaan").getParsec());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void MaulsSithInfiltratorJumpingSixParsecsEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var infiltrator = scn.GetDSCard("infiltrator");
        var alderaan = scn.GetDSCard("alderaan");
        var kessel = scn.GetDSCard("kessel");
        scn.MoveLocationToTable(alderaan);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(alderaan, infiltrator);
        scn.BoardAsPilot(infiltrator, scn.GetDSCard("maul"));

        // Dark's first turn.
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(infiltrator, kessel);
        scn.PassAllResponses();
        assertEquals(kessel, infiltrator.getAtLocation());

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Maul's Sith Infiltrator (6 parsecs)", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }
}
