package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Aacccck! (aacccck), People, 1 point, Dark Side.
 * Catalog wording: "Your escort is lost to an opponent's Strangle."
 * <p>
 * Strangle (6_076, Light) against Dark's escort, a Stormtrooper (ability 1, power 1) holding Princess Leia Organa (power 3). See {@link CaptiveHarness}.
 */
public class Achievement_aacccck_Tests {
    private static final String ID = "aacccck";

    @Test
    public void AacccckCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Aacccck!", row.name());
        assertEquals("Your escort is lost to an opponent's Strangle.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void EscortLostToStrangleEarnsItForDarkOnly() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Destiny 1 + Princess Leia Organa's power 3 = 4 > Stormtrooper 1 + 1 = 2: the escort is lost, she is released.
        CaptiveHarness.strangleAndRally(scn, "princess", 1);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void EscortThatSurvivesEarnsNothing() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Destiny 5 + 3 = 8 is not > Kitik's 1 + 8 = 9.
        CaptiveHarness.strangleThatMisses(scn, "princess", 5);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void EscortLostToYouWillTakeMeToJabbaNowAndStrangleEarnsItForDarkOnly() {
        // The combo card's LOST half is Strangle, with the same text.
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Destiny 1 + Princess Leia Organa's power 3 = 4 > Stormtrooper 1 + 1 = 2: the escort is lost.
        CaptiveHarness.strangleAndRally(scn, "strangleCombo", "princess", 1);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
