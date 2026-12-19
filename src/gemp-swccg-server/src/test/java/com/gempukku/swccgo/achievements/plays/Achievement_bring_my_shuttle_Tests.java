package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Bring My Shuttle (bring-my-shuttle), Plays group, 1 point.
 * Catalog wording: "Your Dark Deal is canceled."
 * <p>
 * Dark Deal is on Bespin: Cloud City. Light occupies a fourth Bespin location and Dark Deal is canceled; Dark earns it.
 */
public class Achievement_bring_my_shuttle_Tests {
    private static final String ID = "bring-my-shuttle";

    @Test
    public void BringMyShuttleCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Bring My Shuttle", row.name());
        assertEquals("Your Dark Deal is canceled.", row.description());
        assertEquals(1, row.points());
        assertEquals("Locations", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void DarkDealCanceledEarnsItForDarkOnly() {
        var scn = DarkDeal.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        DarkDeal.lightOccupiesAFourthBespinLocation(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DarkDealStayingDoesNotEarnIt() {
        var scn = DarkDeal.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        DarkDeal.lightOccupiesThree(scn);

        awards.AssertNobodyEarned(ID);
    }
}
