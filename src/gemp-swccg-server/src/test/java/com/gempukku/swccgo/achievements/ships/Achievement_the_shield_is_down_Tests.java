package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The Shield Is Down (the-shield-is-down), Ships and places, 1 point, Dark Side.
 * Catalog wording: "An opponent's Deactivate The Shield Generator blows away your Endor: Bunker."
 * The mirror of Move! Move! Move!: the Bunker's owner earns it when the opponent's Deactivate The Shield Generator
 * blows it away. When the Bunker is Light's own, there is no opponent's Bunker and nobody earns it.
 */
public class Achievement_the_shield_is_down_Tests {
    private static final String ID = "the-shield-is-down";

    @Test
    public void TheShieldIsDownCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Shield Is Down", row.name());
        assertEquals("An opponent's Deactivate The Shield Generator blows away your Endor: Bunker.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void LightBlowingAwayDarksBunkerEarnsItForDarkOnly() {
        var scn = BunkerHarness.ready(false);
        var awards = AchievementRecorder.attach(scn);

        // 7 + 6 = 13, more than 12.
        BunkerHarness.blowAway(scn, scn.GetDSCard("bunker"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AnAttemptThatTotalsTwelveEarnsNothing() {
        var scn = BunkerHarness.ready(false);
        var awards = AchievementRecorder.attach(scn);

        // 6 + 6 = 12, not more than 12.
        BunkerHarness.miss(scn, scn.GetDSCard("bunker"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LightBlowingAwayItsOwnBunkerEarnsNothing() {
        var scn = BunkerHarness.ready(true);
        var awards = AchievementRecorder.attach(scn);

        BunkerHarness.blowAway(scn, scn.GetLSCard("bunker"));

        awards.AssertEarned(scn.LS, "move-move-move");
        awards.AssertNobodyEarned(ID);
    }
}
