package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Herd Ship (herd-ship), People, 3 points, Light Side.
 * Catalog wording: "You have Momaw Nadon at the Audience Chamber and 2 or more other Ithorians on table."
 * <p>
 * Light's Jabba's Palace: Audience Chamber is put on the table; the other Ithorians wait at Dark's Tatooine:
 * Marketplace. Momaw Nadon is deployed from hand, which is when the board is checked.
 */
public class Achievement_herd_ship_Tests {
    private static final String ID = "herd-ship";

    private static VirtualTableScenario table() {
        return B05Table.open(
                new HashMap<>() {{
                    put("momaw", "1_20");       // Momaw Nadon (Ithorian)
                    put("ithorian1", "6_20");   // Ithorian
                    put("ithorian2", "6_20");   // Ithorian
                    put("rebel", "1_28");       // Rebel Trooper
                    put("chamber", "6_81");     // Jabba's Palace: Audience Chamber
                }},
                new HashMap<>() {{
                }});
    }

    @Test
    public void HerdShipCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Herd Ship", row.name());
        assertEquals("You have Momaw Nadon at the Audience Chamber and 2 or more other Ithorians on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void MomawNadonDeployedToTheAudienceChamberWithTwoIthoriansOnTableEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var chamber = scn.GetLSCard("chamber");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("ithorian1"), scn.GetLSCard("ithorian2"));

        B05Table.lightDeploys(scn, scn.GetLSCard("momaw"), chamber, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void MomawNadonAtTheMarketplaceDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("ithorian1"), scn.GetLSCard("ithorian2"));

        // 3 Ithorians (Hammerhead), but Momaw Nadon is not at the Audience Chamber.
        B05Table.lightDeploys(scn, scn.GetLSCard("momaw"), marketplace, 6);

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.LS, "hammerhead");
    }

    @Test
    public void MomawNadonAtTheAudienceChamberWithOnlyOneOtherIthorianDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var chamber = scn.GetLSCard("chamber");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(chamber);
        // 1 other Ithorian; the Rebel Trooper is no Ithorian.
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("ithorian1"), scn.GetLSCard("rebel"));

        B05Table.lightDeploys(scn, scn.GetLSCard("momaw"), chamber, 6);

        awards.AssertNobodyEarned(ID);
    }
}
