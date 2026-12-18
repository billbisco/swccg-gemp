package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Characters placed out of play by their own player's cards, as in the row's card list.
 * <ul>
 *   <li>Noble Sacrifice (1_99, Light Lost Interrupt): "If opponent just deployed a character, sacrifice (out of play)
 *   from table one of your characters with the same power ... You may retrieve Force from Lost Pile equal to your
 *   sacrificed character's forfeit value." Dark deploys Stormtroopers (power 1); Light sacrifices Rebel Troopers
 *   (power 1) and does not retrieve.</li>
 *   <li>Stormtrooper Garrison (13_87, Dark): "End of your turn: Use 1 Force to maintain OR Lose 1 Force to place in Used
 *   Pile OR Place out of play." GEMP calls the last option "Sacrifice".</li>
 * </ul>
 */
final class SacrificeTable {
    static final String MAINTAIN = "Use 1 Force to maintain";
    static final String SACRIFICE = "Sacrifice";

    private SacrificeTable() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("noble1", "1_99");
                    put("noble2", "1_99");
                    put("noble3", "1_99");
                }},
                new HashMap<>() {{
                    put("garrison1", "13_87");
                    put("garrison2", "13_87");
                    put("garrison3", "13_87");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /**
     * Rebel Troopers 1-3 at Light's site, Noble Sacrifices in Light's hand. In Dark's first deploy phase Dark deploys
     * Stormtroopers 1 to {@code count} one at a time, and Light answers each with Noble Sacrifice on a Rebel Trooper.
     */
    static void lightNobleSacrifices(VirtualTableScenario scn, int count) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        scn.MoveCardsToLSHand(scn.GetLSCard("noble1"), scn.GetLSCard("noble2"), scn.GetLSCard("noble3"));
        for (int i = 1; i <= count; i++)
            scn.MoveCardsToDSHand(scn.GetDSFiller(i));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(5);
        for (int i = 1; i <= count; i++) {
            var stormtrooper = scn.GetDSFiller(i);
            var rebel = scn.GetLSFiller(i);
            scn.DSDeployCard(stormtrooper);
            scn.DSChooseCard(scn.GetDSStartingLocation());
            scn.PassResponses("Use 1 Force");
            scn.LSExpectDecision("just deployed");
            scn.LSPlayCard(scn.GetLSCard("noble" + i));
            scn.LSExpectDecision("Choose deployed character");
            scn.LSChooseCard(stormtrooper);
            scn.LSExpectDecision("Choose character to sacrifice");
            scn.LSChooseCard(rebel);
            scn.PassAllResponsesUntil("Do you want to retrieve 2 Force?");
            scn.LSChooseNo();
            scn.PassAllResponsesUntil("Choose Deploy action");
            assertEquals(Zone.OUT_OF_PLAY, rebel.getZone());
            scn.LSPass();
        }
    }

    /**
     * Three Stormtrooper Garrisons at Dark's site. At the end of Dark's first turn Dark picks a maintenance option for
     * each, in order.
     */
    static void darkGarrisonsAtEndOfTurn(VirtualTableScenario scn, String first, String second, String third) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("garrison1"), scn.GetDSCard("garrison2"),
                scn.GetDSCard("garrison3"));
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DRAW);
        scn.DSPass();
        scn.LSPass();
        scn.DSExpectDecision("End of turn - Required responses");
        scn.DSChooseAction("Satisfy maintenance cost");
        scn.DSExpectDecision("Choose maintenance option");
        scn.DSChoose(first);
        scn.PassAllResponses();
        scn.DSExpectDecision("End of turn - Required responses");
        scn.DSChooseAction("Satisfy maintenance cost");
        scn.DSExpectDecision("Choose maintenance option");
        scn.DSChoose(second);
        scn.PassAllResponses();
        // The last one needs no choice of card.
        scn.DSExpectDecision("Choose maintenance option");
        scn.DSChoose(third);
        scn.PassAllResponsesUntil("Choose Activate action");
    }
}
