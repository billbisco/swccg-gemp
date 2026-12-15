package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Loyal Beast (loyal-beast), Plays group, 3 points.
 * Catalog wording: "Your Houjix or your Ghhhk cancels 10 or more battle damage."
 * <p>
 * Light's Houjix cancels the battle damage left after Light forfeits its only character (see {@link Houjix}).
 * Houjix's owner earns it.
 */
public class Achievement_loyal_beast_Tests {
    private static final String ID = "loyal-beast";

    @Test
    public void LoyalBeastCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Loyal Beast", row.name());
        assertEquals("Your Houjix or your Ghhhk cancels 10 or more battle damage.", row.description());
        assertEquals(3, row.points());
        assertEquals("Plays", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void HoujixCancelingElevenBattleDamageEarnsItForLightOnly() {
        var scn = Houjix.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Houjix.cancelsEleven(scn);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("11", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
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
