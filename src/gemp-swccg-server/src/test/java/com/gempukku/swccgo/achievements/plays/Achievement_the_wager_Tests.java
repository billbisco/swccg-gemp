package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The Wager (the-wager), Plays group, 3 points.
 * Catalog wording: "You win a wager."
 * <p>
 * Figrin D'an's 'wager' (see {@link Wager}). The player with the highest total earns it.
 */
public class Achievement_the_wager_Tests {
    private static final String ID = "the-wager";

    @Test
    public void TheWagerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Wager", row.name());
        assertEquals("You win a wager.", row.description());
        assertEquals(3, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightWinningTheWagerEarnsItForLightOnly() {
        var scn = Wager.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Wager.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkWinningTheWagerEarnsItForDarkOnly() {
        var scn = Wager.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Wager.darkWins(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ATiedWagerEarnsItForNobody() {
        var scn = Wager.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Wager.tie(scn);

        awards.AssertNobodyEarned(ID);
    }
}
