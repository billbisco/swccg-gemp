package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * Nobody Knows Where He Is (nobody-knows-where-he-is), People, 1 point, Generic.
 * Catalog wording: "Your character is missing."
 * <p>
 * Every earn is a real weather card making a character missing. See {@link WeatherHarness}.
 */
public class Achievement_nobody_knows_where_he_is_Tests {
    private static final String ID = "nobody-knows-where-he-is";

    @Test
    public void NobodyKnowsWhereHeIsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Nobody Knows Where He Is", row.name());
        assertEquals("Your character is missing.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightTrooperMissingToDarkIceStormEarnsItForLightOnly() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        WeatherHarness.darkIceStorm(scn, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkStormtrooperMissingToLightIceStormEarnsItForDarkOnly() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        WeatherHarness.lightIceStorm(scn, scn.GetDSCard("stormtrooper"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void YourOwnIceStormStillMakesYourCharacterMissing() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        WeatherHarness.darkIceStorm(scn, scn.GetDSCard("stormtrooper"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void CharacterLostToGravelStormIsNotMissing() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Gravel Storm makes the trooper lost, not missing.
        WeatherHarness.darkGravelStorm(scn, 2);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertNobodyEarned(ID);
    }
}
