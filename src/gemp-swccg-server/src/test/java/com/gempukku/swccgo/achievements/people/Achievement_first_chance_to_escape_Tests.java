package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * First Chance to Escape (first-chance-to-escape), People, 5 points, Light Side.
 * Catalog wording: "Your Princess Leia Organa is released."
 * <p>
 * Princess Leia Organa (6_032), escorted by a Stormtrooper, is released when Strangle (6_076) makes her escort lost. Another Leia (Leia Organa, 1_017) does not count. See {@link CaptiveHarness}.
 */
public class Achievement_first_chance_to_escape_Tests {
    private static final String ID = "first-chance-to-escape";

    @Test
    public void FirstChanceToEscapeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("First Chance to Escape", row.name());
        assertEquals("Your Princess Leia Organa is released.", row.description());
        assertEquals(5, row.points());
        assertEquals("People", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void PrincessLeiaReleasedEarnsItForLightOnly() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Destiny 1 + Princess Leia Organa's power 3 = 4 > Stormtrooper 1 + 1 = 2: the escort is lost, she is released.
        CaptiveHarness.strangleAndRally(scn, "princess", 1);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LeiaOrganaReleasedIsNotPrincessLeiaOrgana() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Same Strangle, but the captive is Leia Organa (1_017, power 3).
        CaptiveHarness.strangleAndRally(scn, "leia", 1);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void PrincessLeiaStillCaptiveEarnsNothing() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Destiny 5 + 3 = 8 is not > Kitik's 1 + 8 = 9.
        CaptiveHarness.strangleThatMisses(scn, "princess", 5);

        awards.AssertNobodyEarned(ID);
    }
}
