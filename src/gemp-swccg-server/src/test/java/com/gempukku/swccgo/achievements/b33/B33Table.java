package com.gempukku.swccgo.achievements.b33;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;
import java.util.Map;

/**
 * The table the batch b33 tests start from: default starting sites (Light: Cloud City: Chasm Walkway, Dark:
 * Tatooine: Marketplace), 40 filler cards a side, Open format. Each test names its own real cards. Battles are
 * initiated and fought through the game's own actions; no battle destiny is drawn unless a test says so.
 */
final class B33Table {
    private B33Table() {
    }

    static VirtualTableScenario open(Map<String, String> light, Map<String, String> dark) {
        return new VirtualTableScenario(new HashMap<>(light), new HashMap<>(dark), 40, 40,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** Dark initiates a battle at {@code location} and is asked for its first weapons segment action. */
    static void darkBattles(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(8);
        scn.DSInitiateBattle(location);
        scn.DSExpectDecision("Choose weapons segment action to play or Pass");
    }

    /** Light initiates a battle at {@code location} and is asked for its first weapons segment action. */
    static void lightBattles(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(8);
        scn.LSInitiateBattle(location);
        scn.LSExpectDecision("Choose weapons segment action to play or Pass");
    }

    /** In Dark's weapons segment, Dark fires {@code weapon} at {@code target}; {@code destinies} are drawn in that order. */
    static void darkFires(VirtualTableScenario scn, PhysicalCardImpl weapon, PhysicalCardImpl target, int... destinies) {
        for (int i = destinies.length - 1; i >= 0; i--)
            scn.PrepareDSDestiny(destinies[i]);
        scn.DSUseCardAction(weapon);
        scn.DSChooseCard(target);
        scn.PassAllResponses();
    }

    /** In Light's weapons segment, Light fires {@code weapon} at {@code target}; {@code destinies} are drawn in that order. */
    static void lightFires(VirtualTableScenario scn, PhysicalCardImpl weapon, PhysicalCardImpl target, int... destinies) {
        for (int i = destinies.length - 1; i >= 0; i--)
            scn.PrepareLSDestiny(destinies[i]);
        scn.LSUseCardAction(weapon);
        scn.LSChooseCard(target);
        scn.PassAllResponses();
    }

    /**
     * After {@code shooter} has fired a one-destiny weapon (and paid for it), both players pass every response window
     * up to the 'hit', and {@code shooter} is left at the response window for the target just 'hit'. The opponent of
     * the player acting answers first at each step.
     */
    static void passUntilJustHit(VirtualTableScenario scn, String shooter, String forceText, String weaponTitle) {
        String other = shooter.equals(scn.DS) ? scn.LS : scn.DS;
        for (String step : new String[] {forceText, "Fire " + weaponTitle, "COST_TO_DRAW_DESTINY_CARD", "ABOUT_TO_DRAW_DESTINY_CARD",
                "DESTINY_DRAWN", "COMPLETE_DESTINY_DRAW", "DRAWING_DESTINY_COMPLETE", "ABOUT_TO_BE_HIT"}) {
            scn.ExpectDecision(other, step);
            scn.PlayerPass(other);
            scn.ExpectDecision(shooter, step);
            scn.PlayerPass(shooter);
        }
        scn.ExpectDecision(other, "HIT -");
        scn.PlayerPass(other);
        scn.ExpectDecision(shooter, "'Hit'");
    }
}
