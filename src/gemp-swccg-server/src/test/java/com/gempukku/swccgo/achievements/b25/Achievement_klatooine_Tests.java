package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Klatooine (klatooine), People, 3 points, Generic.
 * Catalog wording: "You have 3 or more Klatooinians on table."
 * <p>
 * The first cards wait at Dark's Tatooine: Marketplace (put there before the moment); the last one is deployed there
 * from hand, which is when the board is checked.
 */
public class Achievement_klatooine_Tests {
    private static final String ID = "klatooine";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("rev1", "6_24"); // Klatooinian Revolutionary
                    put("rev2", "6_24"); // Klatooinian Revolutionary
                    put("rev3", "6_24"); // Klatooinian Revolutionary
                    put("rebel", "1_28"); // Rebel Trooper (Alderaanian)
                }},
                new HashMap<>() {{
                    put("chokk", "12_99"); // Chokk (Klatooinian)
                    put("kithaba", "6_111"); // Kithaba (Klatooinian)
                    put("umpass", "7_209"); // Umpass-stay (Klatooinian)
                    put("rodian", "2_104"); // Rodian
                }});
    }

    @Test
    public void KlatooineCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Klatooine", row.name());
        assertEquals("You have 3 or more Klatooinians on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void UmpassStayAsTheThirdKlatooinianEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("chokk"), scn.GetDSCard("kithaba"));
        awards.AssertNobodyEarned(ID);

        // Chokk and Kithaba on table; Umpass-stay is the 3rd Klatooinian.
        B25Table.darkDeploys(scn, scn.GetDSCard("umpass"), marketplace, 8);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void AThirdKlatooinianRevolutionaryEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("rev1"), scn.GetLSCard("rev2"));
        awards.AssertNobodyEarned(ID);

        // 2 Klatooinian Revolutionaries on table; the 3rd is deployed.
        B25Table.lightDeploys(scn, scn.GetLSCard("rev3"), marketplace, 8);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TwoKlatooiniansAndARodianDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("chokk"), scn.GetDSCard("kithaba"));
        awards.AssertNobodyEarned(ID);

        // 2 Klatooinians; the 3rd character is a Rodian.
        B25Table.darkDeploys(scn, scn.GetDSCard("rodian"), marketplace, 8);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TwoKlatooiniansAndAnOpponentsKlatooinianDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("rev1"), scn.GetDSCard("chokk"));
        awards.AssertNobodyEarned(ID);

        // Light's 2 Klatooinian Revolutionaries; Dark's Chokk is a Klatooinian, but not Light's.
        B25Table.lightDeploys(scn, scn.GetLSCard("rev2"), marketplace, 8);

        awards.AssertNobodyEarned(ID);
    }
}
