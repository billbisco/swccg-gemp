package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Mon Calamari Refugees (mon-calamari-refugees), People, 3 points, Light Side.
 * Catalog wording: "You have 3 or more Mon Calamari on table."
 * <p>
 * The first cards wait at Dark's Tatooine: Marketplace (put there before the moment); the last one is deployed there
 * from hand, which is when the board is checked.
 */
public class Achievement_mon_calamari_refugees_Tests {
    private static final String ID = "mon-calamari-refugees";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("ackbar", "9_6"); // Admiral Ackbar (Mon Calamari)
                    put("haash", "9_25"); // Major Haash'n (Mon Calamari)
                    put("loci", "11_5"); // Loci Rosen (Mon Calamari)
                    put("rebel", "1_28"); // Rebel Trooper (Alderaanian)
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                }});
    }

    @Test
    public void MonCalamariRefugeesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Mon Calamari Refugees", row.name());
        assertEquals("You have 3 or more Mon Calamari on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void LociRosenAsTheThirdMonCalamariEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("ackbar"), scn.GetLSCard("haash"));
        awards.AssertNobodyEarned(ID);

        // Admiral Ackbar and Major Haash'n on table; Loci Rosen is the 3rd Mon Calamari.
        B25Table.lightDeploys(scn, scn.GetLSCard("loci"), marketplace, 8);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TwoMonCalamariAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("ackbar"), scn.GetLSCard("haash"));
        awards.AssertNobodyEarned(ID);

        // 2 Mon Calamari; the 3rd character is a Rebel Trooper (Alderaanian).
        B25Table.lightDeploys(scn, scn.GetLSCard("rebel"), marketplace, 8);

        awards.AssertNobodyEarned(ID);
    }
}
