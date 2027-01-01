package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Off the Chain (off-the-chain), People, 1 point, Dark Side.
 * Catalog wording: "Your captive Leia is released."
 * <p>
 * Princess Leia Organa (6_032), Dark's captive escorted by a Stormtrooper, is released when Strangle (6_076) makes her escort lost. Any Leia counts (every card with the Leia persona), so Leia Organa (1_017) earns it too; a non-Leia captive (Han Solo, 1_011) does not. See {@link CaptiveHarness}.
 */
public class Achievement_off_the_chain_Tests {
    private static final String ID = "off-the-chain";

    @Test
    public void OffTheChainCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Off the Chain", row.name());
        assertEquals("Your captive Leia is released.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void YourCaptivePrincessLeiaReleasedEarnsItForDarkOnly() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Destiny 1 + Princess Leia Organa's power 3 = 4 > Stormtrooper 1 + 1 = 2: the escort is lost, she is released.
        CaptiveHarness.strangleAndRally(scn, "princess", 1);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LeiaOrganaReleasedAlsoEarnsItForDarkOnly() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Same Strangle, but the captive is Leia Organa (1_017), another Leia persona card.
        // Destiny 1 + Leia Organa's power 3 = 4 > Stormtrooper 1 + 1 = 2: the escort is lost, she is released.
        CaptiveHarness.strangleAndRally(scn, "leia", 1);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void HanSoloReleasedIsNotLeia() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Same Strangle, but the captive is Han Solo (1_011), not a Leia.
        // Destiny 1 + Han's power 4 = 5 > Stormtrooper 1 + 1 = 2: the escort is lost, he is released.
        CaptiveHarness.strangleAndRally(scn, "han", 1);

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
