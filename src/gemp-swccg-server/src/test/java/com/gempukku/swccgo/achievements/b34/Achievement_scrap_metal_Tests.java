package com.gempukku.swccgo.achievements.b34;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Scrap Metal (scrap-metal), Battle group, 1 point, Generic. The starship version of Expendable.
 * Catalog wording: "An opponent's starship is lost to attrition in a battle with you."
 * <p>
 * The opponent of the starship's owner earns it. The same starship forfeited for battle damage with no attrition owed
 * does not, nor does a character lost to attrition. See {@link B34Table}.
 */
public class Achievement_scrap_metal_Tests {
    private static final String ID = "scrap-metal";

    @Test
    public void ScrapMetalCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Scrap Metal", row.name());
        assertEquals("An opponent's starship is lost to attrition in a battle with you.", row.description());
        assertEquals(1, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightsXwingLostToAttritionEarnsItForDarkOnly() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        B34Table.tiesBattleXwing(scn, true);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void DarksTieLostToAttritionEarnsItForLightOnly() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        B34Table.xwingsBattleTie(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void XwingForfeitedForBattleDamageWithNoAttritionDoesNotEarnIt() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        B34Table.tiesBattleXwing(scn, false);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void CharacterLostToAttritionDoesNotEarnIt() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var leesub = scn.GetLSCard("leesub");
        B34Table.lightDeploysToChasmWalkwayNextTurn(scn, leesub);

        B34Table.vaderBattlesAtChasmWalkway(scn, leesub);

        awards.AssertNobodyEarned(ID);
        // The character row still fires for the same loss.
        awards.AssertEarned(scn.DS, "expendable");
    }
}
