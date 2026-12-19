package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Lost In The Jundland (lost-in-the-jundland), People, 1 point, Generic.
 * Catalog wording: "Your character is missing because of a Sandwhirl."
 * <p>
 * Sandwhirl deploys on Tatooine: Desert through its deploy action; every character present (except Jawas and Tusken
 * Raiders) goes missing. See {@link WeatherHarness}.
 */
public class Achievement_lost_in_the_jundland_Tests {
    private static final String ID = "lost-in-the-jundland";

    @Test
    public void LostInTheJundlandCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Lost In The Jundland", row.name());
        assertEquals("Your character is missing because of a Sandwhirl.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightTrooperCaughtByDarkSandwhirlEarnsItForLightOnly() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        WeatherHarness.darkSandwhirl(scn, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkStormtrooperCaughtByLightSandwhirlEarnsItForDarkOnly() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        WeatherHarness.lightSandwhirl(scn, scn.GetDSCard("stormtrooper"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void MissingBecauseOfAnIceStormIsNotASandwhirl() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        WeatherHarness.darkIceStorm(scn, scn.GetLSCard("trooper"));

        awards.AssertNobodyEarned(ID);
    }
}
