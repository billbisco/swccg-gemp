package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * I Have The High Ground (i-have-the-high-ground), Game group, 3 points, Generic.
 * Catalog wording: "You win the game with 20 or more Life Force left."
 * <p>
 * Any win counts. Life Force is Reserve Deck + Force Pile + Used Pile; GameTable leaves the winner exactly the Life
 * Force named, then the other player's Life Force is depleted. The loser earns You Underestimate My Power (you-underestimate-my-power) at the same moment.
 */
public class Achievement_i_have_the_high_ground_Tests {
    private static final String ID = "i-have-the-high-ground";
    private static final String MIRROR = "you-underestimate-my-power";

    @Test
    public void IHaveTheHighGroundCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I Have The High Ground", row.name());
        assertEquals("You win the game with 20 or more Life Force left.", row.description());
        assertEquals(3, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkWinsWith20LifeForceAndEarnsItForDarkOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.winsWith(scn, scn.DS, 20);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("20", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, MIRROR);
    }

    @Test
    public void LightWinsWith20LifeForceAndEarnsItForLightOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.winsWith(scn, scn.LS, 20);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.DS, MIRROR);
    }

    @Test
    public void WinningWith19LifeForceDoesNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.winsWith(scn, scn.DS, 19);

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(MIRROR);
    }

    @Test
    public void AConcessionWinWith20LifeForceEarnsIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.leave(scn, scn.DS, 20);
        GameTable.opponentConcedes(scn, scn.DS);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertEarned(scn.LS, MIRROR);
    }
}
