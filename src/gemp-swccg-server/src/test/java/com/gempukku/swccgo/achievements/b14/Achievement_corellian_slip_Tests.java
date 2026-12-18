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
 * Corellian Slip (corellian-slip), Ships and places, 3 points, Light Side.
 * Catalog wording: "An opponent's Tallon Roll fails."
 * Dark plays Tallon Roll (1_270) with its TIE Fighter (1_304) against Light's X-wing (1_146) at Kashyyyk (2_64).
 * Earned: Light's total is higher, so the TIE is lost; or Light cancels the Tallon Roll with It's A Hit! (106_5).
 * Near miss: the Tallon Roll succeeds and the X-wing is lost.
 * Hooks: tallon-roll-failed in the Tallon Roll cards, tallon-roll-canceled in CancelCardBeingPlayedEffect.
 */
public class Achievement_corellian_slip_Tests {
    private static final String ID = "corellian-slip";

    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("kashyyyk", "2_64", "xwing", "1_146", "hit", "106_5"),
                Map.of("tallon", "1_270", "tie", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(scn.GetDSCard("tallon"));
        return scn;
    }

    /** In Dark's control phase Dark plays Tallon Roll on its TIE Fighter and Light's X-wing. */
    private static void startTallonRoll(VirtualTableScenario scn) {
        scn.DSPlayCard(scn.GetDSCard("tallon"));
        scn.DSChooseCard(scn.GetDSCard("tie"));
        scn.DSChooseCard(scn.GetLSCard("xwing"));
    }

    /** The Tallon Roll resolves: Dark draws {@code darkDestiny}, Light draws {@code lightDestiny}. */
    private static void tallonRoll(VirtualTableScenario scn, int darkDestiny, int lightDestiny) {
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(darkDestiny);
        scn.PrepareLSDestiny(lightDestiny);
        startTallonRoll(scn);
        scn.PassAllResponses();
        scn.PassDestinyDrawResponses();
        scn.PassDestinyDrawResponses();
        scn.PassAllResponses();
    }

    @Test
    public void ATallonRollThatLosesTheTieEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Dark: destiny 0 + TIE power 1 + maneuver 3 = 4. Light: destiny 6 + X-wing power 3 = 9. The TIE is lost.
        tallonRoll(scn, 0, 6);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("tie").getZone());
        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("xwing").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ItsAHitCancelingTheTallonRollEarnsItForLightOnly() {
        var scn = ready();
        scn.MoveCardsToLSHand(scn.GetLSCard("hit"));
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToDSTurn(Phase.CONTROL);
        startTallonRoll(scn);
        // It's A Hit! (LOST): cancel Tallon Roll.
        scn.LSExpectDecision("Optional responses");
        scn.LSPlayCard(scn.GetLSCard("hit"));
        scn.PassAllResponses();

        assertEquals(Zone.AT_LOCATION, scn.GetDSCard("tie").getZone());
        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("xwing").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ASuccessfulTallonRollEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Dark: destiny 6 + 1 + 3 = 10. Light: destiny 0 + 3 = 3. The X-wing is lost.
        tallonRoll(scn, 6, 0);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("xwing").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void CorellianSlipCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Corellian Slip", row.name());
        assertEquals("An opponent's Tallon Roll fails.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }
}
