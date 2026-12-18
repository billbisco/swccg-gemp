package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Shared setup for the batch 16 admiral and Admiral's Order tests (copied from the batch 14 fleet harness). The table is put in
 * place with the scenario helpers; every battle is initiated, fought and paid through the game's own actions. No
 * battle destiny is drawn: power alone decides the battle, so each test names the powers that make the damage.
 */
final class OrdersHarness {
    private OrdersHarness() {
    }

    /** A game with the given cards, 40-card decks, Open format. Call {@code scn.StartGame()} next. */
    static VirtualTableScenario scenario(Map<String, String> light, Map<String, String> dark) {
        return new VirtualTableScenario(
                new HashMap<>(light),
                new HashMap<>(dark),
                40,
                40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Light initiates a battle at {@code location} in its battle phase and wins on power: Dark owes {@code damage}. */
    static void lightBattlesAndWins(VirtualTableScenario scn, PhysicalCardImpl location, int damage) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(location);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.LSWonBattle());
        assertEquals(damage, scn.GetUnpaidDSBattleDamage());
    }

    /** Dark initiates a battle at {@code location} in its battle phase and wins on power: Light owes {@code damage}. */
    static void darkBattlesAndWins(VirtualTableScenario scn, PhysicalCardImpl location, int damage) {
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(2);
        scn.DSInitiateBattle(location);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.DSWonBattle());
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
    }

    /** As {@link #lightBattlesAndWins}, then Dark pays it all from its Reserve Deck and the battle ends. */
    static void lightWinsBattle(VirtualTableScenario scn, PhysicalCardImpl location, int damage) {
        lightBattlesAndWins(scn, location, damage);
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /** As {@link #darkBattlesAndWins}, then Light pays it all from its Reserve Deck and the battle ends. */
    static void darkWinsBattle(VirtualTableScenario scn, PhysicalCardImpl location, int damage) {
        darkBattlesAndWins(scn, location, damage);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /** Dark deploys {@code card} from hand to {@code where} in its deploy phase. */
    static void darkDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl where, int force) {
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(force);
        scn.DSDeployCard(card);
        scn.DSChooseCard(where);
        scn.PassAllResponses();
    }

    /** Light deploys {@code card} from hand to {@code where} in its deploy phase. */
    static void lightDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl where, int force) {
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(force);
        scn.LSDeployCard(card);
        scn.LSChooseCard(where);
        scn.PassAllResponses();
    }

    /** Dark deploys {@code card} (an Effect or Admiral's Order that deploys on table) from hand in its deploy phase. */
    static void darkDeploysOnTable(VirtualTableScenario scn, PhysicalCardImpl card) {
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(card);
        scn.PassAllResponses();
    }

    /** Light deploys {@code card} (an Effect or Admiral's Order that deploys on table) from hand in its deploy phase. */
    static void lightDeploysOnTable(VirtualTableScenario scn, PhysicalCardImpl card) {
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(card);
        scn.PassAllResponses();
    }
}
