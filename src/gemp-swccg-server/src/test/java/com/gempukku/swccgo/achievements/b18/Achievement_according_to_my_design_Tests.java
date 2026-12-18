package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * According To My Design (according-to-my-design), Game group, 5 points, Generic.
 * Catalog wording: "You win the game with 30 or more Life Force left."
 * <p>
 * Any win counts. Life Force is Reserve Deck + Force Pile + Used Pile; GameTable leaves the winner exactly the Life
 * Force named, then the other player's Life Force is depleted. The loser earns Your Lack Of Vision (your-lack-of-vision) at the same moment.
 */
public class Achievement_according_to_my_design_Tests {
    private static final String ID = "according-to-my-design";
    private static final String MIRROR = "your-lack-of-vision";

    @Test
    public void AccordingToMyDesignCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("According To My Design", row.name());
        assertEquals("You win the game with 30 or more Life Force left.", row.description());
        assertEquals(5, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkWinsWith30LifeForceAndEarnsItForDarkOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.winsWith(scn, scn.DS, 30);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("30", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, MIRROR);
    }

    @Test
    public void LightWinsWith30LifeForceAndEarnsItForLightOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.winsWith(scn, scn.LS, 30);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.DS, MIRROR);
    }

    @Test
    public void WinningWith29LifeForceDoesNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.winsWith(scn, scn.DS, 29);

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(MIRROR);
    }

    @Test
    public void AConcessionWinWith30LifeForceEarnsIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.leave(scn, scn.DS, 30);
        GameTable.opponentConcedes(scn, scn.DS);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertEarned(scn.LS, MIRROR);
    }
}
