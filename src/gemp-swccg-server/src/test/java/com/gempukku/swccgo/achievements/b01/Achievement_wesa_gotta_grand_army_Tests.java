package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Wesa Gotta Grand Army (wesa-gotta-grand-army), People, 3 points, Light Side.
 * Catalog wording: "You have 4 or more Gungans on table."
 * <p>
 * Three Gungan Warriors are on table (two at Cloud City: Chasm Walkway, one at Tatooine: Marketplace); the fourth is
 * deployed to the Walkway.
 */
public class Achievement_wesa_gotta_grand_army_Tests {
    private static final String ID = "wesa-gotta-grand-army";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("warrior1", "12_007");
                    put("warrior2", "12_007");
                    put("warrior3", "12_007");
                    put("warrior4", "12_007");
                    put("rebel", "1_028");
                }},
                new HashMap<>());
    }

    @Test
    public void WesaGottaGrandArmyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Wesa Gotta Grand Army", row.name());
        assertEquals("You have 4 or more Gungans on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void FourthGunganDeployedEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("warrior1"), scn.GetLSCard("warrior2"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("warrior3"));

        // Gungan Warrior deploys for 2.
        B01Table.lightDeploys(scn, scn.GetLSCard("warrior4"), site, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThreeGungansAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("warrior1"), scn.GetLSCard("warrior2"), scn.GetLSCard("warrior3"));

        B01Table.lightDeploys(scn, scn.GetLSCard("rebel"), site, 1);

        awards.AssertNobodyEarned(ID);
    }
}
