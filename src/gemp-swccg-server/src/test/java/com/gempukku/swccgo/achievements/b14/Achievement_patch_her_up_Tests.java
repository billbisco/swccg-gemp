package com.gempukku.swccgo.achievements.b14;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Patch Her Up (patch-her-up), Ships and places, 3 points, Generic.
 * Catalog wording: "You bring a starship back to hand from Docking And Repair Facilities or Return To Base."
 * Light: an X-wing (1_146) stacked on Docking And Repair Facilities (7_58) is taken into hand in Light's deploy phase.
 * Dark: a TIE Fighter (1_304) stacked on Return To Base (7_239) is taken into hand in Dark's deploy phase.
 * Near miss: Light takes an X-wing from its Lost Pile into hand with It's A Hit! (106_5) instead.
 */
public class Achievement_patch_her_up_Tests {
    private static final String ID = "patch-her-up";

    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("darf", "7_58", "xwing", "1_146", "lostXwing", "1_146", "hit", "106_5"),
                Map.of("rtb", "7_239", "tie", "1_304"));
        scn.StartGame();
        return scn;
    }

    @Test
    public void TakingTheXwingFromDockingAndRepairFacilitiesEarnsItForLightOnly() {
        var scn = ready();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("darf"));
        scn.StackCardsOn(scn.GetLSCard("darf"), scn.GetLSCard("xwing"));
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.DEPLOY);
        // X = the X-wing's deploy cost, 2.
        scn.LSActivateForceCheat(2);
        scn.LSUseCardAction(scn.GetLSCard("darf"), "Take starship into hand");
        scn.PassAllResponses();

        assertEquals(Zone.HAND, scn.GetLSCard("xwing").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TakingTheTieFromReturnToBaseEarnsItForDarkOnly() {
        var scn = ready();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("rtb"));
        scn.StackCardsOn(scn.GetDSCard("rtb"), scn.GetDSCard("tie"));
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToDSTurn(Phase.DEPLOY);
        // X = the TIE Fighter's deploy cost, 1.
        scn.DSActivateForceCheat(1);
        scn.DSUseCardAction(scn.GetDSCard("rtb"), "Take starship into hand");
        scn.PassAllResponses();

        assertEquals(Zone.HAND, scn.GetDSCard("tie").getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TakingAStarfighterFromTheLostPileWithItsAHitEarnsNothing() {
        var scn = ready();
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lostXwing"));
        scn.MoveCardsToLSHand(scn.GetLSCard("hit"));
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.DEPLOY);
        // It's A Hit! (LOST): use 3 Force to take a non-unique starfighter from the Lost Pile into hand.
        scn.LSActivateForceCheat(3);
        scn.LSPlayCard(scn.GetLSCard("hit"), "Take starfighter from Lost Pile into hand");
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose card to take into hand");
        scn.LSChooseCard(scn.GetLSCard("lostXwing"));
        scn.PassAllResponses();

        assertEquals(Zone.HAND, scn.GetLSCard("lostXwing").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void PatchHerUpCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Patch Her Up", row.name());
        assertEquals("You bring a starship back to hand from Docking And Repair Facilities or Return To Base.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }
}
