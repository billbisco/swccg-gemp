package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * If The Trace Was Correct (11_80, Dark Epic Event): "... While Maul escorting Amidala, opponent's battle destiny draws
 * are -1 and during your turn you may use up to 3 Force in opponent's Force Pile. ..."
 * <p>
 * swccg-guild/work#1704: when Dark must use Light's Force (own Force Pile too small), the required "Use opponent's
 * Force" trigger asked again after every answer and each answer counted toward the 3, so a 1-Force cost took up to
 * 3 of Light's Force. Like Beggar (1_44), it now asks only while more of the opponent's Force is still needed.
 */
public class Card_11_080_Tests {
    private static final String CHOOSE = "Choose amount of opponent's Force to use";

    private VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("padme", "11_9");
                }},
                new HashMap<>() {{
                    put("trace", "11_80");
                    put("quickly", "11_71");
                    put("maul", "11_54");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** Maul escorts Padme with If The Trace Was Correct on table; two deploy-cost-1 fillers in Dark's hand; Dark's deploy phase. */
    private void ready(VirtualTableScenario scn, int darkForce, int lightForce) {
        var maul = scn.GetDSCard("maul");
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("quickly"));
        scn.AttachCardsTo(scn.GetDSCard("quickly"), scn.GetDSCard("trace"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), maul);
        scn.CaptureCardWith(maul, scn.GetLSCard("padme"));
        scn.MoveCardsToDSHand(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.SkipToDSTurn(Phase.DEPLOY);
        for (var card : List.copyOf(scn.GetDSForcePile()))
            scn.MoveCardsToTopOfDSUsedPile((PhysicalCardImpl) card);
        for (var card : List.copyOf(scn.GetLSForcePile()))
            scn.MoveCardsToTopOfLSUsedPile((PhysicalCardImpl) card);
        if (darkForce > 0)
            scn.DSActivateForceCheat(darkForce);
        scn.LSActivateForceCheat(lightForce);
        assertEquals(darkForce, scn.GetDSForcePileCount());
        assertEquals(lightForce, scn.GetLSForcePileCount());
    }

    /** Answers every further "Choose amount of opponent's Force to use" with 1 and passes responses; returns how many came. */
    private int extraAsksWhilePassing(VirtualTableScenario scn) {
        int asks = 0;
        for (int i = 0; i < 20; i++) {
            if (scn.DSDecisionAvailable(CHOOSE)) {
                asks++;
                scn.DSDecided(1);
                continue;
            }
            var decision = scn.GetCurrentDecision();
            if (decision == null || !decision.getText().toLowerCase().contains("optional response"))
                break;
            scn.PassResponses("optional");
        }
        return asks;
    }

    private float forceUsedViaTrace(VirtualTableScenario scn) {
        var data = scn.GetDSCard("trace").getWhileInPlayData();
        assertNotNull(data);
        return data.getFloatValue();
    }

    @Test
    public void EmptyForcePileDeployCostOneAsksOnceAndTakesOneOfLightsForce() {
        var scn = table();
        scn.StartGame();
        ready(scn, 0, 3);

        scn.DSDeployCard(scn.GetDSFiller(1));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.DSExpectDecision(CHOOSE);
        scn.DSDecided(1);

        assertEquals("the required trigger must not ask again once the cost is covered", 0, extraAsksWhilePassing(scn));
        assertTrue(scn.GetDSFiller(1).getZone().isInPlay());
        assertEquals(2, scn.GetLSForcePileCount());
        assertEquals(1f, forceUsedViaTrace(scn), scn.epsilon);
    }

    @Test
    public void TwoDeploysThisTurnEachTakeOneSoTheThreeLimitIsNotUsedUpByRepeatedAsks() {
        var scn = table();
        scn.StartGame();
        ready(scn, 0, 3);

        scn.DSDeployCard(scn.GetDSFiller(1));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.DSExpectDecision(CHOOSE);
        scn.DSDecided(1);
        assertEquals(0, extraAsksWhilePassing(scn));
        scn.LSPass(); // Light passes its own deploy-phase action

        scn.DSDeployCard(scn.GetDSFiller(2));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.DSExpectDecision(CHOOSE);
        scn.DSDecided(1);
        assertEquals(0, extraAsksWhilePassing(scn));

        assertTrue(scn.GetDSFiller(2).getZone().isInPlay());
        assertEquals(1, scn.GetLSForcePileCount());
        assertEquals(2f, forceUsedViaTrace(scn), scn.epsilon);
    }

    @Test
    public void WithOwnForceTheOptionalOfferIsNotRepeatedAfterItCoversTheCost() {
        var scn = table();
        scn.StartGame();
        ready(scn, 1, 3);

        scn.DSDeployCard(scn.GetDSFiller(1));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.LSPass(); // Light passes its response to "Use 1 Force" first
        scn.DSUseCardAction(scn.GetDSCard("trace"), "Use opponent's Force");
        scn.DSExpectDecision(CHOOSE);
        scn.DSDecided(1);
        // The whole cost is now reserved from Light's Force Pile, so the offer does not come back.
        if (scn.DSAnyDecisionsAvailable())
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("trace"), "Use opponent's Force"));
        scn.PassAllResponses();

        assertTrue(scn.GetDSFiller(1).getZone().isInPlay());
        assertEquals(2, scn.GetLSForcePileCount());
        assertEquals(1, scn.GetDSForcePileCount());
        assertEquals(1f, forceUsedViaTrace(scn), scn.epsilon);
    }
}
