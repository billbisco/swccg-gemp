package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Spared (spared), Plays group, 1 point.
 * Catalog wording: "An opponent's Houjix or Ghhhk cancels 10 or more of your battle damage."
 * <p>
 * Light's Houjix cancels the battle damage left after Light forfeits its only character (see {@link Houjix}).
 * Dark, whose battle damage was canceled, earns it.
 */
public class Achievement_spared_Tests {
    private static final String ID = "spared";

    @Test
    public void SparedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Spared", row.name());
        assertEquals("An opponent's Houjix or Ghhhk cancels 10 or more of your battle damage.", row.description());
        assertEquals(1, row.points());
        assertEquals("Plays", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void HoujixCancelingElevenBattleDamageEarnsItForDarkOnly() {
        var scn = Houjix.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Houjix.cancelsEleven(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("11", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void HoujixCancelingNineBattleDamageDoesNotEarnIt() {
        var scn = Houjix.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Houjix.cancelsNine(scn);

        awards.AssertNobodyEarned(ID);
    }
}
