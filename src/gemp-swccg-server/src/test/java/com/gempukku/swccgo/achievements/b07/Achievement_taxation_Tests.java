package com.gempukku.swccgo.achievements.b07;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Taxation (taxation), People, 3 points, Dark Side.
 * Catalog wording: "You have 2 or more tax collectors on table."
 * <p>
 * Feltipern Trevagg waits at Tatooine: Marketplace; Gailid (both tax collectors) is deployed there.
 * Near miss: the second card is Labria, no tax collector.
 */
public class Achievement_taxation_Tests {
    private static final String ID = "taxation";

    private static VirtualTableScenario table() {
        return B07Table.open(
                new HashMap<>(),
                new HashMap<>() {{
                    put("feltipern", "1_176");     // Feltipern Trevagg
                    put("gailid", "6_104");     // Gailid
                    put("labria", "1_184");     // Labria: not a tax collector
                }});
    }

    @Test
    public void TaxationCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Taxation", row.name());
        assertEquals("You have 2 or more tax collectors on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void SecondTaxCollectorDeployedEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("feltipern"));

        B07Table.darkDeploys(scn, scn.GetDSCard("gailid"), site, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void OneTaxCollectorAndLabriaDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("feltipern"));

        B07Table.darkDeploys(scn, scn.GetDSCard("labria"), site, 6);

        awards.AssertNobodyEarned(ID);
    }
}
