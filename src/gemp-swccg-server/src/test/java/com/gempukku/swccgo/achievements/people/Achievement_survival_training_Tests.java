package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Survival Training (survival-training), People, 3 points, Generic.
 * Catalog wording: "You make an opponent's character missing."
 * <p>
 * Every earn is a real weather card making a character missing: Ice Storm at Hoth: Ice Plains or Sandwhirl on
 * Tatooine: Desert, deployed through the deploy action. See {@link WeatherHarness}.
 */
public class Achievement_survival_training_Tests {
    private static final String ID = "survival-training";

    @Test
    public void SurvivalTrainingCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Survival Training", row.name());
        assertEquals("You make an opponent's character missing.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkIceStormOnLightTrooperEarnsItForDarkOnly() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        WeatherHarness.darkIceStorm(scn, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightIceStormOnDarkStormtrooperEarnsItForLightOnly() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        WeatherHarness.lightIceStorm(scn, scn.GetDSCard("stormtrooper"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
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
    public void IceStormMakingYourOwnCharacterMissingDoesNotEarnIt() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Dark's own Stormtrooper is the only one caught: nobody made an opponent's character missing.
        WeatherHarness.darkIceStorm(scn, scn.GetDSCard("stormtrooper"));

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.DS, "nobody-knows-where-he-is");
    }
}
