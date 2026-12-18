package com.gempukku.swccgo.achievements.b08;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * You May Start Your Landing (you-may-start-your-landing), Force, 5 points, Dark Side.
 * Catalog wording: "Your You May Start Your Landing makes an opponent lose 3 or more Force in one turn."
 * <p>
 * Setup and steps: {@link LandingHarness}. 3 marker sites occupied by piloted AT-ATs: Light loses 3.
 */
public class Achievement_you_may_start_your_landing_Tests {
    private static final String ID = "you-may-start-your-landing";

    @Test
    public void YouMayStartYourLandingCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("You May Start Your Landing", row.name());
        assertEquals("Your You May Start Your Landing makes an opponent lose 3 or more Force in one turn.", row.description());
        assertEquals(5, row.points());
        assertEquals("Force", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ThreeMarkerSitesMakeLightLoseThreeAndEarnItForDarkOnly() {
        var scn = LandingHarness.scenario();
        LandingHarness.setUp(scn, 3);
        var awards = AchievementRecorder.attach(scn);

        LandingHarness.darkUsesTheEffect(scn, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoMarkerSitesMakeLightLoseTwoAndEarnNothing() {
        var scn = LandingHarness.scenario();
        LandingHarness.setUp(scn, 2);
        var awards = AchievementRecorder.attach(scn);

        LandingHarness.darkUsesTheEffect(scn, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TwoForceInEachOfTwoTurnsEarnsNothing() {
        var scn = LandingHarness.scenario();
        LandingHarness.setUp(scn, 2);
        var awards = AchievementRecorder.attach(scn);

        LandingHarness.darkUsesTheEffect(scn, 2);
        // The count starts again in Dark's next turn: 2 more is 4 in the game but 2 in that turn.
        scn.SkipToDSTurn(Phase.ACTIVATE);
        LandingHarness.darkUsesTheEffect(scn, 2);

        assertEquals(0, awards.Count(scn.DS, ID));
        awards.AssertNobodyEarned(ID);
    }
}
