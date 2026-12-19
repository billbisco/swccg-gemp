package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The Emperor's Council (the-emperors-council), People group, 5 points, Dark Side.
 * Catalog wording: "Vader, the Emperor, Janus Greejatus and Sim Aloo are all on table for you at once."
 * <p>
 * Any version of each character counts. Vader, the Emperor and Janus Greejatus are on table at Dark's site and Sim
 * Aloo deploys there ("Deploys -3 to Emperor's site"; see MainsTable).
 */
public class Achievement_the_emperors_council_Tests {
    private static final String ID = "the-emperors-council";

    @Test
    public void TheEmperorsCouncilCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Emperor's Council", row.name());
        assertEquals("Vader, the Emperor, Janus Greejatus and Sim Aloo are all on table for you at once.", row.description());
        assertEquals(5, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void DeployingSimAlooEarnsItForDarkOnly() {
        var scn = MainsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        MainsTable.darkDeploysTheLast(scn, "simAloo", "vader", "emperor", "janus");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TarkinInsteadOfJanusDoesNotEarnIt() {
        var scn = MainsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        MainsTable.darkDeploysTheLast(scn, "simAloo", "vader", "emperor", "tarkin");

        awards.AssertNobodyEarned(ID);
    }
}
