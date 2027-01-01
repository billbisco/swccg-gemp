package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Outflanked (outflanked), Plays, 1 point, Generic.
 * Catalog wording: "An opponent's Admiral's Order makes you lose Force."
 * Setup in {@link ForceLossHarness}. Light's Capital Support (9_1) makes Dark lose 1 Force (Dark earns it); Dark's We're In
 * Attack Position Now (9_96) makes Light lose 1 Force (Light earns it).
 * Near miss: Light's own Let's Go Left (14_2) makes Light lose 1 Force when Dark's TIE Cannon hits Light's X-wing.
 */
public class Achievement_outflanked_Tests {
    private static final String ID = "outflanked";

    @Test
    public void LosingForceToCapitalSupportEarnsItForDarkOnly() {
        var scn = ForceLossHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        ForceLossHarness.lightCapitalSupport(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LosingForceToWereInAttackPositionNowEarnsItForLightOnly() {
        var scn = ForceLossHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        ForceLossHarness.darkAttackPosition(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LosingForceToYourOwnOrderEarnsNothing() {
        var scn = ForceLossHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 5 > the X-wing's defense value 4: hit; Light's own Let's Go Left makes Light lose 1.
        ForceLossHarness.darkHitsIntoLightsOwnOrder(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OutflankedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Outflanked", row.name());
        assertEquals("An opponent's Admiral's Order makes you lose Force.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }
}
