package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * First Chance to Escape (first-chance-to-escape), Captives & Creatures, 3 points, Light Side.
 * Catalog wording: "Your captured character is released."
 * <p>
 * Changed by Bill 21 Dec 2026: any captive, not just Leia (Princess Leia Organa released is now Really Made Jabba's
 * Tail Wiggle). A captive escorted by a Stormtrooper is released when Strangle (6_076) makes the escort lost: Princess
 * Leia Organa (6_032), Leia Organa (1_017) and Han Solo (1_011) all earn it. See {@link CaptiveHarness}.
 */
public class Achievement_first_chance_to_escape_Tests {
    private static final String ID = "first-chance-to-escape";

    @Test
    public void FirstChanceToEscapeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("First Chance to Escape", row.name());
        assertEquals("Your captured character is released.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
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
    public void LeiaOrganaReleasedAlsoEarnsItForLightOnly() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Same Strangle, but the captive is Leia Organa (1_017), another Leia persona card.
        // Destiny 1 + Leia Organa's power 3 = 4 > Stormtrooper 1 + 1 = 2: the escort is lost, she is released.
        CaptiveHarness.strangleAndRally(scn, "leia", 1);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void HanSoloReleasedAlsoEarnsItForLightOnly() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Same Strangle, but the captive is Han Solo (1_011): any captured character counts.
        // Destiny 1 + Han's power 4 = 5 > Stormtrooper 1 + 1 = 2: the escort is lost, he is released.
        CaptiveHarness.strangleAndRally(scn, "han", 1);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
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
