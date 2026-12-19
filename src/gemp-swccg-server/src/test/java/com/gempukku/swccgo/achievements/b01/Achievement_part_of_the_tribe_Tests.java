package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Part Of The Tribe (part-of-the-tribe), People, 3 points, Light Side.
 * Catalog wording: "You have 4 or more Ewoks on Endor."
 * <p>
 * Three Ewok Spearmen wait at Endor: Dense Forest; the fourth is deployed there (Spearmen deploy only on Endor).
 */
public class Achievement_part_of_the_tribe_Tests {
    private static final String ID = "part-of-the-tribe";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("forest", "8_072");     // Endor: Dense Forest (Light)
                    put("spearman1", "8_012");
                    put("spearman2", "8_012");
                    put("spearman3", "8_012");
                    put("spearman4", "8_012");
                    put("rebel", "1_028");
                }},
                new HashMap<>());
    }

    @Test
    public void PartOfTheTribeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Part Of The Tribe", row.name());
        assertEquals("You have 4 or more Ewoks on Endor.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void FourthEwokDeployedOnEndorEarnsItForLightOnly() {
        var scn = table();
        var forest = scn.GetLSCard("forest");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scn.GetLSCard("spearman1"), scn.GetLSCard("spearman2"), scn.GetLSCard("spearman3"));

        // Ewok Spearman deploys for 2.
        B01Table.lightDeploys(scn, scn.GetLSCard("spearman4"), forest, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThreeEwoksAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var forest = scn.GetLSCard("forest");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scn.GetLSCard("spearman1"), scn.GetLSCard("spearman2"), scn.GetLSCard("spearman3"));

        B01Table.lightDeploys(scn, scn.GetLSCard("rebel"), forest, 1);

        awards.AssertNobodyEarned(ID);
    }
}
