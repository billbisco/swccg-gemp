package com.gempukku.swccgo.achievements.b12;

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
 * Shared setup for the batch 12 starship tests. The table is put in place with the scenario helpers; every battle is
 * initiated, fought and paid through the game's own actions. No battle destiny is drawn: power alone decides the battle,
 * so each test names the powers that make the damage.
 */
final class SpaceBattleHarness {
    private SpaceBattleHarness() {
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
     * Light initiates a battle at {@code location} in its battle phase, nobody draws battle destiny, Light wins on power
     * and Dark pays exactly {@code damage} (the difference in power) from its Reserve Deck.
     */
    static void lightWinsBattle(VirtualTableScenario scn, PhysicalCardImpl location, int damage) {
        scn.SkipToLSTurn(Phase.BATTLE);
        lightWinsBattleThisPhase(scn, location, damage);
    }

    /** As {@link #lightWinsBattle}, when Light is already in its battle phase. */
    static void lightWinsBattleThisPhase(VirtualTableScenario scn, PhysicalCardImpl location, int damage) {
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(location);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.LSWonBattle());
        assertEquals(damage, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /**
     * Dark initiates a battle at {@code location} in its battle phase, nobody draws battle destiny, Dark wins on power
     * and Light pays exactly {@code damage} (the difference in power) from its Reserve Deck.
     */
    static void darkWinsBattle(VirtualTableScenario scn, PhysicalCardImpl location, int damage) {
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(2);
        scn.DSInitiateBattle(location);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.DSWonBattle());
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }
}
