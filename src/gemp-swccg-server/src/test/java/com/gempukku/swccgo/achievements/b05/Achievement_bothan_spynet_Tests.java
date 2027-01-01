package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Bothan SpyNet (bothan-spynet), People, 3 points, Light Side.
 * Catalog wording: "You have 3 or more Bothans on table."
 * <p>
 * The first cards wait at Dark's Tatooine: Marketplace (put there before the moment); the last one is deployed there from hand, which is when the board is checked.
 */
public class Achievement_bothan_spynet_Tests {
    private static final String ID = "bothan-spynet";

    private static VirtualTableScenario table() {
        return B05Table.open(
                new HashMap<>() {{
                    put("spy1", "7_5"); // Bothan Spy
                    put("spy2", "7_5"); // Bothan Spy
                    put("spy3", "7_5"); // Bothan Spy
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{

                }});
    }

    @Test
    public void BothanSpyNetCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Bothan SpyNet", row.name());
        assertEquals("You have 3 or more Bothans on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ThirdBothanSpyEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("spy1"), scn.GetLSCard("spy2"));
        awards.AssertNobodyEarned(ID);

        // 2 Bothan Spies on table; the 3rd is deployed.
        B05Table.lightDeploys(scn, scn.GetLSCard("spy3"), marketplace, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TwoBothansAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("spy1"), scn.GetLSCard("spy2"));
        awards.AssertNobodyEarned(ID);

        // 2 Bothan Spies; the 3rd character is a Rebel Trooper.
        B05Table.lightDeploys(scn, scn.GetLSCard("rebel"), marketplace, 6);

        awards.AssertNobodyEarned(ID);
    }
}
