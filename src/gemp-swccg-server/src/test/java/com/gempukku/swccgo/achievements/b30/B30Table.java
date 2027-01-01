package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * The table most batch b30 tests start from: default sites (Light's Cloud City: Chasm Walkway, Dark's Tatooine:
 * Marketplace), 30 filler cards a side, Open format. Plus the steps the tests share.
 */
final class B30Table {
    private B30Table() {
    }

    static VirtualTableScenario open(HashMap<String, String> light, HashMap<String, String> dark) {
        return new VirtualTableScenario(light, dark, 30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** Light, in its next battle phase, battles at {@code site} without battle destiny; Dark owes {@code damage}. */
    static void lightBattlesAndWins(VirtualTableScenario scn, PhysicalCardImpl site, int damage) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(damage, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /** Dark, in its first battle phase, battles at {@code site} without battle destiny; Light owes {@code damage}. */
    static void darkBattlesAndWins(VirtualTableScenario scn, PhysicalCardImpl site, int damage) {
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /** Dark, in its control phase, Force drains at {@code site}; Light loses exactly {@code amount} from its Reserve Deck. */
    static void darkDrains(VirtualTableScenario scn, PhysicalCardImpl site, int amount) {
        int lostBefore = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(site);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(amount, scn.GetLSLostPileCount() - lostBefore);
    }

    /** Light, in its control phase, Force drains at {@code site}; Dark loses exactly {@code amount} from its Reserve Deck. */
    static void lightDrains(VirtualTableScenario scn, PhysicalCardImpl site, int amount) {
        int lostBefore = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(site);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(amount, scn.GetDSLostPileCount() - lostBefore);
    }

    /** Light deploys {@code card} from hand to {@code where} in its next deploy phase. */
    static void lightDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl where, int force) {
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(force);
        scn.LSDeployCard(card);
        scn.LSChooseCard(where);
        scn.PassAllResponses();
        assertTrue(scn.CardsAtLocation(where, card));
    }

    /** Dark deploys {@code card} from hand to {@code where} in its first deploy phase. */
    static void darkDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl where, int force) {
        scn.MoveCardsToDSHand(card);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        scn.DSChooseCard(where);
        scn.PassAllResponses();
        assertTrue(scn.CardsAtLocation(where, card));
    }
}
