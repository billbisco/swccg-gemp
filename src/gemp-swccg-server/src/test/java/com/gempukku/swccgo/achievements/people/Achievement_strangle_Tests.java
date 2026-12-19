package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Strangle (strangle), People, 3 points, Light Side.
 * Catalog wording: "Your Strangle causes an opponent's escort to be lost."
 * <p>
 * Strangle (6_076, Light): "Target an escort alone and its captive. Draw destiny. Escort lost if destiny + captive's power &gt; escort's ability + power." See {@link CaptiveHarness}.
 */
public class Achievement_strangle_Tests {
    private static final String ID = "strangle";

    @Test
    public void StrangleCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Strangle", row.name());
        assertEquals("Your Strangle causes an opponent's escort to be lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void StranglingTheEscortEarnsItForLightOnly() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Destiny 1 + Princess Leia Organa's power 3 = 4 > Stormtrooper 1 + 1 = 2: the escort is lost, she is released.
        CaptiveHarness.strangleAndRally(scn, "princess", 1);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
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
    public void YouWillTakeMeToJabbaNowAndStrangleStranglingTheEscortEarnsItForLightOnly() {
        // The combo card's LOST half is Strangle, with the same text.
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Destiny 1 + Princess Leia Organa's power 3 = 4 > Stormtrooper 1 + 1 = 2: the escort is lost, she is released.
        CaptiveHarness.strangleAndRally(scn, "strangleCombo", "princess", 1);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
