package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * You Underestimate My Power (you-underestimate-my-power), Game group, 1 points, Generic.
 * Catalog wording: "You lose the game to an opponent with 20 or more Life Force left."
 * <p>
 * The other side of I Have The High Ground (i-have-the-high-ground): you lose to an opponent left with 20 or more Life Force.
 * Any loss counts, a concession included.
 */
public class Achievement_you_underestimate_my_power_Tests {
    private static final String ID = "you-underestimate-my-power";

    @Test
    public void YouUnderestimateMyPowerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("You Underestimate My Power", row.name());
        assertEquals("You lose the game to an opponent with 20 or more Life Force left.", row.description());
        assertEquals(1, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LosingToDarkWith20LifeForceEarnsItForLightOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.winsWith(scn, scn.DS, 20);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LosingToLightWith20LifeForceEarnsItForDarkOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.winsWith(scn, scn.LS, 20);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LosingToAnOpponentWith19LifeForceDoesNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.winsWith(scn, scn.LS, 19);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ConcedingToAnOpponentWith20LifeForceEarnsIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.leave(scn, scn.DS, 20);
        GameTable.opponentConcedes(scn, scn.DS);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
