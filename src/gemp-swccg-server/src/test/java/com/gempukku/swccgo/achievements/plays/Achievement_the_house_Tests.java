package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The House (the-house), Plays group, 1 point.
 * Catalog wording: "You lose a wager."
 * <p>
 * Figrin D'an's 'wager' (see {@link Wager}). The player with the lower total earns it.
 */
public class Achievement_the_house_Tests {
    private static final String ID = "the-house";

    @Test
    public void TheHouseCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The House", row.name());
        assertEquals("You lose a wager.", row.description());
        assertEquals(1, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightWinningTheWagerEarnsItForDarkOnly() {
        var scn = Wager.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Wager.lightWins(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DarkWinningTheWagerEarnsItForLightOnly() {
        var scn = Wager.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Wager.darkWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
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
