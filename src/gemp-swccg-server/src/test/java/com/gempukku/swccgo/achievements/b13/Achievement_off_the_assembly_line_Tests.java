package com.gempukku.swccgo.achievements.b13;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Off The Assembly Line (off-the-assembly-line), Ships and places, 3 points, Dark Side.
 * Sienar Fleet Systems (7_241) sits on Wakeelmui (7_295). Dark deploys Death Star Assault Squadron (7_303, a TIE
 * squadron) to Wakeelmui and Sienar Fleet Systems retrieves 3 Force from Dark's Lost Pile.
 * Near miss: Dark deploys a TIE Fighter (1_304) instead and retrieves 1.
 */
public class Achievement_off_the_assembly_line_Tests {
    private static final String ID = "off-the-assembly-line";

    private static VirtualTableScenario ready() {
        var scn = TieHarness.scenario(
                Map.of(),
                Map.of("wakeelmui", "7_295", "sienar", "7_241", "dsas", "7_303", "tie", "1_304",
                        "lost1", "1_304", "lost2", "1_304", "lost3", "1_304"));
        scn.StartGame();
        var wakeelmui = scn.GetDSCard("wakeelmui");
        scn.MoveLocationToTable(wakeelmui);
        scn.AttachCardsTo(wakeelmui, scn.GetDSCard("sienar"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost1"), scn.GetDSCard("lost2"), scn.GetDSCard("lost3"));
        return scn;
    }

    @Test
    public void OffTheAssemblyLineCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Off The Assembly Line", row.name());
        assertEquals("You retrieve 3 Force with Sienar Fleet Systems by deploying a TIE squadron.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }
    @Test
    public void DeployingDeathStarAssaultSquadronRetrievesThreeAndEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Death Star Assault Squadron deploys for 12; Sienar Fleet Systems retrieves 3 for a TIE squadron.
        TieHarness.darkDeploys(scn, scn.GetDSCard("dsas"), scn.GetDSCard("wakeelmui"), 12);

        assertEquals(scn.GetDSCard("wakeelmui"), scn.GetDSCard("dsas").getAtLocation());
        assertEquals(0, scn.GetDSLostPileCount());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeployingATieFighterRetrievesOneAndEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // TIE Fighter deploys for 1; Sienar Fleet Systems retrieves 1.
        TieHarness.darkDeploys(scn, scn.GetDSCard("tie"), scn.GetDSCard("wakeelmui"), 1);

        assertEquals(scn.GetDSCard("wakeelmui"), scn.GetDSCard("tie").getAtLocation());
        assertEquals(2, scn.GetDSLostPileCount());
        awards.AssertNobodyEarned(ID);
    }
}
