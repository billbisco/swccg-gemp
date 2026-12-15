package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Here Goes Nothing (here-goes-nothing), Plays group, 5 points.
 * Catalog wording: "You occupy four Bespin locations and Dark Deal is canceled."
 * <p>
 * Dark Deal is on Bespin: Cloud City. Light's fourth Rebel Trooper deploys to a fourth Bespin location and Dark Deal
 * cancels itself ("Effect canceled if opponent occupies four Bespin locations").
 */
public class Achievement_here_goes_nothing_Tests {
    private static final String ID = "here-goes-nothing";

    @Test
    public void HereGoesNothingCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Here Goes Nothing", row.name());
        assertEquals("You occupy four Bespin locations and Dark Deal is canceled.", row.description());
        assertEquals(5, row.points());
        assertEquals("Plays", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void OccupyingAFourthBespinLocationEarnsItForLightOnly() {
        var scn = DarkDeal.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        DarkDeal.lightOccupiesAFourthBespinLocation(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void OccupyingThreeDoesNotEarnIt() {
        var scn = DarkDeal.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        DarkDeal.lightOccupiesThree(scn);

        awards.AssertNobodyEarned(ID);
    }
}
