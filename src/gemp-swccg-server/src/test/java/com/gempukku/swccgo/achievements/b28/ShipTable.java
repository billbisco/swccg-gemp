package com.gempukku.swccgo.achievements.b28;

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
 * Space setup for the batch b28 gunner and droid tests (after the batch 15 harness): 40-card decks, Open format. Battles
 * are initiated, fought and paid through the game's own actions; no battle destiny is drawn unless a test says so.
 */
final class ShipTable {
    private ShipTable() {
    }

    static VirtualTableScenario scenario(Map<String, String> light, Map<String, String> dark) {
        return new VirtualTableScenario(new HashMap<>(light), new HashMap<>(dark), 40, 40,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** Light battles at {@code location}, nobody draws battle destiny, Light wins and Dark pays {@code damage} from its Reserve Deck. */
    static void lightWinsBattle(VirtualTableScenario scn, PhysicalCardImpl location, int damage) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(location);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.LSWonBattle());
        assertEquals(damage, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /** Dark battles at {@code location}, nobody draws battle destiny, Dark wins and Light pays {@code damage} from its Reserve Deck. */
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

    /** Dark battles at {@code location} and fires {@code weapon} at {@code target}; {@code destinies} are drawn in that order. */
    static void darkFiresInBattle(VirtualTableScenario scn, PhysicalCardImpl location, PhysicalCardImpl weapon,
                                  PhysicalCardImpl target, int... destinies) {
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(6);
        scn.DSInitiateBattle(location);
        scn.DSExpectDecision("Choose weapons segment action to play or Pass");
        for (int i = destinies.length - 1; i >= 0; i--)
            scn.PrepareDSDestiny(destinies[i]);
        scn.DSUseCardAction(weapon);
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose weapons segment action to play or Pass");
    }

    /** Light battles at {@code location} and fires {@code weapon} at {@code target}; {@code destinies} are drawn in that order. */
    static void lightFiresInBattle(VirtualTableScenario scn, PhysicalCardImpl location, PhysicalCardImpl weapon,
                                   PhysicalCardImpl target, int... destinies) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(8);
        scn.LSInitiateBattle(location);
        scn.LSExpectDecision("Choose weapons segment action to play or Pass");
        for (int i = destinies.length - 1; i >= 0; i--)
            scn.PrepareLSDestiny(destinies[i]);
        scn.LSUseCardAction(weapon);
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose weapons segment action to play or Pass");
    }
}
