package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * Caught In The Rocks (caught-in-the-rocks), People, 1 point, Generic.
 * Catalog wording: "Your character is lost to Gravel Storm."
 * <p>
 * Gravel Storm (1_247) targets the Rebel Trooper (ability 1) at Tatooine: Dune Sea: lost if destiny &gt; ability.
 * Gravel Storm only targets an opponent's character and is Dark only, so the owner who earns this is Light.
 * See {@link WeatherHarness}.
 */
public class Achievement_caught_in_the_rocks_Tests {
    private static final String ID = "caught-in-the-rocks";

    @Test
    public void CaughtInTheRocksCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Caught In The Rocks", row.name());
        assertEquals("Your character is lost to Gravel Storm.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TrooperLostToGravelStormEarnsItForLightOnly() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2 > ability 1.
        WeatherHarness.darkGravelStorm(scn, 2);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TrooperThatSurvivesTheStormEarnsNothing() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 1 is not > ability 1.
        WeatherHarness.darkGravelStorm(scn, 1);
        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("trooper").getZone());

        awards.AssertNobodyEarned(ID);
    }
}
