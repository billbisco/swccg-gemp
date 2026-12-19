package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Corellian Brotherhood (corellian-brotherhood), People, 3 points, Generic.
 * Catalog wording: "You have 3 or more Corellians on table."
 * <p>
 * The first cards wait at Dark's Tatooine: Marketplace (put there before the moment); the last one is deployed there from hand, which is when the board is checked.
 */
public class Achievement_corellian_brotherhood_Tests {
    private static final String ID = "corellian-brotherhood";

    private static VirtualTableScenario table() {
        return B05Table.open(
                new HashMap<>() {{
                    put("corellian1", "2_6"); // Corellian
                    put("corellian2", "2_6"); // Corellian
                    put("han", "1_11"); // Han Solo (Corellian)
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("ds613", "1_174"); // DS-61-3 (Corellian)
                    put("dengar", "4_100"); // Dengar (Corellian)
                    put("malakili", "6_113"); // Malakili (Corellian, deploys only on Tatooine)
                    put("trooper", "1_194"); // Stormtrooper
                }});
    }

    @Test
    public void CorellianBrotherhoodCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Corellian Brotherhood", row.name());
        assertEquals("You have 3 or more Corellians on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void HanSoloAsTheThirdCorellianEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("corellian1"), scn.GetLSCard("corellian2"));
        awards.AssertNobodyEarned(ID);

        // 2 Corellians on table; Han Solo is the 3rd.
        B05Table.lightDeploys(scn, scn.GetLSCard("han"), marketplace, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void MalakiliAsTheThirdCorellianEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("ds613"), scn.GetDSCard("dengar"));
        awards.AssertNobodyEarned(ID);

        // DS-61-3 and Dengar on table; Malakili is the 3rd.
        B05Table.darkDeploys(scn, scn.GetDSCard("malakili"), marketplace, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void TwoCorelliansAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("corellian1"), scn.GetLSCard("corellian2"));
        awards.AssertNobodyEarned(ID);

        // 2 Corellians; the 3rd character is a Rebel Trooper.
        B05Table.lightDeploys(scn, scn.GetLSCard("rebel"), marketplace, 6);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TwoCorelliansAndAnOpponentsCorellianDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("ds613"), scn.GetLSCard("han"));
        awards.AssertNobodyEarned(ID);

        // Dark's DS-61-3 and Malakili make 2; Light's Han Solo is a Corellian, but not Dark's.
        B05Table.darkDeploys(scn, scn.GetDSCard("malakili"), marketplace, 6);

        awards.AssertNobodyEarned(ID);
    }
}
