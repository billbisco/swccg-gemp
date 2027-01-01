package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Grabbed From You (grabbed-from-you), Plays group, 1 point.
 * Catalog wording: "An opponent grabs one of your cards."
 * <p>
 * Dark's There'll Be Hell To Pay grabs Light's The Bith Shuffle (see {@link Grabs}). The grabbed card's owner earns it.
 */
public class Achievement_grabbed_from_you_Tests {
    private static final String ID = "grabbed-from-you";

    @Test
    public void GrabbedFromYouCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Grabbed From You", row.name());
        assertEquals("An opponent grabs one of your cards.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkGrabbingLightsBithShuffleEarnsItForLightOnly() {
        var scn = Grabs.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Grabs.setUp(scn);
        Grabs.darkGrabsTheFirst(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void NotGrabbingTheBithShuffleDoesNotEarnIt() {
        var scn = Grabs.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Grabs.setUp(scn);
        Grabs.darkLetsItResolve(scn);

        awards.AssertNobodyEarned(ID);
    }
}
