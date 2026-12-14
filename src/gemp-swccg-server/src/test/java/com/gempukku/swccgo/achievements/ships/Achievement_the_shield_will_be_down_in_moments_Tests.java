package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The Shield Will Be Down in Moments (the-shield-will-be-down-in-moments), Ships and places, 5 points, Dark Side.
 * Catalog wording: "You blow away Hoth: Main Power Generators (1st Marker). (Blowing away the Hoth system does not count.)"
 */
public class Achievement_the_shield_will_be_down_in_moments_Tests {
    private static final String ID = "the-shield-will-be-down-in-moments";

    @Test
    public void TheShieldWillBeDownInMomentsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Shield Will Be Down in Moments", row.name());
        assertEquals("You blow away Hoth: Main Power Generators (1st Marker). (Blowing away the Hoth system does not count.)", row.description());
        assertEquals(5, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void BlowingAwayTheGeneratorsEarnsItForDarkSideOnly() {
        var scn = MainPowerGeneratorsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // 7 + ability 2 + one Hoth site = 10 > 8.
        MainPowerGeneratorsHarness.fire(scn, 7, true);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AShotThatTotalsEightDoesNotBlowAwayTheGenerators() {
        var scn = MainPowerGeneratorsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Low destiny. The cannon's own destiny is also in the weapon total, so 0 is the miss.
        MainPowerGeneratorsHarness.fire(scn, 0, false);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BlowingAwayTheHothSystemDoesNotEarnIt() {
        var scn = CommencePrimaryIgnitionHarness.armed("hoth", "3_55", Title.Hoth);
        var awards = AchievementRecorder.attach(scn);

        CommencePrimaryIgnitionHarness.fire(scn, "hoth", 7, true);

        awards.AssertNobodyEarned(ID);
    }
}
