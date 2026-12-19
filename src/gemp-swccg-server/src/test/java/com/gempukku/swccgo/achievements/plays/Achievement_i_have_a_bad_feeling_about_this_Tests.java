package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * I Have A Bad Feeling About This (i-have-a-bad-feeling-about-this), Plays group, 3 points.
 * Catalog wording: "You retarget a card."
 * <p>
 * Light retargets Dark's Physical Choke with I Have A Bad Feeling About This (see {@link Retarget}). The player
 * who retargets earns it.
 */
public class Achievement_i_have_a_bad_feeling_about_this_Tests {
    private static final String ID = "i-have-a-bad-feeling-about-this";

    @Test
    public void IHaveABadFeelingAboutThisCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I Have A Bad Feeling About This", row.name());
        assertEquals("You retarget a card.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void RetargetingPhysicalChokeEarnsItForLightOnly() {
        var scn = Retarget.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Retarget.lightRetargets(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LettingPhysicalChokeResolveDoesNotEarnIt() {
        var scn = Retarget.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Retarget.lightLetsItResolve(scn);

        awards.AssertNobodyEarned(ID);
    }
}
