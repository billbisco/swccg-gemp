package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Part Of The Tribe (part-of-the-tribe), Species, 3 points, Light Side.
 * Catalog wording: "You have 3 or more Ewoks on table."
 * <p>
 * Changed by Bill 21 Dec 2026: 3 Ewoks anywhere on table (was 4 on Endor).
 * One Ewok Spearman waits at Endor: Dense Forest and one at Cloud City: Chasm Walkway (off Endor still counts); the
 * third is deployed to the Forest (Spearmen deploy only on Endor).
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
                    put("rebel", "1_028");
                }},
                new HashMap<>());
    }

    @Test
    public void PartOfTheTribeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Part Of The Tribe", row.name());
        assertEquals("You have 3 or more Ewoks on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ThirdEwokDeployedWithOneOffEndorEarnsItForLightOnly() {
        var scn = table();
        var forest = scn.GetLSCard("forest");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scn.GetLSCard("spearman1"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("spearman2"));
        awards.AssertNobodyEarned(ID);

        // Ewok Spearman deploys for 2: 3 Ewoks on table, one of them at Cloud City: Chasm Walkway.
        B01Table.lightDeploys(scn, scn.GetLSCard("spearman3"), forest, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoEwoksAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var forest = scn.GetLSCard("forest");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scn.GetLSCard("spearman1"), scn.GetLSCard("spearman2"));

        B01Table.lightDeploys(scn, scn.GetLSCard("rebel"), forest, 1);

        awards.AssertNobodyEarned(ID);
    }
}
