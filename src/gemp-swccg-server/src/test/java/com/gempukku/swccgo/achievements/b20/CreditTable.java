package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Using Force from the opponent's Force Pile.
 * <ul>
 *   <li>Beggar (1_44, Light Effect): "Use 3 Force to deploy on any exterior Tatooine site ... You may use any amount of
 *   Force in the opponent's Force Pile during your turns." It is on Dark's starting site, Tatooine: Marketplace
 *   (12_176, exterior).</li>
 *   <li>If The Trace Was Correct (11_80, Dark Epic Event), on I Will Find Them Quickly, Master (11_71): "While Maul
 *   escorting Amidala ... during your turn you may use up to 3 Force in opponent's Force Pile." Darth Maul (11_54)
 *   escorts Padme Naberrie (11_9, an Amidala persona) at Dark's starting site.</li>
 * </ul>
 * The player deploys a Rebel Trooper (1_28) or a Stormtrooper (Dark's filler), deploy cost 1 each, to its starting site.
 * With an empty Force Pile Beggar makes Light use Dark's Force; with Force of its own a player may take or pass the offer.
 * (Dark always takes the offer here: If The Trace Was Correct's forced use, with an empty Force Pile, asks again after
 * each answer in GEMP.)
 */
final class CreditTable {
    private CreditTable() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("beggar", "1_44");
                    put("trooper", "1_28");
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

    /** Beggar on Tatooine: Marketplace, the Rebel Trooper in Light's hand; Light's deploy phase with Dark holding 3 Force. */
    static void beggarReady(VirtualTableScenario scn) {
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("beggar"));
        scn.MoveCardsToLSHand(scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        // Light's own Force Pile is set aside in its Used Pile; Dark's Force Pile holds 3.
        for (var card : List.copyOf(scn.GetLSForcePile()))
            scn.MoveCardsToTopOfLSUsedPile((PhysicalCardImpl) card);
        for (var card : List.copyOf(scn.GetDSForcePile()))
            scn.MoveCardsToTopOfDSUsedPile((PhysicalCardImpl) card);
        scn.DSActivateForceCheat(3);
        assertEquals(0, scn.GetLSForcePileCount());
        assertEquals(3, scn.GetDSForcePileCount());
    }

    /** Maul escorts Padme with If The Trace Was Correct on table, a Stormtrooper in Dark's hand; Dark's deploy phase with Light holding 3 Force. */
    static void traceReady(VirtualTableScenario scn) {
        var maul = scn.GetDSCard("maul");
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("quickly"));
        scn.AttachCardsTo(scn.GetDSCard("quickly"), scn.GetDSCard("trace"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), maul);
        scn.CaptureCardWith(maul, scn.GetLSCard("padme"));
        scn.MoveCardsToDSHand(scn.GetDSFiller(1));
        scn.SkipToDSTurn(Phase.DEPLOY);
        // Dark's Force Pile holds 1, Light's 3.
        for (var card : List.copyOf(scn.GetDSForcePile()))
            scn.MoveCardsToTopOfDSUsedPile((PhysicalCardImpl) card);
        for (var card : List.copyOf(scn.GetLSForcePile()))
            scn.MoveCardsToTopOfLSUsedPile((PhysicalCardImpl) card);
        scn.DSActivateForceCheat(1);
        scn.LSActivateForceCheat(3);
        assertEquals(1, scn.GetDSForcePileCount());
        assertEquals(3, scn.GetLSForcePileCount());
    }

    /** Light, with no Force of its own, deploys the Rebel Trooper and must use 1 of Dark's Force. */
    static void lightDeploysWithDarksForce(VirtualTableScenario scn) {
        assertEquals(0, scn.GetLSForcePileCount());
        scn.LSDeployCard(scn.GetLSCard("trooper"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.LSExpectDecision("Choose amount of opponent's Force to use");
        scn.LSDecided(1);
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("trooper").getZone().isInPlay());
        assertEquals(2, scn.GetDSForcePileCount());
    }

    /** Light activates 1 Force and deploys the Rebel Trooper with it, passing Beggar's offer. */
    static void lightDeploysWithItsOwnForce(VirtualTableScenario scn) {
        scn.LSActivateForceCheat(1);
        scn.LSDeployCard(scn.GetLSCard("trooper"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("trooper").getZone().isInPlay());
        assertEquals(3, scn.GetDSForcePileCount());
        assertEquals(0, scn.GetLSForcePileCount());
    }

    /**
     * Dark, holding 1 Force of its own, deploys the Stormtrooper and chooses If The Trace Was Correct's offer to use 1 of
     * Light's Force instead (the offer comes again after it is taken; Dark passes it). Dark's own Force is not touched.
     */
    static void darkDeploysWithLightsForce(VirtualTableScenario scn) {
        assertEquals(1, scn.GetDSForcePileCount());
        scn.DSDeployCard(scn.GetDSFiller(1));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.LSPass(); // Light passes its response to "Use 1 Force" first
        scn.DSUseCardAction(scn.GetDSCard("trace"), "Use opponent's Force");
        scn.DSExpectDecision("Choose amount of opponent's Force to use");
        scn.DSDecided(1);
        scn.PassAllResponses();
        assertTrue(scn.GetDSFiller(1).getZone().isInPlay());
        assertEquals(2, scn.GetLSForcePileCount());
        assertEquals(1, scn.GetDSForcePileCount());
    }
}
