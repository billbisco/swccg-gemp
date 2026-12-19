package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Restricted Jamming Technology (restricted-jamming-technology), Ships and places, 1 point, Dark Side.
 * Catalog wording: "Your Slave I deploys with its pilot as a 'react'."
 * Light's X-wing (1_146) battles Dark's Black 11 (9_153) at Kessel (1_288); Slave I (5_177) deploys there as a 'react'
 * with Boba Fett (5_91) as its pilot. Near miss: Slave I deploys with Boba Fett in Dark's own deploy phase.
 */
public class Achievement_restricted_jamming_technology_Tests {
    private static final String ID = "restricted-jamming-technology";

    /** Light's X-wing (1_146) battles Dark's Black 11 (9_153) at Kessel (1_288); Dark holds Slave I (5_177) and Boba Fett (5_91). */
    private static VirtualTableScenario ready() {
        var scn = B29Harness.scenario(Map.of("xwing", "1_146"),
                Map.of("kessel", "1_288", "kashyyyk", "2_146", "black11", "9_153", "slave", "5_177", "boba", "5_91",
                        "vanguard", "2_154", "tie", "106_10"));
        scn.StartGame();
        var kessel = scn.GetDSCard("kessel");
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(scn.GetDSCard("kashyyyk"));
        scn.MoveCardsToLocation(kessel, scn.GetDSCard("black11"), scn.GetLSCard("xwing"));
        return scn;
    }

    /** Light initiates the battle at Kessel; Dark is asked for responses to it. */
    private static void lightBattles(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.DSActivateForceCheat(12);
        scn.LSInitiateBattle(scn.GetDSCard("kessel"));
    }

    /** Slave I deploys as a 'react' to Kessel with Boba Fett as its pilot (Slave I 5 + Boba 4 = 9 Force). */
    private static void slaveIReacts(VirtualTableScenario scn) {
        scn.DSUseCardAction(scn.GetDSCard("slave"), "react");
        scn.DSChooseCard(scn.GetDSCard("boba"));
        scn.DSChooseCard(scn.GetDSCard("kessel"));
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("kessel"), scn.GetDSCard("slave").getAtLocation());
        assertEquals(scn.GetDSCard("slave"), scn.GetDSCard("boba").getAttachedTo());
    }

    @Test
    public void SlaveIReactingWithBobaFettEarnsItForDarkOnly() {
        var scn = ready();
        scn.MoveCardsToDSHand(scn.GetDSCard("slave"), scn.GetDSCard("boba"));
        var awards = AchievementRecorder.attach(scn);

        lightBattles(scn);
        slaveIReacts(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void SlaveIDeployedInTheDeployPhaseEarnsNothing() {
        var scn = ready();
        scn.MoveCardsToDSHand(scn.GetDSCard("slave"), scn.GetDSCard("boba"));
        var awards = AchievementRecorder.attach(scn);

        // Slave I and Boba Fett deploy together to Kessel in Dark's deploy phase: 9 Force.
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(9);
        scn.DSDeployCard(scn.GetDSCard("slave"));
        scn.DSChooseCard(scn.GetDSCard("boba"));
        scn.DSChooseCard(scn.GetDSCard("kessel"));
        scn.PassAllResponses();

        assertEquals(scn.GetDSCard("kessel"), scn.GetDSCard("slave").getAtLocation());
        assertEquals(scn.GetDSCard("slave"), scn.GetDSCard("boba").getAttachedTo());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void RestrictedJammingTechnologyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Restricted Jamming Technology", row.name());
        assertEquals("Your Slave I deploys with its pilot as a 'react'.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }
}
