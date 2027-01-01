package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Snaggletooth (snaggletooth), People, 3 points, Light Side.
 * Catalog wording: "You have 3 or more Snivvians on table."
 * <p>
 * The first cards wait at Dark's Tatooine: Marketplace (put there before the moment); the last one is deployed there from hand, which is when the board is checked.
 */
public class Achievement_snaggletooth_Tests {
    private static final String ID = "snaggletooth";

    private static VirtualTableScenario table() {
        return B05Table.open(
                new HashMap<>() {{
                    put("snivvian1", "6_41"); // Snivvian
                    put("snivvian2", "6_41"); // Snivvian
                    put("geezum", "6_15"); // Geezum (Snivvian)
                    put("rebel", "1_28"); // Rebel Trooper (Alderaanian)
                }},
                new HashMap<>() {{
                    put("rachalt", "11_61"); // Rachalt Hyst (Snivvian)
                }});
    }

    @Test
    public void SnaggletoothCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Snaggletooth", row.name());
        assertEquals("You have 3 or more Snivvians on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void GeezumAsTheThirdSnivvianEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("snivvian1"), scn.GetLSCard("snivvian2"));
        awards.AssertNobodyEarned(ID);

        // 2 Snivvians on table; Geezum is the 3rd.
        B05Table.lightDeploys(scn, scn.GetLSCard("geezum"), marketplace, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TwoSnivviansAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("snivvian1"), scn.GetLSCard("snivvian2"));
        awards.AssertNobodyEarned(ID);

        // 2 Snivvians; the 3rd character is a Rebel Trooper.
        B05Table.lightDeploys(scn, scn.GetLSCard("rebel"), marketplace, 6);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TwoSnivviansAndAnOpponentsSnivvianDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("snivvian1"), scn.GetDSCard("rachalt"));
        awards.AssertNobodyEarned(ID);

        // Light's Snivvian and Geezum make 2; Dark's Rachalt Hyst is a Snivvian, but not Light's.
        B05Table.lightDeploys(scn, scn.GetLSCard("geezum"), marketplace, 6);

        awards.AssertNobodyEarned(ID);
    }
}
