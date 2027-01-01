package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Gungan Grand Army (gungan-grand-army), Battle, 3 points, Light Side.
 * Catalog wording: "You win a battle at Naboo: Battle Plains with 2 or more of your creature vehicles."
 * <p>
 * Light's two Kaadu (14_61, power 1 each) and a Rebel Trooper (power 1) battle a Stormtrooper (power 1) without
 * battle destiny: at Naboo: Battle Plains (12_79), or for the near miss at Tatooine: Marketplace.
 */
public class Achievement_gungan_grand_army_Tests {
    private static final String ID = "gungan-grand-army";

    private static VirtualTableScenario table() {
        return B10Table.open(
                new HashMap<>() {{
                    put("plains", "12_79");
                    put("kaadu1", "14_61");
                    put("kaadu2", "14_61");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void GunganGrandArmyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Gungan Grand Army", row.name());
        assertEquals("You win a battle at Naboo: Battle Plains with 2 or more of your creature vehicles.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TwoKaaduWinningAtBattlePlainsEarnItForLightOnly() {
        var scn = table();
        var plains = scn.GetLSCard("plains");
        scn.StartGame();
        scn.MoveLocationToTable(plains);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(plains, scn.GetLSCard("kaadu1"), scn.GetLSCard("kaadu2"), scn.GetLSCard("rebel"),
                scn.GetDSCard("trooper"));

        // 1 + 1 + 1 = 3 against 1: Dark owes 2.
        B10Table.lightBattlesAndWins(scn, plains, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoKaaduWinningAtAnotherSiteDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("plains"));
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("kaadu1"), scn.GetLSCard("kaadu2"), scn.GetLSCard("rebel"),
                scn.GetDSCard("trooper"));

        // Same 3 against 1 at Tatooine: Marketplace.
        B10Table.lightBattlesAndWins(scn, site, 2);

        awards.AssertNobodyEarned(ID);
    }
}
