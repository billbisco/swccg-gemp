package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Two Halves (two-halves), Plays, 3 points, Generic.
 * Catalog wording: "You play or deploy 3 or more different combo cards in one game."
 * Light deploys three combo Effects on table: Crack Shot & Quick Draw (15_30), Close Air Support & Commando Training
 * (15_28) and Traffic Control & Crash Site Memorial (15_56). Dark deploys Quick Reflexes & All Wrapped Up (15_200), Blast
 * Door Controls & Reactor Terminal (15_175) and Well Guarded & Security Precautions (15_215).
 * Near miss: Light's third Effect is Aim High (15_22), not a combo card.
 */
public class Achievement_two_halves_Tests {
    private static final String ID = "two-halves";

    private static VirtualTableScenario ready() {
        var scn = B29Harness.scenario(
                Map.of("crackShot", "15_30", "closeAir", "15_28", "traffic", "15_56", "aimHigh", "15_22"),
                Map.of("quickReflexes", "15_200", "blastDoor", "15_175", "wellGuarded", "15_215"));
        scn.StartGame();
        return scn;
    }

    /** Light deploys each Effect on table in its deploy phase. */
    private static void lightDeploys(VirtualTableScenario scn, String... keys) {
        for (String key : keys)
            scn.MoveCardsToLSHand(scn.GetLSCard(key));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(3);
        for (String key : keys) {
            scn.LSDeployCard(scn.GetLSCard(key));
            scn.PassAllResponses();
            assertEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard(key).getZone());
            // Dark passes its deploy action and Light takes the next one.
            scn.DSPass();
        }
    }

    @Test
    public void ThreeLightComboEffectsEarnItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        lightDeploys(scn, "crackShot", "closeAir", "traffic");

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThreeDarkComboEffectsEarnItForDarkOnly() {
        var scn = ready();
        for (String key : new String[]{"quickReflexes", "blastDoor", "wellGuarded"})
            scn.MoveCardsToDSHand(scn.GetDSCard(key));
        var awards = AchievementRecorder.attach(scn);

        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        for (String key : new String[]{"quickReflexes", "blastDoor", "wellGuarded"}) {
            scn.DSDeployCard(scn.GetDSCard(key));
            scn.PassAllResponses();
            assertEquals(Zone.SIDE_OF_TABLE, scn.GetDSCard(key).getZone());
            // Light passes its deploy action and Dark takes the next one.
            scn.LSPass();
        }

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoComboEffectsAndAimHighEarnNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        lightDeploys(scn, "crackShot", "closeAir", "aimHigh");

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TwoHalvesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Two Halves", row.name());
        assertEquals("You play or deploy 3 or more different combo cards in one game.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }
}
