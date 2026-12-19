package com.gempukku.swccgo.achievements.b26;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Blue Five (blue-five), Ships and places, 3 points, Light Side.
 * Catalog wording: "Your B-wing piloted by Ten Numb hits a starship with its weapon."
 * <p>
 * Ten Numb (9_29): "Adds 2 to total weapon destiny of any B-wing he pilots." Blue Squadron 5 (9_63, a B-wing with no
 * permanent pilot): "Each of its weapon destiny draws is +2." It carries Proton Torpedoes (1_158: "Draw destiny.
 * Target hit if destiny &gt; defense value") and fires at Dark's TIE Fighter (1_304, maneuver 3) at Kashyyyk (2_64).
 * With Ten Numb a weapon destiny of 0 hits (0 + 2 + 2 = 4); with a Rebel Pilot (1_27) it misses (0 + 2 = 2) and a
 * destiny of 2 hits (2 + 2 = 4).
 */
public class Achievement_blue_five_Tests {
    private static final String ID = "blue-five";

    private static VirtualTableScenario table() {
        return B26Table.open(
                Map.of("kashyyyk", "2_64", "bs5", "9_63", "torpedoes", "1_158", "ten", "9_29", "pilot", "1_27"),
                Map.of("tie", "1_304"));
    }

    @Test
    public void BlueFiveCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Blue Five", row.name());
        assertEquals("Your B-wing piloted by Ten Numb hits a starship with its weapon.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    /**
     * Blue Squadron 5 (with the Proton Torpedoes and {@code pilotKey} aboard) and the TIE Fighter at Kashyyyk; Light
     * initiates a battle there and fires the torpedoes at the TIE with weapon destiny {@code destiny}.
     */
    private static void fire(VirtualTableScenario scn, String pilotKey, int destiny) {
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var bs5 = scn.GetLSCard("bs5");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, bs5, scn.GetDSCard("tie"));
        scn.BoardAsPilot(bs5, scn.GetLSCard(pilotKey));
        scn.AttachCardsTo(bs5, scn.GetLSCard("torpedoes"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSInitiateBattle(kashyyyk);
        scn.PassBattleStartResponses();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("torpedoes"));
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
    }

    @Test
    public void TenNumbsBwingHittingTheTieEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        fire(scn, "ten", 0);
        // 0 + 2 (Blue Squadron 5) + 2 (Ten Numb) = 4 > 3.
        assertTrue(scn.GetDSCard("tie").isHit());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TheSameShotWithARebelPilotMissesAndEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        fire(scn, "pilot", 0);
        // 0 + 2 = 2, not more than 3.
        assertFalse(scn.GetDSCard("tie").isHit());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ARebelPilotsBlueSquadron5HittingTheTieEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        fire(scn, "pilot", 2);
        // 2 + 2 = 4 > 3: a hit, but Ten Numb is not piloting.
        assertTrue(scn.GetDSCard("tie").isHit());

        awards.AssertNobodyEarned(ID);
    }
}
