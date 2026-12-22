package com.gempukku.swccgo.achievements.b34;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * I'm Never Gonna Get Out Of Here (im-never-gonna-get-out-of-here), Game group, 1 point, Generic.
 * Catalog wording: "You win the game without deploying a starship."
 * <p>
 * Any win counts. Dark deploys a TIE Fighter, Light an X-wing, to the Tatooine system; characters and Effects don't
 * matter here. See {@link B34Table}.
 */
public class Achievement_im_never_gonna_get_out_of_here_Tests {
    private static final String ID = "im-never-gonna-get-out-of-here";

    @Test
    public void ImNeverGonnaGetOutOfHereCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I'm Never Gonna Get Out Of Here", row.name());
        assertEquals("You win the game without deploying a starship.", row.description());
        assertEquals(1, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkDeploysOnlyAStormtrooperThenWinsAndEarnsItForDarkOnly() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        B34Table.darkDeploysStormtrooper(scn);

        B34Table.darkWins(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void LightDeploysOnlyARebelTrooperThenWinsAndEarnsItForLightOnly() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        B34Table.lightDeploysRebelTrooper(scn);

        B34Table.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkDeploysATieFighterThenWinsAndDoesNotEarnIt() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        B34Table.darkDeploysTie(scn);

        B34Table.darkWins(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LightDeploysAnXwingThenWinsAndDoesNotEarnIt() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        B34Table.lightDeploysXwing(scn);

        B34Table.lightWins(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OnlyTheLoserDeployedAStarshipSoTheWinnerEarnsIt() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        B34Table.darkDeploysTie(scn);

        B34Table.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
