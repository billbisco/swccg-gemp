package com.gempukku.swccgo.achievements.b02;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * This Is My Decoy (this-is-my-decoy), People, 3 points, Light Side.
 * Catalog wording: "You have Amidala at the same site as 2 or more of your handmaidens."
 * <p>
 * Queen Amidala and Sabé wait at Naboo: Theed Palace Throne Room; Light deploys Saché (handmaiden) there.
 */
public class Achievement_this_is_my_decoy_Tests {
    private static final String ID = "this-is-my-decoy";

    private static VirtualTableScenario table() {
        return B02Table.open(
                new HashMap<>() {{
                    put("throne", "12_083");    // Naboo: Theed Palace Throne Room (Light)
                    put("amidala", "14_025");   // Queen Amidala
                    put("sabe", "12_025");
                    put("sache", "12_026");
                    put("rebel", "1_028");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void ThisIsMyDecoyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("This Is My Decoy", row.name());
        assertEquals("You have Amidala at the same site as 2 or more of your handmaidens.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SacheDeployedBesideAmidalaAndSabeEarnsItForLightOnly() {
        var scn = table();
        var throne = scn.GetLSCard("throne");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, scn.GetLSCard("amidala"), scn.GetLSCard("sabe"));
        awards.AssertNobodyEarned(ID);

        // Amidala with 2 handmaidens (Sabé and Saché) at the Throne Room.
        B02Table.lightDeploys(scn, scn.GetLSCard("sache"), throne, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void ARebelTrooperInsteadOfASecondHandmaidenDoesNotEarnIt() {
        var scn = table();
        var throne = scn.GetLSCard("throne");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, scn.GetLSCard("amidala"), scn.GetLSCard("sabe"));

        // Amidala, Sabé and a Rebel Trooper: only 1 handmaiden.
        B02Table.lightDeploys(scn, scn.GetLSCard("rebel"), throne, 6);

        awards.AssertNobodyEarned(ID);
    }
}
