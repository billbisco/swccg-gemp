package com.gempukku.swccgo.achievements.b26;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * T'bac Farmers (tbac-farmers), People, 3 points, Light Side.
 * Catalog wording: "You have 3 or more Yarkora on table."
 * <p>
 * Yarkora (6_46, restricted 3) and Saelt-Marae (6_37), a Yarkora too. Two Yarkora wait at Dark's Tatooine:
 * Marketplace; Saelt-Marae is deployed there from hand, which is when the count is checked.
 */
public class Achievement_tbac_farmers_Tests {
    private static final String ID = "tbac-farmers";

    private static VirtualTableScenario table() {
        return B26Table.open(
                Map.of("yarkora1", "6_46", "yarkora2", "6_46", "yarkora3", "6_46", "saelt", "6_37", "rebel", "1_28"),
                Map.of());
    }

    @Test
    public void TbacFarmersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("T'bac Farmers", row.name());
        assertEquals("You have 3 or more Yarkora on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SaeltMaraeAsTheThirdYarkoraEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("yarkora1"), scn.GetLSCard("yarkora2"));
        awards.AssertNobodyEarned(ID);

        // 2 Yarkora on table; Saelt-Marae is the 3rd.
        B26Table.lightDeploys(scn, scn.GetLSCard("saelt"), marketplace, 5);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TwoYarkoraAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("yarkora1"), scn.GetLSCard("yarkora2"));

        B26Table.lightDeploys(scn, scn.GetLSCard("rebel"), marketplace, 4);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void YarkoraDeployedOneByOneEarnItOnceOnTheThird() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("yarkora1"));

        // Each deploys for 2 Force.
        B26Table.lightDeploys(scn, scn.GetLSCard("yarkora2"), marketplace, 2);
        awards.AssertNobodyEarned(ID);
        B26Table.lightDeploys(scn, scn.GetLSCard("yarkora3"), marketplace, 2);
        awards.AssertEarned(scn.LS, ID);
        B26Table.lightDeploys(scn, scn.GetLSCard("saelt"), marketplace, 2);

        // A 4th Yarkora does not earn it again.
        assertEquals(1, awards.Count(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }
}
