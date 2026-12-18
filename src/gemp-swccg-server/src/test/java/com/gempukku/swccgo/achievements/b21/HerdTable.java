package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Bantha Herd (7_221, Dark Mobile Effect): "Deploy on an exterior Tatooine site. ... During battle here, if your Tusken
 * Raider or bantha here, may add one battle destiny." Dark deploys it on its Tatooine: Marketplace (exterior) and
 * battles Light's Rebel Trooper (1_28, power 1) there with a Tusken Raider (1_196, power 1) or, in the near miss, a
 * Stormtrooper (1_194, power 1). Neither side has the ability to draw battle destiny; the Herd's added destiny is not
 * drawn either: 1 against 1.
 */
final class HerdTable {
    private HerdTable() {
    }

    static VirtualTableScenario table() {
        return B21Table.open(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("herd", "7_221");
                    put("tusken", "1_196");
                    put("stormtrooper", "1_194");
                }});
    }

    /**
     * Dark's deploy phase: Bantha Herd on the Marketplace (starting direction Left), where {@code darkCharacter} and the
     * Rebel Trooper wait; then Dark battles there. Stops at Dark's first weapons segment action.
     */
    static void darkBattlesAtTheHerd(VirtualTableScenario scn, PhysicalCardImpl darkCharacter) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, darkCharacter, scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("herd"));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("herd"));
        scn.DSChooseCard(site);
        scn.PassAllResponsesUntil("Choose starting direction");
        scn.DSChoose("Left");
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        scn.DSExpectDecision("Choose weapons segment action");
        // Ability 1 is too little to draw battle destiny on its own.
        assertEquals(0, scn.GetDSBattleDestinyCount());
    }

    /** The rest of the battle with no battle destiny drawn: 1 against 1. */
    static void battleEnds(VirtualTableScenario scn) {
        scn.PassWeaponsSegmentActions();
        scn.SkipBattleDestinyDraws(false);
        scn.PassAllResponsesUntil("Choose Battle action");
    }
}
