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
 * Too Close To The System (too-close-to-the-system), Ships and places, 3 points, Generic.
 * Catalog wording: "You prevent 1 or more of an opponent's starships from battling."
 * Light: Dark deploys a TIE Fighter (1_304) to Kashyyyk (2_64) and Light plays Rebel Barrier (1_105) on it.
 * Dark: Light deploys an X-wing (1_146) to Kashyyyk and Dark plays Imperial Barrier (1_249) on it.
 * Near miss: Rebel Barrier on just-deployed General Tagge (1_178), a character, not a starship.
 * Detected through the card fact taken-out-of-battle, reported by MayNotMoveOrBattleUntilEndOfTurnEffect (hook added in
 * this batch) and the two other may-not-battle effects.
 */
public class Achievement_too_close_to_the_system_Tests {
    private static final String ID = "too-close-to-the-system";

    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("kashyyyk", "2_64", "xwing", "1_146", "rebelBarrier", "1_105", "rebel", "1_28"),
                Map.of("kessel", "1_288", "tie", "1_304", "imperialBarrier", "1_249", "tagge", "1_178"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        return scn;
    }

    @Test
    public void RebelBarrierOnAJustDeployedTieEarnsItForLightOnly() {
        var scn = ready();
        scn.MoveCardsToDSHand(scn.GetDSCard("tie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("rebelBarrier"));
        scn.LSActivateForceCheat(1);
        var awards = AchievementRecorder.attach(scn);

        // Dark deploys the TIE Fighter (1) to Kashyyyk; Light answers with Rebel Barrier (1 Force).
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(1);
        scn.DSDeployCard(scn.GetDSCard("tie"));
        scn.DSChooseCard(scn.GetLSCard("kashyyyk"));
        scn.PassForceUseResponses();
        scn.LSExpectDecision("just deployed");
        scn.LSPlayCard(scn.GetLSCard("rebelBarrier"));
        scn.PassAllResponses();

        assertEquals(scn.GetLSCard("kashyyyk"), scn.GetDSCard("tie").getAtLocation());
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetLSCard("rebelBarrier").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ImperialBarrierOnAJustDeployedXwingEarnsItForDarkOnly() {
        var scn = ready();
        scn.MoveCardsToLSHand(scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(scn.GetDSCard("imperialBarrier"));
        scn.DSActivateForceCheat(1);
        var awards = AchievementRecorder.attach(scn);

        // Light deploys the X-wing (2) to Kashyyyk; Dark answers with Imperial Barrier (1 Force).
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(2);
        scn.LSDeployCard(scn.GetLSCard("xwing"));
        scn.LSChooseCard(scn.GetLSCard("kashyyyk"));
        scn.PassForceUseResponses();
        scn.DSExpectDecision("just deployed");
        scn.DSPlayCard(scn.GetDSCard("imperialBarrier"));
        scn.PassAllResponses();

        assertEquals(scn.GetLSCard("kashyyyk"), scn.GetLSCard("xwing").getAtLocation());
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetDSCard("imperialBarrier").getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void RebelBarrierOnAJustDeployedCharacterEarnsNothing() {
        var scn = ready();
        scn.MoveCardsToDSHand(scn.GetDSCard("tagge"));
        scn.MoveCardsToLSHand(scn.GetLSCard("rebelBarrier"));
        scn.LSActivateForceCheat(1);
        var awards = AchievementRecorder.attach(scn);

        // Dark deploys General Tagge (3) to Tatooine: Marketplace; Light answers with Rebel Barrier on it.
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(3);
        scn.DSDeployCard(scn.GetDSCard("tagge"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassForceUseResponses();
        scn.LSExpectDecision("just deployed");
        scn.LSPlayCard(scn.GetLSCard("rebelBarrier"));
        scn.PassAllResponses();

        assertEquals(scn.GetDSStartingLocation(), scn.GetDSCard("tagge").getAtLocation());
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetLSCard("rebelBarrier").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TooCloseToTheSystemCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Too Close To The System", row.name());
        assertEquals("You prevent 1 or more of an opponent's starships from battling.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }
}
