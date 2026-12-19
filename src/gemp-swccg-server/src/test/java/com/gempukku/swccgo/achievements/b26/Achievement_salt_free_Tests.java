package com.gempukku.swccgo.achievements.b26;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Salt-Free (salt-free), People, 3 points, Light Side.
 * Catalog wording: "You have 3 or more Arcona on table."
 * <p>
 * The light Arcona (2_1, restricted 3). Two wait at Dark's Tatooine: Marketplace; the third is deployed there from
 * hand, which is when the count is checked. Dark's Hem Dazon (2_90) is an Arcona too, but not Light's.
 */
public class Achievement_salt_free_Tests {
    private static final String ID = "salt-free";

    private static VirtualTableScenario table() {
        return B26Table.open(
                Map.of("arcona1", "2_1", "arcona2", "2_1", "arcona3", "2_1", "rebel", "1_28"),
                Map.of("hem", "2_90"));
    }

    @Test
    public void SaltFreeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Salt-Free", row.name());
        assertEquals("You have 3 or more Arcona on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TheThirdArconaDeployedEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("arcona1"), scn.GetLSCard("arcona2"));
        awards.AssertNobodyEarned(ID);

        // 2 Arcona on table; the 3rd is deployed.
        B26Table.lightDeploys(scn, scn.GetLSCard("arcona3"), marketplace, 4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TwoArconaAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("arcona1"), scn.GetLSCard("arcona2"));

        B26Table.lightDeploys(scn, scn.GetLSCard("rebel"), marketplace, 4);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TwoArconaAndDarksHemDazonDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("arcona1"), scn.GetDSCard("hem"));

        // Light's 2 Arcona, and Dark's Hem Dazon (an Arcona, but not Light's).
        B26Table.lightDeploys(scn, scn.GetLSCard("arcona2"), marketplace, 4);

        awards.AssertNobodyEarned(ID);
    }
}
