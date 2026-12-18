package com.gempukku.swccgo.achievements.b13;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Obsidian Squadron (obsidian-squadron), Ships and places, 3 points, Dark Side.
 * Dark has Obsidian 7 (5_175) and Obsidian 8 (5_176) at Kashyyyk (2_64) and deploys an Obsidian Squadron TIE (106_15)
 * there: three Obsidian Squadron TIEs. Near miss: Dark deploys a TIE Fighter (1_304) instead.
 */
public class Achievement_obsidian_squadron_Tests {
    private static final String ID = "obsidian-squadron";

    private static VirtualTableScenario ready() {
        var scn = TieHarness.scenario(
                Map.of("kashyyyk", "2_64"),
                Map.of("obsidian7", "5_175", "obsidian8", "5_176", "obsidianTie", "106_15", "tie", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("obsidian7"), scn.GetDSCard("obsidian8"));
        return scn;
    }

    @Test
    public void ObsidianSquadronCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Obsidian Squadron", row.name());
        assertEquals("You have 3 or more Obsidian Squadron TIEs on table at once (any card in Obsidian Squadron, such as Obsidian 7 or Obsidian Squadron TIE).", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }
    @Test
    public void DeployingAThirdObsidianSquadronTieEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Obsidian Squadron TIE deploys for 4 (Kashyyyk is not a cloud sector).
        TieHarness.darkDeploys(scn, scn.GetDSCard("obsidianTie"), scn.GetLSCard("kashyyyk"), 4);

        assertEquals(scn.GetLSCard("kashyyyk"), scn.GetDSCard("obsidianTie").getAtLocation());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeployingATieFighterBesideTwoObsidianTiesEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // TIE Fighter deploys for 1.
        TieHarness.darkDeploys(scn, scn.GetDSCard("tie"), scn.GetLSCard("kashyyyk"), 1);

        assertEquals(scn.GetLSCard("kashyyyk"), scn.GetDSCard("tie").getAtLocation());
        awards.AssertNobodyEarned(ID);
    }
}
