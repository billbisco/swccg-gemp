package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Gone (gone), People, 5 points, Generic.
 * Catalog wording: "You place an opponent's character out of play."
 * <p>
 * Duels whose loser is placed out of play: The Circle Is Now Complete (Dark) and You'll Find I'm Full Of Surprises (Light). See {@link OutOfPlayHarness}.
 */
public class Achievement_gone_Tests {
    private static final String ID = "gone";

    @Test
    public void GoneCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Gone", row.name());
        assertEquals("You place an opponent's character out of play.", row.description());
        assertEquals(5, row.points());
        assertEquals("People", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void CircleIsNowCompletePlacesObiWanOutOfPlayAndEarnsItForDarkOnly() {
        var scn = OutOfPlayHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Vader 6 against Obi-Wan 5: Obi-Wan loses.
        OutOfPlayHarness.circleIsNowComplete(scn);
        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("obiwan").getZone());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FullOfSurprisesPlacesVaderOutOfPlayAndEarnsItForLightOnly() {
        var scn = OutOfPlayHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Luke 3 + 7 = 10 against Vader 6 + 0 + 1 = 7: Vader loses.
        OutOfPlayHarness.fullOfSurprises(scn, 7);
        assertEquals(Zone.OUT_OF_PLAY, scn.GetDSCard("vader").getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LosingYourOwnLukeIsNotGone() {
        var scn = OutOfPlayHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Luke 3 + 0 = 3 against Vader 7: Light's own duel places its own Luke out of play.
        OutOfPlayHarness.fullOfSurprises(scn, 0);
        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("luke").getZone());

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.LS, "no-longer-on-the-table");
    }
}
