package com.gempukku.swccgo.achievements.b34;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * There's No One Aboard (theres-no-one-aboard), Game group, 5 points, Generic.
 * Catalog wording: "You win the game without deploying a character."
 * <p>
 * Any win counts. Dark deploys a Stormtrooper to the Marketplace, Light a Rebel Trooper to the Chasm Walkway; Effects
 * and starships don't matter here. See {@link B34Table}.
 */
public class Achievement_theres_no_one_aboard_Tests {
    private static final String ID = "theres-no-one-aboard";

    @Test
    public void TheresNoOneAboardCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("There's No One Aboard", row.name());
        assertEquals("You win the game without deploying a character.", row.description());
        assertEquals(5, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkDeploysOnlyAnEffectAndATieThenWinsAndEarnsItForDarkOnly() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var rack = scn.GetDSCard("rack");
        var tie = scn.GetDSCard("tie1");
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToDSHand(rack, tie);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        B34Table.darkDeploys(scn, rack, null);
        B34Table.darkDeploys(scn, tie, tatooine);
        assertEquals(Zone.SIDE_OF_TABLE, rack.getZone());
        assertEquals(Zone.AT_LOCATION, tie.getZone());

        B34Table.darkWins(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void LightDeploysOnlyAnXwingThenWinsAndEarnsItForLightOnly() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        B34Table.lightDeploysXwing(scn);

        B34Table.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkDeploysAStormtrooperThenWinsAndDoesNotEarnIt() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        B34Table.darkDeploysStormtrooper(scn);

        B34Table.darkWins(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LightDeploysARebelTrooperThenWinsAndDoesNotEarnIt() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        B34Table.lightDeploysRebelTrooper(scn);

        B34Table.lightWins(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OnlyTheLoserDeployedACharacterSoTheWinnerEarnsIt() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        B34Table.lightDeploysRebelTrooper(scn);

        B34Table.darkWins(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
