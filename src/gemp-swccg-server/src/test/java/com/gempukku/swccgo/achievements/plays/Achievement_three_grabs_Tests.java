package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Grabber (three-grabs; renamed from Three Grabs, Bill 17 Dec 2026), Plays group, 3 points.
 * Catalog wording: "You grab 3 or more cards in one game."
 * <p>
 * Dark's There'll Be Hell To Pay grabs Light's first The Bith Shuffle, then stacks the next ones Light plays
 * (see {@link Grabs}). Counts are at least: the third grab reports it.
 */
public class Achievement_three_grabs_Tests {
    private static final String ID = "three-grabs";

    @Test
    public void ThreeGrabsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Grabber", row.name());
        assertEquals("You grab 3 or more cards in one game.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThreeBithShufflesGrabbedEarnItForDarkOnly() {
        var scn = Grabs.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Grabs.setUp(scn);
        Grabs.darkGrabsTheFirst(scn);
        Grabs.nextOneIsGrabbed(scn, scn.GetLSCard("bith2"));
        Grabs.nextOneIsGrabbed(scn, scn.GetLSCard("bith3"));

        assertEquals("3", awards.Detail(scn.DS, ID));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoGrabsDoNotEarnIt() {
        var scn = Grabs.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Grabs.setUp(scn);
        Grabs.darkGrabsTheFirst(scn);
        Grabs.nextOneIsGrabbed(scn, scn.GetLSCard("bith2"));

        awards.AssertNobodyEarned(ID);
    }
}
