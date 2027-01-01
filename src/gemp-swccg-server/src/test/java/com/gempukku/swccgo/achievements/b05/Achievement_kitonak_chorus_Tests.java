package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Kitonak Chorus (kitonak-chorus), People, 3 points, Light Side.
 * Catalog wording: "You have 3 or more Kitonaks on table."
 * <p>
 * The first cards wait at Dark's Tatooine: Marketplace (put there before the moment); the last one is deployed there from hand, which is when the board is checked.
 */
public class Achievement_kitonak_chorus_Tests {
    private static final String ID = "kitonak-chorus";

    private static VirtualTableScenario table() {
        return B05Table.open(
                new HashMap<>() {{
                    put("kitonak1", "6_23"); // Kitonak
                    put("kitonak2", "6_23"); // Kitonak
                    put("droopy", "6_11"); // Droopy McCool (Kitonak)
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{

                }});
    }

    @Test
    public void KitonakChorusCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Kitonak Chorus", row.name());
        assertEquals("You have 3 or more Kitonaks on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void DroopyMcCoolAsTheThirdKitonakEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("kitonak1"), scn.GetLSCard("kitonak2"));
        awards.AssertNobodyEarned(ID);

        // 2 Kitonaks on table; Droopy McCool is the 3rd.
        B05Table.lightDeploys(scn, scn.GetLSCard("droopy"), marketplace, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TwoKitonaksAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("kitonak1"), scn.GetLSCard("kitonak2"));
        awards.AssertNobodyEarned(ID);

        // 2 Kitonaks; the 3rd character is a Rebel Trooper.
        B05Table.lightDeploys(scn, scn.GetLSCard("rebel"), marketplace, 6);

        awards.AssertNobodyEarned(ID);
    }
}
