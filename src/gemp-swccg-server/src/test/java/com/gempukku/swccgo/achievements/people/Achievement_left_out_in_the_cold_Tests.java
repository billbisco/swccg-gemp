package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Left Out In The Cold (left-out-in-the-cold), People, 1 point, Generic.
 * Catalog wording: "Your character is missing because of an Ice Storm."
 * <p>
 * Ice Storm deploys at Hoth: Ice Plains through its deploy action; every character present goes missing.
 * See {@link WeatherHarness}.
 */
public class Achievement_left_out_in_the_cold_Tests {
    private static final String ID = "left-out-in-the-cold";

    @Test
    public void LeftOutInTheColdCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Left Out In The Cold", row.name());
        assertEquals("Your character is missing because of an Ice Storm.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightTrooperCaughtByDarkIceStormEarnsItForLightOnly() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        WeatherHarness.darkIceStorm(scn, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkStormtrooperCaughtByLightIceStormEarnsItForDarkOnly() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        WeatherHarness.lightIceStorm(scn, scn.GetDSCard("stormtrooper"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void MissingBecauseOfASandwhirlIsNotAnIceStorm() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        WeatherHarness.darkSandwhirl(scn, scn.GetLSCard("trooper"));

        awards.AssertNobodyEarned(ID);
    }
}
