package com.gempukku.swccgo.achievements.b36;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Fresh From The Mon Calamari Yards (fresh-from-the-mon-calamari-yards), Starfighters, 3 points, Light Side.
 * Catalog wording: "You deploy Home One to Mon Calamari."
 * <p>
 * Mon Calamari (Death Star II, Light Side text): "Your Star Cruisers deploy -1 here." Home One deploys 12 - 1 = 11.
 * Near misses: a Mon Calamari Star Cruiser deployed to Mon Calamari, and Home One deployed to Sullust.
 */
public class Achievement_fresh_from_the_mon_calamari_yards_Tests {
    private static final String ID = "fresh-from-the-mon-calamari-yards";

    private static VirtualTableScenario table() {
        return B36Table.open(
                new HashMap<>() {{
                    put("monCalamari", "9_59");
                    put("sullust", "9_60");
                    put("homeOne", "9_74");
                    put("cruiser", "9_79");
                }},
                new HashMap<>());
    }

    private static void lightDeploys(VirtualTableScenario scn, String starship, String system, int force) {
        scn.MoveLocationToTable(scn.GetLSCard(system));
        scn.MoveCardsToLSHand(scn.GetLSCard(starship));
        scn.LSActivateForceCheat(force);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard(starship));
        scn.LSChooseCard(scn.GetLSCard(system));
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard(system), scn.GetLSCard(starship).getAtLocation());
    }

    @Test
    public void FreshFromTheMonCalamariYardsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fresh From The Mon Calamari Yards", row.name());
        assertEquals("You deploy Home One to Mon Calamari.", row.description());
        assertEquals(3, row.points());
        assertEquals("Starfighters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void HomeOneDeployedToMonCalamariEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Home One deploys 12 - 1 = 11 at Mon Calamari.
        lightDeploys(scn, "homeOne", "monCalamari", 11);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AMonCalamariStarCruiserDeployedToMonCalamariEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Mon Calamari Star Cruiser deploys 8 - 1 = 7 at Mon Calamari.
        lightDeploys(scn, "cruiser", "monCalamari", 7);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void HomeOneDeployedToSullustEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        lightDeploys(scn, "homeOne", "sullust", 12);

        awards.AssertNobodyEarned(ID);
    }
}
