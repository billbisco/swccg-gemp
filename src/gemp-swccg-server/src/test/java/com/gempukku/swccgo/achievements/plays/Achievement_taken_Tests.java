package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Taken (taken), Plays group, 1 point.
 * Catalog wording: "An opponent takes one of your cards to their side."
 * <p>
 * Dark's Weapon Levitation lets Vader 'steal' Han's Blaster (see {@link Steal}). The Blaster's owner, Light, earns it.
 */
public class Achievement_taken_Tests {
    private static final String ID = "taken";

    @Test
    public void TakenCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Taken", row.name());
        assertEquals("An opponent takes one of your cards to their side.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void VaderStealingHansBlasterEarnsItForLightOnly() {
        var scn = Steal.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Steal.vaderStealsTheBlaster(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void NotPlayingWeaponLevitationStealsNothing() {
        var scn = Steal.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Steal.noSteal(scn);

        awards.AssertNobodyEarned(ID);
    }
}
