package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertTrue;

/**
 * Starships at Tatooine (1_289), with Tatooine: Docking Bay 94 (1_291) on table (Fusion Generator Supply Tanks: "Deploy
 * on your starship at a system or sector where a related docking bay is on table. Adds 1 to hyperspeed, power and
 * maneuver.").
 * <ul>
 *     <li>Devices: Dark's Imperial-Class Star Destroyer (1_302) takes Tractor Beam (2_115, "your Star Destroyer"),
 *     Deflector Shield Generators (3_94, "any Star Destroyer") and Fusion Generator Supply Tanks (1_203). Light's
 *     Corellian Corvette (1_140) takes Rectenna (2_27, "your starship"), Targeting Computer (1_39, "any starship")
 *     and Fusion Generator Supply Tanks (1_36).</li>
 *     <li>Maneuver: Light's A-wing (9_62, maneuver 5, permanent pilot) with Special Modifications (1_65: "deploy on
 *     any starship to add 2 to its armor or maneuver") and Targeting Computer (+1 maneuver). Dark's Dengar In
 *     Punishing One (109_10, maneuver 5) with Dark Maneuvers (1_241: "Add 2 to maneuver and 1 to power of any
 *     starfighter for the remainder of this turn").</li>
 * </ul>
 */
final class StarshipTable {
    private StarshipTable() {
    }

    static VirtualTableScenario table() {
        var scn = B24Table.open(
                new HashMap<>() {{
                    put("corvette", "1_140");
                    put("rectenna", "2_27");
                    put("targeting", "1_39");
                    put("tanks", "1_36");
                    put("awing", "9_62");
                    put("specialMods", "1_65");
                }},
                new HashMap<>() {{
                    put("tatooine", "1_289");
                    put("db94", "1_291");
                    put("destroyer", "1_302");
                    put("tractorBeam", "2_115");
                    put("shieldGenerators", "3_94");
                    put("tanks", "1_203");
                    put("punishingOne", "109_10");
                    put("darkManeuvers", "1_241");
                }});
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("db94"));
        return scn;
    }

    static PhysicalCardImpl tatooine(VirtualTableScenario scn) {
        return scn.GetDSCard("tatooine");
    }

    /** {@code starship} is at Tatooine carrying {@code carried} (already on it). */
    static void atTatooine(VirtualTableScenario scn, PhysicalCardImpl starship, PhysicalCardImpl... carried) {
        scn.MoveCardsToLocation(tatooine(scn), starship);
        if (carried.length > 0)
            scn.AttachCardsTo(starship, carried);
    }

    /** Light deploys {@code card} from hand on {@code starship} in its first deploy phase. */
    static void lightDeploysOn(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl starship) {
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.LSDeployCard(card);
        scn.LSChooseCard(starship);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(starship, card));
    }

    /** Dark deploys {@code card} from hand on {@code starship} in its first deploy phase. */
    static void darkDeploysOn(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl starship) {
        scn.MoveCardsToDSHand(card);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        scn.DSChooseCard(starship);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(starship, card));
    }
}
