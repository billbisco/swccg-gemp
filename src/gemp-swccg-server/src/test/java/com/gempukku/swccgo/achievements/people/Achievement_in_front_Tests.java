package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * In Front (in-front), People, 1 point, Generic.
 * Catalog wording: "An opponent's Human Shield turns your weapon hit onto a captive."
 * <p>
 * Human Shield (5_145, Dark) USED turns Luke's Blaster hit on the Stormtrooper onto its captive, Leia Organa. See {@link CaptiveHarness}.
 */
public class Achievement_in_front_Tests {
    private static final String ID = "in-front";

    @Test
    public void InFrontCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("In Front", row.name());
        assertEquals("An opponent's Human Shield turns your weapon hit onto a captive.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LukesHitTurnedOntoLeiaEarnsItForLightOnly() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CaptiveHarness.humanShieldTurnsTheHitOntoLeia(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void HumanShieldForfeitingTheCaptiveIsNotATurnedHit() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CaptiveHarness.humanShieldForfeitsLeia(scn);

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.DS, "human-shield");
    }

    @Test
    public void BlasterHittingTheEscortEarnsNothing() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CaptiveHarness.blasterHitsTheEscort(scn);

        awards.AssertNobodyEarned(ID);
    }
}
