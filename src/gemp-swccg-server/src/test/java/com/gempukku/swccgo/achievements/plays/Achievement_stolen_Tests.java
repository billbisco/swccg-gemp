package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Stolen (stolen), Plays group, 3 points.
 * Catalog wording: "You take a card from the other side of the Force."
 * <p>
 * Dark's Weapon Levitation lets Vader 'steal' Han's Blaster (see {@link Steal}). The player who steals earns it.
 */
public class Achievement_stolen_Tests {
    private static final String ID = "stolen";

    @Test
    public void StolenCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Stolen", row.name());
        assertEquals("You take a card from the other side of the Force.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void VaderStealingHansBlasterEarnsItForDarkOnly() {
        var scn = Steal.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Steal.vaderStealsTheBlaster(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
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
