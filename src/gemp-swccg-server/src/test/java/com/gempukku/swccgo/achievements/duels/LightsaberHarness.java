package com.gempukku.swccgo.achievements.duels;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

/**
 * Lightsaber combat on the back of Let Them Make The First Move / At Last We Will Have Revenge (13_73)
 * or We'll Handle This / Duel Of The Fates (13_46).
 * Characters stand at Naboo: Theed Palace Hallway, an interior Naboo battleground, so the objective stays on this side.
 * Totals are destiny only: each player draws 2, and ability is not added. The last card stacked is drawn first.
 */
final class LightsaberHarness {
    private LightsaberHarness() {
    }

    static VirtualTableScenario openTable() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "13_33");
                    put("yoda", "13_48");
                    put("demise", "13_12");
                    put("tarfful", "216_42");
                    put("hallway", "14_51");
                }},
                new HashMap<>() {{
                    put("maul", "11_54");
                    put("vader", "1_168");
                }},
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

    /** Dark's back is up, present characters are at the hallway, and it is Dark's move phase. */
    static PhysicalCardImpl darkReady(VirtualTableScenario scn, PhysicalCardImpl... present) {
        var hall = scn.GetLSCard("hallway");
        scn.MoveLocationToTable(hall);
        scn.MoveCardsToLocation(hall, present);
        var objective = flip(scn, scn.DS, "13_73");
        scn.gameState().addCardToZone(objective, Zone.HAND, scn.DS, true, false, false);
        scn.MoveCardsToDSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), objective, true);
        scn.SkipToDSTurn(Phase.MOVE);
        return objective;
    }

    /** Light's back is up, present characters are at the hallway, and it is Light's move phase. */
    static PhysicalCardImpl lightReady(VirtualTableScenario scn, PhysicalCardImpl... present) {
        var hall = scn.GetLSCard("hallway");
        scn.MoveLocationToTable(hall);
        scn.MoveCardsToLocation(hall, present);
        var objective = flip(scn, scn.LS, "13_46");
        scn.gameState().addCardToZone(objective, Zone.HAND, scn.LS, true, false, false);
        scn.MoveCardsToLSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), objective, true);
        scn.SkipToLSTurn(Phase.MOVE);
        return objective;
    }

    /** {@code darkFirst} and {@code lightFirst} are the first destiny each side draws. */
    static void stack(VirtualTableScenario scn, int darkFirst, int darkSecond, int lightFirst, int lightSecond) {
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(darkSecond), scn.GetDSDestiny(darkFirst));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(lightSecond), scn.GetLSDestiny(lightFirst));
    }

    static void darkStarts(VirtualTableScenario scn, PhysicalCardImpl objective, PhysicalCardImpl darkJedi, PhysicalCardImpl jedi) {
        scn.DSUseCardAction(objective, "Initiate lightsaber combat");
        scn.DSExpectDecision("Choose Dark Jedi");
        scn.DSChooseCard(darkJedi);
        scn.DSExpectDecision("Choose Jedi");
        scn.DSChooseCard(jedi);
    }

    static void lightStarts(VirtualTableScenario scn, PhysicalCardImpl objective, PhysicalCardImpl jedi, PhysicalCardImpl darkJedi) {
        scn.LSUseCardAction(objective, "Initiate lightsaber combat");
        scn.LSExpectDecision("Choose Jedi");
        scn.LSChooseCard(jedi);
        scn.LSExpectDecision("Choose Dark Jedi");
        scn.LSChooseCard(darkJedi);
    }

    /**
     * Dark draws two destinies, then Light draws two. Stops on the result window, before anyone passes it,
     * so Darth Maul's Demise can still be played. That window is labeled with the result sentence when a
     * card action is legal, and with the result type name when none is, so the label is not asserted here.
     */
    static void passDrawsToResult(VirtualTableScenario scn) {
        scn.PassResponses("LIGHTSABER_COMBAT_INITIATED");
        scn.PassResponses("LIGHTSABER_COMBAT_ADD_MODIFY_LIGHTSABER_COMBAT_DESTINIES_STEP");
        passOneDestiny(scn);
        passOneDestiny(scn);
        scn.PassResponses("DRAWING_DESTINY_COMPLETE");
        passOneDestiny(scn);
        passOneDestiny(scn);
        scn.PassResponses("DRAWING_DESTINY_COMPLETE");
    }

    private static void passOneDestiny(VirtualTableScenario scn) {
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("DESTINY_DRAWN");
        scn.PassResponses("COMPLETE_DESTINY_DRAW");
    }

    /** Maul duels the Jedi during Dark's control phase. Stops once the loser has been lost. */
    static void maulDuels(VirtualTableScenario scn, PhysicalCardImpl jedi) {
        scn.DSUseCardAction(scn.GetDSCard("maul"), "Duel a Jedi");
        scn.DSExpectDecision("Choose Jedi");
        scn.DSChooseCard(jedi);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayForceLossFromForcePile();
        scn.PassAllResponsesUntil("Choose Control action or Pass");
    }

    private static PhysicalCardImpl flip(VirtualTableScenario scn, String player, String blueprintId) {
        return (PhysicalCardImpl) scn.gameState().createPhysicalCard(player, VirtualTableScenario._cardLibrary, blueprintId);
    }
}
