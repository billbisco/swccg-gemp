package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Grabbed (grabbed), Plays group, 1 point.
 * Catalog wording: "You grab a card."
 * <p>
 * Dark's There'll Be Hell To Pay grabs Light's The Bith Shuffle (see {@link Grabs}). The grabber earns it.
 */
public class Achievement_grabbed_Tests {
    private static final String ID = "grabbed";

    @Test
    public void GrabbedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Grabbed", row.name());
        assertEquals("You grab a card.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void HellToPayGrabbingTheBithShuffleEarnsItForDarkOnly() {
        var scn = Grabs.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Grabs.setUp(scn);
        Grabs.darkGrabsTheFirst(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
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
