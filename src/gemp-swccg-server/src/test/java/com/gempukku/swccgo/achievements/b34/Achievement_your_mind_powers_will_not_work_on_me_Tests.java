package com.gempukku.swccgo.achievements.b34;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Your Mind Powers Will Not Work On Me (your-mind-powers-will-not-work-on-me), Game group, 3 points, Generic.
 * Catalog wording: "You win the game without playing an Effect."
 * <p>
 * Any win counts. Blaster Rack (Dark) and K'lor'slug (Light) are Effects deployed on their owner's side of the table.
 * Deploying a character or starship doesn't matter here. See {@link B34Table}.
 */
public class Achievement_your_mind_powers_will_not_work_on_me_Tests {
    private static final String ID = "your-mind-powers-will-not-work-on-me";

    @Test
    public void YourMindPowersWillNotWorkOnMeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Your Mind Powers Will Not Work On Me", row.name());
        assertEquals("You win the game without playing an Effect.", row.description());
        assertEquals(3, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkWinsWithoutPlayingAnEffectAndEarnsItForDarkOnly() {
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
    public void LightWinsWithoutPlayingAnEffectAndEarnsItForLightOnly() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        B34Table.lightDeploysRebelTrooper(scn);

        B34Table.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkDeploysBlasterRackThenWinsAndDoesNotEarnIt() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        B34Table.darkDeploysBlasterRack(scn);

        B34Table.darkWins(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LightDeploysKlorslugThenWinsAndDoesNotEarnIt() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        B34Table.lightDeploysKlorslug(scn);

        B34Table.lightWins(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OnlyTheLoserPlayedAnEffectSoTheWinnerEarnsIt() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        B34Table.darkDeploysBlasterRack(scn);

        B34Table.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
