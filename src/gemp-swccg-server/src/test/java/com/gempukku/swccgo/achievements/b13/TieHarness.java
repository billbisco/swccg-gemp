package com.gempukku.swccgo.achievements.b13;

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
 * Shared setup for the batch 13 TIE tests (copied from the batch 12 space harness). The table is put in place with the
 * scenario helpers; every battle is initiated, fought and paid through the game's own actions. Unless a test says
 * otherwise no battle destiny is drawn: power alone decides the battle, so each test names the powers that make the damage.
 */
final class TieHarness {
    private TieHarness() {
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

    /**
     * Dark initiates a battle at {@code location} in its battle phase, nobody draws battle destiny, Dark wins on power
     * and Light pays exactly {@code damage} (the difference in power) from its Reserve Deck.
     */
    static void darkWinsBattle(VirtualTableScenario scn, PhysicalCardImpl location, int damage) {
        scn.SkipToDSTurn(Phase.BATTLE);
        darkWinsBattleThisPhase(scn, location, damage);
    }

    /** As {@link #darkWinsBattle}, when Dark is already in its battle phase. */
    static void darkWinsBattleThisPhase(VirtualTableScenario scn, PhysicalCardImpl location, int damage) {
        scn.DSActivateForceCheat(2);
        scn.DSInitiateBattle(location);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.DSWonBattle());
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /** Dark deploys {@code card} from hand to {@code where} in its deploy phase. */
    static void darkDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl where, int force) {
        scn.MoveCardsToDSHand(card);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        scn.DSChooseCard(where);
        scn.PassAllResponses();
    }
}
