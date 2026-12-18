package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertTrue;

/**
 * Character loadouts at Tatooine: Marketplace. Light: an Echo Base Trooper (3_6, a trooper) with Echo Trooper Backpack
 * (3_29: "Deploy on your trooper. May use any number of weapons and devices."), Tatooine Utility Belt (1_40: "Use 1
 * Force to deploy on any Rebel or alien."), Wrist Comlink (7_54) and Echo Base Trooper Rifle (7_158). Dark: a
 * Stormtrooper (1_194) with Stormtrooper Backpack (1_206), Stormtrooper Utility Belt (1_207: "Use 1 Force to deploy on
 * any Imperial or alien."), Comlink (1_201) and Blaster Rifle (1_312); Bossk (4_92, alien) and Dengar (4_100) with
 * Mandalorian Armor (5_109: "Use 3 Force to deploy on any Imperial or alien (except Vader or Boba Fett).") and Jet
 * Pack (6_140: "Use 3 Force to deploy on any alien (except Boba Fett or Jabba).").
 */
final class LoadoutTable {
    private LoadoutTable() {
    }

    static VirtualTableScenario table() {
        var scn = B24Table.open(
                new HashMap<>() {{
                    put("echo", "3_6");
                    put("echoBackpack", "3_29");
                    put("tatooineBelt", "1_40");
                    put("wristComlink", "7_54");
                    put("echoRifle", "7_158");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("stormBackpack", "1_206");
                    put("stormBelt", "1_207");
                    put("comlink", "1_201");
                    put("rifle", "1_312");
                    put("bossk", "4_92");
                    put("dengar", "4_100");
                    put("armor", "5_109");
                    put("jetPack", "6_140");
                }});
        scn.StartGame();
        return scn;
    }

    /** {@code character} stands at the Marketplace carrying {@code carried} (already on it). */
    static void carrying(VirtualTableScenario scn, PhysicalCardImpl character, PhysicalCardImpl... carried) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), character);
        scn.AttachCardsTo(character, carried);
    }

    /** Light deploys {@code card} from hand on {@code character} in its first deploy phase. */
    static void lightDeploysOn(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl character) {
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.LSDeployCard(card);
        scn.LSChooseCard(character);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(character, card));
    }

    /** Dark deploys {@code card} from hand on {@code character} in its first deploy phase. */
    static void darkDeploysOn(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl character) {
        scn.MoveCardsToDSHand(card);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        scn.DSChooseCard(character);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(character, card));
    }
}
