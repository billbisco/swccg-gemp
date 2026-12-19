package com.gempukku.swccgo.achievements.b08;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * All Terrain Armored Transport (all-terrain-armored-transport), Battle, 3 points, Dark Side.
 * Catalog wording: "You win a battle at a site with at least 1 AT-AT and 1 AT-ST of yours."
 * <p>
 * Dark battles an Echo Base Trooper (3_6) at Hoth: North Ridge (4th Marker) with Blizzard 2 (3_155, an AT-AT) and
 * Blizzard Scout 1 (3_156, an AT-ST); both have permanent pilots. No battle destiny is drawn.
 */
public class Achievement_all_terrain_armored_transport_Tests {
    private static final String ID = "all-terrain-armored-transport";

    @Test
    public void AllTerrainArmoredTransportCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("All Terrain Armored Transport", row.name());
        assertEquals("You win a battle at a site with at least 1 AT-AT and 1 AT-ST of yours.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void WinningWithAnATATAndAnATSTEarnsItForDarkOnly() {
        var scn = scenario();
        scn.StartGame();
        var ridge = scn.GetDSCard("ridge");
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, scn.GetDSCard("blizzard2"), scn.GetDSCard("scout"), scn.GetLSCard("trooper"));
        var awards = AchievementRecorder.attach(scn);

        darkBattlesAndWins(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void WinningWithTheATATAloneEarnsNothing() {
        var scn = scenario();
        scn.StartGame();
        var ridge = scn.GetDSCard("ridge");
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, scn.GetDSCard("blizzard2"), scn.GetLSCard("trooper"));
        var awards = AchievementRecorder.attach(scn);

        darkBattlesAndWins(scn);

        awards.AssertNobodyEarned(ID);
    }

    private static void darkBattlesAndWins(VirtualTableScenario scn) {
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("ridge"));
        scn.SkipToDamageSegment(false);
        assertTrue(scn.DSWonBattle());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    private static VirtualTableScenario scenario() {
        return GroundWar.table(
                new HashMap<>() {{
                    put("trooper", "3_6");
                }},
                new HashMap<>() {{
                    put("ridge", "3_149");
                    put("blizzard2", "3_155");
                    put("scout", "3_156");
                }});
    }
}
