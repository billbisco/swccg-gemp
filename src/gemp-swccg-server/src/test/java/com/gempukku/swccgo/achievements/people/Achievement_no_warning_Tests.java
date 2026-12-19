package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * No Warning (no-warning), People, 3 points, Generic.
 * Catalog wording: "Your Gravel Storm loses an opponent's character."
 * <p>
 * Gravel Storm (1_247) targets the Rebel Trooper (ability 1) at Tatooine: Dune Sea and draws destiny: lost if
 * destiny &gt; ability. Gravel Storm is a Dark Side Interrupt only, so only Dark can earn this. See {@link WeatherHarness}.
 */
public class Achievement_no_warning_Tests {
    private static final String ID = "no-warning";

    @Test
    public void NoWarningCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("No Warning", row.name());
        assertEquals("Your Gravel Storm loses an opponent's character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DestinyTwoLosesTheTrooperAndEarnsItForDarkOnly() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2 > ability 1: the trooper is lost.
        WeatherHarness.darkGravelStorm(scn, 2);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DestinyEqualToAbilityMissesAndEarnsNothing() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 1 is not > ability 1: the trooper stays.
        WeatherHarness.darkGravelStorm(scn, 1);
        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("trooper").getZone());

        awards.AssertNobodyEarned(ID);
    }
}
