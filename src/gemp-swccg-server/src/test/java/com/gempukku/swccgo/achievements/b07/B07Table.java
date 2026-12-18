package com.gempukku.swccgo.achievements.b07;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertTrue;

/**
 * The table every batch b07 board test starts from (professions): default sites (Light's Cloud City: Chasm Walkway,
 * Dark's Tatooine: Marketplace), 20 filler cards a side, Open format. Plus the deploy steps the tests share.
 */
final class B07Table {
    private B07Table() {
    }

    static VirtualTableScenario open(HashMap<String, String> light, HashMap<String, String> dark) {
        return new VirtualTableScenario(light, dark, 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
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
