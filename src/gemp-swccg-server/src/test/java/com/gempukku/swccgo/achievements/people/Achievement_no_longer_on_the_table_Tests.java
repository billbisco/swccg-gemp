package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * No Longer On The Table (no-longer-on-the-table), People, 1 point, Generic.
 * Catalog wording: "Your character is placed out of play."
 * <p>
 * Duels whose loser is placed out of play: The Circle Is Now Complete (Dark) and You'll Find I'm Full Of Surprises (Light). See {@link OutOfPlayHarness}.
 */
public class Achievement_no_longer_on_the_table_Tests {
    private static final String ID = "no-longer-on-the-table";

    @Test
    public void NoLongerOnTheTableCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("No Longer On The Table", row.name());
        assertEquals("Your character is placed out of play.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ObiWanPlacedOutOfPlayEarnsItForLightOnly() {
        var scn = OutOfPlayHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Vader 6 against Obi-Wan 5.
        OutOfPlayHarness.circleIsNowComplete(scn);
        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("obiwan").getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void VaderPlacedOutOfPlayEarnsItForDarkOnly() {
        var scn = OutOfPlayHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Luke 3 + 7 = 10 against Vader 6 + 0 + 1 = 7.
        OutOfPlayHarness.fullOfSurprises(scn, 7);
        assertEquals(Zone.OUT_OF_PLAY, scn.GetDSCard("vader").getZone());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void CharacterLostIsNotOutOfPlay() {
        var scn = WeatherHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Gravel Storm: destiny 2 > ability 1, the trooper goes to the Lost Pile.
        WeatherHarness.darkGravelStorm(scn, 2);
        assertEquals("Lost Pile", scn.GetLSCard("trooper").getZone().getHumanReadable());

        awards.AssertNobodyEarned(ID);
    }
}
