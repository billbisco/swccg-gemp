package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Concentrate All Fire On That Super Star Destroyer (concentrate-all-fire-on-that-super-star-destroyer), Battle,
 * 5 points, Light Side.
 * Catalog wording: "Your weapon hits an opponent's Executor."
 * <p>
 * At Kashyyyk (2_64) Light's Mon Calamari Star Cruiser (9_79) carries a Heavy Turbolaser Battery (9_89: "Draw two
 * destiny. Subtract 1 when targeting a capital starship. Target hit if total destiny &gt; defense value") and faces
 * Dark's Executor (4_167, armor 12) and an Imperial-Class Star Destroyer (1_302, armor 6).
 */
public class Achievement_concentrate_all_fire_on_that_super_star_destroyer_Tests {
    private static final String ID = "concentrate-all-fire-on-that-super-star-destroyer";

    @Test
    public void ConcentrateAllFireOnThatSuperStarDestroyerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Concentrate All Fire On That Super Star Destroyer", row.name());
        assertEquals("Your weapon hits an opponent's Executor.", row.description());
        assertEquals(5, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }

    private static VirtualTableScenario atKashyyyk() {
        var scn = B32Table.open(
                Map.of("kashyyyk", "2_64", "cruiser", "9_79", "heavy", "9_89"),
                Map.of("executor", "4_167", "destroyer", "1_302"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("cruiser"), scn.GetDSCard("executor"), scn.GetDSCard("destroyer"));
        scn.AttachCardsTo(scn.GetLSCard("cruiser"), scn.GetLSCard("heavy"));
        return scn;
    }

    /** Light battles at Kashyyyk and fires the Heavy Turbolaser Battery at {@code target}, destinies drawn in order. */
    private static void lightFiresTheBatteryAt(VirtualTableScenario scn, PhysicalCardImpl target, int first, int second) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.LSInitiateBattle(scn.GetLSCard("kashyyyk"));
        scn.LSExpectDecision("Choose weapons segment action to play or Pass");
        scn.PrepareLSDestiny(second);
        scn.PrepareLSDestiny(first);
        scn.LSUseCardAction(scn.GetLSCard("heavy"));
        scn.LSChooseCard(target);
        scn.PassAllResponses();
    }

    @Test
    public void TheBatteryHittingExecutorEarnsItForLightOnly() {
        var scn = atKashyyyk();
        var executor = scn.GetDSCard("executor");
        var awards = AchievementRecorder.attach(scn);

        // 7 + 7 - 1 = 13 > Executor's armor 12.
        lightFiresTheBatteryAt(scn, executor, 7, 7);

        assertEquals(12, scn.GetDefense(executor));
        assertTrue(executor.isHit());
        awards.AssertEarned(scn.LS, ID);
        assertEquals("Executor", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheBatteryMissingExecutorEarnsNothing() {
        var scn = atKashyyyk();
        var executor = scn.GetDSCard("executor");
        var awards = AchievementRecorder.attach(scn);

        // 7 + 6 - 1 = 12 is not more than armor 12.
        lightFiresTheBatteryAt(scn, executor, 7, 6);

        assertFalse(executor.isHit());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TheBatteryHittingAnotherStarDestroyerEarnsNothing() {
        var scn = atKashyyyk();
        var destroyer = scn.GetDSCard("destroyer");
        var awards = AchievementRecorder.attach(scn);

        // 4 + 4 - 1 = 7 > the Imperial-Class Star Destroyer's armor 6: hit, but it is not Executor.
        lightFiresTheBatteryAt(scn, destroyer, 4, 4);

        assertTrue(destroyer.isHit());
        awards.AssertNobodyEarned(ID);
    }
}
