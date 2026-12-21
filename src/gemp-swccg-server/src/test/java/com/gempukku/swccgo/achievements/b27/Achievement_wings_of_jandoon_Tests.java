package com.gempukku.swccgo.achievements.b27;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Wings Of Jandoon (wings-of-jandoon), Characters, 1 point, Light Side.
 * Catalog wording: "Your Tzizvvt 'flies' during your deploy phase."
 * <p>
 * Changed by Bill 21 Dec 2026: any 'flight' counts (it was "two sites in one move").
 * <p>
 * Tzizvvt (2_22, A New Hope): "May 'fly' (move) only during your deploy phase, up to two sites away, for 1 Force."
 * Tatooine: Cantina (1_128), Tatooine: Docking Bay 94 (1_129) and Tatooine: Marketplace (Dark's starting site) lie in
 * that order; Tzizvvt flies two sites or one. The near miss: in the move phase Tzizvvt may not move at all.
 */
public class Achievement_wings_of_jandoon_Tests {
    private static final String ID = "wings-of-jandoon";

    private static VirtualTableScenario table() {
        var scn = B27Table.open(
                new HashMap<>() {{
                    put("tzizvvt", "2_22");
                    put("cantina", "1_128");
                    put("dockingBay", "1_129");
                }},
                new HashMap<>());
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveLocationToTable(scn.GetLSCard("dockingBay"));
        return scn;
    }

    /** Light's deploy phase: Tzizvvt flies from {@code from} to {@code to} for 1 Force. */
    private static void fly(VirtualTableScenario scn, PhysicalCardImpl fromSite, PhysicalCardImpl toSite) {
        var tzizvvt = scn.GetLSCard("tzizvvt");
        scn.MoveCardsToLocation(fromSite, tzizvvt);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(2);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(tzizvvt, toSite);
        scn.PassAllResponses();
        assertEquals(toSite, tzizvvt.getAtLocation());
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void WingsOfJandoonCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Wings Of Jandoon", row.name());
        assertEquals("Your Tzizvvt 'flies' during your deploy phase.", row.description());
        assertEquals(1, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void FlyingTwoSitesEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        // Cantina - Docking Bay 94 - Marketplace: the Cantina and the Marketplace are two sites apart.
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("cantina"), scn.GetLSCard("dockingBay")));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("dockingBay"), scn.GetDSStartingLocation()));
        assertFalse(scn.IsAdjacentTo(scn.GetLSCard("cantina"), scn.GetDSStartingLocation()));

        fly(scn, scn.GetLSCard("cantina"), scn.GetDSStartingLocation());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FlyingOneSiteEarnsIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("dockingBay"), scn.GetLSCard("cantina")));

        fly(scn, scn.GetLSCard("dockingBay"), scn.GetLSCard("cantina"));

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Tatooine: Cantina", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TzizvvtCannotFlyInTheMovePhaseAndEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var tzizvvt = scn.GetLSCard("tzizvvt");
        scn.MoveCardsToLocation(scn.GetLSCard("dockingBay"), tzizvvt);
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.MOVE);

        assertFalse(scn.LSMoveAvailable(tzizvvt));
        scn.SkipToPhase(Phase.BATTLE);

        awards.AssertNobodyEarned(ID);
    }
}
