package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Death Star Council (death-star-council), People group, 3 points, Dark Side.
 * Catalog wording: "Vader, Tarkin, Motti and Tagge are all on table for you at once."
 * <p>
 * Any version of each character counts. Vader, Tarkin and Motti are on table at Dark's site and General Tagge deploys
 * there (see MainsTable).
 */
public class Achievement_death_star_council_Tests {
    private static final String ID = "death-star-council";

    @Test
    public void DeathStarCouncilCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Death Star Council", row.name());
        assertEquals("Vader, Tarkin, Motti and Tagge are all on table for you at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void DeployingTaggeEarnsItForDarkOnly() {
        var scn = MainsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        MainsTable.darkDeploysTheLast(scn, "tagge", "vader", "tarkin", "motti");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void JerjerrodInsteadOfMottiDoesNotEarnIt() {
        var scn = MainsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        MainsTable.darkDeploysTheLast(scn, "tagge", "vader", "tarkin", "jerjerrod");

        awards.AssertNobodyEarned(ID);
    }
}
