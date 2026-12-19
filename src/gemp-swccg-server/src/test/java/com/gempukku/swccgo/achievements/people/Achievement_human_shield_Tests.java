package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Human Shield (human-shield), People, 3 points, Generic.
 * Catalog wording: "Your Human Shield puts a hit on a captive, or you forfeit a captive with it."
 * <p>
 * Human Shield (5_145, Dark): either half earns it. Luke (with a Blaster) battles the Stormtrooper escorting Leia Organa. Human Shield is Dark only. See {@link CaptiveHarness}.
 */
public class Achievement_human_shield_Tests {
    private static final String ID = "human-shield";

    @Test
    public void HumanShieldCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Human Shield", row.name());
        assertEquals("Your Human Shield puts a hit on a captive, or you forfeit a captive with it.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ForfeitingLeiaWithHumanShieldEarnsItForDarkOnly() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CaptiveHarness.humanShieldForfeitsLeia(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TurningTheBlasterHitOntoLeiaEarnsItForDarkOnly() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CaptiveHarness.humanShieldTurnsTheHitOntoLeia(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void BlasterHittingTheEscortEarnsNothing() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Dark keeps Human Shield in hand.
        CaptiveHarness.blasterHitsTheEscort(scn);

        awards.AssertNobodyEarned(ID);
    }
}
