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
 * Strike And Fade (strike-and-fade), Ships and places, 3 points, Light Side.
 * Catalog wording: "Your Hit And Run moves your starships away from a battle in which they hit an opponent's starship."
 * Light's A-wing (9_62) with an A-wing Cannon (9_86) battles a TIE Fighter (1_304) at Kashyyyk (2_64), hits it, and just
 * after the weapons segment Light plays Hit And Run (7_92): the A-wing moves away to Kessel (1_288).
 * Near miss: the cannon misses, then the same Hit And Run.
 * Hook: Hit And Run (7_92, 105_2) reports the card fact hit-and-run after its starships have moved away.
 */
public class Achievement_strike_and_fade_Tests {
    private static final String ID = "strike-and-fade";

    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("kashyyyk", "2_64", "awing", "9_62", "cannon", "9_86", "hitAndRun", "7_92"),
                Map.of("kessel", "1_288", "tie", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("awing"), scn.GetDSCard("tie"));
        scn.AttachCardsTo(scn.GetLSCard("awing"), scn.GetLSCard("cannon"));
        scn.MoveCardsToLSHand(scn.GetLSCard("hitAndRun"));
        return scn;
    }

    /**
     * Light battles at Kashyyyk and fires the A-wing Cannon at the TIE with a weapon destiny of {@code destiny}; just after
     * the weapons segment Light plays Hit And Run and the A-wing moves away to Kessel (2 parsecs, within hyperspeed 4).
     */
    private static void fireThenHitAndRun(VirtualTableScenario scn, int destiny) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.LSInitiateBattle(scn.GetLSCard("kashyyyk"));
        scn.PassBattleStartResponses();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("cannon"));
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassWeaponFireWithDestinyDraw();
        scn.DSExpectDecision("Choose weapons segment action");
        scn.DSPass();
        scn.LSExpectDecision("Choose weapons segment action");
        scn.LSPass();
        scn.LSExpectDecision("Just after battle weapons segment");
        scn.LSPlayCard(scn.GetLSCard("hitAndRun"));
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("kessel"), scn.GetLSCard("awing").getAtLocation());
    }

    @Test
    public void HittingTheTieThenRunningEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 6 + the A-wing's maneuver is more than twice the TIE's defense value: hit (and lost).
        fireThenHitAndRun(scn, 6);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("tie").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void MissingTheTieThenRunningEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 0: missed.
        fireThenHitAndRun(scn, 0);

        assertEquals(Zone.AT_LOCATION, scn.GetDSCard("tie").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void StrikeAndFadeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Strike And Fade", row.name());
        assertEquals("Your Hit And Run moves your starships away from a battle in which they hit an opponent's starship.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }
}
