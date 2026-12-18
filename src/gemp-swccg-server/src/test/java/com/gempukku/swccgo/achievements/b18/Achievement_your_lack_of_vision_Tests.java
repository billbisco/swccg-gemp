package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Your Lack Of Vision (your-lack-of-vision), Game group, 1 points, Generic.
 * Catalog wording: "You lose the game to an opponent with 30 or more Life Force left."
 * <p>
 * The other side of According To My Design (according-to-my-design): you lose to an opponent left with 30 or more Life Force.
 * Any loss counts, a concession included.
 */
public class Achievement_your_lack_of_vision_Tests {
    private static final String ID = "your-lack-of-vision";

    @Test
    public void YourLackOfVisionCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Your Lack Of Vision", row.name());
        assertEquals("You lose the game to an opponent with 30 or more Life Force left.", row.description());
        assertEquals(1, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LosingToDarkWith30LifeForceEarnsItForLightOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.winsWith(scn, scn.DS, 30);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LosingToLightWith30LifeForceEarnsItForDarkOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.winsWith(scn, scn.LS, 30);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LosingToAnOpponentWith29LifeForceDoesNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.winsWith(scn, scn.LS, 29);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ConcedingToAnOpponentWith30LifeForceEarnsIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.leave(scn, scn.DS, 30);
        GameTable.opponentConcedes(scn, scn.DS);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
