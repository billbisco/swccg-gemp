package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * The table every batch b06 test starts from (droids, troopers and army units, Jedi, Sith and officers): default sites
 * (Light's Cloud City: Chasm Walkway, Dark's Tatooine: Marketplace), 20 filler cards a side, Open format. Plus the
 * steps the tests share.
 */
final class B06Table {
    private B06Table() {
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

    /** Light battles at {@code site} without battle destiny; Dark owes {@code damage} and pays it from the Reserve Deck. */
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

    /** Dark battles at {@code site} without battle destiny; Light owes {@code damage} and pays it from the Reserve Deck. */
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

    /** Light battles at {@code site} without battle destiny and loses; Light owes {@code damage} and pays it from the Reserve Deck. */
    static void lightBattlesAndLoses(VirtualTableScenario scn, PhysicalCardImpl site, int damage) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }
}
