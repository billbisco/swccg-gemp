package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Single File, To Hide Their Numbers (single-file-to-hide-their-numbers), Battle group, 3 points, Dark Side.
 * Catalog wording: "Your Bantha Herd adds a battle destiny."
 * Cards and table: see {@link HerdTable}.
 */
public class Achievement_single_file_to_hide_their_numbers_Tests {
    private static final String ID = "single-file-to-hide-their-numbers";

    @Test
    public void SingleFileToHideTheirNumbersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Single File, To Hide Their Numbers", row.name());
        assertEquals("Your Bantha Herd adds a battle destiny.", row.description());
        assertEquals(3, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void BanthaHerdAddsABattleDestinyWithTheTuskenRaiderEarningItForDarkOnly() {
        var scn = HerdTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        HerdTable.darkBattlesAtTheHerd(scn, scn.GetDSCard("tusken"));
        scn.DSUseCardAction(scn.GetDSCard("herd"), "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSBattleDestinyCount());
        HerdTable.battleEnds(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void WithOnlyAStormtrooperTheHerdAddsNothingAndEarnsNothing() {
        var scn = HerdTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        HerdTable.darkBattlesAtTheHerd(scn, scn.GetDSCard("stormtrooper"));
        // No Tusken Raider or bantha in the battle: the Herd's action is not offered.
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("herd"), "Add one battle destiny"));
        HerdTable.battleEnds(scn);

        awards.AssertNobodyEarned(ID);
    }
}
