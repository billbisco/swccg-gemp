package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * They Rose (they-rose), People, 1 point, Generic.
 * Catalog wording: "An opponent's captive battles you because of Captive Fury."
 * <p>
 * Captive Fury (5_036, Light) LOST: Leia Organa, escorted by Dark's Stormtrooper, battles her escort. Captive Fury is Light only, so only Dark can earn this. See {@link CaptiveHarness}.
 */
public class Achievement_they_rose_Tests {
    private static final String ID = "they-rose";

    @Test
    public void TheyRoseCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("They Rose", row.name());
        assertEquals("An opponent's captive battles you because of Captive Fury.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarksEscortBattledByItsCaptiveEarnsItForDarkOnly() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CaptiveHarness.captiveFury(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void BattleWithoutCaptiveFuryEarnsNothing() {
        var scn = CaptiveHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CaptiveHarness.lukeBattlesTheEscort(scn);

        awards.AssertNobodyEarned(ID);
    }
}
