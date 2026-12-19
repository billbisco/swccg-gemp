package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Teeth Of The Wind (teeth-of-the-wind), People, 3 points, Generic.
 * Catalog wording: "Your Sandwhirl makes an opponent's character missing."
 * <p>
 * Sandwhirl deploys on Tatooine: Desert through its deploy action; every character present (except Jawas and Tusken
 * Raiders) goes missing. See {@link WeatherHarness}.
 */
public class Achievement_teeth_of_the_wind_Tests {
    private static final String ID = "teeth-of-the-wind";

    @Test
    public void TeethOfTheWindCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Teeth Of The Wind", row.name());
        assertEquals("Your Sandwhirl makes an opponent's character missing.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkSandwhirlOnLightTrooperEarnsItForDarkOnly() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        WeatherHarness.darkSandwhirl(scn, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightSandwhirlOnDarkStormtrooperEarnsItForLightOnly() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        WeatherHarness.lightSandwhirl(scn, scn.GetDSCard("stormtrooper"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SandwhirlCatchingOnlyYourOwnCharacterEarnsNothing() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        WeatherHarness.darkSandwhirl(scn, scn.GetDSCard("stormtrooper"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void IceStormIsNotASandwhirl() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        WeatherHarness.darkIceStorm(scn, scn.GetLSCard("trooper"));

        awards.AssertNobodyEarned(ID);
    }
}
