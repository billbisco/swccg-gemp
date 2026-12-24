package com.gempukku.swccgo.rules.movement;

import com.gempukku.swccgo.common.LocationPlacementDirection;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.layout.LocationPlacement;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MoveThroughSitesTests {
    //Movement - moving through locations
    //To move from A to C through B, the whole path must be within range, nothing at the final location may prevent the
    //move from the first location, and the card must be able to move from A to B. The cost is that of moving from the
    //initial to the final location; sites passed through cost nothing. A site that may not be left is the
    //farthest site that can be reached.

    private static final String[] SITES = {"A", "B", "C", "D", "E", "F"};

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("A", "5_78"); //Carbonite Chamber
                    //site B, Chasm Walkway, is the starting location
                    put("C", "5_81"); //Incinerator
                    put("D", "5_82"); //Lower Corridor
                    put("E", "5_84"); //Upper Plaza Corridor
                    put("F", "7_115"); //West Gallery
                    put("tube", "1_148"); //Lift Tube, landspeed 3
                    put("panel", "2_29"); //Sensor Panel, landspeed +1
                    put("r4e1", "1_25"); //landspeed +1
                    put("kalfalnl", "1_15"); //landspeed 3
                    put("cal", "3_2"); //your vehicles move for free if moving toward same site as Cal
                }},
                new HashMap<>() {{
                    put("battledroid", "12_118"); //opponent's characters require +1 Force to move from same site
                    put("bewil", "5_92"); //opponent's characters may not move from same site to a mobile site
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private PhysicalCardImpl site(VirtualTableScenario scn, String letter) {
        return letter.equals("B") ? scn.GetLSStartingLocation() : scn.GetLSCard(letter);
    }

    private VirtualTableScenario sixSites() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(site(scn, "A"), new LocationPlacement(Title.Bespin, null, null, site(scn, "B"), LocationPlacementDirection.LEFT_OF));
        for (int i = 2; i < SITES.length; ++i) {
            scn.MoveLocationToTable(site(scn, SITES[i]), new LocationPlacement(Title.Bespin, null, null, site(scn, SITES[i - 1]), LocationPlacementDirection.RIGHT_OF));
        }
        return scn;
    }

    private VirtualTableScenario liftTubeAtA() {
        var scn = sixSites();
        var tube = scn.GetLSCard("tube");
        scn.MoveCardsToLocation(site(scn, "A"), tube);
        scn.AttachCardsTo(tube, scn.GetLSCard("panel"));
        scn.BoardAsPassenger(tube, scn.GetLSCard("r4e1"));
        return scn;
    }

    private VirtualTableScenario kalfalnlAtA() {
        var scn = sixSites();
        scn.MoveCardsToLocation(site(scn, "A"), scn.GetLSCard("kalfalnl"));
        return scn;
    }

    /** Moves the card using landspeed and returns the Force used. */
    private int move(VirtualTableScenario scn, PhysicalCardImpl card, String destination) {
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(card, "Move using landspeed");
        scn.LSChooseCard(site(scn, destination));
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void MoveThroughSitesCostsTheSameForEveryDistanceWithinLandspeed() {
        for (int i = 1; i < SITES.length; ++i) {
            var scn = liftTubeAtA();
            var tube = scn.GetLSCard("tube");
            assertEquals(1, move(scn, tube, SITES[i]));
            assertAtLocation(site(scn, SITES[i]), tube);
        }
    }

    @Test
    public void MoveThroughSitesMayNotExceedLandspeed() {
        var scn = kalfalnlAtA();
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(scn.GetLSCard("kalfalnl"), "Move using landspeed");
        assertEquals(3, scn.LSGetCardChoiceCount()); //B, C and D
        assertFalse(scn.LSHasCardChoiceAvailable(site(scn, "E")));
    }

    @Test
    public void MoveThroughSitesIsFreeWhenMovingTowardCalAlder() {
        for (int i = 1; i < SITES.length; ++i) {
            var scn = liftTubeAtA();
            scn.MoveCardsToLocation(site(scn, "F"), scn.GetLSCard("cal"));
            assertEquals(0, move(scn, scn.GetLSCard("tube"), SITES[i]));
            assertAtLocation(site(scn, SITES[i]), scn.GetLSCard("tube"));
        }
    }

    @Test
    public void MoveThroughSitesIsNotFreeWhenMovingAwayFromCalAlder() {
        var scn = liftTubeAtA();
        scn.MoveCardsToLocation(site(scn, "A"), scn.GetLSCard("cal"));
        assertEquals(1, move(scn, scn.GetLSCard("tube"), "F"));
    }

    @Test
    public void MoveThroughSitesPaysCostModifierOnlyAtTheInitialSite() {
        //Security Battle Droid at A costs a character 1 more; at a site only passed through, or at the final site, nothing
        int[] expected = {2, 1, 1, 1};
        for (int i = 0; i < expected.length; ++i) {
            var scn = kalfalnlAtA();
            scn.MoveCardsToLocation(site(scn, SITES[i]), scn.GetDSCard("battledroid"));
            assertEquals(expected[i], move(scn, scn.GetLSCard("kalfalnl"), "D"));
            assertAtLocation(site(scn, "D"), scn.GetLSCard("kalfalnl"));
        }
    }

    @Test
    public void MoveThroughSitesVehicleIsNotAffectedByCharacterCostModifier() {
        var scn = liftTubeAtA();
        scn.MoveCardsToLocation(site(scn, "A"), scn.GetDSCard("battledroid"));
        assertEquals(1, move(scn, scn.GetLSCard("tube"), "F"));
    }

    @Test
    public void MoveThroughSitesCannotStartWhenMovingToTheNextSiteIsPrevented() {
        var scn = kalfalnlAtA();
        scn.MoveCardsToLocation(site(scn, "A"), scn.GetDSCard("bewil"));
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("kalfalnl"), "Move using landspeed"));
    }

    @Test
    public void MoveThroughSitesMayNotGoBeyondASiteThatMayNotBeLeft() {
        //Bewil at C: B and C may be reached, D may not, although it is within range
        var scn = kalfalnlAtA();
        scn.MoveCardsToLocation(site(scn, "C"), scn.GetDSCard("bewil"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(scn.GetLSCard("kalfalnl"), "Move using landspeed");
        assertTrue(scn.LSHasCardChoicesAvailable(site(scn, "B"), site(scn, "C")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(site(scn, "D")));
        scn.LSChooseCard(site(scn, "C"));
        scn.PassAllResponses();
        assertAtLocation(site(scn, "C"), scn.GetLSCard("kalfalnl"));
    }

    @Test
    public void MoveThroughSitesMayEndAtTheSiteThatMayNotBeLeft() {
        var scn = kalfalnlAtA();
        scn.MoveCardsToLocation(site(scn, "D"), scn.GetDSCard("bewil"));
        assertEquals(1, move(scn, scn.GetLSCard("kalfalnl"), "D"));
        assertAtLocation(site(scn, "D"), scn.GetLSCard("kalfalnl"));
    }
}
