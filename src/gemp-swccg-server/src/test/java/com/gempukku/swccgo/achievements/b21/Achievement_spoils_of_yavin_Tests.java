package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Spoils Of Yavin (spoils-of-yavin), Plays group, 3 points, Dark Side.
 * Catalog wording: "Your Imperial steals Organa's Ceremonial Necklace."
 * Cards and table: see {@link NecklaceTable}.
 */
public class Achievement_spoils_of_yavin_Tests {
    private static final String ID = "spoils-of-yavin";

    @Test
    public void SpoilsOfYavinCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Spoils Of Yavin", row.name());
        assertEquals("Your Imperial steals Organa's Ceremonial Necklace.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void StormtrooperReachesTheJungleAndStealsTheNecklaceEarningItForDarkOnly() {
        var scn = NecklaceTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        NecklaceTable.necklaceOnTheJungle(scn);
        awards.AssertNobodyEarned(ID);
        NecklaceTable.stormtrooperReachesTheJungle(scn);

        assertEquals(scn.GetDSCard("stormtrooper"), scn.GetDSCard("necklace").getAttachedTo());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void StormtrooperThatStaysAtTheDockingBayEarnsNothing() {
        var scn = NecklaceTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        NecklaceTable.necklaceOnTheJungle(scn);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPass();
        scn.PassAllResponses();

        assertEquals(scn.GetDSCard("jungle"), scn.GetDSCard("necklace").getAttachedTo());
        awards.AssertNobodyEarned(ID);
    }
}
