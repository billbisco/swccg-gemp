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
 * Dark, the opponent of the Houjix's owner, earns it. When Dark's Ghhhk (or the Reflections II combo card) cancels
 * Dark's own battle damage instead, Light earns it (see {@link Ghhhk}): 10 earns it, 9 does not.
 */
public class Achievement_spared_Tests {
    private static final String ID = "spared";

    @Test
    public void SparedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Spared", row.name());
        assertEquals("An opponent's Houjix or Ghhhk cancels 10 or more of your battle damage.", row.description());
        assertEquals(1, row.points());
        assertEquals("Battle", row.group());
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

    @Test
    public void GhhhkCancelingTenBattleDamageEarnsItForLightOnly() {
        var scn = Ghhhk.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Ghhhk.cancelsTen(scn);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("10", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void GhhhkComboCardCancelingTenBattleDamageEarnsItForLightOnly() {
        var scn = Ghhhk.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Ghhhk.comboCancelsTen(scn);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("10", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void GhhhkCancelingNineBattleDamageDoesNotEarnIt() {
        var scn = Ghhhk.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Ghhhk.cancelsNine(scn);

        awards.AssertNobodyEarned(ID);
    }
}
