package com.gempukku.swccgo.achievements.b08;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * AT-AT Cannon (3_158) on Blizzard 2 (3_155): "May target a ... character ... at same or adjacent site using 2 Force.
 * Draw destiny. Add 1 if targeting a character ... Target hit if total destiny > defense value."
 * Electro-Rangefinder (3_095), deployed on the cannon: "It may fire at targets two sites away."
 * Hoth sites in a row: Defensive Perimeter (3rd Marker), North Ridge (4th Marker), Ice Plains (5th Marker).
 * The battle is at the Ice Plains: Dark's Snowtrooper (3_91) against Light's Rebel Trooper (1_28, defense value 1).
 */
final class CannonHarness {
    private CannonHarness() {
    }

    static VirtualTableScenario scenario() {
        return GroundWar.table(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("perimeter", "3_144");
                    put("ridge", "3_149");
                    put("plains", "3_148");
                    put("blizzard2", "3_155");
                    put("cannon", "3_158");
                    put("rangefinder", "3_95");
                    put("snowtrooper", "3_91");
                }});
    }

    /**
     * Blizzard 2 with the cannon (and the Rangefinder on it when {@code rangefinder}) waits at {@code walkerSite};
     * the battle will be at the Ice Plains.
     */
    static void setUp(VirtualTableScenario scn, String walkerSite, boolean rangefinder) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.MoveLocationToTable(scn.GetDSCard("ridge"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        var blizzard2 = scn.GetDSCard("blizzard2");
        scn.MoveCardsToLocation(scn.GetDSCard(walkerSite), blizzard2);
        scn.AttachCardsTo(blizzard2, scn.GetDSCard("cannon"));
        if (rangefinder)
            scn.AttachCardsTo(scn.GetDSCard("cannon"), scn.GetDSCard("rangefinder"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("snowtrooper"), scn.GetLSCard("trooper"));
    }

    /** Sites between Blizzard 2 and the Rebel Trooper, as the game counts them. */
    static int distance(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getDistanceBetweenSites(scn.gameState(),
                scn.GetDSCard("blizzard2").getAtLocation(), scn.GetLSCard("trooper").getAtLocation());
    }

    /** Dark battles at the Ice Plains and fires the cannon at the Rebel Trooper, weapon destiny {@code destiny}. */
    static void darkFiresTheCannon(VirtualTableScenario scn, int destiny) {
        PhysicalCardImpl plains = scn.GetDSCard("plains");
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(plains);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        assertEquals(plains, scn.GetLSCard("trooper").getAtLocation());
    }
}
