package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;
import java.util.Map;

/**
 * Two ways to 'crash' a vehicle.
 * Dark: Crash Landing (3_120) with Blizzard 2 (a piloted AT-AT) at Hoth: North Ridge targets Luke's X-34 Landspeeder
 * there. Destiny more than 3 crashes it.
 * Light: Ewok Catapult (8_088) on Endor: Great Forest, fired by an Ewok Tribesman in a battle at Tempest Scout
 * (armor 4). Destiny + 1 for the one Ewok present, more than armor 4, crashes it.
 */
final class CrashHarness {
    private CrashHarness() {
    }

    static VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("ridge", "3_062", "landspeeder", "1_149", "catapult", "8_088",
                        "ewok", "8_013", "forest", "8_074")),
                new HashMap<>(Map.of("crashLanding", "3_120", "blizzard2", "3_155", "tempest", "8_171")),
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        scn.StartGame();
        var ridge = scn.GetLSCard("ridge");
        var forest = scn.GetLSCard("forest");
        scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(ridge, scn.GetDSCard("blizzard2"), scn.GetLSCard("landspeeder"));
        scn.MoveCardsToDSHand(scn.GetDSCard("crashLanding"));
        scn.MoveCardsToLocation(forest, scn.GetDSCard("tempest"), scn.GetLSCard("ewok"));
        scn.AttachCardsTo(forest, scn.GetLSCard("catapult"));
        return scn;
    }

    /** Dark plays Crash Landing in its control phase: Blizzard 2 targets the Landspeeder, destiny {@code destiny}. */
    static void darkPlaysCrashLanding(VirtualTableScenario scn, int destiny) {
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("crashLanding"));
        scn.DSExpectDecision("Choose AT-AT");
        scn.DSChooseCard(scn.GetDSCard("blizzard2"));
        scn.DSExpectDecision("Choose vehicle");
        scn.DSChooseCard(scn.GetLSCard("landspeeder"));
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose Control action");
    }

    /** Light battles at the Great Forest and the Ewok fires the Catapult at Tempest Scout, destiny {@code destiny}. */
    static void lightFiresTheCatapult(VirtualTableScenario scn, int destiny) {
        var forest = scn.GetLSCard("forest");
        scn.LSActivateForceCheat(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(forest);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("catapult"), "Fire");
        scn.LSExpectDecision("Choose character to fire weapon");
        scn.LSChooseCard(scn.GetLSCard("ewok"));
        scn.LSExpectDecision("Choose target");
        scn.LSChooseCard(scn.GetDSCard("tempest"));
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose weapons segment action");
    }
}
