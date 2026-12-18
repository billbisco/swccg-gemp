package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertTrue;

/**
 * The table every batch b03 test starts from (Jabba's court): default sites (Light's Cloud City: Chasm Walkway, Dark's
 * Tatooine: Marketplace) plus Light's Jabba's Palace: Audience Chamber, put on table by {@link #start}; 20 filler cards
 * a side, Open format. Plus the deploy steps the tests share.
 */
final class B03Table {
    private B03Table() {
    }

    static VirtualTableScenario open(HashMap<String, String> light, HashMap<String, String> dark) {
        light.put("chamber", "6_081");  // Jabba's Palace: Audience Chamber (Jabba's Palace)
        return new VirtualTableScenario(light, dark, 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** Starts the game and puts Light's Jabba's Palace: Audience Chamber on table. */
    static void start(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveLocationToTable(chamber(scn));
        assertTrue(chamber(scn).getZone().isInPlay());
    }

    /** Jabba's Palace: Audience Chamber. */
    static PhysicalCardImpl chamber(VirtualTableScenario scn) {
        return scn.GetLSCard("chamber");
    }

    /** Tatooine: Marketplace, a site that is not the Audience Chamber. */
    static PhysicalCardImpl marketplace(VirtualTableScenario scn) {
        return scn.GetDSStartingLocation();
    }

    /** Light deploys {@code card} from hand to {@code where} in its next deploy phase, with {@code force} Force. */
    static void lightDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl where, int force) {
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(force);
        scn.LSDeployCard(card);
        scn.LSChooseCard(where);
        scn.PassAllResponses();
        assertTrue(card.getZone().isInPlay());
    }

    /** Dark deploys {@code card} from hand to {@code where} in its first deploy phase, with {@code force} Force. */
    static void darkDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl where, int force) {
        scn.MoveCardsToDSHand(card);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        scn.DSChooseCard(where);
        scn.PassAllResponses();
        assertTrue(card.getZone().isInPlay());
    }
}
