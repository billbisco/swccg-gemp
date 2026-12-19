package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Hammerhead (hammerhead), People, 3 points, Light Side.
 * Catalog wording: "You have 3 or more Ithorians on table."
 * <p>
 * The first cards wait at Dark's Tatooine: Marketplace (put there before the moment); the last one is deployed there from hand, which is when the board is checked.
 */
public class Achievement_hammerhead_Tests {
    private static final String ID = "hammerhead";

    private static VirtualTableScenario table() {
        return B05Table.open(
                new HashMap<>() {{
                    put("ithorian1", "6_20"); // Ithorian
                    put("ithorian2", "6_20"); // Ithorian
                    put("momaw", "1_20"); // Momaw Nadon (Ithorian)
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{

                }});
    }

    @Test
    public void HammerheadCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Hammerhead", row.name());
        assertEquals("You have 3 or more Ithorians on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void MomawNadonAsTheThirdIthorianEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("ithorian1"), scn.GetLSCard("ithorian2"));
        awards.AssertNobodyEarned(ID);

        // 2 Ithorians on table; Momaw Nadon is the 3rd.
        B05Table.lightDeploys(scn, scn.GetLSCard("momaw"), marketplace, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TwoIthoriansAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("ithorian1"), scn.GetLSCard("ithorian2"));
        awards.AssertNobodyEarned(ID);

        // 2 Ithorians; the 3rd character is a Rebel Trooper.
        B05Table.lightDeploys(scn, scn.GetLSCard("rebel"), marketplace, 6);

        awards.AssertNobodyEarned(ID);
    }
}
