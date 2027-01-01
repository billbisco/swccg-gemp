package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * I'll See You In Hell (ill-see-you-in-hell), People, 3 points, Generic.
 * Catalog wording: "Your Ice Storm makes an opponent's character missing."
 * <p>
 * Ice Storm deploys at Hoth: Ice Plains through its deploy action; every character present goes missing.
 * See {@link WeatherHarness}.
 */
public class Achievement_ill_see_you_in_hell_Tests {
    private static final String ID = "ill-see-you-in-hell";

    @Test
    public void IllSeeYouInHellCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I'll See You In Hell", row.name());
        assertEquals("Your Ice Storm makes an opponent's character missing.", row.description());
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
    public void IceStormCatchingOnlyYourOwnCharacterEarnsNothing() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        WeatherHarness.darkIceStorm(scn, scn.GetDSCard("stormtrooper"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void SandwhirlIsNotAnIceStorm() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        WeatherHarness.darkSandwhirl(scn, scn.GetLSCard("trooper"));

        awards.AssertNobodyEarned(ID);
    }
}
