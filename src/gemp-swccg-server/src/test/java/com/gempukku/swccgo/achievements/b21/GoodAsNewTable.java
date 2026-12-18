package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

/**
 * Cards that hold a lost card and later return it to hand: "During your deploy phase, may use X Force to bring
 * 'patient' (starship) to hand, where X = deploy cost".
 * <ul>
 *   <li>Light: Bacta Tank (3_32): "A non-droid character you just lost may be placed here." Light's Rebel Guard (1_26,
 *   forfeit 1, deploy cost 2) is made lost by Dark's Luke? Luuuuke! (1_223; forfeit -1 reaches zero) and placed on
 *   the Bacta Tank.</li>
 *   <li>Near miss (Patch Her Up only): Dark's Return To Base (7_239) holding a TIE Fighter (1_304, deploy cost 1), put in place by the scenario.</li>
 *   <li>Near miss: Light's It's A Hit! (106_5, Lost Interrupt) takes an X-wing (1_146) from the Lost Pile into hand.</li>
 * </ul>
 */
final class GoodAsNewTable {
    private GoodAsNewTable() {
    }

    static VirtualTableScenario table() {
        return B21Table.open(
                new HashMap<>() {{
                    put("guard", "1_26");
                    put("bacta", "3_32");
                    put("xwing", "1_146");
                    put("hit", "106_5");
                }},
                new HashMap<>() {{
                    put("luuuuke", "1_223");
                    put("rtb", "7_239");
                    put("tie", "1_304");
                }});
    }

    /**
     * Dark's deploy phase: Luke? Luuuuke! on the Marketplace targets the Rebel Guard at the Chasm Walkway; its forfeit
     * reaches zero and it is lost; Light places it on its Bacta Tank.
     */
    static void rebelGuardGoesIntoTheBactaTank(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("guard"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("bacta"));
        scn.MoveCardsToDSHand(scn.GetDSCard("luuuuke"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("luuuuke"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.DSChooseCard(scn.GetLSCard("guard"));
        scn.PassResponses("Deploying");
        scn.PassResponses("FORFEIT_REDUCED_TO_ZERO");
        scn.PassResponses("ABOUT_TO_BE_LOST_FROM_TABLE");
        scn.PassResponses("ABOUT_TO_BE_LOST_FROM_TABLE");
        scn.PassResponses("LOST_FROM_TABLE");
        scn.LSExpectDecision("Just lost");
        scn.LSUseCardAction(scn.GetLSCard("bacta"));
        scn.PassAllResponses();
    }

    /** Light's next deploy phase: Light uses 2 Force (the Rebel Guard's deploy cost) to take it into hand. */
    static void lightTakesThePatientIntoHand(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(2);
        scn.LSUseCardAction(scn.GetLSCard("bacta"), "Take 'patient' into hand");
        scn.PassAllResponses();
    }

    /** The TIE Fighter is on Return To Base; in Dark's next deploy phase Dark uses 1 Force to take it into hand. */
    static void darkTakesTheTieIntoHand(VirtualTableScenario scn) {
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("rtb"));
        scn.StackCardsOn(scn.GetDSCard("rtb"), scn.GetDSCard("tie"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(1);
        scn.DSUseCardAction(scn.GetDSCard("rtb"), "Take starship into hand");
        scn.PassAllResponses();
    }

    /** Light's deploy phase: It's A Hit! (use 3 Force) takes the X-wing from the Lost Pile into hand. */
    static void itsAHitTakesTheXwing(VirtualTableScenario scn) {
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("xwing"));
        scn.MoveCardsToLSHand(scn.GetLSCard("hit"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(3);
        scn.LSPlayCard(scn.GetLSCard("hit"), "Take starfighter from Lost Pile into hand");
        scn.PassAllResponsesUntil("Choose card to take into hand");
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
    }
}
