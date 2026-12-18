package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Spies going Undercover and losing their cover, through the cards' own actions.
 * <ul>
 *   <li>Undercover (Dark 2_129, Light 2_040): "Deploy on your spy at a site and cross spy to opponent's side. During your
 *   deploy phase, may voluntarily 'break cover' (lose Effect) if at a site." Dark's spy is Garindan (1_177), Light's is
 *   Leia Organa (1_017, ability 3).</li>
 *   <li>Lt. Pol Treidum (2_095, Dark): "Once during each of your control phases, if at same site as an Undercover spy,
 *   may draw destiny. Spy's 'cover is broken' if destiny = spy's ability."</li>
 *   <li>Hutt Smooch (6_155, Dark): "Capture one opponents undercover spy ('cover is broken')."</li>
 *   <li>Yarkora (6_046, Light): "If at same site as an Undercover spy during your control phase, may draw destiny. Each of
 *   your Yarkoras on table may cumulatively subtract one from that destiny. Spy's 'cover is broken' if destiny = spy's
 *   ability." Garindan's ability is 1.</li>
 * </ul>
 */
final class SpyHarness {
    private SpyHarness() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_017");
                    put("undercover", "2_040");
                    put("yarkora", "6_046");
                }},
                new HashMap<>() {{
                    put("garindan", "1_177");
                    put("undercover", "2_129");
                    put("treidum", "2_095");
                    put("smooch", "6_155");
                    put("stormtrooper", "1_194");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Dark deploys its Undercover on Garindan at its Marketplace in its first deploy phase. */
    static void darkPutsGarindanUndercover(VirtualTableScenario scn) {
        var garindan = scn.GetDSCard("garindan");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), garindan);
        scn.MoveCardsToDSHand(scn.GetDSCard("undercover"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);

        scn.DSDeployCard(scn.GetDSCard("undercover"));
        scn.DSChooseCard(garindan);
        scn.PassAllResponses();
        assertTrue(garindan.isUndercover());
    }

    /** Next Dark deploy phase: Garindan voluntarily breaks cover. */
    static void garindanBreaksCover(VirtualTableScenario scn) {
        var garindan = scn.GetDSCard("garindan");
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSUseCardAction(garindan, "Break cover");
        scn.PassAllResponses();
        assertFalse(garindan.isUndercover());
    }

    /** Light deploys its Undercover on Leia at Dark's Marketplace (with {@code darkCard} there) in its first deploy phase. */
    static void lightPutsLeiaUndercover(VirtualTableScenario scn, String darkCard) {
        var leia = scn.GetLSCard("leia");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), leia, scn.GetDSCard(darkCard));
        scn.MoveCardsToLSHand(scn.GetLSCard("undercover"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);

        scn.LSDeployCard(scn.GetLSCard("undercover"));
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertTrue(leia.isUndercover());
    }

    /** Next Light deploy phase: Leia voluntarily breaks cover. */
    static void leiaBreaksCover(VirtualTableScenario scn) {
        var leia = scn.GetLSCard("leia");
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(leia, "Break cover");
        scn.PassAllResponses();
        assertFalse(leia.isUndercover());
    }

    /** Next Dark control phase: Pol Treidum draws {@code destiny} against undercover Leia (ability 3). */
    static void treidumTestsLeia(VirtualTableScenario scn, int destiny) {
        var leia = scn.GetLSCard("leia");
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(3, scn.GetAbility(leia));
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("treidum"), "Break a spy's cover");
        scn.DSChooseCard(leia);
        scn.PassAllResponses();
    }

    /** Next Light control phase: a Yarkora at Garindan's site draws {@code destiny} against undercover Garindan (ability 1). */
    static void yarkoraTestsGarindan(VirtualTableScenario scn, int destiny) {
        var garindan = scn.GetDSCard("garindan");
        var yarkora = scn.GetLSCard("yarkora");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), yarkora);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(1, scn.GetAbility(garindan));
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(yarkora, "Break a spy's cover");
        scn.LSChooseCard(garindan);
        // Yarkora's own "subtract 1" is optional: Light declines it.
        scn.PassAllResponses();
    }

    /** Next Dark deploy phase: Hutt Smooch captures undercover Leia, seized by the Stormtrooper there. */
    static void huttSmoochCapturesLeia(VirtualTableScenario scn) {
        var leia = scn.GetLSCard("leia");
        scn.MoveCardsToDSHand(scn.GetDSCard("smooch"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("smooch"));
        scn.DSChooseCard(leia);
        scn.PassAllResponses();
        scn.DSChooseOption("Seize");
        scn.PassAllResponses();
        assertTrue(leia.isCaptive());
        assertFalse(leia.isUndercover());
    }
}
