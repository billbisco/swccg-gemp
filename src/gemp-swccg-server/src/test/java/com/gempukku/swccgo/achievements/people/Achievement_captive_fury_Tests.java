package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Captive Fury (captive-fury), People, 5 points, Generic.
 * Catalog wording: "Your Captive Fury lets one of your captives battle."
 * <p>
 * Captive Fury (5_036, Light) LOST: Leia Organa, escorted by a Stormtrooper, initiates and fights a battle against her escort. The battle runs to the end so a second report would show. See {@link CaptiveHarness}.
 */
public class Achievement_captive_fury_Tests {
    private static final String ID = "captive-fury";

    @Test
    public void CaptiveFuryCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Captive Fury", row.name());
        assertEquals("Your Captive Fury lets one of your captives battle.", row.description());
        assertEquals(5, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LeiaBattlesHerEscortAndEarnsItForLightOnly() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Leia 3 against the Stormtrooper 1: Dark owes 2.
        CaptiveHarness.captiveFury(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BattlingTheEscortWithoutCaptiveFuryEarnsNothing() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Luke battles the escort; Leia stays a captive and does not battle.
        CaptiveHarness.lukeBattlesTheEscort(scn);

        awards.AssertNobodyEarned(ID);
    }
}
