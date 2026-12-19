package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Forward Scouts (forward-scouts), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You deploy a card as a 'react' to the system or sector of your TIE Vanguard."
 * Light's X-wing (1_146) battles at Kessel (1_288), where Dark has Black 11 (9_153) and the TIE Vanguard (2_154). TIE
 * Vanguard's text lets Dark deploy a Black Squadron TIE (106_10) there as a 'react'.
 * Near miss: the TIE Vanguard is at Kashyyyk (2_146); Slave I (5_177) reacts to Kessel with Boba Fett (5_91) by its own text.
 */
public class Achievement_forward_scouts_Tests {
    private static final String ID = "forward-scouts";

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
    public void ReactingToTheTieVanguardsSystemEarnsItForDarkOnly() {
        var scn = ready();
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard("vanguard"));
        scn.MoveCardsToDSHand(scn.GetDSCard("tie"));
        var awards = AchievementRecorder.attach(scn);

        lightBattles(scn);
        // TIE Vanguard: the Black Squadron TIE in hand is the only card it can deploy there as a 'react'.
        scn.DSDecided(scn.GetCardActionId(scn.DS, "Deploy a card as a 'react'"));
        scn.PassAllResponses();

        assertEquals(scn.GetDSCard("kessel"), scn.GetDSCard("tie").getAtLocation());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AReactToAnotherSystemEarnsNothing() {
        var scn = ready();
        scn.MoveCardsToLocation(scn.GetDSCard("kashyyyk"), scn.GetDSCard("vanguard"));
        scn.MoveCardsToDSHand(scn.GetDSCard("slave"), scn.GetDSCard("boba"));
        var awards = AchievementRecorder.attach(scn);

        lightBattles(scn);
        slaveIReacts(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ForwardScoutsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Forward Scouts", row.name());
        assertEquals("You deploy a card as a 'react' to the system or sector of your TIE Vanguard.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }
}
