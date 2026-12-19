package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;

/**
 * Gone (gone), People, 5 points, Generic.
 * Catalog wording: "You place an opponent's character out of play."
 * <p>
 * Duels whose loser is placed out of play: The Circle Is Now Complete (Dark) and You'll Find I'm Full Of Surprises (Light). See {@link OutOfPlayHarness}.
 * <p>
 * Sarlacc (7_214, Dark): "Anything eaten by Sarlacc is placed out of play." Its eat counts for the Sarlacc's owner
 * when it eats an opponent's character (Bill, 15 Dec 2026). See {@link CreatureHarness}.
 */
public class Achievement_gone_Tests {
    private static final String ID = "gone";

    @Test
    public void GoneCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Gone", row.name());
        assertEquals("You place an opponent's character out of play.", row.description());
        assertEquals(5, row.points());
        assertEquals("Captives & Creatures", row.group());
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

    @Test
    public void SarlaccEatsTheTrooperOutOfPlayAndEarnsItForDarkOnly() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Ferocity 4 + 3 = 7 > Rebel Trooper's power 1: eaten, and the Sarlacc places it out of play.
        CreatureHarness.sarlaccAttacksTrooper(scn, 3);
        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("trooper").getZone());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, "no-longer-on-the-table");
    }

    @Test
    public void SarlaccEatingYourOwnStormtrooperIsNotGone() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Ferocity 4 + 3 = 7 > Stormtrooper's power 1: Dark's own Stormtrooper is eaten and placed out of play.
        CreatureHarness.sarlaccAttacksStormtrooper(scn, 3);
        assertEquals(Zone.OUT_OF_PLAY, scn.GetDSCard("stormtrooper").getZone());

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.DS, "no-longer-on-the-table");
    }

    @Test
    public void RancorEatingTheTrooperIsLostNotGone() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Ferocity 8 + 3 = 11 > power 1: the Rancor eats the trooper, but it goes to the Lost Pile, not out of play.
        CreatureHarness.rancorAttacksTrooper(scn, 3);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertNobodyEarned(ID);
    }
}
