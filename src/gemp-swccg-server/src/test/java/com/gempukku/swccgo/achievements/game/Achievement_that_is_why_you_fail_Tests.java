package com.gempukku.swccgo.achievements.game;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * That Is Why You Fail (that-is-why-you-fail), Game group, 1 point.
 * Catalog wording: "You lose the game to an opponent with only 1 Life Force."
 */
public class Achievement_that_is_why_you_fail_Tests {
    private static final String ID = "that-is-why-you-fail";
    private static final String MIRROR = "shell-hold-together";

    @Test
    public void ThatIsWhyYouFailCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("That Is Why You Fail", row.name());
        assertEquals("You lose the game to an opponent with only 1 Life Force.", row.description());
        assertEquals(1, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LosingToOneLifeForceEarnsItForTheLoserOnly() {
        VirtualTableScenario scn = OneLifeHarness.start();
        var awards = AchievementRecorder.attach(scn);
        OneLifeHarness.leave(scn, scn.LS, 1);
        OneLifeHarness.leave(scn, scn.DS, 0);

        scn.game().checkLifeForceDepleted();

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, MIRROR);
        awards.AssertNotEarned(scn.DS, MIRROR);
    }

    @Test
    public void LosingToTwoLifeForceEarnsNothing() {
        VirtualTableScenario scn = OneLifeHarness.start();
        var awards = AchievementRecorder.attach(scn);
        OneLifeHarness.leave(scn, scn.LS, 2);
        OneLifeHarness.leave(scn, scn.DS, 0);

        scn.game().checkLifeForceDepleted();

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(MIRROR);
    }

    @Test
    public void AConcessionAgainstOneLifeForceEarnsIt() {
        VirtualTableScenario scn = OneLifeHarness.start();
        var awards = AchievementRecorder.attach(scn);
        OneLifeHarness.leave(scn, scn.LS, 1);
        assertEquals(1, OneLifeHarness.lifeForce(scn, scn.LS));

        scn.game().playerLost(scn.DS, GameEndReason.LOSS__CONCEDED);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertEarned(scn.LS, MIRROR);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
